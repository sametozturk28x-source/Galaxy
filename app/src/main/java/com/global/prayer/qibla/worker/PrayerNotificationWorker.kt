package com.global.prayer.qibla.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.global.prayer.qibla.data.local.PrayerDao
import com.global.prayer.qibla.utils.PreferenceManager
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

@HiltWorker
class PrayerNotificationWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val prayerDao: PrayerDao,
    private val preferenceManager: PreferenceManager
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val prayers = prayerDao.getPrayerForDate(today) ?: return Result.retry()

        val now = Calendar.getInstance()
        val times = listOf(
            "Fajr" to prayers.fajr,
            "Dhuhr" to prayers.dhuhr,
            "Asr" to prayers.asr,
            "Maghrib" to prayers.maghrib,
            "Isha" to prayers.isha
        )

        for (time in times) {
            val prayerCal = Calendar.getInstance()
            val parts = time.second.split(":")
            prayerCal.set(Calendar.HOUR_OF_DAY, parts[0].toInt())
            prayerCal.set(Calendar.MINUTE, parts[1].toInt())
            prayerCal.set(Calendar.SECOND, 0)

            if (prayerCal.after(now)) {
                val delay = prayerCal.timeInMillis - now.timeInMillis
                scheduleNotification(time.first, delay)
            }
        }

        // Also schedule a worker for tomorrow at midnight to refresh
        scheduleNextDayWorker()

        return Result.success()
    }

    private fun scheduleNotification(prayerName: String, delay: Long) {
        val data = workDataOf("PRAYER_NAME" to prayerName)
        val notificationWork = OneTimeWorkRequestBuilder<NotificationTriggerWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .addTag("prayer_notification")
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            prayerName,
            ExistingWorkPolicy.REPLACE,
            notificationWork
        )
    }

    private fun scheduleNextDayWorker() {
        val midnight = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 1)
        }
        val delay = midnight.timeInMillis - System.currentTimeMillis()

        val refreshWork = OneTimeWorkRequestBuilder<PrayerNotificationWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "daily_refresh",
            ExistingWorkPolicy.KEEP,
            refreshWork
        )
    }
}

@HiltWorker
class NotificationTriggerWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters
) : Worker(context, workerParams) {
    override fun doWork(): Result {
        val prayerName = inputData.getString("PRAYER_NAME") ?: return Result.failure()

        val intent = android.content.Intent(context, PrayerNotificationReceiver::class.java).apply {
            putExtra("PRAYER_NAME", prayerName)
        }
        context.sendBroadcast(intent)

        return Result.success()
    }
}
