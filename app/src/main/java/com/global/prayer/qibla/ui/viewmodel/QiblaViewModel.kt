package com.global.prayer.qibla.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.global.prayer.qibla.utils.LocationManager
import com.global.prayer.qibla.utils.PreferenceManager
import com.global.prayer.qibla.utils.QiblaManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QiblaViewModel @Inject constructor(
    private val qiblaManager: QiblaManager,
    private val locationManager: LocationManager,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    val azimuth: StateFlow<Float> = qiblaManager.azimuth

    private val _qiblaDirection = MutableStateFlow(0f)
    val qiblaDirection: StateFlow<Float> = _qiblaDirection.asStateFlow()

    init {
        calculateQibla()
    }

    private fun calculateQibla() {
        viewModelScope.launch {
            val location = locationManager.getCurrentLocation()
            val lat = location?.latitude ?: preferenceManager.lastLatitude
            val lon = location?.longitude ?: preferenceManager.lastLongitude

            _qiblaDirection.value = qiblaManager.calculateQiblaDirection(lat, lon)
        }
    }

    fun startListening() {
        qiblaManager.start()
    }

    fun stopListening() {
        qiblaManager.stop()
    }
}
