package com.example.util

import com.example.data.model.BlackSeaFish
import com.example.data.model.BlackSeaFishDatabase
import com.example.data.model.DailyForecastDay
import com.example.data.model.FreshwaterFish
import com.example.data.model.FreshwaterFishDatabase
import java.util.Calendar
import java.util.Locale

data class FishingDayPlan(
    val dayIndex: Int,
    val dateIso: String,
    val dayLabel: String,
    val dayOfWeek: String,
    val fullDateLabel: String,
    val biteScore: Int, // Combined 0..100
    val marineBiteScore: Int, // 0..100
    val freshwaterBiteScore: Int, // 0..100
    val biteVerdictRu: String,
    val biteVerdictEn: String,
    val biteVerdictKa: String,
    val waveHeightMeters: Double,
    val windSpeedKmH: Double,
    val tempC: Double,
    val weatherDescription: String,
    val isIdealDay: Boolean,
    val recommendedFish: List<RecommendedFishTarget>,
    val recommendedFreshwaterFish: List<RecommendedFreshwaterTarget> = emptyList()
) {
    fun getVerdict(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> biteVerdictRu
        AppLanguage.ENGLISH -> biteVerdictEn
        AppLanguage.GEORGIAN -> biteVerdictKa
    }
}

data class RecommendedFishTarget(
    val fish: BlackSeaFish,
    val priorityScore: Int, // 0..100
    val bestHoursRu: String,
    val bestHoursEn: String,
    val bestHoursKa: String,
    val recommendedRodRu: String,
    val recommendedRodEn: String,
    val recommendedRodKa: String,
    val tackleAndRigRu: String,
    val tackleAndRigEn: String,
    val tackleAndRigKa: String,
    val bestBaitsRu: String,
    val bestBaitsEn: String,
    val bestBaitsKa: String,
    val tacticalTipRu: String,
    val tacticalTipEn: String,
    val tacticalTipKa: String
) {
    fun getBestHours(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> bestHoursRu
        AppLanguage.ENGLISH -> bestHoursEn
        AppLanguage.GEORGIAN -> bestHoursKa
    }

    fun getRecommendedRod(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> recommendedRodRu
        AppLanguage.ENGLISH -> recommendedRodEn
        AppLanguage.GEORGIAN -> recommendedRodKa
    }

    fun getTackleAndRig(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> tackleAndRigRu
        AppLanguage.ENGLISH -> tackleAndRigEn
        AppLanguage.GEORGIAN -> tackleAndRigKa
    }

    fun getBestBaits(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> bestBaitsRu
        AppLanguage.ENGLISH -> bestBaitsEn
        AppLanguage.GEORGIAN -> bestBaitsKa
    }

    fun getTacticalTip(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> tacticalTipRu
        AppLanguage.ENGLISH -> tacticalTipEn
        AppLanguage.GEORGIAN -> tacticalTipKa
    }
}

data class RecommendedFreshwaterTarget(
    val fish: FreshwaterFish,
    val priorityScore: Int, // 0..100
    val waterTypeLabelRu: String,
    val bestHoursRu: String,
    val bestHoursEn: String,
    val bestHoursKa: String,
    val recommendedRodRu: String,
    val recommendedRodEn: String,
    val recommendedRodKa: String,
    val tackleAndRigRu: String,
    val tackleAndRigEn: String,
    val tackleAndRigKa: String,
    val bestBaitsRu: String,
    val bestBaitsEn: String,
    val bestBaitsKa: String,
    val tacticalTipRu: String,
    val tacticalTipEn: String,
    val tacticalTipKa: String
) {
    fun getBestHours(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> bestHoursRu
        AppLanguage.ENGLISH -> bestHoursEn
        AppLanguage.GEORGIAN -> bestHoursKa
    }

    fun getRecommendedRod(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> recommendedRodRu
        AppLanguage.ENGLISH -> recommendedRodEn
        AppLanguage.GEORGIAN -> recommendedRodKa
    }

    fun getTackleAndRig(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> tackleAndRigRu
        AppLanguage.ENGLISH -> tackleAndRigEn
        AppLanguage.GEORGIAN -> tackleAndRigKa
    }

    fun getBestBaits(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> bestBaitsRu
        AppLanguage.ENGLISH -> bestBaitsEn
        AppLanguage.GEORGIAN -> bestBaitsKa
    }

    fun getTacticalTip(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> tacticalTipRu
        AppLanguage.ENGLISH -> tacticalTipEn
        AppLanguage.GEORGIAN -> tacticalTipKa
    }
}

object FishingForecastEngine {

