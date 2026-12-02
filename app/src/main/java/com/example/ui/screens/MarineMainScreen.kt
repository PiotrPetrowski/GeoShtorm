package com.example.ui.screens

import com.example.R

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.data.model.DailyForecastDay
import com.example.data.model.HourlyForecastPoint
import com.example.util.AppLocale
import java.util.Calendar
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.GpsNotFixed
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhonelinkLock
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.graphics.BitmapFactory
import android.util.Base64
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import com.example.data.model.FishBiome
import com.example.data.model.MarineHotspot
import com.example.data.model.UnifiedFishDatabase
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.ui.components.computeCloudRadarData
import com.example.ui.components.calculateDestinationPoint
import com.example.ui.components.EmergencySmsDialog
import com.example.ui.components.FishingWeatherHubDialog
import com.example.ui.components.calculateFishingBiteScore
import com.example.ui.components.MarineSettingsDialog
import com.example.util.PrecisionMovementTracker
import com.example.ui.components.MarineMapView
import com.example.ui.components.UnifiedFishCatalogSection
import com.example.ui.components.formatWindValueByUnit
import com.example.ui.theme.AtmosphereSunContainer
import com.example.ui.theme.AtmosphereSunYellow
import com.example.ui.theme.BrandNavyPrimary
import com.example.ui.theme.BrandOnSkyContainer
import com.example.ui.theme.BrandSkyContainer
import com.example.ui.theme.OceanTeal
import com.example.ui.theme.WaveAlertOrange
import com.example.ui.theme.WaveAlertRed
import com.example.ui.viewmodel.MarineUiState
import com.example.util.AppLanguage
import com.example.util.LocStrings
import com.example.util.MarineRoutingEngine
import com.example.data.model.SavedFishingSpot
import com.example.data.repository.FishingRepository
import com.example.ui.screens.MyFishingSpotsDialog
import com.example.ui.screens.SaveFishingSpotDialog
import java.util.Locale

enum class MarineAppTab {
    MAP_WAVES,
    WEATHER_WAVES
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarineMainScreen(
    uiState: MarineUiState,
    onRefresh: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHotspots: () -> Unit,
    onCloseHotspots: () -> Unit,
    onSelectLocationOnMap: (Double, Double) -> Unit,
    onCenterOnGps: () -> Unit,
    onSelectHotspot: (MarineHotspot) -> Unit,
    onDismissError: () -> Unit,
    onToggle10DayForecast: (Boolean) -> Unit,
    onToggleLanguageDialog: (Boolean) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onSelectForecastDay: (Int?) -> Unit,
    hotspotsList: List<MarineHotspot>,
    onUpdateWaveAlertEnabled: (Boolean) -> Unit = {},
    onUpdateWaveThreshold: (Float) -> Unit = {},
    onUpdateRainAlertEnabled: (Boolean) -> Unit = {},
    onUpdateFishingAlertEnabled: (Boolean) -> Unit = {},
    onTrigger10DayFishingAlert: () -> Unit = {},
    onTriggerDayFishingReminder: (Int) -> Unit = {},
    onUpdateWindUnit: (String) -> Unit = {},
    onUpdateDepthUnit: (String) -> Unit = {},
    onUpdatePressureUnit: (String) -> Unit = {},
    onUpdateTemperatureUnit: (String) -> Unit = {},
    onUpdateSolunarEnabled: (Boolean) -> Unit = {},
    onUpdateAnchorAlarmEnabled: (Boolean) -> Unit = {},
    onUpdateAnchorAlarmRadius: (Int) -> Unit = {},
    onUpdatePressureDropAlertEnabled: (Boolean) -> Unit = {},
    onUpdateFishingType: (String) -> Unit = {},
    onUpdateSoundAlerts: (Boolean) -> Unit = {},
    onUpdateVibrationAlerts: (Boolean) -> Unit = {},
    onRequestEnableLocation: () -> Unit = {},
    onDismissLocationPrompt: () -> Unit = {},
    onToggleGpsMode: (Boolean) -> Unit = {},
    onUpdateLocationPromptNotificationEnabled: (Boolean) -> Unit = {},
    onUpdateBackgroundSpeedTracking: (Boolean) -> Unit = {},
    onUpdateSpeedAlarmEnabled: (Boolean) -> Unit = {},
    onUpdateSpeedAlarmThreshold: (Float) -> Unit = {},
    onUpdateNightModeRed: (Boolean) -> Unit = {},
    onUpdateOfflineSurvivalCache: (Boolean) -> Unit = {},
    onUpdateSosEmergencyNumber: (String) -> Unit = {},
    onResetOdometer: () -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf(MarineAppTab.MAP_WAVES) }
    var isSettingsDialogOpen by remember { mutableStateOf(false) }
    var isFishingWeatherHubOpen by remember { mutableStateOf(false) }
    var isWaveHeightOverlayEnabled by remember { mutableStateOf(true) }
    var isCloudOverlayEnabled by remember { mutableStateOf(false) }
    var isEmergencySmsDialogOpen by remember { mutableStateOf(false) }
    var selectedFishCategory by remember { mutableStateOf(FishBiome.ALL) }
    var externalTargetSpot by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var showHourlyWavesList by remember { mutableStateOf(false) }
    var selectedWavesTab by remember { mutableStateOf(0) } // 0 = Hourly, 1 = Daily
    val currentLang = uiState.currentLanguage
    val strings = LocStrings.get(currentLang)

    val context = LocalContext.current

    // Collect continuous background GPS speed tracker state from service
    val bgSpeedTrackerState by com.example.service.BackgroundSpeedTrackerService.trackingState.collectAsState()

    // Automatic background motion & precision speed tracker (GPS + Step Sensors)
    val movementTracker = remember { PrecisionMovementTracker() }

    // Persistent background hardware sensor registration (Step detector / Accelerometer)
    DisposableEffect(Unit) {
        movementTracker.registerSensors(context)
        onDispose {
            movementTracker.unregisterSensors(context)
        }
    }

    // Motion & Odometer State (Runs continuously in background in weather without start/stop)
    var currentSpeedKmh by remember { mutableDoubleStateOf(0.0) }
    var currentTraveledDistanceMeters by remember { mutableDoubleStateOf(0.0) }
    var currentStepCount by remember { mutableIntStateOf(0) }

    val displaySpeedKmh = if (bgSpeedTrackerState.isRunning) bgSpeedTrackerState.speedKmh else currentSpeedKmh
    val displayDistanceMeters = if (bgSpeedTrackerState.isRunning) bgSpeedTrackerState.distanceMeters else currentTraveledDistanceMeters
    val displaySteps = if (bgSpeedTrackerState.isRunning) bgSpeedTrackerState.steps else currentStepCount
    val displayBearing = if (bgSpeedTrackerState.isRunning) bgSpeedTrackerState.bearing else 0.0
    var resetOdometerAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var selectedPointStreet by remember { mutableStateOf<String?>(null) }
    var selectedPointDistance by remember { mutableStateOf<String?>(null) }
    var selectedPointWalkingTime by remember { mutableStateOf<String?>(null) }
    var clearRouteAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    // Automatic GPS updates tracking speed & distance when map tab is not active
    LaunchedEffect(uiState.userGpsLocation, selectedTab) {
        if (selectedTab != MarineAppTab.MAP_WAVES) {
            uiState.userGpsLocation?.let { loc ->
                val update = movementTracker.processLocation(loc)
                currentSpeedKmh = update.smoothedSpeedKmh
                currentTraveledDistanceMeters = update.totalTraveledMeters
                currentStepCount = update.stepCount
            }
        }
    }

    // Idle decay watchdog when map tab is hidden so speed always returns cleanly to 0.0 when stationary
    LaunchedEffect(movementTracker, selectedTab) {
        while (isActive) {
            delay(1500L)
            if (selectedTab != MarineAppTab.MAP_WAVES && movementTracker.decayIfIdle(4500L)) {
                currentSpeedKmh = 0.0
            }
        }
    }

    var showSpeedDetailsDialog by remember { mutableStateOf(false) }

