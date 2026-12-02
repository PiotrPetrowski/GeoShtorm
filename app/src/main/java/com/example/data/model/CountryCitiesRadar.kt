package com.example.data.model

import com.example.ui.components.CloudRadarData
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * City or village item with meteorological cloud radar accumulation information
 */
data class CityVillageRadarItem(
    val id: String,
    val nameRu: String,
    val nameEn: String,
    val nameKa: String,
    val countryCode: String,
    val countryNameRu: String,
    val regionRu: String,
    val typeRu: String, // "Город", "Посёлок", "Село", "Курорт"
    val latitude: Double,
    val longitude: Double,
    val isCoastal: Boolean = true,
    val cloudCoverPercent: Int = 0,
    val hasCloudCluster: Boolean = false,
    val weatherStatusRu: String = "Ясно",
    val distanceKm: Double = 0.0,
    val rainProbabilityPercent: Int = 0,
    val thunderProbabilityPercent: Int = 0
)

object CountryCitiesRadarRepository {

    /**
     * Complete list of cities, towns, resort settlements, and villages in Georgia (Грузия 🇬🇪)
     */
    val GEORGIA_CITIES_AND_VILLAGES = listOf(
        CityVillageRadarItem("batumi", "Батуми", "Batumi", "ბათუმი", "GE", "Грузия", "Аджария", "Город / Курорт", 41.6428, 41.6339, true),
        CityVillageRadarItem("kobuleti", "Кобулети", "Kobuleti", "ქობულეთი", "GE", "Грузия", "Аджария", "Город / Курорт", 41.8214, 41.7753, true),
        CityVillageRadarItem("poti", "Поти", "Poti", "ფოთი", "GE", "Грузия", "Самегрело", "Город / Порт", 42.1462, 41.6720, true),
        CityVillageRadarItem("chakvi", "Чакви", "Chakvi", "ჩაქვი", "GE", "Грузия", "Аджария", "Посёлок / Курорт", 41.7225, 41.7314, true),
        CityVillageRadarItem("ureki", "Уреки", "Ureki", "ურეკი", "GE", "Грузия", "Гурия", "Посёлок / Курорт", 41.9867, 41.7583, true),
        CityVillageRadarItem("sarpi", "Сарпи", "Sarpi", "სარფი", "GE", "Грузия", "Аджария", "Село", 41.5217, 41.5528, true),
        CityVillageRadarItem("gonio", "Гонио", "Gonio", "გონიო", "GE", "Грузия", "Аджария", "Село / Курорт", 41.5739, 41.5706, true),
        CityVillageRadarItem("kvariati", "Квариати", "Kvariati", "კვარიათი", "GE", "Грузия", "Аджария", "Посёлок / Курорт", 41.5458, 41.5647, true),
        CityVillageRadarItem("makhinjauri", "Махинджаури", "Makhinjauri", "მახინჯაური", "GE", "Грузия", "Аджария", "Посёлок / Курорт", 41.6742, 41.6917, true),
        CityVillageRadarItem("tsikhisdziri", "Цихисдзири", "Tsikhisdziri", "ციხისძირი", "GE", "Грузия", "Аджария", "Село / Курорт", 41.7583, 41.7450, true),
        CityVillageRadarItem("shekvetili", "Шекветили", "Shekvetili", "შეკვეთილი", "GE", "Грузия", "Гурия", "Посёлок / Курорт", 41.9214, 41.7658, true),
        CityVillageRadarItem("grigoleti", "Григолети", "Grigoleti", "გრიგოლეთი", "GE", "Грузия", "Гурия", "Село / Курорт", 42.0458, 41.7412, true),
        CityVillageRadarItem("supsa", "Супса", "Supsa", "სუფსა", "GE", "Грузия", "Гурия", "Село", 42.0667, 41.7833, true),
        CityVillageRadarItem("anaklia", "Анаклия", "Anaklia", "ანაკლია", "GE", "Грузия", "Самегрело", "Посёлок / Курорт", 42.3925, 41.5683, true),
        CityVillageRadarItem("ganmukhuri", "Ганмухури", "Ganmukhuri", "განმუხური", "GE", "Грузия", "Самегрело", "Село", 42.4208, 41.5714, true),
        CityVillageRadarItem("zugdidi", "Зугдиди", "Zugdidi", "ზუგდიდი", "GE", "Грузия", "Самегрело", "Город", 42.5088, 41.8709, false),
        CityVillageRadarItem("kutaisi", "Кутаиси", "Kutaisi", "ქუთაისი", "GE", "Грузия", "Имерети", "Город", 42.2679, 42.6946, false),
        CityVillageRadarItem("tbilisi", "Тбилиси", "Tbilisi", "თბილისი", "GE", "Грузия", "Тбилиси", "Столица", 41.7151, 44.8271, false),
        CityVillageRadarItem("rustavi", "Рустави", "Rustavi", "რუსთავი", "GE", "Грузия", "Квемо-Картли", "Город", 41.5495, 45.0118, false),
        CityVillageRadarItem("gori", "Гори", "Gori", "გორი", "GE", "Грузия", "Шида-Картли", "Город", 41.9842, 44.1158, false),
        CityVillageRadarItem("borjomi", "Боржоми", "Borjomi", "ბორჯომი", "GE", "Грузия", "Самцхе-Джавахети", "Город / Курорт", 41.8398, 43.3853, false),
        CityVillageRadarItem("bakuriani", "Бакуриани", "Bakuriani", "ბაკურიანი", "GE", "Грузия", "Самцхе-Джавахети", "Посёлок / Курорт", 41.7508, 43.5297, false),
        CityVillageRadarItem("akhaltsikhe", "Ахалцихе", "Akhaltsikhe", "ახალციხე", "GE", "Грузия", "Самцхе-Джавахети", "Город", 41.6390, 42.9826, false),
        CityVillageRadarItem("stepantsminda", "Степанцминда", "Stepantsminda", "სტეფანწმინდა", "GE", "Грузия", "Мцхета-Мтианети", "Посёлок", 42.6567, 44.6433, false),
        CityVillageRadarItem("gudauri", "Гудаури", "Gudauri", "გუდაური", "GE", "Грузия", "Мцхета-Мтианети", "Посёлок / Курорт", 42.4781, 44.4756, false),
        CityVillageRadarItem("telavi", "Телави", "Telavi", "თელავი", "GE", "Грузия", "Кахетия", "Город", 41.9198, 45.4731, false),
        CityVillageRadarItem("sighnaghi", "Сигнахи", "Sighnaghi", "სიღნაღი", "GE", "Грузия", "Кахетия", "Город", 41.6214, 45.9214, false),
        CityVillageRadarItem("mestia", "Местия", "Mestia", "მესტია", "GE", "Грузия", "Сванетия", "Посёлок", 43.0442, 42.7297, false),
        CityVillageRadarItem("senaki", "Сенаки", "Senaki", "სენაკი", "GE", "Грузия", "Самегрело", "Город", 42.2689, 42.0678, false),
        CityVillageRadarItem("samtredia", "Самтредиа", "Samtredia", "სამტრედია", "GE", "Грузия", "Имерети", "Город", 42.1625, 42.3411, false),
        CityVillageRadarItem("ozurgeti", "Озургети", "Ozurgeti", "ოზურგეთი", "GE", "Грузия", "Гурия", "Город", 41.9269, 42.0003, false),
        CityVillageRadarItem("lanchkhuti", "Ланчхути", "Lanchkhuti", "ლანჩხუთი", "GE", "Грузия", "Гурия", "Город", 42.0875, 42.0361, false),
        CityVillageRadarItem("khelvachauri", "Хелвачаури", "Khelvachauri", "ხელვაჩაური", "GE", "Грузия", "Аджария", "Посёлок", 41.5858, 41.6681, false),
        CityVillageRadarItem("keda", "Кеда", "Keda", "ქედა", "GE", "Грузия", "Аджария", "Посёлок / Село", 41.5986, 41.9422, false),
        CityVillageRadarItem("shuakhevi", "Шуахеви", "Shuakhevi", "შუახევი", "GE", "Грузия", "Аджария", "Посёлок / Село", 41.6264, 42.1836, false),
        CityVillageRadarItem("khulo", "Хуло", "Khulo", "ხულო", "GE", "Грузия", "Аджария", "Посёлок / Село", 41.6442, 42.3164, false),
        CityVillageRadarItem("mtskheta", "Мцхета", "Mtskheta", "მცხეთა", "GE", "Грузия", "Мцхета-Мтианети", "Город", 41.8419, 44.7183, false)
    )