    /**
     * Generate detailed 10-day fishing plans for each day in daily forecast
     * combining both Marine and Freshwater (Rivers & Lakes) species
     */
    fun calculate10DayFishingPlans(
        dailyForecast: List<DailyForecastDay>,
        lang: AppLanguage = AppLanguage.RUSSIAN
    ): List<FishingDayPlan> {
        if (dailyForecast.isEmpty()) {
            return emptyList()
        }

        val currentMonth = Calendar.getInstance().get(Calendar.MONTH) // 0..11

        return dailyForecast.map { day ->
            val wave = day.waveHeightMaxMeters ?: 0.5
            val wind = day.windSpeedMaxKmH
            val temp = day.tempAvgC
            val precipProb = day.precipitationProbabilityPercent
            val precipMm = day.precipitationSumMm

            // 1. Marine bite score
            var marineScore = 75
            when {
                wave in 0.2..0.6 -> marineScore += 18
                wave in 0.6..0.9 -> marineScore += 5
                wave in 0.9..1.3 -> marineScore -= 20
                wave > 1.3 -> marineScore -= 45
                wave < 0.2 -> marineScore += 10
            }
            when {
                wind < 15.0 -> marineScore += 10
                wind in 15.0..25.0 -> marineScore += 0
                wind in 25.0..35.0 -> marineScore -= 18
                wind > 35.0 -> marineScore -= 40
            }
            when {
                precipMm > 8.0 || precipProb > 80 -> marineScore -= 25
                precipMm in 2.0..8.0 -> marineScore -= 10
                precipMm < 1.0 && precipProb < 30 -> marineScore += 5
            }
            marineScore = marineScore.coerceIn(10, 98)

            // 2. Freshwater (Rivers & Lakes) bite score
            // Freshwater fish are less affected by sea waves, but sensitive to wind, temperature, and light rain/cloud cover (cloudy days with mild ripple are prime for Pike/Zander/Perch!)
            var freshScore = 72
            when {
                temp in 14.0..24.0 -> freshScore += 16
                temp in 8.0..14.0 || temp in 24.0..29.0 -> freshScore += 6
                temp < 5.0 || temp > 32.0 -> freshScore -= 15
            }
            when {
                wind in 5.0..18.0 -> freshScore += 12 // Gentle ripple is best for river & lake predators/carp
                wind < 5.0 -> freshScore += 5
                wind in 18.0..30.0 -> freshScore -= 8
                wind > 30.0 -> freshScore -= 30
            }
            when {
                precipMm in 0.5..3.0 -> freshScore += 8 // Warm drizzle triggers massive bite for carp and bream
                precipMm > 12.0 -> freshScore -= 25
            }
            freshScore = freshScore.coerceIn(15, 96)

            val overallScore = ((marineScore * 0.5) + (freshScore * 0.5)).toInt().coerceIn(15, 98)

            val (verdictRu, verdictEn, verdictKa) = when {
                overallScore >= 85 -> Triple(
                    "⭐ Отличный клёв на море и озёрах",
                    "⭐ Excellent Bite on Sea & Lakes",
                    "⭐ შესანიშნავი კენკვა ზღვასა და ტბებზე"
                )
                overallScore >= 70 -> Triple(
                    "🎣 Благоприятные условия (активный клёв)",
                    "🎣 Good Conditions (Active bite)",
                    "🎣 კარგი პირობები (აქტიური კენკვა)"
                )
                overallScore >= 50 -> Triple(
                    "⚠️ Умеренный клёв (следите за ветром)",
                    "⚠️ Moderate Bite (Watch the wind)",
                    "⚠️ ზომიერი კენკვა"
                )
                else -> Triple(
                    "🚫 Неблагоприятно (сильный ветер/шторм)",
                    "🚫 Poor Conditions (Stormy/High wind)",
                    "🚫 არახელსაყრელი"
                )
            }

            val marineTargets = selectRecommendedFishForDay(wave, wind, temp, day.dayIndex)
            val freshwaterTargets = selectRecommendedFreshwaterForDay(temp, wind, precipMm, currentMonth)

            FishingDayPlan(
                dayIndex = day.dayIndex,
                dateIso = day.dateIso,
                dayLabel = day.dayLabelRu,
                dayOfWeek = day.dayOfWeekRu,
                fullDateLabel = day.fullDateRu,
                biteScore = overallScore,
                marineBiteScore = marineScore,
                freshwaterBiteScore = freshScore,
                biteVerdictRu = verdictRu,
                biteVerdictEn = verdictEn,
                biteVerdictKa = verdictKa,
                waveHeightMeters = wave,
                windSpeedKmH = wind,
                tempC = temp,
                weatherDescription = day.weatherDescriptionRu,
                isIdealDay = overallScore >= 80,
                recommendedFish = marineTargets,
                recommendedFreshwaterFish = freshwaterTargets
            )
        }
    }

