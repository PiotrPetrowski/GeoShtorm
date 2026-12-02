package com.example.data.model

import com.example.util.AppLanguage
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// --- Open-Meteo Marine API DTOs ---

@JsonClass(generateAdapter = true)
data class MarineResponse(
    @Json(name = "latitude") val latitude: Double? = null,
    @Json(name = "longitude") val longitude: Double? = null,
    @Json(name = "timezone") val timezone: String? = null,
    @Json(name = "current") val current: MarineCurrent? = null,
    @Json(name = "hourly") val hourly: MarineHourly? = null,
    @Json(name = "daily") val daily: MarineDaily? = null
)

@JsonClass(generateAdapter = true)
data class MarineCurrent(
    @Json(name = "time") val time: String? = null,
    @Json(name = "wave_height") val waveHeight: Double? = null,
    @Json(name = "wave_direction") val waveDirection: Double? = null,
    @Json(name = "wave_period") val wavePeriod: Double? = null,
    @Json(name = "wind_wave_height") val windWaveHeight: Double? = null,
    @Json(name = "wind_wave_direction") val windWaveDirection: Double? = null,
    @Json(name = "wind_wave_period") val windWavePeriod: Double? = null,
    @Json(name = "swell_wave_height") val swellWaveHeight: Double? = null,
    @Json(name = "swell_wave_direction") val swellWaveDirection: Double? = null,
    @Json(name = "swell_wave_period") val swellWavePeriod: Double? = null
)

@JsonClass(generateAdapter = true)
data class MarineHourly(
    @Json(name = "time") val time: List<String>? = null,
    @Json(name = "wave_height") val waveHeight: List<Double?>? = null,
    @Json(name = "wave_direction") val waveDirection: List<Double?>? = null,
    @Json(name = "wave_period") val wavePeriod: List<Double?>? = null,
    @Json(name = "wind_wave_height") val windWaveHeight: List<Double?>? = null,
    @Json(name = "wind_wave_direction") val windWaveDirection: List<Double?>? = null,
    @Json(name = "wind_wave_period") val windWavePeriod: List<Double?>? = null,
    @Json(name = "swell_wave_height") val swellWaveHeight: List<Double?>? = null,
    @Json(name = "swell_wave_direction") val swellWaveDirection: List<Double?>? = null,
    @Json(name = "swell_wave_period") val swellWavePeriod: List<Double?>? = null
)

@JsonClass(generateAdapter = true)
data class MarineDaily(
    @Json(name = "time") val time: List<String>? = null,
    @Json(name = "wave_height_max") val waveHeightMax: List<Double?>? = null,
    @Json(name = "wave_direction_dominant") val waveDirectionDominant: List<Double?>? = null,
    @Json(name = "wave_period_max") val wavePeriodMax: List<Double?>? = null,
    @Json(name = "wind_wave_height_max") val windWaveHeightMax: List<Double?>? = null,
    @Json(name = "swell_wave_height_max") val swellWaveHeightMax: List<Double?>? = null
)

// --- Open-Meteo Weather API DTOs ---

@JsonClass(generateAdapter = true)
data class WeatherResponse(
    @Json(name = "latitude") val latitude: Double? = null,
    @Json(name = "longitude") val longitude: Double? = null,
    @Json(name = "timezone") val timezone: String? = null,
    @Json(name = "current") val current: WeatherCurrent? = null,
    @Json(name = "hourly") val hourly: WeatherHourly? = null,
    @Json(name = "daily") val daily: WeatherDaily? = null
)