    // Cancel all notifications if notifications are disabled
    LaunchedEffect(uiState.settings.notificationsEnabled) {
        if (!uiState.settings.notificationsEnabled) {
            com.example.service.NotificationHelper.cancelAllNotifications(context)
        }
    }

    // Compute effective weather, wave and wind data depending on whether a forecast day is selected
    val selectedDay = uiState.selectedForecastDayIndex?.let { idx ->
        uiState.report?.dailyForecast?.getOrNull(idx)
    }

    val effectiveWaveHeight = selectedDay?.waveHeightMaxMeters ?: uiState.report?.wave?.heightMeters
    val effectiveWaveDirection = selectedDay?.waveDirectionDegrees ?: uiState.report?.wave?.directionDegrees
    val effectiveWeatherCode = selectedDay?.weatherCode ?: uiState.report?.weather?.weatherCode
    val effectiveWindSpeed = selectedDay?.windSpeedMaxKmH ?: uiState.report?.wind?.speedKmH
    val effectiveWindDirection = selectedDay?.windDirectionDegrees ?: uiState.report?.wind?.directionDegrees
    val effectivePrecipitationMm = selectedDay?.precipitationSumMm ?: uiState.report?.weather?.precipitationMm ?: 0.0
    val effectiveCloudCover = uiState.report?.weather?.cloudCoverPercent ?: when (effectiveWeatherCode ?: 0) {
        0 -> 0
        1 -> 15
        2 -> 45
        3 -> 90
        in 51..67, in 80..82 -> 95
        in 95..99 -> 100
        else -> 20
    }
    val effectiveTemperatureC = selectedDay?.tempMaxC ?: uiState.report?.weather?.temperatureC ?: 20.0

    // Hourly Forecast for Waves (24 hours data for today or selected forecast day)
    val effectiveHourlyList = remember(uiState.report, uiState.selectedForecastDayIndex, effectiveWaveHeight) {
        val report = uiState.report
        val list = if (report != null) {
            val selectedDayIndex = uiState.selectedForecastDayIndex
            if (selectedDayIndex != null && selectedDayIndex in report.dailyForecast.indices) {
                val day = report.dailyForecast[selectedDayIndex]
                day.hourlyForecast.ifEmpty { report.hourlyForecast }
            } else {
                report.hourlyForecast
            }
        } else {
            emptyList()
        }

        if (list.isEmpty() && report != null) {
            (0 until 24).map { h ->
                HourlyForecastPoint(
                    timeLabel = String.format(Locale.getDefault(), "%02d:00", h),
                    hourOfDay = h,
                    waveHeightMeters = effectiveWaveHeight ?: 0.5,
                    waveDirectionDegrees = effectiveWaveDirection ?: 240.0,
                    windSpeedKmH = effectiveWindSpeed ?: 12.0,
                    windDirectionDegrees = effectiveWindDirection ?: 270.0,
                    temperatureC = effectiveTemperatureC,
                    weatherCode = effectiveWeatherCode ?: 0,
                    precipitationProbabilityPercent = 10
                )
            }
        } else {
            list
        }
    }

    val combinedResetOdometer: () -> Unit = {
        onResetOdometer()
        resetOdometerAction?.invoke()
        movementTracker.resetOdometer()
        currentTraveledDistanceMeters = 0.0
        currentStepCount = 0
        currentSpeedKmh = 0.0
    }

    // Background tracking mode for live speed + waves below speed in status bar / lockscreen
    LaunchedEffect(
        uiState.settings.notificationsEnabled,
        bgSpeedTrackerState.isRunning,
        displaySpeedKmh,
        effectiveWaveHeight,
        effectiveWaveDirection,
        effectiveTemperatureC,
        effectiveWeatherCode,
        effectiveWindSpeed,
        uiState.selectedLocationName,
        currentLang
    ) {
        val weatherDesc = selectedDay?.weatherDescriptionRu ?: uiState.report?.weather?.weatherDescriptionRu ?: "Ясно"
        val locName = com.example.service.NotificationHelper.sanitizeLocation(uiState.selectedLocationName)
        val waveCompass = effectiveWaveDirection?.let { AppLocale.degreesToCompass(it, currentLang) }
            ?: uiState.report?.wave?.directionCompass
            ?: ""

        com.example.service.BackgroundSpeedTrackerService.updateMarineContext(
            locationName = locName,
            waveHeightMeters = effectiveWaveHeight,
            waveDirectionCompass = waveCompass,
            windSpeedKmH = effectiveWindSpeed,
            temperatureC = effectiveTemperatureC,
            weatherDesc = weatherDesc
        )

        if (!uiState.settings.notificationsEnabled) return@LaunchedEffect

        if (bgSpeedTrackerState.isRunning) {
            // Avoid duplicate/colliding live speed notification when BackgroundSpeedTrackerService is running
            com.example.service.NotificationHelper.cancelLiveTrackingNotification(context)
        } else {
            com.example.service.NotificationHelper.showOrUpdateLiveTrackingNotification(
                context = context,
                locationName = locName,
                speedKmh = displaySpeedKmh,
                tempC = effectiveTemperatureC,
                weatherDesc = weatherDesc,
                waveHeightMeters = effectiveWaveHeight ?: 0.4,
                windSpeedKmH = effectiveWindSpeed ?: 12.0
            )
        }
    }

    // Stable geographic anchor for regional clouds:
    // DOES NOT MOVE when selecting points on the map!
    var stableCloudLat by remember { mutableStateOf<Double?>(null) }
    var stableCloudLon by remember { mutableStateOf<Double?>(null) }
    var baseCityName by remember { mutableStateOf(uiState.selectedLocationName) }
    var baseCityLat by remember { mutableDoubleStateOf(uiState.selectedLatitude) }
    var baseCityLon by remember { mutableDoubleStateOf(uiState.selectedLongitude) }

    val isAtCloudEpicenter = uiState.selectedLocationName.startsWith("Скопление облаков") ||
            uiState.selectedLocationName.startsWith("Облачный фронт")

    val isTappedMapPoint = uiState.selectedLocationName.startsWith("ул.") ||
            uiState.selectedLocationName.startsWith("улица") ||
            uiState.selectedLocationName.startsWith("Point") ||
            uiState.selectedLocationName.startsWith("Точка") ||
            uiState.selectedLocationName.startsWith("Выбранная") ||
            isAtCloudEpicenter ||
            uiState.selectedLocationName.startsWith("Определение")

    if (!isTappedMapPoint && uiState.selectedLocationName.isNotBlank() && uiState.selectedLocationName != baseCityName) {
        baseCityName = uiState.selectedLocationName
        baseCityLat = uiState.selectedLatitude
        baseCityLon = uiState.selectedLongitude
        // Reset so new stationary clouds are anchored to the newly selected city
        stableCloudLat = null
        stableCloudLon = null
    }

    if (stableCloudLat == null || stableCloudLon == null) {
        val safeWindDir = (((effectiveWindDirection ?: 270.0) % 360.0) + 360.0) % 360.0
        val accBearing = (safeWindDir + 345.0) % 360.0
        val distKm = when {
            effectivePrecipitationMm > 0.1 || (effectiveWeatherCode ?: 0) in listOf(51, 53, 55, 61, 63, 65, 80, 81, 82, 95, 96, 99) -> 2.5
            effectiveCloudCover >= 80 -> 4.0
            effectiveCloudCover >= 50 -> 12.0
            effectiveCloudCover >= 25 -> 24.0
            else -> 42.0
        }
        val (initLat, initLon) = calculateDestinationPoint(baseCityLat, baseCityLon, distKm, accBearing)
        stableCloudLat = initLat
        stableCloudLon = initLon
    }

