package com.global.prayer.qibla.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.global.prayer.qibla.domain.model.PrayerTimes
import com.global.prayer.qibla.domain.repository.PrayerRepository
import com.global.prayer.qibla.utils.LocationManager
import com.global.prayer.qibla.utils.PreferenceManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: PrayerRepository,
    private val locationManager: LocationManager,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _countdown = MutableStateFlow("")
    val countdown: StateFlow<String> = _countdown.asStateFlow()

    private val _nextPrayerName = MutableStateFlow("")
    val nextPrayerName: StateFlow<String> = _nextPrayerName.asStateFlow()

    private val _cityName = MutableStateFlow("Istanbul")
    val cityName: StateFlow<String> = _cityName.asStateFlow()

    private var timerJob: Job? = null

    init {
        loadPrayerTimes()
    }

    fun loadPrayerTimes() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading

            val location = locationManager.getCurrentLocation()
            val lat = location?.latitude ?: preferenceManager.lastLatitude
            val lon = location?.longitude ?: preferenceManager.lastLongitude

            if (location != null) {
                preferenceManager.lastLatitude = lat
                preferenceManager.lastLongitude = lon
            }

            _cityName.value = locationManager.getCityName(lat, lon)

            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

            repository.getPrayerTimesForDate(
                today,
                lat,
                lon,
                preferenceManager.calculationMethod,
                preferenceManager.asrMethod,
                preferenceManager.highLatitudeRule
            ).collect { prayers ->
                if (prayers != null) {
                    _uiState.value = HomeUiState.Success(prayers)
                    startTimer(prayers)
                } else {
                    _uiState.value = HomeUiState.Error("Failed to load prayer times")
                }
            }
        }
    }

    private fun startTimer(prayers: PrayerTimes) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                updateCountdown(prayers)
                delay(1000)
            }
        }
    }

    private fun updateCountdown(prayers: PrayerTimes) {
        val now = Calendar.getInstance()
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())

        val times = listOf(
            "Fajr" to prayers.fajr,
            "Sunrise" to prayers.sunrise,
            "Dhuhr" to prayers.dhuhr,
            "Asr" to prayers.asr,
            "Maghrib" to prayers.maghrib,
            "Isha" to prayers.isha
        )

        var nextTime: Calendar? = null
        var name = ""

        for (time in times) {
            val prayerCal = Calendar.getInstance()
            val parts = time.second.split(":")
            prayerCal.set(Calendar.HOUR_OF_DAY, parts[0].toInt())
            prayerCal.set(Calendar.MINUTE, parts[1].toInt())
            prayerCal.set(Calendar.SECOND, 0)

            if (prayerCal.after(now)) {
                nextTime = prayerCal
                name = time.first
                break
            }
        }

        if (nextTime == null) {
            // Next prayer is Fajr tomorrow
            // For simplicity, we just say Fajr (calculating for tomorrow would be better)
            _nextPrayerName.value = "Fajr"
            _countdown.value = "--:--:--"
        } else {
            val diff = nextTime.timeInMillis - now.timeInMillis
            val hours = diff / (1000 * 60 * 60)
            val minutes = (diff / (1000 * 60)) % 60
            val seconds = (diff / 1000) % 60
            _nextPrayerName.value = name
            _countdown.value = String.format("%02d:%02d:%02d", hours, minutes, seconds)
        }
    }
}

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(val prayerTimes: PrayerTimes) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}
