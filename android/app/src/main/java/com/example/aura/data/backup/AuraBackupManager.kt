package com.example.aura.data.backup

import android.content.Context
import android.net.Uri
import com.example.aura.data.local.UserPreferences
import com.example.aura.data.local.dao.FavoriteDao
import com.example.aura.data.local.dao.ListeningHistoryDao
import com.example.aura.data.local.dao.MusicFolderDao
import com.example.aura.data.local.dao.PlaylistDao
import com.example.aura.data.local.dao.SongRatingDao
import com.example.aura.data.local.dao.TimeCapsuleDao
import com.example.aura.data.local.entity.FavoriteEntity
import com.example.aura.data.local.entity.ListeningHistoryEntity
import com.example.aura.data.local.entity.MusicFolderEntity
import com.example.aura.data.local.entity.PlaylistEntity
import com.example.aura.data.local.entity.PlaylistSongCrossRef
import com.example.aura.data.local.entity.SongRatingEntity
import com.example.aura.data.local.entity.TimeCapsuleEntity
import com.example.aura.domain.model.audio.AudioEffectsState
import com.example.aura.domain.model.audio.BalanceSettings
import com.example.aura.domain.model.audio.EqualizerBand
import com.example.aura.domain.model.audio.EqualizerPreset
import com.example.aura.domain.model.audio.EqualizerSettings
import com.example.aura.domain.model.audio.PlaybackSettings
import com.example.aura.domain.model.audio.ReplayGainMode
import com.example.aura.domain.model.audio.ReplayGainSettings
import com.example.aura.domain.model.audio.Spatial4DSettings
import com.example.aura.domain.model.audio.SpatialMovementMode
import com.example.aura.domain.model.audio.SpatialPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Enterprise-grade, versioned Backup & Restore Engine for AURA Music Player.
 *
 * Backs up:
 *  - User Playlists (with duplicate prevention and track ordering)
 *  - Favorites
 *  - Track Ratings
 *  - Listening History
 *  - Time Capsules
 *  - Audiophile EQ, Preamp & Auto-Headroom settings
 *  - 4D Spatial Audio & Balance settings
 *  - ReplayGain & Playback settings (gapless, crossfade)
 *  - Appearance preferences & folder exclusions
 *
 * 100% offline, privacy-safe, with SAF support.
 */