    val cloudRadarData = remember(
        effectiveCloudCover,
        effectiveWindDirection,
        effectiveWindSpeed,
        effectiveWeatherCode,
        effectivePrecipitationMm,
        effectiveTemperatureC,
        stableCloudLat,
        stableCloudLon,
        baseCityLat,
        baseCityLon,
        uiState.selectedLatitude,
        uiState.selectedLongitude,
        baseCityName,
        currentLang
    ) {
        computeCloudRadarData(
            cloudCoverPercent = effectiveCloudCover,
            cloudCoverLow = uiState.report?.weather?.cloudCoverLow ?: (effectiveCloudCover / 3),
            cloudCoverMid = uiState.report?.weather?.cloudCoverMid ?: (effectiveCloudCover / 2),
            cloudCoverHigh = uiState.report?.weather?.cloudCoverHigh ?: (effectiveCloudCover / 4),
            windDirectionDegrees = effectiveWindDirection ?: 0.0,
            windSpeedKmH = effectiveWindSpeed ?: 12.0,
            weatherCode = effectiveWeatherCode ?: 0,
            precipitationMm = effectivePrecipitationMm,
            temperatureC = effectiveTemperatureC,
            currentLat = uiState.selectedLatitude,
            currentLon = uiState.selectedLongitude,
            cityName = baseCityName,
            lang = currentLang,
            overrideCloudLat = stableCloudLat,
            overrideCloudLon = stableCloudLon,
            overrideBaseCityLat = baseCityLat,
            overrideBaseCityLon = baseCityLon
        )
    }

    val forecastLabel = selectedDay?.let {
        when (currentLang) {
            AppLanguage.RUSSIAN -> "${it.dayLabelRu} (${it.fullDateRu})"
            AppLanguage.ENGLISH -> "Day ${it.dayIndex + 1} (${it.fullDateRu})"
            AppLanguage.GEORGIAN -> "დღე ${it.dayIndex + 1} (${it.fullDateRu})"
        }
    }