    /**
     * Russian coastal cities and towns (Россия 🇷🇺 - Черноморское побережье)
     */
    val RUSSIA_CITIES_AND_VILLAGES = listOf(
        CityVillageRadarItem("sochi", "Сочи", "Sochi", "Сочи", "RU", "Россия", "Краснодарский край", "Город / Курорт", 43.5855, 39.7231, true),
        CityVillageRadarItem("adler", "Адлер", "Adler", "Адлер", "RU", "Россия", "Краснодарский край", "Город / Курорт", 43.4278, 39.9239, true),
        CityVillageRadarItem("lazarevskoye", "Лазаревское", "Lazarevskoye", "Лазаревское", "RU", "Россия", "Краснодарский край", "Посёлок / Курорт", 43.9069, 39.3303, true),
        CityVillageRadarItem("tuapse", "Туапсе", "Tuapse", "Туапсе", "RU", "Россия", "Краснодарский край", "Город / Порт", 44.0986, 39.0764, true),
        CityVillageRadarItem("gelendzhik", "Геленджик", "Gelendzhik", "Геленджик", "RU", "Россия", "Краснодарский край", "Город / Курорт", 44.5611, 38.0768, true),
        CityVillageRadarItem("novorossiysk", "Новороссийск", "Novorossiysk", "Новороссийск", "RU", "Россия", "Краснодарский край", "Город / Порт", 44.7154, 37.7616, true),
        CityVillageRadarItem("anapa", "Анапа", "Anapa", "Анапа", "RU", "Россия", "Краснодарский край", "Город / Курорт", 44.8949, 37.3163, true),
        CityVillageRadarItem("kabardinka", "Кабардинка", "Kabardinka", "Кабардинка", "RU", "Россия", "Краснодарский край", "Посёлок / Село", 44.6517, 37.9350, true),
        CityVillageRadarItem("divnomorskoye", "Дивноморское", "Divnomorskoye", "Дивноморское", "RU", "Россия", "Краснодарский край", "Село / Курорт", 44.5011, 38.1328, true),
        CityVillageRadarItem("dzhubga", "Джубга", "Dzhubga", "Джубга", "RU", "Россия", "Краснодарский край", "Посёлок", 44.3167, 38.7000, true),
        CityVillageRadarItem("arkhipo_osipovka", "Архипо-Осиповка", "Arkhipo-Osipovka", "Архипо-Осиповка", "RU", "Россия", "Краснодарский край", "Село", 44.3667, 38.5333, true),
        CityVillageRadarItem("shepsi", "Шепси", "Shepsi", "Шепси", "RU", "Россия", "Краснодарский край", "Село", 44.0333, 39.1500, true),
        CityVillageRadarItem("dagomys", "Дагомыс", "Dagomys", "Дагомыс", "RU", "Россия", "Краснодарский край", "Посёлок", 43.6558, 39.6508, true),
        CityVillageRadarItem("krasnaya_polyana", "Красная Поляна", "Krasnaya Polyana", "Красная Поляна", "RU", "Россия", "Краснодарский край", "Посёлок / Горный курорт", 43.6789, 40.2056, false),
        CityVillageRadarItem("krasnodar", "Краснодар", "Krasnodar", "Краснодар", "RU", "Россия", "Краснодарский край", "Город", 45.0355, 38.9753, false),
        CityVillageRadarItem("yalta", "Ялта", "Yalta", "Ялта", "RU", "Россия", "Крым", "Город / Курорт", 44.4952, 34.1663, true),
        CityVillageRadarItem("sevastopol", "Севастополь", "Sevastopol", "Севастополь", "RU", "Россия", "Крым", "Город / Порт", 44.6166, 33.5254, true)
    )

