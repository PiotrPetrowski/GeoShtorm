package com.example.service

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object WorkScheduler {

    private const val WORK_TAG_WAVE_ALERT = "marine_weather_worker"
    private const val WORK_TAG_IMMEDIATE = "marine_weather_immediate"

    /**
     * Requirement #1: Background data check every 1 hour automatically.
     */
    fun schedulePeriodicWaveCheck(context: Context) {
        val workManager = WorkManager.getInstance(context)

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val periodicRequest = PeriodicWorkRequestBuilder<WaveAlertWorker>(
            1, TimeUnit.HOURS
        )
            .setConstraints(constraints)
            .addTag(WORK_TAG_WAVE_ALERT)
            .build()

        workManager.enqueueUniquePeriodicWork(
            WORK_TAG_WAVE_ALERT,
            ExistingPeriodicWorkPolicy.UPDATE,
            periodicRequest
        )
    }

    /**
     * Immediately triggers background check for 10-day weather and wave conditions.
     */
    fun triggerImmediateWaveCheck(context: Context) {
        val workManager = WorkManager.getInstance(context)

        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val immediateRequest = OneTimeWorkRequestBuilder<WaveAlertWorker>()
            .setConstraints(constraints)
            .addTag(WORK_TAG_IMMEDIATE)
            .build()

        workManager.enqueueUniqueWork(
            WORK_TAG_IMMEDIATE,
            ExistingWorkPolicy.REPLACE,
            immediateRequest
        )
    }

    fun cancelPeriodicWaveCheck(context: Context) {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelUniqueWork(WORK_TAG_WAVE_ALERT)
    }
}
