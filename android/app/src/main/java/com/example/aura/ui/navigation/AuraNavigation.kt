package com.example.aura.ui.navigation

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import com.example.aura.theme.AuraMotion
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.example.aura.ui.audiofx.AudioEffectsScreen
import com.example.aura.ui.cloud.CloudDownloaderScreen
import com.example.aura.ui.components.AuraHeader
import com.example.aura.ui.components.LiquidGlassNavBar
import com.example.aura.ui.components.MiniPlayer
import com.example.aura.ui.home.HomeScreen
import com.example.aura.ui.library.LibraryScreen
import com.example.aura.ui.nowplaying.NowPlayingScreen
import com.example.aura.ui.search.SearchScreen
import com.example.aura.ui.settings.SettingsScreen
import com.example.aura.ui.stats.StatisticsScreen
import com.example.aura.ui.viewmodel.CloudDownloaderViewModel
import com.example.aura.ui.viewmodel.LibraryViewModel
import com.example.aura.ui.viewmodel.PlayerViewModel
import androidx.compose.foundation.border
import androidx.compose.material.icons.filled.CloudDownload
import com.example.aura.theme.AuraDeepBlack
import com.example.aura.theme.AuraGlassBorderDefault
import com.example.aura.theme.AuraGlassSurfaceDefault
import com.example.aura.theme.AuraOnPrimary
import com.example.aura.theme.AuraOnSurface
import com.example.aura.theme.AuraOnSurfaceVariant
import com.example.aura.theme.AuraPrimary
import com.example.aura.theme.AuraSoftBlack
import com.example.aura.theme.AuraSurface
import com.example.aura.theme.AuraSurfaceBlack
import com.example.aura.theme.AuraSurfaceContainerHigh
import com.example.aura.theme.AuraTextDisabled
import com.example.aura.theme.AuraTextPrimary
import com.example.aura.theme.AuraTextSecondary
import com.example.aura.theme.AuraTextTertiary

import androidx.activity.compose.BackHandler

sealed class AuraScreen(val route: String, val title: String, val icon: ImageVector) {
    object Home : AuraScreen("home", "Home", Icons.Default.Home)
    object Library : AuraScreen("library", "Library", Icons.Default.LibraryMusic)
    object Cloud : AuraScreen("cloud", "Lossless", Icons.Default.CloudDownload)
    object Search : AuraScreen("search", "Search", Icons.Default.Search)
    object Playlists : AuraScreen("playlists", "Playlists", Icons.AutoMirrored.Filled.QueueMusic)
    object Favorites : AuraScreen("favorites", "Favorites", Icons.Default.Favorite)
    object Settings : AuraScreen("settings", "Settings", Icons.Default.Tune)
}

