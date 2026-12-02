package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Anchor
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsBoat
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.FishBiome
import com.example.data.model.SavedFishingSpot
import com.example.data.repository.FishingRepository
import com.example.ui.components.MapLayerType
import com.example.ui.components.MarineMapLayers
import com.example.ui.components.EmergencySmsDialog
import com.example.ui.theme.AtmosphereSunYellow
import com.example.ui.theme.OceanTeal
import com.example.ui.viewmodel.MarineUiState
import com.example.util.AlertSeverity
import com.example.util.FishingNavigationEngine
import com.example.util.MarineRoutingEngine
import com.example.util.PrecisionMovementTracker
import com.example.util.SafetyAlert
import com.example.util.ShorelineResult
import com.example.util.SolunarActivity
import com.example.util.TrackPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.Polyline
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen GPS Fishing Map & Marine Navigation for Android.
 * - High-precision anti-jitter movement tracking (accurate for walking and boating without fake 20-50m jumps).
 * - Real street/pedestrian routing to shoreline via OpenStreetMap OSRM.
 * - Marine breadcrumbs & traveled history with directional orientation arrows on map.
 * - Unlimited persistent fishing spots saved in Room DB with distance calculation and delete option.
 * - Full-screen interactive map with translucent Top Speed HUD (Speed, Time, Traveled, Reset).
 * - Floating bottom drawer with Marine Instruments (Depth, Distance to Shore, Compass, Anchor, Sea History, Solunar).
 */