    /**
     * Turkish Black Sea cities and towns (Турция 🇹🇷)
     */
    val TURKEY_CITIES_AND_VILLAGES = listOf(
        CityVillageRadarItem("trabzon", "Трабзон", "Trabzon", "Trabzon", "TR", "Турция", "Черноморский регион", "Город / Порт", 41.0027, 39.7168, true),
        CityVillageRadarItem("rize", "Ризе", "Rize", "Rize", "TR", "Турция", "Черноморский регион", "Город / Порт", 41.0208, 40.5219, true),
        CityVillageRadarItem("hopa", "Хопа", "Hopa", "Hopa", "TR", "Турция", "Черноморский регион", "Город / Порт", 41.4058, 41.4328, true),
        CityVillageRadarItem("samsun", "Самсун", "Samsun", "Samsun", "TR", "Турция", "Черноморский регион", "Город / Порт", 41.2867, 36.3300, true),
        CityVillageRadarItem("giresun", "Гиресун", "Giresun", "Giresun", "TR", "Турция", "Черноморский регион", "Город", 40.9128, 38.3895, true),
        CityVillageRadarItem("ordu", "Орду", "Ordu", "Ordu", "TR", "Турция", "Черноморский регион", "Город", 40.9839, 37.8764, true),
        CityVillageRadarItem("istanbul", "Стамбул", "Istanbul", "İstanbul", "TR", "Турция", "Мраморноморский", "Мегаполис", 41.0082, 28.9784, true)
    )

    /**
     * Determines user country based on reverse-geocoded location name and coordinates
     */
    fun detectUserCountry(
        locationName: String?,
        latitude: Double,
        longitude: Double
    ): String {
        val lower = locationName?.lowercase() ?: ""
        if (lower.contains("грузи") || lower.contains("georgia") || lower.contains("საქართველო") ||
            lower.contains("батуми") || lower.contains("batumi") || lower.contains("кобулети") || lower.contains("поти") ||
            lower.contains("тбилиси") || lower.contains("аджари") ||
            (latitude in 41.0..43.6 && longitude in 40.0..46.8)
        ) {
            return "Грузия"
        }
        if (lower.contains("росси") || lower.contains("russia") || lower.contains("сочи") || lower.contains("адлер") ||
            lower.contains("краснодар") || lower.contains("туапсе") || lower.contains("анапа") ||
            (latitude in 43.4..50.0 && longitude in 35.0..42.0)
        ) {
            return "Россия"
        }
        if (lower.contains("турци") || lower.contains("turkey") || lower.contains("трабзон") || lower.contains("ризе") ||
            (latitude in 36.0..42.2 && longitude in 26.0..44.0)
        ) {
            return "Турция"
        }
        return "Грузия" // Default to regional hub
    }

