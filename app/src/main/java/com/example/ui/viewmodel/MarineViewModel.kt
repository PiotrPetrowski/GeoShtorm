package com.example.ui.viewmodel

import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.MarineHotspot
import com.example.data.model.SeaConditionReport
import com.example.data.repository.AppSettings
import com.example.data.repository.DeviceUserRepository
import com.example.data.repository.MarineRepository
import com.example.data.repository.SettingsRepository
import com.example.service.NotificationHelper
import com.example.service.WorkScheduler
import com.example.util.AppLanguage
import com.example.util.LocationHelper
import com.example.util.MarineUtils
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

enum class MapLayerType {
    STANDARD,
    OPEN_SEA_MAP,
    TOPOGRAPHIC
}

data class MarineUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val report: SeaConditionReport? = null,
    val errorMessage: String? = null,
    val selectedLatitude: Double = 41.6428, // Default Batumi / Black Sea
    val selectedLongitude: Double = 41.6339,
    val selectedLocationName: String = "Батуми (Черное море)",
    val isUsingGps: Boolean = true,
    val userGpsLocation: Location? = null,
    val hasLocationPermission: Boolean = false,
    val isLocationServiceEnabled: Boolean = false,
    val isGeolocationActive: Boolean = false,
    val showLocationPromptDialog: Boolean = false,
    val hasNotificationPermission: Boolean = false,
    val mapLayerType: MapLayerType = MapLayerType.STANDARD,
    val settings: AppSettings = AppSettings(),
    val isHotspotsSheetOpen: Boolean = false,
    val is10DayForecastOpen: Boolean = false,
    val isLanguageDialogOpen: Boolean = false,
    val isWaveAlertExceeded: Boolean = false,
    val selectedForecastDayIndex: Int? = null
) {
    val currentLanguage: AppLanguage
        get() = AppLanguage.fromCode(settings.appLanguage)
}

class MarineViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)
    private val locationHelper = LocationHelper(application)
    private val marineRepository = MarineRepository(settingsRepository, locationHelper)

    private val _uiState = MutableStateFlow(MarineUiState())
    val uiState: StateFlow<MarineUiState> = _uiState.asStateFlow()

    val popularHotspots = marineRepository.popularHotspots

    init {
        // Collect saved settings and maintain WorkScheduler
        viewModelScope.launch {
            settingsRepository.settingsFlow.collectLatest { appSettings ->
                val prevLang = _uiState.value.settings.appLanguage
                val isFirstLaunch = !appSettings.isLanguageConfigured

                _uiState.update { current ->
                    current.copy(
                        settings = appSettings,
                        isLanguageDialogOpen = if (isFirstLaunch && !appSettings.isLanguageConfigured) true else current.isLanguageDialogOpen,
                        isWaveAlertExceeded = current.report?.wave?.heightMeters?.let { h ->
                            appSettings.waveAlertEnabled && h >= appSettings.waveThresholdMeters
                        } ?: false
                    )
                }

                // If language changed while app is running, reload data to update all strings
                if (prevLang != appSettings.appLanguage && _uiState.value.report != null) {
                    loadLocationData(
                        _uiState.value.selectedLatitude,
                        _uiState.value.selectedLongitude,
                        _uiState.value.selectedLocationName,
                        isRefresh = true
                    )
                }

                // Schedule background worker according to settings
                if ((appSettings.waveAlertEnabled || appSettings.rainAlertEnabled) && appSettings.notificationsEnabled) {
                    WorkScheduler.schedulePeriodicWaveCheck(getApplication())
                } else {
                    WorkScheduler.cancelPeriodicWaveCheck(getApplication())
                }

                // Maintain background speed tracking service according to setting
                if (appSettings.backgroundSpeedTrackingEnabled && locationHelper.hasLocationPermission()) {
                    try {
                        com.example.service.BackgroundSpeedTrackerService.start(getApplication())
                    } catch (e: Exception) {}
                } else if (!appSettings.backgroundSpeedTrackingEnabled && com.example.service.BackgroundSpeedTrackerService.trackingState.value.isRunning) {
                    com.example.service.BackgroundSpeedTrackerService.stop(getApplication())
                }
            }
        }

        // Sync geolocation status on launch
        checkAndSyncGeolocation()
    }

    fun checkAndSyncGeolocation() {
        val hasPerm = locationHelper.hasLocationPermission()
        val isServiceEnabled = locationHelper.isLocationServiceEnabled()
        val isGeoActive = hasPerm && isServiceEnabled
        val shouldNotify = _uiState.value.settings.locationPromptNotificationEnabled

        _uiState.update { current ->
            current.copy(
                hasLocationPermission = hasPerm,
                isLocationServiceEnabled = isServiceEnabled,
                isGeolocationActive = isGeoActive,
                showLocationPromptDialog = false,
                isLoading = if (!isGeoActive && current.report == null) false else current.isLoading
            )
        }

        if (!isGeoActive) {
            locationTrackingJob?.cancel()
            if (shouldNotify) {
                NotificationHelper.showEnableLocationNotification(getApplication())
            } else {
                NotificationHelper.cancelEnableLocationNotification(getApplication())
            }
            // If GPS is disabled or unavailable, keep showing weather for default/selected location
            if (_uiState.value.report == null) {
                loadLocationData(
                    _uiState.value.selectedLatitude,
                    _uiState.value.selectedLongitude,
                    _uiState.value.selectedLocationName
                )
            }
        } else {
            NotificationHelper.cancelEnableLocationNotification(getApplication())
            startContinuousLocationTracking()
            if (_uiState.value.settings.backgroundSpeedTrackingEnabled) {
                try {
                    com.example.service.BackgroundSpeedTrackerService.start(getApplication())
                } catch (e: Exception) {}
            }
            if (_uiState.value.isUsingGps) {
                fetchGpsLocationAndData()
            } else if (_uiState.value.report == null) {
                loadLocationData(
                    _uiState.value.selectedLatitude,
                    _uiState.value.selectedLongitude,
                    _uiState.value.selectedLocationName
                )
            }
        }
    }

    fun toggleGpsMode(enabled: Boolean) {
        viewModelScope.launch {
            if (enabled) {
                settingsRepository.updateLocationMode("GPS")
                _uiState.update { it.copy(isUsingGps = true) }
                fetchGpsLocationAndData()
            } else {
                settingsRepository.updateLocationMode("MANUAL")
                _uiState.update { it.copy(isUsingGps = false) }
                locationTrackingJob?.cancel()
            }
        }
    }

    fun updateLocationPromptNotificationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateLocationPromptNotificationEnabled(enabled)
            if (!enabled) {
                NotificationHelper.cancelEnableLocationNotification(getApplication())
                _uiState.update { it.copy(showLocationPromptDialog = false) }
            }
        }
    }

    fun dismissLocationPrompt() {
        _uiState.update { it.copy(showLocationPromptDialog = false) }
    }

    fun openLocationPrompt() {
        _uiState.update { it.copy(showLocationPromptDialog = true) }
    }

    fun setAppLanguage(langCode: String) {
        viewModelScope.launch {
            settingsRepository.updateLanguage(langCode)
            _uiState.update { it.copy(isLanguageDialogOpen = false) }
        }
    }

    fun toggleLanguageDialog(open: Boolean) {
        _uiState.update { it.copy(isLanguageDialogOpen = open) }
    }

    fun toggle10DayForecast(open: Boolean) {
        _uiState.update { it.copy(is10DayForecastOpen = open) }
    }

    fun selectForecastDay(dayIndex: Int?) {
        _uiState.update { it.copy(selectedForecastDayIndex = dayIndex) }
    }

    private var locationTrackingJob: Job? = null

    fun startContinuousLocationTracking() {
        locationTrackingJob?.cancel()
        locationTrackingJob = viewModelScope.launch {
            try {
                // Immediate sync from last known location if available
                locationHelper.getLastKnownSystemLocation()?.let { fastLoc ->
                    if (fastLoc.latitude != 0.0 && fastLoc.longitude != 0.0) {
                        DeviceUserRepository.getInstance(getApplication()).updateMyLocation(
                            fastLoc.latitude,
                            fastLoc.longitude,
                            (fastLoc.speed * 3.6).toDouble(),
                            fastLoc.bearing.toDouble()
                        )
                    }
                }

                locationHelper.getLocationUpdates(2000L).collect { location ->
                    _uiState.update { current ->
                        current.copy(
                            userGpsLocation = location
                        )
                    }
                    if (location.latitude != 0.0 && location.longitude != 0.0) {
                        DeviceUserRepository.getInstance(getApplication()).updateMyLocation(
                            location.latitude,
                            location.longitude,
                            (location.speed * 3.6).toDouble(),
                            location.bearing.toDouble()
                        )
                    }
                }
            } catch (e: Throwable) {
                // Log and keep running
            }
        }
    }

    fun setLocationPermissionGranted(granted: Boolean) {
        if (granted) {
            DeviceUserRepository.getInstance(getApplication()).refreshLocation()
        }
        checkAndSyncGeolocation()
    }

    fun setNotificationPermissionGranted(granted: Boolean) {
        _uiState.update { it.copy(hasNotificationPermission = granted) }
        if (granted) {
            WorkScheduler.schedulePeriodicWaveCheck(getApplication())
            WorkScheduler.triggerImmediateWaveCheck(getApplication())
            _uiState.value.report?.let { report ->
                send10DayWaveAndWeatherAlerts(report)
            }
        }
    }

    fun fetchGpsLocationAndData() {
        val hasPerm = locationHelper.hasLocationPermission()
        val isServiceEnabled = locationHelper.isLocationServiceEnabled()
        val isGeoActive = hasPerm && isServiceEnabled

        if (!isGeoActive) {
            _uiState.update {
                it.copy(
                    hasLocationPermission = hasPerm,
                    isLocationServiceEnabled = isServiceEnabled,
                    isGeolocationActive = false,
                    showLocationPromptDialog = false,
                    isLoading = false
                )
            }
            if (_uiState.value.report == null) {
                loadLocationData(
                    _uiState.value.selectedLatitude,
                    _uiState.value.selectedLongitude,
                    _uiState.value.selectedLocationName
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, isUsingGps = true, isGeolocationActive = true) }
            val lang = _uiState.value.currentLanguage
            val fastLoc = locationHelper.getLastKnownSystemLocation()
            if (fastLoc != null) {
                val fastResolvedName = locationHelper.resolveLocationName(fastLoc.latitude, fastLoc.longitude, lang)
                settingsRepository.updateLastGpsLocation(fastLoc.latitude, fastLoc.longitude, fastResolvedName)
                val isFastLocFresh = (System.currentTimeMillis() - fastLoc.time) <= 10_000L
                _uiState.update {
                    it.copy(
                        userGpsLocation = if (isFastLocFresh) fastLoc else it.userGpsLocation,
                        selectedLatitude = fastLoc.latitude,
                        selectedLongitude = fastLoc.longitude,
                        selectedLocationName = fastResolvedName
                    )
                }
                if (fastLoc.latitude != 0.0 && fastLoc.longitude != 0.0) {
                    DeviceUserRepository.getInstance(getApplication()).updateMyLocation(
                        fastLoc.latitude,
                        fastLoc.longitude,
                        0.0,
                        fastLoc.bearing.toDouble()
                    )
                }
            }
            val location = locationHelper.getCurrentLocation()
            if (location != null) {
                val resolvedName = locationHelper.resolveLocationName(location.latitude, location.longitude, lang)
                settingsRepository.updateLastGpsLocation(location.latitude, location.longitude, resolvedName)
                _uiState.update {
                    it.copy(
                        userGpsLocation = location,
                        selectedLatitude = location.latitude,
                        selectedLongitude = location.longitude,
                        selectedLocationName = resolvedName
                    )
                }
                if (location.latitude != 0.0 && location.longitude != 0.0) {
                    DeviceUserRepository.getInstance(getApplication()).updateMyLocation(
                        location.latitude,
                        location.longitude,
                        (location.speed * 3.6).toDouble(),
                        location.bearing.toDouble()
                    )
                }
                loadLocationData(
                    location.latitude,
                    location.longitude,
                    resolvedName
                )
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun selectLocationOnMap(latitude: Double, longitude: Double, name: String? = null) {
        viewModelScope.launch {
            val lang = _uiState.value.currentLanguage
            val placeholder = name ?: when (lang) {
                AppLanguage.ENGLISH -> "Resolving location..."
                AppLanguage.GEORGIAN -> "მდებარეობის დადგენა..."
                AppLanguage.RUSSIAN -> "Определение города / страны..."
            }
            _uiState.update {
                it.copy(
                    isUsingGps = false,
                    selectedLatitude = latitude,
                    selectedLongitude = longitude,
                    selectedLocationName = placeholder
                )
            }
            settingsRepository.updateLocationMode("MANUAL")
            loadLocationData(latitude, longitude, name)
        }
    }

    fun selectHotspot(hotspot: MarineHotspot) {
        viewModelScope.launch {
            val lang = _uiState.value.currentLanguage
            val hName = "${hotspot.getName(lang)} (${hotspot.getSeaName(lang)})"
            _uiState.update {
                it.copy(
                    isUsingGps = false,
                    selectedLatitude = hotspot.latitude,
                    selectedLongitude = hotspot.longitude,
                    selectedLocationName = hName,
                    isHotspotsSheetOpen = false
                )
            }
            settingsRepository.updateLocationMode("MANUAL")
            settingsRepository.updateManualLocation(
                hotspot.latitude,
                hotspot.longitude,
                hName
            )
            loadLocationData(hotspot.latitude, hotspot.longitude, hName)
        }
    }

    fun refreshData() {
        val hasPerm = locationHelper.hasLocationPermission()
        val isServiceEnabled = locationHelper.isLocationServiceEnabled()
        val isGeoActive = hasPerm && isServiceEnabled

        if (!isGeoActive) {
            _uiState.update {
                it.copy(
                    hasLocationPermission = hasPerm,
                    isLocationServiceEnabled = isServiceEnabled,
                    isGeolocationActive = false,
                    showLocationPromptDialog = true,
                    isRefreshing = false,
                    report = null
                )
            }
            NotificationHelper.showEnableLocationNotification(getApplication())
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, errorMessage = null) }
            val loc = locationHelper.getCurrentLocation()
            if (loc != null) {
                _uiState.update {
                    it.copy(
                        userGpsLocation = loc,
                        selectedLatitude = loc.latitude,
                        selectedLongitude = loc.longitude
                    )
                }
            }
            loadLocationData(
                _uiState.value.selectedLatitude,
                _uiState.value.selectedLongitude,
                _uiState.value.selectedLocationName,
                isRefresh = true
            )
        }
    }

    private fun loadLocationData(
        lat: Double,
        lon: Double,
        customName: String?,
        isRefresh: Boolean = false
    ) {
        viewModelScope.launch {
            if (!_uiState.value.isGeolocationActive) {
                _uiState.update { it.copy(isLoading = false, isRefreshing = false, report = null) }
                return@launch
            }

            if (!isRefresh) {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            }

            val threshold = _uiState.value.settings.waveThresholdMeters
            val apiKey = _uiState.value.settings.customApiKey
            val lang = _uiState.value.currentLanguage

            val result = marineRepository.getSeaConditionReport(
                latitude = lat,
                longitude = lon,
                customLocationName = customName,
                alertThresholdMeters = threshold,
                customApiKey = apiKey,
                language = lang
            )

            result.fold(
                onSuccess = { report ->
                    val isExceeded = _uiState.value.settings.waveAlertEnabled &&
                            report.wave.heightMeters >= threshold

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            report = report,
                            selectedLocationName = report.locationName,
                            isWaveAlertExceeded = isExceeded,
                            errorMessage = null
                        )
                    }

                    com.example.service.BackgroundSpeedTrackerService.updateMarineContext(
                        locationName = report.locationName,
                        waveHeightMeters = report.wave.heightMeters,
                        waveDirectionCompass = report.wave.directionCompass,
                        windSpeedKmH = report.wind.speedKmH,
                        temperatureC = report.weather.temperatureC,
                        weatherDesc = report.weather.weatherDescriptionRu
                    )

                    if (!_uiState.value.isUsingGps) {
                        settingsRepository.updateManualLocation(lat, lon, report.locationName)
                    }

                    // Live check for immediate user feedback on refresh
                    if (isExceeded && _uiState.value.settings.notificationsEnabled && _uiState.value.hasNotificationPermission) {
                        checkAndSendCriticalWaveAlert(report)
                    }

                    // Live dispatch for 10-day weather and wave notifications
                    if (_uiState.value.settings.notificationsEnabled && _uiState.value.hasNotificationPermission) {
                        send10DayWaveAndWeatherAlerts(report)
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = error.localizedMessage ?: "Ошибка сети"
                        )
                    }
                }
            )
        }
    }

    fun setWaveThreshold(threshold: Float) {
        viewModelScope.launch {
            settingsRepository.updateWaveThreshold(threshold)
        }
    }

    fun setWaveAlertEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateWaveAlertEnabled(enabled)
        }
    }

    fun setRainAlertEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateRainAlertEnabled(enabled)
        }
    }

    fun setFishingAlertEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateFishingAlertEnabled(enabled)
        }
    }

    fun setWave10DayAlertEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateWave10DayAlertEnabled(enabled)
            if (enabled && _uiState.value.hasNotificationPermission) {
                _uiState.value.report?.let { report ->
                    send10DayWaveAndWeatherAlerts(report)
                }
            } else if (!enabled) {
                NotificationHelper.cancelAllNonWaveNotifications(getApplication())
            }
        }
    }

    fun checkAndSendCriticalWaveAlert(report: SeaConditionReport) {
        val context = getApplication<Application>()
        val settings = _uiState.value.settings
        if (!settings.waveAlertEnabled || !settings.notificationsEnabled || !_uiState.value.hasNotificationPermission) {
            return
        }

        val threshold = settings.waveThresholdMeters.toDouble()
        val currentWave = report.wave.heightMeters
        val exceededDays = report.dailyForecast.filter { day ->
            day.isWaterDataAvailable && (day.waveHeightMaxMeters ?: 0.0) >= threshold
        }

        if (currentWave >= threshold) {
            NotificationHelper.showCriticalWaveThresholdAlert(
                context = context,
                locationName = report.locationName,
                waveHeightMeters = currentWave,
                thresholdMeters = threshold,
                waveDirectionRu = "${report.wave.directionCompass} (${report.wave.directionFullRu})",
                windSpeedKmH = report.wind.speedKmH,
                targetDayLabel = "Сегодня (прямо сейчас)",
                peakTime = null
            )
        } else if (exceededDays.isNotEmpty()) {
            val firstDay = exceededDays.first()
            val maxWave = firstDay.waveHeightMaxMeters ?: threshold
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
                thresholdMeters = threshold,
                waveDirectionRu = firstDay.waveDirectionCompass ?: report.wave.directionCompass,
                windSpeedKmH = firstDay.windSpeedMaxKmH,
                targetDayLabel = dayLabel,
                peakTime = peakTimeStr
            )
        }
    }

    fun sendTestCriticalWaveAlert() {
        val report = _uiState.value.report
        val loc = report?.locationName ?: _uiState.value.selectedLocationName
        val threshold = _uiState.value.settings.waveThresholdMeters.toDouble()
        val waveHeight = if ((report?.wave?.heightMeters ?: 0.0) >= threshold) {
            report!!.wave.heightMeters
        } else {
            maxOf(2.2, threshold + 0.3)
        }
        val dir = report?.wave?.directionFullRu ?: "Юго-Западное"
        val wind = report?.wind?.speedKmH ?: 42.0

        NotificationHelper.showCriticalWaveThresholdAlert(
            context = getApplication(),
            locationName = loc,
            waveHeightMeters = waveHeight,
            thresholdMeters = threshold,
            waveDirectionRu = dir,
            windSpeedKmH = wind,
            targetDayLabel = "Тестовое предупреждение (сейчас)",
            peakTime = "14:00",
            force = true
        )
    }

    fun send10DayWaveAndWeatherAlerts(report: SeaConditionReport) {
        val context = getApplication<Application>()
        if (!NotificationHelper.canSendDailyNotification(context)) return
        val dailyForecast = report.dailyForecast

        // 1. 10-Day Wave Alert
        val waveDaysList = dailyForecast.filter { day ->
            day.isWaterDataAvailable && (day.waveHeightMaxMeters ?: 0.0) >= 0.4
        }
        if (waveDaysList.isNotEmpty() && _uiState.value.settings.wave10DayAlertEnabled) {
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
            NotificationHelper.show10DayWaveAlert(
                context = context,
                locationName = report.locationName,
                waveDaysSummary = formattedWaveDays.joinToString("\n"),
                maxWaveHeight = maxWave,
                firstWaveDate = firstDate
            )
        }

        // 2. 10-Day Rain and Downpour Alert (Tomorrow downpour highlighted in red)
        val rainDaysList = dailyForecast.filter { day ->
            day.precipitationProbabilityPercent >= 30 ||
                day.precipitationSumMm >= 0.8 ||
                day.weatherCode in listOf(65, 81, 82, 95, 96, 99) ||
                day.weatherDescriptionRu.contains("ливень", ignoreCase = true) ||
                day.weatherDescriptionRu.contains("дождь", ignoreCase = true)
        }
        if (rainDaysList.isNotEmpty() && _uiState.value.settings.rainAlertEnabled) {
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

    fun send10DayFishingAlertTest() {
        val report = _uiState.value.report ?: return
        val lang = _uiState.value.currentLanguage
        val plans = com.example.util.FishingForecastEngine.calculate10DayFishingPlans(
            dailyForecast = report.dailyForecast,
            lang = lang
        )
        val (fTitle, fDetails) = com.example.util.FishingForecastEngine.build10DayFishingNotificationSummary(
            locationName = report.locationName,
            plans = plans,
            lang = lang
        )
        val shortText = if (plans.isNotEmpty()) {
            val best = plans.maxByOrNull { it.biteScore }
            "${best?.dayLabel ?: "Скоро"}: лучший клёв (${best?.biteScore ?: 90}%)!"
        } else "Рыболовный прогноз на 10 дней"

        NotificationHelper.showFishingForecastAlert(
            context = getApplication(),
            title = fTitle,
            shortText = shortText,
            fullDetails = fDetails
        )
    }

    fun sendDayFishingReminder(dayIndex: Int) {
        val report = _uiState.value.report ?: return
        val lang = _uiState.value.currentLanguage
        val plans = com.example.util.FishingForecastEngine.calculate10DayFishingPlans(
            dailyForecast = report.dailyForecast,
            lang = lang
        )
        val plan = plans.getOrNull(dayIndex) ?: return
        val (fTitle, fDetails) = com.example.util.FishingForecastEngine.buildSingleDayReminderText(
            locationName = report.locationName,
            plan = plan,
            lang = lang
        )
        val topFish = plan.recommendedFish.firstOrNull()?.fish?.getName(lang) ?: "Рыбалка"
        val shortText = "${plan.dayLabel}: клёв ${plan.biteScore}%, в приоритете $topFish!"

        NotificationHelper.showFishingDayReminder(
            context = getApplication(),
            title = fTitle,
            shortText = shortText,
            fullDetails = fDetails,
            notificationId = 1100 + dayIndex
        )
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateNotificationsEnabled(enabled)
            if (!enabled) {
                NotificationHelper.cancelAllNotifications(getApplication())
            }
        }
    }

    fun setForecast10DayEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateForecast10DayEnabled(enabled)
        }
    }

    fun setWindUnit(unit: String) {
        viewModelScope.launch {
            settingsRepository.updateWindUnit(unit)
        }
    }

    fun setDepthUnit(unit: String) {
        viewModelScope.launch {
            settingsRepository.updateDepthUnit(unit)
        }
    }

    fun setPressureUnit(unit: String) {
        viewModelScope.launch {
            settingsRepository.updatePressureUnit(unit)
        }
    }

    fun setTemperatureUnit(unit: String) {
        viewModelScope.launch {
            settingsRepository.updateTemperatureUnit(unit)
        }
    }

    fun setSolunarEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateSolunarEnabled(enabled)
        }
    }

    fun setAnchorAlarmEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateAnchorAlarmEnabled(enabled)
        }
    }

    fun setAnchorAlarmRadius(radius: Float) {
        viewModelScope.launch {
            settingsRepository.updateAnchorAlarmRadius(radius)
        }
    }

    fun setAnchorAlarmRadius(radius: Int) {
        setAnchorAlarmRadius(radius.toFloat())
    }

    fun setPressureDropAlert(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updatePressureDropAlert(enabled)
        }
    }

    fun setPressureDropAlertEnabled(enabled: Boolean) {
        setPressureDropAlert(enabled)
    }

    fun setFishingType(type: String) {
        viewModelScope.launch {
            settingsRepository.updateFishingType(type)
        }
    }

    fun setVibrationAlerts(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateVibrationAlerts(enabled)
        }
    }

    fun setCustomApiKey(key: String) {
        viewModelScope.launch {
            settingsRepository.updateCustomApiKey(key)
        }
    }

    fun setSoundAlerts(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateSoundAlerts(enabled)
        }
    }

    fun setMapLayer(layer: MapLayerType) {
        _uiState.update { it.copy(mapLayerType = layer) }
    }

    fun setHomeBase(lat: Double, lon: Double, name: String) {
        viewModelScope.launch {
            settingsRepository.updateHomeBase(lat, lon, name)
        }
    }

    fun clearHomeBase() {
        viewModelScope.launch {
            settingsRepository.clearHomeBase()
        }
    }

    fun setNightModeRed(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateNightModeRed(enabled)
        }
    }

    fun setBackgroundSpeedTracking(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateBackgroundSpeedTracking(enabled)
            val ctx = getApplication<android.app.Application>()
            if (enabled) {
                com.example.service.BackgroundSpeedTrackerService.start(ctx)
            } else {
                com.example.service.BackgroundSpeedTrackerService.stop(ctx)
            }
        }
    }

    fun setSpeedAlarmEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateSpeedAlarmEnabled(enabled)
        }
    }

    fun setSpeedAlarmThreshold(threshold: Float) {
        viewModelScope.launch {
            settingsRepository.updateSpeedAlarmThreshold(threshold)
        }
    }

    fun setOfflineSurvivalCache(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateOfflineSurvivalCache(enabled)
        }
    }

    fun setSosEmergencyNumber(number: String) {
        viewModelScope.launch {
            settingsRepository.updateSosEmergencyNumber(number)
        }
    }

    fun toggleHotspotsSheet(open: Boolean) {
        _uiState.update { it.copy(isHotspotsSheetOpen = open) }
    }

    fun forceSyncDeviceUsers() {
        DeviceUserRepository.getInstance(getApplication()).forceSyncNow()
    }

    val newUserDiscoveredEvent = DeviceUserRepository.getInstance(getApplication()).newUserDiscoveredEvent

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
