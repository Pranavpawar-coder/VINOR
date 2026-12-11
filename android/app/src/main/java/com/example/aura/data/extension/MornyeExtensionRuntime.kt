package com.example.aura.data.extension

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.webkit.JavascriptInterface
import android.webkit.WebView
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.resume

/**
 * Sandboxed JavaScript Execution Engine for Mornye Extensions.
 *
 * Runs inside a headless Android WebView with an optimized synchronous native bridge
 * exposing Mornye's Host ABI: http, file, storage, log, utils, and registerExtension.
 */
class MornyeExtensionRuntime(
    private val context: Context,
    private val extensionManager: MornyeExtensionManager
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val loadedInstances = mutableMapOf<String, ExtensionInstance>()

    companion object {
        private const val TAG = "MornyeRuntime"
    }

    private data class ExtensionInstance(
        val id: String,
        val webView: WebView,
        val readyDeferred: CompletableDeferred<Boolean>
    )

    /**
     * Initializes and loads the extension script into a sandboxed WebView context.
     */
    suspend fun getOrLoadExtension(extensionId: String): Boolean = withContext(Dispatchers.Main) {
        val existing = loadedInstances[extensionId]
        if (existing != null) {
            return@withContext existing.readyDeferred.await()
        }

        val scriptFile = extensionManager.getExtensionScriptFile(extensionId)
        if (scriptFile == null) {
            Log.e(TAG, "Cannot load $extensionId: index.js not found")
            return@withContext false
        }

        val readyDeferred = CompletableDeferred<Boolean>()
        val webView = createHeadlessWebView(extensionId, readyDeferred)
        val instance = ExtensionInstance(extensionId, webView, readyDeferred)
        loadedInstances[extensionId] = instance

        try {
            val scriptContent = scriptFile.readText()
            val bootstrapHtml = buildBootstrapHtml(scriptContent)
            webView.loadDataWithBaseURL("https://aura.local/", bootstrapHtml, "text/html", "UTF-8", null)
            readyDeferred.await()
        } catch (e: Exception) {
            Log.e(TAG, "Failed loading extension $extensionId", e)
            readyDeferred.complete(false)
            false
        }
    }

    /**
     * Executes track search through the extension.
     */
    suspend fun searchTracks(extensionId: String, query: String, limit: Int = 20): List<MornyeSongResult> {
        val loaded = getOrLoadExtension(extensionId)
        if (!loaded) return emptyList()

        val instance = loadedInstances[extensionId] ?: return emptyList()
        val escapedQuery = JSONObject.quote(query)

        val jsCode = """
            (function() {
                try {
                    if (!window.__aura_extension) return JSON.stringify({ error: 'Not loaded' });
                    var ext = window.__aura_extension;
                    var results = null;
                    if (typeof ext.searchTracks === 'function') {
                        results = ext.searchTracks($escapedQuery, $limit);
                    } else if (typeof ext.customSearch === 'function') {
                        results = ext.customSearch($escapedQuery, 'tracks', 1, $limit);
                    }
                    return JSON.stringify({ success: true, items: results || [] });
                } catch(e) {
                    return JSON.stringify({ success: false, error: e.message || String(e) });
                }
            })()
        """.trimIndent()

        val rawResult = evaluateJs(instance.webView, jsCode)
        return parseSearchResults(rawResult, extensionId)
    }

    /**
     * Obtains direct stream/download URL for a track using extension.
     */
    suspend fun getDownloadUrl(extensionId: String, trackId: String, quality: String = "AAC_320"): MornyeDownloadResult? {
        val loaded = getOrLoadExtension(extensionId)
        if (!loaded) return null

        val instance = loadedInstances[extensionId] ?: return null
        val escapedId = JSONObject.quote(trackId)
        val escapedQuality = JSONObject.quote(quality)

        val jsCode = """
            (function() {
                try {
                    if (!window.__aura_extension) return JSON.stringify({ success: false, error: 'Not loaded' });
                    var ext = window.__aura_extension;
                    if (typeof ext.getDownloadUrl === 'function') {
                        var res = ext.getDownloadUrl($escapedId, $escapedQuality, {});
                        return JSON.stringify(res || { success: false });
                    }
                    return JSON.stringify({ success: false, error: 'getDownloadUrl not supported' });
                } catch(e) {
                    return JSON.stringify({ success: false, error: e.message || String(e) });
                }
            })()
        """.trimIndent()

        val rawResult = evaluateJs(instance.webView, jsCode)
        return parseDownloadResult(rawResult)
    }

    /**
     * Checks if a track is available in this provider's catalog.
     */
    suspend fun checkAvailability(extensionId: String, title: String, artist: String, durationMs: Long): MornyeDownloadResult? {
        val loaded = getOrLoadExtension(extensionId)
        if (!loaded) return null

        val instance = loadedInstances[extensionId] ?: return null
        val escapedTitle = JSONObject.quote(title)
        val escapedArtist = JSONObject.quote(artist)

        val jsCode = """
            (function() {
                try {
                    if (!window.__aura_extension || typeof window.__aura_extension.checkAvailability !== 'function') {
                        return JSON.stringify({ available: false });
                    }
                    var res = window.__aura_extension.checkAvailability($escapedTitle, $escapedArtist, $durationMs);
                    return JSON.stringify(res || { available: false });
                } catch(e) {
                    return JSON.stringify({ available: false, error: e.message });
                }
            })()
        """.trimIndent()

        val rawResult = evaluateJs(instance.webView, jsCode)
        return try {
            val json = JSONObject(unescapeJsString(rawResult))
            if (json.optBoolean("available", false)) {
                val trackId = json.optString("track_id", "")
                getDownloadUrl(extensionId, trackId)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun evaluateJs(webView: WebView, script: String): String =
        suspendCancellableCoroutine { continuation ->
            mainHandler.post {
                webView.evaluateJavascript(script) { result ->
                    continuation.resume(result ?: "null")
                }
            }
        }

    private fun parseSearchResults(rawJson: String, extensionId: String): List<MornyeSongResult> {
        return try {
            val unescaped = unescapeJsString(rawJson)
            val root = JSONObject(unescaped)
            if (!root.optBoolean("success", false)) return emptyList()

            val rawItems = root.opt("items")
            val itemsArray = when (rawItems) {
                is JSONArray -> rawItems
                is JSONObject -> rawItems.optJSONArray("results") ?: rawItems.optJSONArray("items") ?: JSONArray()
                else -> JSONArray()
            }

            val list = mutableListOf<MornyeSongResult>()
            for (i in 0 until itemsArray.length()) {
                val obj = itemsArray.optJSONObject(i) ?: continue
                val id = obj.optString("id", "").ifBlank { obj.optString("track_id", "") }
                val title = obj.optString("name", "").ifBlank { obj.optString("title", "") }
                val artist = obj.optString("artists", "").ifBlank { obj.optString("artist", "") }
                val album = obj.optString("album_name", "").ifBlank { obj.optString("album", "") }
                val duration = obj.optLong("duration_ms", 0L).let { if (it > 0) it else obj.optLong("duration", 0L) * 1000L }
                val art = obj.optString("artwork_url", "").ifBlank { obj.optString("artwork", "") }
                val dlUrl = obj.optString("download_url", "")

                if (id.isNotBlank() && title.isNotBlank()) {
                    list.add(
                        MornyeSongResult(
                            id = id,
                            name = title,
                            artists = artist,
                            albumName = album,
                            durationMs = duration,
                            artworkUrl = art.ifBlank { null },
                            downloadUrl = dlUrl.ifBlank { null },
                            extensionId = extensionId
                        )
                    )
                }
            }
            list
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing search results", e)
            emptyList()
        }
    }

    private fun parseDownloadResult(rawJson: String): MornyeDownloadResult {
        return try {
            val unescaped = unescapeJsString(rawJson)
            val root = JSONObject(unescaped)
            MornyeDownloadResult(
                success = root.optBoolean("success", false),
                url = root.optString("url", "").ifBlank { null },
                bitrate = root.optInt("bitrate", 320),
                extension = root.optString("extension", ".m4a"),
                errorMessage = root.optString("error_message", "").ifBlank { root.optString("error", "").ifBlank { null } },
                errorType = root.optString("error_type", "").ifBlank { null }
            )
        } catch (e: Exception) {
            MornyeDownloadResult(success = false, errorMessage = e.message)
        }
    }

    private fun unescapeJsString(jsOutput: String): String {
        var str = jsOutput.trim()
        if (str.startsWith("\"") && str.endsWith("\"")) {
            str = str.substring(1, str.length - 1)
                .replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t")
        }
        return str
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun createHeadlessWebView(
        extensionId: String,
        readyDeferred: CompletableDeferred<Boolean>
    ): WebView {
        val webView = WebView(context.applicationContext)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.databaseEnabled = true

        val bridge = AuraNativeBridge(context, extensionId) {
            readyDeferred.complete(true)
        }
        webView.addJavascriptInterface(bridge, "auraBridge")
        return webView
    }

    private fun buildBootstrapHtml(extensionJs: String): String {
        return """
            <!DOCTYPE html>
            <html>
            <head><meta charset="utf-8"></head>
            <body>
            <script>
            // Mornye / SpotiFLAC Host Environment Polyfill
            window.__aura_extension = null;
            window.registerExtension = function(ext) {
                window.__aura_extension = ext;
                if (window.auraBridge && window.auraBridge.onRegistered) {
                    window.auraBridge.onRegistered();
                }
            };

            window.http = {
                get: function(url, headers) {
                    try {
                        var res = window.auraBridge.httpGet(url, JSON.stringify(headers || {}));
                        return JSON.parse(res);
                    } catch(e) {
                        return { ok: false, status: 0, body: e.message };
                    }
                },
                post: function(url, body, headers) {
                    try {
                        var b = typeof body === 'string' ? body : JSON.stringify(body || {});
                        var res = window.auraBridge.httpPost(url, b, JSON.stringify(headers || {}));
                        return JSON.parse(res);
                    } catch(e) {
                        return { ok: false, status: 0, body: e.message };
                    }
                }
            };

            window.storage = {
                get: function(key) {
                    return window.auraBridge.storageGet(key);
                },
                set: function(key, val) {
                    window.auraBridge.storageSet(key, String(val));
                }
            };

            window.file = {
                download: function(url, outputPath, options) {
                    try {
                        var res = window.auraBridge.fileDownload(url, outputPath, JSON.stringify(options || {}));
                        return JSON.parse(res);
                    } catch(e) {
                        return { success: false, error: e.message };
                    }
                }
            };

            window.utils = {
                isDownloadCancelled: function() { return false; },
                sleep: function(ms) {}
            };

            window.log = {
                debug: function() { window.auraBridge.log('debug', Array.prototype.slice.call(arguments).join(' ')); },
                info: function() { window.auraBridge.log('info', Array.prototype.slice.call(arguments).join(' ')); },
                warn: function() { window.auraBridge.log('warn', Array.prototype.slice.call(arguments).join(' ')); },
                error: function() { window.auraBridge.log('error', Array.prototype.slice.call(arguments).join(' ')); }
            };
            </script>
            <script>
            // Extension Source
            try {
                $extensionJs
            } catch(extErr) {
                console.error('Extension execution error', extErr);
            }
            </script>
            </body>
            </html>
        """.trimIndent()
    }

    /**
     * Native bridge responding synchronously to JavaScript runtime calls.
     */
    private class AuraNativeBridge(
        private val context: Context,
        private val extensionId: String,
        private val onReady: () -> Unit
    ) {
        private val prefs = context.getSharedPreferences("mornye_store_$extensionId", Context.MODE_PRIVATE)

        @JavascriptInterface
        fun onRegistered() {
            Log.i(TAG, "Extension $extensionId registered successfully")
            onReady()
        }

        @JavascriptInterface
        fun log(level: String, msg: String) {
            Log.d("MornyeExt[$extensionId]", "[$level] $msg")
        }

        @JavascriptInterface
        fun storageGet(key: String): String? {
            return prefs.getString(key, null)
        }

        @JavascriptInterface
        fun storageSet(key: String, value: String) {
            prefs.edit().putString(key, value).apply()
        }

        @JavascriptInterface
        fun httpGet(urlStr: String, headersJson: String): String {
            return try {
                val conn = URL(urlStr).openConnection() as HttpURLConnection
                conn.requestMethod = "GET"
                conn.connectTimeout = 12000
                conn.readTimeout = 15000
                conn.instanceFollowRedirects = true

                val headersObj = JSONObject(headersJson)
                val keys = headersObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    conn.setRequestProperty(k, headersObj.getString(k))
                }

                val code = conn.responseCode
                val ok = code in 200..299
                val stream = if (ok) conn.inputStream else (conn.errorStream ?: conn.inputStream)
                val body = stream.bufferedReader().use { it.readText() }

                val respHeaders = JSONObject()
                for ((key, values) in conn.headerFields) {
                    if (key != null && values.isNotEmpty()) {
                        respHeaders.put(key, values.joinToString(", "))
                    }
                }
                conn.disconnect()

                JSONObject().apply {
                    put("ok", ok)
                    put("status", code)
                    put("statusCode", code)
                    put("body", body)
                    put("headers", respHeaders)
                }.toString()
            } catch (e: Exception) {
                JSONObject().apply {
                    put("ok", false)
                    put("status", 0)
                    put("statusCode", 0)
                    put("body", e.message ?: "Failed")
                    put("headers", JSONObject())
                }.toString()
            }
        }

        @JavascriptInterface
        fun httpPost(urlStr: String, bodyStr: String, headersJson: String): String {
            return try {
                val conn = URL(urlStr).openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.connectTimeout = 12000
                conn.readTimeout = 15000
                conn.doOutput = true
                conn.instanceFollowRedirects = true

                val headersObj = JSONObject(headersJson)
                val keys = headersObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    conn.setRequestProperty(k, headersObj.getString(k))
                }

                conn.outputStream.use { out ->
                    out.write(bodyStr.toByteArray(Charsets.UTF_8))
                }

                val code = conn.responseCode
                val ok = code in 200..299
                val stream = if (ok) conn.inputStream else (conn.errorStream ?: conn.inputStream)
                val respBody = stream.bufferedReader().use { it.readText() }
                conn.disconnect()

                JSONObject().apply {
                    put("ok", ok)
                    put("status", code)
                    put("statusCode", code)
                    put("body", respBody)
                }.toString()
            } catch (e: Exception) {
                JSONObject().apply {
                    put("ok", false)
                    put("status", 0)
                    put("body", e.message ?: "Failed")
                }.toString()
            }
        }

        @JavascriptInterface
        fun fileDownload(urlStr: String, outputPath: String, optionsJson: String): String {
            return try {
                val conn = URL(urlStr).openConnection() as HttpURLConnection
                conn.connectTimeout = 15000
                conn.readTimeout = 30000
                conn.instanceFollowRedirects = true

                val options = JSONObject(optionsJson)
                val headersObj = options.optJSONObject("headers")
                if (headersObj != null) {
                    val keys = headersObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        conn.setRequestProperty(k, headersObj.getString(k))
                    }
                }

                val targetFile = File(outputPath)
                targetFile.parentFile?.mkdirs()

                conn.inputStream.use { input ->
                    targetFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                conn.disconnect()

                JSONObject().apply {
                    put("success", true)
                    put("path", outputPath)
                }.toString()
            } catch (e: Exception) {
                JSONObject().apply {
                    put("success", false)
                    put("error", e.message ?: "Download failed")
                }.toString()
            }
        }
    }
}