@Composable
fun FishingScreen(
    uiState: MarineUiState,
    initialBiome: FishBiome? = null,
    onSelectSpotOnMap: () -> Unit = {},
    onTrigger10DayFishingAlert: () -> Unit = {},
    onTriggerDayFishingReminder: (Int) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repository = remember { FishingRepository(context) }

    // High Precision GPS & Movement Tracker (handles anti-jitter, smooth speed, and direction arrows)
    val movementTracker = remember { PrecisionMovementTracker() }

    // Collect all saved spots from Room Database
    val savedSpots by repository.savedSpotsFlow.collectAsState(initial = emptyList())

    // --- Live GPS state & Odometer ---
    var currentLatitude by remember { mutableDoubleStateOf(uiState.userGpsLocation?.latitude ?: uiState.selectedLatitude) }
    var currentLongitude by remember { mutableDoubleStateOf(uiState.userGpsLocation?.longitude ?: uiState.selectedLongitude) }
    var currentSpeedKmh by remember { mutableDoubleStateOf(0.0) }
    var currentBearing by remember { mutableDoubleStateOf(0.0) }
    var isGpsSignalActive by remember { mutableStateOf(uiState.userGpsLocation != null) }
    var gpsAccuracyMeters by remember { mutableDoubleStateOf(uiState.userGpsLocation?.accuracy?.toDouble() ?: 6.0) }
    var isEmergencySmsDialogOpen by remember { mutableStateOf(false) }

    // Odometer (continuous traveled distance with reset)
    var traveledDistanceMeters by remember { mutableDoubleStateOf(0.0) }

    // Traveled path points & direction arrows
    var trackPointsList by remember { mutableStateOf<List<TrackPoint>>(emptyList()) }
    var arrowPointsList by remember { mutableStateOf<List<TrackPoint>>(emptyList()) }
    var showSeaTrackHistory by remember { mutableStateOf(true) }

    // Digital Clock State
    var currentTimeString by remember {
        mutableStateOf(SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date()))
    }
    LaunchedEffect(Unit) {
        while (isActive) {
            delay(1000L)
            currentTimeString = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        }
    }

    // Anchor point & radius setting
    var anchorPoint by remember { mutableStateOf<GeoPoint?>(null) }
    var anchorRadiusMeters by remember { mutableDoubleStateOf(20.0) }

    // Start point
    var startLocationPoint by remember { mutableStateOf<GeoPoint?>(null) }

    // Navigation target point
    var navigationTargetPoint by remember { mutableStateOf<GeoPoint?>(null) }
    var navigationTargetName by remember { mutableStateOf<String?>(null) }

    // Selected Spot for viewing details & distance / deletion
    var selectedSpotDetail by remember { mutableStateOf<SavedFishingSpot?>(null) }
    var spotToDelete by remember { mutableStateOf<SavedFishingSpot?>(null) }

    // Dialog state for adding a spot (either by tap or by button)
    var isSaveSpotDialogOpen by remember { mutableStateOf(false) }
    var pendingSpotLat by remember { mutableDoubleStateOf(currentLatitude) }
    var pendingSpotLon by remember { mutableDoubleStateOf(currentLongitude) }
    var isMySpotsDialogOpen by remember { mutableStateOf(false) }

    // Expandable Bottom Menu Sheet State
    var isBottomMenuExpanded by remember { mutableStateOf(false) }

    // Map layer selection
    var selectedMapLayer by remember { mutableStateOf(MapLayerType.GOOGLE_HYBRID) }
    var isLayerMenuOpen by remember { mutableStateOf(false) }

    // Street routing to shoreline
    var shoreStreetRoutePoints by remember { mutableStateOf<List<GeoPoint>>(emptyList()) }
    var shoreStreetDistanceFormatted by remember { mutableStateOf("") }
    var isStreetRouteActive by remember { mutableStateOf(false) }

    // Continuous Real-Time GPS Tracking with Anti-Jitter Filter
    DisposableEffect(Unit) {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

        val listener = object : LocationListener {
            override fun onLocationChanged(loc: Location) {
                val update = movementTracker.processLocation(loc)
                isGpsSignalActive = update.isGpsActive
                gpsAccuracyMeters = update.accuracyMeters
                currentLatitude = update.currentLatitude
                currentLongitude = update.currentLongitude
                currentSpeedKmh = update.smoothedSpeedKmh
                currentBearing = update.bearing
                traveledDistanceMeters = update.totalTraveledMeters
                trackPointsList = update.trackPoints
                arrowPointsList = update.arrowPoints

                if (startLocationPoint == null) {
                    startLocationPoint = GeoPoint(update.currentLatitude, update.currentLongitude)
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) { isGpsSignalActive = true }
            override fun onProviderDisabled(provider: String) {}
        }

        try {
            locationManager?.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                1000L,
                0.5f,
                listener,
                Looper.getMainLooper()
            )
            locationManager?.requestLocationUpdates(
                LocationManager.NETWORK_PROVIDER,
                2000L,
                1.0f,
                listener,
                Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
            // Permission fallback
        }

        onDispose {
            try {
                locationManager?.removeUpdates(listener)
            } catch (e: Throwable) {}
        }
    }

    // Calculations based on live position
    val shorelineResult: ShorelineResult = remember(currentLatitude, currentLongitude) {
        FishingNavigationEngine.calculateDistanceToCoast(currentLatitude, currentLongitude)
    }

    // Fetch street-by-street pedestrian route to shore
    LaunchedEffect(currentLatitude, currentLongitude, shorelineResult.nearestShorePoint) {
        val route = MarineRoutingEngine.getWalkingRouteToShore(
            currentLatitude, currentLongitude,
            shorelineResult.nearestShorePoint.latitude, shorelineResult.nearestShorePoint.longitude
        )
        shoreStreetRoutePoints = route.points
        shoreStreetDistanceFormatted = route.formattedDistance
        isStreetRouteActive = route.isStreetRoute
    }

    val waterDepthMeters: Double = remember(currentLatitude, currentLongitude, shorelineResult.distanceMeters) {
        FishingNavigationEngine.estimateWaterDepth(currentLatitude, currentLongitude, shorelineResult.distanceMeters)
    }

    val solunarActivity: SolunarActivity = remember(
        uiState.report?.weather?.pressureHpa,
        uiState.report?.wind?.speedKmH,
        uiState.report?.wave?.heightMeters,
        uiState.report?.weather?.temperatureC,
        uiState.report?.weather?.apparentTemperatureC
    ) {
        FishingNavigationEngine.calculateSolunarActivity(
            pressureHpa = uiState.report?.weather?.pressureHpa,
            windSpeedKmh = uiState.report?.wind?.speedKmH,
            waveHeightM = uiState.report?.wave?.heightMeters,
            airTempC = uiState.report?.weather?.temperatureC,
            waterTempC = uiState.report?.weather?.apparentTemperatureC
        )
    }

    // Anchor drift calculation
    val anchorDistanceMeters: Double = remember(currentLatitude, currentLongitude, anchorPoint) {
        if (anchorPoint == null) 0.0
        else {
            val results = FloatArray(1)
            Location.distanceBetween(
                currentLatitude, currentLongitude,
                anchorPoint!!.latitude, anchorPoint!!.longitude,
                results
            )
            results[0].toDouble()
        }
    }
    val isAnchorDriftExceeded = anchorPoint != null && anchorDistanceMeters > anchorRadiusMeters

    // Safety warnings
    val safetyAlerts: List<SafetyAlert> = remember(
        uiState.report?.wind?.speedKmH,
        uiState.report?.wave?.heightMeters,
        shorelineResult.distanceMeters,
        isAnchorDriftExceeded,
        anchorDistanceMeters,
        !isGpsSignalActive
    ) {
        FishingNavigationEngine.evaluateSafetyAlerts(
            windSpeedKmh = uiState.report?.wind?.speedKmH,
            waveHeightM = uiState.report?.wave?.heightMeters,
            distanceToShoreMeters = shorelineResult.distanceMeters,
            isAnchorExceeded = isAnchorDriftExceeded,
            anchorDriftMeters = anchorDistanceMeters,
            isGpsWeak = !isGpsSignalActive
        )
    }

    // Target navigation distance and bearing
    val targetNavDistanceMeters: Double = remember(currentLatitude, currentLongitude, navigationTargetPoint) {
        if (navigationTargetPoint == null) 0.0
        else {
            val results = FloatArray(1)
            Location.distanceBetween(
                currentLatitude, currentLongitude,
                navigationTargetPoint!!.latitude, navigationTargetPoint!!.longitude,
                results
            )
            results[0].toDouble()
        }
    }
    val targetNavBearing: Double = remember(currentLatitude, currentLongitude, navigationTargetPoint) {
        if (navigationTargetPoint == null) 0.0
        else {
            FishingNavigationEngine.calculateBearing(
                currentLatitude, currentLongitude,
                navigationTargetPoint!!.latitude, navigationTargetPoint!!.longitude
            )
        }
    }

    // Start point distance
    val startPointDistanceMeters: Double = remember(currentLatitude, currentLongitude, startLocationPoint) {
        if (startLocationPoint == null) 0.0
        else {
            val results = FloatArray(1)
            Location.distanceBetween(
                currentLatitude, currentLongitude,
                startLocationPoint!!.latitude, startLocationPoint!!.longitude,
                results
            )
            results[0].toDouble()
        }
    }

    // User location GeoPoint
    val userGeoPoint = remember(currentLatitude, currentLongitude) {
        GeoPoint(currentLatitude, currentLongitude)
    }

    // MapView instance
    val mapView = remember {
        MapView(context).apply {
            setTileSource(MarineMapLayers.GOOGLE_HYBRID_SATELLITE)
            setMultiTouchControls(true)
            zoomController.setVisibility(org.osmdroid.views.CustomZoomButtonsController.Visibility.NEVER)
            controller.setZoom(15.5)
            controller.setCenter(userGeoPoint)
        }
    }

    DisposableEffect(mapView) {
        mapView.onResume()
        onDispose {
            mapView.onPause()
            mapView.onDetach()
        }
    }

    // Switch Map Tile Layer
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

    // Redraw all map overlays: User marker, Coastline, Street route, Direction arrows, Anchor, and Spots
    LaunchedEffect(
        userGeoPoint,
        currentBearing,
        anchorPoint,
        anchorRadiusMeters,
        startLocationPoint,
        savedSpots,
        navigationTargetPoint,
        shoreStreetRoutePoints,
        trackPointsList,
        arrowPointsList,
        showSeaTrackHistory
    ) {
        mapView.overlays.clear()

        // 1. Map Tap & Long Press Listener -> Add Spot anywhere on map
        mapView.overlays.add(MapEventsOverlay(object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                return false
            }

            override fun longPressHelper(p: GeoPoint?): Boolean {
                p?.let { tappedGeo ->
                    pendingSpotLat = tappedGeo.latitude
                    pendingSpotLon = tappedGeo.longitude
                    isSaveSpotDialogOpen = true
                }
                return true
            }
        }))

        // 2. Traveled History Track (Marine & Land Trail) + Direction Chevrons/Arrows
        if (showSeaTrackHistory && trackPointsList.size >= 2) {
            val trackPolyline = Polyline().apply {
                outlinePaint.color = android.graphics.Color.argb(230, 0, 229, 255)
                outlinePaint.strokeWidth = 6.0f
                outlinePaint.strokeCap = Paint.Cap.ROUND
                outlinePaint.strokeJoin = Paint.Join.ROUND
                trackPointsList.forEach { pt ->
                    addPoint(pt.geoPoint)
                }
            }
            mapView.overlays.add(trackPolyline)

            // Add Little Direction Arrows along the traveled path
            arrowPointsList.forEach { arrowPt ->
                val arrowMarker = Marker(mapView).apply {
                    position = arrowPt.geoPoint
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    title = "Пройденный путь"
                    snippet = "Курс: ${arrowPt.heading.toInt()}° • ${FishingNavigationEngine.formatSpeed(arrowPt.speedKmh)}"
                    icon = createDirectionArrowIcon(context, arrowPt.heading)
                }
                mapView.overlays.add(arrowMarker)
            }
        }

        // 3. Street-by-street / Coastline route to Shore
        if (shoreStreetRoutePoints.isNotEmpty()) {
            val streetRoutePolyline = Polyline().apply {
                outlinePaint.color = if (isStreetRouteActive) {
                    android.graphics.Color.rgb(255, 193, 7) // Amber/Gold for streets
                } else {
                    android.graphics.Color.argb(190, 0, 229, 255)
                }
                outlinePaint.strokeWidth = 5.5f
                outlinePaint.pathEffect = DashPathEffect(floatArrayOf(18f, 10f), 0f)
                shoreStreetRoutePoints.forEach { pt ->
                    addPoint(pt)
                }
            }
            mapView.overlays.add(streetRoutePolyline)
        } else {
            // Direct coastline line fallback
            val shoreLine = Polyline().apply {
                outlinePaint.color = android.graphics.Color.argb(170, 0, 229, 255)
                outlinePaint.strokeWidth = 4.5f
                outlinePaint.pathEffect = DashPathEffect(floatArrayOf(15f, 10f), 0f)
                addPoint(userGeoPoint)
                addPoint(shorelineResult.nearestShorePoint)
            }
            mapView.overlays.add(shoreLine)
        }

        // Shoreline point marker
        val shoreMarker = Marker(mapView).apply {
            position = shorelineResult.nearestShorePoint
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            title = "Ближайший берег"
            snippet = if (shoreStreetDistanceFormatted.isNotEmpty()) "По улицам: $shoreStreetDistanceFormatted" else shorelineResult.formattedDistance
            icon = createShoreMarkerIcon(context)
        }
        mapView.overlays.add(shoreMarker)

        // 4. Start Point Marker (if any)
        startLocationPoint?.let { startPt ->
            val startMarker = Marker(mapView).apply {
                position = startPt
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                title = "🏠 Точка старта"
                snippet = "Удаление: ${FishingNavigationEngine.formatDistance(startPointDistanceMeters)}"
                icon = createStartPointIcon(context)
            }
            mapView.overlays.add(startMarker)
        }

        // 5. Anchor Point Marker & Radius Zone
        anchorPoint?.let { anchorPt ->
            val anchorMarker = Marker(mapView).apply {
                position = anchorPt
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                title = "⚓ Якорная точка"
                snippet = "Радиус: ${anchorRadiusMeters.toInt()}м • Дрейф: ${anchorDistanceMeters.toInt()}м"
                icon = createAnchorMarkerIcon(context, isAnchorDriftExceeded)
            }
            mapView.overlays.add(anchorMarker)

            val circlePoints = Polygon.pointsAsCircle(anchorPt, anchorRadiusMeters)
            val anchorCircle = Polygon().apply {
                points = circlePoints
                fillPaint.color = if (isAnchorDriftExceeded) {
                    android.graphics.Color.argb(55, 255, 23, 68)
                } else {
                    android.graphics.Color.argb(45, 0, 230, 118)
                }
                outlinePaint.color = if (isAnchorDriftExceeded) {
                    android.graphics.Color.rgb(255, 23, 68)
                } else {
                    android.graphics.Color.rgb(0, 230, 118)
                }
                outlinePaint.strokeWidth = 3f
            }
            mapView.overlays.add(anchorCircle)
        }

        // 6. Active Target Navigation Line (if navigating to a spot or start)
        navigationTargetPoint?.let { targetPt ->
            val navLine = Polyline().apply {
                outlinePaint.color = android.graphics.Color.rgb(0, 230, 118)
                outlinePaint.strokeWidth = 6f
                outlinePaint.pathEffect = DashPathEffect(floatArrayOf(20f, 12f), 0f)
                addPoint(userGeoPoint)
                addPoint(targetPt)
            }
            mapView.overlays.add(navLine)
        }

        // 7. ALL Saved Fishing Spots (Persistent Markers in Room DB)
        savedSpots.forEach { spot ->
            val spotMarker = Marker(mapView).apply {
                position = GeoPoint(spot.latitude, spot.longitude)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                title = "🎣 ${spot.name}"
                snippet = "Глубина: ${spot.depthMeters}м • ${spot.fishSpecies}"
                icon = createSavedSpotMarkerIcon(context)
                setOnMarkerClickListener { _, _ ->
                    // Click on spot marker opens detail bottom card with distance from user and Delete button!
                    selectedSpotDetail = spot
                    navigationTargetPoint = GeoPoint(spot.latitude, spot.longitude)
                    navigationTargetName = spot.name
                    true
                }
            }
            mapView.overlays.add(spotMarker)
        }

        // 8. User GPS Heading Marker
        val userMarker = Marker(mapView).apply {
            position = userGeoPoint
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            title = "Вы находитесь здесь"
            snippet = "Скорость: ${FishingNavigationEngine.formatSpeed(currentSpeedKmh)} • Курс: ${currentBearing.toInt()}°"
            icon = createUserGpsHeadingIcon(context, currentBearing)
        }
        mapView.overlays.add(userMarker)

        mapView.invalidate()
    }

    // =======================================================================
    // FULL-SCREEN ROOT CONTAINER
    // =======================================================================
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070E18))
    ) {
        // -------------------------------------------------------------------
        // 1. FULL SCREEN MAP VIEW
        // -------------------------------------------------------------------
        AndroidView(
            factory = { mapView },
            modifier = Modifier
                .fillMaxSize()
                .testTag("marine_full_screen_map")
        )

        // -------------------------------------------------------------------
        // 3. MAP ACTION CONTROLS (Right-aligned floating buttons)
        // -------------------------------------------------------------------
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.End
        ) {
            // SOS Emergency FAB (Captures GPS & generates SMS message template)
            FloatingActionButton(
                onClick = {
                    isEmergencySmsDialogOpen = true
                },
                containerColor = Color(0xFFD32F2F),
                contentColor = Color.White,
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(8.dp),
                modifier = Modifier
                    .size(46.dp)
                    .border(2.dp, Color(0xFFFF5252), CircleShape)
                    .testTag("fishing_emergency_sos_fab")
            ) {
                Text("🆘", fontSize = 20.sp)
            }

            // Add Spot at current position or tap prompt
            FloatingActionButton(
                onClick = {
                    pendingSpotLat = currentLatitude
                    pendingSpotLon = currentLongitude
                    isSaveSpotDialogOpen = true
                },
                containerColor = OceanTeal,
                contentColor = Color(0xFF071B2B),
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(6.dp),
                modifier = Modifier
                    .size(46.dp)
                    .testTag("add_spot_fab")
            ) {
                Icon(Icons.Default.PinDrop, contentDescription = "Поставить метку здесь", modifier = Modifier.size(22.dp))
            }

            // Center on GPS FAB
            FloatingActionButton(
                onClick = {
                    mapView.controller.animateTo(userGeoPoint)
                    mapView.controller.setZoom(16.0)
                },
                containerColor = Color(0xFF0A1628).copy(alpha = 0.92f),
                contentColor = AtmosphereSunYellow,
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(5.dp),
                modifier = Modifier
                    .size(44.dp)
                    .testTag("fishing_map_center_gps")
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = "Мое местоположение", modifier = Modifier.size(20.dp))
            }
        }

        // -------------------------------------------------------------------
        // 4. SPOT DETAIL OVERLAY CARD (Shows distance from user & DELETE button when marker tapped)
        // -------------------------------------------------------------------
        selectedSpotDetail?.let { spot ->
            val spotDistanceMeters = remember(currentLatitude, currentLongitude, spot) {
                val res = FloatArray(1)
                Location.distanceBetween(currentLatitude, currentLongitude, spot.latitude, spot.longitude, res)
                res[0].toDouble()
            }
            val spotBearing = remember(currentLatitude, currentLongitude, spot) {
                FishingNavigationEngine.calculateBearing(currentLatitude, currentLongitude, spot.latitude, spot.longitude)
            }

            SelectedSpotCard(
                spot = spot,
                distanceMeters = spotDistanceMeters,
                bearing = spotBearing,
                onNavigate = {
                    navigationTargetPoint = GeoPoint(spot.latitude, spot.longitude)
                    navigationTargetName = spot.name
                    mapView.controller.animateTo(GeoPoint(spot.latitude, spot.longitude))
                },
                onDelete = {
                    spotToDelete = spot
                },
                onClose = {
                    selectedSpotDetail = null
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = if (isBottomMenuExpanded) 340.dp else 76.dp, start = 14.dp, end = 14.dp)
            )
        }

        // -------------------------------------------------------------------
        // 5. BOTTOM EXPANDABLE MARINE INSTRUMENTS & MENU
        // -------------------------------------------------------------------
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Modern Floating Expand/Collapse Button Bar
            Surface(
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                color = Color(0xFF0A1628).copy(alpha = 0.94f),
                border = BorderStroke(1.dp, Color(0xFF1F354D)),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isBottomMenuExpanded = !isBottomMenuExpanded }
                    .testTag("bottom_menu_toggle_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "⚓", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isBottomMenuExpanded) "МОРСКИЕ ПРИБОРЫ И МЕСТА" else "ПРИБОРЫ • МЕСТА • МАРШРУТЫ",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = OceanTeal,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = OceanTeal.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "${savedSpots.size} мест",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = OceanTeal,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isBottomMenuExpanded) "Скрыть карту ▲" else "Открыть меню ▼",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AtmosphereSunYellow
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = if (isBottomMenuExpanded) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
                            contentDescription = null,
                            tint = AtmosphereSunYellow,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Expandable Bottom Drawer content
            AnimatedVisibility(
                visible = isBottomMenuExpanded,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                Surface(
                    color = Color(0xFF070E18),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(390.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Quick Action Buttons: Save Spot & My Spots
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    pendingSpotLat = currentLatitude
                                    pendingSpotLon = currentLongitude
                                    isSaveSpotDialogOpen = true
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = OceanTeal),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("save_spot_button")
                            ) {
                                Icon(Icons.Default.PinDrop, contentDescription = null, tint = Color(0xFF0A1628), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "🎣 СОХРАНИТЬ МЕСТО",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0A1628)
                                )
                            }

                            OutlinedButton(
                                onClick = { isMySpotsDialogOpen = true },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, OceanTeal),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("my_spots_button")
                            ) {
                                Text(text = "📍", fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "МОИ МЕСТА (${savedSpots.size})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OceanTeal
                                )
                            }
                        }

                        // Dual Cards: ГЛУБИНА & ДО БЕРЕГА (ПО УЛИЦАМ / МОРЮ)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            WaterDepthCard(
                                depthMeters = waterDepthMeters,
                                modifier = Modifier.weight(1f)
                            )
                            DistanceToShoreStreetCard(
                                shorelineResult = shorelineResult,
                                streetDistanceFormatted = shoreStreetDistanceFormatted,
                                isStreetRoute = isStreetRouteActive,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // SEA TRACK & MOVEMENT HISTORY CARD
                        SeaTrackHistoryCard(
                            showTrack = showSeaTrackHistory,
                            pointsCount = trackPointsList.size,
                            arrowsCount = arrowPointsList.size,
                            totalTraveledMeters = traveledDistanceMeters,
                            currentSpeedKmh = currentSpeedKmh,
                            onToggleTrack = { showSeaTrackHistory = it },
                            onClearHistory = {
                                movementTracker.clearTrackHistory()
                                trackPointsList = emptyList()
                                arrowPointsList = emptyList()
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // COMPASS & COURSE
                        CompassAndCourseCard(
                            currentBearing = currentBearing,
                            bearingToShore = shorelineResult.bearingToShore,
                            startPoint = startLocationPoint,
                            startPointDistanceMeters = startPointDistanceMeters,
                            targetPoint = navigationTargetPoint,
                            targetName = navigationTargetName,
                            targetDistanceMeters = targetNavDistanceMeters,
                            targetBearing = targetNavBearing,
                            onReturnToStart = {
                                if (startLocationPoint != null) {
                                    navigationTargetPoint = startLocationPoint
                                    navigationTargetName = "Точка старта"
                                }
                            },
                            onClearTarget = {
                                navigationTargetPoint = null
                                navigationTargetName = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // ANCHOR CONTROL
                        AnchorControlCard(
                            anchorPoint = anchorPoint,
                            anchorRadiusMeters = anchorRadiusMeters,
                            anchorDistanceMeters = anchorDistanceMeters,
                            isAnchorDriftExceeded = isAnchorDriftExceeded,
                            onSetAnchor = {
                                anchorPoint = GeoPoint(currentLatitude, currentLongitude)
                            },
                            onReleaseAnchor = {
                                anchorPoint = null
                            },
                            onSelectRadius = { radius ->
                                anchorRadiusMeters = radius
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // SOLUNAR FISH BITE ACTIVITY
                        FishActivitySolunarCard(
                            activity = solunarActivity,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }
        }
    }

    // =======================================================================
    // DIALOGS & CONFIRMATIONS
    // =======================================================================

    // 1. Save Fishing Spot Dialog (Coordinates can be from map tap or user GPS)
    if (isSaveSpotDialogOpen) {
        val tapShore = remember(pendingSpotLat, pendingSpotLon) {
            FishingNavigationEngine.calculateDistanceToCoast(pendingSpotLat, pendingSpotLon)
        }
        val tapDepth = remember(pendingSpotLat, pendingSpotLon, tapShore.distanceMeters) {
            FishingNavigationEngine.estimateWaterDepth(pendingSpotLat, pendingSpotLon, tapShore.distanceMeters)
        }

        SaveFishingSpotDialog(
            latitude = pendingSpotLat,
            longitude = pendingSpotLon,
            depthMeters = tapDepth,
            distanceToCoastMeters = tapShore.distanceMeters,
            weatherDesc = uiState.report?.weather?.weatherDescriptionRu ?: "Ясно",
            temperatureC = uiState.report?.weather?.temperatureC ?: 22.0,
            windSpeedKmh = uiState.report?.wind?.speedKmH ?: 12.0,
            waveHeightMeters = uiState.report?.wave?.heightMeters ?: 0.4,
            onDismiss = { isSaveSpotDialogOpen = false },
            onSaveSpot = { spot ->
                scope.launch {
                    repository.saveSpot(spot)
                    isSaveSpotDialogOpen = false
                    // Center map on new spot
                    mapView.controller.animateTo(GeoPoint(spot.latitude, spot.longitude))
                }
            }
        )
    }

    // 2. My Fishing Spots List Dialog
    if (isMySpotsDialogOpen) {
        MyFishingSpotsDialog(
            spots = savedSpots,
            userLat = currentLatitude,
            userLon = currentLongitude,
            onDismiss = { isMySpotsDialogOpen = false },
            onSelectSpotOnMap = { spot ->
                mapView.controller.animateTo(GeoPoint(spot.latitude, spot.longitude))
                mapView.controller.setZoom(16.0)
                selectedSpotDetail = spot
                isMySpotsDialogOpen = false
            },
            onNavigateToSpot = { spot ->
                navigationTargetPoint = GeoPoint(spot.latitude, spot.longitude)
                navigationTargetName = spot.name
                mapView.controller.animateTo(GeoPoint(spot.latitude, spot.longitude))
                selectedSpotDetail = spot
                isMySpotsDialogOpen = false
            },
            onDeleteSpot = { spot ->
                scope.launch {
                    repository.deleteSpot(spot)
                    if (selectedSpotDetail?.id == spot.id) {
                        selectedSpotDetail = null
                    }
                    if (navigationTargetPoint?.latitude == spot.latitude && navigationTargetPoint?.longitude == spot.longitude) {
                        navigationTargetPoint = null
                        navigationTargetName = null
                    }
                }
            }
        )
    }

    // 2.5. Экстренное SOS SMS со спутниковыми координатами
    if (isEmergencySmsDialogOpen) {
        EmergencySmsDialog(
            initialLat = currentLatitude,
            initialLon = currentLongitude,
            initialUserLocation = uiState.userGpsLocation,
            locationName = uiState.report?.locationName ?: "Морская зона",
            defaultEmergencyNumber = uiState.settings.sosEmergencyNumber,
            onDismiss = { isEmergencySmsDialogOpen = false }
        )
    }

    // 3. Confirm Delete Spot Dialog
    spotToDelete?.let { spot ->
        AlertDialog(
            onDismissRequest = { spotToDelete = null },
            title = {
                Text(text = "Удалить метку?", fontWeight = FontWeight.Bold, color = Color.White)
            },
            text = {
                Text(
                    text = "Вы уверены, что хотите удалить точку «${spot.name}» с карты?",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            repository.deleteSpot(spot)
                            if (selectedSpotDetail?.id == spot.id) {
                                selectedSpotDetail = null
                            }
                            if (navigationTargetPoint?.latitude == spot.latitude && navigationTargetPoint?.longitude == spot.longitude) {
                                navigationTargetPoint = null
                                navigationTargetName = null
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
            containerColor = Color(0xFF0F1B2B)
        )
    }
}

// =======================================================================
// TOP TRANSLUCENT HUD (СКОРОСТЬ • ВРЕМЯ • ПРОЙДЕННОЕ • СБРОС)
// =======================================================================

@Composable
private fun TopTranslucentSpeedHud(
    speedKmh: Double,
    currentTime: String,
    traveledDistanceMeters: Double,
    isGpsActive: Boolean,
    gpsAccuracyMeters: Double,
    onResetDistance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedSpeed by animateFloatAsState(
        targetValue = speedKmh.toFloat(),
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "speed_hud_anim"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF0A1628).copy(alpha = 0.85f),
        border = BorderStroke(1.dp, OceanTeal.copy(alpha = 0.6f)),
        shadowElevation = 8.dp,
        modifier = modifier.testTag("top_speed_hud")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. SPEED BLOCK (Крупная скорость)
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🚤", fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "СКОРОСТЬ",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = OceanTeal,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (isGpsActive) Color(0xFF00E676) else AtmosphereSunYellow)
                    )
                }

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = String.format(Locale.US, "%.1f", animatedSpeed),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.SansSerif,
                        color = Color.White,
                        letterSpacing = (-0.5).sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "км/ч",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = AtmosphereSunYellow,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            }

            // Divider line
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(36.dp)
                    .background(Color(0xFF1E334D))
            )

            // 2. TIME BLOCK (Текущее время)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "⏱️", fontSize = 11.sp)
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "ВРЕМЯ",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = currentTime,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    color = Color.White
                )
            }

            // Divider line
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(36.dp)
                    .background(Color(0xFF1E334D))
            )

            // 3. DISTANCE TRAVELED (Пройденное расстояние + Кнопка сброса 🔄)
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "ПРОЙДЕНО",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = AtmosphereSunYellow,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF1E334D),
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .clickable { onResetDistance() }
                            .testTag("reset_distance_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Сбросить дистанцию",
                                tint = OceanTeal,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = FishingNavigationEngine.formatDistance(traveledDistanceMeters),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF00E676)
                )
            }
        }
    }
}

