package com.example.aura.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Default Fallback Color Values (Static - VINOR Brand Identity)
val AuraPrimaryAccentDefault = Color(0xFF8B1E2D)

// VINOR Official Brand Design System Tokens
val VinorBgMain = Color(0xFF090909) // Obsidian Black
val VinorBgSecondary = Color(0xFF121212)
val VinorSurfaceElevated = Color(0xFF191416)
val VinorPrimaryAccent = Color(0xFF8B1E2D) // Deep Crimson Red
val VinorCrimsonStrong = Color(0xFFA52B3A)
val VinorRedSoft = Color(0xFFC34A57)
val VinorGlassSurface = Color(0xCC211619)
val VinorTextPrimary = Color(0xFFF5F1F1)
val VinorTextSecondary = Color(0xFFAAA0A2)
val VinorTextMuted = Color(0xFF777174)
val VinorBorder = Color(0xFF35272A)
val VinorSilver = Color(0xFFD5D0D0)

// Dynamic Color Tokens routed directly through LocalAuraColors
// Every Composable reading these tokens will instantly react to System/Light/Dark Theme and Accent Color changes!

val AuraDeepBlack: Color
    @Composable get() = LocalAuraColors.current.deepBlack
val AuraSoftBlack: Color
    @Composable get() = LocalAuraColors.current.softBlack
val AuraSurfaceBlack: Color
    @Composable get() = LocalAuraColors.current.surfaceBlack
val AuraElevated1: Color
    @Composable get() = LocalAuraColors.current.surfaceContainerHigh
val AuraElevated2: Color
    @Composable get() = LocalAuraColors.current.surfaceContainerHighest
val AuraElevated3: Color
    @Composable get() = LocalAuraColors.current.surfaceBright

val AuraTextPrimary: Color
    @Composable get() = LocalAuraColors.current.textPrimary
val AuraTextSecondary: Color
    @Composable get() = LocalAuraColors.current.textSecondary
val AuraTextTertiary: Color
    @Composable get() = LocalAuraColors.current.textTertiary
val AuraTextDisabled: Color
    @Composable get() = LocalAuraColors.current.textDisabled

val AuraGlassSurfaceDefault: Color
    @Composable get() = LocalAuraColors.current.glassSurface
val AuraGlassBorderDefault: Color
    @Composable get() = LocalAuraColors.current.glassBorder
val AuraGlassHighlightDefault: Color
    @Composable get() = LocalAuraColors.current.glassHighlight

// Dynamic Color Tokens routed directly through LocalAuraColors
// Every Composable reading these tokens will instantly react to System/Light/Dark Theme and Accent Color changes!

val AuraSurface: Color
    @Composable get() = LocalAuraColors.current.surface

val AuraSurfaceDim: Color
    @Composable get() = LocalAuraColors.current.surfaceDim

val AuraSurfaceBright: Color
    @Composable get() = LocalAuraColors.current.surfaceBright

val AuraSurfaceContainerLowest: Color
    @Composable get() = LocalAuraColors.current.surfaceContainerLowest

val AuraSurfaceContainerLow: Color
    @Composable get() = LocalAuraColors.current.surfaceContainerLow

val AuraSurfaceContainer: Color
    @Composable get() = LocalAuraColors.current.surfaceContainer

val AuraSurfaceContainerHigh: Color
    @Composable get() = LocalAuraColors.current.surfaceContainerHigh

val AuraSurfaceContainerHighest: Color
    @Composable get() = LocalAuraColors.current.surfaceContainerHighest

val AuraOnSurface: Color
    @Composable get() = LocalAuraColors.current.onSurface

val AuraOnSurfaceVariant: Color
    @Composable get() = LocalAuraColors.current.onSurfaceVariant

val AuraOutline: Color
    @Composable get() = LocalAuraColors.current.outline

val AuraOutlineVariant: Color
    @Composable get() = LocalAuraColors.current.outlineVariant

val AuraPrimary: Color
    @Composable get() = LocalAuraColors.current.primary

val AuraOnPrimary: Color
    @Composable get() = LocalAuraColors.current.onPrimary

val AuraPrimaryContainer: Color
    @Composable get() = LocalAuraColors.current.primaryContainer

val AuraOnPrimaryContainer: Color
    @Composable get() = LocalAuraColors.current.onPrimaryContainer

val AuraPrimaryAccent: Color
    @Composable get() = LocalAuraColors.current.primaryAccent

val AuraSecondary: Color
    @Composable get() = LocalAuraColors.current.secondary

val AuraOnSecondary: Color
    @Composable get() = LocalAuraColors.current.onSecondary

val AuraSecondaryContainer: Color
    @Composable get() = LocalAuraColors.current.secondaryContainer

val AuraOnSecondaryContainer: Color
    @Composable get() = LocalAuraColors.current.onSecondaryContainer

val AuraTertiary: Color
    @Composable get() = LocalAuraColors.current.tertiary

val AuraOnTertiary: Color
    @Composable get() = LocalAuraColors.current.onTertiary

val AuraTertiaryContainer: Color
    @Composable get() = LocalAuraColors.current.tertiaryContainer

val AuraOnTertiaryContainer: Color
    @Composable get() = LocalAuraColors.current.onTertiaryContainer

val AuraError: Color
    @Composable get() = LocalAuraColors.current.error

val AuraOnError: Color
    @Composable get() = LocalAuraColors.current.onError

val AuraGlassSurface: Color
    @Composable get() = LocalAuraColors.current.glassSurface

val AuraGlassBorder: Color
    @Composable get() = LocalAuraColors.current.glassBorder

val AuraScrim: Color
    @Composable get() = LocalAuraColors.current.scrim

// BitChord & design.md Design Tokens
val BitChordOledBlack = Color(0xFF000000)
val BitChordSurfaceDark = Color(0xFF0D0D0F)
val BitChordSurfaceLight = Color(0xFFF7F7F9)
val BitChordSurfaceVariant = Color(0xFF1C1C1E)
val BitChordSurfaceVariantLight = Color(0xFFF2F2F7)
val BitChordOutline = Color(0xFF2C2C2E)
val BitChordOutlineLight = Color(0xFFE5E5EA)
val BitChordSignatureRed = Color(0xFFFA2D48)
val BitChordScrubberActive = Color(0xEBFFFFFF) // rgba(255, 255, 255, 0.92)
val BitChordScrubberInactive = Color(0x42FFFFFF) // rgba(255, 255, 255, 0.26)
val BitChordGlassHighlight = Color(0x2EFFFFFF) // rgba(255, 255, 255, 0.18)
val BitChordGlassTint = Color(0xA6141418) // rgba(20, 20, 24, 0.65)
val BitChordTextUnsungLyric = Color(0x73FFFFFF) // rgba(255, 255, 255, 0.45)
val BitChordTextBackingVocal = Color(0xB8FFFFFF) // rgba(255, 255, 255, 0.72)