    /**
     * Select freshwater river/lake fish targets based on weather
     */
    private fun selectRecommendedFreshwaterForDay(
        temperature: Double,
        windSpeed: Double,
        precipitationMm: Double,
        currentMonth: Int
    ): List<RecommendedFreshwaterTarget> {
        val targets = mutableListOf<RecommendedFreshwaterTarget>()
        val fishMap = FreshwaterFishDatabase.allFreshwaterFish.associateBy { it.id }

        // 1. Щука (Pike)
        fishMap["pike"]?.let { fish ->
            val calLevel = fish.biteCalendar.getOrElse(currentMonth) { 2 }
            val score = (75 + calLevel * 7 + if (windSpeed in 8.0..22.0) 8 else 0).coerceIn(60, 96)
            targets.add(
                RecommendedFreshwaterTarget(
                    fish = fish,
                    priorityScore = score,
                    waterTypeLabelRu = "Реки, старицы, озёра и водохранилища",
                    bestHoursRu = fish.bestHoursRu,
                    bestHoursEn = fish.bestHoursEn,
                    bestHoursKa = fish.bestHoursKa,
                    recommendedRodRu = "Спиннинг Fast 2.1-2.4м (тест 7-28г) + катушка 2500-3000 + титановый поводок 20 см",
                    recommendedRodEn = "Fast spinning rod 2.1-2.4m (7-28g) with 20cm titanium leader",
                    recommendedRodKa = "სპინინგი 2.1-2.4მ (7-28გ) ტიტანის სადავით",
                    tackleAndRigRu = "Плетеный шнур PE #1.0-#1.2, застежка Decoy Round Snap, титановый поводок 0.35мм",
                    tackleAndRigEn = "Braided line PE #1.0, titanium trace leader",
                    tackleAndRigKa = "წნული ძაფი PE #1.0, ტიტანის სადავე",
                    bestBaitsRu = "Воблеры Minnow 110-130мм (твичинг), силиконовые виброхвосты 4-5\" на джиге 10-16г, колеблющиеся блесны (Atom, Kuusamo)",
                    bestBaitsEn = "Minnow jerkbaits 110-130mm, 4-5\" soft paddle tails, spoons",
                    bestBaitsKa = "ვობლერი 110-130მმ, სილიკონი 4-5 ინჩი, ბრჭყვიალა",
                    tacticalTipRu = "Облавливайте границу камыша и глубоких ям. Делайте паузы до 4-5 секунд при твичинге воблера-суспендера — 80% атак происходят на зависании!",
                    tacticalTipEn = "Work weedlines and drop-offs. Suspend jerkbaits for 3-5 seconds on pauses.",
                    tacticalTipKa = "ჩაატარეთ ლერწმის პირას. გააკეთეთ 3-5 წამიანი პაუზები."
                )
            )
        }

        // 2. Судак (Zander)
        fishMap["zander"]?.let { fish ->
            val score = (78 + if (temperature in 10.0..22.0) 10 else 0).coerceIn(60, 95)
            targets.add(
                RecommendedFreshwaterTarget(
                    fish = fish,
                    priorityScore = score,
                    waterTypeLabelRu = "Глубокие реки с течением, водохранилища (бровки, коряжник)",
                    bestHoursRu = fish.bestHoursRu,
                    bestHoursEn = fish.bestHoursEn,
                    bestHoursKa = fish.bestHoursKa,
                    recommendedRodRu = "Джиговый спиннинг Extra-Fast 2.4-2.7м (тест 10-35г) с высокой сенсорикой",
                    recommendedRodEn = "Jig spinning rod Extra-Fast 2.4-2.7m (10-35g)",
                    recommendedRodKa = "ჯიგის სპინინგი 2.4-2.7მ (10-35გ)",
                    tackleAndRigRu = "Классический джиг или монтаж Джиг-Риг / Токио-Риг с офсетным крючком для коряжника, флюорокарбон 0.35-0.40мм",
                    tackleAndRigEn = "Jig head or Tokyo rig with offset hook, 0.35mm fluoro leader",
                    tackleAndRigKa = "ჯიგის მონტაჟი ოფსეტური ნემსკავით, ფლუოროკარბონი 0.35მმ",
                    bestBaitsRu = "Узкие виброхвосты (Keitech Easy Shiner 3.5-4.5\", Sawamura), слаги и поролоновые рыбки на шарнирном грузиле",
                    bestBaitsEn = "Slim paddle tails 3.5-4.5\", soft worms and foam fish lures",
                    bestBaitsKa = "ვიბროკუდი 3.5-4.5 ინჩი, ქაფის თევზები",
                    tacticalTipRu = "Ступенчатая классическая проводка: 2 быстрых оборота катушки — падение 1.5-2 секунды. Поклевка ощущается как резкий звонкий «удар током».",
                    tacticalTipEn = "2 fast handle turns, 1.5-2 second drop to bottom. Strike instantly on tap.",
                    tacticalTipKa = "2 სწრაფი დატრიალება, 1.5-2 წამიანი ვარდნა ფსკერზე."
                )
            )
        }

        // 3. Карп и Сазан (Carp & Wild Sazan)
        fishMap["carp"]?.let { fish ->
            val score = (72 + if (temperature >= 16.0) 14 else -10).coerceIn(50, 94)
            targets.add(
                RecommendedFreshwaterTarget(
                    fish = fish,
                    priorityScore = score,
                    waterTypeLabelRu = "Озёра, пруды, заиленные заливы рек",
                    bestHoursRu = fish.bestHoursRu,
                    bestHoursEn = fish.bestHoursEn,
                    bestHoursKa = fish.bestHoursKa,
                    recommendedRodRu = "Карповик 12-13ft (тест 3.5lb) или фидер Heavy 3.9м (тест до 120г) с катушкой 5000+ с байтранером",
                    recommendedRodEn = "Carp rod 12-13ft 3.5lb or Heavy Feeder 3.9m (120g) with baitrunner",
                    recommendedRodKa = "კარპის ანკესი 12-13ft 3.5lb ან მძიმე ფიდერი 3.9მ",
                    tackleAndRigRu = "Монтаж Method Flat или Безопасная клипса (Leadcore 45lb), волосяная оснастка с кованым крючком Gardner/Korda Wide Gape №4-6",
                    tackleAndRigEn = "Method flat feeder or leadcore safety clip with hair rig and #4-6 hook",
                    tackleAndRigKa = "Method Flat მონტაჟი ან უსაფრთხო კლიფსა #4-6 ნემსკავით",
                    bestBaitsRu = "Бойлы вареные 14-18мм (Клубника, Plum, Krill, Squid), сладкая консервированная кукуруза с опарышем, пеллетс 8-12мм",
                    bestBaitsEn = "Boilies 14-18mm (Krill, Sweetcorn, Strawberry), maize, halibut pellets",
                    bestBaitsKa = "ბოილები 14-18მმ (მარწყვი, კრილი), სიმინდი, პელეტსი",
                    tacticalTipRu = "Обязательно закормите точку ловли смесью вареной кукурузы, конопли и пеллетса. При вываживании не зажимайте фрикцион — карп совершает мощные рывки.",
                    tacticalTipEn = "Bait the spot with hemp, corn and crushed boilies. Keep drag loose for big runs.",
                    tacticalTipKa = "დააკორმეთ ადგილი სიმინდით და პელეტსით."
                )
            )
        }

        // 4. Окунь полосатый (Perch)
        fishMap["perch"]?.let { fish ->
            targets.add(
                RecommendedFreshwaterTarget(
                    fish = fish,
                    priorityScore = 90,
                    waterTypeLabelRu = "Все пресноводные водоемы (мосты, коряги, прибрежные отмели)",
                    bestHoursRu = fish.bestHoursRu,
                    bestHoursEn = fish.bestHoursEn,
                    bestHoursKa = fish.bestHoursKa,
                    recommendedRodRu = "Спиннинг Ультралайт 0.5-5г или Лайт 1-7г (длина 2.0-2.2м)",
                    recommendedRodEn = "Ultralight spinning 0.5-5g (2.0-2.2m)",
                    recommendedRodKa = "ულტრალაით სპინინგი 0.5-5გ",
                    tackleAndRigRu = "Отводной поводок (Carolina / Drop-shot) или микроджиг 1.5-3.5г с флюорокарбоном 0.14-0.16мм",
                    tackleAndRigEn = "Drop-shot or microjig 1.5-3.5g with 0.14mm fluoro",
                    tackleAndRigKa = "დროპ-შოტი ან მიკროჯიგი 1.5-3.5გ",
                    bestBaitsRu = "Силиконовые рачки и черви (Crazy Flapper 2\", Javastick, Polaris), вращающиеся блесны Mepps Aglia №1-2, воблеры-кренки",
                    bestBaitsEn = "Soft scented worms & craws 2\", inline spinners #1-2, small crankbaits",
                    bestBaitsKa = "სილიკონის ჭიები 2\", მბრუნავი ბრჭყვიალა #1-2",
                    tacticalTipRu = "Анимация короткими двойными подбросами с паузами 2-3 секунды на дне. Окунь часто атакует приманку стаей.",
                    tacticalTipEn = "Short double pops with 2-3s bottom pauses.",
                    tacticalTipKa = "მოკლე ორმაგი აკვრები 2-3 წამიანი პაუზით."
                )
            )
        }

        // 5. Ручьевая форель (Brown Trout)
        fishMap["brown_trout"]?.let { fish ->
            targets.add(
                RecommendedFreshwaterTarget(
                    fish = fish,
                    priorityScore = 85,
                    waterTypeLabelRu = "Холодные горные реки и ручьи с быстрым течением и порогами",
                    bestHoursRu = fish.bestHoursRu,
                    bestHoursEn = fish.bestHoursEn,
                    bestHoursKa = fish.bestHoursKa,
                    recommendedRodRu = "Стримовый спиннинг (Area/Stream Trout) 1.6-1.9м (тест 1-5г) или нахлыстовое удилище 3-4 класса",
                    recommendedRodEn = "Stream trout spinning 1.6-1.9m (1-5g) or 3-4wt fly rod",
                    recommendedRodKa = "სტრიმის სპინინგი 1.6-1.9მ (1-5გ)",
                    tackleAndRigRu = "Тонкая монолеска 0.14-0.16мм или шнур PE #0.3 с флюорокарбоном 0.12мм, миниатюрные одинарные крючки без бородок",
                    tackleAndRigEn = "Mono 0.14mm or PE #0.3 with 0.12mm fluoro, barbless single hooks",
                    tackleAndRigKa = "მონო ძაფი 0.14მმ ან PE #0.3, 0.12მმ ფლუოროკარბონით",
                    bestBaitsRu = "Воблеры тонущие (Smith D-Contact 50, Duo Spearhead Ryuki), колебалки 2-3.5г (Forest Miu, Smith Pure), сухие и мокрые мушки",
                    bestBaitsEn = "Heavy sinking minnows (D-Contact 50, Ryuki), micro spoons 2-3.5g, dry flies",
                    bestBaitsKa = "მძიმე ვობლერი (D-Contact, Ryuki), მიკრო ბრჭყვიალა 2-3.5გ",
                    tacticalTipRu = "Забросы upstream (вверх по течению) под валуны и в обратки струи. Проводка быстрая, со скоростью быстрее течения реки.",
                    tacticalTipEn = "Cast upstream behind boulders. Retrieve slightly faster than current.",
                    tacticalTipKa = "გადაგდება დინების საწინააღმდეგოდ ლოდების უკან."
                )
            )
        }

        return targets.sortedByDescending { it.priorityScore }
    }

