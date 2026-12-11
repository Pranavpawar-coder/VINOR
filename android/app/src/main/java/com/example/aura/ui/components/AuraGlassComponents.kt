package com.example.aura.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import kotlinx.coroutines.flow.StateFlow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.aura.domain.model.PlaybackState
import com.example.aura.domain.model.PlaybackStatus
import com.example.aura.domain.model.Song
import com.example.aura.theme.BitChordGlassHighlight
import com.example.aura.theme.BitChordGlassTint
import com.example.aura.theme.BitChordOledBlack
import com.example.aura.theme.BitChordOutline
import com.example.aura.theme.BitChordScrubberActive
import com.example.aura.theme.BitChordScrubberInactive
import com.example.aura.theme.BitChordSignatureRed
import com.example.aura.theme.LocalAuraAccent
import com.example.aura.theme.BitChordSurfaceDark
import com.example.aura.theme.BitChordSurfaceVariant
import com.example.aura.theme.BitChordTypography

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.aura.theme.AuraDeepBlack
import com.example.aura.theme.AuraGlassBorderDefault
import com.example.aura.theme.AuraGlassSurfaceDefault
import com.example.aura.theme.AuraMotion
import com.example.aura.theme.AuraPrimary
import com.example.aura.theme.AuraTextSecondary
import com.example.aura.theme.AuraTextTertiary
import com.example.aura.theme.auraPressable

/**
 * Reusable AURA Glass Surface (Section 6)
 * Subtle translucent dark/white surface with thin low-opacity border, soft shadow,
 * and restrained corner radius.
 */
@Composable
fun AuraGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    backgroundColor: Color = AuraGlassSurfaceDefault,
    borderColor: Color = AuraGlassBorderDefault,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .then(if (elevation > 0.dp) Modifier.shadow(elevation, shape) else Modifier)
            .clip(shape)
            .background(backgroundColor)
            .border(borderWidth, borderColor, shape),
        content = content
    )
}

/**
 * Reusable AURA Glass Pill (Section 6)
 * Translucent rounded pill for badges, tags, and small utility indicators.
 */
@Composable
fun AuraGlassPill(
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color.White.copy(alpha = 0.08f),
    borderColor: Color = Color.White.copy(alpha = 0.12f),
    borderWidth: Dp = 1.dp,
    content: @Composable BoxScope.() -> Unit
) {
    AuraGlassSurface(
        modifier = modifier,
        shape = CircleShape,
        backgroundColor = backgroundColor,
        borderColor = borderColor,
        borderWidth = borderWidth,
        content = content
    )
}

/**
 * Reusable AURA Glass Button (Section 6)
 * Interactive tactile button with subtle translucent glass appearance.
 */
@Composable
fun AuraGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    shape: Shape = CircleShape,
    isActive: Boolean = false,
    activeColor: Color = AuraPrimary,
    backgroundColor: Color = if (isActive) activeColor.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.08f),
    borderColor: Color = if (isActive) activeColor.copy(alpha = 0.40f) else Color.White.copy(alpha = 0.12f),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(backgroundColor)
            .border(1.dp, borderColor, shape)
            .auraPressable(pressedScale = 0.90f, hapticFeedback = true, onClick = onClick),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/**
 * Reusable AURA Glass Control (Section 6)
 * Capsule or pill shaped interactive button for primary/secondary player actions.
 */
@Composable
fun AuraGlassControl(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    backgroundColor: Color = Color.White.copy(alpha = 0.08f),
    borderColor: Color = Color.White.copy(alpha = 0.12f),
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor)
            .border(1.dp, borderColor, shape)
            .auraPressable(pressedScale = 0.94f, hapticFeedback = true, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        content = content
    )
}

/**
 * Reusable AURA Glass Bottom Bar Container (Section 6 & 19)
 * Used for minimal navigation bars and player docks.
 */
@Composable
fun AuraGlassBottomBar(
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color(0xCC090909),
    borderColor: Color = Color.White.copy(alpha = 0.08f),
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            )
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
        content = content
    )
}

/**
 * Atmospheric Artwork Background (Section 5)
 * Pure Canvas gradient — no Modifier.blur() to avoid GPU multi-pass stalls.
 * Guarantees high contrast and text readability at 60/120 FPS.
 */
