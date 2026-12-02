package com.example.data.model

import com.example.util.AppLanguage

enum class FishCategory(val titleRu: String, val titleEn: String, val titleKa: String) {
    ALL("Все виды", "All Species", "ყველა სახეობა"),
    PREDATORS("Хищные", "Predators", "მტაცებლები"),
    BOTTOM_ROCKFISH("Донные и Рокфишинг", "Bottom & Rockfishing", "ფსკერული და როკფიშინგი"),
    MULLETS("Кефалевые", "Mullets", "კეფალისებრნი"),
    COASTAL("Прибрежные стайные", "Coastal Schooling", "სანაპირო გუნდური"),
    DANGEROUS("Ядовитые / Осторожно!", "Venomous / Caution", "შხამიანი / სიფრთხილე")
}

data class BlackSeaFish(
    val id: String,
    val nameRu: String,
    val nameEn: String,
    val nameKa: String,
    val latinName: String,
    val category: FishCategory,
    val iconEmoji: String,
    val depthRu: String,
    val bestWavesMeters: String,
    val dietRu: String,
    val dietEn: String,
    val dietKa: String,
    val tackleAndBaitsRu: String,
    val tackleAndBaitsEn: String,
    val tackleAndBaitsKa: String,
    val weatherAndConditionsRu: String,
    val weatherAndConditionsEn: String,
    val weatherAndConditionsKa: String,
    val monthsActiveRu: String,
    val monthsActiveEn: String,
    val monthsActiveKa: String,
    val activityRating: Int, // 1..5
    val safetyWarningRu: String? = null,
    val safetyWarningEn: String? = null,
    val safetyWarningKa: String? = null
) {
    fun getName(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> nameRu
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.GEORGIAN -> nameKa
    }

    fun getDiet(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> dietRu
        AppLanguage.ENGLISH -> dietEn
        AppLanguage.GEORGIAN -> dietKa
    }

    fun getTackleAndBaits(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> tackleAndBaitsRu
        AppLanguage.ENGLISH -> tackleAndBaitsEn
        AppLanguage.GEORGIAN -> tackleAndBaitsKa
    }

    fun getWeather(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> weatherAndConditionsRu
        AppLanguage.ENGLISH -> weatherAndConditionsEn
        AppLanguage.GEORGIAN -> weatherAndConditionsKa
    }

    fun getMonths(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> monthsActiveRu
        AppLanguage.ENGLISH -> monthsActiveEn
        AppLanguage.GEORGIAN -> monthsActiveKa
    }

    fun getWarning(lang: AppLanguage): String? = when (lang) {
        AppLanguage.RUSSIAN -> safetyWarningRu
        AppLanguage.ENGLISH -> safetyWarningEn
        AppLanguage.GEORGIAN -> safetyWarningKa
    }

    val isDangerous: Boolean
        get() = category == FishCategory.DANGEROUS || safetyWarningRu != null

    fun getCategoryName(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> category.titleRu
        AppLanguage.ENGLISH -> category.titleEn
        AppLanguage.GEORGIAN -> category.titleKa
    }
}