@JsonClass(generateAdapter = true)
data class WeatherCurrent(
    @Json(name = "time") val time: String? = null,
    @Json(name = "temperature_2m") val temperature: Double? = null,
    @Json(name = "relative_humidity_2m") val humidity: Double? = null,
    @Json(name = "apparent_temperature") val apparentTemperature: Double? = null,
    @Json(name = "is_day") val isDay: Int? = null,
    @Json(name = "precipitation") val precipitation: Double? = null,
    @Json(name = "rain") val rain: Double? = null,
    @Json(name = "weather_code") val weatherCode: Int? = null,
    @Json(name = "wind_speed_10m") val windSpeed: Double? = null,
    @Json(name = "wind_direction_10m") val windDirection: Double? = null,
    @Json(name = "wind_gusts_10m") val windGusts: Double? = null,
    @Json(name = "surface_pressure") val surfacePressure: Double? = null,
    @Json(name = "cloud_cover") val cloudCover: Int? = null,
    @Json(name = "cloud_cover_low") val cloudCoverLow: Int? = null,
    @Json(name = "cloud_cover_mid") val cloudCoverMid: Int? = null,
    @Json(name = "cloud_cover_high") val cloudCoverHigh: Int? = null
)

@JsonClass(generateAdapter = true)
data class WeatherHourly(
    @Json(name = "time") val time: List<String>? = null,
    @Json(name = "temperature_2m") val temperature: List<Double?>? = null,
    @Json(name = "precipitation_probability") val precipitationProbability: List<Int?>? = null,
    @Json(name = "precipitation") val precipitation: List<Double?>? = null,
    @Json(name = "weather_code") val weatherCode: List<Int?>? = null,
    @Json(name = "wind_speed_10m") val windSpeed: List<Double?>? = null,
    @Json(name = "wind_direction_10m") val windDirection: List<Double?>? = null,
    @Json(name = "wind_gusts_10m") val windGusts: List<Double?>? = null,
    @Json(name = "cloud_cover") val cloudCover: List<Int?>? = null
)

@JsonClass(generateAdapter = true)
data class WeatherDaily(
    @Json(name = "time") val time: List<String>? = null,
    @Json(name = "weather_code") val weatherCode: List<Int?>? = null,
    @Json(name = "temperature_2m_max") val temperatureMax: List<Double?>? = null,
    @Json(name = "temperature_2m_min") val temperatureMin: List<Double?>? = null,
    @Json(name = "precipitation_sum") val precipitationSum: List<Double?>? = null,
    @Json(name = "precipitation_probability_max") val precipitationProbabilityMax: List<Int?>? = null,
    @Json(name = "wind_speed_10m_max") val windSpeedMax: List<Double?>? = null,
    @Json(name = "wind_direction_10m_dominant") val windDirectionDominant: List<Double?>? = null,
    @Json(name = "wind_gusts_10m_max") val windGustsMax: List<Double?>? = null
)

// --- Domain Models for App State ---

data class SeaConditionReport(
    val latitude: Double,
    val longitude: Double,
    val locationName: String,
    val isWaterBody: Boolean = true,
    val lastUpdatedTimestamp: Long = System.currentTimeMillis(),
    val formattedUpdatedTime: String,
    val wave: WaveCondition,
    val wind: WindCondition,
    val weather: AtmosphereCondition,
    val hourlyForecast: List<HourlyForecastPoint> = emptyList(),
    val dailyForecast: List<DailyForecastDay> = emptyList(),
    val fishingSafety: FishingSafetyInfo
)

data class DailyForecastDay(
    val dayIndex: Int,                      // 0 = Сегодня / Today / დღეს, 1 = Завтра / Tomorrow / ხვალ
    val dateIso: String,                   // "2026-08-20"
    val dayLabelRu: String,                // "Сегодня", "Завтра", "22 авг"
    val dayOfWeekRu: String,               // "Четверг", "Пятница"
    val fullDateRu: String,                // "20 августа, четверг"
    val weatherCode: Int,
    val weatherDescriptionRu: String,
    val weatherIconRes: String,
    val tempMaxC: Double,
    val tempMinC: Double,
    val tempAvgC: Double,
    val precipitationSumMm: Double,
    val precipitationProbabilityPercent: Int,
    val windSpeedMaxKmH: Double,
    val windSpeedAvgKmH: Double,
    val windDirectionDegrees: Double,
    val windDirectionCompass: String,
    val windDirectionFullRu: String,
    val waveHeightMaxMeters: Double?,
    val waveHeightAvgMeters: Double? = null,
    val waveDirectionDegrees: Double?,
    val waveDirectionCompass: String?,
    val waveDirectionFullRu: String?,
    val wavePeriodSeconds: Double?,
    val isWaterDataAvailable: Boolean,
    val hourlyForecast: List<HourlyForecastPoint> = emptyList()
)

