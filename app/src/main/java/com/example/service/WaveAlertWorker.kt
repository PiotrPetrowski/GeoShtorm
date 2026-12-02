package com.example.service

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.data.repository.MarineRepository
import com.example.data.repository.SettingsRepository
import com.example.util.AppLanguage
import com.example.util.FishingForecastEngine
import com.example.util.MarineUtils
import kotlinx.coroutines.flow.first
import java.util.Locale

class WaveAlertWorker(
    private val context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val settingsRepo = SettingsRepository(context)
        val settings = settingsRepo.settingsFlow.first()

        if (!settings.notificationsEnabled) {
            return Result.success()
        }

        val locationHelper = com.example.util.LocationHelper(context)
        val hasGeo = locationHelper.hasLocationPermission()
        val currentDeviceLoc = if (hasGeo) {
            locationHelper.getLastKnownSystemLocation() ?: locationHelper.getCurrentLocation()
        } else null

        val lat = currentDeviceLoc?.latitude
            ?: if (settings.lastGpsLatitude != 0.0) settings.lastGpsLatitude else settings.manualLatitude
        val lon = currentDeviceLoc?.longitude
            ?: if (settings.lastGpsLongitude != 0.0) settings.lastGpsLongitude else settings.manualLongitude

        val locName = if (currentDeviceLoc != null) {
            locationHelper.resolveLocationName(currentDeviceLoc.latitude, currentDeviceLoc.longitude, AppLanguage.fromCode(settings.appLanguage))
        } else if (settings.lastGpsLocationName.isNotBlank()) {
            settings.lastGpsLocationName
        } else {
            settings.manualLocationName
        }

        val marineRepo = MarineRepository(settingsRepo, locationHelper)
        val threshold = settings.waveThresholdMeters
        val apiKey = settings.customApiKey

        val marineResult = marineRepo.getSeaConditionReport(
            latitude = lat,
            longitude = lon,
            customLocationName = locName,
            alertThresholdMeters = threshold,
            customApiKey = apiKey
        )

        marineResult.onSuccess { report ->
            val dailyForecast = report.dailyForecast
            val thresholdDouble = threshold.toDouble()

            // 0. CRITICAL WAVE ALERT: High-priority push notification if wave forecast exceeds critical threshold
            if (settings.waveAlertEnabled) {
                val currentWave = report.wave.heightMeters
                val exceededDays = dailyForecast.filter { day ->
                    day.isWaterDataAvailable && (day.waveHeightMaxMeters ?: 0.0) >= thresholdDouble
                }

                if (currentWave >= thresholdDouble) {
                    NotificationHelper.showCriticalWaveThresholdAlert(
                        context = context,
                        locationName = report.locationName,
                        waveHeightMeters = currentWave,
                        thresholdMeters = thresholdDouble,
                        waveDirectionRu = "${report.wave.directionCompass} (${report.wave.directionFullRu})",
                        windSpeedKmH = report.wind.speedKmH,
                        targetDayLabel = "Сегодня (прямо сейчас)"
                    )
                } else if (exceededDays.isNotEmpty()) {
                    val firstDay = exceededDays.first()
                    val maxWave = firstDay.waveHeightMaxMeters ?: thresholdDouble
                    val dayLabel = when (firstDay.dayIndex) {
                        0 -> "Сегодня (${MarineUtils.formatRussianShortDate(firstDay.dateIso)})"
                        1 -> "Завтра (${MarineUtils.formatRussianShortDate(firstDay.dateIso)})"
                        else -> "${firstDay.dayLabelRu} (${MarineUtils.formatRussianShortDate(firstDay.dateIso)})"
                    }
                    val peakHour = firstDay.hourlyForecast.maxByOrNull { it.waveHeightMeters }
                    val peakTimeStr = peakHour?.timeLabel

                    NotificationHelper.showCriticalWaveThresholdAlert(
                        context = context,
                        locationName = report.locationName,
                        waveHeightMeters = maxWave,
                        thresholdMeters = thresholdDouble,
                        waveDirectionRu = firstDay.waveDirectionCompass ?: report.wave.directionCompass,
                        windSpeedKmH = firstDay.windSpeedMaxKmH,
                        targetDayLabel = dayLabel,
                        peakTime = peakTimeStr
                    )
                }
            }

            // Routine daily alerts (max 1 daily digest per day)
            if (!NotificationHelper.canSendDailyNotification(context)) {
                return@onSuccess
            }

            // 1. WAVE ALERTS (Oceanic Blue Color)
            val waveDaysList = dailyForecast.filter { day ->
                day.isWaterDataAvailable && (day.waveHeightMaxMeters ?: 0.0) >= 0.4
            }

            if (waveDaysList.isNotEmpty() && settings.wave10DayAlertEnabled) {
                val formattedWaveDays = waveDaysList.map { day ->
                    val dateLabel = when (day.dayIndex) {
                        0 -> "Сегодня (${MarineUtils.formatRussianShortDate(day.dateIso)})"
                        1 -> "Завтра (${MarineUtils.formatRussianShortDate(day.dateIso)})"
                        else -> MarineUtils.formatRussianShortDate(day.dateIso)
                    }
                    val height = day.waveHeightMaxMeters ?: 0.0
                    val heightStr = String.format(Locale.US, "%.1f м", height)
                    val waveDesc = when {
                        height >= 2.5 -> "Штормовые волны"
                        height >= 1.5 -> "Высокие волны"
                        height >= 0.8 -> "Умеренное волнение"
                        else -> "Небольшие волны"
                    }
                    val dir = day.waveDirectionCompass ?: "—"
                    "• $dateLabel: $heightStr ($waveDesc, напр. $dir)"
                }

                val maxWave = waveDaysList.maxOfOrNull { it.waveHeightMaxMeters ?: 0.0 } ?: 0.0
                val firstDate = waveDaysList.first().let { day ->
                    if (day.dayIndex == 0) "сегодня" else if (day.dayIndex == 1) "завтра" else MarineUtils.formatRussianShortDate(day.dateIso)
                }

                val firstDayIso = waveDaysList.first().dateIso
                val alreadyNotifiedWave = settings.lastNotifiedDateWave == firstDayIso

                if (!alreadyNotifiedWave) {
                    NotificationHelper.show10DayWaveAlert(
                        context = context,
                        locationName = report.locationName,
                        waveDaysSummary = formattedWaveDays.joinToString("\n"),
                        maxWaveHeight = maxWave,
                        firstWaveDate = firstDate
                    )
                    settingsRepo.updateLastNotifiedDateWave(firstDayIso)
                }
            }

            // 2. RAIN & DOWNPOUR ALERTS (Rain Blue or Downpour Crimson Red)
            val rainDaysList = dailyForecast.filter { day ->
                day.precipitationProbabilityPercent >= 35 ||
                    day.precipitationSumMm >= 1.0 ||
                    day.weatherCode in listOf(65, 81, 82, 95, 96, 99) ||
                    day.weatherDescriptionRu.contains("ливень", ignoreCase = true) ||
                    day.weatherDescriptionRu.contains("дождь", ignoreCase = true)
            }

            if (rainDaysList.isNotEmpty()) {
                val tomorrow = dailyForecast.getOrNull(1)
                val isTomorrowDownpour = tomorrow != null && (
                    tomorrow.weatherCode in listOf(65, 81, 82, 95, 96, 99) ||
                    tomorrow.precipitationSumMm >= 8.0 ||
                    tomorrow.weatherDescriptionRu.contains("ливень", ignoreCase = true) ||
                    (tomorrow.precipitationProbabilityPercent >= 60 && tomorrow.precipitationSumMm >= 4.0)
                )
                val isAnyDownpour = rainDaysList.any { day ->
                    day.weatherCode in listOf(65, 81, 82, 95, 96, 99) ||
                    day.precipitationSumMm >= 8.0 ||
                    day.weatherDescriptionRu.contains("ливень", ignoreCase = true)
                }

                val formattedRainDays = rainDaysList.map { day ->
                    val dateLabel = when (day.dayIndex) {
                        0 -> "Сегодня (${MarineUtils.formatRussianShortDate(day.dateIso)})"
                        1 -> "Завтра (${MarineUtils.formatRussianShortDate(day.dateIso)})"
                        else -> MarineUtils.formatRussianShortDate(day.dateIso)
                    }
                    val isDayDownpour = day.weatherCode in listOf(65, 81, 82, 95, 96, 99) ||
                        day.precipitationSumMm >= 8.0 ||
                        day.weatherDescriptionRu.contains("ливень", ignoreCase = true)
                    val tag = if (isDayDownpour) "⛈️ ЛИВЕНЬ" else "🌧️ Дождь"
                    val precip = String.format(Locale.US, "%.1f мм", day.precipitationSumMm)
                    "• $dateLabel: $tag ($precip, вер. ${day.precipitationProbabilityPercent}%)"
                }

                NotificationHelper.show10DayRainAlert(
                    context = context,
                    locationName = report.locationName,
                    rainDaysSummary = formattedRainDays.joinToString("\n"),
                    isTomorrowDownpour = isTomorrowDownpour,
                    tomorrowRainMm = tomorrow?.precipitationSumMm ?: 0.0,
                    isAnyDownpour = isAnyDownpour
                )
            }
        }

        return Result.success()
    }
}
