package com.example.data.model

import com.example.util.AppLanguage

data class FishFinderModelItem(
    val id: String,
    val brand: String, // Garmin, Lowrance, Humminbird, Deeper, Raymarine, Simrad, Практик, Calypso
    val modelName: String,
    val categoryRu: String,
    val categoryEn: String,
    val iconEmoji: String,
    val displaySpecsRu: String,
    val displaySpecsEn: String,
    val sonarTechnologiesRu: String,
    val sonarTechnologiesEn: String,
    val transducerModelRu: String,
    val transducerModelEn: String,
    val maxDepthMetersRu: String,
    val maxDepthMetersEn: String,
    val powerAndGpsRu: String,
    val powerAndGpsEn: String,
    val descriptionRu: String,
    val descriptionEn: String,
    val keyFeaturesRu: List<String>,
    val keyFeaturesEn: List<String>,
    val howToReadSonarRu: String,
    val howToReadSonarEn: String,
    val proTipRu: String,
    val proTipEn: String
) {
    fun getCategory(lang: AppLanguage): String = if (lang == AppLanguage.RUSSIAN) categoryRu else categoryEn
    fun getDisplaySpecs(lang: AppLanguage): String = if (lang == AppLanguage.RUSSIAN) displaySpecsRu else displaySpecsEn
    fun getSonarTech(lang: AppLanguage): String = if (lang == AppLanguage.RUSSIAN) sonarTechnologiesRu else sonarTechnologiesEn
    fun getTransducer(lang: AppLanguage): String = if (lang == AppLanguage.RUSSIAN) transducerModelRu else transducerModelEn
    fun getMaxDepth(lang: AppLanguage): String = if (lang == AppLanguage.RUSSIAN) maxDepthMetersRu else maxDepthMetersEn
    fun getPowerGps(lang: AppLanguage): String = if (lang == AppLanguage.RUSSIAN) powerAndGpsRu else powerAndGpsEn
    fun getDescription(lang: AppLanguage): String = if (lang == AppLanguage.RUSSIAN) descriptionRu else descriptionEn
    fun getFeatures(lang: AppLanguage): List<String> = if (lang == AppLanguage.RUSSIAN) keyFeaturesRu else keyFeaturesEn
    fun getSonarReading(lang: AppLanguage): String = if (lang == AppLanguage.RUSSIAN) howToReadSonarRu else howToReadSonarEn
    fun getTip(lang: AppLanguage): String = if (lang == AppLanguage.RUSSIAN) proTipRu else proTipEn
}