// =======================================================================
// SELECTED SPOT DETAIL CARD (Distance from user, azimuth, navigate, delete)
// =======================================================================

@Composable
private fun SelectedSpotCard(
    spot: SavedFishingSpot,
    distanceMeters: Double,
    bearing: Double,
    onNavigate: () -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0C1929)),
        border = BorderStroke(1.5.dp, OceanTeal),
        elevation = CardDefaults.cardElevation(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("selected_spot_detail_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🎣", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = spot.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${spot.fishSpecies} • ${spot.notes.ifEmpty { "Рыбная точка" }}",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.7f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.White.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Distance & Direction to Spot
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF07121F),
                border = BorderStroke(1.dp, Color(0xFF1B2D44)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Расстояние до точки:", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                        Text(
                            text = FishingNavigationEngine.formatDistance(distanceMeters),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = AtmosphereSunYellow
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "Курс / Азимут:", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                        Text(
                            text = "${bearing.toInt()}° (${FishingNavigationEngine.getShortCompassDirection(bearing)})",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = OceanTeal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons: Navigate & Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onNavigate,
                    colors = ButtonDefaults.buttonColors(containerColor = OceanTeal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .testTag("navigate_to_spot_button")
                ) {
                    Icon(Icons.Default.Navigation, contentDescription = null, tint = Color(0xFF0A1628), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("КУРС К ТОЧКЕ", fontSize = 11.sp, fontWeight = FontWeight.Black, color = Color(0xFF0A1628))
                }

                Button(
                    onClick = onDelete,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .testTag("delete_spot_button")
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("УДАЛИТЬ МЕТКУ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

// =======================================================================
// SEA TRACK & HISTORY CARD
// =======================================================================

@Composable
private fun SeaTrackHistoryCard(
    showTrack: Boolean,
    pointsCount: Int,
    arrowsCount: Int,
    totalTraveledMeters: Double,
    currentSpeedKmh: Double,
    onToggleTrack: (Boolean) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0C1929)),
        border = BorderStroke(1.dp, Color(0xFF1F354D)),
        modifier = modifier.testTag("sea_track_history_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🗺️", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ИСТОРИЯ МАРШРУТОВ В МОРЕ",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = OceanTeal
                    )
                }

                Switch(
                    checked = showTrack,
                    onCheckedChange = onToggleTrack,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color(0xFF0A1628),
                        checkedTrackColor = OceanTeal,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color(0xFF1E334D)
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF07121F),
                border = BorderStroke(1.dp, Color(0xFF1B2D44)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Точек пути", fontSize = 9.sp, color = Color.White.copy(alpha = 0.6f))
                        Text(text = "$pointsCount", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    Box(modifier = Modifier.width(1.dp).height(24.dp).background(Color(0xFF1B2D44)))

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Стрелок курса", fontSize = 9.sp, color = Color.White.copy(alpha = 0.6f))
                        Text(text = "➔ $arrowsCount", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = OceanTeal)
                    }

                    Box(modifier = Modifier.width(1.dp).height(24.dp).background(Color(0xFF1B2D44)))

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Дистанция", fontSize = 9.sp, color = Color.White.copy(alpha = 0.6f))
                        Text(text = FishingNavigationEngine.formatDistance(totalTraveledMeters), fontSize = 14.sp, fontWeight = FontWeight.Black, color = AtmosphereSunYellow)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Маршрут отображается бирюзовой линией со стрелками.",
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.weight(1f)
                )

                TextButton(
                    onClick = onClearHistory,
                    modifier = Modifier.height(32.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFFF5252), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Очистить трек", fontSize = 10.sp, color = Color(0xFFFF5252), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// =======================================================================
// DUAL MINI CARDS: ГЛУБИНА & ДО БЕРЕГА ПО УЛИЦАМ
// =======================================================================

@Composable
private fun WaterDepthCard(
    depthMeters: Double,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0C1929)),
        border = BorderStroke(1.dp, Color(0xFF1F354D)),
        modifier = modifier.testTag("water_depth_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "🌊", fontSize = 14.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "ГЛУБИНА",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = OceanTeal,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = String.format(Locale.US, "%.1f", depthMeters),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "м",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = AtmosphereSunYellow,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }

            Text(
                text = "Расчёт по карте",
                fontSize = 9.sp,
                color = Color.White.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
private fun DistanceToShoreStreetCard(
    shorelineResult: ShorelineResult,
    streetDistanceFormatted: String,
    isStreetRoute: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0C1929)),
        border = BorderStroke(1.dp, Color(0xFF1F354D)),
        modifier = modifier.testTag("distance_to_shore_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "🏖️", fontSize = 14.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "ДО БЕРЕГА",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = AtmosphereSunYellow,
                    letterSpacing = 0.5.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (streetDistanceFormatted.isNotEmpty()) streetDistanceFormatted else shorelineResult.formattedDistance,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )

            Text(
                text = if (isStreetRoute) "По улицам / дорогам" else "По азимуту ${shorelineResult.bearingToShore.toInt()}°",
                fontSize = 9.sp,
                color = if (isStreetRoute) AtmosphereSunYellow else Color.White.copy(alpha = 0.5f)
            )
        }
    }
}

// =======================================================================
// COMPASS AND COURSE CARD
// =======================================================================

@Composable
private fun CompassAndCourseCard(
    currentBearing: Double,
    bearingToShore: Double,
    startPoint: GeoPoint?,
    startPointDistanceMeters: Double,
    targetPoint: GeoPoint?,
    targetName: String?,
    targetDistanceMeters: Double,
    targetBearing: Double,
    onReturnToStart: () -> Unit,
    onClearTarget: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0C1929)),
        border = BorderStroke(1.dp, Color(0xFF1F354D)),
        modifier = modifier.testTag("compass_course_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🧭", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "КОМПАС И НАВИГАЦИЯ",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = OceanTeal
                    )
                }

                Text(
                    text = "${currentBearing.toInt()}° (${FishingNavigationEngine.getShortCompassDirection(currentBearing)})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = AtmosphereSunYellow
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Interactive Compass Dial
                CompassDialView(
                    headingDegrees = currentBearing,
                    targetBearing = if (targetPoint != null) targetBearing else bearingToShore,
                    modifier = Modifier.size(90.dp)
                )

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    if (targetPoint != null) {
                        Text(
                            text = "Цель: ${targetName ?: "Точка"}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF00E676)
                        )
                        Text(
                            text = "Дистанция: ${FishingNavigationEngine.formatDistance(targetDistanceMeters)}",
                            fontSize = 11.sp,
                            color = Color.White
                        )
                        Text(
                            text = "Курс: ${targetBearing.toInt()}° (${FishingNavigationEngine.getShortCompassDirection(targetBearing)})",
                            fontSize = 11.sp,
                            color = OceanTeal
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        TextButton(
                            onClick = onClearTarget,
                            modifier = Modifier.height(28.dp)
                        ) {
                            Text("Сбросить цель", fontSize = 10.sp, color = Color(0xFFFF5252))
                        }
                    } else {
                        Text(
                            text = "Курс на берег: ${bearingToShore.toInt()}°",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = FishingNavigationEngine.getCompassDirectionRu(bearingToShore),
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )

                        if (startPoint != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedButton(
                                onClick = onReturnToStart,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, AtmosphereSunYellow),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(Icons.Default.Home, contentDescription = null, tint = AtmosphereSunYellow, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "В точку старта (${FishingNavigationEngine.formatDistance(startPointDistanceMeters)})",
                                    fontSize = 10.sp,
                                    color = AtmosphereSunYellow,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// =======================================================================
// COMPASS DIAL VIEW (GRAPHICAL ROTATING COMPASS)
// =======================================================================

@Composable
private fun CompassDialView(
    headingDegrees: Double,
    targetBearing: Double,
    modifier: Modifier = Modifier
) {
    val animatedHeading by animateFloatAsState(
        targetValue = headingDegrees.toFloat(),
        animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
        label = "compass_rotation_anim"
    )

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFF07121F))
            .border(BorderStroke(1.5.dp, Color(0xFF1F354D)), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f

            // Outer dial ring ticks
            for (i in 0 until 12) {
                val angle = i * 30.0
                val angleRad = Math.toRadians(angle)
                val start = Offset(
                    (center.x + (radius - 6f) * sin(angleRad)).toFloat(),
                    (center.y - (radius - 6f) * cos(angleRad)).toFloat()
                )
                val end = Offset(
                    (center.x + radius * sin(angleRad)).toFloat(),
                    (center.y - radius * cos(angleRad)).toFloat()
                )
                drawLine(
                    color = if (i % 3 == 0) Color(0xFF00E5FF) else Color(0xFF2A4365),
                    start = start,
                    end = end,
                    strokeWidth = if (i % 3 == 0) 2.5f else 1.5f
                )
            }

            // Rotating Needle
            rotate(degrees = -animatedHeading, pivot = center) {
                // North Needle (Red)
                val northPath = Path().apply {
                    moveTo(center.x, center.y - radius + 8f)
                    lineTo(center.x + 5f, center.y)
                    lineTo(center.x - 5f, center.y)
                    close()
                }
                drawPath(northPath, Color(0xFFFF2A4B))

                // South Needle (White/Blue)
                val southPath = Path().apply {
                    moveTo(center.x, center.y + radius - 8f)
                    lineTo(center.x + 5f, center.y)
                    lineTo(center.x - 5f, center.y)
                    close()
                }
                drawPath(southPath, Color(0xFFE2E8F0))
            }

            // Center Pin
            drawCircle(Color(0xFF0A1628), radius = 6f, center = center)
            drawCircle(Color(0xFF00E5FF), radius = 3f, center = center)
        }
    }
}

// =======================================================================
// ANCHOR CONTROL CARD
// =======================================================================

@Composable
private fun AnchorControlCard(
    anchorPoint: GeoPoint?,
    anchorRadiusMeters: Double,
    anchorDistanceMeters: Double,
    isAnchorDriftExceeded: Boolean,
    onSetAnchor: () -> Unit,
    onReleaseAnchor: () -> Unit,
    onSelectRadius: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isAnchorDriftExceeded) Color(0xFF2A0D15) else Color(0xFF0C1929)
        ),
        border = BorderStroke(
            1.5.dp,
            if (isAnchorDriftExceeded) Color(0xFFFF1744) else Color(0xFF1F354D)
        ),
        modifier = modifier.testTag("anchor_control_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "⚓", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ЯКОРЬ И КОНТРОЛЬ СНОСА",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isAnchorDriftExceeded) Color(0xFFFF5252) else OceanTeal
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (anchorPoint != null) Color(0xFF00E676).copy(alpha = 0.2f) else Color.White.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = if (anchorPoint != null) "Активен" else "Не установлен",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (anchorPoint != null) Color(0xFF00E676) else Color.White.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (anchorPoint != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Дрейф от якоря: ${anchorDistanceMeters.toInt()} м",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isAnchorDriftExceeded) Color(0xFFFF5252) else Color.White
                        )
                        Text(
                            text = if (isAnchorDriftExceeded) "⚠️ ВНИМАНИЕ: Снос с якорной зоны!" else "В пределах нормы (до ${anchorRadiusMeters.toInt()}м)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isAnchorDriftExceeded) Color(0xFFFF5252) else Color(0xFF00E676)
                        )
                    }

                    Button(
                        onClick = onReleaseAnchor,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF37474F)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "Снять якорь", fontSize = 11.sp, color = Color.White)
                    }
                }
            } else {
                Text(
                    text = "Зафиксируйте координаты для контроля сноса ветром или течением.",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onSetAnchor,
                    colors = ButtonDefaults.buttonColors(containerColor = OceanTeal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Anchor, contentDescription = null, tint = Color(0xFF0A1628), modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "⚓ УСТАНОВИТЬ ЯКОРНУЮ ТОЧКУ",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0A1628)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Радиус:", fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f))
                listOf(10.0, 20.0, 50.0, 100.0).forEach { radius ->
                    val isSelected = anchorRadiusMeters == radius
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectRadius(radius) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) OceanTeal else Color(0xFF132235),
                        border = BorderStroke(1.dp, if (isSelected) OceanTeal else Color(0xFF22364E))
                    ) {
                        Text(
                            text = "${radius.toInt()}м",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color(0xFF0A1628) else Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

// =======================================================================
// SOLUNAR FISH BITE ACTIVITY CARD
// =======================================================================

@Composable
private fun FishActivitySolunarCard(
    activity: SolunarActivity,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0C1929)),
        border = BorderStroke(1.dp, Color(0xFF1F354D)),
        modifier = modifier.testTag("fish_activity_solunar_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🐟", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "АКТИВНОСТЬ РЫБЫ",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = OceanTeal
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(activity.ratingColorHex).copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, Color(activity.ratingColorHex))
                ) {
                    Text(
                        text = "${activity.ratingText} (${activity.scorePercent}%)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(activity.ratingColorHex),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF07121F),
                border = BorderStroke(1.dp, Color(0xFF1B2D44)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "🎣 Лучшее время для рыбалки:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AtmosphereSunYellow
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "🌅 Утро: ${activity.morningPeak}", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text(text = "🌇 Вечер: ${activity.eveningPeak}", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${activity.moonPhaseName} • Давление: ${activity.pressureStatus}",
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

// =======================================================================
// MAP ICONS GENERATION HELPERS
// =======================================================================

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
    val arrowPath = android.graphics.Path().apply {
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
    val size = 64
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)

    val auraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(70, 0, 229, 255)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(size / 2f, size / 2f, 30f, auraPaint)

    canvas.save()
    canvas.rotate(headingDegrees.toFloat(), size / 2f, size / 2f)

    val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(0, 229, 255)
        style = Paint.Style.FILL
    }
    val arrowPath = android.graphics.Path().apply {
        moveTo(size / 2f, 4f)
        lineTo(size / 2f + 12f, size / 2f + 16f)
        lineTo(size / 2f, size / 2f + 8f)
        lineTo(size / 2f - 12f, size / 2f + 16f)
        close()
    }
    canvas.drawPath(arrowPath, arrowPaint)

    val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }
    canvas.drawCircle(size / 2f, size / 2f + 8f, 5f, dotPaint)

    canvas.restore()
    return BitmapDrawable(context.resources, bitmap)
}

private fun createShoreMarkerIcon(context: Context): BitmapDrawable {
    val size = 32
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)

    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(255, 193, 7)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(size / 2f, size / 2f, 12f, paint)

    val inner = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }
    canvas.drawCircle(size / 2f, size / 2f, 5f, inner)

    return BitmapDrawable(context.resources, bitmap)
}

