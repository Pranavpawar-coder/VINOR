package com.example.aura.ui.settings

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aura.data.audio.AuraPlayerSingleton
import com.example.aura.data.local.UserPreferences
import com.example.aura.data.local.database.AuraDatabase
import com.example.aura.data.repository.MusicRepositoryImpl
import com.example.aura.domain.model.LyricsState
import com.example.aura.domain.model.PlaybackState
import com.example.aura.domain.model.PlaybackStatus
import com.example.aura.domain.model.Song
import com.example.aura.domain.model.settings.WidgetCornerRadius
import com.example.aura.domain.model.settings.WidgetCustomizationSettings
import com.example.aura.domain.model.settings.WidgetLaunchDestination
import com.example.aura.domain.model.settings.WidgetTheme
import kotlinx.coroutines.flow.flowOf
import com.example.aura.theme.AuraDeepBlack
import com.example.aura.theme.AuraGlassBorderDefault
import com.example.aura.theme.AuraGlassHighlightDefault
import com.example.aura.theme.AuraOnSurface
import com.example.aura.theme.AuraOnSurfaceVariant
import com.example.aura.theme.AuraPrimary
import com.example.aura.theme.AuraSoftBlack
import com.example.aura.theme.AuraSurfaceBlack
import com.example.aura.theme.AuraSurfaceContainer
import com.example.aura.theme.AuraSurfaceContainerHigh
import com.example.aura.theme.AuraSurfaceContainerHighest
import com.example.aura.theme.AuraSurfaceContainerLow
import com.example.aura.theme.AuraTextPrimary
import com.example.aura.theme.AuraTextSecondary
import com.example.aura.theme.AuraTextTertiary
import com.example.aura.theme.LocalAuraAccent
import com.example.aura.theme.auraPressable
import com.example.aura.widget.AuraWidgetManager
import kotlinx.coroutines.launch

private enum class WidgetPreviewSize(val label: String) {
    SMALL("2×2 Sleeve"),
    MEDIUM("4×2 Vinyl Transport"),
    LARGE("4×3 Karaoke Lyrics")
}