data class WaveCondition(
    val heightMeters: Double,
    val directionDegrees: Double,
    val directionCompass: String,
    val directionFullRu: String,
    val periodSeconds: Double?,
    val windWaveHeightMeters: Double?,
    val swellWaveHeightMeters: Double?,
    val seaStateBeaufort: String,
    val isAlertExceeded: Boolean = false,
    val alertThresholdMeters: Float = 1.0f
)

data class WindCondition(
    val speedKmH: Double,
    val speedMS: Double,
    val speedKnots: Double,
    val gustsKmH: Double?,
    val directionDegrees: Double,
    val directionCompass: String,
    val directionFullRu: String,
    val beaufortScaleText: String,
    val beaufortNumber: Int
)

data class AtmosphereCondition(
    val temperatureC: Double,
    val apparentTemperatureC: Double,
    val weatherCode: Int,
    val weatherDescriptionRu: String,
    val weatherIconRes: String,
    val precipitationMm: Double,
    val humidityPercent: Int,
    val pressureHpa: Double,
    val pressureMmHg: Double,
    val isDay: Boolean = true,
    val cloudCoverPercent: Int = 0,
    val cloudCoverLow: Int = 0,
    val cloudCoverMid: Int = 0,
    val cloudCoverHigh: Int = 0
)

data class HourlyForecastPoint(
    val timeLabel: String,
    val hourOfDay: Int,
    val waveHeightMeters: Double,
    val waveDirectionDegrees: Double,
    val wavePeriodSeconds: Double? = null,
    val windWaveHeightMeters: Double? = null,
    val swellWaveHeightMeters: Double? = null,
    val windSpeedKmH: Double,
    val windGustsKmH: Double? = null,
    val windDirectionDegrees: Double,
    val temperatureC: Double,
    val weatherCode: Int,
    val precipitationProbabilityPercent: Int,
    val precipitationMm: Double = 0.0
)

data class FishingSafetyInfo(
    val ratingTitle: String,
    val safetyLevel: SafetyLevel,
    val boatRecommendationRu: String,
    val shoreFishingRu: String,
    val detailedAdviceRu: String
)

enum class SafetyLevel {
    EXCELLENT,      // Идеально
    GOOD,           // Благоприятно
    MODERATE,       // Умеренно / Требуется осторожность
    DANGEROUS,      // Опасно для малых судов
    STORM_WARNING   // Штормовое предупреждение / Выход запрещен
}

data class MarineHotspot(
    val id: String,
    val nameRu: String,
    val nameEn: String = nameRu,
    val nameKa: String = nameRu,
    val seaNameRu: String,
    val seaNameEn: String = seaNameRu,
    val seaNameKa: String = seaNameRu,
    val latitude: Double,
    val longitude: Double,
    val descriptionRu: String,
    val descriptionEn: String = descriptionRu,
    val descriptionKa: String = descriptionRu
) {
    fun getName(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> nameRu
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.GEORGIAN -> nameKa
    }

    fun getSeaName(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> seaNameRu
        AppLanguage.ENGLISH -> seaNameEn
        AppLanguage.GEORGIAN -> seaNameKa
    }

    fun getDescription(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> descriptionRu
        AppLanguage.ENGLISH -> descriptionEn
        AppLanguage.GEORGIAN -> descriptionKa
    }
}