object BlackSeaFishDatabase {
    val allFish: List<BlackSeaFish> = listOf(
        // 1. Ставрида черноморская
        BlackSeaFish(
            id = "mackerel",
            nameRu = "Ставрида черноморская",
            nameEn = "Black Sea Horse Mackerel",
            nameKa = "შავი ზღვის სტავრიდა",
            latinName = "Trachurus mediterraneus ponticus",
            category = FishCategory.COASTAL,
            iconEmoji = "🐟",
            depthRu = "3 - 25 м (толща воды и придонный слой)",
            bestWavesMeters = "0.2 - 0.7 м (легкая рябь / прибой)",
            dietRu = "Зоопланктон, мелкие ракообразные (мизиды, бокоплавы), молодь хамсы, шпрота и песчанки.",
            dietEn = "Zooplankton, small crustaceans, mysids, juvenile anchovy, sprat and sand lance.",
            dietKa = "ზოოპლანქტონი, მცირე კიბოსნაირები, ქაფშიის და შპროტის ლიფსიტები.",
            tackleAndBaitsRu = "• Самодур (Сабики) на 6-10 крючков с люрексом и флюорокарбоном 0.14-0.18 мм.\n• Ультралайт спиннинг (0.5-4г) + силиконовые слаги (Marukyu Isome, Berkley Gulp, светящийся в UV розовый/шартрез).\n• Микропилькеры 3-7г с ассист-хуком.",
            tackleAndBaitsEn = "• Sabiki rig with 6-10 luminescent fly hooks.\n• Ultralight spinning 0.5-4g with UV glow soft plastics.\n• Micro-pilkers 3-7g with assist hooks.",
            tackleAndBaitsKa = "• სამოდური (საბიკი) 6-10 ნემსკავით.\n• ულტრალაით სპინინგი 0.5-4გ სილიკონის სატყუარებით.\n• მიკროპილკერი 3-7გ.",
            weatherAndConditionsRu = "Штиль или небольшое волнение до 0.6 м. Чистая и прозрачная вода. Пик активности: на рассвете (05:00-08:00) и в сумерках/ночью под фонарями пирсов (19:00-23:00). При падении давления опускается глубже.",
            weatherAndConditionsEn = "Calm or slight swell up to 0.6m. Clear water. Active at dawn and sunset/night near pier lights.",
            weatherAndConditionsKa = "მშვიდი ზღვა ან მსუბუქი ღელვა 0.6მ-მდე. გამჭვირვალე წყალი. აქტიურია განთიადზე და საღამოს.",
            monthsActiveRu = "Май – Декабрь (Пик активности: Август, Сентябрь, Октябрь, Ноябрь).",
            monthsActiveEn = "May – December (Peak: August to November).",
            monthsActiveKa = "მაისი – დეკემბერი (პიკი: აგვისტო – ნოემბერი).",
            activityRating = 5
        ),

        // 2. Кефаль / Лобан
        BlackSeaFish(
            id = "loban_mullet",
            nameRu = "Кефаль-Лобан / Сингиль / Остронос",
            nameEn = "Flathead Grey Mullet / Striped Mullet",
            nameKa = "კეფალი-ლობანი / სინგოლი",
            latinName = "Mugil cephalus / Chelon auratus",
            category = FishCategory.MULLETS,
            iconEmoji = "🐠",
            depthRu = "0.5 - 5 м (мелководные бухты, пляжи, лиманы)",
            bestWavesMeters = "0.3 - 0.8 м (легкий нагонный прибой)",
            dietRu = "Детрит (донный органический ил), перифитон (обрастания скал), мелкие черви нереис, диатомовые водоросли.",
            dietEn = "Detritus (organic bottom silt), rock algae periphyton, Nereis polychaete worms.",
            dietKa = "დეტრიტი, ზღვის წყალმცენარეები, ნერეისის ჭიები.",
            tackleAndBaitsRu = "• Кефалевая донная снасть с пенопластовыми поплавками у крючков (поднимает наживку над дном на 10-20 см).\n• Поплавочная удочка 5-7м (леска 0.16-0.20, крючки №5-7).\n• Насадка №1: Морской червь (Нереис), хлебный мякиш, свежая килька.",
            tackleAndBaitsEn = "• Mullet bottom rig with buoyant green/red foam floats raising hooks off bottom.\n• Long Bolognese float rod.\n• Best bait: Live marine ragworm (Nereis), bread paste.",
            tackleAndBaitsKa = "• კეფალის ფსკერული მონტაჟი პენოპლასტის ტივტივებით.\n• ტივტივიანი ანკესი 5-7მ.\n• სატყუარა: ზღვის ჭია (ნერეისი), პურის ცომი.",
            weatherAndConditionsRu = "Умеренно теплая солнечная погода, легкий прибойный ветер в берег (поднимает со дна корм). При штиле пуглива. Клюет с 07:00 до 18:00.",
            weatherAndConditionsEn = "Sunny warm weather with light onshore wind stirring food. Active 07:00 to 18:00.",
            weatherAndConditionsKa = "მზიანი თბილი ამინდი, ნაპირისკენ მიმართული მსუბუქი ნიავი. აქტიურია 07:00-დან 18:00-მდე.",
            monthsActiveRu = "Апрель – Ноябрь (Лучший ход: Июль, Август, Сентябрь, Октябрь).",
            monthsActiveEn = "April – November (Peak run: July to October).",
            monthsActiveKa = "აპრილი – ნოემბერი (პიკი: ივლისი – ოქტომბერი).",
            activityRating = 5
        ),

        // 3. Пеленгас
        BlackSeaFish(
            id = "pelengas",
            nameRu = "Пеленгас (Дальневосточная кефаль)",
            nameEn = "So-iuy Mullet / Redlip Mullet",
            nameKa = "პელენგასი",
            latinName = "Planiliza haematocheilus",
            category = FishCategory.MULLETS,
            iconEmoji = "🐟",
            depthRu = "1 - 8 м (песчаные косы, прибойная зона, устья рек)",
            bestWavesMeters = "0.4 - 1.0 м (мутная прибойная волна)",
            dietRu = "Донный органический детрит, моллюски, ракообразные, полихеты (черви нереис).",
            dietEn = "Organic silt detritus, small bivalves, marine worms.",
            dietKa = "ფსკერის ორგანული დეტრიტი, მოლუსკები, ნერეისი.",
            tackleAndBaitsRu = "• Серфовое удилище 3.9-4.5м (тест 100-200г) для дальнего заброса за 2-ю или 3-ю прибойную волну (80-120 м).\n• Донный монтаж с яркими пенопластовыми поплавками (красный/зеленый).\n• Наживка: исключительно свежий живой нереис.",
            tackleAndBaitsEn = "• Surfcasting rod 3.9-4.5m for 100m+ casts past breaker waves.\n• Heavy bottom rig with colored foam floats.\n• Bait: Fresh live Nereis worm.",
            tackleAndBaitsKa = "• სერფკასტინგის ანკესი 3.9-4.5მ შორი ტყორცნისთვის.\n• ფსკერული მონტაჟი მკვეთრი ტივტივებით.\n• სატყუარა: ცოცხალი ნერეისი.",
            weatherAndConditionsRu = "Южный, юго-западный нагонный ветер, волна с белыми барашками (0.5-1.0 м), слегка мутная вода у берега. Отлично берет утром и перед закатом.",
            weatherAndConditionsEn = "Onshore wind, wave crests (0.5-1.0m), slightly turbid coastal surf.",
            weatherAndConditionsKa = "სამხრეთის ნაპირისკენული ქარი, ტალღები (0.5-1.0მ).",
            monthsActiveRu = "Март – Ноябрь (Пик: Май – Июнь и Сентябрь – Октябрь).",
            monthsActiveEn = "March – November (Peak: May-June & Sept-Oct).",
            monthsActiveKa = "მარტი – ნოემბერი (პიკი: მაისი-ივნისი და სექტემბერი-ოქტომბერი).",
            activityRating = 4
        ),

        // 4. Сарган черноморский
        BlackSeaFish(
            id = "garfish",
            nameRu = "Сарган черноморский (Морская щука)",
            nameEn = "Black Sea Garfish / Needlefish",
            nameKa = "სარგანი (ზღვის ნემსთევზა)",
            latinName = "Belone belone euxini",
            category = FishCategory.PREDATORS,
            iconEmoji = "🐬",
            depthRu = "0.2 - 2 м (самый верхний поверхностный слой моря)",
            bestWavesMeters = "0.1 - 0.6 м (прозрачная чистая вода)",
            dietRu = "Мелкая рыбешка: хамса, атерина, шпрот, молодь ставриды, рачки-бокоплавы.",
            dietEn = "Small baitfish: European anchovy, silversides, sprat, juvenile mackerel.",
            dietKa = "წვრილი თევზი: ქაფშია, ათერინა, შპროტი.",
            tackleAndBaitsRu = "• Сбирулино (Бомбарда) плавающая 25-40г + длинный флюорокарбоновый поводок 1.5-2.2 м (0.12-0.16 мм) с крючком с длинным цевьем.\n• Пилькеры узкие ('игла') 10-18г с шелковой нитью (без крючка) или мелким тройником.\n• Наживка: Очищенная свежая креветка, полоска филе курицы или хамсы.",
            tackleAndBaitsEn = "• Floating Bombarda (Sbirolino) 25-40g with 2m fluorocarbon trace.\n• Slim needle casting lures.\n• Bait: Peeled raw shrimp, strip of chicken breast or anchovy fillet.",
            tackleAndBaitsKa = "• მცურავი ბომბარდა 25-40გ 2მ ფლუოროკარბონის სადავით.\n• ვიწრო პილკერები.\n• სატყуარა: გასუფთავებული კრევეტი, ქათმის ფილე.",
            weatherAndConditionsRu = "Солнечная теплая погода без сильного ветра. Кристально чистая вода. Клюет весь световой день с 08:00 до 19:00, особенно на закате. Не любит муть после шторма.",
            weatherAndConditionsEn = "Sunny calm weather, crystal clear water. Biting all daylight hours until sunset.",
            weatherAndConditionsKa = "მზიანი მშვიდი ამინდი, კამკამა წყალი. აქტიურია მზის ჩასვლამდე.",
            monthsActiveRu = "Август – Декабрь (Самый активный клев: Сентябрь, Октябрь, Ноябрь).",
            monthsActiveEn = "August – December (Prime season: September, October, November).",
            monthsActiveKa = "აგვისტო – დეკემბერი (საუკეთესო პერიოდი: სექტემბერი-ნოემბერი).",
            activityRating = 5
        ),

        // 5. Луфарь
        BlackSeaFish(
            id = "bluefish",
            nameRu = "Луфарь (Черноморская пиранья)",
            nameEn = "Bluefish",
            nameKa = "ლუფარი",
            latinName = "Pomatomus saltatrix",
            category = FishCategory.PREDATORS,
            iconEmoji = "🦈",
            depthRu = "1 - 15 м (охотится стаями в толще воды)",
            bestWavesMeters = "0.4 - 1.2 м (умеренная волна, охотится за стаями рыбы)",
            dietRu = "Агрессивный верховой хищник: ставрида, хамса, шпрот, сарган, кефаль, кальмары.",
            dietEn = "Aggressive predator: horse mackerel, anchovy, sprats, needlefish.",
            dietKa = "აგრესიული მტაცებელი: სტავრიდა, ქაფშია, სარგანი.",
            tackleAndBaitsRu = "• Спиннинг Fast (тест 10-35г) с обязательным титановым или струнным поводком (острые зубы режут любую леску!).\n• Приманки: Пилькеры 15-30г, тонущие минноу, попперы, волкеры.\n• Натуральная снасть: самодур на крупного луфаря с насадкой филе ставриды.",
            tackleAndBaitsEn = "• Fast spinning 10-35g with titanium tooth-proof wire leader.\n• Metal casting jigs 15-30g, minnows, topwater poppers.\n• Bait: Fresh mackerel strip.",
            tackleAndBaitsKa = "• სწრაფი სპინინგი 10-35გ ფოლადის სადავით (ბასრი კბილები აქვს).\n• პილკერები 15-30გ, ვობლერები, პოპერები.",
            weatherAndConditionsRu = "Утренние и вечерние сумерки (05:30-07:30 и 18:30-21:00). Пасмурная ветреная погода, нагонный ветер, волна. Во время 'котлов' луфарь выбивает малька на поверхность.",
            weatherAndConditionsEn = "Low-light twilight (dawn & dusk). Overcast windy weather with surface feeding frenzies.",
            weatherAndConditionsKa = "დილის და საღამოს ბინდი. ქარიანი ამინდი ტალღებით.",
            monthsActiveRu = "Август – Ноябрь (Главный ход 'стригунка' и крупного луфаря: Сентябрь-Октябрь).",
            monthsActiveEn = "August – November (Peak season: September & October).",
            monthsActiveKa = "აგვისტო – ნოემბერი (პიკი: სექტემბერ-ოქტომბერში).",
            activityRating = 5
        ),

        // 6. Барабуля / Султанка
        BlackSeaFish(
            id = "red_mullet",
            nameRu = "Барабуля / Султанка",
            nameEn = "Red Mullet / Striped Goatfish",
            nameKa = "ბარაბულკა / სულთანკა",
            latinName = "Mullus barbatus ponticus",
            category = FishCategory.BOTTOM_ROCKFISH,
            iconEmoji = "🐠",
            depthRu = "3 - 25 м (песчаное и илистое дно)",
            bestWavesMeters = "0.1 - 0.5 м (спокойное море, легкая волна)",
            dietRu = "Бентосные беспозвоночные: мелкие рачки, моллюски, морские черви нереис и пескожил, которых находит усиками в грунте.",
            dietEn = "Benthic invertebrates: polychaetes (Nereis), small crustaceans, mollusks probed via barbels.",
            dietKa = "ფსკერის უხერხემლოები, პატარა კიბორჩხალები, ნერეისი.",
            tackleAndBaitsRu = "• Донная снасть (пикер / легкий фидер) с 2-3 крючками на коротких поводках прямо у дна.\n• Микроджиг 1.5-3г с пассивным силиконом (слаг/червь) с волочением по песчаному дну.\n• Наживка: Червь нереис, кусочки морского рачка, очищенная креветка.",
            tackleAndBaitsEn = "• Light feeder / bottom rig with small hooks on bottom.\n• Micro-jig dragging scented worms across sand.\n• Bait: Nereis ragworm, shrimp pieces.",
            tackleAndBaitsKa = "• მსუბუქი ფიდერი / ფსკერული მონტაჟი.\n• მიკროჯიგი სილიკონის ჭიით.\n• სატყუარა: ნერეისი, კრევეტი.",
            weatherAndConditionsRu = "Теплое спокойное море, солнечная ясная погода, песчаное дно рядом с пирсами и пляжами. Активна с раннего утра (06:00) до полудня.",
            weatherAndConditionsEn = "Calm warm sea, sunny day over sandy bottom. Active morning till noon.",
            weatherAndConditionsKa = "თბილი მშვიდი ზღვა, მზიანი ამინდი ქვიშიან ფსკერზე. აქტიურია დილიდან.",
            monthsActiveRu = "Май – Ноябрь (Массовый ход к берегу: Сентябрь, Октябрь).",
            monthsActiveEn = "May – November (Best shoreline run: September & October).",
            monthsActiveKa = "მაისი – ნოემბერი (საუკეთესო პერიოდი: სექტემბერი-ოქტომბერი).",
            activityRating = 4
        ),

        // 7. Скорпена / Морской ёрш (Осторожно! Ядовитые шипы)
        BlackSeaFish(
            id = "scorpionfish",
            nameRu = "Скорпена / Морской ёрш",
            nameEn = "Black Scorpionfish",
            nameKa = "სკორპენა (ზღვის მორიელი)",
            latinName = "Scorpaena porcus",
            category = FishCategory.DANGEROUS,
            iconEmoji = "🐡",
            depthRu = "1 - 15 м (каменистые гряды, валуны, бетонные волнорезы)",
            bestWavesMeters = "0.1 - 0.6 м (ночной штиль или слабая волна)",
            dietRu = "Ночной засадный хищник: крабы, креветки, бычки, мелкая рыба, зазевавшаяся у дна.",
            dietEn = "Nocturnal ambush predator: crabs, shrimps, gobies, small bottom fishes.",
            dietKa = "ღამის მტაცებელი: კიბორჩხალები, კრევეტები, ღორჯოები.",
            tackleAndBaitsRu = "• Рокфишинг (Rockfishing): спиннинг 0.5-7г, джиг-головка 1.5-4г с крупным съедобным силиконом (ракообразные, твистеры, черви с сильным запахом кальмара/рыбы).\n• Донка / поплавок у камней с насадкой креветки, филе рыбы или мяса мидии.",
            tackleAndBaitsEn = "• Rockfishing: light jig head 1.5-4g with scented craws/grubs.\n• Bottom bait rig with shrimp or fish strip near boulders.",
            tackleAndBaitsKa = "• როკფიშინგ სპინინგი 0.5-7გ, ჯიგი 1.5-4გ არომატიზებული სილიკონით.\n• ფსკერული ანკესი კრევეტით.",
            weatherAndConditionsRu = "Строго темное время суток: с 20:30 до 03:00. В штиль или при небольшой прибрежной ряби. Днем прячется в расщелинах камней.",
            weatherAndConditionsEn = "Nighttime only (20:30 - 03:00). Calm or slight ripple, rocks and breakwaters.",
            weatherAndConditionsKa = "მხოლოდ ღამით (20:30-დან 03:00-მდე). ქვებთან და ნაპირის პირსებთან.",
            monthsActiveRu = "Май – Ноябрь (Пик активности в теплой воде: Июль, Август, Сентябрь, Октябрь).",
            monthsActiveEn = "May – November (Peak warm water: July to October).",
            monthsActiveKa = "მაისი – ნოემბერი (პიკი: ივლისი – ოქტომბერი).",
            activityRating = 5,
            safetyWarningRu = "⚠️ ОПАСНО! Колючки спинного и жаберных плавников содержат токсичный яд. При уколе возникает сильная жгучая боль и отек. Брать рыбу только за нижнюю губу липгрипом или тряпкой!",
            safetyWarningEn = "⚠️ CAUTION: Dorsal and opercular spines contain venom. Stings cause severe pain and swelling. Handle with lip grip or thick towel.",
            safetyWarningKa = "⚠️ ყურადღება! ზურგის ეკლები შეიცავს შხამს. იწვევს ძლიერ ტკივილს. დაიჭირეთ ტუჩის დამჭერით."
        ),

        // 8. Тёмный горбыль
        BlackSeaFish(
            id = "dark_corvina",
            nameRu = "Тёмный горбыль (Черноморский корвина)",
            nameEn = "Brown Meagre / Corvina",
            nameKa = "შავი გორბილი",
            latinName = "Sciaena umbra",
            category = FishCategory.BOTTOM_ROCKFISH,
            iconEmoji = "🐟",
            depthRu = "3 - 20 м (скальные гроты, глубокие свалы, внешняя сторона волнорезов)",
            bestWavesMeters = "0.2 - 0.7 м",
            dietRu = "Крупные ракообразные (крабы, раки-кроты, креветки), донные моллюски, мелкая придонная рыба.",
            dietEn = "Large crustaceans (crabs, mud shrimps), mollusks, small bottom fish.",
            dietKa = "კიბორჩხალები, კრევეტები, მოლუსკები, წვრილი თევზი.",
            tackleAndBaitsRu = "• Мощный рокфишинговый спиннинг или донная снасть с прочным флюорокарбоновым поводком 0.25-0.30 мм (горбыль сразу уходит в камни!).\n• Джиг-головка 3-7г с крупными слагами и раками 2.5-3.5 дюйма.\n• Насадка: Живой краб-плавунец, рак-крот (упогебия), крупная сырая креветка.",
            tackleAndBaitsEn = "• Heavy rockfishing rod (fluorocarbon 0.25-0.30mm to prevent break-offs in rocks).\n• Jig head 3-7g with 3\" soft craws.\n• Bait: Live small crab, mud shrimp, king prawn.",
            tackleAndBaitsKa = "• მძლავრი როკფიშინგ სპინინგი გამძლე სადავით.\n• ჯიგი 3-7გ სილიკონის კიბორჩხალით.\n• სატყუარა: ცოცხალი კიბო, დიდი კრევეტი.",
            weatherAndConditionsRu = "Глубокая ночь (22:00 - 04:00). Тихое море, чистая вода без сильной мути. Издает характерные звуки (ворчание) под водой.",
            weatherAndConditionsEn = "Midnight hours (22:00 - 04:00). Calm clear water near submerged reef drop-offs.",
            weatherAndConditionsKa = "შუაღამე (22:00-დან 04:00-მდე). მშვიდი გამჭვირვალე ზღვა.",
            monthsActiveRu = "Июнь – Октябрь (Лучшие месяцы: Июль, Август, Сентябрь).",
            monthsActiveEn = "June – October (Best: July, August, September).",
            monthsActiveKa = "ივნისი – ოქტომბერი (საუკეთესოა: ივლისი-სექტემბერი).",
            activityRating = 4
        ),

        // 9. Морской карась / Ласкирь
        BlackSeaFish(
            id = "seabream_laskir",
            nameRu = "Морской карась / Ласкирь",
            nameEn = "Annular Seabream",
            nameKa = "ზღვის კარასი / ლასკირი",
            latinName = "Diplodus annularis",
            category = FishCategory.COASTAL,
            iconEmoji = "🐠",
            depthRu = "1 - 12 м (каменистые отмели, водоросли, опоры пирсов)",
            bestWavesMeters = "0.2 - 0.6 м",
            dietRu = "Всеядный: мелкие ракушки (мидии), морские черви, рачки, зеленые водоросли, объедает наросты на камнях.",
            dietEn = "Omnivorous: small bivalves, polychaetes, amphipods, green algae.",
            dietKa = "ყოვლისმჭამელი: მიდიები, ზღვის ჭიები, კიბოსნაირები, წყალმცენარეები.",
            tackleAndBaitsRu = "• Легкая поплавочная удочка с чувствительным поплавком.\n• Дроп-шот или микроджиг с мелкими крючками №8-12 (у карася маленький рот с острыми резцами).\n• Насадка: Мясо мидии, кусочки креветки, нереис, силиконовые черви с запахом.",
            tackleAndBaitsEn = "• Light float tackle or micro drop-shot with small sturdy hooks.\n• Bait: Mussel meat, peeled prawn bits, Nereis.",
            tackleAndBaitsKa = "• მსუბუქი ტივტივიანი ანკესი, მიკრო დროპ-შოტი.\n• სატყუარა: მიდიის ხორცი, კრევეტი, ნერეისი.",
            weatherAndConditionsRu = "Теплые солнечные дни, прогретая вода от +18°C. Клюет с утра до вечера у прибрежных камней и волноломов.",
            weatherAndConditionsEn = "Warm sunny days, water temp above 18°C. Active all day near reefs.",
            weatherAndConditionsKa = "თბილი მზიანი დღეები, აქტიურია მთელი დღის განმავლობაში.",
            monthsActiveRu = "Май – Октябрь (Пик: Июль, Август, Сентябрь).",
            monthsActiveEn = "May – October (Peak: July to September).",
            monthsActiveKa = "მაისი – ოქტომბერი (პიკი: ივლისი-სექტემბერი).",
            activityRating = 4
        ),

        // 10. Морской дракончик (СМЕРТЕЛЬНО ОПАСНЫЙ ЯД)
        BlackSeaFish(
            id = "greater_weever",
            nameRu = "Морской дракончик (Змейка)",
            nameEn = "Greater Weever",
            nameKa = "ზღვის დრაკონი (შხამიანი)",
            latinName = "Trachinus draco",
            category = FishCategory.DANGEROUS,
            iconEmoji = "🐉",
            depthRu = "3 - 30 м (песчаное дно, зарывается в песок)",
            bestWavesMeters = "0.2 - 0.7 м",
            dietRu = "Засадный хищник песчаного дна: мелкая рыба (хамса, песчанка, бычки), ракообразные.",
            dietEn = "Ambush sand predator: small fish, sand lances, gobies, shrimps.",
            dietKa = "ქვიშის მტაცებელი: წვრილი თევზი, ღორჯო, კრევეტები.",
            tackleAndBaitsRu = "Попадается при ловле ставриды на самодур, донку или пилькер у дна на песчаных участках.",
            tackleAndBaitsEn = "Accidentally caught on Sabiki rigs or bottom baits over sandy seabed.",
            tackleAndBaitsKa = "ხშირად ებმება სამოდურზე ან ფსკერულზე ქვიშიან ფსკერზე.",
            weatherAndConditionsRu = "Летнее и осеннее время, теплая вода, песчаные пляжи и отмели.",
            weatherAndConditionsEn = "Summer and autumn over sandy shallow waters.",
            weatherAndConditionsKa = "ზაფხული და შემოდგომა ქვიშიან ფსკერზე.",
            monthsActiveRu = "Май – Ноябрь.",
            monthsActiveEn = "May – November.",
            monthsActiveKa = "მაისი – ნოემბერი.",
            activityRating = 2,
            safetyWarningRu = "☠️ КРАЙНЕ ОПАСНО! САМАЯ ЯДОВИТАЯ РЫБА ЧЁРНОГО МОРЯ! Черный спинной плавник и шипы на жаберных крышках содержат сильнейший гемолитический и нейротропный яд. Укол вызывает дикую нестерпимую боль, отек, судороги, потерю сознания! НИКОГДА НЕ ТРОГАТЬ РУКАМИ! Срезать леску или брать специальным длинным захватом!",
            safetyWarningEn = "☠️ EXTREMELY DANGEROUS! MOST VENOMOUS FISH IN BLACK SEA! Black dorsal spines inflict severe venomous stings causing excruciating pain, swelling, and shock. NEVER TOUCH BARE-HANDED!",
            safetyWarningKa = "☠️ უაღრესად საშიშია! შავი ზღვის ყველაზე შხამიანი თევზი! ზურგის შავი ეკლები შეიცავს ძლიერ შხამს. არასდროს შეეხოთ ხელით!"
        ),

        // 11. Черноморский калкан (Камбала)
        BlackSeaFish(
            id = "turbot_kalkan",
            nameRu = "Черноморский калкан (Камбала)",
            nameEn = "Black Sea Turbot",
            nameKa = "შავი ზღვის კალკანი (კამბალა)",
            latinName = "Scophthalmus maeoticus",
            category = FishCategory.BOTTOM_ROCKFISH,
            iconEmoji = "🐡",
            depthRu = "5 - 70 м (песчано-ракушечное глубокое дно)",
            bestWavesMeters = "0.5 - 1.5 м (любит послештормовую тягу)",
            dietRu = "Донные рыбы (бычки, хамса, шпрот, барабуля), крабы, крупные моллюски.",
            dietEn = "Bottom fish (gobies, anchovy, sprat, red mullet), crabs, mollusks.",
            dietKa = "ფსკერის თევზები (ღორჯო, ქაფშია, ბარაბულკა), კიბორჩხალები.",
            tackleAndBaitsRu = "• Мощный серфкастинг или ловля с катера на глубоких банках.\n• Оснастка с крупными крючками №1/0-3/0 на толстом поводке 0.35-0.45 мм.\n• Насадка: Целая свежая хамса, шпрот, полоска свежей ставриды или пупок бычка.",
            tackleAndBaitsEn = "• Heavy surfcasting or boat rig with 1/0-3/0 forged hooks.\n• Bait: Whole fresh sprat, anchovy, or horse mackerel fillet.",
            tackleAndBaitsKa = "• მძიმე სერფკასტინგი ან ნავიდან თევზაობა დიდ სიღრმეზე.\n• სატყუარა: მთლიანი ახალი ქაფშია, შპროტი, სტავრიდა.",
            weatherAndConditionsRu = "Холодное время года или осенне-весенний период. После шторма, когда придонная муть смывает рачков и мелкую рыбу. Клюет ночью и на рассвете.",
            weatherAndConditionsEn = "Cold season / post-storm swell moving seabed food. Biting at night & dawn.",
            weatherAndConditionsKa = "ცივი სეზონი, შტორმის შემდგომი პერიოდი. აქტიურია ღამით.",
            monthsActiveRu = "Октябрь – Апрель (Пик весеннего и осеннего хода к берегам).",
            monthsActiveEn = "October – April (Peak coastal approach: Autumn & Spring).",
            monthsActiveKa = "ოქტომბერი – აპრილი (შემოდგომა-გაზაფხული).",
            activityRating = 3
        ),

        // 12. Бычок (Кругляк, Кнут, Мартовик)
        BlackSeaFish(
            id = "goby",
            nameRu = "Бычок (Кругляк, Кнут / Мартовик)",
            nameEn = "Black Sea Gobies (Round / Giant Goby)",
            nameKa = "ღორჯო (მარტოვიკი)",
            latinName = "Neogobius melanostomus / Mesogobius batrachocephalus",
            category = FishCategory.COASTAL,
            iconEmoji = "🐟",
            depthRu = "0.5 - 20 м (камни, плиты, ракушечник, пирсы)",
            bestWavesMeters = "0.1 - 0.8 м",
            dietRu = "Моллюски (мидии, сердцевидки), черви, ракообразные, мелкая рыбешка.",
            dietEn = "Mussels, worms, amphipods, small fish.",
            dietKa = "მიდიები, ჭიები, კიბოსნაირები, ლიფსიტა.",
            tackleAndBaitsRu = "• Донная удочка (закидушка) с 2-3 крючками и грузилом на конце.\n• Поплавочная удочка у пирсов.\n• Насадка: Мясо мидии, куриное мясо/сердечки, червь, кусочки рыбы.",
            tackleAndBaitsEn = "• Simple bottom ledger rig with 2 hooks.\n• Bait: Mussel, raw chicken heart, worm, fish belly.",
            tackleAndBaitsKa = "• მარტივი ფსკერული მონტაჟი 2 ნემსკავით.\n• სატყუარა: მიდია, ქათმის ხორცი, ჭია.",
            weatherAndConditionsRu = "Клюет практически в любую погоду, кроме шторма. Весна и осень — активнейший клев в течение всего дня.",
            weatherAndConditionsEn = "Bites in almost any weather condition throughout daylight hours.",
            weatherAndConditionsKa = "კენკავს თითქმის ნებისმიერ ამინდში.",
            monthsActiveRu = "Круглый год (Особенно активен: Март, Апрель, Май, Сентябрь, Октябрь).",
            monthsActiveEn = "All year round (Best: March to May, Sept-Oct).",
            monthsActiveKa = "მთელი წელი (განსაკუთრებით: მარტი-მაისი, სექტემბერი-ოქტომბერი).",
            activityRating = 5
        ),

        // 13. Морской окунь / Смарида
        BlackSeaFish(
            id = "smaris",
            nameRu = "Морской окунь (Смарида / Зеленуха)",
            nameEn = "Picarel / Smaris",
            nameKa = "ზღვის ქორჭილა (სმარიდა)",
            latinName = "Spicara smaris",
            category = FishCategory.COASTAL,
            iconEmoji = "🐠",
            depthRu = "5 - 30 м (каменисто-водорослевые участки)",
            bestWavesMeters = "0.1 - 0.5 м",
            dietRu = "Планктонные рачки, мелкие полихеты, личинки моллюсков.",
            dietEn = "Planktonic crustaceans, small worms, molluscan larvae.",
            dietKa = "პლანქტონური კიბოსნაირები, ჭიები.",
            tackleAndBaitsRu = "• Самодур с мелкими крючками (№14-16) и яркими бусинками.\n• Поплавочная удочка с тонкой леской 0.12 мм.\n• Насадка: Кусочки морского червя, мясо креветки, мотыль.",
            tackleAndBaitsEn = "• Fine Sabiki rig or delicate float tackle.\n• Bait: Small worm pieces, fresh shrimp meat.",
            tackleAndBaitsKa = "• წვრილი სამოდური, ტივტივა.\n• სატყუარა: ნერეისი, კრევეტი.",
            weatherAndConditionsRu = "Тихая прохладная или теплая погода, чистая вода. Клюет стаями днем.",
            weatherAndConditionsEn = "Calm clear waters, daytime schooling bites.",
            weatherAndConditionsKa = "მშვიდი კამკამა წყალი.",
            monthsActiveRu = "Апрель – Ноябрь.",
            monthsActiveEn = "April – November.",
            monthsActiveKa = "აპრილი – ნოემბერი.",
            activityRating = 3
        ),

        // 14. Черноморский мерланг / Пикша
        BlackSeaFish(
            id = "whiting_merlang",
            nameRu = "Мерланг черноморский (Пикша)",
            nameEn = "Black Sea Whiting",
            nameKa = "მერლანგი (შავი ზღვის ვირთევზა)",
            latinName = "Merlangius merlangus euxinus",
            category = FishCategory.BOTTOM_ROCKFISH,
            iconEmoji = "🐟",
            depthRu = "20 - 80 м (холодолюбивая глубоководная рыба)",
            bestWavesMeters = "0.2 - 0.8 м",
            dietRu = "Хамса, шпрот, ракообразные (мизиды, крабики), морские черви.",
            dietEn = "Anchovy, sprat, crustaceans, marine worms.",
            dietKa = "ქაფშია, შპროტი, კიბოსნაირები.",
            tackleAndBaitsRu = "• Глубоководный самодур с тяжелым грузилом (60-120г) при ловле с катера.\n• Донная ярусная снасть.\n• Наживка: Кусочки хамсы, ставриды, червь.",
            tackleAndBaitsEn = "• Deep boat Sabiki with heavy lead 60-120g.\n• Bait: Cut anchovy, sprat.",
            tackleAndBaitsKa = "• ღრმაწყლოვანი სამოდური მძიმე ტყვიით ნავიდან.",
            weatherAndConditionsRu = "Холодная вода (до +12°C). Зимой и ранней весной подходит ближе к берегу, летом уходит на глубину за термоклин.",
            weatherAndConditionsEn = "Cold water species. Approaches shore in winter/spring, deep in summer.",
            weatherAndConditionsKa = "ცივი წყლის მოყვარული თევზი.",
            monthsActiveRu = "Октябрь – Май (Зимний сезон).",
            monthsActiveEn = "October – May (Winter season).",
            monthsActiveKa = "ოქტომბერი – მაისი.",
            activityRating = 4
        ),

        // 15. Катран (Черноморская акула)
        BlackSeaFish(
            id = "katran_shark",
            nameRu = "Катран (Черноморская акула)",
            nameEn = "Spiny Dogfish (Black Sea Shark)",
            nameKa = "კატრანი (შავი ზღვის ზვიგენი)",
            latinName = "Squalus acanthias ponticus",
            category = FishCategory.PREDATORS,
            iconEmoji = "🦈",
            depthRu = "15 - 90 м (открытое море, глубины)",
            bestWavesMeters = "0.3 - 1.0 м",
            dietRu = "Стайные пелагические и донные рыбы: шпрот, хамса, мерланг, ставрида, сельдь, кальмары.",
            dietEn = "Pelagic schooling fish: sprat, anchovy, whiting, horse mackerel.",
            dietKa = "შპროტი, ქაფშია, მერლანგი, სტავრიდა.",
            tackleAndBaitsRu = "• Мощный морской троллинговый спиннинг или бортовая донка с лодки.\n• Стальной поводок обязательно, крупные кованые крючки 2/0-5/0.\n• Насадка: Крупная целая ставрида, сельдь, куски скумбрии.",
            tackleAndBaitsEn = "• Heavy offshore boat tackle with steel trace.\n• Bait: Whole fresh mackerel, herring.",
            tackleAndBaitsKa = "• მძიმე საზღვაო ანკესი ფოლადის სადავით ნავიდან.",
            weatherAndConditionsRu = "Холодная морская вода, открытая акватория вдали от берега (от 1-3 миль). Вечер, ночь и рассвет.",
            weatherAndConditionsEn = "Offshore deep cold waters. Evening and night.",
            weatherAndConditionsKa = "ღრმა ცივი წყლები ნაპირიდან შორს.",
            monthsActiveRu = "Апрель – Май и Октябрь – Декабрь.",
            monthsActiveEn = "April-May & Oct-Dec.",
            monthsActiveKa = "აპრილი-მაისი და ოქტომბერ-დეკემბერი.",
            activityRating = 3,
            safetyWarningRu = "⚠️ Перед каждым из двух спинных плавников имеются острые ядовитые шипы (колючки). Будьте осторожны при извлечении крючка!",
            safetyWarningEn = "⚠️ Sharp mildly venomous spines located before both dorsal fins. Handle with care.",
            safetyWarningKa = "⚠️ ზურგის ფარფლებთან აქვს მჭრელი ეკლები."
        ),

        // 16. Морской кот / Хвостокол (ОПАСНЫЙ ЯДОВИТЫЙ ШИП)
        BlackSeaFish(
            id = "stingray",
            nameRu = "Морской кот (Скат-хвостокол)",
            nameEn = "Common Stingray",
            nameKa = "ზღვის კატა (სკატი)",
            latinName = "Dasyatis pastinaca",
            category = FishCategory.DANGEROUS,
            iconEmoji = "🌊",
            depthRu = "3 - 35 м (песчаное дно)",
            bestWavesMeters = "0.2 - 0.7 м",
            dietRu = "Донные ракообразные (крабы, креветки), моллюски, мелкая донная рыба.",
            dietEn = "Crabs, shrimps, bivalve mollusks, small bottom fish.",
            dietKa = "კიბორჩხალები, კრევეტები, მოლუსკები.",
            tackleAndBaitsRu = "• Мощная донная снасть с леской от 0.40 мм или шнуром.\n• Насадка: Свежая мелкая рыба (хамса, ставридка), пучок червей или мясо краба.",
            tackleAndBaitsEn = "• Heavy bottom ledger tackle with strong line.\n• Bait: Cut fish or crab.",
            tackleAndBaitsKa = "• მძლავრი ფსკერული ანკესი.",
            weatherAndConditionsRu = "Теплое летнее море, ночное время, песчаные бухты и отмели.",
            weatherAndConditionsEn = "Warm summer sea, night hours, sandy bays.",
            weatherAndConditionsKa = "თბილი ზაფხულის ზღვა, ღამის საათები.",
            monthsActiveRu = "Июнь – Октябрь.",
            monthsActiveEn = "June – October.",
            monthsActiveKa = "ივნისი – ოქტომბერი.",
            activityRating = 3,
            safetyWarningRu = "☠️ ОПАСНО! На хвосте расположен мощный зазубренный костяной шип с ядовитой железой. Удар хвостом пробивает обувь и наносит тяжелейшие рваные раны с опасной интоксикацией!",
            safetyWarningEn = "☠️ CAUTION: Serrated venomous tail barb delivers severe deep lacerations and poisoning. Keep clear of the tail!",
            safetyWarningKa = "☠️ საშიშია! კუდზე აქვს შხამიანი დაკბილული ეკალი."
        ),

        // 17. Лаврак / Сибас черноморский
        BlackSeaFish(
            id = "seabass_lavrak",
            nameRu = "Лаврак / Морской волк (Сибас)",
            nameEn = "European Seabass",
            nameKa = "ლავრაკი (ზღვის მგელი / სიბასი)",
            latinName = "Dicentrarchus labrax",
            category = FishCategory.PREDATORS,
            iconEmoji = "🐟",
            depthRu = "0.5 - 10 м (прибойная пена, скальные мысы, волнорезы)",
            bestWavesMeters = "0.6 - 1.4 м (активный бурлящий прибой с пеной)",
            dietRu = "Рыба (хамса, атерина, ставрида, кефаль), креветки, крабы, каракатицы.",
            dietEn = "Baitfish (anchovy, silverside, mullet), shrimps, crabs, squid.",
            dietKa = "თევზი (ქაფშია, ათერინა, კეფალი), კრევეტები, კიბორჩხალები.",
            tackleAndBaitsRu = "• Морской сибасовый спиннинг 2.7-3.2м (тест 10-45г).\n• Приманки: Тонущие и плавающие воблеры минноу 110-140мм, волкеры, тяжелые колеблющиеся блесны и пилькеры.\n• Подача прямо в полосу прибойной пены у камней.",
            tackleAndBaitsEn = "• Seabass spinning rod 2.7-3.2m (10-45g lure weight).\n• Lures: Slim minnow wobblers 110-140mm, surface walk-the-dog lures, casting jigs into surf wash.",
            tackleAndBaitsKa = "• სიბასის სპინინგი 2.7-3.2მ, ვობლერები 110-140მმ, ტალღების ქაფში ტყორცნა.",
            weatherAndConditionsRu = "Сильный нагонный ветер, штормовой и послештормовой прибой с белой пеной ('seabass water'). Раннее утро на рассвете и сумерки.",
            weatherAndConditionsEn = "Rough breaking surf with white foam, onshore wind. Dawn and dusk.",
            weatherAndConditionsKa = "ქარიანი ამინდი, თეთრი ქაფიანი ტალღები.",
            monthsActiveRu = "Сентябрь – Декабрь и Апрель – Май.",
            monthsActiveEn = "September – December & April – May.",
            monthsActiveKa = "სექტემბერი – დეკემბერი და აპრილი – მაისი.",
            activityRating = 4
        ),

        // 18. Пеламида черноморская
        BlackSeaFish(
            id = "bonito",
            nameRu = "Пеламида черноморская (Черноморский тунец)",
            nameEn = "Atlantic Bonito",
            nameKa = "პელამიდა (შავი ზღვის თუნეცი)",
            latinName = "Sarda sarda",
            category = FishCategory.PREDATORS,
            iconEmoji = "🐟",
            depthRu = "1 - 25 м (открытое море, быстрые стаи)",
            bestWavesMeters = "0.3 - 0.9 м",
            dietRu = "Стремительный пелагический хищник: стаи шпрота, анчоуса (хамсы), ставриды, скумбрии.",
            dietEn = "Pelagic speed predator: schools of anchovy, sprat, mackerel.",
            dietKa = "სწრაფი მტაცებელი: ქაფშია, შპროტი, სტავრიდა.",
            tackleAndBaitsRu = "• Морской троллинг с катера или дальний кастинг спиннингом в котлы.\n• Приманки: Скоростные пилькеры 20-45г, узкие воблеры с заглублением 1.5-3м, крупные кастмастеры.",
            tackleAndBaitsEn = "• Boat trolling or long casting into surface boiling frenzies.\n• Fast retrieve metal casting jigs 20-45g, deep minnow wobblers.",
            tackleAndBaitsKa = "• ტროლინგი ნავიდან ან შორი ტყორცნა სპინინგით.",
            weatherAndConditionsRu = "Ясная или облачная погода с умеренным волнением, стаи чаек указывают на охотящуюся пеламиду.",
            weatherAndConditionsEn = "Moderate chop, look for diving seagulls over bait schools.",
            weatherAndConditionsKa = "ზომიერი ღელვა, თოლიების გუნდები მიუთითებს თევზის ადგილსამყოფელს.",
            monthsActiveRu = "Сентябрь – Ноябрь (Осенний миграционный ход через Черное море).",
            monthsActiveEn = "September – November (Autumn migration run).",
            monthsActiveKa = "სექტემბერი – ნოემბერი (შემოდგომის მიგრაცია).",
            activityRating = 4
        )
    )
}
