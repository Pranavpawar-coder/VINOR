package com.example.aura.data.audio

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.session.CommandButton
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaSession
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import androidx.media3.common.MediaMetadata
import com.google.common.collect.ImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import android.net.Uri
import com.example.aura.MainActivity
import com.example.aura.R
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture

import android.content.Context
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import com.example.aura.data.audio.dsp.AuraAudioProcessor

/**
 * Dedicated AndroidX Media3 Playback & Android Auto Service.
 *
 * Architecture:
 * AuraAudioService : MediaLibraryService
 *       ↓
 *   ExoPlayer (owned by Service)
 *       ↓
 *   AuraAudioProcessor (BaseAudioProcessor in AudioSink chain)
 *       ↓
 *   AuraHardwareEffectsManager (Native Equalizer, BassBoost, Virtualizer, Reverb, Loudness)
 *       ↓
 *  MediaLibrarySession (Compatible with Android Auto & Android Automotive OS)
 *
 * Communicates with the UI exclusively through MediaController.
 * Ensures reliable background audio playback, audio focus handling,
 * headset unplug pause (becoming noisy), wake lock, notification player,
 * and lock screen controls.
 */
class AuraAudioService : MediaLibraryService() {

    private var exoPlayer: ExoPlayer? = null
    private var mediaLibrarySession: MediaLibrarySession? = null

    companion object {
        const val CHANNEL_ID = "aura_audio_channel"
        const val NOTIFICATION_ID = 2001

        @Volatile
        var activePlayer: ExoPlayer? = null
            private set

        @Volatile
        var audioProcessor: AuraAudioProcessor? = null
            private set

        @Volatile
        var hardwareEffectsManager: AuraHardwareEffectsManager? = null
            private set
    }

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()

        // 1. Initialize DSP AudioProcessor & Hardware Effects Manager
        val processor = AuraAudioProcessor()
        audioProcessor = processor

        val effectsManager = AuraHardwareEffectsManager(this)
        hardwareEffectsManager = effectsManager

