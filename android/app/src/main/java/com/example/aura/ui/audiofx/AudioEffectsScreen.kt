package com.example.aura.ui.audiofx

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aura.domain.model.audio.AudioDeviceType
import com.example.aura.domain.model.audio.AudioEffectsState
import com.example.aura.domain.model.audio.EqualizerPreset
import com.example.aura.domain.model.audio.FilterType
import com.example.aura.domain.model.audio.ParametricBand
import com.example.aura.domain.model.audio.ReplayGainMode
import com.example.aura.domain.model.audio.ReverbPreset
import com.example.aura.domain.model.audio.SpatialMovementMode
import com.example.aura.domain.model.audio.SpatialPreset
import com.example.aura.domain.model.audio.VisualizerStyle
import com.example.aura.theme.AuraDeepBlack
import com.example.aura.theme.AuraGlassBorderDefault
import com.example.aura.theme.AuraGlassSurfaceDefault
import com.example.aura.theme.AuraOnPrimary
import com.example.aura.theme.AuraOnSurface
import com.example.aura.theme.AuraOnSurfaceVariant
import com.example.aura.theme.AuraOutline
import com.example.aura.theme.AuraPrimary
import com.example.aura.theme.AuraSurfaceBlack
import com.example.aura.theme.AuraSurfaceContainerHigh
import com.example.aura.theme.AuraSurfaceContainerHighest
import com.example.aura.theme.AuraTextDisabled
import com.example.aura.theme.AuraTextPrimary
import com.example.aura.theme.AuraTextSecondary
import com.example.aura.theme.AuraTextTertiary
import com.example.aura.theme.LocalAuraAccent
import com.example.aura.theme.auraPressable
import com.example.aura.ui.components.AuraVisualizerView
import com.example.aura.ui.components.ParametricEqCurve
import com.example.aura.ui.components.SpatialPositionRadar
import com.example.aura.ui.viewmodel.PlayerViewModel

