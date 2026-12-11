package com.example.aura.ui.components

import android.media.MediaScannerConnection
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.FolderOff
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Queue
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import coil.request.ImageRequest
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
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongContextMenuBottomSheet(
    song: Song,
    playlists: List<Playlist> = emptyList(),
    onDismiss: () -> Unit,
    onPlay: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToQueue: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: (Playlist) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onHideSong: (() -> Unit)? = null,
    onHideFolder: ((folderPath: String) -> Unit)? = null,
    onHideSimilar: ((pattern: String) -> Unit)? = null,
    onDeleteSong: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showTrackInfo by remember { mutableStateOf(false) }
    var showMetadataEditor by remember { mutableStateOf(false) }
    var showPlaylistPicker by remember { mutableStateOf(false) }
    var showHideDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val currentAccent = LocalAuraAccent.current

    if (showTrackInfo) {
        TrackInfoDialog(song = song, onDismiss = { showTrackInfo = false })
    }

    if (showMetadataEditor) {
        MetadataEditorBottomSheet(
            song = song,
            onDismiss = {
                showMetadataEditor = false
                onDismiss()
            },
            onSaveMetadata = { meta ->
                val db = com.example.aura.data.local.database.AuraDatabase.getInstance(context)
                val editor = com.example.aura.data.metadata.MetadataEditor(context, db.songDao())
                editor.editMetadata(song.id, meta)
            }
        )
    }

    if (showPlaylistPicker) {
        PlaylistSelectionDialog(
            song = song,
            playlists = playlists,
            onSelectPlaylist = {
                onAddToPlaylist(it)
                showPlaylistPicker = false
                onDismiss()
            },
            onCreatePlaylist = {
                onCreatePlaylist(it)
                showPlaylistPicker = false
                onDismiss()
            },
            onDismiss = { showPlaylistPicker = false }
        )
    }

    if (showHideDialog) {
        HideFromLibraryDialog(
            song = song,
            onDismiss = {
                showHideDialog = false
                onDismiss()
            },
            onHideSong = {
                onHideSong?.invoke()
                showHideDialog = false
                onDismiss()
            },
            onHideFolder = { folder ->
                onHideFolder?.invoke(folder)
                showHideDialog = false
                onDismiss()
            },
            onHideSimilar = { pattern ->
                onHideSimilar?.invoke(pattern)
                showHideDialog = false
                onDismiss()
            }
        )
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = null,
                        tint = Color(0xFFFF5252),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Delete from Device?",
                        color = AuraTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                }
            },
            text = {
                Text(
                    text = "Are you sure you want to permanently delete \"${song.title}\"? The file will be erased from storage.",
                    color = AuraTextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmDialog = false
                        onDismiss()
                        if (onDeleteSong != null) {
                            onDeleteSong()
                        } else {
                            coroutineScope.launch(Dispatchers.IO) {
                                deleteSongFromDevice(context, song)
                            }
                        }
                        Toast.makeText(context, "Deleted \"${song.title}\"", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF5252),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("Cancel", color = AuraTextSecondary)
                }
            },
            containerColor = AuraSurfaceBlack,
            shape = RoundedCornerShape(20.dp)
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AuraSurfaceBlack,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .width(38.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            // Song Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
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
                            iconSize = 24.dp
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        color = AuraTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${song.artist} • ${song.album}",
                        color = AuraTextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    if (song.isLossless) {
                        Text(
                            text = "FLAC • LOSSLESS",
                            color = Color(0xFF34D399),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = AuraGlassBorderDefault)
            Spacer(modifier = Modifier.height(8.dp))

            // Action Items
            ContextMenuItem(
                icon = Icons.Default.PlayArrow,
                title = "Play Now",
                onClick = {
                    onPlay()
                    onDismiss()
                }
            )

            ContextMenuItem(
                icon = Icons.AutoMirrored.Filled.PlaylistAdd,
                title = "Play Next",
                onClick = {
                    onPlayNext()
                    onDismiss()
                }
            )

            ContextMenuItem(
                icon = Icons.Default.Queue,
                title = "Add to Queue",
                onClick = {
                    onAddToQueue()
                    onDismiss()
                }
            )

            ContextMenuItem(
                icon = Icons.AutoMirrored.Filled.QueueMusic,
                title = "Add to Playlist",
                onClick = {
                    showPlaylistPicker = true
                }
            )

            ContextMenuItem(
                icon = if (song.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                title = if (song.isFavorite) "Remove from Favorites" else "Add to Favorites",
                tint = if (song.isFavorite) currentAccent else AuraTextSecondary,
                onClick = {
                    onToggleFavorite()
                    onDismiss()
                }
            )

            ContextMenuItem(
                icon = Icons.Default.Info,
                title = "Song Information",
                onClick = {
                    showTrackInfo = true
                }
            )

            ContextMenuItem(
                icon = Icons.Default.Edit,
                title = "Edit Tags & Metadata",
                onClick = {
                    showMetadataEditor = true
                }
            )

            ContextMenuItem(
                icon = Icons.Default.Share,
                title = "Share Music Card",
                onClick = {
                    coroutineScope.launch {
                        com.example.aura.ui.moments.MomentCardBitmapRenderer.renderAndShareTrackCard(context, song)
                    }
                    onDismiss()
                }
            )

            ContextMenuItem(
                icon = Icons.Default.VisibilityOff,
                title = "Hide from Library",
                tint = AuraTextTertiary,
                onClick = {
                    showHideDialog = true
                }
            )

            ContextMenuItem(
                icon = Icons.Default.DeleteOutline,
                title = "Delete Song from Device",
                tint = Color(0xFFFF5252),
                onClick = {
                    showDeleteConfirmDialog = true
                }
            )
        }
    }
}

