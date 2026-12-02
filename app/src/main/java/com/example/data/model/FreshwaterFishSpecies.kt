package com.example.data.model

import com.example.util.AppLanguage

enum class WaterBodyType(val titleRu: String, val titleEn: String, val titleKa: String, val icon: String) {
    ALL("Все водоёмы", "All Waters", "ყველა წყალსაცავი", "🌐"),
    SEA("Черное море", "Black Sea", "შავი ზღვა", "🌊"),
    RIVER("Реки и протоки", "Rivers & Streams", "მდინარეები", "🏞️"),
    LAKE_POND("Озёра и пруды", "Lakes & Ponds", "ტბები და ტბორები", "🌅"),
    MOUNTAIN_STREAM("Горные реки и ручьи", "Mountain Rivers", "მთის მდინარეები", "🏔️")
}

enum class FreshwaterFishType(val titleRu: String, val titleEn: String, val titleKa: String) {
    ALL("Все виды", "All Species", "ყველა სახეობა"),
    PREDATOR("Хищная рыба", "Predatory Fish", "მტაცებელი თევზი"),
    PEACEFUL("Мирная / Белая рыба", "Peaceful / Coarse Fish", "მშვიდობიანი / თეთრი თევზი"),
    SALMONID("Лососевые и форелевые", "Trout & Salmonids", "ორაგულისებრნი და კალმახი"),
    CATFISH_STURGEON("Сомовые и реликтовые", "Catfish & Relict", "ლოქოსებრნი")
}

/**
 * Activity levels for each month (1..12):
 * 0 = Спячка / Неактивна
 * 1 = Слабый клёв
 * 2 = Средний стабильный клёв
 * 3 = Жор / Пик активности
 */
data class MonthlyBiteLevel(
    val monthNumber: Int, // 1 = Jan, 12 = Dec
    val monthShortRu: String,
    val monthShortEn: String,
    val monthShortKa: String,
    val level: Int, // 0..3
    val noteRu: String,
    val noteEn: String
)

data class FreshwaterFish(
    val id: String,
    val nameRu: String,
    val nameEn: String,
    val nameKa: String,
    val latinName: String,
    val fishType: FreshwaterFishType,
    val primaryWaterType: WaterBodyType,
    val iconEmoji: String,
    val typicalSizeWeightRu: String,
    val typicalSizeWeightEn: String,
    val typicalSizeWeightKa: String,
    // 12-month calendar (Index 0 = Jan, 11 = Dec)
    val biteCalendar: List<Int>, // 0..3 for Jan..Dec
    // Best hours
    val bestHoursRu: String,
    val bestHoursEn: String,
    val bestHoursKa: String,
    // На что клюёт (Baits, Lures, Food)
    val baitsAndLuresRu: String,
    val baitsAndLuresEn: String,
    val baitsAndLuresKa: String,
    // На что ловить (Rods, Rigs, Line, Reels)
    val tackleAndRodsRu: String,
    val tackleAndRodsEn: String,
    val tackleAndRodsKa: String,
    // Места обитания и стоянки
    val habitatAndSpotsRu: String,
    val habitatAndSpotsEn: String,
    val habitatAndSpotsKa: String,
    // Тактика, проводка и секреты
    val tacticsAndSecretsRu: String,
    val tacticsAndSecretsEn: String,
    val tacticsAndSecretsKa: String,
    val rating: Int = 5
) {
    fun getName(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> nameRu
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.GEORGIAN -> nameKa
    }

    fun getSizeWeight(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> typicalSizeWeightRu
        AppLanguage.ENGLISH -> typicalSizeWeightEn
        AppLanguage.GEORGIAN -> typicalSizeWeightKa
    }

    fun getBestHours(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> bestHoursRu
        AppLanguage.ENGLISH -> bestHoursEn
        AppLanguage.GEORGIAN -> bestHoursKa
    }

    fun getBaits(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> baitsAndLuresRu
        AppLanguage.ENGLISH -> baitsAndLuresEn
        AppLanguage.GEORGIAN -> baitsAndLuresKa
    }

    fun getTackle(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> tackleAndRodsRu
        AppLanguage.ENGLISH -> tackleAndRodsEn
        AppLanguage.GEORGIAN -> tackleAndRodsKa
    }

    fun getHabitat(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> habitatAndSpotsRu
        AppLanguage.ENGLISH -> habitatAndSpotsEn
        AppLanguage.GEORGIAN -> habitatAndSpotsKa
    }

    fun getTactics(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> tacticsAndSecretsRu
        AppLanguage.ENGLISH -> tacticsAndSecretsEn
        AppLanguage.GEORGIAN -> tacticsAndSecretsKa
    }
}

