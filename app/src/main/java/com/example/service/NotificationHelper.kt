package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import java.util.Locale

object NotificationHelper {

    const val CHANNEL_ID_CRITICAL_WAVE = "critical_wave_alerts"
    const val CHANNEL_ID_WAVE = "marine_wave_alerts"
    const val CHANNEL_ID_RAIN = "marine_rain_alerts"
    const val CHANNEL_ID = "marine_weather_alerts"
    const val CHANNEL_ID_LIVE_TRACKING = "live_marine_tracking"
    const val NOTIFICATION_ID_CRITICAL_WAVE = 1010
    const val NOTIFICATION_ID_WAVE = 1001
    const val NOTIFICATION_ID_RAIN = 1002
    const val NOTIFICATION_ID_COMBINED = 1003
    const val NOTIFICATION_ID_FISHING = 1004
    const val NOTIFICATION_ID_LIVE_TRACKING = 1005
    const val NOTIFICATION_ID_CLOUD_STORM = 1006
    const val NOTIFICATION_ID_LOCATION_PROMPT = 1007
    const val CHANNEL_ID_LOCATION = "marine_location_alerts"

    // Colors for notifications
    const val COLOR_WAVE_NOTIFICATION = 0xFF0077B6.toInt() // Deep Oceanic Cyan-Blue
    const val COLOR_RAIN_REGULAR = 0xFF0288D1.toInt()      // Rain Blue
    const val COLOR_RAIN_DOWNPOUR = 0xFFD32F2F.toInt()     // Downpour Alert Crimson-Red

    fun areNotificationsAllowed(context: Context): Boolean {
        return try {
            context.getSharedPreferences("geoshtorm_quick_prefs", Context.MODE_PRIVATE)
                .getBoolean("notifications_enabled", true)
        } catch (e: Throwable) {
            true
        }
    }

