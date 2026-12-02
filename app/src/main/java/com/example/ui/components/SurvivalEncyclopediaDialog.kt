package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.model.SurvivalCategory
import com.example.data.model.SurvivalEncyclopediaDatabase
import com.example.data.model.SurvivalGuideItem
import com.example.ui.theme.AtmosphereSunYellow
import com.example.ui.theme.OceanTeal

@Composable
fun SurvivalEncyclopediaDialog(
    initialCategory: SurvivalCategory = SurvivalCategory.SURVIVAL,
    onDismiss: () -> Unit,
    onShowHabitatOnMap: (SurvivalGuideItem) -> Unit = {}
) {
    var selectedCategory by remember { mutableStateOf(initialCategory) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredGuides = remember(selectedCategory, searchQuery) {
        val baseList = if (searchQuery.isBlank()) {
            SurvivalEncyclopediaDatabase.getByCategory(selectedCategory)
        } else {
            SurvivalEncyclopediaDatabase.allGuides.filter { guide ->
                guide.title.contains(searchQuery, ignoreCase = true) ||
                guide.summary.contains(searchQuery, ignoreCase = true) ||
                guide.steps.any { it.contains(searchQuery, ignoreCase = true) } ||
                guide.category.titleRu.contains(searchQuery, ignoreCase = true)
            }
        }
        baseList
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .testTag("survival_encyclopedia_dialog"),
            color = Color(0xFF040A12)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // --- TOP HEADER ---
                Surface(
                    color = Color(0xFF0A1626),
                    border = BorderStroke(1.dp, Color(0xFF1E3A5A))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFFFB300).copy(alpha = 0.15f),
                                    border = BorderStroke(1.dp, Color(0xFFFFB300).copy(alpha = 0.4f)),
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = "🏕", fontSize = 20.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Выживание и безопасность",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 17.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Офлайн-руководство МЧС и таёжного опыта",
                                        fontSize = 11.sp,
                                        color = Color(0xFF80D8FF)
                                    )
                                }
                            }
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("close_survival_dialog_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Закрыть",
                                    tint = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Search Bar
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    text = "Поиск (огонь, вода, жгут, компас, укрытие, SOS, мороз...)",
                                    fontSize = 12.5.sp,
                                    color = Color(0xFF90A4AE)
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = Color(0xFF00E5FF),
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotBlank()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(
                                            Icons.Default.Close,
                                            contentDescription = "Очистить",
                                            tint = Color.White.copy(alpha = 0.7f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFF071322),
                                unfocusedContainerColor = Color(0xFF071322),
                                focusedBorderColor = Color(0xFF00E5FF),
                                unfocusedBorderColor = Color(0xFF1E3A5A),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        )
                    }
                }

                // --- 7 CATEGORIES TAB ROW ---
                if (searchQuery.isBlank()) {
                    ScrollableTabRow(
                        selectedTabIndex = SurvivalCategory.entries.indexOf(selectedCategory),
                        containerColor = Color(0xFF07172B),
                        contentColor = Color(0xFF00E5FF),
                        edgePadding = 12.dp,
                        indicator = { tabPositions ->
                            val currentIdx = SurvivalCategory.entries.indexOf(selectedCategory)
                            if (currentIdx in tabPositions.indices) {
                                TabRowDefaults.SecondaryIndicator(
                                    modifier = Modifier.tabIndicatorOffset(tabPositions[currentIdx]),
                                    height = 3.dp,
                                    color = Color(0xFF00E5FF)
                                )
                            }
                        },
                        divider = {
                            HorizontalDivider(color = Color(0xFF162D4A))
                        }
                    ) {
                        SurvivalCategory.entries.forEach { category ->
                            val isSelected = selectedCategory == category
                            Tab(
                                selected = isSelected,
                                onClick = { selectedCategory = category },
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = category.iconEmoji, fontSize = 15.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = category.titleRu,
                                            fontSize = 13.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) Color(0xFF00E5FF) else Color(0xFFB0BEC5)
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("survival_tab_${category.name.lowercase()}")
                            )
                        }
                    }
                }

                // --- GUIDES CONTENT LIST ---
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (searchQuery.isBlank()) {
                        // Category Header Subtitle
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF081C33),
                                border = BorderStroke(1.dp, Color(0xFF16385C)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = selectedCategory.iconEmoji, fontSize = 24.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = selectedCategory.titleRu,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = AtmosphereSunYellow
                                        )
                                        Text(
                                            text = selectedCategory.subtitleRu,
                                            fontSize = 11.sp,
                                            color = Color.White.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        item {
                            Text(
                                text = "Найдено по запросу «$searchQuery»: ${filteredGuides.size}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00E5FF),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }
                    }

                    if (filteredGuides.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = "🔍", fontSize = 36.sp)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Ничего не найдено",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Попробуйте изменить поисковый запрос",
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredGuides, key = { it.id }) { guide ->
                            SurvivalGuideCard(
                                guide = guide,
                                onShowHabitatOnMap = onShowHabitatOnMap
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurvivalGuideCard(
    guide: SurvivalGuideItem,
    onShowHabitatOnMap: (SurvivalGuideItem) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    val dangerColor = when (guide.dangerLevel) {
        "СМЕРТЕЛЬНО" -> Color(0xFFFF5252)
        "ВЫСОКИЙ РИСК" -> Color(0xFFFF9100)
        "ВАЖНО" -> Color(0xFFFFD600)
        else -> Color(0xFF00E5FF)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF07172B)),
        border = BorderStroke(1.dp, if (isExpanded) dangerColor.copy(alpha = 0.6f) else Color(0xFF162D4A)),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .clickable { isExpanded = !isExpanded }
            .testTag("survival_card_${guide.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header: Emoji + Title + Danger Badge + Arrow
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SurvivalGuideThumbnail(
                        guide = guide,
                        size = 54.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = guide.title,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                        guide.scientificName?.let { latin ->
                            Text(
                                text = latin,
                                color = Color(0xFF80DEEA),
                                fontSize = 11.5.sp,
                                fontStyle = FontStyle.Italic
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        // Danger Badge
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = dangerColor.copy(alpha = 0.15f),
                            border = BorderStroke(0.8.dp, dangerColor.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = guide.dangerLevel,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = dangerColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { isExpanded = !isExpanded },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = Color(0xFF80D8FF)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Summary
            Text(
                text = guide.summary,
                fontSize = 12.5.sp,
                color = Color.White.copy(alpha = 0.85f),
                lineHeight = 17.sp
            )

            // Button: "Посмотреть обитание на карте" (Зеленые кружки на карте)
            if (guide.habitatSpots.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF072E18),
                    border = BorderStroke(1.2.dp, Color(0xFF00E676)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onShowHabitatOnMap(guide) }
                        .testTag("show_habitat_${guide.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = Color(0xFF00E676),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Посмотреть обитание на карте (${guide.habitatSpots.size} зон)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE8F5E9)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "🟢", fontSize = 12.sp)
                    }
                }
            }

            // Expanded Steps and Details
            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    SurvivalGuideHeroImage(
                        guide = guide,
                        height = 175.dp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    HorizontalDivider(color = Color(0xFF162D4A))
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "ИНСТРУКЦИЯ К ДЕЙСТВИЮ:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF00E5FF)
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    // Steps
                    guide.steps.forEachIndexed { index, step ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = OceanTeal.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, OceanTeal),
                                modifier = Modifier.size(20.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "${index + 1}",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = OceanTeal
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = step,
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.9f),
                                lineHeight = 17.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Habitat Zones Breakdown
                    if (guide.habitatSpots.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF052112),
                            border = BorderStroke(1.dp, Color(0xFF00E676).copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "🌿", fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "АРЕАЛ ОБИТАНИЯ И МЕСТА НА КАРТЕ:",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF00E676)
                                    )
                                }
                                if (guide.habitatDescription != null) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = guide.habitatDescription,
                                        fontSize = 11.5.sp,
                                        color = Color(0xFFA7F3D0),
                                        lineHeight = 16.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                guide.habitatSpots.forEach { spot ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp)
                                            .clickable { onShowHabitatOnMap(guide) },
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .background(Color(0xFF00E676), CircleShape)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = spot.name,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFE8F5E9)
                                            )
                                            Text(
                                                text = spot.description,
                                                fontSize = 10.5.sp,
                                                color = Color(0xFFB0BEC5),
                                                lineHeight = 14.sp
                                            )
                                        }
                                        Icon(
                                            Icons.Default.Place,
                                            contentDescription = "Показать на карте",
                                            tint = Color(0xFF00E676),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // What NOT to do (Warnings)
                    if (guide.whatNotToDo.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF2C0B0E),
                            border = BorderStroke(1.dp, Color(0xFFFF5252).copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = Color(0xFFFF5252),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "КАТЕГОРИЧЕСКИ ЗАПРЕЩЕНО:",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFFFF5252)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                guide.whatNotToDo.forEach { forbidden ->
                                    Row(
                                        modifier = Modifier.padding(vertical = 2.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Text(text = "⛔", fontSize = 11.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = forbidden,
                                            fontSize = 11.5.sp,
                                            color = Color(0xFFFFCDD2),
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Pro Tips / Expert Advice
                    if (guide.proTips != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF1E1705),
                            border = BorderStroke(1.dp, AtmosphereSunYellow.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = AtmosphereSunYellow,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "СОВЕТ ТАЁЖНИКА / ЭКСПЕРТА:",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = AtmosphereSunYellow
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = guide.proTips,
                                        fontSize = 11.5.sp,
                                        color = Color(0xFFFFE082),
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