/**
 * Clean & Unified 2-Level Equalizer & Audio Effects Suite
 *
 * Level 1 (Main View): Essential Graphic EQ on/off, Preset Selector, 5 Frequency Faders,
 * Quick Tone (Bass/Treble), Reset, and entry to Advanced Settings.
 *
 * Level 2 (Advanced View): Parametric Curve, Preamp & Channel Balance, 4D Spatial Audio,
 * Dynamics & Limiter, Acoustic Reverb, Output Profiles, and Real-Time Visualizer.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioEffectsScreen(
    viewModel: PlayerViewModel,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAdvanced by remember { mutableStateOf(false) }

    // Multi-level Back navigation: Advanced -> Main -> Dismiss
    BackHandler(enabled = showAdvanced) {
        showAdvanced = false
    }
    BackHandler(enabled = !showAdvanced) {
        onDismiss()
    }

    val effectsState by viewModel.audioEffectsState.collectAsState()
    val sleepTimer by viewModel.sleepTimerSettings.collectAsState()
    val activeAccent = LocalAuraAccent.current

    var selectedAdvancedTab by remember { mutableIntStateOf(0) }
    val advancedTabs = listOf(
        "Parametric EQ",
        "Preamp & Balance",
        "4D Spatial",
        "Dynamics & Limiter",
        "Acoustics & Reverb",
        "Fidelity & Profiles",
        "Visualizer"
    )

    // Visualizer tap lifecycle: activate only when in Advanced Mode and Visualizer tab is active
    val isVisualizerTabActive = showAdvanced && selectedAdvancedTab == 6
    LaunchedEffect(isVisualizerTabActive) {
        viewModel.setVisualizerActive(isVisualizerTabActive)
    }
    DisposableEffect(Unit) {
        onDispose { viewModel.setVisualizerActive(false) }
    }
    val visualizerData = if (isVisualizerTabActive) {
        val data by viewModel.visualizerData.collectAsState()
        data
    } else {
        remember { FloatArray(0) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AuraDeepBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        if (showAdvanced) showAdvanced = false else onDismiss()
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = AuraOnSurface
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = if (showAdvanced) "ADVANCED AUDIO" else "EQUALIZER",
                        color = AuraOnSurface,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = if (showAdvanced) {
                            "Parametric EQ, 4D Spatial & Acoustics"
                        } else {
                            if (effectsState.equalizer.enabled) {
                                "Active • ${effectsState.equalizer.preset.displayName}"
                            } else {
                                "Equalizer Inactive"
                            }
                        },
                        color = if (effectsState.equalizer.enabled) activeAccent else AuraTextTertiary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Quick Reset EQ Button
            IconButton(onClick = { viewModel.resetEqualizer() }) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reset EQ",
                    tint = AuraOutline
                )
            }
        }

        if (!showAdvanced) {
            // ==========================================
            // LEVEL 1: MAIN EQUALIZER VIEW
            // ==========================================
            MainEqualizerView(
                effectsState = effectsState,
                viewModel = viewModel,
                activeAccent = activeAccent,
                onOpenAdvanced = { showAdvanced = true }
            )
        } else {
            // ==========================================
            // LEVEL 2: ADVANCED EQUALIZER VIEW
            // ==========================================
            ScrollableTabRow(
                selectedTabIndex = selectedAdvancedTab,
                containerColor = AuraDeepBlack,
                contentColor = activeAccent,
                edgePadding = 16.dp,
                divider = {}
            ) {
                advancedTabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedAdvancedTab == index,
                        onClick = { selectedAdvancedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontSize = 13.sp,
                                fontWeight = if (selectedAdvancedTab == index) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedAdvancedTab == index) activeAccent else AuraOnSurfaceVariant
                            )
                        }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                when (selectedAdvancedTab) {
                    0 -> ParametricEqTab(effectsState = effectsState, viewModel = viewModel, accentColor = activeAccent)
                    1 -> PreampAndBalanceTab(effectsState = effectsState, viewModel = viewModel, accentColor = activeAccent)
                    2 -> Spatial4DTab(effectsState = effectsState, viewModel = viewModel, accentColor = activeAccent)
                    3 -> DynamicsTab(effectsState = effectsState, viewModel = viewModel, accentColor = activeAccent)
                    4 -> ReverbAndPlaybackTab(effectsState = effectsState, viewModel = viewModel, sleepTimer = sleepTimer, accentColor = activeAccent)
                    5 -> OutputProfileTab(effectsState = effectsState, viewModel = viewModel, accentColor = activeAccent)
                    6 -> VisualizerTab(effectsState = effectsState, visualizerData = visualizerData, viewModel = viewModel, accentColor = activeAccent)
                }
            }
        }
    }
}

// ==========================================
// LEVEL 1: MAIN EQUALIZER VIEW IMPLEMENTATION
// ==========================================
@Composable
private fun MainEqualizerView(
    effectsState: AudioEffectsState,
    viewModel: PlayerViewModel,
    activeAccent: Color,
    onOpenAdvanced: () -> Unit
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        // 1. Master On/Off Switch Glass Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(AuraSurfaceBlack)
                .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(20.dp))
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(activeAccent.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = activeAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Equalizer Master",
                            color = AuraTextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (effectsState.equalizer.enabled) "Hardware DSP processing enabled" else "Audio passes uncolored",
                            color = AuraTextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
                Switch(
                    checked = effectsState.equalizer.enabled,
                    onCheckedChange = { viewModel.setEqualizerEnabled(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = activeAccent,
                        checkedTrackColor = activeAccent.copy(alpha = 0.5f)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Preset Selection Carousel
        Text(
            text = "SOUND PRESETS",
            color = AuraTextTertiary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(EqualizerPreset.values()) { preset ->
                val isSelected = effectsState.equalizer.preset == preset
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) activeAccent else AuraSurfaceBlack)
                        .border(
                            1.dp,
                            if (isSelected) activeAccent.copy(alpha = 0.6f) else AuraGlassBorderDefault,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable(enabled = effectsState.equalizer.enabled) {
                            viewModel.setEqualizerPreset(preset)
                        }
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = preset.displayName,
                        color = if (isSelected) AuraDeepBlack else (if (effectsState.equalizer.enabled) AuraTextPrimary else AuraTextDisabled),
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. 5-Band Graphic Equalizer Faders Glass Console
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(AuraSurfaceBlack)
                .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(22.dp))
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "FREQUENCY BANDS",
                        color = AuraTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    TextButton(
                        onClick = { viewModel.resetEqualizer() },
                        enabled = effectsState.equalizer.enabled
                    ) {
                        Text(
                            text = "Reset",
                            color = if (effectsState.equalizer.enabled) activeAccent else AuraOutline,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // The 5 Vertical Console Sliders
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    effectsState.equalizer.bands.forEach { band ->
                        val freqLabel = if (band.centerFreqHz >= 1000) "${band.centerFreqHz / 1000}k" else "${band.centerFreqHz}"
                        val gainText = "${if (band.gainDb >= 0) "+" else ""}${(band.gainDb).toInt()}dB"

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.semantics {
                                contentDescription = "Band $freqLabel, gain $gainText"
                            }
                        ) {
                            Text(
                                text = gainText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (effectsState.equalizer.enabled) activeAccent else AuraOutline
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            VerticalEqSlider(
                                value = band.gainMb.toFloat(),
                                onValueChange = { viewModel.setEqualizerBandGain(band.index, it.toInt()) },
                                valueRange = -1500f..1500f,
                                enabled = effectsState.equalizer.enabled,
                                accentColor = activeAccent
                            )

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = freqLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AuraTextSecondary
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 4. Quick Tone Card (Bass & Treble)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(AuraSurfaceBlack)
                .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(20.dp))
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "QUICK TONE",
                    color = AuraTextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Bass
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Bass", color = AuraTextSecondary, fontSize = 13.sp)
                    Text(
                        text = "${if (effectsState.bassTreble.bassLevel >= 0) "+" else ""}${"%.1f".format(effectsState.bassTreble.bassLevel)} dB",
                        color = activeAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = effectsState.bassTreble.bassLevel,
                    onValueChange = { viewModel.setBassTreble(it, effectsState.bassTreble.trebleLevel) },
                    valueRange = -10f..10f,
                    colors = SliderDefaults.colors(thumbColor = activeAccent, activeTrackColor = activeAccent)
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Treble
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Treble", color = AuraTextSecondary, fontSize = 13.sp)
                    Text(
                        text = "${if (effectsState.bassTreble.trebleLevel >= 0) "+" else ""}${"%.1f".format(effectsState.bassTreble.trebleLevel)} dB",
                        color = activeAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = effectsState.bassTreble.trebleLevel,
                    onValueChange = { viewModel.setBassTreble(effectsState.bassTreble.bassLevel, it) },
                    valueRange = -10f..10f,
                    colors = SliderDefaults.colors(thumbColor = activeAccent, activeTrackColor = activeAccent)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 5. Advanced Audio Settings Entry Glass Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(AuraSurfaceBlack)
                .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(20.dp))
                .auraPressable(pressedScale = 0.985f) { onOpenAdvanced() }
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(activeAccent.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = null,
                            tint = activeAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Advanced Audio Settings",
                            color = AuraTextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Parametric EQ, 4D Spatial, Preamp, Balance, Reverb & Profiles",
                            color = AuraTextSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Open Advanced Settings",
                    tint = AuraTextTertiary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

/**
 * Custom Studio Hardware Console Vertical Fader Slider
 */
