package com.example.aura.ui.library

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOff
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aura.domain.model.Playlist
import com.example.aura.domain.model.Song
import com.example.aura.theme.AuraDeepBlack
import com.example.aura.theme.AuraGlassBorderDefault
import com.example.aura.theme.AuraGlassSurfaceDefault
import com.example.aura.theme.AuraSurfaceBlack
import com.example.aura.theme.AuraTextPrimary
import com.example.aura.theme.AuraTextSecondary
import com.example.aura.theme.AuraTextTertiary
import com.example.aura.theme.LocalAuraAccent
import com.example.aura.theme.auraPressable
import com.example.aura.ui.components.PlaylistSelectionDialog
import com.example.aura.ui.components.SongContextMenuBottomSheet
import java.io.File

data class SubfolderItem(
    val name: String,
    val fullPath: String,
    val trackCount: Int,
    val directTrackCount: Int
)

/**
 * Advanced hierarchical folder browser for AURA.
 * Conforms to Phase 2 Feature 2.
 *
 * Capabilities:
 * - True nested folder and subfolder navigation.
 * - Interactive breadcrumbs & parent directory traversal.
 * - Accurate track counts per subfolder.
 * - Play / Shuffle entire folder hierarchy.
 * - Add folder to playlists.
 * - Exclude folder from library with immediate UI update.
 * - Zero duplicate scanning — uses canonical library identity.
 */
