package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.drawable.BitmapDrawable
import android.location.Location
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import android.view.MotionEvent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsBoat
import androidx.compose.material.icons.filled.Search
import androidx.core.content.ContextCompat
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Warning
import com.example.util.WaterDetectionUtils
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.Water
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.SavedFishingSpot
import com.example.data.model.HabitatSpot
import com.example.data.model.SurvivalGuideItem
import com.example.data.model.SurvivalCategory
import com.example.data.repository.FishingRepository
import android.graphics.Typeface
import com.example.ui.theme.AtmosphereSunYellow
import com.example.ui.theme.OceanTeal
import com.example.util.AppLanguage
import com.example.util.FishingNavigationEngine
import com.example.util.LocStrings
import com.example.util.MapSelectionDetails
import com.example.util.MarineRoutingEngine
import com.example.util.PlaceSearchResult
import com.example.util.PrecisionMovementTracker
import com.example.util.ResolvedLocationInfo
import com.example.util.RouteResult
import com.example.util.TrackPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.osmdroid.events.MapEventsReceiver
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.CircularProgressIndicator
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.Polyline
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun MarineMapView(
    latitude: Double,
    longitude: Double,
    locationName: String,
    waveHeightMeters: Double?,
    waveDirectionDegrees: Double?,
    weatherCode: Int?,
    windSpeedKmH: Double?,
    windDirectionDegrees: Double?,
    precipitationMm: Double = 0.0,
    cloudCoverPercent: Int = 0,
    userLocation: Location?,
    isUsingGps: Boolean,
    onLocationSelected: (Double, Double) -> Unit,
    onCenterOnGps: () -> Unit,
    currentLanguage: AppLanguage = AppLanguage.RUSSIAN,
    forecastDayLabel: String? = null,
    onResetToLive: (() -> Unit)? = null,
    onMovementUpdate: ((Double, Double, Int) -> Unit)? = null,
    onRegisterResetOdometer: ((() -> Unit) -> Unit)? = null,
    onRouteDetailsChanged: ((street: String?, distance: String?, walkingTime: String?) -> Unit)? = null,
    onRegisterClearRoute: ((() -> Unit) -> Unit)? = null,
    cloudRadarData: CloudRadarData? = null,
    cityCenterLat: Double? = null,
    cityCenterLon: Double? = null,
    cityName: String? = null,
    onCloudClusterClick: (() -> Unit)? = null,
    externalNavigationTarget: Pair<Double, Double>? = null,
    onExternalNavigationConsumed: (() -> Unit)? = null,
    activeHabitatGuide: SurvivalGuideItem? = null,
    onClearHabitat: (() -> Unit)? = null,
    onOpenSettings: (() -> Unit)? = null,
    isWaveHeightOverlayEnabled: Boolean = true,
    onToggleWaveHeightOverlay: (() -> Unit)? = null,
    isCloudOverlayEnabled: Boolean = false,
    onToggleCloudOverlay: (() -> Unit)? = null,
    movementTracker: PrecisionMovementTracker? = null,
    anchorPoint: GeoPoint? = null,
    anchorRadiusMeters: Float = 30f,
    isAnchorAlarmExceeded: Boolean = false,
    mobPoint: GeoPoint? = null,
    homeBasePoint: GeoPoint? = null,
    homeBaseName: String = "",
    isNightModeRed: Boolean = false,
    temperatureC: Double? = null,
    sosEmergencyNumber: String = "112",
    onOpenAnchorDialog: (() -> Unit)? = null,
    onTriggerMob: (() -> Unit)? = null,
    onOpenHomeBaseDialog: (() -> Unit)? = null,
    onToggleNightMode: (() -> Unit)? = null,
    onOpenHourlyWaves: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocStrings.get(currentLanguage)
    val scope = rememberCoroutineScope()
    val repository = remember { FishingRepository(context) }
    val savedSpots by repository.savedSpotsFlow.collectAsState(initial = emptyList())

    var localCloudOverlayEnabled by remember { mutableStateOf(false) }
    val effectiveCloudOverlayEnabled = onToggleCloudOverlay?.let { isCloudOverlayEnabled } ?: localCloudOverlayEnabled
    val toggleCloudOverlay = {
        if (onToggleCloudOverlay != null) {
            onToggleCloudOverlay()
        } else {
            localCloudOverlayEnabled = !localCloudOverlayEnabled
        }
    }

    var selectedHabitatSpot by remember { mutableStateOf<HabitatSpot?>(null) }
    var isHabitatOverviewOpen by remember { mutableStateOf(false) }
    var isEmergencySmsDialogOpen by remember { mutableStateOf(false) }
    var localActiveHabitatGuide by remember { mutableStateOf<SurvivalGuideItem?>(null) }
    val effectiveHabitatGuide = activeHabitatGuide ?: localActiveHabitatGuide

    LaunchedEffect(effectiveHabitatGuide) {
        if (effectiveHabitatGuide != null) {
            isHabitatOverviewOpen = true
        }
    }

    // High precision sensor & movement tracker (single instance shared with parent)
    val activeMovementTracker = movementTracker ?: remember { PrecisionMovementTracker() }
    var currentSpeedKmh by remember { mutableDoubleStateOf(0.0) }
    var traveledDistanceMeters by remember { mutableDoubleStateOf(0.0) }
    var stepCount by remember { mutableIntStateOf(0) }
    var currentHeading by remember { mutableDoubleStateOf(0.0) }
    var trackPointsList by remember { mutableStateOf<List<TrackPoint>>(emptyList()) }
    var arrowPointsList by remember { mutableStateOf<List<TrackPoint>>(emptyList()) }

    LaunchedEffect(activeMovementTracker) {
        onRegisterResetOdometer?.invoke {
            activeMovementTracker.resetOdometer()
            traveledDistanceMeters = 0.0
            stepCount = 0
            currentSpeedKmh = 0.0
            onMovementUpdate?.invoke(0.0, 0.0, 0)
        }
    }

    // Digital clock & stationary idle-speed decay watchdog
    var currentTimeString by remember { mutableStateOf("00:00:00") }
    LaunchedEffect(activeMovementTracker) {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        while (isActive) {
            currentTimeString = sdf.format(Date())
            if (activeMovementTracker.decayIfIdle(4500L)) {
                currentSpeedKmh = 0.0
                onMovementUpdate?.invoke(0.0, traveledDistanceMeters, stepCount)
            }
            delay(1000)
        }
    }

    // Register movement & step sensors only if tracker is locally owned
    DisposableEffect(movementTracker) {
        if (movementTracker == null) {
            activeMovementTracker.registerSensors(context)
        }
        onDispose {
            if (movementTracker == null) {
                activeMovementTracker.unregisterSensors(context)
            }
        }
    }

    // Process GPS fixes through precision tracker
    LaunchedEffect(userLocation, activeMovementTracker) {
        userLocation?.let { loc ->
            val update = activeMovementTracker.processLocation(loc)
            currentSpeedKmh = update.smoothedSpeedKmh
            traveledDistanceMeters = update.totalTraveledMeters
            stepCount = update.stepCount
            currentHeading = update.bearing
            trackPointsList = update.trackPoints
            arrowPointsList = update.arrowPoints
            onMovementUpdate?.invoke(currentSpeedKmh, traveledDistanceMeters, stepCount)
        }
    }

    var selectedMapLayer by remember { mutableStateOf(MapLayerType.GOOGLE_HYBRID) }
    var isLayerMenuOpen by remember { mutableStateOf(false) }

    // Dialog & UI states
    var isMyPlacesSheetOpen by remember { mutableStateOf(false) }
    var isSaveSpotDialogOpen by remember { mutableStateOf(false) }
    var isRouteABDialogOpen by remember { mutableStateOf(false) }
    var selectedSpotDetail by remember { mutableStateOf<SavedFishingSpot?>(null) }
    var spotToDelete by remember { mutableStateOf<SavedFishingSpot?>(null) }

    // Target Point & Routing
    var routeStartPoint by remember { mutableStateOf<GeoPoint?>(null) }
    var routeStartName by remember { mutableStateOf("Мое местоположение") }
    var routeEndPoint by remember { mutableStateOf<GeoPoint?>(null) }
    var routeEndName by remember { mutableStateOf<String?>(null) }
    var activeRouteResult by remember { mutableStateOf<RouteResult?>(null) }
    var currentSelectedMapPointDetails by remember { mutableStateOf<MapSelectionDetails?>(null) }
    var isCalculatingRoute by remember { mutableStateOf(false) }
    var isCenterCardDismissed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        onRegisterClearRoute?.invoke {
            routeEndPoint = null
            routeEndName = null
            activeRouteResult = null
            currentSelectedMapPointDetails = null
            isCenterCardDismissed = false
            onRouteDetailsChanged?.invoke(null, null, null)
        }
    }

    // Address Search Bar States
    var isSearchBarOpen by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<PlaceSearchResult>>(emptyList()) }
    var isSearchingPlaces by remember { mutableStateOf(false) }

    // Usability BackHandlers: gracefully close open overlays and selection without exiting the app
    BackHandler(enabled = routeEndPoint != null) {
        routeEndPoint = null
        activeRouteResult = null
        currentSelectedMapPointDetails = null
        onRouteDetailsChanged?.invoke(null, null, null)
    }

    BackHandler(enabled = isSearchBarOpen) {
        isSearchBarOpen = false
    }

    BackHandler(enabled = isLayerMenuOpen) {
        isLayerMenuOpen = false
    }

    BackHandler(enabled = isMyPlacesSheetOpen) {
        isMyPlacesSheetOpen = false
    }

    // Debounced search for places / addresses
    LaunchedEffect(searchQuery) {
        val q = searchQuery.trim()
        if (q.length < 2) {
            searchResults = emptyList()
            isSearchingPlaces = false
            return@LaunchedEffect
        }
        delay(350)
        isSearchingPlaces = true
        val myLat = userLocation?.latitude ?: latitude
        val myLon = userLocation?.longitude ?: longitude
        val results = MarineRoutingEngine.searchPlaces(
            query = q,
            userCountryCode = "ge",
            userLat = myLat,
            userLon = myLon
        )
        searchResults = results
        isSearchingPlaces = false
    }

    // Direct selection of Point B on the map without moving clouds or resetting base city
    val selectMapPoint: (Double, Double) -> Unit = { targetLat, targetLon ->
        val pt = GeoPoint(targetLat, targetLon)
        routeEndPoint = pt
        isCalculatingRoute = true
        isCenterCardDismissed = false

        // Fast resolution for zero UI lag
        val fastStreet = MarineRoutingEngine.getFastStreetName(context, targetLat, targetLon)
        routeEndName = fastStreet
        onRouteDetailsChanged?.invoke(fastStreet, "...", "...")

        scope.launch(Dispatchers.IO) {
            val myLat = userLocation?.latitude ?: latitude
            val myLon = userLocation?.longitude ?: longitude
            val details = MarineRoutingEngine.resolveMapSelection(
                context = context,
                tapLat = targetLat,
                tapLon = targetLon,
                userLat = myLat,
                userLon = myLon,
                userCountryCode = "ge"
            )
            withContext(Dispatchers.Main) {
                currentSelectedMapPointDetails = details
                routeEndName = details.addressTitle
                activeRouteResult = details.routeResult
                isCalculatingRoute = false

                val walkTime = details.routeResult?.walkingTimeFormatted ?: run {
                    val mins = (details.distanceMeters / 75.0).toInt().coerceAtLeast(1)
                    if (mins < 60) "$mins мин" else "${mins / 60} ч ${mins % 60} мин"
                }
                onRouteDetailsChanged?.invoke(details.addressTitle, details.formattedDistance, walkTime)
            }
        }
    }

    val effectiveWaveHeight = waveHeightMeters ?: 0.5
    val effectiveWaveDirection = waveDirectionDegrees ?: 270.0
    val effectiveWeatherCode = weatherCode ?: 0
    val effectiveWindSpeed = windSpeedKmH ?: 15.0
    val effectiveWindDirection = windDirectionDegrees ?: 270.0

    // Live meteorological state driven by user dragging and country selection
    var liveMapWeatherCode by remember { mutableIntStateOf(effectiveWeatherCode) }
    var liveMapCloudCover by remember { mutableIntStateOf(cloudRadarData?.cloudCoverPercent ?: 65) }
    var liveMapPrecipMm by remember { mutableDoubleStateOf(if ((cloudRadarData?.rainProbabilityPercent ?: 0) > 40) 2.5 else 0.0) }
    var liveMapWindSpeed by remember { mutableDoubleStateOf(effectiveWindSpeed) }
    var liveMapWindDir by remember { mutableDoubleStateOf(effectiveWindDirection) }
    var liveMapWaveHeight by remember { mutableDoubleStateOf(effectiveWaveHeight) }
    var liveMapWaveDir by remember { mutableDoubleStateOf(effectiveWaveDirection) }
    var liveMapTempC by remember { mutableDoubleStateOf(temperatureC ?: 20.0) }
    var liveMapLocationName by remember { mutableStateOf(locationName) }
    var isLiveWeatherLoading by remember { mutableStateOf(false) }
    var lastDragTimestamp by remember { mutableLongStateOf(0L) }
    var internalWaveHeightOverlayEnabled by remember { mutableStateOf(true) }
    val effectiveWaveOverlayEnabled = if (onToggleWaveHeightOverlay != null) isWaveHeightOverlayEnabled else internalWaveHeightOverlayEnabled
    val toggleWaveOverlay: () -> Unit = {
        if (onToggleWaveHeightOverlay != null) {
            onToggleWaveHeightOverlay()
        } else {
            internalWaveHeightOverlayEnabled = !internalWaveHeightOverlayEnabled
        }
    }

    val isCloudCluster = locationName.contains("облак", ignoreCase = true)

    val initialCenter = userLocation?.let { GeoPoint(it.latitude, it.longitude) } ?: GeoPoint(latitude, longitude)
    // Moderate initial zoom (12.5) for wide regional sea, coast and weather radar overview
    val initialZoom = 12.5

    var lastUserInteractionTime by remember { mutableStateOf(0L) }

    val mapView = remember {
        MapView(context).apply {
            setTileSource(MarineMapLayers.GOOGLE_HYBRID_SATELLITE)
            setMultiTouchControls(true)
            isClickable = true
            isFocusable = true
            isHorizontalMapRepetitionEnabled = true
            isVerticalMapRepetitionEnabled = false
            setOnTouchListener { v, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE, MotionEvent.ACTION_POINTER_DOWN -> {
                        lastUserInteractionTime = System.currentTimeMillis()
                        v.parent?.requestDisallowInterceptTouchEvent(true)
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL, MotionEvent.ACTION_POINTER_UP -> {
                        lastUserInteractionTime = System.currentTimeMillis()
                        v.parent?.requestDisallowInterceptTouchEvent(false)
                    }
                }
                false
            }
            zoomController.setVisibility(org.osmdroid.views.CustomZoomButtonsController.Visibility.NEVER)
            controller.setZoom(initialZoom)
            controller.setCenter(initialCenter)
        }
    }

    // Direct navigation activation to a saved point
    val navigateToSavedSpot: (Double, Double, String) -> Unit = { targetLat, targetLon, spotName ->
        isMyPlacesSheetOpen = false
        selectedSpotDetail = null
        selectMapPoint(targetLat, targetLon)
        routeEndName = spotName

        val userPt = userLocation?.let { GeoPoint(it.latitude, it.longitude) } ?: GeoPoint(latitude, longitude)
        val targetPt = GeoPoint(targetLat, targetLon)
        try {
            val minLat = minOf(userPt.latitude, targetPt.latitude)
            val maxLat = maxOf(userPt.latitude, targetPt.latitude)
            val minLon = minOf(userPt.longitude, targetPt.longitude)
            val maxLon = maxOf(userPt.longitude, targetPt.longitude)
            val latSpan = maxLat - minLat
            val lonSpan = maxLon - minLon
            val padLat = (latSpan * 0.25).coerceAtLeast(0.005)
            val padLon = (lonSpan * 0.25).coerceAtLeast(0.005)
            val box = BoundingBox(
                maxLat + padLat,
                maxLon + padLon,
                minLat - padLat,
                minLon - padLon
            )
            mapView.zoomToBoundingBox(box, true, 100)
        } catch (e: Exception) {
            mapView.controller.animateTo(targetPt)
            mapView.controller.setZoom(15.5)
        }
    }

    LaunchedEffect(externalNavigationTarget) {
        externalNavigationTarget?.let { (tLat, tLon) ->
            val matchingSpot = savedSpots.firstOrNull {
                kotlin.math.abs(it.latitude - tLat) < 0.0001 && kotlin.math.abs(it.longitude - tLon) < 0.0001
            }
            val spotName = matchingSpot?.name ?: "Сохраненная точка"
            navigateToSavedSpot(tLat, tLon, spotName)
            onExternalNavigationConsumed?.invoke()
        }
    }

    LaunchedEffect(weatherCode, cloudRadarData, windSpeedKmH, windDirectionDegrees, waveHeightMeters, waveDirectionDegrees, locationName, forecastDayLabel) {
        liveMapWeatherCode = weatherCode ?: liveMapWeatherCode
        if (cloudRadarData != null) {
            liveMapCloudCover = cloudRadarData.cloudCoverPercent
            liveMapPrecipMm = if (cloudRadarData.rainProbabilityPercent > 40) 2.5 else 0.0
        }
        if (windSpeedKmH != null) liveMapWindSpeed = windSpeedKmH
        if (windDirectionDegrees != null) liveMapWindDir = windDirectionDegrees
        if (waveHeightMeters != null) liveMapWaveHeight = waveHeightMeters
        if (waveDirectionDegrees != null) liveMapWaveDir = waveDirectionDegrees
        if (temperatureC != null) liveMapTempC = temperatureC
        liveMapLocationName = locationName
        mapView.invalidate()
    }

    // Dynamic wave metrics: prioritize selected forecast day wave height and direction when a day is active
    val currentDisplayWaveHeight = if (forecastDayLabel != null && waveHeightMeters != null) waveHeightMeters else liveMapWaveHeight
    val currentDisplayWaveDir = if (forecastDayLabel != null && waveDirectionDegrees != null) waveDirectionDegrees else liveMapWaveDir

    // Helper to fetch live real weather at any coordinates on the map
    val fetchLiveWeatherForMap: (Double, Double, String?) -> Unit = remember(scope) {
        { lat, lon, customName ->
            scope.launch(Dispatchers.IO) {
                isLiveWeatherLoading = true
                try {
                    val resp = com.example.data.api.ApiClient.weatherService.getWeatherConditions(
                        latitude = lat,
                        longitude = lon,
                        forecastDays = 1
                    )
                    val cur = resp.current
                    val wCode = cur?.weatherCode ?: 0
                    val cloud = cur?.cloudCover ?: 0
                    val precip = cur?.precipitation ?: 0.0
                    val windSp = cur?.windSpeed ?: 12.0
                    val windD = cur?.windDirection ?: 0.0
                    val tempVal = cur?.temperature

                    val marineWaveH = try {
                        val marineResp = com.example.data.api.ApiClient.marineService.getMarineConditions(
                            latitude = lat,
                            longitude = lon,
                            forecastDays = 1
                        )
                        marineResp.current?.waveHeight ?: 0.4
                    } catch (e: Throwable) {
                        0.4
                    }

                    val locName = customName ?: try {
                        val geo = com.example.data.api.ApiClient.nominatimService.reverseGeocode(lat, lon)
                        geo.displayName?.split(",")?.take(2)?.joinToString(", ") ?: String.format(java.util.Locale.US, "%.2f°, %.2f°", lat, lon)
                    } catch (e: Throwable) {
                        String.format(java.util.Locale.US, "%.2f°, %.2f°", lat, lon)
                    }

                    withContext(Dispatchers.Main) {
                        liveMapWeatherCode = wCode
                        liveMapCloudCover = cloud
                        liveMapPrecipMm = precip
                        liveMapWindSpeed = windSp
                        liveMapWindDir = windD
                        if (tempVal != null) liveMapTempC = tempVal
                        if (forecastDayLabel == null) {
                            liveMapWaveHeight = marineWaveH
                        }
                        liveMapLocationName = locName
                        isLiveWeatherLoading = false
                    }
                } catch (e: Throwable) {
                    withContext(Dispatchers.Main) {
                        isLiveWeatherLoading = false
                    }
                }
            }
        }
    }

    // Helper to fetch sea conditions (waves, water temperature, wave direction) at selected sea point
    val fetchSeaPointDetails: (Double, Double) -> Unit = remember(scope) {
        { tapLat, tapLon ->
            val shore = FishingNavigationEngine.calculateDistanceToCoast(tapLat, tapLon)
            val depth = FishingNavigationEngine.estimateWaterDepth(tapLat, tapLon, shore.distanceMeters)
            val isSea = shore.distanceMeters > 40 || depth > 3

            val userLat = userLocation?.latitude ?: latitude
        }
    }

    // Listen to user map dragging and pinch zooming with fingers
    DisposableEffect(mapView) {
        val listener = object : org.osmdroid.events.MapListener {
            override fun onScroll(event: org.osmdroid.events.ScrollEvent?): Boolean {
                lastDragTimestamp = System.currentTimeMillis()
                return true
            }
            override fun onZoom(event: org.osmdroid.events.ZoomEvent?): Boolean {
                lastDragTimestamp = System.currentTimeMillis()
                return true
            }
        }
        mapView.addMapListener(listener)
        onDispose {
            mapView.removeMapListener(listener)
        }
    }

    // Debounced automatic weather update when user moves map with fingers
    LaunchedEffect(lastDragTimestamp) {
        if (lastDragTimestamp == 0L) return@LaunchedEffect
        delay(700)
        // If user is currently reviewing a forecast day, do not overwrite forecast wave height with live weather
        if (forecastDayLabel != null) return@LaunchedEffect
        val center = mapView.mapCenter ?: return@LaunchedEffect
        val lat = center.latitude
        val lon = center.longitude
        fetchLiveWeatherForMap(lat, lon, null)
    }

    // Auto-center map on user's exact location as soon as it becomes available after install/launch
    var hasAutoCenteredUserLocation by remember { mutableStateOf(false) }
    LaunchedEffect(userLocation, latitude, longitude, isUsingGps) {
        val targetPoint = if (userLocation != null) {
            GeoPoint(userLocation.latitude, userLocation.longitude)
        } else if (isUsingGps && (latitude != 41.6459 || longitude != 41.6417)) {
            GeoPoint(latitude, longitude)
        } else null

        if (targetPoint != null && !hasAutoCenteredUserLocation && !isCloudCluster) {
            hasAutoCenteredUserLocation = true
            mapView.controller.animateTo(targetPoint)
            // DO NOT force 15.5! Maintain comfortable regional view
            if (mapView.zoomLevelDouble > 13.5) {
                mapView.controller.setZoom(12.5)
            }
        }
    }

    // Smoothly animate map camera when coordinates change (e.g. Navigating to Cloud Epicenter or picking spots)
    var lastAnimatedLat by remember { mutableDoubleStateOf(latitude) }
    var lastAnimatedLon by remember { mutableDoubleStateOf(longitude) }
    LaunchedEffect(latitude, longitude, isCloudCluster) {
        val isSignificantMove = kotlin.math.abs(latitude - lastAnimatedLat) > 0.0005 ||
                kotlin.math.abs(longitude - lastAnimatedLon) > 0.0005
        val isUserInteracting = (System.currentTimeMillis() - lastUserInteractionTime) < 1500L

        if (isSignificantMove && !isUserInteracting) {
            lastAnimatedLat = latitude
            lastAnimatedLon = longitude
            mapView.controller.animateTo(GeoPoint(latitude, longitude))

            // USER REQUIREMENT: Meteoradar on map MUST NOT zoom in/over-expand.
            // If viewing cloud accumulation or radar epicenter, ensure zoom is comfortably pulled back (11.5)
            // so both the user's city and the entire cloud cluster are in clear sight without zooming in!
            if (isCloudCluster && mapView.zoomLevelDouble > 12.0) {
                mapView.controller.setZoom(11.5)
            }
        }
    }

    // Auto-center and zoom map when viewing animal or plant habitat from survival encyclopedia
    LaunchedEffect(effectiveHabitatGuide) {
        effectiveHabitatGuide?.let { guide ->
            selectedHabitatSpot = null
            if (guide.habitatSpots.isNotEmpty()) {
                val minLat = guide.habitatSpots.minOf { it.latitude }
                val maxLat = guide.habitatSpots.maxOf { it.latitude }
                val minLon = guide.habitatSpots.minOf { it.longitude }
                val maxLon = guide.habitatSpots.maxOf { it.longitude }
                val centerLat = (minLat + maxLat) / 2.0
                val centerLon = (minLon + maxLon) / 2.0
                mapView.controller.animateTo(GeoPoint(centerLat, centerLon))
                val maxSpan = maxOf(maxLat - minLat, maxLon - minLon)
                val targetZoom = when {
                    maxSpan > 70.0 -> 2.5
                    maxSpan > 40.0 -> 3.2
                    maxSpan > 25.0 -> 4.2
                    maxSpan > 15.0 -> 5.2
                    maxSpan > 8.0 -> 6.5
                    maxSpan > 3.0 -> 8.0
                    else -> 9.5
                }
                mapView.controller.setZoom(targetZoom)
            }
        }
    }

    DisposableEffect(mapView) {
        mapView.onResume()
        onDispose {
            mapView.onPause()
            mapView.onDetach()
        }
    }

    // Switch map tile source
    LaunchedEffect(selectedMapLayer) {
        val tileSource = when (selectedMapLayer) {
            MapLayerType.GOOGLE_HYBRID -> MarineMapLayers.GOOGLE_HYBRID_SATELLITE
            MapLayerType.GOOGLE_STREETS -> MarineMapLayers.GOOGLE_STREETS_BUILDINGS
            MapLayerType.ESRI_SATELLITE -> MarineMapLayers.ESRI_SATELLITE
            MapLayerType.OSM_MAPNIK -> MarineMapLayers.OSM_MAPNIK
        }
        mapView.setTileSource(tileSource)
        mapView.invalidate()
    }

    // Apply Night Vision Red HUD filter to map tiles when nightModeRedEnabled is active
    LaunchedEffect(isNightModeRed, selectedMapLayer) {
        val tilesOverlay = mapView.overlayManager?.tilesOverlay
        if (isNightModeRed) {
            val matrix = ColorMatrix(
                floatArrayOf(
                    0.75f, 0.35f, 0.20f, 0f, 0f,
                    0f, 0.14f, 0f, 0f, 0f,
                    0f, 0f, 0.10f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            tilesOverlay?.setColorFilter(ColorMatrixColorFilter(matrix))
        } else {
            tilesOverlay?.setColorFilter(null)
        }
        mapView.invalidate()
    }

    // Recalculate route whenever start or end point changes
    LaunchedEffect(routeStartPoint, routeEndPoint, userLocation) {
        val start = routeStartPoint ?: userLocation?.let { GeoPoint(it.latitude, it.longitude) } ?: GeoPoint(latitude, longitude)
        val end = routeEndPoint
        if (end != null) {
            isCalculatingRoute = true
            val res = MarineRoutingEngine.getRouteBetweenPoints(
                startLat = start.latitude,
                startLon = start.longitude,
                destLat = end.latitude,
                destLon = end.longitude,
                preferFoot = true
            )
            activeRouteResult = res
            isCalculatingRoute = false
        } else {
            activeRouteResult = null
        }
    }

    // Update map overlays (Markers, Saved Spots, Route Line, User GPS, Cloud Radar Cluster, Devices, Wave Layer)
    LaunchedEffect(
        latitude,
        longitude,
        waveDirectionDegrees,
        waveHeightMeters,
        liveMapWaveHeight,
        liveMapWaveDir,
        liveMapWindSpeed,
        effectiveWaveOverlayEnabled,
        userLocation,
        savedSpots,
        activeRouteResult,
        currentSelectedMapPointDetails,
        routeEndPoint,
        trackPointsList,
        arrowPointsList,
        cloudRadarData,
        effectiveCloudOverlayEnabled,
        forecastDayLabel
    ) {
        mapView.overlays.clear()

        // 1. Map Events Receiver for tapping (direct Point B street & distance detection without popup or camera jump)
        val eventsReceiver = object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                p?.let {
                    lastUserInteractionTime = System.currentTimeMillis()
                    lastAnimatedLat = it.latitude
                    lastAnimatedLon = it.longitude
                    selectMapPoint(it.latitude, it.longitude)
                    onLocationSelected(it.latitude, it.longitude)
                    fetchSeaPointDetails(it.latitude, it.longitude)
                }
                return true
            }

            override fun longPressHelper(p: GeoPoint?): Boolean {
                p?.let {
                    lastUserInteractionTime = System.currentTimeMillis()
                    lastAnimatedLat = it.latitude
                    lastAnimatedLon = it.longitude
                    selectMapPoint(it.latitude, it.longitude)
                    onLocationSelected(it.latitude, it.longitude)
                    fetchSeaPointDetails(it.latitude, it.longitude)
                }
                return true
            }
        }
        mapView.overlays.add(MapEventsOverlay(eventsReceiver))

        // 1.5. Visual Wave Height Color Overlay (Green: Safe, Yellow: Caution, Red: Dangerous)
        if (effectiveWaveOverlayEnabled) {
            val waveOverlay = WaveHeightMapOverlay(
                context = context,
                getWaveHeight = { currentDisplayWaveHeight },
                getWaveDirection = { currentDisplayWaveDir },
                getWindSpeed = { liveMapWindSpeed },
                isEnabled = { effectiveWaveOverlayEnabled }
            )
            mapView.overlays.add(waveOverlay)
        }

        // 1.8. Stationary Meteorological Cloud / Storm Cluster Overlay removed per user request: clouds are animated via atmospheric overlay

        // 2. Traveled Movement Path Polyline (Blue Dashes / маленькие синие чёрточки)
        if (trackPointsList.size >= 2) {
            val points = trackPointsList.map { it.geoPoint }

            // Glow line underneath
            val glowLine = Polyline(mapView).apply {
                outlinePaint.color = android.graphics.Color.argb(100, 0, 80, 180)
                outlinePaint.strokeWidth = 10f
                outlinePaint.strokeCap = Paint.Cap.ROUND
                outlinePaint.strokeJoin = Paint.Join.ROUND
                setPoints(points)
            }
            mapView.overlays.add(glowLine)

            // Distinct bright blue dashed track line (маленькие синие чёрточки)
            val dashedTrackLine = Polyline(mapView).apply {
                outlinePaint.color = android.graphics.Color.rgb(0, 229, 255)
                outlinePaint.strokeWidth = 6.0f
                outlinePaint.strokeCap = Paint.Cap.ROUND
                outlinePaint.strokeJoin = Paint.Join.ROUND
                outlinePaint.pathEffect = android.graphics.DashPathEffect(floatArrayOf(16f, 10f), 0f)
                setPoints(points)
            }
            mapView.overlays.add(dashedTrackLine)
        }

        // 3. Movement Direction Arrows along the track
        arrowPointsList.forEach { arrowPt ->
            val arrowMarker = Marker(mapView).apply {
                position = arrowPt.geoPoint
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                icon = createDirectionArrowIcon(context, arrowPt.heading)
                title = "Курс: ${arrowPt.heading.toInt()}°"
            }
            mapView.overlays.add(arrowMarker)
        }

        // 4. Direction Arrow & Shortest Route Polyline (Point A to Point B)
        routeEndPoint?.let { endPt ->
            val userPt = userLocation?.let { GeoPoint(it.latitude, it.longitude) } ?: GeoPoint(latitude, longitude)
            val bearingToTarget = FishingNavigationEngine.calculateBearing(userPt.latitude, userPt.longitude, endPt.latitude, endPt.longitude)

            // 4.1. Prominent Navigation Direction Arrow at user origin pointing to Point B
            val targetArrowMarker = Marker(mapView).apply {
                position = userPt
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                icon = createTargetNavigationArrowIcon(context, bearingToTarget)
                title = "Курс к цели: ${bearingToTarget.toInt()}°"
            }
            mapView.overlays.add(targetArrowMarker)

            // 4.2. Route Polyline: Street Route if available, otherwise immediate direct line
            val routePoints = if (activeRouteResult != null && activeRouteResult!!.points.size >= 2) {
                activeRouteResult!!.points
            } else {
                listOf(userPt, endPt)
            }

            if (routePoints.size >= 2) {
                // High-visibility blue route polyline with cyan glow as requested by user
                val glowColor = android.graphics.Color.argb(130, 0, 140, 255)
                val lineColor = android.graphics.Color.rgb(0, 122, 255) // #007AFF Electric Royal Blue

                val shadowLine = Polyline(mapView).apply {
                    outlinePaint.color = glowColor
                    outlinePaint.strokeWidth = 14f
                    outlinePaint.strokeCap = Paint.Cap.ROUND
                    setPoints(routePoints)
                }
                mapView.overlays.add(shadowLine)

                val mainRouteLine = Polyline(mapView).apply {
                    outlinePaint.color = lineColor
                    outlinePaint.strokeWidth = 7.5f
                    outlinePaint.strokeCap = Paint.Cap.ROUND
                    setPoints(routePoints)
                }
                mapView.overlays.add(mainRouteLine)

                // 4.3. Direction chevron arrows along the route showing navigation path
                if (routePoints.size > 2) {
                    val step = (routePoints.size / 5).coerceIn(1, 8)
                    for (i in step until routePoints.size - 1 step step) {
                        val p1 = routePoints[i]
                        val p2 = routePoints[i + 1]
                        val segBearing = FishingNavigationEngine.calculateBearing(p1.latitude, p1.longitude, p2.latitude, p2.longitude)
                        val chevronMarker = Marker(mapView).apply {
                            position = p1
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                            icon = createRouteProgressArrowIcon(context, segBearing)
                            title = "Направление: ${segBearing.toInt()}°"
                        }
                        mapView.overlays.add(chevronMarker)
                    }
                } else {
                    // Direct route line: put chevron at 40% and 75%
                    val midPt1 = GeoPoint(
                        userPt.latitude + (endPt.latitude - userPt.latitude) * 0.4,
                        userPt.longitude + (endPt.longitude - userPt.longitude) * 0.4
                    )
                    val midPt2 = GeoPoint(
                        userPt.latitude + (endPt.latitude - userPt.latitude) * 0.75,
                        userPt.longitude + (endPt.longitude - userPt.longitude) * 0.75
                    )
                    for (pt in listOf(midPt1, midPt2)) {
                        val midArrow = Marker(mapView).apply {
                            position = pt
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                            icon = createRouteProgressArrowIcon(context, bearingToTarget)
                            title = "Курс: ${bearingToTarget.toInt()}°"
                        }
                        mapView.overlays.add(midArrow)
                    }
                }
            }
        }

        // 5. Saved Places Markers
        savedSpots.forEach { spot ->
            val spotMarker = Marker(mapView).apply {
                position = GeoPoint(spot.latitude, spot.longitude)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                title = spot.name
                snippet = "${spot.fishSpecies} • ${spot.notes}"
                icon = createSavedSpotMarkerIcon(context, spot.name)
                setOnMarkerClickListener { _, _ ->
                    navigateToSavedSpot(spot.latitude, spot.longitude, spot.name)
                    true
                }
            }
            mapView.overlays.add(spotMarker)
        }

        // 6. Selected Location Wave Marker (Кругляшок волны с высотой и направлением)
        val selectedGeoPoint = GeoPoint(latitude, longitude)
        val selectedMarker = Marker(mapView).apply {
            position = selectedGeoPoint
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            title = if (forecastDayLabel != null) "🌊 $locationName ($forecastDayLabel)" else "🌊 $locationName"
            snippet = "Волна: %.1f м • Направление: ${currentDisplayWaveDir.toInt()}°".format(currentDisplayWaveHeight)
            icon = createWaveMarkerIcon(
                context = context,
                waveDirection = currentDisplayWaveDir,
                waveHeight = currentDisplayWaveHeight
            )
            setOnMarkerClickListener { _, _ ->
                onLocationSelected(latitude, longitude)
                onOpenHourlyWaves?.invoke()
                true
            }
        }
        mapView.overlays.add(selectedMarker)

        // 6.1. Regional Marine Wave Circle Markers around the sea
        val regionalMarinePosts = listOf(
            Triple("Батуми", GeoPoint(41.6434, 41.6399), 0.6),
            Triple("Поти", GeoPoint(42.1462, 41.6720), 0.8),
            Triple("Кобулети", GeoPoint(41.8214, 41.7753), 0.7),
            Triple("Сочи", GeoPoint(43.5855, 39.7231), 0.9),
            Triple("Анапа", GeoPoint(44.8948, 37.3169), 1.2),
            Triple("Геленджик", GeoPoint(44.5611, 38.0769), 1.0),
            Triple("Новороссийск", GeoPoint(44.7244, 37.7675), 1.1),
            Triple("Ялта", GeoPoint(44.4952, 34.1663), 0.8),
            Triple("Севастополь", GeoPoint(44.6167, 33.5254), 1.0),
            Triple("Сухуми", GeoPoint(43.0034, 41.0153), 0.7),
            Triple("Туапсе", GeoPoint(44.0975, 39.0739), 0.9)
        )

        regionalMarinePosts.forEach { (name, pt, defaultWave) ->
            // Don't duplicate the currently selected point if it is already there
            val distToSelected = pt.distanceToAsDouble(selectedGeoPoint)
            if (distToSelected > 15000.0) { // more than 15 km away
                val waveH = if (currentDisplayWaveHeight > 0.0 && distToSelected < 80000.0) {
                    (currentDisplayWaveHeight * 0.9 + defaultWave * 0.1)
                } else if (forecastDayLabel != null && currentDisplayWaveHeight > 0.0) {
                    (currentDisplayWaveHeight * 0.85 + defaultWave * 0.15)
                } else defaultWave

                val waveDir = currentDisplayWaveDir
                val postMarker = Marker(mapView).apply {
                    position = pt
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    title = "🌊 $name: %.1fм".format(waveH)
                    snippet = "Нажмите, чтобы открыть прогноз погоды и волн"
                    icon = createWaveMarkerIcon(
                        context = context,
                        waveDirection = waveDir,
                        waveHeight = waveH
                    )
                    setOnMarkerClickListener { _, _ ->
                        onLocationSelected(pt.latitude, pt.longitude)
                        if (forecastDayLabel == null) {
                            fetchLiveWeatherForMap(pt.latitude, pt.longitude, name)
                        }
                        onOpenHourlyWaves?.invoke()
                        true
                    }
                }
                mapView.overlays.add(postMarker)
            }
        }

        // 7. Route Destination Marker (Point B) & Shoreline Link for Sea Points
        routeEndPoint?.let { endPt ->
            val shoreData = FishingNavigationEngine.calculateDistanceToCoast(endPt.latitude, endPt.longitude)
            val isSeaPoint = currentSelectedMapPointDetails?.isSea == true ||
                (endPt.latitude in 41.2..43.5 && endPt.longitude < (shoreData.nearestShorePoint.longitude - 0.0006)) ||
                (shoreData.distanceMeters > 25.0 && currentSelectedMapPointDetails?.isSea != false)

            val distTxt = currentSelectedMapPointDetails?.formattedDistance ?: activeRouteResult?.formattedDistance
            val streetTxt = currentSelectedMapPointDetails?.addressTitle ?: routeEndName
            val coastDistFormatted = currentSelectedMapPointDetails?.formattedDistanceToCoast ?: shoreData.formattedDistance
            val coastPt = currentSelectedMapPointDetails?.nearestCoastPoint ?: shoreData.nearestShorePoint

            if (isSeaPoint) {
                // 7.1. Visible Line from Sea Point to Nearest Coast
                val coastPts = listOf(endPt, coastPt)
                val coastShadow = Polyline(mapView).apply {
                    outlinePaint.color = android.graphics.Color.argb(120, 2, 28, 20)
                    outlinePaint.strokeWidth = 9f
                    outlinePaint.strokeCap = Paint.Cap.ROUND
                    setPoints(coastPts)
                }
                mapView.overlays.add(coastShadow)

                val coastPolyline = Polyline(mapView).apply {
                    outlinePaint.color = android.graphics.Color.rgb(0, 230, 118) // Bright emerald
                    outlinePaint.strokeWidth = 5.5f
                    outlinePaint.pathEffect = android.graphics.DashPathEffect(floatArrayOf(16f, 10f), 0f)
                    outlinePaint.strokeCap = Paint.Cap.ROUND
                    setPoints(coastPts)
                }
                mapView.overlays.add(coastPolyline)

                // 7.2. Nearest Shore Marker on the Coastline
                val shoreMarker = Marker(mapView).apply {
                    position = coastPt
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    title = "Ближайший берег"
                    snippet = "Расстояние до берега: $coastDistFormatted"
                    icon = createCoastlineShoreMarkerIcon(context, coastDistFormatted)
                    setOnMarkerClickListener { _, _ -> true }
                }
                mapView.overlays.add(shoreMarker)

                // 7.3. Distance Badge in middle of line
                val midCoastPt = GeoPoint(
                    (endPt.latitude + coastPt.latitude) / 2.0,
                    (endPt.longitude + coastPt.longitude) / 2.0
                )
                val badgeMarker = Marker(mapView).apply {
                    position = midCoastPt
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    title = "До берега: $coastDistFormatted"
                    icon = createDistanceBadgeIcon(context, "До берега: $coastDistFormatted")
                    setOnMarkerClickListener { _, _ -> true }
                }
                mapView.overlays.add(badgeMarker)

                // 7.4. Sea Destination Marker
                val endMarker = Marker(mapView).apply {
                    position = endPt
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    title = "🌊 Точка в море"
                    snippet = "До берега: $coastDistFormatted • От вас: ${distTxt ?: "—"}"
                    val waveH = currentDisplayWaveHeight
                    icon = createMarineSeaPointIcon(
                        context = context,
                        distanceText = distTxt,
                        coastDistText = coastDistFormatted,
                        waveHeight = waveH
                    )
                    setOnMarkerClickListener { _, _ -> true }
                }
                mapView.overlays.add(endMarker)
            } else {
                // Land Point Destination Marker
                val endMarker = Marker(mapView).apply {
                    position = endPt
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    title = "Точка Б: ${streetTxt ?: "Назначение"}"
                    snippet = "Дистанция: ${distTxt ?: "—"}" + (currentSelectedMapPointDetails?.travelTimeFormatted?.let { " • $it" } ?: "")
                    icon = createDestinationPointBIcon(
                        context = context,
                        distanceText = distTxt,
                        streetText = streetTxt
                    )
                    setOnMarkerClickListener { _, _ -> true }
                }
                mapView.overlays.add(endMarker)
            }
        }

        // 8. User GPS Location Marker (Click opens survival guide)
        val effectiveUserGeoPoint = userLocation?.let { GeoPoint(it.latitude, it.longitude) }
            ?: if (isUsingGps) GeoPoint(latitude, longitude) else null

        effectiveUserGeoPoint?.let { userGeoPoint ->
            val userMarker = Marker(mapView).apply {
                position = userGeoPoint
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                title = "Ваше местоположение"
                snippet = "Текущие GPS координаты"
                icon = createUserGpsHeadingIcon(context, currentHeading)
                setOnMarkerClickListener { _, _ ->
                    mapView.controller.animateTo(userGeoPoint)
                    true
                }
            }
            mapView.overlays.add(userMarker)
        }

        // 9. Ареал обитания животных и растений: маленькие зеленые кружки (крыжки)
        effectiveHabitatGuide?.let { guide ->
            guide.habitatSpots.forEach { spot ->
                val isSelected = selectedHabitatSpot == spot
                val marker = Marker(mapView).apply {
                    position = GeoPoint(spot.latitude, spot.longitude)
                    setAnchor(Marker.ANCHOR_CENTER, 0.4f)
                    title = "${guide.iconEmoji} ${spot.name}"
                    snippet = spot.description
                    icon = createHabitatGreenCircleMarkerIcon(
                        context = context,
                        label = spot.name,
                        emoji = guide.iconEmoji,
                        isSelected = isSelected
                    )
                    setOnMarkerClickListener { _, _ ->
                        selectedHabitatSpot = spot
                        mapView.controller.animateTo(GeoPoint(spot.latitude, spot.longitude))
                        true
                    }
                }
                mapView.overlays.add(marker)
            }
        }

        // 10. Якорная зона (Anchor Watch Safe Zone & Marker)
        anchorPoint?.let { anchorPt ->
            // Anchor Safe Circle Polygon
            val circlePoints = Polygon.pointsAsCircle(anchorPt, anchorRadiusMeters.toDouble())
            val anchorCircle = Polygon().apply {
                points = circlePoints
                fillPaint.color = if (isAnchorAlarmExceeded) android.graphics.Color.argb(70, 255, 23, 68)
                else android.graphics.Color.argb(55, 0, 229, 255)
                outlinePaint.color = if (isAnchorAlarmExceeded) android.graphics.Color.rgb(255, 23, 68)
                else android.graphics.Color.rgb(0, 229, 255)
                outlinePaint.strokeWidth = 4f
                title = "Якорная зона (${anchorRadiusMeters.toInt()} м)"
            }
            mapView.overlays.add(anchorCircle)

            // Anchor Center Marker
            val anchorMarker = Marker(mapView).apply {
                position = anchorPt
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                title = "⚓ Якорная стоянка"
                snippet = if (isAnchorAlarmExceeded) "⚠️ ВНИМАНИЕ: СНОС С ЯКОРЯ!" else "Безопасный радиус: ${anchorRadiusMeters.toInt()}м"
                icon = createAnchorMarkerIcon(context, anchorRadiusMeters, isAnchorAlarmExceeded)
                setOnMarkerClickListener { _, _ ->
                    onOpenAnchorDialog?.invoke()
                    true
                }
            }
            mapView.overlays.add(anchorMarker)
        }

        // 11. Базовый причал / Дом (Home Base Waypoint)
        homeBasePoint?.let { basePt ->
            val homeMarker = Marker(mapView).apply {
                position = basePt
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                title = "🏠 База: $homeBaseName"
                snippet = "Координаты причала / стоянки"
                icon = createHomeBaseMarkerIcon(context, homeBaseName)
                setOnMarkerClickListener { _, _ ->
                    onOpenHomeBaseDialog?.invoke()
                    true
                }
            }
            mapView.overlays.add(homeMarker)
        }

        // 12. Человек за бортом (MOB Rescue Buoy & Return Vector)
        mobPoint?.let { mobPt ->
            val mobMarker = Marker(mapView).apply {
                position = mobPt
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                title = "🛟 ЧЕЛОВЕК ЗА БОРТОМ!"
                snippet = "Точка падения человека"
                icon = createMobRescueMarkerIcon(context)
                setOnMarkerClickListener { _, _ ->
                    onTriggerMob?.invoke()
                    true
                }
            }
            mapView.overlays.add(mobMarker)

            // Return Line from current vessel position to fallen person
            effectiveUserGeoPoint?.let { userPt ->
                val mobReturnPolyline = Polyline().apply {
                    outlinePaint.color = android.graphics.Color.rgb(255, 23, 68)
                    outlinePaint.strokeWidth = 6f
                    outlinePaint.pathEffect = android.graphics.DashPathEffect(floatArrayOf(20f, 12f), 0f)
                    setPoints(listOf(userPt, mobPt))
                }
                mapView.overlays.add(mobReturnPolyline)
            }
        }

        mapView.invalidate()
    }

    Box(modifier = modifier) {
        // Base interactive MapView - fully responsive to finger dragging and multi-touch pinch-to-zoom
        AndroidView(
            factory = { mapView },
            modifier = Modifier.fillMaxSize()
        )

        // Marine Night Vision Red HUD non-touch-blocking scrim
        if (isNightModeRed) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x28450000))
            )
        }

        // LIVE REAL METEOROLOGICAL ANIMATIONS (CLOUDS, STORM CLOUDS, RAIN, THUNDER, SNOW) - Включаются только кнопкой
        if (effectiveCloudOverlayEnabled) {
            WindyMarineOverlay(
                waveHeightMeters = liveMapWaveHeight,
                waveDirectionDegrees = liveMapWaveDir,
                windSpeedKmH = liveMapWindSpeed,
                windDirectionDegrees = liveMapWindDir,
                weatherCode = liveMapWeatherCode,
                precipitationMm = liveMapPrecipMm,
                cloudCoverPercent = liveMapCloudCover,
                isOverlayVisible = true,
                showWeatherEffects = true,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Floating Action Controls on Right Side (Удобное управление картой)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.End
        ) {
            // 1. Поиск мест и адресов (Search FAB)
            FloatingActionButton(
                onClick = { isSearchBarOpen = true },
                containerColor = Color(0xF20B2038),
                contentColor = Color(0xFF00E5FF),
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(6.dp),
                modifier = Modifier
                    .size(48.dp)
                    .border(1.5.dp, Color(0xFF00E5FF), CircleShape)
                    .testTag("map_search_places_fab")
            ) {
                Icon(Icons.Default.Search, contentDescription = "Поиск мест", modifier = Modifier.size(24.dp))
            }

            // 2. Выбор слоя карты: Спутник, Улицы, Esri, OSM (Layers FAB)
            FloatingActionButton(
                onClick = { isLayerMenuOpen = true },
                containerColor = Color(0xF20B2038),
                contentColor = Color(0xFF00E5FF),
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(6.dp),
                modifier = Modifier
                    .size(48.dp)
                    .border(1.5.dp, Color(0xFF00E5FF), CircleShape)
                    .testTag("map_layers_menu_fab")
            ) {
                Icon(Icons.Default.Layers, contentDescription = "Слои карты", modifier = Modifier.size(24.dp))
            }

            // 3. Моё местоположение (GPS Центрирование)
            FloatingActionButton(
                onClick = {
                    onCenterOnGps()
                    userLocation?.let {
                        mapView.controller.animateTo(GeoPoint(it.latitude, it.longitude))
                        mapView.controller.setZoom(16.5)
                    } ?: run {
                        mapView.controller.animateTo(GeoPoint(latitude, longitude))
                        mapView.controller.setZoom(16.0)
                    }
                },
                containerColor = Color(0xF20B2038),
                contentColor = Color(0xFF00E5FF),
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(6.dp),
                modifier = Modifier
                    .size(48.dp)
                    .border(1.5.dp, Color(0xFF00E5FF), CircleShape)
                    .testTag("map_gps_center_button")
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = "Мое местоположение", modifier = Modifier.size(24.dp))
            }

            // 4. Мои сохранённые места (My Places FAB with count badge)
            FloatingActionButton(
                onClick = { isMyPlacesSheetOpen = true },
                containerColor = Color(0xF20B2038),
                contentColor = Color(0xFF69F0AE),
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(6.dp),
                modifier = Modifier
                    .size(48.dp)
                    .border(1.5.dp, Color(0xFF69F0AE), CircleShape)
                    .testTag("map_my_places_fab")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Place, contentDescription = "Мои места", modifier = Modifier.size(24.dp))
                    if (savedSpots.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 6.dp, y = (-5).dp)
                                .background(Color(0xFF00E5FF), CircleShape)
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = savedSpots.size.toString(),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF07111E)
                            )
                        }
                    }
                }
            }

            // 5. Слой высоты волн (Wave Height Overlay Toggle)
            FloatingActionButton(
                onClick = { toggleWaveOverlay() },
                containerColor = if (effectiveWaveOverlayEnabled) Color(0xF200E676) else Color(0xF205162B),
                contentColor = if (effectiveWaveOverlayEnabled) Color(0xFF003816) else Color(0xFF00E5FF),
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(6.dp),
                modifier = Modifier
                    .size(48.dp)
                    .border(1.5.dp, if (effectiveWaveOverlayEnabled) Color(0xFF00E676) else Color(0xFF00E5FF), CircleShape)
                    .testTag("map_wave_height_overlay_toggle")
            ) {
                Text("🌊", fontSize = 19.sp)
            }

            // 5.1. Анимация туч и молний (Clouds & Lightning Toggle: Вкл / Выкл)
            FloatingActionButton(
                onClick = {
                    val willBeEnabled = !effectiveCloudOverlayEnabled
                    toggleCloudOverlay()
                    Toast.makeText(
                        context,
                        if (willBeEnabled) "Анимация туч и молний включена ⚡" else "Анимация туч и молний выключена ☁️",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                containerColor = if (effectiveCloudOverlayEnabled) Color(0xF2FFD600) else Color(0xF20B2038),
                contentColor = if (effectiveCloudOverlayEnabled) Color(0xFF261D00) else Color(0xFF80D8FF),
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(6.dp),
                modifier = Modifier
                    .size(48.dp)
                    .border(
                        1.5.dp,
                        if (effectiveCloudOverlayEnabled) Color(0xFFFFD600) else Color(0xFF80D8FF).copy(alpha = 0.6f),
                        CircleShape
                    )
                    .testTag("map_cloud_lightning_overlay_toggle")
            ) {
                Text(
                    text = if (effectiveCloudOverlayEnabled) "⚡" else "☁️",
                    fontSize = 19.sp
                )
            }
        }

        // Floating Dock with 3 Square Buttons for Selected Point: [Save], [Arrow], [X]
        routeEndPoint?.let { endPt ->
            val userPt = userLocation?.let { GeoPoint(it.latitude, it.longitude) } ?: GeoPoint(latitude, longitude)
            val bearingToTarget = FishingNavigationEngine.calculateBearing(userPt.latitude, userPt.longitude, endPt.latitude, endPt.longitude)
            val compassDir = FishingNavigationEngine.getCompassDirectionRu(bearingToTarget)
            val distTxt = currentSelectedMapPointDetails?.formattedDistance ?: activeRouteResult?.formattedDistance ?: ""
            val streetTxt = currentSelectedMapPointDetails?.addressTitle ?: routeEndName ?: "Выбранная цель"
            val shoreData = FishingNavigationEngine.calculateDistanceToCoast(endPt.latitude, endPt.longitude)
            val isSea = currentSelectedMapPointDetails?.isSea == true ||
                (endPt.latitude in 41.2..43.5 && endPt.longitude < (shoreData.nearestShorePoint.longitude - 0.0006)) ||
                (shoreData.distanceMeters > 25.0 && currentSelectedMapPointDetails?.isSea != false)
            val coastDist = currentSelectedMapPointDetails?.formattedDistanceToCoast ?: shoreData.formattedDistance

            val isAlreadySaved = savedSpots.any {
                val res = FloatArray(1)
                Location.distanceBetween(it.latitude, it.longitude, endPt.latitude, endPt.longitude, res)
                res[0] < 30.0
            }

            // Bottom 3 square buttons dock for selected point: Save Spot, Arrow to point, X (Cancel)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 20.dp)
                    .navigationBarsPadding()
                    .testTag("map_selection_square_actions_dock")
            ) {
                // Sleek compact info pill: Location name + Distance / Shore indicator
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xF206172B),
                    border = BorderStroke(1.2.dp, Color(0xFF00E5FF).copy(alpha = 0.6f)),
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isSea) "🌊 $streetTxt" else "📍 $streetTxt",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 210.dp)
                        )
                        if (distTxt.isNotEmpty()) {
                            Text(
                                text = "• $distTxt",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFFFD54F)
                            )
                        }
                    }
                }

                // Dock container with 3 Square Action Buttons
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xF406172B),
                    border = BorderStroke(1.5.dp, Color(0xFF00E5FF).copy(alpha = 0.75f)),
                    shadowElevation = 14.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 1. Квадратная кнопка: Сохранить место
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isAlreadySaved) Color(0xFF1B5E20) else Color(0xFF102742),
                            border = BorderStroke(1.6.dp, if (isAlreadySaved) Color(0xFF00E676) else Color(0xFF00E5FF)),
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .size(56.dp)
                                .clickable {
                                    if (isAlreadySaved) {
                                        Toast.makeText(context, "Точка уже есть в «Мои места»", Toast.LENGTH_SHORT).show()
                                        return@clickable
                                    }
                                    val spotNameToSave = if (isSea) {
                                        if (streetTxt.contains("Широта") || streetTxt.contains("Точка") || streetTxt.contains("Выбранная")) {
                                            "Морская точка • $coastDist"
                                        } else {
                                            streetTxt
                                        }
                                    } else {
                                        streetTxt
                                    }
                                    val coastMeters = currentSelectedMapPointDetails?.distanceToCoastMeters ?: shoreData.distanceMeters
                                    val newSpot = SavedFishingSpot(
                                        name = spotNameToSave,
                                        latitude = endPt.latitude,
                                        longitude = endPt.longitude,
                                        depthMeters = if (isSea) FishingNavigationEngine.estimateWaterDepth(endPt.latitude, endPt.longitude, coastMeters) else 0.0,
                                        distanceToShoreMeters = if (isSea) coastMeters else 0.0,
                                        weatherDesc = if (isSea) "Морская акватория" else "Наземная точка",
                                        tempC = liveMapTempC,
                                        windSpeedKmh = liveMapWindSpeed,
                                        waveHeightM = liveMapWaveHeight,
                                        fishSpecies = if (isSea) "Морская рыба" else "Рыболовное место",
                                        notes = if (isSea) "До берега $coastDist, курс ${bearingToTarget.toInt()}°" else "Координаты: ${String.format(Locale.US, "%.4f, %.4f", endPt.latitude, endPt.longitude)}"
                                    )
                                    scope.launch {
                                        repository.saveSpot(newSpot)
                                    }
                                    Toast.makeText(context, "Точка «$spotNameToSave» сохранена!", Toast.LENGTH_SHORT).show()
                                }
                                .testTag("map_save_spot_square_btn")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (isAlreadySaved) Icons.Default.Check else Icons.Default.Bookmark,
                                    contentDescription = "Сохранить место",
                                    tint = if (isAlreadySaved) Color(0xFF00E676) else Color(0xFF00E5FF),
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (isAlreadySaved) "В базе" else "Сохранить",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isAlreadySaved) Color(0xFF00E676) else Color(0xFF80D8FF)
                                )
                            }
                        }

                        // 2. Квадратная кнопка: Стрелка (направление / курс на цель)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF102742),
                            border = BorderStroke(1.6.dp, Color(0xFF00E5FF)),
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .size(56.dp)
                                .clickable {
                                    val distM = FloatArray(1)
                                    Location.distanceBetween(userPt.latitude, userPt.longitude, endPt.latitude, endPt.longitude, distM)
                                    if (distM[0] < 80f) {
                                        mapView.controller.animateTo(endPt)
                                        mapView.controller.setZoom(16.5)
                                    } else {
                                        val minLat = kotlin.math.min(userPt.latitude, endPt.latitude)
                                        val maxLat = kotlin.math.max(userPt.latitude, endPt.latitude)
                                        val minLon = kotlin.math.min(userPt.longitude, endPt.longitude)
                                        val maxLon = kotlin.math.max(userPt.longitude, endPt.longitude)
                                        val dLat = kotlin.math.max(maxLat - minLat, 0.005) * 0.25
                                        val dLon = kotlin.math.max(maxLon - minLon, 0.005) * 0.25
                                        val b = BoundingBox(maxLat + dLat, maxLon + dLon, minLat - dLat, minLon - dLon)
                                        mapView.zoomToBoundingBox(b, true, 80)
                                    }
                                    Toast.makeText(context, "Курс: ${bearingToTarget.toInt()}° ($compassDir) • $distTxt", Toast.LENGTH_SHORT).show()
                                }
                                .testTag("map_navigate_arrow_square_btn")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Стрелка к цели",
                                    tint = Color(0xFF00E5FF),
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "К цели",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF80D8FF)
                                )
                            }
                        }

                        // 3. Квадратная кнопка: Х (отмена выбора и удаление метки)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF261214),
                            border = BorderStroke(1.6.dp, Color(0xFFFF5252)),
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .size(56.dp)
                                .clickable {
                                    routeEndPoint = null
                                    activeRouteResult = null
                                    currentSelectedMapPointDetails = null
                                    onRouteDetailsChanged?.invoke(null, null, null)
                                    Toast.makeText(context, "Выбор снят", Toast.LENGTH_SHORT).show()
                                }
                                .testTag("map_cancel_selection_square_btn")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Отмена выбора",
                                    tint = Color(0xFFFF5252),
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Снять",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFF8A80)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 1. Floating Active Habitat Chip (Безопасный нижний чип, не перекрывает погоду сверху)
        effectiveHabitatGuide?.let { guide ->
            if (!isHabitatOverviewOpen && selectedHabitatSpot == null) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xF4041D12),
                    border = BorderStroke(1.5.dp, Color(0xFF00E676)),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 14.dp, bottom = if (routeEndPoint != null) 148.dp else 85.dp)
                        .clickable { isHabitatOverviewOpen = true }
                        .testTag("active_habitat_floating_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🟢", fontSize = 11.sp)
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${guide.iconEmoji} ${guide.title}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFF00E676).copy(alpha = 0.25f)
                        ) {
                            Text(
                                text = "${guide.habitatSpots.size}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF00E676),
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = {
                                selectedHabitatSpot = null
                                localActiveHabitatGuide = null
                                onClearHabitat?.invoke()
                            },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Скрыть ареал",
                                tint = Color.White.copy(alpha = 0.75f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Centered Active Habitat Overview Modal (ПО СЕРЕДИНЕ ЭКРАНА С ЗАТЕМНЕНИЕМ)
        if (isHabitatOverviewOpen && effectiveHabitatGuide != null) {
            val guide = effectiveHabitatGuide
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x88000000))
                    .clickable { isHabitatOverviewOpen = false },
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xF8051D14),
                    border = BorderStroke(2.dp, Color(0xFF00E676)),
                    shadowElevation = 24.dp,
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth()
                        .widthIn(max = 440.dp)
                        .clickable(enabled = false) {}
                        .testTag("active_habitat_center_modal")
                ) {
                    Column(
                        modifier = Modifier
                            .padding(18.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(text = guide.iconEmoji, fontSize = 28.sp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = guide.title,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Категория: ${guide.category.titleRu}",
                                        fontSize = 11.5.sp,
                                        color = Color(0xFF00E676),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            IconButton(
                                onClick = { isHabitatOverviewOpen = false },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Закрыть",
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Category & Status row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (guide.dangerLevel.contains("Опасно", ignoreCase = true) || guide.dangerLevel.contains("Ядовит", ignoreCase = true) || guide.dangerLevel.contains("Смертельно", ignoreCase = true)) Color(0x33FF5252) else Color(0x3300E676)
                            ) {
                                Text(
                                    text = guide.dangerLevel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (guide.dangerLevel.contains("Опасно", ignoreCase = true) || guide.dangerLevel.contains("Ядовит", ignoreCase = true) || guide.dangerLevel.contains("Смертельно", ignoreCase = true)) Color(0xFFFF5252) else Color(0xFF00E676),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF00E676).copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "🟢 ${guide.habitatSpots.size} зон на карте",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF00E676),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = guide.habitatDescription ?: guide.summary,
                            fontSize = 12.5.sp,
                            color = Color(0xFFECEFF1),
                            lineHeight = 17.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Зоны обитания (зелёные крыжки на карте):",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF80CBC4)
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        guide.habitatSpots.forEach { spot ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF0A2619),
                                border = BorderStroke(1.dp, Color(0xFF00E676).copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clickable {
                                        mapView.controller.animateTo(GeoPoint(spot.latitude, spot.longitude))
                                        mapView.controller.setZoom(12.5)
                                        selectedHabitatSpot = spot
                                        isHabitatOverviewOpen = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "🟢", fontSize = 13.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = spot.name,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = spot.description,
                                            fontSize = 10.5.sp,
                                            color = Color(0xFFB0BEC5),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Показать", fontSize = 11.sp, color = Color(0xFF00E676), fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { isHabitatOverviewOpen = false },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                            ) {
                                Icon(
                                    Icons.Default.Map,
                                    contentDescription = null,
                                    tint = Color(0xFF04101E),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Смотреть на карте",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF04101E)
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    selectedHabitatSpot = null
                                    localActiveHabitatGuide = null
                                    onClearHabitat?.invoke()
                                    isHabitatOverviewOpen = false
                                },
                                border = BorderStroke(1.5.dp, Color(0xFFE57373)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(42.dp)
                            ) {
                                Text("Скрыть ареал", fontSize = 11.5.sp, color = Color(0xFFE57373), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 3. Selected Habitat Spot Callout Window (ПО СЕРЕДИНЕ ЭКРАНА С ЗАТЕМНЕНИЕМ)
        selectedHabitatSpot?.let { spot ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x88000000))
                    .clickable { selectedHabitatSpot = null },
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xF8051D14),
                    border = BorderStroke(2.dp, Color(0xFF00E676)),
                    shadowElevation = 24.dp,
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth()
                        .widthIn(max = 440.dp)
                        .clickable(enabled = false) {}
                        .testTag("selected_habitat_spot_card")
                ) {
                    Column(
                        modifier = Modifier
                            .padding(18.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(text = "🟢", fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = spot.name,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Ареал: ${effectiveHabitatGuide?.title ?: "Энциклопедия"}",
                                        fontSize = 11.5.sp,
                                        color = Color(0xFF00E676),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            IconButton(
                                onClick = { selectedHabitatSpot = null },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Закрыть",
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = spot.description,
                            fontSize = 12.5.sp,
                            color = Color(0xFFECEFF1),
                            lineHeight = 17.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF0A2B1D),
                            border = BorderStroke(1.dp, Color(0xFF00E676).copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Координаты зоны:",
                                    fontSize = 11.sp,
                                    color = Color(0xFF80CBC4)
                                )
                                Text(
                                    text = String.format(Locale.US, "%.4f° N, %.4f° E", spot.latitude, spot.longitude),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF00E676)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    selectMapPoint(spot.latitude, spot.longitude)
                                    selectedHabitatSpot = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                            ) {
                                Icon(
                                    Icons.Default.AltRoute,
                                    contentDescription = null,
                                    tint = Color(0xFF04101E),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Маршрут к точке",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF04101E)
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    mapView.controller.animateTo(GeoPoint(spot.latitude, spot.longitude))
                                    mapView.controller.setZoom(13.0)
                                    selectedHabitatSpot = null
                                },
                                border = BorderStroke(1.5.dp, Color(0xFF00E676)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(42.dp)
                            ) {
                                Text("Приблизить", fontSize = 12.sp, color = Color(0xFF00E676), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Map Layers Selection Modal Dialog
        if (isLayerMenuOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99000000))
                    .clickable { isLayerMenuOpen = false }
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xF80A1A2E),
                    border = BorderStroke(1.8.dp, Color(0xFF00E5FF)),
                    shadowElevation = 24.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 380.dp)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                        .testTag("map_layers_selector_dialog")
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Layers,
                                    contentDescription = null,
                                    tint = Color(0xFF00E5FF),
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "СЛОИ КАРТЫ",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                            IconButton(
                                onClick = { isLayerMenuOpen = false },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Закрыть",
                                    tint = Color(0xFF90CAF9),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = Color(0xFF00E5FF).copy(alpha = 0.25f))

                        MapLayerType.values().forEach { layer ->
                            val isSelected = selectedMapLayer == layer
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) Color(0x3300E5FF) else Color(0x15FFFFFF),
                                border = BorderStroke(
                                    1.2.dp,
                                    if (isSelected) Color(0xFF00E5FF) else Color(0x2200E5FF)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedMapLayer = layer
                                        isLayerMenuOpen = false
                                        Toast.makeText(context, "Слой переключен: ${layer.labelRu}", Toast.LENGTH_SHORT).show()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = layer.iconEmoji, fontSize = 20.sp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = layer.labelRu,
                                        fontSize = 14.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color(0xFF00E5FF) else Color.White,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color(0xFF00E676),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Address Search Modal (ПОЯВЛЯЕТСЯ ПО СЕРЕДИНЕ ЭКРАНА)
        if (isSearchBarOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99000000))
                    .clickable { isSearchBarOpen = false }
                    .padding(horizontal = 18.dp, vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xF80A1A2E),
                    border = BorderStroke(1.8.dp, Color(0xFF00E5FF)),
                    shadowElevation = 24.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 480.dp)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                        .testTag("address_search_overlay")
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x2200E5FF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Search,
                                        contentDescription = null,
                                        tint = Color(0xFF00E5FF),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        "Поиск улицы и адреса",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        "Короткий путь и направление на карте",
                                        fontSize = 11.sp,
                                        color = Color(0xFF90A4AE)
                                    )
                                }
                            }
                            IconButton(
                                onClick = { isSearchBarOpen = false },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Закрыть поиск",
                                    tint = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    "Введите улицу (напр. Руставели, Горгиладзе)...",
                                    fontSize = 12.5.sp,
                                    color = Color.White.copy(alpha = 0.5f)
                                )
                            },
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = AtmosphereSunYellow,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            searchQuery = ""
                                            searchResults = emptyList()
                                        },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Очистить", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                                    }
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF00E5FF),
                                unfocusedBorderColor = Color(0xFF1E3A5A),
                                cursorColor = Color(0xFF00E5FF),
                                focusedContainerColor = Color(0xFF061322),
                                unfocusedContainerColor = Color(0xFF061322)
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("address_search_input")
                        )

                        // Quick street suggestions when search query is short
                        if (searchQuery.length < 2) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Популярные улицы:", fontSize = 11.sp, color = Color(0xFF81D4FA), fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val popularStreets = listOf(
                                    "ул. Руставели",
                                    "Батумский бульвар",
                                    "пр. Мемеда Абашидзе",
                                    "пр. Ильи Чавчавадзе",
                                    "ул. Зураба Горгиладзе",
                                    "ул. Шерифа Химшиашвили",
                                    "ул. Пиросмани",
                                    "ул. Пушкина"
                                )
                                popularStreets.forEach { street ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFF132B45),
                                        border = BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.35f)),
                                        modifier = Modifier.clickable {
                                            searchQuery = street
                                        }
                                    ) {
                                        Text(
                                            text = street,
                                            fontSize = 11.5.sp,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (isSearchingPlaces) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Color(0xFF00E5FF))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text("Поиск адресов...", fontSize = 12.sp, color = Color(0xFF00E5FF))
                            }
                        } else if (searchResults.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(
                                color = Color(0xFF1B2B3E),
                                thickness = 1.dp,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 240.dp)
                            ) {
                                items(searchResults) { result ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color.Transparent,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                isSearchBarOpen = false
                                                mapView.controller.animateTo(GeoPoint(result.lat, result.lon))
                                                mapView.controller.setZoom(16.5)
                                                selectMapPoint(result.lat, result.lon)
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp, horizontal = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                Text(text = "📍", fontSize = 16.sp)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column {
                                                    Text(
                                                        text = result.title,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = AtmosphereSunYellow,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = result.subtitle,
                                                        fontSize = 10.5.sp,
                                                        color = Color.White.copy(alpha = 0.65f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            result.formattedDistance?.let { dist ->
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = Color(0xFF0C2740),
                                                    border = BorderStroke(1.dp, Color(0xFF1B426B))
                                                ) {
                                                    Text(
                                                        text = dist,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF00E5FF),
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Tapped Saved Spot Detail Card (Centered)
        selectedSpotDetail?.let { spot ->
            val userLat = userLocation?.latitude ?: latitude
            val userLon = userLocation?.longitude ?: longitude
            val distResults = FloatArray(1)
            Location.distanceBetween(userLat, userLon, spot.latitude, spot.longitude, distResults)
            val directDist = distResults[0].toDouble()

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                SpotDetailFloatingCard(
                    spot = spot,
                    distanceMeters = directDist,
                    onNavigate = {
                        navigateToSavedSpot(spot.latitude, spot.longitude, spot.name)
                    },
                    onDelete = {
                        spotToDelete = spot
                    },
                    onClose = { selectedSpotDetail = null },
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .widthIn(max = 500.dp)
                )
            }
        }

    }

    // =========================================================================
    // DIALOGS
    // =========================================================================



    // 1. Save Spot Dialog
    if (isSaveSpotDialogOpen) {
        val saveLat = userLocation?.latitude ?: latitude
        val saveLon = userLocation?.longitude ?: longitude
        val shore = remember(saveLat, saveLon) {
            FishingNavigationEngine.calculateDistanceToCoast(saveLat, saveLon)
        }
        val depth = remember(saveLat, saveLon, shore.distanceMeters) {
            FishingNavigationEngine.estimateWaterDepth(saveLat, saveLon, shore.distanceMeters)
        }

        SaveMarineSpotDialog(
            latitude = saveLat,
            longitude = saveLon,
            userLat = userLocation?.latitude ?: latitude,
            userLon = userLocation?.longitude ?: longitude,
            savedSpots = savedSpots,
            depthMeters = depth,
            distanceToCoastMeters = shore.distanceMeters,
            onDismiss = { isSaveSpotDialogOpen = false },
            onSaveSpot = { spot ->
                scope.launch {
                    repository.saveSpot(spot)
                    isSaveSpotDialogOpen = false
                    mapView.controller.animateTo(GeoPoint(spot.latitude, spot.longitude))
                }
            },
            onNavigateToSpot = { spot ->
                routeEndPoint = GeoPoint(spot.latitude, spot.longitude)
                routeEndName = spot.name
                mapView.controller.animateTo(GeoPoint(spot.latitude, spot.longitude))
                isSaveSpotDialogOpen = false
            }
        )
    }

    // 3. My Places Dialog (Shows actual road distance, walking/driving ETA, and 1-tap route)
    if (isMyPlacesSheetOpen) {
        val userLat = userLocation?.latitude ?: latitude
        val userLon = userLocation?.longitude ?: longitude

        MyPlacesDialog(
            spots = savedSpots,
            userLat = userLat,
            userLon = userLon,
            onDismiss = { isMyPlacesSheetOpen = false },
            onSelectOnMap = { spot ->
                navigateToSavedSpot(spot.latitude, spot.longitude, spot.name)
            },
            onBuildRoute = { spot ->
                navigateToSavedSpot(spot.latitude, spot.longitude, spot.name)
            },
            onDeleteSpot = { spot ->
                scope.launch {
                    repository.deleteSpot(spot)
                    if (selectedSpotDetail?.id == spot.id) selectedSpotDetail = null
                    if (routeEndPoint?.latitude == spot.latitude && routeEndPoint?.longitude == spot.longitude) {
                        routeEndPoint = null
                        activeRouteResult = null
                    }
                }
            }
        )
    }

    // 4. Route A ➔ B Planner Dialog
    if (isRouteABDialogOpen) {
        RoutePlannerDialog(
            userLat = userLocation?.latitude ?: latitude,
            userLon = userLocation?.longitude ?: longitude,
            savedSpots = savedSpots,
            currentStartName = routeStartName,
            currentEndName = routeEndName,
            onDismiss = { isRouteABDialogOpen = false },
            onApplyRoute = { startPt, startLabel, endPt, endLabel ->
                routeStartPoint = startPt
                routeStartName = startLabel
                routeEndPoint = endPt
                routeEndName = endLabel
                isRouteABDialogOpen = false
                mapView.controller.animateTo(endPt)
            }
        )
    }

    // 4. Delete Confirmation Dialog
    spotToDelete?.let { spot ->
        AlertDialog(
            onDismissRequest = { spotToDelete = null },
            title = { Text(text = "Удалить точку?", fontWeight = FontWeight.Bold, color = Color.White) },
            text = {
                Text(
                    text = "Вы уверены, что хотите удалить сохранённое место «${spot.name}»?",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            repository.deleteSpot(spot)
                            if (selectedSpotDetail?.id == spot.id) selectedSpotDetail = null
                            if (routeEndPoint?.latitude == spot.latitude && routeEndPoint?.longitude == spot.longitude) {
                                routeEndPoint = null
                                activeRouteResult = null
                            }
                            spotToDelete = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF3D00))
                ) {
                    Text("Удалить", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { spotToDelete = null }) {
                    Text("Отмена", color = OceanTeal)
                }
            },
            containerColor = Color(0xFF0A1628)
        )
    }

    // 15. Модальное окно: Экстренное SOS SMS со спутниковыми координатами
    if (isEmergencySmsDialogOpen) {
        EmergencySmsDialog(
            initialLat = latitude,
            initialLon = longitude,
            initialUserLocation = userLocation,
            locationName = locationName,
            defaultEmergencyNumber = sosEmergencyNumber,
            onDismiss = { isEmergencySmsDialogOpen = false }
        )
    }
}

// =============================================================================
// SPOT DETAIL FLOATING CARD
// =============================================================================

@Composable
private fun SpotDetailFloatingCard(
    spot: SavedFishingSpot,
    distanceMeters: Double,
    onNavigate: () -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF091422)),
        border = BorderStroke(1.5.dp, OceanTeal),
        elevation = CardDefaults.cardElevation(10.dp),
        modifier = modifier.testTag("spot_detail_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "📍", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = spot.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = spot.notes.ifEmpty { "Сохранённое место" },
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.7f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFF050B13),
                border = BorderStroke(1.dp, Color(0xFF1B2B3E)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Расстояние:", fontSize = 9.sp, color = Color.White.copy(alpha = 0.6f))
                        Text(
                            text = MarineRoutingEngine.formatDistanceExact(distanceMeters),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = AtmosphereSunYellow
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "Глубина / Координаты:", fontSize = 9.sp, color = Color.White.copy(alpha = 0.6f))
                        Text(
                            text = "%.1f м • %.4f, %.4f".format(Locale.US, spot.depthMeters, spot.latitude, spot.longitude),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = OceanTeal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onNavigate,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(38.dp)
                ) {
                    Icon(Icons.Default.DirectionsWalk, contentDescription = null, tint = Color(0xFF04101E), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ПОЙТИ", fontSize = 12.sp, fontWeight = FontWeight.Black, color = Color(0xFF04101E))
                }

                Button(
                    onClick = onDelete,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("УДАЛИТЬ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

// =============================================================================
// MY PLACES DIALOG (List of saved spots with road distance, time, and 1-tap route)
// =============================================================================

@Composable
private fun MyPlacesDialog(
    spots: List<SavedFishingSpot>,
    userLat: Double,
    userLon: Double,
    onDismiss: () -> Unit,
    onSelectOnMap: (SavedFishingSpot) -> Unit,
    onBuildRoute: (SavedFishingSpot) -> Unit,
    onDeleteSpot: (SavedFishingSpot) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "📍", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Мои сохранённые места (${spots.size})",
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    fontSize = 16.sp
                )
            }
        },
        text = {
            if (spots.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "📌", fontSize = 32.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "У вас пока нет сохранённых мест.\nНажмите «Сохранить место» на карте!",
                            color = Color.White.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(spots) { spot ->
                        val distResults = FloatArray(1)
                        Location.distanceBetween(userLat, userLon, spot.latitude, spot.longitude, distResults)
                        val distMeters = distResults[0].toDouble()
                        val walkMin = (distMeters / (4.5 / 3.6) / 60.0).toInt().coerceAtLeast(1)
                        val driveMin = (distMeters / (35.0 / 3.6) / 60.0).toInt().coerceAtLeast(1)

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF07111E),
                            border = BorderStroke(1.dp, Color(0xFF1B2B3E)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onBuildRoute(spot) }
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = spot.name,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "${MarineRoutingEngine.formatDistanceExact(distMeters)} • 🚶 ~$walkMin мин • 🚗 ~$driveMin мин",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AtmosphereSunYellow
                                        )
                                    }

                                    IconButton(
                                        onClick = { onDeleteSpot(spot) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = Color(0xFFFF5252), modifier = Modifier.size(16.dp))
                                    }
                                }

                                if (spot.notes.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = spot.notes,
                                        fontSize = 10.sp,
                                        color = Color.White.copy(alpha = 0.65f)
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Button(
                                    onClick = { onBuildRoute(spot) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DirectionsWalk,
                                        contentDescription = null,
                                        tint = Color(0xFF04101E),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Пойти",
                                        fontSize = 12.5.sp,
                                        color = Color(0xFF04101E),
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрыть", color = OceanTeal, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = Color(0xFF0A1628)
    )
}

// =============================================================================
// SAVE SPOT DIALOG (With Geocoded Address, Route Distance & Nearest Saved Spots)
// =============================================================================

@Composable
private fun SaveMarineSpotDialog(
    latitude: Double,
    longitude: Double,
    userLat: Double,
    userLon: Double,
    savedSpots: List<SavedFishingSpot>,
    depthMeters: Double,
    distanceToCoastMeters: Double,
    onDismiss: () -> Unit,
    onSaveSpot: (SavedFishingSpot) -> Unit,
    onNavigateToSpot: (SavedFishingSpot) -> Unit
) {
    val context = LocalContext.current
    var isLargeMapPickerOpen by remember { mutableStateOf(false) }
    var currentPickLat by remember { mutableDoubleStateOf(latitude) }
    var currentPickLon by remember { mutableDoubleStateOf(longitude) }
    var spotName by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var resolvedAddressInfo by remember { mutableStateOf<ResolvedLocationInfo?>(null) }
    var isLoadingAddress by remember { mutableStateOf(true) }
    var routeResultFromUser by remember { mutableStateOf<RouteResult?>(null) }

    if (isLargeMapPickerOpen) {
        LargeMapPickerDialog(
            initialLat = currentPickLat,
            initialLon = currentPickLon,
            userLat = userLat,
            userLon = userLon,
            onConfirm = { pickedLat, pickedLon ->
                currentPickLat = pickedLat
                currentPickLon = pickedLon
                isLargeMapPickerOpen = false
            },
            onDismiss = { isLargeMapPickerOpen = false }
        )
    }

    val liveShore = remember(currentPickLat, currentPickLon) {
        FishingNavigationEngine.calculateDistanceToCoast(currentPickLat, currentPickLon)
    }
    val liveDepth = remember(currentPickLat, currentPickLon, liveShore.distanceMeters) {
        FishingNavigationEngine.estimateWaterDepth(currentPickLat, currentPickLon, liveShore.distanceMeters)
    }

    // Reverse geocode and calculate distance from user whenever coordinates change
    LaunchedEffect(currentPickLat, currentPickLon) {
        isLoadingAddress = true
        val resolved = MarineRoutingEngine.resolveLocationAddress(currentPickLat, currentPickLon)
        resolvedAddressInfo = resolved
        if (spotName.isBlank() || spotName.startsWith("Точка") || spotName.startsWith("Координаты")) {
            spotName = resolved.title
        }
        isLoadingAddress = false

        // Calculate route from user to this spot
        try {
            val route = MarineRoutingEngine.getRouteBetweenPoints(userLat, userLon, currentPickLat, currentPickLon)
            routeResultFromUser = route
        } catch (e: Exception) {
            // ignore
        }
    }

    val nearestSavedSpots = remember(currentPickLat, currentPickLon, savedSpots) {
        MarineRoutingEngine.findNearestSavedSpots(currentPickLat, currentPickLon, savedSpots, limit = 3)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "📌", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Сохранить место", fontWeight = FontWeight.Black, color = Color.White, fontSize = 16.sp)
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1. Mode Selector (GPS Location vs Select on Map)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF07111E), RoundedCornerShape(12.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    currentPickLat = userLat
                                    currentPickLon = userLon
                                },
                            color = if (currentPickLat == userLat && currentPickLon == userLon) OceanTeal else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "📍 Моя позиция",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (currentPickLat == userLat && currentPickLon == userLon) Color(0xFF0A1628) else Color.White.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { isLargeMapPickerOpen = true },
                            color = if (currentPickLat != userLat || currentPickLon != userLon) OceanTeal else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "🗺️ Выбрать на карте",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (currentPickLat != userLat || currentPickLon != userLon) Color(0xFF0A1628) else Color.White.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }

                // 2. Open Large Map Button
                item {
                    Button(
                        onClick = { isLargeMapPickerOpen = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                            .testTag("open_large_map_picker_btn")
                    ) {
                        Icon(
                            Icons.Default.Map,
                            contentDescription = null,
                            tint = Color(0xFF07111E),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Открыть большую карту для выбора",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF07111E)
                        )
                    }
                }

                // 3. Spot Name Input
                item {
                    OutlinedTextField(
                        value = spotName,
                        onValueChange = { spotName = it },
                        label = { Text("Название точки") },
                        placeholder = { Text(if (isLoadingAddress) "Определение адреса..." else "Введите название") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OceanTeal,
                            unfocusedBorderColor = Color(0xFF1B2B3E),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // 4. Resolved Address / Sea Location Card
                item {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF07111E),
                        border = BorderStroke(1.dp, OceanTeal.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(text = if (resolvedAddressInfo?.isSeaArea == true) "🌊" else "📍", fontSize = 13.sp)
                                Text(
                                    text = if (resolvedAddressInfo?.isSeaArea == true) "МОРСКАЯ АКВАТОРИЯ" else "АДРЕС И ЛОКАЦИЯ",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OceanTeal
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = resolvedAddressInfo?.fullAddress ?: if (isLoadingAddress) "Определение адреса и акватории..." else "Координаты: %.5f, %.5f".format(Locale.US, currentPickLat, currentPickLon),
                                fontSize = 11.sp,
                                color = Color.White,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }

                // 5. Route & Distance from User
                item {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF07111E),
                        border = BorderStroke(1.dp, Color(0xFF1B2B3E)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(text = "🛣️", fontSize = 13.sp)
                                Text(
                                    text = "МАРШРУТ И РАССТОЯНИЕ ОТ ВАС",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AtmosphereSunYellow
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))

                            val distResults = FloatArray(1)
                            Location.distanceBetween(userLat, userLon, currentPickLat, currentPickLon, distResults)
                            val directDist = distResults[0].toDouble()
                            val distText = routeResultFromUser?.formattedDistance ?: MarineRoutingEngine.formatDistanceExact(directDist)
                            val timeWalk = routeResultFromUser?.walkingTimeFormatted ?: "пешком"
                            val timeDrive = routeResultFromUser?.drivingTimeFormatted ?: "авто/катер"

                            Text(
                                text = "Расстояние: $distText • ~$timeWalk пешком / ~$timeDrive на авто/катере",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "Глубина: ~%.1f м • До берега: %s".format(
                                    Locale.US, liveDepth,
                                    MarineRoutingEngine.formatDistanceExact(liveShore.distanceMeters)
                                ),
                                fontSize = 10.sp,
                                color = OceanTeal
                            )
                        }
                    }
                }

                // 6. Notes input
                item {
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Заметки (снасти, глубина, клев)") },
                        maxLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OceanTeal,
                            unfocusedBorderColor = Color(0xFF1B2B3E),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // 7. Nearest Previously Saved Spots List
                if (nearestSavedSpots.isNotEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF061220),
                            border = BorderStroke(1.dp, Color(0xFF1B2B3E)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(text = "⚓", fontSize = 13.sp)
                                    Text(
                                        text = "БЛИЖАЙШИЕ СОХРАНЁННЫЕ МЕСТА РЯДОМ",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF80D8FF)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))

                                nearestSavedSpots.forEach { (nearbySpot, distMeters) ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = nearbySpot.name,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                            Text(
                                                text = "В ${MarineRoutingEngine.formatDistanceExact(distMeters)} отсюда • ${nearbySpot.notes.ifEmpty { "Глубина ~${nearbySpot.depthMeters}м" }}",
                                                fontSize = 10.sp,
                                                color = Color.White.copy(alpha = 0.7f)
                                            )
                                        }

                                        TextButton(
                                            onClick = { onNavigateToSpot(nearbySpot) }
                                        ) {
                                            Text("Маршрут", fontSize = 10.sp, color = AtmosphereSunYellow, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalName = spotName.ifBlank { resolvedAddressInfo?.title ?: "Точка на карте" }
                    val spot = SavedFishingSpot(
                        name = finalName,
                        latitude = currentPickLat,
                        longitude = currentPickLon,
                        depthMeters = liveDepth,
                        distanceToShoreMeters = liveShore.distanceMeters,
                        weatherDesc = "Ясно",
                        tempC = 22.0,
                        windSpeedKmh = 10.0,
                        waveHeightM = 0.4,
                        fishSpecies = "Морская рыба",
                        notes = notes
                    )
                    onSaveSpot(spot)
                },
                colors = ButtonDefaults.buttonColors(containerColor = OceanTeal)
            ) {
                Text("Сохранить", color = Color(0xFF0A1628), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = Color.White.copy(alpha = 0.7f))
            }
        },
        containerColor = Color(0xFF0A1628)
    )
}

// =============================================================================
// ROUTE A ➔ B PLANNER DIALOG
// =============================================================================

@Composable
private fun RoutePlannerDialog(
    userLat: Double,
    userLon: Double,
    savedSpots: List<SavedFishingSpot>,
    currentStartName: String,
    currentEndName: String?,
    onDismiss: () -> Unit,
    onApplyRoute: (GeoPoint, String, GeoPoint, String) -> Unit
) {
    var selectedEndSpot by remember { mutableStateOf<SavedFishingSpot?>(savedSpots.firstOrNull()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "🛣️", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Маршрут от А до Б", fontWeight = FontWeight.Black, color = Color.White, fontSize = 16.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Выберите точку назначения Б. Маршрут будет проложен по реальным улицам и дорогам с кратчайшим расстоянием и временем.",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF07111E),
                    border = BorderStroke(1.dp, Color(0xFF1B2B3E)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(text = "Точка А (Старт):", fontSize = 10.sp, color = OceanTeal, fontWeight = FontWeight.Bold)
                        Text(text = "🟢 $currentStartName (Ваше положение)", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                Text(text = "Выберите Точку Б из сохранённых мест:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AtmosphereSunYellow)

                if (savedSpots.isEmpty()) {
                    Text(
                        text = "Сохранённых мест нет. Вы также можете зажать любую точку на карте, чтобы поставить точку назначения!",
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(savedSpots) { spot ->
                            val isSelected = selectedEndSpot?.id == spot.id
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { selectedEndSpot = spot },
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) OceanTeal.copy(alpha = 0.2f) else Color(0xFF07111E),
                                border = BorderStroke(1.dp, if (isSelected) OceanTeal else Color(0xFF1B2B3E))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "📍", fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = spot.name,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) OceanTeal else Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    selectedEndSpot?.let { spot ->
                        onApplyRoute(
                            GeoPoint(userLat, userLon),
                            "Мое местоположение",
                            GeoPoint(spot.latitude, spot.longitude),
                            spot.name
                        )
                    }
                },
                enabled = selectedEndSpot != null,
                colors = ButtonDefaults.buttonColors(containerColor = OceanTeal)
            ) {
                Text("Проложить маршрут", color = Color(0xFF0A1628), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = Color.White.copy(alpha = 0.7f))
            }
        },
        containerColor = Color(0xFF0A1628)
    )
}

// =============================================================================
// ICONS GENERATION HELPERS
// =============================================================================

private fun createSavedSpotMarkerIcon(context: Context, name: String): BitmapDrawable {
    val width = 48
    val height = 54
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)

    val pinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(0, 229, 255)
        style = Paint.Style.FILL
    }
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(10, 22, 40)
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(255, 179, 0)
        style = Paint.Style.FILL
    }

    val path = AndroidPath().apply {
        moveTo(width / 2f, height.toFloat() - 4f)
        lineTo(width - 8f, height / 2f)
        arcTo(8f, 4f, width - 8f, height - 12f, 0f, -180f, false)
        close()
    }

    canvas.drawPath(path, pinPaint)
    canvas.drawPath(path, borderPaint)
    canvas.drawCircle(width / 2f, (height - 12f) / 2f + 4f, 6f, centerPaint)

    return BitmapDrawable(context.resources, bitmap)
}

