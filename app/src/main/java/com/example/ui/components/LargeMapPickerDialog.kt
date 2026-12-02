package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.ui.theme.AtmosphereSunYellow
import com.example.ui.theme.OceanTeal
import com.example.util.FishingNavigationEngine
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import java.util.Locale

/**
 * Large Full-Screen Interactive Map Picker for selecting fishing and marine spots conveniently.
 */
@Composable
fun LargeMapPickerDialog(
    initialLat: Double,
    initialLon: Double,
    userLat: Double,
    userLon: Double,
    onConfirm: (lat: Double, lon: Double) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedLat by remember { mutableDoubleStateOf(initialLat) }
    var selectedLon by remember { mutableDoubleStateOf(initialLon) }

    val liveShore = remember(selectedLat, selectedLon) {
        FishingNavigationEngine.calculateDistanceToCoast(selectedLat, selectedLon)
    }
    val liveDepth = remember(selectedLat, selectedLon, liveShore.distanceMeters) {
        FishingNavigationEngine.estimateWaterDepth(selectedLat, selectedLon, liveShore.distanceMeters)
    }

    var mapViewRef by remember { androidx.compose.runtime.mutableStateOf<MapView?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF07111E))
                .testTag("large_map_picker_dialog")
        ) {
            // Full screen Map View
            AndroidView(
                factory = { ctx ->
                    MapView(ctx).apply {
                        setTileSource(MarineMapLayers.GOOGLE_HYBRID_SATELLITE)
                        setMultiTouchControls(true)
                        zoomController.setVisibility(org.osmdroid.views.CustomZoomButtonsController.Visibility.NEVER)
                        controller.setZoom(14.0)
                        controller.setCenter(GeoPoint(selectedLat, selectedLon))

                        val eventsOverlay = MapEventsOverlay(object : MapEventsReceiver {
                            override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                                p?.let {
                                    selectedLat = it.latitude
                                    selectedLon = it.longitude
                                    invalidate()
                                }
                                return true
                            }
                            override fun longPressHelper(p: GeoPoint?): Boolean {
                                p?.let {
                                    selectedLat = it.latitude
                                    selectedLon = it.longitude
                                    invalidate()
                                }
                                return true
                            }
                        })
                        overlays.add(eventsOverlay)
                        mapViewRef = this
                    }
                },
                update = { map ->
                    mapViewRef = map
                    // Clear previous markers
                    val toRemove = map.overlays.filterIsInstance<Marker>()
                    map.overlays.removeAll(toRemove)

                    // 1. User current location marker (if available)
                    if (userLat != 0.0 || userLon != 0.0) {
                        val userMarker = Marker(map).apply {
                            position = GeoPoint(userLat, userLon)
                            title = "Вы находитесь здесь (GPS)"
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                            icon = ContextCompat.getDrawable(context, android.R.drawable.presence_online)
                        }
                        map.overlays.add(userMarker)
                    }

                    // 2. Selected Spot Target Pin
                    val targetMarker = Marker(map).apply {
                        position = GeoPoint(selectedLat, selectedLon)
                        title = "Выбранная точка"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        isDraggable = true
                        setOnMarkerDragListener(object : Marker.OnMarkerDragListener {
                            override fun onMarkerDrag(marker: Marker?) {}
                            override fun onMarkerDragEnd(marker: Marker?) {
                                marker?.position?.let { pt ->
                                    selectedLat = pt.latitude
                                    selectedLon = pt.longitude
                                }
                            }
                            override fun onMarkerDragStart(marker: Marker?) {}
                        })
                    }
                    map.overlays.add(targetMarker)
                    map.invalidate()
                },
                modifier = Modifier.fillMaxSize()
            )

            // TOP FLOATING INFO HUD & CLOSE BUTTON
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 14.dp, vertical = 14.dp)
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0A1628).copy(alpha = 0.95f)),
                    border = BorderStroke(1.5.dp, OceanTeal.copy(alpha = 0.8f)),
                    elevation = CardDefaults.cardElevation(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "🗺️", fontSize = 22.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "ВЫБОР ТОЧКИ НА КАРТЕ",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Нажмите в любое место карты или переместите маркер",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AtmosphereSunYellow,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color.White.copy(alpha = 0.1f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Закрыть",
                                    tint = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Live coordinates & marine parameters
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF06101D),
                            border = BorderStroke(1.dp, Color(0xFF1E324D)),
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
                                    Text(
                                        text = "📍 GPS КООРДИНАТЫ",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White.copy(alpha = 0.6f)
                                    )
                                    Text(
                                        text = "%.5f, %.5f".format(Locale.US, selectedLat, selectedLon),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "🌊 Глубина: ~%.1f м".format(Locale.US, liveDepth),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = OceanTeal
                                    )
                                    Text(
                                        text = "🏖️ Берег: ${FishingNavigationEngine.formatDistance(liveShore.distanceMeters)}",
                                        fontSize = 11.sp,
                                        color = Color(0xFF80DEEA)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // RIGHT FLOATING BUTTONS (GPS center, Zoom + / -)
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // My Location Button
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF0F2038).copy(alpha = 0.95f),
                    border = BorderStroke(1.5.dp, OceanTeal),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("picker_gps_my_location_btn")
                ) {
                    IconButton(
                        onClick = {
                            if (userLat != 0.0 || userLon != 0.0) {
                                selectedLat = userLat
                                selectedLon = userLon
                                mapViewRef?.controller?.animateTo(GeoPoint(userLat, userLon))
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = "Мое местоположение",
                            tint = OceanTeal,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Zoom In
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF0F2038).copy(alpha = 0.95f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(44.dp)
                ) {
                    IconButton(
                        onClick = {
                            mapViewRef?.controller?.zoomIn()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Приблизить",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // Zoom Out
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF0F2038).copy(alpha = 0.95f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(44.dp)
                ) {
                    IconButton(
                        onClick = {
                            mapViewRef?.controller?.zoomOut()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Remove,
                            contentDescription = "Отдалить",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // BOTTOM CONFIRMATION ACTION BAR
            Surface(
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                color = Color(0xFF091422).copy(alpha = 0.96f),
                border = BorderStroke(1.dp, OceanTeal.copy(alpha = 0.5f)),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = {
                            onConfirm(selectedLat, selectedLon)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = OceanTeal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("confirm_large_map_point_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color(0xFF07111E),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ВЫБРАТЬ ЭТУ ТОЧКУ",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF07111E)
                        )
                    }
                }
            }
        }
    }
}
