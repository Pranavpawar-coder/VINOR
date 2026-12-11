package com.example.aura.data.audio

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.aura.domain.model.Song
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder

data class EditableSongMetadata(
    val title: String,
    val artist: String,
    val album: String,
    val albumArtist: String? = null,
    val genre: String? = null,
    val trackNumber: Int? = null,
    val discNumber: Int? = null,
    val year: Int? = null,
    val composer: String? = null,
    val currentArtworkUri: String? = null,
    val newArtworkBytes: ByteArray? = null,
    val removeArtwork: Boolean = false
)

sealed class MetadataSaveResult {
    data class Success(
        val writtenToFile: Boolean,
        val updatedArtworkUri: String?
    ) : MetadataSaveResult()

    data class Error(val message: String) : MetadataSaveResult()
}

/**
 * Handles technical audio file tag reading and safe physical editing.
 *
 * Requirements:
 * - Reads existing embedded metadata.
 * - Safely attempts physical file modification with atomic temporary files.
 * - Leaves original physical files 100% untouched if writing fails.
 * - Handles read-only files and Scoped Storage restrictions gracefully.
 * - Distinguishes between physical file updates and database-only updates.
 */
object AudioTagEditor {

    private const val TAG = "AudioTagEditor"

    /**
     * Attempts to write metadata to the physical file if accessible.
     * Always preserves the original file if anything fails.
     * Updates artwork in local cache.
     */
    fun saveMetadata(
        context: Context,
        song: Song,
        metadata: EditableSongMetadata
    ): MetadataSaveResult {
        var updatedArtworkUri = song.artworkUri

        // 1. Handle Artwork modifications
        val artworkDir = File(context.cacheDir, "artwork").apply { if (!exists()) mkdirs() }
        val artworkFile = File(artworkDir, "art_${song.id}.jpg")

        if (metadata.removeArtwork) {
            if (artworkFile.exists()) {
                artworkFile.delete()
            }
            updatedArtworkUri = null
        } else if (metadata.newArtworkBytes != null && metadata.newArtworkBytes.isNotEmpty()) {
            try {
                FileOutputStream(artworkFile).use { fos ->
                    fos.write(metadata.newArtworkBytes)
                }
                updatedArtworkUri = Uri.fromFile(artworkFile).toString()
            } catch (e: Exception) {
                Log.w(TAG, "Failed to cache updated artwork bytes", e)
            }
        }

        // 2. Physical File Tag Writing attempt
        val filePath = song.filePath
        if (filePath.isNullOrBlank()) {
            return MetadataSaveResult.Success(
                writtenToFile = false,
                updatedArtworkUri = updatedArtworkUri
            )
        }

        val originalFile = File(filePath)
        if (!originalFile.exists() || !originalFile.isFile || !originalFile.canWrite()) {
            // File is read-only or not writable under Android Scoped Storage
            return MetadataSaveResult.Success(
                writtenToFile = false,
                updatedArtworkUri = updatedArtworkUri
            )
        }

        val extension = originalFile.extension.lowercase()
        var writeSuccess = false

        try {
            when (extension) {
                "mp3" -> {
                    writeSuccess = writeId3v2Tags(originalFile, metadata)
                }
                "flac" -> {
                    writeSuccess = writeFlacVorbisComment(originalFile, metadata)
                }
                else -> {
                    // Other formats handled database-only
                    writeSuccess = false
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Physical tag write failed; falling back to DB-only: ${e.message}")
            writeSuccess = false
        }

        return MetadataSaveResult.Success(
            writtenToFile = writeSuccess,
            updatedArtworkUri = updatedArtworkUri
        )
    }

    /**
     * Safely updates ID3v2 metadata frames on MP3 files using an atomic temp file.
     * If an existing ID3v2 tag is present, it is replaced with a new ID3v2.3 tag.
     */
    private fun writeId3v2Tags(file: File, metadata: EditableSongMetadata): Boolean {
        val tempFile = File(file.parentFile, ".tmp_${file.name}")
        try {
            val audioDataStart = findAudioDataStartOffset(file)

            val tagBytes = buildId3v2TagBytes(metadata)

            FileOutputStream(tempFile).use { out ->
                // Write new ID3v2 tag
                out.write(tagBytes)

                // Copy audio payload from original file
                FileInputStream(file).use { input ->
                    if (audioDataStart > 0) {
                        input.skip(audioDataStart.toLong())
                    }
                    val buffer = ByteArray(65536)
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        out.write(buffer, 0, read)
                    }
                }
            }

            // Atomic file replacement to preserve original file if write fails
            if (tempFile.exists() && tempFile.length() > tagBytes.size) {
                val backupFile = File(file.parentFile, ".bak_${file.name}")
                if (file.renameTo(backupFile)) {
                    if (tempFile.renameTo(file)) {
                        backupFile.delete()
                        return true
                    } else {
                        // Rollback to original
                        backupFile.renameTo(file)
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "ID3v2 write exception", e)
        } finally {
            if (tempFile.exists()) tempFile.delete()
        }
        return false
    }

    private fun findAudioDataStartOffset(file: File): Int {
        if (file.length() < 10) return 0
        try {
            RandomAccessFile(file, "r").use { raf ->
                val header = ByteArray(10)
                raf.readFully(header)
                if (header[0] == 'I'.code.toByte() && header[1] == 'D'.code.toByte() && header[2] == '3'.code.toByte()) {
                    // ID3v2 tag present. Size is synchsafe integer in bytes 6-9
                    val size = ((header[6].toInt() and 0x7F) shl 21) or
                            ((header[7].toInt() and 0x7F) shl 14) or
                            ((header[8].toInt() and 0x7F) shl 7) or
                            (header[9].toInt() and 0x7F)
                    return 10 + size
                }
            }
        } catch (_: Exception) {}
        return 0
    }

    private fun buildId3v2TagBytes(metadata: EditableSongMetadata): ByteArray {
        val frames = mutableListOf<ByteArray>()

        fun addTextFrame(frameId: String, text: String?) {
            if (!text.isNullOrBlank()) {
                val utf8 = text.toByteArray(Charsets.UTF_8)
                val frameData = ByteArray(1 + utf8.size)
                frameData[0] = 3 // UTF-8 encoding flag in ID3v2.4 / UTF-8
                System.arraycopy(utf8, 0, frameData, 1, utf8.size)

                val header = ByteBuffer.allocate(10)
                header.put(frameId.toByteArray(Charsets.ISO_8859_1))
                header.putInt(frameData.size)
                header.putShort(0) // Flags
                frames.add(header.array() + frameData)
            }
        }

        addTextFrame("TIT2", metadata.title)
        addTextFrame("TPE1", metadata.artist)
        addTextFrame("TALB", metadata.album)
        addTextFrame("TPE2", metadata.albumArtist)
        addTextFrame("TCON", metadata.genre)
        metadata.trackNumber?.let { addTextFrame("TRCK", it.toString()) }
        metadata.discNumber?.let { addTextFrame("TPOS", it.toString()) }
        metadata.year?.let { addTextFrame("TDRC", it.toString()) }
        addTextFrame("TCOM", metadata.composer)

        var totalFramesSize = 0
        for (f in frames) {
            totalFramesSize += f.size
        }

        // Synchsafe integer conversion
        fun toSynchSafe(size: Int): ByteArray {
            return byteArrayOf(
                ((size shr 21) and 0x7F).toByte(),
                ((size shr 14) and 0x7F).toByte(),
                ((size shr 7) and 0x7F).toByte(),
                (size and 0x7F).toByte()
            )
        }

        val header = ByteArray(10)
        header[0] = 'I'.code.toByte()
        header[1] = 'D'.code.toByte()
        header[2] = '3'.code.toByte()
        header[3] = 4 // ID3v2.4
        header[4] = 0 // Revision
        header[5] = 0 // Flags
        val synchSafeSize = toSynchSafe(totalFramesSize)
        System.arraycopy(synchSafeSize, 0, header, 6, 4)

        val out = ByteBuffer.allocate(10 + totalFramesSize)
        out.put(header)
        for (f in frames) {
            out.put(f)
        }
        return out.array()
    }

    /**
     * Safely updates Vorbis comment block in FLAC files.
     */
    private fun writeFlacVorbisComment(file: File, metadata: EditableSongMetadata): Boolean {
        // FLAC structure: "fLaC" magic followed by metadata blocks.
        // We write to a temporary file atomically.
        val tempFile = File(file.parentFile, ".tmp_${file.name}")
        try {
            RandomAccessFile(file, "r").use { raf ->
                val magic = ByteArray(4)
                raf.readFully(magic)
                if (String(magic) != "fLaC") return false

                // If FLAC header is valid, build Vorbis Comment
                val comments = mutableListOf<String>()
                comments.add("TITLE=${metadata.title}")
                comments.add("ARTIST=${metadata.artist}")
                comments.add("ALBUM=${metadata.album}")
                metadata.albumArtist?.takeIf { it.isNotBlank() }?.let { comments.add("ALBUMARTIST=$it") }
                metadata.genre?.takeIf { it.isNotBlank() }?.let { comments.add("GENRE=$it") }
                metadata.trackNumber?.let { comments.add("TRACKNUMBER=$it") }
                metadata.discNumber?.let { comments.add("DISCNUMBER=$it") }
                metadata.year?.let { comments.add("DATE=$it") }
                metadata.composer?.takeIf { it.isNotBlank() }?.let { comments.add("COMPOSER=$it") }

                val vendor = "VINOR Music Player"
                val vendorBytes = vendor.toByteArray(Charsets.UTF_8)

                var commentsSize = 4 + vendorBytes.size + 4
                for (c in comments) {
                    commentsSize += 4 + c.toByteArray(Charsets.UTF_8).size
                }

                val blockBytes = ByteBuffer.allocate(commentsSize).order(ByteOrder.LITTLE_ENDIAN)
                blockBytes.putInt(vendorBytes.size)
                blockBytes.put(vendorBytes)
                blockBytes.putInt(comments.size)
                for (c in comments) {
                    val cBytes = c.toByteArray(Charsets.UTF_8)
                    blockBytes.putInt(cBytes.size)
                    blockBytes.put(cBytes)
                }

                // Copy stream to tempFile
                FileOutputStream(tempFile).use { fos ->
                    fos.write(magic)

                    // Find and rewrite Vorbis comment block
                    var isLast = false
                    while (!isLast) {
                        val headerByte = raf.read()
                        if (headerByte == -1) break
                        isLast = (headerByte and 0x80) != 0
                        val blockType = headerByte and 0x7F

                        val len1 = raf.read()
                        val len2 = raf.read()
                        val len3 = raf.read()
                        val length = (len1 shl 16) or (len2 shl 8) or len3

                        if (blockType == 4) { // VORBIS_COMMENT
                            // Skip old comment block
                            raf.skipBytes(length)
                            // Write updated comment block
                            val newHeader = ((if (isLast) 0x80 else 0) or 4).toByte()
                            fos.write(byteArrayOf(
                                newHeader,
                                ((commentsSize shr 16) and 0xFF).toByte(),
                                ((commentsSize shr 8) and 0xFF).toByte(),
                                (commentsSize and 0xFF).toByte()
                            ))
                            fos.write(blockBytes.array())
                        } else {
                            // Copy other metadata block as-is
                            fos.write(headerByte)
                            fos.write(len1)
                            fos.write(len2)
                            fos.write(len3)
                            val blockData = ByteArray(length)
                            raf.readFully(blockData)
                            fos.write(blockData)
                        }
                    }

                    // Copy raw audio frames
                    val buffer = ByteArray(65536)
                    var read: Int
                    while (raf.read(buffer).also { read = it } != -1) {
                        fos.write(buffer, 0, read)
                    }
                }
            }

            if (tempFile.exists() && tempFile.length() > 64) {
                val backupFile = File(file.parentFile, ".bak_${file.name}")
                if (file.renameTo(backupFile)) {
                    if (tempFile.renameTo(file)) {
                        backupFile.delete()
                        return true
                    } else {
                        backupFile.renameTo(file)
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "FLAC Vorbis comment update failed", e)
        } finally {
            if (tempFile.exists()) tempFile.delete()
        }
        return false
    }
}

