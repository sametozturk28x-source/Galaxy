package com.global.prayer.qibla.data.network

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Query

interface AladhanApiService {
    @GET("v1/calendar")
    suspend fun getCalendar(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int,
        @Query("month") month: Int,
        @Query("year") year: Int,
        @Query("school") school: Int? = null,
        @Query("latitudeAdjustmentMethod") latitudeAdjustmentMethod: Int? = null
    ): AladhanResponse
}

data class AladhanResponse(
    val code: Int,
    val status: String,
    val data: List<DayPrayerData>
)

data class DayPrayerData(
    val timings: Timings,
    val date: DateData
)

data class Timings(
    val Fajr: String,
    val Sunrise: String,
    val Dhuhr: String,
    val Asr: String,
    val Sunset: String,
    val Maghrib: String,
    val Isha: String
)

data class DateData(
    val readable: String,
    val timestamp: String,
    val hijri: HijriDate,
    val gregorian: GregorianDate
)

data class HijriDate(
    val date: String,
    val day: String,
    val weekday: Weekday,
    val month: Month,
    val year: String
)

data class GregorianDate(
    val date: String,
    val day: String,
    val weekday: Weekday,
    val month: Month,
    val year: String
)

data class Weekday(
    val en: String,
    val ar: String? = null
)

data class Month(
    val number: Int,
    val en: String,
    val ar: String? = null
)