@Composable
fun FolderBrowserScreen(
    allSongs: List<Song>,
    initialPath: String? = null,
    playlists: List<Playlist> = emptyList(),
    onBack: () -> Unit,
    onSongClick: (Song) -> Unit,
    onPlayAll: (List<Song>) -> Unit,
    onShuffleAll: (List<Song>) -> Unit,
    onAddToPlaylist: (Playlist, Song) -> Unit,
    onCreatePlaylist: (String, Song) -> Unit,
    onExcludeFolder: (String) -> Unit
) {
    val currentAccent = LocalAuraAccent.current

    // Group songs by parent directory
    val songsByDirectory = remember(allSongs) {
        allSongs.filter { !it.filePath.isNullOrBlank() }.groupBy {
            File(it.filePath!!).parent ?: ""
        }
    }

    // Determine common root path or starting directory
    val defaultRoot = remember(allSongs) {
        val paths = allSongs.mapNotNull { it.filePath?.let { p -> File(p).parent } }.distinct()
        if (paths.isEmpty()) "" else {
            // Find common prefix if any, or shortest path
            paths.minByOrNull { it.length } ?: paths.first()
        }
    }

    var currentPath by remember { mutableStateOf(initialPath ?: defaultRoot) }
    var menuSong by remember { mutableStateOf<Song?>(null) }
    var showExcludeDialog by remember { mutableStateOf(false) }
    var showPlaylistPickerForFolder by remember { mutableStateOf(false) }

    // Intercept back button to navigate up before exiting
    val canGoUp = remember(currentPath, defaultRoot) {
        currentPath.isNotBlank() && currentPath != defaultRoot && File(currentPath).parent != null
    }

    BackHandler(enabled = canGoUp) {
        val parent = File(currentPath).parent
        if (parent != null && songsByDirectory.keys.any { it.startsWith(parent) }) {
            currentPath = parent
        } else {
            onBack()
        }
    }

    // Direct songs in this folder
    val directSongs = remember(currentPath, allSongs) {
        allSongs.filter { it.filePath?.let { p -> File(p).parent == currentPath } == true }
    }

    // All songs in this folder and any subfolders
    val allRecursiveSongs = remember(currentPath, allSongs) {
        allSongs.filter { it.filePath?.startsWith(currentPath) == true }
    }

    // Subfolders directly inside currentPath
    val subfolders = remember(currentPath, songsByDirectory) {
        val directSubfolders = mutableMapOf<String, SubfolderItem>()
        for ((dirPath, songsInDir) in songsByDirectory) {
            if (dirPath.startsWith(currentPath) && dirPath != currentPath) {
                val rel = dirPath.removePrefix(currentPath).trimStart(File.separatorChar)
                val directChildName = rel.substringBefore(File.separatorChar)
                val fullChildPath = if (currentPath.endsWith(File.separator)) "$currentPath$directChildName" else "$currentPath${File.separator}$directChildName"

                val existing = directSubfolders[fullChildPath]
                val prevCount = existing?.trackCount ?: 0
                val directCount = if (dirPath == fullChildPath) songsInDir.size else (existing?.directTrackCount ?: 0)
                directSubfolders[fullChildPath] = SubfolderItem(
                    name = directChildName,
                    fullPath = fullChildPath,
                    trackCount = prevCount + songsInDir.size,
                    directTrackCount = directCount
                )
            }
        }
        directSubfolders.values.sortedBy { it.name.lowercase() }
    }

    // Context menu sheet for songs
    if (menuSong != null) {
        val s = menuSong!!
        SongContextMenuBottomSheet(
            song = s,
            playlists = playlists,
            onDismiss = { menuSong = null },
            onPlay = { onSongClick(s) },
            onPlayNext = {},
            onAddToQueue = {},
            onToggleFavorite = {},
            onAddToPlaylist = { onAddToPlaylist(it, s) },
            onCreatePlaylist = { onCreatePlaylist(it, s) }
        )
    }

    // Folder Playlist Picker Dialog
    if (showPlaylistPickerForFolder && allRecursiveSongs.isNotEmpty()) {
        PlaylistSelectionDialog(
            song = allRecursiveSongs.first(),
            playlists = playlists,
            onSelectPlaylist = { pl ->
                allRecursiveSongs.forEach { s -> onAddToPlaylist(pl, s) }
                showPlaylistPickerForFolder = false
            },
            onCreatePlaylist = { name ->
                onCreatePlaylist(name, allRecursiveSongs.first())
                showPlaylistPickerForFolder = false
            },
            onDismiss = { showPlaylistPickerForFolder = false }
        )
    }

    // Exclude Folder Confirmation Dialog
    if (showExcludeDialog) {
        val folderName = File(currentPath).name.ifBlank { currentPath }
        AlertDialog(
            onDismissRequest = { showExcludeDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.FolderOff,
                        contentDescription = null,
                        tint = Color(0xFFFF5252),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Exclude Folder?",
                        color = AuraTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                }
            },
            text = {
                Text(
                    text = "Are you sure you want to exclude \"$folderName\" and its subfolders? Its tracks will be hidden from your library.",
                    color = AuraTextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExcludeDialog = false
                        onExcludeFolder(currentPath)
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF5252),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Exclude", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExcludeDialog = false }) {
                    Text("Cancel", color = AuraTextSecondary)
                }
            },
            containerColor = AuraSurfaceBlack,
            shape = RoundedCornerShape(20.dp)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AuraDeepBlack)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 120.dp)
        ) {
            // Top Navigation & Action Header
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    if (canGoUp) {
                                        val parent = File(currentPath).parent
                                        if (parent != null) currentPath = parent else onBack()
                                    } else {
                                        onBack()
                                    }
                                },
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(AuraGlassSurfaceDefault)
                                    .border(1.dp, AuraGlassBorderDefault, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = AuraTextPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "FOLDER EXPLORER",
                                    color = AuraTextTertiary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp
                                )
                                Text(
                                    text = File(currentPath).name.ifBlank { "Root Storage" },
                                    color = AuraTextPrimary,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Exclude Folder Button
                        IconButton(
                            onClick = { showExcludeDialog = true },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(AuraGlassSurfaceDefault)
                                .border(1.dp, AuraGlassBorderDefault, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderOff,
                                contentDescription = "Exclude Folder",
                                tint = AuraTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Interactive Breadcrumbs Bar
                    val pathSegments = remember(currentPath) {
                        val segs = mutableListOf<Pair<String, String>>()
                        var curr = File(currentPath)
                        while (curr.parent != null) {
                            segs.add(0, Pair(curr.name.ifBlank { curr.path }, curr.absolutePath))
                            curr = curr.parentFile ?: break
                        }
                        segs
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        pathSegments.forEachIndexed { index, (name, fullP) ->
                            Text(
                                text = name,
                                color = if (index == pathSegments.lastIndex) currentAccent else AuraTextSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (index == pathSegments.lastIndex) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { currentPath = fullP }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                            if (index < pathSegments.lastIndex) {
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = AuraTextTertiary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Play / Shuffle / Add To Playlist Action Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Play All Button
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(currentAccent)
                                .auraPressable {
                                    if (allRecursiveSongs.isNotEmpty()) onPlayAll(allRecursiveSongs)
                                }
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play Folder",
                                tint = AuraDeepBlack,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Play (${allRecursiveSongs.size})",
                                color = AuraDeepBlack,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Shuffle Button
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AuraGlassSurfaceDefault)
                                .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(12.dp))
                                .auraPressable {
                                    if (allRecursiveSongs.isNotEmpty()) onShuffleAll(allRecursiveSongs)
                                }
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shuffle,
                                contentDescription = "Shuffle",
                                tint = currentAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Shuffle",
                                color = AuraTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // Add to Playlist Button
                        IconButton(
                            onClick = { showPlaylistPickerForFolder = true },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AuraGlassSurfaceDefault)
                                .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(12.dp))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.PlaylistAdd,
                                contentDescription = "Add Folder to Playlist",
                                tint = AuraTextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Subfolders Section
            if (subfolders.isNotEmpty()) {
                item {
                    Text(
                        text = "Subfolders (${subfolders.size})",
                        color = AuraTextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }

                items(subfolders, key = { it.fullPath }) { subfolder ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 3.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(AuraGlassSurfaceDefault)
                            .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(14.dp))
                            .auraPressable { currentPath = subfolder.fullPath }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(currentAccent.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = null,
                                tint = currentAccent,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = subfolder.name,
                                color = AuraTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${subfolder.trackCount} tracks" + if (subfolder.directTrackCount > 0 && subfolder.directTrackCount != subfolder.trackCount) " (${subfolder.directTrackCount} direct)" else "",
                                color = AuraTextSecondary,
                                fontSize = 11.sp
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = AuraTextTertiary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(
                        color = AuraGlassBorderDefault,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            // Direct Tracks Section
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tracks in this folder (${directSongs.size})",
                        color = AuraTextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (directSongs.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (subfolders.isNotEmpty()) "No direct audio files in this folder (see subfolders above)" else "Folder is empty",
                            color = AuraTextTertiary,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(directSongs, key = { it.id }) { song ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 2.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .auraPressable { onSongClick(song) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = song.title,
                                color = AuraTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${song.artist} • ${song.formattedDuration}" + (song.codec?.let { " • $it" } ?: ""),
                                color = AuraTextSecondary,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = { menuSong = song },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MoreVert,
                                contentDescription = "Options",
                                tint = AuraTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

