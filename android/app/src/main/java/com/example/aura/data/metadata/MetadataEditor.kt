package com.example.aura.data.metadata

import android.content.Context
import android.net.Uri
import com.example.aura.data.audio.AudioTagEditor
import com.example.aura.data.audio.EditableSongMetadata
import com.example.aura.data.audio.MetadataSaveResult
import com.example.aura.data.local.dao.SongDao
import com.example.aura.domain.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MetadataEditor(
    private val context: Context,
    private val songDao: SongDao
) {

    /**
     * Complete music metadata editor conforming to Phase 2 Feature 1.
     * - Edits supported tags (Title, Artist, Album, Album Artist, Genre, Track#, Disc#, Year, Composer, Artwork).
     * - Attempts safe physical file modification with atomic rollback.
     * - Handles read-only files gracefully and preserves original files when physical writing fails.
     * - Updates local database.
     * - Clearly distinguishes database-only edits from changes successfully written to physical files.
     */
    suspend fun editMetadata(
        songId: String,
        metadata: EditableSongMetadata
    ): MetadataSaveResult = withContext(Dispatchers.IO) {
        try {
            val existingEntity = songDao.getSongById(songId)
                ?: return@withContext MetadataSaveResult.Error("Track not found in database")

            val song = existingEntity.toDomain()

            // 1. Attempt physical file tag writing & artwork caching
            val tagResult = AudioTagEditor.saveMetadata(context, song, metadata)
            val writtenToFile = if (tagResult is MetadataSaveResult.Success) tagResult.writtenToFile else false
            val resolvedArtworkUri = if (tagResult is MetadataSaveResult.Success) {
                tagResult.updatedArtworkUri
            } else {
                existingEntity.artworkUri
            }

            // 2. Update local database with distinction
            val updatedEntity = existingEntity.copy(
                title = metadata.title.ifBlank { existingEntity.title },
                artist = metadata.artist.ifBlank { existingEntity.artist },
                album = metadata.album.ifBlank { existingEntity.album },
                albumArtist = metadata.albumArtist?.takeIf { it.isNotBlank() } ?: existingEntity.albumArtist,
                genre = metadata.genre?.takeIf { it.isNotBlank() } ?: existingEntity.genre,
                trackNumber = metadata.trackNumber ?: existingEntity.trackNumber,
                discNumber = metadata.discNumber ?: existingEntity.discNumber,
                year = metadata.year ?: existingEntity.year,
                composer = metadata.composer?.takeIf { it.isNotBlank() } ?: existingEntity.composer,
                artworkUri = resolvedArtworkUri,
                isDatabaseOnlyMetadata = !writtenToFile
            )

            songDao.upsertSongs(listOf(updatedEntity))

            MetadataSaveResult.Success(
                writtenToFile = writtenToFile,
                updatedArtworkUri = resolvedArtworkUri
            )
        } catch (e: Exception) {
            MetadataSaveResult.Error(e.message ?: "Failed to update metadata")
        }
    }

    suspend fun updateSongMetadata(
        songId: String,
        title: String,
        artist: String,
        album: String,
        genre: String?,
        year: Int?,
        trackNumber: Int?,
        customArtworkUri: String? = null
    ): Boolean = withContext(Dispatchers.IO) {
        val result = editMetadata(
            songId = songId,
            metadata = EditableSongMetadata(
                title = title,
                artist = artist,
                album = album,
                genre = genre,
                year = year,
                trackNumber = trackNumber,
                currentArtworkUri = customArtworkUri
            )
        )
        result is MetadataSaveResult.Success
    }
}
