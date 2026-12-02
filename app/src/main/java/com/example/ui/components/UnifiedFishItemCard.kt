package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FishBiome
import com.example.data.model.UnifiedFishItem
import com.example.ui.theme.AtmosphereSunYellow
import com.example.ui.theme.BrandNavyPrimary
import com.example.ui.theme.OceanTeal
import com.example.ui.theme.WaveAlertOrange
import com.example.ui.theme.WaveAlertRed
import com.example.util.AppLanguage

@Composable
fun UnifiedFishCard(
    fish: UnifiedFishItem,
    lang: AppLanguage,
    onAddCatch: (name: String, bait: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    val biomeBadgeColor = when (fish.biome) {
        FishBiome.ALL -> Color(0xFF546E7A)
        FishBiome.BLACK_SEA -> Color(0xFF00838F)
        FishBiome.CASPIAN_SEA -> Color(0xFF0097A7)
        FishBiome.FRESHWATER_RIVER_LAKE -> Color(0xFF2E7D32)
        FishBiome.PACIFIC_OCEAN -> Color(0xFF1976D2)
        FishBiome.ATLANTIC_OCEAN -> Color(0xFF0D47A1)
        FishBiome.GLOBAL_OCEANIC -> Color(0xFF1565C0)
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BrandNavyPrimary),
        border = BorderStroke(1.dp, if (fish.isDangerous) WaveAlertRed.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.12f)),
        modifier = modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .testTag("unified_fish_card_${fish.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Emoji icon + Names + Biome Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(biomeBadgeColor.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = fish.iconEmoji, fontSize = 24.sp)
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = fish.getName(lang),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        if (fish.isDangerous) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = WaveAlertRed.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "⚠️ ОПАСНО",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                    color = WaveAlertRed,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "${fish.latinName} • ${fish.nameEn}",
                        fontSize = 11.sp,
                        fontStyle = FontStyle.Italic,
                        color = Color(0xFF90A4AE)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = biomeBadgeColor.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, biomeBadgeColor.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "${fish.biome.icon} ${fish.biome.titleRu}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick Badges: Habitat / Water Type + Size
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White.copy(alpha = 0.06f),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "📍", fontSize = 11.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = fish.habitatRu,
                            fontSize = 11.sp,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White.copy(alpha = 0.06f),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "⚖️", fontSize = 11.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = fish.typicalSizeWeightRu,
                            fontSize = 11.sp,
                            color = AtmosphereSunYellow,
                            maxLines = 1
                        )
                    }
                }
            }

            // Expand toggle button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Text(
                    text = if (expanded) "Свернуть подробности" else "Снасти, насадки, время клёва и проводка...",
                    fontSize = 11.sp,
                    color = OceanTeal,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = OceanTeal,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Expanded Details Section
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 10.dp)) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                    Spacer(modifier = Modifier.height(10.dp))

                    // Warning if present
                    fish.dangerWarningRu?.let { warn ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = WaveAlertRed.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, WaveAlertRed),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier.padding(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = WaveAlertRed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = warn,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // 1. На что ловить (Снасти и удилища)
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "🎣", fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "На что ловить (Снасти, удилища, монтаж):",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = OceanTeal
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = fish.getTackleAndRods(lang),
                            fontSize = 12.sp,
                            color = Color.White,
                            lineHeight = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 2. На что клюёт (Приманки и насадки)
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "🪱", fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "На что клюёт (Насадки, воблеры, блесны, живец):",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = OceanTeal
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = fish.getBaitsAndLures(lang),
                            fontSize = 12.sp,
                            color = Color.White,
                            lineHeight = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 3. Часы и погода
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "⏰", fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Лучшие часы и погода для клёва:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = OceanTeal
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${fish.getBestHours(lang)} • ${fish.getWeatherTip(lang)}",
                            fontSize = 12.sp,
                            color = Color.White,
                            lineHeight = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 4. Сезон и месяцы активности
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "📅", fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Период клёва и сезоны:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = AtmosphereSunYellow
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = fish.activeMonthsRu,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Add to catch log action
                    Button(
                        onClick = {
                            onAddCatch(fish.getName(lang), fish.baitsAndLuresRu.take(40))
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OceanTeal),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("btn_add_to_catch_log_${fish.id}")
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = null,
                            tint = Color(0xFF0A1628),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Записать поимку в Дневник Улова",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0A1628)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UnifiedFishCatalogSection(
    allFishList: List<UnifiedFishItem>,
    lang: AppLanguage,
    initialBiomeFilter: FishBiome = FishBiome.ALL,
    onAddCatch: (name: String, bait: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedBiome by remember { mutableStateOf(initialBiomeFilter) }

    val filteredFish = remember(searchQuery, selectedBiome, allFishList) {
        allFishList.filter { fish ->
            val matchesBiome = when (selectedBiome) {
                FishBiome.ALL -> true
                FishBiome.FRESHWATER_RIVER_LAKE -> fish.biome == FishBiome.FRESHWATER_RIVER_LAKE
                FishBiome.BLACK_SEA -> fish.biome == FishBiome.BLACK_SEA || fish.biome == FishBiome.CASPIAN_SEA
                FishBiome.CASPIAN_SEA -> fish.biome == FishBiome.CASPIAN_SEA || fish.biome == FishBiome.BLACK_SEA
                else -> fish.biome == selectedBiome
            }

            val q = searchQuery.trim().lowercase()
            val matchesSearch = if (q.isBlank()) true else {
                fish.nameRu.lowercase().contains(q) ||
                fish.nameEn.lowercase().contains(q) ||
                fish.latinName.lowercase().contains(q) ||
                fish.baitsAndLuresRu.lowercase().contains(q) ||
                fish.habitatRu.lowercase().contains(q)
            }

            matchesBiome && matchesSearch
        }
    }

    Column(
        modifier = modifier
            .background(Color(0xFF071424))
            .padding(14.dp)
    ) {
        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    text = "Поиск рыбы, наживки, снасти...",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.5f)
                )
            },
            leadingIcon = {
                Icon(
                    Icons.Default.Search,
                    contentDescription = null,
                    tint = OceanTeal
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Очистить",
                            tint = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF0F2038),
                unfocusedContainerColor = Color(0xFF0A192F),
                focusedBorderColor = OceanTeal,
                unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("fish_catalog_search_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Biome Filter Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selectedBiome == FishBiome.ALL) OceanTeal else Color(0xFF0F2038),
                    border = BorderStroke(1.dp, if (selectedBiome == FishBiome.ALL) OceanTeal else Color.White.copy(alpha = 0.12f)),
                    modifier = Modifier
                        .clickable { selectedBiome = FishBiome.ALL }
                        .testTag("filter_all_fish")
                ) {
                    Text(
                        text = "🌐 Все рыбы (${allFishList.size})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selectedBiome == FishBiome.ALL) Color(0xFF071424) else Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selectedBiome == FishBiome.BLACK_SEA) Color(0xFF00838F) else Color(0xFF0F2038),
                    border = BorderStroke(1.dp, if (selectedBiome == FishBiome.BLACK_SEA) Color(0xFF00E5FF) else Color.White.copy(alpha = 0.12f)),
                    modifier = Modifier
                        .clickable { selectedBiome = FishBiome.BLACK_SEA }
                        .testTag("filter_marine_fish")
                ) {
                    Text(
                        text = "🌊 Морские (Черное/Каспий)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selectedBiome == FishBiome.FRESHWATER_RIVER_LAKE) Color(0xFF2E7D32) else Color(0xFF0F2038),
                    border = BorderStroke(1.dp, if (selectedBiome == FishBiome.FRESHWATER_RIVER_LAKE) Color(0xFF81C784) else Color.White.copy(alpha = 0.12f)),
                    modifier = Modifier
                        .clickable { selectedBiome = FishBiome.FRESHWATER_RIVER_LAKE }
                        .testTag("filter_freshwater_fish")
                ) {
                    Text(
                        text = "🏞️ Речные и Озёрные",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Counter & quick info
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Найдено: ${filteredFish.size} видов рыб",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = AtmosphereSunYellow
            )

            Text(
                text = "Снасти, насадки, часы клёва",
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.5f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Fish List
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("fish_catalog_list")
        ) {
            items(filteredFish, key = { it.id }) { fish ->
                UnifiedFishCard(
                    fish = fish,
                    lang = lang,
                    onAddCatch = onAddCatch
                )
            }
        }
    }
}
