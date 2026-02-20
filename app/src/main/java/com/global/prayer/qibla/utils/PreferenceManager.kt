package com.global.prayer.qibla.utils

import android.content.Context
import android.content.SharedPreferences
import com.global.prayer.qibla.domain.model.AsrMethod
import com.global.prayer.qibla.domain.model.CalculationMethod
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferenceManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("prayer_prefs", Context.MODE_PRIVATE)

    var calculationMethod: Int
        get() = prefs.getInt("calculation_method", CalculationMethod.DIYANET.id)
        set(value) = prefs.edit().putInt("calculation_method", value).apply()

    var asrMethod: Int
        get() = prefs.getInt("asr_method", AsrMethod.STANDARD.id)
        set(value) = prefs.edit().putInt("asr_method", value).apply()

    var highLatitudeRule: Int
        get() = prefs.getInt("high_latitude_rule", 0)
        set(value) = prefs.edit().putInt("high_latitude_rule", value).apply()

    var lastLatitude: Double
        get() = java.lang.Double.longBitsToDouble(prefs.getLong("last_lat", java.lang.Double.doubleToRawLongBits(LocationManager.DEFAULT_LATITUDE)))
        set(value) = prefs.edit().putLong("last_lat", java.lang.Double.doubleToRawLongBits(value)).apply()

    var lastLongitude: Double
        get() = java.lang.Double.longBitsToDouble(prefs.getLong("last_lon", java.lang.Double.doubleToRawLongBits(LocationManager.DEFAULT_LONGITUDE)))
        set(value) = prefs.edit().putLong("last_lon", java.lang.Double.doubleToRawLongBits(value)).apply()
}
