package com.global.prayer.qibla.domain.model

data class PrayerTimes(
    val date: String, // Gregorian date (YYYY-MM-DD)
    val hijriDate: String,
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val sunset: String,
    val maghrib: String,
    val isha: String,
    val method: Int,
    val latitude: Double,
    val longitude: Double
)

data class Coordinates(
    val latitude: Double,
    val longitude: Double
)

enum class CalculationMethod(val id: Int, val description: String) {
    MWL(3, "Muslim World League"),
    ISNA(2, "Islamic Society of North America (ISNA)"),
    EGYPT(5, "Egyptian General Authority of Survey"),
    MAKKAH(4, "Umm al-Qura University, Makkah"),
    KARACHI(1, "University of Islamic Sciences, Karachi"),
    TEHRAN(7, "Institute of Geophysics, University of Tehran"),
    DIYANET(13, "Diyanet İşleri Başkanlığı (Turkey)")
}

enum class AsrMethod(val id: Int) {
    STANDARD(0), // Shafi, Maliki, Hanbali
    HANAFI(1)
}

enum class HighLatitudeRule(val id: Int, val description: String) {
    NONE(0, "None"),
    MIDNIGHT(1, "Middle of the Night"),
    SEVENTH(2, "One Seventh"),
    ANGLE(3, "Angle Based")
}
