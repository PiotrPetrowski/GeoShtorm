package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.util.PrecisionMovementTracker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

data class SpeedTrackerState(
    val isRunning: Boolean = false,
    val speedKmh: Double = 0.0,
    val knots: Double = 0.0,
    val distanceMeters: Double = 0.0,
    val steps: Int = 0,
    val bearing: Double = 0.0,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val isStationary: Boolean = true,
    val isGpsActive: Boolean = false
)

/**
 * Foreground Service for continuous background GPS speed and odometer tracking.
 * Ensures uninterrupted tracking during screen lock, background navigation, and deep sleep.
 */
class BackgroundSpeedTrackerService : Service(), LocationListener {

    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var locationManager: LocationManager? = null
    private val movementTracker = PrecisionMovementTracker()
    private lateinit var settingsRepo: com.example.data.repository.SettingsRepository
    private var currentSettings = com.example.data.repository.AppSettings()
    private var lastSpeedAlarmTimeMs: Long = 0L

    companion object {
        const val ACTION_START = "com.example.service.action.START_SPEED_TRACKING"
        const val ACTION_STOP = "com.example.service.action.STOP_SPEED_TRACKING"
        const val ACTION_RESET = "com.example.service.action.RESET_ODOMETER"

        private const val NOTIFICATION_ID = 1015
        private const val CHANNEL_ID = "background_speed_tracker"

        private val _trackingState = MutableStateFlow(SpeedTrackerState())
        val trackingState: StateFlow<SpeedTrackerState> = _trackingState.asStateFlow()

        fun start(context: Context) {
            val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
            if (!hasFine && !hasCoarse) return

            val intent = Intent(context, BackgroundSpeedTrackerService::class.java).apply {
                action = ACTION_START
            }
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            } catch (e: Exception) {
                // Ignore background start restriction if app is not in foreground-eligible state
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, BackgroundSpeedTrackerService::class.java).apply {
                action = ACTION_STOP
            }
            try {
                context.startService(intent)
            } catch (e: Exception) {
                // Service is not running or blocked from background start
            }
        }

        fun resetOdometer(context: Context) {
            if (!_trackingState.value.isRunning) return
            val intent = Intent(context, BackgroundSpeedTrackerService::class.java).apply {
                action = ACTION_RESET
            }
            try {
                context.startService(intent)
            } catch (e: Exception) {
                // Ignore if service cannot be started
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        settingsRepo = com.example.data.repository.SettingsRepository(this)
        serviceScope.launch {
            settingsRepo.settingsFlow.collect {
                currentSettings = it
            }
        }
        locationManager = getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        movementTracker.registerSensors(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                startTracking()
            }
            ACTION_STOP -> {
                stopTracking()
                serviceScope.launch {
                    withContext(NonCancellable + Dispatchers.IO) {
                        try {
                            settingsRepo.updateBackgroundSpeedTracking(false)
                        } catch (e: Exception) {}
                    }
                    stopSelf()
                }
            }
            ACTION_RESET -> {
                movementTracker.resetOdometer()
                val current = _trackingState.value
                _trackingState.value = current.copy(distanceMeters = 0.0, steps = 0, speedKmh = 0.0, knots = 0.0)
                if (current.isRunning) {
                    updateNotification(0.0, 0.0, 0)
                }
            }
            else -> {
                startTracking()
            }
        }
        return START_STICKY
    }

    private fun hasLocationPermission(): Boolean {
        val hasFine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return hasFine || hasCoarse
    }

