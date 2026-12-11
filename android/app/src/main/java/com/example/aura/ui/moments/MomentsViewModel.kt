package com.example.aura.ui.moments

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aura.data.local.entity.ListeningHistoryEntity
import com.example.aura.data.local.entity.TimeCapsuleEntity
import com.example.aura.domain.model.Song
import com.example.aura.domain.repository.MusicRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

class MomentsViewModel(
    private val musicRepository: MusicRepository
) : ViewModel() {

    private val _currentTab = MutableStateFlow(MomentsTab.DAILY)
    val currentTab: StateFlow<MomentsTab> = _currentTab.asStateFlow()

    private val _selectedDateMillis = MutableStateFlow(MomentsEngine.getDayStartMillis(System.currentTimeMillis()))
    val selectedDateMillis: StateFlow<Long> = _selectedDateMillis.asStateFlow()

    private val _selectedWeekMillis = MutableStateFlow(MomentsEngine.getWeekStartMillis(System.currentTimeMillis()))
    val selectedWeekMillis: StateFlow<Long> = _selectedWeekMillis.asStateFlow()

    private val _dailySoundtrack = MutableStateFlow<DailySoundtrack?>(null)
    val dailySoundtrack: StateFlow<DailySoundtrack?> = _dailySoundtrack.asStateFlow()

    private val _weeklyRewind = MutableStateFlow<WeeklyRewind?>(null)
    val weeklyRewind: StateFlow<WeeklyRewind?> = _weeklyRewind.asStateFlow()

    private val _musicalIdentity = MutableStateFlow<MusicalIdentity?>(null)
    val musicalIdentity: StateFlow<MusicalIdentity?> = _musicalIdentity.asStateFlow()

    private val _smartMoments = MutableStateFlow<List<SmartMoment>>(emptyList())
    val smartMoments: StateFlow<List<SmartMoment>> = _smartMoments.asStateFlow()

    val timeCapsules: StateFlow<List<TimeCapsuleEntity>> = musicRepository.getAllTimeCapsules()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        refreshAll()
    }

    fun selectTab(tab: MomentsTab) {
        _currentTab.value = tab
    }

    fun previousDay() {
        val cal = Calendar.getInstance().apply {
            timeInMillis = _selectedDateMillis.value
            add(Calendar.DAY_OF_YEAR, -1)
        }
        _selectedDateMillis.value = cal.timeInMillis
        loadDailySoundtrack()
    }

    fun nextDay() {
        val today = MomentsEngine.getDayStartMillis(System.currentTimeMillis())
        if (_selectedDateMillis.value < today) {
            val cal = Calendar.getInstance().apply {
                timeInMillis = _selectedDateMillis.value
                add(Calendar.DAY_OF_YEAR, 1)
            }
            _selectedDateMillis.value = cal.timeInMillis
            loadDailySoundtrack()
        }
    }

    fun goToToday() {
        _selectedDateMillis.value = MomentsEngine.getDayStartMillis(System.currentTimeMillis())
        loadDailySoundtrack()
    }

    fun previousWeek() {
        val cal = Calendar.getInstance().apply {
            timeInMillis = _selectedWeekMillis.value
            add(Calendar.WEEK_OF_YEAR, -1)
        }
        _selectedWeekMillis.value = cal.timeInMillis
        loadWeeklyRewind()
    }

    fun nextWeek() {
        val thisWeek = MomentsEngine.getWeekStartMillis(System.currentTimeMillis())
        if (_selectedWeekMillis.value < thisWeek) {
            val cal = Calendar.getInstance().apply {
                timeInMillis = _selectedWeekMillis.value
                add(Calendar.WEEK_OF_YEAR, 1)
            }
            _selectedWeekMillis.value = cal.timeInMillis
            loadWeeklyRewind()
        }
    }

    fun goToThisWeek() {
        _selectedWeekMillis.value = MomentsEngine.getWeekStartMillis(System.currentTimeMillis())
        loadWeeklyRewind()
    }

    fun refreshAll() {
        viewModelScope.launch {
            _isLoading.value = true
            loadDailySoundtrack()
            loadWeeklyRewind()
            loadMusicalIdentityAndSmartMoments()
            _isLoading.value = false
        }
    }

    private fun loadDailySoundtrack() {
        viewModelScope.launch(Dispatchers.IO) {
            val dayStart = MomentsEngine.getDayStartMillis(_selectedDateMillis.value)
            val dayEnd = MomentsEngine.getDayEndMillis(_selectedDateMillis.value)

            val dayHistory = musicRepository.getListeningHistoryBetweenSync(dayStart, dayEnd)
            val allSongs = musicRepository.getAllListeningHistorySync() // Get all history to map
            val songList = musicRepository.getAllListeningHistorySync().map { it.songId }.distinct()
            val songs = musicRepository.getListeningHistoryBetweenSync(0L, System.currentTimeMillis())

            // Fetch actual songs map
            val allAppSongs = try {
                val flow = musicRepository.getAllSongs()
                var list: List<Song> = emptyList()
                val job = viewModelScope.launch { flow.collect { list = it } }
                kotlinx.coroutines.delay(10)
                job.cancel()
                list.associateBy { it.id }
            } catch (_: Exception) {
                emptyMap()
            }

            val isSaved = musicRepository.isTimeCapsuleSaved(dayStart, "DAILY")
            val soundtrack = MomentsEngine.computeDailySoundtrack(
                targetDateMillis = dayStart,
                historyList = dayHistory,
                songMap = allAppSongs,
                isSaved = isSaved
            )

            withContext(Dispatchers.Main) {
                _dailySoundtrack.value = soundtrack
            }
        }
    }

    private fun loadWeeklyRewind() {
        viewModelScope.launch(Dispatchers.IO) {
            val weekStart = MomentsEngine.getWeekStartMillis(_selectedWeekMillis.value)
            val weekEnd = MomentsEngine.getWeekEndMillis(_selectedWeekMillis.value)

            val weekHistory = musicRepository.getListeningHistoryBetweenSync(weekStart, weekEnd)
            val allHistory = musicRepository.getAllListeningHistorySync()

            val allAppSongs = try {
                val flow = musicRepository.getAllSongs()
                var list: List<Song> = emptyList()
                val job = viewModelScope.launch { flow.collect { list = it } }
                kotlinx.coroutines.delay(10)
                job.cancel()
                list.associateBy { it.id }
            } catch (_: Exception) {
                emptyMap()
            }

            val isSaved = musicRepository.isTimeCapsuleSaved(weekStart, "WEEKLY")
            val rewind = MomentsEngine.computeWeeklyRewind(
                targetTimestamp = weekStart,
                historyList = weekHistory,
                allHistoryList = allHistory,
                songMap = allAppSongs,
                isSaved = isSaved
            )

            withContext(Dispatchers.Main) {
                _weeklyRewind.value = rewind
            }
        }
    }

    private fun loadMusicalIdentityAndSmartMoments() {
        viewModelScope.launch(Dispatchers.IO) {
            val allHistory = musicRepository.getAllListeningHistorySync()

            val allAppSongs = try {
                val flow = musicRepository.getAllSongs()
                var list: List<Song> = emptyList()
                val job = viewModelScope.launch { flow.collect { list = it } }
                kotlinx.coroutines.delay(10)
                job.cancel()
                list.associateBy { it.id }
            } catch (_: Exception) {
                emptyMap()
            }

            val identity = MomentsEngine.computeMusicalIdentity(allHistory, allAppSongs)
            val smart = MomentsEngine.computeSmartMoments(allHistory, allAppSongs)

            withContext(Dispatchers.Main) {
                _musicalIdentity.value = identity
                _smartMoments.value = smart
            }
        }
    }

    fun saveDailyToTimeCapsule(soundtrack: DailySoundtrack) {
        viewModelScope.launch(Dispatchers.IO) {
            val json = JSONObject().apply {
                put("dateLabel", soundtrack.dateLabel)
                put("totalTracks", soundtrack.totalTracksPlayed)
                put("totalDurationMs", soundtrack.totalDurationMs)
                put("mostPlayedTrack", soundtrack.mostPlayedTrack?.title ?: "None")
                put("favoriteArtist", soundtrack.favoriteArtist ?: "None")
                put("albumsExplored", JSONArray(soundtrack.albumsExplored))
            }.toString()

            val entity = TimeCapsuleEntity(
                title = "Daily Soundtrack — ${soundtrack.dateLabel}",
                periodType = "DAILY",
                startDate = soundtrack.dateMillis,
                endDate = soundtrack.dateMillis + (24L * 3600L * 1000L) - 1,
                totalDurationMs = soundtrack.totalDurationMs,
                totalTracksPlayed = soundtrack.totalTracksPlayed,
                topSongId = soundtrack.mostPlayedTrack?.id ?: "",
                topSongTitle = soundtrack.mostPlayedTrack?.title ?: "Unknown Track",
                topArtist = soundtrack.favoriteArtist ?: "Unknown Artist",
                topAlbum = soundtrack.albumsExplored.firstOrNull() ?: "Unknown Album",
                artworkUri = soundtrack.mostPlayedTrack?.artworkUri,
                recapJson = json
            )

            val newId = musicRepository.saveTimeCapsule(entity)
            withContext(Dispatchers.Main) {
                _dailySoundtrack.value = soundtrack.copy(isSavedToCapsule = true, savedCapsuleId = newId)
            }
        }
    }

    fun saveWeeklyToTimeCapsule(rewind: WeeklyRewind) {
        viewModelScope.launch(Dispatchers.IO) {
            val json = JSONObject().apply {
                put("weekLabel", rewind.weekLabel)
                put("totalTracks", rewind.totalTracksPlayed)
                put("totalDurationMs", rewind.totalDurationMs)
                put("mostPlayedTrack", rewind.mostPlayedTrack?.title ?: "None")
                put("topArtist", rewind.topArtist ?: "None")
                put("topAlbum", rewind.topAlbum ?: "None")
                put("mostActiveDay", rewind.mostActiveDayLabel)
            }.toString()

            val entity = TimeCapsuleEntity(
                title = "Weekly Rewind — ${rewind.weekLabel}",
                periodType = "WEEKLY",
                startDate = rewind.weekStartMillis,
                endDate = rewind.weekEndMillis,
                totalDurationMs = rewind.totalDurationMs,
                totalTracksPlayed = rewind.totalTracksPlayed,
                topSongId = rewind.mostPlayedTrack?.id ?: "",
                topSongTitle = rewind.mostPlayedTrack?.title ?: "Unknown Track",
                topArtist = rewind.topArtist ?: "Unknown Artist",
                topAlbum = rewind.topAlbum ?: "Unknown Album",
                artworkUri = rewind.mostPlayedTrack?.artworkUri,
                recapJson = json
            )

            val newId = musicRepository.saveTimeCapsule(entity)
            withContext(Dispatchers.Main) {
                _weeklyRewind.value = rewind.copy(isSavedToCapsule = true, savedCapsuleId = newId)
            }
        }
    }

    fun deleteTimeCapsule(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            musicRepository.deleteTimeCapsule(id)
            // Refresh saved status on current daily or weekly
            loadDailySoundtrack()
            loadWeeklyRewind()
        }
    }

    fun shareDailyMoment(context: Context, soundtrack: DailySoundtrack) {
        viewModelScope.launch {
            val primaryStat = "${soundtrack.totalTracksPlayed} Tracks"
            val secondaryStat = formatDurationSimple(soundtrack.totalDurationMs)
            MomentCardBitmapRenderer.renderAndShareCard(
                context = context,
                cardType = MomentCardBitmapRenderer.CardType.DAILY_SOUNDTRACK,
                title = soundtrack.mostPlayedTrack?.title ?: "VINOR Daily Session",
                subtitle = soundtrack.favoriteArtist?.let { "Top Artist: $it" } ?: soundtrack.dateLabel,
                statPrimary = primaryStat,
                statPrimaryLabel = "Total Played",
                statSecondary = secondaryStat,
                statSecondaryLabel = "Listening Time",
                accentColorArgb = 0xFF7C4DFF.toInt(),
                artworkSong = soundtrack.mostPlayedTrack
            )
        }
    }

    fun shareWeeklyMoment(context: Context, rewind: WeeklyRewind) {
        viewModelScope.launch {
            val primaryStat = "${rewind.totalTracksPlayed} Tracks"
            val secondaryStat = formatDurationSimple(rewind.totalDurationMs)
            MomentCardBitmapRenderer.renderAndShareCard(
                context = context,
                cardType = MomentCardBitmapRenderer.CardType.WEEKLY_REWIND,
                title = rewind.topArtist ?: "Weekly Rewind",
                subtitle = rewind.weekLabel,
                statPrimary = primaryStat,
                statPrimaryLabel = "Played This Week",
                statSecondary = secondaryStat,
                statSecondaryLabel = "Listening Time",
                accentColorArgb = 0xFF00E5FF.toInt(),
                artworkSong = rewind.mostPlayedTrack
            )
        }
    }

    fun shareSmartMoment(context: Context, moment: SmartMoment) {
        viewModelScope.launch {
            MomentCardBitmapRenderer.renderAndShareCard(
                context = context,
                cardType = when (moment.type) {
                    SmartMomentType.ON_REPEAT -> MomentCardBitmapRenderer.CardType.TOP_TRACK
                    SmartMomentType.ARTIST_SPOTLIGHT -> MomentCardBitmapRenderer.CardType.TOP_ARTIST
                    SmartMomentType.REDISCOVERY -> MomentCardBitmapRenderer.CardType.DISCOVERY
                    else -> MomentCardBitmapRenderer.CardType.DAILY_SOUNDTRACK
                },
                title = moment.title,
                subtitle = moment.description,
                statPrimary = moment.highlightMetric.ifBlank { "Insight" },
                statPrimaryLabel = moment.type.badge,
                statSecondary = "VINOR",
                statSecondaryLabel = "Music Moments",
                accentColorArgb = 0xFFFF4081.toInt(),
                artworkSong = moment.highlightSong
            )
        }
    }

    private fun formatDurationSimple(ms: Long): String {
        val totalSec = ms / 1000
        val mins = (totalSec % 3600) / 60
        val hours = totalSec / 3600
        return if (hours > 0) {
            "${hours}h ${mins}m"
        } else {
            "${mins}m"
        }
    }
}