@Composable
private fun VerticalEqSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    accentColor: Color = AuraPrimary
) {
    var isDragging by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .width(44.dp)
            .height(150.dp)
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                detectVerticalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        val fraction = (1f - (offset.y / size.height)).coerceIn(0f, 1f)
                        val newValue = valueRange.start + fraction * (valueRange.endInclusive - valueRange.start)
                        onValueChange(newValue)
                    },
                    onDragEnd = { isDragging = false },
                    onDragCancel = { isDragging = false },
                    onVerticalDrag = { change, _ ->
                        change.consume()
                        val fraction = (1f - (change.position.y / size.height)).coerceIn(0f, 1f)
                        val newValue = valueRange.start + fraction * (valueRange.endInclusive - valueRange.start)
                        onValueChange(newValue)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        val fraction = ((value - valueRange.start) / (valueRange.endInclusive - valueRange.start)).coerceIn(0f, 1f)

        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val centerX = width / 2f
            val centerY = height / 2f
            val trackWidth = 6.dp.toPx()

            // Background Track
            drawRoundRect(
                color = Color.White.copy(alpha = 0.08f),
                topLeft = Offset(centerX - trackWidth / 2f, 8.dp.toPx()),
                size = androidx.compose.ui.geometry.Size(trackWidth, height - 16.dp.toPx()),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackWidth / 2f, trackWidth / 2f)
            )

            // Center 0dB Tick Line
            drawLine(
                color = Color.White.copy(alpha = 0.25f),
                start = Offset(centerX - 10.dp.toPx(), centerY),
                end = Offset(centerX + 10.dp.toPx(), centerY),
                strokeWidth = 1.5.dp.toPx()
            )

            // Active Track extending from Center 0dB
            val thumbY = (1f - fraction) * (height - 24.dp.toPx()) + 12.dp.toPx()
            val activeColor = if (enabled) accentColor else Color.Gray.copy(alpha = 0.4f)

            if (thumbY < centerY) {
                // Positive gain: center up to thumb
                drawRoundRect(
                    color = activeColor,
                    topLeft = Offset(centerX - trackWidth / 2f, thumbY),
                    size = androidx.compose.ui.geometry.Size(trackWidth, centerY - thumbY),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackWidth / 2f, trackWidth / 2f)
                )
            } else if (thumbY > centerY) {
                // Negative gain: center down to thumb
                drawRoundRect(
                    color = activeColor.copy(alpha = 0.7f),
                    topLeft = Offset(centerX - trackWidth / 2f, centerY),
                    size = androidx.compose.ui.geometry.Size(trackWidth, thumbY - centerY),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(trackWidth / 2f, trackWidth / 2f)
                )
            }

            // Fader Thumb Knob
            val thumbWidth = 28.dp.toPx()
            val thumbHeight = 16.dp.toPx()
            val thumbRadius = 5.dp.toPx()

            // Thumb shadow/glow
            if (isDragging && enabled) {
                drawRoundRect(
                    color = accentColor.copy(alpha = 0.35f),
                    topLeft = Offset(centerX - (thumbWidth + 6.dp.toPx()) / 2f, thumbY - (thumbHeight + 6.dp.toPx()) / 2f),
                    size = androidx.compose.ui.geometry.Size(thumbWidth + 6.dp.toPx(), thumbHeight + 6.dp.toPx()),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(thumbRadius + 3.dp.toPx(), thumbRadius + 3.dp.toPx())
                )
            }

            // Thumb body
            drawRoundRect(
                color = if (enabled) Color(0xFF24242A) else Color(0xFF1A1A1E),
                topLeft = Offset(centerX - thumbWidth / 2f, thumbY - thumbHeight / 2f),
                size = androidx.compose.ui.geometry.Size(thumbWidth, thumbHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(thumbRadius, thumbRadius)
            )

            // Thumb border
            drawRoundRect(
                color = if (enabled) (if (isDragging) accentColor else Color.White.copy(alpha = 0.25f)) else Color.White.copy(alpha = 0.08f),
                topLeft = Offset(centerX - thumbWidth / 2f, thumbY - thumbHeight / 2f),
                size = androidx.compose.ui.geometry.Size(thumbWidth, thumbHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(thumbRadius, thumbRadius),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
            )

            // Thumb center indicator line
            drawLine(
                color = if (enabled) accentColor else Color.Gray.copy(alpha = 0.4f),
                start = Offset(centerX - 8.dp.toPx(), thumbY),
                end = Offset(centerX + 8.dp.toPx(), thumbY),
                strokeWidth = 2.dp.toPx()
            )
        }
    }
}

