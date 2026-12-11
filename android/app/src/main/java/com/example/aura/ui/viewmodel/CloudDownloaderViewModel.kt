package com.example.aura.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aura.data.cloud.SpotifyMetadataResolver
import com.example.aura.data.download.AuraDownloadEngine
import com.example.aura.data.extension.MornyeExtensionItem
import com.example.aura.domain.model.cloud.AudioQuality
import com.example.aura.domain.model.cloud.CloudCollection
import com.example.aura.domain.model.cloud.CloudTrack
import com.example.aura.domain.model.cloud.DownloadServer
import com.example.aura.domain.model.cloud.DownloadStatus
import com.example.aura.domain.model.cloud.DownloadTask
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CloudDownloaderViewModel(
    private val downloadEngine: AuraDownloadEngine,
    private val metadataResolver: SpotifyMetadataResolver = SpotifyMetadataResolver()
) : ViewModel() {

    val extensionManager = downloadEngine.extensionManager
    val extensionRuntime = downloadEngine.extensionRuntime
    val extensions: StateFlow<List<MornyeExtensionItem>> = extensionManager.extensions

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isResolving = MutableStateFlow(false)
    val isResolving: StateFlow<Boolean> = _isResolving.asStateFlow()

    private val _resolvedCollection = MutableStateFlow<CloudCollection?>(null)
    val resolvedCollection: StateFlow<CloudCollection?> = _resolvedCollection.asStateFlow()

    private val _selectedQuality = MutableStateFlow(AudioQuality.LOSSLESS_FLAC)
    val selectedQuality: StateFlow<AudioQuality> = _selectedQuality.asStateFlow()

    private val _selectedServer = MutableStateFlow(DownloadServer.AUTO)
    val selectedServer: StateFlow<DownloadServer> = _selectedServer.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _customExtensionUrl = MutableStateFlow("")
    val customExtensionUrl: StateFlow<String> = _customExtensionUrl.asStateFlow()

    val allTasks: StateFlow<List<DownloadTask>> = downloadEngine.tasks

    val activeTasks: StateFlow<List<DownloadTask>> = downloadEngine.tasks.map { list ->
        list.filter { it.status != DownloadStatus.COMPLETED && it.status != DownloadStatus.CANCELLED }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val completedTasks: StateFlow<List<DownloadTask>> = downloadEngine.tasks.map { list ->
        list.filter { it.status == DownloadStatus.COMPLETED }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateQuery(query: String) {
        _searchQuery.value = query
        _errorMessage.value = null
    }

    fun setQuality(quality: AudioQuality) {
        _selectedQuality.value = quality
    }

    fun setServer(server: DownloadServer) {
        _selectedServer.value = server
    }

    fun setCustomExtension(url: String) {
        _customExtensionUrl.value = url
        downloadEngine.streamResolver.setCustomExtensionUrl(url)
    }

    fun installExtension(item: MornyeExtensionItem) {
        viewModelScope.launch {
            extensionManager.installExtension(item)
        }
    }

    fun uninstallExtension(extensionId: String) {
        extensionManager.uninstallExtension(extensionId)
    }

    fun toggleExtension(extensionId: String, enabled: Boolean) {
        extensionManager.setExtensionEnabled(extensionId, enabled)
    }

    fun refreshExtensions(fetchRemote: Boolean = true) {
        viewModelScope.launch {
            extensionManager.refreshRegistry(fetchRemote)
        }
    }

    fun resolveInput(input: String = _searchQuery.value) {
        val q = input.trim()
        if (q.isBlank()) return

        viewModelScope.launch {
            _isResolving.value = true
            _errorMessage.value = null
            try {
                // 1. Try Spotify resolver (for Spotify links or default metadata search)
                val result = metadataResolver.resolveInput(q)
                if (result.isSuccess) {
                    _resolvedCollection.value = result.getOrNull()
                    return@launch
                }

                // 2. If Spotify resolution didn't succeed, search through active Mornye Extensions
                val activeExts = extensionManager.getActiveExtensionIds()
                val extTracks = mutableListOf<CloudTrack>()

                for (extId in activeExts) {
                    try {
                        val songs = extensionRuntime.searchTracks(extId, q, 15)
                        for (s in songs) {
                            extTracks.add(
                                CloudTrack(
                                    id = "${extId}_${s.id}",
                                    title = s.name,
                                    artist = s.artists,
                                    album = s.albumName,
                                    durationMs = s.durationMs,
                                    coverUrl = s.artworkUrl,
                                    sourceUrl = s.downloadUrl ?: "",
                                    sourceType = extId
                                )
                            )
                        }
                    } catch (e: Exception) {
                        android.util.Log.w("CloudDownloaderVM", "Failed search on extension $extId", e)
                    }
                }

                if (extTracks.isNotEmpty()) {
                    _resolvedCollection.value = CloudCollection(
                        id = "mornye_${System.currentTimeMillis()}",
                        title = "Results for \"$q\"",
                        creator = "Mornye Extensions",
                        type = "search",
                        coverUrl = extTracks.firstOrNull()?.coverUrl,
                        totalTracks = extTracks.size,
                        tracks = extTracks
                    )
                } else {
                    _errorMessage.value = result.exceptionOrNull()?.message ?: "No songs found for '$q'"
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "An unexpected error occurred"
            } finally {
                _isResolving.value = false
            }
        }
    }

    fun downloadTrack(
        track: CloudTrack,
        quality: AudioQuality = _selectedQuality.value,
        server: DownloadServer = _selectedServer.value
    ) {
        downloadEngine.enqueue(track, quality, server)
    }

    fun downloadAll(
        tracks: List<CloudTrack>,
        quality: AudioQuality = _selectedQuality.value,
        server: DownloadServer = _selectedServer.value
    ) {
        if (tracks.isNotEmpty()) {
            downloadEngine.enqueueAll(tracks, quality, server)
        }
    }

    fun deleteSong(taskId: String) {
        viewModelScope.launch {
            downloadEngine.deleteDownloadedSong(taskId)
        }
    }

    fun pauseDownload(taskId: String) {
        downloadEngine.pause(taskId)
    }

    fun resumeDownload(taskId: String) {
        downloadEngine.resume(taskId)
    }

    fun cancelDownload(taskId: String) {
        downloadEngine.cancel(taskId)
    }

    fun retryDownload(taskId: String) {
        downloadEngine.retry(taskId)
    }

    fun clearCompleted() {
        downloadEngine.clearCompleted()
    }
}
