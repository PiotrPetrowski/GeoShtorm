package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FreshwaterFish
import com.example.data.model.WaterBodyType
import com.example.ui.theme.AtmosphereSunYellow
import com.example.ui.theme.BrandNavyPrimary
import com.example.ui.theme.OceanTeal
import com.example.ui.theme.WaveAlertOrange
import com.example.ui.theme.WaveAlertRed
import com.example.util.AppLanguage
import java.util.Calendar

@Composable
fun FreshwaterFishItemCard(
    fish: FreshwaterFish,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    var isExpanded by remember { mutableStateOf(false) }
    val currentMonthIndex = remember { Calendar.getInstance().get(Calendar.MONTH) } // 0 = Jan, 11 = Dec

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(3.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Emoji + Names + Habitat Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = fish.iconEmoji, fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = fish.getName(lang),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = fish.latinName,
                            fontSize = 11.sp,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Water type tag
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = when (fish.primaryWaterType) {
                        WaterBodyType.MOUNTAIN_STREAM -> Color(0xFF00E5FF).copy(alpha = 0.15f)
                        WaterBodyType.LAKE_POND -> AtmosphereSunYellow.copy(alpha = 0.18f)
                        else -> OceanTeal.copy(alpha = 0.15f)
                    },
                    border = BorderStroke(
                        1.dp,
                        when (fish.primaryWaterType) {
                            WaterBodyType.MOUNTAIN_STREAM -> Color(0xFF00E5FF).copy(alpha = 0.5f)
                            WaterBodyType.LAKE_POND -> AtmosphereSunYellow.copy(alpha = 0.5f)
                            else -> OceanTeal.copy(alpha = 0.5f)
                        }
                    )
                ) {
                    Text(
                        text = when (fish.primaryWaterType) {
                            WaterBodyType.RIVER -> "🏞️ Реки"
                            WaterBodyType.LAKE_POND -> "🌅 Озёра / Пруды"
                            WaterBodyType.MOUNTAIN_STREAM -> "🏔️ Горные реки"
                            else -> "🏞️ Пресные воды"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (fish.primaryWaterType) {
                            WaterBodyType.MOUNTAIN_STREAM -> Color(0xFF00B0FF)
                            WaterBodyType.LAKE_POND -> Color(0xFFE65100)
                            else -> OceanTeal
                        },
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Size / Weight & Current Month Bite Status
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "⚖️", fontSize = 11.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = fish.getSizeWeight(lang),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                val currentBiteLevel = fish.biteCalendar.getOrElse(currentMonthIndex) { 2 }
                val (biteLabel, biteColor) = when (currentBiteLevel) {
                    3 -> "🔥 ЖОР СЕЙЧАС" to Color(0xFF00C853)
                    2 -> "🟢 Клюёт стабильно" to OceanTeal
                    1 -> "🟡 Слабый клёв" to AtmosphereSunYellow
                    else -> "⚪ Спячка / Неактивна" to Color(0xFF90A4AE)
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = biteColor.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, biteColor.copy(alpha = 0.4f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = biteLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = biteColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 📅 12-MONTH VISUAL BITE CALENDAR (ЯНВ - ДЕК)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BrandNavyPrimary.copy(alpha = 0.95f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = when (lang) {
                                AppLanguage.RUSSIAN -> "📅 Календарь клёва по месяцам (12 мес):"
                                AppLanguage.ENGLISH -> "📅 12-Month Bite Calendar:"
                                AppLanguage.GEORGIAN -> "📅 კენკვის კალენდარი (12 თვე):"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = OceanTeal
                        )
                        Text(
                            text = "🟢 Жор • 🔵 Клёв • 🟡 Спад",
                            fontSize = 9.sp,
                            color = Color(0xFFB0BEC5)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 12 Months Heatmap Bar
                    val monthNames = listOf("Янв", "Фев", "Мар", "Апр", "Май", "Июн", "Июл", "Авг", "Сен", "Окт", "Ноя", "Дек")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        fish.biteCalendar.forEachIndexed { index, level ->
                            val isCurrent = index == currentMonthIndex
                            val cellColor = when (level) {
                                3 -> Color(0xFF00E676) // Peak / Zhor (Bright Green)
                                2 -> Color(0xFF00B0FF) // Good bite (Cyan Blue)
                                1 -> Color(0xFFFFD54F) // Weak bite (Yellow)
                                else -> Color(0xFF37474F) // Dormant (Dark Slate)
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(if (isCurrent) 22.dp else 18.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(cellColor)
                                        .then(
                                            if (isCurrent) Modifier.border(1.5.dp, Color.White, RoundedCornerShape(4.dp))
                                            else Modifier
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (level == 3) {
                                        Text("★", fontSize = 9.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Spacer(modifier = Modifier.height(3.dp))

                                Text(
                                    text = monthNames.getOrElse(index) { "" },
                                    fontSize = 8.sp,
                                    color = if (isCurrent) Color.White else Color(0xFF90A4AE),
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // DETAILED GUIDE (ALWAYS HIGH QUALITY FORMATTED)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // 1. На что клюёт (Насадки, наживки, приманки)
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "🪱", fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (lang) {
                                    AppLanguage.RUSSIAN -> "На что клюёт (Все насадки и наживки):"
                                    AppLanguage.ENGLISH -> "Baits & Lures:"
                                    AppLanguage.GEORGIAN -> "რაზე კენკავს (სატყუარები):"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = OceanTeal
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = fish.getBaits(lang),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 16.sp
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // 2. На что ловить (Удочки, спиннинги, катушки, шнуры, монтажи)
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "🎣", fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (lang) {
                                    AppLanguage.RUSSIAN -> "На что ловить (Удочки, катушки, оснастка):"
                                    AppLanguage.ENGLISH -> "Rods, Reels & Tackle Setup:"
                                    AppLanguage.GEORGIAN -> "რით დავიჭიროთ (ანკესები, კოჭები):"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = OceanTeal
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = fish.getTackle(lang),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 16.sp
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // 3. Лучшее время суток и часы клёва
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Schedule,
                                contentDescription = null,
                                tint = AtmosphereSunYellow,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (lang) {
                                    AppLanguage.RUSSIAN -> "Период и часы клёва в сутках:"
                                    AppLanguage.ENGLISH -> "Daily Biting Times & Hours:"
                                    AppLanguage.GEORGIAN -> "კენკვის საუკეთესო საათები:"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = AtmosphereSunYellow
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = fish.getBestHours(lang),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 16.sp
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // 4. Места стоянки и повадки
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "🏞️", fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (lang) {
                                    AppLanguage.RUSSIAN -> "Где искать (Места стоянки и глубины):"
                                    AppLanguage.ENGLISH -> "Habitats & Secret Spots:"
                                    AppLanguage.GEORGIAN -> "სად ვეძებოთ (ადგილები):"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = OceanTeal
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = fish.getHabitat(lang),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 16.sp
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // 5. Секреты проводки и тактика
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Lightbulb,
                                contentDescription = null,
                                tint = Color(0xFFFFD54F),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (lang) {
                                    AppLanguage.RUSSIAN -> "Тактика, проводка и секреты клёва:"
                                    AppLanguage.ENGLISH -> "Tactics, Retrieve & Secrets:"
                                    AppLanguage.GEORGIAN -> "ტაქტიკა და საიდუმლოებები:"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFD54F)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = fish.getTactics(lang),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}
