package com.global.prayer.qibla.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Database
import androidx.room.RoomDatabase

@Entity(tableName = "prayers")
data class PrayerEntity(
    @PrimaryKey val date: String, // YYYY-MM-DD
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

@Dao
interface PrayerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrayers(prayers: List<PrayerEntity>)

    @Query("SELECT * FROM prayers WHERE date = :date")
    suspend fun getPrayerForDate(date: String): PrayerEntity?

    @Query("SELECT * FROM prayers WHERE date LIKE :monthPrefix || '%'")
    suspend fun getPrayersForMonth(monthPrefix: String): List<PrayerEntity>

    @Query("DELETE FROM prayers")
    suspend fun clearAll()
}

@Database(entities = [PrayerEntity::class], version = 1, exportSchema = false)
abstract class PrayerDatabase : RoomDatabase() {
    abstract fun prayerDao(): PrayerDao
}
