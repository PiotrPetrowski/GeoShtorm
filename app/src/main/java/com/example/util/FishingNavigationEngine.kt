package com.example.util

import android.location.Location
import org.osmdroid.util.GeoPoint
import java.util.Calendar
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

data class ShorelineResult(
    val distanceMeters: Double,
    val formattedDistance: String,
    val nearestShorePoint: GeoPoint,
    val bearingToShore: Double,
    val isNearSea: Boolean
)

data class SolunarActivity(
    val scorePercent: Int,
    val ratingText: String,
    val ratingColorHex: Long,
    val morningPeak: String,
    val eveningPeak: String,
    val moonPhaseName: String,
    val pressureStatus: String,
    val factors: List<String>
)

data class SafetyAlert(
    val id: String,
    val title: String,
    val description: String,
    val severity: AlertSeverity,
    val iconEmoji: String
)

enum class AlertSeverity {
    INFO,
    WARNING,
    CRITICAL
}

object FishingNavigationEngine {

    // Detailed coastline coordinates along the Black Sea (Georgia and nearby)
    val BLACK_SEA_COASTLINE_POINTS = listOf(
        GeoPoint(41.5220, 41.5470), // Sarpi (border)
        GeoPoint(41.5350, 41.5550), // Kvariati cliffs
        GeoPoint(41.5430, 41.5620), // Kvariati beach
        GeoPoint(41.5600, 41.5660), // Gonio fortress coast
        GeoPoint(41.5720, 41.5700), // Gonio
        GeoPoint(41.6050, 41.5830), // Chorokhi mouth south
        GeoPoint(41.6090, 41.5850), // Chorokhi mouth north
        GeoPoint(41.6150, 41.5890), // Batumi Airport runway coast
        GeoPoint(41.6250, 41.5950), // Batumi Airport coast
        GeoPoint(41.6340, 41.6080), // Aquapark Batumi
        GeoPoint(41.6420, 41.6180), // Batumi New Boulevard
        GeoPoint(41.6490, 41.6250), // Dolphinarium / Seaside Park
        GeoPoint(41.6540, 41.6320), // Batumi Pier / Boulevard
        GeoPoint(41.6560, 41.6360), // Batumi Seaport / Old Boulevard
        GeoPoint(41.6565, 41.6385), // Alphabet Tower / Miracle Park
        GeoPoint(41.6620, 41.6450), // Batumi Port cape / Lighthouse
        GeoPoint(41.6640, 41.6550), // Batumi Industrial Port
        GeoPoint(41.6780, 41.6750), // Makhinjauri
        GeoPoint(41.6930, 41.7050), // Mtsvane Kontskhi / Botanical Garden
        GeoPoint(41.7100, 41.7200), // Chakvi
        GeoPoint(41.7450, 41.7400), // Tsikhisdziri
        GeoPoint(41.8150, 41.7700), // Kobuleti South
        GeoPoint(41.8280, 41.7750), // Kobuleti Center
        GeoPoint(41.8700, 41.7820), // Kobuleti North
        GeoPoint(41.9100, 41.7750), // Shekvetili
        GeoPoint(41.9400, 41.7600), // Kaprovani
        GeoPoint(41.9950, 41.7550), // Ureki Magnetic Sands
        GeoPoint(42.0650, 41.7300), // Grigoleti
        GeoPoint(42.0950, 41.6900), // Maltakva (Poti South)
        GeoPoint(42.1450, 41.6550), // Poti Port / Rioni mouth
        GeoPoint(42.2000, 41.6200), // Poti North
        GeoPoint(42.3400, 41.5700), // Kulevi
        GeoPoint(42.3900, 41.5600), // Anaklia
        GeoPoint(42.4100, 41.5500)  // Ganmukhuri
    )

    /**
     * Projects a point onto a line segment [a, b] in geographic coordinates
     */
    private fun projectPointOnSegment(pLat: Double, pLon: Double, a: GeoPoint, b: GeoPoint): GeoPoint {
        val dx = b.longitude - a.longitude
        val dy = b.latitude - a.latitude
        if (dx == 0.0 && dy == 0.0) return a

        val t = ((pLon - a.longitude) * dx + (pLat - a.latitude) * dy) / (dx * dx + dy * dy)
        val clampedT = t.coerceIn(0.0, 1.0)
        return GeoPoint(a.latitude + clampedT * dy, a.longitude + clampedT * dx)
    }

