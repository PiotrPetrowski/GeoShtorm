package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.MarineMainScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.GeoShtormTheme
import com.example.ui.viewmodel.MapLayerType
import com.example.ui.viewmodel.MarineViewModel
import com.example.util.LocationHelper

class MainActivity : ComponentActivity() {

    private val viewModel: MarineViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            GeoShtormTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    GeoShtormAppNav(viewModel = viewModel)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.checkAndSyncGeolocation()
    }
}

@Composable
fun GeoShtormAppNav(viewModel: MarineViewModel) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Observe app lifecycle to re-check geolocation status on resume
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.checkAndSyncGeolocation()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Permission launcher for Location
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        val isGranted = fineGranted || coarseGranted
        viewModel.setLocationPermissionGranted(isGranted)
        if (isGranted && uiState.settings.backgroundSpeedTrackingEnabled) {
            com.example.service.BackgroundSpeedTrackerService.start(context)
        }
    }

    val requestEnableLocationAction: () -> Unit = {
        if (!LocationHelper.hasLocationPermission(context)) {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            try {
                val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                context.startActivity(intent)
            } catch (e: Exception) {
                val appIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(appIntent)
            }
        }
    }

    // Permission launcher for Notifications (Android 13+)
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.setNotificationPermissionGranted(isGranted)
    }

    // Request permissions on launch (BackgroundSpeedTrackerService auto-starts via MarineViewModel once settings load)
    LaunchedEffect(Unit) {
        locationPermissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.setNotificationPermissionGranted(true)
        }
    }

    NavHost(
        navController = navController,
        startDestination = "main_screen"
    ) {
        composable("main_screen") {
            MarineMainScreen(
                uiState = uiState,
                onRefresh = { viewModel.refreshData() },
                onOpenSettings = { navController.navigate("settings_screen") },
                onOpenHotspots = { viewModel.toggleHotspotsSheet(true) },
                onCloseHotspots = { viewModel.toggleHotspotsSheet(false) },
                onSelectLocationOnMap = { lat, lon ->
                    viewModel.selectLocationOnMap(lat, lon)
                },
                onCenterOnGps = { viewModel.fetchGpsLocationAndData() },
                onSelectHotspot = { hotspot ->
                    viewModel.selectHotspot(hotspot)
                },
                onDismissError = { viewModel.dismissError() },
                onToggle10DayForecast = { viewModel.toggle10DayForecast(it) },
                onToggleLanguageDialog = { viewModel.toggleLanguageDialog(it) },
                onSelectLanguage = { viewModel.setAppLanguage(it) },
                onSelectForecastDay = { viewModel.selectForecastDay(it) },
                hotspotsList = viewModel.popularHotspots,
                onUpdateWaveAlertEnabled = { viewModel.setWaveAlertEnabled(it) },
                onUpdateWaveThreshold = { viewModel.setWaveThreshold(it) },
                onUpdateRainAlertEnabled = { viewModel.setRainAlertEnabled(it) },
                onUpdateFishingAlertEnabled = { viewModel.setFishingAlertEnabled(it) },
                onTrigger10DayFishingAlert = { viewModel.send10DayFishingAlertTest() },
                onTriggerDayFishingReminder = { dayIndex -> viewModel.sendDayFishingReminder(dayIndex) },
                onUpdateWindUnit = { viewModel.setWindUnit(it) },
                onUpdateDepthUnit = { viewModel.setDepthUnit(it) },
                onUpdatePressureUnit = { viewModel.setPressureUnit(it) },
                onUpdateTemperatureUnit = { viewModel.setTemperatureUnit(it) },
                onUpdateSolunarEnabled = { viewModel.setSolunarEnabled(it) },
                onUpdateAnchorAlarmEnabled = { viewModel.setAnchorAlarmEnabled(it) },
                onUpdateAnchorAlarmRadius = { viewModel.setAnchorAlarmRadius(it) },
                onUpdatePressureDropAlertEnabled = { viewModel.setPressureDropAlertEnabled(it) },
                onUpdateFishingType = { viewModel.setFishingType(it) },
                onUpdateSoundAlerts = { viewModel.setSoundAlerts(it) },
                onUpdateVibrationAlerts = { viewModel.setVibrationAlerts(it) },
                onRequestEnableLocation = requestEnableLocationAction,
                onDismissLocationPrompt = { viewModel.dismissLocationPrompt() },
                onToggleGpsMode = { viewModel.toggleGpsMode(it) },
                onUpdateLocationPromptNotificationEnabled = { viewModel.updateLocationPromptNotificationEnabled(it) },
                onUpdateBackgroundSpeedTracking = { viewModel.setBackgroundSpeedTracking(it) },
                onUpdateSpeedAlarmEnabled = { viewModel.setSpeedAlarmEnabled(it) },
                onUpdateSpeedAlarmThreshold = { viewModel.setSpeedAlarmThreshold(it) },
                onUpdateNightModeRed = { viewModel.setNightModeRed(it) },
                onUpdateOfflineSurvivalCache = { viewModel.setOfflineSurvivalCache(it) },
                onUpdateSosEmergencyNumber = { viewModel.setSosEmergencyNumber(it) },
                onResetOdometer = { com.example.service.BackgroundSpeedTrackerService.resetOdometer(context) }
            )
        }

        composable("settings_screen") {
            SettingsScreen(
                settings = uiState.settings,
                onBack = { navController.popBackStack() },
                onUpdateLanguage = { viewModel.setAppLanguage(it) },
                onUpdateNotificationsEnabled = { viewModel.setNotificationsEnabled(it) },
                onUpdateForecast10DayEnabled = { viewModel.setForecast10DayEnabled(it) },
                onUpdateWave10DayAlertEnabled = { viewModel.setWave10DayAlertEnabled(it) },
                onUpdateWaveAlertEnabled = { viewModel.setWaveAlertEnabled(it) },
                onUpdateWaveThreshold = { viewModel.setWaveThreshold(it) },
                onUpdateRainAlertEnabled = { viewModel.setRainAlertEnabled(it) },
                onUpdateFishingAlertEnabled = { viewModel.setFishingAlertEnabled(it) },
                onUpdateLocationPromptNotificationEnabled = { viewModel.updateLocationPromptNotificationEnabled(it) },
                onToggleGpsMode = { viewModel.toggleGpsMode(it) },
                onRequestEnableLocation = requestEnableLocationAction,
                onUpdateWindUnit = { viewModel.setWindUnit(it) },
                onUpdateSoundAlerts = { viewModel.setSoundAlerts(it) },
                onUpdateCustomApiKey = { viewModel.setCustomApiKey(it) },
                onTestCriticalWaveAlert = { viewModel.sendTestCriticalWaveAlert() },
                onUpdateBackgroundSpeedTracking = { viewModel.setBackgroundSpeedTracking(it) },
                onUpdateSpeedAlarmEnabled = { viewModel.setSpeedAlarmEnabled(it) },
                onUpdateSpeedAlarmThreshold = { viewModel.setSpeedAlarmThreshold(it) },
                onUpdateNightModeRed = { viewModel.setNightModeRed(it) },
                onUpdateOfflineSurvivalCache = { viewModel.setOfflineSurvivalCache(it) },
                onUpdateSosEmergencyNumber = { viewModel.setSosEmergencyNumber(it) },
                onResetOdometer = { com.example.service.BackgroundSpeedTrackerService.resetOdometer(context) }
            )
        }
    }
}