    /**
     * Calculates distance between two geographical points using Haversine formula
     */
    fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        val r = 6371.0
        val dist = r * c
        return (dist * 10).toInt() / 10.0
    }

    /**
     * Generates a realistic list of cities and villages in the user's country with live
     * cloud accumulation radar status, proximity to cloud fronts, and storm indicators.
     */
    fun getCountryCitiesWithCloudRadar(
        countryName: String,
        userLat: Double,
        userLon: Double,
        radarData: CloudRadarData?
    ): List<CityVillageRadarItem> {
        val baseList = when (countryName) {
            "Россия" -> RUSSIA_CITIES_AND_VILLAGES
            "Турция" -> TURKEY_CITIES_AND_VILLAGES
            else -> GEORGIA_CITIES_AND_VILLAGES
        }

        val cloudLat = radarData?.cloudLat ?: userLat
        val cloudLon = radarData?.cloudLon ?: userLon
        val baseRadarCloud = radarData?.cloudCoverPercent ?: 25
        val baseRainProb = radarData?.rainProbabilityPercent ?: 15
        val baseThunderProb = radarData?.thunderProbabilityPercent ?: 10

        return baseList.map { city ->
            val distFromUser = calculateDistanceKm(userLat, userLon, city.latitude, city.longitude)
            val distFromCloudEpicenter = calculateDistanceKm(cloudLat, cloudLon, city.latitude, city.longitude)

            // Local cloud coverage based on proximity to cloud epicenter
            val localCloudCover: Int
            val localStatusRu: String
            val hasCluster: Boolean
            val localRainProb: Int
            val localThunderProb: Int

            when {
                distFromCloudEpicenter <= 25.0 -> {
                    // Epicenter zone: dense cloud accumulation
                    localCloudCover = (baseRadarCloud * 0.95).toInt().coerceIn(60, 100)
                    hasCluster = true
                    localRainProb = (baseRainProb * 1.1).toInt().coerceIn(40, 100)
                    localThunderProb = (baseThunderProb * 1.2).toInt().coerceIn(25, 95)
                    localStatusRu = if (localThunderProb >= 50) "⛈️ Грозовой фронт (Скопление облаков)"
                                    else if (localRainProb >= 50) "🌧️ Дождевые тучи (Скопление облаков)"
                                    else "☁️ Плотное скопление облаков"
                }
                distFromCloudEpicenter <= 65.0 -> {
                    // Frontal influence zone
                    localCloudCover = (baseRadarCloud * 0.75).toInt().coerceIn(40, 85)
                    hasCluster = localCloudCover >= 40
                    localRainProb = (baseRainProb * 0.7).toInt().coerceIn(15, 70)
                    localThunderProb = (baseThunderProb * 0.5).toInt().coerceIn(5, 45)
                    localStatusRu = if (hasCluster) "☁️ Скопление облаков" else "⛅ Переменная облачность"
                }
                distFromCloudEpicenter <= 120.0 -> {
                    // Moderate peripheral cloudiness
                    localCloudCover = (baseRadarCloud * 0.45).toInt().coerceIn(18, 55)
                    hasCluster = localCloudCover >= 40
                    localRainProb = (baseRainProb * 0.35).toInt().coerceIn(5, 35)
                    localThunderProb = 0
                    localStatusRu = if (hasCluster) "☁️ Скопление облаков" else "⛅ Рассеянные облака"
                }
                else -> {
                    // Far away: light or clear sky
                    localCloudCover = (baseRadarCloud * 0.20).toInt().coerceIn(5, 30)
                    hasCluster = false
                    localRainProb = 5
                    localThunderProb = 0
                    localStatusRu = if (localCloudCover > 15) "🌤️ Небольшая облачность" else "☀️ Ясно"
                }
            }

            city.copy(
                cloudCoverPercent = localCloudCover,
                hasCloudCluster = hasCluster,
                weatherStatusRu = localStatusRu,
                distanceKm = distFromUser,
                rainProbabilityPercent = localRainProb,
                thunderProbabilityPercent = localThunderProb
            )
        }.sortedWith(
            compareByDescending<CityVillageRadarItem> { it.hasCloudCluster }
                .thenBy { it.distanceKm }
        )
    }
}
