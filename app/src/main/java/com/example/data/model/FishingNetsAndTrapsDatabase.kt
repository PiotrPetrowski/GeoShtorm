package com.example.data.model

import com.example.util.AppLanguage

data class FishingNetAndTrapItem(
    val id: String,
    val nameRu: String,
    val nameEn: String,
    val nameKa: String,
    val netCategoryRu: String,
    val netCategoryEn: String,
    val iconEmoji: String,
    val meshSizeMmRu: String,
    val meshSizeMmEn: String,
    val materialAndBuildRu: String,
    val materialAndBuildEn: String,
    val targetSpeciesRu: String,
    val targetSpeciesEn: String,
    val dimensionsRu: String,
    val dimensionsEn: String,
    val descriptionRu: String,
    val descriptionEn: String,
    val setupAndCastingRu: String,
    val setupAndCastingEn: String,
    val legalNoticeAndTipsRu: String,
    val legalNoticeAndTipsEn: String
) {
    fun getName(lang: AppLanguage): String = when (lang) {
        AppLanguage.RUSSIAN -> nameRu
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.GEORGIAN -> nameKa
    }

    fun getCategory(lang: AppLanguage): String = if (lang == AppLanguage.RUSSIAN) netCategoryRu else netCategoryEn
    fun getMeshSize(lang: AppLanguage): String = if (lang == AppLanguage.RUSSIAN) meshSizeMmRu else meshSizeMmEn
    fun getMaterial(lang: AppLanguage): String = if (lang == AppLanguage.RUSSIAN) materialAndBuildRu else materialAndBuildEn
    fun getTargetSpecies(lang: AppLanguage): String = if (lang == AppLanguage.RUSSIAN) targetSpeciesRu else targetSpeciesEn
    fun getDimensions(lang: AppLanguage): String = if (lang == AppLanguage.RUSSIAN) dimensionsRu else dimensionsEn
    fun getDescription(lang: AppLanguage): String = if (lang == AppLanguage.RUSSIAN) descriptionRu else descriptionEn
    fun getSetup(lang: AppLanguage): String = if (lang == AppLanguage.RUSSIAN) setupAndCastingRu else setupAndCastingEn
    fun getLegalTips(lang: AppLanguage): String = if (lang == AppLanguage.RUSSIAN) legalNoticeAndTipsRu else legalNoticeAndTipsEn
}

