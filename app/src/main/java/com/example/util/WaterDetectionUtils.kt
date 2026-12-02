package com.example.util

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Utility for detecting whether coordinates are located on water bodies
 * (Sea, River, Lake, Reservoir) and identifying the water body name.
 */
object WaterDetectionUtils {

    data class WaterZone(
        val name: String,
        val minLat: Double,
        val maxLat: Double,
        val minLon: Double,
        val maxLon: Double
    ) {
        fun contains(lat: Double, lon: Double): Boolean {
            return lat in minLat..maxLat && lon in minLon..maxLon
        }
    }

    // Key marine and freshwater zones
    private val waterZones = listOf(
        // Black Sea (Черное море)
        WaterZone("Черное море (Батуми / Кавказ)", 41.40, 42.00, 41.35, 41.65),
        WaterZone("Черное море (Поти / Анаклия)", 42.00, 42.50, 41.40, 41.60),
        WaterZone("Черное море (Сочи / Туапсе / Анапа)", 43.20, 45.00, 37.00, 40.00),
        WaterZone("Черное море (Крым / Севастополь)", 44.20, 45.80, 33.00, 36.60),
        WaterZone("Черное море (Основной бассейн)", 40.80, 46.60, 27.30, 41.80),

        // Sea of Azov (Азовское море)
        WaterZone("Азовское море", 45.20, 47.30, 34.80, 39.30),
        WaterZone("Таганрогский залив", 46.80, 47.30, 38.00, 39.30),

        // Caspian Sea (Каспийское море)
        WaterZone("Каспийское море (Север / Дельта Волги)", 44.50, 47.20, 46.50, 52.50),
        WaterZone("Каспийское море (Махачкала / Дербент)", 41.50, 44.50, 47.50, 51.50),
        WaterZone("Каспийское море (Бассейн)", 36.50, 47.20, 46.50, 54.50),

        // Baltic Sea & Gulf of Finland (Балтийское море и Финский залив)
        WaterZone("Финский залив (СПб / Кронштадт)", 59.80, 60.25, 29.00, 30.30),
        WaterZone("Выборгский залив", 60.40, 60.75, 28.30, 28.90),
        WaterZone("Балтийское море (Калининградский залив)", 54.40, 54.80, 19.80, 20.60),
        WaterZone("Балтийское море", 54.00, 60.50, 19.00, 30.30),

        // Major Lakes & Reservoirs
        WaterZone("Ладожское озеро", 59.90, 61.80, 30.00, 33.20),
        WaterZone("Онежское озеро", 60.80, 62.90, 34.10, 36.50),
        WaterZone("Озеро Байкал", 51.40, 55.80, 103.50, 109.90),
        WaterZone("Озеро Палиастоми", 42.10, 42.17, 41.68, 41.76),
        WaterZone("Озеро Рица", 43.46, 43.50, 40.52, 40.56),
        WaterZone("Озеро Селигер", 57.00, 57.30, 32.80, 33.40),
        WaterZone("Озеро Ильмень", 58.15, 58.45, 31.10, 31.60),
        WaterZone("Псковско-Чудское озеро", 57.80, 59.00, 27.30, 28.00),
        WaterZone("Рыбинское водохранилище", 58.00, 58.90, 37.50, 39.00),
        WaterZone("Куйбышевское водохранилище", 53.40, 55.80, 48.00, 50.00),
        WaterZone("Краснодарское водохранилище", 44.90, 45.10, 39.00, 39.60),
        WaterZone("Цимлянское водохранилище", 47.50, 48.60, 41.80, 44.00),
        WaterZone("Волгоградское водохранилище", 48.80, 51.50, 44.50, 46.20),
        WaterZone("Горьковское водохранилище", 56.60, 57.50, 42.50, 43.80),
        WaterZone("Братское водохранилище", 55.00, 56.50, 101.50, 103.50),

        // Major Rivers
        WaterZone("Река Нева", 59.80, 60.00, 30.10, 31.05),
        WaterZone("Река Волга (Дельта / Астрахань)", 45.60, 46.50, 47.50, 48.50),
        WaterZone("Река Волга (Самара / Казань / Саратов / Волгоград)", 48.50, 56.00, 44.00, 50.50),
        WaterZone("Река Дон (Ростов-на-Дону / Азов)", 47.00, 47.40, 39.00, 40.50),
        WaterZone("Река Кубань", 45.00, 45.40, 37.00, 39.20),
        WaterZone("Река Риони", 42.10, 42.30, 41.55, 42.70),
        WaterZone("Река Чорохи", 41.55, 41.62, 41.56, 41.65),
        WaterZone("Река Днепр", 46.40, 48.50, 32.00, 35.50),
        WaterZone("Река Обь / Обская губа", 53.00, 67.00, 68.00, 84.00),
        WaterZone("Река Енисей / Енисейский залив", 55.50, 72.00, 80.00, 93.00),
        WaterZone("Река Амур", 48.00, 53.50, 131.00, 141.00)
    )

    /**
     * Determines whether the given location is on a water body.
     * Evaluates explicit status, movement speed, vessel type, and geographic water boundaries.
     */
    fun isLocationOnWater(
        latitude: Double,
        longitude: Double,
        vesselType: String = "",
        speedKmh: Double = 0.0,
        statusText: String = ""
    ): Boolean {
        val lowerStatus = statusText.lowercase()

        // 1. Explicit negative ashore status
        if (lowerStatus.contains("дома") ||
            lowerStatus.contains("на берегу") ||
            lowerStatus.contains("в гараже") ||
            lowerStatus.contains("на суше") ||
            lowerStatus.contains("в порту на суше") ||
            lowerStatus.contains("не на воде") ||
            lowerStatus.contains("офлайн")
        ) {
            return false
        }

        // 2. Explicit positive marine/water status
        if (lowerStatus.contains("в море") ||
            lowerStatus.contains("на воде") ||
            lowerStatus.contains("на рыбалке") ||
            lowerStatus.contains("на катере") ||
            lowerStatus.contains("на лодке") ||
            lowerStatus.contains("вышел в море") ||
            lowerStatus.contains("троллинг") ||
            lowerStatus.contains("на банке") ||
            lowerStatus.contains("в дрейфе") ||
            lowerStatus.contains("на якоре") ||
            lowerStatus.contains("переход") ||
            lowerStatus.contains("на реке") ||
            lowerStatus.contains("на озере") ||
            lowerStatus.contains("в заливе") ||
            lowerStatus.contains("на фарватере")
        ) {
            return true
        }

        // 3. Batumi coastline specific boundary check (very common in marine app)
        // In Batumi, longitude < 41.625 at lat ~41.64 is directly in the Black Sea
        if (latitude in 41.50..41.72 && longitude < 41.628) {
            return true
        }

        // 4. Check known water zones
        for (zone in waterZones) {
            if (zone.contains(latitude, longitude)) {
                return true
            }
        }

        // 5. If moving at boat speed with a marine vessel type
        val isMarineVessel = vesselType.isNotBlank() &&
                vesselType != "Пешком" &&
                vesselType != "На берегу" &&
                vesselType != "Автомобиль"
        if (isMarineVessel && speedKmh > 1.2) {
            return true
        }

        return false
    }

    /**
     * Identifies the name of the water body at the given coordinates.
     */
    fun detectWaterBodyName(latitude: Double, longitude: Double): String {
        for (zone in waterZones) {
            if (zone.contains(latitude, longitude)) {
                return zone.name
            }
        }
        return "В открытом море / На водоеме"
    }
}
