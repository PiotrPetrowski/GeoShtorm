package com.example.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.repository.AppSettings
import com.example.data.repository.MarineRepository
import com.example.data.repository.SettingsRepository
import com.example.util.AppLanguage
import com.example.util.LocationHelper
import com.example.util.PrecisionMovementTracker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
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
    val isGpsActive: Boolean = false,
    val waveHeightMeters: Double? = null,
    val waveDirectionCompass: String = "",
    val windSpeedKmH: Double? = null,
    val temperatureC: Double? = null,
    val weatherDesc: String = "",
    val locationName: String = "",
    val waveUpdatedAtMs: Long = 0L
)

/**
 * Foreground Service for continuous background GPS speed and live wave height monitoring.
 * Speed always starts strictly at 0.0 km/h and rises only on verified physical movement.
 */
class BackgroundSpeedTrackerService : Service(), LocationListener {

    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var locationManager: LocationManager? = null
    private val movementTracker = PrecisionMovementTracker()
    private lateinit var settingsRepo: SettingsRepository
    private var locationHelper: LocationHelper? = null
    private var marineRepository: MarineRepository? = null
    private var currentSettings = AppSettings()
    private var lastSpeedAlarmTimeMs: Long = 0L
    private var idleWatchdogJob: Job? = null
    private var waveRefreshJob: Job? = null