    /**
     * Calculates distance to nearest shore point using continuous segment projection.
     * Returns distance in meters/km with strict formatting (< 1000m -> "250 м", >= 1000m -> "1.24 км").
     */
    fun calculateDistanceToCoast(lat: Double, lon: Double): ShorelineResult {
        var minDistance = Double.MAX_VALUE
        var closestPoint = BLACK_SEA_COASTLINE_POINTS.first()

        val results = FloatArray(1)

        // 1. Check all coastline segments to find the exact orthogonal projection on the coast
        for (i in 0 until BLACK_SEA_COASTLINE_POINTS.size - 1) {
            val p1 = BLACK_SEA_COASTLINE_POINTS[i]
            val p2 = BLACK_SEA_COASTLINE_POINTS[i + 1]
            val projected = projectPointOnSegment(lat, lon, p1, p2)

            Location.distanceBetween(lat, lon, projected.latitude, projected.longitude, results)
            val dist = results[0].toDouble()
            if (dist < minDistance) {
                minDistance = dist
                closestPoint = projected
            }
        }

        // 2. Also test vertex points for safety
        for (shorePt in BLACK_SEA_COASTLINE_POINTS) {
            Location.distanceBetween(lat, lon, shorePt.latitude, shorePt.longitude, results)
            val dist = results[0].toDouble()
            if (dist < minDistance) {
                minDistance = dist
                closestPoint = shorePt
            }
        }

        val bearing = calculateBearing(lat, lon, closestPoint.latitude, closestPoint.longitude)
        val formatted = formatDistance(minDistance)

        return ShorelineResult(
            distanceMeters = minDistance,
            formattedDistance = formatted,
            nearestShorePoint = closestPoint,
            bearingToShore = bearing,
            isNearSea = minDistance < 100000 // within 100km of coast
        )
    }

    /**
     * Strict format distance helper:
     * - < 1000 m -> "250 м", "12 м", "850 м"
     * - >= 1000 m -> "1.24 км", "3.8 км"
     */
    fun formatDistance(meters: Double): String {
        return if (meters < 1000.0) {
            "${meters.toInt()} м"
        } else {
            String.format(Locale.US, "%.2f км", meters / 1000.0)
        }
    }

    /**
     * Formats speed smoothly:
     * e.g. "12.6 км/ч"
     */
    fun formatSpeed(speedKmh: Double): String {
        val safeSpeed = if (speedKmh < 0.3) 0.0 else speedKmh
        return String.format(Locale.US, "%.1f км/ч", safeSpeed)
    }

    /**
     * Calculates estimated bathymetric water depth (in meters) based on location and shore distance.
     * In Batumi / Black Sea, underwater canyons drop steeply (e.g. 50-300m close to shore).
     */
    fun estimateWaterDepth(lat: Double, lon: Double, distanceToShoreMeters: Double): Double {
        // Is user on land? (very close to shore or east of shoreline in Georgia)
        // If distance < 20m, could be surf/beach line
        if (distanceToShoreMeters < 15.0) return 0.8

        // Batumi Canyon area: Lat ~ 41.64 - 41.67, Lon ~ 41.58 - 41.63 (steep drop)
        val isBatumiCanyon = lat in 41.60..41.70 && lon < 41.62
        val shelfGradient = if (isBatumiCanyon) 0.08 else 0.035

        val estimatedDepth = when {
            distanceToShoreMeters <= 50.0 -> 1.5 + (distanceToShoreMeters * 0.05)
            distanceToShoreMeters <= 200.0 -> 4.0 + ((distanceToShoreMeters - 50) * 0.08)
            distanceToShoreMeters <= 1000.0 -> 16.0 + ((distanceToShoreMeters - 200) * shelfGradient)
            distanceToShoreMeters <= 5000.0 -> 45.0 + ((distanceToShoreMeters - 1000) * 0.04)
            else -> 200.0 + min(1800.0, (distanceToShoreMeters - 5000) * 0.02)
        }

        return Math.round(estimatedDepth * 10.0) / 10.0
    }