    // Loading rotation animation for refresh icon
    val infiniteTransition = rememberInfiniteTransition(label = "refresh_spin")
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing)
        ),
        label = "spin_angle"
    )

    val coroutineScope = rememberCoroutineScope()
    val repository = remember { FishingRepository(context) }
    val savedSpots by repository.savedSpotsFlow.collectAsState(initial = emptyList())
    var isMySpotsDialogOpen by remember { mutableStateOf(false) }
    var isSaveSpotDialogOpen by remember { mutableStateOf(false) }

    val isNightRed = uiState.settings.nightModeRedEnabled

    Scaffold(

            containerColor = if (isNightRed) Color(0xFF0E0202) else MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(

                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.testTag("top_appbar_title_row")
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.geoshtorm_logo),
                                contentDescription = "Логотип GeoShtorm",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(
                                        1.dp,
                                        if (isNightRed) Color(0xFFFF5252).copy(alpha = 0.7f) else Color(0xFF00E5FF).copy(alpha = 0.5f),
                                        RoundedCornerShape(8.dp)
                                    )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "GeoShtorm",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = if (isNightRed) Color(0xFFFF5252) else BrandNavyPrimary
                                )
                                Text(
                                    text = "🌍 ${uiState.selectedLocationName.substringBefore(",")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isNightRed) Color(0xFFFF8A80) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    actions = {
                        // Settings Button (вместо глобуса)
                        IconButton(
                            onClick = { isSettingsDialogOpen = true },
                            modifier = Modifier.testTag("top_appbar_settings_btn")
                        ) {
                            Icon(
                                Icons.Default.Settings,
                                contentDescription = "Настройки",
                                tint = if (isNightRed) Color(0xFFFF5252) else BrandNavyPrimary
                            )
                        }

                        // Refresh Button
                        IconButton(
                            onClick = {
                                stableCloudLat = null
                                stableCloudLon = null
                                onRefresh()
                            },
                            enabled = !uiState.isLoading && !uiState.isRefreshing,
                            modifier = Modifier.testTag("refresh_button")
                        ) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = strings.refresh,
                                tint = if (isNightRed) Color(0xFFFF5252) else BrandNavyPrimary,
                                modifier = if (uiState.isLoading || uiState.isRefreshing) Modifier.rotate(spinAngle) else Modifier
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = if (isNightRed) Color(0xFF170404) else MaterialTheme.colorScheme.surface
                    )
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                when (selectedTab) {
                    MarineAppTab.MAP_WAVES -> {
                        // --- 1. FULLSCREEN MAP VIEW (Fills entire screen with live weather & wave animations) ---
                        MarineMapView(
                            latitude = uiState.selectedLatitude,
                            longitude = uiState.selectedLongitude,
                            locationName = uiState.selectedLocationName,
                            waveHeightMeters = effectiveWaveHeight,
                            waveDirectionDegrees = effectiveWaveDirection,
                            weatherCode = effectiveWeatherCode,
                            windSpeedKmH = effectiveWindSpeed,
                            windDirectionDegrees = effectiveWindDirection,
                            precipitationMm = effectivePrecipitationMm,
                            cloudCoverPercent = effectiveCloudCover,
                            userLocation = uiState.userGpsLocation,
                            isUsingGps = uiState.isUsingGps,
                            onLocationSelected = onSelectLocationOnMap,
                            onCenterOnGps = {
                                stableCloudLat = null
                                stableCloudLon = null
                                onCenterOnGps()
                            },
                            currentLanguage = currentLang,
                            forecastDayLabel = forecastLabel,
                            onResetToLive = { onSelectForecastDay(null) },
                            onMovementUpdate = { sp, dist, st ->
                                currentSpeedKmh = sp
                                currentTraveledDistanceMeters = dist
                                currentStepCount = st
                            },
                            onRegisterResetOdometer = { action ->
                                resetOdometerAction = action
                            },
                            onRouteDetailsChanged = { street, dist, walkTime ->
                                selectedPointStreet = street
                                selectedPointDistance = dist
                                selectedPointWalkingTime = walkTime
                            },
                            onRegisterClearRoute = { action ->
                                clearRouteAction = action
                            },
                            cloudRadarData = cloudRadarData,
                            cityCenterLat = baseCityLat,
                            cityCenterLon = baseCityLon,
                            cityName = baseCityName,
                            onCloudClusterClick = {
                                // All cloud/storm info is displayed directly on the map overlay card, no popup window
                            },
                            externalNavigationTarget = externalTargetSpot,
                            onExternalNavigationConsumed = {
                                externalTargetSpot = null
                            },
                            onOpenSettings = {
                                isSettingsDialogOpen = true
                            },
                            isWaveHeightOverlayEnabled = isWaveHeightOverlayEnabled,
                            onToggleWaveHeightOverlay = { isWaveHeightOverlayEnabled = !isWaveHeightOverlayEnabled },
                            isCloudOverlayEnabled = isCloudOverlayEnabled,
                            onToggleCloudOverlay = { isCloudOverlayEnabled = !isCloudOverlayEnabled },
                            movementTracker = movementTracker,
                            isNightModeRed = isNightRed,
                            temperatureC = effectiveTemperatureC,
                            sosEmergencyNumber = uiState.settings.sosEmergencyNumber,
                            onOpenHourlyWaves = { showHourlyWavesList = true },
                            modifier = Modifier.fillMaxSize()
                        )

                        // --- 2. TOP OVERLAY: COMPACT TRANSPARENT WEATHER BAR (CITY • WEATHER • WIND • WAVES) ---
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.TopCenter)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            LiveTopInteractiveWeatherWaveOverlay(
                                uiState = uiState,
                                currentLang = currentLang,
                                selectedForecastDayIndex = uiState.selectedForecastDayIndex,
                                onOpenForecast = { onToggle10DayForecast(true) },
                                onOpenHourlyWaves = { showHourlyWavesList = !showHourlyWavesList },
                                onRequestEnableLocation = onRequestEnableLocation
                            )

                            // --- 3. TRANSPARENT SPEED & KNOTS HUD WITH WAVE CIRCLE BUTTON & HOURLY LIST ---
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp, start = 4.dp),
                                contentAlignment = Alignment.TopStart
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color.Transparent,
                                        modifier = Modifier
                                            .clickable { showSpeedDetailsDialog = true }
                                            .testTag("marine_speed_hud_card")
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.Start,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            // 1. Скорость в км/ч - отображение с поддержкой фонового GPS-трекера
                                            Row(
                                                verticalAlignment = Alignment.Bottom
                                            ) {
                                                Text(
                                                    text = String.format(Locale.US, "%.1f", displaySpeedKmh),
                                                    fontSize = 32.sp,
                                                    fontWeight = FontWeight.Black,
                                                    letterSpacing = (-0.5).sp,
                                                    color = when {
                                                        isNightRed -> Color(0xFFFF5252)
                                                        displaySpeedKmh > 0.3 -> Color(0xFF00E5FF)
                                                        else -> Color.White
                                                    },
                                                    style = TextStyle(
                                                        shadow = Shadow(
                                                            color = Color(0xCC000000),
                                                            offset = Offset(2f, 2f),
                                                            blurRadius = 6f
                                                        )
                                                    )
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = "км/ч",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isNightRed) Color(0xFFFF8A80) else Color(0xFFFFD54F),
                                                    modifier = Modifier.padding(bottom = 4.dp),
                                                    style = TextStyle(
                                                        shadow = Shadow(
                                                            color = Color(0xCC000000),
                                                            offset = Offset(1f, 1f),
                                                            blurRadius = 4f
                                                        )
                                                    )
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                val isBgActive = bgSpeedTrackerState.isRunning || uiState.settings.backgroundSpeedTrackingEnabled
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = when {
                                                        isNightRed && isBgActive -> Color(0xFFFF5252).copy(alpha = 0.25f)
                                                        isBgActive -> Color(0xFF00E676).copy(alpha = 0.25f)
                                                        else -> Color(0x9908192C)
                                                    },
                                                    border = BorderStroke(
                                                        0.8.dp,
                                                        when {
                                                            isNightRed && isBgActive -> Color(0xFFFF5252)
                                                            isBgActive -> Color(0xFF00E676)
                                                            else -> Color(0xFF78909C)
                                                        }
                                                    ),
                                                    modifier = Modifier
                                                        .padding(bottom = 6.dp)
                                                        .clickable {
                                                            onUpdateBackgroundSpeedTracking(!uiState.settings.backgroundSpeedTrackingEnabled)
                                                        }
                                                        .testTag("hud_background_mode_chip")
                                                ) {
                                                    Text(
                                                        text = if (isBgActive) "● ФОН" else "○ ФОН",
                                                        fontSize = 8.5.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = when {
                                                            isNightRed && isBgActive -> Color(0xFFFF8A80)
                                                            isBgActive -> Color(0xFF00E676)
                                                            else -> Color(0xFFB0BEC5)
                                                        },
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }

                                            // 2. Узлы - только цифры и узлов
                                            val knots = displaySpeedKmh / 1.852
                                            Row(
                                                verticalAlignment = Alignment.Bottom,
                                                modifier = Modifier.padding(top = 1.dp)
                                            ) {
                                                Text(
                                                    text = String.format(Locale.US, "%.1f", knots),
                                                    fontSize = 20.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = if (isNightRed) Color(0xFFFF5252) else Color(0xFF69F0AE),
                                                    style = TextStyle(
                                                        shadow = Shadow(
                                                            color = Color(0xCC000000),
                                                            offset = Offset(2f, 2f),
                                                            blurRadius = 5f
                                                        )
                                                    )
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = "узлов",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (isNightRed) Color(0xFFFF8A80) else Color(0xFF80D8FF),
                                                    modifier = Modifier.padding(bottom = 2.dp),
                                                    style = TextStyle(
                                                        shadow = Shadow(
                                                            color = Color(0xCC000000),
                                                            offset = Offset(1f, 1f),
                                                            blurRadius = 4f
                                                        )
                                                    )
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    // --- 4. ВОЛНЫ НИЖЕ СКОРОСТИ (Включая фоновый мониторинг волн) ---
                                    val liveWaveVal = effectiveWaveHeight ?: bgSpeedTrackerState.waveHeightMeters
                                    val waveColor = when {
                                        (liveWaveVal ?: 0.0) >= 1.5 -> Color(0xFFFF1744) // Большие: красный
                                        (liveWaveVal ?: 0.0) >= 0.7 -> Color(0xFFFF9800) // Средние: оранжевый
                                        else -> Color(0xFF00E676)                        // Маленькие: зелёный
                                    }
                                    val waveLabelText = when {
                                        (liveWaveVal ?: 0.0) >= 2.0 -> "Шторм"
                                        (liveWaveVal ?: 0.0) >= 1.2 -> "Сильные"
                                        (liveWaveVal ?: 0.0) >= 0.7 -> "Умер."
                                        else -> "Спокойно"
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(start = 2.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = Color(0xDC08192C),
                                            border = BorderStroke(2.dp, waveColor),
                                            shadowElevation = 8.dp,
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clickable { showHourlyWavesList = !showHourlyWavesList }
                                                .testTag("marine_wave_circle_button")
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center,
                                                modifier = Modifier.fillMaxSize()
                                            ) {
                                                Text(
                                                    text = "🌊",
                                                    fontSize = 13.sp,
                                                    lineHeight = 14.sp
                                                )
                                                Text(
                                                    text = liveWaveVal?.let { String.format(Locale.US, "%.1fм", it) } ?: "—",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = waveColor,
                                                    lineHeight = 11.sp
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(6.dp))

                                        // Compact wave state & background sync pill next to the wave badge
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xD408192C),
                                            border = BorderStroke(1.dp, waveColor.copy(alpha = 0.65f)),
                                            modifier = Modifier
                                                .clickable { showHourlyWavesList = !showHourlyWavesList }
                                                .testTag("marine_wave_summary_pill")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = if (liveWaveVal != null) {
                                                        "Волны ${String.format(Locale.US, "%.1f", liveWaveVal)} м • $waveLabelText"
                                                    } else {
                                                        "Волны: загрузка..."
                                                    },
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    lineHeight = 12.sp
                                                )
                                                if (bgSpeedTrackerState.isRunning) {
                                                    Text(
                                                        text = "● В фоне со скоростью",
                                                        fontSize = 8.5.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = Color(0xFF00E676),
                                                        lineHeight = 10.sp
                                                    )
                                                }
                                            }
                                        }

                                        // Если выбран прогнозный день — аккуратная мини-кнопка сброса на «Сейчас»
                                        if (uiState.selectedForecastDayIndex != null) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = Color(0xEB0A2138),
                                                border = BorderStroke(1.dp, Color(0xFF00E5FF)),
                                                modifier = Modifier
                                                    .clickable { onSelectForecastDay(null) }
                                                    .testTag("reset_to_live_waves_chip")
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                                ) {
                                                    Text("📅 $forecastLabel ", fontSize = 10.sp, color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold)
                                                    Text("✕ Сейчас", fontSize = 9.5.sp, color = Color(0xFFFF5252), fontWeight = FontWeight.Black)
                                                }
                                            }
                                        }
                                    }

                                    // --- 5. ВЫПАДАЮЩИЙ СПИСОК ВОЛН (ПО ЧАСАМ И ПО ДНЯМ) ---
                                    AnimatedVisibility(
                                        visible = showHourlyWavesList,
                                        enter = fadeIn() + expandVertically(),
                                        exit = fadeOut() + shrinkVertically()
                                    ) {
                                        WavesForecastDropdown(
                                            selectedTab = selectedWavesTab,
                                            onSelectTab = { selectedWavesTab = it },
                                            hourlyPoints = effectiveHourlyList,
                                            dailyForecast = uiState.report?.dailyForecast ?: emptyList(),
                                            currentLanguage = currentLang,
                                            selectedDayIndex = uiState.selectedForecastDayIndex,
                                            onSelectDay = { dayIdx ->
                                                onSelectForecastDay(dayIdx)
                                                // Закрываем окно сразу после выбора, чтобы не закрывать карту
                                                showHourlyWavesList = false
                                            },
                                            onResetToLive = {
                                                onSelectForecastDay(null)
                                                showHourlyWavesList = false
                                            },
                                            onDismiss = { showHourlyWavesList = false }
                                        )
                                    }
                                }
                            }

                            // Error Banner if issue
                            uiState.errorMessage?.let { errorMsg ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.95f),
                                    shadowElevation = 3.dp
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.ErrorOutline,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = errorMsg,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = onDismissError,
                                            modifier = Modifier.size(22.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = strings.close,
                                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    MarineAppTab.WEATHER_WAVES -> {
                        if (uiState.report != null) {
                            TenDayForecastScreenContent(
                                report = uiState.report,
                                currentLanguage = currentLang,
                                windUnit = uiState.settings.windSpeedUnit,
                                waveThresholdMeters = uiState.settings.waveThresholdMeters,
                                initialDayIndex = uiState.selectedForecastDayIndex ?: 0,
                                onSelectDayForMap = { dayIdx ->
                                    onSelectForecastDay(dayIdx)
                                    selectedTab = MarineAppTab.MAP_WAVES
                                },
                                onDismiss = {
                                    selectedTab = MarineAppTab.MAP_WAVES
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = OceanTeal)
                            }
                        }
                    }
                }

                // --- 3. 10-DAY FORECAST MODAL BOTTOM SHEET ---
                if (uiState.is10DayForecastOpen && uiState.report != null && uiState.settings.forecast10DayEnabled) {
                    TenDayForecastBottomSheet(
                        report = uiState.report,
                        currentLanguage = currentLang,
                        windUnit = uiState.settings.windSpeedUnit,
                        waveThresholdMeters = uiState.settings.waveThresholdMeters,
                        initialDayIndex = uiState.selectedForecastDayIndex ?: 0,
                        onSelectDayForMap = {
                            onSelectForecastDay(it)
                            onToggle10DayForecast(false)
                        },
                        onDismiss = { onToggle10DayForecast(false) }
                    )
                }




                // --- 4. LANGUAGE SELECTION MODAL DIALOG ---
                if (uiState.isLanguageDialogOpen) {
                    LanguageSelectionDialog(
                        currentLanguage = currentLang,
                        onLanguageSelected = { langCode ->
                            onSelectLanguage(langCode)
                        },
                        onDismiss = { onToggleLanguageDialog(false) }
                    )
                }

                // --- 5. HOTSPOTS BOTTOM SHEET MODAL ---
                if (uiState.isHotspotsSheetOpen) {
                    HotspotsBottomSheet(
                        hotspots = hotspotsList,
                        selectedLat = uiState.selectedLatitude,
                        selectedLon = uiState.selectedLongitude,
                        currentLanguage = currentLang,
                        onSelectHotspot = onSelectHotspot,
                        onDismiss = onCloseHotspots
                    )
                }

                // --- 6. MY SAVED SPOTS DIALOG ---
                if (isMySpotsDialogOpen) {
                    MyFishingSpotsDialog(
                        spots = savedSpots,
                        userLat = uiState.selectedLatitude,
                        userLon = uiState.selectedLongitude,
                        onDismiss = { isMySpotsDialogOpen = false },
                        onSelectSpotOnMap = { spot ->
                            selectedTab = MarineAppTab.MAP_WAVES
                            externalTargetSpot = Pair(spot.latitude, spot.longitude)
                            isMySpotsDialogOpen = false
                        },
                        onNavigateToSpot = { spot ->
                            selectedTab = MarineAppTab.MAP_WAVES
                            externalTargetSpot = Pair(spot.latitude, spot.longitude)
                            isMySpotsDialogOpen = false
                        },
                        onDeleteSpot = { spot ->
                            coroutineScope.launch {
                                repository.deleteSpot(spot)
                            }
                        }
                    )
                }

                // --- 7. SAVE FISHING SPOT DIALOG (WITH LARGE MAP PICKER) ---
                if (isSaveSpotDialogOpen) {
                    SaveFishingSpotDialog(
                        latitude = uiState.selectedLatitude,
                        longitude = uiState.selectedLongitude,
                        depthMeters = uiState.report?.wave?.heightMeters?.times(15.0) ?: 14.5,
                        distanceToCoastMeters = 850.0,
                        weatherDesc = uiState.report?.weather?.weatherDescriptionRu ?: "Ясно",
                        temperatureC = uiState.report?.weather?.temperatureC ?: 22.0,
                        windSpeedKmh = uiState.report?.wind?.speedKmH ?: 12.0,
                        waveHeightMeters = uiState.report?.wave?.heightMeters ?: 0.5,
                        onDismiss = { isSaveSpotDialogOpen = false },
                        onSaveSpot = { spot ->
                            coroutineScope.launch {
                                repository.saveSpot(spot)
                            }
                            isSaveSpotDialogOpen = false
                        }
                    )
                }

                // --- 10.1 SPEED, WAVES & KNOTS DETAILS MODAL ---
                if (showSpeedDetailsDialog) {
                    val dialogWaveCompass = effectiveWaveDirection?.let { AppLocale.degreesToCompass(it, currentLang) }
                        ?: uiState.report?.wave?.directionCompass
                        ?: bgSpeedTrackerState.waveDirectionCompass
                    SpeedDetailsDialog(
                        speedKmh = displaySpeedKmh,
                        waveHeightMeters = effectiveWaveHeight ?: bgSpeedTrackerState.waveHeightMeters,
                        waveDirectionCompass = dialogWaveCompass,
                        windSpeedKmH = effectiveWindSpeed ?: bgSpeedTrackerState.windSpeedKmH,
                        temperatureC = effectiveTemperatureC,
                        isBackgroundTrackingEnabled = uiState.settings.backgroundSpeedTrackingEnabled,
                        onToggleBackgroundTracking = onUpdateBackgroundSpeedTracking,
                        traveledMeters = displayDistanceMeters.toFloat(),
                        stepCount = displaySteps,
                        speedAlarmEnabled = uiState.settings.speedAlarmEnabled,
                        onToggleSpeedAlarm = onUpdateSpeedAlarmEnabled,
                        speedAlarmThresholdKmh = uiState.settings.speedAlarmThresholdKmh,
                        onUpdateSpeedAlarmThreshold = onUpdateSpeedAlarmThreshold,
                        onResetOdometer = combinedResetOdometer,
                        onOpenSettings = {
                            showSpeedDetailsDialog = false
                            isSettingsDialogOpen = true
                        },
                        onDismiss = { showSpeedDetailsDialog = false }
                    )
                }

                // --- 11. MARINE SETTINGS & ALERTS DIALOG ---
                if (isSettingsDialogOpen) {
                    MarineSettingsDialog(
                        uiState = uiState,
                        onUpdateLanguage = onSelectLanguage,
                        onUpdateWaveAlertEnabled = onUpdateWaveAlertEnabled,
                        onUpdateWaveThreshold = onUpdateWaveThreshold,
                        onUpdateRainAlertEnabled = onUpdateRainAlertEnabled,
                        onUpdateFishingAlertEnabled = onUpdateFishingAlertEnabled,
                        onUpdateWindUnit = onUpdateWindUnit,
                        onUpdateDepthUnit = onUpdateDepthUnit,
                        onUpdatePressureUnit = onUpdatePressureUnit,
                        onUpdateTemperatureUnit = onUpdateTemperatureUnit,
                        onUpdateSolunarEnabled = onUpdateSolunarEnabled,
                        onUpdateAnchorAlarmEnabled = onUpdateAnchorAlarmEnabled,
                        onUpdateAnchorAlarmRadius = onUpdateAnchorAlarmRadius,
                        onUpdatePressureDropAlertEnabled = onUpdatePressureDropAlertEnabled,
                        onUpdateSoundAlerts = onUpdateSoundAlerts,
                        onUpdateVibrationAlerts = onUpdateVibrationAlerts,
                        onToggleGpsMode = onToggleGpsMode,
                        onRequestEnableLocation = onRequestEnableLocation,
                        onUpdateLocationPromptNotificationEnabled = onUpdateLocationPromptNotificationEnabled,
                        onUpdateBackgroundSpeedTracking = onUpdateBackgroundSpeedTracking,
                        onUpdateSpeedAlarmEnabled = onUpdateSpeedAlarmEnabled,
                        onUpdateSpeedAlarmThreshold = onUpdateSpeedAlarmThreshold,
                        onUpdateNightModeRed = onUpdateNightModeRed,
                        onUpdateOfflineSurvivalCache = onUpdateOfflineSurvivalCache,
                        onUpdateSosEmergencyNumber = onUpdateSosEmergencyNumber,
                        onOpenEmergencySos = {
                            isEmergencySmsDialogOpen = true
                        },
                        onResetOdometer = combinedResetOdometer,
                        onDismiss = { isSettingsDialogOpen = false }
                    )
                }

                // --- 14. FISHING & WEATHER INTELLIGENCE HUB DIALOG ---
                if (isFishingWeatherHubOpen) {
                    FishingWeatherHubDialog(
                        uiState = uiState,
                        onDismiss = { isFishingWeatherHubOpen = false }
                    )
                }

                // --- 16. EMERGENCY SOS SMS DIALOG ---
                if (isEmergencySmsDialogOpen) {
                    EmergencySmsDialog(
                        initialLat = uiState.userGpsLocation?.latitude ?: uiState.selectedLatitude,
                        initialLon = uiState.userGpsLocation?.longitude ?: uiState.selectedLongitude,
                        initialUserLocation = uiState.userGpsLocation,
                        locationName = uiState.report?.locationName ?: uiState.selectedLocationName,
                        defaultEmergencyNumber = uiState.settings.sosEmergencyNumber,
                        onDismiss = { isEmergencySmsDialogOpen = false }
                    )
                }
            }
        }
}