@Composable
fun AuraAtmosphericBackground(
    artworkUri: String?,
    modifier: Modifier = Modifier,
    gradientStart: Color = Color(0xFF140D12),
    gradientEnd: Color = AuraDeepBlack,
    glowColor: Color = Color.Transparent,
    blurRadius: Dp = 60.dp,   // kept for API compat, no longer used
    imageOpacity: Float = 0.35f
) {
    Box(modifier = modifier.fillMaxSize()) {
        // Hardware-accelerated Canvas gradient — zero blur overhead
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Base vertical wash from gradientStart to gradientEnd
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        gradientStart.copy(alpha = 0.88f),
                        Color(0xFF0A0909).copy(alpha = 0.95f),
                        gradientEnd
                    ),
                    startY = 0f,
                    endY = h
                )
            )
            // Optional radial ambient bloom from artwork tones
            if (glowColor != Color.Transparent) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glowColor.copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        center = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.25f),
                        radius = w * 0.65f
                    )
                )
            }
        }
    }
}

/**
 * Reusable AURA Progress Bar & Scrubber (Section 10)
 * Thin track, soft accent progress, glowing fluid wave scrubber/thumb bead,
 * harmonic sine curve trace, and monospace time indicators.
 */
@Composable
fun AuraProgressBar(
    positionMs: Long,
    durationMs: Long,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onSeekTimestamp: ((Long) -> Unit)? = null,
    activeColor: Color = AuraPrimary,
    showWaveformTrail: Boolean = true,
    showTimestamps: Boolean = true
) {
    var widthPx by remember { mutableFloatStateOf(0f) }
    val progress = remember(positionMs, durationMs) {
        if (durationMs > 0) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
    }

    val totalSec = positionMs / 1000
    val currentTimeStr = remember(totalSec) { "%d:%02d".format(totalSec / 60, totalSec % 60) }
    val remainingSec = ((durationMs - positionMs) / 1000).coerceAtLeast(0)
    val remainingTimeStr = remember(remainingSec) { "-%d:%02d".format(remainingSec / 60, remainingSec % 60) }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .onSizeChanged { widthPx = it.width.toFloat() }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        if (widthPx > 0) {
                            val fraction = (offset.x / widthPx).coerceIn(0f, 1f)
                            onSeek(fraction)
                            if (onSeekTimestamp != null && durationMs > 0) {
                                onSeekTimestamp((durationMs * fraction).toLong())
                            }
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        if (widthPx > 0) {
                            val fraction = (change.position.x / widthPx).coerceIn(0f, 1f)
                            onSeek(fraction)
                            if (onSeekTimestamp != null && durationMs > 0) {
                                onSeekTimestamp((durationMs * fraction).toLong())
                            }
                        }
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            // Background track line (thin, 2.5dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f))
            )

            // Progress bar with soft accent gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(3.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                activeColor.copy(alpha = 0.50f),
                                activeColor
                            )
                        )
                    )
            )

            // Soundwave trail Canvas preceding the thumb
            if (widthPx > 0) {
                val thumbOffset = widthPx * progress

                if (showWaveformTrail && progress > 0.06f) {
                    val waveWidthDp = 50.dp
                    Canvas(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (thumbOffset - waveWidthDp.toPx() + 6.dp.toPx()).toInt().coerceAtLeast(0),
                                    0
                                )
                            }
                            .size(width = waveWidthDp, height = 24.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        val midY = h / 2f

                        // Harmonic wave curve
                        val path = Path().apply {
                            moveTo(0f, midY)
                            cubicTo(w * 0.25f, midY - 4.dp.toPx(), w * 0.55f, midY + 4.dp.toPx(), w, midY)
                        }
                        drawPath(
                            path = path,
                            color = activeColor.copy(alpha = 0.60f),
                            style = Stroke(
                                width = 1.6.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        )
                    }
                }

                // Fluid glowing thumb bead
                Box(
                    modifier = Modifier
                        .offset { IntOffset((thumbOffset - 6.dp.toPx()).toInt(), 0) }
                        .size(13.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .shadow(8.dp, CircleShape, spotColor = activeColor, ambientColor = activeColor)
                        .border(1.5.dp, Color(0xFF1B0D09), CircleShape)
                )
            }
        }

        if (showTimestamps) {
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = currentTimeStr,
                    color = AuraTextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = remainingTimeStr,
                    color = AuraTextTertiary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

/**
 * -----------------------------------------------------------------------------------------
 * BitChord Hairline Scrubber Slider (ThinSlider - Section 3.5 & 7.2)
 * Knobless capsule: 7dp idle -> 12dp active drag/touch, with travelling sheen and hit-box.
 * -----------------------------------------------------------------------------------------
 */
@Composable
fun ThinSlider(
    positionMs: Long = 0L,
    durationMs: Long,
    onSeek: (Float) -> Unit,
    onSeekTimestamp: ((Long) -> Unit)? = null,
    formatBadge: String = "Lossless • FLAC",
    isLoading: Boolean = false,
    positionFlow: StateFlow<Long>? = null,
    modifier: Modifier = Modifier
) {
    var isDragging by remember { mutableStateOf(false) }
    var widthPx by remember { mutableFloatStateOf(0f) }
    val haptic = LocalHapticFeedback.current

    val currentPos = if (positionFlow != null) {
        val flowPos by positionFlow.collectAsState()
        flowPos
    } else {
        positionMs
    }

    val progress = if (durationMs > 0) (currentPos.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    val sliderHeight by animateDpAsState(
        targetValue = if (isDragging) 12.dp else 7.dp,
        animationSpec = AuraMotion.ScrubberSpring,
        label = "thin_slider_height"
    )

    // Travelling sheen shimmer animation - only allocated and active when loading or dragging
    val sheenProgress = if (isLoading || isDragging) {
        val sheenTransition = rememberInfiniteTransition(label = "sheen_sweep")
        val sheenAnim by sheenTransition.animateFloat(
            initialValue = -1f,
            targetValue = 2f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "sheen_progress"
        )
        sheenAnim
    } else 0f

    val totalSec = currentPos / 1000
    val currentTimeStr = "%d:%02d".format(totalSec / 60, totalSec % 60)
    val remainingSec = ((durationMs - currentPos) / 1000).coerceAtLeast(0)
    val remainingTimeStr = "-%d:%02d".format(remainingSec / 60, remainingSec % 60)

    Column(modifier = modifier.fillMaxWidth()) {
        // Invisible 44dp vertical touch target hit-box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .onSizeChanged { widthPx = it.width.toFloat() }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (widthPx > 0) {
                                val fraction = (offset.x / widthPx).coerceIn(0f, 1f)
                                onSeek(fraction)
                                if (onSeekTimestamp != null && durationMs > 0) {
                                    onSeekTimestamp((durationMs * fraction).toLong())
                                }
                            }
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            if (widthPx > 0) {
                                val fraction = (change.position.x / widthPx).coerceIn(0f, 1f)
                                onSeek(fraction)
                                if (onSeekTimestamp != null && durationMs > 0) {
                                    onSeekTimestamp((durationMs * fraction).toLong())
                                }
                            }
                        },
                        onDragEnd = {
                            isDragging = false
                        },
                        onDragCancel = {
                            isDragging = false
                        }
                    )
                }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (widthPx > 0) {
                            val fraction = (offset.x / widthPx).coerceIn(0f, 1f)
                            onSeek(fraction)
                            if (onSeekTimestamp != null && durationMs > 0) {
                                onSeekTimestamp((durationMs * fraction).toLong())
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            // Single-pass Canvas draw — no layout invalidation on progress change
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(sliderHeight)
            ) {
                val trackH = size.height
                val trackW = size.width
                val radius = trackH / 2f

                // Track background capsule
                drawRoundRect(
                    color = BitChordScrubberInactive,
                    size = size,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius)
                )

                // Active progress capsule
                if (progress > 0f) {
                    drawRoundRect(
                        color = BitChordScrubberActive,
                        size = androidx.compose.ui.geometry.Size(trackW * progress, trackH),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius)
                    )
                }

                // Travelling sheen — only drawn when active to avoid idle GPU work
                if (isLoading || isDragging) {
                    val sheenStart = trackW * sheenProgress
                    val sheenEnd = sheenStart + trackW * 0.4f
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.38f),
                                Color.Transparent
                            ),
                            start = Offset(sheenStart, 0f),
                            end = Offset(sheenEnd, 0f)
                        ),
                        size = size,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius)
                    )
                }
            }
        }

        // Timestamps and Lossless Format Chip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = currentTimeStr,
                style = BitChordTypography.Caption1,
                color = AuraTextSecondary
            )

            // Centered Lossless Format Badge Chip
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(0.5.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = formatBadge.uppercase(),
                    style = BitChordTypography.Caption2,
                    color = Color.White.copy(alpha = 0.85f),
                    letterSpacing = 0.5.sp
                )
            }

            Text(
                text = remainingTimeStr,
                style = BitChordTypography.Caption1,
                color = AuraTextSecondary
            )
        }
    }
}

