package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsBoat
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Water
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.FishFinderModelItem
import com.example.data.model.FishingNetAndTrapItem
import com.example.data.model.FishingNetsAndTrapsDatabase
import com.example.data.model.FishingSonarsDatabase
import com.example.data.model.FishingTackleDatabase
import com.example.data.model.FishingTackleItem
import com.example.data.model.TackleCategory
import com.example.ui.theme.AtmosphereSunYellow
import com.example.ui.theme.BrandNavyPrimary
import com.example.ui.theme.OceanTeal
import com.example.util.AppLanguage

enum class FishingArsenalTab(
    val titleRu: String,
    val titleEn: String,
    val iconEmoji: String
) {
    RODS("Удочки", "Rods & Poles", "🥢"),
    TACKLE("Снасти & Оснастки", "Tackle & Rigs", "🪢"),
    SONARS("Эхолоты & Сонары", "Fish Finders & Sonars", "📡"),
    NETS_AND_TRAPS("Сети & Ловушки", "Nets & Traps", "🕸️"),
    ALL("Весь Арсенал", "Complete Arsenal", "🎣")
}

@Composable
fun FishingArsenalDialog(
    initialTab: FishingArsenalTab = FishingArsenalTab.ALL,
    currentLanguage: AppLanguage,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(initialTab) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedRodCategory by remember { mutableStateOf("Все удочки") }
    var selectedSonarBrand by remember { mutableStateOf("Все бренды") }
    var selectedNetCategory by remember { mutableStateOf("Все сети") }
    var selectedTackleCategory by remember { mutableStateOf(TackleCategory.ALL) }

    // Filter lists
    val allRods = remember {
        FishingTackleDatabase.allTackle.filter { it.category == TackleCategory.RODS }
    }

    val allTackleItems = remember {
        FishingTackleDatabase.allTackle.filter { it.category != TackleCategory.RODS }
    }

    val allSonars = remember { FishingSonarsDatabase.allSonars }
    val allNets = remember { FishingNetsAndTrapsDatabase.allNetsAndTraps }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF091729),
            border = BorderStroke(1.5.dp, Color(0xFF00E5FF).copy(alpha = 0.5f)),
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.92f)
        ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // 1. TOP HEADER
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF102848), Color(0xFF0B1D33))
                                )
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFF00E5FF).copy(alpha = 0.2f),
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = selectedTab.iconEmoji, fontSize = 22.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (currentLanguage == AppLanguage.RUSSIAN) "Рыболовный Арсенал" else "Fishing Arsenal",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 17.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = if (currentLanguage == AppLanguage.RUSSIAN)
                                            "Удочки • Снасти • Эхолоты • Сети • Приманки"
                                        else
                                            "Rods • Tackle • Sonars • Nets • Baits",
                                        fontSize = 11.sp,
                                        color = Color(0xFF00E5FF),
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("close_arsenal_dialog_btn")
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Закрыть",
                                    tint = Color.White.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }

                    // 2. TABS SELECTOR
                    ScrollableTabRow(
                        selectedTabIndex = selectedTab.ordinal,
                        containerColor = Color(0xFF071220),
                        contentColor = Color(0xFF00E5FF),
                        edgePadding = 12.dp,
                        indicator = { tabPositions ->
                            if (selectedTab.ordinal < tabPositions.size) {
                                TabRowDefaults.SecondaryIndicator(
                                    Modifier.tabIndicatorOffset(tabPositions[selectedTab.ordinal]),
                                    color = Color(0xFF00E5FF),
                                    height = 3.dp
                                )
                            }
                        },
                        divider = { HorizontalDivider(color = Color(0xFF162D4A)) }
                    ) {
                        FishingArsenalTab.values().forEach { tab ->
                            val isSelected = selectedTab == tab
                            Tab(
                                selected = isSelected,
                                onClick = {
                                    selectedTab = tab
                                    searchQuery = ""
                                },
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = tab.iconEmoji, fontSize = 15.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (currentLanguage == AppLanguage.RUSSIAN) tab.titleRu else tab.titleEn,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 13.sp,
                                            color = if (isSelected) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            )
                        }
                    }

                    // 3. SEARCH FIELD
                    Box(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    text = if (currentLanguage == AppLanguage.RUSSIAN)
                                        "Поиск удочек, катушек, эхолотов Garmin/Lowrance, сетей, рыбы..."
                                    else
                                        "Search rods, reels, sonars, cast nets, fish...",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.5f)
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = null,
                                    tint = Color(0xFF00E5FF),
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(20.dp)) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.6f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFF0D223B),
                                unfocusedContainerColor = Color(0xFF091A2F),
                                focusedBorderColor = Color(0xFF00E5FF),
                                unfocusedBorderColor = Color(0xFF1B3B60),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("arsenal_search_input")
                        )
                    }

                    // 4. SUB-CATEGORY PILLS
                    when (selectedTab) {
                        FishingArsenalTab.RODS -> {
                            val rodTypes = listOf("Все удочки", "Спиннинги", "Фидер & Пикер", "Карповые", "Поплавочные", "Морские", "Нахлыст", "Зимние")
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                items(rodTypes) { rType ->
                                    val isRodSelected = selectedRodCategory == rType
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isRodSelected) Color(0xFF00E5FF) else Color(0xFF102844),
                                        border = BorderStroke(1.dp, if (isRodSelected) Color.White else Color(0xFF1F446D)),
                                        modifier = Modifier.clickable { selectedRodCategory = rType }
                                    ) {
                                        Text(
                                            text = rType,
                                            fontSize = 11.sp,
                                            fontWeight = if (isRodSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isRodSelected) Color(0xFF061423) else Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }

                        FishingArsenalTab.SONARS -> {
                            val sonarBrands = listOf("Все бренды", "Garmin", "Lowrance", "Humminbird", "Deeper", "Практик", "Raymarine", "Calypso")
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                items(sonarBrands) { brand ->
                                    val isBrandSelected = selectedSonarBrand == brand
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isBrandSelected) Color(0xFF00E5FF) else Color(0xFF102844),
                                        border = BorderStroke(1.dp, if (isBrandSelected) Color.White else Color(0xFF1F446D)),
                                        modifier = Modifier.clickable { selectedSonarBrand = brand }
                                    ) {
                                        Text(
                                            text = brand,
                                            fontSize = 11.sp,
                                            fontWeight = if (isBrandSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isBrandSelected) Color(0xFF061423) else Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }

                        FishingArsenalTab.NETS_AND_TRAPS -> {
                            val netTypes = listOf("Все сети", "Кастинговые", "Жаберные", "Трехстенные", "Раколовки", "Краболовки", "Верши", "Пауки", "Бредни")
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                items(netTypes) { nType ->
                                    val isNetSelected = selectedNetCategory == nType
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isNetSelected) Color(0xFF00E5FF) else Color(0xFF102844),
                                        border = BorderStroke(1.dp, if (isNetSelected) Color.White else Color(0xFF1F446D)),
                                        modifier = Modifier.clickable { selectedNetCategory = nType }
                                    ) {
                                        Text(
                                            text = nType,
                                            fontSize = 11.sp,
                                            fontWeight = if (isNetSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isNetSelected) Color(0xFF061423) else Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }

                        FishingArsenalTab.TACKLE, FishingArsenalTab.ALL -> {
                            val tackleCats = listOf(
                                TackleCategory.ALL to "Все снасти",
                                TackleCategory.REELS to "⚙️ Катушки",
                                TackleCategory.RIGS_AND_SYSTEMS to "🪢 Монтажи",
                                TackleCategory.LURES_SPINNING to "🐟 Приманки",
                                TackleCategory.BAITS_NATURAL to "🪱 Насадки",
                                TackleCategory.CARP_FEEDER_BAITS to "🌽 Бойлы",
                                TackleCategory.LINES_AND_LEADERS to "🧵 Шнуры/Лески",
                                TackleCategory.TERMINAL_TACKLE to "🪝 Крючки/Грузила",
                                TackleCategory.WINTER_TACKLE to "❄️ Зима",
                                TackleCategory.BIG_GAME_OCEANIC to "🌊 Big Game",
                                TackleCategory.FLY_FISHING to "🪰 Нахлыст",
                                TackleCategory.ROCKFISHING_SEA to "🦐 Рокфишинг",
                                TackleCategory.CATFISH_CLONK to "🪓 Сом и Квок"
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(bottom = 6.dp)
                            ) {
                                items(tackleCats) { (cat, title) ->
                                    val isCatSelected = selectedTackleCategory == cat
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isCatSelected) Color(0xFF00E5FF) else Color(0xFF102844),
                                        border = BorderStroke(1.dp, if (isCatSelected) Color.White else Color(0xFF1F446D)),
                                        modifier = Modifier.clickable { selectedTackleCategory = cat }
                                    ) {
                                        Text(
                                            text = title,
                                            fontSize = 11.sp,
                                            fontWeight = if (isCatSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isCatSelected) Color(0xFF061423) else Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }

                        else -> Unit
                    }

                    // 5. MAIN CONTENT LIST
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        when (selectedTab) {
                            FishingArsenalTab.RODS -> {
                                val filteredRods = allRods.filter { item ->
                                    val matchesSubcategory = when (selectedRodCategory) {
                                        "Все удочки" -> true
                                        "Спиннинги" -> item.id.contains("spinning")
                                        "Фидер & Пикер" -> item.id.contains("feeder") || item.id.contains("picker")
                                        "Карповые" -> item.id.contains("carp")
                                        "Поплавочные" -> item.id.contains("float") || item.id.contains("pole") || item.id.contains("match")
                                        "Морские" -> item.id.contains("sea") || item.id.contains("surf") || item.id.contains("boat")
                                        "Нахлыст" -> item.id.contains("fly")
                                        "Зимние" -> item.id.contains("winter") || item.id.contains("ice")
                                        else -> true
                                    }
                                    val matchesSearch = searchQuery.isBlank() ||
                                            item.nameRu.contains(searchQuery, ignoreCase = true) ||
                                            item.nameEn.contains(searchQuery, ignoreCase = true) ||
                                            item.targetFishRu.contains(searchQuery, ignoreCase = true) ||
                                            item.descriptionRu.contains(searchQuery, ignoreCase = true)
                                    matchesSubcategory && matchesSearch
                                }

                                if (filteredRods.isEmpty()) {
                                    item { EmptyArsenalState() }
                                } else {
                                    items(filteredRods, key = { it.id }) { rodItem ->
                                        FishingTackleItemCard(item = rodItem, lang = currentLanguage)
                                    }
                                }
                            }

                            FishingArsenalTab.TACKLE -> {
                                val filteredTackle = allTackleItems.filter { item ->
                                    val matchesCategory = selectedTackleCategory == TackleCategory.ALL || item.category == selectedTackleCategory
                                    val matchesSearch = searchQuery.isBlank() ||
                                            item.nameRu.contains(searchQuery, ignoreCase = true) ||
                                            item.nameEn.contains(searchQuery, ignoreCase = true) ||
                                            item.targetFishRu.contains(searchQuery, ignoreCase = true) ||
                                            item.descriptionRu.contains(searchQuery, ignoreCase = true)
                                    matchesCategory && matchesSearch
                                }

                                if (filteredTackle.isEmpty()) {
                                    item { EmptyArsenalState() }
                                } else {
                                    items(filteredTackle, key = { it.id }) { tackleItem ->
                                        FishingTackleItemCard(item = tackleItem, lang = currentLanguage)
                                    }
                                }
                            }

                            FishingArsenalTab.SONARS -> {
                                val filteredSonars = allSonars.filter { item ->
                                    val matchesBrand = selectedSonarBrand == "Все бренды" || item.brand.equals(selectedSonarBrand, ignoreCase = true)
                                    val matchesSearch = searchQuery.isBlank() ||
                                            item.modelName.contains(searchQuery, ignoreCase = true) ||
                                            item.categoryRu.contains(searchQuery, ignoreCase = true) ||
                                            item.sonarTechnologiesRu.contains(searchQuery, ignoreCase = true) ||
                                            item.descriptionRu.contains(searchQuery, ignoreCase = true)
                                    matchesBrand && matchesSearch
                                }

                                if (filteredSonars.isEmpty()) {
                                    item { EmptyArsenalState() }
                                } else {
                                    items(filteredSonars, key = { it.id }) { sonarItem ->
                                        SonarModelCard(item = sonarItem, lang = currentLanguage)
                                    }
                                }
                            }

                            FishingArsenalTab.NETS_AND_TRAPS -> {
                                val filteredNets = allNets.filter { item ->
                                    val matchesNetCat = when (selectedNetCategory) {
                                        "Все сети" -> true
                                        "Кастинговые" -> item.netCategoryRu.contains("Кастинг", ignoreCase = true)
                                        "Жаберные" -> item.netCategoryRu.contains("Жаберн", ignoreCase = true)
                                        "Трехстенные" -> item.netCategoryRu.contains("Трехстен", ignoreCase = true)
                                        "Раколовки" -> item.netCategoryRu.contains("Раколовк", ignoreCase = true)
                                        "Краболовки" -> item.netCategoryRu.contains("Краб", ignoreCase = true) || item.id.contains("crab", ignoreCase = true)
                                        "Верши" -> item.netCategoryRu.contains("Мережи", ignoreCase = true) || item.netCategoryRu.contains("вентер", ignoreCase = true)
                                        "Пауки" -> item.netCategoryRu.contains("Паук", ignoreCase = true) || item.netCategoryRu.contains("подъем", ignoreCase = true)
                                        "Бредни" -> item.netCategoryRu.contains("Бреден", ignoreCase = true) || item.netCategoryRu.contains("волокуш", ignoreCase = true)
                                        else -> true
                                    }
                                    val matchesSearch = searchQuery.isBlank() ||
                                            item.nameRu.contains(searchQuery, ignoreCase = true) ||
                                            item.targetSpeciesRu.contains(searchQuery, ignoreCase = true) ||
                                            item.descriptionRu.contains(searchQuery, ignoreCase = true)
                                    matchesNetCat && matchesSearch
                                }

                                if (filteredNets.isEmpty()) {
                                    item { EmptyArsenalState() }
                                } else {
                                    items(filteredNets, key = { it.id }) { netItem ->
                                        FishingNetCard(item = netItem, lang = currentLanguage)
                                    }
                                }
                            }

                            FishingArsenalTab.ALL -> {
                                // Section 1: Sonars (if matching)
                                val sonarsMatching = allSonars.filter {
                                    searchQuery.isBlank() || it.modelName.contains(searchQuery, ignoreCase = true) || it.brand.contains(searchQuery, ignoreCase = true)
                                }
                                if (sonarsMatching.isNotEmpty()) {
                                    item {
                                        SectionHeaderTitle(title = "📡 Эхолоты и Сонары (${sonarsMatching.size} моделей)")
                                    }
                                    items(sonarsMatching, key = { "sonar_${it.id}" }) { sonar ->
                                        SonarModelCard(item = sonar, lang = currentLanguage)
                                    }
                                }

                                // Section 2: Nets & Traps
                                val netsMatching = allNets.filter {
                                    searchQuery.isBlank() || it.nameRu.contains(searchQuery, ignoreCase = true) || it.targetSpeciesRu.contains(searchQuery, ignoreCase = true)
                                }
                                if (netsMatching.isNotEmpty()) {
                                    item {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        SectionHeaderTitle(title = "🕸️ Сети, Кастинговые парашюты и Раколовки (${netsMatching.size})")
                                    }
                                    items(netsMatching, key = { "net_${it.id}" }) { net ->
                                        FishingNetCard(item = net, lang = currentLanguage)
                                    }
                                }

                                // Section 3: Tackle & Rods
                                val tackleMatching = FishingTackleDatabase.allTackle.filter {
                                    val matchesCat = selectedTackleCategory == TackleCategory.ALL || it.category == selectedTackleCategory
                                    val matchesQ = searchQuery.isBlank() || it.nameRu.contains(searchQuery, ignoreCase = true) || it.targetFishRu.contains(searchQuery, ignoreCase = true)
                                    matchesCat && matchesQ
                                }
                                if (tackleMatching.isNotEmpty()) {
                                    item {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        SectionHeaderTitle(title = "🎣 Удочки, Снасти, Приманки и Оснастки (${tackleMatching.size})")
                                    }
                                    items(tackleMatching, key = { "tackle_${it.id}" }) { tackle ->
                                        FishingTackleItemCard(item = tackle, lang = currentLanguage)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

@Composable
fun SectionHeaderTitle(title: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF0F2644),
        border = BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            color = Color(0xFF00E5FF),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun EmptyArsenalState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "🔍", fontSize = 36.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Ничего не найдено по данному запросу",
            color = Color.White.copy(alpha = 0.7f),
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
        Text(
            text = "Попробуйте изменить поисковый запрос или выбрать другую категорию",
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 11.sp
        )
    }
}

@Composable
fun SonarModelCard(
    item: FishFinderModelItem,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0A1C30)),
        elevation = CardDefaults.cardElevation(4.dp),
        border = BorderStroke(1.dp, Color(0xFF1B406B)),
        modifier = modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded }
            .testTag("sonar_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Brand Badge + Model Name + Category
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF00E5FF).copy(alpha = 0.15f),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = item.iconEmoji, fontSize = 22.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = item.modelName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                        Text(
                            text = item.getCategory(lang),
                            fontSize = 11.sp,
                            color = Color(0xFF00E5FF),
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF00E5FF).copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.5f))
                ) {
                    Text(
                        text = item.brand,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF00E5FF),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Tech Specs Pills Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF132F52),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(6.dp)) {
                        Text(text = "🖥️ Экран", fontSize = 9.sp, color = Color(0xFF80D8FF), fontWeight = FontWeight.Bold)
                        Text(text = item.getDisplaySpecs(lang), fontSize = 10.sp, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF132F52),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(6.dp)) {
                        Text(text = "🌊 Глубина", fontSize = 9.sp, color = AtmosphereSunYellow, fontWeight = FontWeight.Bold)
                        Text(text = item.getMaxDepth(lang), fontSize = 10.sp, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Description
            Text(
                text = item.getDescription(lang),
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.85f),
                lineHeight = 16.sp
            )

            if (isExpanded) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = Color(0xFF193B62))
                Spacer(modifier = Modifier.height(10.dp))

                // Detailed Specs Box
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF071728),
                    border = BorderStroke(1.dp, Color(0xFF17375B)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Sonar Tech & Transducer
                        Column {
                            Text(
                                text = "📡 Технологии и датчик:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00E5FF)
                            )
                            Text(
                                text = "• Сонар: ${item.getSonarTech(lang)}\n• Датчик: ${item.getTransducer(lang)}",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.9f),
                                lineHeight = 15.sp
                            )
                        }

                        // Key Features List
                        Column {
                            Text(
                                text = "⭐ Ключевые возможности:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AtmosphereSunYellow
                            )
                            item.getFeatures(lang).forEach { feature ->
                                Row(modifier = Modifier.padding(vertical = 1.dp)) {
                                    Text(text = "✓ ", color = Color(0xFF00E5FF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(text = feature, fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f), lineHeight = 14.sp)
                                }
                            }
                        }

                        // How to Read Sonar
                        Column {
                            Text(
                                text = "🔍 Как читать сонограмму:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF80D8FF)
                            )
                            Text(
                                text = item.getSonarReading(lang),
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.85f),
                                lineHeight = 15.sp
                            )
                        }

                        // Pro Tip
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = AtmosphereSunYellow.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, AtmosphereSunYellow.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "💡", fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = item.getTip(lang),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = AtmosphereSunYellow,
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (isExpanded) "▲ Свернуть подробности" else "▼ Развернуть характеристики и руководство",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00E5FF)
                )
            }
        }
    }
}

