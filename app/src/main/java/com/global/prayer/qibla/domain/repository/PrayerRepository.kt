package com.global.prayer.qibla.domain.repository

import com.global.prayer.qibla.domain.model.PrayerTimes
import kotlinx.coroutines.flow.Flow

interface PrayerRepository {
    fun getPrayerTimesForDate(
        date: String,
        latitude: Double,
        longitude: Double,
        method: Int,
        school: Int,
        highLatitudeRule: Int
    ): Flow<PrayerTimes?>

    suspend fun refreshPrayerTimes(
        month: Int,
        year: Int,
        latitude: Double,
        longitude: Double,
        method: Int,
        school: Int,
        highLatitudeRule: Int
    )
}