object FishingNetsAndTrapsDatabase {
    val allNetsAndTraps: List<FishingNetAndTrapItem> = listOf(
        // ==========================================
        // 1. КАСТИНГОВЫЕ СЕТИ «ПАРАШЮТ» (CAST NETS)
        // ==========================================
        FishingNetAndTrapItem(
            id = "cast_net_american_style",
            nameRu = "Кастинговая сеть «Американка» с кольцом и стропами (Cast Net American)",
            nameEn = "American Style Cast Net with Ring & Brail Lines",
            nameKa = "კასტინგური ბადე «ამერიკანკა»",
            netCategoryRu = "Кастинговые сети (намет / парашют)",
            netCategoryEn = "Cast Nets & Throw Nets",
            iconEmoji = "🕸️",
            meshSizeMmRu = "Ячея 12 – 24 мм (леска 0.25-0.35 мм или плетеный капрон)",
            meshSizeMmEn = "Mesh size 12 - 24 mm (0.28mm monofilament)",
            materialAndBuildRu = "Высокопрочный прозрачный японский монофил, свинцовые грузила-оливки по шнуру, центральное алюминиевое кольцо Frabill, нейлоновые стропы с вертлюгом",
            materialAndBuildEn = "Japanese clear monofilament, lead sinker chain, aluminum throwing ring, braided brail lines",
            targetSpeciesRu = "Кефаль, лобан, сингиль, ставрида, сельдь, плотва, карась, живец (малек), сарган.",
            targetSpeciesEn = "Mullet, horse mackerel, herring, roach, baitfish, garfish.",
            dimensionsRu = "Диаметр купола: от 2.4 м до 4.8 м (радиус от 1.2 до 2.4 м), вес огрузки 2.0 – 3.8 кг, тяговый шнур 8-12 м",
            dimensionsEn = "Diameter 8ft - 16ft (2.4m - 4.8m), weight 2.0-3.8kg, 30ft handline",
            descriptionRu = "Самая эффективная и спортивная снасть активного лова. При забросе сеть раскрывается в воздухе правильным идеальным кругом (куполом/парашютом) и быстро тонет ко дну под тяжестью свинца. При подтягивании шнура стропы стягивают нижнюю кромку в плотный мешок, накрывая рыбу.",
            descriptionEn = "Sport cast net opening into a perfect circle in mid-air and sinking rapidly. Brail lines cinch the perimeter into an inescapable pouch upon retrieval.",
            setupAndCastingRu = "1. Зафиксировать петлю тягового шнура на запястье.\n2. Собрать шнур в петли левой рукой, взять центральное кольцо.\n3. Перебросить треть полотна через локоть, раскрутить корпус на 180° и выполнить плавный бросок с разворотом корпуса.",
            setupAndCastingEn = "Loop handline around wrist, coil line, grip casting ring, distribute leadline, pivot torso 180 degrees and throw with full circular follow-through.",
            legalNoticeAndTipsRu = "Американка за счет стягивания стропами не зацепляется за коряги так сильно, как испанка. Идеальна для ловли набегающих стай кефали вдоль пляжей и песчаных кос.",
            legalNoticeAndTipsEn = "American ring cast nets cinch clean off sandy bottoms. Superb for intercepting schooling mullet along coastal surf."
        ),

        FishingNetAndTrapItem(
            id = "cast_net_spanish_style",
            nameRu = "Кастинговая сеть «Испанка» с карманами по периметру (Spanish Cast Net)",
            nameEn = "Spanish Style Cast Net with Perimeter Pockets",
            nameKa = "ესპანური კასტინგური ბადე",
            netCategoryRu = "Кастинговые сети (намет / парашют)",
            netCategoryEn = "Cast Nets & Throw Nets",
            iconEmoji = "🕸️",
            meshSizeMmRu = "Ячея 16 – 30 мм (капроновая крученая нить или леска 0.30 мм)",
            meshSizeMmEn = "Mesh 16 - 30 mm (twisted nylon or 0.30mm mono)",
            materialAndBuildRu = "Периметр оснащен системой загнутых вверх сетных карманов, в которые скатывается рыба при падении и подъеме сети. Не имеет центральных строп.",
            materialAndBuildEn = "Perimeter sewn into upward capture pockets, no center brail lines",
            targetSpeciesRu = "Кефаль, сазан, карась, лещ, голавль, речная и морская рыба на неровном дне.",
            targetSpeciesEn = "Carp, bream, chub, mullet in rivers and lakes with uneven bottoms.",
            dimensionsRu = "Диаметр: 3.0 – 4.2 м, вес свинцового шнура: 2.5 – 4.0 кг",
            dimensionsEn = "Diameter: 3.0 - 4.2m, lead weight: 2.5 - 4.0kg",
            descriptionRu = "Классическая конструкция без центральных строп. При подъеме сети за центральный шнур рыба под давлением воды скатывается в карманы по нижнему краю купола и остается запертой в них.",
            descriptionEn = "Traditional pocketed throw net. As the net is raised, fish slide down the mesh walls directly into perimeter capture pockets.",
            setupAndCastingRu = "Заброс выполняется с руки с разделением грузил на две части: одна треть удерживается в зубах или перекинута через плечо, создавая центробежную силу при броске.",
            setupAndCastingEn = "Casting with traditional shoulder-drape split-weight technique creating wide rotational torque.",
            legalNoticeAndTipsRu = "Испанка отлично работает на ракушечнике и неровном дне, так как отсутствие строп предотвращает их запутывание в донном мусоре.",
            legalNoticeAndTipsEn = "Lack of center lines makes the Spanish design more resistant to snagging on submerged stones."
        ),

        // ==========================================
        // 2. ЖАБЕРНЫЕ И ПУТАНЫЕ СЕТИ (GILL & TRAMMEL NETS)
        // ==========================================
        FishingNetAndTrapItem(
            id = "gill_net_single_wall",
            nameRu = "Одностенная жаберная сеть (Финская посадка / Одностенка)",
            nameEn = "Single-Wall Gill Net (Finnish Floatline Rig)",
            nameKa = "ერთკედლიანი გილ-ბადე (ფინური)",
            netCategoryRu = "Жаберные одностенные сети",
            netCategoryEn = "Gill Nets",
            iconEmoji = "🧵",
            meshSizeMmRu = "Ячея: 25 мм (плотва/окунь), 35-45 мм (карась/кефаль), 55-70 мм (судак/щука/сазан)",
            meshSizeMmEn = "Mesh: 25mm (panfish), 40mm (mullet), 60mm (pike/carp/zander)",
            materialAndBuildRu = "Сплошной плавающий шнур со встроенным поплавковым сердечником (не путается), сплошной утяжеляющий свинцовый шнур на дне (Leadline), японское монофильное полотно Momoi",
            materialAndBuildEn = "Continuous buoyant floatline + weighted leadcore bottom line, Momoi monofilament",
            targetSpeciesRu = "Выборочный вылов рыбы строго определенного размера (ячея подбирается под размер тела рыбы).",
            targetSpeciesEn = "Target-selective harvesting based on matching mesh perimeter to fish girth.",
            dimensionsRu = "Длина: 30 м / 50 м, Высота: 1.5 м / 1.8 м / 3.0 м",
            dimensionsEn = "Length: 30m / 50m, Height: 1.5m / 1.8m",
            descriptionRu = "Принцип действия: рыба заплывает головой в ячею сети, а при попытке сдать назад зацепляется за полотно жаберными крышками («объячеивается»). Благодаря финскому шнуру сеть не имеет отдельных выступающих поплавков и грузил, поэтому расправляется без перекручивания.",
            descriptionEn = "Fish swims headfirst into mesh, snagging behind gill operculum when backing out. Continuous float/lead lines eliminate tangling.",
            setupAndCastingRu = "Устанавливается с лодки или взабродку перпендикулярно береговой линии или вдоль кромки камыша. Края фиксируются якорями и маркируются сигнальными буями.",
            setupAndCastingEn = "Set from boat or wading perpendicularly to shoreline current. Secured by anchors and marked with high-vis surface buoys.",
            legalNoticeAndTipsRu = "Проверяйте сеть каждые 4-6 часов, чтобы рыба оставалась свежей и не повреждалась раками и чайками. Соблюдайте рыболовные правила и лицензии вашего региона!",
            legalNoticeAndTipsEn = "Check nets every 4-6 hours to harvest fresh fish and avoid predation by crabs or cormorants."
        ),

        FishingNetAndTrapItem(
            id = "trammel_net_three_wall",
            nameRu = "Трехстенная сеть «Путанка» (Ряжевая трехстенка)",
            nameEn = "Three-Wall Trammel Net (Double Ranging Armor)",
            nameKa = "სამკედლიანი ბადე (პუტანკა)",
            netCategoryRu = "Трехстенные ряжевые сети",
            netCategoryEn = "Trammel Nets",
            iconEmoji = "🕸️",
            meshSizeMmRu = "Центральное полотно («частик»): 30-50 мм. Два боковых защитных полотна («ряж» / «пореж»): 150-300 мм из толстой лески или капрона",
            meshSizeMmEn = "Inner fine mesh: 30-50mm, Outer double armor walls: 200-300mm",
            materialAndBuildRu = "3 параллельных сетных полотна, посаженных на общие верхний плавающий и нижний свинцовый шнуры с коэффициентом провисания частика 1.5-2.0",
            materialAndBuildEn = "Triple-mesh construction with loose interior mesh pocketing behind large outer mesh",
            targetSpeciesRu = "Крупная сильная рыба: сазан, белый амур, толстолобик, щука, сом, судак, крупный карась и лещ.",
            targetSpeciesEn = "Heavy hard-fighting fish: carp, grass carp, bighead, wels catfish, monster pike.",
            dimensionsRu = "Длина: 30 м / 60 м, Высота: 1.8 м / 2.5 м",
            dimensionsEn = "Length: 30m / 60m, Depth: 1.8m - 2.5m",
            descriptionRu = "Универсальная ловушка для крупной рыбы любого размера. Рыба пробивает крупную наружную ячею (ряж), упирается в тонкое среднее полотно (частик), проталкивает его через противоположный ряж и образует глухой сетный мешок («куклу»), из которого невозможно вырваться даже мощному сазану.",
            descriptionEn = "Fish pushes fine inner mesh through the large outer mesh, creating an inescapable self-locking pocket bag.",
            setupAndCastingRu = "Устанавливается на глубоких плесах, в заливах и на русловых бровках с легким натяжением для свободного образования карманов.",
            setupAndCastingEn = "Deployed along deep river drop-offs and bay channels with slight slack to facilitate pocket formation.",
            legalNoticeAndTipsRu = "Путанка ловит рыбу любого калибра (от 200 г до 20 кг). Обязательно снабжайте концевые оттяжки быстросъемными грузами-карабинами.",
            legalNoticeAndTipsEn = "Handles wide size spectrum simultaneously without tearing thin webbing."
        ),

        // ==========================================
        // 3. РАКОЛОВКИ И ЛОВУШКИ (CRAWFISH TRAPS)
        // ==========================================
        FishingNetAndTrapItem(
            id = "crawfish_trap_umbrella",
            nameRu = "Раколовка-зонтик автоматическая (6 / 8 / 12 / 16 входов)",
            nameEn = "Automatic Umbrella Crawfish & Minnow Trap",
            nameKa = "კიბოს მახე-ქოლგა",
            netCategoryRu = "Раколовки и ловушки",
            netCategoryEn = "Traps & Pots",
            iconEmoji = "🦞",
            meshSizeMmRu = "Ячея 3 – 5 мм (микросетка из прочного полиэстера)",
            meshSizeMmEn = "Mesh 3 - 5 mm durable polyester webbing",
            materialAndBuildRu = "Складной стальной пружинный каркас зонтичного типа, центральный замок-фиксатор, конусные входы-клапаны, молния для быстрой выгрузки улова",
            materialAndBuildEn = "Folding high-tensile steel frame with push-button lock, conical inward funnels, bottom zipper",
            targetSpeciesRu = "Речной рак, широкопалый рак, узкопалый рак, креветка, живец, бычок, мелкая рыба.",
            targetSpeciesEn = "Crayfish, crawdads, freshwater shrimp, bait minnows, gobies.",
            dimensionsRu = "Диаметр в раскрытом виде: 95 см, высота: 35 см, вес: 380 г",
            dimensionsEn = "Open diameter: 95cm, height: 35cm, weight: 380g",
            descriptionRu = "Сверхпопулярная складная ловушка. Раскрывается за 1 секунду по принципу зонта. Раки и живцы легко проникают внутрь через сужающиеся конусные воронки на запах приманки, но не могут найти обратный выход.",
            descriptionEn = "Opens in one second like an umbrella. Multiple inward-tapering funnels draw crabs & crawfish to the bait pouch.",
            setupAndCastingRu = "1. Поместить в сетный мешочек в центре приманку (свежая разрезанная рыба, мясо мидии, куриная печень с чесноком, ржаной хлеб с укропом).\n2. Раскрыть зонтик и опустить на дно на шнуре с берега или лодки.\n3. Время экспозиции: 1.5 – 3 часа или на ночь.",
            setupAndCastingEn = "Bait bait pouch with cut fresh fish, chicken liver with crushed garlic, drop on bottom for 2-4 hours or overnight.",
            legalNoticeAndTipsRu = "Чесночный аттрактант и свежая свеженадрезанная рыба (карась, плотва) привлекают раков с расстояния до 50 метров по течению.",
            legalNoticeAndTipsEn = "Fresh punctured baitfish combined with crushed garlic radiates strong scent plumes attracting crayfish."
        ),

        FishingNetAndTrapItem(
            id = "crawfish_trap_accordion",
            nameRu = "Раколовка-гармошка многосекционная (Длина 3 – 6 метров)",
            nameEn = "Caterpillar Accordion Commercial Crawfish Trap",
            nameKa = "მრავალსექციური კიბოს მახე-გარმონი",
            netCategoryRu = "Раколовки и ловушки",
            netCategoryEn = "Traps & Pots",
            iconEmoji = "🦞",
            meshSizeMmRu = "Ячея 8 – 12 мм (капрон с антигнилостной пропиткой)",
            meshSizeMmEn = "Mesh 8 - 12 mm coated nylon",
            materialAndBuildRu = "Стальные оцинкованные прямоугольные кольца-рамы (25х20 см), 10-20 входных воронок по всей длине с двух сторон, встроенные торцевые стяжки",
            materialAndBuildEn = "Galvanized rectangular steel wire frames, 10-20 alternating funnels, dual end drawstrings",
            targetSpeciesRu = "Промысловый вылов рака, налима, угря, вьюна, бычка и сомиков.",
            targetSpeciesEn = "High-volume crayfish, burbot, eel, catfish, and goby trapping.",
            dimensionsRu = "Длина: 3.0 м / 4.5 м / 6.0 м, сечение: 25х20 см",
            dimensionsEn = "Length: 3.0m - 6.0m",
            descriptionRu = "Промышленная протяженная ловушка-лабиринт. Растягивается вдоль дна как туннель. Раки и придонная рыба, двигаясь вдоль препятствия, попадают во входные воронки и накапливаются в центральных камерах.",
            descriptionEn = "Continuous tunnel trap stretched along riverbed weedlines. Creates a guiding fence directing aquatic life into traps.",
            setupAndCastingRu = "Растягивается между двумя кольями или якорями вдоль береговой бровки или кромки кувшинок. Приманка закладывается в каждые 2-3 секции.",
            setupAndCastingEn = "Stretched between two weighted anchors along river weedbeds with bait blocks in alternating compartments.",
            legalNoticeAndTipsRu = "Устанавливайте входными отверстиями поперек течения, чтобы поток воды разносил запах наживки на максимальную площадь.",
            legalNoticeAndTipsEn = "Orient funnels across current flow to disperse scent cones across wide underwater trails."
        ),

        // ==========================================
        // 4. ВЕРШИ, МЕРЕЖИ И ВЕНТЕРИ (FYKE NETS & BASKETS)
        // ==========================================
        FishingNetAndTrapItem(
            id = "fyke_net_mereja",
            nameRu = "Мережа рыболовная с направляющими крыльями (Вентерь / Верша)",
            nameEn = "Commercial Fyke Net with Leader Wings (Venter / Trap Net)",
            nameKa = "მერეჟა და ვენტერი",
            netCategoryRu = "Мережи, верши и вентери",
            netCategoryEn = "Fyke Nets & Traps",
            iconEmoji = "🕸️",
            meshSizeMmRu = "Крылья: 20-30 мм, бочка (кутец): 12-18 мм",
            meshSizeMmEn = "Leader wings: 25mm, cod-end pot: 14mm",
            materialAndBuildRu = "Круглые или D-образные обручи из стеклопластика/стали, 2-3 внутренних обратных конуса («горла»), направляющее центральное крыло («двор» до 10м)",
            materialAndBuildEn = "Fiberglass hoops, 3 internal escape-proof funnels, 10m guiding leader fence",
            targetSpeciesRu = "Щука, линь, карась, окунь, лещ, плотва, угорь, налим в период нерестового и сезонного хода.",
            targetSpeciesEn = "Pike, tench, crucian, perch, bream, eel during seasonal movements.",
            dimensionsRu = "Длина бочки: 2.5 – 3.5 м, высота: 70-100 см, длина крыльев: 5 – 10 м",
            dimensionsEn = "Pot length: 3m, wing length: 5-10m, hoop diameter: 80cm",
            descriptionRu = "Стационарная ловушка-направитель. Рыба, плывя вдоль берега или зарослей камыша, упирается в направляющее полотно-крыло, поворачивает в сторону открытой бочки, проходит через конусные горловины и оказывается в замкнутом садке (кутце). Улов остается абсолютно живым и невредимым.",
            descriptionEn = "Guiding fence leads cruising fish directly through a series of progressive funnel hoops into a safe holding pot where catch remains 100% alive.",
            setupAndCastingRu = "Крыло фиксируется колом у берега, бочка растягивается на глубину и привязывается к дальнему колу или якорю.",
            setupAndCastingEn = "Stake leader wing at shoreline reed bed, stretch hoop barrel into deep channel and anchor securely.",
            legalNoticeAndTipsRu = "Идеальна для водоемов с густой растительностью, где невозможно сделать проводку спиннингом или забросить сеть.",
            legalNoticeAndTipsEn = "Unbeatable in weed-choked bays where casting rods and traditional nets are impossible to navigate."
        ),

        // ==========================================
        // 5. ПАУКИ-ПОДЪЁМНИКИ (LIFT NETS)
        // ==========================================
        FishingNetAndTrapItem(
            id = "spider_lift_net",
            nameRu = "Паук-подъёмник рыболовный складной (Малявочник / Хапуга)",
            nameEn = "Folding Umbrella Spider Lift Net (Drop Net)",
            nameKa = "საფეხურიანი ობობა-ბადე",
            netCategoryRu = "Подъёмники и пауки",
            netCategoryEn = "Lift Nets & Drop Nets",
            iconEmoji = "🪤",
            meshSizeMmRu = "Ячея 4 – 10 мм (для живца), 15 – 30 мм (для крупной рыбы)",
            meshSizeMmEn = "Mesh 6mm (minnows) to 25mm (larger fish)",
            materialAndBuildRu = "4 упругих стальных пружинных дуги, центральная стальная крестовина с кольцом, мелкоячеистое сетное полотно с провисом (мешком)",
            materialAndBuildEn = "4 tempered spring steel arms, heavy-duty center cross connector, deep mesh pocket",
            targetSpeciesRu = "Живец (верховка, уклейка, плотвичка, пескарь), чехонь, корюшка, мойва, карась, карп с мостов и пирсов.",
            targetSpeciesEn = "Baitfish, smelt, bleak, capelin, crucian, carp from docks and bridges.",
            dimensionsRu = "Размер: 1.0 х 1.0 м / 1.5 х 1.5 м / 2.0 х 2.0 м",
            dimensionsEn = "Size: 1.0m x 1.0m / 1.5m x 1.5m / 2.0m x 2.0m",
            descriptionRu = "Подъемная снасть вертикального действия. Опускается на дно или в толщу воды на шесте или веревке. В центр насыпается прикормка (жмых, хлеб). При подходе рыбы паук резко поднимается вверх за шнур.",
            descriptionEn = "Vertical lift net dropped from piers or poles. Bait is placed in center; upon fish gathering, net is swiftly hoisted up.",
            setupAndCastingRu = "Закрепить на длинном деревянном шесте (рычаге) или опустить с пирса/моста. Подъем производить резким уверенным движением.",
            setupAndCastingEn = "Lower from dock, bridge, or leverage pole. Hoist upward with rapid smooth acceleration.",
            legalNoticeAndTipsRu = "Сетка с провисом (глубиной мешка 30-50 см) не позволяет шустрой рыбе выпрыгнуть при подъеме над поверхностью воды.",
            legalNoticeAndTipsEn = "Generous mesh pocket sag prevents fast-darting baitfish from leaping off the rim during lifting."
        ),

        // ==========================================
        // 6. БРЕДНИ И ВОЛОКУШИ (BEACH SEINES & DRAG NETS)
        // ==========================================
        FishingNetAndTrapItem(
            id = "beach_seine_breden",
            nameRu = "Бредень рыболовный с мотней (Волокуша / Невод закидной)",
            nameEn = "Beach Seine Net with Center Bag (Drag Net)",
            nameKa = "ბრედენი და ვოლოკუშა",
            netCategoryRu = "Бредни и волокуши",
            netCategoryEn = "Seines & Drag Nets",
            iconEmoji = "🕸️",
            meshSizeMmRu = "Крылья: 18 – 25 мм, центральная мотня (конус-мешок): 10 – 14 мм",
            meshSizeMmEn = "Wings: 20mm, center bag (cod-end): 10mm",
            materialAndBuildRu = "Два сетных крыла с поплавками на верхней подборе и свинцовыми грузилами на нижней, центральный глубокий мешок (мотня 2-4м), два деревянных кляча (черенка) по бокам",
            materialAndBuildEn = "Dual pulling wings, floats on headrope, leads on footrope, 3m center collection bag, dual wooden towing brails",
            targetSpeciesRu = "Карась, карп, щука, окунь, плотва, судак, кефаль, бычок, раки на мелководных заливах и речных перекатах.",
            targetSpeciesEn = "Carp, pike, perch, mullet, river fish in shallow bays and sandbars.",
            dimensionsRu = "Длина: 10 м / 15 м / 25 м / 30 м, высота: 1.5 – 2.0 м, глубина мотни: 2.5 м",
            dimensionsEn = "Length: 10m - 30m, Depth: 1.5 - 2.0m, Bag depth: 2.5m",
            descriptionRu = "Тяговая отцеживающая снасть. Двое рыбаков берут бредень за боковые черенки (клячи), заходят в воду и протягивают снасть по водоему полукругом, собирая всю рыбу в центральный мешок-мотню, после чего вытаскивают на отлогий берег.",
            descriptionEn = "Towed harvesting net. Two operators pull the seine by side brails along shallows in a sweeping arc, funneling fish into the center bag.",
            setupAndCastingRu = "Один рыбак идет у берега, второй заходит глубже по дуге. Нижняя огруженная подбора должна непрерывно волочиться строго по дну без отрыва.",
            setupAndCastingEn = "Keep weighted footrope pinned firmly to lakebed during towing to prevent fish escaping beneath the net.",
            legalNoticeAndTipsRu = "Идеален для санитарной очистки прудов, отлова маточного стада и сбора рыбы в мелеющих старицах.",
            legalNoticeAndTipsEn = "Standard gear for pond management, broodstock sampling, and harvesting seasonal oxbow lagoons."
        ),

        // ==========================================
        // 7. МОРСКИЕ КРАБОЛОВКИ И ЛОВУШКИ ДЛЯ КРЕВЕТОК
        // ==========================================
        FishingNetAndTrapItem(
            id = "marine_crab_and_shrimp_pot",
            nameRu = "Морская краболовка и креветочная ловушка (Crab & Shrimp Pot)",
            nameEn = "Marine Crab & Prawn Folding Trap",
            nameKa = "კიბორჩხალას და კრევეტის ზღვის ხაფანგი",
            netCategoryRu = "Краболовки и креветочники",
            netCategoryEn = "Crab & Shrimp Pots",
            iconEmoji = "🦀",
            meshSizeMmRu = "10 – 14 мм (прочная капроновая нить с ПВХ пропиткой)",
            meshSizeMmEn = "10-14mm heavy-duty coated netting",
            materialAndBuildRu = "Стальной оцинкованный пружинный каркас (складывается гармошкой в плоский блин), 4 или 6 конусных сетных входов-клапанов, внутренний сетчатый карман для приманки на молнии, крепкий фал 15-20 м с пенопластовым буйком",
            materialAndBuildEn = "Galvanized spring steel collapsible frame, 4-6 inward funnels, zipped central bait pouch, 20m tether line with marker buoy",
            targetSpeciesRu = "Черноморский каменный краб, мраморный краб, травяной краб, черноморская креветка (шримс), раки, бычки.",
            targetSpeciesEn = "Stone crab, marbled crab, velvet swimming crab, prawns, shrimps.",
            dimensionsRu = "Диаметр 60 – 80 см, высота в рабочем состоянии 25 – 35 см, вес с огрузкой 1.5 – 2.5 кг",
            dimensionsEn = "Diameter 60-80cm, height 30cm, weighted 2kg",
            descriptionRu = "Пассивная самоловная морская снасть. Крабы и креветки чуют запах приманки и легко забираются внутрь через сужающиеся конусные воронки, но выбраться обратно из-за упругих свисающих нитей сетки уже не могут.",
            descriptionEn = "Passive marine baited pot. Inward funnels allow easy entry while preventing escape. Collapses flat for transport.",
            setupAndCastingRu = "В центральный карман закладывается пахучая приманка (куски свежей рыбы, раздавленные мидии, куриные сердечки/шеи). Ловушка опускается с пирса, камней или лодки на каменистое дно и оставляется на 1.5–3 часа или на всю ночь.",
            setupAndCastingEn = "Bait with oily fish chunks, crushed mussels or chicken. Lower from pier or boat to rocky drop-off for 2-3 hours.",
            legalNoticeAndTipsRu = "Каменный краб в Черном море занесен в Красную книгу в ряде регионов — при случайной поимке самок с икрой их обязательно следует аккуратно отпускать в море.",
            legalNoticeAndTipsEn = "Check local marine conservation rules regarding crab carapace size limits and release egg-bearing females."
        )
    )
}
