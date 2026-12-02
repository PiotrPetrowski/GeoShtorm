package com.example.data.model

import com.example.util.AppLanguage

enum class FishBiome(val titleRu: String, val titleEn: String, val titleKa: String, val icon: String) {
    ALL("Весь мир", "All Waters", "ყველა წყალსაცავი", "🌍"),
    BLACK_SEA("Чёрное море", "Black Sea", "შავი ზღვა", "🌊"),
    CASPIAN_SEA("Каспийское море", "Caspian Sea", "კასპიის ზღვა", "🌊"),
    FRESHWATER_RIVER_LAKE("Реки и Озёра мира", "Rivers & Lakes", "მდინარეები და ტბები", "🏞️"),
    PACIFIC_OCEAN("Тихий океан", "Pacific Ocean", "წყნარი ოკეანე", "🦈"),
    ATLANTIC_OCEAN("Атлантический океан", "Atlantic Ocean", "ატლანტის ოკეანე", "⚓"),
    GLOBAL_OCEANIC("Мировой Океан & Тропики", "World Ocean & Tropics", "მსოფლიო ოკეანე", "🌐");

    fun getTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> titleRu
        AppLanguage.ENGLISH -> titleEn
        AppLanguage.GEORGIAN -> titleKa
    }
}

data class OceanicFish(
    val id: String,
    val nameRu: String,
    val nameEn: String,
    val nameKa: String,
    val latinName: String,
    val iconEmoji: String,
    val maxWeightKg: Double,
    val maxLengthCm: Int,
    val oceanRegion: FishBiome = FishBiome.GLOBAL_OCEANIC,
    val habitatRu: String,
    val habitatEn: String,
    val depthRu: String,
    val bestBaitsRu: String,
    val bestBaitsEn: String,
    val tackleSetupRu: String,
    val tackleSetupEn: String,
    val tacticsAndTechniqueRu: String,
    val tacticsAndTechniqueEn: String,
    val biteCalendar: List<Int>, // 12 months (0..3)
    val isDangerous: Boolean = false,
    val dangerWarningRu: String? = null
) {
    fun getName(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> nameRu
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.GEORGIAN -> nameKa
    }

    fun getHabitat(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> habitatEn
        else -> habitatRu
    }

    fun getBaits(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> bestBaitsEn
        else -> bestBaitsRu
    }

    fun getTackle(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> tackleSetupEn
        else -> tackleSetupRu
    }

    fun getTactics(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> tacticsAndTechniqueEn
        else -> tacticsAndTechniqueRu
    }
}

