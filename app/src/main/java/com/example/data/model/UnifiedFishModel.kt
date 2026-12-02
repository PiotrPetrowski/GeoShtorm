package com.example.data.model

import com.example.util.AppLanguage

enum class FishDietType(val titleRu: String) {
    ALL("Все типы"),
    PREDATOR("🦈 Хищники"),
    PEACEFUL("🌿 Мирные / Травоядные"),
    DANGEROUS("⚠️ Опасные / Ядовитые")
}

data class UnifiedFishItem(
    val id: String,
    val biome: FishBiome,
    val nameRu: String,
    val nameEn: String,
    val nameKa: String,
    val latinName: String,
    val iconEmoji: String,
    val habitatRu: String,
    val typicalSizeWeightRu: String,
    val baitsAndLuresRu: String,
    val tackleAndRodsRu: String,
    val bestHoursRu: String,
    val weatherTipRu: String,
    val activeMonthsRu: String,
    val tacticsRu: String,
    val depthRu: String,
    val isDangerous: Boolean = false,
    val dangerWarningRu: String? = null,
    val biteCalendar: List<Int> = List(12) { 2 } // 12 months (0..3)
) {
    fun getName(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> nameRu
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.GEORGIAN -> nameKa
    }

    fun getTackleAndRods(lang: AppLanguage): String = tackleAndRodsRu
    fun getBaitsAndLures(lang: AppLanguage): String = baitsAndLuresRu
    fun getBestHours(lang: AppLanguage): String = bestHoursRu
    fun getWeatherTip(lang: AppLanguage): String = weatherTipRu
}