class AuraBackupManager(
    private val context: Context,
    private val playlistDao: PlaylistDao,
    private val favoriteDao: FavoriteDao,
    private val songRatingDao: SongRatingDao,
    private val listeningHistoryDao: ListeningHistoryDao? = null,
    private val timeCapsuleDao: TimeCapsuleDao? = null,
    private val musicFolderDao: MusicFolderDao? = null,
    private val userPreferences: UserPreferences? = null
) {

    suspend fun createBackupJson(): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
        root.put("version", 2)
        root.put("timestamp", System.currentTimeMillis())
        root.put("app", "VINOR Music Player")
        root.put("schemaVersion", 7)

        // 1. Favorites
        val favorites = favoriteDao.getFavoriteSongIds().first()
        val favArray = JSONArray()
        favorites.forEach { favArray.put(it) }
        root.put("favorites", favArray)

        // 2. Ratings
        val ratings = songRatingDao.getAllRatings().first()
        val ratingsArray = JSONArray()
        ratings.forEach { r ->
            val obj = JSONObject().apply {
                put("songId", r.songId)
                put("rating", r.rating)
            }
            ratingsArray.put(obj)
        }
        root.put("ratings", ratingsArray)

        // 3. User Playlists
        val playlists = playlistDao.getPlaylists().first()
        val playlistsArray = JSONArray()
        for (pl in playlists) {
            val plObj = JSONObject().apply {
                put("name", pl.name)
                put("createdAt", pl.createdAt)
            }
            val songs = playlistDao.getSongsForPlaylist(pl.id).first()
            val songIds = JSONArray()
            songs.forEach { songIds.put(it.id) }
            plObj.put("songIds", songIds)
            playlistsArray.put(plObj)
        }
        root.put("playlists", playlistsArray)

        // 4. Listening History
        if (listeningHistoryDao != null) {
            val history = listeningHistoryDao.getAllHistorySync()
            val historyArray = JSONArray()
            history.take(1000).forEach { h ->
                val hObj = JSONObject().apply {
                    put("songId", h.songId)
                    put("playedAt", h.playedAt)
                    put("durationListenedMs", h.durationListenedMs)
                }
                historyArray.put(hObj)
            }
            root.put("listeningHistory", historyArray)
        }

        // 5. Time Capsules
        if (timeCapsuleDao != null) {
            val capsules = timeCapsuleDao.getAllTimeCapsules().first()
            val capsuleArray = JSONArray()
            capsules.forEach { c ->
                val cObj = JSONObject().apply {
                    put("title", c.title)
                    put("periodType", c.periodType)
                    put("startDate", c.startDate)
                    put("endDate", c.endDate)
                    put("totalDurationMs", c.totalDurationMs)
                    put("totalTracksPlayed", c.totalTracksPlayed)
                    put("topSongId", c.topSongId)
                    put("topSongTitle", c.topSongTitle)
                    put("topArtist", c.topArtist)
                    put("topAlbum", c.topAlbum)
                    put("artworkUri", c.artworkUri ?: "")
                    put("recapJson", c.recapJson)
                }
                capsuleArray.put(cObj)
            }
            root.put("timeCapsules", capsuleArray)
        }

        // 6. Audio Effects & Equalizer Settings
        if (userPreferences != null) {
            val audioObj = JSONObject()
            val audioState = userPreferences.audioEffectsFlow.first()
            
            // Equalizer
            val eqObj = JSONObject().apply {
                put("enabled", audioState.equalizer.enabled)
                put("preset", audioState.equalizer.preset.name)
                put("preampGainDb", audioState.equalizer.preampGainDb.toDouble())
                put("autoHeadroomEnabled", audioState.equalizer.autoHeadroomEnabled)
                val bandsArray = JSONArray()
                audioState.equalizer.bands.forEach { b: EqualizerBand ->
                    bandsArray.put(JSONObject().apply {
                        put("index", b.index)
                        put("freq", b.centerFreqHz)
                        put("gain", b.gainDb.toDouble())
                    })
                }
                put("bands", bandsArray)
            }
            audioObj.put("equalizer", eqObj)

            // Balance
            audioObj.put("balance", audioState.balance.balance.toDouble())

            // ReplayGain
            val rgObj = JSONObject().apply {
                put("mode", audioState.replayGain.mode.name)
                put("preampGainDb", audioState.replayGain.preampGainDb.toDouble())
            }
            audioObj.put("replayGain", rgObj)

            // Playback (Gapless & Crossfade)
            val pbObj = JSONObject().apply {
                put("gaplessEnabled", audioState.playback.gaplessEnabled)
                put("crossfadeEnabled", audioState.playback.crossfadeEnabled)
                put("crossfadeDurationSeconds", audioState.playback.crossfadeDurationSeconds)
            }
            audioObj.put("playback", pbObj)

            // 4D Spatial Audio
            val spObj = JSONObject().apply {
                put("enabled", audioState.spatial4d.enabled)
                put("intensity", audioState.spatial4d.intensity.toDouble())
                put("width", audioState.spatial4d.width.toDouble())
                put("movementMode", audioState.spatial4d.movementMode.name)
                put("preset", audioState.spatial4d.preset.name)
            }
            audioObj.put("spatial4d", spObj)

            root.put("audioSettings", audioObj)
        }

        // 7. Folder Exclusions & Music Folders
        if (userPreferences != null) {
            val smartScan = userPreferences.getSmartScanSettingsSync()
            val exclArray = JSONArray()
            smartScan.excludedFolders.forEach { f ->
                exclArray.put(JSONObject().apply {
                    put("path", f.path)
                    put("name", f.displayName)
                })
            }
            root.put("folderExclusions", exclArray)
        }

        if (musicFolderDao != null) {
            val folders = musicFolderDao.getAllFolders().first()
            val fArray = JSONArray()
            folders.forEach { f ->
                fArray.put(JSONObject().apply {
                    put("uriString", f.uriString)
                    put("name", f.displayName)
                })
            }
            root.put("musicFolders", fArray)
        }

        root.toString(2)
    }

    suspend fun restoreBackup(jsonString: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject(jsonString)

            // Validation: verify valid VINOR or AURA backup header
            val appField = if (root.has("app")) root.getString("app") else ""
            if (!appField.contains("VINOR") && !appField.contains("AURA")) {
                return@withContext false
            }

            // 1. Restore Favorites
            if (root.has("favorites")) {
                val favArray = root.getJSONArray("favorites")
                for (i in 0 until favArray.length()) {
                    val songId = favArray.getString(i)
                    favoriteDao.addFavorite(FavoriteEntity(songId = songId))
                }
            }

            // 2. Restore Ratings
            if (root.has("ratings")) {
                val ratingsArray = root.getJSONArray("ratings")
                for (i in 0 until ratingsArray.length()) {
                    val obj = ratingsArray.getJSONObject(i)
                    val songId = obj.getString("songId")
                    val rating = obj.getInt("rating")
                    songRatingDao.setRating(SongRatingEntity(songId = songId, rating = rating))
                }
            }

            // 3. Restore Playlists (Prevent duplicates: merge songs if playlist already exists)
            if (root.has("playlists")) {
                val existingPlaylists = playlistDao.getPlaylists().first()
                val existingByName = existingPlaylists.associateBy { it.name.trim().lowercase() }

                val playlistsArray = root.getJSONArray("playlists")
                for (i in 0 until playlistsArray.length()) {
                    val plObj = playlistsArray.getJSONObject(i)
                    val name = plObj.getString("name").trim()
                    val createdAt = if (plObj.has("createdAt")) plObj.getLong("createdAt") else System.currentTimeMillis()

                    val targetPlaylistId: Long = existingByName[name.lowercase()]?.id ?: run {
                        playlistDao.createPlaylist(PlaylistEntity(name = name, createdAt = createdAt))
                    }

                    if (plObj.has("songIds")) {
                        val songsArray = plObj.getJSONArray("songIds")
                        val existingSongs = playlistDao.getSongsForPlaylist(targetPlaylistId).first()
                        val existingSongIds = existingSongs.map { it.id }.toSet()
                        var nextIndex = existingSongs.size

                        for (j in 0 until songsArray.length()) {
                            val songId = songsArray.getString(j)
                            if (!existingSongIds.contains(songId)) {
                                playlistDao.addSongToPlaylist(
                                    PlaylistSongCrossRef(playlistId = targetPlaylistId, songId = songId, orderIndex = nextIndex++)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Restore Listening History
            if (root.has("listeningHistory") && listeningHistoryDao != null) {
                val historyArray = root.getJSONArray("listeningHistory")
                val historyEntities = mutableListOf<ListeningHistoryEntity>()
                for (i in 0 until historyArray.length()) {
                    val hObj = historyArray.getJSONObject(i)
                    historyEntities.add(
                        ListeningHistoryEntity(
                            songId = hObj.getString("songId"),
                            playedAt = hObj.getLong("playedAt"),
                            durationListenedMs = hObj.optLong("durationListenedMs", hObj.optLong("durationMs", 0L))
                        )
                    )
                }
                historyEntities.chunked(100).forEach { chunk ->
                    listeningHistoryDao.insertAll(chunk)
                }
            }

            // 5. Restore Time Capsules
            if (root.has("timeCapsules") && timeCapsuleDao != null) {
                val capsuleArray = root.getJSONArray("timeCapsules")
                for (i in 0 until capsuleArray.length()) {
                    val cObj = capsuleArray.getJSONObject(i)
                    val startDate = cObj.getLong("startDate")
                    val periodType = cObj.getString("periodType")

                    if (!timeCapsuleDao.isTimeCapsuleSaved(startDate, periodType)) {
                        timeCapsuleDao.insertTimeCapsule(
                            TimeCapsuleEntity(
                                title = cObj.getString("title"),
                                periodType = periodType,
                                startDate = startDate,
                                endDate = cObj.getLong("endDate"),
                                totalDurationMs = cObj.getLong("totalDurationMs"),
                                totalTracksPlayed = cObj.getInt("totalTracksPlayed"),
                                topSongId = cObj.optString("topSongId", ""),
                                topSongTitle = cObj.optString("topSongTitle", "Unknown Track"),
                                topArtist = cObj.optString("topArtist", "Unknown Artist"),
                                topAlbum = cObj.optString("topAlbum", "Unknown Album"),
                                artworkUri = cObj.optString("artworkUri").takeIf { it.isNotEmpty() },
                                recapJson = cObj.optString("recapJson", "{}")
                            )
                        )
                    }
                }
            }

            // 6. Restore Audio Settings
            if (root.has("audioSettings") && userPreferences != null) {
                val audioObj = root.getJSONObject("audioSettings")
                var currentState = userPreferences.audioEffectsFlow.first()

                if (audioObj.has("balance")) {
                    val bal = audioObj.getDouble("balance").toFloat()
                    currentState = currentState.copy(balance = BalanceSettings(bal))
                }

                if (audioObj.has("replayGain")) {
                    val rgObj = audioObj.getJSONObject("replayGain")
                    val mode = try { ReplayGainMode.valueOf(rgObj.getString("mode")) } catch (_: Exception) { ReplayGainMode.OFF }
                    val preamp = rgObj.optDouble("preampGainDb", 0.0).toFloat()
                    currentState = currentState.copy(replayGain = ReplayGainSettings(mode = mode, preampGainDb = preamp))
                }

                if (audioObj.has("playback")) {
                    val pbObj = audioObj.getJSONObject("playback")
                    val gapless = pbObj.optBoolean("gaplessEnabled", true)
                    val crossfade = pbObj.optBoolean("crossfadeEnabled", false)
                    val duration = pbObj.optInt("crossfadeDurationSeconds", 3)
                    currentState = currentState.copy(
                        playback = PlaybackSettings(
                            gaplessEnabled = gapless,
                            crossfadeEnabled = crossfade,
                            crossfadeDurationSeconds = duration
                        )
                    )
                }

                if (audioObj.has("equalizer")) {
                    val eqObj = audioObj.getJSONObject("equalizer")
                    val enabled = eqObj.optBoolean("enabled", false)
                    val preset = try { EqualizerPreset.valueOf(eqObj.getString("preset")) } catch (_: Exception) { EqualizerPreset.FLAT }
                    val preamp = eqObj.optDouble("preampGainDb", 0.0).toFloat()
                    val autoHeadroom = eqObj.optBoolean("autoHeadroomEnabled", true)
                    
                    val bandsList = mutableListOf<EqualizerBand>()
                    if (eqObj.has("bands")) {
                        val bandsArray = eqObj.getJSONArray("bands")
                        for (b in 0 until bandsArray.length()) {
                            val bObj = bandsArray.getJSONObject(b)
                            bandsList.add(
                                EqualizerBand(
                                    index = bObj.getInt("index"),
                                    centerFreqHz = bObj.getInt("freq"),
                                    gainMb = (bObj.getDouble("gain") * 100).toInt()
                                )
                            )
                        }
                    }
                    currentState = currentState.copy(
                        equalizer = EqualizerSettings(
                            enabled = enabled,
                            preset = preset,
                            bands = if (bandsList.isNotEmpty()) bandsList else EqualizerSettings.defaultBands(),
                            preampGainDb = preamp,
                            autoHeadroomEnabled = autoHeadroom
                        )
                    )
                }

                userPreferences.saveAudioEffects(currentState)
            }

            // 7. Restore Folder Exclusions & Music Folders
            if (root.has("folderExclusions") && userPreferences != null) {
                val exclArray = root.getJSONArray("folderExclusions")
                for (i in 0 until exclArray.length()) {
                    val item = exclArray.get(i)
                    if (item is JSONObject) {
                        userPreferences.addExcludedFolder(item.getString("path"), item.optString("name", "Excluded"))
                    } else if (item is String) {
                        userPreferences.addExcludedFolder(item, "Excluded")
                    }
                }
            }
            if (root.has("musicFolders") && musicFolderDao != null) {
                val fArray = root.getJSONArray("musicFolders")
                for (i in 0 until fArray.length()) {
                    val fObj = fArray.getJSONObject(i)
                    musicFolderDao.insertFolder(
                        MusicFolderEntity(
                            uriString = fObj.getString("uriString"),
                            displayName = fObj.getString("name")
                        )
                    )
                }
            }

            true
        } catch (e: Exception) {
            android.util.Log.e("AuraBackupManager", "Error restoring backup", e)
            false
        }
    }

    suspend fun exportToFile(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val json = createBackupJson()
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun importFromFile(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val json = context.contentResolver.openInputStream(uri)?.use { stream ->
                BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).readText()
            } ?: return@withContext false
            restoreBackup(json)
        } catch (_: Exception) {
            false
        }
    }
}