    /**
     * Enforce strict 1 notification per day ("1 в день уведомление хватит")
     */
    fun canSendDailyNotification(context: Context): Boolean {
        if (!areNotificationsAllowed(context)) return false
        return try {
            val prefs = context.getSharedPreferences("geoshtorm_daily_notify", Context.MODE_PRIVATE)
            val todayIso = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).format(java.util.Date())
            val lastDate = prefs.getString("last_daily_alert_date", "")
            lastDate != todayIso
        } catch (e: Throwable) {
            true
        }
    }

    fun recordDailyNotificationSent(context: Context) {
        try {
            val prefs = context.getSharedPreferences("geoshtorm_daily_notify", Context.MODE_PRIVATE)
            val todayIso = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).format(java.util.Date())
            prefs.edit()
                .putString("last_daily_alert_date", todayIso)
                .putLong("last_daily_alert_timestamp", System.currentTimeMillis())
                .apply()
        } catch (e: Throwable) {}
    }

    fun is10DayWaveAlertAllowed(context: Context): Boolean {
        if (!areNotificationsAllowed(context)) return false
        return try {
            context.getSharedPreferences("geoshtorm_quick_prefs", Context.MODE_PRIVATE)
                .getBoolean("wave_10day_alert_enabled", true)
        } catch (e: Throwable) {
            true
        }
    }

    fun cancelAllNotifications(context: Context) {
        try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.cancelAll()
        } catch (e: Throwable) {}
    }

    fun showEnableLocationNotification(context: Context) {
        if (!areNotificationsAllowed(context)) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID_LOCATION,
                "Запрос геолокации",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Уведомления о необходимости включить геолокацию для прогноза волн и погоды"
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val locationSettingsIntent = Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            1007,
            locationSettingsIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_LOCATION)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("📍 Включите геолокацию")
            .setContentText("Для показа погоды и волн включите геолокацию на устройстве")
            .setStyle(NotificationCompat.BigTextStyle().bigText("Геолокация отключена. Чтобы определить ваше местоположение, состояние волн и прогноз погоды, пожалуйста, включите геолокацию."))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(NOTIFICATION_ID_LOCATION_PROMPT, notification)
    }

    fun cancelEnableLocationNotification(context: Context) {
        try {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(NOTIFICATION_ID_LOCATION_PROMPT)
        } catch (e: Throwable) {}
    }

    fun cancelAllNonWaveNotifications(context: Context) {
        try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.cancel(NOTIFICATION_ID_COMBINED)
            nm.cancel(NOTIFICATION_ID_FISHING)
            nm.cancel(NOTIFICATION_ID_LIVE_TRACKING)
            nm.cancel(NOTIFICATION_ID_CLOUD_STORM)
        } catch (e: Throwable) {}
    }

    fun ensureCriticalWaveChannelCreated(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID_CRITICAL_WAVE,
                "🚨 Штормовые предупреждения (волны > порога)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Критические оповещения об опасной высоте волн, превышающей заданный порог в вашей текущей локации"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500, 200, 500)
                lightColor = COLOR_RAIN_DOWNPOUR
                enableLights(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun ensureWaveChannelCreated(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID_WAVE,
                "🌊 Уведомления о волнах",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Уведомления о состоянии волн и прогнозе на 10 дней (морской синий цвет)"
                enableVibration(true)
                lightColor = COLOR_WAVE_NOTIFICATION
                enableLights(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun ensureRainChannelCreated(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID_RAIN,
                "🌧️ Уведомления о дожде и ливнях",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Уведомления о дожде и сильных ливнях (синий и красный цвета)"
                enableVibration(true)
                lightColor = COLOR_RAIN_DOWNPOUR
                enableLights(true)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun ensureChannelCreated(context: Context) {
        ensureCriticalWaveChannelCreated(context)
        ensureWaveChannelCreated(context)
        ensureRainChannelCreated(context)
    }

    fun canSendCriticalWaveAlert(
        context: Context,
        waveHeight: Double,
        force: Boolean = false
    ): Boolean {
        if (!areNotificationsAllowed(context)) return false
        if (force) return true
        return try {
            val prefs = context.getSharedPreferences("geoshtorm_critical_wave_prefs", Context.MODE_PRIVATE)
            val lastTs = prefs.getLong("last_critical_alert_ts", 0L)
            val lastHeight = prefs.getFloat("last_critical_alert_height", 0f)
            val now = System.currentTimeMillis()
            
            // Allow if 2 hours passed OR wave height increased by >= 0.3m
            val timeDiffMs = now - lastTs
            val heightDiff = waveHeight - lastHeight
            (timeDiffMs > 2 * 60 * 60 * 1000L) || (heightDiff >= 0.3)
        } catch (e: Throwable) {
            true
        }
    }

    fun recordCriticalWaveAlertSent(context: Context, waveHeight: Double) {
        try {
            val prefs = context.getSharedPreferences("geoshtorm_critical_wave_prefs", Context.MODE_PRIVATE)
            prefs.edit()
                .putLong("last_critical_alert_ts", System.currentTimeMillis())
                .putFloat("last_critical_alert_height", waveHeight.toFloat())
                .apply()
        } catch (e: Throwable) {}
    }

    /**
     * Critical Wave Threshold Alert:
     * Sent when the wave forecast in user's current location exceeds critical threshold (e.g. above 2 meters).
     */
    fun showCriticalWaveThresholdAlert(
        context: Context,
        locationName: String,
        waveHeightMeters: Double,
        thresholdMeters: Double,
        waveDirectionRu: String? = null,
        windSpeedKmH: Double? = null,
        targetDayLabel: String = "Сегодня",
        peakTime: String? = null,
        force: Boolean = false
    ) {
        if (!areNotificationsAllowed(context)) return
        if (!canSendCriticalWaveAlert(context, waveHeightMeters, force)) return

        ensureCriticalWaveChannelCreated(context)
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val cleanLoc = sanitizeLocation(locationName)
        val formattedHeight = String.format(Locale.US, "%.1f", waveHeightMeters)
        val formattedThreshold = String.format(Locale.US, "%.1f", thresholdMeters)

        val title = "🚨 ШТОРМОВОЕ ПРЕДУПРЕЖДЕНИЕ: Волны $formattedHeight м!"
        val shortContent = "В вашей локации ($cleanLoc) волны $formattedHeight м превысили критический порог $formattedThreshold м!"

        val fullText = StringBuilder().apply {
            append("🚨 ВНИМАНИЕ: ОПАСНОЕ ВОЛНЕНИЕ МОРЯ!\n\n")
            append("📍 Текущая локация: $cleanLoc\n")
            append("🌊 Высота волн: $formattedHeight м (критический порог: $formattedThreshold м)\n")
            if (!waveDirectionRu.isNullOrBlank()) {
                append("🧭 Направление волнения: $waveDirectionRu\n")
            }
            if (windSpeedKmH != null && windSpeedKmH > 0) {
                append("💨 Скорость ветра: ${String.format(Locale.US, "%.0f", windSpeedKmH)} км/ч\n")
            }
            append("⏱️ Период: $targetDayLabel")
            if (!peakTime.isNullOrBlank()) {
                append(" (пик около $peakTime)")
            }
            append("\n\n")
            append("⚠️ ОПАСНОСТЬ ДЛЯ СУДОХОДСТВА И ПЛАВАНИЯ!\n")
            append("Выход в море на маломерных судах, лодках, катерах и SUP-бордах категорически не рекомендуется. Соблюдайте безопасность!")
        }.toString()

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_CRITICAL_WAVE)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setColor(COLOR_RAIN_DOWNPOUR) // Urgent Crimson Red
            .setColorized(true)
            .setContentTitle(title)
            .setContentText(shortContent)
            .setStyle(NotificationCompat.BigTextStyle().bigText(fullText))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(getPendingIntent(context))
            .addAction(
                R.mipmap.ic_launcher,
                "🌊 Открыть карту волн",
                getPendingIntent(context)
            )
            .build()

        notificationManager.notify(NOTIFICATION_ID_CRITICAL_WAVE, notification)
        recordCriticalWaveAlertSent(context, waveHeightMeters)
    }

    fun sanitizeLocation(locationName: String): String {
        val trimmed = locationName.trim()
        return when {
            trimmed.isBlank() ||
            trimmed.equals("GPS", ignoreCase = true) ||
            trimmed.contains("Геленджик", ignoreCase = true) ||
            trimmed.contains("Gelendzhik", ignoreCase = true) ||
            trimmed.startsWith("Определение", ignoreCase = true) ||
            trimmed.startsWith("Point", ignoreCase = true) ||
            trimmed.startsWith("Точка", ignoreCase = true) -> "Моя геопозиция"
            else -> trimmed.substringBefore(",")
        }
    }

    /**
     * Dedicated 10-Day Wave Alert: Notifies user about waves with oceanic cyan/blue styling
     */
    fun show10DayWaveAlert(
        context: Context,
        locationName: String,
        waveDaysSummary: String,
        maxWaveHeight: Double,
        firstWaveDate: String
    ) {
        if (!areNotificationsAllowed(context) || !canSendDailyNotification(context)) return
        ensureWaveChannelCreated(context)
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val cleanLoc = sanitizeLocation(locationName)
        val title = "🌊 Волны в прогнозе • $cleanLoc"
        val shortText = "Ожидаются волны до ${String.format(Locale.US, "%.1f", maxWaveHeight)} м (с $firstWaveDate)"

        val fullText = StringBuilder().apply {
            append("🌊 ОЖИДАЕМЫЕ ВОЛНЫ В ПРОГНОЗЕ НА 10 ДНЕЙ\n")
            append("Локация: $cleanLoc\n\n")
            append("В какие числа и какие волны:\n")
            append(waveDaysSummary)
            append("\n\nСоблюдайте безопасность на воде и сверяйтесь с картой.")
        }.toString()

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_WAVE)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setColor(COLOR_WAVE_NOTIFICATION)
            .setColorized(true)
            .setContentTitle(title)
            .setContentText(shortText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(fullText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(getPendingIntent(context))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .build()

        notificationManager.notify(NOTIFICATION_ID_WAVE, notification)
        recordDailyNotificationSent(context)
    }

    /**
     * Dedicated Rain & Downpour Alert: Notifies user about rain in 10-day forecast.
     * Uses RED color if downpour / heavy rain is expected (especially tomorrow), or blue for regular rain.
     */
    fun show10DayRainAlert(
        context: Context,
        locationName: String,
        rainDaysSummary: String,
        isTomorrowDownpour: Boolean,
        tomorrowRainMm: Double,
        isAnyDownpour: Boolean
    ) {
        if (!areNotificationsAllowed(context) || !canSendDailyNotification(context)) return
        ensureRainChannelCreated(context)
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val cleanLoc = sanitizeLocation(locationName)
        val isRedAlert = isTomorrowDownpour || isAnyDownpour
        val notificationColor = if (isRedAlert) COLOR_RAIN_DOWNPOUR else COLOR_RAIN_REGULAR

        val title = when {
            isTomorrowDownpour -> "⛈️ ВНИМАНИЕ: Завтра ливень! • $cleanLoc"
            isAnyDownpour -> "⛈️ ВНИМАНИЕ: Ожидается ливень! • $cleanLoc"
            else -> "🌧️ Дождь в прогнозе • $cleanLoc"
        }

        val shortText = when {
            isTomorrowDownpour -> "Завтра ожидается сильный ливень (~${String.format(Locale.US, "%.1f", tomorrowRainMm)} мм осадков)!"
            isAnyDownpour -> "В прогнозе ожидаются сильные ливни и осадки."
            else -> "В прогнозе на ближайшие дни ожидаются дожди."
        }

        val fullText = StringBuilder().apply {
            if (isTomorrowDownpour) {
                append("🚨 СИЛЬНЫЙ ЛИВЕНЬ ЗАВТРА!\n")
                append("Локация: $cleanLoc\n")
                append("Ожидаются обильные осадки (~${String.format(Locale.US, "%.1f", tomorrowRainMm)} мм). Будьте осторожны на улице и воде!\n\n")
            } else {
                append("🌧️ ПРОГНОЗ ОСАДКОВ И ДОЖДЕЙ НА 10 ДНЕЙ\n")
                append("Локация: $cleanLoc\n\n")
            }
            append("Дни с осадками:\n")
            append(rainDaysSummary)
            append("\n\nСледите за обновлениями погоды в приложении.")
        }.toString()

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_RAIN)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setColor(notificationColor)
            .setColorized(true)
            .setContentTitle(title)
            .setContentText(shortText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(fullText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(getPendingIntent(context))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .build()

        notificationManager.notify(NOTIFICATION_ID_RAIN, notification)
        recordDailyNotificationSent(context)
    }

    private fun ensureLiveTrackingChannelCreated(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID_LIVE_TRACKING,
                "Фоновый трекер скорости и погоды",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Отображение текущей погоды, волн и скорости движения в реальном времени"
                setShowBadge(false)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Shows or updates ongoing background notification with current marine weather and live speed.
     */
    fun showOrUpdateLiveTrackingNotification(
        context: Context,
        locationName: String,
        speedKmh: Double,
        tempC: Double,
        weatherDesc: String,
        waveHeightMeters: Double,
        windSpeedKmH: Double
    ) {
        if (!areNotificationsAllowed(context)) {
            try {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.cancel(NOTIFICATION_ID_LIVE_TRACKING)
            } catch (e: Throwable) {}
            return
        }
        ensureLiveTrackingChannelCreated(context)
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val knots = speedKmh / 1.852
        val speedText = String.format(Locale.US, "%.1f км/ч (%.1f узлов)", speedKmh, knots)
        val waveText = String.format(Locale.US, "%.1f м", waveHeightMeters)
        val windText = String.format(Locale.US, "%.0f км/ч", windSpeedKmH)
        val tempText = String.format(Locale.US, "%+.0f°C", tempC)

        val cleanLoc = sanitizeLocation(locationName)
        val title = "⚡ $speedText"
        val content = "🌊 Волны: $waveText • 💨 $windText • 🌡️ $tempText $weatherDesc"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_LIVE_TRACKING)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(content)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$content\n📍 $cleanLoc • Фоновый мониторинг скорости и волн."))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setContentIntent(getPendingIntent(context))
            .build()

        notificationManager.notify(NOTIFICATION_ID_LIVE_TRACKING, notification)
    }

    fun cancelLiveTrackingNotification(context: Context) {
        try {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.cancel(NOTIFICATION_ID_LIVE_TRACKING)
        } catch (e: Throwable) {}
    }

    private fun getPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /**
     * Wave Forecast Warning (sent before event and lists 10-day breakdown of days with waves)
     */
    fun showWaveForecastAlert(
        context: Context,
        waveHeightMeters: Double,
        waveDirectionRu: String,
        targetDayLabel: String = "Завтра",
        waveTimePeriod: String? = null,
        exceededDaysSummary: String? = null,
        windDaysSummary: String? = null
    ) {
        if (!areNotificationsAllowed(context) || !canSendDailyNotification(context)) return
        ensureChannelCreated(context)
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val title = "🌊 Предупреждение о волнении"
        val timeInfo = if (!waveTimePeriod.isNullOrBlank()) " ($waveTimePeriod)" else ""
        val shortText = "$targetDayLabel ожидаются волны ${String.format(Locale.US, "%.1f", waveHeightMeters)} м$timeInfo."

        val sb = StringBuilder()
        sb.append("$targetDayLabel ожидаются волны выше установленного вами порога.\n\n")
        sb.append("🌊 Высота: ${String.format(Locale.US, "%.1f", waveHeightMeters)} м\n")
        sb.append("🧭 Направление: $waveDirectionRu\n")
        if (!waveTimePeriod.isNullOrBlank()) {
            sb.append("🕐 Время максимального волнения: $waveTimePeriod\n")
        }
        if (!exceededDaysSummary.isNullOrBlank()) {
            sb.append("\n📅 Дни с опасными волнами в прогнозе на 10 дней:\n$exceededDaysSummary\n")
        }
        if (!windDaysSummary.isNullOrBlank()) {
            sb.append("\n💨 Дни с сильным ветром:\n$windDaysSummary\n")
        }
        sb.append("\nПроверьте карту и соблюдайте осторожность.")

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(shortText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(sb.toString()))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(getPendingIntent(context))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .build()

        notificationManager.notify(NOTIFICATION_ID_WAVE, notification)
        recordDailyNotificationSent(context)
    }

    /**
     * Rain & Showers Warning with exact start times and 10-day overview of rain days
     */
    fun showRainForecastAlert(
        context: Context,
        targetDayLabel: String = "Завтра",
        rainStartTime: String? = null,
        rainPeriod: String? = null,
        precipitationProb: Int? = null,
        rainDaysSummary: String? = null
    ) {
        if (!areNotificationsAllowed(context) || !canSendDailyNotification(context)) return
        ensureChannelCreated(context)
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val title = "🌧️ Предупреждение о дожде и осадках"
        val startInfo = if (!rainStartTime.isNullOrBlank()) " с $rainStartTime" else ""
        val shortText = "$targetDayLabel ожидаются осадки$startInfo."

        val sb = StringBuilder()
        sb.append("$targetDayLabel ожидается дождь.\n\n")
        if (!rainStartTime.isNullOrBlank()) {
            sb.append("🕐 Начало дождя: $rainStartTime\n")
        }
        if (!rainPeriod.isNullOrBlank()) {
            sb.append("⏱️ Период осадков: $rainPeriod\n")
        }
        if (precipitationProb != null && precipitationProb > 0) {
            sb.append("🌧️ Вероятность: $precipitationProb%\n")
        }

        if (!rainDaysSummary.isNullOrBlank()) {
            sb.append("\n📅 Дни с дождями в прогнозе на 10 дней:\n$rainDaysSummary\n")
        }
        sb.append("\nПроверьте прогноз перед выходом на воду или на улицу.")

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(shortText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(sb.toString()))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(getPendingIntent(context))
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .build()

        notificationManager.notify(NOTIFICATION_ID_RAIN, notification)
        recordDailyNotificationSent(context)
    }

    /**
     * Combined Weather + Waves + Wind Warning listing days with rain, waves and wind in 10-day forecast
     */
    fun showCombinedForecastAlert(
        context: Context,
        waveHeightMeters: Double,
        waveDirectionRu: String,
        targetDayLabel: String = "Завтра",
        rainStartTime: String? = null,
        rainPeriod: String? = null,
        waveTimePeriod: String? = null,
        rainDaysSummary: String? = null,
        waveDaysSummary: String? = null,
        windDaysSummary: String? = null
    ) {
        if (!areNotificationsAllowed(context) || !canSendDailyNotification(context)) return
        ensureChannelCreated(context)
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val title = "⚠️ Предупреждение на ${targetDayLabel.lowercase(Locale("ru"))}"
        val rainShort = if (!rainStartTime.isNullOrBlank()) "🌧️ Дождь с $rainStartTime" else "🌧️ Дождь"
        val waveShort = "🌊 Волны ${String.format(Locale.US, "%.1f", waveHeightMeters)} м"
        val shortText = "$waveShort | $rainShort"

        val sb = StringBuilder()
        sb.append("⚠️ Прогноз на ${targetDayLabel.lowercase(Locale("ru"))}:\n\n")
        sb.append("🌧️ ДОЖДЬ:\n")
        if (!rainStartTime.isNullOrBlank()) {
            sb.append("• Начало: $rainStartTime\n")
        }
        if (!rainPeriod.isNullOrBlank()) {
            sb.append("• Период: $rainPeriod\n")
        } else {
            sb.append("• Ожидаются осадки\n")
        }

        sb.append("\n🌊 ВОЛНЕНИЕ:\n")
        sb.append("• Высота волн: ${String.format(Locale.US, "%.1f", waveHeightMeters)} м\n")
        sb.append("• Направление: $waveDirectionRu\n")
        if (!waveTimePeriod.isNullOrBlank()) {
            sb.append("• Время максимального волнения: $waveTimePeriod\n")
        }

        if (!rainDaysSummary.isNullOrBlank()) {
            sb.append("\n📅 Дни с дождем в прогнозе на 10 дней:\n$rainDaysSummary\n")
        }

        if (!waveDaysSummary.isNullOrBlank()) {
            sb.append("\n🌊 Дни с опасными волнами в прогнозе на 10 дней:\n$waveDaysSummary\n")
        }

        if (!windDaysSummary.isNullOrBlank()) {
            sb.append("\n💨 Дни с сильным ветром:\n$windDaysSummary\n")
        }

        sb.append("\nПроверьте подробный прогноз в приложении.")

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(shortText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(sb.toString()))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(getPendingIntent(context))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .build()

        notificationManager.notify(NOTIFICATION_ID_COMBINED, notification)
        recordDailyNotificationSent(context)
    }

    /**
     * Fishing Forecast Notification for 10 days with species, hours, rods and rigs
     */
    fun showFishingForecastAlert(
        context: Context,
        title: String,
        shortText: String,
        fullDetails: String
    ) {
        if (!areNotificationsAllowed(context) || !canSendDailyNotification(context)) return
        ensureChannelCreated(context)
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(shortText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(fullDetails))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(getPendingIntent(context))
            .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
            .build()

        notificationManager.notify(NOTIFICATION_ID_FISHING, notification)
        recordDailyNotificationSent(context)
    }

    /**
     * Single Day Fishing Reminder Notification
     */
    fun showFishingDayReminder(
        context: Context,
        title: String,
        shortText: String,
        fullDetails: String,
        notificationId: Int = NOTIFICATION_ID_FISHING
    ) {
        if (!areNotificationsAllowed(context)) return
        ensureChannelCreated(context)
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(shortText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(fullDetails))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(getPendingIntent(context))
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .build()

        notificationManager.notify(notificationId, notification)
    }

    /**
     * Urgent Alert: Cloud cluster approaching user within 100 km with rain, thunder, lightning hazard
     */
    fun showApproachingCloudAlertNotification(
        context: Context,
        radarData: com.example.ui.components.CloudRadarData
    ) {
        if (!areNotificationsAllowed(context)) return
        showApproachingCloudAlertNotification(
            context = context,
            distanceKm = radarData.distanceToCloudsKm,
            speedKmH = radarData.headingSpeedKmH,
            etaText = radarData.etaTextRu,
            rainProb = radarData.rainProbabilityPercent,
            thunderProb = radarData.thunderProbabilityPercent,
            lightningProb = radarData.lightningProbabilityPercent
        )
    }

    fun showApproachingCloudAlertNotification(
        context: Context,
        distanceKm: Double,
        speedKmH: Double,
        etaText: String,
        rainProb: Int,
        thunderProb: Int,
        lightningProb: Int
    ) {
        if (!areNotificationsAllowed(context)) return
        ensureChannelCreated(context)
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val title = "⛈️ Облачный фронт движется в вашу сторону!"
        val shortText = "Дойдёт $etaText • Дождь $rainProb%, гром $thunderProb%, молнии $lightningProb%"
        val fullDetails = StringBuilder().apply {
            append("⚠️ ВНИМАНИЕ: Надвигается грозовой облачный фронт!\n")
            append("• Скорость движения: ${speedKmH.toInt()} км/ч\n")
            append("• Дистанция до вас: ${String.format(Locale.US, "%.1f", distanceKm)} км\n")
            append("• Расчётное время до вас: $etaText\n")
            append("• Вероятность дождя: $rainProb%\n")
            append("• Вероятность грома: $thunderProb%\n")
            append("• Вероятность молний: $lightningProb%\n")
            append("Рекомендуется подготовиться к ухудшению погоды.")
        }.toString()

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(shortText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(fullDetails))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(getPendingIntent(context))
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .build()

        notificationManager.notify(NOTIFICATION_ID_CLOUD_STORM, notification)
    }
}
