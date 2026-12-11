package com.example.aura.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import com.example.aura.domain.model.SmartPlaylist
import com.example.aura.domain.model.SmartPlaylistType
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.platform.LocalContext
import com.example.aura.ui.components.SongMultiSelectionSheet
import com.example.aura.domain.model.Album
import com.example.aura.domain.model.Artist
import com.example.aura.domain.model.FolderGroup
import com.example.aura.domain.model.Playlist
import com.example.aura.domain.model.Song
import com.example.aura.theme.AuraDeepBlack
import com.example.aura.theme.AuraElevated1
import com.example.aura.theme.AuraGlassBorderDefault
import com.example.aura.theme.AuraGlassHighlightDefault
import com.example.aura.theme.AuraGlassSurfaceDefault
import com.example.aura.theme.AuraSoftBlack
import com.example.aura.theme.AuraSurfaceBlack
import com.example.aura.theme.AuraTextDisabled
import com.example.aura.theme.AuraTextPrimary
import com.example.aura.theme.AuraTextSecondary
import com.example.aura.theme.AuraTextTertiary
import com.example.aura.theme.LocalAuraAccent
import com.example.aura.theme.auraPressable
import com.example.aura.ui.components.AuraAnimatedFavoriteButton
import com.example.aura.ui.components.AuraFallbackArtwork
import com.example.aura.ui.components.AuraGlassPillButton
import com.example.aura.ui.components.SongContextMenuBottomSheet

@Composable
fun AlbumDetailScreen(
    album: Album,
    songs: List<Song>,
    playlists: List<Playlist> = emptyList(),
    onBack: () -> Unit,
    onSongClick: (Song) -> Unit,
    onPlayAll: (List<Song>) -> Unit,
    onShuffleAll: (List<Song>) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onAddToPlaylist: (Playlist, Song) -> Unit,
    onCreatePlaylist: (String, Song) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentAccent = LocalAuraAccent.current
    var menuSong by remember { mutableStateOf<Song?>(null) }

    if (menuSong != null) {
        val s = menuSong!!
        SongContextMenuBottomSheet(
            song = s,
            playlists = playlists,
            onDismiss = { menuSong = null },
            onPlay = { onSongClick(s) },
            onPlayNext = { /* Managed by caller or viewmodel */ },
            onAddToQueue = { /* Managed by caller */ },
            onToggleFavorite = { onToggleFavorite(s) },
            onAddToPlaylist = { onAddToPlaylist(it, s) },
            onCreatePlaylist = { onCreatePlaylist(it, s) }
        )
    }

    val totalDurationMs = songs.sumOf { it.durationMs }
    val formattedTotalDuration = formatTotalDuration(totalDurationMs)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AuraDeepBlack),
        contentPadding = PaddingValues(bottom = 120.dp)
    ) {
        // Hero Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
                    .background(AuraElevated1)
            ) {
                if (album.artworkUri != null) {
                    AsyncImage(
                        model = album.artworkUri,
                        contentDescription = album.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    AuraFallbackArtwork(
                        modifier = Modifier.fillMaxSize(),
                        cornerRadius = 0.dp,
                        iconSize = 72.dp
                    )
                }

                // Cinematic gradient scrim overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.50f),
                                    Color.Transparent,
                                    AuraDeepBlack.copy(alpha = 0.70f),
                                    AuraDeepBlack
                                )
                            )
                        )
                )

                // Translucent Glass Back Button
                AuraGlassPillButton(
                    onClick = onBack,
                    size = 40.dp,
                    modifier = Modifier
                        .padding(start = 20.dp, top = 20.dp)
                        .align(Alignment.TopStart)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = AuraTextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Title & Details at Bottom
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "ALBUM",
                        color = AuraTextTertiary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = album.title,
                        color = AuraTextPrimary,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.6).sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${album.artist} • ${songs.size} songs • $formattedTotalDuration" +
                                (album.year?.let { " • $it" } ?: ""),
                        color = AuraTextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        // Action Buttons: Play & Shuffle Glass Capsules
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Play Accent Button
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(currentAccent)
                        .clickable { if (songs.isNotEmpty()) onPlayAll(songs) },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Play", tint = AuraDeepBlack, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Play All", color = AuraDeepBlack, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                // Shuffle Glass Button
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(AuraGlassSurfaceDefault)
                        .border(1.dp, AuraGlassBorderDefault, CircleShape)
                        .clickable { if (songs.isNotEmpty()) onShuffleAll(songs) },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Shuffle, contentDescription = "Shuffle", tint = currentAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Shuffle", color = AuraTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Song List
        itemsIndexed(songs, key = { _, s -> s.id }) { index, song ->
            DetailSongRow(
                index = index + 1,
                song = song,
                onSongClick = { onSongClick(song) },
                onMenuClick = { menuSong = song },
                onToggleFavorite = { onToggleFavorite(song) }
            )
        }
    }
}