@Composable
fun WidgetCustomizationScreen(
    currentSettings: WidgetCustomizationSettings,
    currentSong: Song? = null,
    onBack: () -> Unit,
    onSaveSettings: suspend (WidgetCustomizationSettings) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val globalAccent = LocalAuraAccent.current

    val playerManager = remember { try { AuraPlayerSingleton.getPlayerManager(context) } catch (_: Exception) { null } }
    val playbackState by (playerManager?.playbackState ?: flowOf(PlaybackState())).collectAsState(initial = PlaybackState())
    val liveSong = currentSong ?: playbackState.currentSong
    val isPlaying = playbackState.status == PlaybackStatus.PLAYING

    var lyricsState by remember(liveSong?.id) { mutableStateOf<LyricsState>(LyricsState.Loading) }
    LaunchedEffect(liveSong?.id) {
        if (liveSong != null) {
            val repo = try {
                playerManager?.repository ?: AuraDatabase.getInstance(context).let { db ->
                    MusicRepositoryImpl(
                        context = context.applicationContext,
                        songDao = db.songDao(),
                        favoriteDao = db.favoriteDao(),
                        recentlyPlayedDao = db.recentlyPlayedDao(),
                        musicFolderDao = db.musicFolderDao(),
                        queueDao = db.queueDao(),
                        playlistDao = db.playlistDao(),
                        songRatingDao = db.songRatingDao(),
                        lyricsCacheDao = db.lyricsCacheDao(),
                        listeningHistoryDao = db.listeningHistoryDao(),
                        timeCapsuleDao = db.timeCapsuleDao()
                    )
                }
            } catch (_: Exception) { null }
            lyricsState = repo?.getLyrics(liveSong, allowOnline = false) ?: LyricsState.Unavailable
        } else {
            lyricsState = LyricsState.Unavailable
        }
    }

    // Local mutable state for immediate live preview before applying
    var config by remember(currentSettings) { mutableStateOf(currentSettings) }
    var previewSize by remember { mutableStateOf(WidgetPreviewSize.MEDIUM) }
    var isSaving by remember { mutableStateOf(false) }

    val effectiveAccent = config.customAccentColor?.let { Color(it) } ?: Color(0xFFFA2D48)

    BackHandler { onBack() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AuraDeepBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // ── TOP APP BAR ──────────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(AuraSurfaceContainerHigh)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = AuraOnSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Widget Customization",
                        color = AuraTextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "TECNO CAMON 20 Home Screen",
                        color = AuraTextTertiary,
                        fontSize = 12.sp
                    )
                }
            }

            Button(
                onClick = {
                    coroutineScope.launch {
                        isSaving = true
                        onSaveSettings(config)
                        AuraWidgetManager.updateAllWidgets(context)
                        isSaving = false
                        Toast.makeText(context, "Applied to all home screen widgets!", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .height(38.dp)
                    .clip(RoundedCornerShape(19.dp)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = effectiveAccent,
                    contentColor = Color.Black
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                enabled = !isSaving
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Apply",
                        tint = Color.Black,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = if (isSaving) "Applying..." else "Apply",
                        color = Color.Black,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // ── SCROLLABLE SETTINGS & LIVE PREVIEW BODY ─────────────────────────────
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
        ) {
            // Preview Size Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(AuraSurfaceBlack)
                    .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                WidgetPreviewSize.entries.forEach { size ->
                    val isSelected = previewSize == size
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) effectiveAccent.copy(alpha = 0.22f) else Color.Transparent)
                            .border(
                                width = if (isSelected) 1.dp else 0.dp,
                                color = if (isSelected) effectiveAccent else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { previewSize = size }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = size.label,
                            color = if (isSelected) effectiveAccent else AuraTextSecondary,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            // ── LIVE WIDGET SIMULATOR CANVAS ─────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF1B2230),
                                Color(0xFF0F141C),
                                Color(0xFF07090C)
                            )
                        )
                    )
                    .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(22.dp))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LIVE DESKTOP PREVIEW",
                            color = AuraTextTertiary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(effectiveAccent.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = config.theme.displayName,
                                color = effectiveAccent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Render Preview Layout
                    when (previewSize) {
                        WidgetPreviewSize.SMALL -> WidgetSmallPreview(
                            config = config,
                            accent = effectiveAccent,
                            song = liveSong,
                            isPlaying = isPlaying
                        )
                        WidgetPreviewSize.MEDIUM -> WidgetMediumPreview(
                            config = config,
                            accent = effectiveAccent,
                            song = liveSong,
                            isPlaying = isPlaying,
                            playbackState = playbackState
                        )
                        WidgetPreviewSize.LARGE -> WidgetLargePreview(
                            config = config,
                            accent = effectiveAccent,
                            song = liveSong,
                            isPlaying = isPlaying,
                            playbackState = playbackState,
                            lyricsState = lyricsState
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── SECTION 1: THEME / VISUAL STYLE ──────────────────────────────────
            SectionHeader(title = "WIDGET THEME")
            ThemeSelectorGrid(
                selectedTheme = config.theme,
                accent = effectiveAccent,
                onSelectTheme = { config = config.copy(theme = it) }
            )

            Spacer(modifier = Modifier.height(18.dp))

            // ── SECTION 2: ARTWORK & CORNERS ─────────────────────────────────────
            SectionHeader(title = "ARTWORK & CORNERS")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AuraSurfaceBlack)
                    .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(16.dp))
            ) {
                ToggleRow(
                    title = "Show Album Artwork",
                    subtitle = "Displays song cover art on the widget",
                    checked = config.showArtwork,
                    accent = effectiveAccent,
                    onCheckedChange = { config = config.copy(showArtwork = it) }
                )

                AnimatedVisibility(visible = config.showArtwork) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = "Corner Radius",
                            color = AuraTextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WidgetCornerRadius.entries.forEach { corner ->
                                val isSelected = config.cornerRadius == corner
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) effectiveAccent.copy(alpha = 0.2f) else AuraSurfaceContainerHigh)
                                        .border(
                                            width = if (isSelected) 1.dp else 0.dp,
                                            color = if (isSelected) effectiveAccent else Color.Transparent,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { config = config.copy(cornerRadius = corner) }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${corner.displayName} (${corner.radiusDp}dp)",
                                        color = if (isSelected) effectiveAccent else AuraTextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // ── SECTION 3: INFORMATION DISPLAY ───────────────────────────────────
            SectionHeader(title = "INFORMATION DISPLAY")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AuraSurfaceBlack)
                    .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(16.dp))
            ) {
                ToggleRow(
                    title = "Show Song Title",
                    subtitle = "Displays track title in bold typography",
                    checked = config.showTitle,
                    accent = effectiveAccent,
                    onCheckedChange = { config = config.copy(showTitle = it) }
                )
                Spacer(modifier = Modifier.height(1.dp).fillMaxWidth().background(AuraGlassBorderDefault))
                ToggleRow(
                    title = "Show Artist Name",
                    subtitle = "Displays artist / album artist info",
                    checked = config.showArtist,
                    accent = effectiveAccent,
                    onCheckedChange = { config = config.copy(showArtist = it) }
                )
                Spacer(modifier = Modifier.height(1.dp).fillMaxWidth().background(AuraGlassBorderDefault))
                ToggleRow(
                    title = "Show Progress & Timeline",
                    subtitle = "Displays playback progress bar and timestamps",
                    checked = config.showProgressBar,
                    accent = effectiveAccent,
                    onCheckedChange = { config = config.copy(showProgressBar = it) }
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // ── SECTION 4: PLAYBACK CONTROLS ─────────────────────────────────────
            SectionHeader(title = "PLAYBACK CONTROLS")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AuraSurfaceBlack)
                    .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(16.dp))
            ) {
                ToggleRow(
                    title = "Show Previous Track Button",
                    subtitle = "Include previous track skip button on 4×2 and 4×3",
                    checked = config.showPreviousButton,
                    accent = effectiveAccent,
                    onCheckedChange = { config = config.copy(showPreviousButton = it) }
                )
                Spacer(modifier = Modifier.height(1.dp).fillMaxWidth().background(AuraGlassBorderDefault))
                ToggleRow(
                    title = "Show Next Track Button",
                    subtitle = "Include next track skip button on 4×2 and 4×3",
                    checked = config.showNextButton,
                    accent = effectiveAccent,
                    onCheckedChange = { config = config.copy(showNextButton = it) }
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // ── SECTION 5: ACCENT COLOR ──────────────────────────────────────────
            SectionHeader(title = "ACCENT COLOR")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AuraSurfaceBlack)
                    .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "Controls & Badges Color",
                    color = AuraTextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = if (config.customAccentColor == null) "Automatic (Adaptive to Album Artwork)" else "Custom Tint",
                    color = AuraTextTertiary,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WidgetCustomizationSettings.PRESET_ACCENTS.forEach { (colorInt, name) ->
                        val isSelected = config.customAccentColor == colorInt
                        val swatchColor = colorInt?.let { Color(it) } ?: globalAccent

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable { config = config.copy(customAccentColor = colorInt) }
                                .padding(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) Color.White else Color.Transparent,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = if (colorInt == null) Color.White else Color.Black,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else if (colorInt == null) {
                                    Icon(
                                        imageVector = Icons.Default.Widgets,
                                        contentDescription = "Auto",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = name,
                                color = if (isSelected) AuraTextPrimary else AuraTextSecondary,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // ── SECTION 6: TAP DESTINATION ───────────────────────────────────────
            SectionHeader(title = "TAP WIDGET SHORTCUT")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(AuraSurfaceBlack)
                    .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(16.dp))
            ) {
                WidgetLaunchDestination.entries.forEachIndexed { index, dest ->
                    val isSelected = config.launchDestination == dest
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { config = config.copy(launchDestination = dest) }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) effectiveAccent.copy(alpha = 0.2f) else AuraSurfaceContainerHigh),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (dest) {
                                        WidgetLaunchDestination.FULL_PLAYER -> Icons.Default.MusicNote
                                        WidgetLaunchDestination.HOME -> Icons.Default.Home
                                        WidgetLaunchDestination.LIBRARY -> Icons.Default.LibraryMusic
                                    },
                                    contentDescription = dest.displayName,
                                    tint = if (isSelected) effectiveAccent else AuraTextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = dest.displayName,
                                    color = if (isSelected) AuraTextPrimary else AuraTextSecondary,
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                                Text(
                                    text = dest.description,
                                    color = AuraTextTertiary,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (isSelected) 6.dp else 2.dp,
                                    color = if (isSelected) effectiveAccent else AuraGlassBorderDefault,
                                    shape = CircleShape
                                )
                        )
                    }

                    if (index < WidgetLaunchDestination.entries.lastIndex) {
                        Spacer(modifier = Modifier.height(1.dp).fillMaxWidth().background(AuraGlassBorderDefault))
                    }
                }
            }

            Spacer(modifier = Modifier.height(36.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────────
// LIVE PREVIEW COMPONENTS
// ─────────────────────────────────────────────────────────────────────────────────

@Composable
private fun WidgetSmallPreview(
    config: WidgetCustomizationSettings,
    accent: Color,
    song: Song?,
    isPlaying: Boolean
) {
    val cornerDp = config.cornerRadius.radiusDp.dp
    val title = song?.title?.ifBlank { "VINOR" } ?: "VINOR"
    val artist = song?.artist?.ifBlank { "Ready to Play" } ?: if (isPlaying) "" else "Ready to Play"
    val qualityText = when {
        song?.isLossless == true -> "FLAC"
        song?.codec != null -> song.codec
        song != null -> "HI-RES"
        else -> "VINOR"
    }

    val transition = rememberInfiniteTransition(label = "eq_anim")
    val bar1 by transition.animateFloat(
        initialValue = 4f, targetValue = 14f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "b1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 13f, targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(360, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "b2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 6f, targetValue = 16f,
        animationSpec = infiniteRepeatable(tween(510, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "b3"
    )
    val bar4 by transition.animateFloat(
        initialValue = 11f, targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(390, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "b4"
    )

    Box(
        modifier = Modifier
            .size(160.dp)
            .clip(RoundedCornerShape(cornerDp))
            .then(getThemeBackgroundModifier(config.theme, cornerDp, accent))
    ) {
        // Full bleed Album Artwork
        if (config.showArtwork) {
            if (song?.artworkUri != null) {
                AsyncImage(
                    model = song.artworkUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF3B1E54), Color(0xFF1B2230), Color(0xFF0F141C))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = accent.copy(alpha = 0.35f),
                        modifier = Modifier.size(56.dp)
                    )
                }
            }
        }

        // Frosted Vignette Scrim Overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.25f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.85f)
                        )
                    )
                )
        )

        // Top Row: Glass music badge & Spectrum Equalizer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Glass Music Badge
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }

            // 4-Bar Equalizer Spectrum Pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                val heights = if (isPlaying) {
                    listOf(bar1.dp, bar2.dp, bar3.dp, bar4.dp)
                } else {
                    listOf(6.dp, 10.dp, 7.dp, 4.dp)
                }
                heights.forEach { h ->
                    Box(
                        modifier = Modifier
                            .width(2.5.dp)
                            .height(h)
                            .clip(RoundedCornerShape(1.dp))
                            .background(accent)
                    )
                }
            }
        }

        // Center Floating Liquid Glass Play Button with Apple Red Inner Circle
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(52.dp)
                .clip(CircleShape)
                .background(Color(0xCC16161C))
                .border(1.2.dp, Color.White.copy(alpha = 0.25f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFFFF4D6D), accent)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Bottom Glass Metadata Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(8.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black.copy(alpha = 0.7f))
                .border(0.8.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 4.dp)) {
                if (config.showTitle) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (config.showArtist) {
                    Text(
                        text = artist,
                        color = Color(0xFF8E8E93),
                        fontSize = 9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(accent.copy(alpha = 0.2f))
                    .border(0.6.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(
                    text = qualityText,
                    color = accent,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun WidgetMediumPreview(
    config: WidgetCustomizationSettings,
    accent: Color,
    song: Song?,
    isPlaying: Boolean,
    playbackState: PlaybackState
) {
    val cornerDp = config.cornerRadius.radiusDp.dp
    val title = song?.title?.ifBlank { "VINOR" } ?: "VINOR"
    val artist = song?.artist?.ifBlank { "Ready to Play" } ?: if (isPlaying) "" else "Ready to Play"
    val isLossless = song?.isLossless == true
    val qualityDetails = when {
        isLossless -> if (song.sampleRate > 0) "${song.sampleRate / 1000} kHz • ${song.codec ?: "FLAC"}" else "96 kHz • FLAC"
        song?.codec != null -> "${song.bitrate / 1000} kbps • ${song.codec}"
        song != null -> "HI-RES AUDIO"
        else -> "DIRECT"
    }

    val vinylTransition = rememberInfiniteTransition(label = "vinyl_rotate_medium")
    val vinylAngle by if (isPlaying) {
        vinylTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(4000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "vinyl_angle_med"
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cornerDp))
            .then(getThemeBackgroundModifier(config.theme, cornerDp, accent))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Column: Meta, scrubber, controls
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                // Header: Red LOSSLESS pill + quality text
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isLossless) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(accent)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "LOSSLESS",
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                    Text(
                        text = qualityDetails,
                        color = Color(0xFF8E8E93),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Title & Artist
                if (config.showTitle) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (config.showArtist) {
                    Text(
                        text = artist,
                        color = Color(0xFF8E8E93),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Hairline Scrubber
                if (config.showProgressBar) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { playbackState.progressPercent },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = accent,
                        trackColor = Color.White.copy(alpha = 0.12f)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = playbackState.formattedCurrentPosition, color = Color(0xFF8E8E93), fontSize = 8.sp)
                        Text(text = playbackState.formattedDuration, color = Color(0xFF8E8E93), fontSize = 8.sp)
                    }
                }

                // 5-Button Transport Cluster
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Shuffle,
                        contentDescription = "Shuffle",
                        tint = if (playbackState.isShuffle) accent else Color(0xFF8E8E93),
                        modifier = Modifier.size(16.dp)
                    )

                    if (config.showPreviousButton) {
                        Icon(
                            imageVector = Icons.Default.SkipPrevious,
                            contentDescription = "Previous",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Apple Red Play Button
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(0xFFFF4D6D), accent)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    if (config.showNextButton) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = "Next",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Icon(
                        imageVector = if (song?.isFavorite == true) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Right: Vinyl Record Disc
            if (config.showArtwork) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .graphicsLayer { rotationZ = vinylAngle }
                        .clip(CircleShape)
                        .background(Color(0xFF0D0D11))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    // Grooved concentric rings
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = this.center
                        val maxR = size.minDimension / 2f
                        listOf(0.92f, 0.84f, 0.76f, 0.68f, 0.60f, 0.52f).forEach { fraction ->
                            drawCircle(
                                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.08f),
                                radius = maxR * fraction,
                                center = center,
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                            )
                        }
                    }

                    // Center Red Label
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(accent),
                        contentAlignment = Alignment.Center
                    ) {
                        if (song?.artworkUri != null) {
                            AsyncImage(
                                model = song.artworkUri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Spindle Hole
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color.Black)
                            .border(0.5.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                    )
                }
            }
        }
    }
}

