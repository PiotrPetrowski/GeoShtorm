package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.graphics.nativeCanvas
import android.graphics.Paint
import android.graphics.Typeface
import com.example.data.model.CityVillageRadarItem
import com.example.data.model.CountryCitiesRadarRepository
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.North
import androidx.compose.material.icons.filled.RotateLeft
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.Sync
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import org.osmdroid.views.CustomZoomButtonsController
import com.example.util.AppLanguage
import com.example.util.AppLocale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Compass orientation modes for cloud radar
 */
enum class RadarCompassMode(val title: String, val icon: String, val shortDesc: String) {
    NORTH_UP("Север вверху", "⬆️", "Север 0° вверху"),
    COMPASS("Живой компас", "🧭", "Крутится по датчику телефона"),
    CLOUD_HEADING("Курс на тучи", "☁️", "Тучи смотрят прямо на вас")
}

/**
 * Calculates continuous angle to avoid 360-degree flip animations
 */
fun unwrapAngle(current: Float, target: Float): Float {
    var diff = (target - current) % 360f
    if (diff < -180f) diff += 360f
    if (diff > 180f) diff -= 360f
    return current + diff
}

/**
 * Hardware compass listener that smoothly tracks the physical heading of the device
 */
@Composable
fun rememberCompassHeading(enabled: Boolean = true): Float {
    val context = LocalContext.current
    var heading by remember { mutableStateOf(0f) }

    DisposableEffect(enabled, context) {
        if (!enabled) return@DisposableEffect onDispose {}
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            ?: return@DisposableEffect onDispose {}

        val rotSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val orientSensor = if (rotSensor == null) sensorManager.getDefaultSensor(Sensor.TYPE_ORIENTATION) else null
        val rMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        var smoothedHeading = heading

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event == null) return
                var rawDeg: Float? = null
                if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
                    SensorManager.getRotationMatrixFromVector(rMatrix, event.values)
                    SensorManager.getOrientation(rMatrix, orientation)
                    val azRad = orientation[0]
                    rawDeg = ((Math.toDegrees(azRad.toDouble()) + 360.0) % 360.0).toFloat()
                } else if (event.sensor.type == Sensor.TYPE_ORIENTATION) {
                    rawDeg = ((event.values[0] % 360f) + 360f) % 360f
                }

                if (rawDeg != null) {
                    var diff = (rawDeg - smoothedHeading) % 360f
                    if (diff < -180f) diff += 360f
                    if (diff > 180f) diff -= 360f
                    smoothedHeading = (smoothedHeading + diff * 0.20f) % 360f
                    if (smoothedHeading < 0f) smoothedHeading += 360f
                    heading = smoothedHeading
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (rotSensor != null) {
            sensorManager.registerListener(listener, rotSensor, SensorManager.SENSOR_DELAY_UI)
        } else if (orientSensor != null) {
            sensorManager.registerListener(listener, orientSensor, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }
    return heading
}

/**
 * Radar echo reflection blip representing a cluster of clouds
 */
data class CloudRadarEcho(
    val id: Int = 0,
    val bearingDeg: Double,
    val distanceRatio: Float,
    val radiusRatio: Float,
    val densityAlpha: Float,
    val isFrontal: Boolean,
    val distanceKm: Double = 0.0,
    val label: String = "",
    val isMicroCluster: Boolean = false,
    val isMovingTowardsMe: Boolean = false,
    val headingDiffDeg: Double = 0.0,
    // Detailed meteorology and hazard calculations per selected cloud
    val rainProbabilityPercent: Int = 0,
    val rainSeverityRu: String = "",
    val thunderProbabilityPercent: Int = 0,
    val thunderSeverityRu: String = "",
    val lightningProbabilityPercent: Int = 0,
    val lightningSeverityRu: String = "",
    val snowProbabilityPercent: Int = 0,
    val snowSeverityRu: String = "",
    val hailProbabilityPercent: Int = 0,
    val hailSeverityRu: String = "",
    val squallProbabilityPercent: Int = 0,
    val squallSeverityRu: String = "",
    val hazardVerdictRu: String = ""
)

/**
 * Comprehensive meteorological cloud radar information with storm probabilities & trajectory
 */
data class CloudRadarData(
    val cloudCoverPercent: Int,
    val accumulationBearingDeg: Double,      // Side where clouds accumulate
    val accumulationDirectionRu: String,     // E.g. "Северо-Запад (СЗ • 315°)"
    val distanceToCloudsKm: Double,          // Distance from user to cloud front in km (самый близкий и в мою сторону идёт)
    val headingDegrees: Double,              // Direction where clouds are heading
    val headingDirectionRu: String,          // E.g. "на Юго-Восток (ЮВ • 135°)"
    val headingSpeedKmH: Double,             // Movement speed in km/h
    val cloudTypeRu: String,                 // Type of clouds
    val dynamicsRu: String,                  // Approaching / Receding / Overhead
    val etaMinutes: Int?,                    // Estimated time to user city in minutes
    val etaTextRu: String,                   // Formatted ETA e.g. "через 35 мин" or "Фронт над городом"
    val isApproachingCity: Boolean,          // True if vector is directed towards city
    val cloudLat: Double,                    // Calculated latitude of cloud cluster
    val cloudLon: Double,                    // Calculated longitude of cloud cluster
    val cityName: String,                    // Name of city/user location
    val cityLat: Double = 0.0,               // Latitude of user city
    val cityLon: Double = 0.0,               // Longitude of user city
    val distanceToCityKm: Double,            // Distance from cloud cluster to city
    val clusterRadiusKm: Double = 25.0,      // Approximate radius of the cloud cluster
    val temperatureC: Double = 20.0,         // Air temperature
    val windDirectionRu: String = "",        // Wind direction name
    // Probabilities & Hazards
    val rainProbabilityPercent: Int,         // Вероятность дождя
    val rainSeverityRu: String,              // Описание осадков
    val thunderProbabilityPercent: Int,      // Вероятность грома
    val thunderSeverityRu: String,           // Описание грома
    val lightningProbabilityPercent: Int,    // Вероятность молний
    val lightningSeverityRu: String,         // Описание молний
    val snowProbabilityPercent: Int,         // Вероятность снега
    val snowSeverityRu: String,              // Описание снега
    val hailProbabilityPercent: Int = 0,     // Вероятность града
    val hailSeverityRu: String = "",         // Описание града
    val squallProbabilityPercent: Int = 0,   // Вероятность шквалов
    val squallSeverityRu: String = "",       // Описание шквалов
    val stormVerdictRu: String,              // Сводный метео-вердикт
    val cloudCoverLow: Int,
    val cloudCoverMid: Int,
    val cloudCoverHigh: Int,
    val echoBlips: List<CloudRadarEcho>,
    val closestApproachingEcho: CloudRadarEcho? = null,
    val hasCloudsMovingTowardsMe: Boolean = false
)

/**
 * Calculates coordinates of destination point given start point, distance, and bearing
 */
fun calculateDestinationPoint(
    startLat: Double,
    startLon: Double,
    distanceKm: Double,
    bearingDeg: Double
): Pair<Double, Double> {
    val r = 6371.0 // Earth's mean radius in km
    val d = distanceKm / r
    val brng = Math.toRadians(bearingDeg)
    val lat1 = Math.toRadians(startLat)
    val lon1 = Math.toRadians(startLon)

    val lat2 = Math.asin(Math.sin(lat1) * Math.cos(d) + Math.cos(lat1) * Math.sin(d) * Math.cos(brng))
    val lon2 = lon1 + Math.atan2(
        Math.sin(brng) * Math.sin(d) * Math.cos(lat1),
        Math.cos(d) - Math.sin(lat1) * Math.sin(lat2)
    )

    val resLat = Math.toDegrees(lat2).coerceIn(-89.0, 89.0)
    val resLon = ((Math.toDegrees(lon2) + 540.0) % 360.0) - 180.0
    return Pair(
        String.format(java.util.Locale.US, "%.4f", resLat).toDouble(),
        String.format(java.util.Locale.US, "%.4f", resLon).toDouble()
    )
}

/**
 * Computes cloud accumulation, movement heading, distance, destination point, and storm probabilities
 */
fun computeCloudRadarData(
    cloudCoverPercent: Int,
    cloudCoverLow: Int = 0,
    cloudCoverMid: Int = 0,
    cloudCoverHigh: Int = 0,
    windDirectionDegrees: Double,
    windSpeedKmH: Double,
    weatherCode: Int,
    precipitationMm: Double,
    temperatureC: Double = 20.0,
    currentLat: Double = 41.6428,
    currentLon: Double = 41.6339,
    cityName: String = "Батуми",
    lang: AppLanguage = AppLanguage.RUSSIAN,
    overrideCloudLat: Double? = null,
    overrideCloudLon: Double? = null,
    overrideBaseCityLat: Double? = null,
    overrideBaseCityLon: Double? = null
): CloudRadarData {
    val safeWindDir = ((windDirectionDegrees % 360.0) + 360.0) % 360.0
    val safeWindSpeed = windSpeedKmH.coerceAtLeast(4.0)

    // Heading of cloud movement: clouds drift with steering winds towards (windDir + 180°)
    val headingDegrees = ((safeWindDir + 180.0) % 360.0)
    val headingDirectionRu = "на " + AppLocale.degreesToFullCompass(headingDegrees, lang)
    val headingSpeedKmH = (safeWindSpeed * 1.15).coerceIn(8.0, 85.0)

    // Wind direction localized text
    val windDirectionRu = AppLocale.degreesToFullCompass(safeWindDir, lang)

    // Approximate cloud cluster radius based on cloud cover and intensity
    val clusterRadiusKm: Double = when {
        cloudCoverPercent >= 85 -> 40.0 + (cloudCoverPercent - 85) * 0.8
        cloudCoverPercent >= 60 -> 28.0 + (cloudCoverPercent - 60) * 0.45
        cloudCoverPercent >= 35 -> 18.0 + (cloudCoverPercent - 35) * 0.38
        cloudCoverPercent >= 15 -> 12.0 + (cloudCoverPercent - 15) * 0.25
        else -> 8.0
    }

    // Direction where clouds are accumulating:
    // Frontal cloud clusters gather upstream of moisture flow with slight baric trough deflection (~345°)
    val accumulationBearingDeg = ((safeWindDir + 345.0) % 360.0)
    val accumulationDirectionRu = AppLocale.degreesToFullCompass(accumulationBearingDeg, lang)

    // Distance from user to cloud masses (in km):
    val distanceToCloudsKm: Double = when {
        precipitationMm > 0.1 || weatherCode in listOf(51, 53, 55, 61, 63, 65, 80, 81, 82, 95, 96, 99) -> {
            // Front directly overhead / rain active
            (1.2 + (100 - cloudCoverPercent).coerceAtLeast(0) * 0.03).coerceIn(0.8, 3.5)
        }
        cloudCoverPercent >= 80 -> {
            // Overcast: main cloud front starting 1.5 - 5.0 km
            (2.0 + (100 - cloudCoverPercent) * 0.18).coerceIn(1.5, 6.0)
        }
        cloudCoverPercent >= 50 -> {
            // Broken cloud masses gathering at 7 - 16 km
            (6.5 + (80 - cloudCoverPercent) * 0.35).coerceIn(6.0, 18.0)
        }
        cloudCoverPercent >= 25 -> {
            // Scattered cumulus accumulating at 18 - 35 km
            (18.0 + (50 - cloudCoverPercent) * 0.65).coerceIn(18.0, 36.0)
        }
        cloudCoverPercent >= 10 -> {
            // Distant cloud formations on the horizon at 38 - 58 km
            (38.0 + (25 - cloudCoverPercent) * 1.4).coerceIn(38.0, 60.0)
        }
        else -> {
            // Clear sky: clear horizon, condensation traces 65 - 85 km
            (65.0 + (10 - cloudCoverPercent) * 2.0).coerceIn(65.0, 85.0)
        }
    }

    val roundedDistance = String.format(java.util.Locale.US, "%.1f", distanceToCloudsKm).toDouble()

    // Calculate GPS coordinates of the cloud accumulation epicenter
    val (cloudLat, cloudLon) = calculateDestinationPoint(
        startLat = currentLat,
        startLon = currentLon,
        distanceKm = roundedDistance,
        bearingDeg = accumulationBearingDeg
    )

    // Cloud classification
    val cloudTypeRu = when {
        weatherCode in listOf(95, 96, 99) -> "Грозовой фронт (Кучево-дождевые Cb)"
        precipitationMm > 0.5 || weatherCode in listOf(61, 63, 65, 80, 81, 82) -> "Дождевой фронт (Слоисто-дождевые Ns)"
        cloudCoverPercent >= 85 -> "Плотный фронт (Слоисто-кучевые Sc)"
        cloudCoverPercent >= 55 -> "Развивающиеся кучевые (Cumulus Cu)"
        cloudCoverPercent >= 25 -> "Рассеянные облака (Перисто-кучевые)"
        cloudCoverPercent >= 10 -> "Высокие перистые полосы (Cirrus Ci)"
        else -> "Ясное безоблачное небо"
    }

    // Trajectory towards city calculation:
    // Bearing from the cloud cluster back to the city
    val vectorTowardsCityDeg = ((accumulationBearingDeg + 180.0) % 360.0)
    val headingDiff = abs((((headingDegrees - vectorTowardsCityDeg) + 540.0) % 360.0) - 180.0)

    val (isApproachingCity, etaMinutes, etaTextRu) = when {
        roundedDistance <= 2.5 -> {
            Triple(true, 0, "Фронт уже над городом (0 мин)")
        }
        headingDiff <= 55.0 -> {
            val effSpeed = (headingSpeedKmH * cos(Math.toRadians(headingDiff))).coerceAtLeast(6.0)
            val minutes = ((roundedDistance / effSpeed) * 60).toInt().coerceIn(5, 360)
            val text = if (minutes < 60) {
                "через $minutes мин"
            } else {
                val h = minutes / 60
                val m = minutes % 60
                if (m == 0) "через $h ч" else "через $h ч $m мин"
            }
            Triple(true, minutes, text)
        }
        headingDiff <= 95.0 -> {
            val minutes = ((roundedDistance / headingSpeedKmH) * 60).toInt().coerceIn(10, 360)
            Triple(true, minutes, "заденет по касательной через ~$minutes мин")
        }
        else -> {
            Triple(false, null, "дрейфует в сторону от города ($headingDirectionRu)")
        }
    }

    val dynamicsRu = when {
        roundedDistance <= 2.5 -> "Фронт непосредственно над городом"
        isApproachingCity && etaMinutes != null -> "Приближаются к городу ($etaTextRu)"
        cloudCoverPercent >= 10 -> "Дрейфуют вдоль горизонта ($headingDirectionRu)"
        else -> "Небо чистое в радиусе 50+ км"
    }

    // --- PROBABILITY CALCULATIONS ---

    // 1. Вероятность дождя (%)
    val rainProbabilityPercent: Int = when {
        precipitationMm > 0.5 -> 98
        precipitationMm > 0.05 -> 90
        weatherCode in listOf(61, 63, 65, 80, 81, 82, 95, 96, 99) -> 94
        weatherCode in listOf(51, 53, 55, 56, 57) -> 82
        cloudCoverPercent >= 90 && cloudCoverLow >= 60 -> 80
        cloudCoverPercent >= 80 -> 65
        cloudCoverPercent >= 50 -> 40
        cloudCoverPercent >= 25 -> 15
        else -> 3
    }

    val rainSeverityRu: String = when {
        rainProbabilityPercent >= 85 -> "Высокая вероятность сильного / ливневого дождя"
        rainProbabilityPercent >= 60 -> "Умеренный затяжной дождь"
        rainProbabilityPercent >= 30 -> "Кратковременные локальные осадки"
        else -> "Без осадков (сухая облачность)"
    }

    // 2. Вероятность грома (%)
    val thunderProbabilityPercent: Int = when {
        weatherCode in listOf(95, 96, 99) -> 92
        weatherCode in listOf(81, 82) && windSpeedKmH >= 30.0 -> 65
        cloudCoverPercent >= 80 && windSpeedKmH >= 35.0 -> 55
        cloudCoverPercent >= 75 && precipitationMm > 0.3 -> 40
        cloudCoverPercent >= 50 && windSpeedKmH >= 25.0 -> 25
        cloudCoverPercent >= 30 -> 10
        else -> 2
    }

    val thunderSeverityRu: String = when {
        thunderProbabilityPercent >= 70 -> "Высокая угроза мощных грозовых раскатов"
        thunderProbabilityPercent >= 40 -> "Возможны отдельные раскаты грома"
        thunderProbabilityPercent >= 15 -> "Слабая вероятность редких раскатов"
        else -> "Гром отсутствует (штилевая устойчивая атмосфера)"
    }

    // 3. Вероятность молний (%)
    val lightningProbabilityPercent: Int = when {
        weatherCode in listOf(95, 96, 99) -> 90
        thunderProbabilityPercent >= 60 -> (thunderProbabilityPercent * 0.95).toInt()
        thunderProbabilityPercent >= 30 -> (thunderProbabilityPercent * 0.85).toInt()
        thunderProbabilityPercent >= 10 -> (thunderProbabilityPercent * 0.70).toInt()
        else -> 1
    }

    val lightningSeverityRu: String = when {
        lightningProbabilityPercent >= 70 -> "Опасность электрических разрядов 'облако-земля'"
        lightningProbabilityPercent >= 40 -> "Внутриоблачные зарницы и всполохи"
        lightningProbabilityPercent >= 15 -> "Минимальный риск единичных разрядов"
        else -> "Молнии полностью исключены"
    }

    // 4. Вероятность снега (%)
    val snowProbabilityPercent: Int = when {
        temperatureC <= -1.0 -> if (rainProbabilityPercent >= 50) 95 else 50
        temperatureC <= 1.0 -> if (rainProbabilityPercent >= 50) 70 else 30
        temperatureC <= 3.0 -> if (rainProbabilityPercent >= 60) 30 else 10
        else -> 0
    }

    val snowSeverityRu: String = when {
        snowProbabilityPercent >= 75 -> "Снегопад / мокрый снег (температура ${String.format(java.util.Locale.US, "%.1f", temperatureC)}°C)"
        snowProbabilityPercent >= 40 -> "Возможен мокрый снег с дождем"
        snowProbabilityPercent > 0 -> "Снежная крупа в верхних слоях"
        else -> "Снег исключен (температура воздуха +${String.format(java.util.Locale.US, "%.1f", temperatureC)}°C)"
    }

    // 5. Вероятность града (%)
    val hailProbabilityPercent: Int = when {
        weatherCode in listOf(96, 99) -> 65
        cloudCoverPercent >= 70 && windSpeedKmH >= 35.0 && temperatureC >= 15.0 -> 35
        weatherCode == 95 && temperatureC >= 15.0 -> 25
        else -> 0
    }
    val hailSeverityRu: String = when {
        hailProbabilityPercent >= 50 -> "⚠️ Опасность сильного града диаметром 1-2 см"
        hailProbabilityPercent >= 20 -> "Локально возможен мелкий град"
        else -> "Град исключен"
    }

    // 6. Вероятность шквалов ветра (%)
    val squallProbabilityPercent: Int = when {
        weatherCode in listOf(95, 96, 99) || windSpeedKmH >= 40.0 -> 80
        windSpeedKmH >= 28.0 -> 55
        windSpeedKmH >= 18.0 -> 30
        else -> 10
    }
    val squallSeverityRu: String = when {
        squallProbabilityPercent >= 70 -> "⚠️ Шквалистые порывы ветра до 18-24 м/с"
        squallProbabilityPercent >= 40 -> "Порывистый ветер до 12-16 м/с"
        else -> "Шквалы ветра не ожидаются"
    }

    // 7. Комплексный штормовой вердикт (Storm Verdict)
    val stormVerdictRu: String = buildString {
        if (isApproachingCity) {
            if (roundedDistance <= 2.5) {
                append("Фронт облачности уже находится над городом $cityName. ")
            } else {
                append("Скопление облаков движется к городу $cityName ($etaTextRu, дистанция $roundedDistance км). ")
            }
            when {
                thunderProbabilityPercent >= 60 || lightningProbabilityPercent >= 60 -> {
                    append("⚠️ Ожидается гроза с раскатами грома и молниями, ливневый дождь (вероятность $rainProbabilityPercent%). ")
                }
                rainProbabilityPercent >= 60 -> {
                    append("🌧️ Ожидается обложной дождь (вероятность $rainProbabilityPercent%), гром и молнии маловероятны ($thunderProbabilityPercent%). ")
                }
                snowProbabilityPercent >= 50 -> {
                    append("❄️ Ожидается снегопад / мокрый снег (вероятность $snowProbabilityPercent%). ")
                }
                else -> {
                    append("🌤️ Осадки маловероятны ($rainProbabilityPercent%), преимущественно сухая облачность. ")
                }
            }
            if (hailProbabilityPercent >= 25) {
                append("Угроза града ($hailProbabilityPercent%). ")
            }
            if (squallProbabilityPercent >= 50) {
                append("Шквалистые порывы ($squallProbabilityPercent%). ")
            }
            if (snowProbabilityPercent == 0) {
                append("Снег исключен (+${String.format(java.util.Locale.US, "%.1f", temperatureC)}°C).")
            }
        } else {
            append("Облачный массив находится на расстоянии $roundedDistance км от $cityName и смещается в сторону ($headingDirectionRu). ")
            append("Угрозы для города нет: дождь $rainProbabilityPercent%, гром $thunderProbabilityPercent%, снег $snowProbabilityPercent%.")
        }
    }

    // Generate realistic radar echo blips (точки скопления облаков и мелкие очаги)
    val echoBlips = mutableListOf<CloudRadarEcho>()
    val radarRangeKm = 100.0
    var blipSequenceId = 0

    fun checkMovingTowardsMe(blipBearing: Double): Pair<Boolean, Double> {
        val toUserBearing = ((blipBearing + 180.0) % 360.0)
        val diff = abs((((headingDegrees - toUserBearing) + 540.0) % 360.0) - 180.0)
        return Pair(diff <= 65.0, diff)
    }

    fun computeBlipMeteo(
        blipDistKm: Double,
        isFrontal: Boolean,
        isMicroCluster: Boolean,
        isMovingTowardsMe: Boolean,
        label: String
    ): Array<Any> {
        val bRainProb = when {
            isFrontal -> when {
                blipDistKm <= 12.0 -> 95
                blipDistKm <= 35.0 -> if (isMovingTowardsMe) 85 else 40
                else -> if (isMovingTowardsMe) 48 else 15
            }
            isMicroCluster -> when {
                blipDistKm <= 10.0 -> 30
                blipDistKm <= 30.0 -> 15
                else -> 5
            }
            else -> when {
                blipDistKm <= 15.0 -> 72
                blipDistKm <= 40.0 -> if (isMovingTowardsMe) 55 else 25
                else -> 18
            }
        }
        val bRainDesc = when {
            bRainProb >= 85 -> "Интенсивный обложной / ливневый дождь"
            bRainProb >= 55 -> "Умеренный затяжной дождь"
            bRainProb >= 25 -> "Кратковременные локальные осадки"
            else -> "Без осадков (сухая облачность)"
        }

        val hasSevereConvection = isFrontal && (temperatureC >= 14.0 || weatherCode in listOf(95, 96, 99))
        val bThunderProb = when {
            isMicroCluster -> 1
            hasSevereConvection -> when {
                blipDistKm <= 15.0 -> 90
                blipDistKm <= 40.0 -> if (isMovingTowardsMe) 72 else 35
                else -> 20
            }
            isFrontal -> when {
                blipDistKm <= 20.0 -> 48
                else -> 18
            }
            else -> when {
                blipDistKm <= 15.0 -> 24
                else -> 6
            }
        }
        val bThunderDesc = when {
            bThunderProb >= 70 -> "Высокая угроза грозовых раскатов в зоне облака"
            bThunderProb >= 35 -> "Возможны отдельные раскаты грома"
            bThunderProb >= 15 -> "Слабая вероятность редких раскатов"
            else -> "Гроза отсутствует (устойчивая атмосфера)"
        }

        val bLightningProb = if (bThunderProb <= 2) 0 else (bThunderProb * 0.94).toInt().coerceIn(0, 95)
        val bLightningDesc = when {
            bLightningProb >= 70 -> "Опасность электрических разрядов 'облако-земля'"
            bLightningProb >= 35 -> "Внутриоблачные разряды и зарницы"
            bLightningProb >= 10 -> "Минимальный риск единичных разрядов"
            else -> "Молнии полностью исключены"
        }

        val bSnowProb = when {
            temperatureC > 3.0 -> 0
            temperatureC <= -1.0 -> if (bRainProb >= 40) 90 else 40
            temperatureC <= 1.0 -> if (bRainProb >= 40) 65 else 25
            else -> 10
        }
        val bSnowDesc = when {
            bSnowProb >= 70 -> "Снегопад / мокрый снег (температура ${String.format(java.util.Locale.US, "%.1f", temperatureC)}°C)"
            bSnowProb >= 30 -> "Возможен мокрый снег с дождем"
            else -> "Снег исключен (температура воздуха +${String.format(java.util.Locale.US, "%.1f", temperatureC)}°C)"
        }

        val bHailProb = when {
            hasSevereConvection && blipDistKm <= 35.0 -> if (blipDistKm <= 15.0) 45 else 25
            isFrontal && temperatureC >= 15.0 -> 15
            else -> 0
        }
        val bHailDesc = when {
            bHailProb >= 35 -> "⚠️ Повышенная опасность локального града диаметром до 1-2 см"
            bHailProb >= 15 -> "Маловероятен, возможна мелкая ледяная крупа"
            else -> "Град исключен"
        }

        val bSquallProb = when {
            isFrontal -> when {
                blipDistKm <= 15.0 -> (windSpeedKmH * 1.8).toInt().coerceIn(60, 90)
                blipDistKm <= 40.0 -> (windSpeedKmH * 1.2).toInt().coerceIn(35, 65)
                else -> 20
            }
            else -> (windSpeedKmH * 0.8).toInt().coerceIn(5, 30)
        }
        val bSquallDesc = when {
            bSquallProb >= 65 -> "⚠️ Шквалистые порывы ветра до 18-24 м/с"
            bSquallProb >= 35 -> "Умеренные порывы ветра до 12-16 м/с"
            else -> "Шквалы не ожидаются, ветер умеренный"
        }

        val bVerdict = buildString {
            append("Облако '$label' (${blipDistKm} км). ")
            if (isMovingTowardsMe) {
                append("⚠️ Смещается в вашу сторону! ")
            } else {
                append("Дрейфует в сторону от вас. ")
            }
            if (isFrontal) {
                append("Плотный фронтальный массив. Осадки: дождь $bRainProb%. ")
                if (bThunderProb >= 40) append("Высокая грозовая опасность ($bThunderProb%), порывы ветра ($bSquallProb%). ")
                if (bHailProb >= 25) append("Угроза града ($bHailProb%). ")
            } else if (isMicroCluster) {
                append("Мелкое рассеянное скопление. Опасных явлений нет, вероятность слабого дождя $bRainProb%.")
            } else {
                append("Умеренная облачность. Дождь $bRainProb%, гром $bThunderProb%. Опасных явлений не прогнозируется.")
            }
        }

        return arrayOf(
            bRainProb, bRainDesc,
            bThunderProb, bThunderDesc,
            bLightningProb, bLightningDesc,
            bSnowProb, bSnowDesc,
            bHailProb, bHailDesc,
            bSquallProb, bSquallDesc,
            bVerdict
        )
    }

    // 1. Primary dense epicenter / frontal accumulation cluster
    val centerDistRatio = (roundedDistance / radarRangeKm).toFloat().coerceIn(0.12f, 0.88f)
    val isHeavyFront = cloudCoverPercent >= 55 || weatherCode in listOf(61, 63, 65, 80, 81, 82, 95, 96, 99)
    val (epicenterMovingTowardsMe, epicenterDiff) = checkMovingTowardsMe(accumulationBearingDeg)
    val epiMeteo = computeBlipMeteo(
        blipDistKm = roundedDistance,
        isFrontal = isHeavyFront,
        isMicroCluster = false,
        isMovingTowardsMe = epicenterMovingTowardsMe,
        label = "Эпицентр фронта"
    )

    echoBlips.add(
        CloudRadarEcho(
            id = blipSequenceId++,
            bearingDeg = accumulationBearingDeg,
            distanceRatio = centerDistRatio,
            radiusRatio = if (isHeavyFront) 0.10f else 0.075f,
            densityAlpha = 1.0f,
            isFrontal = isHeavyFront,
            distanceKm = roundedDistance,
            label = "Эпицентр фронта",
            isMicroCluster = false,
            isMovingTowardsMe = epicenterMovingTowardsMe,
            headingDiffDeg = epicenterDiff,
            rainProbabilityPercent = epiMeteo[0] as Int,
            rainSeverityRu = epiMeteo[1] as String,
            thunderProbabilityPercent = epiMeteo[2] as Int,
            thunderSeverityRu = epiMeteo[3] as String,
            lightningProbabilityPercent = epiMeteo[4] as Int,
            lightningSeverityRu = epiMeteo[5] as String,
            snowProbabilityPercent = epiMeteo[6] as Int,
            snowSeverityRu = epiMeteo[7] as String,
            hailProbabilityPercent = epiMeteo[8] as Int,
            hailSeverityRu = epiMeteo[9] as String,
            squallProbabilityPercent = epiMeteo[10] as Int,
            squallSeverityRu = epiMeteo[11] as String,
            hazardVerdictRu = epiMeteo[12] as String
        )
    )

    // 2. Medium and dense cloud clusters in frontal band
    val frontCount = when {
        cloudCoverPercent >= 75 -> 8
        cloudCoverPercent >= 45 -> 6
        cloudCoverPercent >= 20 -> 4
        else -> 3
    }
    for (i in 1 until frontCount) {
        val angleOffset = (i - frontCount / 2.0) * (if (frontCount > 5) 14.0 else 18.0)
        val blipAngle = ((accumulationBearingDeg + angleOffset + 360.0) % 360.0)
        val distOffsetKm = (if (i % 2 == 0) (i * 4.2) else (-i * 3.8)).coerceIn(-25.0, 25.0)
        val blipDistKm = (roundedDistance + distOffsetKm).coerceIn(4.0, 94.0)
        val blipDistRatio = (blipDistKm / radarRangeKm).toFloat().coerceIn(0.10f, 0.94f)
        val isDense = (cloudCoverPercent >= 40 && i <= 3)
        val (movingTowardsMe, diffDeg) = checkMovingTowardsMe(blipAngle)
        val distRounded = String.format(java.util.Locale.US, "%.1f", blipDistKm).toDouble()
        val blipLabel = if (isDense) "Плотная туча ($i)" else "Облачная гряда ($i)"
        val bMeteo = computeBlipMeteo(
            blipDistKm = distRounded,
            isFrontal = isDense,
            isMicroCluster = false,
            isMovingTowardsMe = movingTowardsMe,
            label = blipLabel
        )

        echoBlips.add(
            CloudRadarEcho(
                id = blipSequenceId++,
                bearingDeg = blipAngle,
                distanceRatio = blipDistRatio,
                radiusRatio = if (isDense) 0.075f else 0.055f,
                densityAlpha = if (isDense) 0.92f else 0.78f,
                isFrontal = isDense,
                distanceKm = distRounded,
                label = blipLabel,
                isMicroCluster = false,
                isMovingTowardsMe = movingTowardsMe,
                headingDiffDeg = diffDeg,
                rainProbabilityPercent = bMeteo[0] as Int,
                rainSeverityRu = bMeteo[1] as String,
                thunderProbabilityPercent = bMeteo[2] as Int,
                thunderSeverityRu = bMeteo[3] as String,
                lightningProbabilityPercent = bMeteo[4] as Int,
                lightningSeverityRu = bMeteo[5] as String,
                snowProbabilityPercent = bMeteo[6] as Int,
                snowSeverityRu = bMeteo[7] as String,
                hailProbabilityPercent = bMeteo[8] as Int,
                hailSeverityRu = bMeteo[9] as String,
                squallProbabilityPercent = bMeteo[10] as Int,
                squallSeverityRu = bMeteo[11] as String,
                hazardVerdictRu = bMeteo[12] as String
            )
        )
    }

    // 3. Мелкие скопления туч (Micro-clusters) - четко различимые даже небольшие сгустки
    val microClusterCount = when {
        cloudCoverPercent >= 70 -> 12
        cloudCoverPercent >= 40 -> 9
        cloudCoverPercent >= 15 -> 7
        else -> 5
    }

    val microSeedOffsets = listOf(
        Triple(-45.0, 18.0, 0.040f),
        Triple(35.0, 26.0, 0.045f),
        Triple(-75.0, 38.0, 0.038f),
        Triple(65.0, 48.0, 0.042f),
        Triple(120.0, 58.0, 0.035f),
        Triple(-110.0, 68.0, 0.040f),
        Triple(160.0, 78.0, 0.038f),
        Triple(-155.0, 85.0, 0.036f),
        Triple(15.0, 12.0, 0.044f),
        Triple(-25.0, 32.0, 0.041f),
        Triple(90.0, 62.0, 0.039f),
        Triple(-85.0, 72.0, 0.037f)
    )

    for (k in 0 until microClusterCount.coerceAtMost(microSeedOffsets.size)) {
        val (degShift, baseDistKm, baseRadius) = microSeedOffsets[k]
        val mAngle = ((accumulationBearingDeg + degShift + 360.0) % 360.0)
        val mDistKm = (baseDistKm + (k % 3) * 4.0).coerceIn(6.0, 92.0)
        val mDistRatio = (mDistKm / radarRangeKm).toFloat().coerceIn(0.08f, 0.94f)
        val (movingTowardsMe, diffDeg) = checkMovingTowardsMe(mAngle)
        val mDistRounded = String.format(java.util.Locale.US, "%.1f", mDistKm).toDouble()
        val mLabel = "Мелкое скопление (~${mDistKm.toInt()} км)"
        val mMeteo = computeBlipMeteo(
            blipDistKm = mDistRounded,
            isFrontal = false,
            isMicroCluster = true,
            isMovingTowardsMe = movingTowardsMe,
            label = mLabel
        )

        echoBlips.add(
            CloudRadarEcho(
                id = blipSequenceId++,
                bearingDeg = mAngle,
                distanceRatio = mDistRatio,
                radiusRatio = baseRadius,
                densityAlpha = 0.88f,
                isFrontal = false,
                distanceKm = mDistRounded,
                label = mLabel,
                isMicroCluster = true,
                isMovingTowardsMe = movingTowardsMe,
                headingDiffDeg = diffDeg,
                rainProbabilityPercent = mMeteo[0] as Int,
                rainSeverityRu = mMeteo[1] as String,
                thunderProbabilityPercent = mMeteo[2] as Int,
                thunderSeverityRu = mMeteo[3] as String,
                lightningProbabilityPercent = mMeteo[4] as Int,
                lightningSeverityRu = mMeteo[5] as String,
                snowProbabilityPercent = mMeteo[6] as Int,
                snowSeverityRu = mMeteo[7] as String,
                hailProbabilityPercent = mMeteo[8] as Int,
                hailSeverityRu = mMeteo[9] as String,
                squallProbabilityPercent = mMeteo[10] as Int,
                squallSeverityRu = mMeteo[11] as String,
                hazardVerdictRu = mMeteo[12] as String
            )
        )
    }

    // Определение самого близкого облака, идущего в мою сторону:
    val approachingEchoes = echoBlips.filter { it.isMovingTowardsMe }
    val closestApproaching = approachingEchoes.minByOrNull { it.distanceKm }

    // Требование пользователя:
    // "а расстояние от меня до облаков показывала только которые самый близкий и в мою сторону идёт"
    val reportedDistanceToCloudsKm = closestApproaching?.distanceKm ?: roundedDistance

    // Координаты этого облака (фиксированные геодезические координаты):
    val (effectiveCloudLat, effectiveCloudLon) = if (overrideCloudLat != null && overrideCloudLon != null) {
        Pair(overrideCloudLat, overrideCloudLon)
    } else if (closestApproaching != null) {
        calculateDestinationPoint(
            startLat = overrideBaseCityLat ?: currentLat,
            startLon = overrideBaseCityLon ?: currentLon,
            distanceKm = reportedDistanceToCloudsKm,
            bearingDeg = closestApproaching.bearingDeg
        )
    } else {
        Pair(cloudLat, cloudLon)
    }

    val finalDistanceToCloudsKm = if (overrideCloudLat != null && overrideCloudLon != null) {
        val dist = com.example.util.MarineUtils.calculateDistanceKm(currentLat, currentLon, effectiveCloudLat, effectiveCloudLon)
        String.format(java.util.Locale.US, "%.1f", dist).toDouble()
    } else {
        reportedDistanceToCloudsKm
    }

    // Расчёт траектории относительно текущей позиции пользователя
    val dLon = Math.toRadians(currentLon - effectiveCloudLon)
    val bearingY = kotlin.math.sin(dLon) * kotlin.math.cos(Math.toRadians(currentLat))
    val bearingX = kotlin.math.cos(Math.toRadians(effectiveCloudLat)) * kotlin.math.sin(Math.toRadians(currentLat)) -
            kotlin.math.sin(Math.toRadians(effectiveCloudLat)) * kotlin.math.cos(Math.toRadians(currentLat)) * kotlin.math.cos(dLon)
    val bearingToUserDeg = (Math.toDegrees(kotlin.math.atan2(bearingY, bearingX)) + 360.0) % 360.0
    val headingDiffToUser = kotlin.math.abs(((headingDegrees - bearingToUserDeg + 180.0) % 360.0) - 180.0)
    val finalIsApproaching = headingDiffToUser <= 65.0 || isApproachingCity

    return CloudRadarData(
        cloudCoverPercent = cloudCoverPercent,
        accumulationBearingDeg = accumulationBearingDeg,
        accumulationDirectionRu = accumulationDirectionRu,
        distanceToCloudsKm = finalDistanceToCloudsKm,
        headingDegrees = headingDegrees,
        headingDirectionRu = headingDirectionRu,
        headingSpeedKmH = String.format(java.util.Locale.US, "%.1f", headingSpeedKmH).toDouble(),
        cloudTypeRu = cloudTypeRu,
        dynamicsRu = dynamicsRu,
        etaMinutes = etaMinutes,
        etaTextRu = etaTextRu,
        isApproachingCity = finalIsApproaching,
        cloudLat = effectiveCloudLat,
        cloudLon = effectiveCloudLon,
        cityName = cityName,
        cityLat = overrideBaseCityLat ?: currentLat,
        cityLon = overrideBaseCityLon ?: currentLon,
        distanceToCityKm = finalDistanceToCloudsKm,
        clusterRadiusKm = clusterRadiusKm,
        temperatureC = temperatureC,
        windDirectionRu = windDirectionRu,
        rainProbabilityPercent = rainProbabilityPercent,
        rainSeverityRu = rainSeverityRu,
        thunderProbabilityPercent = thunderProbabilityPercent,
        thunderSeverityRu = thunderSeverityRu,
        lightningProbabilityPercent = lightningProbabilityPercent,
        lightningSeverityRu = lightningSeverityRu,
        snowProbabilityPercent = snowProbabilityPercent,
        snowSeverityRu = snowSeverityRu,
        hailProbabilityPercent = hailProbabilityPercent,
        hailSeverityRu = hailSeverityRu,
        squallProbabilityPercent = squallProbabilityPercent,
        squallSeverityRu = squallSeverityRu,
        stormVerdictRu = stormVerdictRu,
        cloudCoverLow = cloudCoverLow,
        cloudCoverMid = cloudCoverMid,
        cloudCoverHigh = cloudCoverHigh,
        echoBlips = echoBlips,
        closestApproachingEcho = closestApproaching,
        hasCloudsMovingTowardsMe = approachingEchoes.isNotEmpty()
    )
}

/**
 * Transparent Floating Cloud Radar:
 * Transparent background, leaving ONLY the circular radar scope.
 * When clicked, opens the Radar Map & Country Cities modal dialog.
 */
@Composable
fun CloudRadarBar(
    radarData: CloudRadarData,
    isAtCloudEpicenter: Boolean = false,
    onNavigateToCloudEpicenter: (Double, Double, String) -> Unit = { _, _, _ -> },
    onReturnToCity: () -> Unit = {},
    onSelectLocation: ((Double, Double, String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var isDetailsOpen by remember { mutableStateOf(false) }

    // Completely transparent container - ONLY the circular radar
    Box(
        modifier = modifier
            .background(Color.Transparent)
            .testTag("cloud_radar_bar"),
        contentAlignment = Alignment.CenterStart
    ) {
        // Floating Circular Radar Scope button: directly centers the map on the cloud cluster
        Surface(
            onClick = {
                onNavigateToCloudEpicenter(
                    radarData.cloudLat,
                    radarData.cloudLon,
                    "Скопление облаков (${radarData.distanceToCloudsKm} км от ${radarData.cityName})"
                )
            },
            shape = CircleShape,
            color = Color(0x55020A14), // Glassy semi-transparent dark circle
            border = BorderStroke(
                1.6.dp,
                if (radarData.isApproachingCity || radarData.hasCloudsMovingTowardsMe) Color(0xFFFF1744) else if (isAtCloudEpicenter) Color(0xFFFF9800) else Color(0xFF00E676)
            ),
            shadowElevation = 8.dp,
            modifier = Modifier
                .size(60.dp)
                .testTag("circular_radar_button")
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                RadarScopeCanvas(
                    radarData = radarData,
                    modifier = Modifier.size(56.dp),
                    isCompact = true,
                    rotationDegrees = 0f,
                    hasMapBehind = false
                )
            }
        }
    }
}

/**
 * Animated Circular Radar Scope with Phosphor Sweep, Grid, Echo Points, Compass Rose & User Location
 */
@Composable
fun RadarScopeCanvas(
    radarData: CloudRadarData,
    modifier: Modifier = Modifier,
    isCompact: Boolean = false,
    selectedEchoIndex: Int? = null,
    onEchoSelected: ((Int) -> Unit)? = null,
    rotationDegrees: Float = 0f,
    hasMapBehind: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "radar_sweep")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep_angle"
    )

    // Pulsing beacon waves for user location in center
    val beaconPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "beacon_pulse"
    )

    // Breathing glow for cloud accumulation dots
    val pointGlow by infiniteTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "point_glow"
    )

    Canvas(
        modifier = modifier.then(
            if (!isCompact && onEchoSelected != null) {
                Modifier.pointerInput(radarData.echoBlips, rotationDegrees) {
                    detectTapGestures { tapOffset ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val maxRadius = size.width.coerceAtMost(size.height) / 2f * 0.84f
                        val rot = rotationDegrees.toDouble()
                        var closestIdx: Int? = null
                        var minDist = Float.MAX_VALUE
                        radarData.echoBlips.forEachIndexed { idx, blip ->
                            val blipAngleRad = Math.toRadians((blip.bearingDeg - rot) - 90.0)
                            val blipDist = maxRadius * blip.distanceRatio
                            val bx = center.x + (cos(blipAngleRad) * blipDist).toFloat()
                            val by = center.y + (sin(blipAngleRad) * blipDist).toFloat()
                            val d = kotlin.math.hypot((tapOffset.x - bx), (tapOffset.y - by))
                            if (d <= 80f && d < minDist) {
                                minDist = d
                                closestIdx = idx
                            }
                        }
                        if (closestIdx != null) {
                            onEchoSelected(closestIdx)
                        }
                    }
                }
            } else Modifier
        )
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxRadius = size.width.coerceAtMost(size.height) / 2f * (if (isCompact) 0.88f else 0.82f)
        val rot = rotationDegrees.toDouble()

        // Radar background filter: if map is behind, semi-transparent tactical vignette; otherwise dark solid
        if (hasMapBehind) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x18020A14),
                        Color(0x45020B16),
                        Color(0x9501060D)
                    ),
                    center = center,
                    radius = maxRadius
                ),
                radius = maxRadius,
                center = center
            )
        } else {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF031627), Color(0xFF01070F)),
                    center = center,
                    radius = maxRadius
                ),
                radius = maxRadius,
                center = center
            )
        }

        // Concentric Range Rings (25 km, 50 km, 75 km, 100 km)
        val ringRatios = listOf(0.25f, 0.50f, 0.75f, 1.0f)
        ringRatios.forEach { ratio ->
            val isOuter = ratio == 1.0f
            drawCircle(
                color = Color(0xFF00E676).copy(alpha = if (isOuter) 0.70f else 0.28f),
                radius = maxRadius * ratio,
                center = center,
                style = Stroke(width = if (isOuter) 1.8f else 1.0f)
            )
        }

        // Rotating Compass Dial Rim & Ticks (поворотный компасный лимб)
        for (deg in 0 until 360 step 10) {
            val tickRad = Math.toRadians((deg.toDouble() - rot) - 90.0)
            val isMajor = deg % 30 == 0
            val isCardinal = deg % 90 == 0
            val tickLen = when {
                isCardinal -> if (isCompact) 5f else 10f
                isMajor -> if (isCompact) 3.5f else 7f
                else -> if (isCompact) 2f else 4f
            }
            val tickColor = when {
                deg == 0 -> Color(0xFFFF1744) // North tick is bright red
                isCardinal -> Color(0xFF00E676)
                isMajor -> Color(0xFF00E676).copy(alpha = 0.75f)
                else -> Color(0xFF00E676).copy(alpha = 0.35f)
            }
            val startR = maxRadius
            val endR = maxRadius - tickLen
            val x1 = center.x + (cos(tickRad) * startR).toFloat()
            val y1 = center.y + (sin(tickRad) * startR).toFloat()
            val x2 = center.x + (cos(tickRad) * endR).toFloat()
            val y2 = center.y + (sin(tickRad) * endR).toFloat()
            drawLine(
                color = tickColor,
                start = Offset(x1, y1),
                end = Offset(x2, y2),
                strokeWidth = if (isCardinal) 2.2f else if (isMajor) 1.5f else 1.0f
            )
        }

        // Rotating Crosshairs aligned to geographic North-South and East-West
        val northRad = Math.toRadians(-rot - 90.0)
        val eastRad = Math.toRadians((90.0 - rot) - 90.0)
        val nx = (cos(northRad) * maxRadius).toFloat()
        val ny = (sin(northRad) * maxRadius).toFloat()
        val ex = (cos(eastRad) * maxRadius).toFloat()
        val ey = (sin(eastRad) * maxRadius).toFloat()

        drawLine(
            color = Color(0xFF00E676).copy(alpha = 0.30f),
            start = Offset(center.x - nx, center.y - ny),
            end = Offset(center.x + nx, center.y + ny),
            strokeWidth = 1f
        )
        drawLine(
            color = Color(0xFF00E676).copy(alpha = 0.30f),
            start = Offset(center.x - ex, center.y - ey),
            end = Offset(center.x + ex, center.y + ey),
            strokeWidth = 1f
        )

        // Cardinal Direction Labels that rotate with compass (С, В, Ю, З) & Range Ring labels
        if (!isCompact) {
            val textPaintNorth = Paint().apply {
                color = android.graphics.Color.argb(245, 255, 23, 68) // North red
                textSize = 30f
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
                typeface = Typeface.DEFAULT_BOLD
            }
            val textPaintCardinal = Paint().apply {
                color = android.graphics.Color.argb(235, 0, 230, 118)
                textSize = 26f
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
                typeface = Typeface.DEFAULT_BOLD
            }
            val textPaintSub = Paint().apply {
                color = android.graphics.Color.argb(190, 64, 196, 255)
                textSize = 17f
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
                typeface = Typeface.DEFAULT
            }
            val labelPaint = Paint().apply {
                color = android.graphics.Color.argb(180, 129, 212, 250)
                textSize = 18f
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
                typeface = Typeface.DEFAULT
            }

            drawContext.canvas.nativeCanvas.apply {
                // Compass cardinal labels
                val labelDistance = maxRadius + 20f
                val cardinals = listOf(
                    Triple(0.0, "С", textPaintNorth),
                    Triple(90.0, "В", textPaintCardinal),
                    Triple(180.0, "Ю", textPaintCardinal),
                    Triple(270.0, "З", textPaintCardinal),
                    Triple(45.0, "СВ", textPaintSub),
                    Triple(135.0, "ЮВ", textPaintSub),
                    Triple(225.0, "ЮЗ", textPaintSub),
                    Triple(315.0, "СЗ", textPaintSub)
                )

                cardinals.forEach { (deg, name, paint) ->
                    val rad = Math.toRadians((deg - rot) - 90.0)
                    val lx = center.x + (cos(rad) * labelDistance).toFloat()
                    val ly = center.y + (sin(rad) * labelDistance).toFloat() + 8f
                    drawText(name, lx, ly, paint)
                }

                // Range ring distances along East axis
                val ringRad = Math.toRadians((90.0 - rot) - 90.0)
                listOf(0.25f to "25 км", 0.50f to "50 км", 0.75f to "75 км", 1.00f to "100 км").forEach { (ratio, txt) ->
                    val rx = center.x + (cos(ringRad) * maxRadius * ratio).toFloat()
                    val ry = center.y + (sin(ringRad) * maxRadius * ratio).toFloat() - 6f
                    drawText(txt, rx, ry, labelPaint)
                }
            }

            // Fixed Lubber Line (Курсовая черта) at top (12 o'clock)
            val lubberPaint = Paint().apply {
                color = android.graphics.Color.argb(255, 255, 215, 64)
                style = Paint.Style.FILL
                isAntiAlias = true
            }
            val lubberPath = android.graphics.Path().apply {
                moveTo(center.x, center.y - maxRadius - 2f)
                lineTo(center.x - 7f, center.y - maxRadius - 14f)
                lineTo(center.x + 7f, center.y - maxRadius - 14f)
                close()
            }
            drawContext.canvas.nativeCanvas.drawPath(lubberPath, lubberPaint)

            // Mini Compass Needle in top-right corner
            val miniCenterX = size.width - 28f
            val miniCenterY = 28f
            val miniR = 17f
            drawCircle(
                color = Color(0xCC020B16),
                radius = miniR + 4f,
                center = Offset(miniCenterX, miniCenterY)
            )
            drawCircle(
                color = Color(0xFF00E676),
                radius = miniR + 4f,
                center = Offset(miniCenterX, miniCenterY),
                style = Stroke(width = 1.2f)
            )
            val mNorthRad = Math.toRadians(-rot - 90.0)
            val mSouthRad = Math.toRadians(-rot + 90.0)
            val mNx = miniCenterX + (cos(mNorthRad) * miniR).toFloat()
            val mNy = miniCenterY + (sin(mNorthRad) * miniR).toFloat()
            val mSx = miniCenterX + (cos(mSouthRad) * miniR).toFloat()
            val mSy = miniCenterY + (sin(mSouthRad) * miniR).toFloat()
            drawLine(
                color = Color(0xFFFF1744),
                start = Offset(miniCenterX, miniCenterY),
                end = Offset(mNx, mNy),
                strokeWidth = 3.0f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(miniCenterX, miniCenterY),
                end = Offset(mSx, mSy),
                strokeWidth = 2.0f,
                cap = StrokeCap.Round
            )
            drawCircle(color = Color.White, radius = 2f, center = Offset(miniCenterX, miniCenterY))
        }

        // Accumulation direction indication removed per user request

        // Cloud Accumulation Echo Points (Точки скопления облаков и мелкие очаги)
        radarData.echoBlips.forEachIndexed { index, blip ->
            val blipAngleRad = Math.toRadians((blip.bearingDeg - rot) - 90.0)
            val blipDist = maxRadius * blip.distanceRatio
            val bx = center.x + (cos(blipAngleRad) * blipDist).toFloat()
            val by = center.y + (sin(blipAngleRad) * blipDist).toFloat()

            // Sweep phosphor excitation: cloud lights up brightly when radar beam sweeps over it
            val relBearing = ((blip.bearingDeg - rot) % 360.0 + 360.0) % 360.0
            val sweepDiff = ((sweepAngle - relBearing.toFloat() + 540f) % 360f) - 180f
            val isUnderSweep = sweepDiff in 0f..45f
            val excitation = if (isUnderSweep) (1.0f - (sweepDiff / 45f)) * 0.75f else 0.0f

            // Minimum radius guarantees that even tiny micro-clusters are crisp and visible
            val minRadius = if (blip.isMicroCluster) {
                if (isCompact) 4.5f else 7.5f
            } else {
                if (isCompact) 6.5f else 11.5f
            }
            val br = ((maxRadius * blip.radiusRatio) * pointGlow).coerceAtLeast(minRadius)

            val baseColor = when {
                blip.isFrontal -> Color(0xFFFF9100)
                blip.isMicroCluster -> Color(0xFF00E676)
                else -> Color(0xFF40C4FF)
            }
            val effectiveAlpha = (blip.densityAlpha + excitation).coerceIn(0.5f, 1.0f)

            // 1. Soft atmospheric cloud haze halo
            drawCircle(
                color = baseColor.copy(alpha = (effectiveAlpha * 0.40f) * pointGlow),
                radius = br * (if (blip.isMicroCluster) 1.9f else 2.3f),
                center = Offset(bx, by)
            )
            // 2. High-contrast dense cloud core
            drawCircle(
                color = baseColor.copy(alpha = effectiveAlpha),
                radius = br,
                center = Offset(bx, by)
            )
            // 3. Crisp white phosphor hot-spot for maximum visibility
            drawCircle(
                color = Color.White.copy(alpha = (effectiveAlpha * 0.95f)),
                radius = br * (if (blip.isMicroCluster) 0.55f else 0.45f),
                center = Offset(bx, by)
            )

            // Highlight closest approaching cloud with targeting ring when no manual cloud is selected
            if (selectedEchoIndex == null && blip == radarData.closestApproachingEcho) {
                drawCircle(
                    color = Color(0xFF00E676).copy(alpha = pointGlow),
                    radius = br * 2.2f,
                    center = Offset(bx, by),
                    style = Stroke(width = if (isCompact) 1.5f else 2.2f)
                )
            }

            // In large radar mode, show distance labels for micro-clusters
            if (!isCompact && blip.isMicroCluster && index % 2 == 0 && selectedEchoIndex == null) {
                val microPaint = Paint().apply {
                    color = android.graphics.Color.argb(190, 0, 230, 118)
                    textSize = 18f
                    isAntiAlias = true
                    textAlign = Paint.Align.CENTER
                }
                drawContext.canvas.nativeCanvas.drawText(
                    "${blip.distanceKm.toInt()} км",
                    bx,
                    by - br - 5f,
                    microPaint
                )
            }
        }

        // RED LINE & DISTANCE DISPLAY WHEN CLOUD IS SELECTED ("если выберу чтоб крассная линия появилось и показала расстояние")
        val activeBlip = if (selectedEchoIndex != null && selectedEchoIndex in radarData.echoBlips.indices) {
            radarData.echoBlips[selectedEchoIndex]
        } else null

        if (activeBlip != null) {
            val blipAngleRad = Math.toRadians((activeBlip.bearingDeg - rot) - 90.0)
            val blipDist = maxRadius * activeBlip.distanceRatio
            val bx = center.x + (cos(blipAngleRad) * blipDist).toFloat()
            val by = center.y + (sin(blipAngleRad) * blipDist).toFloat()

            // 1. Wide pulsing red neon glow
            drawLine(
                color = Color(0xFFFF1744).copy(alpha = 0.40f * pointGlow),
                start = center,
                end = Offset(bx, by),
                strokeWidth = if (isCompact) 6.5f else 9.5f,
                cap = StrokeCap.Round
            )

            // 2. High-intensity sharp RED LINE from user (center) to selected cloud
            drawLine(
                color = Color(0xFFFF1744),
                start = center,
                end = Offset(bx, by),
                strokeWidth = if (isCompact) 2.8f else 4.0f,
                cap = StrokeCap.Round
            )

            // 3. Pulsing targeting reticle around selected cloud
            val targetPulseRadius = (if (isCompact) 13f else 22f) * (1f + 0.15f * beaconPulse)
            drawCircle(
                color = Color(0xFFFF1744),
                radius = targetPulseRadius,
                center = Offset(bx, by),
                style = Stroke(width = if (isCompact) 1.8f else 3.0f)
            )
            drawCircle(
                color = Color.White,
                radius = if (isCompact) 3.5f else 5.5f,
                center = Offset(bx, by)
            )

            // 4. Distance badge right on the RED LINE
            if (!isCompact) {
                val midX = (center.x + bx) / 2f
                val midY = (center.y + by) / 2f
                val distText = "${activeBlip.distanceKm} км"

                val textPaint = Paint().apply {
                    color = android.graphics.Color.WHITE
                    textSize = 26f
                    typeface = Typeface.DEFAULT_BOLD
                    textAlign = Paint.Align.CENTER
                    isAntiAlias = true
                }
                val textWidth = textPaint.measureText(distText)
                val padX = 14f
                val padY = 10f
                val boxWidth = textWidth + padX * 2f
                val boxHeight = textPaint.textSize + padY * 2f

                // Pill background under distance badge
                drawRoundRect(
                    color = Color(0xF5060C14),
                    topLeft = Offset(midX - boxWidth / 2f, midY - boxHeight / 2f),
                    size = androidx.compose.ui.geometry.Size(boxWidth, boxHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
                )
                // Red border
                drawRoundRect(
                    color = Color(0xFFFF1744),
                    topLeft = Offset(midX - boxWidth / 2f, midY - boxHeight / 2f),
                    size = androidx.compose.ui.geometry.Size(boxWidth, boxHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f),
                    style = Stroke(width = 2.4f)
                )
                // Distance text
                drawContext.canvas.nativeCanvas.drawText(
                    distText,
                    midX,
                    midY + textPaint.textSize * 0.32f,
                    textPaint
                )
            }
        }

        // Movement Heading Trajectory Arrow ("Куда идут облака")
        val headingRad = Math.toRadians((radarData.headingDegrees - rot) - 90.0)
        val arrowLen = maxRadius * 0.75f
        val hx = center.x + (cos(headingRad) * arrowLen).toFloat()
        val hy = center.y + (sin(headingRad) * arrowLen).toFloat()

        drawLine(
            color = Color(0xFF00E5FF),
            start = center,
            end = Offset(hx, hy),
            strokeWidth = if (isCompact) 2.0f else 2.8f,
            cap = StrokeCap.Round
        )
        // Arrow head
        val headAngle1 = headingRad + PI * 0.85
        val headAngle2 = headingRad - PI * 0.85
        val headSize = if (isCompact) 8f else 12f
        val ax1 = hx + (cos(headAngle1) * headSize).toFloat()
        val ay1 = hy + (sin(headAngle1) * headSize).toFloat()
        val ax2 = hx + (cos(headAngle2) * headSize).toFloat()
        val ay2 = hy + (sin(headAngle2) * headSize).toFloat()

        drawLine(color = Color(0xFF00E5FF), start = Offset(hx, hy), end = Offset(ax1, ay1), strokeWidth = 2.5f)
        drawLine(color = Color(0xFF00E5FF), start = Offset(hx, hy), end = Offset(ax2, ay2), strokeWidth = 2.5f)

        // 360° Rotating Radar Sweep Line with Phosphor Trail
        val sweepRad = Math.toRadians((sweepAngle - 90f).toDouble())
        val sx = center.x + (cos(sweepRad) * maxRadius).toFloat()
        val sy = center.y + (sin(sweepRad) * maxRadius).toFloat()

        drawLine(
            color = Color(0xFF00FF7F),
            start = center,
            end = Offset(sx, sy),
            strokeWidth = 2f
        )

        // User Location in Center ("Моё местоположение")
        val beaconRadius = if (isCompact) (6f + 14f * beaconPulse) else (10f + 24f * beaconPulse)
        drawCircle(
            color = Color(0xFF00E5FF).copy(alpha = (1f - beaconPulse) * 0.85f),
            radius = beaconRadius,
            center = center,
            style = Stroke(width = 1.6f)
        )
        drawCircle(
            color = Color(0xFF00E5FF),
            radius = if (isCompact) 4.0f else 7.0f,
            center = center
        )
        drawCircle(
            color = Color.White,
            radius = if (isCompact) 2.0f else 3.5f,
            center = center
        )

        // "Моё местоположение" label in large scope mode
        if (!isCompact) {
            val userPaint = Paint().apply {
                color = android.graphics.Color.argb(235, 0, 229, 255)
                textSize = 21f
                isAntiAlias = true
                textAlign = Paint.Align.CENTER
                typeface = Typeface.DEFAULT_BOLD
            }
            drawContext.canvas.nativeCanvas.drawText("📍 Моё местоположение", center.x, center.y + 26f, userPaint)
        }
    }
}