object FreshwaterFishDatabase {
    val allFreshwaterFish: List<FreshwaterFish> = listOf(
        // 1. Щука обыкновенная
        FreshwaterFish(
            id = "pike",
            nameRu = "Щука обыкновенная",
            nameEn = "Northern Pike",
            nameKa = "ჩვეულებრივი წერი",
            latinName = "Esox lucius",
            fishType = FreshwaterFishType.PREDATOR,
            primaryWaterType = WaterBodyType.RIVER,
            iconEmoji = "🐊",
            typicalSizeWeightRu = "1 - 8 кг (трофейные до 15-20 кг, длина до 130 см)",
            typicalSizeWeightEn = "1 - 8 kg (trophy up to 15-20 kg, up to 130 cm)",
            typicalSizeWeightKa = "1 - 8 კგ (15-20 კგ-მდე, 130 სმ-მდე)",
            // Jan..Dec (0..3)
            biteCalendar = listOf(2, 2, 3, 3, 2, 2, 1, 2, 3, 3, 3, 2),
            bestHoursRu = "Утренние часы (с 06:00 до 10:00) и вечерние сумерки (с 17:00 до заката). Осенью часто активно кормится весь день при пасмурной погоде.",
            bestHoursEn = "Early morning (06:00-10:00) and evening twilight. In autumn bites all day in overcast weather.",
            bestHoursKa = "დილის (06:00-10:00) და საღამოს საათები. შემოდგომაზე ღრუბლიან ამინდში მთელი დღე.",
            baitsAndLuresRu = "• Живец: плотва, карасик, окунек, пескарь.\n• Воблеры Минноу 90-130 мм (ZipBaits Orbit 110, Megabass Vision Oneten, Jackall Rerange, O.S.P Rudra 130).\n• Силикон: виброхвосты 3.5-6 дюймов (Keitech Swing Impact, Relax Kopyto, Narval Choppy Tail) на джиг-головке или чебурашке.\n• Блёсны: колебалки типа «Атом», «Шторлинг», Mepps Syclops 2-3, вертушки Mepps Aglia Long №3-5.\n• Топвотеры (летом в траве): попперы, лягушки-незацепляйки, кроулеры.",
            baitsAndLuresEn = "• Live bait: roach, small crucian, gudgeon.\n• Minnow twitchbaits 90-130mm (Orbit 110, Rudra 130).\n• Soft plastic swimbaits 3.5-6\" on jig heads.\n• Spoons & Spinners: Mepps Syclops, Aglia Long #3-5.\n• Topwaters: hollow frogs, poppers in weeds.",
            baitsAndLuresKa = "• ცოცხალი სატყუარა (ლიფსიტა).\n• მინოუ ვობლერები 90-130მმ.\n• სილიკონის სატყუარები 3.5-6\".\n• მბრუნავი და მოციმციმე ბლეშნები Mepps.\n• პოპერები და ბაყაყები.",
            tackleAndRodsRu = "• Спиннинг: длина 2.10-2.40 м (для лодки/берега), строй Fast или Extra-Fast, тест 7-28 г (Medium) или 10-40 г (Medium-Heavy).\n• Катушка: безынерционная 2500-4000 с тонко настраиваемым фрикционом.\n• Шнур: плетёный PE 4x или 8x #1.0 - #1.5 (0.16-0.20 мм, разрывная нагрузка 8-14 кг).\n• Поводок (ОБЯЗАТЕЛЬНО): титановый 15-20 см, струна №2 или толстый флюорокарбон от 0.50-0.70 мм (иначе щука срезает шнур зубами-пилами).\n• Для живца: донки, жерлицы с одинарным/двойным крючком №1-2.",
            tackleAndRodsEn = "• Spinning rod 2.1-2.4m, Fast action, test 7-28g or 10-40g.\n• Reel size 2500-4000.\n• Braided line PE #1.0-#1.5.\n• Bite leader (MANDATORY): Titanium 15-20cm, wire or fluorocarbon 0.60mm+.\n• Live bait tip-ups / ledgering rigs.",
            tackleAndRodsKa = "• სპინინგი 2.1-2.4მ, ტესტი 7-28გ ან 10-40გ.\n• კოჭა 2500-4000.\n• დაწნული ძუა PE #1.0-#1.5.\n• მეტალის ან ტიტანის სადავე 15-20სმ.\n• ჟერლიცა და ფსკერული მონტაჟი.",
            habitatAndSpotsRu = "Граница камыша и чистой воды, коряжник, затопленные деревья, бровки речных русел, заводи с обратным течением, перепады глубин от мели к ямам.",
            habitatAndSpotsEn = "Weed line edges, submerged wood, drop-offs, eddy currents, pool entrances.",
            habitatAndSpotsKa = "ლერწმის კიდეები, ჩაძირული ხეები, ფსკერის ნაპრალები და მორევები.",
            tacticsAndSecretsRu = "Твичинг воблеров с паузами 2-5 секунд (на паузе происходит 80% щучьих атак). Ступенчатая джиговая проводка («два оборота – пауза до падения на дно»). Вдоль кувшинок – равномерная проводка колебалки-незацепляйки.",
            tacticsAndSecretsEn = "Twitching minnows with 2-5s pauses (80% of strikes happen on pauses). Classic jig bottom-hopping.",
            tacticsAndSecretsKa = "ტვიჩინგი 2-5 წამიანი პაუზებით. ჯიგის საფეხუროვანი გატარება.",
            rating = 5
        ),

        // 2. Судак (Речной клыкастый)
        FreshwaterFish(
            id = "zander",
            nameRu = "Судак обыкновенный",
            nameEn = "Zander / Pike-perch",
            nameKa = "ფარგა",
            latinName = "Sander lucioperca",
            fishType = FreshwaterFishType.PREDATOR,
            primaryWaterType = WaterBodyType.RIVER,
            iconEmoji = "🐟",
            typicalSizeWeightRu = "1.5 - 6 кг (трофеи до 10-12 кг, длина до 100 см)",
            typicalSizeWeightEn = "1.5 - 6 kg (trophies up to 10-12 kg)",
            typicalSizeWeightKa = "1.5 - 6 კგ (10-12 კგ-მდე)",
            biteCalendar = listOf(2, 2, 2, 3, 2, 3, 2, 2, 3, 3, 3, 2),
            bestHoursRu = "Сумеречный и ночной хищник! Пик: вечерние сумерки (20:00-23:00) на перекатах и утренний рассвет (04:30-07:00). Ночью выходит на песчаные косы.",
            bestHoursEn = "Crepuscular and nocturnal hunter! Twilight and pre-dawn hours. Night hunting on shallow sandbars.",
            bestHoursKa = "ღამის და შებინდების მტაცებელი. 20:00-23:00 და 04:30-07:00.",
            baitsAndLuresRu = "• Узкотелый силикон 3-5\": виброхвосты, слаги, поролоновые рыбки (Keitech Easy Shiner, Sawamura One'Up Shad, Fanatik Boxer) на джиг-головке или шарнире.\n• Мандула (билайн, бело-красная) – лучшая приманка по пассивному судаку.\n• Воблеры Minnow суспендеры 70-110 мм с заглублением до 1 м для ночной ловли на перекатах.\n• Раттлины и вибы (VIB) 15-28 г, тейл-спиннеры.\n• Натуральная насадка: резка рыбы (тюлька, уклейка), живец-пескарь.",
            baitsAndLuresEn = "• Narrow soft plastics 3-5\", foam fish lures (mandula).\n• Night shallow minnows for sandbar casting.\n• VIBs & Tail-spinners 15-28g.\n• Live gudgeon, bleak or fish strips.",
            baitsAndLuresKa = "• წვრილტანიანი სილიკონები და მანდულა.\n• ვობლერები ღამის თევზაობისთვის.\n• რატლინები და ვიბები.\n• თევზის ნაჭერი, ცოცხალი ლიფსიტა.",
            tackleAndRodsRu = "• Спиннинг: сухой, звонкий графитовый бланк Extra-Fast («кол») для просечки жесткой костистой пасти судака. Тест 10-35 г или 15-50 г, длина 2.30-2.70 м.\n• Катушка: скоростная силовая 3000-4000.\n• Шнур: 8-жильный гладкий PE #0.8 - #1.2 для максимальной чувствительности касания дна.\n• Поводок: флюорокарбон 0.35-0.45 мм длиной 50-100 см (судак не срезает флюр, но очень пуглив к заметным шнурам).",
            tackleAndRodsEn = "• Extra-Fast stiff graphite spinning rod (test 10-40g).\n• Fast sensitive reel 3000-4000.\n• High-sensitivity braided PE #0.8-#1.2.\n• Fluorocarbon leader 0.35-0.45mm (50-100cm).",
            tackleAndRodsKa = "• ექსტრა-ფასტ ხისტი სპინინგი 10-40გ ტესტით.\n• კოჭა 3000-4000.\n• მგრძნობიარე ძუა PE #0.8-#1.2.\n• ფლუოროკარბონის სადავე 0.35-0.45მმ.",
            habitatAndSpotsRu = "Глубокие ямы с каменистым, песчаным или ракушечным дном, затопленный коряжник, опоры мостов, гидросооружения. Ночью – прибрежные песчаные отмели и перекаты.",
            habitatAndSpotsEn = "Deep holes with gravel, rocky or shell bottom, bridge pillars, sunken timber. Shallow sandbars at night.",
            habitatAndSpotsKa = "ღრმა ორმოები ქვიშიანი ან ქვიანი ფსკერით, ხიდის ბურჯები.",
            tacticsAndSecretsRu = "Четкий контакт со дном (джиговый «тук» в руку). Пауза при падении приманки 1-3 секунды. Мандулу полезно анимировать короткими подбросами с паузами до 5 секунд на дне.",
            tacticsAndSecretsEn = "Crisp bottom jig contact, 1-3s hang time. Mandula short hops with 5s bottom rest.",
            tacticsAndSecretsKa = "ჯიგის ფსკერზე დაკვრა და 1-3 წამიანი პაუზა.",
            rating = 5
        ),

        // 3. Окунь речной и озёрный
        FreshwaterFish(
            id = "perch",
            nameRu = "Окунь речной («Полосатый разбойник»)",
            nameEn = "European Perch",
            nameKa = "ქორჭილა",
            latinName = "Perca fluviatilis",
            fishType = FreshwaterFishType.PREDATOR,
            primaryWaterType = WaterBodyType.ALL,
            iconEmoji = "🐠",
            typicalSizeWeightRu = "150 - 800 г (трофейные «горбачи» до 1.5-2.5 кг)",
            typicalSizeWeightEn = "150 - 800 g (trophy humpbacks up to 2 kg)",
            typicalSizeWeightKa = "150 - 800 გ (2 კგ-მდე)",
            biteCalendar = listOf(2, 2, 2, 3, 3, 3, 3, 3, 3, 3, 2, 2),
            bestHoursRu = "Весь световой день! Пик активности: утренние зори (06:00-09:00) и вечерние «окунёвые котлы» с боем малька у поверхности.",
            bestHoursEn = "All day long. Peaks at dawn and dusk surface feeding boils.",
            bestHoursKa = "მთელი დღის განმავლობაში. პიკი განთიადზე და საღამოს.",
            baitsAndLuresRu = "• Микроджиг (силикон 1.5-2.5 дюйма): твистеры, рачки, слаги, черви (Crazy Fish Polaris, Keitech Swing Impact 2\", Fanatik Larva).\n• Вращающиеся блёсны №0-2 (Mepps Black Fury, Blue Fox Vibrax, Pontoon21 Ball Concept).\n• Воблеры минноу 50-70 мм (Rigge 56, CrackJack 58) и крэнки (Chubby 38).\n• Отводной поводок и дроп-шот с пассивными слагами.\n• Натуральные: мотыль, червь, пиявка, живец-верховка.",
            baitsAndLuresEn = "• Microjig soft lures 1.5-2.5\" (Polaris, Keitech).\n• Inline spinners #00-#2 (Mepps Black Fury).\n• Small minnows & cranks 38-56mm.\n• Dropshot & Carolina rigs.\n• Red worms, bloodworms, small minnow.",
            baitsAndLuresKa = "• მიკროჯიგი 1.5-2.5\" სილიკონებით.\n• მბრუნავი ბლეშნები №0-2.\n• ვობლერები 38-56მმ.\n• ჭიაყელა, მოტილი.",
            tackleAndRodsRu = "• Спиннинг: Ультралайт (Ultralight 0.5-5 г или 1-7 г), длина 1.98-2.20 м, вклейка Solid Tip для деликатного микроджига или Tubular для воблеров.\n• Катушка: 1000-2000 размера с плавным ходом.\n• Шнур: супертонкий PE #0.2 - #0.4 (0.06-0.10 мм) + поводок из флюорокарбона 0.14-0.18 мм.\n• Поплавочная удочка: маховая 4-6 м, леска 0.12-0.14 мм, крючок №10-14.",
            tackleAndRodsEn = "• Ultralight spinning 0.5-5g or 1-7g with Solid or Tubular tip.\n• Reel 1000-2000.\n• Line: PE #0.2-#0.4 + 0.16mm fluorocarbon leader.\n• Float rod 4-6m.",
            tackleAndRodsKa = "• ულტრალაით სპინინგი 0.5-5გ ან 1-7გ.\n• კოჭა 1000-2000.\n• წვრილი ძუა PE #0.2-#0.4.\n• ტივტივა ანკესი 4-6მ.",
            habitatAndSpotsRu = "Окунь держится стаями у пирсов, мостков, камышовых островков, на песчаных бровках и корягах. Крупный «горбач» стоит на глубинных свалах.",
            habitatAndSpotsEn = "Piers, docks, weed edges, sunken logs, drop-offs.",
            habitatAndSpotsKa = "პირსები, ლერწმის ნაპირები, ჩაძირული მორები.",
            tacticsAndSecretsRu = "Мелкая зудящая анимация микроджига на дне с легкими подбросами. Ловля стайного окуня на отводной поводок по ракушечным бровкам.",
            tacticsAndSecretsEn = "Gentle micro-hops and bottom shaking. Carolina rig dragging over shell beds.",
            tacticsAndSecretsKa = "მიკროჯიგის ნაზი თამაში ფსკერზე.",
            rating = 5
        ),

        // 4. Карп / Сазан (Король пресных вод)
        FreshwaterFish(
            id = "carp",
            nameRu = "Карп зеркальный / Сазан дикий",
            nameEn = "Common & Mirror Carp",
            nameKa = "კობრი / კობრი-საზანი",
            latinName = "Cyprinus carpio",
            fishType = FreshwaterFishType.PEACEFUL,
            primaryWaterType = WaterBodyType.LAKE_POND,
            iconEmoji = "🐡",
            typicalSizeWeightRu = "2 - 12 кг (трофейные экземпляры до 25-35 кг)",
            typicalSizeWeightEn = "2 - 12 kg (trophies up to 25-35 kg)",
            typicalSizeWeightKa = "2 - 12 კგ (25-35 კგ-მდე)",
            biteCalendar = listOf(0, 0, 1, 2, 3, 3, 3, 3, 3, 2, 1, 0),
            bestHoursRu = "Раннее утро (04:00-08:00), вечерняя заря (19:00-22:00) и вся тёплая летняя ночь (особенно крупные трофеи клюют с 01:00 до 04:00).",
            bestHoursEn = "Early dawn (04:00-08:00), evening sunset, and warm summer nights (01:00-04:00).",
            bestHoursKa = "ადრეული დილა (04:00-08:00), საღამო და თბილი ზაფხულის ღამე.",
            baitsAndLuresRu = "• Бойлы: тонущие 14-20 мм и плавающие Pop-Up 10-14 мм (вкусы: Слива, Клубника, Squid Octopus, Krill, Monster Crab, Ананас, Чеснок).\n• Зерновые: консервированная сладкая кукуруза Bonduelle, пареная конопля, пшеница, горох, тигровый орех.\n• Животные насадки: пучок навозных червей / дендробена, бутерброд опарыш + кукуруза.\n• Прикормка: крупнофракционная зерновая смесь, пеллетс 4-12 мм, меласса, CSL (кукурузный ликёр).",
            baitsAndLuresEn = "• Boilies 14-20mm & Pop-ups 10-14mm (Plum, Squid-Octopus, Krill, Pineapple, Garlic).\n• Sweetcorn, hemp seed, tiger nuts, cooked peas.\n• Bunch of dendrobaena worms, maggot clusters.\n• Coarse groundbait, halibut pellets, CSL.",
            baitsAndLuresKa = "• ბოილები 14-20მმ და Pop-Up (მარწყვი, კრილი, ანანასი, ნიორი).\n• სიმინდი Bonduelle, მოხარშული კანაფი, ბარდა.\n• ჭიაყელა, ბუზის მატლი (ოპარიში).\n• გრუნტბეიტი და პელეტსი.",
            tackleAndRodsRu = "• Карповик (Carp Rod): двухчастное удилище 3.60-3.90 м (12-13 ft), тест 3.0-3.5 lbs (быстрый или полупараболический строй).\n• Катушка: силовая Big Pit 6000-10000 или с байтраннером (Baitrunner).\n• Основная леска: монофил 0.28-0.35 мм с высокой абразивоустойчивостью + конусный шок-лидер 0.50 мм.\n• Монтажи (Carp Rig): Безопасная клипса (Safety Clip), Инлайн (In-line), Флэт-Метод (Flat Method Feeder), Вертолет (Chod Rig / Ronnie Rig).\n• Волосяная оснастка (Hair Rig) с карповыми крючками №4-8 из толстой кованой проволоки.\n• Электронные сигнализаторы поклевки со свингерами на род-поде.",
            tackleAndRodsEn = "• Carp rods 12-13ft (3.0-3.5 lb curve).\n• Big Pit reel 6000-10000 with baitrunner.\n• Mono line 0.30-0.35mm + shock leader.\n• Rigs: Safety Clip, Flat Method, Chod / Ronnie rig with Hair Rig hooks #4-8.\n• Electronic bite alarms with swingers on rod pod.",
            tackleAndRodsKa = "• კარპის ანკესი 3.6-3.9მ, ტესტი 3.0-3.5 lbs.\n• Big Pit კოჭა 6000-10000 ბაიტრანერით.\n• მონოფილური ძუა 0.30-0.35მმ + შოკ-ლიდერი.\n• ფლეტ-მეთოდი და თმის მონტაჟი (Hair Rig).\n• ელექტრონული სიგნალიზატორები.",
            habitatAndSpotsRu = "Глубокие ямы с выходом на илисто-песчаные поливы, граница зарослей кувшинок и тростника, коряжник, бровки затопленных русел.",
            habitatAndSpotsEn = "Deep holes with plateaus, reed margins, sunken trees, gravel bars.",
            habitatAndSpotsKa = "ღრმა ორმოები, ლერწმის სანაპირო ზოლი, ჩაძირული ხეები.",
            tacticsAndSecretsRu = "Обильный точечный закорм точки лова (спомбом / ракетой). Идеальная маскировка лески на дне. Терпеливое выжидание поклевки «паровоза».",
            tacticsAndSecretsEn = "Accurate spod feeding, bait placement on clean bottom spots, hair-rigged presentation.",
            tacticsAndSecretsKa = "სპოდით წერტილოვანი კვება, სატყუარის ფსკერზე სწორი დადება.",
            rating = 5
        ),

        // 5. Карась серебряный и золотой
        FreshwaterFish(
            id = "crucian",
            nameRu = "Карась серебряный / золотой",
            nameEn = "Crucian Carp & Prussian Carp",
            nameKa = "კარასი (ქაშაყი/ოქროსფერი)",
            latinName = "Carassius carassius / gibelio",
            fishType = FreshwaterFishType.PEACEFUL,
            primaryWaterType = WaterBodyType.LAKE_POND,
            iconEmoji = "🐟",
            typicalSizeWeightRu = "200 - 900 г (крупный карась-лапоть до 1.5-2.5 кг)",
            typicalSizeWeightEn = "200 - 900 g (large specimens up to 2 kg)",
            typicalSizeWeightKa = "200 - 900 გ (2 კგ-მდე)",
            biteCalendar = listOf(0, 0, 1, 3, 3, 3, 3, 3, 3, 2, 1, 0),
            bestHoursRu = "Утренняя заря (05:00-09:00) и предзакатные вечерние часы (17:30-21:00). Летом часто активно клюет в самую жару у камыша на манку.",
            bestHoursEn = "Dawn (05:00-09:00) and pre-sunset (17:30-21:00). Warm afternoons near lilies.",
            bestHoursKa = "დილის (05:00-09:00) და საღამოს (17:30-21:00) საათები.",
            baitsAndLuresRu = "• Навозный красный червь (с чесночным или анисовым дипом).\n• Манная болтушка (с добавлением ванили, укропа, чеснока или мёда).\n• Перловка распаренная в термосе с панировочными сухарями.\n• Сладкая кукуруза, тесто, хлебный мякиш.\n• Опарыш белый и красный (пучком по 3-5 шт).\n• Прикормка: панировочные сухари, подсолнечный жмых (макуха), геркулес, какао.",
            baitsAndLuresEn = "• Red compost worms with garlic/anise scent.\n• Semolina dough (manna) with honey or garlic.\n• Steamed barley pearls, sweetcorn.\n• Maggots cluster (3-5 pcs).\n• Sunflower seed cake (makuha) groundbait.",
            baitsAndLuresKa = "• ნაკელის წითელი ჭია ნივრის ან ანისულის არომატით.\n• მანის ცომი ვანილით ან ნივრით.\n• მოხარშული ქერი, ტკბილი სიმინდი, ოპარიში.\n• მზესუმზირის კოპტონი (მაკუხა).",
            tackleAndRodsRu = "• Маховая поплавочная удочка 4-6 м с чувствительным перовым или веретенообразным поплавком 0.8-2.0 г.\n• Фидер / Пикер (Picker) 2.7-3.3 м с кормушкой пружиной или флэт 15-30 г.\n• Оснастка «Убийца карася» (3 маленькие пружинки с короткими поводками 4-6 см).\n• Леска основная 0.14-0.18 мм, поводок 0.10-0.12 мм, крючки №10-14 с коротким цевьем.",
            tackleAndRodsEn = "• Whip float rod 4-6m with sensitive quill float 1-2g.\n• Light feeder / picker 2.7-3.3m with mini feeder 20-30g.\n• Main line 0.16mm, hooklength 0.10-0.12mm, hooks #10-14.",
            tackleAndRodsKa = "• ტივტივა ანკესი 4-6მ მგრძნობიარე ტივტივით 1-2გ.\n• მსუბუქი ფიდერი/პიკერი 2.7-3.3მ.\n• ძუა 0.16მმ, სადავე 0.10-0.12მმ.",
            habitatAndSpotsRu = "Заросшие мелководные заливы, окна среди кувшинок и рогоза, прибрежная илистая зона с глубиной 0.5-2 метра.",
            habitatAndSpotsEn = "Weed pockets, water lily openings, silt bottom 0.5-2m depth.",
            habitatAndSpotsKa = "დაჭაობებული ყურეები, დუმფარების შუალედები, 0.5-2მ სიღრმე.",
            tacticsAndSecretsRu = "Поплавок настраивается так, чтобы подпасок и насадка лежали строго на дне. При поклевке карась часто «выкладывает» поплавок плашмя на воду.",
            tacticsAndSecretsEn = "Lay bait right on the silt bottom; watch for the classic 'lift bite' where float lies flat.",
            tacticsAndSecretsKa = "სატყუარა ფსკერზე უნდა იდოს; ტივტივის აწევა ნიშნავს ჩარტყმას.",
            rating = 5
        ),

        // 6. Лещ речной и озёрный
        FreshwaterFish(
            id = "bream",
            nameRu = "Лещ / Подлещик",
            nameEn = "Common Bream",
            nameKa = "კაპარჭინა",
            latinName = "Abramis brama",
            fishType = FreshwaterFishType.PEACEFUL,
            primaryWaterType = WaterBodyType.RIVER,
            iconEmoji = "🐟",
            typicalSizeWeightRu = "800 г - 3 кг (трофейные «бронзовые» лещи до 4-6 кг)",
            typicalSizeWeightEn = "0.8 - 3 kg (bronze trophies up to 5 kg)",
            typicalSizeWeightKa = "0.8 - 3 კგ (5 კგ-მდე)",
            biteCalendar = listOf(1, 1, 2, 3, 3, 3, 3, 3, 3, 2, 2, 1),
            bestHoursRu = "Ночь (23:00-03:00) и раннее утро (04:00-07:30). Крупный лещ – типично ночной кормилец на глубинных столах.",
            bestHoursEn = "Night hours (23:00-03:00) and early morning (04:00-07:30).",
            bestHoursKa = "ღამის საათები (23:00-03:00) და ადრეული დილა.",
            baitsAndLuresRu = "• Бутерброд: пучок мотыля (5-8 шт) + 1-2 белых опарыша.\n• Красный навозный червь чулком или гармошкой.\n• Распаренный горох и консервированная кукуруза.\n• Прикормка: тяжелая, сладкая, пылящая на дне (ароматы: карамель, кориандр, бисквит, ваниль, меласса) с добавлением кормового мотыля.",
            baitsAndLuresEn = "• Cocktail: bunch of bloodworms + 1-2 maggots.\n• Red worms, cooked peas, sweetcorn.\n• Heavy sweet groundbait (caramel, coriander, vanilla) with live bloodworms.",
            baitsAndLuresKa = "• მოტილი + ოპარიში (კოქტეილი).\n• წითელი ჭიაყელა, ბარდა, სიმინდი.\n• ტკბილი არომატული გრუნტბეიტი (კარამელი, ვანილი).",
            tackleAndRodsRu = "• Фидер (Feeder rod): длина 3.60-3.90 м, тест 60-120 г (Medium-Heavy) со сменными вершинками квивертипами 1-2 oz.\n• Катушка: фидерная 4000-5000 с круглой клипсой для фиксации дистанции заброса.\n• Шнур: плетёный PE #0.8 - #1.0 (для четкой фиксации поклевки на течении) + шок-лидер из монофила 0.25 мм.\n• Монтажи: Патерностер Гарднера, Несимметричная петля, Running Feeder.\n• Поводок: флюорокарбон или тонкий монофил 0.10-0.14 мм длиной от 50 до 100 см, крючок №12-16 из тонкой проволоки.",
            tackleAndRodsEn = "• Feeder rod 12-13ft (test 60-120g) with 1-2oz quivertips.\n• Feeder reel 4000 with line clip.\n• Braided line PE #0.8 + mono shock leader.\n• Rigs: Gardner Paternoster, Running Feeder.\n• Long hooklength 50-100cm (0.10-0.14mm), hooks #12-16.",
            tackleAndRodsKa = "• ფიდერი 3.6-3.9მ (ტესტი 60-120გ) ქვივერტიპით.\n• ფიდერის კოჭა 4000.\n• დაწნული ძუა PE #0.8.\n• გარდნერის პატერნოსტერი.\n• გრძელი სადავე 50-100სმ (0.12მმ).",
            habitatAndSpotsRu = "Глубокие речные русловые бровки, ракушечные плато (столы), ямы у глинистых обрывистых берегов, обратные течения за мысами.",
            habitatAndSpotsEn = "Channel drop-offs, mussel beds, deep river holes.",
            habitatAndSpotsKa = "მდინარის კალაპოტის კიდეები, ღრმა ორმოები.",
            tacticsAndSecretsRu = "Обязательный стартовый закорм (5-10 объемных кормушек в одну точку). Точность заброса под клипсу. Классическая поклевка леща – вершинка фидера плавно отстреливает назад.",
            tacticsAndSecretsEn = "Accurate clipped casting to exact mussel edge; 5-10 pre-feed baskets; wait for classic slack-line bite.",
            tacticsAndSecretsKa = "წერტილოვანი კვება კლიფსით; 5-10 საკვებურა საწყის ეტაპზე.",
            rating = 5
        ),

        // 7. Сом европейский (Пресноводный гигант)
        FreshwaterFish(
            id = "wels_catfish",
            nameRu = "Сом европейский (Речной гигант)",
            nameEn = "Wels Catfish",
            nameKa = "ლოქო",
            latinName = "Silurus glanis",
            fishType = FreshwaterFishType.CATFISH_STURGEON,
            primaryWaterType = WaterBodyType.RIVER,
            iconEmoji = "🐋",
            typicalSizeWeightRu = "5 - 30 кг (трофеи свыше 50-100 кг, длина до 2.5 м)",
            typicalSizeWeightEn = "5 - 30 kg (trophies exceed 50-100 kg, up to 2.5m)",
            typicalSizeWeightKa = "5 - 30 კგ (50-100 კგ-მდე, 2.5მ-მდე)",
            biteCalendar = listOf(0, 0, 0, 1, 3, 3, 3, 3, 2, 1, 0, 0),
            bestHoursRu = "Исключительно тёмное время суток: с заката до рассвета (21:00-05:00). В сильную грозу и мутную воду после ливней может кормиться днем.",
            bestHoursEn = "Night hours from sunset to dawn (21:00-05:00). Also during thunderstorms.",
            bestHoursKa = "ღამის საათები მზის ჩასვლიდან განთიადამდე (21:00-05:00).",
            baitsAndLuresRu = "• Пучок крупных выползков (15-25 штук на огромный крюк).\n• Живец: крупный карась, язь, лещ (300-700 г).\n• Мясо ракушки-перловицы, палёная птица (печень/потроха), лягушка, пиявки.\n• Спиннинг: гигантский силикон 6-10 дюймов, тяжелые колебалки 40-70 г, глубоководные крэнки.\n• Ловля на квок (звуковая приманка) с лодки.",
            baitsAndLuresEn = "• Big bunch of nightcrawlers (15-25 worms on large hook).\n• Live baitfish: carp, bream (300-700g).\n• Clam meat, chicken liver, frogs, leeches.\n• Heavy lures: 6-10\" swimbaits, 50g spoons, deep cranks.\n• Clonk (Kwok) boat fishing.",
            baitsAndLuresKa = "• დიდი ჭიაყელების კონა (15-25 ცალი).\n• ცოცხალი დიდი თევზი (300-700გ).\n• მოლუსკის ხორცი, ქათმის ღვიძლი, ბაყაყი.\n• მძიმე ბლეშნები და კვოკი ნავიდან.",
            tackleAndRodsRu = "• Удилище: сверхмощный сомятник 2.40-2.70 м с тестом 100-300 г или 200-500 г (цельный карбон или композит).\n• Катушка: силовая морская безынерционка 6000-10000 с нагрузкой на фрикцион от 15-25 кг или мощный мультипликатор.\n• Шнур: бронебойный PE 8x от 0.40 до 0.60 мм (разрывная нагрузка 40-80 кг).\n• Поводок: кевларовый или флюорокарбон 0.90-1.20 мм (щётка зубов сома перетирает обычную леску за секунды).\n• Кованые сомовьи крючки Owner/Gamakatsu №4/0 - 10/0.",
            tackleAndRodsEn = "• Heavy Catfish rod 8-9ft, test 200-500g.\n• Heavy-duty saltwater spinning reel 6000-10000 or multiplier (drag 15-25kg).\n• Braided line PE 0.40-0.60mm (80-150 lbs).\n• Kevlar or 1.0mm fluorocarbon leader.\n• Forged heavy hooks #4/0-10/0.",
            tackleAndRodsKa = "• მძლავრი ლოქოს ანკესი 2.4-2.7მ, ტესტი 200-500გ.\n• მძლავრი კოჭა 6000-10000 (15-25კგ დატვირთვით).\n• დაწნული ძუა 0.40-0.60მმ (40-80კგ).\n• კევლარის ან 1.0მმ ფლუოროკარბონის სადავე.\n• ნემსკავები №4/0-10/0.",
            habitatAndSpotsRu = "Самые глубокие омуты и ямы рек (10-25 м), подмытые обрывы с вековым коряжником, участки ниже плотин.",
            habitatAndSpotsEn = "Deepest river holes (10-25m), sunken tree jams, below dams.",
            habitatAndSpotsKa = "მდინარის ყველაზე ღრმა მორევები (10-25მ), კაშხლების ქვემოთ.",
            tacticsAndSecretsRu = "Ловля на донные снасти с подводным поплавком (поднимает наживку над дном на 30-50 см). Сплав на лодке с квоком.",
            tacticsAndSecretsEn = "Ledgering with underwater float to lift live bait off bottom; clonking drifting.",
            tacticsAndSecretsKa = "ფსკერული მონტაჟი წყალქვეშა ტივტივით; კვოკით თევზაობა.",
            rating = 5
        ),

        // 8. Форель ручьевая / радужная
        FreshwaterFish(
            id = "trout",
            nameRu = "Форель ручьевая (Пеструшка) / Радужная",
            nameEn = "Brown Trout & Rainbow Trout",
            nameKa = "მდინარის კალმახი",
            latinName = "Salmo trutta fario / Oncorhynchus mykiss",
            fishType = FreshwaterFishType.SALMONID,
            primaryWaterType = WaterBodyType.MOUNTAIN_STREAM,
            iconEmoji = "🍣",
            typicalSizeWeightRu = "300 г - 1.8 кг (озёрная форель и кумжа до 5-8 кг)",
            typicalSizeWeightEn = "300g - 1.8 kg (lake brown trout up to 5-8 kg)",
            typicalSizeWeightKa = "300გ - 1.8 კგ (ტბის კალმახი 5-8 კგ-მდე)",
            biteCalendar = listOf(1, 2, 3, 3, 3, 2, 2, 2, 3, 3, 2, 1),
            bestHoursRu = "Раннее прохладное утро (05:30-09:00) и вечер перед закатом при вылете подёнок и ручейников.",
            bestHoursEn = "Cool morning hours (05:30-09:00) and evening insect hatch.",
            bestHoursKa = "გრილი დილის საათები და საღამო მწერების გაფრენის დროს.",
            baitsAndLuresRu = "• Форелевые колебалки (Area Trout Spoons) 1.2-3.8 г ярких и натуральных расцветок (Forest Pal, Smith Pure, Dohna).\n• Тонущие воблеры минноу 38-50 мм (Smith D-Contact, Duo Spearhead Ryuki, Jackson Trout Tune) для удержания струи.\n• Силиконовые личинки и черви на легких джиг-головках 0.3-1.0 г (Trout Zone Plamp, сырный запах).\n• Нахлыст: сухие мушки (Adams, Caddis, Royal Wulff), мокрые мушки и нимфы (Gold Ribbed Hare's Ear, Pheasant Tail).\n• Натуральные: личинка ручейника (шитик), икра, кузнечик.",
            baitsAndLuresEn = "• Area trout micro-spoons 1.5-3.8g (Smith Pure, Forest Pal).\n• Heavy sinking minnows 38-50mm (D-Contact, Spearhead Ryuki).\n• Scented cheese trout soft lures (Trout Zone).\n• Fly fishing dry flies (Caddis, Adams) and nymphs (Pheasant Tail).\n• Caddis larvae, salmon eggs.",
            baitsAndLuresKa = "• მიკრო-ბლეშნები 1.5-3.8გ.\n• მძიმე მინოუ ვობლერები D-Contact, Ryuki.\n• ყველის არომატიანი სილიკონის მატლები.\n• ნახლისტის მშრალი ბუზები და ნიმფები.",
            tackleAndRodsRu = "• Спиннинг: форелевый стримовый или арийный прутик 1.68-1.98 м с тестом 0.5-5 г или 1-7 г, строй Moderate-Fast (отлично вяжет рывки сильной рыбы без сходов).\n• Катушка: 1000-2000 размера с тончайшим фрикционом (Drag 2-3 кг).\n• Шнур: тончайший PE #0.2 - #0.4 или чистый флюорокарбон 0.12-0.16 мм (невидим в хрустальной горной воде).\n• Нахлыст: удилище 3-5 класса AFTMA, шнур плавающий WF.",
            tackleAndRodsEn = "• Trout stream rod 5'6\"-6'6\", test 0.5-5g or 1-7g, Moderate-Fast.\n• High-end smooth reel 1000-2000.\n• Line: PE #0.2-#0.4 + 0.14mm fluorocarbon or 100% fluoro main.\n• Fly rod: 3-5wt AFTMA with WF floating line.",
            tackleAndRodsKa = "• კალმახის სპინინგი 1.7-2.0მ, ტესტი 0.5-5გ ან 1-7გ.\n• კოჭა 1000-2000.\n• წვრილი ძუა PE #0.2-#0.4 ან ფლუოროკარბონი 0.14მმ.\n• ნახლისტის ანკესი 3-5 კლასი.",
            habitatAndSpotsRu = "Холодные горные реки, пороги, перекаты, приямки за валунами, струи под нависшими кустами и водопадами, проточные чистые озёра.",
            habitatAndSpotsEn = "Cold mountain rivers, pocket water behind boulders, plunge pools below waterfalls, clean alpine lakes.",
            habitatAndSpotsKa = "ცივი მთის მდინარეები, ქვების უკანა მორევები, ჩანჩქერების ძირი.",
            tacticsAndSecretsRu = "Апстрим (заброс вверх по течению с быстрой твичинговой проводкой вниз). Соблюдение строжайшей маскировки (форель видит рыболова за 10-15 метров на берегу).",
            tacticsAndSecretsEn = "Upstream casting with rapid twitch retrieve down-current; stealth approach on riverbank.",
            tacticsAndSecretsKa = "დინების საწინააღმდეგო ტყორცნა (აფსტრიმი); ფრთხილი მოძრაობა ნაპირზე.",
            rating = 5
        ),

        // 9. Голавль (Краснопёрый боец перекатов)
        FreshwaterFish(
            id = "chub",
            nameRu = "Голавль",
            nameEn = "European Chub",
            nameKa = "ქაშაპი",
            latinName = "Squalius cephalus",
            fishType = FreshwaterFishType.PREDATOR,
            primaryWaterType = WaterBodyType.RIVER,
            iconEmoji = "🐟",
            typicalSizeWeightRu = "500 г - 2.5 кг (трофеи до 4 кг)",
            typicalSizeWeightEn = "500g - 2.5 kg (trophies up to 4 kg)",
            typicalSizeWeightKa = "500გ - 2.5 კგ (4 კგ-მდე)",
            biteCalendar = listOf(0, 0, 1, 3, 3, 3, 3, 3, 2, 1, 0, 0),
            bestHoursRu = "Теплые солнечные часы с 11:00 до 17:00 (летом на плюх под ветвями), а также вечерняя зорька перед сумерками.",
            bestHoursEn = "Warm sunny midday (11:00-17:00) under overhang trees; evening twilight.",
            bestHoursKa = "თბილი მზიანი დღის საათები (11:00-17:00) და საღამო.",
            baitsAndLuresRu = "• Крэнки (Crankbaits) 32-45 мм с активной игрой (Jackall Chubby 38, Smith Camion, ZipBaits Hickory, Kosadaka Roger).\n• Микроколебалки 1.5-3.5 г темных расцветок (черный, матовое золото, хаки, жук).\n• Майский жук (хрущ), кузнечик, вишня, пареный горох, корочка хлеба.\n• Спиннинговые вертушки с лепестком Long или Comet №00-1.",
            baitsAndLuresEn = "• Crankbaits 32-45mm (Jackall Chubby, Smith Camion).\n• Dark micro-spoons 1.5-3.5g (black, matte gold, beetle).\n• Maybug (cockchafer), grasshopper, sweet cherry, bread crust.\n• Inline spinners #00-#1.",
            baitsAndLuresKa = "• კრენკები 32-45მმ (Chubby 38, Camion).\n• მიკრო-ბლეშნები 1.5-3.5გ.\n• მაისის ხოჭო, კალია, ალუბალი, პურის ქერქი.\n• მბრუნავი ბლეშნა №0-1.",
            tackleAndRodsRu = "• Лайт спиннинг 2.10-2.40 м с тестом 1-8 г или 2-10 г со средним строем для мягкого дальнего заброса легких крэнков.\n• Катушка: 2000-2500 размера.\n• Шнур: PE #0.4 - #0.6 + метровый поводок из флюорокарбона 0.16-0.20 мм.\n• Поплавочная удочка / бомбарда (сбирулино плавающая 8-15 г для сплава жука на 40-60 метров).",
            tackleAndRodsEn = "• Light spinning 7-8ft, test 2-10g Moderate-Fast.\n• Reel 2000-2500.\n• Line: PE #0.4-#0.6 + 0.18mm fluorocarbon.\n• Sbirolino / Bombarda floating float 10-15g for bug drift.",
            tackleAndRodsKa = "• ლაით სპინინგი 2.1-2.4მ, ტესტი 2-10გ.\n• კოჭა 2000-2500.\n• ძუა PE #0.4-#0.6 + ფლუოროკარბონი 0.18მმ.\n• სბირულინო / ბომბარდა ტივტივა.",
            habitatAndSpotsRu = "Быстрые речные перекаты, струи за опорами мостов, участки под нависшими над водой ивами и дубами, границы быстрины и затишка.",
            habitatAndSpotsEn = "Fast river shallows, rapids, under overhanging willow trees, bridge eddies.",
            habitatAndSpotsKa = "სწრაფი მდინარის ჩქერები, ხიდების ბურჯებთან, ტირიფების ქვეშ.",
            tacticsAndSecretsRu = "Заброс «на плюх» строго под урез берега или ветви. Сплав воблера по течению в перспективную точку с последующей медленной проводкой на снос.",
            tacticsAndSecretsEn = "Splash casting tight against riverbanks; drifting crankbait downriver.",
            tacticsAndSecretsKa = "სატყუარის ჩაგდება ხის ტოტების ძირში; დინებაზე გატარება.",
            rating = 5
        ),

        // 10. Жерех (Речной корсар)
        FreshwaterFish(
            id = "asp",
            nameRu = "Жерех обыкновенный («Речной шереспёр»)",
            nameEn = "Asp",
            nameKa = "ჭერეხი",
            latinName = "Leuciscus aspius",
            fishType = FreshwaterFishType.PREDATOR,
            primaryWaterType = WaterBodyType.RIVER,
            iconEmoji = "⚡",
            typicalSizeWeightRu = "1.5 - 4 кг (трофеи до 6-8 кг)",
            typicalSizeWeightEn = "1.5 - 4 kg (trophies up to 6-8 kg)",
            typicalSizeWeightKa = "1.5 - 4 კგ (6-8 კგ-მდე)",
            biteCalendar = listOf(0, 0, 1, 3, 3, 3, 3, 3, 3, 2, 1, 0),
            bestHoursRu = "Солнечное утро (07:00-11:00) и дневные «котлы» с чайками (14:00-18:00), когда жерех глушит стаи уклейки мощными ударами хвоста.",
            bestHoursEn = "Sunny morning (07:00-11:00) and afternoon feeding blitzes.",
            bestHoursKa = "მზიანი დილა (07:00-11:00) და შუადღის ქვაბები.",
            baitsAndLuresRu = "• Кастмастер (Kastmaster 10-28 г) и пилькеры – рекордсмены по дальности заброса.\n• Топвотеры: стикбейты, уокеры (Megabass Dog-X, ZipBaits Fakie Dog) и попперы.\n• Тейл-спиннеры (Hurricane, UF Studio) 14-24 г.\n• Стримеры и вабики из козьей шерсти (ставится перед блесной на поводке).",
            baitsAndLuresEn = "• Kastmaster & heavy spoons 10-28g for ultra long casting.\n• Topwater walk-the-dog stickbaits & poppers (Dog-X).\n• Tail-spinners 14-24g.\n• Streamers & goat hair flies.",
            baitsAndLuresKa = "• კასტმასტერის ბლეშნები 10-28გ შორი ტყორცნისთვის.\n• უოკერები და პოპერები (სტიკბეითები).\n• ტეილ-სპინერები 14-24გ.\n• სტრიმერები.",
            tackleAndRodsRu = "• Дальнобойный спиннинг: длина 2.70-3.00 м, быстрый или средне-быстрый строй, тест 10-35 г или 15-45 г для сверхдальних забросов на 70-100 метров.\n• Катушка: скоростная безынерционка 3000-4000 (передаточное число 5.8:1 - 6.2:1).\n• Шнур: гладкий 8-жильный PE #0.8 - #1.0 + поводок из флюорокарбона 0.25-0.30 мм.",
            tackleAndRodsEn = "• Long-distance casting rod 9-10ft (test 10-40g).\n• High-speed reel 3000-4000 (gear ratio 6.0:1+).\n• 8-braid line PE #0.8-#1.0 + fluorocarbon leader.",
            tackleAndRodsKa = "• შორი ტყორცნის სპინინგი 2.7-3.0მ (ტესტი 10-40გ).\n• მაღალსიჩქარიანი კოჭა 3000-4000.\n• 8-ძაფიანი გლუვი ძუა PE #0.8-#1.0.",
            habitatAndSpotsRu = "Широкие речные плёсы, песчаные косы, отбойные струи за мысами и островами, граница быстрого течения и водоворотов.",
            habitatAndSpotsEn = "Wide river stretches, sandbars, current seams behind islands.",
            habitatAndSpotsKa = "მდინარის ფართო მონაკვეთები, ქვიშიანი კონცხები.",
            tacticsAndSecretsRu = "Сверхскоростная проводка блесны в верхнем слое воды (10-30 см от поверхности) сразу после приводнения. Точный дальний заброс по всплеску.",
            tacticsAndSecretsEn = "Burn retrieve right below surface immediately upon splashdown.",
            tacticsAndSecretsKa = "სწრაფი გატარება წყლის ზედაპირულ ფენაში.",
            rating = 5
        ),

        // 11. Линь (Золотой затворник заросших озёр)
        FreshwaterFish(
            id = "tench",
            nameRu = "Линь («Царская рыба»)",
            nameEn = "Tench",
            nameKa = "გუწურა (ლინი)",
            latinName = "Tinca tinca",
            fishType = FreshwaterFishType.PEACEFUL,
            primaryWaterType = WaterBodyType.LAKE_POND,
            iconEmoji = "🐡",
            typicalSizeWeightRu = "600 г - 2.5 кг (трофеи до 4-5 кг)",
            typicalSizeWeightEn = "600g - 2.5 kg (trophies up to 4-5 kg)",
            typicalSizeWeightKa = "600გ - 2.5 კგ (4-5 კგ-მდე)",
            biteCalendar = listOf(0, 0, 0, 2, 3, 3, 3, 3, 2, 1, 0, 0),
            bestHoursRu = "Ранний рассвет (04:30-07:30) и вечерние сумерки перед закатом (18:30-21:00). В пасмурную теплую погоду с моросящим дождем.",
            bestHoursEn = "Early dawn (04:30-07:30) and warm evening twilight in calm bays.",
            bestHoursKa = "ადრეული განთიადი (04:30-07:30) და საღამო.",
            baitsAndLuresRu = "• Навозный червь, сдобренный творогом или анисом (насаживается пучком или крупной петлей).\n• Мотыль крупный, опарыш.\n• Распаренный геркулес, консервированная кукуруза, творожное тесто.\n• Прикормка: темная мелкофракционная, подкисший творог, рубленая ряска, жареные семена конопли.",
            baitsAndLuresEn = "• Red compost worms, curd cheese dough.\n• Bunch of bloodworms, maggots.\n• Steamed oats, sweetcorn.\n• Dark groundbait with cottage cheese and hempseed.",
            baitsAndLuresKa = "• ნაკელის ჭიაყელა ხაჭოს არომატით.\n• მოტილი, ოპარიში, მოხარშული შვრია, სიმინდი.\n• მუქი გრუნტბეიტი.",
            tackleAndRodsRu = "• Маховая или матчевая удочка 5-7 м с прочным карбоновым бланком для форсированного вываживания из травы.\n• Леска основная 0.20-0.24 мм (без поводка или с поводком 0.16-0.18 мм).\n• Крючки №8-12 с широким поддевом.\n• Поплавок чувствительный, огруженный в одну точку.",
            tackleAndRodsEn = "• Float/Match rod 16-20ft with strong backbone for weed pulling.\n• Line 0.20-0.24mm mono.\n• Wide gape hooks #8-12.",
            tackleAndRodsKa = "• მტკიცე ტივტივა ანკესი 5-7მ.\n• ძუა 0.20-0.24მმ მონოფილი.\n• ნემსკავები №8-12.",
            habitatAndSpotsRu = "Тихие сильно заросшие заливы озёр, старицы, илистое дно с ковром водорослей, окна в зарослях хвоща и кувшинок на глубине 1-2.5 м.",
            habitatAndSpotsEn = "Heavily weeded lake bays, oxbows, thick lily pads on soft mud bottom.",
            habitatAndSpotsKa = "მცენარეებით დაფარული ტბის ყურეები, ლამიანი ფსკერი.",
            tacticsAndSecretsRu = "Расчистка граблями небольшого пятачка («столика») в траве за день до рыбалки. Долгая и осторожная поклевка (поплавок может дрожать и медленно ползти 2-3 минуты).",
            tacticsAndSecretsEn = "Raking a clean spot in weed beds day before; super patient strike timing.",
            tacticsAndSecretsKa = "სათევზაო ფანჯრის წინასწარ გაწმენდა; მოთმინება ჩარტყმისას.",
            rating = 5
        ),

        // 12. Плотва и Краснопёрка
        FreshwaterFish(
            id = "roach",
            nameRu = "Плотва речная / Краснопёрка",
            nameEn = "Common Roach & Rudd",
            nameKa = "ნაყოფიერა / წითელფარფლა",
            latinName = "Rutilus rutilus / Scardinius erythrophthalmus",
            fishType = FreshwaterFishType.PEACEFUL,
            primaryWaterType = WaterBodyType.ALL,
            iconEmoji = "🐟",
            typicalSizeWeightRu = "100 - 500 г (морская тарань и вобла до 1 кг)",
            typicalSizeWeightEn = "100 - 500 g (large roach up to 1 kg)",
            typicalSizeWeightKa = "100 - 500 გ (1 კგ-მდე)",
            biteCalendar = listOf(2, 2, 3, 3, 3, 3, 3, 3, 3, 3, 2, 2),
            bestHoursRu = "Круглый год весь световой день. Зимой – лучший клёв со льда на мормышку в оттепели.",
            bestHoursEn = "All day all year round; great winter ice fishing.",
            bestHoursKa = "მთელი დღის განმავლობაში მთელი წელი.",
            baitsAndLuresRu = "• Опарыш, мотыль, чернобыльник, личинка репейника.\n• Распаренные зерна перловки, пшеницы, конопли.\n• Манная болтушка, хлебный мякиш, тесто.\n• Летняя мормышка с боковым кивком и безнасадочная зимняя мормышка («гвоздешарик», «чёртик»).",
            baitsAndLuresEn = "• Maggots, bloodworms, casters.\n• Steamed barley, hemp, wheat grains.\n• Semolina dough, bread flake.\n• Winter jigs / mormyshka with tungsten bead.",
            baitsAndLuresKa = "• ოპარიში, მოტილი, პურის ცომი, მოხარშული ქერი.\n• მორმიშკა.",
            tackleAndRodsRu = "• Маховая поплавочная удочка 5-7 м (леска 0.10-0.12 мм, крючок №14-18).\n• Болонская удочка с катушкой для ловли в проводку на течении.\n• Пикер / Легкий фидер с поводком 0.08-0.10 мм.",
            tackleAndRodsEn = "• Whip float rod 16-20ft, 0.10mm line, hooks #16-20.\n• Bolognese rod for river trotting.\n• Light picker with 0.08mm hooklength.",
            tackleAndRodsKa = "• ტივტივა ანკესი 5-7მ, წვრილი ძუა 0.10-0.12მმ.\n• ბოლონეზური ანკესი.\n• პიკერი.",
            habitatAndSpotsRu = "Прибрежная зона, песчано-илистые бровки, граница камыша, медленное и среднее течение.",
            habitatAndSpotsEn = "Margin weed lines, gentle current drop-offs.",
            habitatAndSpotsKa = "სანაპირო ზოლი, ლერწმის კიდეები.",
            tacticsAndSecretsRu = "Регулярный подброс мелких порций прикормки (создание кормового столба мути в толще воды).",
            tacticsAndSecretsEn = "Little-and-often loose feeding to create a falling cloud.",
            tacticsAndSecretsKa = "საკვების მცირე ულუფებით ხშირი მიწოდება.",
            rating = 5
        ),

        // 13. Толстолобик и Белый Амур (Травяной гигант)
        FreshwaterFish(
            id = "silver_carp",
            nameRu = "Толстолобик белый и пестрый / Белый амур",
            nameEn = "Silver Carp & Grass Carp",
            nameKa = "სქელშუბლა / თეთრი ამური",
            latinName = "Hypophthalmichthys molitrix / Ctenopharyngodon idella",
            fishType = FreshwaterFishType.PEACEFUL,
            primaryWaterType = WaterBodyType.LAKE_POND,
            iconEmoji = "🐋",
            typicalSizeWeightRu = "3 - 15 кг (рекордсмены до 25-40 кг)",
            typicalSizeWeightEn = "3 - 15 kg (records up to 25-40 kg)",
            typicalSizeWeightKa = "3 - 15 კგ (25-40 კგ-მდე)",
            biteCalendar = listOf(0, 0, 0, 1, 3, 3, 3, 3, 2, 1, 0, 0),
            bestHoursRu = "Жаркий солнечный полдень и тихие теплые дни с 10:00 до 18:00 при штиле или слабом южном ветре.",
            bestHoursEn = "Hot sunny days (10:00-18:00) during calm weather.",
            bestHoursKa = "ცხელი მზიანი დღეები (10:00-18:00).",
            baitsAndLuresRu = "• Технопланктон (бочонок прессованной смеси: оригинал, клубника, ваниль, мед, анис) – растворяясь, создает облако съедобной мути.\n• На крючки одевается пенопластовый шарик (пенопласт приподнимает крючки прямо в облако взвеси технопланктона).\n• Для Белого амура: стебли тростника, молодой огурец, листья одуванчика, кукуруза.",
            baitsAndLuresEn = "• Technoplankton dissolving compressed cylinders creating feeding cloud.\n• Foam buoyancy balls on hooks.\n• For Grass carp: reed shoots, fresh cucumber, dandelion leaves, corn.",
            baitsAndLuresKa = "• ტექნოპლანქტონის კასრები.\n• ქაფპლასტის ბურთულები ნემსკავებზე.\n• ლერწმის ყლორტები, კიტრი, სიმინდი.",
            tackleAndRodsRu = "• Специализированная снасть «Палочка толстолобика» (тремпель) с большим поплавком грузоподъемностью 40-80 г или донная оснастка.\n• Мощное карповое или фидерное удилище 3.60-3.90 м с тестом до 150-200 г.\n• Силовая катушка 5000-6000 с монофилом 0.35-0.40 мм.\n• Крючки №4-6 из прочной кованой проволоки на коротких поводках из мягкой плетенки 5-7 см.",
            tackleAndRodsEn = "• Trempel rig with 50g technoplankton float.\n• Heavy carp rod 12-13ft (test up to 150g).\n• Big spool reel 5000-6000 with 0.35mm line.\n• Hooks #4-6 on soft braid hooklengths.",
            tackleAndRodsKa = "• ტექნოპლანქტონის სპეციალური მონტაჟი (ტრემპელი).\n• მძლავრი კარპის ანკესი 3.6-3.9მ.\n• კოჭა 5000-6000 ძუით 0.35მმ.",
            habitatAndSpotsRu = "Широкие прогреваемые пруды, водохранилища, открытые участки с цветущей водой и фитопланктоном.",
            habitatAndSpotsEn = "Warm reservoirs, open sunny waters rich in phytoplankton.",
            habitatAndSpotsKa = "თბილი ტბები და წყალსაცავები.",
            tacticsAndSecretsRu = "Толстолобик фильтрует облако мути от технопланктона и случайно втягивает плавающие в нем крючки с пенопластом.",
            tacticsAndSecretsEn = "Fish filters plankton cloud and vacuums in foam-buoyed hooks.",
            tacticsAndSecretsKa = "თევზი ფილტრავს ღრუბელს და ისრუტავს ნემსკავს.",
            rating = 5
        ),

        // 14. Налим (Единственный пресноводный тресковый ночной хищник)
        FreshwaterFish(
            id = "burbot",
            nameRu = "Налим речной («Холодолюбивый ночной охотник»)",
            nameEn = "Burbot",
            nameKa = "ნალიმი",
            latinName = "Lota lota",
            fishType = FreshwaterFishType.PREDATOR,
            primaryWaterType = WaterBodyType.RIVER,
            iconEmoji = "🐟",
            typicalSizeWeightRu = "1 - 4 кг (в сибирских реках до 10-15 кг)",
            typicalSizeWeightEn = "1 - 4 kg (large northern up to 10 kg)",
            typicalSizeWeightKa = "1 - 4 კგ (10 კგ-მდე)",
            // Active in cold months (Oct..Apr), dormant in summer
            biteCalendar = listOf(3, 3, 3, 2, 0, 0, 0, 0, 0, 2, 3, 3),
            bestHoursRu = "Исключительно глухая ночь (с 21:00 до 04:00) в самую ненастную, ветреную погоду, метель, снег с дождём и мороз.",
            bestHoursEn = "Pitch black night (21:00-04:00) during foul weather, rain and freezing blizzards.",
            bestHoursKa = "კუნაპეტი ღამე (21:00-04:00) ქარბუქში და ყინვაში.",
            baitsAndLuresRu = "• Живой или снулый ерш (налпм обожает колючих ершей!), пескарь, плотвичка.\n• Пучок крупных выползков.\n• Кусочки свежей рыбы, куриная или говяжья печень.\n• Зимняя тяжелая стукалка со свинцовой головкой и одинарником (стук по дну в темноте).",
            baitsAndLuresEn = "• Live ruffe (burbot's favorite bait!), gudgeon, small roach.\n• Bunch of nightcrawlers.\n• Fish chunks, fresh liver.\n• Winter bottom clacker spoon.",
            baitsAndLuresKa = "• ცოცხალი ერში და ლიფსიტა.\n• დიდი ჭიაყელები, ღვიძლი.\n• ზამთრის ფსკერზე დამრტყმელი სატყუარა.",
            tackleAndRodsRu = "• Простые донки (закидушки, поставуши) с тяжелым грузилом 60-120 г (чтобы не сносило течением).\n• Основная леска монофил 0.35-0.45 мм (на морозе не режет руки и не путается).\n• Крючки №1-2/0 с длинным цевьем (налим заглатывает наживку до самого желудка).\n• Зимние жерлицы и удочка для отвесного блеснения с жестким хлыстиком.",
            tackleAndRodsEn = "• Heavy ledgering bottom rigs (sinkers 60-120g).\n• Mono line 0.40mm for cold ice conditions.\n• Long shank hooks #1-2/0.\n• Winter tip-ups with wire.",
            tackleAndRodsKa = "• ფსკერული მონტაჟი მძიმე ტყვიით 60-120გ.\n• ძუა 0.40მმ.\n• გრძელტარიანი ნემსკავები.",
            habitatAndSpotsRu = "Глубокие каменистые ямы, закоряженные русловые участки рек с родниковыми холодными ключами, песчано-галечные косы.",
            habitatAndSpotsEn = "Rocky deep holes with cold spring upwellings, gravel river bars.",
            habitatAndSpotsKa = "ქვიანი ღრმა ორმოები ცივი წყაროებით.",
            tacticsAndSecretsRu = "«Чем хуже погода для рыболова, тем лучше клёв налима». Костры на берегу привлекают налима к отмелям.",
            tacticsAndSecretsEn = "The worse the blizzard, the better the burbot bites. Shore bonfires attract them.",
            tacticsAndSecretsKa = "რაც უფრო ცუდი ამინდია, მით უკეთესად კენკავს ნალიმი.",
            rating = 5
        ),

        // 15. Хариус европейский (Парусник быстрых северных и горных рек)
        FreshwaterFish(
            id = "grayling",
            nameRu = "Хариус европейский («Речной парусник»)",
            nameEn = "European Grayling",
            nameKa = "ევროპული ჰარიუსი",
            latinName = "Thymallus thymallus",
            fishType = FreshwaterFishType.SALMONID,
            primaryWaterType = WaterBodyType.MOUNTAIN_STREAM,
            iconEmoji = "🐟",
            typicalSizeWeightRu = "300 г - 1.2 кг (крупный до 2.5 кг)",
            typicalSizeWeightEn = "300g - 1.2 kg (up to 2.5 kg)",
            typicalSizeWeightKa = "300გ - 1.2 კგ (2.5 კგ-მდე)",
            biteCalendar = listOf(1, 1, 2, 3, 3, 3, 3, 3, 3, 3, 2, 1),
            bestHoursRu = "Утро (08:00-12:00) и вечерний закат при массовом вылете насекомых над зеркалом реки.",
            bestHoursEn = "Morning (08:00-12:00) and evening insect rises.",
            bestHoursKa = "დილა (08:00-12:00) და საღამოს მწერების გაფრენა.",
            baitsAndLuresRu = "• Нахлыстовые сухие мушки (Red Tag, Superpupa, Klinkhamer, Griffith's Gnat).\n• Нимфы с вольфрамовыми головками (Copper John, Hare's Ear, Czech Nymph).\n• Мелкие вертушки №00-1 (Mepps Aglia, Smith Niakis) с мушкой на тройнике.\n• Натуральные: личинка ручейника, поденка, муравьи, кузнечик, бокоплав (мормыш).",
            baitsAndLuresEn = "• Dry flies (Red Tag, Klinkhamer, Elk Hair Caddis).\n• Tungsten bead nymphs (Czech nymphs, Copper John).\n• Inline micro-spinners #00-#1 with dressed trebles.\n• Caddis larvae, scuds, terrestrial insects.",
            baitsAndLuresKa = "• ნახლისტის მშრალი ბუზები (Red Tag, Klinkhamer).\n• ვოლფრამის თავიანი ნიმფები.\n• მიკრო-ბლეშნები №00-1.",
            tackleAndRodsRu = "• Нахлыст (Fly Fishing): удилище 3-4 класса AFTMA, длина 8.6-9.6 ft, плавающий шнур WF + конусный подлесок 9 ft с поводком 0.10-0.12 мм.\n• Ультралайт спиннинг 1-5 г для микровертушек.\n• Поплавочная удочка с водоналивным поплавком или бомбардой (сбирулино).",
            tackleAndRodsEn = "• Fly rod 3-4wt AFTMA, WF floating line, tapered leader with 6X/7X tippet.\n• Ultralight spinning 1-5g.\n• Float rod with clear water bubble float.",
            tackleAndRodsKa = "• ნახლისტის ანკესი 3-4 კლასი AFTMA.\n• ულტრალაით სპინინგი 1-5გ.\n• ტივტივა ანკესი ბომბარდით.",
            habitatAndSpotsRu = "Чистейшие горные и таежные реки с каменисто-галечным дном, стремнины ниже перекатов, струи за большими камнями.",
            habitatAndSpotsEn = "Fast crystal-clear gravel rivers, tail-outs of pools, seams behind boulders.",
            habitatAndSpotsKa = "სუფთა მთის მდინარეები ქვიანი ფსკერით.",
            tacticsAndSecretsRu = "Деликатная подача сухой мушки без усов и натяжения шнура (Dead Drift). Хариус молниеносно атакует всплывающее насекомое.",
            tacticsAndSecretsEn = "Drag-free dead drift presentation over fish lies.",
            tacticsAndSecretsKa = "მშრალი ბუზის დინებაზე ბუნებრივი გატარება.",
            rating = 5
        ),

        // 16. Таймень сибирский (Речной тигр Сибири)
        FreshwaterFish(
            id = "taimen",
            nameRu = "Таймень сибирский («Хозяин сибирских рек»)",
            nameEn = "Siberian Taimen (River Wolf)",
            nameKa = "ციმბირული ტაიმენი",
            latinName = "Hucho taimen",
            fishType = FreshwaterFishType.SALMONID,
            primaryWaterType = WaterBodyType.RIVER,
            iconEmoji = "🦈",
            typicalSizeWeightRu = "5 - 30 кг (рекордные до 80 кг / 2 м)",
            typicalSizeWeightEn = "5 - 30 kg (up to 80 kg)",
            typicalSizeWeightKa = "5 - 30 კგ (80 კგ-მდე)",
            biteCalendar = listOf(0, 0, 0, 1, 3, 3, 2, 2, 3, 3, 1, 0),
            bestHoursRu = "Сумерки и глухая ночь (ночная ловля на «мыша»), а также ранний рассвет.",
            bestHoursEn = "Nighttime surface fishing with mouse lures, dusk and dawn.",
            bestHoursKa = "შებინდება და ღამე («თაგვზე» თევზაობა).",
            baitsAndLuresRu = "• Искусственная ночная «мышь» (пенопластовая или меховая поверхностная приманка).\n• Крупные тяжелые колебалки (Kuusamo Professor 115, Смит).\n• Воблеры минноу и составники 140-200 мм.",
            baitsAndLuresEn = "• Surface mouse lures for night fishing.\n• Heavy brass spoons 30-50g.\n• Large jointed swimbaits 150-200mm.",
            baitsAndLuresKa = "• ხელოვნური თაგვი ღამის თევზაობისთვის.\n• მძიმე ბლეშნები 30-50გ.",
            tackleAndRodsRu = "• Мощный двуручный спиннинг 2.7-3.0м (тест 30-100 г), силовая катушка 5000-6000, шнур PE #4-#6 (0.35-0.45 мм).",
            tackleAndRodsEn = "• Heavy spinning rod 30-100g, 5000 size heavy reel, PE 5 braid.",
            tackleAndRodsKa = "• მძლავრი სპინინგი 30-100გ, კოჭა 5000.",
            habitatAndSpotsRu = "Глубокие ямы под скалами, стремнины и слияния таежных рек (Енисей, Лена, Амур, реки Монголии).",
            habitatAndSpotsEn = "Deep boulder pools, river confluences in Siberia and Mongolia.",
            habitatAndSpotsKa = "ღრმა მორევები ციმბირის მდინარეებში.",
            tacticsAndSecretsRu = "Ночная проводка «мыши» по поверхности создает усы на воде, провоцируя оглушительный удар тайменя.",
            tacticsAndSecretsEn = "Nighttime surface waking mouse retrieve triggers aggressive blowups.",
            tacticsAndSecretsKa = "ზედაპირული გატარება ღამით.",
            rating = 5
        ),

        // 17. Большеротый басс (Largemouth Bass)
        FreshwaterFish(
            id = "largemouth_bass",
            nameRu = "Большеротый окунь (Басс / Черный окунь)",
            nameEn = "Largemouth Bass",
            nameKa = "დიდპირიანი ბასი",
            latinName = "Micropterus salmoides",
            fishType = FreshwaterFishType.PREDATOR,
            primaryWaterType = WaterBodyType.LAKE_POND,
            iconEmoji = "🐟",
            typicalSizeWeightRu = "0.8 - 3.5 кг (трофеи до 10 кг)",
            typicalSizeWeightEn = "0.8 - 3.5 kg (up to 10 kg)",
            typicalSizeWeightKa = "0.8 - 3.5 კგ (10 კგ-მდე)",
            biteCalendar = listOf(1, 1, 2, 3, 3, 3, 3, 3, 3, 3, 2, 1),
            bestHoursRu = "Утренние и вечерние часы в теплое время года.",
            bestHoursEn = "Early morning and late afternoon.",
            bestHoursKa = "დილა და საღამო.",
            baitsAndLuresRu = "• Силиконовые черви (Senko / Wacky rig), раки на техасской оснастке (Texas rig).\n• Спиннербейты, чаттербейты, топвотеры (попперы, кроулеры, лягушки по кувшинкам).\n• Крэнкбейты.",
            baitsAndLuresEn = "• Soft plastic stickbaits (Senko Wacky style), Texas rigged craws.\n• Spinnerbaits, chatterbaits, hollow-body topwater frogs.\n• Squarebill crankbaits.",
            baitsAndLuresKa = "• სილიკონის ჭიები (Senko), სპინერბეიტები, ბაყაყები.",
            tackleAndRodsRu = "• Кастинговое удилище Medium-Heavy 6.6-7.2 ft, мультипликаторная катушка (Baitcaster), шнур 20-50 lb или флюорокарбон 14-17 lb.",
            tackleAndRodsEn = "• Medium-Heavy casting rod 7ft, baitcasting reel, 15lb fluorocarbon or 40lb braid.",
            tackleAndRodsKa = "• კასტინგის ანკესი, ბაიტკასტერის კოჭა.",
            habitatAndSpotsRu = "Заросли кувшинок, затопленные коряжники, причалы, камышовые кромки теплых озер и водохранилищ.",
            habitatAndSpotsEn = "Lily pads, heavy vegetation, submerged wood, boat docks.",
            habitatAndSpotsKa = "წყალმცენარეები და ჩაძირული ხეები.",
            tacticsAndSecretsRu = "«Skipping» (заброс лягушки рикошетом под нависшие ветки) и медленная анимация слагов на паузах.",
            tacticsAndSecretsEn = "Skipping lures under boat docks and working hollow frogs over thick mats.",
            tacticsAndSecretsKa = "სატყუარის ზუსტი მიწოდება ხეების ქვეშ.",
            rating = 5
        ),

        // 18. Арапайма гигантская (Пираруку - Амазонка)
        FreshwaterFish(
            id = "arapaima",
            nameRu = "Арапайма гигантская (Пираруку / Амазонка)",
            nameEn = "Giant Arapaima / Pirarucu",
            nameKa = "გიგანტური არაპაიმა",
            latinName = "Arapaima gigas",
            fishType = FreshwaterFishType.PREDATOR,
            primaryWaterType = WaterBodyType.RIVER,
            iconEmoji = "🐉",
            typicalSizeWeightRu = "30 - 150 кг (до 250 кг / 3 м)",
            typicalSizeWeightEn = "30 - 150 kg (up to 250 kg / 3m)",
            typicalSizeWeightKa = "30 - 150 კგ (250 კგ-მდე)",
            biteCalendar = listOf(3, 3, 3, 3, 2, 2, 2, 2, 3, 3, 3, 3),
            bestHoursRu = "Раннее утро и закат в заводях тропических рек бассейна Амазонки.",
            bestHoursEn = "Early morning and late afternoon in Amazonian oxbow lakes.",
            bestHoursKa = "ადრე დილით და საღამოს ამაზონის მდინარეებში.",
            baitsAndLuresRu = "• Крупный живец (тилапия, сомики), свежая рыба.\n• Крупные нахлыстовые стримеры 20-30 см.\n• Тяжелые составные свимбейты и попперы.",
            baitsAndLuresEn = "• Large live baitfish, heavy streamers (10-12 inches), giant poppers and glide baits.",
            baitsAndLuresKa = "• დიდი ცოცხალი თევზი, გიგანტური სტრიმერები.",
            tackleAndRodsRu = "• Тяжелейший кастинговый спиннинг или нахлыст 12-14 класса, шнур PE #8-#10 (80-100 lb), флюорокарбон 100-130 lb.",
            tackleAndRodsEn = "• Heavy big game casting rod or 12-14wt fly rod, 80lb braid with 100lb leader.",
            tackleAndRodsKa = "• უძლიერესი ანკესი, 80-100 lb ძუა.",
            habitatAndSpotsRu = "Озера и старицы бассейна реки Амазонки и Ориноко, медленнотекущие протоки.",
            habitatAndSpotsEn = "Oxbow lakes, slow backwaters of Amazon and Orinoco basins.",
            habitatAndSpotsKa = "ამაზონის წყნარი ტბები და ყურეები.",
            tacticsAndSecretsRu = "Арапайма дышит атмосферным воздухом. Выслеживается по характерному выходу и всплеску на поверхности.",
            tacticsAndSecretsEn = "Sight-casting when the fish surfaces to breathe atmospheric air.",
            tacticsAndSecretsKa = "თევზაობა ზედაპირზე ჰაერის ჩასუნთქვის მომენტში.",
            rating = 5
        ),

        // 19. Павлиний окунь / Тукунаре (Peacock Bass)
        FreshwaterFish(
            id = "peacock_bass",
            nameRu = "Павлиний окунь (Тукунаре / Амазонка)",
            nameEn = "Peacock Bass (Tucunaré)",
            nameKa = "ფარშავანგისებრი ბასი",
            latinName = "Cichla ocellaris",
            fishType = FreshwaterFishType.PREDATOR,
            primaryWaterType = WaterBodyType.RIVER,
            iconEmoji = "🐠",
            typicalSizeWeightRu = "2 - 8 кг (трофеи до 13 кг)",
            typicalSizeWeightEn = "2 - 8 kg (up to 13 kg)",
            typicalSizeWeightKa = "2 - 8 კგ (13 კგ-მდე)",
            biteCalendar = listOf(3, 3, 3, 3, 2, 2, 2, 2, 3, 3, 3, 3),
            bestHoursRu = "Солнечные дневные часы, яркий свет активизирует охотничий инстинкт.",
            bestHoursEn = "Bright sunny daylight hours.",
            bestHoursKa = "მზიანი დღის საათები.",
            baitsAndLuresRu = "• Пропеллерные поверхностные приманки (Woodchopper, Rip Roller 5.5\"), попперы, агрессивные воблеры-минноу.",
            baitsAndLuresEn = "• Propeller woodchopper surface lures, loud poppers, minnow plugs.",
            baitsAndLuresKa = "• პროპელერიანი ზედაპირული სატყუარები, პოპერები.",
            tackleAndRodsRu = "• Кастинговый спиннинг Heavy 6.0-6.6 ft с быстрым строем, шнур PE #5-#6 (50-65 lb).",
            tackleAndRodsEn = "• Heavy action casting rod, high-speed reel, 50-65lb braided line.",
            tackleAndRodsKa = "• მძიმე კასტინგის სპინინგი, 50-65 lb ძუა.",
            habitatAndSpotsRu = "Песчаные косы, затопленный тропический лес, лагуны рек Рио-Негро и Амазонка.",
            habitatAndSpotsEn = "Submerged timber, sandbars and lagoons of Rio Negro.",
            habitatAndSpotsKa = "რიო-ნეგროს და ამაზონის ლაგუნები.",
            tacticsAndSecretsRu = "Яростные мощные рывки топвотером создают громкий свист и фонтаны брызг, провоцируя безумную атаку тукунаре.",
            tacticsAndSecretsEn = "Violent ripping of propeller lures creates noise that triggers furious strikes.",
            tacticsAndSecretsKa = "სატყუარის აგრესიული გატარება შხეფებით.",
            rating = 5
        ),

        // 20. Пиранья краснобрюхая (Red-Bellied Piranha)
        FreshwaterFish(
            id = "piranha",
            nameRu = "Пиранья краснобрюхая (Амазонка)",
            nameEn = "Red-Bellied Piranha",
            nameKa = "წითელმუცლიანი პირანია",
            latinName = "Pygocentrus nattereri",
            fishType = FreshwaterFishType.PREDATOR,
            primaryWaterType = WaterBodyType.RIVER,
            iconEmoji = "🦷",
            typicalSizeWeightRu = "0.3 - 1.5 кг (до 35 см)",
            typicalSizeWeightEn = "0.3 - 1.5 kg (up to 35 cm)",
            typicalSizeWeightKa = "0.3 - 1.5 კგ (35 სმ-მდე)",
            biteCalendar = listOf(3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3),
            bestHoursRu = "Весь день, особенно в затененных прибрежных участках под деревьями.",
            bestHoursEn = "All day in shaded backwaters.",
            bestHoursKa = "მთელი დღე ჩრდილში.",
            baitsAndLuresRu = "• Кусочки свежего сырого мяса, полоски рыбы, блестящие вертушки и ложки.",
            baitsAndLuresEn = "• Raw fresh meat chunks, fish strips, metallic shiny spinners.",
            baitsAndLuresKa = "• უმი ხორცის ნაჭრები, თევზის ნაჭრები.",
            tackleAndRodsRu = "• Спиннинг или простая удочка с **обязательным прочным стальным поводком** (зубы пираньи как лезвие срезают монолеску).",
            tackleAndRodsEn = "• Medium rod with steel wire trace (razor-sharp teeth instantly cut monofilament).",
            tackleAndRodsKa = "• ანკესი ფოლადის სადავით.",
            habitatAndSpotsRu = "Затоны, медленные реки, протоки и старицы Южной Америки.",
            habitatAndSpotsEn = "South American freshwater rivers and flooded forests.",
            habitatAndSpotsKa = "სამხრეთ ამერიკის მდინარეები.",
            tacticsAndSecretsRu = "Быстрая подсечка при малейшем ударе. Извлекать крючок только щипцами или экстрактором!",
            tacticsAndSecretsEn = "Instant hookset on strike. Always use pliers to unhook.",
            tacticsAndSecretsKa = "სწრაფი ამოკვრა, ნემსკავის ამოღება მხოლოდ ხელსაწყოთი.",
            rating = 4
        ),

        // 21. Тигровая рыба Голиаф (Goliath Tigerfish - Африка)
        FreshwaterFish(
            id = "goliath_tigerfish",
            nameRu = "Большая тигровая рыба Голиаф (Река Конго)",
            nameEn = "Goliath Tigerfish (Congo River Monster)",
            nameKa = "გოლიათი ვეფხისებრი თევზი",
            latinName = "Hydrocynus goliath",
            fishType = FreshwaterFishType.PREDATOR,
            primaryWaterType = WaterBodyType.RIVER,
            iconEmoji = "🦷",
            typicalSizeWeightRu = "10 - 45 кг (рекорд до 70 кг / 1.5 м с зубами до 3.5 см)",
            typicalSizeWeightEn = "10 - 45 kg (up to 70 kg, dagger teeth up to 3.5cm)",
            typicalSizeWeightKa = "10 - 45 კგ (70 კგ-მდე)",
            biteCalendar = listOf(3, 3, 3, 3, 2, 2, 2, 2, 3, 3, 3, 3),
            bestHoursRu = "Рассвет и закат на мощных порогах и стремнинах реки Конго.",
            bestHoursEn = "Dawn and dusk around heavy river rapids.",
            bestHoursKa = "განთიადი და მზის ჩასვლა მდინარე კონგოს ჭორომებში.",
            baitsAndLuresRu = "• Крупный живец, воблеры-минноу 160-200 мм (Rapala Super Shad Rap), тяжелые колеблющиеся блесны.",
            baitsAndLuresEn = "• Live baitfish, large deep-diving minnow plugs, heavy silver spoons.",
            baitsAndLuresKa = "• ცოცხალი თევზი, დიდი ვობლერები.",
            tackleAndRodsRu = "• Сверхмощный спиннинг для тропиков, шнур PE #6-#8, **титановый или многожильный стальной поводок 100 lb**.",
            tackleAndRodsEn = "• Heavy duty tropical spinning rod, 65lb braid, 100lb titanium wire leader.",
            tackleAndRodsKa = "• მძლავრი სპინინგი, ტიტანის 100 lb სადავე.",
            habitatAndSpotsRu = "Бурные стремнины, пороги и водовороты реки Конго и озера Танганьика в Африке.",
            habitatAndSpotsEn = "Torrential rapids and deep eddy lines of Congo River basin.",
            habitatAndSpotsKa = "აფრიკის მდინარე კონგოს ჭორომები.",
            tacticsAndSecretsRu = "Атакует с невероятной силой на течении. Зубы способны перекусить пополам крупную рыбу.",
            tacticsAndSecretsEn = "Lightning strike in heavy turbulent water. Razor sharp teeth.",
            tacticsAndSecretsKa = "ელვისებური შეტევა მორევებში.",
            rating = 5
        ),

        // 22. Нильский окунь (Nile Perch - Африка)
        FreshwaterFish(
            id = "nile_perch",
            nameRu = "Нильский окунь (Озеро Виктория & Река Нил)",
            nameEn = "Nile Perch",
            nameKa = "ნილოსის ქორჭილა",
            latinName = "Lates niloticus",
            fishType = FreshwaterFishType.PREDATOR,
            primaryWaterType = WaterBodyType.LAKE_POND,
            iconEmoji = "🐟",
            typicalSizeWeightRu = "15 - 80 кг (рекордные до 200 кг / 2 м)",
            typicalSizeWeightEn = "15 - 80 kg (up to 200 kg)",
            typicalSizeWeightKa = "15 - 80 კგ (200 კგ-მდე)",
            biteCalendar = listOf(3, 3, 3, 3, 2, 2, 2, 2, 3, 3, 3, 3),
            bestHoursRu = "Утренние и вечерние часы вблизи скалистых берегов и островов.",
            bestHoursEn = "Morning and late afternoon around rocky drops.",
            bestHoursKa = "დილა და საღამო კლდოვან ნაპირებთან.",
            baitsAndLuresRu = "• Глубоководные троллинговые воблеры 180-250 мм (Halco Sorcerer, Rapala Magnum), живая тилапия.",
            baitsAndLuresEn = "• Deep diving trolling plugs 18-25cm (Halco Sorcerer), live tilapia.",
            baitsAndLuresKa = "• ღრმაწყლიანი ტროლინგის ვობლერები, ცოცხალი ტილაპია.",
            tackleAndRodsRu = "• Троллинговый или кастинговый спиннинг 50-80 lb, мультипликаторная катушка, шнур PE #6 (60-80 lb).",
            tackleAndRodsEn = "• Heavy 50-80lb trolling rod, lever drag multiplier, 65-80lb braid.",
            tackleAndRodsKa = "• ტროლინგის მძლავრი ანკესი.",
            habitatAndSpotsRu = "Озеро Виктория, озеро Насер, река Нил, каменистые свалы на глубинах 5-30 м.",
            habitatAndSpotsEn = "Lake Victoria, Lake Nasser, Nile River drop-offs.",
            habitatAndSpotsKa = "ვიქტორიას ტბა და მდინარე ნილოსი.",
            tacticsAndSecretsRu = "Троллинг вдоль бровки на глубине 6-12 метров или вертикальная ловля на живца.",
            tacticsAndSecretsEn = "Trolling along underwater structure at 6-12m depth.",
            tacticsAndSecretsKa = "ტროლინგი ფსკერის რელიეფის გასწვრივ.",
            rating = 5
        ),

        // 23. Аллигаторов панцирник (Alligator Gar - Сев. Америка)
        FreshwaterFish(
            id = "alligator_gar",
            nameRu = "Аллигаторова щука (Миссисипский панцирник)",
            nameEn = "Alligator Gar",
            nameKa = "ალიგატორისებრი ჯავშნოსანი",
            latinName = "Atractosteus spatula",
            fishType = FreshwaterFishType.PREDATOR,
            primaryWaterType = WaterBodyType.RIVER,
            iconEmoji = "🐊",
            typicalSizeWeightRu = "20 - 100 кг (до 150 кг / 3 м)",
            typicalSizeWeightEn = "20 - 100 kg (up to 150 kg / 3m)",
            typicalSizeWeightKa = "20 - 100 კგ (150 კგ-მდე)",
            biteCalendar = listOf(1, 1, 2, 3, 3, 3, 3, 3, 3, 2, 1, 1),
            bestHoursRu = "Жаркий полдень и солнечные часы в тихих протоках и старицах.",
            bestHoursEn = "Hot sunny midday hours.",
            bestHoursKa = "ცხელი შუადღე.",
            baitsAndLuresRu = "• Целая крупная рыба (карп, кефаль, лещ) со срезанной чешуей, поплавочная оснастка.",
            baitsAndLuresEn = "• Whole large baitfish (carp, mullet), heavy float rigs.",
            baitsAndLuresKa = "• მთლიანი დიდი თევზი, ტივტივიანი მონტაჟი.",
            tackleAndRodsRu = "• Сверхпрочный карповый или морской бланк, шнур 80-100 lb, **стальной поводок 150 lb** (панцирная чешуя и двойной ряд зубов).",
            tackleAndRodsEn = "• Heavy big game rod, 80-100lb braid with 150lb single strand wire.",
            tackleAndRodsKa = "• უძლიერესი ანკესი ფოლადის სადავით.",
            habitatAndSpotsRu = "Реки Миссисипи, Тринити (Техас), Луизиана, мутные медленные протоки и заливы.",
            habitatAndSpotsEn = "Trinity River (Texas), Mississippi basin, slow bayous.",
            habitatAndSpotsKa = "მისისიპის აუზის მდინარეები.",
            tacticsAndSecretsRu = "Панцирник долго заглатывает добычу. После поклевки дают смотать 20-30 метров лески перед мощной подсечкой.",
            tacticsAndSecretsEn = "Allow fish to run 20-30 yards to swallow the bait before hard set.",
            tacticsAndSecretsKa = "დაყოვნება ამოკვრამდე.",
            rating = 5
        ),

        // 24. Белый амур (Grass Carp)
        FreshwaterFish(
            id = "grass_carp",
            nameRu = "Белый амур (Травяной карп)",
            nameEn = "Grass Carp",
            nameKa = "თეთრი ამური",
            latinName = "Ctenopharyngodon idella",
            fishType = FreshwaterFishType.PEACEFUL,
            primaryWaterType = WaterBodyType.LAKE_POND,
            iconEmoji = "🌿",
            typicalSizeWeightRu = "3 - 18 кг (до 35 кг)",
            typicalSizeWeightEn = "3 - 18 kg (up to 35 kg)",
            typicalSizeWeightKa = "3 - 18 კგ (35 კგ-მდე)",
            biteCalendar = listOf(0, 0, 1, 2, 3, 3, 3, 3, 2, 1, 0, 0),
            bestHoursRu = "Теплые солнечные дни (10:00-17:00), когда рыба греется у поверхности.",
            bestHoursEn = "Warm sunny days (10:00-17:00).",
            bestHoursKa = "თბილი მზიანი დღეები.",
            baitsAndLuresRu = "• Молодой камыш, огурец, пучок клевера, консервированная кукуруза, плавающие бойлы (Pop-up), хлебная корка.",
            baitsAndLuresEn = "• Reeds, cucumber, sweetcorn, tiger nuts, floating crust, pop-up boilies.",
            baitsAndLuresKa = "• ლერწამი, კიტრი, სიმინდი, პურის ქერქი.",
            tackleAndRodsRu = "• Карповое удилище 3.6-3.9м (тест 3.5 lb), карповая катушка с байтраннером, леска 0.32-0.38 мм.",
            tackleAndRodsEn = "• Carp rod 12-13ft 3.5lb TC, baitrunner reel, mono 0.35mm.",
            tackleAndRodsKa = "• კობრის ანკესი 3.6-3.9მ, ბაიტრანერის კოჭა.",
            habitatAndSpotsRu = "Заросшие водной растительностью озера, пруды, каналы и водохранилища.",
            habitatAndSpotsEn = "Weedy lakes, reservoirs, drainage canals.",
            habitatAndSpotsKa = "მცენარეებით დაფარული ტბები და არხები.",
            tacticsAndSecretsRu = "Амур очень пуглив. Ловят на плавающую корочку хлеба или волос с кукурузой в окнах травы.",
            tacticsAndSecretsEn = "Surface crust fishing or hair-rigged sweetcorn near reed beds.",
            tacticsAndSecretsKa = "ზედაპირზე ტივტივა პურის ქერქით თევზაობა.",
            rating = 4
        ),

        // 25. Змееголов северный (Northern Snakehead)
        FreshwaterFish(
            id = "snakehead",
            nameRu = "Змееголов северный (Бронированный хищник)",
            nameEn = "Northern Snakehead",
            nameKa = "გველთავა თევზი",
            latinName = "Channa argus",
            fishType = FreshwaterFishType.PREDATOR,
            primaryWaterType = WaterBodyType.LAKE_POND,
            iconEmoji = "🐍",
            typicalSizeWeightRu = "1.5 - 7 кг (до 12 кг)",
            typicalSizeWeightEn = "1.5 - 7 kg (up to 12 kg)",
            typicalSizeWeightKa = "1.5 - 7 კგ (12 კგ-მდე)",
            biteCalendar = listOf(0, 0, 0, 1, 3, 3, 3, 3, 2, 1, 0, 0),
            bestHoursRu = "Жаркие солнечные дни в самой гуще водорослей и кувшинок.",
            bestHoursEn = "Hot sunny days in thick weeds.",
            bestHoursKa = "ცხელი მზიანი დღეები ბალახებში.",
            baitsAndLuresRu = "• Полые незацепляющиеся силиконовые лягушки (Hollow Body Frogs), мыши, спиннербейты.",
            baitsAndLuresEn = "• Hollow body weedless frogs, mice, heavy buzzbaits.",
            baitsAndLuresKa = "• სილიკონის ბაყაყები, ბაზბეიტები.",
            tackleAndRodsRu = "• Сверхжесткий кастинговый «змееголовый» спиннинг (Heavy/Extra Heavy), плетеный шнур PE #6-#8 (60-80 lb) без поводка.",
            tackleAndRodsEn = "• Extra Heavy Snakehead casting rod, 65-80lb straight braid.",
            tackleAndRodsKa = "• უხისტი კასტინგის სპინინგი, 60-80 lb ძუა.",
            habitatAndSpotsRu = "Мелководные сильно заросшие озера, рисовые чеки, заводи рек Амура и Сырдарьи.",
            habitatAndSpotsEn = "Shallow weed-choked lakes, lily pads, flooded fields.",
            habitatAndSpotsKa = "მცენარეებით დაფარული თავთხელი ტბები.",
            tacticsAndSecretsRu = "Проводка силиконовой лягушки по ковру травы. После взрывной атаки выждать 2 секунды и подсекать изо всех сил.",
            tacticsAndSecretsEn = "Hop frogs across weed mats. Pause 2 seconds after strike before crushing hookset.",
            tacticsAndSecretsKa = "ბაყაყის გატარება წყალმცენარეების ხალიჩაზე.",
            rating = 5
        )
    )
}
