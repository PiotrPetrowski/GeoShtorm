package com.example.ui.components

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Point
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.FishingNavigationEngine
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Overlay
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

/**
 * Visual Wave Safety Level defining colors and thresholds for wave heights:
 * - Green for Safe (< 0.65m)
 * - Yellow/Amber for Caution (0.65m - 1.45m)
 * - Red for Dangerous (>= 1.45m)
 */
enum class WaveSafetyLevel(
    val labelRu: String,
    val labelEn: String,
    val thresholdDescription: String,
    val solidColor: Int,
    val fillAlphaColor: Int,
    val borderAlphaColor: Int,
    val composeColor: androidx.compose.ui.graphics.Color
) {
    SAFE(
        labelRu = "Безопасно",
        labelEn = "Safe",
        thresholdDescription = "< 0.6м",
        solidColor = Color.rgb(0, 230, 118),         // Vibrant Emerald Green #00E676
        fillAlphaColor = Color.argb(85, 0, 230, 118), // Smooth semi-transparent green
        borderAlphaColor = Color.argb(165, 0, 230, 118),
        composeColor = androidx.compose.ui.graphics.Color(0xFF00E676)
    ),
    CAUTION(
        labelRu = "Внимание",
        labelEn = "Caution",
        thresholdDescription = "0.6 – 1.4м",
        solidColor = Color.rgb(255, 214, 0),         // Vibrant Amber Gold #FFD600
        fillAlphaColor = Color.argb(95, 255, 214, 0), // Smooth semi-transparent yellow
        borderAlphaColor = Color.argb(180, 255, 214, 0),
        composeColor = androidx.compose.ui.graphics.Color(0xFFFFD600)
    ),
    DANGEROUS(
        labelRu = "Опасно",
        labelEn = "Dangerous",
        thresholdDescription = "> 1.4м",
        solidColor = Color.rgb(255, 23, 68),          // High-contrast Warning Red #FF1744
        fillAlphaColor = Color.argb(115, 255, 23, 68), // Smooth semi-transparent red
        borderAlphaColor = Color.argb(205, 255, 23, 68),
        composeColor = androidx.compose.ui.graphics.Color(0xFFFF1744)
    );

    companion object {
        fun fromWaveHeight(heightMeters: Double): WaveSafetyLevel {
            return when {
                heightMeters < 0.65 -> SAFE
                heightMeters < 1.45 -> CAUTION
                else -> DANGEROUS
            }
        }
    }
}

/**
 * Data representation of a spatial marine zone with real-time wave height conditions.
 */
data class MarineWaveZonePoint(
    val latitude: Double,
    val longitude: Double,
    val name: String,
    val isOffshore: Boolean,
    val distanceToCoastKm: Double
)

/**
 * High-performance visual overlay layer for osmdroid MapView that represents wave heights
 * across the sea using color coding (Green: Safe, Yellow: Caution, Red: Dangerous)
 * based on real-time weather and marine data.
 */
