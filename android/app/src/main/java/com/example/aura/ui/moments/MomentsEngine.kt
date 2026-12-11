package com.example.aura.ui.moments

import com.example.aura.data.local.entity.ListeningHistoryEntity
import com.example.aura.domain.model.Song
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

object MomentsEngine {

    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val dayFormat = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
    private val weekFormat = SimpleDateFormat("MMM d", Locale.getDefault())
    private val dayOfWeekFormat = SimpleDateFormat("EEE", Locale.getDefault())

    fun getDayStartMillis(timestamp: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun getDayEndMillis(timestamp: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        return cal.timeInMillis
    }

    fun getWeekStartMillis(timestamp: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = timestamp
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun getWeekEndMillis(timestamp: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = getWeekStartMillis(timestamp)
            add(Calendar.DAY_OF_YEAR, 6)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        return cal.timeInMillis
    }

    fun computeDailySoundtrack(
        targetDateMillis: Long,
        historyList: List<ListeningHistoryEntity>,
        songMap: Map<String, Song>,
        isSaved: Boolean = false,
        savedCapsuleId: Long? = null
    ): DailySoundtrack {
        val startOfDay = getDayStartMillis(targetDateMillis)
        val endOfDay = getDayEndMillis(targetDateMillis)

        val dayRecords = historyList.filter { it.playedAt in startOfDay..endOfDay }

        val totalDurationMs = dayRecords.sumOf { it.durationListenedMs }
        val totalTracks = dayRecords.size

        // Track play counts
        val trackCounts = mutableMapOf<String, Int>()
        val artistCounts = mutableMapOf<String, Int>()
        val albumsSet = mutableSetOf<String>()

        val timelineEntries = mutableListOf<TimelineTrackEntry>()

        for (rec in dayRecords) {
            val song = songMap[rec.songId] ?: Song(
                id = rec.songId,
                title = "Archived Track",
                artist = "Unknown Artist",
                album = "Unknown Album",
                durationMs = rec.durationListenedMs,
                filePath = "",
                mediaUri = ""
            )

            trackCounts[rec.songId] = (trackCounts[rec.songId] ?: 0) + 1
            if (song.artist.isNotBlank() && !song.artist.equals("Unknown", ignoreCase = true)) {
                artistCounts[song.artist] = (artistCounts[song.artist] ?: 0) + 1
            }
            if (song.album.isNotBlank() && !song.album.equals("Unknown", ignoreCase = true)) {
                albumsSet.add(song.album)
            }

            timelineEntries.add(
                TimelineTrackEntry(
                    song = song,
                    playedAt = rec.playedAt,
                    durationMs = rec.durationListenedMs,
                    timeFormatted = timeFormat.format(Date(rec.playedAt))
                )
            )
        }

        val topTrackEntry = trackCounts.maxByOrNull { it.value }
        val mostPlayedTrack = topTrackEntry?.let { songMap[it.key] }
        val mostPlayedCount = topTrackEntry?.value ?: 0

        val topArtistEntry = artistCounts.maxByOrNull { it.value }
        val favoriteArtist = topArtistEntry?.key
        val favoriteArtistCount = topArtistEntry?.value ?: 0

        // Group into sessions: Morning, Afternoon, Evening, Night
        val sessionBuckets = mutableMapOf<TimeOfDayPeriod, MutableList<TimelineTrackEntry>>()
        for (entry in timelineEntries) {
            val cal = Calendar.getInstance().apply { timeInMillis = entry.playedAt }
            val hour = cal.get(Calendar.HOUR_OF_DAY)
            val period = when (hour) {
                in 5..11 -> TimeOfDayPeriod.MORNING
                in 12..16 -> TimeOfDayPeriod.AFTERNOON
                in 17..21 -> TimeOfDayPeriod.EVENING
                else -> TimeOfDayPeriod.NIGHT
            }
            sessionBuckets.getOrPut(period) { mutableListOf() }.add(entry)
        }

        val orderedSessions = listOf(
            TimeOfDayPeriod.MORNING,
            TimeOfDayPeriod.AFTERNOON,
            TimeOfDayPeriod.EVENING,
            TimeOfDayPeriod.NIGHT
        ).mapNotNull { period ->
            val tracks = sessionBuckets[period]
            if (!tracks.isNullOrEmpty()) {
                DailyListeningSession(
                    period = period,
                    tracks = tracks,
                    totalSessionDurationMs = tracks.sumOf { it.durationMs }
                )
            } else null
        }

        return DailySoundtrack(
            dateMillis = startOfDay,
            dateLabel = dayFormat.format(Date(targetDateMillis)),
            totalDurationMs = totalDurationMs,
            totalTracksPlayed = totalTracks,
            mostPlayedTrack = mostPlayedTrack,
            mostPlayedCount = mostPlayedCount,
            favoriteArtist = favoriteArtist,
            favoriteArtistCount = favoriteArtistCount,
            albumsExplored = albumsSet.toList(),
            sessions = orderedSessions,
            isSavedToCapsule = isSaved,
            savedCapsuleId = savedCapsuleId
        )
    }

    fun computeWeeklyRewind(
        targetTimestamp: Long,
        historyList: List<ListeningHistoryEntity>,
        allHistoryList: List<ListeningHistoryEntity>,
        songMap: Map<String, Song>,
        isSaved: Boolean = false,
        savedCapsuleId: Long? = null
    ): WeeklyRewind {
        val startOfWeek = getWeekStartMillis(targetTimestamp)
        val endOfWeek = getWeekEndMillis(targetTimestamp)

        val weekRecords = historyList.filter { it.playedAt in startOfWeek..endOfWeek }
        val priorRecords = allHistoryList.filter { it.playedAt < startOfWeek }
        val priorPlayedSongIds = priorRecords.map { it.songId }.toSet()

        val totalDurationMs = weekRecords.sumOf { it.durationListenedMs }
        val totalTracks = weekRecords.size

        val trackCounts = mutableMapOf<String, Int>()
        val artistCounts = mutableMapOf<String, Int>()
        val albumCounts = mutableMapOf<String, Int>()

        // 7-day activity map
        val daysList = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        val dayActivityMap = daysList.associateWith { 0L }.toMutableMap()

        val cal = Calendar.getInstance()
        val newlyExplored = mutableListOf<Song>()
        val seenThisWeek = mutableSetOf<String>()

        for (rec in weekRecords) {
            val song = songMap[rec.songId] ?: Song(
                id = rec.songId,
                title = "Archived Track",
                artist = "Unknown Artist",
                album = "Unknown Album",
                durationMs = rec.durationListenedMs,
                filePath = "",
                mediaUri = ""
            )

            trackCounts[rec.songId] = (trackCounts[rec.songId] ?: 0) + 1

            if (song.artist.isNotBlank() && !song.artist.equals("Unknown", ignoreCase = true)) {
                artistCounts[song.artist] = (artistCounts[song.artist] ?: 0) + 1
            }
            if (song.album.isNotBlank() && !song.album.equals("Unknown", ignoreCase = true)) {
                albumCounts[song.album] = (albumCounts[song.album] ?: 0) + 1
            }

            // Check if newly explored (never played before this week)
            if (!priorPlayedSongIds.contains(song.id) && seenThisWeek.add(song.id)) {
                newlyExplored.add(song)
            }

            // Map day of week
            cal.timeInMillis = rec.playedAt
            val dayName = dayOfWeekFormat.format(cal.time)
            if (dayActivityMap.containsKey(dayName)) {
                dayActivityMap[dayName] = (dayActivityMap[dayName] ?: 0L) + rec.durationListenedMs
            }
        }

        val topTrackEntry = trackCounts.maxByOrNull { it.value }
        val mostPlayedTrack = topTrackEntry?.let { songMap[it.key] }
        val mostPlayedCount = topTrackEntry?.value ?: 0

        val topArtistEntry = artistCounts.maxByOrNull { it.value }
        val topArtist = topArtistEntry?.key
        val topArtistCount = topArtistEntry?.value ?: 0

        val topAlbumEntry = albumCounts.maxByOrNull { it.value }
        val topAlbum = topAlbumEntry?.key

        val mostReplayedEntry = trackCounts.filter { it.value > 1 }.maxByOrNull { it.value }
        val mostReplayedSong = mostReplayedEntry?.let { songMap[it.key] }
        val replayCount = mostReplayedEntry?.value ?: 0

        val activityMinutes = daysList.map { day ->
            val ms = dayActivityMap[day] ?: 0L
            val minutes = (ms / 60000L).toInt()
            Pair(day, minutes)
        }

        val peakDayEntry = dayActivityMap.maxByOrNull { it.value }
        val mostActiveDay = if (peakDayEntry != null && peakDayEntry.value > 0) peakDayEntry.key else "None"

        val label = "${weekFormat.format(Date(startOfWeek))} - ${weekFormat.format(Date(endOfWeek))}"

        return WeeklyRewind(
            weekStartMillis = startOfWeek,
            weekEndMillis = endOfWeek,
            weekLabel = label,
            totalDurationMs = totalDurationMs,
            totalTracksPlayed = totalTracks,
            mostPlayedTrack = mostPlayedTrack,
            mostPlayedTrackCount = mostPlayedCount,
            topArtist = topArtist,
            topArtistCount = topArtistCount,
            topAlbum = topAlbum,
            mostReplayedSong = mostReplayedSong,
            replayCount = replayCount,
            newlyExploredTracks = newlyExplored.take(10),
            mostActiveDayLabel = mostActiveDay,
            dailyActivityMinutes = activityMinutes,
            isSavedToCapsule = isSaved,
            savedCapsuleId = savedCapsuleId
        )
    }

    fun computeMusicalIdentity(
        allHistoryList: List<ListeningHistoryEntity>,
        songMap: Map<String, Song>
    ): MusicalIdentity {
        val totalHistoricalDurationMs = allHistoryList.sumOf { it.durationListenedMs }
        val totalHistoricalTracks = allHistoryList.size

        val artistCounts = mutableMapOf<String, Int>()
        val albumCounts = mutableMapOf<String, Int>()
        val genreCounts = mutableMapOf<String, Int>()
        val songPlayCounts = mutableMapOf<String, Int>()

        val hourBuckets = IntArray(24)

        val cal = Calendar.getInstance()
        for (rec in allHistoryList) {
            val song = songMap[rec.songId] ?: continue
            songPlayCounts[song.id] = (songPlayCounts[song.id] ?: 0) + 1

            if (song.artist.isNotBlank() && !song.artist.equals("Unknown", ignoreCase = true)) {
                artistCounts[song.artist] = (artistCounts[song.artist] ?: 0) + 1
            }
            if (song.album.isNotBlank() && !song.album.equals("Unknown", ignoreCase = true)) {
                albumCounts[song.album] = (albumCounts[song.album] ?: 0) + 1
            }
            if (!song.genre.isNullOrBlank() && !song.genre.equals("Unknown", ignoreCase = true) && !song.genre.equals("Other", ignoreCase = true)) {
                genreCounts[song.genre] = (genreCounts[song.genre] ?: 0) + 1
            }

            cal.timeInMillis = rec.playedAt
            val h = cal.get(Calendar.HOUR_OF_DAY)
            if (h in 0..23) hourBuckets[h]++
        }

        val sortedArtists = artistCounts.entries.sortedByDescending { it.value }.map { it.key to it.value }
        val sortedAlbums = albumCounts.entries.sortedByDescending { it.value }.map { it.key to it.value }
        val sortedGenres = genreCounts.entries.sortedByDescending { it.value }.map { it.key to it.value }

        // Peak period calculation
        val morningPlays = hourBuckets.slice(5..11).sum()
        val afternoonPlays = hourBuckets.slice(12..16).sum()
        val eveningPlays = hourBuckets.slice(17..21).sum()
        val nightPlays = hourBuckets.slice(0..4).sum() + hourBuckets.slice(22..23).sum()

        val periodMap = mapOf(
            "Morning (5am - 12pm)" to morningPlays,
            "Afternoon (12pm - 5pm)" to afternoonPlays,
            "Evening (5pm - 10pm)" to eveningPlays,
            "Late Night (10pm - 5am)" to nightPlays
        )
        val peakListeningPeriod = periodMap.maxByOrNull { it.value }?.key ?: "Flexible Hours"

        // Discovery vs Replay ratio
        val uniquePlayed = songPlayCounts.size
        val totalPlays = if (totalHistoricalTracks > 0) totalHistoricalTracks else 1
        val discoveryRatio = ((uniquePlayed.toDouble() / totalPlays.toDouble()) * 100).toInt().coerceIn(5, 95)
        val repeatRatio = 100 - discoveryRatio

        // Build Constellation geometry
        val nodes = mutableListOf<ConstellationNode>()
        val edges = mutableListOf<ConstellationEdge>()

        // Center hub
        nodes.add(
            ConstellationNode(
                id = "center",
                name = "VINOR Core",
                category = "CENTER",
                playCount = totalHistoricalTracks,
                normalizedX = 0.5f,
                normalizedY = 0.5f,
                radius = 28f,
                colorArgb = 0xFFA52B3AL // Signature VINOR Crimson
            )
        )

        val topArtistsForNodes = sortedArtists.take(6)
        val artistColors = listOf(
            0xFF00E5FF, // Cyan
            0xFFFF4081, // Pink / Magenta
            0xFFFFD700, // Gold
            0xFF00E676, // Neon Emerald
            0xFFFF9100, // Amber
            0xFF7C4DFF  // Violet
        )

        topArtistsForNodes.forEachIndexed { i, artistEntry ->
            val angle = (i.toDouble() * (2 * Math.PI / topArtistsForNodes.size)) - (Math.PI / 2.0)
            val orbitRadius = 0.28 // Normalized orbit distance from center
            val nx = (0.5 + orbitRadius * cos(angle)).toFloat().coerceIn(0.12f, 0.88f)
            val ny = (0.5 + orbitRadius * sin(angle)).toFloat().coerceIn(0.12f, 0.88f)
            val color = artistColors[i % artistColors.size]

            val nodeIdx = nodes.size
            nodes.add(
                ConstellationNode(
                    id = "artist_$i",
                    name = artistEntry.first,
                    category = "ARTIST",
                    playCount = artistEntry.second,
                    normalizedX = nx,
                    normalizedY = ny,
                    radius = (14f + (artistEntry.second.coerceAtMost(20) * 0.5f)),
                    colorArgb = color
                )
            )
            // Connect to center
            edges.add(ConstellationEdge(fromNodeIndex = 0, toNodeIndex = nodeIdx, alpha = 0.45f))
        }

        // Add 3 outer album satellite nodes
        val topAlbumsForNodes = sortedAlbums.take(3)
        topAlbumsForNodes.forEachIndexed { i, albumEntry ->
            val angle = ((i.toDouble() + 0.5) * (2 * Math.PI / 3)) + 0.3
            val orbitRadius = 0.40
            val nx = (0.5 + orbitRadius * cos(angle)).toFloat().coerceIn(0.08f, 0.92f)
            val ny = (0.5 + orbitRadius * sin(angle)).toFloat().coerceIn(0.08f, 0.92f)

            val albumNodeIdx = nodes.size
            nodes.add(
                ConstellationNode(
                    id = "album_$i",
                    name = albumEntry.first,
                    category = "ALBUM",
                    playCount = albumEntry.second,
                    normalizedX = nx,
                    normalizedY = ny,
                    radius = 12f,
                    colorArgb = 0xFF80D8FF
                )
            )
            // Connect to nearest artist or center
            val targetArtist = (1..topArtistsForNodes.size).randomOrNull() ?: 0
            edges.add(ConstellationEdge(fromNodeIndex = targetArtist, toNodeIndex = albumNodeIdx, alpha = 0.30f))
        }

        return MusicalIdentity(
            coreArtists = sortedArtists.take(8),
            coreAlbums = sortedAlbums.take(8),
            preferredGenres = sortedGenres.take(6),
            peakListeningPeriod = peakListeningPeriod,
            discoveryRatioPercent = discoveryRatio,
            repeatRatioPercent = repeatRatio,
            totalHistoricalTracks = totalHistoricalTracks,
            totalHistoricalDurationMs = totalHistoricalDurationMs,
            constellationNodes = nodes,
            constellationEdges = edges
        )
    }

    fun computeSmartMoments(
        allHistoryList: List<ListeningHistoryEntity>,
        songMap: Map<String, Song>
    ): List<SmartMoment> {
        val moments = mutableListOf<SmartMoment>()
        if (allHistoryList.isEmpty()) return moments

        // 1. On Repeat: song played 3+ times in recent history
        val recentHistory = allHistoryList.take(25)
        val recentCounts = recentHistory.groupingBy { it.songId }.eachCount()
        val repeatEntry = recentCounts.filter { it.value >= 3 }.maxByOrNull { it.value }
        if (repeatEntry != null) {
            val song = songMap[repeatEntry.key]
            if (song != null) {
                moments.add(
                    SmartMoment(
                        id = "on_repeat",
                        type = SmartMomentType.ON_REPEAT,
                        title = "In Heavy Rotation",
                        description = "You played \"${song.title}\" ${repeatEntry.value} times in your recent sessions.",
                        highlightSong = song,
                        highlightMetric = "${repeatEntry.value} plays"
                    )
                )
            }
        }

        // 2. Artist Spotlight: Artist with > 25% of recent 40 tracks
        val sampleSize = allHistoryList.take(40)
        val recentArtistCounts = mutableMapOf<String, Int>()
        for (rec in sampleSize) {
            val song = songMap[rec.songId] ?: continue
            if (song.artist.isNotBlank() && !song.artist.equals("Unknown", ignoreCase = true)) {
                recentArtistCounts[song.artist] = (recentArtistCounts[song.artist] ?: 0) + 1
            }
        }
        val topRecentArtist = recentArtistCounts.maxByOrNull { it.value }
        if (topRecentArtist != null && topRecentArtist.value >= 4) {
            val artistSongs = sampleSize.mapNotNull { songMap[it.songId] }.filter { it.artist == topRecentArtist.key }
            moments.add(
                SmartMoment(
                    id = "artist_spotlight",
                    type = SmartMomentType.ARTIST_SPOTLIGHT,
                    title = "Artist In Focus",
                    description = "${topRecentArtist.key} has been the soundtrack to your recent listening.",
                    highlightSong = artistSongs.firstOrNull(),
                    highlightMetric = "${topRecentArtist.value} recent plays"
                )
            )
        }

        // 3. Rediscovery: Track played recently that had >= 14 days gap
        val sortedAsc = allHistoryList.sortedBy { it.playedAt }
        val songPlayTimes = mutableMapOf<String, MutableList<Long>>()
        for (rec in sortedAsc) {
            songPlayTimes.getOrPut(rec.songId) { mutableListOf() }.add(rec.playedAt)
        }
        val fourteenDaysMs = 14L * 24L * 3600L * 1000L
        for ((songId, times) in songPlayTimes) {
            if (times.size >= 2) {
                val lastTime = times.last()
                val prevTime = times[times.size - 2]
                if (lastTime - prevTime >= fourteenDaysMs) {
                    val song = songMap[songId]
                    if (song != null) {
                        val daysApart = ((lastTime - prevTime) / (24L * 3600L * 1000L)).toInt()
                        moments.add(
                            SmartMoment(
                                id = "rediscovery_$songId",
                                type = SmartMomentType.REDISCOVERY,
                                title = "Welcome Back",
                                description = "Returned to \"${song.title}\" after a $daysApart-day hiatus.",
                                highlightSong = song,
                                highlightMetric = "$daysApart days later"
                            )
                        )
                        break
                    }
                }
            }
        }

        // 4. Milestone: Total tracks milestone
        val count = allHistoryList.size
        if (count >= 10) {
            val milestoneCount = when {
                count >= 500 -> 500
                count >= 250 -> 250
                count >= 100 -> 100
                count >= 50 -> 50
                else -> 10
            }
            val totalHours = allHistoryList.sumOf { it.durationListenedMs } / 3600000.0
            val formattedHours = String.format(Locale.getDefault(), "%.1f", totalHours)
            moments.add(
                SmartMoment(
                    id = "milestone_$milestoneCount",
                    type = SmartMomentType.MILESTONE,
                    title = "Listening Milestone",
                    description = "VINOR has soundtracked over $formattedHours hours and $count tracks in your local library.",
                    highlightSong = null,
                    highlightMetric = "$formattedHours hrs"
                )
            )
        }

        return moments.distinctBy { it.id }
    }
}

