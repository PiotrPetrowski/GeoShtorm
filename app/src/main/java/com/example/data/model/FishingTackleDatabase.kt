package com.example.data.model

import com.example.util.AppLanguage

enum class TackleCategory(
    val titleRu: String,
    val titleEn: String,
    val titleKa: String,
    val iconEmoji: String
) {
    ALL("Все снасти", "All Tackle", "ყველა აღჭურვილობა", "🎣"),
    RODS("Удилища и удочки", "Rods & Poles", "ანკესები და ჯოხები", "🥢"),
    REELS("Катушки рыболовные", "Fishing Reels", "კოჭები", "⚙️"),
    RIGS_AND_SYSTEMS("Монтажи и оснастки", "Rigs & Setups", "მონტაჟები", "🪢"),
    LURES_SPINNING("Спиннинговые приманки", "Spinning Lures", "სპინინგის სატყუარები", "🐟"),
    BAITS_NATURAL("Насадки и наживки", "Natural Baits", "ცოცხალი და მცენარეული სატყუარა", "🪱"),
    CARP_FEEDER_BAITS("Бойлы, пеллетс, прикорм", "Boilies & Groundbait", "ბოილები და საკვებურები", "🌽"),
    LINES_AND_LEADERS("Шнуры, лески, поводки", "Lines & Leaders", "ძუები და სადავეები", "🧵"),
    TERMINAL_TACKLE("Крючки и фурнитура", "Hooks & Terminal Tackle", "ნემსკავები და ფურნიტურა", "🪝"),
    WINTER_TACKLE("Зимние снасти со льда", "Winter & Ice Tackle", "ზამთრის აღჭურვილობა", "❄️"),
    BIG_GAME_OCEANIC("Big Game и Троллинг", "Big Game & Offshore Trolling", "ბიგ გეიმი და ტროლინგი", "🌊"),
    FLY_FISHING("Нахлыстовые снасти (Fly)", "Fly Fishing Gear", "ნაჰლისტური აღჭურვილობა", "🪰"),
    ROCKFISHING_SEA("Рокфишинг и Эгинг (Egi)", "Rockfishing & Shore Eging", "როკფიშინგი და ეგინგი", "🦐"),
    CATFISH_CLONK("Сомовьи снасти и Квок", "Catfish Heavy & Clonk", "ლოქოს აღჭურვილობა და კვოკი", "🪓")
}

data class FishingTackleItem(
    val id: String,
    val nameRu: String,
    val nameEn: String,
    val nameKa: String,
    val category: TackleCategory,
    val iconEmoji: String,
    val shortSubtypeRu: String,
    val shortSubtypeEn: String,
    val targetFishRu: String,
    val targetFishEn: String,
    val descriptionRu: String,
    val descriptionEn: String,
    val specsAndSetupRu: String,
    val specsAndSetupEn: String,
    val howToUseRu: String,
    val howToUseEn: String,
    val expertTipRu: String,
    val expertTipEn: String
) {
    fun getName(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> nameRu
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.GEORGIAN -> nameKa
    }

    fun getSubtype(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> shortSubtypeRu
        AppLanguage.ENGLISH -> shortSubtypeEn
        AppLanguage.GEORGIAN -> shortSubtypeRu
    }

    fun getTargetFish(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> targetFishRu
        AppLanguage.ENGLISH -> targetFishEn
        AppLanguage.GEORGIAN -> targetFishRu
    }

    fun getDescription(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> descriptionRu
        AppLanguage.ENGLISH -> descriptionEn
        AppLanguage.GEORGIAN -> descriptionRu
    }

    fun getSpecs(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> specsAndSetupRu
        AppLanguage.ENGLISH -> specsAndSetupEn
        AppLanguage.GEORGIAN -> specsAndSetupRu
    }

    fun getUsage(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> howToUseRu
        AppLanguage.ENGLISH -> howToUseEn
        AppLanguage.GEORGIAN -> howToUseRu
    }

    fun getTip(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> expertTipRu
        AppLanguage.ENGLISH -> expertTipEn
        AppLanguage.GEORGIAN -> expertTipRu
    }
}

