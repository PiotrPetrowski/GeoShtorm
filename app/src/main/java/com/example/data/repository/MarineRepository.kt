package com.example.data.repository

import com.example.data.api.ApiClient
import com.example.data.model.AtmosphereCondition
import com.example.data.model.DailyForecastDay
import com.example.data.model.HourlyForecastPoint
import com.example.data.model.MarineDaily
import com.example.data.model.MarineHotspot
import com.example.data.model.MarineHourly
import com.example.data.model.MarineResponse
import com.example.data.model.SeaConditionReport
import com.example.data.model.WaveCondition
import com.example.data.model.WeatherDaily
import com.example.data.model.WeatherHourly
import com.example.data.model.WindCondition
import com.example.util.AppLanguage
import com.example.util.AppLocale
import com.example.util.LocationHelper
import com.example.util.MarineUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.util.Locale

class MarineRepository(
    private val settingsRepository: SettingsRepository? = null,
    private val locationHelper: LocationHelper? = null
) {
    private val marineApi = ApiClient.marineService
    private val weatherApi = ApiClient.weatherService

    val popularHotspots = listOf(
        MarineHotspot(
            id = "batumi",
            nameRu = "Батуми",
            nameEn = "Batumi",
            nameKa = "ბათუმი",
            seaNameRu = "Черное море",
            seaNameEn = "Black Sea",
            seaNameKa = "შავი ზღვა",
            latitude = 41.6428,
            longitude = 41.6339,
            descriptionRu = "Главный морской порт и курорт Грузии",
            descriptionEn = "Major seaport and seaside resort of Georgia",
            descriptionKa = "საქართველოს მთავარი საზღვაო პორტი და კურორტი"
        ),
        MarineHotspot(
            id = "kobuleti",
            nameRu = "Кобулети",
            nameEn = "Kobuleti",
            nameKa = "ქობულეთი",
            seaNameRu = "Черное море",
            seaNameEn = "Black Sea",
            seaNameKa = "შავი ზღვა",
            latitude = 41.8214,
            longitude = 41.7753,
            descriptionRu = "Курортное побережье Аджарии, открытые пляжи",
            descriptionEn = "Adjara resort coastline, open sandy beaches",
            descriptionKa = "აჭარის საკურორტო სანაპირო, ღია პლაჟები"
        ),
        MarineHotspot(
            id = "chakvi",
            nameRu = "Чакви / Цихисдзири",
            nameEn = "Chakvi / Tsikhisdziri",
            nameKa = "ჩაქვი / ციხისძირი",
            seaNameRu = "Черное море",
            seaNameEn = "Black Sea",
            seaNameKa = "შავი ზღვა",
            latitude = 41.7225,
            longitude = 41.7314,
            descriptionRu = "Живописные утесы Петра, субтропический берег",
            descriptionEn = "Picturesque Petra cliffs and subtropical coast",
            descriptionKa = "პეტრას ციხე და სუბტროპიკული სანაპირო"
        ),
        MarineHotspot(
            id = "ureki",
            nameRu = "Уреки / Шекветили",
            nameEn = "Ureki / Shekvetili",
            nameKa = "ურეკი / შეკვეთილი",
            seaNameRu = "Черное море",
            seaNameEn = "Black Sea",
            seaNameKa = "შავი ზღვა",
            latitude = 41.9867,
            longitude = 41.7583,
            descriptionRu = "Магнитные пески Гурии, сосновый парк",
            descriptionEn = "Magnetic sands of Guria and pine park",
            descriptionKa = "გურიის მაგნიტური ქვიშები და ფიჭვნარი"
        ),
        MarineHotspot(
            id = "poti",
            nameRu = "Поти",
            nameEn = "Poti",
            nameKa = "ფოთი",
            seaNameRu = "Черное море",
            seaNameEn = "Black Sea",
            seaNameKa = "შავი ზღვა",
            latitude = 42.1462,
            longitude = 41.6720,
            descriptionRu = "Устье реки Риони, глубоководный морской порт",
            descriptionEn = "Rioni river mouth, deep-water seaport",
            descriptionKa = "მდინარე რიონის შესართავი, ღრმაწყლოვანი საზღვაო პორტი"
        ),
        MarineHotspot(
            id = "sarpi",
            nameRu = "Сарпи / Гонио",
            nameEn = "Sarpi / Gonio",
            nameKa = "სარფი / გონიო",
            seaNameRu = "Черное море",
            seaNameEn = "Black Sea",
            seaNameKa = "შავი ზღვა",
            latitude = 41.5217,
            longitude = 41.5528,
            descriptionRu = "Чистейшая вода, скалистые мысы и граница с Турцией",
            descriptionEn = "Crystal clear waters, rocky capes and border area",
            descriptionKa = "სუფთა წყალი, კლდოვანი კონცხები და საზღვრისპირა ზოლი"
        ),
        MarineHotspot(
            id = "anaklia",
            nameRu = "Анаклия",
            nameEn = "Anaklia",
            nameKa = "ანაკლია",
            seaNameRu = "Черное море",
            seaNameEn = "Black Sea",
            seaNameKa = "შავი ზღვა",
            latitude = 42.3925,
            longitude = 41.5647,
            descriptionRu = "Песчаное побережье Самегрело, пологий вход",
            descriptionEn = "Samegrelo sandy coast, gentle sea entry",
            descriptionKa = "სამეგრელოს ქვიშიანი სანაპირო, კომფორტული შესასვლელი"
        ),
        MarineHotspot(
            id = "tbilisi",
            nameRu = "Тбилиси (Тбилисское море)",
            nameEn = "Tbilisi (Tbilisi Sea)",
            nameKa = "თბილისი (თბილისის ზღვა)",
            seaNameRu = "Тбилисское море / Вдхр",
            seaNameEn = "Tbilisi Reservoir",
            seaNameKa = "თბილისის ზღვა",
            latitude = 41.7151,
            longitude = 44.8271,
            descriptionRu = "Столица Грузии, популярный водоем и яхт-клуб",
            descriptionEn = "Capital of Georgia, urban reservoir and yachting",
            descriptionKa = "საქართველოს დედაქალაქი, წყალსაცავი და იახტკლუბი"
        ),
        MarineHotspot(
            id = "sochi",
            nameRu = "Сочи",
            nameEn = "Sochi",
            nameKa = "სოჭი",
            seaNameRu = "Черное море",
            seaNameEn = "Black Sea",
            seaNameKa = "შავი ზღვა",
            latitude = 43.5855,
            longitude = 39.7231,
            descriptionRu = "Кавказское побережье, популярная акватория",
            descriptionEn = "Caucasian coast, popular marine area",
            descriptionKa = "კავკასიის სანაპირო, პოპულარული აკვატორია"
        ),
        MarineHotspot(
            id = "novorossiysk",
            nameRu = "Новороссийск",
            nameEn = "Novorossiysk",
            nameKa = "ნოვოროსიისკი",
            seaNameRu = "Черное море",
            seaNameEn = "Black Sea",
            seaNameKa = "შავი ზღვა",
            latitude = 44.7154,
            longitude = 37.8576,
            descriptionRu = "Цемесская бухта, подвержена сильным ветрам",
            descriptionEn = "Tsemes Bay, prone to strong winds",
            descriptionKa = "ცემესის ყურე, მიდრეკილია ძლიერი ქარებისკენ"
        ),
        MarineHotspot(
            id = "istanbul",
            nameRu = "Стамбул (Босфор)",
            nameEn = "Istanbul (Bosphorus)",
            nameKa = "სტამბოლი (ბოსფორი)",
            seaNameRu = "Мраморное море / Босфор",
            seaNameEn = "Marmara Sea / Bosphorus",
            seaNameKa = "მარმარილოს ზღვა / ბოსფორი",
            latitude = 41.0082,
            longitude = 28.9784,
            descriptionRu = "Пролив Босфор и соединение двух морей",
            descriptionEn = "Bosphorus strait connecting two seas",
            descriptionKa = "ბოსფორის სრუტე და ორი ზღვის შემაერთებელი ზოლი"
        ),
        MarineHotspot(
            id = "antalya",
            nameRu = "Анталья",
            nameEn = "Antalya",
            nameKa = "ანტალია",
            seaNameRu = "Средиземное море",
            seaNameEn = "Mediterranean Sea",
            seaNameKa = "ხმელთაშუა ზღვა",
            latitude = 36.8969,
            longitude = 30.7133,
            descriptionRu = "Турецкая Ривьера, мягкий климат и чистые заливы",
            descriptionEn = "Turkish Riviera, mild climate and clear bays",
            descriptionKa = "თურქეთის რივიერა, რბილი კლიმატი და სუფთა ყურეები"
        ),
        MarineHotspot(
            id = "baltiysk",
            nameRu = "Балтийск / Калининград",
            nameEn = "Baltiysk / Kaliningrad",
            nameKa = "ბალტიისკი / კალინინგრადი",
            seaNameRu = "Балтийское море",
            seaNameEn = "Baltic Sea",
            seaNameKa = "ბალტიის ზღვა",
            latitude = 54.6436,
            longitude = 19.8911,
            descriptionRu = "Балтийская коса, ловля судака и камбалы",
            descriptionEn = "Baltic spit, coastal fishing area",
            descriptionKa = "ბალტიის ცელა, სანაპირო თევზაობის ზონა"
        ),
        MarineHotspot(
            id = "cyprus",
            nameRu = "Лимассол / Кипр",
            nameEn = "Limassol / Cyprus",
            nameKa = "ლიმასოლი / კვიპროსი",
            seaNameRu = "Средиземное море",
            seaNameEn = "Mediterranean Sea",
            seaNameKa = "ხმელთაშუა ზღვა",
            latitude = 34.6738,
            longitude = 33.0441,
            descriptionRu = "Средиземноморский глубоководный бассейн",
            descriptionEn = "Mediterranean deep-water basin",
            descriptionKa = "ხმელთაშუა ზღვის ღრმაწყლოვანი აუზი"
        ),
        MarineHotspot(
            id = "dubai",
            nameRu = "Дубай",
            nameEn = "Dubai",
            nameKa = "დუბაი",
            seaNameRu = "Персидский залив",
            seaNameEn = "Persian Gulf",
            seaNameKa = "სპარსეთის ყურე",
            latitude = 25.2048,
            longitude = 55.2708,
            descriptionRu = "Персидский залив, круглогодичная морская навигация",
            descriptionEn = "Persian Gulf, year-round maritime navigation",
            descriptionKa = "სპარსეთის ყურე, მთელი წლის საზღვაო ნავიგაცია"
        )
    )

    suspend fun getSeaConditionReport(
        latitude: Double,
        longitude: Double,
        customLocationName: String? = null,
        alertThresholdMeters: Float = 1.0f,
        customApiKey: String? = null,
        language: AppLanguage = AppLanguage.RUSSIAN
    ): Result<SeaConditionReport> = withContext(Dispatchers.IO) {
        try {
            coroutineScope {
                val weatherDeferred = async {
                    weatherApi.getWeatherConditions(
                        latitude = latitude,
                        longitude = longitude,
                        apiKey = customApiKey?.ifBlank { null }
                    )
                }

                val marineDeferred = async {
                    try {
                        // 1. ECMWF WAM 0.25° model (the exact marine model used by Windy)
                        val ecmwfDirect = marineApi.getMarineConditions(
                            latitude = latitude,
                            longitude = longitude,
                            models = "ecmwf_wam025",
                            apiKey = customApiKey?.ifBlank { null }
                        )
                        val ecmwfValid = ecmwfDirect.current?.waveHeight != null && (ecmwfDirect.current.waveHeight ?: 0.0) >= 0.0
                        val primaryResponse = if (ecmwfValid) {
                            ecmwfDirect
                        } else {
                            probeNearestCoastalMarine(latitude, longitude, "ecmwf_wam025", customApiKey) ?: ecmwfDirect
                        }

                        // 2. Query secondary best_match to extract wind-wave / swell component breakdown
                        val secondaryResponse = try {
                            marineApi.getMarineConditions(
                                latitude = latitude,
                                longitude = longitude,
                                models = null,
                                apiKey = customApiKey?.ifBlank { null }
                            )
                        } catch (e: Exception) { null }

                        mergeMarineResponses(primaryResponse, secondaryResponse)
                    } catch (e: Exception) {
                        try {
                            val defaultResp = marineApi.getMarineConditions(
                                latitude = latitude,
                                longitude = longitude,
                                models = null,
                                apiKey = customApiKey?.ifBlank { null }
                            )
                            if (defaultResp.current?.waveHeight != null && (defaultResp.current.waveHeight ?: 0.0) >= 0.0) {
                                defaultResp
                            } else {
                                probeNearestCoastalMarine(latitude, longitude, null, customApiKey) ?: defaultResp
                            }
                        } catch (e2: Exception) {
                            probeNearestCoastalMarine(latitude, longitude, null, customApiKey)
                        }
                    }
                }

                val marineResponse = marineDeferred.await()
                val weatherResponse = weatherDeferred.await()

                val weatherCurrent = weatherResponse.current
                    ?: throw IllegalStateException("No weather data found for coordinates")

                // Determine wave parameters with maximum precision
                val waveCurrent = marineResponse?.current
                val rawWaveHeight = waveCurrent?.waveHeight
                val rawWindWave = waveCurrent?.windWaveHeight
                val rawSwellWave = waveCurrent?.swellWaveHeight
                val rawWaveDir = waveCurrent?.waveDirection ?: waveCurrent?.windWaveDirection ?: weatherCurrent.windDirection ?: 0.0
                val rawWavePeriod = waveCurrent?.wavePeriod ?: waveCurrent?.windWavePeriod

                val isWaterDataAvailable = (rawWaveHeight != null && rawWaveHeight >= 0.0) || (rawWindWave != null && rawWindWave >= 0.0)
                val windSpeedKmH = weatherCurrent.windSpeed ?: 0.0
                val windSpeedMS = windSpeedKmH / 3.6
                val windSpeedKnots = windSpeedKmH / 1.852
                val windDir = weatherCurrent.windDirection ?: 0.0

                val fallbackWaveHeight = kotlin.math.max(0.15, kotlin.math.min(4.5, 0.0032 * Math.pow(windSpeedKmH.coerceAtLeast(1.0), 1.52)))
                val waveHeight = when {
                    rawWaveHeight != null && rawWaveHeight >= 0.0 -> rawWaveHeight
                    rawWindWave != null && rawSwellWave != null -> kotlin.math.sqrt(rawWindWave * rawWindWave + rawSwellWave * rawSwellWave)
                    rawWindWave != null -> rawWindWave
                    else -> fallbackWaveHeight
                }
                val waveDir = rawWaveDir
                val (beaufortNum, beaufortText) = AppLocale.getBeaufortText(windSpeedKmH, language)

                // Atmospheric & Weather calculations
                val tempC = weatherCurrent.temperature ?: 20.0
                val appTempC = weatherCurrent.apparentTemperature ?: tempC
                val code = weatherCurrent.weatherCode ?: 0
                val isDay = (weatherCurrent.isDay ?: 1) == 1
                val (weatherDesc, weatherIconRes) = AppLocale.decodeWeather(code, isDay, language)
                val precipitation = weatherCurrent.precipitation ?: 0.0
                val humidity = (weatherCurrent.humidity ?: 60.0).toInt()
                val surfacePressureHpa = weatherCurrent.surfacePressure ?: 1013.25
                val surfacePressureMmHg = MarineUtils.hpaToMmHg(surfacePressureHpa)
                val cloudCover = weatherCurrent.cloudCover ?: when (code) {
                    0 -> 0
                    1 -> 15
                    2 -> 45
                    3 -> 90
                    in 51..67, in 80..82 -> 95
                    in 95..99 -> 100
                    else -> 25
                }
                val cloudCoverLow = weatherCurrent.cloudCoverLow ?: (cloudCover / 3)
                val cloudCoverMid = weatherCurrent.cloudCoverMid ?: (cloudCover / 2)
                val cloudCoverHigh = weatherCurrent.cloudCoverHigh ?: (cloudCover / 4)

                // Robust Location naming: Geocoder -> Reverse Geocode API -> Hotspots -> Coordinates
                val resolvedName = if (!customLocationName.isNullOrBlank() && customLocationName != "GPS" && customLocationName != "Точка на карте") {
                    customLocationName
                } else {
                    locationHelper?.resolveLocationName(latitude, longitude, language, popularHotspots)
                        ?: findNearestHotspotName(latitude, longitude, language)
                        ?: MarineUtils.formatCoordinateName(latitude, longitude, language)
                }

                // Hourly Forecast Points (Today's 24 hours)
                val hourlyForecastPoints = buildHourlyForecast(marineResponse?.hourly, weatherResponse.hourly, windSpeedKmH)

                // 10-Day Daily Forecast with Open-Meteo ECMWF Waves & Atmospheric data
                val tenDayForecast = build10DayDailyForecast(
                    marineDaily = marineResponse?.daily,
                    weatherDaily = weatherResponse.daily,
                    marineHourly = marineResponse?.hourly,
                    weatherHourly = weatherResponse.hourly,
                    lang = language
                )

                // Safety and Maritime recommendations
                val fishingSafety = AppLocale.evaluateSafety(waveHeight, windSpeedKmH, language)

                val waveCondition = WaveCondition(
                    heightMeters = waveHeight,
                    directionDegrees = waveDir,
                    directionCompass = AppLocale.degreesToCompass(waveDir, language),
                    directionFullRu = AppLocale.degreesToFullCompass(waveDir, language),
                    periodSeconds = rawWavePeriod ?: (if (waveHeight > 0.5) 4.5 else 3.0),
                    windWaveHeightMeters = waveCurrent?.windWaveHeight ?: (waveHeight * 0.7),
                    swellWaveHeightMeters = waveCurrent?.swellWaveHeight ?: (waveHeight * 0.5),
                    seaStateBeaufort = AppLocale.getSeaWaveState(waveHeight, language),
                    isAlertExceeded = waveHeight >= alertThresholdMeters,
                    alertThresholdMeters = alertThresholdMeters
                )

                val windCondition = WindCondition(
                    speedKmH = windSpeedKmH,
                    speedMS = windSpeedMS,
                    speedKnots = windSpeedKnots,
                    gustsKmH = weatherCurrent.windGusts,
                    directionDegrees = windDir,
                    directionCompass = AppLocale.degreesToCompass(windDir, language),
                    directionFullRu = AppLocale.degreesToFullCompass(windDir, language),
                    beaufortScaleText = beaufortText,
                    beaufortNumber = beaufortNum
                )

                val atmosphereCondition = AtmosphereCondition(
                    temperatureC = tempC,
                    apparentTemperatureC = appTempC,
                    weatherCode = code,
                    weatherDescriptionRu = weatherDesc,
                    weatherIconRes = weatherIconRes,
                    precipitationMm = precipitation,
                    humidityPercent = humidity,
                    pressureHpa = surfacePressureHpa,
                    pressureMmHg = surfacePressureMmHg,
                    isDay = isDay,
                    cloudCoverPercent = cloudCover,
                    cloudCoverLow = cloudCoverLow,
                    cloudCoverMid = cloudCoverMid,
                    cloudCoverHigh = cloudCoverHigh
                )

                val report = SeaConditionReport(
                    latitude = latitude,
                    longitude = longitude,
                    locationName = resolvedName,
                    isWaterBody = isWaterDataAvailable,
                    lastUpdatedTimestamp = System.currentTimeMillis(),
                    formattedUpdatedTime = MarineUtils.formatRussianTime(System.currentTimeMillis()),
                    wave = waveCondition,
                    wind = windCondition,
                    weather = atmosphereCondition,
                    hourlyForecast = hourlyForecastPoints,
                    dailyForecast = tenDayForecast,
                    fishingSafety = fishingSafety
                )

                Result.success(report)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun probeNearestCoastalMarine(
        latitude: Double,
        longitude: Double,
        model: String? = "ecmwf_wam025",
        apiKey: String? = null
    ): MarineResponse? {
        val offsets = listOf(
            Pair(0.0, -0.08), Pair(0.0, 0.08), Pair(0.08, 0.0), Pair(-0.08, 0.0),
            Pair(0.06, -0.06), Pair(-0.06, -0.06), Pair(0.06, 0.06), Pair(-0.06, 0.06),
            Pair(0.0, -0.16), Pair(0.0, 0.16), Pair(0.16, 0.0), Pair(-0.16, 0.0)
        )
        for (offset in offsets) {
            try {
                val candidate = marineApi.getMarineConditions(
                    latitude = latitude + offset.first,
                    longitude = longitude + offset.second,
                    models = model,
                    cellSelection = "sea",
                    apiKey = apiKey?.ifBlank { null }
                )
                if (candidate.current?.waveHeight != null && (candidate.current.waveHeight ?: 0.0) >= 0.0) {
                    return candidate
                }
            } catch (e: Exception) {
                // probe next offset
            }
        }
        return null
    }

    private fun mergeMarineResponses(
        primary: MarineResponse,
        secondary: MarineResponse?
    ): MarineResponse {
        val curPrimary = primary.current
        val curSec = secondary?.current
        val primaryHeight = curPrimary?.waveHeight

        if (primaryHeight == null || primaryHeight <= 0.0) {
            return secondary ?: primary
        }

        // Calculate scaled wind wave and swell wave from secondary or use standard ratio
        val secWind = curSec?.windWaveHeight
        val secSwell = curSec?.swellWaveHeight
        val secCombined = if (secWind != null && secSwell != null) {
            kotlin.math.sqrt(secWind * secWind + secSwell * secSwell)
        } else null

        val ratio = if (secCombined != null && secCombined > 0.05) {
            primaryHeight / secCombined
        } else null

        val mergedWindWave = when {
            ratio != null && secWind != null -> (secWind * ratio)
            curSec?.windWaveHeight != null -> curSec.windWaveHeight
            else -> primaryHeight * 0.70
        }

        val mergedSwellWave = when {
            ratio != null && secSwell != null -> (secSwell * ratio)
            curSec?.swellWaveHeight != null -> curSec.swellWaveHeight
            else -> primaryHeight * 0.50
        }

        val mergedCurrent = curPrimary.copy(
            windWaveHeight = mergedWindWave,
            windWaveDirection = curSec?.windWaveDirection ?: curPrimary.waveDirection,
            windWavePeriod = curSec?.windWavePeriod ?: curPrimary.wavePeriod,
            swellWaveHeight = mergedSwellWave,
            swellWaveDirection = curSec?.swellWaveDirection ?: curPrimary.waveDirection,
            swellWavePeriod = curSec?.swellWavePeriod ?: curPrimary.wavePeriod
        )

        // Hourly: use primary waveHeight, waveDirection, wavePeriod, and secondary/scaled wind & swell
        val primaryHourly = primary.hourly
        val secHourly = secondary?.hourly
        val hourlyTimes = primaryHourly?.time ?: secHourly?.time ?: emptyList()
        val mergedHourlyWave = primaryHourly?.waveHeight ?: secHourly?.waveHeight
        val mergedHourlyDir = primaryHourly?.waveDirection ?: secHourly?.waveDirection
        val mergedHourlyPeriod = primaryHourly?.wavePeriod ?: secHourly?.wavePeriod

        val mergedHourlyWindWave = secHourly?.windWaveHeight?.mapIndexed { idx, w ->
            val h = mergedHourlyWave?.getOrNull(idx)
            val sw = secHourly.swellWaveHeight?.getOrNull(idx)
            if (h != null && w != null && sw != null) {
                val comb = kotlin.math.sqrt(w * w + sw * sw)
                if (comb > 0.05) w * (h / comb) else w
            } else if (h != null) h * 0.70 else w
        } ?: mergedHourlyWave?.map { it?.times(0.70) }

        val mergedHourlySwellWave = secHourly?.swellWaveHeight?.mapIndexed { idx, s ->
            val h = mergedHourlyWave?.getOrNull(idx)
            val ww = secHourly.windWaveHeight?.getOrNull(idx)
            if (h != null && s != null && ww != null) {
                val comb = kotlin.math.sqrt(ww * ww + s * s)
                if (comb > 0.05) s * (h / comb) else s
            } else if (h != null) h * 0.50 else s
        } ?: mergedHourlyWave?.map { it?.times(0.50) }

        val mergedHourly = primaryHourly?.copy(
            time = hourlyTimes,
            waveHeight = mergedHourlyWave,
            waveDirection = mergedHourlyDir,
            wavePeriod = mergedHourlyPeriod,
            windWaveHeight = mergedHourlyWindWave,
            windWaveDirection = secHourly?.windWaveDirection ?: mergedHourlyDir,
            windWavePeriod = secHourly?.windWavePeriod ?: mergedHourlyPeriod,
            swellWaveHeight = mergedHourlySwellWave,
            swellWaveDirection = secHourly?.swellWaveDirection ?: mergedHourlyDir,
            swellWavePeriod = secHourly?.swellWavePeriod ?: mergedHourlyPeriod
        ) ?: secHourly

        // Daily: use primary waveHeightMax, waveDirectionDominant, wavePeriodMax
        val primaryDaily = primary.daily
        val secDaily = secondary?.daily
        val dailyTimes = primaryDaily?.time ?: secDaily?.time ?: emptyList()
        val mergedDailyMax = primaryDaily?.waveHeightMax ?: secDaily?.waveHeightMax
        val mergedDailyDir = primaryDaily?.waveDirectionDominant ?: secDaily?.waveDirectionDominant
        val mergedDailyPeriod = primaryDaily?.wavePeriodMax ?: secDaily?.wavePeriodMax

        val mergedDaily = primaryDaily?.copy(
            time = dailyTimes,
            waveHeightMax = mergedDailyMax,
            waveDirectionDominant = mergedDailyDir,
            wavePeriodMax = mergedDailyPeriod,
            windWaveHeightMax = secDaily?.windWaveHeightMax,
            swellWaveHeightMax = secDaily?.swellWaveHeightMax
        ) ?: secDaily

        return primary.copy(
            current = mergedCurrent,
            hourly = mergedHourly,
            daily = mergedDaily
        )
    }

    private fun build10DayDailyForecast(
        marineDaily: MarineDaily?,
        weatherDaily: WeatherDaily?,
        marineHourly: MarineHourly?,
        weatherHourly: WeatherHourly?,
        lang: AppLanguage
    ): List<DailyForecastDay> {
        val weatherDates = weatherDaily?.time ?: emptyList()
        val daysCount = kotlin.math.min(10, weatherDates.size)
        if (daysCount == 0) return emptyList()

        val weatherHourlyTimes = weatherHourly?.time ?: emptyList()
        val marineHourlyTimes = marineHourly?.time ?: emptyList()
        val marineTimeIndexMap = marineHourlyTimes.withIndex().associate { it.value to it.index }

        val result = mutableListOf<DailyForecastDay>()

        for (dayIdx in 0 until daysCount) {
            val dateIso = weatherDates[dayIdx]
            val dayLabel = AppLocale.formatDayCardLabel(dateIso, dayIdx, lang)
            val fullDate = AppLocale.formatFullDate(dateIso, dayIdx, lang)
            val dayOfWeek = MarineUtils.getDayOfWeekRussian(dateIso)

            val weatherCode = weatherDaily?.weatherCode?.getOrNull(dayIdx) ?: 0
            val (weatherDesc, weatherIconRes) = AppLocale.decodeWeather(weatherCode, isDay = true, lang = lang)

            val tempMax = weatherDaily?.temperatureMax?.getOrNull(dayIdx) ?: 20.0
            val tempMin = weatherDaily?.temperatureMin?.getOrNull(dayIdx) ?: 15.0
            val tempAvg = (tempMax + tempMin) / 2.0
            val precipSum = weatherDaily?.precipitationSum?.getOrNull(dayIdx) ?: 0.0
            val precipProb = weatherDaily?.precipitationProbabilityMax?.getOrNull(dayIdx) ?: 0

            val windMax = weatherDaily?.windSpeedMax?.getOrNull(dayIdx) ?: 15.0
            val windDir = weatherDaily?.windDirectionDominant?.getOrNull(dayIdx) ?: 0.0
            val windDirCompass = AppLocale.degreesToCompass(windDir, lang)
            val windDirFull = AppLocale.degreesToFullCompass(windDir, lang)

            // Extract 24 hourly points for this specific day with exact time matching
            val dayHourlyPoints = mutableListOf<HourlyForecastPoint>()
            val dayPrefix = dateIso // e.g. "2026-08-20"
            for (hIdx in weatherHourlyTimes.indices) {
                val timeStr = weatherHourlyTimes[hIdx]
                if (timeStr.startsWith(dayPrefix)) {
                    val hourOfDay = try {
                        timeStr.substringAfter("T").substringBefore(":").toInt()
                    } catch (e: Exception) {
                        dayHourlyPoints.size
                    }
                    val timeLabel = String.format(Locale.getDefault(), "%02d:00", hourOfDay)

                    // Find corresponding marine index matching exact ISO timestamp
                    val mIdx = marineTimeIndexMap[timeStr] ?: hIdx
                    val rawHWave = marineHourly?.waveHeight?.getOrNull(mIdx)
                    val rawHWWind = marineHourly?.windWaveHeight?.getOrNull(mIdx)
                    val rawHWSwell = marineHourly?.swellWaveHeight?.getOrNull(mIdx)

                    val hWindSpeed = weatherHourly?.windSpeed?.getOrNull(hIdx) ?: 10.0
                    val hWindGusts = weatherHourly?.windGusts?.getOrNull(hIdx)

                    // Significant wave height calculation matching ECMWF / Windy:
                    // If wave_height is present, use it. If wind_wave and swell_wave present, combine them: sqrt(H_wind^2 + H_swell^2)
                    val hWave = when {
                        rawHWave != null && rawHWave >= 0.0 -> rawHWave
                        rawHWWind != null && rawHWSwell != null -> kotlin.math.sqrt(rawHWWind * rawHWWind + rawHWSwell * rawHWSwell)
                        rawHWWind != null -> rawHWWind
                        else -> kotlin.math.max(0.12, 0.0032 * Math.pow(hWindSpeed.coerceAtLeast(1.0), 1.52))
                    }

                    val hWaveDir = marineHourly?.waveDirection?.getOrNull(mIdx)
                        ?: marineHourly?.windWaveDirection?.getOrNull(mIdx)
                        ?: weatherHourly?.windDirection?.getOrNull(hIdx)
                        ?: 0.0
                    val hWavePeriod = marineHourly?.wavePeriod?.getOrNull(mIdx)
                        ?: marineHourly?.windWavePeriod?.getOrNull(mIdx)
                        ?: (if (hWave > 0.6) 4.5 else 3.2)
                    val hWindWave = rawHWWind ?: (hWave * 0.7)
                    val hSwellWave = rawHWSwell ?: (hWave * 0.5)
                    val hWindDir = weatherHourly?.windDirection?.getOrNull(hIdx) ?: 0.0
                    val hTemp = weatherHourly?.temperature?.getOrNull(hIdx) ?: 20.0
                    val hCode = weatherHourly?.weatherCode?.getOrNull(hIdx) ?: 0
                    val hPrecipProb = weatherHourly?.precipitationProbability?.getOrNull(hIdx) ?: 0
                    val hPrecipMm = weatherHourly?.precipitation?.getOrNull(hIdx) ?: 0.0

                    dayHourlyPoints.add(
                        HourlyForecastPoint(
                            timeLabel = timeLabel,
                            hourOfDay = hourOfDay,
                            waveHeightMeters = hWave,
                            waveDirectionDegrees = hWaveDir,
                            wavePeriodSeconds = hWavePeriod,
                            windWaveHeightMeters = hWindWave,
                            swellWaveHeightMeters = hSwellWave,
                            windSpeedKmH = hWindSpeed,
                            windGustsKmH = hWindGusts,
                            windDirectionDegrees = hWindDir,
                            temperatureC = hTemp,
                            weatherCode = hCode,
                            precipitationProbabilityPercent = hPrecipProb,
                            precipitationMm = hPrecipMm
                        )
                    )
                }
            }

            // Marine daily wave data
            val rawWaveMax = marineDaily?.waveHeightMax?.getOrNull(dayIdx)
            val hourlyMaxWave = dayHourlyPoints.map { it.waveHeightMeters }.maxOrNull()
            val waveDir = marineDaily?.waveDirectionDominant?.getOrNull(dayIdx) ?: windDir
            val wavePeriod = marineDaily?.wavePeriodMax?.getOrNull(dayIdx)
            val isWaterAvailable = (rawWaveMax != null && rawWaveMax >= 0.0) || (hourlyMaxWave != null && hourlyMaxWave > 0.15)
            val computedWaveMax = rawWaveMax ?: hourlyMaxWave ?: kotlin.math.max(0.15, 0.0032 * Math.pow(windMax.coerceAtLeast(1.0), 1.52))

            val avgWind = if (dayHourlyPoints.isNotEmpty()) {
                dayHourlyPoints.map { it.windSpeedKmH }.average()
            } else windMax * 0.75

            val avgWave = if (dayHourlyPoints.isNotEmpty()) {
                dayHourlyPoints.map { it.waveHeightMeters }.average()
            } else computedWaveMax

            result.add(
                DailyForecastDay(
                    dayIndex = dayIdx,
                    dateIso = dateIso,
                    dayLabelRu = dayLabel,
                    dayOfWeekRu = dayOfWeek,
                    fullDateRu = fullDate,
                    weatherCode = weatherCode,
                    weatherDescriptionRu = weatherDesc,
                    weatherIconRes = weatherIconRes,
                    tempMaxC = tempMax,
                    tempMinC = tempMin,
                    tempAvgC = tempAvg,
                    precipitationSumMm = precipSum,
                    precipitationProbabilityPercent = precipProb,
                    windSpeedMaxKmH = windMax,
                    windSpeedAvgKmH = avgWind,
                    windDirectionDegrees = windDir,
                    windDirectionCompass = windDirCompass,
                    windDirectionFullRu = windDirFull,
                    waveHeightMaxMeters = computedWaveMax,
                    waveHeightAvgMeters = avgWave,
                    waveDirectionDegrees = waveDir,
                    waveDirectionCompass = AppLocale.degreesToCompass(waveDir, lang),
                    waveDirectionFullRu = AppLocale.degreesToFullCompass(waveDir, lang),
                    wavePeriodSeconds = wavePeriod ?: (if (computedWaveMax > 0.6) 4.5 else 3.2),
                    isWaterDataAvailable = isWaterAvailable,
                    hourlyForecast = dayHourlyPoints
                )
            )
        }
        return result
    }

    private fun buildHourlyForecast(
        marineHourly: MarineHourly?,
        weatherHourly: WeatherHourly?,
        currentWindKmH: Double
    ): List<HourlyForecastPoint> {
        val weatherTimes = weatherHourly?.time ?: emptyList()
        val marineHourlyTimes = marineHourly?.time ?: emptyList()
        val marineTimeIndexMap = marineHourlyTimes.withIndex().associate { it.value to it.index }

        val count = kotlin.math.min(24, weatherTimes.size)
        val result = mutableListOf<HourlyForecastPoint>()

        for (i in 0 until count) {
            val rawTime = weatherTimes.getOrNull(i) ?: ""
            val hourOfDay = try {
                rawTime.substringAfter("T").substringBefore(":").toInt()
            } catch (e: Exception) {
                i
            }
            val timeLabel = String.format(Locale.getDefault(), "%02d:00", hourOfDay)

            val mIdx = marineTimeIndexMap[rawTime] ?: i
            val rawHWave = marineHourly?.waveHeight?.getOrNull(mIdx)
            val rawHWWind = marineHourly?.windWaveHeight?.getOrNull(mIdx)
            val rawHWSwell = marineHourly?.swellWaveHeight?.getOrNull(mIdx)

            val windSpeed = weatherHourly?.windSpeed?.getOrNull(i) ?: currentWindKmH
            val windGusts = weatherHourly?.windGusts?.getOrNull(i)

            val waveH = when {
                rawHWave != null && rawHWave >= 0.0 -> rawHWave
                rawHWWind != null && rawHWSwell != null -> kotlin.math.sqrt(rawHWWind * rawHWWind + rawHWSwell * rawHWSwell)
                rawHWWind != null -> rawHWWind
                else -> kotlin.math.max(0.12, 0.0032 * Math.pow(windSpeed.coerceAtLeast(1.0), 1.52))
            }

            val waveDir = marineHourly?.waveDirection?.getOrNull(mIdx)
                ?: marineHourly?.windWaveDirection?.getOrNull(mIdx)
                ?: weatherHourly?.windDirection?.getOrNull(i)
                ?: 0.0
            val wavePeriod = marineHourly?.wavePeriod?.getOrNull(mIdx)
                ?: marineHourly?.windWavePeriod?.getOrNull(mIdx)
                ?: (if (waveH > 0.6) 4.5 else 3.2)
            val windWaveH = rawHWWind ?: (waveH * 0.7)
            val swellWaveH = rawHWSwell ?: (waveH * 0.5)
            val windDir = weatherHourly?.windDirection?.getOrNull(i) ?: 0.0
            val temp = weatherHourly?.temperature?.getOrNull(i) ?: 20.0
            val code = weatherHourly?.weatherCode?.getOrNull(i) ?: 0
            val precipProb = weatherHourly?.precipitationProbability?.getOrNull(i) ?: 0
            val precipMm = weatherHourly?.precipitation?.getOrNull(i) ?: 0.0

            result.add(
                HourlyForecastPoint(
                    timeLabel = timeLabel,
                    hourOfDay = hourOfDay,
                    waveHeightMeters = waveH,
                    waveDirectionDegrees = waveDir,
                    wavePeriodSeconds = wavePeriod,
                    windWaveHeightMeters = windWaveH,
                    swellWaveHeightMeters = swellWaveH,
                    windSpeedKmH = windSpeed,
                    windGustsKmH = windGusts,
                    windDirectionDegrees = windDir,
                    temperatureC = temp,
                    weatherCode = code,
                    precipitationProbabilityPercent = precipProb,
                    precipitationMm = precipMm
                )
            )
        }
        return result
    }

    private fun findNearestHotspotName(lat: Double, lon: Double, lang: AppLanguage): String? {
        var minDistance = Double.MAX_VALUE
        var nearest: MarineHotspot? = null

        for (spot in popularHotspots) {
            val dist = MarineUtils.calculateDistanceKm(lat, lon, spot.latitude, spot.longitude)
            if (dist < minDistance) {
                minDistance = dist
                nearest = spot
            }
        }

        return if (minDistance <= 60.0 && nearest != null) {
            "${nearest.getName(lang)} (${nearest.getSeaName(lang)})"
        } else if (minDistance <= 150.0 && nearest != null) {
            when (lang) {
                AppLanguage.RUSSIAN -> "Р-н ${nearest.nameRu}, ${nearest.seaNameRu}"
                AppLanguage.ENGLISH -> "Near ${nearest.nameEn}, ${nearest.seaNameEn}"
                AppLanguage.GEORGIAN -> "${nearest.nameKa}-ს მიდამოები, ${nearest.seaNameKa}"
            }
        } else null
    }
}
