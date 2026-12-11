package com.example.aura.ui.moments

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aura.theme.AuraGlassBorderDefault
import com.example.aura.theme.AuraPrimary
import com.example.aura.theme.AuraTextSecondary
import com.example.aura.theme.AuraTextTertiary
import com.example.aura.ui.components.AuraGlassButton
import com.example.aura.ui.components.AuraGlassPill
import com.example.aura.ui.components.AuraGlassSurface
import kotlin.math.hypot

@Composable
fun MusicalIdentityStage(
    identity: MusicalIdentity?,
    modifier: Modifier = Modifier
) {
    if (identity == null || identity.totalHistoricalTracks == 0) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.05f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = AuraPrimary.copy(alpha = 0.7f),
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Awaiting Musical Footprint",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "As you listen to songs, VINOR will map your listening constellation and discover your musical identity.",
                    color = AuraTextSecondary,
                    fontSize = 14.sp,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    lineHeight = 20.sp
                )
            }
        }
        return
    }

    var selectedNode by remember { mutableStateOf<ConstellationNode?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Constellation Visualizer Header
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = AuraPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "MUSICAL CONSTELLATION",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }

        // Interactive Constellation Canvas Card
        item {
            AuraGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp),
                shape = RoundedCornerShape(22.dp),
                backgroundColor = Color(0xFF0C0E17).copy(alpha = 0.90f),
                borderColor = AuraGlassBorderDefault
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(identity) {
                                detectTapGestures { tapOffset ->
                                    val w = size.width
                                    val h = size.height
                                    var clicked: ConstellationNode? = null
                                    for (node in identity.constellationNodes) {
                                        val nodeX = node.normalizedX * w
                                        val nodeY = node.normalizedY * h
                                        val dist = hypot(tapOffset.x - nodeX, tapOffset.y - nodeY)
                                        if (dist <= (node.radius + 20f)) {
                                            clicked = node
                                            break
                                        }
                                    }
                                    selectedNode = clicked
                                }
                            }
                    ) {
                        val canvasWidth = size.width
                        val canvasHeight = size.height

                        // 1. Draw Edges
                        for (edge in identity.constellationEdges) {
                            val fromNode = identity.constellationNodes.getOrNull(edge.fromNodeIndex) ?: continue
                            val toNode = identity.constellationNodes.getOrNull(edge.toNodeIndex) ?: continue

                            val startOffset = Offset(fromNode.normalizedX * canvasWidth, fromNode.normalizedY * canvasHeight)
                            val endOffset = Offset(toNode.normalizedX * canvasWidth, toNode.normalizedY * canvasHeight)

                            drawLine(
                                color = Color(fromNode.colorArgb).copy(alpha = edge.alpha),
                                start = startOffset,
                                end = endOffset,
                                strokeWidth = 1.5f
                            )
                        }

                        // 2. Draw Nodes
                        val textPaint = android.graphics.Paint().apply {
                            color = android.graphics.Color.WHITE
                            textSize = 28f
                            textAlign = android.graphics.Paint.Align.CENTER
                            isAntiAlias = true
                            typeface = android.graphics.Typeface.DEFAULT_BOLD
                        }

                        for (node in identity.constellationNodes) {
                            val centerOffset = Offset(node.normalizedX * canvasWidth, node.normalizedY * canvasHeight)
                            val nodeColor = Color(node.colorArgb)

                            // Halo glow
                            drawCircle(
                                color = nodeColor.copy(alpha = 0.20f),
                                radius = node.radius * 1.8f,
                                center = centerOffset
                            )

                            // Inner circle
                            drawCircle(
                                color = nodeColor,
                                radius = node.radius,
                                center = centerOffset
                            )

                            // Label below node
                            if (node.category != "CENTER") {
                                val shortName = if (node.name.length > 10) node.name.take(9) + "…" else node.name
                                drawContext.canvas.nativeCanvas.drawText(
                                    shortName,
                                    centerOffset.x,
                                    centerOffset.y + node.radius + 24f,
                                    textPaint
                                )
                            }
                        }
                    }

                    // Selected Node Overlay Callout
                    AnimatedVisibility(
                        visible = selectedNode != null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(12.dp)
                    ) {
                        selectedNode?.let { node ->
                            AuraGlassSurface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                backgroundColor = Color(0xFF191B26).copy(alpha = 0.95f),
                                borderColor = Color(node.colorArgb).copy(alpha = 0.5f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = node.category,
                                            color = Color(node.colorArgb),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.5.sp
                                        )
                                        Text(
                                            text = node.name,
                                            color = Color.White,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${node.playCount} plays recorded",
                                            color = AuraTextSecondary,
                                            fontSize = 12.sp
                                        )
                                    }

                                    AuraGlassButton(
                                        onClick = { selectedNode = null },
                                        size = 30.dp
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Close",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Habit Metrics Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Peak Listening Period
                AuraGlassSurface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    backgroundColor = Color(0xFF10121A).copy(alpha = 0.75f),
                    borderColor = AuraGlassBorderDefault
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = AuraPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "PEAK HOURS",
                                color = AuraTextTertiary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = identity.peakListeningPeriod,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Total Footprint
                AuraGlassSurface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    backgroundColor = Color(0xFF10121A).copy(alpha = 0.75f),
                    borderColor = AuraGlassBorderDefault
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "TOTAL PLAYBACK",
                            color = AuraTextTertiary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${identity.totalHistoricalTracks} Tracks",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = formatDuration(identity.totalHistoricalDurationMs),
                            color = AuraTextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Discovery vs Familiarity Ratio
        item {
            AuraGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                backgroundColor = Color(0xFF10121A).copy(alpha = 0.75f),
                borderColor = AuraGlassBorderDefault
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "LISTENING BALANCE",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Familiar Favorites (${identity.repeatRatioPercent}%)",
                            color = AuraPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = "Discovery (${identity.discoveryRatioPercent}%)",
                            color = Color(0xFF00E5FF),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(identity.repeatRatioPercent.toFloat().coerceAtLeast(1f))
                                .fillMaxSize()
                                .background(AuraPrimary)
                        )
                        Box(
                            modifier = Modifier
                                .weight(identity.discoveryRatioPercent.toFloat().coerceAtLeast(1f))
                                .fillMaxSize()
                                .background(Color(0xFF00E5FF))
                        )
                    }
                }
            }
        }

        // Reliable Music Categories
        if (identity.preferredGenres.isNotEmpty()) {
            item {
                Column {
                    Text(
                        text = "PREVENTIVE / RELIABLE GENRES",
                        color = AuraTextTertiary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        identity.preferredGenres.take(4).forEach { (genre, count) ->
                            AuraGlassPill {
                                Text(
                                    text = "$genre • $count",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

private fun formatDuration(ms: Long): String {
    val totalSec = ms / 1000
    val mins = (totalSec % 3600) / 60
    val hours = totalSec / 3600
    return if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
}