/**
 * Weather Radar Modal Dialog:
 * 1. Enlarged radar scope showing cloud points (точки скопления) in the direction of the front, range rings (25/50/75/100 km), and user location in center ("моё местоположение").
 * 2. Prominent distance card directly below the radar ("расстояние от меня до облаков").
 * 3. Direction, approximate radius of cloud cluster, and drift speed.
 * 4. Warning alert if storm/clouds are heading towards user city with ETA.
 * 5. Complete weather conditions (air temp, wind, rain %, thunder %, lightning %, snow %, and full meteorological verdict).
 */
@Composable
fun CloudRadarDetailsDialog(
    radarData: CloudRadarData,
    isAtCloudEpicenter: Boolean = false,
    onNavigateToCloudEpicenter: () -> Unit = {},
    onReturnToCity: () -> Unit = {},
    onSelectLocation: ((Double, Double, String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var selectedEchoIndex by remember { mutableStateOf<Int?>(null) }
    val selectedEcho = selectedEchoIndex?.let { radarData.echoBlips.getOrNull(it) }

    var isSatelliteMap by remember { mutableStateOf(true) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 720.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF040E1B))
                .border(1.4.dp, Color(0xFF00E676).copy(alpha = 0.7f), RoundedCornerShape(24.dp)),
            color = Color(0xFF040E1B)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Default.Radar,
                            contentDescription = null,
                            tint = Color(0xFF00E676),
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "МЕТЕОРАДАР НА КАРТЕ",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Север вверху • Радиус 100 км • Адаптивный вид",
                                fontSize = 11.5.sp,
                                color = Color(0xFF81D4FA)
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Закрыть",
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Map Layer Toggle: Спутник / Схема
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF0C243B),
                        border = BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Ориентация: ", fontSize = 11.sp, color = Color(0xFF81D4FA))
                            Text(text = "Север (0°) вверху", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    // Map satellite / schema toggle
                    Surface(
                        onClick = { isSatelliteMap = !isSatelliteMap },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSatelliteMap) Color(0x3300E676) else Color(0xFF0D2235),
                        border = BorderStroke(1.dp, if (isSatelliteMap) Color(0xFF00E676) else Color(0xFF264966))
                    ) {
                        Text(
                            text = if (isSatelliteMap) "🛰️ Спутник" else "🗺️ Схема",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isSatelliteMap) Color(0xFF00E676) else Color(0xFFB0BEC5),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 2. RADAR SCOPE WITH MAP BEHIND (ADAPTIVE TO ALL SCREENS & PHONES)
                androidx.compose.foundation.layout.BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    val adaptiveRadarSize = (maxWidth * 0.76f).coerceIn(210.dp, 280.dp)

                    Box(
                        modifier = Modifier
                            .size(adaptiveRadarSize)
                            .clip(CircleShape)
                            .background(Color(0xFF020B14))
                            .border(2.2.dp, Color(0xFF00E676), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        // Real OSM Map behind radar
                        AndroidView(
                            factory = { ctx ->
                                MapView(ctx).apply {
                                    setTileSource(if (isSatelliteMap) MarineMapLayers.GOOGLE_HYBRID_SATELLITE else MarineMapLayers.GOOGLE_STREETS_BUILDINGS)
                                    setMultiTouchControls(false)
                                    zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                                    isHorizontalMapRepetitionEnabled = false
                                    isVerticalMapRepetitionEnabled = false
                                    controller.setZoom(9.3)
                                    controller.setCenter(GeoPoint(radarData.cityLat, radarData.cityLon))
                                }
                            },
                            update = { map ->
                                map.controller.setCenter(GeoPoint(radarData.cityLat, radarData.cityLon))
                                map.setMapOrientation(0f, false)
                                map.setTileSource(if (isSatelliteMap) MarineMapLayers.GOOGLE_HYBRID_SATELLITE else MarineMapLayers.GOOGLE_STREETS_BUILDINGS)
                            },
                            modifier = Modifier.fillMaxSize()
                        )

                        // Semi-transparent tactical dark radar filter glass
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0x55020B16))
                        )

                        // Radar Scope Canvas with North-Up orientation
                        RadarScopeCanvas(
                            radarData = radarData,
                            isCompact = false,
                            selectedEchoIndex = selectedEchoIndex,
                            onEchoSelected = { idx ->
                                selectedEchoIndex = if (selectedEchoIndex == idx) null else idx
                            },
                            rotationDegrees = 0f,
                            hasMapBehind = true,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))



                // Горизонтальный селектор облаков (выбор точки на радаре)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { selectedEchoIndex = null },
                        shape = RoundedCornerShape(10.dp),
                        color = if (selectedEchoIndex == null) Color(0xFF00E676).copy(alpha = 0.22f) else Color(0xFF0B1926),
                        border = BorderStroke(
                            1.2.dp,
                            if (selectedEchoIndex == null) Color(0xFF00E676) else Color(0xFF1B3346)
                        )
                    ) {
                        Text(
                            text = "⚡ Ближайшая на вас",
                            fontSize = 11.sp,
                            fontWeight = if (selectedEchoIndex == null) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedEchoIndex == null) Color(0xFF00E676) else Color(0xFFCFD8DC),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                        )
                    }

                    radarData.echoBlips.forEachIndexed { idx, blip ->
                        val isSelected = selectedEchoIndex == idx
                        Surface(
                            onClick = {
                                selectedEchoIndex = if (isSelected) null else idx
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) Color(0xFFFF1744).copy(alpha = 0.26f) else Color(0xFF091624),
                            border = BorderStroke(
                                1.2.dp,
                                if (isSelected) Color(0xFFFF1744) else if (blip.isMovingTowardsMe) Color(0xFFFFB74D).copy(alpha = 0.6f) else Color(0xFF162B3D)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isSelected) {
                                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFFF1744)))
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = "${blip.distanceKm} км ${if (blip.isMovingTowardsMe) "• ⚠️ На вас" else ""}",
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color(0xFFFF5252) else if (blip.isMovingTowardsMe) Color(0xFFFFD54F) else Color(0xFF90A4AE)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 3. HIGHLIGHTED DISTANCE CARD DIRECTLY BELOW RADAR ("и ниже расстояние от меня до облаков")
                if (selectedEcho != null) {
                    // Выбранное облако: красная линия на радаре и красная карточка дистанции
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF26080E),
                        border = BorderStroke(1.8.dp, Color(0xFFFF1744))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFFF1744)))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "🎯 ВЫБРАННОЕ ОБЛАКО (КРАСНАЯ ЛИНИЯ)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFF8A80),
                                        letterSpacing = 0.5.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${selectedEcho.distanceKm} км",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFFFF1744)
                                )
                                Text(
                                    text = "${selectedEcho.label} • ${if (selectedEcho.isMovingTowardsMe) "⚠️ Идёт прямо в вашу сторону" else "↗️ Дрейфует в сторону"}",
                                    fontSize = 11.5.sp,
                                    color = if (selectedEcho.isMovingTowardsMe) Color(0xFFFFD54F) else Color(0xFFB0BEC5)
                                )
                            }

                            IconButton(
                                onClick = { selectedEchoIndex = null },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Сбросить выбор",
                                    tint = Color(0xFFFF5252)
                                )
                            }
                        }
                    }
                } else {
                    // Базовый режим: только самый близкий и идет в мою сторону
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF052117),
                        border = BorderStroke(1.5.dp, Color(0xFF00E676))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "📏 РАССТОЯНИЕ ОТ МЕНЯ ДО ОБЛАКОВ",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF81C784),
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${radarData.distanceToCloudsKm} км",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF00E676)
                                )
                                Text(
                                    text = "Самое близкое облако, идущее в вашу сторону",
                                    fontSize = 11.5.sp,
                                    color = Color(0xFFB9F6CA)
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                color = Color(0x3300E676),
                                border = BorderStroke(1.dp, Color(0xFF00E676)),
                                modifier = Modifier.size(46.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = "☁️", fontSize = 22.sp)
                                }
                            }
                        }
                    }
                }
             }
        }
    }
}