@Composable
fun ArtistDetailScreen(
    artist: Artist,
    songs: List<Song>,
    albums: List<Album>,
    playlists: List<Playlist> = emptyList(),
    onBack: () -> Unit,
    onAlbumClick: (Album) -> Unit,
    onSongClick: (Song) -> Unit,
    onPlayAll: (List<Song>) -> Unit,
    onShuffleAll: (List<Song>) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onAddToPlaylist: (Playlist, Song) -> Unit,
    onCreatePlaylist: (String, Song) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentAccent = LocalAuraAccent.current
    var menuSong by remember { mutableStateOf<Song?>(null) }

    if (menuSong != null) {
        val s = menuSong!!
        SongContextMenuBottomSheet(
            song = s,
            playlists = playlists,
            onDismiss = { menuSong = null },
            onPlay = { onSongClick(s) },
            onPlayNext = {},
            onAddToQueue = {},
            onToggleFavorite = { onToggleFavorite(s) },
            onAddToPlaylist = { onAddToPlaylist(it, s) },
            onCreatePlaylist = { onCreatePlaylist(it, s) }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AuraDeepBlack),
        contentPadding = PaddingValues(bottom = 120.dp)
    ) {
        // Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(AuraElevated1)
            ) {
                if (artist.artworkUri != null) {
                    AsyncImage(
                        model = artist.artworkUri,
                        contentDescription = artist.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = AuraTextTertiary,
                            modifier = Modifier.size(80.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.45f),
                                    Color.Transparent,
                                    AuraDeepBlack.copy(alpha = 0.70f),
                                    AuraDeepBlack
                                )
                            )
                        )
                )

                AuraGlassPillButton(
                    onClick = onBack,
                    size = 40.dp,
                    modifier = Modifier
                        .padding(start = 20.dp, top = 20.dp)
                        .align(Alignment.TopStart)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = AuraTextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "ARTIST",
                        color = AuraTextTertiary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = artist.name,
                        color = AuraTextPrimary,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.8).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${albums.size} albums • ${songs.size} tracks",
                        color = AuraTextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }

        // Play / Shuffle Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(currentAccent)
                        .clickable { if (songs.isNotEmpty()) onPlayAll(songs) },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Play", tint = AuraDeepBlack, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Play All", color = AuraDeepBlack, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(AuraGlassSurfaceDefault)
                        .border(1.dp, AuraGlassBorderDefault, CircleShape)
                        .clickable { if (songs.isNotEmpty()) onShuffleAll(songs) },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Shuffle, contentDescription = "Shuffle", tint = currentAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Shuffle", color = AuraTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Albums Carousel
        if (albums.isNotEmpty()) {
            item {
                Text(
                    text = "Albums (${albums.size})",
                    color = AuraTextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 8.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(albums, key = { it.id }) { album ->
                        Column(
                            modifier = Modifier
                                .width(128.dp)
                                .auraPressable(pressedScale = 0.96f) { onAlbumClick(album) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(128.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(AuraSurfaceBlack)
                                    .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(16.dp))
                            ) {
                                if (album.artworkUri != null) {
                                    AsyncImage(
                                        model = album.artworkUri,
                                        contentDescription = album.title,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Icon(imageVector = Icons.Default.Album, contentDescription = null, tint = AuraTextTertiary, modifier = Modifier.size(36.dp))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = album.title,
                                color = AuraTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${album.trackCount} tracks",
                                color = AuraTextSecondary,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Songs Header
        item {
            Text(
                text = "Songs (${songs.size})",
                color = AuraTextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 8.dp)
            )
        }

        itemsIndexed(songs, key = { _, s -> s.id }) { index, song ->
            DetailSongRow(
                index = index + 1,
                song = song,
                onSongClick = { onSongClick(song) },
                onMenuClick = { menuSong = song },
                onToggleFavorite = { onToggleFavorite(song) }
            )
        }
    }
}

@Composable
fun FolderDetailScreen(
    folder: FolderGroup,
    songs: List<Song>,
    playlists: List<Playlist> = emptyList(),
    onBack: () -> Unit,
    onSongClick: (Song) -> Unit,
    onPlayAll: (List<Song>) -> Unit,
    onShuffleAll: (List<Song>) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onAddToPlaylist: (Playlist, Song) -> Unit,
    onCreatePlaylist: (String, Song) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentAccent = LocalAuraAccent.current
    var menuSong by remember { mutableStateOf<Song?>(null) }

    if (menuSong != null) {
        val s = menuSong!!
        SongContextMenuBottomSheet(
            song = s,
            playlists = playlists,
            onDismiss = { menuSong = null },
            onPlay = { onSongClick(s) },
            onPlayNext = {},
            onAddToQueue = {},
            onToggleFavorite = { onToggleFavorite(s) },
            onAddToPlaylist = { onAddToPlaylist(it, s) },
            onCreatePlaylist = { onCreatePlaylist(it, s) }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AuraDeepBlack),
        contentPadding = PaddingValues(bottom = 120.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AuraGlassPillButton(
                    onClick = onBack,
                    size = 40.dp
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AuraTextPrimary, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "FOLDER",
                        color = AuraTextTertiary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.8.sp
                    )
                    Text(text = folder.displayName, color = AuraTextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(text = "${songs.size} tracks", color = AuraTextSecondary, fontSize = 12.sp)
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(currentAccent)
                        .clickable { if (songs.isNotEmpty()) onPlayAll(songs) },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Play", tint = AuraDeepBlack, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Play All", color = AuraDeepBlack, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(AuraGlassSurfaceDefault)
                        .border(1.dp, AuraGlassBorderDefault, CircleShape)
                        .clickable { if (songs.isNotEmpty()) onShuffleAll(songs) },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Shuffle, contentDescription = "Shuffle", tint = currentAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Shuffle", color = AuraTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        itemsIndexed(songs, key = { _, s -> s.id }) { index, song ->
            DetailSongRow(
                index = index + 1,
                song = song,
                onSongClick = { onSongClick(song) },
                onMenuClick = { menuSong = song },
                onToggleFavorite = { onToggleFavorite(song) }
            )
        }
    }
}

@Composable
fun PlaylistDetailScreen(
    playlist: Playlist,
    songs: List<Song>,
    playlists: List<Playlist> = emptyList(),
    allLibrarySongs: List<Song> = emptyList(),
    onBack: () -> Unit,
    onDeletePlaylist: () -> Unit,
    onSongClick: (Song) -> Unit,
    onPlayAll: (List<Song>) -> Unit,
    onShuffleAll: (List<Song>) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    onRemoveSong: (Song) -> Unit,
    onMoveSong: (fromIndex: Int, toIndex: Int) -> Unit,
    onAddSongsToPlaylist: (List<Song>) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val currentAccent = LocalAuraAccent.current
    val context = LocalContext.current
    var menuSong by remember { mutableStateOf<Song?>(null) }
    var showAddSongsSheet by remember { mutableStateOf(false) }

    if (showAddSongsSheet) {
        SongMultiSelectionSheet(
            title = "Add to \"${playlist.name}\"",
            allSongs = allLibrarySongs,
            initiallySelectedIds = songs.map { it.id }.toSet(),
            onDismiss = { showAddSongsSheet = false },
            onConfirmSelection = { chosen ->
                val existingIds = songs.map { it.id }.toSet()
                val newlyAdded = chosen.filterNot { existingIds.contains(it.id) }
                if (newlyAdded.isNotEmpty()) {
                    onAddSongsToPlaylist(newlyAdded)
                }
                showAddSongsSheet = false
            }
        )
    }

    if (menuSong != null) {
        val s = menuSong!!
        SongContextMenuBottomSheet(
            song = s,
            playlists = playlists,
            onDismiss = { menuSong = null },
            onPlay = { onSongClick(s) },
            onPlayNext = {},
            onAddToQueue = {},
            onToggleFavorite = { onToggleFavorite(s) },
            onAddToPlaylist = {},
            onCreatePlaylist = {},
            onDeleteSong = {
                onRemoveSong(s)
                menuSong = null
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AuraDeepBlack),
        contentPadding = PaddingValues(bottom = 120.dp)
    ) {
        // Top Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AuraGlassPillButton(
                    onClick = onBack,
                    size = 40.dp
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AuraTextPrimary, modifier = Modifier.size(20.dp))
                }
                AuraGlassPillButton(
                    onClick = onDeletePlaylist,
                    size = 40.dp
                ) {
                    Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = "Delete Playlist", tint = AuraTextTertiary, modifier = Modifier.size(18.dp))
                }
            }
        }

        // Playlist Title Info
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                Text(
                    text = "PLAYLIST",
                    color = AuraTextTertiary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = playlist.name,
                    color = AuraTextPrimary,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.8).sp
                )
                val totalDuration = formatTotalDuration(songs.sumOf { it.durationMs })
                Text(
                    text = "${songs.size} tracks • $totalDuration",
                    color = AuraTextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Actions: Play / Shuffle / Add Songs
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Play All
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clip(CircleShape)
                        .background(currentAccent)
                        .clickable { if (songs.isNotEmpty()) onPlayAll(songs) },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Play", tint = AuraDeepBlack, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Play All", color = AuraDeepBlack, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                // Shuffle
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clip(CircleShape)
                        .background(AuraGlassSurfaceDefault)
                        .border(1.dp, AuraGlassBorderDefault, CircleShape)
                        .clickable { if (songs.isNotEmpty()) onShuffleAll(songs) },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Shuffle, contentDescription = "Shuffle", tint = currentAccent, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Shuffle", color = AuraTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }

                // Add Songs
                Row(
                    modifier = Modifier
                        .weight(1.1f)
                        .height(46.dp)
                        .clip(CircleShape)
                        .background(AuraGlassSurfaceDefault)
                        .border(1.dp, AuraGlassBorderDefault, CircleShape)
                        .clickable { showAddSongsSheet = true },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Songs", tint = currentAccent, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Add Songs", color = AuraTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (songs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 32.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(AuraSurfaceBlack)
                        .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(20.dp))
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(currentAccent.copy(alpha = 0.12f))
                                .border(1.dp, currentAccent.copy(alpha = 0.3f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.AutoMirrored.Filled.QueueMusic, contentDescription = null, tint = currentAccent, modifier = Modifier.size(28.dp))
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(text = "Empty Playlist", color = AuraTextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Start adding tracks from your library", color = AuraTextSecondary, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(18.dp))
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(currentAccent)
                                .auraPressable { showAddSongsSheet = true }
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "+ Add Songs Now", color = AuraDeepBlack, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Playlist Songs with Reordering and Delete controls
        itemsIndexed(songs, key = { _, s -> s.id }) { index, song ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 3.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .auraPressable(pressedScale = 0.985f) { onSongClick(song) }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${index + 1}",
                    color = AuraTextTertiary,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.width(28.dp)
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AuraSurfaceBlack)
                        .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (song.artworkUri != null) {
                        val req = remember(song.artworkUri) {
                            ImageRequest.Builder(context)
                                .data(song.artworkUri)
                                .size(144, 144)
                                .crossfade(false)
                                .build()
                        }
                        AsyncImage(
                            model = req,
                            contentDescription = song.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(imageVector = Icons.Default.Headphones, contentDescription = null, tint = AuraTextTertiary, modifier = Modifier.size(22.dp))
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = song.title, color = AuraTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(text = "${song.artist} • ${song.formattedDuration}", color = AuraTextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                // Reorder Buttons
                if (index > 0) {
                    IconButton(
                        onClick = { onMoveSong(index, index - 1) },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(imageVector = Icons.Default.KeyboardArrowUp, contentDescription = "Move Up", tint = AuraTextTertiary, modifier = Modifier.size(18.dp))
                    }
                }
                if (index < songs.size - 1) {
                    IconButton(
                        onClick = { onMoveSong(index, index + 1) },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(imageVector = Icons.Default.KeyboardArrowDown, contentDescription = "Move Down", tint = AuraTextTertiary, modifier = Modifier.size(18.dp))
                    }
                }

                // Remove from Playlist Button
                IconButton(
                    onClick = { onRemoveSong(song) },
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = "Remove", tint = AuraTextTertiary, modifier = Modifier.size(17.dp))
                }

                IconButton(
                    onClick = { menuSong = song },
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(imageVector = Icons.Default.MoreVert, contentDescription = "Options", tint = AuraTextTertiary, modifier = Modifier.size(17.dp))
                }
            }
        }
    }
}

@Composable
private fun DetailSongRow(
    index: Int,
    song: Song,
    onSongClick: () -> Unit,
    onMenuClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val currentAccent = LocalAuraAccent.current
    val context = LocalContext.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 3.dp)
            .clip(RoundedCornerShape(14.dp))
            .auraPressable(pressedScale = 0.985f, onClick = onSongClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$index",
            color = AuraTextTertiary,
            fontSize = 12.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.width(28.dp)
        )

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(AuraSurfaceBlack)
                .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (song.artworkUri != null) {
                val req = remember(song.artworkUri) {
                    ImageRequest.Builder(context)
                        .data(song.artworkUri)
                        .size(144, 144)
                        .crossfade(false)
                        .build()
                }
                AsyncImage(
                    model = req,
                    contentDescription = song.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                AuraFallbackArtwork(
                    modifier = Modifier.fillMaxSize(),
                    cornerRadius = 12.dp,
                    iconSize = 22.dp
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(text = song.title, color = AuraTextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (song.isLossless) {
                    Text(
                        text = "FLAC",
                        color = Color(0xFF34D399),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFF34D399).copy(alpha = 0.12f))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(text = "${song.artist} • ${song.formattedDuration}", color = AuraTextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        AuraAnimatedFavoriteButton(
            isFavorite = song.isFavorite,
            onClick = onToggleFavorite,
            size = 34.dp,
            iconSize = 18.dp
        )

        IconButton(
            onClick = onMenuClick,
            modifier = Modifier.size(34.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "Options",
                tint = AuraTextTertiary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

private fun formatTotalDuration(durationMs: Long): String {
    val totalSeconds = durationMs / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    return if (hours > 0) {
        "${hours}h ${minutes}m"
    } else {
        "${minutes}m"
    }
}

@Composable
fun SmartPlaylistDetailScreen(
    smartPlaylist: SmartPlaylist,
    playlists: List<Playlist> = emptyList(),
    onBack: () -> Unit,
    onSongClick: (Song) -> Unit,
    onPlayAll: (List<Song>) -> Unit,
    onShuffleAll: (List<Song>) -> Unit,
    onToggleFavorite: (Song) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentAccent = LocalAuraAccent.current
    val context = LocalContext.current
    var menuSong by remember { mutableStateOf<Song?>(null) }

    if (menuSong != null) {
        val s = menuSong!!
        SongContextMenuBottomSheet(
            song = s,
            playlists = playlists,
            onDismiss = { menuSong = null },
            onPlay = { onSongClick(s) },
            onPlayNext = {},
            onAddToQueue = {},
            onToggleFavorite = { onToggleFavorite(s) },
            onAddToPlaylist = {},
            onCreatePlaylist = {},
            onDeleteSong = {
                menuSong = null
            }
        )
    }

    val typeIcon = when (smartPlaylist.type) {
        SmartPlaylistType.MOST_PLAYED -> Icons.Default.TrendingUp
        SmartPlaylistType.RECENTLY_PLAYED -> Icons.Default.History
        SmartPlaylistType.RECENTLY_ADDED -> Icons.Default.Schedule
        SmartPlaylistType.NEVER_PLAYED -> Icons.Default.MusicOff
        SmartPlaylistType.FREQUENTLY_SKIPPED -> Icons.Default.SkipNext
        SmartPlaylistType.RANDOM_MIX -> Icons.Default.Shuffle
        SmartPlaylistType.RECENTLY_DISCOVERED -> Icons.Default.AutoAwesome
        SmartPlaylistType.FAVORITES -> Icons.Default.Favorite
        SmartPlaylistType.HIGH_QUALITY -> Icons.Default.HighQuality
    }

    val totalDurationMs = remember(smartPlaylist.songs) {
        smartPlaylist.songs.sumOf { it.durationMs }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AuraDeepBlack),
        contentPadding = PaddingValues(bottom = 120.dp)
    ) {
        // Top Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(AuraSurfaceBlack)
                        .border(1.dp, AuraGlassBorderDefault, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = AuraTextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = "Smart Playlist",
                    color = AuraTextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.size(40.dp))
            }
        }

        // Header Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(AuraSurfaceBlack)
                        .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(26.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(currentAccent.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = typeIcon,
                            contentDescription = null,
                            tint = currentAccent,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = smartPlaylist.type.displayName,
                    color = AuraTextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = smartPlaylist.type.description,
                    color = AuraTextSecondary,
                    fontSize = 13.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "${smartPlaylist.trackCount} tracks • ${formatTotalDuration(totalDurationMs)}",
                    color = currentAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (smartPlaylist.songs.isNotEmpty()) currentAccent else AuraSurfaceBlack)
                            .then(
                                if (smartPlaylist.songs.isNotEmpty()) {
                                    Modifier.auraPressable { onPlayAll(smartPlaylist.songs) }
                                } else {
                                    Modifier.border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(16.dp))
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = if (smartPlaylist.songs.isNotEmpty()) AuraDeepBlack else AuraTextTertiary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Play All",
                                color = if (smartPlaylist.songs.isNotEmpty()) AuraDeepBlack else AuraTextTertiary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(AuraSurfaceBlack)
                            .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(16.dp))
                            .then(
                                if (smartPlaylist.songs.isNotEmpty()) {
                                    Modifier.auraPressable { onShuffleAll(smartPlaylist.songs) }
                                } else Modifier
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Shuffle,
                                contentDescription = null,
                                tint = if (smartPlaylist.songs.isNotEmpty()) AuraTextPrimary else AuraTextTertiary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Shuffle",
                                color = if (smartPlaylist.songs.isNotEmpty()) AuraTextPrimary else AuraTextTertiary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Empty state or Track List
        if (smartPlaylist.songs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 24.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(AuraSurfaceBlack)
                        .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(20.dp))
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = typeIcon,
                            contentDescription = null,
                            tint = AuraTextTertiary,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No Tracks Found",
                            color = AuraTextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tracks matching this smart criteria will automatically appear here as you listen.",
                            color = AuraTextSecondary,
                            fontSize = 12.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        } else {
            itemsIndexed(smartPlaylist.songs, key = { _, song -> song.id }) { index, song ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 2.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .auraPressable(pressedScale = 0.985f) { onSongClick(song) }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${index + 1}",
                        color = AuraTextTertiary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.width(26.dp)
                    )

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AuraSurfaceBlack),
                        contentAlignment = Alignment.Center
                    ) {
                        if (song.artworkUri != null) {
                            val req = remember(song.artworkUri) {
                                ImageRequest.Builder(context)
                                    .data(song.artworkUri)
                                    .size(132, 132)
                                    .crossfade(false)
                                    .build()
                            }
                            AsyncImage(
                                model = req,
                                contentDescription = song.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            AuraFallbackArtwork(
                                modifier = Modifier.fillMaxSize(),
                                cornerRadius = 10.dp,
                                iconSize = 18.dp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = song.title,
                            color = AuraTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${song.artist} • ${song.formattedDuration}",
                            color = AuraTextSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    AuraAnimatedFavoriteButton(
                        isFavorite = song.isFavorite,
                        onClick = { onToggleFavorite(song) },
                        size = 32.dp,
                        iconSize = 16.dp
                    )

                    IconButton(
                        onClick = { menuSong = song },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Options",
                            tint = AuraTextTertiary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