private fun createDestinationPointBIcon(
    context: Context,
    distanceText: String? = null,
    streetText: String? = null
): BitmapDrawable {
    val pinWidth = 44
    val pinHeight = 52

    if (distanceText.isNullOrEmpty() && streetText.isNullOrEmpty()) {
        val bitmap = Bitmap.createBitmap(pinWidth, pinHeight, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bitmap)

        val pinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(255, 171, 0)
            style = Paint.Style.FILL
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(10, 22, 40)
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        val path = AndroidPath().apply {
            moveTo(pinWidth / 2f, pinHeight.toFloat() - 4f)
            lineTo(pinWidth - 6f, pinHeight / 2f)
            arcTo(6f, 4f, pinWidth - 6f, pinHeight - 10f, 0f, -180f, false)
            close()
        }
        canvas.drawPath(path, pinPaint)
        canvas.drawPath(path, borderPaint)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(10, 22, 40)
            textSize = 18f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Б", pinWidth / 2f, 24f, textPaint)

        return BitmapDrawable(context.resources, bitmap)
    }

    // When distance or street is provided: Draw prominent info badge on Point B
    val cleanDist = distanceText ?: ""
    val cleanStreet = (streetText ?: "").take(22)
    val labelText = if (cleanStreet.isNotEmpty()) "Б: $cleanDist • $cleanStreet" else "Б: $cleanDist"

    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textSize = 21f
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }
    val textWidth = textPaint.measureText(labelText)
    val badgeWidth = (textWidth + 28f).toInt().coerceAtLeast(120)
    val badgeHeight = 32
    val totalHeight = pinHeight + badgeHeight + 6
    val totalWidth = badgeWidth.coerceAtLeast(pinWidth)

    val bitmap = Bitmap.createBitmap(totalWidth, totalHeight, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)

    val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(235, 7, 18, 34)
        style = Paint.Style.FILL
    }
    val badgeBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(255, 171, 0)
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }
    val badgeRect = android.graphics.RectF(3f, 3f, (totalWidth - 3).toFloat(), badgeHeight.toFloat())
    canvas.drawRoundRect(badgeRect, 16f, 16f, badgePaint)
    canvas.drawRoundRect(badgeRect, 16f, 16f, badgeBorderPaint)

    canvas.drawText(labelText, totalWidth / 2f, 23f, textPaint)

    // Draw pin below badge
    val pinOffsetX = (totalWidth - pinWidth) / 2f
    val pinOffsetY = badgeHeight.toFloat() + 2f

    val pinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(255, 171, 0)
        style = Paint.Style.FILL
    }
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(10, 22, 40)
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    val path = AndroidPath().apply {
        moveTo(pinOffsetX + pinWidth / 2f, pinOffsetY + pinHeight.toFloat() - 4f)
        lineTo(pinOffsetX + pinWidth - 6f, pinOffsetY + pinHeight / 2f)
        arcTo(pinOffsetX + 6f, pinOffsetY + 4f, pinOffsetX + pinWidth - 6f, pinOffsetY + pinHeight - 10f, 0f, -180f, false)
        close()
    }
    canvas.drawPath(path, pinPaint)
    canvas.drawPath(path, borderPaint)

    val pinTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(10, 22, 40)
        textSize = 18f
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText("Б", pinOffsetX + pinWidth / 2f, pinOffsetY + 24f, pinTextPaint)

    return BitmapDrawable(context.resources, bitmap)
}