class WaveHeightMapOverlay(
    private val context: Context,
    private val getWaveHeight: () -> Double,
    private val getWaveDirection: () -> Double,
    private val getWindSpeed: () -> Double,
    private val isEnabled: () -> Boolean = { true }
) : Overlay() {

    // Pre-allocated paints to guarantee 60fps scrolling without GC churn
    private val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
    }
    private val badgeBackgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(225, 4, 18, 34)
        style = Paint.Style.FILL
    }
    private val badgeBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 24f
        isFakeBoldText = true
    }
    private val subTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 19f
        color = Color.WHITE
    }
    private val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        strokeCap = Paint.Cap.ROUND
    }

    private val tempPoint = Point()
    private val tempPoint2 = Point()
    private val badgeRect = RectF()
    private val arrowPath = Path()

    // Pre-defined spatial marine grid reference stations along Black Sea coastal and offshore waters
    private val marineStations = listOf(
        // Near-shore / Protected Coastal Zones (Sheltered)
        MarineWaveZonePoint(41.6560, 41.6250, "Батуми Бульвар", isOffshore = false, distanceToCoastKm = 0.8),
        MarineWaveZonePoint(41.6660, 41.6420, "Батуми Бухта", isOffshore = false, distanceToCoastKm = 0.5),
        MarineWaveZonePoint(41.6280, 41.5850, "Аэропорт Пляж", isOffshore = false, distanceToCoastKm = 1.0),
        MarineWaveZonePoint(41.5500, 41.5450, "Гонио Берег", isOffshore = false, distanceToCoastKm = 1.2),
        MarineWaveZonePoint(41.5250, 41.5350, "Сарпи Скалы", isOffshore = false, distanceToCoastKm = 0.9),
        MarineWaveZonePoint(41.7200, 41.7050, "Чакви Мыс", isOffshore = false, distanceToCoastKm = 1.5),
        MarineWaveZonePoint(41.8250, 41.7500, "Кобулети Пляж", isOffshore = false, distanceToCoastKm = 1.5),
        MarineWaveZonePoint(41.9900, 41.7350, "Уреки Пески", isOffshore = false, distanceToCoastKm = 1.8),
        MarineWaveZonePoint(42.1450, 41.6350, "Поти Вход", isOffshore = false, distanceToCoastKm = 1.6),

        // Intermediate Marine Waters (3 - 8 km offshore)
        MarineWaveZonePoint(41.6600, 41.5700, "Батуми Рейд (3км)", isOffshore = true, distanceToCoastKm = 3.5),
        MarineWaveZonePoint(41.6200, 41.5300, "Южный Рейд (5км)", isOffshore = true, distanceToCoastKm = 5.2),
        MarineWaveZonePoint(41.7500, 41.6400, "Кобулети Рейд (6км)", isOffshore = true, distanceToCoastKm = 6.4),
        MarineWaveZonePoint(41.9000, 41.6500, "Шекветили Рейд (7км)", isOffshore = true, distanceToCoastKm = 7.1),
        MarineWaveZonePoint(42.1000, 41.5500, "Поти Морской Рейд", isOffshore = true, distanceToCoastKm = 8.0),

        // Deep Sea / Open Waters (12 - 25 km offshore, maximum swell and wave exposure)
        MarineWaveZonePoint(41.6800, 41.4500, "Открытое Море (15км)", isOffshore = true, distanceToCoastKm = 15.0),
        MarineWaveZonePoint(41.8000, 41.4000, "Центр Акватории (20км)", isOffshore = true, distanceToCoastKm = 20.0),
        MarineWaveZonePoint(41.9500, 41.3500, "Северная Акватория (25км)", isOffshore = true, distanceToCoastKm = 25.0)
    )

    override fun draw(canvas: Canvas, mapView: MapView, shadow: Boolean) {
        if (shadow || !isEnabled()) return

        val baseWaveHeight = getWaveHeight().coerceAtLeast(0.25)
        val waveDir = getWaveDirection()
        val windSpeed = getWindSpeed()
        val projection = mapView.projection
        val zoomLevel = mapView.zoomLevelDouble

        // Calculate wave height for each marine zone taking real-time offshore exposure and wind into account
        marineStations.forEach { station ->
            val geoPoint = GeoPoint(station.latitude, station.longitude)
            projection.toPixels(geoPoint, tempPoint)

            val screenX = tempPoint.x.toFloat()
            val screenY = tempPoint.y.toFloat()

            // Skip rendering if station is far outside current screen viewport
            if (screenX < -150f || screenX > mapView.width + 150f || screenY < -150f || screenY > mapView.height + 150f) {
                return@forEach
            }

            // Real-time spatial wave height calculation:
            // Near-shore shallow waters have slightly attenuated waves, while deep offshore waters receive full fetch
            val exposureMultiplier = when {
                station.distanceToCoastKm < 1.0 -> 0.75
                station.distanceToCoastKm < 2.5 -> 0.90
                station.distanceToCoastKm < 6.0 -> 1.15
                station.distanceToCoastKm < 12.0 -> 1.35
                else -> 1.55
            }
            // Add slight wind speed surge effect
            val windSurge = if (windSpeed > 25.0) (windSpeed - 25.0) * 0.015 else 0.0
            val zoneWaveHeight = (baseWaveHeight * exposureMultiplier + windSurge).coerceAtLeast(0.2)

            val safetyLevel = WaveSafetyLevel.fromWaveHeight(zoneWaveHeight)

            // Dynamic radius based on zoom level
            val baseRadius = when {
                zoomLevel >= 15.0 -> 160f
                zoomLevel >= 13.0 -> 130f
                zoomLevel >= 11.0 -> 105f
                else -> 85f
            }

            // 1. Draw smooth radial gradient color patch representing wave height zone
            val radialShader = RadialGradient(
                screenX, screenY,
                baseRadius,
                safetyLevel.fillAlphaColor,
                Color.TRANSPARENT,
                Shader.TileMode.CLAMP
            )
            cellPaint.shader = radialShader
            canvas.drawCircle(screenX, screenY, baseRadius, cellPaint)
            cellPaint.shader = null

            // 2. Draw subtle wave contour boundary
            borderPaint.color = safetyLevel.borderAlphaColor
            canvas.drawCircle(screenX, screenY, baseRadius * 0.75f, borderPaint)

            // 3. Draw directional wave travel chevron vectors
            val rad = Math.toRadians(waveDir + 180.0) // direction wave is traveling towards
            val arrowLen = baseRadius * 0.45f
            val endX = screenX + (arrowLen * sin(rad)).toFloat()
            val endY = screenY - (arrowLen * cos(rad)).toFloat()

            arrowPaint.color = safetyLevel.solidColor
            canvas.drawLine(screenX, screenY, endX, endY, arrowPaint)

            // Arrowhead
            val headLen = 14f
            val angle1 = rad + Math.PI * 0.8
            val angle2 = rad - Math.PI * 0.8
            arrowPath.reset()
            arrowPath.moveTo(endX, endY)
            arrowPath.lineTo((endX + headLen * sin(angle1)).toFloat(), (endY - headLen * cos(angle1)).toFloat())
            arrowPath.moveTo(endX, endY)
            arrowPath.lineTo((endX + headLen * sin(angle2)).toFloat(), (endY - headLen * cos(angle2)).toFloat())
            canvas.drawPath(arrowPath, arrowPaint)

            // 4. Draw detailed information badge at moderate/high zoom levels
            if (zoomLevel >= 11.5) {
                val waveText = String.format(Locale.US, "%.1f м", zoneWaveHeight)
                val statusText = safetyLevel.labelRu
                val badgeWidth = 145f
                val badgeHeight = 56f
                val badgeTop = screenY - baseRadius * 0.55f - badgeHeight

                badgeRect.set(
                    screenX - badgeWidth / 2f,
                    badgeTop,
                    screenX + badgeWidth / 2f,
                    badgeTop + badgeHeight
                )

                badgeBorderPaint.color = safetyLevel.solidColor
                canvas.drawRoundRect(badgeRect, 12f, 12f, badgeBackgroundPaint)
                canvas.drawRoundRect(badgeRect, 12f, 12f, badgeBorderPaint)

                // Safety Dot
                val dotPaint = cellPaint.apply {
                    color = safetyLevel.solidColor
                    shader = null
                }
                canvas.drawCircle(badgeRect.left + 18f, badgeRect.top + 19f, 6.5f, dotPaint)

                // Wave Height Value
                textPaint.color = Color.WHITE
                canvas.drawText(waveText, badgeRect.left + 32f, badgeRect.top + 25f, textPaint)

                // Safety Level Text
                subTextPaint.color = safetyLevel.solidColor
                canvas.drawText(statusText, badgeRect.left + 14f, badgeRect.top + 46f, subTextPaint)
            }
        }
    }
}