    /**
     * Select best target fish for a specific day based on marine conditions
     */
    private fun selectRecommendedFishForDay(
        waveHeight: Double,
        windSpeed: Double,
        temperature: Double,
        dayIndex: Int
    ): List<RecommendedFishTarget> {
        val allFishMap = BlackSeaFishDatabase.allFish.associateBy { it.id }
        val targets = mutableListOf<RecommendedFishTarget>()

        // 1. Сарган (Garfish)
        if (waveHeight <= 0.8 && windSpeed <= 28) {
            allFishMap["garfish"]?.let { fish ->
                targets.add(
                    RecommendedFishTarget(
                        fish = fish,
                        priorityScore = if (waveHeight < 0.5) 95 else 80,
                        bestHoursRu = "🌅 06:00 – 11:30 (утро) и 🌇 17:00 – 20:00 (закат)",
                        bestHoursEn = "🌅 06:00 – 11:30 & 🌇 17:00 – 20:00",
                        bestHoursKa = "🌅 06:00 – 11:30 და 🌇 17:00 – 20:00",
                        recommendedRodRu = "Бомбардное удилище 3.9–4.5м (тест 15–45г) или спиннинг ML 2.7м",
                        recommendedRodEn = "Bombarda rod 3.9–4.5m (15–45g) or ML spinning 2.7m",
                        recommendedRodKa = "ბომბარდის ანკესი 3.9–4.5მ (15–45გ)",
                        tackleAndRigRu = "Плавающая бомбарда 25–35г + поводок из флюорокарбона 0.12–0.14 мм (длина 2м) + крючок Owner №10–12.",
                        tackleAndRigEn = "Floating sbirulino 25–35g + 2m fluoro 0.12–0.14mm + Owner #10–12 hook.",
                        tackleAndRigKa = "მცურავი ბომბარდა 25–35გ + ფლუოროკარბონი 0.12–0.14მმ (2მ).",
                        bestBaitsRu = "Морской червь (нереис), узкие полоски свежего филе ставриды или хамсы, куриная грудка.",
                        bestBaitsEn = "Live marine worm (Nereis), thin strips of fresh mackerel fillet.",
                        bestBaitsKa = "ზღვის ჭია (ნერეისი), ახალი სტავრიდის ფილე.",
                        tacticalTipRu = "Медленная равномерная проводка в верхнем слое воды. При поклевке выдержите паузу 2-3 секунды перед подсечкой.",
                        tacticalTipEn = "Slow, steady surface retrieve. Allow 2-3 seconds before setting hook.",
                        tacticalTipKa = "ნელი გატარება ზედაპირზე. კენკვისას დაელოდეთ 2-3 წამი."
                    )
                )
            }
        }

        // 2. Ставрида черноморская (Horse Mackerel)
        allFishMap["mackerel"]?.let { fish ->
            targets.add(
                RecommendedFishTarget(
                    fish = fish,
                    priorityScore = if (waveHeight < 0.7) 92 else 75,
                    bestHoursRu = "🌄 05:30 – 08:30 (рассвет) и 🌌 19:30 – 23:30 (ночь под фонарями пирса)",
                    bestHoursEn = "🌄 05:30 – 08:30 (dawn) & 🌌 19:30 – 23:30 (pier lights)",
                    bestHoursKa = "🌄 05:30 – 08:30 და 🌌 19:30 – 23:30",
                    recommendedRodRu = "Спиннинг Ультралайт 0.5–5г (2.0–2.3м) или удилище под самодур 3.0–3.6м",
                    recommendedRodEn = "Ultralight spinning 0.5–5g (2.0–2.3m) or Sabiki rod 3.0–3.6m",
                    recommendedRodKa = "ულტრალაით სპინინგი 0.5–5გ ან საბიკის ანკესი 3.0–3.6მ",
                    tackleAndRigRu = "Микроджиг: чебурашка 1.5–3.0г + крючок Decoy Aji. Или самодур на 6–8 крючков с люрексом и флюром 0.14мм.",
                    tackleAndRigEn = "Micro-jig 1.5–3.0g with Decoy Aji hook, or Sabiki 6–8 hooks.",
                    tackleAndRigKa = "მიკროჯიგი 1.5–3.0გ ან საბიკი 6–8 ნემსკავით.",
                    bestBaitsRu = "Силиконовые слаги (Marukyu Power Isome, Berkley Gulp Sandworm, UV розовый/салатовый).",
                    bestBaitsEn = "Glow/UV soft lures (Marukyu Isome, Berkley Gulp).",
                    bestBaitsKa = "სილიკონის სატყუარები (Marukyu Power Isome).",
                    tacticalTipRu = "Волнообразная пелагическая проводка в толще воды. На закате ловите под фонарями пирсов.",
                    tacticalTipEn = "Pelagic twitching in mid-water. At night, fish near illuminated piers.",
                    tacticalTipKa = "ტალღოვანი გატარება. ღამით თევზაობა განათებულ პირსებთან."
                )
            )
        }

        // 3. Кефаль / Лобан / Пеленгас (Mullet)
        if (waveHeight in 0.2..1.1) {
            allFishMap["mullet"]?.let { fish ->
                targets.add(
                    RecommendedFishTarget(
                        fish = fish,
                        priorityScore = if (waveHeight in 0.3..0.8) 90 else 78,
                        bestHoursRu = "☀️ 06:30 – 12:30 (утро) и 🌤️ 14:30 – 18:00 (день)",
                        bestHoursEn = "☀️ 06:30 – 12:30 & 🌤️ 14:30 – 18:00",
                        bestHoursKa = "☀️ 06:30 – 12:30 და 🌤️ 14:30 – 18:00",
                        recommendedRodRu = "Морской серфовый фидер или удилище 3.9–4.5м (тест 60–120г)",
                        recommendedRodEn = "Surf/Feeder rod 3.9–4.5m (60–120g)",
                        recommendedRodKa = "სერფის/ფიდერის ანკესი 3.9–4.5მ (60–120გ)",
                        tackleAndRigRu = "Кефалевая донная снасть с 2–3 отводами из флюра 0.20мм, пенопластовые поплавки у крючков №6–8, грузило 50–80г.",
                        tackleAndRigEn = "Mullet bottom rig with foam beads near #6–8 hooks, 50–80g sinker.",
                        tackleAndRigKa = "კეფალის ფსკერული მონტაჟი ქაფის ტივტივებით და 50–80გ ტყვიით.",
                        bestBaitsRu = "Свежий живой морской червь (нереис / пескожил). Червя надевают «чулком».",
                        bestBaitsEn = "Fresh live marine worm (Nereis).",
                        bestBaitsKa = "ცოცხალი ზღვის ჭია (ნერეისი).",
                        tacticalTipRu = "Заброс на границу прибойной волны и отмели (30-70м). Пенопласт поднимает червя над дном от крабов.",
                        tacticalTipEn = "Cast 30-70m where surf meets sandbar.",
                        tacticalTipKa = "გადაგდება ტალღის ნაპირთან შეხების ზოლში (30-70მ)."
                    )
                )
            }
        }

        // 4. Скорпена / Морской ёрш (Scorpionfish)
        allFishMap["scorpionfish"]?.let { fish ->
            targets.add(
                RecommendedFishTarget(
                    fish = fish,
                    priorityScore = if (waveHeight < 0.9) 88 else 70,
                    bestHoursRu = "🌙 21:00 – 02:30 (ночной рокфишинг в темноте)",
                    bestHoursEn = "🌙 21:00 – 02:30 (night rockfishing)",
                    bestHoursKa = "🌙 21:00 – 02:30",
                    recommendedRodRu = "Рокфишинговый спиннинг (Solid Tip, тест 1–8г, длина 2.1–2.4м)",
                    recommendedRodEn = "Rockfishing rod with Solid Tip (1–8g, 2.1–2.4m)",
                    recommendedRodKa = "როკფიშინგის სპინინგი (1–8გ)",
                    tackleAndRigRu = "Джиг-риг 3–5г с офсетным крючком №6–8, флюорокарбоновый лидер 0.22–0.25мм (1м).",
                    tackleAndRigEn = "Jig-rig 3–5g with offset hook #6–8, 1m fluorocarbon leader 0.22mm.",
                    tackleAndRigKa = "ჯიგ-რიგი 3–5გ ოფსეტური ნემსკავით #6–8 და ფლუორო 0.22მმ.",
                    bestBaitsRu = "Съедобный силиконовый рачок (Crazy Flapper), твистер, кусочек рыбы или сырой курицы.",
                    bestBaitsEn = "Scented soft craw/crustacean lures, fish slice.",
                    bestBaitsKa = "სურნელოვანი სილიკონის კიბორჩხალა, თევზის ნაჭერი.",
                    tacticalTipRu = "Медленные волочения по каменистому дну с паузами 3-5 сек. ⚠️ Внимание: ядовитые колючки!",
                    tacticalTipEn = "Slow bottom dragging with 3-5s pauses. ⚠️ Venomous spines!",
                    tacticalTipKa = "ნელი თრევა ქვებზე 3-5 წამიანი პაუზებით. ⚠️ შხამიანი ეკლები!"
                )
            )
        }

        // 5. Луфарь (Bluefish)
        if (waveHeight <= 1.0) {
            allFishMap["bluefish"]?.let { fish ->
                targets.add(
                    RecommendedFishTarget(
                        fish = fish,
                        priorityScore = if (waveHeight in 0.3..0.8) 85 else 70,
                        bestHoursRu = "🌅 05:00 – 08:00 (рассвет) и 🌇 18:30 – 21:30 (закат)",
                        bestHoursEn = "🌅 05:00 – 08:00 & 🌇 18:30 – 21:30",
                        bestHoursKa = "🌅 05:00 – 08:00 და 🌇 18:30 – 21:30",
                        recommendedRodRu = "Спиннинг Medium/Fast (тест 7–28г, длина 2.4–2.7м)",
                        recommendedRodEn = "Spinning Medium/Fast (7–28g, 2.4–2.7m)",
                        recommendedRodKa = "სპინინგი Medium/Fast (7–28გ)",
                        tackleAndRigRu = "Обязательно тонкий титановый или стальной поводок 10–15 см (луфарь срезает любую леску зубами).",
                        tackleAndRigEn = "Mandatory wire/titanium leader 10–15cm (sharp teeth).",
                        tackleAndRigKa = "აუცილებლად ტიტანის/ფოლადის სადავე 10-15სმ.",
                        bestBaitsRu = "Тонущие воблеры минноу 70–95мм, пилькеры 15–28г (серебро/синий), свежая атерина.",
                        bestBaitsEn = "Sinking minnows 70–95mm, pilkers 15–28g.",
                        bestBaitsKa = "ვობლერი 70–95მმ, პილკერი 15–28გ.",
                        tacticalTipRu = "Агрессивный быстрый твичинг. Держите шнур натянутым при прыжках рыбы.",
                        tacticalTipEn = "Fast twitching retrieve. Keep line tight.",
                        tacticalTipKa = "სწრაფი ტვიჩინგი."
                    )
                )
            }
        }

        return targets.sortedByDescending { it.priorityScore }
    }

