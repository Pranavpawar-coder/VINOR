package com.example.aura.data.parser

import android.util.Log
import java.io.File

data class CueTrackInfo(
    val trackNumber: Int,
    val title: String,
    val artist: String,
    val album: String,
    val startOffsetMs: Long,
    val endOffsetMs: Long?,
    val durationMs: Long
)

data class ParsedCueSheet(
    val cueFile: File,
    val audioFile: File?,
    val album: String,
    val albumArtist: String,
    val tracks: List<CueTrackInfo>
)

/**
 * Resilient parser for CD CUE sheets.
 * Conforms to Phase 2 Feature 3.
 *
 * Capabilities:
 * - Detects associated CUE files alongside single-file audio albums.
 * - Parses track boundaries, INDEX 01 mm:ss:ff (75 frames/sec) timestamps.
 * - Resolves virtual track durations.
 * - Gracefully matches referenced audio files even if extension differs (e.g. .wav vs .flac).
 * - Avoids importing duplicate monolithic audio files.
 * - Handles malformed CUE sheets gracefully without throwing.
 */
object CueSheetParser {

    private const val TAG = "CueSheetParser"

    fun parse(cueFile: File, totalAudioDurationMs: Long = 0L): ParsedCueSheet? {
        if (!cueFile.exists() || !cueFile.canRead() || cueFile.length() > 512 * 1024) {
            return null
        }

        return try {
            val lines = cueFile.readLines()
            if (lines.isEmpty()) return null

            var globalTitle = ""
            var globalPerformer = ""
            var referencedAudioFileName: String? = null

            val rawTracks = mutableListOf<RawCueTrack>()
            var currentTrack: RawCueTrack? = null

            val quoteRegex = Regex("""^"?([^"]*)"?$""")
            val timeRegex = Regex("""(\d{1,3}):(\d{2}):(\d{2})""")

            for (rawLine in lines) {
                val line = rawLine.trim()
                if (line.isEmpty() || line.startsWith("REM", ignoreCase = true)) continue

                val parts = line.split(Regex("\\s+"), limit = 2)
                val command = parts[0].uppercase()
                val args = if (parts.size > 1) parts[1].trim() else ""

                when (command) {
                    "PERFORMER" -> {
                        val clean = args.removeSurrounding("\"")
                        if (currentTrack == null) {
                            globalPerformer = clean
                        } else {
                            currentTrack.artist = clean
                        }
                    }
                    "TITLE" -> {
                        val clean = args.removeSurrounding("\"")
                        if (currentTrack == null) {
                            globalTitle = clean
                        } else {
                            currentTrack.title = clean
                        }
                    }
                    "FILE" -> {
                        val fileNameMatch = Regex("""^"(.*?)"\s+\w+""", RegexOption.IGNORE_CASE).find(args)
                            ?: Regex("""^(\S+)\s+\w+""").find(args)
                        if (fileNameMatch != null) {
                            referencedAudioFileName = fileNameMatch.groupValues[1]
                        }
                    }
                    "TRACK" -> {
                        val trackParts = args.split(Regex("\\s+"))
                        val trackNum = trackParts.getOrNull(0)?.toIntOrNull() ?: (rawTracks.size + 1)
                        currentTrack?.let { rawTracks.add(it) }
                        currentTrack = RawCueTrack(
                            trackNumber = trackNum,
                            title = "Track $trackNum",
                            artist = globalPerformer.ifBlank { "Unknown Artist" },
                            index01 = -1L
                        )
                    }
                    "INDEX" -> {
                        val idxParts = args.split(Regex("\\s+"))
                        val idxNum = idxParts.getOrNull(0)
                        val timestampStr = idxParts.getOrNull(1)

                        if (idxNum == "01" && timestampStr != null && currentTrack != null) {
                            val match = timeRegex.find(timestampStr)
                            if (match != null) {
                                val mm = match.groupValues[1].toLongOrNull() ?: 0L
                                val ss = match.groupValues[2].toLongOrNull() ?: 0L
                                val ff = match.groupValues[3].toLongOrNull() ?: 0L
                                // 1 frame = 1/75th of a second
                                val millis = (mm * 60 + ss) * 1000L + (ff * 1000L / 75L)
                                currentTrack.index01 = millis
                            }
                        }
                    }
                }
            }
            currentTrack?.let { rawTracks.add(it) }

            if (rawTracks.isEmpty()) return null

            // Resolve target audio file
            val parentDir = cueFile.parentFile ?: return null
            var targetAudioFile: File? = null

            if (!referencedAudioFileName.isNullOrBlank()) {
                val directFile = File(parentDir, referencedAudioFileName)
                if (directFile.exists() && directFile.isFile) {
                    targetAudioFile = directFile
                } else {
                    // Try with the same base name but different audio extensions (.flac, .wav, .ape, .mp3, .m4a)
                    val baseName = File(referencedAudioFileName).nameWithoutExtension
                    val candidate = parentDir.listFiles { f ->
                        f.isFile && f.nameWithoutExtension.equals(baseName, ignoreCase = true) &&
                                f.extension.lowercase() in listOf("flac", "wav", "ape", "wv", "mp3", "m4a", "ogg")
                    }?.firstOrNull()
                    if (candidate != null) targetAudioFile = candidate
                }
            }

            // Fallback: match audio file sharing cue file's base name
            if (targetAudioFile == null) {
                val cueBase = cueFile.nameWithoutExtension
                val match = parentDir.listFiles { f ->
                    f.isFile && f.nameWithoutExtension.equals(cueBase, ignoreCase = true) &&
                            f.extension.lowercase() in listOf("flac", "wav", "ape", "wv", "mp3", "m4a", "ogg")
                }?.firstOrNull()
                if (match != null) targetAudioFile = match
            }

            // Build CueTrackInfo with boundaries
            val finalTracks = mutableListOf<CueTrackInfo>()
            for (i in rawTracks.indices) {
                val curr = rawTracks[i]
                if (curr.index01 < 0) continue

                val nextTrack = rawTracks.getOrNull(i + 1)
                val endMs: Long?
                val durMs: Long

                if (nextTrack != null && nextTrack.index01 > curr.index01) {
                    endMs = nextTrack.index01
                    durMs = endMs - curr.index01
                } else if (totalAudioDurationMs > curr.index01) {
                    endMs = totalAudioDurationMs
                    durMs = totalAudioDurationMs - curr.index01
                } else {
                    endMs = null
                    durMs = 0L
                }

                finalTracks.add(
                    CueTrackInfo(
                        trackNumber = curr.trackNumber,
                        title = curr.title,
                        artist = curr.artist.ifBlank { globalPerformer.ifBlank { "Unknown Artist" } },
                        album = globalTitle.ifBlank { cueFile.nameWithoutExtension },
                        startOffsetMs = curr.index01,
                        endOffsetMs = endMs,
                        durationMs = durMs
                    )
                )
            }

            if (finalTracks.isEmpty()) return null

            ParsedCueSheet(
                cueFile = cueFile,
                audioFile = targetAudioFile,
                album = globalTitle.ifBlank { cueFile.nameWithoutExtension },
                albumArtist = globalPerformer.ifBlank { "Unknown Artist" },
                tracks = finalTracks
            )
        } catch (e: Exception) {
            Log.w(TAG, "Malformed or unsupported CUE file: ${cueFile.name}", e)
            null
        }
    }

    private data class RawCueTrack(
        val trackNumber: Int,
        var title: String,
        var artist: String,
        var index01: Long
    )
}