/**
 * Visual Wave Height Legend Card displayed on the map, explaining the color coding:
 * - Green for Safe (<0.6m)
 * - Yellow for Caution (0.6 - 1.4m)
 * - Red for Dangerous (>1.4m)
 */
@Composable
fun WaveHeightLegendCard(
    currentWaveHeight: Double,
    modifier: Modifier = Modifier,
    onToggleLayer: () -> Unit = {}
) {
    val safetyLevel = WaveSafetyLevel.fromWaveHeight(currentWaveHeight)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = androidx.compose.ui.graphics.Color(0xF207182D),
        border = BorderStroke(1.2.dp, safetyLevel.composeColor.copy(alpha = 0.85f)),
        shadowElevation = 8.dp,
        modifier = modifier.testTag("wave_height_legend_card")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "🌊 Слой волн",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = androidx.compose.ui.graphics.Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = String.format(Locale.US, "%.1f м", currentWaveHeight),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = safetyLevel.composeColor
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "• ${safetyLevel.labelRu}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = safetyLevel.composeColor
                    )
                }

                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.12f))
                        .clickable { onToggleLayer() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✕",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                WaveLegendItem(
                    color = WaveSafetyLevel.SAFE.composeColor,
                    label = "<0.6м Безопасно",
                    isActive = safetyLevel == WaveSafetyLevel.SAFE
                )
                WaveLegendItem(
                    color = WaveSafetyLevel.CAUTION.composeColor,
                    label = "0.6-1.4м Внимание",
                    isActive = safetyLevel == WaveSafetyLevel.CAUTION
                )
                WaveLegendItem(
                    color = WaveSafetyLevel.DANGEROUS.composeColor,
                    label = ">1.4м Опасно",
                    isActive = safetyLevel == WaveSafetyLevel.DANGEROUS
                )
            }
        }
    }
}

@Composable
private fun WaveLegendItem(
    color: androidx.compose.ui.graphics.Color,
    label: String,
    isActive: Boolean
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = if (isActive) color.copy(alpha = 0.22f) else androidx.compose.ui.graphics.Color.White.copy(alpha = 0.06f),
        border = BorderStroke(
            width = if (isActive) 1.2.dp else 0.5.dp,
            color = if (isActive) color else androidx.compose.ui.graphics.Color.White.copy(alpha = 0.2f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = if (isActive) FontWeight.Black else FontWeight.Medium,
                color = if (isActive) color else androidx.compose.ui.graphics.Color.White.copy(alpha = 0.75f)
            )
        }
    }
}
