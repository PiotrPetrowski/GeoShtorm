package com.example.util

import com.example.data.model.FishingSafetyInfo
import com.example.data.model.HourlyForecastPoint
import com.example.data.model.SafetyLevel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object MarineUtils {

    /**
     * Converts angle in degrees (0-360) to standard Russian compass abbreviation (С, СВ, В, ЮВ, Ю, ЮЗ, З, СЗ)
     */
    fun degreesToCompassRu(degrees: Double?): String {
        if (degrees == null) return "—"
        val normalized = ((degrees % 360.0) + 360.0) % 360.0
        return when {
            normalized >= 337.5 || normalized < 22.5 -> "С"
            normalized < 67.5 -> "СВ"
            normalized < 112.5 -> "В"
            normalized < 157.5 -> "ЮВ"
            normalized < 202.5 -> "Ю"
            normalized < 247.5 -> "ЮЗ"
            normalized < 292.5 -> "З"
            else -> "СЗ"
        }
    }

    /**
     * Converts angle in degrees to full Russian name (Северный, Северо-Восточный и т.д.)
     */
    fun degreesToFullCompassRu(degrees: Double?): String {
        if (degrees == null) return "Не определено"
        val normalized = ((degrees % 360.0) + 360.0) % 360.0
        return when {
            normalized >= 337.5 || normalized < 22.5 -> "Северный (С)"
            normalized < 67.5 -> "Северо-Восточный (СВ)"
            normalized < 112.5 -> "Восточный (В)"
            normalized < 157.5 -> "Юго-Восточный (ЮВ)"
            normalized < 202.5 -> "Южный (Ю)"
            normalized < 247.5 -> "Юго-Западный (ЮЗ)"
            normalized < 292.5 -> "Западный (З)"
            else -> "Северо-Западный (СЗ)"
        }
    }

    /**
     * Translates WMO weather codes into Russian descriptions and icon descriptors
     */
    fun decodeWeatherCodeRu(code: Int?, isDay: Boolean = true): Pair<String, String> {
        return when (code) {
            0 -> Pair("Ясно, безоблачно", if (isDay) "sunny" else "clear_night")
            1 -> Pair("Преимущественно ясно", if (isDay) "mostly_sunny" else "mostly_clear_night")
            2 -> Pair("Переменная облачность", "partly_cloudy")
            3 -> Pair("Пасмурно", "cloudy")
            45 -> Pair("Туман", "fog")
            48 -> Pair("Осаждающий инейный туман", "fog")
            51 -> Pair("Легкая морось", "drizzle")
            53 -> Pair("Умеренная морось", "drizzle")
            55 -> Pair("Густая плотная морось", "drizzle")
            56, 57 -> Pair("Ледяная морось", "sleet")
            61 -> Pair("Небольшой дождь", "rain_light")
            62 -> Pair("Умеренный дождь", "rain")
            63 -> Pair("Дождь", "rain")
            65 -> Pair("Сильный проливной дождь", "rain_heavy")
            66, 67 -> Pair("Ледяной дождь", "sleet")
            71 -> Pair("Небольшой снегопад", "snow_light")
            73 -> Pair("Снегопад", "snow")
            75 -> Pair("Сильный снегопад", "snow_heavy")
            77 -> Pair("Снежные зерна", "snow")
            80 -> Pair("Кратковременный легкий дождь", "rain_shower")
            81 -> Pair("Кратковременный ливень", "rain_shower")
            82 -> Pair("Шквальный ливень", "storm_rain")
            85, 86 -> Pair("Снегопад с метелью", "snow_storm")
            95 -> Pair("Гроза", "thunderstorm")
            96, 99 -> Pair("Гроза с сильным градом и шквалом", "thunderstorm_hail")
            else -> Pair("Переменные условия", "cloudy")
        }
    }

    /**
     * Calculates Beaufort scale and Russian maritime description from wind speed in km/h
     */
    fun calculateBeaufortScale(windKmH: Double): Pair<Int, String> {
        return when {
            windKmH < 1.85 -> Pair(0, "0 баллов — Штиль (зеркальная гладь)")
            windKmH < 9.26 -> Pair(1, "1 балл — Тихий бриз (легкая рябь)")
            windKmH < 18.52 -> Pair(2, "2 балла — Легкий бриз (короткие волны)")
            windKmH < 27.78 -> Pair(3, "3 балла — Слабый ветер (барашки)")
            windKmH < 37.04 -> Pair(4, "4 балла — Умеренный бриз (удлиненные волны)")
            windKmH < 46.30 -> Pair(5, "5 баллов — Свежий ветер (высокие барашки)")
            windKmH < 55.56 -> Pair(6, "6 баллов — Сильный ветер (пенистые гребни)")
            windKmH < 64.82 -> Pair(7, "7 баллов — Крепкий ветер / Штормит")
            windKmH < 74.08 -> Pair(8, "8 баллов — Очень крепкий ветер / Буря")
            windKmH < 83.34 -> Pair(9, "9 баллов — Шторм (высокие гребни)")
            windKmH < 101.86 -> Pair(10, "10 баллов — Сильный шторм")
            windKmH < 118.53 -> Pair(11, "11 баллов — Жестокий шторм")
            else -> Pair(12, "12 баллов — Ураган")
        }
    }

    /**
     * Russian State of the Sea scale according to wave height in meters
     */
    fun getSeaWaveStateRu(waveHeightMeters: Double): String {
        return when {
            waveHeightMeters < 0.1 -> "0 баллов — Зеркальный штиль (< 0.1 м)"
            waveHeightMeters < 0.25 -> "1 балл — Спокойное море, легкая рябь (0.1–0.25 м)"
            waveHeightMeters < 0.75 -> "2 балла — Слабое волнение (0.25–0.75 м)"
            waveHeightMeters < 1.25 -> "3 балла — Легкое волнение (0.75–1.25 м)"
            waveHeightMeters < 2.0 -> "4 балла — Умеренное волнение (1.25–2.0 м)"
            waveHeightMeters < 3.5 -> "5 баллов — Бурное море (2.0–3.5 м)"
            waveHeightMeters < 6.0 -> "6 баллов — Крупное волнение (3.5–6.0 м)"
            waveHeightMeters < 8.5 -> "7 баллов — Высокое штормовое волнение (6.0–8.5 м)"
            waveHeightMeters < 14.0 -> "8 баллов — Очень высокое волнение (8.5–14.0 м)"
            else -> "9 баллов — Исключительное штормовое море (> 14 м)"
        }
    }

    /**
     * Evaluates fishing and boating safety for the specified wave and wind conditions
     */
    fun evaluateFishingSafety(waveHeightMeters: Double, windSpeedKmH: Double): FishingSafetyInfo {
        return when {
            waveHeightMeters <= 0.4 && windSpeedKmH <= 15.0 -> {
                FishingSafetyInfo(
                    ratingTitle = "Идеальные условия для выхода",
                    safetyLevel = SafetyLevel.EXCELLENT,
                    boatRecommendationRu = "Безопасно для надувных лодок ПВХ, катеров и каяков",
                    shoreFishingRu = "Отличные условия для ловли с берега и пирсов",
                    detailedAdviceRu = "Штиль и слабый бриз способствуют активному клеву и комфортной навигации."
                )
            }
            waveHeightMeters <= 0.8 && windSpeedKmH <= 25.0 -> {
                FishingSafetyInfo(
                    ratingTitle = "Благоприятные морские условия",
                    safetyLevel = SafetyLevel.GOOD,
                    boatRecommendationRu = "Разрешено для большинства моторных лодок и катеров",
                    shoreFishingRu = "Хорошие условия для морской рыбалки",
                    detailedAdviceRu = "Легкое волнение. Рекомендуется надеть спасательные жилеты и следить за прогнозом."
                )
            }
            waveHeightMeters <= 1.3 && windSpeedKmH <= 38.0 -> {
                FishingSafetyInfo(
                    ratingTitle = "Умеренное волнение — Осторожно",
                    safetyLevel = SafetyLevel.MODERATE,
                    boatRecommendationRu = "Не рекомендуется для малых надувных лодок без мотора",
                    shoreFishingRu = "Ловля с берега возможна, берегитесь накатов волн",
                    detailedAdviceRu = "Заметная качка и брызги. Не отходите далеко от береговой линии."
                )
            }
            waveHeightMeters <= 2.2 || windSpeedKmH <= 55.0 -> {
                FishingSafetyInfo(
                    ratingTitle = "Опасно для маломерных судов",
                    safetyLevel = SafetyLevel.DANGEROUS,
                    boatRecommendationRu = "Выход в море на маломерных судах и лодках ОПАСЕН",
                    shoreFishingRu = "Опасность смыва волной с волнорезов и скал",
                    detailedAdviceRu = "Высокие гребни и порывистый ветер. Рекомендуется оставаться в гавани."
                )
            }
            else -> {
                FishingSafetyInfo(
                    ratingTitle = "ШТОРМ — Выход в море ЗАПРЕЩЕН!",
                    safetyLevel = SafetyLevel.STORM_WARNING,
                    boatRecommendationRu = "Штормовое предупреждение! Навигация закрыта",
                    shoreFishingRu = "Находиться у кромки воды категорически запрещено",
                    detailedAdviceRu = "Критическая высота волны и ураганные порывы ветра угрожают жизни."
                )
            }
        }
    }

    /**
     * Converts hPa to mm Hg (миллиметры ртутного столба)
     */
    fun hpaToMmHg(hpa: Double): Double {
        return hpa * 0.75006375541921
    }

    /**
     * Formats timestamp into Russian time (e.g. "14:35" or "20 авг 14:35")
     */
    fun formatRussianTime(timestampMs: Long): String {
        val sdf = SimpleDateFormat("HH:mm", Locale("ru"))
        return sdf.format(Date(timestampMs))
    }

    fun formatRussianDateTime(timestampMs: Long): String {
        val sdf = SimpleDateFormat("d MMM, HH:mm", Locale("ru"))
        return sdf.format(Date(timestampMs))
    }

    /**
     * Formats ISO date (e.g. "2026-08-20") into compact label ("СЕГОДНЯ", "ЗАВТРА", "22 АВГ, ПТ")
     */
    fun formatDailyCardLabel(dateIso: String, dayIndex: Int): String {
        return when (dayIndex) {
            0 -> "СЕГОДНЯ"
            1 -> "ЗАВТРА"
            else -> {
                try {
                    val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                    val date = inputFormat.parse(dateIso) ?: return dateIso
                    val outputFormat = SimpleDateFormat("d MMM, EE", Locale("ru"))
                    outputFormat.format(date).uppercase(Locale("ru"))
                } catch (e: Exception) {
                    dateIso
                }
            }
        }
    }

    /**
     * Formats ISO date into full Russian day title (e.g. "20 августа, четверг")
     */
    fun formatFullDateRussian(dateIso: String, dayIndex: Int): String {
        val prefix = when (dayIndex) {
            0 -> "Сегодня, "
            1 -> "Завтра, "
            else -> ""
        }
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = inputFormat.parse(dateIso) ?: return dateIso
            val outputFormat = SimpleDateFormat("d MMMM, EEEE", Locale("ru"))
            prefix + outputFormat.format(date).replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("ru")) else it.toString() }
        } catch (e: Exception) {
            dateIso
        }
    }

    /**
     * Returns Russian day of week (e.g. "Четверг", "Пятница")
     */
    fun getDayOfWeekRussian(dateIso: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = inputFormat.parse(dateIso) ?: return ""
            val outputFormat = SimpleDateFormat("EEEE", Locale("ru"))
            outputFormat.format(date).replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("ru")) else it.toString() }
        } catch (e: Exception) {
            ""
        }
    }

    /**
     * Formats ISO date to short Russian date e.g. "23 авг" or "23 августа"
     */
    fun formatRussianShortDate(dateIso: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = inputFormat.parse(dateIso) ?: return dateIso
            val outputFormat = SimpleDateFormat("d MMMM", Locale("ru"))
            outputFormat.format(date)
        } catch (e: Exception) {
            dateIso
        }
    }

    /**
     * Analyzes hourly forecast points to find when rain starts and expected rain time range
     * Returns Pair(startTimeLabel, periodRangeLabel) or null if no rain detected
     */
    fun calculateRainStartTimeAndPeriod(hourlyForecast: List<HourlyForecastPoint>): Pair<String, String>? {
        val rainPoints = hourlyForecast.filter { point ->
            val isRainCode = point.weatherCode in 51..67 || point.weatherCode in 80..82 || point.weatherCode in 95..99
            val highProb = point.precipitationProbabilityPercent >= 50
            isRainCode || highProb
        }
        if (rainPoints.isEmpty()) return null

        val firstRain = rainPoints.first()
        val lastRain = rainPoints.last()

        val startTime = firstRain.timeLabel
        val endHour = minOf(23, lastRain.hourOfDay + 1)
        val endTime = String.format(Locale.US, "%02d:00", endHour)
        val period = if (firstRain.hourOfDay == lastRain.hourOfDay) startTime else "$startTime–$endTime"

        return Pair(startTime, period)
    }

    /**
     * Analyzes hourly forecast points to find time period where wave height >= threshold
     */
    fun calculateWaveThresholdPeriod(
        hourlyForecast: List<HourlyForecastPoint>,
        thresholdMeters: Double
    ): Pair<String, String>? {
        val highWavePoints = hourlyForecast.filter { it.waveHeightMeters >= thresholdMeters }
        if (highWavePoints.isEmpty()) return null

        val firstPoint = highWavePoints.first()
        val lastPoint = highWavePoints.last()

        val startTime = firstPoint.timeLabel
        val endHour = minOf(23, lastPoint.hourOfDay + 1)
        val endTime = String.format(Locale.US, "%02d:00", endHour)
        val period = if (firstPoint.hourOfDay == lastPoint.hourOfDay) startTime else "$startTime–$endTime"

        return Pair(startTime, period)
    }

    /**
     * Calculates distance between two coordinates in kilometers (Haversine formula)
     */
    fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0 // Radius of earth in km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = kotlin.math.sin(dLat / 2).let { it * it } +
                kotlin.math.cos(Math.toRadians(lat1)) * kotlin.math.cos(Math.toRadians(lat2)) *
                kotlin.math.sin(dLon / 2).let { it * it }
        val c = 2 * kotlin.math.atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
        return r * c
    }

    /**
     * Formats latitude and longitude with localized cardinal coordinates
     */
    fun formatCoordinateName(lat: Double, lon: Double, lang: AppLanguage): String {
        return when (lang) {
            AppLanguage.RUSSIAN -> {
                val latDir = if (lat >= 0) "С.Ш." else "Ю.Ш."
                val lonDir = if (lon >= 0) "В.Д." else "З.Д."
                String.format(Locale("ru"), "%.3f° %s, %.3f° %s", kotlin.math.abs(lat), latDir, kotlin.math.abs(lon), lonDir)
            }
            AppLanguage.ENGLISH -> {
                val latDir = if (lat >= 0) "N" else "S"
                val lonDir = if (lon >= 0) "E" else "W"
                String.format(Locale.US, "%.3f° %s, %.3f° %s", kotlin.math.abs(lat), latDir, kotlin.math.abs(lon), lonDir)
            }
            AppLanguage.GEORGIAN -> {
                val latDir = if (lat >= 0) "ჩ.გ." else "ს.გ."
                val lonDir = if (lon >= 0) "ა.გ." else "დ.გ."
                String.format(Locale.US, "%.3f° %s, %.3f° %s", kotlin.math.abs(lat), latDir, kotlin.math.abs(lon), lonDir)
            }
        }
    }

    /**
     * Estimates sea surface water temperature based on geographical coordinates, season and air temperature
     */
    fun estimateSeaWaterTemperature(latitude: Double, longitude: Double, airTempC: Double = 22.0): Double {
        val cal = java.util.Calendar.getInstance()
        val dayOfYear = cal.get(java.util.Calendar.DAY_OF_YEAR)
        // Sinusoidal seasonal cycle for sea surface water temperature
        val seasonalBase = 18.0 + 8.0 * kotlin.math.sin(Math.toRadians((dayOfYear - 130) * (360.0 / 365.0)))
        val latitudeFactor = (45.0 - latitude.coerceIn(35.0, 55.0)) * 0.3
        val blended = (seasonalBase + latitudeFactor) * 0.70 + airTempC.coerceIn(8.0, 34.0) * 0.30
        return (kotlin.math.round(blended * 10.0) / 10.0).coerceIn(4.0, 31.0)
    }
}