    /**
     * Calculates azimuth / bearing between two GPS coordinates in degrees (0..360).
     */
    fun calculateBearing(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val phi1 = Math.toRadians(lat1)
        val phi2 = Math.toRadians(lat2)
        val deltaLambda = Math.toRadians(lon2 - lon1)

        val y = sin(deltaLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)
        var bearing = Math.toDegrees(atan2(y, x))
        if (bearing < 0) bearing += 360.0
        return bearing
    }

    /**
     * Returns 16-point Russian compass direction string (e.g. "Юго-запад (ЮЗ)").
     */
    fun getCompassDirectionRu(bearingDegrees: Double): String {
        val normalized = (bearingDegrees % 360.0 + 360.0) % 360.0
        val directions = arrayOf(
            "Север (С)", "Северо-северо-восток (ССВ)", "Северо-восток (СВ)", "Востоко-северо-восток (ВСВ)",
            "Восток (В)", "Востоко-юго-восток (ВЮВ)", "Юго-восток (ЮВ)", "Юго-юго-восток (ЮЮВ)",
            "Юг (Ю)", "Юго-юго-запад (ЮЮЗ)", "Юго-запад (ЮЗ)", "Западо-юго-запад (ЗЮЗ)",
            "Запад (З)", "Западо-северо-запад (ЗСЗ)", "Северо-запад (СЗ)", "Северо-северо-запад (ССЗ)"
        )
        val index = ((normalized + 11.25) / 22.5).toInt() % 16
        return directions[index]
    }

    fun getShortCompassDirection(bearingDegrees: Double): String {
        val normalized = (bearingDegrees % 360.0 + 360.0) % 360.0
        val directions = arrayOf("С", "ССВ", "СВ", "ВСВ", "В", "ВЮВ", "ЮВ", "ЮЮВ", "Ю", "ЮЮЗ", "ЮЗ", "ЗЮЗ", "З", "ЗСЗ", "СЗ", "ССЗ")
        val index = ((normalized + 11.25) / 22.5).toInt() % 16
        return directions[index]
    }

    /**
     * Solunar & Fish Bite Activity calculation algorithm.
     */
    fun calculateSolunarActivity(
        pressureHpa: Double?,
        windSpeedKmh: Double?,
        waveHeightM: Double?,
        airTempC: Double?,
        waterTempC: Double?
    ): SolunarActivity {
        var baseScore = 70

        // Pressure factor: 1013 - 1018 hPa is optimal
        val p = pressureHpa ?: 1014.0
        val pressureStatus: String
        if (p in 1012.0..1018.0) {
            baseScore += 12
            pressureStatus = "Стабильное (${p.toInt()} гПа)"
        } else if (p < 1008.0) {
            baseScore -= 15
            pressureStatus = "Низкое (${p.toInt()} гПа, циклон)"
        } else {
            baseScore -= 5
            pressureStatus = "Повышенное (${p.toInt()} гПа)"
        }

        // Wind factor: < 15 km/h is great
        val w = windSpeedKmh ?: 10.0
        if (w < 12.0) {
            baseScore += 10
        } else if (w > 25.0) {
            baseScore -= 20
        }

        // Wave factor: < 0.6m is ideal
        val wave = waveHeightM ?: 0.4
        if (wave < 0.5) {
            baseScore += 8
        } else if (wave > 1.2) {
            baseScore -= 18
        }

        // Time of day factor: early morning (5-9) and evening (18-22) are peak
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        if (hour in 5..9 || hour in 18..21) {
            baseScore += 10
        }

        val clampedScore = baseScore.coerceIn(25, 95)

        val ratingText: String
        val ratingColorHex: Long
        when {
            clampedScore >= 80 -> {
                ratingText = "🟢 Отличный клёв"
                ratingColorHex = 0xFF00E676
            }
            clampedScore >= 60 -> {
                ratingText = "🟡 Хороший клёв"
                ratingColorHex = 0xFFFFD600
            }
            else -> {
                ratingText = "🟠 Умеренный клёв"
                ratingColorHex = 0xFFFF9100
            }
        }

        // Approximate Moon phase
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val moonCycle = (dayOfYear % 29.5) / 29.5
        val moonPhaseName = when {
            moonCycle < 0.1 || moonCycle > 0.9 -> "🌑 Новолуние (пик активности)"
            moonCycle in 0.2..0.3 -> "🌓 Первая четверть"
            moonCycle in 0.45..0.55 -> "🌕 Полнолуние (ночной жор)"
            else -> "🌔 Растущая луна"
        }

        val factors = mutableListOf<String>()
        if (w < 15.0) factors.add("💨 Слабый ветер благоприятен")
        if (wave < 0.7) factors.add("🌊 Спокойное море")
        if (p in 1012.0..1018.0) factors.add("⏱️ Идеальное барометрическое давление")
        if (waterTempC != null && waterTempC in 14.0..24.0) factors.add("🌡️ Температура воды +${waterTempC.toInt()}°C")

        return SolunarActivity(
            scorePercent = clampedScore,
            ratingText = ratingText,
            ratingColorHex = ratingColorHex,
            morningPeak = "06:30 – 09:30",
            eveningPeak = "18:40 – 21:00",
            moonPhaseName = moonPhaseName,
            pressureStatus = pressureStatus,
            factors = factors
        )
    }