private fun createTargetNavigationArrowIcon(context: Context, headingDegrees: Double): BitmapDrawable {
    val size = 56
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)

    canvas.save()
    canvas.rotate(headingDegrees.toFloat(), size / 2f, size / 2f)

    // Outer radar glow circle
    val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(85, 0, 229, 255)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(size / 2f, size / 2f, 24f, glowPaint)

    // Dark border for contrast on all map tiles
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(4, 14, 26)
        style = Paint.Style.STROKE
        strokeWidth = 3.5f
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }

    // High visibility arrow in bright cyan
    val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(0, 229, 255)
        style = Paint.Style.FILL
    }
    val arrowPath = AndroidPath().apply {
        moveTo(size / 2f, 5f)
        lineTo(size / 2f + 15f, size - 10f)
        lineTo(size / 2f, size - 19f)
        lineTo(size / 2f - 15f, size - 10f)
        close()
    }
    canvas.drawPath(arrowPath, borderPaint)
    canvas.drawPath(arrowPath, arrowPaint)

    // Crisp white accent inner core
    val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(220, 255, 255, 255)
        style = Paint.Style.FILL
    }
    val innerArrow = AndroidPath().apply {
        moveTo(size / 2f, 12f)
        lineTo(size / 2f + 7f, size - 14f)
        lineTo(size / 2f, size - 18f)
        lineTo(size / 2f - 7f, size - 14f)
        close()
    }
    canvas.drawPath(innerArrow, corePaint)

    canvas.restore()
    return BitmapDrawable(context.resources, bitmap)
}