@Composable
fun FishingNetCard(
    item: FishingNetAndTrapItem,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0A1C30)),
        elevation = CardDefaults.cardElevation(4.dp),
        border = BorderStroke(1.dp, Color(0xFF1B406B)),
        modifier = modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded }
            .testTag("net_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF00E5FF).copy(alpha = 0.15f),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = item.iconEmoji, fontSize = 22.sp)
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = item.getName(lang),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                        Text(
                            text = item.getCategory(lang),
                            fontSize = 11.sp,
                            color = Color(0xFF00E5FF),
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF0D3358)
                ) {
                    Text(
                        text = "Сетки",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Specs badges (Mesh + Dimensions)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF132F52),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(6.dp)) {
                        Text(text = "📏 Ячея сетки", fontSize = 9.sp, color = Color(0xFF80D8FF), fontWeight = FontWeight.Bold)
                        Text(text = item.getMeshSize(lang), fontSize = 10.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF132F52),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(6.dp)) {
                        Text(text = "📐 Размеры", fontSize = 9.sp, color = AtmosphereSunYellow, fontWeight = FontWeight.Bold)
                        Text(text = item.getDimensions(lang), fontSize = 10.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Target Species Badge
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFF00E5FF).copy(alpha = 0.1f),
                border = BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🎯", fontSize = 11.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Целевой улов: ${item.getTargetSpecies(lang)}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        lineHeight = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Description
            Text(
                text = item.getDescription(lang),
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.85f),
                lineHeight = 16.sp
            )

            if (isExpanded) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = Color(0xFF193B62))
                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF071728),
                    border = BorderStroke(1.dp, Color(0xFF17375B)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Materials
                        Column {
                            Text(
                                text = "🧵 Материал и конструкция:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00E5FF)
                            )
                            Text(
                                text = item.getMaterial(lang),
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.9f),
                                lineHeight = 15.sp
                            )
                        }

                        // Setup & Casting technique
                        Column {
                            Text(
                                text = "🚀 Техника заброса и установки:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AtmosphereSunYellow
                            )
                            Text(
                                text = item.getSetup(lang),
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.85f),
                                lineHeight = 15.sp
                            )
                        }

                        // Legal & Pro Tips
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFF16375B),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "💡", fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = item.getLegalTips(lang),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF80D8FF),
                                    lineHeight = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (isExpanded) "▲ Свернуть подробности" else "▼ Развернуть технику заброса и установку",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00E5FF)
                )
            }
        }
    }
}
