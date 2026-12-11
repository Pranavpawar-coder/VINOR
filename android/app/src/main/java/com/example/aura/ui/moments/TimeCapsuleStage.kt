package com.example.aura.ui.moments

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.example.aura.data.local.entity.TimeCapsuleEntity
import com.example.aura.theme.AuraGlassBorderDefault
import com.example.aura.theme.AuraPrimary
import com.example.aura.theme.AuraTextSecondary
import com.example.aura.theme.AuraTextTertiary
import com.example.aura.ui.components.AuraGlassButton
import com.example.aura.ui.components.AuraGlassPill
import com.example.aura.ui.components.AuraGlassSurface
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TimeCapsuleStage(
    timeCapsules: List<TimeCapsuleEntity>,
    onDeleteCapsule: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var capsuleToDelete by remember { mutableStateOf<TimeCapsuleEntity?>(null) }
    var viewingCapsule by remember { mutableStateOf<TimeCapsuleEntity?>(null) }

    val savedDateFormat = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }

    if (timeCapsules.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.05f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Archive,
                        contentDescription = null,
                        tint = AuraPrimary.copy(alpha = 0.7f),
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Time Capsule is Empty",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Save memorable daily soundtracks or weekly rewinds to preserve them here forever as personal music milestones.",
                    color = AuraTextSecondary,
                    fontSize = 14.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    lineHeight = 20.sp
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Archive,
                    contentDescription = null,
                    tint = AuraPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "SAVED MEMORIES (${timeCapsules.size})",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }

        items(timeCapsules, key = { it.id }) { capsule ->
            AuraGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewingCapsule = capsule },
                shape = RoundedCornerShape(20.dp),
                backgroundColor = Color(0xFF13151F).copy(alpha = 0.85f),
                borderColor = AuraGlassBorderDefault
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AuraGlassPill(
                            backgroundColor = if (capsule.periodType == "WEEKLY") Color(0xFF00E5FF).copy(alpha = 0.15f) else AuraPrimary.copy(alpha = 0.15f),
                            borderColor = if (capsule.periodType == "WEEKLY") Color(0xFF00E5FF).copy(alpha = 0.35f) else AuraPrimary.copy(alpha = 0.35f)
                        ) {
                            Text(
                                text = capsule.periodType,
                                color = if (capsule.periodType == "WEEKLY") Color(0xFF00E5FF) else AuraPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = AuraTextTertiary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Saved ${savedDateFormat.format(Date(capsule.savedAt))}",
                                color = AuraTextTertiary,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            AuraGlassButton(
                                onClick = { capsuleToDelete = capsule },
                                size = 30.dp
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DeleteOutline,
                                    contentDescription = "Delete Capsule",
                                    tint = Color(0xFFFF5252),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = capsule.title,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${capsule.totalTracksPlayed} tracks • ${formatDuration(capsule.totalDurationMs)}",
                        color = AuraTextSecondary,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    capsule.topArtist.takeIf { it.isNotBlank() && it != "Unknown Artist" && it != "None" }?.let { artist ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Featured Artist: $artist",
                            color = AuraPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(48.dp))
        }
    }

    // Delete Confirmation Dialog
    capsuleToDelete?.let { capsule ->
        AlertDialog(
            onDismissRequest = { capsuleToDelete = null },
            title = { Text(text = "Delete Time Capsule?", color = Color.White) },
            text = {
                Text(
                    text = "Are you sure you want to remove \"${capsule.title}\" from your Time Capsule?",
                    color = AuraTextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteCapsule(capsule.id)
                    capsuleToDelete = null
                }) {
                    Text("Delete", color = Color(0xFFFF5252))
                }
            },
            dismissButton = {
                TextButton(onClick = { capsuleToDelete = null }) {
                    Text("Cancel", color = Color.White)
                }
            },
            containerColor = Color(0xFF1E2130)
        )
    }

    // Detail Preview Dialog
    viewingCapsule?.let { capsule ->
        AlertDialog(
            onDismissRequest = { viewingCapsule = null },
            title = {
                Text(
                    text = capsule.title,
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = "${capsule.totalTracksPlayed} tracks • ${formatDuration(capsule.totalDurationMs)}",
                        color = AuraPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Parse JSON payload details if available
                    val json = try { JSONObject(capsule.recapJson) } catch (_: Exception) { null }
                    if (json != null) {
                        if (json.has("mostPlayedTrack")) {
                            Text(
                                text = "Most Played Track: ${json.optString("mostPlayedTrack")}",
                                color = Color.White,
                                fontSize = 13.sp
                            )
                        }
                        if (json.has("favoriteArtist") || json.has("topArtist")) {
                            val art = json.optString("favoriteArtist", json.optString("topArtist", ""))
                            if (art.isNotBlank() && art != "None") {
                                Text(
                                    text = "Top Artist: $art",
                                    color = Color.White,
                                    fontSize = 13.sp
                                )
                            }
                        }
                        if (json.has("mostActiveDay")) {
                            Text(
                                text = "Most Active Day: ${json.optString("mostActiveDay")}",
                                color = Color.White,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewingCapsule = null }) {
                    Text("Close", color = AuraPrimary)
                }
            },
            containerColor = Color(0xFF1E2130)
        )
    }
}

private fun formatDuration(ms: Long): String {
    val totalSec = ms / 1000
    val mins = (totalSec % 3600) / 60
    val hours = totalSec / 3600
    return if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
}