    /**
     * Build rich text summary for 10-day Fishing Notification
     */
    fun build10DayFishingNotificationSummary(
        locationName: String,
        plans: List<FishingDayPlan>,
        lang: AppLanguage = AppLanguage.RUSSIAN
    ): Pair<String, String> {
        val bestDay = plans.maxByOrNull { it.biteScore } ?: plans.firstOrNull()

        val title = when (lang) {
            AppLanguage.RUSSIAN -> "🎣 Календарь клёва на 10 дней: $locationName"
            AppLanguage.ENGLISH -> "🎣 10-Day Fishing Forecast: $locationName"
            AppLanguage.GEORGIAN -> "🎣 10-დღიანი თევზაობის კალენდარი: $locationName"
        }

        val sb = StringBuilder()
        when (lang) {
            AppLanguage.RUSSIAN -> {
                sb.append("🌊 Анализ клёва на Море и Озёрах/Реках на 10 дней ($locationName):\n\n")
                if (bestDay != null) {
                    sb.append("⭐ ТОП ДЕНЬ: ${bestDay.dayLabel} (${bestDay.fullDateLabel})\n")
                    sb.append("• Общий клёв: ${bestDay.biteScore}% (Море: ${bestDay.marineBiteScore}%, Реки/Озёра: ${bestDay.freshwaterBiteScore}%)\n")
                    sb.append("• Волна: ${String.format(Locale.US, "%.1f", bestDay.waveHeightMeters)} м | Ветер: ${String.format(Locale.US, "%.0f", bestDay.windSpeedKmH)} км/ч\n\n")

                    sb.append("🌊 НА МОРЕ (Чёрное море):\n")
                    bestDay.recommendedFish.take(2).forEach { target ->
                        sb.append("  ${target.fish.iconEmoji} ${target.fish.nameRu}: ${target.bestHoursRu}\n")
                        sb.append("    🎣 Снасть: ${target.recommendedRodRu}\n")
                        sb.append("    🪱 Насадка: ${target.bestBaitsRu}\n")
                    }

                    sb.append("\n🏞️ В РЕКАХ И ОЗЁРАХ:\n")
                    bestDay.recommendedFreshwaterFish.take(2).forEach { target ->
                        sb.append("  ${target.fish.iconEmoji} ${target.fish.nameRu}: ${target.bestHoursRu}\n")
                        sb.append("    🎣 Снасть: ${target.recommendedRodRu}\n")
                        sb.append("    🪱 Приманка: ${target.bestBaitsRu}\n")
                    }
                }

                sb.append("\n📅 10-ДНЕВНЫЙ ГРАФИК:\n")
                plans.forEach { plan ->
                    val statusEmoji = if (plan.biteScore >= 80) "⭐" else if (plan.biteScore >= 65) "🎣" else "⚠️"
                    sb.append("$statusEmoji ${plan.dayLabel} (${plan.dayOfWeek}): ${plan.biteScore}% | Волна: ${String.format(Locale.US, "%.1f", plan.waveHeightMeters)}м\n")
                }
            }
            AppLanguage.ENGLISH -> {
                sb.append("🌊 10-day fishing conditions (Sea + Lakes & Rivers) for $locationName:\n\n")
                if (bestDay != null) {
                    sb.append("⭐ BEST DAY: ${bestDay.dayLabel} (${bestDay.fullDateLabel})\n")
                    sb.append("• Overall Bite: ${bestDay.biteScore}% (Sea: ${bestDay.marineBiteScore}%, Freshwater: ${bestDay.freshwaterBiteScore}%)\n")
                }
            }
            AppLanguage.GEORGIAN -> {
                sb.append("🌊 10-დღიანი თევზაობის ანალიზი (ზღვა + ტბები/მდინარეები) $locationName:\n\n")
                if (bestDay != null) {
                    sb.append("⭐ საუკეთესო დღე: ${bestDay.dayLabel}\n")
                    sb.append("• კენკვა: ${bestDay.biteScore}%\n")
                }
            }
        }

        val shortText = if (bestDay != null) "${bestDay.dayLabel}: лучший клёв (${bestDay.biteScore}%) на Море и Озёрах!" else "Календарь клёва на 10 дней обновлён!"

        return Pair(title, sb.toString())
    }

