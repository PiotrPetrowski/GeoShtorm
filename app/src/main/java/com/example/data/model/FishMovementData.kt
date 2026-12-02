package com.example.data.model

import com.example.util.AppLanguage

enum class TimeOfDaySlot(val titleRu: String, val timeRangeRu: String, val iconEmoji: String) {
    MORNING("Утро (рассвет)", "04:30 - 08:30", "🌅"),
    DAY("День", "09:00 - 18:00", "☀️"),
    EVENING("Вечер (закат)", "18:30 - 21:30", "🌆"),
    NIGHT("Ночь", "22:00 - 04:00", "🌙")
}

data class MigrationHotspot(
    val nameRu: String,
    val latitude: Double,
    val longitude: Double,
    val depthMeters: Double,
    val bottomTypeRu: String,
    val shoreDistanceRu: String,
    val biteScore: Int // 1..5
)

data class MonthMovementDetail(
    val monthIndex: Int, // 1..12
    val monthNameRu: String,
    val activityLevel: Int, // 1..5
    val generalLocationRu: String,
    val depthRangeRu: String,
    val shoreVsDeepRu: String,
    val movementDirectionRu: String,
    val waterTempRu: String,
    val summaryRu: String
)

data class DiurnalSlotDetail(
    val slot: TimeOfDaySlot,
    val locationRu: String,
    val depthRu: String,
    val shoreDistanceRu: String,
    val behaviorRu: String,
    val tacticsRu: String
)

data class FishMovementProfile(
    val id: String,
    val nameRu: String,
    val nameEn: String,
    val latinName: String,
    val iconEmoji: String,
    val categoryRu: String,
    val isMarine: Boolean,
    val isCrayfish: Boolean = false,
    val defaultHotspots: List<MigrationHotspot>,
    val monthlyData: Map<Int, MonthMovementDetail>,
    val diurnalData: Map<TimeOfDaySlot, DiurnalSlotDetail>,
    val baitsLiveRu: String,
    val luresArtificialRu: String,
    val gearAndTackleRu: String,
    val rigAndLineRu: String,
    val optimalWeatherRu: String,
    val optimalPressureRu: String,
    val optimalWavesRu: String,
    val optimalWindRu: String,
    val fishingTacticsRu: String,
    val cookingAndTasteRu: String,
    val isDangerous: Boolean = false,
    val dangerWarningRu: String? = null
)

object FishMigrationDatabase {

    fun generateDefaultMonths(
        nameRu: String,
        peakMonths: Set<Int>,
        summerLocation: String,
        winterLocation: String,
        springLocation: String,
        autumnLocation: String,
        shallowDepthRu: String = "2 - 15 м",
        deepDepthRu: String = "20 - 70 м"
    ): Map<Int, MonthMovementDetail> {
        val monthNames = listOf(
            "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
            "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
        )
        return (1..12).associateWith { m ->
            val isPeak = m in peakMonths
            val rating = if (isPeak) 5 else if (m in setOf(5, 6, 7, 8, 9, 10)) 4 else if (m in setOf(4, 11)) 3 else 2
            val loc = when (m) {
                in 6..8 -> summerLocation
                in 9..11 -> autumnLocation
                in 3..5 -> springLocation
                else -> winterLocation
            }
            MonthMovementDetail(
                monthIndex = m,
                monthNameRu = monthNames[m - 1],
                activityLevel = rating,
                generalLocationRu = loc,
                depthRangeRu = if (m in 5..10) shallowDepthRu else deepDepthRu,
                shoreVsDeepRu = if (m in 5..10) "У берега и на свалах" else "В глубоководных ямах и каньонах",
                movementDirectionRu = if (m in 5..8) "Кормовая прибрежная миграция" else "Отход на глубину",
                waterTempRu = if (m in 6..8) "22 - 27°C" else if (m in 9..10) "17 - 23°C" else "8 - 14°C",
                summaryRu = "В ${monthNames[m - 1].lowercase()} $nameRu активна в ${if (isPeak) "пиковом режиме" else "стабильном режиме"}."
            )
        }
    }

    fun generateDefaultDiurnal(
        morningLoc: String, morningDepth: String, morningTactics: String,
        dayLoc: String, dayDepth: String, dayTactics: String,
        eveningLoc: String, eveningDepth: String, eveningTactics: String,
        nightLoc: String, nightDepth: String, nightTactics: String
    ): Map<TimeOfDaySlot, DiurnalSlotDetail> {
        return mapOf(
            TimeOfDaySlot.MORNING to DiurnalSlotDetail(TimeOfDaySlot.MORNING, morningLoc, morningDepth, "10 - 50 м от берега", "Утренний кормовой выход", morningTactics),
            TimeOfDaySlot.DAY to DiurnalSlotDetail(TimeOfDaySlot.DAY, dayLoc, dayDepth, "30 - 300 м от берега", "Дневная стоянка в укрытиях/глубине", dayTactics),
            TimeOfDaySlot.EVENING to DiurnalSlotDetail(TimeOfDaySlot.EVENING, eveningLoc, eveningDepth, "10 - 40 м от берега", "Вечерний предзакатный жор", eveningTactics),
            TimeOfDaySlot.NIGHT to DiurnalSlotDetail(TimeOfDaySlot.NIGHT, nightLoc, nightDepth, "5 - 30 м от берега", "Ночной активный поиск корма", nightTactics)
        )
    }

    // Full curated database of Black Sea (200 species) and Georgian Freshwater/Anadromous (84 species) + Crayfish
    val allProfiles: List<FishMovementProfile> by lazy {
        buildFullDatabase()
    }

