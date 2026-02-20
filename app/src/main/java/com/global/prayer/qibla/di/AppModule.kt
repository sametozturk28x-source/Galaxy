package com.global.prayer.qibla.di

import android.content.Context
import androidx.room.Room
import com.global.prayer.qibla.data.local.PrayerDao
import com.global.prayer.qibla.data.local.PrayerDatabase
import com.global.prayer.qibla.data.network.AladhanApiService
import com.global.prayer.qibla.data.repository.PrayerRepositoryImpl
import com.global.prayer.qibla.domain.repository.PrayerRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()
    }

    @Provides
    @Singleton
    fun provideAladhanApiService(okHttpClient: OkHttpClient): AladhanApiService {
        return Retrofit.Builder()
            .baseUrl("https://api.aladhan.com/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AladhanApiService::class.java)
    }

    @Provides
    @Singleton
    fun providePrayerDatabase(@ApplicationContext context: Context): PrayerDatabase {
        return Room.databaseBuilder(
            context,
            PrayerDatabase::class.java,
            "prayer_db"
        ).build()
    }

    @Provides
    fun providePrayerDao(database: PrayerDatabase): PrayerDao {
        return database.prayerDao()
    }

    @Provides
    @Singleton
    fun providePrayerRepository(
        apiService: AladhanApiService,
        prayerDao: PrayerDao
    ): PrayerRepository {
        return PrayerRepositoryImpl(apiService, prayerDao)
    }
}
