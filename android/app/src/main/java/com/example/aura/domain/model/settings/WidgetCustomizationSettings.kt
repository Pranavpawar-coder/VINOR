package com.example.aura.domain.model.settings

/**
 * Visual styling theme for the AURA home screen widget.
 */
enum class WidgetTheme(val displayName: String, val description: String) {
    GLASS("Liquid Glass", "iOS 18 translucent glass with specular highlights"),
    DEEP_BLACK("Deep Black", "Pure OLED pitch black minimal aesthetic"),
    TRANSPARENT("Transparent", "Completely see-through to your home wallpaper"),
    ARTWORK_REACTIVE("Ambient Mesh", "Dynamic artwork mesh gradient backdrop")
}

/**
 * Corner rounding style for widget container and album artwork.
 */
enum class WidgetCornerRadius(val displayName: String, val radiusDp: Int) {
    ROUNDED("Rounded", 24),
    SQUIRCLE("Squircle", 14),
    SHARP("Sharp", 4)
}

/**
 * Target screen opened when tapping the widget background or artwork.
 */
enum class WidgetLaunchDestination(val displayName: String, val description: String) {
    FULL_PLAYER("Now Playing", "Opens the full cinematic player"),
    HOME("Home Screen", "Opens VINOR home dashboard"),
    LIBRARY("Music Library", "Opens songs and playlist library")
}

/**
 * Persisted customization configuration for all AURA home screen widgets.
 */
data class WidgetCustomizationSettings(
    val theme: WidgetTheme = WidgetTheme.GLASS,
    val cornerRadius: WidgetCornerRadius = WidgetCornerRadius.ROUNDED,
    val showArtwork: Boolean = true,
    val showTitle: Boolean = true,
    val showArtist: Boolean = true,
    val showProgressBar: Boolean = true,
    val showPreviousButton: Boolean = true,
    val showNextButton: Boolean = true,
    val customAccentColor: Int? = null, // null = Auto (from artwork / theme)
    val launchDestination: WidgetLaunchDestination = WidgetLaunchDestination.FULL_PLAYER
) {
    companion object {
        val DEFAULT = WidgetCustomizationSettings()

        val PRESET_ACCENTS = listOf(
            null to "Automatic",
            0xFFFA2D48.toInt() to "Apple Red",
            0xFFCABEFF.toInt() to "Lavender",
            0xFF4CD6FF.toInt() to "Cyan",
            0xFF2DD4BF.toInt() to "Emerald",
            0xFFFB7185.toInt() to "Rose",
            0xFFFBBF24.toInt() to "Amber",
            0xFF8B5CF6.toInt() to "Violet"
        )
    }
}