    private fun startTracking() {
        if (!hasLocationPermission()) {
            stopTracking()
            stopSelf()
            return
        }
        val initialNotif = buildNotification(
            speedKmh = _trackingState.value.speedKmh,
            distanceMeters = _trackingState.value.distanceMeters,
            steps = _trackingState.value.steps
        )
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(
                    NOTIFICATION_ID,
                    initialNotif,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
                )
            } else {
                startForeground(NOTIFICATION_ID, initialNotif)
            }
        } catch (e: SecurityException) {
            stopTracking()
            stopSelf()
            return
        }

        requestLocationUpdates()
        _trackingState.value = _trackingState.value.copy(isRunning = true)
    }

    private fun stopTracking() {
        try {
            locationManager?.removeUpdates(this)
        } catch (e: Exception) {
            // ignore
        }
        try {
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        } catch (e: Exception) {
            // ignore
        }
        _trackingState.value = _trackingState.value.copy(
            isRunning = false,
            isGpsActive = false,
            speedKmh = 0.0,
            knots = 0.0
        )
    }

    private fun requestLocationUpdates() {
        try {
            locationManager?.let { lm ->
                if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    lm.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER,
                        1000L,
                        0.0f,
                        this
                    )
                }
                if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    lm.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER,
                        1000L,
                        0.0f,
                        this
                    )
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && lm.isProviderEnabled(LocationManager.FUSED_PROVIDER)) {
                    try {
                        lm.requestLocationUpdates(
                            LocationManager.FUSED_PROVIDER,
                            1000L,
                            0.0f,
                            this
                        )
                    } catch (e: Exception) {}
                }

                val lastGps = try { lm.getLastKnownLocation(LocationManager.GPS_PROVIDER) } catch (e: Exception) { null }
                val lastNet = try { lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) } catch (e: Exception) { null }
                val initialLoc = lastGps ?: lastNet
                initialLoc?.let { onLocationChanged(it) }
            }
        } catch (e: SecurityException) {
            // Permission missing
        } catch (e: Exception) {
            // Provider unavailable
        }
    }

    override fun onLocationChanged(location: Location) {
        val update = movementTracker.processLocation(location)
        val knots = update.smoothedSpeedKmh / 1.852

        _trackingState.value = SpeedTrackerState(
            isRunning = true,
            speedKmh = update.smoothedSpeedKmh,
            knots = knots,
            distanceMeters = update.totalTraveledMeters,
            steps = update.stepCount,
            bearing = update.bearing,
            latitude = update.currentLatitude,
            longitude = update.currentLongitude,
            isStationary = update.smoothedSpeedKmh < 0.3,
            isGpsActive = update.isGpsActive
        )

        // Check Speed Alarm
        if (currentSettings.speedAlarmEnabled &&
            update.smoothedSpeedKmh >= currentSettings.speedAlarmThresholdKmh &&
            update.smoothedSpeedKmh > 1.0
        ) {
            val now = System.currentTimeMillis()
            if (now - lastSpeedAlarmTimeMs > 4000L) {
                lastSpeedAlarmTimeMs = now
                com.example.util.MarineAlarmSoundHelper.triggerSpeedLimitWarning(this)
            }
        }

        updateNotification(update.smoothedSpeedKmh, update.totalTraveledMeters, update.stepCount)
    }

    @Deprecated("Deprecated in Java")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}

    override fun onProviderEnabled(provider: String) {}

    override fun onProviderDisabled(provider: String) {}

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Фоновый трекер скорости и одометр",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Отображает скорость в реальном времени, узлы и пройденный путь в фоне"
                setShowBadge(false)
            }
            manager.createNotificationChannel(channel)
        }
    }

    private fun updateNotification(speedKmh: Double, distanceMeters: Double, steps: Int) {
        val notif = buildNotification(speedKmh, distanceMeters, steps)
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, notif)
    }

    private fun buildNotification(speedKmh: Double, distanceMeters: Double, steps: Int): Notification {
        val knots = speedKmh / 1.852
        val speedText = String.format(Locale.US, "%.1f", speedKmh)
        val knotsText = String.format(Locale.US, "%.1f", knots)

        val distText = if (distanceMeters >= 1000.0) {
            String.format(Locale.US, "%.2f км", distanceMeters / 1000.0)
        } else {
            "${distanceMeters.toInt()} м"
        }

        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val resetIntent = Intent(this, BackgroundSpeedTrackerService::class.java).apply {
            action = ACTION_RESET
        }
        val resetPendingIntent = PendingIntent.getService(
            this,
            1,
            resetIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, BackgroundSpeedTrackerService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            2,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val statusText = if (speedKmh > 0.4) "В движении • Путь: $distText • Шаги: $steps" else "Стоянка • Путь: $distText • Шаги: $steps"

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("⚡ $speedText км/ч ($knotsText узлов)")
            .setContentText(statusText)
            .setStyle(NotificationCompat.BigTextStyle().bigText("Текущая скорость: $speedText км/ч ($knotsText узлов)\nПройденная дистанция: $distText\nШагов: $steps\nФоновое GPS-отслеживание активно."))
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(contentPendingIntent)
            .addAction(0, "Сбросить путь", resetPendingIntent)
            .addAction(0, "Остановить", stopPendingIntent)
            .build()
    }

    override fun onDestroy() {
        stopTracking()
        movementTracker.unregisterSensors(this)
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
