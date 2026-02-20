package com.global.prayer.qibla.data.repository

import com.global.prayer.qibla.data.local.PrayerDao
import com.global.prayer.qibla.data.local.PrayerEntity
import com.global.prayer.qibla.data.network.AladhanApiService
import com.global.prayer.qibla.domain.model.PrayerTimes
import com.global.prayer.qibla.domain.repository.PrayerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

class PrayerRepositoryImpl @Inject constructor(
    private val apiService: AladhanApiService,
    private val prayerDao: PrayerDao
) : PrayerRepository {

    override fun getPrayerTimesForDate(
        date: String,
        latitude: Double,
        longitude: Double,
        method: Int,
        school: Int,
        highLatitudeRule: Int
    ): Flow<PrayerTimes?> = flow {
        // First check local DB
        val cached = prayerDao.getPrayerForDate(date)
        if (cached != null && cached.method == method) {
            emit(cached.toDomain())
        } else {
            // If not in DB or method changed, refresh for the whole month
            try {
                val cal = Calendar.getInstance()
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val parsedDate = sdf.parse(date)
                if (parsedDate != null) {
                    cal.time = parsedDate
                    refreshPrayerTimes(
                        cal.get(Calendar.MONTH) + 1,
                        cal.get(Calendar.YEAR),
                        latitude,
                        longitude,
                        method,
                        school,
                        highLatitudeRule
                    )
                    val newlyCached = prayerDao.getPrayerForDate(date)
                    emit(newlyCached?.toDomain())
                }
            } catch (e: Exception) {
                Timber.e(e, "Error fetching prayer times")
                emit(null)
            }
        }
    }

    override suspend fun refreshPrayerTimes(
        month: Int,
        year: Int,
        latitude: Double,
        longitude: Double,
        method: Int,
        school: Int,
        highLatitudeRule: Int
    ) {
        try {
            val response = apiService.getCalendar(
                latitude,
                longitude,
                method,
                month,
                year,
                school,
                if (highLatitudeRule == 0) null else highLatitudeRule
            )
            if (response.code == 200) {
                val entities = response.data.map { dayData ->
                    val dateStr = formatApiDate(dayData.date.gregorian.date)
                    PrayerEntity(
                        date = dateStr,
                        hijriDate = dayData.date.hijri.date,
                        fajr = dayData.timings.Fajr.split(" ")[0],
                        sunrise = dayData.timings.Sunrise.split(" ")[0],
                        dhuhr = dayData.timings.Dhuhr.split(" ")[0],
                        asr = dayData.timings.Asr.split(" ")[0],
                        sunset = dayData.timings.Sunset.split(" ")[0],
                        maghrib = dayData.timings.Maghrib.split(" ")[0],
                        isha = dayData.timings.Isha.split(" ")[0],
                        method = method,
                        latitude = latitude,
                        longitude = longitude
                    )
                }
                prayerDao.insertPrayers(entities)
            }
        } catch (e: Exception) {
            Timber.e(e, "Failed to refresh prayer times from API")
        }
    }

    private fun formatApiDate(apiDate: String): String {
        // Aladhan API returns DD-MM-YYYY, we want YYYY-MM-DD
        val parts = apiDate.split("-")
        return "${parts[2]}-${parts[1]}-${parts[0]}"
    }

    private fun PrayerEntity.toDomain(): PrayerTimes {
        return PrayerTimes(
            date = date,
            hijriDate = hijriDate,
            fajr = fajr,
            sunrise = sunrise,
            dhuhr = dhuhr,
            asr = asr,
            sunset = sunset,
            maghrib = maghrib,
            isha = isha,
            method = method,
            latitude = latitude,
            longitude = longitude
        )
    }
}