        // 2. Initialize ExoPlayer with AudioProcessor plugged into AudioSink
        val renderersFactory = object : DefaultRenderersFactory(this) {
            override fun buildAudioSink(
                context: Context,
                enableFloatOutput: Boolean,
                enableAudioTrackPlaybackParams: Boolean
            ): AudioSink? {
                return DefaultAudioSink.Builder(context)
                    .setAudioProcessors(arrayOf(processor))
                    .setEnableFloatOutput(enableFloatOutput)
                    .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
                    .build()
            }
        }.apply {
            setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER)
            setEnableDecoderFallback(true)
        }
        val extractorsFactory = DefaultExtractorsFactory().apply {
            setConstantBitrateSeekingEnabled(true)
        }

        val player = ExoPlayer.Builder(this, renderersFactory)
            .setMediaSourceFactory(DefaultMediaSourceFactory(this, extractorsFactory))
            .build().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                        .setUsage(C.USAGE_MEDIA)
                        .build(),
                    /* handleAudioFocus= */ true
                )
                // Keep CPU awake during playback to ensure continuous playback when locked
                setWakeMode(C.WAKE_MODE_LOCAL)
                // Pause playback automatically when headphones or Bluetooth disconnect
                setHandleAudioBecomingNoisy(true)
            }

        // Attach AudioSessionId listener for native effects
        player.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                effectsManager.attachSession(audioSessionId, com.example.aura.domain.model.audio.AudioEffectsState())
            }
        })

        this.exoPlayer = player
        activePlayer = player

        // 2. Build Activity Intent for Notification & Lock Screen Tap
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        // 3. Configure MediaLibrarySession.Callback for standard media actions & Android Auto browsing
        val libraryCallback = object : MediaLibrarySession.Callback {
            override fun onMediaButtonEvent(
                session: MediaSession,
                controllerInfo: MediaSession.ControllerInfo,
                intent: Intent
            ): Boolean {
                return super.onMediaButtonEvent(session, controllerInfo, intent)
            }

            override fun onPlaybackResumption(
                mediaSession: MediaSession,
                controller: MediaSession.ControllerInfo
            ): ListenableFuture<MediaSession.MediaItemsWithStartPosition> {
                val currentItem = exoPlayer?.currentMediaItem
                val currentPos = exoPlayer?.currentPosition ?: 0L
                return if (currentItem != null) {
                    Futures.immediateFuture(
                        MediaSession.MediaItemsWithStartPosition(
                            listOf(currentItem),
                            0,
                            currentPos
                        )
                    )
                } else {
                    super.onPlaybackResumption(mediaSession, controller)
                }
            }

            // Android Auto Root Node
            override fun onGetLibraryRoot(
                session: MediaLibrarySession,
                browser: MediaSession.ControllerInfo,
                params: MediaLibraryService.LibraryParams?
            ): ListenableFuture<LibraryResult<MediaItem>> {
                val rootItem = MediaItem.Builder()
                    .setMediaId("aura_root")
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setIsBrowsable(true)
                            .setIsPlayable(false)
                            .setTitle("VINOR Music")
                            .build()
                    )
                    .build()
                return Futures.immediateFuture(LibraryResult.ofItem(rootItem, params))
            }

            // Android Auto Hierarchical Browsing
            override fun onGetChildren(
                session: MediaLibrarySession,
                browser: MediaSession.ControllerInfo,
                parentId: String,
                page: Int,
                pageSize: Int,
                params: MediaLibraryService.LibraryParams?
            ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> {
                val items = mutableListOf<MediaItem>()

                when (parentId) {
                    "aura_root" -> {
                        items.add(buildCategoryItem("aura_songs", "All Songs"))
                        items.add(buildCategoryItem("aura_favorites", "Favorites"))
                        items.add(buildCategoryItem("aura_recent", "Recently Played"))
                    }
                    "aura_songs" -> {
                        try {
                            val db = com.example.aura.data.local.database.AuraDatabase.getInstance(this@AuraAudioService)
                            val songs = kotlinx.coroutines.runBlocking(Dispatchers.IO) {
                                db.songDao().getAllSongsSync()
                            }
                            for (s in songs.take(100)) {
                                items.add(buildPlayableMediaItem(s))
                            }
                        } catch (_: Exception) {}
                    }
                    "aura_favorites" -> {
                        try {
                            val db = com.example.aura.data.local.database.AuraDatabase.getInstance(this@AuraAudioService)
                            val favSongs = kotlinx.coroutines.runBlocking(Dispatchers.IO) {
                                val favIds = db.favoriteDao().getFavoriteSongIds().first()
                                db.songDao().getSongsByIds(favIds)
                            }
                            for (s in favSongs.take(100)) {
                                items.add(buildPlayableMediaItem(s))
                            }
                        } catch (_: Exception) {}
                    }
                    "aura_recent" -> {
                        try {
                            val db = com.example.aura.data.local.database.AuraDatabase.getInstance(this@AuraAudioService)
                            val recentSongs = kotlinx.coroutines.runBlocking(Dispatchers.IO) {
                                val recents = db.recentlyPlayedDao().getRecentlyPlayed().first()
                                db.songDao().getSongsByIds(recents.map { it.songId })
                            }
                            for (s in recentSongs.take(100)) {
                                items.add(buildPlayableMediaItem(s))
                            }
                        } catch (_: Exception) {}
                    }
                }

                return Futures.immediateFuture(LibraryResult.ofItemList(ImmutableList.copyOf(items), params))
            }

            override fun onGetItem(
                session: MediaLibrarySession,
                browser: MediaSession.ControllerInfo,
                mediaId: String
            ): ListenableFuture<LibraryResult<MediaItem>> {
                return try {
                    val db = com.example.aura.data.local.database.AuraDatabase.getInstance(this@AuraAudioService)
                    val song = kotlinx.coroutines.runBlocking(Dispatchers.IO) {
                        db.songDao().getSongById(mediaId)
                    }
                    if (song != null) {
                        Futures.immediateFuture(LibraryResult.ofItem(buildPlayableMediaItem(song), null))
                    } else {
                        Futures.immediateFuture(LibraryResult.ofError(SessionResult.RESULT_ERROR_BAD_VALUE))
                    }
                } catch (_: Exception) {
                    Futures.immediateFuture(LibraryResult.ofError(SessionResult.RESULT_ERROR_UNKNOWN))
                }
            }

            override fun onAddMediaItems(
                mediaSession: MediaSession,
                controller: MediaSession.ControllerInfo,
                mediaItems: MutableList<MediaItem>
            ): ListenableFuture<MutableList<MediaItem>> {
                val updatedItems = mediaItems.map { item ->
                    if (item.localConfiguration != null) {
                        item
                    } else {
                        val db = com.example.aura.data.local.database.AuraDatabase.getInstance(this@AuraAudioService)
                        val song = kotlinx.coroutines.runBlocking(Dispatchers.IO) {
                            db.songDao().getSongById(item.mediaId)
                        }
                        if (song != null) {
                            buildPlayableMediaItem(song)
                        } else {
                            item
                        }
                    }
                }.toMutableList()
                return Futures.immediateFuture(updatedItems)
            }
        }

        // 4. Create MediaLibrarySession
        mediaLibrarySession = MediaLibrarySession.Builder(this, player, libraryCallback)
            .setSessionActivity(pendingIntent)
            .build()

        // 5. Setup Official Android Media Notification Provider
        val notificationProvider = DefaultMediaNotificationProvider.Builder(this)
            .setChannelId(CHANNEL_ID)
            .setChannelName(R.string.notification_channel_name)
            .setNotificationId(NOTIFICATION_ID)
            .build()
        setMediaNotificationProvider(notificationProvider)
    }

    private fun buildCategoryItem(id: String, title: String): MediaItem {
        return MediaItem.Builder()
            .setMediaId(id)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setIsBrowsable(true)
                    .setIsPlayable(false)
                    .setTitle(title)
                    .build()
            )
            .build()
    }

    private fun buildPlayableMediaItem(song: com.example.aura.data.local.entity.SongEntity): MediaItem {
        val metadata = MediaMetadata.Builder()
            .setTitle(song.title)
            .setArtist(song.artist)
            .setAlbumTitle(song.album)
            .setArtworkUri(song.artworkUri?.let { Uri.parse(it) })
            .setIsBrowsable(false)
            .setIsPlayable(true)
            .build()

        val builder = MediaItem.Builder()
            .setMediaId(song.id)
            .setUri(Uri.parse(song.mediaUri))
            .setMediaMetadata(metadata)

        if (song.isCueTrack) {
            val clipping = MediaItem.ClippingConfiguration.Builder()
                .setStartPositionMs(song.startOffsetMs)
            if (song.endOffsetMs != null && song.endOffsetMs > song.startOffsetMs) {
                clipping.setEndPositionMs(song.endOffsetMs)
            }
            builder.setClippingConfiguration(clipping.build())
        }
        return builder.build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = getString(R.string.notification_channel_name)
            val descriptionText = getString(R.string.notification_channel_description)
            val channel = NotificationChannel(
                CHANNEL_ID,
                name,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = descriptionText
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? {
        return mediaLibrarySession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaLibrarySession?.player
        // If music is actively playing, keep background service alive
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0 || player.playbackState == Player.STATE_ENDED) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        activePlayer = null
        hardwareEffectsManager?.release()
        hardwareEffectsManager = null
        audioProcessor = null
        mediaLibrarySession?.run {
            player.release()
            release()
            mediaLibrarySession = null
        }
        exoPlayer = null
        com.example.aura.widget.AuraWidgetManager.updateAllWidgets(this, com.example.aura.domain.model.PlaybackState())
        super.onDestroy()
    }
}