private fun createAnchorMarkerIcon(context: Context, isExceeded: Boolean): BitmapDrawable {
    val size = 36
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)

    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isExceeded) android.graphics.Color.rgb(255, 23, 68) else android.graphics.Color.rgb(0, 230, 118)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(size / 2f, size / 2f, 16f, bgPaint)

    val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.BLACK
        style = Paint.Style.FILL
    }
    canvas.drawCircle(size / 2f, size / 2f, 6f, innerPaint)

    return BitmapDrawable(context.resources, bitmap)
}

private fun createStartPointIcon(context: Context): BitmapDrawable {
    val size = 36
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)

    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(255, 214, 0)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(size / 2f, size / 2f, 16f, bgPaint)

    val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(10, 22, 40)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(size / 2f, size / 2f, 6f, dot)

    return BitmapDrawable(context.resources, bitmap)
}

private fun createSavedSpotMarkerIcon(context: Context): BitmapDrawable {
    val width = 42
    val height = 52
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bitmap)

    val pinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(0, 229, 255)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(width / 2f, 18f, 16f, pinPaint)

    val path = android.graphics.Path().apply {
        moveTo(width / 2f - 14f, 22f)
        lineTo(width / 2f + 14f, 22f)
        lineTo(width / 2f, height.toFloat() - 4f)
        close()
    }
    canvas.drawPath(path, pinPaint)

    val inner = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(10, 22, 40)
        style = Paint.Style.FILL
    }
    canvas.drawCircle(width / 2f, 18f, 7f, inner)

    return BitmapDrawable(context.resources, bitmap)
}
