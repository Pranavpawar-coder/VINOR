package com.example.aura.data.discovery

import com.example.aura.data.local.entity.ListeningHistoryEntity
import com.example.aura.data.local.entity.RecentlyPlayedEntity
import com.example.aura.domain.model.Song

data class DiscoveryItem(
    val id: String,
    val type: DiscoveryType,
    val title: String,
    val reason: String,
    val songs: List<Song>
)

enum class DiscoveryType {
    FORGOTTEN_FAVORITES,
    DEEP_ALBUM_CUTS,
    UNDERPLAYED_GEMS,
    SIMILAR_ARTISTS
}

/**
 * 100% Offline Music Discovery Engine for AURA.
 * Conforms to Phase 2 Feature 8.
 *
 * Computes personalized recommendations from real on-device listening history
 * and library metadata with zero telemetry or network calls.
 */
object OfflineDiscoveryEngine {

    fun generateRecommendations(
        allSongs: List<Song>,
        recentlyPlayed: List<RecentlyPlayedEntity>,
        history: List<ListeningHistoryEntity>,
        dismissedIds: Set<String> = emptySet()
    ): List<DiscoveryItem> {
        if (allSongs.isEmpty()) return emptyList()

        val results = mutableListOf<DiscoveryItem>()
        val songMap = allSongs.associateBy { it.id }
        val now = System.currentTimeMillis()
        val sevenDaysAgo = now - (7L * 24 * 60 * 60 * 1000)

        // 1. Forgotten Favorites: Played at least 2 times, but not played in last 7 days
        val playCounts = recentlyPlayed.associate { it.songId to it.playCount }
        val lastPlayedTimes = recentlyPlayed.associate { it.songId to it.playedAt }

        val forgottenList = allSongs.filter { song ->
            val plays = playCounts[song.id] ?: 0
            val lastPlayed = lastPlayedTimes[song.id] ?: 0L
            (plays >= 2 || song.isFavorite) && lastPlayed in 1..sevenDaysAgo && !dismissedIds.contains("forgotten_${song.id}")
        }.shuffled().take(6)

        if (forgottenList.isNotEmpty()) {
            results.add(
                DiscoveryItem(
                    id = "disc_forgotten",
                    type = DiscoveryType.FORGOTTEN_FAVORITES,
                    title = "Forgotten Favorites",
                    reason = "Tracks you loved that haven't been played lately",
                    songs = forgottenList
                )
            )
        }

        // 2. Deep Album Cuts: Unplayed tracks from albums by your favorite artists
        val artistPlayCounts = mutableMapOf<String, Int>()
        for (rp in recentlyPlayed) {
            val s = songMap[rp.songId] ?: continue
            artistPlayCounts[s.artist] = (artistPlayCounts[s.artist] ?: 0) + rp.playCount
        }
        val topArtists = artistPlayCounts.entries.sortedByDescending { it.value }.take(3).map { it.key }.toSet()

        val playedSongIds = recentlyPlayed.map { it.songId }.toSet() + history.map { it.songId }.toSet()
        val deepCuts = allSongs.filter { song ->
            topArtists.contains(song.artist) && !playedSongIds.contains(song.id) && !dismissedIds.contains("cut_${song.id}")
        }.shuffled().take(6)

        if (deepCuts.isNotEmpty()) {
            results.add(
                DiscoveryItem(
                    id = "disc_deep_cuts",
                    type = DiscoveryType.DEEP_ALBUM_CUTS,
                    title = "Deep Album Cuts",
                    reason = "Unexplored gems from your favorite artists",
                    songs = deepCuts
                )
            )
        }

        // 3. Underplayed Audiophile Gems: High-fidelity lossless tracks with 0 or 1 play
        val underplayedLossless = allSongs.filter { song ->
            (song.isLossless || song.bitDepth >= 24) &&
                    (playCounts[song.id] ?: 0) <= 1 &&
                    !dismissedIds.contains("gem_${song.id}")
        }.shuffled().take(6)

        if (underplayedLossless.isNotEmpty()) {
            results.add(
                DiscoveryItem(
                    id = "disc_underplayed",
                    type = DiscoveryType.UNDERPLAYED_GEMS,
                    title = "Underplayed Hi-Res Gems",
                    reason = "Master-quality tracks waiting to be heard",
                    songs = underplayedLossless
                )
            )
        }

        return results
    }
}