/**
 * Compact Transparent Weather Bar over the map displaying only:
 * - City / Location
 * - Waves (Height & Compass Direction)
 * - Weather (Emoji, Temp & Desc)
 * - Wind (Speed & Compass Direction)
 */
@Composable
private fun LiveTopInteractiveWeatherWaveOverlay(
    uiState: MarineUiState,
    currentLang: AppLanguage,
    selectedForecastDayIndex: Int? = null,
    onOpenForecast: () -> Unit,
    onOpenHourlyWaves: (() -> Unit)? = null,
    onRequestEnableLocation: () -> Unit = {}
) {
    val report = uiState.report

    val selectedDay = selectedForecastDayIndex?.let { idx ->
        report?.dailyForecast?.getOrNull(idx)
    }

    val displayWaveHeight = selectedDay?.waveHeightMaxMeters ?: report?.wave?.heightMeters ?: 0.5
    val displayWaveDir = selectedDay?.waveDirectionDegrees ?: report?.wave?.directionDegrees ?: 270.0
    val displayWaveCompass = selectedDay?.let { String.format(Locale.US, "%.0f°", displayWaveDir) } ?: report?.wave?.directionCompass ?: ""

    val displayWeatherCode = selectedDay?.weatherCode ?: report?.weather?.weatherCode ?: 0
    val displayTemp = selectedDay?.tempMaxC ?: report?.weather?.temperatureC ?: 22.0
    val displayWeatherDesc = selectedDay?.weatherDescriptionRu ?: report?.weather?.weatherDescriptionRu ?: "Ясно"

    val displayWindSpeed = selectedDay?.windSpeedMaxKmH ?: report?.wind?.speedKmH ?: 15.0
    val displayWindDir = selectedDay?.windDirectionDegrees ?: report?.wind?.directionDegrees ?: 270.0
    val displayWindCompass = selectedDay?.let { String.format(Locale.US, "%.0f°", displayWindDir) } ?: report?.wind?.directionCompass ?: ""

    val isExceeded = displayWaveHeight >= uiState.settings.waveThresholdMeters

    val isNightRed = uiState.settings.nightModeRedEnabled
    val formattedTemp = if (uiState.settings.temperatureUnit == "F") {
        val tempF = displayTemp * 9.0 / 5.0 + 32.0
        String.format(Locale.US, "%+.0f°F", tempF)
    } else {
        String.format(Locale.US, "%+.0f°", displayTemp)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable {
                onOpenForecast()
            }
            .testTag("top_live_marine_overlay"),
        shape = RoundedCornerShape(20.dp),
        color = if (isNightRed) Color(0xB8200505) else Color(0x88071424),
        border = BorderStroke(1.2.dp, if (isNightRed) Color(0xCCFF5252) else Color(0x8800E5FF)),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. ГОРОД / ТОЧКА (City / Location)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1.0f)
            ) {
                Icon(
                    if (uiState.isUsingGps) Icons.Default.GpsFixed else Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = if (isNightRed) Color(0xFFFF5252) else if (uiState.isUsingGps) OceanTeal else Color(0xFF00E5FF),
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = uiState.selectedLocationName.substringBefore(","),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Black,
                    color = if (isNightRed) Color(0xFFFF8A80) else Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 2. ПОГОДА (Weather)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(0.9f)
            ) {
                val weatherEmoji = when {
                    displayWeatherCode >= 95 -> "⚡"
                    displayWeatherCode in 51..67 || displayWeatherCode in 80..82 -> "🌧️"
                    displayWeatherCode in 2..3 -> "☁️"
                    else -> "☀️"
                }
                Text(text = weatherEmoji, fontSize = 18.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = formattedTemp,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isNightRed) Color(0xFFFF5252) else Color.White
                    )
                    Text(
                        text = displayWeatherDesc,
                        fontSize = 10.5.sp,
                        color = Color(0xFFCFD8DC),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 3. ВЕТЕР (Wind)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(0.9f)
            ) {
                Text(text = "💨", fontSize = 16.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = formatWindValueByUnit(displayWindSpeed, uiState.settings.windSpeedUnit),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = AtmosphereSunYellow
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Navigation,
                            contentDescription = null,
                            tint = Color(0xFFFFE082),
                            modifier = Modifier
                                .size(10.dp)
                                .rotate(displayWindDir.toFloat())
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = displayWindCompass,
                            fontSize = 10.5.sp,
                            color = Color(0xFFFFE082),
                            maxLines = 1
                        )
                    }
                }
            }

            // 4. ВОЛНЫ (Waves)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(0.95f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable {
                        if (onOpenHourlyWaves != null) onOpenHourlyWaves() else onOpenForecast()
                    }
                    .padding(vertical = 2.dp, horizontal = 2.dp)
            ) {
                Text(text = "🌊", fontSize = 16.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = String.format(Locale.US, "%.1f м", displayWaveHeight),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isExceeded) Color(0xFFFF5252) else Color(0xFF00E5FF)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Navigation,
                            contentDescription = null,
                            tint = Color(0xFF80D8FF),
                            modifier = Modifier
                                .size(10.dp)
                                .rotate(displayWaveDir.toFloat())
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = displayWaveCompass,
                            fontSize = 10.5.sp,
                            color = Color(0xFF90CAF9),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact Speed & Odometer HUD badge in TopAppBar next to App Name and Refresh button.
 */
@Composable
private fun TopAppBarSpeedChip(
    speedKmh: Double,
    traveledMeters: Double,
    stepCount: Int,
    onClick: () -> Unit
) {
    val isMoving = speedKmh > 0.3
    val icon = when {
        speedKmh > 7.0 -> "🚤"
        isMoving -> "⚡"
        else -> "⚓"
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF08192C),
        border = BorderStroke(1.dp, if (isMoving) Color(0xFF00E5FF) else Color(0xFF1E3A5A)),
        modifier = Modifier
            .testTag("top_appbar_speed_chip")
            .padding(vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(text = icon, fontSize = 14.sp)
            Spacer(modifier = Modifier.width(5.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = String.format(Locale.US, "%.1f км/ч", speedKmh),
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Black,
                    color = if (isMoving) Color(0xFF00E5FF) else Color.White
                )
                Text(
                    text = if (traveledMeters >= 1000) String.format(Locale.US, "%.2f км", traveledMeters / 1000.0) else String.format(Locale.US, "%.0f м", traveledMeters),
                    fontSize = 9.5.sp,
                    color = Color(0xFF80D8FF).copy(alpha = 0.9f),
                    lineHeight = 10.sp
                )
            }
        }
    }
}