object OceanicFishDatabase {
    val allOceanicFish: List<OceanicFish> = listOf(
        // 1. Синепёрый тунец (Bluefin Tuna)
        OceanicFish(
            id = "bluefin_tuna",
            nameRu = "Синепёрый тунец (Голубой гигант)",
            nameEn = "Pacific/Atlantic Bluefin Tuna",
            nameKa = "ლურჯფარფლა თინუსი",
            latinName = "Thunnus thynnus",
            iconEmoji = "🐟",
            maxWeightKg = 450.0,
            maxLengthCm = 300,
            oceanRegion = FishBiome.GLOBAL_OCEANIC,
            habitatRu = "Открытый океан, пелагиаль, глубинные течения и подводные каньоны.",
            habitatEn = "Open ocean, pelagic zone, underwater canyons and deep currents.",
            depthRu = "10 - 200 м (в толще воды)",
            bestBaitsRu = "Крупный живой кальмар, сардина, макрель на чамминге, стикбейты 180-230 мм.",
            bestBaitsEn = "Live squid, sardines, chunked mackerel, poppers/stickbaits 180-230mm.",
            tackleSetupRu = "Мощные удилища 50-80 lb, катушки Shimano Stella 20000 / Tiagra 50W, шнур PE #8-#10 с лидером 150-200 lb.",
            tackleSetupEn = "Heavy trolling/popping rod 50-80 lb, 20000 spinning or 50W multiplier with 150lb fluoro leader.",
            tacticsAndTechniqueRu = "Скоростной троллинг 6-9 узлов или заброс тяжелых стикбейтов в котлы кормящегося тунца.",
            tacticsAndTechniqueEn = "Fast trolling at 6-9 knots or casting stickbaits directly into feeding frenzies.",
            biteCalendar = listOf(1, 1, 2, 2, 3, 3, 3, 3, 3, 2, 2, 1)
        ),

        // 2. Желтопёрый тунец (Yellowfin Tuna)
        OceanicFish(
            id = "yellowfin_tuna",
            nameRu = "Желтопёрый тунец (Ахи)",
            nameEn = "Yellowfin Tuna (Ahi)",
            nameKa = "ყვითელფარფლა თინუსი",
            latinName = "Thunnus albacares",
            iconEmoji = "🐟",
            maxWeightKg = 200.0,
            maxLengthCm = 240,
            oceanRegion = FishBiome.GLOBAL_OCEANIC,
            habitatRu = "Теплые тропические и субтропические воды Тихого, Атлантического и Индийского океанов.",
            habitatEn = "Warm tropical and subtropical waters of Pacific, Atlantic, and Indian Oceans.",
            depthRu = "0 - 100 м",
            bestBaitsRu = "Живая летучая рыба, полоски кальмара, попперы, силиконовые октопусы.",
            bestBaitsEn = "Live flying fish, squid strips, topwater poppers, cedar plugs.",
            tackleSetupRu = "Спиннинг PE 5-8, скоростной мультипликатор, шнур 60-80 lb.",
            tackleSetupEn = "Offshore spinning rod PE 5-8, high speed reel, 60-80lb line.",
            tacticsAndTechniqueRu = "Поиск птичьих базаров над стаями тунца и заброс попперов в центр котла.",
            tacticsAndTechniqueEn = "Spotting bird flocks working over tuna schools and casting topwaters.",
            biteCalendar = listOf(2, 3, 3, 3, 3, 3, 3, 3, 3, 3, 2, 2)
        ),

        // 3. Марлин (Blue / Black Marlin)
        OceanicFish(
            id = "marlin",
            nameRu = "Марлин синий / чёрный (Гладиатор океана)",
            nameEn = "Blue / Black Marlin",
            nameKa = "მარლინი",
            latinName = "Istiompax indica / Makaira nigricans",
            iconEmoji = "🗡️",
            maxWeightKg = 650.0,
            maxLengthCm = 450,
            oceanRegion = FishBiome.GLOBAL_OCEANIC,
            habitatRu = "Тропические и умеренные океанические воды, свалы океанических шельфов и рифов.",
            habitatEn = "Tropical ocean drop-offs, deep sea trenches, near thermal ridges.",
            depthRu = "0 - 100 м",
            bestBaitsRu = "Летящая рыба, бонито, макрель, силиконовые октопусы ярких расцветок.",
            bestBaitsEn = "Ballyhoo, live bonito, skipping lures, plastic skirts and giant plugs.",
            tackleSetupRu = "Океанические удилища 80-130 lb, мультипликаторы Penn International / Shimano Tiagra 80W/130W.",
            tackleSetupEn = "Stand-up / Chair big game rod 80-130lb, roller guides, 80W/130W reels.",
            tacticsAndTechniqueRu = "Троллинг с аутригерами на скорости 7-10 узлов. Эффектные прыжки над водой.",
            tacticsAndTechniqueEn = "Trolling spreads using outriggers. High-flying acrobatic jumps.",
            biteCalendar = listOf(2, 2, 3, 3, 3, 3, 2, 2, 3, 3, 2, 2)
        ),

        // 4. Парусник тихоокеанский (Pacific Sailfish)
        OceanicFish(
            id = "sailfish",
            nameRu = "Парусник индо-тихоокеанский",
            nameEn = "Indo-Pacific Sailfish",
            nameKa = "იალქნოსანი თევზი",
            latinName = "Istiophorus platypterus",
            iconEmoji = "⛵",
            maxWeightKg = 100.0,
            maxLengthCm = 340,
            oceanRegion = FishBiome.PACIFIC_OCEAN,
            habitatRu = "Тихий и Индийский океаны (Коста-Рика, Панама, Бали, Гавайи, Мексика), береговые каньоны.",
            habitatEn = "Pacific and Indian Oceans (Costa Rica, Panama, Hawaii), coastal canyons.",
            depthRu = "0 - 40 м (быстрейшая рыба, до 110 км/ч)",
            bestBaitsRu = "Свежая сайра, баллиху (Ballyhoo), поверхностные попперы и октопусы.",
            bestBaitsEn = "Rigged ballyhoo, live goggle-eyes, surface teasers and plastic skirts.",
            tackleSetupRu = "Морской спиннинг 30-50 lb, катушка 8000-10000, шнур PE #4-#6 и моно-лидер 80-100 lb.",
            tackleSetupEn = "Medium offshore tackle 30-50lb, high-speed reel, 80-100lb leader.",
            tacticsAndTechniqueRu = "Троллинг с тизерами. Дать рыбе заглотнуть приманку 3-5 секунд после атаки.",
            tacticsAndTechniqueEn = "Drop back bait for 3-5 seconds after bill strikes before setting hook.",
            biteCalendar = listOf(2, 3, 3, 3, 3, 3, 2, 2, 3, 3, 3, 2)
        ),

        // 5. Меч-рыба (Swordfish)
        OceanicFish(
            id = "swordfish",
            nameRu = "Меч-рыба (Глубоководный меченосец)",
            nameEn = "Broadbill Swordfish",
            nameKa = "ხმალთევზა",
            latinName = "Xiphias gladius",
            iconEmoji = "🗡️",
            maxWeightKg = 500.0,
            maxLengthCm = 450,
            oceanRegion = FishBiome.GLOBAL_OCEANIC,
            habitatRu = "Все океаны мира, днём держится на глубинах до 600 м, ночью поднимается к поверхности.",
            habitatEn = "All world oceans, deep daytime depths (200-600m), surface feeding at night.",
            depthRu = "10 - 600 м",
            bestBaitsRu = "Крупный светящийся кальмар, свежая скумбрия со световым индикатором (Strobe light).",
            bestBaitsEn = "Large whole squid with underwater flashing LED strobe lights.",
            tackleSetupRu = "Глубоководный бланки 80-100 lb с электрокатушкой или мощным мультипликатором.",
            tackleSetupEn = "Deep drop electric or heavy manual reel, 80-100lb braid with 200lb leader.",
            tacticsAndTechniqueRu = "Глубоководный дрифт с подсветкой и грузом 1-2 кг вдоль подводных каньонов.",
            tacticsAndTechniqueEn = "Deep daytime dropping or nighttime drifting along canyon edges.",
            biteCalendar = listOf(2, 2, 3, 3, 3, 3, 3, 3, 3, 2, 2, 2)
        ),

        // 6. Корифена / Махи-Махи (Mahi Mahi)
        OceanicFish(
            id = "mahi_mahi",
            nameRu = "Дорадо (Махи-Махи / Золотистая корифена)",
            nameEn = "Mahi-Mahi / Dorado (Dolphinfish)",
            nameKa = "დორადო (მაჰი-მაჰი)",
            latinName = "Coryphaena hippurus",
            iconEmoji = "🐬",
            maxWeightKg = 40.0,
            maxLengthCm = 200,
            oceanRegion = FishBiome.GLOBAL_OCEANIC,
            habitatRu = "Теплые океанические воды, плавающие водоросли саргассум и океанские буи.",
            habitatEn = "Warm tropical seas around floating weedlines, debris and FAD buoys.",
            depthRu = "0 - 30 м",
            bestBaitsRu = "Попперы, поверхностные волкеры, небольшие октопусы, мелкий кальмар.",
            bestBaitsEn = "Topwater poppers, diving plugs, squid strips and rigged ballyhoo.",
            tackleSetupRu = "Морской спиннинг 2.4-2.7м (тест 20-60 г), катушка 4000-6000, шнур PE #2.5-#3.",
            tackleSetupEn = "Offshore spinning rod 20-60g, 5000 size reel, 40lb leader.",
            tacticsAndTechniqueRu = "Облов плавающих объектов и водорослей. Яркие прыжки и стремительные рывки.",
            tacticsAndTechniqueEn = "Cast poppers near weedlines. Rapid twitching triggers explosive strikes.",
            biteCalendar = listOf(2, 3, 3, 3, 3, 3, 2, 2, 3, 3, 2, 2)
        ),

        // 7. Ваху (Wahoo)
        OceanicFish(
            id = "wahoo",
            nameRu = "Ваху (Тихоокеанская королевская макрель)",
            nameEn = "Wahoo / Ono",
            nameKa = "ვაჰუ",
            latinName = "Acanthocybium solandri",
            iconEmoji = "🦈",
            maxWeightKg = 83.0,
            maxLengthCm = 250,
            oceanRegion = FishBiome.GLOBAL_OCEANIC,
            habitatRu = "Тропические и субтропические открытые океанические воды, края шельфов и подводные банки.",
            habitatEn = "Offshore drop-offs, pinnacles and sea mounts in tropical oceans.",
            depthRu = "5 - 50 м",
            bestBaitsRu = "Тяжелые троллинговые джиги (Braid Marauder, Yo-Zuri Bonita), скоростные воблеры с металлическим поводком.",
            bestBaitsEn = "High speed trolling lures (Marauders, deep divers) with multistrand wire leader.",
            tackleSetupRu = "Скоростной троллинговый комплект 50 lb, стальной поводок 7-strand wire 90-130 lb.",
            tackleSetupEn = "High speed trolling rod, 50W reel, wire cable leader to prevent cutoffs.",
            tacticsAndTechniqueRu = "Сверхскоростной троллинг на скорости 12-18 узлов. Скорость атаки ваху достигает 80 км/ч.",
            tacticsAndTechniqueEn = "High-speed trolling at 14-18 knots. First run tears off hundreds of meters of line.",
            biteCalendar = listOf(2, 2, 3, 3, 3, 3, 3, 3, 3, 3, 2, 2)
        ),

        // 8. Лакедра / Желтохвост (Yellowtail Kingfish)
        OceanicFish(
            id = "yellowtail_kingfish",
            nameRu = "Лакедра желтохвостая (Японский желтохвост)",
            nameEn = "Japanese Amberjack / Yellowtail",
            nameKa = "იაპონური ლაკედრა",
            latinName = "Seriola quinqueradiata",
            iconEmoji = "🐟",
            maxWeightKg = 40.0,
            maxLengthCm = 150,
            oceanRegion = FishBiome.PACIFIC_OCEAN,
            habitatRu = "Тихий океан, Японское море, Приморье, Сахалин, побережье Японии и Калифорнии.",
            habitatEn = "Northwest & East Pacific, Sea of Japan, deep coastal reefs and currents.",
            depthRu = "5 - 100 м",
            bestBaitsRu = "Металлические джиги 100-250г для вертикального джиггинга, плавающие стикбейты, пилькеры.",
            bestBaitsEn = "Vertical metal jigs 100-250g, casting stickbaits, live mackerel.",
            tackleSetupRu = "Удилище для вертикального джиггинга PE 3-5, катушка 8000 с передаткой 5.7:1, шнур PE #4.",
            tackleSetupEn = "Vertical jigging rod PE 3-5, 8000 spinning reel, PE 4 braid.",
            tacticsAndTechniqueRu = "Агрессивный высокоскоростной джиггинг («High-pitch jerk») от дна к поверхности.",
            tacticsAndTechniqueEn = "High-speed mechanical jigging retrieves triggering reactive strikes.",
            biteCalendar = listOf(0, 0, 1, 2, 3, 3, 3, 3, 3, 2, 1, 0)
        ),

        // 9. Тихоокеанский палтус (Pacific Halibut)
        OceanicFish(
            id = "pacific_halibut",
            nameRu = "Тихоокеанский белокорый палтус (Аляска & Камчатка)",
            nameEn = "Pacific Halibut",
            nameKa = "წყნარი ოკეანის ჰალიბუტი",
            latinName = "Hippoglossus stenolepis",
            iconEmoji = "🥞",
            maxWeightKg = 230.0,
            maxLengthCm = 270,
            oceanRegion = FishBiome.PACIFIC_OCEAN,
            habitatRu = "Северная часть Тихого океана, Охотское и Берингово моря, побережье Камчатки и Аляски.",
            habitatEn = "North Pacific, Bering Sea, Kamchatka, Gulf of Alaska on gravel/sandy shelves.",
            depthRu = "30 - 300 м",
            bestBaitsRu = "Тяжелые виброхвосты 300-600г, целая горбуша или сельдь на донной оснастке с круговым крючком (Circle hook).",
            bestBaitsEn = "Giant lead-head shads 400-600g, whole pink salmon or herring on circle hooks.",
            tackleSetupRu = "Лодочный бланк 30-50 lb, мультипликатор со счетчиком лески, шнур 0.35-0.45 мм.",
            tackleSetupEn = "50lb boat rod, lever drag multiplier, 80lb braid line.",
            tacticsAndTechniqueRu = "Медленная игра тяжелой приманкой у дна с паузами.",
            tacticsAndTechniqueEn = "Bottom bouncing heavy jigs with long flutter pauses.",
            biteCalendar = listOf(1, 1, 2, 3, 3, 3, 3, 3, 3, 2, 1, 1)
        ),

        // 10. Чавыча (Chinook / King Salmon)
        OceanicFish(
            id = "chinook_salmon",
            nameRu = "Чавыча (Королевский тихоокеанский лосось)",
            nameEn = "Chinook Salmon (King Salmon)",
            nameKa = "ჩავიჩა (სამეფო ორაგული)",
            latinName = "Oncorhynchus tshawytscha",
            iconEmoji = "🍣",
            maxWeightKg = 60.0,
            maxLengthCm = 150,
            oceanRegion = FishBiome.PACIFIC_OCEAN,
            habitatRu = "Северный Тихий океан, реки Камчатки, Сахалина, Аляски, Британской Колумбии.",
            habitatEn = "North Pacific coastal waters and powerful pristine rivers of Kamchatka and Alaska.",
            depthRu = "2 - 50 м",
            bestBaitsRu = "Тяжелые вращающиеся блесны №5-6 (Blue Fox Vibrax), колеблющиеся блесны (Tasmanian Devil, Kuusamo Professor), воблеры.",
            bestBaitsEn = "Heavy spinners #5-#6, salmon spoons 25-45g, deep diving plugs.",
            tackleSetupRu = "Мощный лососевый спиннинг 2.7-3.0м (тест 15-50г), катушка 4000-5000 с надежным тормозом, шнур PE #2.5.",
            tackleSetupEn = "Heavy salmon spinning rod, 4000/5000 reel, PE 2.5 braid.",
            tacticsAndTechniqueRu = "Проводка тяжелой блесны у самого дна на мощной струе реки.",
            tacticsAndTechniqueEn = "Deep bottom swing presentation in strong river currents.",
            biteCalendar = listOf(0, 0, 1, 2, 3, 3, 3, 2, 1, 0, 0, 0)
        ),

        // 11. Кижуч (Coho Salmon)
        OceanicFish(
            id = "coho_salmon",
            nameRu = "Кижуч (Серебряный тихоокеанский лосось)",
            nameEn = "Coho Salmon (Silver Salmon)",
            nameKa = "კიჟუჩი (ვერცხლისფერი ორაგული)",
            latinName = "Oncorhynchus kisutch",
            iconEmoji = "🍣",
            maxWeightKg = 15.0,
            maxLengthCm = 100,
            oceanRegion = FishBiome.PACIFIC_OCEAN,
            habitatRu = "Побережье Камчатки, Охотское море, Чукотка, реки Северной Америки.",
            habitatEn = "Kamchatka, Sea of Okhotsk, Alaska rivers and bays.",
            depthRu = "1 - 20 м",
            bestBaitsRu = "Ярко-розовые и оранжевые блесны, воблеры-минноу, нахлыстовые стримеры (Pollywog).",
            bestBaitsEn = "Hot pink/chartreuse spinners, topwater poppers, streamer flies.",
            tackleSetupRu = "Спиннинг Medium-Heavy 2.4-2.7м (тест 10-30г), шнур PE #1.5-#2.0.",
            tackleSetupEn = "Medium spinning rod 10-30g, 3000-4000 reel, PE 1.5 braid.",
            tacticsAndTechniqueRu = "Активная твичинговая анимация воблеров и поверхностная ловля на топвотеры.",
            tacticsAndTechniqueEn = "Aggressive surface popping and twitching minnow lures.",
            biteCalendar = listOf(0, 0, 0, 0, 1, 2, 3, 3, 3, 2, 0, 0)
        ),

        // 12. Рыба-петух / Роостерфиш (Roosterfish)
        OceanicFish(
            id = "roosterfish",
            nameRu = "Рыба-петух (Роостерфиш / Гребнепёрый)",
            nameEn = "Roosterfish (Pez Gallo)",
            nameKa = "მამალა თევზი (როსტერფიში)",
            latinName = "Nematistius pectoralis",
            iconEmoji = "🐓",
            maxWeightKg = 50.0,
            maxLengthCm = 160,
            oceanRegion = FishBiome.PACIFIC_OCEAN,
            habitatRu = "Восточная часть Тихого океана от Калифорнийского залива до Перу, прибойная пляжная зона.",
            habitatEn = "Eastern Pacific surf beaches and coastal drop-offs from Baja to Costa Rica.",
            depthRu = "0 - 15 м (ловля прямо с песчаного берега в прибое)",
            bestBaitsRu = "Поверхностные скиппинг-приманки (Roberts Ranger), попперы, живая сардина.",
            bestBaitsEn = "Surface skipping plugs (Ranger), pencil poppers, live mullet.",
            tackleSetupRu = "Дальнобойный серфовый спиннинг 3.0-3.6м (тест 30-100г), сверхскоростная катушка 6000+.",
            tackleSetupEn = "Long-distance surf casting rod 10-11ft, high-speed reel (6.2:1+).",
            tacticsAndTechniqueRu = "Сверхбыстрая проводка приманки прямо по гребням прибойных волн. При атаке петух расправляет спинной гребень.",
            tacticsAndTechniqueEn = "Burn surface plugs across breaking surf waves. High adrenaline sight fishing.",
            biteCalendar = listOf(2, 3, 3, 3, 3, 3, 3, 3, 3, 3, 2, 2)
        ),

        // 13. Гигантский каранкс (Giant Trevally)
        OceanicFish(
            id = "giant_trevally",
            nameRu = "Гигантский Каранкс (GT / Рифовый монстр)",
            nameEn = "Giant Trevally (GT)",
            nameKa = "გიგანტური ტრევალი (GT)",
            latinName = "Caranx ignobilis",
            iconEmoji = "🥊",
            maxWeightKg = 80.0,
            maxLengthCm = 170,
            oceanRegion = FishBiome.PACIFIC_OCEAN,
            habitatRu = "Коралловые атоллы, рифовые стены, буруны Тихого и Индийского океанов.",
            habitatEn = "Coral atolls, breaking waves, reef edges in Indo-Pacific oceans.",
            depthRu = "1 - 80 м",
            bestBaitsRu = "Тяжелые деревянные попперы 120-200 г, крупные плавающие стикбейты.",
            bestBaitsEn = "Heavy wooden poppers 120-200g, oversized stickbaits.",
            tackleSetupRu = "Бланк GT Popping PE 8-10, катушка 14000-18000 (фрикцион 20+ кг), лидер 150-170 lb.",
            tackleSetupEn = "GT Popping rod PE 8-10, 14000/18000 reel, 150lb shockleader.",
            tacticsAndTechniqueRu = "Громкие всплески поппером в зону прибоя. Затянуть тормоз намертво, чтобы не пустить рыбу в кораллы.",
            tacticsAndTechniqueEn = "Loud topwater popping along reef edges. Max drag immediately.",
            biteCalendar = listOf(3, 3, 3, 3, 2, 2, 2, 2, 3, 3, 3, 3)
        ),

        // 14. Атлантическая треска (Atlantic Cod)
        OceanicFish(
            id = "cod",
            nameRu = "Атлантическая треска (Баренцево море & Норвегия)",
            nameEn = "Atlantic Cod",
            nameKa = "ატლანტიკური ვირთევზა",
            latinName = "Gadus morhua",
            iconEmoji = "🐟",
            maxWeightKg = 40.0,
            maxLengthCm = 150,
            oceanRegion = FishBiome.ATLANTIC_OCEAN,
            habitatRu = "Северная Атлантика, Баренцево, Норвежское и Северное моря, подводные банки.",
            habitatEn = "Cold Atlantic waters, deep banks and gravel reefs.",
            depthRu = "20 - 200 м",
            bestBaitsRu = "Тяжелые пилькеры 100-400 г, силиконовые октопусы («перчики») на гирлянде.",
            bestBaitsEn = "Heavy pilkers 100-400g with flutter action and gummi-makk teaser rigs.",
            tackleSetupRu = "Морской спиннинг для пилькеров 2.1-2.4м (тест 100-300 г), шнур PE #3-#4.",
            tackleSetupEn = "Pilker boat rod 100-300g, multiplier reel with braided line 0.25-0.30mm.",
            tacticsAndTechniqueRu = "Вертикальные взмахи у дна с плавным планированием приманки.",
            tacticsAndTechniqueEn = "Vertical jigging 1-2 meters above seafloor.",
            biteCalendar = listOf(3, 3, 3, 2, 2, 2, 2, 2, 2, 3, 3, 3)
        ),

        // 15. Тарпон атлантический (Silver King)
        OceanicFish(
            id = "tarpon",
            nameRu = "Тарпон атлантический (Серебряный король)",
            nameEn = "Atlantic Tarpon (Silver King)",
            nameKa = "ატლანტიკური ტარპონი",
            latinName = "Megalops atlanticus",
            iconEmoji = "👑",
            maxWeightKg = 130.0,
            maxLengthCm = 250,
            oceanRegion = FishBiome.ATLANTIC_OCEAN,
            habitatRu = "Атлантика, Флорида, Карибский бассейн, мангровые каналы и эстуарии.",
            habitatEn = "Coastal bays, mangrove lagoons, river mouths of Florida and Caribbean.",
            depthRu = "1 - 30 м",
            bestBaitsRu = "Живой краб, кефаль, крупные виброхвосты, нахлыстовые стримеры.",
            bestBaitsEn = "Live crabs, mullet, soft jerkbaits and heavy fly streamers.",
            tackleSetupRu = "Тяжелый спиннинг 2.4-2.7м, катушка со сверхмощным тормозом, поводок 60-80 lb.",
            tackleSetupEn = "Heavy spinning rod, 60-80lb fluorocarbon leader.",
            tacticsAndTechniqueRu = "Опускать вершинку удилища при каждом прыжке («поклон королю»).",
            tacticsAndTechniqueEn = "'Bow to the king' on every leap to prevent thrown hooks.",
            biteCalendar = listOf(1, 2, 3, 3, 3, 3, 3, 3, 2, 2, 1, 1)
        ),

        // 16. Сибас европейский (European Seabass / Lavrak)
        OceanicFish(
            id = "seabass",
            nameRu = "Сибас европейский (Лаврак / Морской волк)",
            nameEn = "European Seabass / Branzino",
            nameKa = "ევროპული სიბასი (ლავრაკი)",
            latinName = "Dicentrarchus labrax",
            iconEmoji = "🐟",
            maxWeightKg = 12.0,
            maxLengthCm = 100,
            oceanRegion = FishBiome.ATLANTIC_OCEAN,
            habitatRu = "Атлантическое побережье Европы, Средиземное и Черное моря, прибрежные скалы и прибой.",
            habitatEn = "Atlantic coast of Europe, Mediterranean Sea, rocky surf zones.",
            depthRu = "0.5 - 15 м",
            bestBaitsRu = "Узкие воблеры-минноу 110-140 мм, топвотеры (Feed Popper, Patchinko), силиконовые угри (Black Minnow).",
            bestBaitsEn = "Slim minnow plugs (110-140mm), walk-the-dog topwaters, soft sand eels.",
            tackleSetupRu = "Спиннинг Fast строй 2.7-3.0м (тест 7-35г), шнур PE #1.0-#1.2, флюорокарбон 0.28-0.35 мм.",
            tackleSetupEn = "Seabass rod 9-10ft 7-35g, 3000-4000 reel, PE 1.2 braid.",
            tacticsAndTechniqueRu = "Ловля в белой пене прибойной волны вокруг прибрежных скал и волнорезов.",
            tacticsAndTechniqueEn = "Casting into white foamy surf wash around rocky reefs.",
            biteCalendar = listOf(1, 1, 2, 3, 3, 3, 3, 3, 3, 3, 2, 1)
        ),

        // 17. Дорада / Золотистый спар (Gilthead Seabream)
        OceanicFish(
            id = "gilthead_seabream",
            nameRu = "Дорада (Золотистый спар / Аурата)",
            nameEn = "Gilthead Seabream (Orata)",
            nameKa = "ზღვის კაპარჭინა (დორადა)",
            latinName = "Sparus aurata",
            iconEmoji = "🐠",
            maxWeightKg = 10.0,
            maxLengthCm = 70,
            oceanRegion = FishBiome.ATLANTIC_OCEAN,
            habitatRu = "Средиземное море, Атлантика, песчано-галечные бухты и скальные гряды.",
            habitatEn = "Mediterranean and Eastern Atlantic sandy bays and rocky points.",
            depthRu = "1 - 30 м",
            bestBaitsRu = "Морской червь биби (Bibi), ракушки, крабики, кусочки кальмара.",
            bestBaitsEn = "Marine worms (Bibi, Americano), whole green crabs, razor clams.",
            tackleSetupRu = "Серфовое или фидерное удилище 3.9-4.2м, чувствительная вершинка, флюорокарбон 0.22-0.28 мм.",
            tackleSetupEn = "Beach ledgering / surf rod 13ft, sensitive tip, fluoro leader.",
            tacticsAndTechniqueRu = "Донная ловля с предельно осторожной подачей. Спар дробит ракушки мощными челюстями.",
            tacticsAndTechniqueEn = "Bottom fishing with sliding sinker rig. Fish crushes shells with molar teeth.",
            biteCalendar = listOf(0, 1, 2, 3, 3, 3, 3, 3, 3, 2, 1, 0)
        ),

        // 18. Красный снеппер (Red Snapper)
        OceanicFish(
            id = "red_snapper",
            nameRu = "Красный снеппер (Мексиканский залив & Атлантика)",
            nameEn = "Northern Red Snapper",
            nameKa = "წითელი სნეპერი",
            latinName = "Lutjanus campechanus",
            iconEmoji = "🐠",
            maxWeightKg = 25.0,
            maxLengthCm = 100,
            oceanRegion = FishBiome.ATLANTIC_OCEAN,
            habitatRu = "Мексиканский залив, Атлантический шельф, искусственные рифы и нефтяные платформы.",
            habitatEn = "Gulf of Mexico and Atlantic artificial reefs, shipwrecks, oil rigs.",
            depthRu = "10 - 100 м",
            bestBaitsRu = "Целый кальмар, живая сардина, сигар-миноу, медленные джиги (Slow Pitch Jigs).",
            bestBaitsEn = "Whole squid, live cigar minnows, slow pitch metal jigs.",
            tackleSetupRu = "Донный спиннинг 30-50 lb, катушка со шнуром 50-65 lb и поводком 60-80 lb.",
            tackleSetupEn = "Bottom fishing rod 30-50lb, 50-65lb braid with 80lb fluoro leader.",
            tacticsAndTechniqueRu = "Опускание приманки прямо в структуру рифа или опоры платформ.",
            tacticsAndTechniqueEn = "Dropping baits right near structure. Fast pump retrieve away from snaggy bottom.",
            biteCalendar = listOf(2, 2, 3, 3, 3, 3, 3, 3, 3, 2, 2, 2)
        ),

        // 19. Большая барракуда (Great Barracuda)
        OceanicFish(
            id = "barracuda",
            nameRu = "Большая Барракуда (Морская щука)",
            nameEn = "Great Barracuda",
            nameKa = "ბარაკუდა",
            latinName = "Sphyraena barracuda",
            iconEmoji = "🦈",
            maxWeightKg = 45.0,
            maxLengthCm = 200,
            oceanRegion = FishBiome.GLOBAL_OCEANIC,
            habitatRu = "Коралловые рифы, мангровые заросли, прибрежные мысы и затонувшие корабли.",
            habitatEn = "Coral reefs, shipwrecks, drop-offs in tropical oceans.",
            depthRu = "0 - 50 м",
            bestBaitsRu = "Длинные узкие воблеры-минноу 140-180 мм, блесны, полоски кальмара.",
            bestBaitsEn = "Long minnow plugs, needle lures, tube lures and fresh fish strips.",
            tackleSetupRu = "Спиннинг Heavy (15-50г), катушка 4000, **стальной или титановый поводок**.",
            tackleSetupEn = "Heavy casting rod, 4000 reel, wire leader (crucial due to razor teeth).",
            tacticsAndTechniqueRu = "Сверхбыстрая агрессивная проводка приманки у поверхности.",
            tacticsAndTechniqueEn = "High-speed surface retrieve. Strike is instantaneous.",
            biteCalendar = listOf(2, 2, 3, 3, 3, 3, 3, 3, 3, 3, 2, 2),
            isDangerous = true,
            dangerWarningRu = "⚠️ Кинжальные острые зубы! Не берите голыми руками."
        ),

        // 20. Акула Мако (Shortfin Mako Shark)
        OceanicFish(
            id = "mako_shark",
            nameRu = "Акула Мако (Самая быстрая акула океана)",
            nameEn = "Shortfin Mako Shark",
            nameKa = "მაკო ზვიგენი",
            latinName = "Isurus oxyrinchus",
            iconEmoji = "🦈",
            maxWeightKg = 570.0,
            maxLengthCm = 400,
            oceanRegion = FishBiome.GLOBAL_OCEANIC,
            habitatRu = "Пелагические зоны умеренных и тропических океанов по всему миру.",
            habitatEn = "Pelagic offshore waters worldwide across Pacific and Atlantic.",
            depthRu = "0 - 150 м (развивает скорость до 75 км/ч и прыгает на 6 м в воздух)",
            bestBaitsRu = "Целый свежий тунец, крупная скумбрия, сильный рыбий след (чамминг).",
            bestBaitsEn = "Whole bluefish, tuna chunk, fresh mackerel on heavy chum trail.",
            tackleSetupRu = "Снасть Big Game 80-130 lb, стальной многожильный трос 400-500 lb, крючок 12/0.",
            tackleSetupEn = "Big Game rod 80-130lb, 400lb stainless steel cable leader.",
            tacticsAndTechniqueRu = "Дрифтинг с прикормочным следом. Невероятные прыжки-сальто над водой.",
            tacticsAndTechniqueEn = "Drifting in chum slick. Spectacular high-altitude aerial backflips.",
            biteCalendar = listOf(2, 2, 3, 3, 3, 3, 3, 3, 3, 2, 2, 2),
            isDangerous = true,
            dangerWarningRu = "⚠️ Опасный океанический суперхищник! Требует профессиональной команды катера."
        )
    )
}