    /**
     * Evaluates live marine safety conditions.
     */
    fun evaluateSafetyAlerts(
        windSpeedKmh: Double?,
        waveHeightM: Double?,
        distanceToShoreMeters: Double,
        isAnchorExceeded: Boolean,
        anchorDriftMeters: Double,
        isGpsWeak: Boolean
    ): List<SafetyAlert> {
        val alerts = mutableListOf<SafetyAlert>()

        if (isAnchorExceeded) {
            alerts.add(
                SafetyAlert(
                    id = "anchor_drift",
                    title = "⚠️ Снос с якорной точки!",
                    description = "Вы удалились от якорной точки на ${anchorDriftMeters.toInt()} метров.",
                    severity = AlertSeverity.CRITICAL,
                    iconEmoji = "⚓"
                )
            )
        }

        val wind = windSpeedKmh ?: 0.0
        if (wind >= 32.0) {
            alerts.add(
                SafetyAlert(
                    id = "high_wind",
                    title = "⚠️ Сильный штормовой ветер",
                    description = "Порывы ветра до ${wind.toInt()} км/ч. Будьте осторожны на воде.",
                    severity = AlertSeverity.CRITICAL,
                    iconEmoji = "💨"
                )
            )
        } else if (wind >= 22.0) {
            alerts.add(
                SafetyAlert(
                    id = "moderate_wind",
                    title = "⚠️ Повышенный ветер",
                    description = "Скорость ветра ${wind.toInt()} км/ч.",
                    severity = AlertSeverity.WARNING,
                    iconEmoji = "💨"
                )
            )
        }

        val wave = waveHeightM ?: 0.0
        if (wave >= 1.5) {
            alerts.add(
                SafetyAlert(
                    id = "high_waves",
                    title = "⚠️ Высокие морские волны",
                    description = "Высота волн %.1f м. Опасность опрокидывания маломерных судов.".format(Locale.US, wave),
                    severity = AlertSeverity.CRITICAL,
                    iconEmoji = "🌊"
                )
            )
        }

        if (distanceToShoreMeters > 3000.0) {
            alerts.add(
                SafetyAlert(
                    id = "far_shore",
                    title = "⚠️ Вы далеко от берега",
                    description = "Удаление от береговой линии: ${formatDistance(distanceToShoreMeters)}. Контролируйте запас топлива и заряд.",
                    severity = AlertSeverity.WARNING,
                    iconEmoji = "🏖️"
                )
            )
        }

        if (isGpsWeak) {
            alerts.add(
                SafetyAlert(
                    id = "weak_gps",
                    title = "⚠️ GPS-сигнал слабый",
                    description = "Поиск спутников для точного позиционирования.",
                    severity = AlertSeverity.INFO,
                    iconEmoji = "📍"
                )
            )
        }

        return alerts
    }

    /**
     * Formats elapsed trip time in seconds to "HH:MM:SS" or "X ч Y мин".
     */
    fun formatElapsedTime(seconds: Long): String {
        val hours = seconds / 3600
        val mins = (seconds % 3600) / 60
        val secs = seconds % 60
        return String.format(Locale.US, "%02d:%02d:%02d", hours, mins, secs)
    }

    fun formatElapsedTimeRu(seconds: Long): String {
        val hours = seconds / 3600
        val mins = (seconds % 3600) / 60
        return when {
            hours > 0 -> "$hours ч $mins мин"
            else -> "$mins мин"
        }
    }
}
