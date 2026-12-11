package com.example.aura.data.extension

import kotlinx.serialization.Serializable

/**
 * Registry metadata entry for an extension in the Mornye Extension Store.
 */
data class MornyeExtensionItem(
    val id: String,
    val name: String,
    val displayName: String,
    val version: String,
    val description: String,
    val downloadUrl: String,
    val sha256: String = "",
    val category: String = "general",
    val tags: List<String> = emptyList(),
    val isInstalled: Boolean = false,
    val isEnabled: Boolean = true,
    val iconUrl: String? = null,
    val localIconPath: String? = null
)

/**
 * Manifest extracted from an installed extension's manifest.json.
 */
data class MornyeManifest(
    val name: String,
    val displayName: String,
    val version: String,
    val description: String,
    val types: List<String> = emptyList(),
    val iconFile: String? = null,
    val qualityOptions: List<MornyeQualityOption> = emptyList()
)

data class MornyeQualityOption(
    val id: String,
    val label: String,
    val description: String? = null,
    val kind: String? = null
)

/**
 * Song item formatted and returned by Mornye extension search / track lookup.
 */
data class MornyeSongResult(
    val id: String,
    val name: String,
    val artists: String,
    val albumName: String = "",
    val albumArtist: String = "",
    val durationMs: Long = 0L,
    val artworkUrl: String? = null,
    val downloadUrl: String? = null,
    val extensionId: String = ""
)

/**
 * Direct stream or download resolution result from getDownloadUrl or download.
 */
data class MornyeDownloadResult(
    val success: Boolean,
    val url: String? = null,
    val bitrate: Int? = null,
    val extension: String? = null,
    val errorMessage: String? = null,
    val errorType: String? = null
)