@Composable
private fun WidgetLargePreview(
    config: WidgetCustomizationSettings,
    accent: Color,
    song: Song?,
    isPlaying: Boolean,
    playbackState: PlaybackState,
    lyricsState: LyricsState
) {
    val cornerDp = config.cornerRadius.radiusDp.dp
    val title = song?.title?.ifBlank { "VINOR" } ?: "VINOR"
    val artist = song?.artist?.ifBlank { "Ready to Play" } ?: if (isPlaying) "" else "Ready to Play"
    val hasLyrics = lyricsState is LyricsState.Success && lyricsState.lines.isNotEmpty()
    val qualityBadge = when {
        song?.isLossless == true -> "24-bit"
        song?.codec != null -> song.codec
        song != null -> "HI-RES"
        else -> "DIRECT"
    }

    val vinylTransition = rememberInfiniteTransition(label = "vinyl_rotate_large")
    val vinylAngle by if (isPlaying) {
        vinylTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(4000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "vinyl_angle_large"
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cornerDp))
            .then(getThemeBackgroundModifier(config.theme, cornerDp, accent))
            .padding(14.dp)
    ) {
        // Top Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Thumbnail
                if (config.showArtwork) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF3B1E54), Color(0xFF1B2230))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (song?.artworkUri != null) {
                            AsyncImage(
                                model = song.artworkUri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (config.showTitle) {
                            Text(
                                text = title,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(text = qualityBadge, color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (config.showArtist) {
                        Text(
                            text = artist,
                            color = Color(0xFF8E8E93),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (hasLyrics) {
                // Live Lyrics Sync Badge
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF2A0813))
                        .border(0.8.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Text(
                        text = "LYRICS SYNC",
                        color = accent,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (hasLyrics && lyricsState is LyricsState.Success) {
            // Synchronized Karaoke Lyrics Stream
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.45f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val activeIdx = lyricsState.getActiveLineIndex(playbackState.currentPositionMs)
                if (activeIdx >= 0) {
                    val prevText = lyricsState.lines.getOrNull(activeIdx - 1)?.text ?: ""
                    val activeText = lyricsState.lines[activeIdx].text
                    val backingText = lyricsState.lines[activeIdx].translation
                        ?: lyricsState.lines.getOrNull(activeIdx + 1)?.text?.let { if (it.startsWith("(") || it.startsWith("[")) it else null }
                        ?: ""
                    val nextText = lyricsState.lines.getOrNull(if (backingText.isNotEmpty()) activeIdx + 2 else activeIdx + 1)?.text ?: ""

                    if (prevText.isNotBlank()) {
                        Text(
                            text = prevText,
                            color = Color.White.copy(alpha = 0.40f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = activeText,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (backingText.isNotBlank()) {
                        Text(
                            text = backingText,
                            color = accent.copy(alpha = 0.85f),
                            fontSize = 11.sp,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (nextText.isNotBlank()) {
                        Text(
                            text = nextText,
                            color = Color.White.copy(alpha = 0.35f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Text(
                        text = lyricsState.lines.firstOrNull()?.text ?: "Ready to Play",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    lyricsState.lines.getOrNull(1)?.text?.let { next ->
                        Text(
                            text = next,
                            color = Color.White.copy(alpha = 0.40f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        } else {
            // NO LYRICS IN SONG: Show only music control with centered rotating vinyl
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center
            ) {
                if (config.showArtwork) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .graphicsLayer { rotationZ = vinylAngle }
                            .clip(CircleShape)
                            .background(Color(0xFF0D0D11))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val center = this.center
                            val maxR = size.minDimension / 2f
                            listOf(0.92f, 0.84f, 0.76f, 0.68f, 0.60f, 0.52f).forEach { fraction ->
                                drawCircle(
                                    color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.08f),
                                    radius = maxR * fraction,
                                    center = center,
                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                                )
                            }
                        }

                        // Center Red Label
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(accent),
                            contentAlignment = Alignment.Center
                        ) {
                            if (song?.artworkUri != null) {
                                AsyncImage(
                                    model = song.artworkUri,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.MusicNote,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }

                        // Spindle Hole
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(Color.Black)
                                .border(0.5.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = "Music Controls",
                            color = AuraTextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Hairline Scrubber
        if (config.showProgressBar) {
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { playbackState.progressPercent },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = accent,
                trackColor = Color.White.copy(alpha = 0.12f)
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = playbackState.formattedCurrentPosition, color = Color(0xFF8E8E93), fontSize = 8.sp)
                val centerTag = if (hasLyrics && lyricsState is LyricsState.Success) {
                    val activeIdx = lyricsState.getActiveLineIndex(playbackState.currentPositionMs)
                    if (activeIdx >= 0) "Line ${activeIdx + 1}/${lyricsState.lines.size}" else "Intro"
                } else {
                    song?.codec ?: "Bit-Perfect"
                }
                Text(
                    text = centerTag,
                    color = accent,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(text = playbackState.formattedRemainingTime, color = Color(0xFF8E8E93), fontSize = 8.sp)
            }
        }

        // Transport Controls
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Shuffle,
                contentDescription = "Shuffle",
                tint = if (playbackState.isShuffle) accent else Color(0xFF8E8E93),
                modifier = Modifier.size(18.dp)
            )

            if (config.showPreviousButton) {
                Icon(
                    imageVector = Icons.Default.SkipPrevious,
                    contentDescription = "Previous",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Center Apple Red Play Button
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFFFF4D6D), accent)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }

            if (config.showNextButton) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = "Next",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Icon(
                imageVector = if (song?.isFavorite == true) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "Favorite",
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
        }

        // Bottom SoundStage Output Card
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .border(0.8.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Headphones,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "SoundStage Pro • Bit-Perfect Direct",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private fun getThemeBackgroundModifier(
    theme: WidgetTheme,
    cornerDp: androidx.compose.ui.unit.Dp,
    accent: Color
): Modifier {
    return when (theme) {
        WidgetTheme.GLASS -> Modifier
            .background(Color(0xCC16161C))
            .border(1.2.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(cornerDp))
        WidgetTheme.DEEP_BLACK -> Modifier
            .background(Color(0xFF07080B))
            .border(1.dp, Color(0xFF1E242C), RoundedCornerShape(cornerDp))
        WidgetTheme.TRANSPARENT -> Modifier
            .background(Color(0x15FFFFFF))
            .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(cornerDp))
        WidgetTheme.ARTWORK_REACTIVE -> Modifier
            .background(
                Brush.linearGradient(
                    listOf(accent.copy(alpha = 0.35f), Color(0xFF131720), Color(0xFF0A0D12))
                )
            )
            .border(1.2.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(cornerDp))
    }
}

// ─────────────────────────────────────────────────────────────────────────────────
// CONFIGURATION ROWS & SELECTORS
// ─────────────────────────────────────────────────────────────────────────────────

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        color = AuraTextTertiary,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.1.sp,
        modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
    )
}

@Composable
private fun ThemeSelectorGrid(
    selectedTheme: WidgetTheme,
    accent: Color,
    onSelectTheme: (WidgetTheme) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val themes = WidgetTheme.entries
        themes.chunked(2).forEach { rowThemes ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowThemes.forEach { theme ->
                    val isSelected = selectedTheme == theme
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) accent.copy(alpha = 0.16f) else AuraSurfaceBlack)
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) accent else AuraGlassBorderDefault,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectTheme(theme) }
                            .padding(12.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = theme.displayName,
                                    color = if (isSelected) accent else AuraTextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = theme.description,
                                color = AuraTextTertiary,
                                fontSize = 10.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                color = AuraTextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                color = AuraTextTertiary,
                fontSize = 11.sp
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = accent,
                uncheckedThumbColor = AuraTextSecondary,
                uncheckedTrackColor = AuraSurfaceContainerHigh
            )
        )
    }
}

