package com.example.aura.ui.moments

import com.example.aura.domain.model.Song

enum class MomentsTab(val title: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    IDENTITY("Identity"),
    TIME_CAPSULE("Time Capsule")
}

enum class TimeOfDayPeriod(val label: String, val timeRange: String) {
    MORNING("Morning Soundtrack", "05:00 - 12:00"),
    AFTERNOON("Afternoon Atmosphere", "12:00 - 17:00"),
    EVENING("Evening Harmony", "17:00 - 22:00"),
    NIGHT("Late Night Echoes", "22:00 - 05:00")
}

data class TimelineTrackEntry(
    val song: Song,
    val playedAt: Long,
    val durationMs: Long,
    val timeFormatted: String
)

data class DailyListeningSession(
    val period: TimeOfDayPeriod,
    val tracks: List<TimelineTrackEntry>,
    val totalSessionDurationMs: Long
)

data class DailySoundtrack(
    val dateMillis: Long,
    val dateLabel: String,
    val totalDurationMs: Long,
    val totalTracksPlayed: Int,
    val mostPlayedTrack: Song?,
    val mostPlayedCount: Int,
    val favoriteArtist: String?,
    val favoriteArtistCount: Int,
    val albumsExplored: List<String>,
    val sessions: List<DailyListeningSession>,
    val isSavedToCapsule: Boolean = false,
    val savedCapsuleId: Long? = null
)

data class WeeklyRewind(
    val weekStartMillis: Long,
    val weekEndMillis: Long,
    val weekLabel: String,
    val totalDurationMs: Long,
    val totalTracksPlayed: Int,
    val mostPlayedTrack: Song?,
    val mostPlayedTrackCount: Int,
    val topArtist: String?,
    val topArtistCount: Int,
    val topAlbum: String?,
    val mostReplayedSong: Song?,
    val replayCount: Int,
    val newlyExploredTracks: List<Song>,
    val mostActiveDayLabel: String,
    val dailyActivityMinutes: List<Pair<String, Int>>, // "Mon" -> 45
    val isSavedToCapsule: Boolean = false,
    val savedCapsuleId: Long? = null
)

data class ConstellationNode(
    val id: String,
    val name: String,
    val category: String, // "ARTIST", "ALBUM", "CENTER"
    val playCount: Int,
    val normalizedX: Float, // 0.0f..1.0f
    val normalizedY: Float, // 0.0f..1.0f
    val radius: Float,
    val colorArgb: Long
)

data class ConstellationEdge(
    val fromNodeIndex: Int,
    val toNodeIndex: Int,
    val alpha: Float
)

data class MusicalIdentity(
    val coreArtists: List<Pair<String, Int>>,
    val coreAlbums: List<Pair<String, Int>>,
    val preferredGenres: List<Pair<String, Int>>,
    val peakListeningPeriod: String,
    val discoveryRatioPercent: Int,
    val repeatRatioPercent: Int,
    val totalHistoricalTracks: Int,
    val totalHistoricalDurationMs: Long,
    val constellationNodes: List<ConstellationNode>,
    val constellationEdges: List<ConstellationEdge>
)

enum class SmartMomentType(val badge: String) {
    ON_REPEAT("On Repeat"),
    ARTIST_SPOTLIGHT("Artist Spotlight"),
    REDISCOVERY("Rediscovery"),
    ALBUM_IMMERSION("Album Immersion"),
    MILESTONE("Milestone")
}

data class SmartMoment(
    val id: String,
    val type: SmartMomentType,
    val title: String,
    val description: String,
    val highlightSong: Song? = null,
    val highlightMetric: String = ""
)