object UnifiedFishDatabase {
    val allWorldFish: List<UnifiedFishItem> by lazy {
        val list = mutableListOf<UnifiedFishItem>()

        // 1. Black Sea Fish (Чёрное море)
        BlackSeaFishDatabase.allFish.forEach { fish ->
            list.add(
                UnifiedFishItem(
                    id = "black_sea_${fish.id}",
                    biome = FishBiome.BLACK_SEA,
                    nameRu = fish.nameRu,
                    nameEn = fish.nameEn,
                    nameKa = fish.nameKa,
                    latinName = fish.latinName,
                    iconEmoji = fish.iconEmoji,
                    habitatRu = "Черноморское побережье, пирсы, скалы, рифы (${fish.depthRu})",
                    typicalSizeWeightRu = "15-55 см, 0.2-3.5 кг",
                    baitsAndLuresRu = fish.tackleAndBaitsRu,
                    tackleAndRodsRu = fish.tackleAndBaitsRu,
                    bestHoursRu = fish.weatherAndConditionsRu,
                    weatherTipRu = "Волна ${fish.bestWavesMeters}, штиль или нагонная волна",
                    activeMonthsRu = fish.monthsActiveRu,
                    tacticsRu = fish.weatherAndConditionsRu,
                    depthRu = fish.depthRu,
                    isDangerous = fish.category == FishCategory.DANGEROUS || fish.safetyWarningRu != null,
                    dangerWarningRu = fish.safetyWarningRu,
                    biteCalendar = List(12) { m -> if (m in 4..10) 2 else 1 }
                )
            )
        }

        // 2. Caspian Sea Fish (Каспийское море)
        CaspianSeaFishDatabase.allCaspianFish.forEach { fish ->
            val monthsActive = when {
                fish.biteCalendar.count { it >= 2 } >= 8 -> "Весна, Лето и Осень (Март - Ноябрь)"
                else -> "Весенне-осенний сезон"
            }
            list.add(
                UnifiedFishItem(
                    id = "caspian_${fish.id}",
                    biome = FishBiome.CASPIAN_SEA,
                    nameRu = fish.nameRu,
                    nameEn = fish.nameEn,
                    nameKa = fish.nameKa,
                    latinName = fish.latinName,
                    iconEmoji = fish.iconEmoji,
                    habitatRu = "Каспийский бассейн: ${fish.habitatRu}",
                    typicalSizeWeightRu = "до ${fish.maxLengthCm} см / ${fish.maxWeightKg} кг",
                    baitsAndLuresRu = fish.bestBaitsRu,
                    tackleAndRodsRu = fish.tackleSetupRu,
                    bestHoursRu = "Раннее утро и сумерки на ракушечниках и свалах глубин",
                    weatherTipRu = "Легкое волнение, нагонный ветер, стабильное давление",
                    activeMonthsRu = monthsActive,
                    tacticsRu = fish.tacticsAndTechniqueRu,
                    depthRu = fish.depthRu,
                    isDangerous = fish.isDangerous,
                    dangerWarningRu = fish.dangerWarningRu,
                    biteCalendar = fish.biteCalendar
                )
            )
        }

        // 3. Freshwater Fish (Реки и Озёра мира)
        FreshwaterFishDatabase.allFreshwaterFish.forEach { fish ->
            val monthsActive = when {
                fish.biteCalendar.count { it >= 2 } >= 10 -> "Круглый год (зима/весна/лето/осень)"
                fish.biteCalendar.take(3).all { it == 0 } -> "Весна, Лето и Осень (Апрель - Ноябрь)"
                else -> "Весна, Лето, Осень и Зимняя рыбалка"
            }

            list.add(
                UnifiedFishItem(
                    id = "freshwater_${fish.id}",
                    biome = FishBiome.FRESHWATER_RIVER_LAKE,
                    nameRu = fish.nameRu,
                    nameEn = fish.nameEn,
                    nameKa = fish.nameKa,
                    latinName = fish.latinName,
                    iconEmoji = fish.iconEmoji,
                    habitatRu = "${fish.primaryWaterType.titleRu}: ${fish.habitatAndSpotsRu}",
                    typicalSizeWeightRu = fish.typicalSizeWeightRu,
                    baitsAndLuresRu = fish.baitsAndLuresRu,
                    tackleAndRodsRu = fish.tackleAndRodsRu,
                    bestHoursRu = fish.bestHoursRu,
                    weatherTipRu = "Стабильное давление, пасмурно / тёплый мелкий дождь",
                    activeMonthsRu = monthsActive,
                    tacticsRu = fish.tacticsAndSecretsRu,
                    depthRu = "0.5 - 15 м",
                    isDangerous = fish.id == "piranha" || fish.id == "goliath_tigerfish",
                    dangerWarningRu = if (fish.id == "piranha" || fish.id == "goliath_tigerfish") "⚠️ Бритвенно острые зубы! Извлекать крючок только инструментом." else null,
                    biteCalendar = fish.biteCalendar
                )
            )
        }

        // 4. Pacific, Atlantic and Global Oceanic Fish
        OceanicFishDatabase.allOceanicFish.forEach { fish ->
            list.add(
                UnifiedFishItem(
                    id = "oceanic_${fish.id}",
                    biome = fish.oceanRegion,
                    nameRu = fish.nameRu,
                    nameEn = fish.nameEn,
                    nameKa = fish.nameKa,
                    latinName = fish.latinName,
                    iconEmoji = fish.iconEmoji,
                    habitatRu = "${fish.oceanRegion.titleRu}: ${fish.habitatRu}",
                    typicalSizeWeightRu = "до ${fish.maxLengthCm} см / ${fish.maxWeightKg} кг",
                    baitsAndLuresRu = fish.bestBaitsRu,
                    tackleAndRodsRu = fish.tackleSetupRu,
                    bestHoursRu = "Раннее утро на рассвете и закатные часы",
                    weatherTipRu = "Умеренная океаническая зыбь, граница течений",
                    activeMonthsRu = "Круглый год в активный сезон",
                    tacticsRu = fish.tacticsAndTechniqueRu,
                    depthRu = fish.depthRu,
                    isDangerous = fish.isDangerous,
                    dangerWarningRu = fish.dangerWarningRu,
                    biteCalendar = fish.biteCalendar
                )
            )
        }

        list
    }