private fun createRouteProgressArrowIcon(context: Context, headingDegrees: Double): BitmapDrawable {
    val size = 32
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)

    canvas.save()
    canvas.rotate(headingDegrees.toFloat(), size / 2f, size / 2f)

    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(230, 4, 12, 22)
        style = Paint.Style.STROKE
        strokeWidth = 2.8f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(0, 220, 255)
        style = Paint.Style.FILL
    }

    val arrowPath = AndroidPath().apply {
        moveTo(size / 2f, 4f)
        lineTo(size / 2f + 9f, size - 8f)
        lineTo(size / 2f, size - 13f)
        lineTo(size / 2f - 9f, size - 8f)
        close()
    }

    canvas.drawPath(arrowPath, borderPaint)
    canvas.drawPath(arrowPath, arrowPaint)

    canvas.restore()
    return BitmapDrawable(context.resources, bitmap)
}

private fun createDirectionArrowIcon(context: Context, headingDegrees: Double): BitmapDrawable {
    val size = 26
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)

    canvas.save()
    canvas.rotate(headingDegrees.toFloat(), size / 2f, size / 2f)

    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(220, 7, 14, 24)
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }
    val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(0, 229, 255)
        style = Paint.Style.FILL
    }
    val arrowPath = AndroidPath().apply {
        moveTo(size / 2f, 3f)
        lineTo(size / 2f + 7f, size / 2f + 7f)
        lineTo(size / 2f, size / 2f + 3f)
        lineTo(size / 2f - 7f, size / 2f + 7f)
        close()
    }
    canvas.drawPath(arrowPath, arrowPaint)
    canvas.drawPath(arrowPath, borderPaint)

    canvas.restore()
    return BitmapDrawable(context.resources, bitmap)
}

