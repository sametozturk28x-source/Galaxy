package com.global.prayer.qibla.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.global.prayer.qibla.data.local.PrayerDao
import com.global.prayer.qibla.data.local.PrayerEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val prayerDao: PrayerDao
) : ViewModel() {

    private val _monthlyPrayers = MutableStateFlow<List<PrayerEntity>>(emptyList())
    val monthlyPrayers: StateFlow<List<PrayerEntity>> = _monthlyPrayers.asStateFlow()

    init {
        loadMonth()
    }

    private fun loadMonth() {
        viewModelScope.launch {
            val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
            val monthPrefix = sdf.format(Date())
            _monthlyPrayers.value = prayerDao.getPrayersForMonth(monthPrefix)
        }
    }
}