/**
 * Removes a song permanently: deletes the file, room record, media store entry,
 * and downloaded queue entry if applicable.
 */
suspend fun deleteSongFromDevice(context: android.content.Context, song: Song) {
    val filePath = song.filePath
    if (!filePath.isNullOrBlank()) {
        try {
            val file = File(filePath)
            if (file.exists()) {
                file.delete()
            }
        } catch (e: Exception) {
            android.util.Log.e("SongContextMenu", "Failed to delete file: $filePath", e)
        }

        try {
            MediaScannerConnection.scanFile(context, arrayOf(filePath), null, null)
        } catch (_: Exception) {}
    }

    try {
        val db = com.example.aura.data.local.database.AuraDatabase.getInstance(context)
        db.songDao().deleteSongById(song.id)
        if (!filePath.isNullOrBlank()) {
            val fileUri = android.net.Uri.fromFile(File(filePath)).toString()
            db.songDao().deleteSongsByUriPrefix(fileUri)
        }
    } catch (e: Exception) {
        android.util.Log.e("SongContextMenu", "Failed to delete from Room", e)
    }

    try {
        com.example.aura.data.download.AuraDownloadEngine.getInstance(context).deleteDownloadedSong(song.id)
    } catch (_: Exception) {}
}

@Composable
fun HideFromLibraryDialog(
    song: Song,
    onDismiss: () -> Unit,
    onHideSong: () -> Unit,
    onHideFolder: (String) -> Unit,
    onHideSimilar: (String) -> Unit
) {
    val folderPath = remember(song.filePath) {
        song.filePath?.let { File(it).parent }
    }
    val folderDisplayName = remember(folderPath) {
        if (!folderPath.isNullOrBlank()) File(folderPath).name.ifBlank { folderPath } else "Current Folder"
    }

    val suggestedPattern = remember(song.title, song.filePath) {
        val name = song.filePath?.let { File(it).nameWithoutExtension } ?: song.title
        when {
            name.startsWith("AUD-", ignoreCase = true) -> "AUD-*"
            name.startsWith("VID-", ignoreCase = true) -> "VID-*"
            name.startsWith("WhatsApp", ignoreCase = true) -> "WhatsApp*"
            name.startsWith("Recording", ignoreCase = true) -> "Recording*"
            name.startsWith("Voice", ignoreCase = true) -> "Voice*"
            name.contains("-") -> name.substringBefore("-").trim() + "*"
            name.contains("_") -> name.substringBefore("_").trim() + "*"
            else -> name.take(12) + "*"
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(AuraSurfaceBlack)
                .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(24.dp))
                .padding(22.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.VisibilityOff,
                            contentDescription = "Hide from Library",
                            tint = LocalAuraAccent.current,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Hide from Library",
                            color = AuraTextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = AuraTextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Hidden items won't appear in VINOR. Files remain untouched on device storage and can be restored anytime in Settings.",
                    color = AuraTextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Option 1: Hide this song
                HideOptionCard(
                    icon = Icons.Default.MusicNote,
                    title = "Hide this song",
                    subtitle = "Only hides \"${song.title}\"",
                    onClick = onHideSong
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Option 2: Hide this folder
                if (!folderPath.isNullOrBlank()) {
                    HideOptionCard(
                        icon = Icons.Default.FolderOff,
                        title = "Hide this folder",
                        subtitle = "Hides all tracks in \"$folderDisplayName\"",
                        onClick = { onHideFolder(folderPath) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // Option 3: Hide similar files
                HideOptionCard(
                    icon = Icons.Default.FilterAlt,
                    title = "Hide similar files",
                    subtitle = "Hides tracks matching \"$suggestedPattern\"",
                    onClick = { onHideSimilar(suggestedPattern) }
                )
            }
        }
    }
}

@Composable
private fun HideOptionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val currentAccent = LocalAuraAccent.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AuraGlassSurfaceDefault)
            .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(14.dp))
            .auraPressable(pressedScale = 0.98f, onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = currentAccent,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = AuraTextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                color = AuraTextSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ContextMenuItem(
    icon: ImageVector,
    title: String,
    tint: Color = AuraTextSecondary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Transparent)
            .auraPressable(pressedScale = 0.98f, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            color = if (tint == Color(0xFFFF5252)) Color(0xFFFF5252) else AuraTextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