private fun createUserGpsHeadingIcon(context: Context, headingDegrees: Double): BitmapDrawable {
    val size = 56
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    val cx = size / 2f
    val cy = size / 2f

    val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(70, 0, 229, 255)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, 24f, haloPaint)

    val outerCirclePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(255, 255, 255)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, 14f, outerCirclePaint)

    val innerCirclePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(0, 184, 212)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, 10f, innerCirclePaint)

    return BitmapDrawable(context.resources, bitmap)
}

private fun createWaveMarkerIcon(
    context: Context,
    waveDirection: Double,
    waveHeight: Double
): BitmapDrawable {
    val size = 72
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    val cx = size / 2f
    val cy = size / 2f
    val radius = 30f

    // 1. Soft shadow / outer glow
    val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(90, 0, 0, 0)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy + 2f, radius + 2f, glowPaint)

    // 2. Base circle color depending on sea wave height:
    // Green for small (< 0.7m), Orange/Amber for medium (0.7 - 1.49m), Red for big (>= 1.5m)
    val baseColor = when {
        waveHeight >= 1.5 -> android.graphics.Color.rgb(255, 23, 68)   // Красный - большие
        waveHeight >= 0.7 -> android.graphics.Color.rgb(255, 152, 0)  // Оранжевый/янтарный - средний
        else -> android.graphics.Color.rgb(0, 230, 118)               // Зелёный кругляшок - маленькие
    }

    val basePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = baseColor
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, radius, basePaint)

    // 3. Thick white border for high contrast
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 3.2f
    }
    canvas.drawCircle(cx, cy, radius, strokePaint)

    // 4. Direction arrow pointing towards wave travel
    canvas.save()
    canvas.rotate(waveDirection.toFloat(), cx, cy)
    val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(220, 255, 255, 255)
        style = Paint.Style.FILL
    }
    val arrowPath = AndroidPath().apply {
        moveTo(cx, cy - radius + 5f)
        lineTo(cx + 6f, cy - radius + 15f)
        lineTo(cx - 6f, cy - radius + 15f)
        close()
    }
    canvas.drawPath(arrowPath, arrowPaint)
    canvas.restore()

    // 5. Wave height text in the center
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textSize = if (waveHeight >= 10.0) 14f else 16f
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
        setShadowLayer(3f, 0f, 1f, android.graphics.Color.argb(180, 0, 0, 0))
    }
    val waveText = String.format(java.util.Locale.US, "%.1fм", waveHeight)
    canvas.drawText(waveText, cx, cy + 6f, textPaint)

    return BitmapDrawable(context.resources, bitmap)
}

