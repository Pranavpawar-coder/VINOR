package com.example.aura.domain.model

enum class SmartPlaylistType(val displayName: String, val description: String) {
    MOST_PLAYED("Most Played", "Frequently played tracks based on your listening count"),
    RECENTLY_PLAYED("Recently Played", "Your latest listening history in chronological order"),
    RECENTLY_ADDED("Recently Added", "Tracks added to library in the last 30 days"),
    NEVER_PLAYED("Never Played", "Discovered tracks in your library waiting to be heard"),
    FREQUENTLY_SKIPPED("Frequently Skipped", "Tracks skipped within 15 seconds of playback"),
    RANDOM_MIX("Random Mix", "Dynamic surprise mix from your entire offline library"),
    RECENTLY_DISCOVERED("Recently Discovered", "Newly added tracks you've recently started exploring"),
    FAVORITES("Favorites", "All your loved and starred tracks"),
    HIGH_QUALITY("High Quality", "Lossless and Hi-Res studio master tracks")
}

data class SmartPlaylist(
    val type: SmartPlaylistType,
    val songs: List<Song>
) {
    val trackCount: Int get() = songs.size
}
