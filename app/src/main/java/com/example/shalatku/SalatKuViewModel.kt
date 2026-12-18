package com.example.shalatku

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shalatku.data.LocationProvider
import com.example.shalatku.data.PrayerLogDao
import com.example.shalatku.data.PrayerLogEntry
import com.example.shalatku.data.PrayerRepository
import com.example.shalatku.data.SalatKuSettingsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.LocalDate

class SalatKuViewModel(
    private val dao: PrayerLogDao,
    private val settingsRepository: SalatKuSettingsRepository,
    private val locationProvider: LocationProvider,
    private val repository: PrayerRepository = PrayerRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SalatKuUiState())
    val uiState: StateFlow<SalatKuUiState> = _uiState.asStateFlow()

    private val today: String get() = LocalDate.now().toString()

    init {
        viewModelScope.launch {
            settingsRepository.roundSize.collect { size ->
                _uiState.update { it.copy(roundSize = size) }
            }
        }
        // the prayer_log collector from Stage 2 stays here too
        viewModelScope.launch {
            dao.observeByDate(today).collect { entries ->
                val done = entries.filter { it.isDone }.map { it.prayerName }
                _uiState.update { it.copy(donePrayers = done) }
            }
        }
    }

    // device location if permission was granted, otherwise a fixed city (Yogyakarta)
    private suspend fun currentLocation(): Pair<Double, Double> =
        try {
            locationProvider.getLastLocation()
        } catch (e: SecurityException) {
            null
        } ?: (-7.7956 to 110.3695)

    private var loadJob: Job? = null

    init {
        // one-shot load at app start so the real schedule shows right away
        // (placed after loadJob so the first load can still be cancelled)
        loadPrayers()
        loadQibla()
    }

    fun loadQibla() {
        viewModelScope.launch {
            try {
                val (lat, lon) = currentLocation()
                val direction = repository.getQiblaDirection(lat, lon)
                _uiState.update { it.copy(qiblaDirection = direction) }
            } catch (e: IOException) {
                _uiState.update { it.copy(errorMessage = e.message) }
            }
        }
    }

    fun loadPrayers(shouldFail: Boolean = false) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                coroutineScope {
                    val prayersDeferred = async {
                        if (shouldFail) {
                            repository.getPrayersWithFailure()
                        } else {
                            val (lat, lon) = currentLocation()
                            repository.getPrayersFromApi(lat, lon)
                        }
                    }
                    val reminderDeferred = async { repository.getReminder() }
                    val prayers = prayersDeferred.await()
                    val reminder = reminderDeferred.await()
                    _uiState.update {
                        it.copy(
                            prayers = prayers,
                            prayerTimes = PrayerTimesUiState.Success(prayers),
                            reminder = reminder,
                            isLoading = false
                        )
                    }
                }
            } catch (e: IOException) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun cancelLoading() {
        loadJob?.cancel()
        _uiState.update { it.copy(isLoading = false) }
    }

    private var callCounter = 0

    fun loadPrayerTimes() {
        if (_uiState.value.prayerTimes is PrayerTimesUiState.Loading) return

        viewModelScope.launch {
            _uiState.update { it.copy(prayerTimes = PrayerTimesUiState.Loading) }
            delay(1500)

            callCounter++
            val newState = if (callCounter % 2 == 0) {
                PrayerTimesUiState.Error("Failed to load prayer times. Please try again.")
            } else {
                PrayerTimesUiState.Success(_uiState.value.prayers)
            }

            _uiState.update { it.copy(prayerTimes = newState) }
        }
    }

    fun togglePrayer(name: String) {
        val isCurrentlyDone = _uiState.value.donePrayers.contains(name)
        viewModelScope.launch {
            dao.upsert(PrayerLogEntry(prayerName = name, date = today, isDone = !isCurrentlyDone))
        }
        // no direct _uiState.update{} here anymore - the init{} collector above is now
        // the only place donePrayers gets set, driven by Room, not by this function directly
    }

    fun clearPrayers() {
        _uiState.update { it.copy(donePrayers = emptyList()) }
    }

    fun selectDay(index: Int) {
        _uiState.update { it.copy(selectedDay = index) }
    }

    fun incrementTasbih() {
        _uiState.update { state ->
            val next = state.tasbihCount + 1
            if (next == state.roundSize) {
                state.copy(tasbihCount = 0, completedRounds = state.completedRounds + 1)
            } else {
                state.copy(tasbihCount = next)
            }
        }
    }

    fun resetTasbih() {
        _uiState.update { it.copy(tasbihCount = 0, completedRounds = 0) }
    }

    fun setRoundSize(size: Int) {
        _uiState.update { it.copy(roundSize = size, tasbihCount = 0) } // instant UI feedback
        viewModelScope.launch { settingsRepository.setRoundSize(size) } // write-through, persisted for next launch
    }
}