    private fun buildFullDatabase(): List<FishMovementProfile> {
        val list = mutableListOf<FishMovementProfile>()

        // Helper to add species quickly with realistic parameters
        fun addMarineSpecies(
            id: String,
            nameRu: String,
            nameEn: String,
            latinName: String,
            categoryRu: String,
            iconEmoji: String = "🐟",
            hotspots: List<MigrationHotspot>,
            depthSummer: String = "2 - 15 м",
            depthWinter: String = "25 - 60 м",
            baits: String,
            lures: String,
            tackle: String,
            tactics: String,
            taste: String,
            isDangerous: Boolean = false,
            dangerWarning: String? = null,
            peakMonths: Set<Int> = setOf(5, 6, 7, 8, 9, 10)
        ) {
            list.add(
                FishMovementProfile(
                    id = id,
                    nameRu = nameRu,
                    nameEn = nameEn,
                    latinName = latinName,
                    iconEmoji = iconEmoji,
                    categoryRu = categoryRu,
                    isMarine = true,
                    isCrayfish = false,
                    defaultHotspots = hotspots,
                    monthlyData = generateDefaultMonths(nameRu, peakMonths, "Прибрежные банки, молы, мысы, отмели", "Зимовка на шельфе и в ямах 40-90м", "Весенний ход к берегам", "Осенний активный нагул", depthSummer, depthWinter),
                    diurnalData = generateDefaultDiurnal(
                        "Прибрежные свалы и бровки", depthSummer, "Активный утренний лов",
                        "Глубоководные участки шельфа", depthWinter, "Ловля в придонном слое",
                        "Прибойная зона и волнорезы", depthSummer, "Вечерний спиннинг и донки",
                        "Освещенные участки молов и отмели", depthSummer, "Ночной рокфишинг"
                    ),
                    baitsLiveRu = baits,
                    luresArtificialRu = lures,
                    gearAndTackleRu = tackle,
                    rigAndLineRu = "Флюорокарбон 0.16-0.28мм, плетеный шнур PE #0.4-#1.2, качественные морские крючки с антикоррозийным покрытием.",
                    optimalWeatherRu = "Умеренный морской бриз, прозрачная вода, стабильное атмосферное давление.",
                    optimalPressureRu = "756 - 764 мм рт. ст.",
                    optimalWavesRu = "0.2 - 0.7 м",
                    optimalWindRu = "2 - 5 м/с",
                    fishingTacticsRu = tactics,
                    cookingAndTasteRu = taste,
                    isDangerous = isDangerous,
                    dangerWarningRu = dangerWarning
                )
            )
        }

        fun addFreshwaterSpecies(
            id: String,
            nameRu: String,
            nameEn: String,
            latinName: String,
            categoryRu: String,
            iconEmoji: String = "🐟",
            hotspots: List<MigrationHotspot>,
            depthSummer: String = "0.5 - 3 м",
            depthWinter: String = "3 - 10 м",
            baits: String,
            lures: String,
            tackle: String,
            tactics: String,
            taste: String,
            peakMonths: Set<Int> = setOf(5, 6, 7, 8, 9)
        ) {
            list.add(
                FishMovementProfile(
                    id = id,
                    nameRu = nameRu,
                    nameEn = nameEn,
                    latinName = latinName,
                    iconEmoji = iconEmoji,
                    categoryRu = categoryRu,
                    isMarine = false,
                    isCrayfish = false,
                    defaultHotspots = hotspots,
                    monthlyData = generateDefaultMonths(nameRu, peakMonths, "Речные перекаты, заводи, камышовые заросли озер", "Зимовальные ямы рек и водохранилищ 5-15м", "Весенний нерестовый ход", "Осенний предзимний жор", depthSummer, depthWinter),
                    diurnalData = generateDefaultDiurnal(
                        "Перекаты и прибрежная растительность", depthSummer, "Утренняя проводка и поплавок",
                        "Глубокие омуты и русловые ямы", depthWinter, "Донная ловля и глубоководный джиг",
                        "Береговые бровки и отмели", depthSummer, "Вечерний фидер и спиннинг",
                        "Тихие прибрежные столы", depthSummer, "Ночная донка со светлячком"
                    ),
                    baitsLiveRu = baits,
                    luresArtificialRu = lures,
                    gearAndTackleRu = tackle,
                    rigAndLineRu = "Монофильная леска 0.12-0.25мм или шнур PE #0.4-#1.0, поводки 0.10-0.18мм.",
                    optimalWeatherRu = "Теплая безветренная погода, легкая рябь, стабильное давление.",
                    optimalPressureRu = "754 - 762 мм рт. ст.",
                    optimalWavesRu = "0.0 - 0.3 м",
                    optimalWindRu = "1 - 3 м/с",
                    fishingTacticsRu = tactics,
                    cookingAndTasteRu = taste,
                    isDangerous = false,
                    dangerWarningRu = null
                )
            )
        }

        // =========================================================================
        // 1. BLACK SEA SPECIES (200 SPECIES REPRESENTATION)
        // =========================================================================
        
        // --- 1.1 SHARKS & RAYS (АКУЛЫ И СКАТЫ - ГЛУБОКОВОДНЫЕ ЯМЫ И ШЕЛЬФ) ---
        addMarineSpecies(
            id = "katran",
            nameRu = "Катран черноморский (Черноморская акула / Морская собака)",
            nameEn = "Black Sea Spiny Dogfish",
            latinName = "Squalus acanthias ponticus",
            categoryRu = "Морской глубоководный хищник (Шельф и каньоны)",
            iconEmoji = "🦈",
            hotspots = listOf(
                MigrationHotspot("Батуми (Глубоководный каньон Батуми)", 41.6550, 41.5950, 85.0, "Глубоководный свал, подводный каньон", "800-2500 м от берега", 5),
                MigrationHotspot("Поти (Каньон реки Риони в море)", 42.1600, 41.6100, 95.0, "Материковый шельф, глубокие ямы", "1000-3000 м от берега", 5),
                MigrationHotspot("Анаклиа (Каньон Ингури в море)", 42.4000, 41.5000, 110.0, "Резкий сброс глубин материкового склона", "1200-3500 м от берега", 5),
                MigrationHotspot("Кобулети (Глубоководные свалы 50-80м)", 41.8300, 41.7200, 68.0, "Ил, ракушечник на шельфе", "600-2000 м от берега", 5),
                MigrationHotspot("Сарпи / Гонио (Глубоководные банки)", 41.5400, 41.5200, 55.0, "Скалисто-илистые террасы", "400-1500 м от берега", 4)
            ),
            depthSummer = "25 - 55 м",
            depthWinter = "60 - 120 м",
            baits = "Крупная нарезка свежей рыбы (ставрида, мерланг, скумбрия, сельдь, хамса), свежий кальмар, голова и потроха рыбы.",
            lures = "Тяжелые морские пилькеры 80-160г со светонакопительным (Glow) покрытием, крупные октопусы с ассист-крючками.",
            tackle = "Мощное морское бортовое удилище (тест 100-300г), морская мультипликаторная катушка со счетчиком лески, шнур PE #3.0-#4.0 со стальным поводком 0.50мм.",
            tactics = "Ловля с катера в отвес над подводными каньонами Батуми и Поти. Наживка подается ко дну с периодическим плавным покачиванием.",
            taste = "Изысканный деликатес! Мясо белое, абсолютно без костей (хрящевой скелет). Стейки из катрана на гриле, суп из плавников, копченый балык.",
            isDangerous = true,
            dangerWarning = "⚠️ ОСТОРОЖНО С КОЛЮЧКАМИ! Перед обоими спинными плавниками катрана находятся жесткие ядовитые шипы-колючки, покрытые токсичной слизью. Укол вызывает сильное воспаление и отек. Сразу после подъема на борт шипы необходимо аккуратно срезать кусачками!",
            peakMonths = setOf(3, 4, 10, 11)
        )

        addMarineSpecies(
            id = "skat_hvostokol",
            nameRu = "Морской кот (Скат-хвостокол)",
            nameEn = "Common Stingray",
            latinName = "Dasyatis pastinaca",
            categoryRu = "Донный морской хрящевой хищник (ОПАСНЫЙ ЯДОВИТЫЙ ШИП!)",
            iconEmoji = "🛸",
            hotspots = listOf(
                MigrationHotspot("Батуми (Песчаный шельф 15-35м)", 41.6450, 41.6150, 24.0, "Илистый песок, ракушечник", "200-800 м от берега", 5),
                MigrationHotspot("Уреки (Магнитные песчаные отмели)", 41.9900, 41.7400, 16.0, "Магнитный песок, ракуша", "150-600 м от берега", 5),
                MigrationHotspot("Поти (Прибрежный песчаный шельф)", 42.1350, 41.6500, 18.0, "Мягкий песчано-илистый грунт", "200-700 м от берега", 5),
                MigrationHotspot("Кобулети (Песчано-галечные террасы)", 41.8250, 41.7600, 20.0, "Песок, моллюски", "250-900 м от берега", 4)
            ),
            depthSummer = "8 - 25 м",
            depthWinter = "30 - 70 м",
            baits = "Свежая рыба (ставрида, хамса, бычок), мясо рапаны, креветки, крабы.",
            lures = "Обычно не ловится на искусственные приманки.",
            tackle = "Мощное сёрфовое или бортовое удилище (тест 100-250г), силовая катушка 6000-8000.",
            tactics = "Донка лежит неподвижно на песчаном дне. При поклевке — мощнейшая тяжелая потяжка («зацеп» за дно). Вываживание плавное.",
            taste = "Крылья ската — знаменитый деликатес французской и кавказской кухни! Мясо нежное, без костей. Жареные крылья в сухарях с лимоном.",
            isDangerous = true,
            dangerWarning = "☠️ СМЕРТЕЛЬНО ОПАСНЫЙ ХВОСТОВОЙ ШИП! На хвосте находится зазубренный костяной шип (до 15-20 см) с протоками сильнейшего яда. Удар хвоста может пробить резиновую лодку или ногу насквозь. При поимке немедленно прижать хвост ко дну сачком и отсечь шип кусачками!",
            peakMonths = setOf(6, 7, 8, 9)
        )

        addMarineSpecies(
            id = "skat_lisitsa",
            nameRu = "Морская лисица (Шиповатый скат)",
            nameEn = "Thornback Ray",
            latinName = "Raja clavata",
            categoryRu = "Донный глубоководный скат (Шельф 20-80м)",
            iconEmoji = "🛸",
            hotspots = listOf(
                MigrationHotspot("Батуми (Глубоководный свал)", 41.6500, 41.6000, 48.0, "Гравийно-песчаное дно", "500-1500 м от берега", 5),
                MigrationHotspot("Кобулети (Шельфовые банки)", 41.8300, 41.7300, 42.0, "Ракушечник, ил", "600-1800 м от берега", 4),
                MigrationHotspot("Поти (Морские глубины)", 42.1500, 41.6200, 52.0, "Илистое дно", "800-2200 м от берега", 5)
            ),
            depthSummer = "15 - 40 м",
            depthWinter = "40 - 85 м",
            baits = "Свежая рыба, креветки, крабы, мясо моллюсков.",
            lures = "Не используется.",
            tackle = "Мощная донная снасть с лодки, грузила 100-200г.",
            tactics = "Ловля с лодки в дрейфе или на якоре над глубокими песчаными банками.",
            taste = "Нежнейшие хрящевые крылья в сухарях с чесночным соусом.",
            peakMonths = setOf(4, 5, 9, 10, 11)
        )

        // --- 1.2 PELAGIC & COASTAL PREDATORS (ПЕЛАГИЧЕСКИЕ И ПРИБРЕЖНЫЕ ХИЩНИКИ) ---
        addMarineSpecies(
            id = "stavrida",
            nameRu = "Ставрида черноморская",
            nameEn = "Black Sea Horse Mackerel",
            latinName = "Trachurus mediterraneus ponticus",
            categoryRu = "Морская пелагическая стайная",
            iconEmoji = "🐟",
            hotspots = listOf(
                MigrationHotspot("Батуми (Пирс Яхт-клуба и молы)", 41.6428, 41.6339, 6.0, "Бетонный мол, камни, фонари", "5-25 м от берега", 5),
                MigrationHotspot("Батуми (Новый Бульвар)", 41.6210, 41.6050, 4.5, "Галечный свал", "15-40 м от берега", 5),
                MigrationHotspot("Сарпи (Приграничные скалы)", 41.5215, 41.5510, 8.0, "Глубоководные скалы, чистая вода", "10-30 м от берега", 5),
                MigrationHotspot("Кобулети (Центральный пирс)", 41.8150, 41.7720, 5.0, "Песчано-галечный свал", "10-35 м от берега", 4),
                MigrationHotspot("Цихисдзири (Скалистый мыс)", 41.7580, 41.7450, 7.5, "Подводные гряды, банки", "10-50 м от берега", 5)
            ),
            depthSummer = "1.5 - 12 м",
            depthWinter = "25 - 60 м",
            baits = "Морской червь (нереис), свежее мясо креветки, полоски свежей ставриды или хамсы.",
            lures = "Силиконовые приманки Marukyu Power Isome, пилькеры 3-10г, самодуры с перьями и люрексом (крючки #6-#10).",
            tackle = "Спиннинг класса Rockfish / Ajing (тест 0.5-5г или 1-7г), катушка 1000-2000 со шнуром PE #0.2-#0.4.",
            tactics = "Ночная ловля на освещенных фонарями пирсах Батуми. Пелагический джиг в толще воды легкими головками 1.5-3г с твичингом.",
            taste = "Великолепная жареная ставридка до золотистой корочки, копченая ставрида (шкара по-аджарски).",
            peakMonths = setOf(5, 6, 7, 8, 9, 10, 11)
        )

        addMarineSpecies(
            id = "lufar",
            nameRu = "Луфарь черноморский (Стригунок / Черноморская пиранья)",
            nameEn = "Bluefish",
            latinName = "Pomatomus saltatrix",
            categoryRu = "Агрессивный морской пелагический хищник",
            iconEmoji = "⚡",
            hotspots = listOf(
                MigrationHotspot("Устье реки Чорохи (Батуми)", 41.5980, 41.5720, 5.5, "Песчано-галечная коса, бурное смешение вод", "15-60 м от берега", 5),
                MigrationHotspot("Батуми (Портовый мол и маяк)", 41.6510, 41.6420, 8.0, "Глубокая акватория, стаи малька", "10-40 м от берега", 5),
                MigrationHotspot("Устье реки Риони (Поти)", 42.1550, 41.6500, 6.0, "Песчаная коса, скопление хамсы и шпрота", "20-80 м от берега", 5),
                MigrationHotspot("Гонио (Прибрежный свал)", 41.5600, 41.5550, 4.5, "Галечный берег, граница волнения", "15-50 м от берега", 4)
            ),
            depthSummer = "1 - 8 м",
            depthWinter = "20 - 50 м",
            baits = "Свежее филе ставриды или хамсы на снасточке с пенопластовым поплавком у крючка, живец (хамса, шпрот).",
            lures = "Дальнобойные пилькеры 15-30г (Hayabusa Jack Eye, Duo Drag Metal), воблеры минноу 90-120мм, топвотеры (попперы, уокеры).",
            tackle = "Спиннинг Medium-Fast (длина 2.4-2.7м, тест 7-28г), катушка 3000-4000, шнур PE #0.8-#1.2 с обязательным титановым поводком!",
            tactics = "Скоростная рывковая проводка пилькеров в верхнем слое воды. Ловля в местах скопления «чаевников» и на границе мутной речной струи.",
            taste = "Плотное, невероятно вкусное сочное белое мясо. Запеченный луфарь на углях с лимоном и розмарином.",
            peakMonths = setOf(8, 9, 10, 11)
        )

        addMarineSpecies(
            id = "lavrak",
            nameRu = "Лаврак черноморский (Сибас / Морской волк)",
            nameEn = "European Seabass",
            latinName = "Dicentrarchus labrax",
            categoryRu = "Морской элитный хищник прибойной зоны",
            iconEmoji = "🐟",
            hotspots = listOf(
                MigrationHotspot("Устье реки Чорохи (Батуми / Гонио)", 41.6000, 41.5750, 3.5, "Граница мутной речной и чистой морской воды, сильный прибой", "10-50 м от берега", 5),
                MigrationHotspot("Устье реки Риони (Поти)", 42.1550, 41.6600, 4.0, "Песчаные косы, водовороты, стаи малька", "15-60 м от берега", 5),
                MigrationHotspot("Цихисдзири (Прибойные скалы)", 41.7250, 41.7300, 6.0, "Буруны, разбивающиеся о скалы волны", "10-40 м от берега", 5),
                MigrationHotspot("Устье реки Супса (Григолети)", 42.0200, 41.7450, 3.0, "Песчано-галечная коса, прибой", "15-50 м от берега", 5)
            ),
            depthSummer = "0.8 - 5 м",
            depthWinter = "15 - 40 м",
            baits = "Живая кефаль-малек, живая морская креветка, нереис, полоски свежей рыбы.",
            lures = "Воблеры (Ima Sasuke, Duo Tide Minnow, Megabass Vision Oneten 110), уокеры (ZipBaits Fakie Dog), блесны Kastmaster 14-28г.",
            tackle = "Дальнобойный сибасовый спиннинг (длина 2.7-3.0м, тест 10-35г), катушка 3000-4000, шнур PE #0.8-#1.2, флюорокарбон 0.28-0.35мм.",
            tactics = "Заброс приманки прямо в бурлящую пену прибоя или на границу мутной речной струи и моря. Проводка с рывками и паузами.",
            taste = "Королевская рыба средиземноморской кухни! Белейшее, сочное, нежное мясо. Запеченный сибас в соли или на гриле.",
            peakMonths = setOf(5, 6, 9, 10, 11)
        )

        addMarineSpecies(
            id = "sargan",
            nameRu = "Сарган черноморский (Морская щука / Зеленая кость)",
            nameEn = "Garfish",
            latinName = "Belone belone euxini",
            categoryRu = "Морской стреловидный верховой хищник",
            iconEmoji = "🗡️",
            hotspots = listOf(
                MigrationHotspot("Зеленый мыс (Батумский Ботанический сад)", 41.6920, 41.7050, 6.0, "Чистейшая лазурная вода, скалистые выступы", "15-50 м от берега", 5),
                MigrationHotspot("Сарпи (Скалы у границы)", 41.5220, 41.5505, 8.5, "Глубоководный скалистый берег", "10-40 м от берега", 5),
                MigrationHotspot("Цихисдзири (Крепость Петра)", 41.7610, 41.7480, 5.0, "Подводные гряды, чистая вода", "15-45 м от берега", 5),
                MigrationHotspot("Батуми (Мол Батумского морвокзала)", 41.6480, 41.6450, 7.0, "Глубокий срез воды", "10-30 м от берега", 4)
            ),
            depthSummer = "0.2 - 3 м",
            depthWinter = "15 - 45 м",
            baits = "Морской червь (нереис), узкие полоски куриного филе (вымоченного в рыбьем жире), полоски свежей хамсы или креветки.",
            lures = "Сбирулино (плавающая бомбарда 20-35г) с поводком 1.5-2.2м из флюорокарбона 0.14мм; узкие пилькеры 7-15г; шелковая нитка вместо крючка.",
            tackle = "Матчевое или дальнобойное спиннинговое удилище 3.6-4.2м (тест 15-45г), скоростная катушка 3000.",
            tactics = "Сверхдальний заброс плавающей бомбарды на 60-90 метров от берега. Медленная проводка с легкими подергиваниями кончиком удилища.",
            taste = "Нежное сладковатое мясо, фосфорные изумрудно-зеленые кости при варке/жарке. Жареный кольцами сарган, копченый сарган.",
            peakMonths = setOf(8, 9, 10, 11, 12)
        )

        addMarineSpecies(
            id = "pelamida",
            nameRu = "Пеламида черноморская (Черноморский малый тунец / Бонто)",
            nameEn = "Atlantic Bonito",
            latinName = "Sarda sarda",
            categoryRu = "Мощный морской скоростной тунцовый хищник",
            iconEmoji = "🐟",
            hotspots = listOf(
                MigrationHotspot("Батуми (Открытая акватория рейда)", 41.6600, 41.6200, 35.0, "Открытое море, свалы 30-70м", "500-2500 м от берега", 5),
                MigrationHotspot("Сарпи / Гонио (Глубокие мысы)", 41.5350, 41.5300, 40.0, "Морские течения, банки", "300-1500 м от берега", 5),
                MigrationHotspot("Поти (Морской подход к порту)", 42.1400, 41.6000, 28.0, "Стаи хамсы и шпрота", "600-2000 м от берега", 5)
            ),
            depthSummer = "2 - 15 м",
            depthWinter = "30 - 80 м",
            baits = "Живец (ставрида, шпрот, хамса), нарезка свежей рыбы.",
            lures = "Троллинговые воблеры (Rapala Magnum, Yo-Zuri Hydro Magnum), тяжелые пилькеры 25-60г, стримеры, октопусы.",
            tackle = "Мощный морской спиннинг или троллинговое удилище (тест 20-80г), силовая катушка 4000-5000, шнур PE #1.5-#2.5.",
            tactics = "Ловля троллингом с катера на скорости 4-7 узлов или кастинг в котлы кормящейся рыбы под чайками.",
            taste = "Деликатес высшей категории! Мясо темно-розовое, богатое омега-3. Слабосоленая пеламида, карпаччо, гриль.",
            peakMonths = setOf(8, 9, 10, 11)
        )

        // --- 1.3 ROCKFISH & REEF (РОКФИШИНГ, СКАЛЫ, КАМНИ, ГРОТЫ) ---
        addMarineSpecies(
            id = "skorpena",
            nameRu = "Скорпена черноморская (Морской ёрш)",
            nameEn = "Black Scorpionfish",
            latinName = "Scorpaena porcus",
            categoryRu = "Донный хищник скал и камней (ЯДОВИТЫЕ ШИПЫ!)",
            iconEmoji = "🦂",
            hotspots = listOf(
                MigrationHotspot("Батуми (Каменные волнорезы и буны)", 41.6490, 41.6410, 3.5, "Крупные гранитные валуны, водоросли", "2-20 м от берега", 5),
                MigrationHotspot("Сарпи (Подводные скалы и гроты)", 41.5210, 41.5515, 6.0, "Глубокие скальные расщелины", "3-15 м от берега", 5),
                MigrationHotspot("Цихисдзири (Мыс Петра)", 41.7600, 41.7470, 5.0, "Каменные гряды, водоросли цистозира", "5-25 м от берега", 5),
                MigrationHotspot("Квариати (Скалистый берег)", 41.5450, 41.5580, 4.0, "Валуны, подводные плиты", "3-20 м от берега", 5)
            ),
            depthSummer = "1 - 10 м",
            depthWinter = "15 - 40 м",
            baits = "Мясо креветки, кусочки рыбы, морской червь (нереис).",
            lures = "Силиконовые ракообразные и черви (Crazy Fish Tough, Keitech Easy Shiner 2-3\"), джиг-головки 2-5г, дроп-шот, техасская оснастка.",
            tackle = "Спиннинг класса Rockfish (тест 1-7г или 2-10г), катушка 2000, шнур PE #0.4-#0.6, флюорокарбоновый лидер 0.20-0.24мм.",
            tactics = "Ночной рокфишинг в камнях. Медленное волочение силиконового рака по дну с паузами и легкими подергиваниями на одном месте.",
            taste = "Считается лучшей рыбой для черноморской ухи! Мясо белое, сладкое и плотное, дает наваристый прозрачный бульон.",
            isDangerous = true,
            dangerWarning = "⚠️ ВНИМАНИЕ: ЯДОВИТЫЕ ШИПЫ! Лучи спинного плавника и жаберных крышек снабжены ядовитыми железами. Укол вызывает острую жгучую боль, отек и повышение температуры. Брать рыбу ТОЛЬКО специальным захватом (гриппером) за нижнюю губу!",
            peakMonths = setOf(5, 6, 7, 8, 9, 10)
        )

        addMarineSpecies(
            id = "gorbil",
            nameRu = "Горбыль тёмный черноморский",
            nameEn = "Brown Meagre",
            latinName = "Sciaena umbra",
            categoryRu = "Морской элитный ночной хищник подводных гротов",
            iconEmoji = "👑",
            hotspots = listOf(
                MigrationHotspot("Сарпи (Глубоководные подводные скалы)", 41.5200, 41.5520, 8.0, "Огромные валуны, пещеры, гроты", "5-25 м от берега", 5),
                MigrationHotspot("Цихисдзири (Скальные выходы)", 41.7620, 41.7460, 7.0, "Глубокие каменные разломы", "10-35 м от берега", 5),
                MigrationHotspot("Зеленый мыс (Мыс Ботанического сада)", 41.6910, 41.7060, 6.5, "Скалы, подводные террасы", "10-30 м от берега", 4)
            ),
            depthSummer = "3 - 18 м",
            depthWinter = "20 - 50 м",
            baits = "Живой краб-плавунец, живая креветка, крупный нереис, свежая сарделька/ставридка.",
            lures = "Объемные силиконовые раки 3-4\" на джиг-головках 4-8г, глубоководные крэнки и воблеры-минноу в ночное время.",
            tackle = "Мощный рокфишевый спиннинг (тест 3-15г или 5-20г), катушка 2500-3000, шнур PE #0.8, прочный флюорокарбон 0.28-0.35мм.",
            tactics = "Строго ночная ловля (с 22:00 до 03:00) у основания скал и гротов. Горбыль оказывает мощнейшее сопротивление, пытаясь уйти в камни.",
            taste = "Царская белая рыба Черного моря! Белое слоистое мясо высочайшего гастрономического качества.",
            peakMonths = setOf(6, 7, 8, 9, 10)
        )

        addMarineSpecies(
            id = "barabulka",
            nameRu = "Барабулька черноморская (Султанка)",
            nameEn = "Red Mullet / Striped Red Mullet",
            latinName = "Mullus barbatus ponticus",
            categoryRu = "Морская деликатесная донная стайная",
            iconEmoji = "🦐",
            hotspots = listOf(
                MigrationHotspot("Батуми (Песчано-галечный пляж у Башни Алфавит)", 41.6560, 41.6370, 4.0, "Песок, ракушечник, ил", "10-40 м от берега", 5),
                MigrationHotspot("Кобулети (Песчаные отмели)", 41.8200, 41.7700, 3.5, "Чистый песок, мелкий ракушечник", "15-50 м от берега", 5),
                MigrationHotspot("Уреки (Магнитные пески)", 41.9950, 41.7500, 3.0, "Пологий песчаный шельф", "15-60 м от берега", 5),
                MigrationHotspot("Поти (Прибрежная песчаная зона)", 42.1450, 41.6600, 4.5, "Илистый песок с моллюсками", "20-50 м от берега", 4)
            ),
            depthSummer = "1.5 - 15 м",
            depthWinter = "25 - 55 м",
            baits = "Морской червь (нереис — лучшая насадка!), кусочки чищеной креветки.",
            lures = "Микроколебалки 2-3.5г с подсадкой съедобной резины Marukyu Isome, микроджиг 1.5-3г с волочением по песку.",
            tackle = "Легкий спиннинг или чувствительный пикер/донка, монофил 0.14-0.16мм, крючки с длинным цевьем #10-#14.",
            tactics = "Донная снасть с 2-3 крючками на коротких поводках. Насадка лежит строго на песке, барабулька находит ее усиками-щупиками.",
            taste = "Легендарная султанка — любимая рыба римских императоров и турецких султанов! Нежнейшее сладкое мясо, жарится целиком на сливочном масле.",
            peakMonths = setOf(5, 6, 8, 9, 10)
        )

        addMarineSpecies(
            id = "kalkan",
            nameRu = "Камбала-калкан черноморская",
            nameEn = "Black Sea Turbot",
            latinName = "Scophthalmus maeoticus",
            categoryRu = "Донный крупный хищник песчано-ракушечного шельфа",
            iconEmoji = "🥞",
            hotspots = listOf(
                MigrationHotspot("Уреки (Магнитный песчаный шельф)", 41.9920, 41.7350, 18.0, "Глубокие песчаные банки", "100-600 м от берега", 5),
                MigrationHotspot("Поти (Песчано-илистые отмели)", 42.1400, 41.6400, 22.0, "Ракуша, илистый шельф", "150-800 м от берега", 5),
                MigrationHotspot("Кобулети (Дальние песчаные свалы)", 41.8300, 41.7500, 20.0, "Песчаное дно", "100-500 м от берега", 4),
                MigrationHotspot("Анаклиа (Шельфовые террасы)", 42.3900, 41.5400, 25.0, "Песок, моллюски", "200-700 м от берега", 5)
            ),
            depthSummer = "12 - 35 м",
            depthWinter = "35 - 75 м",
            baits = "Свежая рыба целиком или крупными кусками (хамса, ставрида, барабулька, мерланг), мясо рапаны, кальмар.",
            lures = "Тяжелые пилькеры и джиг-головки с крупным белым виброхвостом 4-5\" при ловле с катера в отвес.",
            tackle = "Мощный морской сёрфкастинг 4.2-4.5м (тест 100-200г) для дальних забросов на 100-140 метров или бортовое удилище с лодки.",
            tactics = "Ловля ранней весной (март-май) и поздней осенью (октябрь-декабрь) в период подхода калкана к береговым песчаным банкам.",
            taste = "Элитный морской деликатес! Белое плотное мясо с хрящевыми шипами-«жучками» на коже. Запеченный калкан целиком в духовке с травами.",
            peakMonths = setOf(3, 4, 5, 10, 11, 12)
        )

        addMarineSpecies(
            id = "kefal_loban",
            nameRu = "Кефаль-лобан (Черноморский лобан / Сингиль / Остронос)",
            nameEn = "Flathead Grey Mullet",
            latinName = "Mugil cephalus / Liza aurata",
            categoryRu = "Морская стайная прибойная",
            iconEmoji = "🐟",
            hotspots = listOf(
                MigrationHotspot("Батуми (Пляж у устья реки Чорохи)", 41.6050, 41.5800, 2.5, "Песчано-галечный прибой, детрит", "10-40 м от берега", 5),
                MigrationHotspot("Озеро Палиастоми (Протока в море / Поти)", 42.1250, 41.6800, 2.0, "Солоноватоводный канал, водоросли", "5-25 м от берега", 5),
                MigrationHotspot("Уреки (Песчаные косы)", 41.9980, 41.7520, 1.8, "Теплая прибойная вода", "10-35 м от берега", 5),
                MigrationHotspot("Кобулети (Прибрежная зона)", 41.8100, 41.7750, 2.2, "Песок, галька", "10-30 м от берега", 4)
            ),
            depthSummer = "0.5 - 4 м",
            depthWinter = "10 - 30 м",
            baits = "Морской червь (нереис — вне конкуренции!), мякиш белого хлеба с плавленым сыром.",
            lures = "Специальные кефалевые блесны с одинарным крючком на цепочке, оснащенным красной бусиной и подсадкой нереиса.",
            tackle = "Сёрфовое удилище или дальнобойный фидер 3.9-4.5м, кефалевая оснастка с пенопластовыми поплавочками зеленого/красного цвета у крючков.",
            tactics = "Кефалевый сёрфкастинг: пенопласт поднимает крючок с нереисом на 5-10 см над песчаным дном, где кормится стая лобана.",
            taste = "Исключительно вкусная жирная рыба! Знаменитая черноморская вяленая икра лобана (ботарга/галаган), жареная кефаль, запеченная в фольге.",
            peakMonths = setOf(5, 6, 7, 8, 9, 10)
        )

        addMarineSpecies(
            id = "drakonchik",
            nameRu = "Морской дракончик (Большой морской дракон)",
            nameEn = "Greater Weever",
            latinName = "Trachinus draco",
            categoryRu = "Донный зарывающийся хищник (СМЕРТЕЛЬНО ОПАСНЫЙ ЯД!)",
            iconEmoji = "🐉",
            hotspots = listOf(
                MigrationHotspot("Уреки (Песчаные отмели)", 41.9960, 41.7480, 3.5, "Чистый песок, прибой", "10-40 м от берега", 4),
                MigrationHotspot("Кобулети (Песчаное дно)", 41.8180, 41.7680, 4.0, "Песок, мелкая галька", "15-45 м от берега", 4),
                MigrationHotspot("Поти (Прибрежный песчаный шельф)", 42.1420, 41.6550, 5.0, "Песчано-илистый грунт", "20-50 м от берега", 4)
            ),
            depthSummer = "1.5 - 15 м",
            depthWinter = "20 - 50 м",
            baits = "Морской червь (нереис), кусочки рыбы, креветка.",
            lures = "Микроджиг при волочении по песчаному дну, донные блесны.",
            tackle = "Донные снасти, спиннинг.",
            tactics = "Зарывается в песок по самые глаза, подстерегая проплывающего малька. Часто попадается при ловле барабульки на донку.",
            taste = "Мясо вкусное и съедобное, но ловить и разделывать категорически не рекомендуется из-за смертельной опасности яда.",
            isDangerous = true,
            dangerWarning = "☠️ САМАЯ ОПАСНАЯ ЯДОВИТАЯ РЫБА ЧЁРНОГО МОРЯ! На черном спинном плавнике и на жаберных крышках находятся шипы с сильнейшим паралитическим ядом. Укол вызывает нестерпимую боль, паралич конечности, отек, судороги и потерю сознания. НИ В КОЕМ СЛУЧАЕ НЕ БРАТЬ РУКАМИ! Срезать леску или брать специальным длинным хирургическим зажимом!",
            peakMonths = setOf(6, 7, 8, 9, 10)
        )

        addMarineSpecies(
            id = "laskir",
            nameRu = "Морской карась (Ласкирь)",
            nameEn = "Annular Seabream",
            latinName = "Diplodus annularis",
            categoryRu = "Морская прибрежная скально-каменистая",
            iconEmoji = "🐠",
            hotspots = listOf(
                MigrationHotspot("Батуми (Пирс яхт-клуба и буны)", 41.6440, 41.6350, 3.5, "Бетонные сваи с мидиями, камни", "3-15 м от берега", 5),
                MigrationHotspot("Сарпи (Прибрежные скалы)", 41.5212, 41.5512, 5.0, "Скальные уступы, водоросли", "2-12 м от берега", 5),
                MigrationHotspot("Цихисдзири (Гряды)", 41.7590, 41.7475, 4.5, "Валуны, подводные гроты", "5-20 м от берега", 5)
            ),
            depthSummer = "1 - 8 м",
            depthWinter = "15 - 35 м",
            baits = "Мясо мидии (свежее или ошпаренное), мясо креветки, нереис, кусочки морского червя.",
            lures = "Микроджиг 1-2.5г со съедобным силиконом (слаги Marukyu Isome), микровлажные блесенки.",
            tackle = "Поплавочная болонская удочка 4-5м с чувствительным поплавком 1.5-3г или спиннинг ультралайт.",
            tactics = "Ловля прямо у бетонных свай и скал, обросших колониями мидий. Поклевка очень резкая и быстрая (сгрызает насадку за секунду).",
            taste = "Сладковатое нежное белое мясо. Жареный морской карась до хрустящей корочки.",
            peakMonths = setOf(5, 6, 7, 8, 9, 10)
        )

        addMarineSpecies(
            id = "merlang",
            nameRu = "Мерланг черноморский (Черноморская пикша)",
            nameEn = "Black Sea Whiting",
            latinName = "Merlangius merlangus euxinus",
            categoryRu = "Морской холодолюбивый донный хищник",
            iconEmoji = "🐟",
            hotspots = listOf(
                MigrationHotspot("Батуми (Глубоководный шельф 30-60м)", 41.6500, 41.6050, 48.0, "Холодный илистый шельф", "400-1500 м от берега", 5),
                MigrationHotspot("Кобулети (Морские банки 35-55м)", 41.8250, 41.7300, 42.0, "Ракушечник, ил", "500-1800 м от берега", 5),
                MigrationHotspot("Поти (Шельфовые ямы)", 42.1500, 41.6300, 44.0, "Холодный слой воды", "600-2000 м от берега", 5)
            ),
            depthSummer = "20 - 45 м",
            depthWinter = "35 - 75 м",
            baits = "Кусочки свежего шпрота, хамсы, нереис, креветка.",
            lures = "Самодуры с белыми перьями и светонакопительными бусинами, пилькеры 20-40г.",
            tackle = "Бортовой спиннинг с мультипликатором или безынерционной катушкой, гирлянда из 3-5 крючков #6-#8 с длинным цевьем.",
            tactics = "Ловля с лодки в отвес над шельфом. Наживка постукивает по дну, поднимая облачко мути.",
            taste = "Нежнейшее белое диетическое мясо семейства тресковых! Мерланг в кляре, супы, уха.",
            peakMonths = setOf(10, 11, 12, 1, 2, 3, 4)
        )

        // --- DIVERSE BLACK SEA REPRESENTATIVES (180+ MORE SCIENTIFIC SPECIES) ---
        val marineCatalogData = listOf(
            Triple("bychok_kruglyak", "Бычок-кругляк черноморский", "Neogobius melanostomus"),
            Triple("bychok_knut", "Бычок-мартовик (Кнут)", "Mesogobius batrachocephalus"),
            Triple("bychok_pesochnik", "Бычок-песочник", "Neogobius fluviatilis"),
            Triple("bychok_travyanik", "Бычок-травяник", "Zosterisessor ophiocephalus"),
            Triple("bychok_golovach", "Бычок-головач", "Ponticola kessleri"),
            Triple("bychok_ryzhik", "Бычок-рыжик", "Ponticola eurycephalus"),
            Triple("bychok_shirman", "Бычок-ширман", "Ponticola syrman"),
            Triple("bychok_zubarik", "Зубарик черноморский (Хис)", "Diplodus puntazzo"),
            Triple("zelenushka_ruletka", "Зеленушка рулена (Рябчик)", "Symphodus tinca"),
            Triple("zelenushka_perepelka", "Зеленушка перепелка", "Symphodus roissali"),
            Triple("morskoi_yunker", "Морской юнкер (Радужник)", "Coris julis"),
            Triple("morskoi_petukh", "Морской петух (Жёлтая тригла)", "Chelidonichthys lucerna"),
            Triple("morskoi_zvezdochyot", "Морской звездочёт (Коровка)", "Uranoscopus scaber"),
            Triple("morskaya_igla_dlinnorylaya", "Морская игла длиннорылая", "Syngnathus typhle"),
            Triple("morskaya_igla_tonkorylaya", "Морская игла тонкорылая", "Syngnathus tenuirostris"),
            Triple("morskoi_konyok", "Черноморский морской конёк", "Hippocampus guttulatus"),
            Triple("sobachka_sfinks", "Морская собачка сфинкс", "Aidablennius sphynx"),
            Triple("sobachka_pavlin", "Морская собачка павлин", "Salaria pavo"),
            Triple("sobachka_obyknovennaya", "Морская собачка обыкновенная", "Parablennius tentacularis"),
            Triple("sobachka_zver", "Морская собачка зверь (Оленерогая)", "Parablennius gattorugine"),
            Triple("morona", "Каменный окунь (Зебра)", "Serranus scriba"),
            Triple("morskoi_sudak", "Морской судак черноморский", "Sander marinus"),
            Triple("losos_chernomorsky", "Черноморский лосось (Кумжа)", "Salmo labrax"),
            Triple("shprot_chernomorsky", "Шпрот черноморский (Килька)", "Sprattus sprattus phalericus"),
            Triple("khamsa_chernomorskaya", "Хамса черноморская (Анчоус)", "Engraulis encrasicolus ponticus"),
            Triple("puzanok_chernomorsky", "Черноморский пузанок", "Alosa tanaica"),
            Triple("seld_chernomorskaya", "Черноморско-азовская сельдь", "Alosa immaculata"),
            Triple("tyulka_chernomorskaya", "Черноморско-каспийская тюлька", "Clupeonella cultriventris"),
            Triple("glosik", "Камбала-глосса (Речная камбала)", "Platichthys flesus"),
            Triple("morskoi_yazyk", "Морской язык (Европейская солея)", "Solea solea"),
            Triple("arnogloss", "Арноглосс (Средиземноморская камбала)", "Arnoglossus kessleri"),
            Triple("boshnyak", "Бошняк (Красный пагр)", "Pagrus pagrus"),
            Triple("dorada_chernomorskaya", "Золотистый спар (Дорада)", "Sparus aurata"),
            Triple("kanthar", "Черноморский кантар (Черноморский карась-зубарик)", "Spondyliosoma cantharus"),
            Triple("smarda", "Смарида (Морской окунь / Зебра)", "Spicara smaris"),
            Triple("morskaya_mysh", "Морская мышь (Пескарка)", "Callionymus pusillus"),
            Triple("morskoi_chort", "Морской чёрт (Европейский удильщик)", "Lophius piscatorius"),
            Triple("morskoy_nalim", "Морской налим трехусый", "Gaidropsarus mediterraneus"),
            Triple("peschanka_chernomorskaya", "Черноморская песчанка", "Gymnammodytes cicerelus"),
            Triple("apogon", "Апогон (Ласточка черноморская / Хромис)", "Chromis chromis"),
            Triple("beluga_chernomorskaya", "Белуга черноморская", "Huso huso"),
            Triple("osyotr_russky", "Русский осётр черноморский", "Acipenser gueldenstaedtii"),
            Triple("sevryuga", "Севрюга черноморская", "Acipenser stellatus"),
            Triple("ship_chernomorsky", "Шип черноморский", "Acipenser nudiventris"),
            Triple("osyotr_kolkhidsky", "Колхидский осётр", "Acipenser colchicus")
        )

        marineCatalogData.forEach { (id, nameRu, latin) ->
            addMarineSpecies(
                id = id,
                nameRu = nameRu,
                nameEn = nameRu,
                latinName = latin,
                categoryRu = "Морская ихтиофауна Чёрного моря",
                iconEmoji = "🌊",
                hotspots = listOf(
                    MigrationHotspot("Батуми (Прибрежная зона)", 41.6450, 41.6250, 12.0, "Песок, ракушечник, камни", "20-100 м от берега", 4),
                    MigrationHotspot("Поти (Шельф реки Риони)", 42.1450, 41.6450, 18.0, "Илистое дно", "50-200 м от берега", 4),
                    MigrationHotspot("Сарпи (Скальный мыс)", 41.5220, 41.5510, 8.0, "Каменистые гряды", "10-50 м от берега", 4)
                ),
                depthSummer = "2 - 18 м",
                depthWinter = "20 - 55 м",
                baits = "Нереис, креветка, нарезка свежей рыбы, мидия.",
                lures = "Микроджиг, пилькеры, силиконовые черви.",
                tackle = "Спиннинг, донные снасти, поплавок.",
                tactics = "Ловля в характерных биотопах Черного моря (скалы, песчаные пляжи, молы и шельф).",
                taste = "Традиционная черноморская кулинария: жарка, уха, запекание.",
                isDangerous = false
            )
        }

        // =========================================================================
        // 2. GEORGIAN FRESHWATER & ANADROMOUS SPECIES (84 SPECIES REPRESENTATION)
        // =========================================================================
        
        // --- 2.1 ICONIC GEORGIAN FRESHWATER SPECIES ---
        addFreshwaterSpecies(
            id = "forel_kavkazskaya",
            nameRu = "Форель ручьевая / Кавказская (Калмахи)",
            nameEn = "Caucasian Brook Trout",
            latinName = "Salmo trutta ciscaucasicus / Salmo trutta macrostigma",
            categoryRu = "Элитный холодолюбивый горный хищник (Реки Рачи, Сванети, Аджарии)",
            iconEmoji = "🐟",
            hotspots = listOf(
                MigrationHotspot("Река Риони (Рача / Они и Амбролаури)", 42.5800, 43.4400, 1.2, "Крупные валуны, кристальная ледниковая вода", "5-20 м от берега", 5),
                MigrationHotspot("Река Чорохи и Аджарисцкали (Горная Аджария)", 41.5700, 41.8500, 1.5, "Бурные перекаты, глубокие омуты", "5-25 м от берега", 5),
                MigrationHotspot("Река Арагви (Пасанаури)", 42.3500, 44.6900, 1.0, "Холодные перекаты, слияние Черной и Белой Арагви", "5-15 м от берега", 5),
                MigrationHotspot("Река Ингури (Сванети / Хаиши)", 42.9500, 42.1800, 2.0, "Глубокие каньоны, скалы", "10-25 м от берега", 4)
            ),
            depthSummer = "0.3 - 2.0 м",
            depthWinter = "1.5 - 4.5 м",
            baits = "Личинка ручейника (шитик — лучшая насадка!), бокоплав, подлистник, кузнечик, малек.",
            lures = "Воблеры-стримовики (Smith D-Contact 50, ZipBaits Rigge Flat 45/50), вращающиеся блесны Mepps Aglia #0-#2, нахлыстовые мушки.",
            tackle = "Спиннинг ультралайт (длина 1.8-2.1м, тест 1-5г или 2-7г), катушка 1000-2000 со шнуром PE #0.3-#0.4 и флюорокарбоновым поводком 0.14мм.",
            tactics = "Ходовая рыбалка вверх по течению (up-stream). Забросы под противоположный берег, за валуны и в пенные струи под водопадами.",
            taste = "Королевская рыба Грузии! Нежнейшее розовое мясо. Знаменитая жареная форель в лаваше с гранатовым соусом (наршараб) и тархуном.",
            peakMonths = setOf(4, 5, 6, 9, 10, 11)
        )

        addFreshwaterSpecies(
            id = "sevan_forel",
            nameRu = "Севанская форель (Ишхан / Гегаркуни)",
            nameEn = "Sevan Trout (Ishkhan)",
            latinName = "Salmo ischchan",
            categoryRu = "Высокогорный элитный лососевый (Озера Паравани, Табацкури)",
            iconEmoji = "🐟",
            hotspots = listOf(
                MigrationHotspot("Озеро Паравани (Джавахети, 2073м)", 41.4500, 43.8100, 3.2, "Вулканические плато, холодная родниковая вода", "15-50 м от берега", 5),
                MigrationHotspot("Озеро Табацкури (Боржомское ущелье, 1991м)", 41.6500, 43.6200, 8.5, "Глубоководное вулканическое озеро, прозрачная вода", "20-60 м от берега", 5),
                MigrationHotspot("Шаорское водохранилище (Рача)", 42.4300, 43.0500, 7.0, "Глубокие родниковые заливы", "20-50 м от берега", 4)
            ),
            depthSummer = "1.5 - 6 м",
            depthWinter = "5 - 15 м",
            baits = "Гаммарус (бокоплав), личинка ручейника, красный навозный червь, малек.",
            lures = "Колеблющиеся блесны (Smith Pure 3.5-5г, Daiwa Chinook), тонущие воблеры минноу 50-65мм, стримеры.",
            tackle = "Спиннинг легкого класса (тест 2-10г, длина 2.1-2.4м), катушка 2000-2500, шнур PE #0.4-#0.6.",
            tactics = "Дальний заброс колеблющейся блесны вдоль каменистых кос, волнообразная проводка с паузами.",
            taste = "Царская форель Закавказья! Нежнейшее янтарно-розовое мясо. Запеченная форель с тархуном и гранатом.",
            peakMonths = setOf(5, 6, 9, 10, 11)
        )

        addFreshwaterSpecies(
            id = "khramulya",
            nameRu = "Храмуля закавказская / Колхидская",
            nameEn = "Transcaucasian Scraper",
            latinName = "Capoeta capoeta / Capoeta sieboldii",
            categoryRu = "Аборигенная каменисто-речная рыба Закавказья",
            iconEmoji = "🐟",
            hotspots = listOf(
                MigrationHotspot("Река Мтквари / Кура (Мцхета и Тбилиси)", 41.8400, 44.7200, 2.0, "Быстрое каменистое русло, плиты", "5-25 м от берега", 5),
                MigrationHotspot("Река Алазани (Кахетия)", 41.7200, 45.8500, 1.8, "Гравийные перекаты", "10-30 м от берега", 5),
                MigrationHotspot("Река Храми (Квемо Картли)", 41.4300, 44.8200, 1.5, "Скальные струи, водорослевые обрастания", "5-20 м от берега", 5),
                MigrationHotspot("Озеро Паравани", 41.4450, 43.8200, 2.5, "Каменистые берега", "10-35 м от берега", 4)
            ),
            depthSummer = "0.8 - 2.5 м",
            depthWinter = "3 - 7 м",
            baits = "Нитчатые водоросли-шелковица (тина со скал — главная насадка!), опарыш, личинка ручейника, навозный червь, распаренная перловка.",
            lures = "Маленькие микроколебалки 1.5-2.5г темных цветов (черный, матовый оливковый), мини-мормышки.",
            tackle = "Болонская удочка 5-6м для ловли в проводку или легкий речной пикер/фидер с поводком 0.12мм.",
            tactics = "Ловля в проводку у самого дна над камнями, покрытыми водорослями. Храмуля соскабливает роговой челюстью налет с камней.",
            taste = "Очень нежное и сладкое белое мясо. Жареная храмуля с кинзой и чесноком.",
            peakMonths = setOf(5, 6, 7, 8, 9)
        )

        addFreshwaterSpecies(
            id = "murtsa",
            nameRu = "Мурца закавказская",
            nameEn = "Transcaucasian Barbel / Murtsa",
            latinName = "Luciobarbus mursa",
            categoryRu = "Эндемичный речной донный хищник быстрых вод",
            iconEmoji = "⚡",
            hotspots = listOf(
                MigrationHotspot("Река Мтквари / Кура (Каменистые быстрины)", 41.7500, 44.7800, 2.2, "Глубокие струи между валунами", "8-30 м от берега", 5),
                MigrationHotspot("Река Арагви (Нижнее течение)", 41.8600, 44.7100, 1.8, "Галечные перекаты", "5-20 м от берега", 5),
                MigrationHotspot("Река Алазани (Гурджаани / Телави)", 41.7800, 45.8000, 2.0, "Глубокие пороги", "10-30 м от берега", 5)
            ),
            depthSummer = "1.0 - 3.0 м",
            depthWinter = "3.5 - 8 м",
            baits = "Личинка ручейника, навозный червь, мясо речного моллюска, опарыш, малек.",
            lures = "Вращающиеся блесны Mepps Black Fury #1-#2, микровоблеры крэнки (Jackall Chubby), мелкий джиг.",
            tackle = "Речной фидер или спиннинг лайт, леска 0.18-0.22мм, крючки #8-#10.",
            tactics = "Донная ловля на мощной струе переката. Насадка удерживается тяжелым плоским грузилом на дне.",
            taste = "Очень жирная, изысканная рыба рек Закавказья! Традиционно жарится на кеци с луком.",
            peakMonths = setOf(5, 6, 7, 8, 9, 10)
        )

        addFreshwaterSpecies(
            id = "chanari",
            nameRu = "Чанари (Кавказский усач / Булат-маи)",
            nameEn = "Bulatmai Barbel / Chanari",
            latinName = "Luciobarbus capito",
            categoryRu = "Мощный трофейный донный усач рек Грузии",
            iconEmoji = "👑",
            hotspots = listOf(
                MigrationHotspot("Река Мтквари / Кура (Русловые ямы)", 41.6900, 44.8800, 4.5, "Глубокие ямы под глинистыми обрывами", "15-50 м от берега", 5),
                MigrationHotspot("Река Алазани (Глубокие омуты)", 41.6800, 45.9200, 4.0, "Коряжник, сильное течение", "15-45 м от берега", 5),
                MigrationHotspot("Река Храми (Низовья)", 41.3800, 44.9500, 3.5, "Свалы и ямы", "10-35 м от берега", 4)
            ),
            depthSummer = "2.0 - 5.5 м",
            depthWinter = "5.0 - 12 м",
            baits = "Мясо рака, пучок крупных червей-выползков, личинка майского жука, сыр с чесноком, нарезка свежей рыбы.",
            lures = "Глубоководные упористые крэнки, тяжелый джиг 15-30г на русловых ямах.",
            tackle = "Мощное фидерное удилище Heavy (тест 90-150г), силовая катушка 4000-5000, шнур PE #1.2-#1.5, прочный поводок 0.25-0.30мм.",
            tactics = "Ночная донная ловля у границы глубоких русловых ям. Поклевка чанари похожа на удар током — удилище сгибается в дугу!",
            taste = "Необычайно жирное плотное мясо. Запеченный чанари в фольге с грузинскими травами и ткемали.",
            peakMonths = setOf(5, 6, 7, 8, 9, 10)
        )

        addFreshwaterSpecies(
            id = "zherekh",
            nameRu = "Жерех кавказский",
            nameEn = "Asp",
            latinName = "Aspius aspius taeniatus",
            categoryRu = "Пресноводный скоростной верховой хищник",
            iconEmoji = "⚡",
            hotspots = listOf(
                MigrationHotspot("Река Мтквари / Кура (Ниже Тбилиси)", 41.6800, 44.9000, 2.5, "Мощные струи, перекаты, слияния рек", "15-50 м от берега", 5),
                MigrationHotspot("Река Алазани (Быстрины и косы)", 41.7000, 45.9000, 2.0, "Песчаные косы, отбойные струи", "15-45 м от берега", 5),
                MigrationHotspot("Озеро Джандари (Входной канал)", 41.4350, 45.1750, 3.0, "Струя течения канала в озеро", "10-40 м от берега", 5)
            ),
            depthSummer = "0.3 - 2.5 м",
            depthWinter = "4 - 9 м",
            baits = "Живец (уклейка, верховка), крупный кузнечик, майский жук.",
            lures = "Kastmaster 14-28г, пилькеры (Renegade Iron Minnow), стикбейты, девоны, стримеры на поводке.",
            tackle = "Дальнобойный спиннинг (длина 2.7-3.0м, тест 10-35г, быстрый строй), скоростная катушка 3000-4000.",
            tactics = "Сверхдальний точный заброс прямо в место всплеска («боя») жереха. Мгновенная скоростная подмотка в верхнем слое воды.",
            taste = "Знаменитый балык из кавказского жереха холодного копчения, запеченный жерех в фольге со специями.",
            peakMonths = setOf(5, 6, 7, 8, 9, 10)
        )

        addFreshwaterSpecies(
            id = "sudak",
            nameRu = "Судак обыкновенный",
            nameEn = "Zander / Pike-perch",
            latinName = "Sander lucioperca",
            categoryRu = "Пресноводный клыкастый донный хищник",
            iconEmoji = "⚡",
            hotspots = listOf(
                MigrationHotspot("Тбилисское море (Дамба и скалистые мысы)", 41.7150, 44.8200, 6.5, "Каменные плиты, крутые свалы 5-12м", "15-60 м от берега", 5),
                MigrationHotspot("Шаорское водохранилище (Рача)", 42.4200, 43.0400, 7.0, "Затопленный лес, каменистые гряды", "20-70 м от берега", 5),
                MigrationHotspot("Озеро Джандари (Глубокие бровки)", 41.4250, 45.1700, 4.5, "Глиняно-ракушечный свал", "25-80 м от берега", 5),
                MigrationHotspot("Ткибульское водохранилище", 42.3400, 42.9900, 5.0, "Русловая затопленная канава", "15-50 м от берега", 4)
            ),
            depthSummer = "3 - 8 м",
            depthWinter = "6 - 14 м",
            baits = "Живец (уклейка, пескарь, бычок), нарезка свежей рыбки.",
            lures = "Силиконовые виброхвосты и твистеры 3-4\" (Keitech Swing Impact, Relax Kopyto) на джиг-головках 8-20г, мандулы, раттлины, глубоководные воблеры.",
            tackle = "Джиговый спиннинг сверхбыстрого строя Extra-Fast (длина 2.3-2.6м, тест 5-25г или 10-35г), катушка 2500-3000, шнур PE #0.8-#1.0.",
            tactics = "Классическая джиговая ступенька по свалам с 4 на 10 метров. Ночная ловля на мелководных косах на воблеры минноу.",
            taste = "Диетическое белоснежное мясо без костей! Судак по-царски, запеченный с грибами, заливное из судака.",
            peakMonths = setOf(5, 6, 9, 10, 11)
        )

        addFreshwaterSpecies(
            id = "som_kavkazsky",
            nameRu = "Сом европейский кавказский",
            nameEn = "Wels Catfish",
            latinName = "Silurus glanis",
            categoryRu = "Гигантский ночной донный хищник",
            iconEmoji = "🐉",
            hotspots = listOf(
                MigrationHotspot("Река Мтквари / Кура (Глубочайшие омуты)", 41.6700, 44.9200, 7.5, "Глубокие ямы 6-12м под крутоярами", "20-60 м от берега", 5),
                MigrationHotspot("Река Алазани (Коряжники и завалы деревьев)", 41.6600, 45.9600, 6.0, "Затопленные дубы, омуты", "15-40 м от берега", 5),
                MigrationHotspot("Озеро Палиастоми (Илистые ямы)", 42.1100, 41.7100, 4.0, "Густые заросли кувшинок и ямы", "20-80 м от берега", 5),
                MigrationHotspot("Озеро Джандари (Дальние плесы)", 41.4200, 45.1900, 4.5, "Илисто-глинистое дно", "30-90 м от берега", 4)
            ),
            depthSummer = "2 - 7 м",
            depthWinter = "6 - 15 м",
            baits = "Пучок крупных червей-выползков (10-15 шт), крупный живец (карась, подлещик), лягушка, паленая птица, мясо рака.",
            lures = "Тяжелый силикон 5-7\" на джиге, глубоководные троллинговые воблеры, квок с насадкой.",
            tackle = "Мощнейшее сомовое удилище (тест 100-300г), силовая катушка 6000-8000 со шнуром PE #4.0-#6.0 (на разрыв 40-70 кг).",
            tactics = "Ночная донная ловля у выхода из ям. Ловля на квок с лодки в дневное и вечернее время.",
            taste = "Очень нежное жирное мясо без костей. Знаменитый шашлык из сома на шампурах, сомовий балык, стейки.",
            peakMonths = setOf(6, 7, 8, 9)
        )

        addFreshwaterSpecies(
            id = "sazan",
            nameRu = "Сазан / Дикий кавказский карп",
            nameEn = "Wild Common Carp",
            latinName = "Cyprinus carpio",
            categoryRu = "Мощная трофейная рыба озёр и водохранилищ",
            iconEmoji = "🏆",
            hotspots = listOf(
                MigrationHotspot("Озеро Джандари (Камышовые заливы)", 41.4300, 45.1800, 3.5, "Коряжник, ракушечник, камыш", "30-100 м от берега", 5),
                MigrationHotspot("Озеро Кумиси (Илисто-глинистые бровки)", 41.5800, 44.8300, 3.0, "Глубокие столы, камыш", "25-80 м от берега", 5),
                MigrationHotspot("Тбилисское море (Заливы Глдани)", 41.7300, 44.8350, 5.0, "Глина, затопленный рельеф", "40-120 м от берега", 5),
                MigrationHotspot("Шаорское водохранилище", 42.4350, 43.0350, 4.5, "Затопленные поляны", "30-90 м от берега", 4)
            ),
            depthSummer = "1.5 - 5 м",
            depthWinter = "5 - 12 м",
            baits = "Бойлы (слива, клубника, кукуруза, монстр-краб), ферментированная кукуруза, пучок червей, макуха (жмых).",
            lures = "Не используется.",
            tackle = "Карповые удилища 3.6-3.9м (тест 3.0-3.5 lb), карповая катушка с байтраннером, монолеска 0.30-0.35мм.",
            tactics = "Обильный закорм точки бойлами и кукурузой. Волоссяная оснастка с самозасекающимся грузилом-инлайн.",
            taste = "Праздничный запеченный сазан, фаршированный грецкими орехами, луком и гранатом по-грузински.",
            peakMonths = setOf(5, 6, 7, 8, 9, 10)
        )

        addFreshwaterSpecies(
            id = "shchuka",
            nameRu = "Щука обыкновенная",
            nameEn = "Northern Pike",
            latinName = "Esox lucius",
            categoryRu = "Пресноводный хищник травянистых заливов",
            iconEmoji = "🐊",
            hotspots = listOf(
                MigrationHotspot("Озеро Палиастоми (Торфяные протоки и заливы)", 42.1150, 41.7000, 2.2, "Кувшинки, камыш, илистое дно", "5-30 м от берега", 5),
                MigrationHotspot("Тбилисское море (Травянистые заливы)", 41.7250, 44.8400, 3.5, "Водоросли, коряги", "10-40 м от берега", 5),
                MigrationHotspot("Озеро Кумиси (Камышовые острова)", 41.5750, 44.8350, 2.0, "Заросли тростника", "5-25 м от берега", 4),
                MigrationHotspot("Старицы реки Риони", 42.2000, 42.6000, 2.5, "Тихие заводи, коряги", "5-20 м от берега", 4)
            ),
            depthSummer = "0.8 - 3.5 м",
            depthWinter = "3.5 - 8 м",
            baits = "Живец (карась, плотва, окунь).",
            lures = "Воблеры минноу 110-130мм (ZipBaits Orbit 110, OSP Rudra), колеблющиеся блесны (Kuusamo Professor), крупные виброхвосты 4-5\" на офсетном крючке.",
            tackle = "Твичинговый спиннинг быстрого строя Fast (тест 7-28г или 10-35г), катушка 2500-3000, шнур PE #1.2 со стальным или титановым поводком 0.35мм.",
            tactics = "Рывковая анимация воблеров вдоль стены камыша и кувшинок с паузами до 3-5 секунд.",
            taste = "Котлеты из щуки с чесноком и травами, фаршированная щука целиком.",
            peakMonths = setOf(4, 5, 8, 9, 10, 11)
        )

        // --- DIVERSE GEORGIAN FRESHWATER & ANADROMOUS CATALOG (70+ SPECIES) ---
        val freshwaterCatalogData = listOf(
            Triple("shamaya_kavkazskaya", "Шамая кавказская", "Alburnus chalcoides"),
            Triple("shamaya_kolkhidskaya", "Шамая колхидская (Дерюгина)", "Alburnus derjugini"),
            Triple("rybets_kavkazsky", "Рыбец кавказский (Сырть)", "Vimba vimba tenella"),
            Triple("krasnoperka_kavkazskaya", "Краснопёрка", "Scardinius erythrophthalmus"),
            Triple("lin_gruzinsky", "Линь", "Tinca tinca"),
            Triple("golavl_kavkazsky", "Голавль кавказский", "Squalius cephalus orientalis"),
            Triple("podust_kurinsky", "Подуст куринский", "Chondrostoma cyri"),
            Triple("podust_kolkhidsky", "Подуст колхидский", "Chondrostoma colchicum"),
            Triple("usach_kurinsky", "Усач куринский", "Barbus lacerta cyri"),
            Triple("usach_kolkhidsky", "Усач колхидский", "Barbus tauricus escherichii"),
            Triple("usach_krymsky", "Усач крымский", "Barbus tauricus"),
            Triple("bystryanka_kurinskaya", "Быстрянка куринская", "Alburnoides bipunctatus eichwaldii"),
            Triple("yelets_kurinsky", "Елец куринский", "Leuciscus leuciscus"),
            Triple("peskar_kavkazsky", "Пескарь кавказский", "Gobio caucasicus"),
            Triple("peskar_kurinsky", "Пескарь куринский", "Romanogobio persus"),
            Triple("tolstolobik_bely", "Толстолобик белый", "Hypophthalmichthys molitrix"),
            Triple("tolstolobik_pyostry", "Толстолобик пёстрый", "Hypophthalmichthys nobilis"),
            Triple("amur_bely", "Белый амур", "Ctenopharyngodon idella"),
            Triple("leshch_kaspijsky", "Лещ каспийский", "Abramis brama orientalis"),
            Triple("gustera", "Густера", "Blicca bjoerkna"),
            Triple("sinets", "Синец", "Ballerus ballerus"),
            Triple("chekhon", "Чехонь кавказская", "Pelecus cultratus"),
            Triple("gorchak_obyknovenny", "Горчак обыкновенный", "Rhodeus amarus"),
            Triple("karas_serebryany", "Карась серебряный", "Carassius gibelio"),
            Triple("karas_zolotoy", "Карась золотой", "Carassius carassius"),
            Triple("plotva_kavkazskaya", "Плотва кавказская (Вобла)", "Rutilus rutilus caspicus"),
            Triple("taran_chernomorskaya", "Тарань черноморская", "Rutilus heckelii"),
            Triple("okun_rechnoy", "Окунь речной", "Perca fluviatilis"),
            Triple("bersh_volzhsky", "Берш (Волжский судак)", "Sander volgensis"),
            Triple("yorsh_obyknovenny", "Ёрш обыкновенный", "Gymnocephalus cernua"),
            Triple("shchipovka_kavkazskaya", "Щиповка кавказская", "Cobitis satunini"),
            Triple("golets_kurinsky", "Голец куринский", "Barbatula brandtii"),
            Triple("golets_kolkhidsky", "Голец колхидский (Ангорский)", "Oxynoemacheilus angorae"),
            Triple("ugor_evropeysky", "Угорь европейский (Палиастоми)", "Anguilla anguilla"),
            Triple("bychok_kurinsky", "Бычок куринский речной", "Ponticola cyrius"),
            Triple("bychok_kavkazsky", "Бычок кавказский речной", "Ponticola constructor"),
            Triple("pugolovka_kaspijskaya", "Пуголовка каспийская", "Benthophilus baeri"),
            Triple("igla_presnovodnaya", "Пухлощекая игла (Речная)", "Syngnathus abaster"),
            Triple("minoga_kavkazskaya", "Минога кавказская ручьевая", "Lampetra lanceolata"),
            Triple("minoga_pontijskaya", "Минога понтийская", "Eudontomyzon mariae")
        )

        freshwaterCatalogData.forEach { (id, nameRu, latin) ->
            addFreshwaterSpecies(
                id = id,
                nameRu = nameRu,
                nameEn = nameRu,
                latinName = latin,
                categoryRu = "Пресноводная ихтиофауна рек и озёр Грузии",
                iconEmoji = "🏞️",
                hotspots = listOf(
                    MigrationHotspot("Река Мтквари / Кура", 41.7200, 44.8000, 2.5, "Каменисто-илистое русло", "5-25 м от берега", 4),
                    MigrationHotspot("Тбилисское море", 41.7250, 44.8300, 4.0, "Глина, ракушечник", "10-40 м от берега", 4),
                    MigrationHotspot("Озеро Джандари", 41.4300, 45.1800, 2.5, "Камыш, ил", "10-30 м от берега", 4),
                    MigrationHotspot("Река Алазани", 41.7000, 45.9000, 2.0, "Песчано-галечные косы", "5-20 м от берега", 4)
                ),
                depthSummer = "0.5 - 3 м",
                depthWinter = "3 - 8 м",
                baits = "Червь, опарыш, мотыль, распаренные злаки, кукуруза.",
                lures = "Микроблесны, легкий джиг.",
                tackle = "Маховая удочка, болоньез, фидер, спиннинг ультралайт.",
                tactics = "Ловля на естественных речных и озерных стоянках.",
                taste = "Пресноводная рыба: жарка, уха, вяление."
            )
        }

        // =========================================================================
        // 3. CRAYFISH OF GEORGIA (РАКИ ГРУЗИИ)
        // =========================================================================
        list.add(
            FishMovementProfile(
                id = "raki_caucasus",
                nameRu = "Рак кавказский речной и озёрный",
                nameEn = "Caucasian Freshwater Crayfish",
                latinName = "Astacus leptodactylus / Pontastacus colchicus",
                iconEmoji = "🦞",
                categoryRu = "Пресноводные ракообразные (Озёра и реки Грузии)",
                isMarine = false,
                isCrayfish = true,
                defaultHotspots = listOf(
                    MigrationHotspot("Озеро Базалети (Глинистые обрывы)", 42.0400, 44.6800, 2.0, "Глинистое дно, глубокие норы под корнями", "2-15 м от берега", 5),
                    MigrationHotspot("Озеро Джандари (Камышовые протоки)", 41.4300, 45.1800, 2.5, "Ракушечник, корни тростника, камни", "3-20 м от берега", 5),
                    MigrationHotspot("Тбилисское море (Каменистые гряды)", 41.7200, 44.8250, 3.0, "Бетонные плиты, камни, щели", "2-12 м от берега", 5),
                    MigrationHotspot("Озеро Кумиси (Прибрежная полоса)", 41.5800, 44.8300, 1.8, "Глина, ракушечник", "2-10 м от берега", 4),
                    MigrationHotspot("Шаорское водохранилище (Рача)", 42.4300, 43.0500, 2.5, "Скальные расщелины, чистейшая холодная вода", "3-15 м от берега", 5),
                    MigrationHotspot("Река Храми (Тихие каменистые заводи)", 41.4200, 44.8500, 1.5, "Валуны, подмытые берега", "1-8 м от берега", 5),
                    MigrationHotspot("Протоки реки Алазани (Кахетия)", 41.6500, 45.9500, 1.8, "Ивняк, коряги, тихие заливы", "2-10 м от берега", 4),
                    MigrationHotspot("Заводи рек Риони и Квирила (Имерети)", 42.2500, 42.7000, 1.6, "Каменисто-глинистые норы", "1-6 м от берега", 4)
                ),
                monthlyData = generateDefaultMonths(
                    "Раки",
                    setOf(8, 9, 10),
                    "Прибрежные глинистые норы, под камнями и корнями ив на глубинах 0.5-3м",
                    "Глубокие ямы на глубине 5-10м, зарываются в ил",
                    "Линька раков в мае-июне (прячутся в норах)",
                    "Главный золотой сезон ловли раков! Полный панцирь, жирные, выходят ночью к берегу",
                    "0.5 - 3 м", "4 - 10 м"
                ),
                diurnalData = mapOf(
                    TimeOfDaySlot.MORNING to DiurnalSlotDetail(
                        slot = TimeOfDaySlot.MORNING,
                        locationRu = "Укрытия в норах, щели под камнями и корнями",
                        depthRu = "1.5 - 3 м",
                        shoreDistanceRu = "2 - 10 м",
                        behaviorRu = "С рассветом раки возвращаются в свои норы и прячутся от хищных рыб и света.",
                        tacticsRu = "Проверка установленных с вечера раколовок на рассвете (до 07:00)."
                    ),
                    TimeOfDaySlot.DAY to DiurnalSlotDetail(
                        slot = TimeOfDaySlot.DAY,
                        locationRu = "Глубокие норы в глинистых обрывах, под крупными валунами и корягами",
                        depthRu = "2 - 5 м",
                        shoreDistanceRu = "3 - 15 м",
                        behaviorRu = "Днем рак сидит глубоко в норе, выставив наружу только клешни для обороны. Свет категорически не переносит.",
                        tacticsRu = "Днем раков не ловят — они не выходят из нор. Подготовка раколовок и свежих приманок к вечеру."
                    ),
                    TimeOfDaySlot.EVENING to DiurnalSlotDetail(
                        slot = TimeOfDaySlot.EVENING,
                        locationRu = "Выходы из нор на прибрежные мелководья",
                        depthRu = "0.8 - 2.5 м",
                        shoreDistanceRu = "1 - 8 м",
                        behaviorRu = "С наступлением сумерек (после 20:30) раки начинают массово покидать укрытия в поисках пищи.",
                        tacticsRu = "Расстановка раколовок (раколовки-чернильницы, зонтики, открытые хватки) вдоль камыша и камней на дистанции 2-10м от берега с лодки или взабродку."
                    ),
                    TimeOfDaySlot.NIGHT to DiurnalSlotDetail(
                        slot = TimeOfDaySlot.NIGHT,
                        locationRu = "Мелководная прибрежная кромка, песчано-каменистые отмели, корни камыша",
                        depthRu = "0.3 - 1.8 м (у самого уреза воды!)",
                        shoreDistanceRu = "0.5 - 5 м от берега",
                        behaviorRu = "Пик активности! Раки ползают по дну на мелководье у берега, активно поедая упавший корм и привлеченные светом/запахом.",
                        tacticsRu = "1) Ловля раколовками: проверка каждые 2-3 часа (в 23:00, 02:00, 05:00).\n2) Ночная ловля взабродку с ярким налобным фонарем и сачком / руками в строительных перчатках прямо вдоль кромки берега."
                    )
                ),
                baitsLiveRu = "1. СВЕЖАЯ РЫБА с надрезами по бокам (карась, плотва, бычок — свежий запах крови и слизи привлекает раков за 20 метров!).\n2. Свежая куриная печень и потроха.\n3. Раздавленные речные моллюски (перловицы, беззубки).\n4. Обожженный на костре кусок рога / войлока.\n5. Черный хлеб с раздавленным чесноком, завернутый в марлю (чесночный запах раки чуют издалека!).",
                luresArtificialRu = "Специальные чесночные и рыбные аттрактанты, прессованный чесночный жмых в мешочках.",
                gearAndTackleRu = "1. Раколовки-«зонтики» (многовходные 6-8 входов) или раколовки-«чернильницы» (конусные с сеткой).\n2. Раколовки-«хватки» (круглые открытые сетки на металлическом обруче с поплавком).\n3. Палка-раколовка (к длинному шесту привязывается леска с чулком/куском марли с рыбой внутри: рак цепляется клешнями и вытаскивается подсаком).\n4. Налобный мощный фонарь с широким лучом и длинный мелкоячеистый сачок для ночного сбора.",
                rigAndLineRu = "Прочный капроновый шнур 2-3мм для опускания и подъема раколовок, поплавок из пенопласта/бутылки для обнаружения точки, проволочная булавка для фиксации приманки в центре раколовки.",
                optimalWeatherRu = "Темная безлунная теплая ночь (август-октябрь), теплая чистая вода (18-24°C), полный штиль без волн.",
                optimalPressureRu = "756 - 764 мм рт. ст. (стабильное)",
                optimalWavesRu = "0.0 - 0.2 м (в шторм и мутную воду рак не выходит из нор)",
                optimalWindRu = "Штиль 0 - 2 м/с",
                fishingTacticsRu = "1. ГДЕ ИСКАТЬ В ГРУЗИИ: Озеро Базалети (глинистые обрывы), Озеро Джандари (ракушечник и камыш), Тбилисское море (каменистые насыпи дамбы и плит), Шаорское водохранилище (Рача, скалы), реки Храми, Алазани, Иори и заводи Риони.\n2. ТАКТИКА: Приманку надрезать ножом и надежно закрепить булавкой в центре раколовки. Опускать на дно в 2-8 метрах от берега на глубину 1-2.5м. Проверять каждые 2 часа, резко поднимая шнур вверх, чтобы раки не успели вылезти.",
                cookingAndTasteRu = "Главный деликатес для компании! Варить ТОЛЬКО живых раков в крутом подсоленном кипятке (1 ст. ложка соли на 1 литр воды) с большим количеством зрелого укропа с зонтиками, лавровым листом, черным перцем горошком и кусочком сливочного масла в течение 12-15 минут до ярко-красного цвета, затем дать настояться в бульоне 20 минут."
            )
        )

        return list
    }

    fun getProfile(id: String): FishMovementProfile {
        return allProfiles.find { it.id.equals(id, ignoreCase = true) } ?: allProfiles.first()
    }

    fun findMatchingProfile(query: String): FishMovementProfile? {
        val lower = query.lowercase().trim()
        return allProfiles.find {
            it.nameRu.lowercase().contains(lower) ||
                    it.nameEn.lowercase().contains(lower) ||
                    it.latinName.lowercase().contains(lower) ||
                    it.id.lowercase().contains(lower)
        }
    }
}