/**
 * Detailed Speed & Navigation Cockpit Dialog.
 * Direct access to live background speed tracking, knots, odometer, and speed limit alarms.
 */
@Composable
private fun SpeedDetailsDialog(
    speedKmh: Double,
    waveHeightMeters: Double?,
    waveDirectionCompass: String,
    windSpeedKmH: Double?,
    temperatureC: Double,
    isBackgroundTrackingEnabled: Boolean,
    onToggleBackgroundTracking: (Boolean) -> Unit,
    traveledMeters: Float,
    stepCount: Int,
    speedAlarmEnabled: Boolean,
    onToggleSpeedAlarm: (Boolean) -> Unit,
    speedAlarmThresholdKmh: Float,
    onUpdateSpeedAlarmThreshold: (Float) -> Unit,
    onResetOdometer: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val knots = speedKmh / 1.852
    val mph = speedKmh * 0.621371
    val scrollState = rememberScrollState()

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF071424)),
            border = BorderStroke(1.5.dp, Color(0xFF00E5FF).copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .heightIn(max = 680.dp)
                .padding(8.dp)
                .testTag("speed_details_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(18.dp)
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = if (speedKmh > 7.0) "🚤" else "⚡", fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Скорость, волны и фон",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                            Text(
                                text = "GPS спидометр, узлы и мониторинг волн",
                                fontSize = 11.sp,
                                color = Color(0xFF80D8FF)
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.White.copy(alpha = 0.7f))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Big Circular Speed Gauge
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF091C31),
                    border = BorderStroke(3.dp, Color(0xFF00E5FF)),
                    modifier = Modifier.size(146.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = String.format(Locale.US, "%.1f", speedKmh),
                            fontSize = 44.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-1.5).sp,
                            color = Color(0xFF00E5FF)
                        )
                        Text(
                            text = "км/ч",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFD54F)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = String.format(Locale.US, "%.1f узл", knots),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF80D8FF)
                            )
                            Text(
                                text = "•",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                            Text(
                                text = String.format(Locale.US, "%.1f mph", mph),
                                fontSize = 12.sp,
                                color = Color(0xFFB0BEC5)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Waves below Speed Card
                val waveAccent = when {
                    (waveHeightMeters ?: 0.0) >= 1.5 -> Color(0xFFFF5252)
                    (waveHeightMeters ?: 0.0) >= 0.7 -> Color(0xFFFFB300)
                    else -> Color(0xFF00E676)
                }
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0A1F36)),
                    border = BorderStroke(1.dp, waveAccent.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🌊", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = if (waveHeightMeters != null) {
                                        "Волны: ${String.format(Locale.US, "%.1f", waveHeightMeters)} м" +
                                            if (waveDirectionCompass.isNotBlank()) " ($waveDirectionCompass)" else ""
                                    } else {
                                        "Волны: получение данных..."
                                    },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = waveAccent
                                )
                                val windStr = windSpeedKmH?.let { "💨 ${it.toInt()} км/ч • " } ?: ""
                                val tempStr = String.format(Locale.US, "🌡️ %+.0f°C", temperatureC)
                                Text(
                                    text = "$windStr$tempStr",
                                    fontSize = 11.sp,
                                    color = Color(0xFFB0BEC5)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Card: Background Speed & Waves Mode Switch
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0D2542)),
                    border = BorderStroke(1.dp, if (isBackgroundTrackingEnabled) Color(0xFF00E676) else Color(0xFF1E3A5F)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("⚡🌊", fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Фоновый режим (скорость и волны)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color.White
                                    )
                                }
                                Text(
                                    text = if (isBackgroundTrackingEnabled) {
                                        "🟢 Скорость и высота волн в шторке и на экране блокировки"
                                    } else {
                                        "⚪ Выключен. Включите для отслеживания при выключенном экране"
                                    },
                                    fontSize = 10.5.sp,
                                    color = if (isBackgroundTrackingEnabled) Color(0xFF00E676) else Color(0xFF90A4AE),
                                    lineHeight = 13.sp
                                )
                            }
                            Switch(
                                checked = isBackgroundTrackingEnabled,
                                onCheckedChange = onToggleBackgroundTracking,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Color(0xFF00E5FF)
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Odometer & Step metrics row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0A1F36)),
                        border = BorderStroke(1.dp, Color(0xFF1E3A5F)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(text = "📏 Пройденный путь", fontSize = 10.sp, color = Color(0xFF80D8FF))
                            Text(
                                text = if (traveledMeters >= 1000f) String.format(Locale.US, "%.2f км", traveledMeters / 1000f) else String.format(Locale.US, "%.0f м", traveledMeters),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0A1F36)),
                        border = BorderStroke(1.dp, Color(0xFF1E3A5F)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(text = "🚶‍♂️ Шаги пешком", fontSize = 10.sp, color = Color(0xFF80D8FF))
                            Text(
                                text = "$stepCount шагов",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Reset Odometer button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF091728),
                        border = BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.4f)),
                        modifier = Modifier.clickable { onResetOdometer() }
                    ) {
                        Text(
                            text = "🔄 Сбросить путь",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF80D8FF),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Card: Speed limit alert
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0A1E34)),
                    border = BorderStroke(1.dp, Color(0xFF1B3B60)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                                Text(
                                    text = "Сигнализация лимита хода",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Звуковой сигнал при превышении скорости в порту/бухте",
                                    fontSize = 10.sp,
                                    color = Color(0xFF90A4AE)
                                )
                            }
                            Switch(
                                checked = speedAlarmEnabled,
                                onCheckedChange = onToggleSpeedAlarm,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Color(0xFFFFD54F)
                                )
                            )
                        }

                        if (speedAlarmEnabled) {
                            Spacer(modifier = Modifier.height(6.dp))
                            val knotsAlarm = speedAlarmThresholdKmh / 1.852f
                            Text(
                                text = "Лимит: ${speedAlarmThresholdKmh.toInt()} км/ч (%.1f узлов)".format(Locale.US, knotsAlarm),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFD54F)
                            )
                            Slider(
                                value = speedAlarmThresholdKmh,
                                onValueChange = { onUpdateSpeedAlarmThreshold(it.toInt().toFloat()) },
                                valueRange = 5f..80f,
                                colors = SliderDefaults.colors(thumbColor = Color(0xFFFFD54F), activeTrackColor = Color(0xFFFFD54F))
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf(10, 15, 25, 40).forEach { limit ->
                                    FilterChip(
                                        selected = speedAlarmThresholdKmh.toInt() == limit,
                                        onClick = { onUpdateSpeedAlarmThreshold(limit.toFloat()) },
                                        label = { Text("$limit км/ч", fontSize = 10.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color(0xFFFFD54F),
                                            selectedLabelColor = Color(0xFF071424),
                                            containerColor = Color(0xFF071424),
                                            labelColor = Color.White
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bottom action buttons: Open Settings & Done
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF0F2B48),
                        border = BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.5f)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onOpenSettings() }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 11.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "⚙️ Все настройки",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF80D8FF)
                            )
                        }
                    }

                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = OceanTeal),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = "Готово", fontSize = 12.5.sp, color = Color(0xFF07111E), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * Dual-tab dropdown panel displaying waves forecast:
 * 1. Hourly (по часам): 24h wave height, direction arrow and compass degrees.
 * 2. Daily (по дням): 10-day sea wave forecast. Selecting a day displays that day's waves on the interactive map!
 */