private fun createUserGpsIcon(context: Context): BitmapDrawable {
    val size = 44
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    val cx = size / 2f
    val cy = size / 2f

    val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(60, 0, 229, 255)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, 20f, haloPaint)

    val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(0, 184, 212)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, 11f, circlePaint)

    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }
    canvas.drawCircle(cx, cy, 11f, strokePaint)

    return BitmapDrawable(context.resources, bitmap)
}

private fun createCloudEpicenterMarkerIcon(context: Context): BitmapDrawable {
    val size = 58
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    val cx = size / 2f
    val cy = size / 2f

    // Outer radar ring
    val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(90, 0, 230, 118)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, 26f, outerPaint)

    // Inner bright orange/amber core
    val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(255, 152, 0)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, 14f, corePaint)

    // White rim
    val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    canvas.drawCircle(cx, cy, 14f, rimPaint)

    return BitmapDrawable(context.resources, bitmap)
}

private fun createCoastlineShoreMarkerIcon(context: Context, distanceText: String): BitmapDrawable {
    val pinWidth = 46
    val pinHeight = 52
    val labelText = "БЕРЕГ • $distanceText"

    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textSize = 20f
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }
    val textWidth = textPaint.measureText(labelText)
    val badgeWidth = (textWidth + 26f).toInt().coerceAtLeast(110)
    val badgeHeight = 30
    val totalHeight = pinHeight + badgeHeight + 4
    val totalWidth = badgeWidth.coerceAtLeast(pinWidth)

    val bitmap = Bitmap.createBitmap(totalWidth, totalHeight, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)

    // Background pill badge
    val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(240, 10, 36, 26) // Deep coastal emerald
        style = Paint.Style.FILL
    }
    val badgeBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(0, 230, 118) // Bright emerald
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }
    val badgeRect = android.graphics.RectF(2f, 2f, (totalWidth - 2).toFloat(), badgeHeight.toFloat())
    canvas.drawRoundRect(badgeRect, 15f, 15f, badgePaint)
    canvas.drawRoundRect(badgeRect, 15f, 15f, badgeBorderPaint)
    canvas.drawText(labelText, totalWidth / 2f, 21.5f, textPaint)

    // Shore pin below badge
    val pinOffsetX = (totalWidth - pinWidth) / 2f
    val pinOffsetY = badgeHeight.toFloat() + 2f

    val pinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(0, 230, 118)
        style = Paint.Style.FILL
    }
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(6, 24, 16)
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    val path = AndroidPath().apply {
        moveTo(pinOffsetX + pinWidth / 2f, pinOffsetY + pinHeight.toFloat() - 4f)
        lineTo(pinOffsetX + pinWidth - 6f, pinOffsetY + pinHeight / 2f)
        arcTo(pinOffsetX + 6f, pinOffsetY + 4f, pinOffsetX + pinWidth - 6f, pinOffsetY + pinHeight - 10f, 0f, -180f, false)
        close()
    }
    canvas.drawPath(path, pinPaint)
    canvas.drawPath(path, borderPaint)

    val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(6, 24, 16)
        textSize = 17f
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText("🏖️", totalWidth / 2f, pinOffsetY + 24f, innerPaint)

    return BitmapDrawable(context.resources, bitmap)
}