object FishingTackleDatabase {
    val allTackle: List<FishingTackleItem> = listOf(
        // ==========================================
        // 1. УДИЛИЩА И УДОЧКИ (RODS)
        // ==========================================
        FishingTackleItem(
            id = "spinning_ultralight",
            nameRu = "Ультралайт спиннинг (Ultralight / XUL)",
            nameEn = "Ultralight Spinning Rod",
            nameKa = "ულტრალაით სპინინგი",
            category = TackleCategory.RODS,
            iconEmoji = "🥢",
            shortSubtypeRu = "Спиннинги сверхлегкого класса (0.5 – 5 г)",
            shortSubtypeEn = "Ultralight spinning rods (0.5 - 5g)",
            targetFishRu = "Окунь, ставрида, морской карась (ласкирь), скорпена, форель, голавль, хариус, красноперка.",
            targetFishEn = "Perch, horse mackerel, annular seabream, rockfish, trout, chub, grayling.",
            descriptionRu = "Изящное и сверхчувствительное графитовое удилище длиной 1.80-2.20 м. Оснащается вклеенной монолитной вершинкой (Solid Tip) для визуального контроля падения микроджига на дно или полой вершинкой (Tubular) для микровоблеров и блесен.",
            descriptionEn = "Delicate, ultra-sensitive high-modulus graphite rod 1.8-2.2m. Solid tip for micro-jigging or tubular for micro-cranks.",
            specsAndSetupRu = "• Тест: 0.5-5 г или 0.2-2.5 г (XUL/Наноджиг)\n• Длина: 1.83 - 2.13 м\n• Строй: Fast / Regular-Fast\n• Катушка: 1000 - 2000 (вес 150-190 г)\n• Шнур: супертонкий PE #0.2 - #0.4 + поводок флюорокарбон 0.12-0.16 мм.",
            specsAndSetupEn = "• Test: 0.5-5g (or 0.2-2.5g for nano-jig)\n• Length: 6'0\"-7'0\"\n• Reel: 1000-2000 (150-190g)\n• Line: Braided PE #0.2-#0.4 + 0.14mm fluorocarbon.",
            howToUseRu = "Микроджиг (грузила 1-3 г с силиконом 1.5-2\"), наноджиг мормышинг (0.2-0.8 г), микроколебалки и микровоблеры. Анимация кистью руки с мелким зудом и подбросами.",
            howToUseEn = "Microjigging 1-3g, nanodjig mormyshing 0.3g, micro-spoons. Gentle wrist twitches and pauses.",
            expertTipRu = "Идеален как для пресноводного окуня и форели, так и для морского ночного рокфишинга со ставридой на набережных и пирсах.",
            expertTipEn = "Superb for both freshwater perch/trout and saltwater rockfishing for horse mackerel."
        ),

        FishingTackleItem(
            id = "spinning_medium_heavy",
            nameRu = "Джиговый и твичинговый спиннинг (Medium / Heavy)",
            nameEn = "Jig & Twitching Spinning Rod",
            nameKa = "ჯიგის და ტვიჩინგის სპინინგი",
            category = TackleCategory.RODS,
            iconEmoji = "🥢",
            shortSubtypeRu = "Спиннинги среднего и тяжелого класса (7 – 35 г / 10 – 50 г)",
            shortSubtypeEn = "Medium-Heavy spinning rods (7-35g / 10-50g)",
            targetFishRu = "Щука, судак, крупный берш, жерех, сом, морской луфарь, горбыль, пеламида.",
            targetFishEn = "Pike, zander, asp, catfish, bluefish, brown meagre, bonito.",
            descriptionRu = "Основное универсальное оружие охотника за крупным хищником. Быстрый жесткий строй (Fast / Extra-Fast) обеспечивает резкий подброс джиг-приманок, твичинг упористых воблеров минноу 110-130 мм и мощную подсечку костистой пасти судака.",
            descriptionEn = "Heavy predator rod. Extra-Fast stiff blank delivers powerful hooksets and controls 110-130mm minnows and heavy bottom jigs.",
            specsAndSetupRu = "• Тест: 7-28 г, 10-35 г, 15-50 г\n• Длина: 2.10-2.40 м (лодка/твичинг), 2.50-2.70 м (береговой джиг)\n• Строй: Extra-Fast (звонкий графит 30T-40T)\n• Катушка: 2500 - 4000\n• Шнур: PE #1.0 - #1.5 (разрыв 8-14 кг) + поводок струна/титан или флюр 0.40-0.55 мм.",
            specsAndSetupEn = "• Test: 7-28g or 15-50g\n• Length: 7'0\"-8'6\"\n• Reel: 3000-4000\n• Line: PE #1.0-#1.5 + titanium / 0.50mm fluorocarbon leader.",
            howToUseRu = "Ступенчатая джиговая проводка (2 оборота катушки – пауза), твичинг воблеров с отдачей шнура, ловля на отводной поводок, раттлины, пилькеры и мандулы.",
            howToUseEn = "Classic jig hopping (two turns - drop pause), aggressive minnow twitching, Carolina rig dragging.",
            expertTipRu = "Для твичинга воблеров 110-130 мм берите спиннинг длиной до 2.20 м с честным тестом до 30-35 г, чтобы бланк не проваливался на рывках.",
            expertTipEn = "For 110-130mm twitchbaits choose shorter rods (up to 2.2m) with stiff backbone."
        ),

        FishingTackleItem(
            id = "feeder_heavy_rod",
            nameRu = "Фидерное удилище (Medium-Heavy / Extra-Heavy Feeder)",
            nameEn = "Feeder Fishing Rod",
            nameKa = "ფიდერის ანკესი",
            category = TackleCategory.RODS,
            iconEmoji = "🥢",
            shortSubtypeRu = "Донные фидерные удилища с квивертипами (40 – 150 г)",
            shortSubtypeEn = "Feeder rods with interchangeable quivertips (40-150g)",
            targetFishRu = "Лещ, карп, сазан, карась, плотва, язь, усач, белый амур, черноморская кефаль.",
            targetFishEn = "Bream, carp, crucian, roach, barbel, grass carp, mullet.",
            descriptionRu = "Специализированное донное удилище с набором тонких сменных сигнальных вершинок (квивертипов разного теста в унциях oz: 0.5, 1.0, 1.5, 2.0, 3.0 oz). Позволяет забрасывать тяжелые кормушки с прикормкой точно в одну точку на дистанцию до 40-90 метров.",
            descriptionEn = "Specialized bottom rod with interchangeable sensitive quivertips (0.5 to 3.0 oz). Delivers bait baskets accurately up to 90m.",
            specsAndSetupRu = "• Тест: 60-120 г (река с течением), 40-80 г (озеро), до 180 г (Extra-Heavy на сильном течении)\n• Длина: 3.60 м (12 ft) или 3.90 м (13 ft)\n• Катушка: фидерная 4000-5000 с круглой клипсой\n• Шнур: PE #0.8 - #1.0 + шок-лидер моно 0.26 мм или фидер-гам (Feeder Gum).",
            specsAndSetupEn = "• Test: 60-120g (river) or 40-80g (lake)\n• Length: 12-13 ft\n• Reel: Feeder 4000-5000 with line clip\n• Line: PE #0.8 + mono shock leader + Feeder Gum link.",
            howToUseRu = "Заклипсовать леску на найденной маркерным грузом бровке. Выполнить стартовый закорм (5-10 кормушек). Установить фидер на стойку под углом 45-60° к воде и следить за подергиваниями квивертипа.",
            howToUseEn = "Clip line at bottom structure ledge. 5-10 pre-feed baskets. Place rod on rest at 45-60° angle, watch quivertip bites.",
            expertTipRu = "Использование амортизатора Feeder Gum (бисерная резина 0.6-0.8 мм) между монтажом и поводком позволяет использовать тончайшие поводки 0.10 мм даже для крупного леща и сазана.",
            expertTipEn = "Feeder Gum link between rig and hooklength enables using ultra-thin 0.10mm hooklengths safely."
        ),

        FishingTackleItem(
            id = "carp_rod_carpology",
            nameRu = "Карповое удилище (Carp Rod / Spod / Marker)",
            nameEn = "Carp Fishing Rod",
            nameKa = "კარპის ანკესი",
            category = TackleCategory.RODS,
            iconEmoji = "🥢",
            shortSubtypeRu = "Мощные карпфишинговые удилища (12-13 ft, 3.0 – 3.75 lb)",
            shortSubtypeEn = "Heavy carp rods (12-13ft, 3.0-3.75 lbs test curve)",
            targetFishRu = "Карп зеркальный и чешуйчатый, сазан, белый амур, толстолобик, сом.",
            targetFishEn = "Mirror and common carp, wild carp, grass carp, silver carp, catfish.",
            descriptionRu = "Двухчастные бланки с увеличенными кольцами (первое кольцо 50 мм) для сверхдальних силовых забросов тяжелых грузил и ПВА-стиков на 100-160+ метров. Сподовые удилища (Spod 4.5-5.5 lb) служат для заброса ракет с прикормкой, а маркерные (Marker) — для поиска перепадов глубин.",
            descriptionEn = "Two-piece distance blanks with 50mm butt rings for 100-160m+ casting of heavy leads and PVA bags. Spod rods for feeding rockets.",
            specsAndSetupRu = "• Тест кривой изгиба: 3.0, 3.25, 3.50 lbs\n• Длина: 3.60 м (12 ft) или 3.90 м (13 ft)\n• Катушка: Big Pit 8000-12000 (вместимость 400-500м лески)\n• Леска: монофил 0.28-0.35 мм + конусный плетеный шок-лидер 45 lb.",
            specsAndSetupEn = "• Test curve: 3.0 - 3.5 lbs\n• Length: 12-13ft\n• Reel: Big Pit 8000-12000\n• Line: 0.30-0.35mm mono + tapered shock leader 45lb.",
            howToUseRu = "Устанавливаются на род-под (Rod Pod) с электронными звуковыми сигнализаторами поклёвки и свингерами. Ловля ведется на волосяные оснастки с бойлами и пеллетсом.",
            howToUseEn = "Set on rod pods with electronic alarms and swingers. Fished with hair-rigged boilies.",
            expertTipRu = "Перед забросом обязательно используйте кожаный напальчник для карпфишинга, чтобы плетеный шок-лидер при силовом забросе не порезал палец.",
            expertTipEn = "Always wear a casting finger stall to protect against sharp shock leaders."
        ),

        FishingTackleItem(
            id = "float_pole_match_bolognese",
            nameRu = "Поплавочные удилища (Мах, Болонка, Матч, Штекер)",
            nameEn = "Float Rods (Whip, Bolognese, Match, Pole)",
            nameKa = "ტივტივა ანკესები (მახი, ბოლონეზე, მატჩი)",
            category = TackleCategory.RODS,
            iconEmoji = "🥢",
            shortSubtypeRu = "Маховые (4-8м), Болонские с кольцами (5-7м), Матчевые (3.9-4.5м), Штекер (11-16м)",
            shortSubtypeEn = "Whip poles (4-8m), Bolognese (5-7m), Match float (3.9-4.5m), Take-apart Pole (11-16m)",
            targetFishRu = "Карась, плотва, лещ, линь, густера, уклейка, голавль, кефаль, ставрида.",
            targetFishEn = "Crucian, roach, bream, tench, silver bream, bleak, mullet.",
            descriptionRu = "Классика поплавочной ловли:\n• Маховое (Whip) — легкий бланк без колец с коннектором на кончике (скоростная ловля).\n• Болонское (Bolognese) — телескоп с пропускными кольцами и катушкой для ловли в проводку на реке.\n• Матчевое (Match) — трехчастник для дальнего заброса тяжелых поплавков-вагглеров (Waggler) на 25-50 м.\n• Штекер (Pole) — длинное штекерное удилище до 13-16 м с резиновым амортизатором внутри кита.",
            descriptionEn = "Whip (ringless pole for instant speed), Bolognese (ringed tele for river trotting), Match (long distance slider/waggler casting), Pole (13m pinpoint feeding).",
            specsAndSetupRu = "• Длина: Мах 4-8 м, Болонка 5-7 м, Матч 3.90-4.20 м (тест 5-25 г)\n• Леска: 0.12-0.18 мм (основная), поводки 0.08-0.12 мм\n• Поплавки: от пера 0.5 г до матчевых вагглеров 10-20 г.",
            specsAndSetupEn = "• Length: Whip 4-8m, Bolo 5-7m, Match 13-14ft (test 5-25g)\n• Line: 0.12-0.16mm, hooklengths 0.08-0.12mm\n• Floats: 0.5g quill to 20g wagglers.",
            howToUseRu = "Точный промер глубины глубомером, стартовый прикорм шарами, ювелирная настройка погружения поплавка (видна только 1/3 антеннки).",
            howToUseEn = "Plumb depth accurately, bait in balls, balance float so only antenna tip shows.",
            expertTipRu = "На матчевой снасти используйте специальную тонущую леску (Sinking Line), чтобы поверхностное ветровое течение не сносило поплавок с точки.",
            expertTipEn = "Use sinking match mono to prevent wind drag from pulling the float off line."
        ),

        FishingTackleItem(
            id = "sea_surfcasting_rod",
            nameRu = "Морской серфовый спиннинг (Surfcasting)",
            nameEn = "Sea Surfcasting Rod",
            nameKa = "სერფკასტინგის ზღვის ანკესი",
            category = TackleCategory.RODS,
            iconEmoji = "🥢",
            shortSubtypeRu = "Сверхмощные морские береговые удилища (4.20 – 4.80 м, 100 – 250 г)",
            shortSubtypeEn = "Heavy saltwater surf rods (4.2-4.8m, 100-250g test)",
            targetFishRu = "Кефаль, лобан, сингиль, камбала-калкан, морской налим (галера), скат, морской карась.",
            targetFishEn = "Grey mullet, turbot/flounder, stingray, annular seabream, croaker.",
            descriptionRu = "Мощнейшие дальнобойные трехчастные или телескопические морские удилища. Созданы для заброса тяжелых грузил-пирамид (100-200 г) далеко за линию полосы прибоя (на 80-140 метров) во время морского наката и шторма.",
            descriptionEn = "Heavy-duty surf blanks engineered to punch 100-200g pyramid sinkers 100m+ beyond breaking surf waves.",
            specsAndSetupRu = "• Тест: 100-200 г или 120-250 г\n• Длина: 4.20 - 4.50 м\n• Катушка: морская Surfcasting Big Spool 8000-10000 с конической шпулей\n• Леска: морской монофил 0.26-0.32 мм + конусный шок-лидер 0.55 мм.",
            specsAndSetupEn = "• Test: 100-250g\n• Length: 14-15 ft\n• Reel: Saltwater Surf 8000-10000 with conical spool\n• Line: 0.28mm saltwater mono + 0.57mm tapered leader.",
            howToUseRu = "Силовой заброс оверхед или офф-граунд с пляжа в море. Удилище фиксируется вертикально в высоком пляжном алюминиевом штативе-треноге под углом 70-80°.",
            howToUseEn = "Off-the-ground power cast from beach. Stand rod in tall sand spike tripod at 75°.",
            expertTipRu = "Для кефали используйте поводки с мини-пенопластовыми поплавками зеленого/красного цвета прямо у крючка — они поднимают морского червя со дна над крабами.",
            expertTipEn = "Use floating mini-foam beads on hooks to keep nereis worms above bottom crabs."
        ),

        FishingTackleItem(
            id = "fly_fishing_rod",
            nameRu = "Нахлыстовое удилище (Fly Fishing Rod / Spey)",
            nameEn = "Fly Fishing Rod",
            nameKa = "ნახლისტის ანკესი (ფლაი ფიშინგი)",
            category = TackleCategory.RODS,
            iconEmoji = "🥢",
            shortSubtypeRu = "Классы от #2 до #10 AFTMA (Одноручные и двуручные Спей)",
            shortSubtypeEn = "AFTMA Classes #2 to #10 (Single-hand & Two-hand Spey)",
            targetFishRu = "Ручьевая и радужная форель, хариус, голавль, лосось, сёмга, жерех, щука (на стримеры).",
            targetFishEn = "Brown trout, grayling, chub, Atlantic salmon, asp, pike.",
            descriptionRu = "Удилище для заброса невесомых искусственных мушек за счет кинетической энергии и веса самого нахлыстового шнура. Одноручные 8.6-9.6 ft универсальны, а длинные двуручники 12-15 ft идеальны для ловли лосося на широких реках.",
            descriptionEn = "Casts weightless artificial flies using the weight of the fly line. Single-hand for trout/chub, double-hand Spey for big salmon rivers.",
            specsAndSetupRu = "• Классы: #3-4 (ручьи, форель/хариус), #5-6 (универсал), #8-9 (щука/лосось)\n• Катушка: нахлыстовая со ступенчатым тормозом\n• Оснастка: бэкинг (50-100м) + нахлыстовый шнур (WF плавающий или тонущий) + конусный подлесок + поводок (типет 0.10-0.18 мм).",
            specsAndSetupEn = "• Classes: #3-4 (trout), #5-6 (all-around), #8-9 (salmon/pike)\n• Backing + WF fly line + tapered leader + 4X-6X tippet.",
            howToUseRu = "Техника забросов Overhead, Roll Cast, Double Haul, Spey Cast. Подача сухой мушки без натяжения на воду (Dead Drift) или стрипание стримера короткими рывками.",
            howToUseEn = "Overhead, Roll cast, Spey casts. Dead drifting dry flies, stripping streamers.",
            expertTipRu = "Наносите на сухую мушку водоотталкивающий флотант (силиконовый спрей/гель), чтобы мушка часами держалась на поверхностной пленке воды.",
            expertTipEn = "Apply dry fly floatant gel to keep feathers riding high on surface film."
        ),

        FishingTackleItem(
            id = "picker_light_feeder_rod",
            nameRu = "Пикерное удилище (Picker / Light Feeder)",
            nameEn = "Picker & Light Feeder Rod",
            nameKa = "პიკერის ანკესი (მსუბუქი ფიდერი)",
            category = TackleCategory.RODS,
            iconEmoji = "🥢",
            shortSubtypeRu = "Короткие деликатные удилища (2.40 – 3.00 м, тест 10 – 40 г)",
            shortSubtypeEn = "Short delicate feeder rods (2.4-3.0m, 10-40g)",
            targetFishRu = "Карась, плотва, линь, густера, подлещик, чехонь, форель на платниках.",
            targetFishEn = "Crucian carp, roach, tench, silver bream, small bream, trout.",
            descriptionRu = "Облегченная версия фидера для ловли на ближних дистанциях (до 25–35 метров) в прибрежной зоне прудов, озер и каналов со слабым течением. Обладает фантастической чувствительностью поклевки благодаря тончайшим стеклопластиковым и карбоновым квивертипам (0.5 – 1.0 oz).",
            descriptionEn = "Ultra-light short-range feeder for pond and lake banks. Supreme bite detection with soft 0.5-1.0oz tips.",
            specsAndSetupRu = "• Длина: 2.40 - 3.00 м\n• Тест по кормушкам: 10 - 40 г\n• Катушка: безынерционная 2500 - 3000\n• Леска: мягкий монофил 0.16-0.20 мм или шнур #0.6 с поводками 0.09-0.12 мм.",
            specsAndSetupEn = "• Length: 2.4-3.0m\n• Test: 10-40g\n• Reel: 2500-3000\n• Monofilament 0.18mm or braid PE #0.6 + fine fluorocarbon leader.",
            howToUseRu = "Точечный заброс под камыш или срез травы с миниатюрной кормушкой-наперстком или легким грузилом-грушей. Не пугает осторожную рыбу на мели.",
            howToUseEn = "Pinpoint casting near reed beds with micro-feeders. Silent entry keeps wary fish feeding.",
            expertTipRu = "При капризном клеве карася замените кормушку на легкое грузило 10-15 г, а прикормку подавайте небольшими шарами с руки — всплеск кормушки не будет отпугивать стаю.",
            expertTipEn = "Switch from cage feeder to a 10g bomb lead when fish become cautious on shallow flats."
        ),

        FishingTackleItem(
            id = "sea_boat_jigging_rod",
            nameRu = "Морское бортовое удилище (Boat Jigging / Сабики / Троллинг)",
            nameEn = "Saltwater Boat Rod (Slow Jigging & Sabiki)",
            nameKa = "ზღვის ნავის ანკესი (საბიკი, ჯიგინგი)",
            category = TackleCategory.RODS,
            iconEmoji = "🥢",
            shortSubtypeRu = "Мощные лодочные удилища (1.60 – 2.10 м, тест 50 – 250 г / 20-50 lb)",
            shortSubtypeEn = "Stout boat rods for saltwater vertical jigging and multi-hook sabiki rigs (50-250g)",
            targetFishRu = "Ставрида черноморская, скумбрия, пеламида, морской окунь, треска, пикша, луфарь, камбала.",
            targetFishEn = "Horse mackerel, Atlantic mackerel, bonito, sea bass, cod, haddock, bluefish.",
            descriptionRu = "Специализированное удилище для вертикальной ловли с катера или надувной лодки в открытом море. Оснащено усиленными кольцами SeaGuide/Fuji со вставками SiC под соленую воду и удобной рукоятью из нескользящей EVA.",
            descriptionEn = "Purpose-built saltwater boat rod for vertical jigging and multi-hook sabiki chains in open marine waters.",
            specsAndSetupRu = "• Длина: 1.80 - 2.10 м (не путается в катере)\n• Тест: 60-150 г или 100-250 г\n• Катушка: морская безынерционка 4000-5000 Saltwater или мультипликатор\n• Оснастка: самодур (сабики на 5-10 крючков) с грузилом-оливкой 40-100 г.",
            specsAndSetupEn = "• Length: 1.8-2.1m\n• Test: 60-200g\n• Reel: Saltwater 4000-5000 or round multiplier\n• Rig: Multi-hook sabiki flasher with 50-100g sinker.",
            howToUseRu = "Оснастка опускается вертикально с борта дрейфующего катера до горизонта стоянки рыбы по эхолоту. Проводка — ритмичные плавные взмахи с паузами в 2-3 секунды.",
            howToUseEn = "Drop vertically from drifting vessel to sonar target depth. Work with rhythmic upward sweeps and 3-second pauses.",
            expertTipRu = "Когда стайная ставрида или скумбрия садится на первые крючки, не спешите сразу выматывать снасть: трепещущая рыба привлечет на остальные крючки всю стаю, и вы достанете полную гирлянду!",
            expertTipEn = "When first fish strikes a sabiki hook, pause a few seconds to let vibrations trigger hookups on the remaining hooks."
        ),

        FishingTackleItem(
            id = "winter_ice_fishing_rod",
            nameRu = "Зимняя удочка (Балалайка / Удильник для блеснения и балансиров)",
            nameEn = "Ice Fishing Rods (Balalaika & Jigging Poles)",
            nameKa = "ზამთრის ანკესი (ყინულზე თევზაობა)",
            category = TackleCategory.RODS,
            iconEmoji = "🥢",
            shortSubtypeRu = "Пенопластовые балалайки для мормышки и карбоновые удильники для балансиров",
            shortSubtypeEn = "Foam balalaika inline poles and carbon ice-jigging rods (30-65cm)",
            targetFishRu = "Окунь, судак, берш, щука, плотва, лещ, корюшка, налим, сиг.",
            targetFishEn = "Perch, zander, pike, roach, bream, smelt, burbot, whitefish.",
            descriptionRu = "Компактная снасть для подледного лова через лунку. Включает сверхлегкие «балалайки» со встроенной в теплую пенопластовую рукоять катушкой для филигранной тряски мормышки, а также жесткие угольные удильники с пробковыми ручками для подбросов балансиров и тяжелых блесен на клыкастого судака.",
            descriptionEn = "Ultra-compact rod for ice-hole fishing. Includes featherlight balalaika foam rods for micro-jigs and stiff carbon rods for winter balancing lures.",
            specsAndSetupRu = "• Длина: от 25 см (мормышечная балалайка) до 50-70 см (судаковый удильник)\n• Хлыстик: графит High-Modulus или морозостойкий монолит\n• Кивок: лавсановый, часовая пружина или рессорный двухконусный\n• Леска: зимняя с флюоропокрытием (Winter Line) 0.08–0.12 мм (мормышка) или 0.18–0.26 мм (балансир).",
            specsAndSetupEn = "• Length: 25-65cm\n• Whiptip: Carbon or fiberglass\n• Nodule/Nod indicator: Mylar or spring steel\n• Line: Winter-treated mono 0.08-0.24mm.",
            howToUseRu = "Мормышинг: мелкая высокочастотная дрожь с медленным подъемом на 30–50 см от дна. Блесна/балансир: короткий резкий взмах удильником вверх на 15–25 см и сброс с паузой 4–8 секунд.",
            howToUseEn = "Mormyshka: High-frequency micro-vibrations with slow lifting. Jigging minnow: Sharp upward 20cm jerk, followed by 5s dead pause.",
            expertTipRu = "На морозе никогда не кладите пенопластовую балалайку на снег катушкой вниз: забившийся снег подтает от тепла пальцев и заклинит шпулю. Носите удильник во внутреннем кармане рыболовного костюма.",
            expertTipEn = "Never place the ice reel face down in wet slush to prevent freezing up the spool mechanism."
        ),

        // ==========================================
        // 2. КАТУШКИ (REELS)
        // ==========================================
        FishingTackleItem(
            id = "spinning_reel_fd",
            nameRu = "Безынерционная катушка (Front Drag Spinning Reel)",
            nameEn = "Front Drag Spinning Reel",
            nameKa = "ინერციის გარეშე კოჭა (სპინინგის)",
            category = TackleCategory.REELS,
            iconEmoji = "⚙️",
            shortSubtypeRu = "Размеры 1000, 2500, 3000, 4000, 5000 (Передний фрикцион)",
            shortSubtypeEn = "Sizes 1000, 2500, 3000, 4000, 5000 (Front Drag)",
            targetFishRu = "Универсально: для всех видов хищных, белых и морских рыб.",
            targetFishEn = "Universal for all predator and coarse fish species.",
            descriptionRu = "Самый популярный тип катушек в мире. Шпуля неподвижна при забросе, леска свободно сходит кольцами, исключая появление «бород». Передний фрикционный тормоз на многодисковых шайбах обеспечивает плавнейшую регулировку и гасит любые рывки крупной рыбы.",
            descriptionEn = "The world's most versatile reel type. Stationary spool allows frictionless line release with zero birdnests. Multi-disc front drag.",
            specsAndSetupRu = "• Передаточное число: 5.1:1 - 5.3:1 (силовая) или 6.0:1 - 6.2:1 (скоростная HG/XG)\n• Подшипники: 5+1 до 12+1 из нержавеющей стали\n• Шпуля: холоднокованый алюминий AR-C с фаской для дальнего заброса\n• Тормозное усилие (Max Drag): от 3 кг (1000) до 11-15 кг (4000-5000).",
            specsAndSetupEn = "• Gear ratio: 5.2:1 (power) to 6.2:1 (high-speed)\n• 5+1 to 12+1 sealed bearings\n• Max drag: 3kg (1000) to 12kg (4000/5000).",
            howToUseRu = "Перед забросом откинуть лесоукладыватель пальцем, прижав шнур к бланку. После заброса закрыть рукой (не вращением ручки, чтобы не скручивать шнур!). Настроить фрикцион на 60-70% от разрывной нагрузки поводка.",
            howToUseEn = "Flip bail by hand, hold line, cast, close bail by hand. Set drag to 70% of leader strength.",
            expertTipRu = "Всегда наматывайте шнур с небольшим недомотом до бортика шпули (1-1.5 мм), чтобы предотвратить случайный сброс петель при твичинге и боковом ветре.",
            expertTipEn = "Leave 1-1.5mm gap below spool lip to eliminate wind knots during jerkbait twitching."
        ),

        FishingTackleItem(
            id = "baitcasting_multiplier_reel",
            nameRu = "Мультипликаторная катушка (Baitcaster / Low Profile)",
            nameEn = "Baitcasting Multiplier Reel",
            nameKa = "მულტიპლიკატორული კოჭა (ბეითკასტერი)",
            category = TackleCategory.REELS,
            iconEmoji = "⚙️",
            shortSubtypeRu = "Низкопрофильные «мыльницы» и классические круглые бочонки",
            shortSubtypeEn = "Low-profile baitcaster and round multipliers",
            targetFishRu = "Щука (крупные воблеры, джеркбейты, свимбейты), судак (хэви-джиг), басс, сом, троллинг.",
            targetFishEn = "Pike, heavy jig zander, bass, catfish, musky, trolling.",
            descriptionRu = "Катушка с вращающейся шпулей, расположенная сверху удилища. Обладает непревзойденной тягой лебёдки, напрямую передает малейшее касание дна в руку и позволяет тормозить приманку в воздухе пальцем для миллиметровой точности заброса под коряги.",
            descriptionEn = "Revolving spool reel mounted on top of casting rod. Immense cranking power, direct blank sensitivity, thumb braking for pinpoint accuracy.",
            specsAndSetupRu = "• Тормозная система: Магнитная (Magforce), Центробежная (SVS) или цифровая электронная (DC)\n• Передатка: от 6.3:1 до 8.5:1\n• Ручка: под левую или правую руку\n• Шнур: толстая плетенка PE #1.5 - #3.0 или флюорокарбон.",
            specsAndSetupEn = "• Braking: Magnetic, Centrifugal or Digital DC\n• Ratio: 6.3:1 to 8.5:1\n• Braided line PE #1.5-#3.0 or straight fluorocarbon.",
            howToUseRu = "Настроить осевой тормоз (приманка должна плавно сползать при нажатой клавише). При забросе перед приводнением приманки плавно притормаживать шпулю подушечкой большого пальца.",
            howToUseEn = "Adjust spool tension knob. Feather spool with thumb just before lure hits water.",
            expertTipRu = "Мультипликатор идеален для джеркбейтов от 40 до 120 г и тяжелого джига, где безынерционные катушки быстро выходят из строя под нагрузками.",
            expertTipEn = "Indispensable for heavy jerkbaits 40-120g and heavy river jigging."
        ),

        FishingTackleItem(
            id = "baitrunner_carp_reel",
            nameRu = "Катушка с системой Байтраннер (Baitrunner / Free Spool)",
            nameEn = "Baitrunner Free-Spool Reel",
            nameKa = "ბაიტრანერიანი კოჭა",
            category = TackleCategory.REELS,
            iconEmoji = "⚙️",
            shortSubtypeRu = "Карповые и фидерные катушки со свободным сходом лески",
            shortSubtypeEn = "Carp and heavy feeder reels with dual drag free-spool mechanism",
            targetFishRu = "Карп, сазан, белый амур, толстолобик, крупный лещ, усач, сом, судак на живца.",
            targetFishEn = "Carp, wild carp, grass carp, big bream, barbel, live-bait zander.",
            descriptionRu = "Катушка с двумя независимыми тормозными системами: основным боевым фрикционом и задней системой свободного схода (байтраннер). При поклевке рыба стравливает леску без малейшего сопротивления (удочку не утащит в воду), а при первом повороте ручки мгновенно включается основной боевой тормоз.",
            descriptionEn = "Dual drag reel. Flip switch allows fish to run with zero resistance. Turning handle auto-engages fighting front drag.",
            specsAndSetupRu = "• Размеры: 4000, 5000, 6000, 8000, 10000\n• Емкость шпули: 0.30 мм / 350-500 м\n• Плавная регулировка усилия свободного хода лески на задней гайке.",
            specsAndSetupEn = "• Sizes: 4000 to 10000\n• Spool: 0.30mm / 400m\n• Rear micro-drag for free-spool tension.",
            howToUseRu = "После заброса и установки удилища на стойку включить клавишу байтраннера. При поклевке карпа («паровоз») взять удилище, сделать пол-оборота ручки катушки и сделать плавную подсечку.",
            howToUseEn = "Engage baitrunner lever after placing rod on alarms. When carp runs, turn handle half-turn to strike.",
            expertTipRu = "Незаменима для ночной рыбалки: никогда не оставит вас без удилища, утащенного монстром в темноте в глубину.",
            expertTipEn = "Crucial for night sessions: prevents monsters from pulling your rod into the lake."
        ),

        // ==========================================
        // 3. МОНТАЖИ И ОСНАСТКИ (RIGS & SYSTEMS)
        // ==========================================
        FishingTackleItem(
            id = "rig_jig_cheburashka",
            nameRu = "Шарнирный монтаж с разборной чебурашкой и офсетником",
            nameEn = "Cheburashka Bottom Jig Rig",
            nameKa = "ჩებურაშკას ჯიგ-მონტაჟი",
            category = TackleCategory.RIGS_AND_SYSTEMS,
            iconEmoji = "🪢",
            shortSubtypeRu = "Свободный шарнир (свинцовый/вольфрамовый груз + офсетный крючок)",
            shortSubtypeEn = "Articulated jig rig with removable wire clip + offset hook",
            targetFishRu = "Щука, судак, окунь, берш, скорпена, горбыль.",
            targetFishEn = "Pike, zander, perch, rockfish, brown meagre.",
            descriptionRu = "Самый уловистый джиговый монтаж на постсоветском пространстве. В отличие от жесткой джиг-головки, шарнирное соединение дает силиконовой приманке полную свободу движений на падении и увеличивает дальность заброса на 20-30%. Офсетный крючок с жалом, прижатым к спинке силикона, делает оснастку «незацепляйкой» в корягах и камнях.",
            descriptionEn = "Modular articulated sinker system. Delivers 25% extra casting distance and natural fluttering action compared to rigid jig heads.",
            specsAndSetupRu = "• Грузила: чебурашки свинцовые и вольфрамовые (вольфрам в 1.7 раза компактнее и звонче!) от 1 г до 40 г\n• Крючки: офсетники Wide Gape / Worm Hook №6 до 5/0\n• Поводок: флюорокарбон или струна.",
            specsAndSetupEn = "• Sinkers: 1g to 40g lead / tungsten\n• Hooks: Wide Gape offset #6 to 5/0\n• Leader: fluorocarbon or wire.",
            howToUseRu = "Извлечь проволочное ушко из грузила, одеть офсетник с силиконом, задвинуть ушко обратно в паз и пристегнуть к застежке поводка. Ступенчатая классическая проводка.",
            howToUseEn = "Slide wire clip through hook eye, snap into sinker core. Fish standard hop-and-drop retrieve.",
            expertTipRu = "На ракушечнике и камнях используйте вольфрамовые чебурашки — они дают звонкий щелчок, привлекающий судака и окуня с дальних дистанций.",
            expertTipEn = "Use tungsten weights on rock/shell bottom for crisp acoustic clicks that attract predators."
        ),

        FishingTackleItem(
            id = "rig_carolina_texas_dropshot",
            nameRu = "Разнесенные оснастки (Отводной поводок, Дроп-шот, Каролина, Техас)",
            nameEn = "Finesse Rigs (Carolina, Texas, Drop-Shot, Split-Shot)",
            nameKa = "დროპ-შოტი და კაროლინას მონტაჟი",
            category = TackleCategory.RIGS_AND_SYSTEMS,
            iconEmoji = "🪢",
            shortSubtypeRu = "Отводной поводок (Drop-Shot / Carolina Rig / Tokyo Rig)",
            shortSubtypeEn = "Drop-shot, Carolina, Texas, Tokyo-Rig, Split-shot setups",
            targetFishRu = "Пассивный окунь, судак, щука в траве, морской карась, скорпена.",
            targetFishEn = "Inactive perch, zander, weed pike, seabream, scorpionfish.",
            descriptionRu = "Группа разнесенных оснасток, где грузило отделено от приманки:\n• Отводной поводок — грузило на конце основной лески (или коротком отводе 20 см), а длинный метровый поводок с плавающей приманкой свободно парит в воде.\n• Дроп-шот (Drop-Shot) — крючок привязан узлом Palomar прямо к основной леске перпендикулярно, а грузило висит внизу на конце. Позволяет часами играть силиконом на одном месте без смещения груза с точки!\n• Техас (Texas) — пуля скользит по леске до бусины и офсетника (проходимец сквозь глухой коряжник).",
            descriptionEn = "Drop-shot (hook tied directly above bottom weight for stationary hovering), Carolina (free floating 1m leader), Texas (bullet weight for heavy snag piercing).",
            specsAndSetupRu = "• Грузила: палочки для дроп-шота с зажимом, пули с выемкой 5-25 г\n• Поводок: 100% флюорокарбон 0.16-0.28 мм (длина от 60 до 120 см)\n• Приманки: слаги, черви, рачки, виброхвосты без огрузки.",
            specsAndSetupEn = "• Weights: Drop-shot clip sinkers, bullet sinkers 5-25g\n• Leader: 100% fluorocarbon 0.16-0.28mm\n• Lures: unweighted slurs, worms, craws.",
            howToUseRu = "Медленные волочения по дну с паузами по 5-10 секунд. При дроп-шоте — легкие покачивания вершинкой спиннинга при неподвижном грузиле на дне.",
            howToUseEn = "Slow bottom drags with 5-10s pauses. Twitch rod tip to shake drop-shot worm in place.",
            expertTipRu = "Когда хищник полностью игнорирует обычный джиг, отводной поводок со слагом на метровом флюорокарбоне приносит поклевки на каждой проводке.",
            expertTipEn = "When classic jig fails, Carolina rig with unweighted slug on 1m fluoro triggers bites consistently."
        ),

        FishingTackleItem(
            id = "rig_feeder_paternoster_inline",
            nameRu = "Фидерные монтажи (Патерностер Гарднера, Инлайн, Несимметричная петля)",
            nameEn = "Feeder Rigs (Gardner Paternoster, In-line Running, Loop)",
            nameKa = "ფიდერის მონტაჟები (პატერნოსტერი, ინლაინი)",
            category = TackleCategory.RIGS_AND_SYSTEMS,
            iconEmoji = "🪢",
            shortSubtypeRu = "Спортивные и любительские кормушечные монтажи для течения и стоячей воды",
            shortSubtypeEn = "Feeder rigs for running rivers and still lakes",
            targetFishRu = "Лещ, густера, карась, плотва, карп, подуст, рыбец.",
            targetFishEn = "Bream, crucian, roach, carp, vimba.",
            descriptionRu = "• Патерностер Гарднера (Gardner) — вяжется прямо на основном шнуре за 1 минуту. Отвод под кормушку 10-15 см, отвод под поводок 15-20 см (не путается при забросе).\n• Инлайн (Running Feeder) — официальный спортивный монтаж: кормушка свободно скользит по шнуру до бусины со скруткой-отводом. При обрыве рыба легко освобождается от тяжелой кормушки.\n• Несимметричная петля — сверхчувствительный самоподсекающий монтаж для осторожного леща на течении.",
            descriptionEn = "Paternoster (tied directly on main braid in 1 min), Running Feeder (friction-free slider, FIPSed competition legal), Asymmetric Loop (ultra sensitive on current).",
            specsAndSetupRu = "• Кормушки: клетки металл/пластик с грунтозацепами 30-120 г\n• Скрутка из лески 0.25-0.30 мм (длина 7-10 см) для отвода поводка от кормушки\n• Поводки: 0.09-0.14 мм длиной 40-100 см, крючки №12-18.",
            specsAndSetupEn = "• Feeders: wire cages 30-120g\n• Twisted stiff line link 8cm to prevent tangles\n• Hooklengths: 0.10-0.14mm (50-100cm), hooks #12-18.",
            howToUseRu = "Наполнить кормушку увлажненной прикормкой, насадить на крючок мотыля или опарыша, выполнить точный заброс под клипсу. Подсекать при уверенном загибе квивертипа.",
            howToUseEn = "Pack feeder, bait hook with maggots/bloodworms, cast to line clip, watch tip bend.",
            expertTipRu = "Если рыба сбивает насадку незаметно — удлиняйте поводок до 90-120 см. Если глубоко заглатывает крючок — укорачивайте поводок до 30-40 см.",
            expertTipEn = "If bites are missed, lengthen hooklength to 100cm. If hooks are swallowed deep, shorten to 30cm."
        ),

        FishingTackleItem(
            id = "rig_flat_method_feeder",
            nameRu = "Флэт-Метод кормушка (Flat Method Feeder)",
            nameEn = "Flat Method Feeder Rig",
            nameKa = "ფლეტ-მეთოდის მონტაჟი",
            category = TackleCategory.RIGS_AND_SYSTEMS,
            iconEmoji = "🪢",
            shortSubtypeRu = "Флэт-кормушка с пресс-формой (Mould / Топтушка)",
            shortSubtypeEn = "Flat feeder with quick-release bait mould",
            targetFishRu = "Карп, карась, линь, белый амур, крупный лещ.",
            targetFishEn = "Carp, crucian, tench, grass carp, big bream.",
            descriptionRu = "Кормушка со свинцовой плоской подошвой, которая ВСЕГДА опускается на дно свинцом вниз, а корм с насадкой остаются сверху в идеальной доступности для рыбы. Насадка (Pop-up бойл, кукуруза или пучок опарыша) прячется прямо внутрь кормового холмика с помощью силиконовой пресс-формы.",
            descriptionEn = "Weighted flat base always lands lead-side down. The hookbait is pressed into the top of the feed mound with a mould, preventing tangles.",
            specsAndSetupRu = "• Вес кормушек: 30, 40, 50, 60, 80 г\n• Поводки: ультракороткие 8-12 см из мягкой плетеной нити 15-20 lb или монофила\n• Крючки: карповые тефлоновые №8-12 с микробородкой или безбородые (Barbless)\n• Насадка: мини-бойлы Pop-Up 6-10 мм, Wafters (нейтральной плавучести), силиконовая плавающая кукуруза.",
            specsAndSetupEn = "• Feeders: 30-80g flat base\n• Hooklengths: ultra-short 8-12cm braid\n• Hooks: #8-12 teflon-coated carp hooks\n• Baits: 8mm Pop-ups, Wafters, buoyant corn.",
            howToUseRu = "Положить насадку с крючком на дно пресс-формы, насыпать увлажненный методный пеллетс 2 мм, вдавить кормушку и нажать кнопку извлечения. Получается аэродинамический холмик корма.",
            howToUseEn = "Place hookbait into mould bottom, fill with 2mm soaked pellets, press flat feeder firmly and release.",
            expertTipRu = "Используйте яркие флюоресцентные Wafters (розовый, желтый, оранжевый) — они балансируют вес крючка и влетают в рот рыбе при первом же вдохе кормовой горки.",
            expertTipEn = "Use hi-viz pink/yellow wafters: they counter-balance the hook weight for instant hookups."
        ),

        FishingTackleItem(
            id = "rig_sabiki_samodur",
            nameRu = "Морской Самодур (Сабики / Sabiki Rig)",
            nameEn = "Sabiki / Flasher Rig",
            nameKa = "სამოდური (საბიკი)",
            category = TackleCategory.RIGS_AND_SYSTEMS,
            iconEmoji = "🪢",
            shortSubtypeRu = "Морская многокрючковая гирлянда с люрексом и перьями",
            shortSubtypeEn = "Saltwater multi-hook baitfish rig with iridescent fish skin and flash",
            targetFishRu = "Черноморская ставрида, скумбрия, сельдь, шпрот, песчанка, луфарь.",
            targetFishEn = "Horse mackerel, mackerel, herring, sprat, bluefish.",
            descriptionRu = "Морская оснастка в виде гирлянды из 5-10 мелких блестящих крючков на коротких отводах (3-5 см) из тонкого флюорокарбона. На крючки навязаны перышки, радужная пленка (рыбья кожа), светонакопительные UV-бусины и люрекс. Внизу вешается каплевидное морское грузило 20-60 г.",
            descriptionEn = "String of 5-10 miniature flasher fly hooks dressed with real fish skin, UV beads and flashabou. Bottom sinker 20-60g.",
            specsAndSetupRu = "• Основная леска ставки: 0.18-0.25 мм (длина 1.5 - 2.5 м)\n• Отводы: флюорокарбон 0.12-0.18 мм длиной 3-5 см\n• Крючки: морские никелированные / позолоченные №8-14\n• Грузило: 20-50 г (обтекаемая пуля).",
            specsAndSetupEn = "• Main rig line: 0.20-0.25mm mono\n• Droppers: 0.14-0.18mm fluoro (4cm length)\n• Hooks: gold/nickel #8-14\n• Sinker: 25-50g torpedo.",
            howToUseRu = "Заброс спиннингом в море с пирса или отвесное опускание с лодки. Плавные взмахи удилищем на 50-80 см с последующим падением грузила. Стая ставриды садится дуплетами по 3-7 штук за один заброс!",
            howToUseEn = "Cast from pier or drop vertical from boat. Smooth 1m rod lifts and fluttering drops.",
            expertTipRu = "В сумерках и ночью используйте самодуры со светонакопительными свежими светонакопительными фосфорными точками на цевье крючков, подсветив их перед забросом фонариком.",
            expertTipEn = "Glow-in-the-dark UV/luminous heads charged with a flashlight work wonders after dusk."
        ),

        FishingTackleItem(
            id = "rig_sbirolino_bombarda",
            nameRu = "Сбирулино / Бомбарда (Bombarda / Sbirolino Rig)",
            nameEn = "Bombarda / Sbirolino Float Rig",
            nameKa = "სბირულინო / ბომბარდა",
            category = TackleCategory.RIGS_AND_SYSTEMS,
            iconEmoji = "🪢",
            shortSubtypeRu = "Дальнобойный поплавок-ракета (Плавающий, Медленнотонущий, Тонущий)",
            shortSubtypeEn = "Aerodynamic casting float for ultralight lures (Floating, Sinking)",
            targetFishRu = "Черноморский сарган, кефаль, ставрида, голавль, жерех, форель, хариус.",
            targetFishEn = "Garfish/Needlefish, mullet, horse mackerel, chub, trout, asp.",
            descriptionRu = "Тяжелое аэродинамическое тело с длинной направляющей антенной-трубкой. Позволяет забросить невесомую наживку (морского червя, мушку, силикон 1 г, микроколебалку) спиннингом на фантастическую дистанцию в 50-90 метров!",
            descriptionEn = "Aerodynamic casting float allowing 1g flies, micro-lures or live nereis worms to be cast 70m+ with standard spinning rods.",
            specsAndSetupRu = "• Вес бомбарды: 10, 15, 20, 25, 30, 40 г\n• Типы плавучести: Floating (плавающая по поверхности), Semi-Sinking (суспендер), Fast Sinking (тонущая)\n• Поводок: флюорокарбон 0.14-0.18 мм длиной 1.5 - 2.5 метра\n• Тройной вертлюжок (Triple Swivel) для предотвращения закручивания лески.",
            specsAndSetupEn = "• Weights: 10-35g\n• Floating, Slow-Sinking, Fast-Sinking\n• Leader: 0.14-0.18mm fluoro (1.5-2.2m length)\n• Triple anti-twist swivel.",
            howToUseRu = "Бомбарда надевается на основной шнур трубкой вверх, ставится демпферная резиновая бусина, привязывается тройной вертлюжок и длинный поводок. Медленная волнообразная проводка с твичингом.",
            howToUseEn = "Thread bombarda tube-first onto main line, rubber buffer bead, triple swivel, long 2m leader. Slow retrieve.",
            expertTipRu = "Главная черноморская снасть на саргана: плавающая бомбарда 25-30 г + поводок флюр 2 м + одинарный тонкий крючок №8-10 с кусочком мяса свежей кильки или морского червя.",
            expertTipEn = "The ultimate Black Sea garfish rig: 25g floating bombarda + 2m fluoro leader + fresh sprat strip."
        ),

        FishingTackleItem(
            id = "rig_marine_sabiki_flasher",
            nameRu = "Морской самодур (Сабики / Sabiki Flasher Rig)",
            nameEn = "Saltwater Sabiki Flasher Rig",
            nameKa = "საბიკი (ზღვის თვითმჭერი)",
            category = TackleCategory.RIGS_AND_SYSTEMS,
            iconEmoji = "🪢",
            shortSubtypeRu = "Гирлянда из 5–8 крючков с люрексом, рыбьей кожей и светонакопителем",
            shortSubtypeEn = "Multi-hook flasher chain (5-8 hooks with fish skin, mylar and UV beads)",
            targetFishRu = "Ставрида черноморская, черноморская сельдь, скумбрия, корюшка, пузанок, смарида (окуляр).",
            targetFishEn = "Horse mackerel, mackerel, herring, smelt, picarel.",
            descriptionRu = "Главная морская снасть для скоростной ловли стайных рыб без естественной наживки. На основной ставке из монофила 0.20–0.28 мм вяжутся короткие отводы (3–6 см) с крючками, украшенными переливающимся радужным люрексом, перьями цесарки или настоящей рыбьей кожей и фосфорными бусинами.",
            descriptionEn = "Premier baitless saltwater rig for schooling pelagic fish. Short drop lines feature holographic mylar strips, fish skin, and glow beads.",
            specsAndSetupRu = "• Крючки: японские Hayabusa/Owner №7–12 с золотым или никелевым покрытием\n• Количество крючков: 5 – 8 штук с интервалом 20–25 см\n• Грузило на конце: каплевидное или оливка 30–80 г\n• Светонакопительные головки (UV Glow) для ночной и глубоководной ловли.",
            specsAndSetupEn = "• Hooks: Japanese size #7-#12 with real fish skin/holographic flash\n• 5-8 hooks spaced 20-25cm\n• Streamlined drop sinker 40-80g\n• Glow UV beads for twilight.",
            howToUseRu = "Оснастка сбрасывается в толщу воды или на дно. Выполняются короткие ритмичные подбросы с паузами. При поклевке не делать размашистую подсечку, а продолжить плавный подъем — за 1 проводку садится 4-7 рыб сразу.",
            howToUseEn = "Drop to fish layer on sonar. Rhythmic short vertical jerks. Avoid hard hooksets; keep reeling smoothly.",
            expertTipRu = "Для ночной ловли с пирса под фонарями заряжайте фосфорные бусинки карманным ультрафиолетовым фонариком — светящийся в темноте самодур собирает всю ставриду в радиусе 20 метров!",
            expertTipEn = "Charge luminous beads with a UV torch before dropping at night around lighted harbour piers."
        ),

        FishingTackleItem(
            id = "rig_marine_flounder_beads",
            nameRu = "Морская донная снасть на камбалу и пеленгаса (с поплавками)",
            nameEn = "Saltwater Flounder & Turbot Bottom Rig",
            nameKa = "კამბალის და პელენგასის ზღვის ფსკერული",
            category = TackleCategory.RIGS_AND_SYSTEMS,
            iconEmoji = "🪢",
            shortSubtypeRu = "Донный монтаж с плавающими цветными бойлами/бусинами и грунтозацепом",
            shortSubtypeEn = "Sea bottom rig with floating buoyant beads and breakout wire sinker",
            targetFishRu = "Камбала-калкан, камбала-глосса, пеленгас, кефаль, морской налим (галера), бычок-кнут.",
            targetFishEn = "Black Sea turbot, flounder, so-iuy mullet, grey mullet, rockling.",
            descriptionRu = "Тяжелая береговая снасть для песчаных и ракушечных морских кос. Главная изюминка — яркие овальные поплавки из плотного пенопласта у каждого крючка: они поднимают наживку на 5–15 см над дном, делая ее заметной в мутной прибойной волне и спасая от морских крабов.",
            descriptionEn = "Heavy surf bottom rig. Floating beads lift succulent nereis worms or sprat strips above seabed, preventing crab thievery.",
            specsAndSetupRu = "• Грузило: серфовое с проволочными усами-грунтозацепами (Breakaway) 100–150 г\n• Поводки: жесткий флюорокарбон 0.30–0.35 мм (чтобы не путались в прибое)\n• Поплавки: пенопластовые плавающие шарики красного, желтого и флуоресцентно-зеленого цвета\n• Крючки: с длинным цевьем (Long Shank) №2 – 2/0.",
            specsAndSetupEn = "• Lead: 100-150g breakout wire surf sinker\n• Leaders: 0.32mm stiff fluorocarbon\n• Visual: Fluo red/chartreuse foam float beads\n• Hooks: Long shank #2 to 2/0.",
            howToUseRu = "Наживка: морской лиманный червь нереис, полоски свежей хамсы или кильки. Мощный силовой заброс за вторую линию прибоя (70–120 м). Удилище ставится вертикально на стойку с бубенчиком или электронным сигнализатором.",
            howToUseEn = "Bait: Nereis sandworm or fish fillet. Power cast 80-120m beyond surf breakers into trough.",
            expertTipRu = "При ловле камбалы каждые 5-7 минут подтягивайте снасть катушкой на 1-2 оборота — волочащееся по песку грузило поднимает облачко мути, которое камбала видит издалека и моментально атакует!",
            expertTipEn = "Slowly drag rig 1m every 5 minutes: puff of sand attracts foraging turbot from distance."
        ),

        // ==========================================
        // 4. СПИННИНГОВЫЕ ПРИМАНКИ (LURES)
        // ==========================================
        FishingTackleItem(
            id = "lure_minnow_wobbler",
            nameRu = "Воблеры Минноу, Крэнки, Топвотеры (Minnow, Crank, Topwater)",
            nameEn = "Hard Baits: Minnow Twitchbaits & Cranks",
            nameKa = "ვობლერები (მინოუ, კრენკი, პოპერი)",
            category = TackleCategory.LURES_SPINNING,
            iconEmoji = "🐟",
            shortSubtypeRu = "Твичинговые воблеры минноу 50-130мм, крэнки 32-55мм, попперы, уокеры",
            shortSubtypeEn = "Minnow jerkbaits 50-130mm, cranks, poppers, walkers",
            targetFishRu = "Щука, судак, окунь, голавль, жерех, морской луфарь, лаврак (сибас).",
            targetFishEn = "Pike, zander, perch, chub, asp, bluefish, seabass.",
            descriptionRu = "Объемные пластиковые приманки с реалистичной имитацией раненой рыбки:\n• Минноу (Minnow) — узкотелые воблеры (Orbit 110, Rudra 130, Vision Oneten) для рывковой анимации (твичинг).\n• Крэнки (Crank) — пузатые приманки с активнейшей собственной высокочастотной игрой для голавля и окуня.\n• Попперы и уокеры (Topwaters) — поверхностные приманки, издающие звонкий «бульк» и рыскающие «змейкой» (Walk-the-Dog) над водорослями.",
            descriptionEn = "Minnows for snappy jerk retrieve with deadly hang pauses, cranks for high-frequency vibration, poppers and walking stickbaits for thrilling surface strikes.",
            specsAndSetupRu = "• Плавучесть: F (Floating плавающий), SP (Suspending зависающий в толще), S (Sinking тонущий)\n• Заглубление: SSR (0.2м), SR (1м), MR (2м), DR (3-5м)\n• Крючки: острые морские/пресноводные тройники Owner/Decoy.",
            specsAndSetupEn = "• Buoyancy: F, SP (Suspending), S\n• Depth: 0.2m (SSR) to 4m+ (Deep Runner)\n• Premium Owner/Decoy treble hooks.",
            howToUseRu = "Для минноу: два резких рывка кончиком спиннинга – пауза 2-5 секунд (на паузе происходит удар). Для крэнков: равномерная проводка или Stop & Go.",
            howToUseEn = "Twitch-twitch-pause rhythm for minnows. Steady cranking or stop-and-go for crankbaits.",
            expertTipRu = "Суспендеры (SP) с идеальной нейтральной плавучестью — абсолютное оружие по пассивной холодной щуке поздней осенью.",
            expertTipEn = "Suspending minnows (SP) that freeze motionless in the water column trigger massive cold-water pike strikes."
        ),

        FishingTackleItem(
            id = "lure_spoons_spinners",
            nameRu = "Блёсны: Колебалки, Вертушки, Пилькеры, Тейл-спиннеры",
            nameEn = "Spoons, Spinners & Metal Jigs",
            nameKa = "მოციმციმე და მბრუნავი ბლეშნები",
            category = TackleCategory.LURES_SPINNING,
            iconEmoji = "✨",
            shortSubtypeRu = "Колеблющиеся блесны (Kastmaster, Atom), вертушки Mepps, тейл-спиннеры, пилькеры",
            shortSubtypeEn = "Casting spoons (Kastmaster, Syclops), Mepps inline spinners, tail-spinners, metal jigs",
            targetFishRu = "Жерех, щука, окунь, форель, хариус, голавль, сарган, луфарь, ставрида.",
            targetFishEn = "Asp, pike, perch, trout, grayling, chub, garfish, bonito.",
            descriptionRu = "Металлические приманки с непревзойденными баллистическими характеристиками:\n• Колебалки — вихляющая игра, идеальна для щуки и форели; скошенные кастмастеры летят на 80-100 м за жерехом.\n• Вертушки (Inline Spinners) — вращающийся лепесток создает мощнейшую гидроакустическую волну (Mepps Aglia, Comet, Long).\n• Тейл-спиннеры — тяжелое свинцовое тело с лепестком на вертлюжке на хвосте (бомба для глубоких ям).\n• Пилькеры (Micro Metal Jigs) — морские узкие блесны для саргана и пеламиды.",
            descriptionEn = "Kastmasters for distance asp casting, Mepps inline spinners with high acoustic vibration, tail-spinners for deep holes, metal jig pilkers for saltwater speed jigging.",
            specsAndSetupRu = "• Веса: от 1.5 г (форелевые микроколебалки) до 35-60 г (тяжелые жереховые и щучьи блесны)\n• Покрытия: хром, медь, латунь, голографическая чешуя, UV-флюоресцент.",
            specsAndSetupEn = "• Weights: 1.5g micro-spoons to 45g metal jigs\n• Chrome, brass, copper, holographic UV flash.",
            howToUseRu = "Равномерная проводка в разных горизонтах воды, ступенчатая джиговая проводка с падением блесны на дно (колебалки «сыплются» на паузе).",
            howToUseEn = "Steady retrieve or bottom flutter jigging on drop.",
            expertTipRu = "На вертушках обязательно используйте качественный микровертлюжок на подшипнике, иначе лепесток закрутит даже толстый плетеный шнур.",
            expertTipEn = "Always fish inline spinners with ball-bearing swivels to prevent line twist."
        ),

        FishingTackleItem(
            id = "lure_soft_plastics_jig",
            nameRu = "Силиконовые приманки (Виброхвосты, Твистеры, Раки, Слаги)",
            nameEn = "Soft Plastics (Swimbaits, Grubs, Craws, Slugs)",
            nameKa = "სილიკონის სატყуარები (ვიბროკუდა, ტვისტერი)",
            category = TackleCategory.LURES_SPINNING,
            iconEmoji = "🐛",
            shortSubtypeRu = "Съедобный силикон Keitech, Relax, Sawamura, Fanatik от 1.5\" до 7\"",
            shortSubtypeEn = "Scented soft plastics (Keitech, Sawamura) from 1.5 to 7 inches",
            targetFishRu = "Судак, щука, окунь, сом, берш, скорпена, горбыль, морской карась.",
            targetFishEn = "Zander, pike, perch, catfish, rockfish, croaker.",
            descriptionRu = "Эластичные мягкие приманки, пропитанные солями и аминокислотными аттрактантами (креветка, кальмар, рыба, анис). При поклевке хищник не выплевывает приманку, а начинает жадно заглатывать её как настоящую добычу.\n• Виброхвосты (Shad) — пятка на хвосте создает активные колебания.\n• Твистеры (Grub) — серповидный хвост играет на самой медленной проводке.\n• Слаги и черви — пассивный силикон для отводного поводка, дроп-шота и рокфишинга.\n• Раки (Craws) — объемные клешни аппетитно шевелятся на дне.",
            descriptionEn = "Edible salted & scented soft plastics. Swimbait paddles for vibration, grubs for slow swimming, pin-tail slugs for jerk finesse, lifelike crawfish for bottom crawling.",
            specsAndSetupRu = "• Размеры: 1.5-2.0\" (микроджиг), 3.0-4.5\" (судак/щука), 5.5-7.0\" (бигбейты на трофейную щуку)\n• Оснащение: Джиг-головка, Чебурашка с офсетником, Двойник, Джиг-риг.",
            specsAndSetupEn = "• Sizes: 1.5-2\" (finesse), 3-4\" (zander), 5-7\" (trophy pike)\n• Rigging: Jig head, offset cheburashka, double hook, jig-rig.",
            howToUseRu = "Классическая ступенька (2 оборота – 2 секунды пауза), волочение по илистому дну с облачком мути, короткие высокочастотные подбросы удилищем.",
            howToUseEn = "Standard 2-turn bottom hop, bottom dragging with mud puffs, sharp rod tip snaps.",
            expertTipRu = "В сумерках и на глубинах свыше 6 метров используйте силикон с UV-свечением (ультрафиолетовый фиолетовый, шартрез и машинное масло с блестками).",
            expertTipEn = "In deep water and night conditions UV-reactive Chartreuse and Motor Oil colors draw the most strikes."
        ),

        // ==========================================
        // 5. НАТУРАЛЬНЫЕ НАЖИВКИ И НАСАДКИ (BAITS)
        // ==========================================
        FishingTackleItem(
            id = "bait_natural_all",
            nameRu = "Живые и натуральные наживки (Мотыль, Опарыш, Червь, Нереис, Живец)",
            nameEn = "Live & Natural Baits",
            nameKa = "ცოცხალი სატყუარები (ჭია, ოპარიში, მოტილი, ნერეისი)",
            category = TackleCategory.BAITS_NATURAL,
            iconEmoji = "🪱",
            shortSubtypeRu = "Мотыль крупный/кормовой, опарыш белый/красный/пинка, червь навозный/выползок/дендробена, морской нереис",
            shortSubtypeEn = "Bloodworms, maggots/pinkies, red earthworms/nightcrawlers/dendrobaena, marine nereis worm, live minnows",
            targetFishRu = "Все виды пресноводных и морских рыб.",
            targetFishEn = "All freshwater and saltwater fish species.",
            descriptionRu = "Главное секретное оружие любого рыболова:\n• Мотыль (личинка комара-дергуна) — наживка №1 для зимней ловли, леща, плотвы и карася в холодной воде.\n• Опарыш (личинка мухи) — универсален, отлично держится на крючке, выдерживает десятки поклёвок.\n• Навозный красный червь и Выползок — любимое лакомство карася, сома, линя, леща и карпа.\n• Морской червь (Нереис) — непревзойденная черноморская насадка для кефали, саргана, ставриды и скорпены.\n• Живец (карасик, плотва, верховка) — для щуки, судака, окуня и налима.",
            descriptionEn = "Bloodworms (king of cold water), maggots (resilient multi-bite bait), red compost worms (sweet juice attraction for carp/tench), Nereis polychaete worms (essential Black Sea bait).",
            specsAndSetupRu = "• Насаживание: мотыль за головку (2-5 шт), опарыш за краешек кожицы у тупого конца, червь чулком или пучком.\n• Хранение: мотыль в сырой газете в холодильнике (+2..+4°C), нереис в морском влажном песке или водорослях.",
            specsAndSetupEn = "• Hooking: bloodworm through head, maggot through blunt end skin, worms in juicy cluster\n• Store at +2°C to +5°C.",
            howToUseRu = "Комбинируйте «бутерброды»: мотыль + опарыш, червь + кукуруза. Подвижные кончики червя привлекают рыбу с расстояния.",
            howToUseEn = "Create 'cocktail' baits: bloodworm + maggot, worm + sweetcorn.",
            expertTipRu = "Для ловли сома и крупного карпа насаживайте пучок из 15-20 выползков — шевелящийся клубок источает сильнейший шлейф феромонов в воде.",
            expertTipEn = "A massive cluster of 15 nightcrawlers emits a powerful scent trail for trophy catfish and carp."
        ),

        FishingTackleItem(
            id = "bait_plant_grains_dough",
            nameRu = "Растительные насадки (Кукуруза, Перловка, Манка, Горох, Мастырка)",
            nameEn = "Plant Baits: Corn, Barley, Semolina, Peas",
            nameKa = "მცენარეული სატყუარა (სიმინდი, ქერი, მანის ცომი, ბარდა)",
            category = TackleCategory.BAITS_NATURAL,
            iconEmoji = "🌽",
            shortSubtypeRu = "Сладкая кукуруза Bonduelle, пареная перловка в термосе, манная болтушка, гороховая мастырка",
            shortSubtypeEn = "Sweetcorn, steamed pearl barley, semolina dough (manna), pea mastyrka dough",
            targetFishRu = "Карась, карп, сазан, лещ, плотва, язь, голавль, белый амур, линь.",
            targetFishEn = "Crucian, carp, bream, roach, chub, grass carp, tench.",
            descriptionRu = "Лучшие летние насадки для мирной рыбы в теплой воде:\n• Кукуруза сладкая консервированная — яркий цвет и сладкий сахарный вкус привлекает карпа, сазана и крупного карася.\n• Перловка пареная — распаривается в термосе 2-3 часа, обваливается в панировочных сухарях с чесноком или анисом.\n• Манная болтушка — замешивается со шприца прямо на крючок мягким пушистым облаком.\n• Гороховая мастырка — классика для ловли леща и карася на фидер и «соску».",
            descriptionEn = "Warm-water summer staples: sweetcorn for big carp/bream, steamed barley rolled in breadcrumbs and garlic, semolina paste squeezed from syringe.",
            specsAndSetupRu = "• Ароматизаторы: чеснок, ваниль, анис, кориандр, мёд, укроп, конопляное масло.\n• Насаживание: 1-3 зерна кукурузы с открытым жалом крючка.",
            specsAndSetupEn = "• Flavors: Garlic, vanilla, anise, honey, coriander\n• 1-3 grains on hook with exposed point.",
            howToUseRu = "Используются на поплавочных и донных снастях, а также добавляются в прикормку цельными зернами для удержания крупной рыбы на точке.",
            howToUseEn = "Fish on float and feeder; add loose grains to groundbait to hold fish in swim.",
            expertTipRu = "Добавьте зубчик давленного чеснока в банку с перловкой за 2 часа до рыбалки — карась сходит с ума от чесночного аромата в 90% водоёмов!",
            expertTipEn = "Add one crushed garlic clove to your steamed barley: crucian carp can't resist it."
        ),

        // ==========================================
        // 6. КАРПОВЫЕ БОЙЛЫ И ПЕЛЛЕТС (CARP & FEEDER)
        // ==========================================
        FishingTackleItem(
            id = "bait_boilies_pellets",
            nameRu = "Бойлы, Wafters, Пеллетс и Прикормочные смеси",
            nameEn = "Carp Boilies, Pop-ups, Pellets & Groundbaits",
            nameKa = "ბოილები, Pop-Up, პელეტსი და გრუნტბეიტი",
            category = TackleCategory.CARP_FEEDER_BAITS,
            iconEmoji = "🟤",
            shortSubtypeRu = "Тонущие и плавающие Pop-Up бойлы 8-24мм, форелевый/халибут пеллетс 2-14мм, сыпучая прикормка",
            shortSubtypeEn = "Bottom & Pop-up boilies 8-24mm, halibut pellets, method groundbait mixes",
            targetFishRu = "Карп, сазан, белый амур, толстолобик, крупный лещ, линь, сом.",
            targetFishEn = "Carp, wild carp, grass carp, silver carp, giant bream, catfish.",
            descriptionRu = "Вершина современного карпфишинга и флэт-фидера:\n• Тонущие бойлы — плотные питательные вареные или пылящие шарики из рыбной, птичьей или зерновой муки.\n• Pop-Up (плавающие) — яркие шарики с высокой плавучестью, приподнимающие насадку над ковром ила и травы.\n• Wafters (нейтральной плавучести) — идеальный баланс: крючок лежит на дне, а насадка покачивается сверху.\n• Пеллетс (гранулы) — прессованный жирный рыбный комбикорм с высоким содержанием протеина.",
            descriptionEn = "Boilies (dense nutrient-packed high protein balls), Pop-ups (buoyant hi-viz lures lifted off silt), Wafters (neutral buoyancy for instant suction), Pellets (pressed halibut oil pellets).",
            specsAndSetupRu = "• Топовые ароматы: Слива (Plum), Клубника (Strawberry), Ананас (Pineapple), Squid & Octopus (Кальмар-Осьминог), Krill (Криль), Monster Crab, Scopex, Чеснок.\n• Монтаж: Волосяная оснастка (Hair Rig) с силиконовым стопором для бойлов.",
            specsAndSetupEn = "• Top flavors: Squid-Octopus, Krill, Plum, Pineapple, Monster Crab, Garlic\n• Rig: Hair Rig with boilie needle and bait stops.",
            howToUseRu = "Проткнуть бойл насадочной иглой, захватить петлю волосяной оснастки, протянуть волос сквозь бойл и зафиксировать стопором. Закормить точку спомбом смесью резаных бойлов, пеллетса и кукурузы.",
            howToUseEn = "Use baiting needle to thread boilie onto hair loop, insert boilie stop. Spod loose feed to area.",
            expertTipRu = "Комбинация «Снеговик» (тонущий бойл 14 мм темный + половинка плавающего яркого поп-апа 10 мм) — самая результативная насадка на диких сазанов и карпов!",
            expertTipEn = "The 'Snowman' setup (14mm bottom boilie topped with a 10mm bright pop-up) is the #1 trophy carp catcher."
        ),

        // ==========================================
        // 7. ЛЕСКИ, ШНУРЫ, ПОВОДКИ (LINES & LEADERS)
        // ==========================================
        FishingTackleItem(
            id = "lines_braid_fluorocarbon",
            nameRu = "Плетеные шнуры (PE Braid), Флюорокарбон и Поводки",
            nameEn = "Braided PE Lines, Fluorocarbon & Leaders",
            nameKa = "დაწნული ძუები (PE), ფლუოროკარბონი და სადავეები",
            category = TackleCategory.LINES_AND_LEADERS,
            iconEmoji = "🧵",
            shortSubtypeRu = "4-жильные и 8-жильные шнуры PE #0.2 – #4.0, 100% флюорокарбон 0.10 – 0.70мм, титановые поводки",
            shortSubtypeEn = "4-braid & 8-braid PE lines, 100% Fluorocarbon, Titanium & Steel wire trace",
            targetFishRu = "Все виды рыб.",
            targetFishEn = "All fish species.",
            descriptionRu = "• Плетеный шнур PE — нулевая растяжимость (100% чувствительность поклевки и контроль дна). 4-жильный PE устойчив к ракушечнику и веткам; 8-жильный PE идеально круглый, гладкий и бесшумный для сверхдальних забросов.\n• Флюорокарбон 100% — показатель преломления света почти равен воде (абсолютно невидим для пугливой рыбы), тонет в 3 раза быстрее лески, не боится зубов судака и острых ракушек.\n• Титановые поводки и струна — не сминаются, не имеют памяти, защищают от щучьих зубов.",
            descriptionEn = "Braided PE lines offer zero stretch and tactile sensitivity. 100% Fluorocarbon matches water's refractive index (virtually invisible). Titanium wire resists pike teeth without kinking.",
            specsAndSetupRu = "• Диаметры: PE #0.2-#0.4 (микроджиг), PE #0.8-#1.2 (джиг/твичинг), PE #2.0-#4.0 (хэви/сом)\n• Узлы: Морковка (Mahin knot) и FG Knot для связывания плетенки с флюорокарбоном; Palomar и Клинч для крючков и застежек.",
            specsAndSetupEn = "• PE #0.2 to #4.0\n• Knots: FG Knot & Albright/Mahin for line-to-leader; Palomar for snaps.",
            howToUseRu = "Всегда привязывайте к плетеному шнуру поводок из флюорокарбона (длиной 0.5-1.5 м) для маскировки и защиты от абразива.",
            howToUseEn = "Always tie a 1m fluorocarbon shock leader to your braid for stealth and abrasion resistance.",
            expertTipRu = "Узел «FG Knot» — самый прочный и тонкий узел в мире для соединения шнура и флюорокарбона: он легко пролетает сквозь самые мелкие кольца удилища без ударов.",
            expertTipEn = "The FG knot provides 100% line strength and glides effortlessly through micro guides."
        ),

        // ==========================================
        // 8. КРЮЧКИ И ФУРНИТУРА (TERMINAL TACKLE)
        // ==========================================
        FishingTackleItem(
            id = "hooks_terminal_tackle",
            nameRu = "Крючки, Офсетники, Тройники, Застежки и Вертлюжки",
            nameEn = "Hooks, Offset Hooks, Trebles & Terminal Snaps",
            nameKa = "ნემსკავები, ოფსეტური, სამკაპა, კარაბინები",
            category = TackleCategory.TERMINAL_TACKLE,
            iconEmoji = "🪝",
            shortSubtypeRu = "Одинарные крючки №20 – 10/0, офсетники Wide Gape, тройники Owner ST-36, застежки Duo-Lock",
            shortSubtypeEn = "Single hooks, Wide Gape offset hooks, Owner ST-36 trebles, Duo-Lock snaps & rolling swivels",
            targetFishRu = "Все виды рыб.",
            targetFishEn = "All fish species.",
            descriptionRu = "Качественная фурнитура — залог того, что трофей не сойдет на вываживании:\n• Офсетные крючки (Offset Hooks) — со ступенькой у колечка для монтажа силиконовых незацепляек.\n• Тонкие одинарники из высокоуглеродистой стали с химической заточкой жала (Owner, Decoy, Gamakatsu).\n• Мощные кованые карповые и сомовьи крючки.\n• Силовые застежки Duo-Lock и Snap для быстрой смены воблеров и джига.",
            descriptionEn = "Chemically sharpened high-carbon steel hooks (Owner, Decoy, Gamakatsu), Wide Gape offsets for weedless soft plastics, strong Duo-Lock quick snaps.",
            specsAndSetupRu = "• Формы: Round Bend, Crystal, Wide Gape, Curved Shank, Chod Hook\n• Застежки: разрывная нагрузка от 3 кг (микро) до 30-50 кг (хэви).",
            specsAndSetupEn = "• Hook shapes: Wide Gape, Curved Shank, Round Bend\n• Snap strength: 3kg to 50kg.",
            howToUseRu = "Проверять остроту жала ногтем перед каждым забросом (острое жало мгновенно впивается в ноготь без скольжения). Своевременно менять затупленные крючки.",
            howToUseEn = "Test hook sharpness on fingernail. Discard or hone dull hooks immediately.",
            expertTipRu = "Для джига в крепком коряжнике используйте офсетные крючки из тонкой упругой проволоки: при мертвом зацепе крючок разгибается мощным шнуром и спасает приманку, после чего легко выправляется плоскогубцами.",
            expertTipEn = "In heavy timber use medium-wire offset hooks: on a snag you can straighten the hook with heavy braid to save the lure."
        ),

        // ==========================================
        // 9. ЗИМНИЕ СНАСТИ (WINTER & ICE)
        // ==========================================
        FishingTackleItem(
            id = "winter_ice_tackle",
            nameRu = "Зимние снасти со льда (Балалайка, Жерлицы, Балансиры, Мормышки)",
            nameEn = "Winter Ice Fishing Tackle (Jigs, Tip-ups, Balancers)",
            nameKa = "ზამთრის ყინულის აღჭურვილობა (ჟერლიცა, მორმიშკა)",
            category = TackleCategory.WINTER_TACKLE,
            iconEmoji = "❄️",
            shortSubtypeRu = "Пенопластовые балалайки с лавсановым кивком, вольфрамовые мормышки, балансиры Rapala/Lucky John, зимние жерлицы с флажком",
            shortSubtypeEn = "Foam balalaika rods with mylar spring nod, tungsten mormyshkas, ice balance jigs, flag tip-ups",
            targetFishRu = "Окунь, щука, судак, плотва, подлещик, налим, форель со льда.",
            targetFishEn = "Ice perch, pike, zander, roach, bream, burbot.",
            descriptionRu = "Специальный арсенал для подледной ловли в лунках:\n• Удочка-балалайка — легчайшая пенопластовая удочка со встроенной катушкой, ложится прямо в теплую ладонь.\n• Лавсановый кивок (сторожок) — фиксирует нежнейшие поклёвки плотвы и леща на подъем.\n• Вольфрамовые мормышки (гвоздешарик, гвоздекубик, чёртик, уралка, дробинка) — тяжелый вольфрам мгновенно тонет на глубину.\n• Балансиры и Раттлины (VIB) — выписывают широкую восьмерку под лункой, привлекая щуку и окуня с десятков метров.\n• Жерлицы с флажком — подледная ловля щуки на живца: при хватке пружина выстреливает яркий красный флажок вверх!",
            descriptionEn = "Balalaika foam ice rods, mylar bite indicators, tungsten ice jigs (devil, ball, bead), ice balance lures (Rapala Jigging Rap), flag tip-ups for live-bait pike.",
            specsAndSetupRu = "• Леска зимняя: специальная морозостойкая калиброванная мононить 0.06 - 0.12 мм (мормышка) и 0.25 - 0.40 мм (жерлицы)\n• Балансиры: 3, 5, 7, 9 см весом от 5 до 28 г.",
            specsAndSetupEn = "• Cold-resistant ice mono 0.07-0.12mm (jig) to 0.35mm (tip-up)\n• Ice balance lures 3 to 9cm.",
            howToUseRu = "Пробурить серию лунок ледобуром от берега к глубине. Высокочастотная игра мормышкой с подъемом на 30-50 см от дна. Ожидание «выстрела» флажка на жерлице.",
            howToUseEn = "Drill hole transect with ice auger. High-frequency jigging rhythm with 40cm lift.",
            expertTipRu = "Безнасадочная мормышка «Гвоздешарик с латунным или хамелеон-шариком» ловит крупного окуня и плотву без всякой насадки за счет звонкого стука шарика по цевью крючка.",
            expertTipEn = "Tungsten 'Nail-Bead' jig with loose brass bead catches jumbo perch without live bait due to acoustic tapping on hook shank."
        ),

        // ==========================================
        // 10. BIG GAME & ОКЕАНСКИЙ ТРОЛЛИНГ
        // ==========================================
        FishingTackleItem(
            id = "big_game_trolling_gear",
            nameRu = "Big Game троллинг (Bent Butt удилища, Tiagra 80W, Спредер-бары)",
            nameEn = "Big Game Offshore Trolling Gear (Bent Butt, Tiagra 80W, Spreader Bars)",
            nameKa = "ბიგ გეიმ ტროლინგი (Bent Butt, Tiagra, სპრედერ ბარი)",
            category = TackleCategory.BIG_GAME_OCEANIC,
            iconEmoji = "🌊",
            shortSubtypeRu = "Bent Butt 80-130 lb с роликовыми кольцами AFTCO, 2-скоростные мультипликаторы Shimano Tiagra / Penn International, октопусы с юбкой",
            shortSubtypeEn = "Bent Butt 80-130lb rods, Shimano Tiagra 80W reels, resin head trolling skirts & spreader bars",
            targetFishRu = "Синий и черный марлин, желтоперый и синеперый тунец, махи-махи (дорадo), парусник, ваху, гигантский каранкс (GT).",
            targetFishEn = "Blue & Black marlin, yellowfin tuna, bluefin tuna, mahi-mahi, sailfish, wahoo, GT.",
            descriptionRu = "Тяжелая морская артиллерия для борьбы с полутонными океанскими гигантами:\n• Bent Butt удилища — изогнутый комель снижает рычаг нагрузки на спину рыболова и фиксируется в бортовом стакане или боевом кресле.\n• Роликовые кольца AFTCO — сверхпрочные ролики на подшипниках выдерживают сумасшедшее трение монофила на скорости смотки до 60 км/ч.\n• Двухскоростные мультипликаторы с рычажным тормозом (Lever Drag) — переключение на пониженную передачу при выкачивании рыбы со дна.\n• Спредер-бары (Spreader Bars) и Тизеры (Teasers) — имитируют стаю спасающихся кальмаров или летучих рыб, позади которой идет приманка с крючком.",
            descriptionEn = "Bent butt 80-130lb rods with roller guides, 2-speed lever drag reels, spreader bars mimicking fleeing squid schools, resin-head skirts.",
            specsAndSetupRu = "• Леска: Монофил Hi-Vis 80-130 lb (1000+ метров) + шок-лидер из моно 200-400 lb.\n• Крючки: Закаленные кованые морские крючки 9/0 – 12/0 (Mustad 7691S / Owner Jobu).",
            specsAndSetupEn = "• Line: 80-130lb mono (1000m+) + 300lb wind-on leader\n• Hooks: Mustad 7691S / Owner Jobu 9/0-11/0.",
            howToUseRu = "Распустить приманки за катером на дистанцию от 20 до 70 метров ступенчатым веером с использованием аутригеров (Outriggers). Скорость троллинга 6-9 узлов.",
            howToUseEn = "Spread lures via outriggers from short corner to long shotgun at 7-9 knots trolling speed.",
            expertTipRu = "При поклевке тунца или марлина НИКОГДА не сбрасывайте газ катера мгновенно: продолжайте движение 5-10 секунд, чтобы крючок надежно пробил костистую пасть хищника!",
            expertTipEn = "Do not pull throttle back immediately on a strike: keep forward momentum for 5-10 seconds to ensure solid hookset."
        ),

        // ==========================================
        // 11. НАХЛЫСТ (FLY FISHING)
        // ==========================================
        FishingTackleItem(
            id = "fly_fishing_arsenal",
            nameRu = "Нахлыстовый комплект (Fly Rod #4-#8, Шнуры WF, Мушки и Стримеры)",
            nameEn = "Fly Fishing Setup (Fly Rod #4-#8, WF Lines, Dry Flies & Streamers)",
            nameKa = "ნაჰლისტური კომპლექტი (ჯოხი #4-#8, WF ძუა, ბუზები)",
            category = TackleCategory.FLY_FISHING,
            iconEmoji = "🪰",
            shortSubtypeRu = "Одноручные и двуручные (Spey/Switch) удилища #3-#9 класса, катушки Large Arbor с дисковым тормозом, конические шнуры WF, сухие/мокрые мушки, стримеры Woolly Bugger",
            shortSubtypeEn = "Fly rods #3 to #9 wt, Large Arbor disc drag reels, Weight Forward (WF) lines, dry flies, Czech nymphs, streamers",
            targetFishRu = "Ручьевая и радужная форель, хариус, лосось, семга, кумжа, голавль, щука, тарпон, костеротая рыба (Bonefish).",
            targetFishEn = "Brown & rainbow trout, grayling, Atlantic salmon, sea trout, chub, pike, bonefish.",
            descriptionRu = "Искусство заброса невесомой приманки за счет веса самого нахлыстового шнура:\n• Нахлыстовое удилище (Fly Rod) — гибкий графитовый бланк параболического строя со змеевидными кольцами (Snake Guides).\n• Катушка Large Arbor — служит для хранения шнура, балансировки удилища и плавного торможения рыбы.\n• Шнур WF (Weight Forward) — торпедообразное утолщение в передней части загружает удилище и пробивает ветер.\n• Мушки: Сухие (Dry Flies - имитируют упавших на воду поденок и ручейников), Нимфы (Nymphs - тонут на дно с вольфрамовой головкой), Стримеры (Streamers - имитируют малька и пиявку).",
            descriptionEn = "Weight-forward fly lines casting weightless dry flies (mayflies/caddis), tungsten beadhead nymphs, Woolly Bugger streamers, and saltwater crab flies.",
            specsAndSetupRu = "• Классы: #3-#4 (хариус/форель в малых реках), #5-#6 (универсал форель/голавль), #8-#10 (лосось, щука, морской нахлыст)\n• Подлесок: Конический флюорокарбоновый 9ft (0.12 - 0.22 мм).",
            specsAndSetupEn = "• Rod weights: #3-#4 (small streams), #5-#6 (all-round trout), #8-#9 (salmon/pike)\n• Leaders: 9ft tapered fluorocarbon.",
            howToUseRu = "Техника двойной тяги (Double Haul) для дальних забросов. Подача сухой мушки без усов и борозжения (Dead Drift) по струе реки.",
            howToUseEn = "Master overhead cast and roll cast. Allow dry fly to drift naturally without drag on current.",
            expertTipRu = "Стример «Woolly Bugger» оливкового или черного цвета — самая уловистая мушка в мире: она ловит абсолютно любую хищную и полухищную рыбу на любой реке и озере планеты.",
            expertTipEn = "The olive Woolly Bugger streamer is universally considered the single most effective fly pattern ever tied."
        ),

        // ==========================================
        // 12. МОРСКОЙ РОКФИШИНГ И ЭГИНГ (EGING)
        // ==========================================
        FishingTackleItem(
            id = "rockfishing_eging_gear",
            nameRu = "Морской Рокфишинг и Эгинг (Rockfishing, Micro Jigs, Egi Squid)",
            nameEn = "Marine Rockfishing & Shore Eging (Ajing, Micro Jigs, Squid Egi)",
            nameKa = "ზღვის როკფიშინგი და ეგინგი (Ajing, მიკრო ჯიგი, კალმარის Egi)",
            category = TackleCategory.ROCKFISHING_SEA,
            iconEmoji = "🦐",
            shortSubtypeRu = "Спиннинги Ajing/Mebaring с вклейкой Solid Tip, микропилькеры (Micro Metal Jigs 1-7г), съедобная резина Marukyu/Berkley, приманки на кальмара Egi 2.5-3.5",
            shortSubtypeEn = "Ajing & Mebaring rods with Solid Tip, micro metal jigs 1.5-7g, PowerIsome scented worms, Egi squid jigs",
            targetFishRu = "Ставрида (Aji), ерш-скорпена (Mebaru), ласкирь (морской карась), горбыль, сарган, луфарь, кальмары и каракатицы.",
            targetFishEn = "Horse mackerel (Aji), rockfish (Mebaru), sea bream, scorpionfish, bluefish, squid, cuttlefish.",
            descriptionRu = "Японская эстетика морской береговой ловли с пирсов, волнорезов и скал:\n• Ajing удилища — сверхлегкие бланки с цельнографитовой вершинкой (Solid Tip), регистрируют всасывание приманки ставридой в толще воды.\n• Микропилькеры (Micro Metal Jigs) — миниатюрные свинцовые и вольфрамовые блесны 2-7г со светящимся ассист-хуком (Assist Hook) и голографическим покрытием, летят за горизонт.\n• Съедобный силикон (Marukyu PowerIsome, Ecogear) — насыщенные аминокислотами имитации морских червей нереиса, которые рыба не выпускает изо рта.\n• Эгинг (Eging) — ловля кальмаров на воблеры-креветки «Egi» с венчиком острых безбородочных иголок на хвосте.",
            descriptionEn = "Japanese shore rockfishing gear: ultra-responsive Solid Tip Ajing rods, casting micro jigs with glowing assist hooks, scented Isome worms, Egi squid lures.",
            specsAndSetupRu = "• Шнур: Сверхтонкий PE #0.15 - #0.3 или эстер (Ester line 0.08 мм) + поводок флюр 0.12-0.16 мм.\n• Джиг-головки: 0.5 – 3.0 г с крючками Decoy / Gamakatsu.",
            specsAndSetupEn = "• Line: Micro PE #0.2 / Ester line + 0.14mm fluorocarbon leader\n• Jigheads: 0.5g to 3.5g.",
            howToUseRu = "Ночная ловля под фонарями на пирсе: ступенчатая пелагическая проводка в толще воды короткими двойными подбросами (Twitch-Twitch-Fall).",
            howToUseEn = "Night pier fishing under spotlights: pelagic twitch-pause sequence along dock pilings and rock crevices.",
            expertTipRu = "Ультрафиолетовый (UV/Glow) фонарик для «зарядки» фосфорного силикона и пилькеров перед каждым забросом утраивает количество поклёвок ночной ставриды и скорпены!",
            expertTipEn = "Charging your glow micro jigs and soft plastics with a UV flashlight before casting multiplies night strike rates by 3x."
        ),

        // ==========================================
        // 13. СОМОВЬИ СНАСТИ И КВОК
        // ==========================================
        FishingTackleItem(
            id = "catfish_clonk_gear",
            nameRu = "Сомовья трофейная снасть и Квок (Clonk, Подводный поплавок, Heavy)",
            nameEn = "Catfish Heavy Clonk Setup (Wood/Carbon Clonk, Sub-floats, Big Game Mono)",
            nameKa = "ლოქოს მძიმე აღჭურვილობა და კვოკი (Sub-Float, Clonk)",
            category = TackleCategory.CATFISH_CLONK,
            iconEmoji = "🪓",
            shortSubtypeRu = "Мощные стеклопластиковые/композитные удилища 200-500г, мультипликаторы Penn Squall / Shimano Saragosa, анатомические квоки, подводные поплавки (Subfloat)",
            shortSubtypeEn = "Catfish heavy rods 200-500g, Penn Squall multiplier, hand-crafted acoustic wood/carbon clonk, rattling sub-surface floats",
            targetFishRu = "Европейский сом (Silurus glanis), канальный сом, африканский клариевый сом.",
            targetFishEn = "Wels catfish, flathead catfish, blue catfish.",
            descriptionRu = "Специализированная снасть для охоты на крупнейшего пресноводного хищника Евразии:\n• Квок (Clonk) — древний деревянный или карбоновый инструмент с особой пяткой (ложкой): при ударе о воду создает глухой хлопок с кавитационной воздушной волной, заставляющий сома подняться со дна к лодке.\n• Монтаж с подводным поплавком (Sub-Float) — держит гигантский пучок наживки (выползки, живец, пиявки, перловица) в 20-50 см над дном, покачиваясь на течении и издавая шум встроенными погремушками.\n• Сверхмощная фурнитура — разрывная нагрузка поводков от 50 до 100 кг, усиленные кованые одинарники и тройники.",
            descriptionEn = "Acoustic clonk popping the water surface to trigger giant catfish off the river bed, rattling sub-floats suspending live bait, 100kg Kevlar/Mono leader.",
            specsAndSetupRu = "• Шнур: 8-жильный PE #6.0 - #10.0 (0.45 - 0.60 мм) с тестом 50-80 кг\n• Поводковый материал: Сверхпрочный кевларовый или монофильный лидер 1.0 - 1.2 мм\n• Грузила: 150 – 300 г с полимерным покрытием (чтобы сом не чувствовал металл).",
            specsAndSetupEn = "• Line: PE #8.0 (60-80kg) + 1.2mm coated mono/kevlar leader\n• Lead weights: 150-300g rubberized sinkers.",
            howToUseRu = "Сплавляться на лодке по речной яме. Опустить наживку строго под лодку в средние слои воды (по эхолоту). Серия из 3-4 ритмичных ударов квоком с паузой 15-20 секунд.",
            howToUseEn = "Drift over deep river holes while monitoring sonar. Strike water with clonk in rhythmic 3-pop cadence with 15s pause.",
            expertTipRu = "Пучок из 25-30 крупных червей-выползков, подсаженных на один кованый крючок 6/0 вместе с кусочком кальмара — непреодолимое лакомство даже для сытого сома весом за 50 кг!",
            expertTipEn = "A massive ball of 25-30 live nightcrawlers paired with a sliver of squid creates irresistible scent trails for trophy wels catfish."
        )
    )
}