// ==========================================
// LEVEL 2 TAB 0: PARAMETRIC EQ TAB
// ==========================================
@Composable
private fun ParametricEqTab(
    effectsState: AudioEffectsState,
    viewModel: PlayerViewModel,
    accentColor: Color
) {
    var selectedPeqBandId by remember { mutableStateOf<String?>(null) }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Spacer(modifier = Modifier.height(12.dp))

            EffectSectionCard(
                title = "Parametric Equalizer",
                enabled = effectsState.parametric.enabled,
                onToggle = { viewModel.setParametricEnabled(it) },
                accentColor = accentColor
            ) {
                // Interactive Frequency Response Curve
                ParametricEqCurve(
                    bands = effectsState.parametric.bands,
                    accentColor = accentColor,
                    selectedBandId = selectedPeqBandId,
                    onBandDragged = { id, freq, gain ->
                        effectsState.parametric.bands.find { it.id == id }?.let { b ->
                            viewModel.updateParametricBand(b.copy(frequencyHz = freq, gainDb = gain))
                        }
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Filters (${effectsState.parametric.bands.size})",
                        color = AuraOnSurface,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = {
                        viewModel.addParametricBand(
                            ParametricBand(frequencyHz = 2000f, gainDb = 3f, qFactor = 1.2f, filterType = FilterType.PEAKING)
                        )
                    }) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Add Filter", tint = accentColor)
                    }
                }

                // Filter band chips/controls
                effectsState.parametric.bands.forEachIndexed { idx, band ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selectedPeqBandId == band.id) accentColor.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.04f))
                            .border(1.dp, if (selectedPeqBandId == band.id) accentColor else AuraGlassBorderDefault, RoundedCornerShape(10.dp))
                            .clickable { selectedPeqBandId = band.id }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Band ${idx + 1}: ${band.filterType.displayName}",
                                color = AuraOnSurface,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${band.frequencyHz.toInt()} Hz • ${"%.1f".format(band.gainDb)} dB • Q=${"%.1f".format(band.qFactor)}",
                                color = AuraOnSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Switch(
                                checked = band.enabled,
                                onCheckedChange = { viewModel.updateParametricBand(band.copy(enabled = it)) },
                                modifier = Modifier.size(36.dp),
                                colors = SwitchDefaults.colors(checkedThumbColor = accentColor, checkedTrackColor = accentColor.copy(alpha = 0.5f))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(onClick = { viewModel.removeParametricBand(band.id) }, modifier = Modifier.size(28.dp)) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Remove", tint = AuraOutline, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ==========================================
// LEVEL 2 TAB 1: PREAMP & BALANCE TAB
// ==========================================
@Composable
private fun PreampAndBalanceTab(
    effectsState: AudioEffectsState,
    viewModel: PlayerViewModel,
    accentColor: Color
) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Spacer(modifier = Modifier.height(12.dp))

            // Preamp & Headroom Control
            EffectSectionCard(
                title = "Hardware Preamp & Headroom",
                enabled = effectsState.equalizer.enabled,
                accentColor = accentColor
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Preamp Gain: ${if (effectsState.equalizer.preampGainDb >= 0) "+" else ""}${String.format("%.1f", effectsState.equalizer.preampGainDb)} dB",
                        color = AuraOnSurface,
                        fontSize = 13.sp
                    )
                    Text(
                        text = if (effectsState.equalizer.autoHeadroomEnabled) "Auto Headroom: Active" else "Headroom: Off",
                        color = if (effectsState.equalizer.autoHeadroomEnabled) accentColor else AuraOnSurfaceVariant,
                        fontSize = 11.sp
                    )
                }
                Slider(
                    value = effectsState.equalizer.preampGainDb,
                    onValueChange = { viewModel.setEqualizerPreamp(it) },
                    valueRange = -10f..10f,
                    enabled = effectsState.equalizer.enabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics {
                            contentDescription = "Equalizer Preamp gain ${String.format("%.1f", effectsState.equalizer.preampGainDb)} dB"
                        },
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Left / Right Channel Balance
            EffectSectionCard(
                title = "Stereo Channel Balance",
                enabled = true,
                accentColor = accentColor
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val balText = when {
                        effectsState.balance.balance < -0.05f -> "Left ${(-effectsState.balance.balance * 100).toInt()}%"
                        effectsState.balance.balance > 0.05f -> "Right ${(effectsState.balance.balance * 100).toInt()}%"
                        else -> "Center (0)"
                    }
                    Text(text = "Balance: $balText", color = AuraOnSurface, fontSize = 13.sp)
                    Button(
                        onClick = { viewModel.setBalance(0f) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.08f))
                    ) {
                        Text(text = "Center", color = accentColor, fontSize = 11.sp)
                    }
                }
                Slider(
                    value = effectsState.balance.balance,
                    onValueChange = { viewModel.setBalance(it) },
                    valueRange = -1f..1f,
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Bass & Treble
            EffectSectionCard(
                title = "Tone Filters (Bass / Treble)",
                enabled = true,
                accentColor = accentColor
            ) {
                Text(text = "Bass Level: ${"%.1f".format(effectsState.bassTreble.bassLevel)} dB", color = AuraOnSurface, fontSize = 13.sp)
                Slider(
                    value = effectsState.bassTreble.bassLevel,
                    onValueChange = { viewModel.setBassTreble(it, effectsState.bassTreble.trebleLevel) },
                    valueRange = -10f..10f,
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(text = "Treble Level: ${"%.1f".format(effectsState.bassTreble.trebleLevel)} dB", color = AuraOnSurface, fontSize = 13.sp)
                Slider(
                    value = effectsState.bassTreble.trebleLevel,
                    onValueChange = { viewModel.setBassTreble(effectsState.bassTreble.bassLevel, it) },
                    valueRange = -10f..10f,
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ==========================================
// LEVEL 2 TAB 2: 4D SPATIAL AUDIO TAB
// ==========================================
@Composable
private fun Spatial4DTab(
    effectsState: AudioEffectsState,
    viewModel: PlayerViewModel,
    accentColor: Color
) {
    val spatial = effectsState.spatial4d

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Spacer(modifier = Modifier.height(12.dp))

            EffectSectionCard(
                title = "VINOR 4D Spatial Audio Engine",
                enabled = spatial.enabled,
                onToggle = { viewModel.setSpatial4DSettings(spatial.copy(enabled = it)) },
                accentColor = accentColor
            ) {
                // A/B Preview Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "A/B Preview", color = AuraOnSurfaceVariant, fontSize = 13.sp)
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.06f))
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (!spatial.isPreviewActive) accentColor else Color.Transparent)
                                .clickable { viewModel.setSpatial4DPreview(false) }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Original",
                                color = if (!spatial.isPreviewActive) AuraDeepBlack else AuraOnSurfaceVariant,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (spatial.isPreviewActive) accentColor else Color.Transparent)
                                .clickable { viewModel.setSpatial4DPreview(true) }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "4D Effect",
                                color = if (spatial.isPreviewActive) AuraDeepBlack else AuraOnSurfaceVariant,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Presets Horizontal Row
                Text(text = "Spatial Presets", color = AuraOnSurfaceVariant, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(SpatialPreset.values()) { preset ->
                        val isSelected = spatial.preset == preset
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) accentColor else Color.White.copy(alpha = 0.06f))
                                .clickable { viewModel.setSpatial4DPreset(preset) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = preset.displayName,
                                color = if (isSelected) AuraDeepBlack else AuraOnSurface,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Interactive 2D Spatial Position Radar
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    SpatialPositionRadar(
                        positionX = spatial.positionX,
                        positionY = spatial.positionY,
                        movementMode = spatial.movementMode,
                        accentColor = accentColor,
                        onPositionChanged = { x, y ->
                            viewModel.setSpatial4DSettings(spatial.copy(positionX = x, positionY = y, movementMode = SpatialMovementMode.CUSTOM))
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Movement Modes Selector
                Text(text = "Movement Mode", color = AuraOnSurfaceVariant, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    SpatialMovementMode.values().forEach { mode ->
                        val isSelected = spatial.movementMode == mode
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) accentColor.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.06f))
                                .border(1.dp, if (isSelected) accentColor else Color.Transparent, RoundedCornerShape(6.dp))
                                .clickable { viewModel.setSpatial4DSettings(spatial.copy(movementMode = mode)) }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(text = mode.displayName, color = if (isSelected) accentColor else AuraOnSurfaceVariant, fontSize = 11.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 1. Intensity
                Text(text = "Intensity: ${(spatial.intensity * 100).toInt()}%", color = AuraOnSurface, fontSize = 12.sp)
                Slider(
                    value = spatial.intensity,
                    onValueChange = { viewModel.setSpatial4DSettings(spatial.copy(intensity = it)) },
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                )

                // 2. Width
                Text(text = "Width: ${(spatial.width * 100).toInt()}%", color = AuraOnSurface, fontSize = 12.sp)
                Slider(
                    value = spatial.width,
                    onValueChange = { viewModel.setSpatial4DSettings(spatial.copy(width = it)) },
                    valueRange = 0f..2.5f,
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                )

                // 3. Depth
                Text(text = "Depth: ${(spatial.depth * 100).toInt()}%", color = AuraOnSurface, fontSize = 12.sp)
                Slider(
                    value = spatial.depth,
                    onValueChange = { viewModel.setSpatial4DSettings(spatial.copy(depth = it)) },
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                )

                // 4. Distance
                Text(text = "Distance: ${(spatial.distance * 100).toInt()}%", color = AuraOnSurface, fontSize = 12.sp)
                Slider(
                    value = spatial.distance,
                    onValueChange = { viewModel.setSpatial4DSettings(spatial.copy(distance = it)) },
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                )

                // 5. Rotation Speed
                Text(text = "Rotation Speed: ${(spatial.rotationSpeed * 100).toInt()}%", color = AuraOnSurface, fontSize = 12.sp)
                Slider(
                    value = spatial.rotationSpeed,
                    onValueChange = { viewModel.setSpatial4DSettings(spatial.copy(rotationSpeed = it)) },
                    valueRange = 0f..2f,
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ==========================================
// LEVEL 2 TAB 3: DYNAMICS & LIMITER TAB
// ==========================================
@Composable
private fun DynamicsTab(
    effectsState: AudioEffectsState,
    viewModel: PlayerViewModel,
    accentColor: Color
) {
    val comp = effectsState.compressor
    val lim = effectsState.limiter
    val loud = effectsState.loudness
    val rg = effectsState.replayGain

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Spacer(modifier = Modifier.height(12.dp))

            // Dynamic Range Compressor
            EffectSectionCard(
                title = "Dynamic Compressor",
                enabled = comp.enabled,
                onToggle = { viewModel.setCompressor(comp.copy(enabled = it)) },
                accentColor = accentColor
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Mode", color = AuraOnSurfaceVariant, fontSize = 12.sp)
                    Row {
                        FilterChip(
                            selected = !comp.isAdvancedMode,
                            onClick = { viewModel.setCompressor(comp.copy(isAdvancedMode = false)) },
                            label = { Text("Simple", fontSize = 11.sp) }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        FilterChip(
                            selected = comp.isAdvancedMode,
                            onClick = { viewModel.setCompressor(comp.copy(isAdvancedMode = true)) },
                            label = { Text("Advanced", fontSize = 11.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(text = "Threshold: ${"%.1f".format(comp.thresholdDb)} dB", color = AuraOnSurface, fontSize = 12.sp)
                Slider(
                    value = comp.thresholdDb,
                    onValueChange = { viewModel.setCompressor(comp.copy(thresholdDb = it)) },
                    valueRange = -40f..0f,
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                )

                Text(text = "Ratio: ${"%.1f".format(comp.ratio)}:1", color = AuraOnSurface, fontSize = 12.sp)
                Slider(
                    value = comp.ratio,
                    onValueChange = { viewModel.setCompressor(comp.copy(ratio = it)) },
                    valueRange = 1f..20f,
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                )

                if (comp.isAdvancedMode) {
                    Text(text = "Attack: ${comp.attackMs.toInt()} ms", color = AuraOnSurface, fontSize = 12.sp)
                    Slider(
                        value = comp.attackMs,
                        onValueChange = { viewModel.setCompressor(comp.copy(attackMs = it)) },
                        valueRange = 0.1f..100f,
                        colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                    )

                    Text(text = "Release: ${comp.releaseMs.toInt()} ms", color = AuraOnSurface, fontSize = 12.sp)
                    Slider(
                        value = comp.releaseMs,
                        onValueChange = { viewModel.setCompressor(comp.copy(releaseMs = it)) },
                        valueRange = 10f..1000f,
                        colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                    )
                }

                Text(text = "Makeup Gain: ${"%.1f".format(comp.makeupGainDb)} dB", color = AuraOnSurface, fontSize = 12.sp)
                Slider(
                    value = comp.makeupGainDb,
                    onValueChange = { viewModel.setCompressor(comp.copy(makeupGainDb = it)) },
                    valueRange = 0f..24f,
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Peak Limiter
            EffectSectionCard(
                title = "Brickwall Limiter & Anti-Clipping",
                enabled = lim.enabled,
                onToggle = { viewModel.setLimiter(lim.copy(enabled = it)) },
                accentColor = accentColor
            ) {
                Text(text = "Ceiling: ${"%.1f".format(lim.ceilingDb)} dBFS", color = AuraOnSurface, fontSize = 12.sp)
                Slider(
                    value = lim.ceilingDb,
                    onValueChange = { viewModel.setLimiter(lim.copy(ceilingDb = it)) },
                    valueRange = -12f..0f,
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                )
                Text(
                    text = "Transparently clamps peaks to prevent digital saturation and hardware clipping.",
                    color = AuraOnSurfaceVariant,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Loudness Enhancement
            EffectSectionCard(
                title = "Loudness Enhancement",
                enabled = loud.enabled,
                onToggle = { viewModel.setLoudness(loud.copy(enabled = it)) },
                accentColor = accentColor
            ) {
                Text(text = "Gain: ${loud.gainMb} mB (${loud.gainMb / 100f} dB)", color = AuraOnSurface, fontSize = 12.sp)
                Slider(
                    value = loud.gainMb.toFloat(),
                    onValueChange = { viewModel.setLoudness(loud.copy(gainMb = it.toInt())) },
                    valueRange = 0f..2000f,
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // ReplayGain
            EffectSectionCard(
                title = "ReplayGain Normalization",
                enabled = rg.mode != ReplayGainMode.OFF,
                accentColor = accentColor
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Mode", color = AuraOnSurfaceVariant, fontSize = 12.sp)
                    Row {
                        ReplayGainMode.values().forEach { mode ->
                            FilterChip(
                                selected = rg.mode == mode,
                                onClick = { viewModel.setReplayGain(rg.copy(mode = mode)) },
                                label = { Text(mode.displayName, fontSize = 11.sp) }
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(text = "Preamp Gain: ${"%.1f".format(rg.preampGainDb)} dB", color = AuraOnSurface, fontSize = 12.sp)
                Slider(
                    value = rg.preampGainDb,
                    onValueChange = { viewModel.setReplayGain(rg.copy(preampGainDb = it)) },
                    valueRange = -12f..12f,
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                )

                val tagNote = if (rg.trackGainDb != null) {
                    "Metadata Gain Found: ${rg.trackGainDb} dB (Track) / ${rg.albumGainDb ?: 0f} dB (Album)"
                } else {
                    "No ReplayGain tags in current file. Playback proceeds with neutral gain."
                }
                Text(text = tagNote, color = AuraOnSurfaceVariant, fontSize = 11.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ==========================================
// LEVEL 2 TAB 4: REVERB & PLAYBACK TAB
// ==========================================
@Composable
private fun ReverbAndPlaybackTab(
    effectsState: AudioEffectsState,
    viewModel: PlayerViewModel,
    sleepTimer: com.example.aura.domain.model.audio.SleepTimerSettings,
    accentColor: Color
) {
    val rev = effectsState.reverb
    val virt = effectsState.virtualizer
    val pb = effectsState.playback
    var showReverbMenu by remember { mutableStateOf(false) }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Spacer(modifier = Modifier.height(12.dp))

            // Reverb
            EffectSectionCard(
                title = "Acoustic Reverb",
                enabled = rev.enabled,
                onToggle = { viewModel.setReverb(rev.copy(enabled = it)) },
                accentColor = accentColor
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Room Preset", color = AuraOnSurfaceVariant, fontSize = 12.sp)
                    Box {
                        Button(
                            onClick = { showReverbMenu = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.08f))
                        ) {
                            Text(text = rev.preset.displayName, color = accentColor, fontSize = 12.sp)
                        }
                        DropdownMenu(
                            expanded = showReverbMenu,
                            onDismissRequest = { showReverbMenu = false },
                            modifier = Modifier.background(AuraSurfaceBlack)
                        ) {
                            ReverbPreset.values().forEach { preset ->
                                DropdownMenuItem(
                                    text = { Text(preset.displayName, color = AuraOnSurface, fontSize = 12.sp) },
                                    onClick = {
                                        viewModel.setReverb(rev.copy(preset = preset, enabled = preset != ReverbPreset.OFF))
                                        showReverbMenu = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(text = "Amount: ${(rev.amount * 100).toInt()}%", color = AuraOnSurface, fontSize = 12.sp)
                Slider(
                    value = rev.amount,
                    onValueChange = { viewModel.setReverb(rev.copy(amount = it)) },
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Stereo Expansion & Virtualizer
            EffectSectionCard(
                title = "Stereo Width & Virtualizer",
                enabled = virt.enabled,
                onToggle = { viewModel.setVirtualizer(virt.copy(enabled = it)) },
                accentColor = accentColor
            ) {
                Text(text = "Stereo Width: ${(virt.stereoWidth * 100).toInt()}%", color = AuraOnSurface, fontSize = 12.sp)
                Slider(
                    value = virt.stereoWidth,
                    onValueChange = { viewModel.setVirtualizer(virt.copy(stereoWidth = it)) },
                    valueRange = 0f..2f,
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                )

                Text(text = "Virtualizer Strength: ${virt.strength / 10}%", color = AuraOnSurface, fontSize = 12.sp)
                Slider(
                    value = virt.strength.toFloat(),
                    onValueChange = { viewModel.setVirtualizer(virt.copy(strength = it.toInt())) },
                    valueRange = 0f..1000f,
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Playback Options (Crossfade & Gapless)
            EffectSectionCard(
                title = "Playback Engine Settings",
                enabled = true,
                accentColor = accentColor
            ) {
                // Crossfade
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Crossfade", color = AuraOnSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Switch(
                        checked = pb.crossfadeEnabled,
                        onCheckedChange = { viewModel.setPlaybackSettings(pb.copy(crossfadeEnabled = it)) },
                        colors = SwitchDefaults.colors(checkedThumbColor = accentColor)
                    )
                }
                if (pb.crossfadeEnabled) {
                    Text(text = "Duration: ${pb.crossfadeDurationSeconds} seconds", color = AuraOnSurfaceVariant, fontSize = 12.sp)
                    Slider(
                        value = pb.crossfadeDurationSeconds.toFloat(),
                        onValueChange = { viewModel.setPlaybackSettings(pb.copy(crossfadeDurationSeconds = it.toInt())) },
                        valueRange = 1f..15f,
                        colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Gapless
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Gapless Playback", color = AuraOnSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Eliminate silence between tracks", color = AuraOnSurfaceVariant, fontSize = 11.sp)
                    }
                    Switch(
                        checked = pb.gaplessEnabled,
                        onCheckedChange = { viewModel.setPlaybackSettings(pb.copy(gaplessEnabled = it)) },
                        colors = SwitchDefaults.colors(checkedThumbColor = accentColor)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Sleep Timer
            EffectSectionCard(
                title = "Sleep Timer",
                enabled = sleepTimer.isRunning,
                accentColor = accentColor
            ) {
                if (sleepTimer.isRunning) {
                    val min = sleepTimer.remainingSeconds / 60
                    val sec = sleepTimer.remainingSeconds % 60
                    Text(
                        text = "Stopping in %02d:%02d".format(min, sec),
                        color = accentColor,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { viewModel.cancelSleepTimer() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.08f))
                    ) {
                        Text(text = "Cancel Timer", color = Color(0xFFEF4444), fontSize = 12.sp)
                    }
                } else {
                    Text(text = "Set countdown duration:", color = AuraOnSurfaceVariant, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf(15, 30, 45, 60, 90).forEach { mins ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.06f))
                                    .clickable { viewModel.startSleepTimer(mins, fadeOut = true) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(text = "${mins}m", color = AuraOnSurface, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ==========================================
// LEVEL 2 TAB 5: OUTPUT PROFILE TAB
// ==========================================
@Composable
private fun OutputProfileTab(
    effectsState: AudioEffectsState,
    viewModel: PlayerViewModel,
    accentColor: Color
) {
    val info = effectsState.outputInfo

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Spacer(modifier = Modifier.height(12.dp))

            // Technical Output Fidelity Card
            EffectSectionCard(
                title = "Hardware Audio Output Fidelity",
                enabled = true,
                accentColor = accentColor
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Connected Device", color = AuraOnSurfaceVariant, fontSize = 11.sp)
                        Text(text = info.deviceName, color = AuraOnSurface, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(accentColor.copy(alpha = 0.2f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(text = info.deviceType.displayName, color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Source Quality vs Delivered Output
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "SOURCE QUALITY", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(text = "${info.sourceCodec} ${if (info.isLossless) "Lossless" else "Lossy"}", color = AuraOnSurface, fontSize = 13.sp)
                        if (info.sourceBitDepth > 0) {
                            Text(text = "${info.sourceBitDepth}-bit • ${info.sourceSampleRate / 1000.0} kHz", color = AuraOnSurfaceVariant, fontSize = 11.sp)
                        } else if (info.sourceBitrate > 0) {
                            Text(text = "${info.sourceBitrate / 1000} kbps • ${info.sourceSampleRate / 1000.0} kHz", color = AuraOnSurfaceVariant, fontSize = 11.sp)
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "DELIVERED OUTPUT", color = accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(text = info.outputEncoding, color = AuraOnSurface, fontSize = 13.sp)
                        Text(text = "${info.outputSampleRate / 1000} kHz", color = AuraOnSurfaceVariant, fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .padding(10.dp)
                ) {
                    Text(text = info.explanation, color = AuraOnSurfaceVariant, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Output Device Profiles
            EffectSectionCard(
                title = "Device Profiles",
                enabled = true,
                accentColor = accentColor
            ) {
                Text(
                    text = "VINOR automatically associates audio DSP settings with your output devices.",
                    color = AuraOnSurfaceVariant,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                AudioDeviceType.values().forEach { deviceType ->
                    val isCurrent = effectsState.currentDeviceType == deviceType
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isCurrent) accentColor.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.04f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = deviceType.displayName,
                                color = if (isCurrent) accentColor else AuraOnSurface,
                                fontSize = 13.sp,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                            )
                            if (isCurrent) {
                                Text(text = "Currently Active", color = accentColor, fontSize = 10.sp)
                            }
                        }

                        Button(
                            onClick = { viewModel.saveDeviceProfile(deviceType) },
                            colors = ButtonDefaults.buttonColors(containerColor = if (isCurrent) accentColor else Color.White.copy(alpha = 0.10f))
                        ) {
                            Text(
                                text = "Save Profile",
                                color = if (isCurrent) AuraDeepBlack else AuraOnSurface,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ==========================================
// LEVEL 2 TAB 6: VISUALIZER TAB
// ==========================================
@Composable
private fun VisualizerTab(
    effectsState: AudioEffectsState,
    visualizerData: FloatArray,
    viewModel: PlayerViewModel,
    accentColor: Color
) {
    val vis = effectsState.visualizer

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Spacer(modifier = Modifier.height(12.dp))

            // Real-Time Canvas Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(AuraSurfaceBlack)
                    .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(20.dp))
                    .padding(16.dp)
            ) {
                AuraVisualizerView(
                    audioData = visualizerData,
                    style = vis.style,
                    accentColor = accentColor
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Style Selection Chips
            Text(
                text = "Visualization Style",
                color = AuraOnSurface,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                VisualizerStyle.values().forEach { style ->
                    val isSelected = vis.style == style
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) accentColor else Color.White.copy(alpha = 0.06f))
                            .clickable { viewModel.setVisualizerSettings(vis.copy(style = style)) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = style.displayName,
                            color = if (isSelected) AuraDeepBlack else AuraOnSurface,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ==========================================
// REUSABLE UNIFIED LIQUID GLASS CARD WRAPPER
// ==========================================
@Composable
private fun EffectSectionCard(
    title: String,
    enabled: Boolean,
    onToggle: ((Boolean) -> Unit)? = null,
    accentColor: Color = AuraPrimary,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(AuraSurfaceBlack)
            .border(1.dp, AuraGlassBorderDefault, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = if (enabled) accentColor else AuraOnSurface,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                if (onToggle != null) {
                    Switch(
                        checked = enabled,
                        onCheckedChange = onToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = accentColor,
                            checkedTrackColor = accentColor.copy(alpha = 0.5f)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}