private fun createDistanceBadgeIcon(context: Context, text: String): BitmapDrawable {
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textSize = 18f
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }
    val textWidth = textPaint.measureText(text)
    val width = (textWidth + 24f).toInt().coerceAtLeast(80)
    val height = 28

    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)

    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(225, 4, 18, 30)
        style = Paint.Style.FILL
    }
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(0, 230, 118)
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    val rect = android.graphics.RectF(2f, 2f, (width - 2).toFloat(), (height - 2).toFloat())
    canvas.drawRoundRect(rect, 14f, 14f, bgPaint)
    canvas.drawRoundRect(rect, 14f, 14f, borderPaint)
    canvas.drawText(text, width / 2f, 20f, textPaint)

    return BitmapDrawable(context.resources, bitmap)
}

private fun createMarineSeaPointIcon(
    context: Context,
    distanceText: String? = null,
    coastDistText: String? = null,
    waveHeight: Double? = null
): BitmapDrawable {
    val pinWidth = 52
    val pinHeight = 60
    val waveH = waveHeight ?: 0.5
    val waveColor = when {
        waveH >= 1.5 -> android.graphics.Color.rgb(255, 23, 68)   // Красный - большие
        waveH >= 0.7 -> android.graphics.Color.rgb(255, 152, 0)  // Оранжевый - средний
        else -> android.graphics.Color.rgb(0, 230, 118)          // Зелёный - маленькие
    }

    val labelText = if (waveHeight != null && waveHeight > 0.0) {
        val hStr = String.format(java.util.Locale.US, "%.1fм", waveHeight)
        if (!coastDistText.isNullOrEmpty()) "🌊 Волна: $hStr • До берега: $coastDistText"
        else "🌊 Волна: $hStr • Море"
    } else if (!coastDistText.isNullOrEmpty()) {
        "🌊 МОРЕ • До берега: $coastDistText"
    } else if (!distanceText.isNullOrEmpty()) {
        "🌊 МОРЕ • $distanceText"
    } else {
        "🌊 МОРСКАЯ ТОЧКА"
    }

    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textSize = 20f
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }
    val textWidth = textPaint.measureText(labelText)
    val badgeWidth = (textWidth + 28f).toInt().coerceAtLeast(130)
    val badgeHeight = 34
    val totalHeight = pinHeight + badgeHeight + 6
    val totalWidth = badgeWidth.coerceAtLeast(pinWidth)

    val bitmap = Bitmap.createBitmap(totalWidth, totalHeight, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)

    // Pill badge with wave-coded border
    val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(245, 5, 22, 40)
        style = Paint.Style.FILL
    }
    val badgeBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = waveColor
        style = Paint.Style.STROKE
        strokeWidth = 2.8f
    }
    val badgeRect = android.graphics.RectF(2f, 2f, (totalWidth - 2).toFloat(), badgeHeight.toFloat())
    canvas.drawRoundRect(badgeRect, 16f, 16f, badgePaint)
    canvas.drawRoundRect(badgeRect, 16f, 16f, badgeBorderPaint)
    canvas.drawText(labelText, totalWidth / 2f, 24f, textPaint)

    // Sea marker pin below badge
    val pinOffsetX = (totalWidth - pinWidth) / 2f
    val pinOffsetY = badgeHeight.toFloat() + 3f
    val pinCenterX = totalWidth / 2f

    val pinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = waveColor
        style = Paint.Style.FILL
    }
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    val path = AndroidPath().apply {
        moveTo(pinCenterX, pinOffsetY + pinHeight.toFloat() - 2f)
        lineTo(pinOffsetX + pinWidth - 4f, pinOffsetY + pinHeight / 2f)
        arcTo(pinOffsetX + 4f, pinOffsetY + 2f, pinOffsetX + pinWidth - 4f, pinOffsetY + pinHeight - 8f, 0f, -180f, false)
        close()
    }
    canvas.drawPath(path, pinPaint)
    canvas.drawPath(path, borderPaint)

    // Colored wave circle inside pin head
    val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(230, 4, 18, 34)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(pinCenterX, pinOffsetY + 21f, 15f, circlePaint)

    val pinTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = waveColor
        textSize = 14f
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }
    val waveShortStr = String.format(java.util.Locale.US, "%.1f", waveH)
    canvas.drawText(waveShortStr, pinCenterX, pinOffsetY + 26f, pinTextPaint)

    return BitmapDrawable(context.resources, bitmap)
}

