package com.example.aura.data.extension

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.ZipInputStream

/**
 * Manages Mornye Extension store registry, package installations (.sflx),
 * lifecycle, and active provider selection.
 */
class MornyeExtensionManager private constructor(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("aura_mornye_extensions", Context.MODE_PRIVATE)

    private val extensionsDir: File = File(context.filesDir, "mornye_extensions").apply {
        if (!exists()) mkdirs()
    }

    private val _extensions = MutableStateFlow<List<MornyeExtensionItem>>(emptyList())
    val extensions: StateFlow<List<MornyeExtensionItem>> = _extensions.asStateFlow()

    companion object {
        private const val TAG = "MornyeExtMgr"
        private const val REGISTRY_URL =
            "https://raw.githubusercontent.com/mornyeapp/Mornye-Extension/main/registry.json"

        @Volatile
        private var instance: MornyeExtensionManager? = null

        fun getInstance(context: Context): MornyeExtensionManager {
            return instance ?: synchronized(this) {
                instance ?: MornyeExtensionManager(context.applicationContext).also {
                    instance = it
                }
            }
        }
    }

    suspend fun initialize() = withContext(Dispatchers.IO) {
        // Bootstrap bundled assets if not yet installed
        bootstrapBundledExtensions()
        loadExtensionsFromRegistry(fetchRemote = false)
    }

    private fun isExtensionEnabled(id: String): Boolean {
        return prefs.getBoolean("enabled_$id", true)
    }

    fun setExtensionEnabled(id: String, enabled: Boolean) {
        prefs.edit().putBoolean("enabled_$id", enabled).apply()
        _extensions.value = _extensions.value.map {
            if (it.id == id) it.copy(isEnabled = enabled) else it
        }
    }

    fun getActiveExtensionIds(): List<String> {
        return _extensions.value
            .filter { it.isInstalled && it.isEnabled }
            .map { it.id }
    }

    fun getExtensionDirectory(id: String): File {
        return File(extensionsDir, id)
    }

    fun getExtensionScriptFile(id: String): File? {
        val script = File(getExtensionDirectory(id), "index.js")
        return if (script.exists() && script.length() > 0) script else null
    }

    fun getInstalledManifest(id: String): MornyeManifest? {
        val manifestFile = File(getExtensionDirectory(id), "manifest.json")
        if (!manifestFile.exists()) return null
        return try {
            val json = JSONObject(manifestFile.readText())
            val qualityList = mutableListOf<MornyeQualityOption>()
            val qArray = json.optJSONArray("qualityOptions") ?: JSONArray()
            for (i in 0 until qArray.length()) {
                val qObj = qArray.optJSONObject(i) ?: continue
                qualityList.add(
                    MornyeQualityOption(
                        id = qObj.optString("id", ""),
                        label = qObj.optString("label", ""),
                        description = qObj.optString("description", "").ifBlank { null },
                        kind = qObj.optString("kind", "").ifBlank { null }
                    )
                )
            }
            val typesList = mutableListOf<String>()
            val tArray = json.optJSONArray("type") ?: JSONArray()
            for (i in 0 until tArray.length()) {
                typesList.add(tArray.optString(i))
            }
            MornyeManifest(
                name = json.optString("name", id),
                displayName = json.optString("displayName", json.optString("name", id)),
                version = json.optString("version", "1.0.0"),
                description = json.optString("description", ""),
                types = typesList,
                iconFile = json.optString("icon", "").ifBlank { null },
                qualityOptions = qualityList
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse manifest for $id", e)
            null
        }
    }

    /**
     * Installs or updates an extension from a .sflx (ZIP) input stream.
     */
    fun installFromStream(id: String, inputStream: InputStream): Boolean {
        return try {
            val targetDir = getExtensionDirectory(id)
            if (targetDir.exists()) {
                targetDir.deleteRecursively()
            }
            targetDir.mkdirs()

            ZipInputStream(inputStream).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    val entryName = entry.name
                    // Prevent path traversal attacks
                    if (!entry.isDirectory && !entryName.contains("..")) {
                        val outFile = File(targetDir, File(entryName).name)
                        outFile.parentFile?.mkdirs()
                        FileOutputStream(outFile).use { out ->
                            zip.copyTo(out)
                        }
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
            }
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error installing extension $id", e)
            false
        }
    }

    suspend fun installExtension(item: MornyeExtensionItem): Boolean = withContext(Dispatchers.IO) {
        var success = false
        // 1. Try bundled asset first (fast & offline)
        val assetName = "${item.id}.sflx"
        val altAssetName = when (item.id) {
            "amazon" -> "amzn.sflx"
            else -> null
        }
        val possibleAssets = listOfNotNull(assetName, altAssetName)
        for (cand in possibleAssets) {
            try {
                context.assets.open("extensions/$cand").use { stream ->
                    success = installFromStream(item.id, stream)
                }
                if (success) break
            } catch (_: Exception) {}
        }

        // 2. If not bundled or remote update requested, download from network
        if (!success && item.downloadUrl.isNotBlank()) {
            try {
                val conn = URL(item.downloadUrl).openConnection() as HttpURLConnection
                conn.connectTimeout = 12000
                conn.readTimeout = 15000
                conn.instanceFollowRedirects = true
                if (conn.responseCode in 200..299) {
                    conn.inputStream.use { stream ->
                        success = installFromStream(item.id, stream)
                    }
                }
                conn.disconnect()
            } catch (e: Exception) {
                Log.e(TAG, "Failed downloading extension ${item.id} from ${item.downloadUrl}", e)
            }
        }

        if (success) {
            prefs.edit().putBoolean("installed_${item.id}", true).apply()
            updateItemsState()
        }
        success
    }

    fun uninstallExtension(id: String): Boolean {
        val targetDir = getExtensionDirectory(id)
        val deleted = if (targetDir.exists()) targetDir.deleteRecursively() else true
        prefs.edit().remove("installed_$id").apply()
        updateItemsState()
        return deleted
    }

    /**
     * Auto-installs essential bundled extensions (JioSaavn & YouTube Music)
     * if not already present on device.
     */
    private fun bootstrapBundledExtensions() {
        val defaultPreinstalls = listOf(
            "jiosaavn" to "jiosaavn.sflx",
            "ytmusic-spotiflac" to "ytmusic-spotiflac.sflx",
            "spotify-web" to "spotify-web.sflx"
        )
        for ((id, assetFile) in defaultPreinstalls) {
            val script = File(getExtensionDirectory(id), "index.js")
            if (!script.exists() || script.length() == 0L) {
                try {
                    context.assets.open("extensions/$assetFile").use { stream ->
                        installFromStream(id, stream)
                        prefs.edit().putBoolean("installed_$id", true).apply()
                        Log.i(TAG, "Bootstrapped bundled extension: $id")
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Bundled asset not found or failed for $assetFile", e)
                }
            }
        }
    }

    suspend fun refreshRegistry(fetchRemote: Boolean = true) = withContext(Dispatchers.IO) {
        loadExtensionsFromRegistry(fetchRemote)
    }

    private suspend fun loadExtensionsFromRegistry(fetchRemote: Boolean) {
        var rawJson: String? = null

        // Try remote registry if requested
        if (fetchRemote) {
            try {
                val conn = URL(REGISTRY_URL).openConnection() as HttpURLConnection
                conn.connectTimeout = 10000
                conn.readTimeout = 10000
                if (conn.responseCode == 200) {
                    rawJson = conn.inputStream.bufferedReader().use { it.readText() }
                }
                conn.disconnect()
            } catch (e: Exception) {
                Log.w(TAG, "Remote registry fetch failed, falling back to local cache", e)
            }
        }

        // Fallback to local bundled registry.json
        if (rawJson == null) {
            try {
                context.assets.open("extensions/registry.json").use { stream ->
                    rawJson = stream.bufferedReader().use { it.readText() }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Local asset registry.json load error", e)
            }
        }

        if (rawJson == null) return

        try {
            val root = JSONObject(rawJson)
            val extArray = root.optJSONArray("extensions") ?: JSONArray()
            val parsedList = mutableListOf<MornyeExtensionItem>()

            for (i in 0 until extArray.length()) {
                val obj = extArray.optJSONObject(i) ?: continue
                val id = obj.optString("id", "")
                if (id.isBlank()) continue

                val tagsList = mutableListOf<String>()
                val tagsArr = obj.optJSONArray("tags") ?: JSONArray()
                for (t in 0 until tagsArr.length()) {
                    tagsList.add(tagsArr.optString(t))
                }

                val installed = File(getExtensionDirectory(id), "index.js").exists()
                val iconFile = File(getExtensionDirectory(id), "icon.png").let { if (it.exists()) it.absolutePath else null }
                    ?: File(getExtensionDirectory(id), "icon.jpg").let { if (it.exists()) it.absolutePath else null }

                parsedList.add(
                    MornyeExtensionItem(
                        id = id,
                        name = obj.optString("name", id),
                        displayName = obj.optString("display_name", id),
                        version = obj.optString("version", "1.0.0"),
                        description = obj.optString("description", ""),
                        downloadUrl = obj.optString("download_url", ""),
                        sha256 = obj.optString("sha256", ""),
                        category = obj.optString("category", "general"),
                        tags = tagsList,
                        isInstalled = installed,
                        isEnabled = isExtensionEnabled(id),
                        localIconPath = iconFile
                    )
                )
            }
            _extensions.value = parsedList
        } catch (e: Exception) {
            Log.e(TAG, "Failed parsing extensions from registry JSON", e)
        }
    }

    private fun updateItemsState() {
        _extensions.value = _extensions.value.map { item ->
            val installed = File(getExtensionDirectory(item.id), "index.js").exists()
            val iconFile = File(getExtensionDirectory(item.id), "icon.png").let { if (it.exists()) it.absolutePath else null }
                ?: File(getExtensionDirectory(item.id), "icon.jpg").let { if (it.exists()) it.absolutePath else null }
            item.copy(
                isInstalled = installed,
                isEnabled = isExtensionEnabled(item.id),
                localIconPath = iconFile
            )
        }
    }
}