    /**
     * Build single day reminder notification text
     */
    fun buildSingleDayReminderText(
        locationName: String,
        plan: FishingDayPlan,
        lang: AppLanguage = AppLanguage.RUSSIAN
    ): Pair<String, String> {
        val title = when (lang) {
            AppLanguage.RUSSIAN -> "🎣 План рыбалки на ${plan.dayLabel} ($locationName)"
            AppLanguage.ENGLISH -> "🎣 Fishing Plan for ${plan.dayLabel} ($locationName)"
            AppLanguage.GEORGIAN -> "🎣 თევზაობის გეგმა ${plan.dayLabel} ($locationName)"
        }

        val sb = StringBuilder()
        when (lang) {
            AppLanguage.RUSSIAN -> {
                sb.append("📅 Дата: ${plan.fullDateLabel}\n")
                sb.append("📊 Прогноз клёва: ${plan.biteScore}% (Море: ${plan.marineBiteScore}%, Озёра/Реки: ${plan.freshwaterBiteScore}%)\n\n")
                sb.append("🌊 МОРСКИЕ ВИДЫ:\n")
                plan.recommendedFish.take(2).forEach { t ->
                    sb.append("• ${t.fish.iconEmoji} ${t.fish.nameRu} (${t.bestHoursRu})\n")
                    sb.append("  Удочка: ${t.recommendedRodRu} | Насадка: ${t.bestBaitsRu}\n")
                }
                sb.append("\n🏞️ ПРЕСНОВОДНЫЕ ВИДЫ (Озёра/Реки):\n")
                plan.recommendedFreshwaterFish.take(2).forEach { t ->
                    sb.append("• ${t.fish.iconEmoji} ${t.fish.nameRu} (${t.bestHoursRu})\n")
                    sb.append("  Снасть: ${t.recommendedRodRu} | Приманка: ${t.bestBaitsRu}\n")
                }
            }
            AppLanguage.ENGLISH -> {
                sb.append("📅 Date: ${plan.fullDateLabel}\n")
                sb.append("📊 Bite forecast: ${plan.biteScore}%\n")
            }
            AppLanguage.GEORGIAN -> {
                sb.append("📅 თარიღი: ${plan.fullDateLabel}\n")
                sb.append("📊 კენკვა: ${plan.biteScore}%\n")
            }
        }

        return Pair(title, sb.toString())
    }
}