/**
 * Создает маркер "зеленая крыжка" (маленький зеленый кружок со светящимся ободком и подписью зоны)
 * для отображения ареала обитания опасных животных, растений, источников воды и др. на основной карте.
 */
private fun createHabitatGreenCircleMarkerIcon(
    context: Context,
    label: String,
    emoji: String,
    isSelected: Boolean = false
): BitmapDrawable {
    val diameter = if (isSelected) 36 else 28
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textSize = if (isSelected) 16f else 14f
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }
    val cleanLabel = label.take(16)
    val labelWidth = textPaint.measureText(cleanLabel)
    val badgeWidth = (labelWidth + 18f).toInt().coerceAtLeast(diameter + 14)
    val badgeHeight = 22
    val totalWidth = badgeWidth
    val totalHeight = diameter + badgeHeight + 6

    val bitmap = Bitmap.createBitmap(totalWidth, totalHeight, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)

    val cx = totalWidth / 2f
    val circleRadius = diameter / 2f - 3f
    val cy = circleRadius + 3f

    // 1. Внешнее свечение зеленой крыжки
    val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isSelected) android.graphics.Color.argb(140, 0, 255, 136) else android.graphics.Color.argb(90, 0, 230, 118)
        style = Paint.Style.STROKE
        strokeWidth = if (isSelected) 6f else 4f
    }
    canvas.drawCircle(cx, cy, circleRadius + 2.5f, glowPaint)

    // 2. Основное тело зеленой крыжки
    val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isSelected) android.graphics.Color.rgb(0, 255, 136) else android.graphics.Color.rgb(0, 200, 83)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, circleRadius, bodyPaint)

    // 3. Темный контрастный внутренний круг
    val innerCorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(4, 28, 16)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, circleRadius - 3.2f, innerCorePaint)

    // 4. Яркая неоновая точка по центру крыжки
    val centerDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isSelected) android.graphics.Color.WHITE else android.graphics.Color.rgb(105, 240, 174)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, circleRadius - 6.5f, centerDotPaint)

    // 5. Нижний бейдж с названием зоны
    val labelLeft = (totalWidth - labelWidth - 14f) / 2f
    val labelTop = diameter + 3f
    val labelRight = (totalWidth + labelWidth + 14f) / 2f
    val labelBottom = labelTop + badgeHeight
    val labelRect = android.graphics.RectF(labelLeft, labelTop, labelRight, labelBottom)

    val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(230, 4, 25, 15)
        style = Paint.Style.FILL
    }
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isSelected) android.graphics.Color.rgb(0, 255, 136) else android.graphics.Color.rgb(0, 200, 83)
        style = Paint.Style.STROKE
        strokeWidth = 1.6f
    }
    canvas.drawRoundRect(labelRect, 7f, 7f, badgePaint)
    canvas.drawRoundRect(labelRect, 7f, 7f, borderPaint)

    canvas.drawText(cleanLabel, cx, labelTop + 15.5f, textPaint)

    return BitmapDrawable(context.resources, bitmap)
}

private fun createAnchorMarkerIcon(
    context: Context,
    radiusMeters: Float,
    isExceeded: Boolean
): BitmapDrawable {
    val width = 90
    val height = 90
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)

    val cx = width / 2f
    val cy = height / 2f

    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isExceeded) android.graphics.Color.argb(220, 211, 47, 47)
        else android.graphics.Color.argb(220, 0, 150, 136)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, 26f, bgPaint)

    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isExceeded) android.graphics.Color.WHITE else android.graphics.Color.rgb(0, 229, 255)
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }
    canvas.drawCircle(cx, cy, 26f, borderPaint)

    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 26f
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText("⚓", cx, cy + 9f, textPaint)

    return BitmapDrawable(context.resources, bitmap)
}

private fun createHomeBaseMarkerIcon(
    context: Context,
    name: String
): BitmapDrawable {
    val cleanName = name.take(14)
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textSize = 14f
        typeface = android.graphics.Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }
    val textWidth = textPaint.measureText(cleanName)
    val totalWidth = (textWidth + 24f).toInt().coerceAtLeast(80)
    val totalHeight = 72

    val bitmap = Bitmap.createBitmap(totalWidth, totalHeight, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    val cx = totalWidth / 2f

    val pinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(0, 122, 255)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, 22f, 18f, pinPaint)

    val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 18f
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText("🏠", cx, 28f, emojiPaint)

    val badgeRect = android.graphics.RectF(4f, 44f, totalWidth - 4f, 68f)
    val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(230, 4, 18, 36)
        style = Paint.Style.FILL
    }
    val badgeBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(0, 229, 255)
        style = Paint.Style.STROKE
        strokeWidth = 1.5f
    }
    canvas.drawRoundRect(badgeRect, 6f, 6f, badgePaint)
    canvas.drawRoundRect(badgeRect, 6f, 6f, badgeBorder)
    canvas.drawText(cleanName, cx, 61f, textPaint)

    return BitmapDrawable(context.resources, bitmap)
}

private fun createMobRescueMarkerIcon(context: Context): BitmapDrawable {
    val size = 96
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)
    val cx = size / 2f
    val cy = size / 2f

    val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(160, 255, 23, 68)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, 38f, glowPaint)

    val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(255, 23, 68)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(cx, cy, 28f, bodyPaint)

    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 3.5f
    }
    canvas.drawCircle(cx, cy, 28f, borderPaint)

    val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 28f
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText("🛟", cx, cy + 10f, emojiPaint)

    return BitmapDrawable(context.resources, bitmap)
}