    /**
     * Determines the appropriate waterbody biome according to coordinates or location search keywords
     */
    fun detectBiomeForLocation(latitude: Double, longitude: Double, locationName: String?): FishBiome {
        val nameLower = (locationName ?: "").lowercase()

        // 1. Keyword search matches
        if (nameLower.contains("черн") || nameLower.contains("black sea") ||
            nameLower.contains("батуми") || nameLower.contains("batumi") ||
            nameLower.contains("сочи") || nameLower.contains("sochi") ||
            nameLower.contains("анапа") || nameLower.contains("поти") ||
            nameLower.contains("poti") || nameLower.contains("ялта") ||
            nameLower.contains("трабзон") || nameLower.contains("крым") ||
            nameLower.contains("севастополь") || nameLower.contains("одесс") ||
            nameLower.contains("shavi") || nameLower.contains("кобулети") ||
            nameLower.contains("чалтырь") || nameLower.contains("новороссийск") ||
            nameLower.contains("геленджик")
        ) {
            return FishBiome.BLACK_SEA
        }

        if (nameLower.contains("каспий") || nameLower.contains("caspian") ||
            nameLower.contains("баку") || nameLower.contains("baku") ||
            nameLower.contains("актау") || nameLower.contains("aktau") ||
            nameLower.contains("астрахан") || nameLower.contains("махачкал") ||
            nameLower.contains("дербент") || nameLower.contains("туркменбаши") ||
            nameLower.contains("kaspiis") || nameLower.contains("атырау")
        ) {
            return FishBiome.CASPIAN_SEA
        }

        if (nameLower.contains("тих") || nameLower.contains("pacific") ||
            nameLower.contains("владивосток") || nameLower.contains("камчатк") ||
            nameLower.contains("сахалин") || nameLower.contains("токио") ||
            nameLower.contains("tokyo") || nameLower.contains("японск") ||
            nameLower.contains("охотск") || nameLower.contains("курил") ||
            nameLower.contains("гавай") || nameLower.contains("hawaii") ||
            nameLower.contains("калифорн") || nameLower.contains("сидней") ||
            nameLower.contains("коста-рика") || nameLower.contains("панама")
        ) {
            return FishBiome.PACIFIC_OCEAN
        }

        if (nameLower.contains("атлантик") || nameLower.contains("atlantic") ||
            nameLower.contains("майами") || nameLower.contains("miami") ||
            nameLower.contains("норвег") || nameLower.contains("баренцев") ||
            nameLower.contains("мурманск") || nameLower.contains("северн") ||
            nameLower.contains("north sea") || nameLower.contains("балтийск") ||
            nameLower.contains("baltic") || nameLower.contains("средиземн") ||
            nameLower.contains("mediterranean") || nameLower.contains("флорид") ||
            nameLower.contains("кариб")
        ) {
            return FishBiome.ATLANTIC_OCEAN
        }

        if (nameLower.contains("рек") || nameLower.contains("озер") ||
            nameLower.contains("озёр") || nameLower.contains("river") ||
            nameLower.contains("lake") || nameLower.contains("пруд") ||
            nameLower.contains("водохранилищ") || nameLower.contains("волга") ||
            nameLower.contains("риони") || nameLower.contains("rioni") ||
            nameLower.contains("дунай") || nameLower.contains("днепр") ||
            nameLower.contains("дон") || nameLower.contains("обь") ||
            nameLower.contains("енисей") || nameLower.contains("байкал") ||
            nameLower.contains("амазонк") || nameLower.contains("amazon") ||
            nameLower.contains("миссисипи") || nameLower.contains("нигер") ||
            nameLower.contains("нил") || nameLower.contains("конго")
        ) {
            return FishBiome.FRESHWATER_RIVER_LAKE
        }

        // 2. Coordinate boundary heuristics
        // Black Sea bounds (Lat 40.5 - 47.5, Lon 27.0 - 42.5)
        if (latitude in 40.0..47.5 && longitude in 27.0..42.5) {
            return FishBiome.BLACK_SEA
        }
        // Caspian Sea bounds (Lat 36.5 - 47.5, Lon 46.5 - 55.0)
        if (latitude in 36.5..47.5 && longitude in 46.5..55.0) {
            return FishBiome.CASPIAN_SEA
        }
        // Pacific Ocean coords
        if (longitude in 120.0..180.0 || longitude in -180.0..-100.0) {
            return FishBiome.PACIFIC_OCEAN
        }
        // Atlantic Ocean coords
        if (longitude in -85.0..-10.0 || (longitude in -10.0..30.0 && latitude > 55.0)) {
            return FishBiome.ATLANTIC_OCEAN
        }

        // Default to Freshwater Rivers & Lakes for continental inland locations
        return FishBiome.FRESHWATER_RIVER_LAKE
    }
}