@Composable
private fun WavesForecastDropdown(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    hourlyPoints: List<HourlyForecastPoint>,
    dailyForecast: List<DailyForecastDay>,
    currentLanguage: AppLanguage,
    selectedDayIndex: Int?,
    onSelectDay: (Int) -> Unit,
    onResetToLive: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentHour = remember {
        Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    }

    val initialIndex = remember(hourlyPoints) {
        val idx = hourlyPoints.indexOfFirst { it.hourOfDay == currentHour }
        if (idx >= 0) idx.coerceAtLeast(0) else 0
    }
    val hourlyListState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val dailyListState = rememberLazyListState(
        initialFirstVisibleItemIndex = (selectedDayIndex ?: 0).coerceIn(0, (dailyForecast.size - 1).coerceAtLeast(0))
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xF4061525),
        border = BorderStroke(1.2.dp, Color(0xFF00E5FF).copy(alpha = 0.75f)),
        shadowElevation = 14.dp,
        modifier = modifier
            .padding(top = 4.dp)
            .width(264.dp)
            .heightIn(max = 330.dp)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { /* consume background click */ }
            .testTag("waves_forecast_dropdown_panel")
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Header with Dual Tabs: [⏱️ По часам] and [📅 По дням] + Close Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF092036))
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Tab 0: Hourly (По часам)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (selectedTab == 0) Color(0xFF00E5FF) else Color(0x3300E5FF),
                        modifier = Modifier
                            .clickable { onSelectTab(0) }
                            .testTag("tab_waves_hourly")
                    ) {
                        Text(
                            text = when (currentLanguage) {
                                AppLanguage.ENGLISH -> "⏱️ Hourly"
                                AppLanguage.GEORGIAN -> "⏱️ საათ."
                                else -> "⏱️ По часам"
                            },
                            fontSize = 11.sp,
                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                            color = if (selectedTab == 0) Color(0xFF001B2E) else Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }

                    // Tab 1: Daily (По дням)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (selectedTab == 1) Color(0xFF00E5FF) else Color(0x3300E5FF),
                        modifier = Modifier
                            .clickable { onSelectTab(1) }
                            .testTag("tab_waves_daily")
                    ) {
                        Text(
                            text = when (currentLanguage) {
                                AppLanguage.ENGLISH -> "📅 Daily"
                                AppLanguage.GEORGIAN -> "📅 დღეებით"
                                else -> "📅 По дням"
                            },
                            fontSize = 11.sp,
                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                            color = if (selectedTab == 1) Color(0xFF001B2E) else Color.White,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Закрыть",
                        tint = Color(0xFFB0BEC5),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            HorizontalDivider(color = Color(0xFF00E5FF).copy(alpha = 0.3f), thickness = 0.8.dp)

            if (selectedTab == 0) {
                // --- HOURLY TAB ---
                if (selectedDayIndex != null && selectedDayIndex in dailyForecast.indices) {
                    val day = dailyForecast[selectedDayIndex]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0x3300E5FF))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Волны на: ${day.dayLabelRu}",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00E5FF)
                        )
                        Text(
                            text = "✕ Сейчас",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFF80AB),
                            modifier = Modifier
                                .clickable { onResetToLive() }
                                .padding(2.dp)
                        )
                    }
                }

                if (hourlyPoints.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Нет данных волн",
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )
                    }
                } else {
                    LazyColumn(
                        state = hourlyListState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                        contentPadding = PaddingValues(vertical = 3.dp)
                    ) {
                        itemsIndexed(hourlyPoints) { index, point ->
                            val isCurrent = (selectedDayIndex == null || selectedDayIndex == 0) && point.hourOfDay == currentHour
                            val waveColor = when {
                                point.waveHeightMeters >= 1.5 -> Color(0xFFFF1744) // Большие
                                point.waveHeightMeters >= 0.7 -> Color(0xFFFF9800) // Средние
                                else -> Color(0xFF00E676)                         // Маленькие
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (isCurrent) Color(0x3300E5FF) else Color.Transparent
                                    )
                                    .padding(horizontal = 8.dp, vertical = 3.5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Hour
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .background(waveColor, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = point.timeLabel,
                                        fontSize = 11.sp,
                                        fontWeight = if (isCurrent) FontWeight.Black else FontWeight.Normal,
                                        color = if (isCurrent) Color(0xFF00E5FF) else Color.White
                                    )
                                }

                                // Wave Height
                                Text(
                                    text = String.format(Locale.US, "%.1f м", point.waveHeightMeters),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = waveColor
                                )

                                // Direction arrow + compass
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Navigation,
                                        contentDescription = null,
                                        tint = Color(0xFF80D8FF),
                                        modifier = Modifier
                                            .size(9.dp)
                                            .rotate(point.waveDirectionDegrees.toFloat())
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = AppLocale.degreesToCompass(point.waveDirectionDegrees, currentLanguage),
                                        fontSize = 9.sp,
                                        color = Color(0xFF90CAF9)
                                    )
                                }
                            }

                            if (index < hourlyPoints.lastIndex) {
                                HorizontalDivider(
                                    color = Color.White.copy(alpha = 0.05f),
                                    thickness = 0.5.dp
                                )
                            }
                        }
                    }
                }
            } else {
                // --- DAILY TAB (ПО ДНЯМ НА КАРТЕ) ---
                Text(
                    text = when (currentLanguage) {
                        AppLanguage.ENGLISH -> "Tap a day to view waves on map 🗺️"
                        AppLanguage.GEORGIAN -> "აირჩიეთ დღე ტალღების რუკაზე სანახავად 🗺️"
                        else -> "Выберите день для показа волн на карте 🗺️"
                    },
                    fontSize = 10.sp,
                    color = Color(0xFFB0BEC5),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )

                if (dailyForecast.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Нет данных на 10 дней",
                            fontSize = 11.sp,
                            color = Color.LightGray
                        )
                    }
                } else {
                    LazyColumn(
                        state = dailyListState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(dailyForecast) { day ->
                            val isSelected = selectedDayIndex == day.dayIndex
                            val waveH = day.waveHeightMaxMeters ?: 0.5
                            val waveColor = when {
                                waveH >= 1.5 -> Color(0xFFFF1744)
                                waveH >= 0.7 -> Color(0xFFFF9800)
                                else -> Color(0xFF00E676)
                            }
                            val waveDir = day.waveDirectionDegrees ?: 0.0

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) Color(0x3300E5FF) else Color.Transparent,
                                border = if (isSelected) BorderStroke(1.2.dp, Color(0xFF00E5FF)) else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                    .clickable { onSelectDay(day.dayIndex) }
                                    .testTag("daily_wave_row_${day.dayIndex}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Day name & date
                                    Column(modifier = Modifier.weight(1.2f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (isSelected) {
                                                Text("🗺️ ", fontSize = 9.sp)
                                            }
                                            Text(
                                                text = when (day.dayIndex) {
                                                    0 -> if (currentLanguage == AppLanguage.ENGLISH) "Today" else "Сегодня"
                                                    1 -> if (currentLanguage == AppLanguage.ENGLISH) "Tomorrow" else "Завтра"
                                                    else -> "${day.dayOfWeekRu.take(2)}, ${day.dayLabelRu}"
                                                },
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold,
                                                color = if (isSelected) Color(0xFF00E5FF) else Color.White
                                            )
                                        }
                                        Text(
                                            text = "${day.tempMaxC.toInt()}°C • ${day.windSpeedMaxKmH.toInt()} км/ч",
                                            fontSize = 9.5.sp,
                                            color = Color(0xFF90A4AE)
                                        )
                                    }

                                    // Wave height and direction
                                    Column(
                                        horizontalAlignment = Alignment.End,
                                        modifier = Modifier.weight(1.1f)
                                    ) {
                                        Text(
                                            text = String.format(Locale.US, "%.1f м", waveH),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = waveColor
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Navigation,
                                                contentDescription = null,
                                                tint = Color(0xFF80D8FF),
                                                modifier = Modifier
                                                    .size(9.dp)
                                                    .rotate(waveDir.toFloat())
                                            )
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Text(
                                                text = day.waveDirectionCompass ?: AppLocale.degreesToCompass(waveDir, currentLanguage),
                                                fontSize = 9.sp,
                                                color = Color(0xFF90CAF9)
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(
                                color = Color.White.copy(alpha = 0.05f),
                                thickness = 0.5.dp
                            )
                        }
                    }

                    // Reset to Live Conditions Button if a day is active
                    if (selectedDayIndex != null) {
                        Surface(
                            shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp),
                            color = Color(0x33FF5252),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onResetToLive() }
                                .padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("✕ ", fontSize = 11.sp, color = Color(0xFFFF5252), fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Сбросить на текущие волны («Сейчас»)",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFCDD2)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