@Composable
private fun MiniPlayerProgressHairline(
    positionFlow: StateFlow<Long>?,
    fallbackProgress: Float,
    durationMs: Long,
    modifier: Modifier = Modifier,
    activeColor: Color = LocalAuraAccent.current
) {
    val progress = if (positionFlow != null) {
        val pos by positionFlow.collectAsState()
        if (durationMs > 0) (pos.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
    } else {
        fallbackProgress
    }

    androidx.compose.foundation.Canvas(modifier = modifier) {
        val r = size.height / 2f
        drawRoundRect(
            color = Color.White.copy(alpha = 0.08f),
            size = size,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(r)
        )
        if (progress > 0f) {
            drawRoundRect(
                color = activeColor,
                size = androidx.compose.ui.geometry.Size(size.width * progress, size.height),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(r)
            )
        }
    }
}

/**
 * -----------------------------------------------------------------------------------------
 * BitChord Liquid Glass Navigation Bar (GlassNavBar - Section 3.1 & 7.1)
 * Folding liquid glass bar: dual-state island that smoothly collapses on scroll.
 * -----------------------------------------------------------------------------------------
 */
@Composable
fun LiquidGlassNavBar(
    selectedTab: String,
    onTabSelect: (String) -> Unit,
    playbackState: PlaybackState,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit = {},
    onOpenFullPlayer: () -> Unit,
    isCollapsed: Boolean,
    onSearchClick: () -> Unit,
    positionFlow: StateFlow<Long>? = null,
    modifier: Modifier = Modifier
) {
    val song = playbackState.currentSong
    val isPlaying = playbackState.status == PlaybackStatus.PLAYING
    val haptic = LocalHapticFeedback.current

    val navBarAlpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = AuraMotion.TabSpring,
        label = "navbar_alpha"
    )
    AnimatedContent(
        targetState = isCollapsed,
        transitionSpec = {
            (fadeIn(animationSpec = tween(220, easing = LinearOutSlowInEasing)) +
             scaleIn(initialScale = 0.96f, animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)))
                .togetherWith(
                    fadeOut(animationSpec = tween(150, easing = FastOutLinearInEasing)) +
                    scaleOut(targetScale = 0.96f, animationSpec = tween(150, easing = FastOutLinearInEasing))
                )
        },
        label = "liquid_glass_collapse",
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) { collapsed ->
        if (!collapsed) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // =========================================================================
                // EXPANDED STATE (Top: Now Playing Pill | Bottom: Tabs + Detached Search)
                // =========================================================================
                if (song != null) {
                    var totalDragX by remember { mutableFloatStateOf(0f) }
                    var totalDragY by remember { mutableFloatStateOf(0f) }

                    // Upper Capsule: Now Playing Pill (56dp H, 28dp radius pill)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clip(CircleShape)
                            .background(BitChordGlassTint)
                            .border(1.dp, BitChordGlassHighlight, CircleShape)
                            .shadow(12.dp, CircleShape, spotColor = Color.Black.copy(alpha = 0.5f))
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = {
                                        totalDragX = 0f
                                        totalDragY = 0f
                                    },
                                    onDrag = { change, dragAmount ->
                                        totalDragX += dragAmount.x
                                        totalDragY += dragAmount.y
                                        change.consume()
                                    },
                                    onDragEnd = {
                                        // Section 3.2: 48dp horizontal drag threshold for spring-loaded skip
                                        if (totalDragX < -48f) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onNext()
                                        } else if (totalDragX > 48f) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onPrevious()
                                        } else if (totalDragY < -35f) {
                                            // Pull-to-expand transition into full player
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onOpenFullPlayer()
                                        }
                                    }
                                )
                            }
                            .clickable { onOpenFullPlayer() }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        // Scrubber Hairline along bottom of Now Playing Pill — isolated Composable pass
                        MiniPlayerProgressHairline(
                            positionFlow = positionFlow,
                            fallbackProgress = playbackState.progressPercent.coerceIn(0f, 1f),
                            durationMs = playbackState.durationMs,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth(0.92f)
                                .height(2.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxSize(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Spinning vinyl disc when playing, static art when paused
                            Box(
                                modifier = Modifier.size(42.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                AuraVinylDisc(
                                    artworkUri = song.artworkUri,
                                    isPlaying = isPlaying,
                                    size = 42.dp,
                                    centerLabelFraction = 0.38f
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            // Title & Artist + live EQ bars indicator
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = song.title,
                                        style = BitChordTypography.Headline.copy(fontSize = 14.sp),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    // Live EQ bars — only when playing
                                    if (isPlaying) {
                                        AnimatedEqualizerBars(
                                            isPlaying = true,
                                            modifier = Modifier.padding(bottom = 1.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = song.artist,
                                    style = BitChordTypography.Subhead.copy(fontSize = 12.sp),
                                    color = Color(0xFF8E8E93),
                                    maxLines = 1
                                )
                            }

                            // Animated Play/Pause button
                            AuraAnimatedPlayPauseButton(
                                isPlaying = isPlaying,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onPlayPause()
                                },
                                size = 40.dp,
                                iconSize = 26.dp,
                                tint = Color.White
                            )

                            Spacer(modifier = Modifier.width(4.dp))

                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onNext()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SkipNext,
                                    contentDescription = "Next",
                                    tint = Color(0xFF8E8E93),
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }

                // Lower Row: Tabs Capsule + Detached Search Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Tabs Capsule: Home, Lossless / Explore, Library
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(CircleShape)
                            .background(BitChordGlassTint)
                            .border(1.dp, BitChordGlassHighlight, CircleShape)
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val tabs = listOf(
                                Triple("home", "Home", Icons.Default.Home),
                                Triple("explore", "Lossless", Icons.Default.CloudDownload),
                                Triple("library", "Library", Icons.Default.LibraryMusic)
                            )

                            tabs.forEach { (id, label, icon) ->
                                val isSelected = selectedTab == id
                                val iconScale by animateFloatAsState(
                                    targetValue = if (isSelected) 1.12f else 1.0f,
                                    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
                                    label = "tab_scale_$id"
                                )
                                val pillBgColor by animateColorAsState(
                                    targetValue = if (isSelected) Color.White.copy(alpha = 0.14f) else Color.Transparent,
                                    animationSpec = tween(200, easing = LinearOutSlowInEasing),
                                    label = "tab_bg_$id"
                                )

                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(pillBgColor)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onTabSelect(id)
                                        }
                                        .padding(horizontal = 14.dp, vertical = 7.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = label,
                                            tint = if (isSelected) Color.White else Color(0xFF8E8E93),
                                            modifier = Modifier
                                                .size(19.dp)
                                                .graphicsLayer {
                                                    scaleX = iconScale
                                                    scaleY = iconScale
                                                }
                                        )
                                        AnimatedVisibility(
                                            visible = isSelected,
                                            enter = fadeIn(tween(180)) + expandHorizontally(),
                                            exit = fadeOut(tween(140)) + shrinkHorizontally()
                                        ) {
                                            Text(
                                                text = label,
                                                style = BitChordTypography.Caption1.copy(fontWeight = FontWeight.Bold),
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Detached Search Capsule (52dp circular glass button)
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(BitChordGlassTint)
                            .border(1.dp, BitChordGlassHighlight, CircleShape)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSearchClick()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = if (selectedTab == "search") Color.White else Color(0xFF8E8E93),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        } else {
            // =========================================================================
            // COLLAPSED / INLINE STATE (Single 56dp inline floating strip)
            // [Active Tab] | [■ Art] Song Title [Play] | [Search]
            // =========================================================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(CircleShape)
                    .background(BitChordGlassTint)
                    .border(1.dp, BitChordGlassHighlight, CircleShape)
                    .shadow(12.dp, CircleShape, spotColor = Color.Black.copy(alpha = 0.5f))
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Active Tab Icon Button
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .clickable {
                                onTabSelect(selectedTab)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        val icon = when (selectedTab) {
                            "home" -> Icons.Default.Home
                            "explore" -> Icons.Default.CloudDownload
                            "library" -> Icons.Default.LibraryMusic
                            else -> Icons.Default.Home
                        }
                        Icon(
                            imageVector = icon,
                            contentDescription = selectedTab,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Center Slot: Mini Track info + Play button
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .clickable { onOpenFullPlayer() }
                            .padding(vertical = 4.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (song != null) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF161616)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (song.artworkUri != null) {
                                    val context = LocalContext.current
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
                                    Icon(
                                        imageVector = Icons.Default.GraphicEq,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.5f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = song.title,
                                style = BitChordTypography.Headline.copy(fontSize = 13.sp),
                                color = Color.White,
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )

                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onPlayPause()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                    contentDescription = "Play/Pause",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        } else {
                            Text(
                                text = "VINOR Audiophile",
                                style = BitChordTypography.Headline.copy(fontSize = 13.sp),
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Search Button
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSearchClick()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * -----------------------------------------------------------------------------------------
 * BitChord Dynamic Ambient Mesh Gradient Backdrop (Section 3.4)
 * Pure hardware-accelerated Canvas multi-stop mesh bloom with smooth color crossfading.
 * Eliminates GPU multi-pass blur overhead for locked 60/120 FPS performance.
 * -----------------------------------------------------------------------------------------
 */
@Composable
fun ArtworkMeshBackdrop(
    artworkUri: String?,
    dominantColor: Color,
    vibrantAccent: Color,
    secondaryMuted: Color,
    modifier: Modifier = Modifier
) {
    val animDominant by animateColorAsState(
        targetValue = dominantColor,
        animationSpec = tween(durationMillis = 650, easing = LinearOutSlowInEasing),
        label = "mesh_dominant"
    )
    val animVibrant by animateColorAsState(
        targetValue = vibrantAccent,
        animationSpec = tween(durationMillis = 650, easing = LinearOutSlowInEasing),
        label = "mesh_vibrant"
    )
    val animSecondary by animateColorAsState(
        targetValue = secondaryMuted,
        animationSpec = tween(durationMillis = 650, easing = LinearOutSlowInEasing),
        label = "mesh_secondary"
    )

    // Hardware-accelerated, Mali-G52 optimized dynamic mesh gradient Canvas (zero blur overhead, low overdraw)
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // 1. Solid OLED black base (single draw pass, zero fillrate waste)
        drawRect(color = BitChordOledBlack)

        // 2. Vertical atmospheric wash from dominant to secondary down to OLED black
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    animDominant.copy(alpha = 0.55f),
                    animSecondary.copy(alpha = 0.28f),
                    BitChordOledBlack
                ),
                startY = 0f,
                endY = h * 0.90f
            )
        )

        // 3. Chromatic radial bloom anchored near top-center/right
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    animVibrant.copy(alpha = 0.38f),
                    animDominant.copy(alpha = 0.12f),
                    Color.Transparent
                ),
                center = Offset(w * 0.68f, h * 0.35f),
                radius = w * 0.80f
            )
        )
    }
}

/**
 * -----------------------------------------------------------------------------------------
 * BitChord Contextual Haptic Touch Popover (HeldContextMenu - Section 3.7)
 * -----------------------------------------------------------------------------------------
 */
@Composable
fun HeldContextMenu(
    song: Song,
    onDismiss: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToQueue: () -> Unit,
    onGoToArtist: () -> Unit = {},
    onGoToAlbum: () -> Unit = {},
    onDownload: () -> Unit = {},
    onShare: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current

    // Backdrop Dimming (40% luminance with Gaussian blur)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.60f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .width(280.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(BitChordSurfaceDark)
                .border(1.dp, BitChordGlassHighlight, RoundedCornerShape(20.dp))
                .padding(vertical = 8.dp)
        ) {
            // Header: Track preview
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1C1C1E)),
                    contentAlignment = Alignment.Center
                ) {
                    if (song.artworkUri != null) {
                        AsyncImage(
                            model = song.artworkUri,
                            contentDescription = song.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = BitChordTypography.Headline.copy(fontSize = 14.sp),
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = song.artist,
                        style = BitChordTypography.Subhead.copy(fontSize = 12.sp),
                        color = Color(0xFF8E8E93),
                        maxLines = 1
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.5.dp)
                    .background(BitChordOutline)
            )

            val actions = listOf(
                Triple("Play Next", Icons.Default.PlayArrow, onPlayNext),
                Triple("Add to Queue", Icons.Default.PlaylistAdd, onAddToQueue),
                Triple("Go to Artist", Icons.Default.Person, onGoToArtist),
                Triple("Go to Album", Icons.Default.Album, onGoToAlbum),
                Triple("Download Track", Icons.Default.Download, onDownload),
                Triple("Share Song Link", Icons.Default.Share, onShare)
            )

            actions.forEach { (label, icon, action) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            action()
                            onDismiss()
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = label,
                        style = BitChordTypography.Body.copy(fontSize = 14.sp),
                        color = Color.White
                    )
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = Color.White.copy(alpha = 0.70f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