object FishingSonarsDatabase {
    val allSonars: List<FishFinderModelItem> = listOf(
        // ==========================================
        // 1. GARMIN
        // ==========================================
        FishFinderModelItem(
            id = "garmin_echomap_ultra_122sv",
            brand = "Garmin",
            modelName = "Garmin ECHOMAP Ultra 122sv / 102sv",
            categoryRu = "Морской и лодочный картплоттер с LiveScope",
            categoryEn = "Marine & Freshwater Chartplotter with LiveScope",
            iconEmoji = "📡",
            displaySpecsRu = "12\" (1280x800 px) IPS яркий сенсорный экран с антибликовым покрытием и кнопками управления",
            displaySpecsEn = "12\" (1280x800 px) IPS bright multi-touch display with keyed assist",
            sonarTechnologiesRu = "Ultra High-Definition SideVü, ClearVü CHIRP, Традиционный CHIRP (150-240 кГц), Полная поддержка LiveScope LVS34",
            sonarTechnologiesEn = "Ultra High-Definition SideVü, ClearVü CHIRP, Traditional CHIRP, Panoptix LiveScope Plus support",
            transducerModelRu = "GT56UHD-TM (All-in-one: 455/800/1000 кГц UHD) или LiveScope LVS34-GL",
            transducerModelEn = "GT56UHD-TM (455/800/1000 kHz UHD) or LiveScope LVS34-GL",
            maxDepthMetersRu = "Традиционный: до 250 м, ClearVü: 120 м, SideVü: 150 м в обе стороны",
            maxDepthMetersEn = "Traditional: up to 250m, ClearVü: 120m, SideVü: 150m total spread",
            powerAndGpsRu = "10-32V DC, 26W, Встроенный высокоточный 10 Гц GPS/GLONASS/Galileo, NMEA 2000, Wi-Fi, Quickdraw Contours",
            powerAndGpsEn = "10-32V DC, 26W, Built-in 10Hz GPS, NMEA 2000, Garmin Marine Network, Quickdraw Contours",
            descriptionRu = "Флагманский прибор для профессиональных рыболовов и морских катеров. Позволяет отрисовывать собственные батиметрические карты глубин с шагом 30 см (Quickdraw Contours) прямо на ходу лодки.",
            descriptionEn = "Top-tier tournament chartplotter with UHD scanning sonar, live bathymetry creation, and plug-and-play Panoptix LiveScope support.",
            keyFeaturesRu = listOf(
                "Подключение датчика реального времени Garmin Panoptix LiveScope Plus (LVS34)",
                "Автоматическая отрисовка карт глубин Quickdraw Contours с сохранением на microSD",
                "Связь по Wi-Fi со смартфоном через приложение ActiveCaptain",
                "Морские карты BlueChart g3 Vision с авто-гидом Auto Guidance"
            ),
            keyFeaturesEn = listOf(
                "Direct Panoptix LiveScope Plus LVS34 plug-in",
                "Real-time HD mapping with Quickdraw Contours (1-foot contours)",
                "ActiveCaptain mobile app integration",
                "Navionics & BlueChart g3 premium coastal charts"
            ),
            howToReadSonarRu = "В режиме SideVü темная полоса по центру — это толща воды под лодкой, а светлые рельефные участки по бокам — это дно. Белые яркие точки с длинными темными тенями — это стоящая рыба или закоряженные бровки.",
            howToReadSonarEn = "In SideVü mode, the central dark column is water column. Bright returns casting dark shadows indicate suspended fish and structure.",
            proTipRu = "Используйте палитру 'Vivid' (высококонтрастная медная или изумрудная) — она четко разделяет жесткое дно (ракушечник) от мягкого ила.",
            proTipEn = "Use Vivid color palettes (Copper or Emerald) to effortlessly distinguish hard gravel bottoms from soft silt."
        ),

        FishFinderModelItem(
            id = "garmin_livescope_plus_lvs34",
            brand = "Garmin",
            modelName = "Garmin Panoptix LiveScope Plus System (LVS34 + GLS10)",
            categoryRu = "Сонар живого видеосканирования в реальном времени",
            categoryEn = "Live Real-Time Scanning Sonar System",
            iconEmoji = "🎯",
            displaySpecsRu = "Подключается к мониторам GPSMAP / ECHOMAP Ultra / UHD2",
            displaySpecsEn = "Pairs with GPSMAP / ECHOMAP Ultra / UHD2 units",
            sonarTechnologiesRu = "Live Forward (вперед по ходу), Live Down (под лодку), Live Perspective (панорама мелководья 360°)",
            sonarTechnologiesEn = "Live Forward, Live Down, and Perspective Mode (for shallow flats)",
            transducerModelRu = "LVS34 с встроенной системой стабилизации AHRS (акселерометры и гироскоп)",
            transducerModelEn = "LVS34 transducer with internal AHRS image stabilization",
            maxDepthMetersRu = "Дальность обзора: до 60 метров вперед и в глубину с разрешением 5 см",
            maxDepthMetersEn = "Range: up to 60m forward and down with 2\" target separation",
            powerAndGpsRu = "Питание через блок " + "GLS 10 (10-32V DC), потребление 21W-58W",
            powerAndGpsEn = "Powered through GLS 10 Black Box, 10-32V DC",
            descriptionRu = "Революционная технология «живого сонара». Вы в прямом эфире видите движение рыбы, игру вашей джиг-головки, воблера или пилькера, и момент атаки хищника на экране в формате реального видео!",
            descriptionEn = "Game-changing live sonar. Watch individual fish swimming, stalking your lure, and striking in real-time.",
            keyFeaturesRu = listOf(
                "Мгновенное разделение целей: видно как рыба открывает пасть и хватает приманку",
                "3 режима монтажа: Вперед (Forward), Вниз (Down), Панорама (Perspective)",
                "Электронная стабилизация AHRS компенсирует качку на морских волнах",
                "Идеален для пелагического судака, щуки, сома и морского луфаря"
            ),
            keyFeaturesEn = listOf(
                "Unmatched 35% better target separation over generation 1",
                "3 flexible viewing modes on trolling motor or pole",
                "AHRS stabilization keeps sonar beam stable in rough chop",
                "Essential for sharp pelagic sharpshooting and vertical jigging"
            ),
            howToReadSonarRu = "Вы видите полосу дна с корягами и травяными кустами. Ваша приманка отображается в виде яркой пульсирующей точки, плавно опускающейся ко дну. Подходящая к ней крупная рыба видна как вытянутое движущееся тело.",
            howToReadSonarEn = "Structure shows in high detail; your lure appears as a distinct falling blip, with fish targets actively rising to intercept it.",
            proTipRu = "Установите датчик на отдельный ротатор (штангу) с педальным или ручным управлением, чтобы сканировать сектор в 360 градусов вокруг лодки независимо от движения катера.",
            proTipEn = "Mount LVS34 on an independent 360° manual or electric pole rotator rather than the trolling motor barrel."
        ),

        FishFinderModelItem(
            id = "garmin_striker_vivid_9sv",
            brand = "Garmin",
            modelName = "Garmin STRIKER Vivid 9sv / 7sv",
            categoryRu = "Народный автономный эхолот-навигатор с боковым сканированием",
            categoryEn = "Stand-alone Fishfinder with SideScan & GPS",
            iconEmoji = "📟",
            displaySpecsRu = "9\" цветной WVGA экран (800x480) с 7 яркими палитрами Vivid",
            displaySpecsEn = "9\" high-contrast color WVGA with 7 Vivid color palettes",
            sonarTechnologiesRu = "CHIRP традиционный сонар (50/77/200 кГц), CHIRP ClearVü (455/800 кГц), CHIRP SideVü",
            sonarTechnologiesEn = "CHIRP traditional, ClearVü, SideVü",
            transducerModelRu = "GT52HW-TM (Трансдьюсер на транец)",
            transducerModelEn = "GT52HW-TM transom transducer",
            maxDepthMetersRu = "Традиционный: до 200 м, Боковое сканирование: до 150 м",
            maxDepthMetersEn = "Traditional: 200m, SideVü: 150m",
            powerAndGpsRu = "12V DC, Встроенный GPS приемник (сохранение путевых точек и треков)",
            powerAndGpsEn = "12V DC, Built-in high-sensitivity GPS waypoint marker",
            descriptionRu = "Один из самых популярных и надежных эхолотов в мире. Обеспечивает детальный боковой обзор, определение термоклинов, перепадов глубин и запись собственных карт глубин Quickdraw Contours.",
            descriptionEn = "Extremely popular standalone fishfinder featuring CHIRP scanning sonar, GPS waypoints, and Quickdraw mapping.",
            keyFeaturesRu = listOf(
                "Функция Quickdraw Contours: рисование глубин с шагом 30 см прямо во время движения",
                "Боковой обзор SideVü: находит затопленные лодки, коряжники и стаи рыбы на 70м в стороны",
                "7 контрастных цветовых палитр Vivid для любой освещенности",
                "Встроенный A-Scope (флешер в реальном времени)"
            ),
            keyFeaturesEn = listOf(
                "Quickdraw Contours bathymetry builder",
                "SideVü scanning to spot structure up to 70m left & right",
                "7 high-contrast color schemes",
                "Built-in flasher mode for vertical jigging and ice"
            ),
            howToReadSonarRu = "На традиционном экране рыба отображается четкими дугами («арками»). Длина и толщина дуги говорят о размере рыбы.",
            howToReadSonarEn = "Fish arches appear as distinct curves on 2D screen; longer thicker arches indicate bigger fish.",
            proTipRu = "Для поиска морской ставриды и кефали выставляйте чувствительность (Gain) на 75-80% и частоту 800 кГц для максимальной четкости силуэтов.",
            proTipEn = "Set frequency to 800 kHz and Gain around 78% when cruising coastal drop-offs for ultra-crisp target definition."
        ),

        // ==========================================
        // 2. LOWRANCE
        // ==========================================
        FishFinderModelItem(
            id = "lowrance_hds_pro_12",
            brand = "Lowrance",
            modelName = "Lowrance HDS PRO 12 / 16 / 9",
            categoryRu = "Профессиональный морской МФД сонар с ActiveTarget 2",
            categoryEn = "Flagship Multifunction Marine Sonar with ActiveTarget 2",
            iconEmoji = "📡",
            displaySpecsRu = "12\" SolarMAX HD IPS дисплей (1280x800) с высочайшей видимостью под прямым солнцем в поляризационных очках",
            displaySpecsEn = "12\" SolarMAX HD IPS touchscreen viewable through polarized sunglasses",
            sonarTechnologiesRu = "Active Imaging HD 3-in-1 (1.2 МГц SideScan/DownScan), FishReveal HD, ActiveTarget 2 Live Sonar, Ghost 360",
            sonarTechnologiesEn = "Active Imaging HD 3-in-1 (1.2MHz), FishReveal, ActiveTarget 2 Live Sonar, Ghost 360",
            transducerModelRu = "Active Imaging HD 3-in-1 (FishReveal) + модуль ActiveTarget 2 Live",
            transducerModelEn = "Active Imaging HD 3-in-1 transducer + ActiveTarget 2 module",
            maxDepthMetersRu = "Традиционный CHIRP: до 300 м, HD SideScan: до 90 м в стороны с мега-четкостью",
            maxDepthMetersEn = "CHIRP: 300m, HD SideScan: 90m total beam",
            powerAndGpsRu = "12-24V DC, Встроенный 10 Гц GPS, Ethernet, NMEA 2000, поддержка C-MAP Genesis Live",
            powerAndGpsEn = "12-24V DC, 10Hz GPS, Dual Ethernet ports, C-MAP Genesis Live",
            descriptionRu = "Абсолютный лидер рыболовного спорта. Функция FishReveal объединяет кристальную четкость структуры DownScan с цветными дугами рыбы из CHIRP сонара на одном экране!",
            descriptionEn = "Tournament standard. FishReveal overlays CHIRP fish arches directly onto high-res DownScan structure.",
            keyFeaturesRu = listOf(
                "FishReveal HD: рыба выделяется ярким цветом прямо среди веток затопленных деревьев",
                "Подключение сразу двух датчиков ActiveTarget 2 для кругового обзора 360° Live",
                "Мгновенная батиметрия C-MAP Genesis Live с записью на карту памяти",
                "Сенсорное управление моторами Lowrance Ghost и автопилотами"
            ),
            keyFeaturesEn = listOf(
                "FishReveal on DownScan & SideScan",
                "Dual ActiveTarget 2 support for full 360° live forward coverage",
                "Real-time C-MAP Genesis Live contour mapping",
                "Full integration with Ghost trolling motor and Outboard Autopilot"
            ),
            howToReadSonarRu = "На экране FishReveal ветки коряг и камни отображаются монохромным рельефом, а стоящая рыба подсвечивается неоново-желтыми или розовыми точками.",
            howToReadSonarEn = "FishReveal colors predator targets in bright neon while structure remains subtle monochrome.",
            proTipRu = "При поиске стайного судака и пеламиды включайте частоту 1075 кГц (Mega HD) — видны даже отдельные плавниковые кости и раскрытые жабры рыбы!",
            proTipEn = "Switch to 1075 kHz Mega HD on gravel shelves to spot camouflaged zander and bottom flatfish."
        ),

        FishFinderModelItem(
            id = "lowrance_elite_fs_9",
            brand = "Lowrance",
            modelName = "Lowrance Elite FS 9 / 7 (Fishing System)",
            categoryRu = "Универсальный картплоттер-эхолот с сенсорным мультитач экраном",
            categoryEn = "Touchscreen Multi-Touch Fishing System",
            iconEmoji = "📟",
            displaySpecsRu = "9\" Multi-Touch мультисенсорный плоский дисплей со стеклянной панелью",
            displaySpecsEn = "9\" high-resolution Multi-Touch glass screen",
            sonarTechnologiesRu = "Active Imaging 3-in-1 (CHIRP, SideScan, DownScan), FishReveal, Live Sonar Ready",
            sonarTechnologiesEn = "Active Imaging 3-in-1, FishReveal, ActiveTarget Live Sonar compatible",
            transducerModelRu = "Active Imaging 3-in-1 (800/455 кГц)",
            transducerModelEn = "Active Imaging 3-in-1 transom mount",
            maxDepthMetersRu = "CHIRP: 300 м, SideScan: 90 м, DownScan: 90 м",
            maxDepthMetersEn = "CHIRP: 300m, SideScan: 90m, DownScan: 90m",
            powerAndGpsRu = "12V DC, Ethernet-сеть для обмена данными между приборами, NMEA 2000, Wi-Fi",
            powerAndGpsEn = "12V DC, Ethernet, NMEA 2000, Wireless networking",
            descriptionRu = "Мощная рабочая лошадка для любого катера или надувной лодки ПВХ. Поддерживает полноценную сеть Ethernet и датчик ActiveTarget.",
            descriptionEn = "Versatile powerhouse combining high-end network capability with affordable standalone usability.",
            keyFeaturesRu = listOf(
                "Полная поддержка Active Imaging 3-in-1 с дальнобойным боковым обзором",
                "Genesis Live: создание персональных батиметрических карт глубин",
                "Поддержка морских карт C-MAP и Navionics+",
                "Управление якорными лебедками и носовыми моторами"
            ),
            keyFeaturesEn = listOf(
                "Active Imaging 3-in-1 transom transducer included",
                "Genesis Live on-the-water bathymetric mapping",
                "Navionics & C-MAP chart support",
                "Ethernet network sharing across multiple displays"
            ),
            howToReadSonarRu = "DownScan показывает точную фотографическую картину того, что находится строго под килем (столбы мостов, затопленные баржи, плотные косяки тюльки).",
            howToReadSonarEn = "DownScan creates near-photographic pictures of pilings, sunken trees, and compact bait clouds.",
            proTipRu = "Настройте разделение экрана на 3 окна: 1) Карта глубин с вашим треком, 2) SideScan боковой обзор, 3) 2D CHIRP эхолот с дугами рыбы.",
            proTipEn = "Split screen into 3 panels: Bathymetry Chart, SideScan structure, and 2D CHIRP Sonar."
        ),

        // ==========================================
        // 3. HUMMINBIRD
        // ==========================================
        FishFinderModelItem(
            id = "humminbird_helix_12_mega_si_plus",
            brand = "Humminbird",
            modelName = "Humminbird HELIX 12 / 10 / 9 CHIRP MEGA SI+ GPS G4N",
            categoryRu = "Картплоттер с эталонным боковым сканированием MEGA Imaging+",
            categoryEn = "Master-Grade MEGA Side & Down Imaging+ Chartplotter",
            iconEmoji = "📡",
            displaySpecsRu = "12.1\" сверхъяркий Full HD экран (1280x800) с кнопочным управлением (не боится брызг и перчаток)",
            displaySpecsEn = "12.1\" Ultra-bright 1280x800 display with rugged keypad navigation",
            sonarTechnologiesRu = "MEGA Side Imaging+ (до 1200 кГц), MEGA Down Imaging+, Dual Spectrum CHIRP, MEGA Live Imaging",
            sonarTechnologiesEn = "MEGA Side Imaging+, MEGA Down Imaging+, Dual Spectrum CHIRP, MEGA Live",
            transducerModelRu = "XM 9 HW MSI T (MEGA Side Imaging Plus Transom)",
            transducerModelEn = "XM 9 HW MSI T transom transducer",
            maxDepthMetersRu = "MEGA SI+: до 75 м в каждую сторону с невероятной детализацией, CHIRP 2D: до 365 м",
            maxDepthMetersEn = "MEGA SI+: 75m each side (150m total), 2D CHIRP: 365m",
            powerAndGpsRu = "10.8-20V DC, Встроенный GPS, AutoChart Live (глубины + твердость дна + растительность)",
            powerAndGpsEn = "10.8-20V DC, Internal GPS, AutoChart Live with bottom hardness & vegetation layers",
            descriptionRu = "Признанный мировой эталон по качеству прорисовки подводных структур на боковом обзоре благодаря патентованной технологии частоты 1.2 МГц (MEGA Imaging+).",
            descriptionEn = "Industry benchmark for side imaging clarity with 1.2 MHz frequency revealing tire tracks and sunken twigs.",
            keyFeaturesRu = listOf(
                "MEGA Imaging+: детализация в 3 раза выше классических эхолотов 455 кГц",
                "AutoChart Live: отрисовка не только изобат глубин, но и карты твердости дна и карты травы",
                "Dual Spectrum CHIRP: широкий луч для поиска рыбы и узкий для точечной проводки",
                "One-Boat Network: бесшовная интеграция с электромоторами Minn Kota и якорями Talon"
            ),
            keyFeaturesEn = listOf(
                "Unrivaled 1.2 MHz MEGA Imaging+ clarity",
                "AutoChart Live maps depth, bottom hardness, and weed beds simultaneously",
                "Dual Spectrum CHIRP with wide and narrow search cones",
                "One-Boat Network control of Minn Kota i-Pilot Link and Talon anchors"
            ),
            howToReadSonarRu = "На MEGA Side Imaging видно буквально каждое бревно, трос, автомобильную покрышку и отдельные крупные рыбины (судаков, сомов, сазанов), отбрасывающие четкую тень на дно.",
            howToReadSonarEn = "Look for white speck targets with long crisp black acoustic shadows: shadow length reveals how high the fish is off the bottom.",
            proTipRu = "Длина акустической тени показывает расстояние от рыбы до дна: чем дальше тень от белой точки рыбы, тем выше в толще воды плывет хищник!",
            proTipEn = "Calculate suspension height: wider gap between fish return and its shadow means fish is higher up in the water column."
        ),

        // ==========================================
        // 4. DEEPER (БЕСПРОВОДНЫЕ ШАРОВЫЕ ЭХОЛОТЫ)
        // ==========================================
        FishFinderModelItem(
            id = "deeper_chirp_plus_2",
            brand = "Deeper",
            modelName = "Deeper Smart Sonar CHIRP+ 2 / PRO+ 2",
            categoryRu = "Беспроводной забрасываемый Wi-Fi эхолот-шар с GPS",
            categoryEn = "Castable Wireless Smart Sonar with Built-in GPS",
            iconEmoji = "🟡",
            displaySpecsRu = "Экран смартфона или планшета (iOS / Android) через приложение Fish Deeper",
            displaySpecsEn = "Smartphone / Tablet display (iOS / Android) via Fish Deeper App",
            sonarTechnologiesRu = "3-лучевой CHIRP (Узкий луч 7° 675 кГц, Средний луч 20° 240 кГц, Широкий луч 47° 100 кГц)",
            sonarTechnologiesEn = "3-Beam CHIRP (Narrow 7° 675kHz, Medium 20° 240kHz, Wide 47° 100kHz)",
            transducerModelRu = "Встроенный титановый ультразвуковой пьезоэлемент в герметичном ABS-корпусе (вес всего 92 грамма)",
            transducerModelEn = "Built-in titanium piezoceramic element in rugged ABS housing (92g weight)",
            maxDepthMetersRu = "Глубина сканирования: от 15 см до 100 метров, Дальность заброса по Wi-Fi: до 120 метров",
            maxDepthMetersEn = "Scanning depth: 15cm to 100m, Wi-Fi casting range: up to 120m",
            powerAndGpsRu = "Встроенный Li-Ion аккумулятор до 15 часов работы, быстрая зарядка USB Type-C, собственный GPS чип",
            powerAndGpsEn = "Built-in Li-Ion battery (up to 15h battery life), USB-C fast charge, Internal GPS",
            descriptionRu = "Универсальный портативный эхолот для ловли с берега, пирса, надувной лодки, байдарки и зимней рыбалки со льда. Забрасывается обычным спиннингом или фидером!",
            descriptionEn = "Ultimate portable castable sonar for shore anglers, kayak fishermen, and ice hole scanning.",
            keyFeaturesRu = listOf(
                "Заброс спиннингом на дистанцию до 100-120 метров с передачей данных по Wi-Fi",
                "Береговой режим GPS: автоматическое построение батиметрических карт с берега",
                "Зимний режим флешера с точностью разделения целей 1 см (видна даже микромормышка 0.3г)",
                "Бесплатный доступ к глобальной батиметрической карте глубин Fish Deeper Premium"
            ),
            keyFeaturesEn = listOf(
                "Cast up to 120m using standard heavy spin/feeder rod",
                "Onshore GPS mode creates bathymetric maps directly from the bank",
                "Ice fishing flasher with 1cm target separation tracking micro-jigs",
                "Fish Deeper Global Bathymetry cloud sync"
            ),
            howToReadSonarRu = "При медленной подмотке катушкой на экране смартфона в реальном времени рисуется рельеф дна с водорослями, бровками и значками рыб с указанием точной глубины залегания.",
            howToReadSonarEn = "Slowly retrieve with your reel to reveal bottom contours, submerged weeds, and fish icons with exact depth labels.",
            proTipRu = "Начните с широкого луча 47° для быстрого обнаружения рыбы, затем переключитесь на узкий луч 7° для сверхточного поиска коряг и перепадов глубин.",
            proTipEn = "Scan area first with 47° wide beam, then lock in on fish-holding drop-offs with the surgical 7° narrow cone."
        ),

        // ==========================================
        // 5. ПРАКТИК (ЗИМНИЕ И ПОРТАТИВНЫЕ ЭХОЛОТЫ)
        // ==========================================
        FishFinderModelItem(
            id = "praktik_8_pro_wifi",
            brand = "Практик",
            modelName = "Практик 8 / Практик 8 PRO Wi-Fi / 6M",
            categoryRu = "Легендарный портативный морозостойкий зимний и лодочный эхолот",
            categoryEn = "Rugged Ice & Small-Boat Cold-Resistant Sonar",
            iconEmoji = "❄️",
            displaySpecsRu = "Цветной антибликовый IPS дисплей (320x240), морозостойкость до -25°C, сверхнизкое энергопотребление",
            displaySpecsEn = "Color IPS sunlight-readable display, rated down to -25°C",
            sonarTechnologiesRu = "Широкополосный CHIRP сонар (300 - 500 кГц), узкий луч 12° и широкий луч 35°, переменный зум дна (Zoom 1-5м)",
            sonarTechnologiesEn = "Broadband CHIRP (300-500 kHz), dual cone 12° & 35°, dynamic bottom zoom",
            transducerModelRu = "Унифицированный датчик с усиленным силиконовым кабелем и герметичным батарейным отсеком",
            transducerModelEn = "Reinforced silicone-jacketed cold-resistant transducer",
            maxDepthMetersRu = "От 0.3 м до 70 метров, Разделение целей: до 1.2 см",
            maxDepthMetersEn = "0.3m to 70m, Target separation: 1.2cm",
            powerAndGpsRu = "Встроенный Li-Po аккумулятор (до 20 часов непрерывной работы на морозе), Wi-Fi для смартфона",
            powerAndGpsEn = "Internal Li-Po battery (20+ hours runtime in freezing conditions), Wi-Fi module",
            descriptionRu = "Абсолютный лидер зимней рыбалки в РФ и СНГ. Не боится морозов, падений в снег и воду. Показывает подход рыбы к мормышке или балансиру с точностью до сантиметра.",
            descriptionEn = "Uncontested benchmark for hardcore ice anglers and portable winter vertical jigging.",
            keyFeaturesRu = listOf(
                "Работает до 20 часов на лютом морозе -20°C без подзарядки",
                "Мгновенный отклик: видно как судак или окунь поднимается за балансиром со дна",
                "Режим ZOOM (придонный слой 1-5 метров) с детальным анализом придонных объектов",
                "Компактный размер: помещается в нагрудный карман рыболовного костюма"
            ),
            keyFeaturesEn = listOf(
                "20 hours continuous runtime in sub-zero blizzards",
                "Zero lag: watch perch and zander inspect your ice jig in real-time",
                "Bottom ZOOM mode (1-5m window) for tracking belly-to-bottom predators",
                "Fits neatly into jacket pocket"
            ),
            howToReadSonarRu = "В правой части экрана в окне флешера (RTS) горизонтальная черточка вашей приманки колеблется при взмахе удильника. Появление толстой полосы снизу означает подъем крупного хищника.",
            howToReadSonarEn = "RTS flasher window shows your lure as a steady tick; a thick rising band from below signals a striking predator.",
            proTipRu = "Включайте режим «Авто-чувствительность» и узкий луч 12° на глубинах более 5 метров, чтобы избавиться от паразитных переотражений от стенок ледяной лунки.",
            proTipEn = "Use the 12° narrow beam in deep water to eliminate ice hole echo ringing."
        ),

        // ==========================================
        // 6. RAYMARINE & SIMRAD (МОРСКИЕ ПРОФЕССИОНАЛЬНЫЕ)
        // ==========================================
        FishFinderModelItem(
            id = "raymarine_element_9_hv",
            brand = "Raymarine",
            modelName = "Raymarine Element 9 HV / Axiom 2 Pro",
            categoryRu = "Морской навигационный картплоттер с HyperVision 1.2 МГц и 3D сонаром",
            categoryEn = "Marine Navigation Chartplotter with 1.2MHz HyperVision & 3D",
            iconEmoji = "🌊",
            displaySpecsRu = "9\" сверхъяркий защищенный дисплей 1500 нит с технологией оптической склейки Optical Bonding",
            displaySpecsEn = "9\" 1500-nit sunlight glass bonded display",
            sonarTechnologiesRu = "HyperVision CHIRP (1.2 МГц DownVision & SideVision), RealVision 3D Sonar, High CHIRP (200 кГц)",
            sonarTechnologiesEn = "HyperVision CHIRP 1.2MHz, RealVision 3D, High CHIRP",
            transducerModelRu = "HV-100 All-in-One Transom Transducer",
            transducerModelEn = "HV-100 All-in-One Transom Transducer",
            maxDepthMetersRu = "HyperVision: 35-40 м с ювелирной резкостью, CHIRP 2D: до 275 м",
            maxDepthMetersEn = "HyperVision: 40m hyper-detail, 2D CHIRP: 275m",
            powerAndGpsRu = "12V DC, 4-ядерный процессор, GPS/GNSS приемник, поддержка морских карт Navionics и LightHouse",
            powerAndGpsEn = "12V DC, Quad-core processor, RealBathy live mapping, LightHouse Charts",
            descriptionRu = "Премиальный морской навигационный комплекс с мощным 4-ядерным процессором. Обеспечивает молниеносную перерисовку карт на крейсерских скоростях катера.",
            descriptionEn = "Premium offshore navigator with quad-core horsepower delivering instantaneous chart panning and 3D terrain rendering.",
            keyFeaturesRu = listOf(
                "HyperVision 1.2 МГц: невероятно четкие контуры рифов, затонувших судов и рыб",
                "RealBathy: создание собственных морских батиметрических карт глубин в реальном времени",
                "Управление клавишами LightHouse Sport, оптимизированными для мокрых рук и шторма",
                "Интеграция с морскими радарами Quantum и авторулевыми Evolution"
            ),
            keyFeaturesEn = listOf(
                "1.2 MHz HyperVision super-high resolution sonar",
                "RealBathy live bathymetric generator",
                "Dedicated oversized waypoint button for instant fish marking in heavy seas",
                "Compatible with Raymarine Quantum CHIRP radar"
            ),
            howToReadSonarRu = "В режиме RealVision 3D вы можете вращать подводный рельеф дна пальцем под любым углом, осматривая подводные скалы и скопления рыбы в трехмерном пространстве.",
            howToReadSonarEn = "RealVision 3D lets you tilt and rotate underwater topography in full 3D space to analyze reef drops.",
            proTipRu = "На морской рыбалке ставьте горячую кнопку 'MARK' на фиксацию точки при поклевке пеламиды или тунца, чтобы быстро зайти катером на второй круг.",
            proTipEn = "Program the dedicated physical waypoint key to mark bait balls on the fly without looking away from the helm."
        ),

        // ==========================================
        // 7. CALYPSO (ПОДВОДНЫЕ КАМЕРЫ И СИСТЕМЫ ВИДЕОНАБЛЮДЕНИЯ)
        // ==========================================
        FishFinderModelItem(
            id = "calypso_uvs_03_plus",
            brand = "Calypso",
            modelName = "Подводная видеокамера Calypso UVS-03 Plus / UVS-04",
            categoryRu = "Портативная подводная инспекционная видеосистема для рыбалки",
            categoryEn = "Underwater Video Inspection & Fish Monitoring System",
            iconEmoji = "📹",
            displaySpecsRu = "4.3\" цветной TFT LCD дисплей высокой яркости с солнцезащитным козырьком",
            displaySpecsEn = "4.3\" high-brightness TFT LCD with glare sunshield",
            sonarTechnologiesRu = "HD видеокамера с разрешением 720x480, инфракрасная (IR) и светодиодная (LED) подсветка для ночной воды",
            sonarTechnologiesEn = "HD Color Camera sensor with dual Infrared (IR) and White LED illumination",
            transducerModelRu = "Камера с плавником-стабилизатором и кевларовым кабелем 20 метров (разрывная нагрузка 25 кг)",
            transducerModelEn = "Hydrodynamic fin camera with 20m Kevlar-reinforced video cable (25kg break strength)",
            maxDepthMetersRu = "Глубина погружения: до 20 метров, работа в мутной воде и подо льдом",
            maxDepthMetersEn = "Depth rating: 20m, functions in murky water and under thick ice",
            powerAndGpsRu = "Встроенный Li-Ion аккумулятор 4000 мАч (до 8 часов работы), запись фото и видео на microSD",
            powerAndGpsEn = "Internal 4000mAh battery (up to 8h runtime), microSD video recording",
            descriptionRu = "Глаза рыболова под водой! Позволяет своими глазами увидеть породу рыбы, исследовать характер дна (ил, ракушка, песок, коряги) и оценить реакцию рыбы на прикормку и насадку.",
            descriptionEn = "Direct underwater visual confirmation. Inspect bottom composition and verify fish species in real-time.",
            keyFeaturesRu = listOf(
                "100% точное распознавание вида рыбы без догадок по эхолотным дугам",
                "Инфракрасная подсветка не пугает осторожную рыбу в полной темноте",
                "Запись видеороликов поклёвок в HD качестве на карту памяти microSD",
                "Плавник-стабилизатор удерживает камеру прямо на течении"
            ),
            keyFeaturesEn = listOf(
                "100% visual confirmation of fish species and size",
                "Invisible Infrared lighting won't spook spooky carp or zander",
                "HD video & photo recording directly to microSD",
                "Stabilizer fin keeps camera aligned with current"
            ),
            howToReadSonarRu = "Вы видите живую картинку: как карп пробует бойл, как окунь крутится вокруг балансира, и точное состояние дна (заилено или чистый ракушечник).",
            howToReadSonarEn = "Direct visual feed shows exact fish behavior and lure attraction dynamics on screen.",
            proTipRu = "Используйте камеру в связке с эхолотом: эхолот быстро находит перспективную аномалию на скорости, а камера Calypso дает 100% ответ, какая именно рыба там стоит!",
            proTipEn = "Pair with sonar: use sonar to pinpoint bottom anomalies at speed, then drop Calypso to verify fish species."
        ),

        // ==========================================
        // 8. DEEPER PRO+ 2
        // ==========================================
        FishFinderModelItem(
            id = "deeper_pro_plus_2",
            brand = "Deeper",
            modelName = "Беспроводной эхолот Deeper Smart Sonar PRO+ 2",
            categoryRu = "Забросной беспроводной Wi-Fi эхолот со встроенным высокоточным GPS",
            categoryEn = "Castable Wireless Smart Sonar with Built-in GPS",
            iconEmoji = "📡",
            displaySpecsRu = "Смартфон/планшет iOS и Android (приложение Fish Deeper™), высокое разрешение",
            displaySpecsEn = "iOS & Android smartphone/tablet screen (Fish Deeper™ app)",
            sonarTechnologiesRu = "3-лучевой сканер (Узкий 7° 675 кГц, Средний 20° 240 кГц, Широкий 47° 100 кГц)",
            sonarTechnologiesEn = "3 Beam Frequencies (Narrow 7° 675 kHz, Medium 20° 240 kHz, Wide 47° 100 kHz)",
            transducerModelRu = "Встроенный сферический датчик с дальностью заброса по Wi-Fi до 100 метров",
            transducerModelEn = "Built-in spherical WiFi transducer casting range up to 100m",
            maxDepthMetersRu = "Глубина сканирования: от 0.15 м до 100 метров, разделение целей 1 см",
            maxDepthMetersEn = "Scanning depth: 0.15m to 100m, target separation 1cm",
            powerAndGpsRu = "Встроенный GPS/ГЛОНАСС для батиметрии с берега, аккумулятор 950 мАч (до 9 часов работы с быстрой зарядкой 80% за 45 мин)",
            powerAndGpsEn = "Built-in GPS for shore bathymetry mapping, 950mAh battery up to 9 hours",
            descriptionRu = "Универсальный забросной эхолот-шар весом всего 90 г. Создает подробнейшие батиметрические карты глубин водоема прямо с берега, лодки или со льда (флэшер для зимней рыбалки).",
            descriptionEn = "Castable 90g ball sonar. Creates live bathymetric depth maps from shore, kayak, boat or on ice.",
            keyFeaturesRu = listOf(
                "Создание персональных карт глубин прямо при забросе спиннингом с берега",
                "3 луча сканирования: широкий для поиска стаи, узкий для детального рельефа",
                "Собственная Wi-Fi связь (интернет на водоеме не требуется)",
                "Зимний режим флэшера со сверхбыстрым откликом 15 сканирований в секунду"
            ),
            keyFeaturesEn = listOf(
                "Create shore bathymetric contour maps on the fly",
                "3 beam angles for quick locating and micro-details",
                "Self-generated Wi-Fi network (no cellular data needed)",
                "Instant ice-fishing flasher mode (15 scans/sec)"
            ),
            howToReadSonarRu = "В приложении Fish Deeper видно четкую линию дна, плотность грунта (твердое дно отображается ярким оранжевым цветом, мягкий ил — темным), коряги и отдельные символы рыб с указанием точной глубины.",
            howToReadSonarEn = "Hard gravel shows bright orange/yellow, soft mud dark. Fish icons show exact swimming depth.",
            proTipRu = "Привязывайте Deeper PRO+ 2 к крепкому шнуру PE #2.0–#3.0 через качественный карабин, а при ловле ночью включайте режим ночной рыбалки со светящейся оранжевой полупрозрачной крышкой.",
            proTipEn = "Tie with PE #2.5 braided line via heavy swivel. Equip translucent orange cover for night fishing."
        ),

        // ==========================================
        // 9. GARMIN ECHOMAP UHD2
        // ==========================================
        FishFinderModelItem(
            id = "garmin_echomap_uhd2_72sv",
            brand = "Garmin",
            modelName = "Картплоттер Garmin ECHOMAP™ UHD2 72sv / 92sv",
            categoryRu = "Морской сенсорный картплоттер с кнопками, Ultra High-Definition сканированием",
            categoryEn = "Marine Touchscreen Chartplotter with Keyed-Assist & UHD Sonar",
            iconEmoji = "📡",
            displaySpecsRu = "7\" или 9\" сенсорный дисплей высокой четкости 800x480 / 1024x600 с яркой подсветкой под прямым солнцем",
            displaySpecsEn = "7\" or 9\" bright sunlight-readable touchscreen with keyed-assist",
            sonarTechnologiesRu = "Традиционный CHIRP, Ultra High-Definition ClearVü (нижнее) и SideVü (боковое сканирование до 150 м в стороны)",
            sonarTechnologiesEn = "CHIRP Traditional, UHD ClearVü and UHD SideVü scanning sonars",
            transducerModelRu = "Трансдьюсер все-в-одном GT54UHD-TM или GT56UHD-TM (455 / 800 / 1000 кГц)",
            transducerModelEn = "GT54UHD-TM / GT56UHD-TM all-in-one transom transducer",
            maxDepthMetersRu = "Глубина: до 700 м (традиционный CHIRP), до 60 м (ClearVü/SideVü сверхвысокой четкости)",
            maxDepthMetersEn = "Depth: 700m traditional, 60m UHD structure scanning",
            powerAndGpsRu = "Встроенный высокочувствительный 10 Гц GPS/ГЛОНАСС/Galileo, поддержка морской картографии Garmin Navionics+™",
            powerAndGpsEn = "10Hz multi-GNSS receiver, Garmin Navionics+ chart compatibility",
            descriptionRu = "Эталон среди лодочных и катерных эхолотов. Позволяет видеть структуру дна и рыбу по бокам от лодки на расстоянии до 150 метров. Поддерживает картографию Navionics и рисование карт Quickdraw Contours с шагом изобат 30 см.",
            descriptionEn = "Gold standard marine chartplotter. Spot fish and structure up to 150m to both sides of boat. Built-in Quickdraw 1-foot contours.",
            keyFeaturesRu = listOf(
                "Боковой обзор UHD SideVü показывает затопленные лодки, свалы и рыбу с фотографической четкостью",
                "Морские карты глубин Navionics с береговой линией, буями и фарватерами",
                "Создание личных батиметрических карт глубин Quickdraw прямо на ходу лодки",
                "Беспроводное сопряжение по Wi-Fi между экранами на борту"
            ),
            keyFeaturesEn = listOf(
                "UHD SideVü photo-like side imaging of structures and fish",
                "Navionics cartography with buoys, channels, and depth contours",
                "Quickdraw Contours real-time live map creation",
                "Wireless network sharing between companion units"
            ),
            howToReadSonarRu = "Левая и правая половина экрана показывают дно слева и справа от катера. Белые точки и черточки с отбрасываемой акустической тенью — это рыба в толще воды.",
            howToReadSonarEn = "Split screen shows port and starboard bottom scans. White returns with acoustic shadow reveal suspended fish.",
            proTipRu = "Настраивайте палитру цветов SideVü в янтарный или изумрудный цвет: они обеспечивают максимальный контраст при поиске донных бровок и стай судака или пеламиды.",
            proTipEn = "Select amber or emerald color palette on SideVü for superior contrast over hard gravel beds."
        )
    )
}