@Composable
fun AuraApp(
    playerViewModel: PlayerViewModel,
    libraryViewModel: LibraryViewModel,
    cloudDownloaderViewModel: CloudDownloaderViewModel? = null,
    userPreferences: com.example.aura.data.local.UserPreferences? = null,
    momentsViewModel: com.example.aura.ui.moments.MomentsViewModel? = null,
    modifier: Modifier = Modifier
) {
    var currentTab by remember { mutableStateOf<AuraScreen>(AuraScreen.Home) }
    var showStatisticsScreen by remember { mutableStateOf(false) }

    val homeListState = rememberLazyListState()
    val libraryListState = rememberLazyListState()
    val playlistsListState = rememberLazyListState()
    val favoritesListState = rememberLazyListState()
    val searchListState = rememberLazyListState()
    val settingsListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val activeAccent = com.example.aura.theme.LocalAuraAccent.current
    val lyricsSettings by (userPreferences?.lyricsDisplayFlow ?: kotlinx.coroutines.flow.flowOf(com.example.aura.domain.model.settings.LyricsDisplaySettings()))
        .collectAsState(initial = com.example.aura.domain.model.settings.LyricsDisplaySettings())

    val playerState by playerViewModel.playerState.collectAsState()
    val playbackState by playerViewModel.playbackState.collectAsState()
    val queueState by playerViewModel.queueState.collectAsState()
    val lyricsState by playerViewModel.lyricsState.collectAsState()
    val effectsState by playerViewModel.audioEffectsState.collectAsState()

    val requestedTab by playerViewModel.requestedTab.collectAsState()
    LaunchedEffect(requestedTab) {
        when (requestedTab) {
            "home" -> {
                currentTab = AuraScreen.Home
                playerViewModel.collapseToMiniPlayer()
                playerViewModel.clearRequestedTab()
            }
            "library" -> {
                currentTab = AuraScreen.Library
                playerViewModel.collapseToMiniPlayer()
                playerViewModel.clearRequestedTab()
            }
        }
    }
    val isAudioEffectsOpen by playerViewModel.isAudioEffectsOpen.collectAsState()
    val sleepTimerSettings by playerViewModel.sleepTimerSettings.collectAsState()

    val songs by libraryViewModel.songs.collectAsState()
    val artists by libraryViewModel.artists.collectAsState()
    val albums by libraryViewModel.albums.collectAsState()
    val genres by libraryViewModel.genres.collectAsState()
    val folderGroups by libraryViewModel.folderGroups.collectAsState()
    val favorites by libraryViewModel.favorites.collectAsState()
    val recentlyPlayed by libraryViewModel.recentlyPlayed.collectAsState()
    val mostPlayed by libraryViewModel.mostPlayed.collectAsState()
    val recentlyAdded by libraryViewModel.recentlyAdded.collectAsState()
    val playlists by libraryViewModel.playlists.collectAsState()
    val smartPlaylists by libraryViewModel.smartPlaylists.collectAsState()
    val selectedPlaylistSongs by libraryViewModel.selectedPlaylistSongs.collectAsState()
    val searchResults by libraryViewModel.searchResults.collectAsState()
    val globalSearchResults by libraryViewModel.globalSearchResults.collectAsState()
    val searchQuery by libraryViewModel.searchQuery.collectAsState()
    val isScanning by libraryViewModel.isScanning.collectAsState()
    val sortOrder by libraryViewModel.sortOrder.collectAsState()
    val musicFolders by libraryViewModel.musicFolders.collectAsState()

    // Back Navigation hierarchy to ensure Back button never unexpectedly closes the app
    BackHandler(enabled = isAudioEffectsOpen) {
        playerViewModel.closeAudioEffects()
    }

    BackHandler(enabled = showStatisticsScreen && !isAudioEffectsOpen) {
        showStatisticsScreen = false
    }

    BackHandler(enabled = playerState.isFullPlayerOpen && !isAudioEffectsOpen && !showStatisticsScreen) {
        playerViewModel.collapseToMiniPlayer()
    }

    BackHandler(enabled = currentTab == AuraScreen.Settings && !playerState.isFullPlayerOpen && !isAudioEffectsOpen && !showStatisticsScreen) {
        currentTab = AuraScreen.Home
    }

    BackHandler(enabled = currentTab != AuraScreen.Home && !playerState.isFullPlayerOpen && !isAudioEffectsOpen && !showStatisticsScreen) {
        currentTab = AuraScreen.Home
    }

    // Permission handling
    val context = androidx.compose.ui.platform.LocalContext.current
    val audioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    val permissionsToRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(
            Manifest.permission.READ_MEDIA_AUDIO,
            Manifest.permission.POST_NOTIFICATIONS
        )
    } else {
        arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }

    var hasPermission by remember {
        mutableStateOf(
            androidx.core.content.ContextCompat.checkSelfPermission(context, audioPermission) == android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val granted = results[audioPermission] == true
        hasPermission = granted
        if (granted) {
            libraryViewModel.scanMusic()
        }
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            libraryViewModel.scanMusic()
        } else {
            launcher.launch(permissionsToRequest)
        }
    }

    val currentAppearance = com.example.aura.theme.LocalAuraAppearance.current
    val currentBgStyle = currentAppearance.backgroundStyle
    val currentSong = playbackState.currentSong
    var ambientPalette by remember { mutableStateOf(com.example.aura.theme.ArtworkPalette()) }
    LaunchedEffect(currentSong?.artworkUri) {
        if (currentSong?.artworkUri != null) {
            ambientPalette = com.example.aura.theme.ArtworkColorExtractor.extractColors(context, currentSong.artworkUri)
        }
    }
    val ambientColor by animateColorAsState(
        targetValue = if (currentSong != null) ambientPalette.accent.copy(alpha = 0.12f) else activeAccent.copy(alpha = 0.06f),
        animationSpec = tween(500),
        label = "ambient_bg"
    )

    val auraColors = com.example.aura.theme.LocalAuraColors.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(auraColors.deepBlack)
                if (!playerState.isFullPlayerOpen) {
                    when (currentBgStyle) {
                        "Adaptive Gradient" -> {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    listOf(
                                        ambientColor,
                                        Color.Transparent,
                                        ambientColor.copy(alpha = ambientColor.alpha * 0.5f)
                                    )
                                )
                            )
                        }
                        "Minimal Dark" -> {
                            drawRect(
                                brush = Brush.radialGradient(
                                    listOf(
                                        activeAccent.copy(alpha = 0.04f),
                                        Color.Transparent
                                    )
                                )
                            )
                        }
                    }
                }
            }
    ) {
        Scaffold(
            topBar = {
                AuraHeader(
                    title = currentTab.title,
                    onSettingsClick = {
                        currentTab = AuraScreen.Settings
                    }
                )
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = paddingValues.calculateTopPadding())
            ) {
                if (!hasPermission && songs.isEmpty()) {
                    // Modern Permission Handling Empty State
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(AuraSurfaceBlack)
                                .border(1.dp, AuraGlassBorderDefault, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = activeAccent,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Audio Permission Required",
                            color = AuraTextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "VINOR needs permission to access and play audio files stored on your device.",
                            color = AuraTextSecondary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(activeAccent)
                                .clickable { launcher.launch(permissionsToRequest) }
                                .padding(horizontal = 24.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = "Grant Permission",
                                color = AuraDeepBlack,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = {
                            (fadeIn(animationSpec = tween(220, easing = LinearOutSlowInEasing)) +
                             scaleIn(initialScale = 0.98f, animationSpec = tween(220, easing = LinearOutSlowInEasing)))
                                .togetherWith(
                                    fadeOut(animationSpec = tween(150, easing = FastOutLinearInEasing))
                                )
                        },
                        label = "tab_crossfade"
                    ) { targetScreen ->
                        when (targetScreen) {
                            AuraScreen.Home -> {
                            HomeScreen(
                                songs = songs,
                                recentlyPlayed = recentlyPlayed,
                                recentlyAdded = recentlyAdded,
                                mostPlayed = mostPlayed,
                                favorites = favorites,
                                playlists = playlists,
                                playbackState = playbackState,
                                isScanning = isScanning,
                                onScanMusic = { libraryViewModel.scanMusic() },
                                onSongClick = { playerViewModel.play(it, songs) },
                                onPlayAll = { if (songs.isNotEmpty()) playerViewModel.play(songs.first(), songs) },
                                onToggleFavorite = { playerViewModel.toggleFavorite(it) },
                                onAddToPlaylist = { pl, s -> libraryViewModel.addSongToPlaylist(pl.id, s) },
                                onCreatePlaylist = { name, s -> libraryViewModel.createPlaylist(name, listOf(s)) },
                                onHideSong = { libraryViewModel.hideSong(it) },
                                onHideFolder = { libraryViewModel.hideFolder(it) },
                                onHideSimilar = { libraryViewModel.hideSimilar(it) },
                                listState = homeListState
                            )
                        }
                        AuraScreen.Library -> {
                            LibraryScreen(
                                initialFilter = "Songs",
                                songs = songs,
                                albums = albums,
                                artists = artists,
                                genres = genres,
                                folderGroups = folderGroups,
                                favorites = favorites,
                                playlists = playlists,
                                smartPlaylists = smartPlaylists,
                                playlistSongs = selectedPlaylistSongs,
                                sortOrder = sortOrder,
                                isScanning = isScanning,
                                onRescan = { libraryViewModel.scanMusic() },
                                onSortOrderChanged = { libraryViewModel.setSortOrder(it) },
                                onSongClick = { playerViewModel.play(it, songs) },
                                onPlayAll = { if (it.isNotEmpty()) playerViewModel.play(it.first(), it) },
                                onShuffleAll = {
                                    if (it.isNotEmpty()) {
                                        playerViewModel.play(it.random(), it)
                                        if (!playbackState.isShuffle) playerViewModel.toggleShuffle()
                                    }
                                },
                                onNewPlaylist = { libraryViewModel.createPlaylist("Mix ${playlists.size + 1}") },
                                onDeletePlaylist = { libraryViewModel.deletePlaylist(it) },
                                onReorderPlaylist = { id, ids -> libraryViewModel.reorderPlaylist(id, ids) },
                                onToggleFavorite = { playerViewModel.toggleFavorite(it) },
                                onAddToPlaylist = { pl, s -> libraryViewModel.addSongToPlaylist(pl.id, s) },
                                onCreatePlaylist = { name, s -> libraryViewModel.createPlaylist(name, listOf(s)) },
                                onRemoveSongFromPlaylist = { id, s -> libraryViewModel.removeSongFromPlaylist(id, s) },
                                onAddSongsToPlaylist = { id, sList -> libraryViewModel.addSongsToPlaylist(id, sList) },
                                onCreatePlaylistWithSongs = { name, sList -> libraryViewModel.createPlaylist(name, sList) },
                                onHideSong = { libraryViewModel.hideSong(it) },
                                onHideFolder = { libraryViewModel.hideFolder(it) },
                                onHideSimilar = { libraryViewModel.hideSimilar(it) },
                                listState = libraryListState
                            )
                        }
                        AuraScreen.Playlists -> {
                            LibraryScreen(
                                initialFilter = "Playlists",
                                songs = songs,
                                albums = albums,
                                artists = artists,
                                genres = genres,
                                folderGroups = folderGroups,
                                favorites = favorites,
                                playlists = playlists,
                                smartPlaylists = smartPlaylists,
                                playlistSongs = selectedPlaylistSongs,
                                sortOrder = sortOrder,
                                isScanning = isScanning,
                                onRescan = { libraryViewModel.scanMusic() },
                                onSortOrderChanged = { libraryViewModel.setSortOrder(it) },
                                onSongClick = { playerViewModel.play(it, songs) },
                                onPlayAll = { if (it.isNotEmpty()) playerViewModel.play(it.first(), it) },
                                onShuffleAll = {
                                    if (it.isNotEmpty()) {
                                        playerViewModel.play(it.random(), it)
                                        if (!playbackState.isShuffle) playerViewModel.toggleShuffle()
                                    }
                                },
                                onNewPlaylist = { libraryViewModel.createPlaylist("Playlist ${playlists.size + 1}") },
                                onDeletePlaylist = { libraryViewModel.deletePlaylist(it) },
                                onReorderPlaylist = { id, ids -> libraryViewModel.reorderPlaylist(id, ids) },
                                onToggleFavorite = { playerViewModel.toggleFavorite(it) },
                                onAddToPlaylist = { pl, s -> libraryViewModel.addSongToPlaylist(pl.id, s) },
                                onCreatePlaylist = { name, s -> libraryViewModel.createPlaylist(name, listOf(s)) },
                                onRemoveSongFromPlaylist = { id, s -> libraryViewModel.removeSongFromPlaylist(id, s) },
                                onAddSongsToPlaylist = { id, sList -> libraryViewModel.addSongsToPlaylist(id, sList) },
                                onCreatePlaylistWithSongs = { name, sList -> libraryViewModel.createPlaylist(name, sList) },
                                onHideSong = { libraryViewModel.hideSong(it) },
                                onHideFolder = { libraryViewModel.hideFolder(it) },
                                onHideSimilar = { libraryViewModel.hideSimilar(it) },
                                listState = playlistsListState
                            )
                        }
                        AuraScreen.Favorites -> {
                            LibraryScreen(
                                initialFilter = "Favorites",
                                songs = songs,
                                albums = albums,
                                artists = artists,
                                genres = genres,
                                folderGroups = folderGroups,
                                favorites = favorites,
                                playlists = playlists,
                                smartPlaylists = smartPlaylists,
                                playlistSongs = selectedPlaylistSongs,
                                sortOrder = sortOrder,
                                isScanning = isScanning,
                                onRescan = { libraryViewModel.scanMusic() },
                                onSortOrderChanged = { libraryViewModel.setSortOrder(it) },
                                onSongClick = { playerViewModel.play(it, favorites) },
                                onPlayAll = { if (it.isNotEmpty()) playerViewModel.play(it.first(), it) },
                                onShuffleAll = {
                                    if (it.isNotEmpty()) {
                                        playerViewModel.play(it.random(), it)
                                        if (!playbackState.isShuffle) playerViewModel.toggleShuffle()
                                    }
                                },
                                onNewPlaylist = { libraryViewModel.createPlaylist("Favorites Mix ${playlists.size + 1}") },
                                onDeletePlaylist = { libraryViewModel.deletePlaylist(it) },
                                onReorderPlaylist = { id, ids -> libraryViewModel.reorderPlaylist(id, ids) },
                                onToggleFavorite = { playerViewModel.toggleFavorite(it) },
                                onAddToPlaylist = { pl, s -> libraryViewModel.addSongToPlaylist(pl.id, s) },
                                onCreatePlaylist = { name, s -> libraryViewModel.createPlaylist(name, listOf(s)) },
                                onHideSong = { libraryViewModel.hideSong(it) },
                                onHideFolder = { libraryViewModel.hideFolder(it) },
                                onHideSimilar = { libraryViewModel.hideSimilar(it) },
                                listState = favoritesListState
                            )
                        }
                        AuraScreen.Search -> {
                            SearchScreen(
                                searchQuery = searchQuery,
                                searchResults = globalSearchResults,
                                playlists = playlists,
                                onQueryChange = { libraryViewModel.updateSearchQuery(it) },
                                onClearQuery = { libraryViewModel.clearSearchQuery() },
                                onSongClick = { playerViewModel.play(it, globalSearchResults.songs) },
                                onAlbumClick = { album ->
                                    val albumSongs = songs.filter { it.album.equals(album.title, ignoreCase = true) }
                                    if (albumSongs.isNotEmpty()) playerViewModel.play(albumSongs.first(), albumSongs)
                                },
                                onArtistClick = { artist ->
                                    val artistSongs = songs.filter { it.artist.equals(artist.name, ignoreCase = true) }
                                    if (artistSongs.isNotEmpty()) playerViewModel.play(artistSongs.first(), artistSongs)
                                },
                                onToggleFavorite = { playerViewModel.toggleFavorite(it) },
                                onAddToPlaylist = { pl, s -> libraryViewModel.addSongToPlaylist(pl.id, s) },
                                onCreatePlaylist = { name, s -> libraryViewModel.createPlaylist(name, listOf(s)) },
                                onHideSong = { libraryViewModel.hideSong(it) },
                                onHideFolder = { libraryViewModel.hideFolder(it) },
                                onHideSimilar = { libraryViewModel.hideSimilar(it) },
                                listState = searchListState
                            )
                        }
                        AuraScreen.Cloud -> {
                            if (cloudDownloaderViewModel != null) {
                                CloudDownloaderScreen(
                                    viewModel = cloudDownloaderViewModel,
                                    onPlayDownloadedTrack = { filePath ->
                                        val song = songs.find { it.filePath == filePath }
                                        if (song != null) {
                                            playerViewModel.play(song, songs)
                                        } else {
                                            val f = java.io.File(filePath)
                                            val fileUri = android.net.Uri.fromFile(f).toString()
                                            val directSong = com.example.aura.domain.model.Song(
                                                id = com.example.aura.data.audio.AudioSourceNormalizer.generateStableTrackId("file://${f.absolutePath}"),
                                                sourceUri = "file://${f.absolutePath}",
                                                title = f.nameWithoutExtension.substringAfter(" - ").ifBlank { f.nameWithoutExtension },
                                                artist = f.nameWithoutExtension.substringBefore(" - ").ifBlank { "Unknown Artist" },
                                                album = "Aura Downloads",
                                                durationMs = 0L,
                                                mediaUri = fileUri,
                                                filePath = filePath
                                            )
                                            playerViewModel.play(directSong, listOf(directSong))
                                            libraryViewModel.scanMusic()
                                        }
                                    }
                                )
                            }
                        }
                        AuraScreen.Settings -> {
                            SettingsScreen(
                                folders = musicFolders,
                                userPreferences = userPreferences,
                                playbackDspSettings = effectsState.playback,
                                onUpdatePlaybackSettings = { playerViewModel.setPlaybackSettings(it) },
                                replayGainSettings = effectsState.replayGain,
                                onUpdateReplayGain = { playerViewModel.setReplayGain(it) },
                                balanceSettings = effectsState.balance,
                                onUpdateBalance = { playerViewModel.setBalance(it) },
                                currentPlaybackSpeed = playbackState.playbackSpeed,
                                onUpdatePlaybackSpeed = { playerViewModel.setPlaybackSpeed(it) },
                                onAddFolder = { libraryViewModel.addMusicFolder(it) },
                                onRemoveFolder = { libraryViewModel.removeMusicFolder(it) },
                                onRescanFolder = { libraryViewModel.rescanFolder(it) },
                                onRescanLibrary = { libraryViewModel.scanMusic() },
                                onOpenAudioEffects = { playerViewModel.openAudioEffects() },
                                onExportBackup = { uri, cb -> libraryViewModel.exportBackup(uri, cb) },
                                onImportBackup = { uri, cb -> libraryViewModel.importBackup(uri, cb) },
                                onOpenStats = {
                                    libraryViewModel.loadStatistics()
                                    showStatisticsScreen = true
                                },
                                onAttachLyricsFile = { uri -> playerViewModel.attachManualLyrics(uri) },
                                onRefreshLyrics = { playerViewModel.refreshLyrics() },
                                onClearLyricsForCurrentSong = { playerViewModel.clearLyricsForCurrentSong() },
                                onClearLyricsCache = { playerViewModel.clearLyricsCache() },
                                isScanning = isScanning,
                                listState = settingsListState
                            )
                        }
                    }
                }
            }
        }
    }

        // Liquid Glass Folding Navigation Bar (Section 3.1 & 3.2)
        // Dynamic scroll-driven collapse mechanism
        val activeListState = when (currentTab) {
            AuraScreen.Home -> homeListState
            AuraScreen.Library -> libraryListState
            AuraScreen.Search -> searchListState
            AuraScreen.Playlists -> playlistsListState
            AuraScreen.Favorites -> favoritesListState
            AuraScreen.Settings -> settingsListState
            else -> null
        }
        var isNavCollapsed by remember { mutableStateOf(false) }
        var prevScrollOffset by remember { mutableIntStateOf(0) }
        var prevItemIndex by remember { mutableIntStateOf(0) }

        LaunchedEffect(activeListState) {
            val state = activeListState ?: return@LaunchedEffect
            snapshotFlow {
                Triple(state.firstVisibleItemIndex, state.firstVisibleItemScrollOffset, state.isScrollInProgress)
            }.collect { (currentIndex, currentOffset, isScrollInProgress) ->
                if (isScrollInProgress) {
                    if (currentIndex > prevItemIndex || (currentIndex == prevItemIndex && currentOffset > prevScrollOffset + 14)) {
                        isNavCollapsed = true
                    } else if (currentIndex < prevItemIndex || (currentIndex == prevItemIndex && currentOffset < prevScrollOffset - 14)) {
                        isNavCollapsed = false
                    }
                }
                if (currentIndex == 0 && currentOffset == 0) {
                    isNavCollapsed = false
                }
                prevItemIndex = currentIndex
                prevScrollOffset = currentOffset
            }
        }

        val currentNavTab = when (currentTab) {
            AuraScreen.Home -> "home"
            AuraScreen.Cloud -> "explore"
            AuraScreen.Library -> "library"
            AuraScreen.Search -> "search"
            else -> "home"
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            LiquidGlassNavBar(
                selectedTab = currentNavTab,
                onTabSelect = { tabKey ->
                    when (tabKey) {
                        "home" -> {
                            if (currentTab == AuraScreen.Home) {
                                coroutineScope.launch { homeListState.animateScrollToItem(0) }
                            } else {
                                currentTab = AuraScreen.Home
                            }
                        }
                        "explore" -> {
                            currentTab = AuraScreen.Cloud
                        }
                        "library" -> {
                            if (currentTab == AuraScreen.Library) {
                                coroutineScope.launch { libraryListState.animateScrollToItem(0) }
                            } else {
                                currentTab = AuraScreen.Library
                            }
                        }
                    }
                },
                playbackState = playbackState,
                onPlayPause = { playerViewModel.togglePlayPause() },
                onNext = { playerViewModel.next() },
                onPrevious = { playerViewModel.previous() },
                onOpenFullPlayer = { playerViewModel.openFullPlayer() },
                isCollapsed = isNavCollapsed,
                onSearchClick = {
                    if (currentTab == AuraScreen.Search) {
                        coroutineScope.launch { searchListState.animateScrollToItem(0) }
                    } else {
                        currentTab = AuraScreen.Search
                    }
                },
                positionFlow = playerViewModel.playbackPositionMs
            )
        }

        // Fullscreen Now Playing Overlay with Apple-grade Fluid Slide & Fade Animation
        AnimatedVisibility(
            visible = playerState.isFullPlayerOpen,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = spring(
                    dampingRatio = 0.88f,
                    stiffness = Spring.StiffnessMedium
                )
            ) + fadeIn(
                animationSpec = tween(
                    durationMillis = AuraMotion.DurationQuick,
                    easing = AuraMotion.CinematicEasing
                )
            ),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(
                    durationMillis = 280,
                    easing = AuraMotion.CinematicEasing
                )
            ) + fadeOut(
                animationSpec = tween(
                    durationMillis = 200,
                    easing = FastOutLinearInEasing
                )
            )
        ) {
            NowPlayingScreen(
                playbackState = playbackState,
                queueState = queueState,
                lyricsState = lyricsState,
                playerState = playerState,
                effectsState = effectsState,
                visualizerDataFlow = playerViewModel.visualizerData,
                onSetVisualizerActive = { playerViewModel.setVisualizerActive(it) },
                lyricsSettings = lyricsSettings,
                onPlayPause = { playerViewModel.togglePlayPause() },
                onNext = { playerViewModel.next() },
                onPrevious = { playerViewModel.previous() },
                onSeek = { playerViewModel.seekPercent(it) },
                onSeekTimestamp = { playerViewModel.seekTo(it) },
                onToggleShuffle = { playerViewModel.toggleShuffle() },
                onCycleRepeat = { playerViewModel.cycleRepeat() },
                onToggleFavorite = { playerViewModel.toggleFavorite(it) },
                onDismiss = { playerViewModel.collapseToMiniPlayer() },
                onOpenAudioEffects = { playerViewModel.openAudioEffects() },
                onLyricsOffsetChange = { playerViewModel.setLyricsOffset(it) },
                onPlaySong = { playerViewModel.play(it, queueState.songs) },
                onReorderQueue = { from, to -> playerViewModel.reorderQueue(from, to) },
                onRemoveFromQueue = { playerViewModel.removeFromQueue(it) },
                onClearQueue = { playerViewModel.clearQueue() },
                sleepTimerSettings = sleepTimerSettings,
                onSetSleepTimerMinutes = { mins, fade -> playerViewModel.startSleepTimer(mins, fade) },
                onSetSleepTimerEndOfSong = { fade -> playerViewModel.startSleepTimerEndOfSong(fade) },
                onCancelSleepTimer = { playerViewModel.cancelSleepTimer() },
                onAttachLyricsFile = { uri -> playerViewModel.attachManualLyrics(uri) },
                onRefreshLyrics = { playerViewModel.refreshLyrics() },
                onClearLyricsCache = { playerViewModel.clearLyricsCache() },
                playbackPositionMs = playerViewModel.playbackPositionMs,
                onSetPlaybackSpeed = { playerViewModel.setPlaybackSpeed(it) },
                onSaveQueue = {
                    val name = "Queue - " + java.text.SimpleDateFormat("MMM d, HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
                    libraryViewModel.createPlaylist(name, queueState.songs)
                    android.widget.Toast.makeText(context, "Queue saved to playlists", android.widget.Toast.LENGTH_SHORT).show()
                }
            )
        }

        // Fullscreen Audio Effects Overlay with Spring-Driven Slide & Fade Animation
        AnimatedVisibility(
            visible = isAudioEffectsOpen,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeIn(
                animationSpec = tween(
                    durationMillis = 200,
                    easing = LinearOutSlowInEasing
                )
            ),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = spring(
                    dampingRatio = 0.85f,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeOut(
                animationSpec = tween(
                    durationMillis = 160,
                    easing = FastOutLinearInEasing
                )
            )
        ) {
            AudioEffectsScreen(
                viewModel = playerViewModel,
                onDismiss = { playerViewModel.closeAudioEffects() }
            )
        }

        // Fullscreen Listening Statistics Overlay with Spring Slide Animation
        AnimatedVisibility(
            visible = showStatisticsScreen,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = spring(
                    dampingRatio = 0.85f,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = spring(
                    dampingRatio = 0.85f,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        ) {
            val stats by libraryViewModel.statistics.collectAsState()
            if (stats != null) {
                StatisticsScreen(
                    stats = stats!!,
                    onSongClick = { playerViewModel.play(it, listOf(it)) },
                    onClearHistory = { libraryViewModel.clearStatistics() },
                    onBack = { showStatisticsScreen = false }
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize().background(AuraDeepBlack),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.CircularProgressIndicator(color = activeAccent)
                }
            }
        }
    }
}