    companion object {
        const val ACTION_START = "com.example.service.action.START_SPEED_TRACKING"
        const val ACTION_STOP = "com.example.service.action.STOP_SPEED_TRACKING"
        const val ACTION_RESET = "com.example.service.action.RESET_ODOMETER"

        private const val NOTIFICATION_ID = 1015
        private const val CHANNEL_ID = "background_speed_tracker"

        private val _trackingState = MutableStateFlow(SpeedTrackerState())
        val trackingState: StateFlow<SpeedTrackerState> = _trackingState.asStateFlow()

        private val _waveContextRevision = MutableStateFlow(0L)

        fun updateMarineContext(
            locationName: String? = null,
            waveHeightMeters: Double? = null,
            waveDirectionCompass: String? = null,
            windSpeedKmH: Double? = null,
            temperatureC: Double? = null,
            weatherDesc: String? = null
        ) {
            val prev = _trackingState.value
            val next = prev.copy(
                locationName = locationName ?: prev.locationName,
                waveHeightMeters = waveHeightMeters ?: prev.waveHeightMeters,
                waveDirectionCompass = waveDirectionCompass ?: prev.waveDirectionCompass,
                windSpeedKmH = windSpeedKmH ?: prev.windSpeedKmH,
                temperatureC = temperatureC ?: prev.temperatureC,
                weatherDesc = weatherDesc ?: prev.weatherDesc,
                waveUpdatedAtMs = if (waveHeightMeters != null) System.currentTimeMillis() else prev.waveUpdatedAtMs
            )
            if (next != prev) {
                _trackingState.value = next
                _waveContextRevision.value = System.currentTimeMillis()
            }
        }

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
        settingsRepo = SettingsRepository(this)
        locationHelper = LocationHelper(this)
        marineRepository = MarineRepository(settingsRepo, locationHelper)
        serviceScope.launch {
            settingsRepo.settingsFlow.collect {
                currentSettings = it
            }
        }
        serviceScope.launch {
            _waveContextRevision.collect {
                val st = _trackingState.value
                if (st.isRunning) {
                    updateNotification(st.speedKmh, st.distanceMeters, st.steps)
                }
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
                _trackingState.value = current.copy(
                    distanceMeters = 0.0,
                    steps = 0,
                    speedKmh = 0.0,
                    knots = 0.0,
                    isStationary = true
                )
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

        // Guarantee strictly 0.0 km/h whenever background speed tracking starts
        movementTracker.resetSpeedOnly()
        val prev = _trackingState.value
        _trackingState.value = prev.copy(
            isRunning = true,
            speedKmh = 0.0,
            knots = 0.0,
            isStationary = true
        )

        val initialNotif = buildNotification(
            speedKmh = 0.0,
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
        startIdleWatchdog()
        startBackgroundWaveSyncLoop()
    }

    private fun startIdleWatchdog() {
        idleWatchdogJob?.cancel()
        idleWatchdogJob = serviceScope.launch {
            while (isActive) {
                delay(2000L)
                if (movementTracker.decayIfIdle(4500L)) {
                    val cur = _trackingState.value
                    _trackingState.value = cur.copy(
                        speedKmh = 0.0,
                        knots = 0.0,
                        isStationary = true
                    )
                    updateNotification(0.0, cur.distanceMeters, cur.steps)
                }
            }
        }
    }

    private fun startBackgroundWaveSyncLoop() {
        waveRefreshJob?.cancel()
        waveRefreshJob = serviceScope.launch(Dispatchers.IO) {
            delay(2500L)
            while (isActive) {
                val st = _trackingState.value
                val ageMs = System.currentTimeMillis() - st.waveUpdatedAtMs
                if (st.waveHeightMeters == null || ageMs >= 10 * 60_000L) {
                    val lat = when {
                        st.latitude != 0.0 -> st.latitude
                        currentSettings.lastGpsLatitude != 0.0 -> currentSettings.lastGpsLatitude
                        else -> currentSettings.manualLatitude
                    }
                    val lon = when {
                        st.longitude != 0.0 -> st.longitude
                        currentSettings.lastGpsLongitude != 0.0 -> currentSettings.lastGpsLongitude
                        else -> currentSettings.manualLongitude
                    }
                    val locName = st.locationName.ifBlank {
                        currentSettings.lastGpsLocationName.ifBlank { currentSettings.manualLocationName }
                    }
                    try {
                        val repo = marineRepository
                        if (repo != null && lat != 0.0 && lon != 0.0) {
                            val res = repo.getSeaConditionReport(
                                latitude = lat,
                                longitude = lon,
                                customLocationName = locName.ifBlank { null },
                                alertThresholdMeters = currentSettings.waveThresholdMeters,
                                customApiKey = currentSettings.customApiKey,
                                language = AppLanguage.fromCode(currentSettings.appLanguage)
                            )
                            res.getOrNull()?.let { report ->
                                updateMarineContext(
                                    locationName = report.locationName,
                                    waveHeightMeters = report.wave.heightMeters,
                                    waveDirectionCompass = report.wave.directionCompass,
                                    windSpeedKmH = report.wind.speedKmH,
                                    temperatureC = report.weather.temperatureC,
                                    weatherDesc = report.weather.weatherDescriptionRu
                                )
                            }
                        }
                    } catch (_: Throwable) {}
                }
                delay(60_000L)
            }
        }
    }

    private fun stopTracking() {
        idleWatchdogJob?.cancel()
        idleWatchdogJob = null
        waveRefreshJob?.cancel()
        waveRefreshJob = null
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
            knots = 0.0,
            isStationary = true
        )
    }

    private fun requestLocationUpdates() {
        try {
            locationManager?.let { lm ->
                val gpsEnabled = lm.isProviderEnabled(LocationManager.GPS_PROVIDER)
                val fusedAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    lm.isProviderEnabled(LocationManager.FUSED_PROVIDER)

                if (fusedAvailable) {
                    try {
                        lm.requestLocationUpdates(
                            LocationManager.FUSED_PROVIDER,
                            1000L,
                            0.0f,
                            this
                        )
                    } catch (_: Exception) {}
                } else if (gpsEnabled) {
                    lm.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER,
                        1000L,
                        0.0f,
                        this
                    )
                } else if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    // Only fall back to coarse network provider when GPS is unavailable
                    lm.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER,
                        2000L,
                        0.0f,
                        this
                    )
                }

                // Only copy last known coordinates for background wave lookup — NEVER pass stale fixes to speed tracker
                val lastGps = try { lm.getLastKnownLocation(LocationManager.GPS_PROVIDER) } catch (_: Exception) { null }
                val lastNet = try { lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) } catch (_: Exception) { null }
                val coordSeed = lastGps ?: lastNet
                if (coordSeed != null && _trackingState.value.latitude == 0.0) {
                    _trackingState.value = _trackingState.value.copy(
                        latitude = coordSeed.latitude,
                        longitude = coordSeed.longitude
                    )
                }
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
        val prev = _trackingState.value

        _trackingState.value = prev.copy(
            isRunning = true,
            speedKmh = update.smoothedSpeedKmh,
            knots = knots,
            distanceMeters = update.totalTraveledMeters,
            steps = update.stepCount,
            bearing = update.bearing,
            latitude = if (update.currentLatitude != 0.0) update.currentLatitude else prev.latitude,
            longitude = if (update.currentLongitude != 0.0) update.currentLongitude else prev.longitude,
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
                "Фоновый режим: скорость и волны",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Отображает скорость (км/ч, узлы) и высоту волн ниже скорости в шторке и на экране блокировки"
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
        val state = _trackingState.value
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

        val waveLine = if (state.waveHeightMeters != null) {
            val waveStr = String.format(Locale.US, "%.1f м", state.waveHeightMeters)
            val dirPart = if (state.waveDirectionCompass.isNotBlank()) " (${state.waveDirectionCompass})" else ""
            val windPart = state.windSpeedKmH?.let { " • 💨 ${it.toInt()} км/ч" } ?: ""
            val tempPart = state.temperatureC?.let { String.format(Locale.US, " • 🌡️ %+.0f°C", it) } ?: ""
            "🌊 Волны: $waveStr$dirPart$windPart$tempPart"
        } else {
            "🌊 Волны: определение... • $distText"
        }

        val motionLine = if (speedKmh > 0.3) "В движении • Путь: $distText • Шаги: $steps" else "Стоянка • Путь: $distText • Шаги: $steps"
        val locPart = if (state.locationName.isNotBlank()) "\n📍 ${state.locationName}" else ""

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("⚡ $speedText км/ч ($knotsText узлов)")
            .setContentText(waveLine)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("$waveLine\n$motionLine$locPart\nФоновый мониторинг скорости и волн активен.")
            )
            .setOngoing(true)
            .setOnlyAlertOnce(true)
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

