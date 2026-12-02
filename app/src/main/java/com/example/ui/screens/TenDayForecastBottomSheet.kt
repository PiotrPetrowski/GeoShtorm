package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DailyForecastDay
import com.example.data.model.HourlyForecastPoint
import com.example.data.model.SafetyLevel
import com.example.data.model.SeaConditionReport
import com.example.data.model.BlackSeaFish
import com.example.data.model.FreshwaterFish
import com.example.util.AppLanguage
import com.example.util.AppLocale
import com.example.util.AppStrings
import com.example.util.LocStrings
import com.example.util.FishingForecastEngine
import com.example.util.FishingDayPlan
import com.example.util.RecommendedFishTarget
import com.example.util.RecommendedFreshwaterTarget
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenDayForecastBottomSheet(
    report: SeaConditionReport,
    currentLanguage: AppLanguage,
    windUnit: String,
    waveThresholdMeters: Float,
    initialDayIndex: Int = 0,
    onSelectDayForMap: ((Int) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF091424),
        scrimColor = Color.Black.copy(alpha = 0.65f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .width(48.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF00E5FF).copy(alpha = 0.4f))
            )
        },
        modifier = Modifier.testTag("ten_day_forecast_bottom_sheet")
    ) {
        TenDayForecastScreenContent(
            report = report,
            currentLanguage = currentLanguage,
            windUnit = windUnit,
            waveThresholdMeters = waveThresholdMeters,
            initialDayIndex = initialDayIndex,
            onSelectDayForMap = onSelectDayForMap,
            onDismiss = onDismiss,
            modifier = Modifier.fillMaxHeight(0.92f)
        )
    }
}

fun isHeavyRainOrDownpour(day: DailyForecastDay): Boolean {
    val code = day.weatherCode
    val isHeavyCode = code in listOf(65, 81, 82, 95, 96, 99)
    val isHeavyDesc = day.weatherDescriptionRu.contains("ливень", ignoreCase = true) ||
        day.weatherDescriptionRu.contains("сильный дождь", ignoreCase = true)
    val isHeavyPrecipitation = day.precipitationSumMm >= 7.0 ||
        (day.precipitationProbabilityPercent >= 60 && day.precipitationSumMm >= 4.0)
    val hasHeavyHourly = day.hourlyForecast.any { it.precipitationMm >= 2.5 || it.weatherCode in listOf(65, 82, 95, 96, 99) }
    return isHeavyCode || isHeavyDesc || isHeavyPrecipitation || hasHeavyHourly
}

@Composable
fun TenDayForecastScreenContent(
    report: SeaConditionReport,
    currentLanguage: AppLanguage,
    windUnit: String,
    waveThresholdMeters: Float,
    initialDayIndex: Int = 0,
    onSelectDayForMap: ((Int) -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val strings = LocStrings.get(currentLanguage)
    val dailyList = report.dailyForecast

    var selectedDayIndex by remember(dailyList, initialDayIndex) {
        mutableIntStateOf(initialDayIndex.coerceIn(0, (dailyList.size - 1).coerceAtLeast(0)))
    }
    val selectedDay = dailyList.getOrNull(selectedDayIndex) ?: dailyList.firstOrNull()

    // Aggregate 10-day safety & weather warnings (Rain days, high wave days)
    val highWaveDays = dailyList.filter { (it.waveHeightMaxMeters ?: 0.0) >= waveThresholdMeters }
    val rainyDays = dailyList.filter { it.precipitationProbabilityPercent >= 40 || it.precipitationSumMm >= 1.0 }

    Column(
        modifier = modifier
            .fillMaxWidth()
    ) {
        // Header: City / Country Name, Coordinates & Close Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF00E5FF).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Color(0xFF00E5FF),
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = report.locationName,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${String.format(Locale.US, "%.3f°, %.3f°", report.latitude, report.longitude)} • ${strings.tenDayForecastTitle}",
                        fontSize = 11.sp,
                        color = Color(0xFF90CAF9)
                    )
                }
            }

            if (onDismiss != null) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(18.dp))
                        .testTag("close_forecast_sheet_button")
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = strings.close,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Scrollable Content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. 10-DAY COMPREHENSIVE WAVE & STORM SUMMARY BANNER
            TenDayForecastAlertOverviewCard(
                dailyList = dailyList,
                highWaveDays = highWaveDays,
                rainyDays = rainyDays,
                threshold = waveThresholdMeters,
                currentLanguage = currentLanguage
            )

            // 2. "В КАКИЕ ДНИ ВОЛНЫ И ПОГОДА" - ПОЛНЫЙ ГРАФИК ПО ВСЕМ 10 ДНЯМ
            TenDaysOverviewMatrixCard(
                dailyList = dailyList,
                selectedIndex = selectedDayIndex,
                threshold = waveThresholdMeters,
                windUnit = windUnit,
                currentLanguage = currentLanguage,
                onSelectDay = { selectedDayIndex = it }
            )

            // 3. HORIZONTAL DAY PICKER FOR DETAILED VIEW
            Text(
                text = when (currentLanguage) {
                    AppLanguage.RUSSIAN -> "ПОДРОБНО ПО ДНЯМ (ВЫБЕРИТЕ ДЕНЬ)"
                    AppLanguage.ENGLISH -> "DAILY BREAKDOWN (SELECT A DAY)"
                    AppLanguage.GEORGIAN -> "დღეების დეტალები (აირჩიეთ დღე)"
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF90CAF9),
                letterSpacing = 1.sp,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(dailyList.size) { idx ->
                    val day = dailyList[idx]
                    DaySelectorTab(
                        day = day,
                        isSelected = day.dayIndex == selectedDay?.dayIndex,
                        currentLanguage = currentLanguage,
                        waveThreshold = waveThresholdMeters,
                        onSelect = { selectedDayIndex = day.dayIndex }
                    )
                }
            }

            // 4. SELECTED DAY DETAILED VIEW
            selectedDay?.let { day ->
                // Date & Weather Banner
                SelectedDayBanner(
                    day = day,
                    currentLanguage = currentLanguage,
                    onSelectForMap = onSelectDayForMap?.let { callback ->
                        {
                            callback(day.dayIndex)
                            onDismiss?.invoke()
                        }
                    }
                )

                // Wave & Marine Conditions Card
                WaveMarineCard(
                    day = day,
                    strings = strings,
                    threshold = waveThresholdMeters,
                    language = currentLanguage
                )

                // Wind & Beaufort Card
                WindDetailsCard(
                    day = day,
                    strings = strings,
                    windUnit = windUnit,
                    language = currentLanguage
                )

                // Atmospheric & Precipitation Card
                AtmosphereDetailsCard(
                    day = day,
                    strings = strings,
                    language = currentLanguage
                )

                // 24-Hour Hourly Timeline for this Day
                if (day.hourlyForecast.isNotEmpty()) {
                    HourlyForecastRibbon(
                        hourlyPoints = day.hourlyForecast,
                        strings = strings,
                        windUnit = windUnit,
                        language = currentLanguage
                    )
                }

                // Maritime & Fishing Safety Info
                MaritimeSafetyCard(
                    waveHeight = day.waveHeightMaxMeters ?: 0.2,
                    windSpeedKmH = day.windSpeedMaxKmH,
                    strings = strings,
                    language = currentLanguage
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

/**
 * Complete 10-day matrix showing at a glance in which days there are waves, rain, and clear weather.
 */
@Composable
private fun TenDaysOverviewMatrixCard(
    dailyList: List<DailyForecastDay>,
    selectedIndex: Int,
    threshold: Float,
    windUnit: String,
    currentLanguage: AppLanguage,
    onSelectDay: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1E33)),
        border = BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = Color(0xFF00E5FF),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (currentLanguage) {
                            AppLanguage.RUSSIAN -> "В КАКИЕ ДНИ ВОЛНЫ И ПОГОДА (10 ДНЕЙ)"
                            AppLanguage.ENGLISH -> "10-DAY WAVES & WEATHER SCHEDULE"
                            AppLanguage.GEORGIAN -> "რომელ დღეებშია ტალღები და ამინდი (10 დღე)"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF00E5FF),
                        letterSpacing = 0.5.sp
                    )
                }

                Text(
                    text = when (currentLanguage) {
                        AppLanguage.RUSSIAN -> "Нажмите день"
                        AppLanguage.ENGLISH -> "Tap for details"
                        AppLanguage.GEORGIAN -> "დააჭირეთ დღეს"
                    },
                    fontSize = 10.sp,
                    color = Color(0xFF90CAF9)
                )
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

            // 10-day vertical schedule list
            dailyList.forEach { day ->
                val isSelected = day.dayIndex == selectedIndex
                val waveHeight = day.waveHeightMaxMeters ?: 0.2
                val isHighWave = waveHeight >= threshold
                val isDownpour = isHeavyRainOrDownpour(day)
                val isTomorrow = day.dayIndex == 1
                val isRainy = day.precipitationProbabilityPercent >= 40 || day.precipitationSumMm >= 1.0 || isDownpour

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectDay(day.dayIndex) },
                    shape = RoundedCornerShape(12.dp),
                    color = when {
                        isSelected && isDownpour -> Color(0xFF661414)
                        isSelected -> Color(0xFF00E5FF).copy(alpha = 0.15f)
                        isDownpour -> Color(0xFF3B0D0D)
                        else -> Color.White.copy(alpha = 0.04f)
                    },
                    border = BorderStroke(
                        if (isSelected) 1.5.dp else 1.dp,
                        when {
                            isSelected && isDownpour -> Color(0xFFFF5252)
                            isSelected -> Color(0xFF00E5FF)
                            isDownpour -> Color(0xFFFF3333)
                            isHighWave -> Color(0xFFFF5252).copy(alpha = 0.4f)
                            else -> Color.Transparent
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Day Label & Date
                        Column(modifier = Modifier.width(90.dp)) {
                            Text(
                                text = day.dayLabelRu,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    isDownpour -> Color(0xFFFF8A80)
                                    isSelected -> Color(0xFF00E5FF)
                                    else -> Color.White
                                }
                            )
                            Text(
                                text = day.dateIso.substring(5),
                                fontSize = 10.sp,
                                color = if (isDownpour) Color(0xFFFFCDD2) else Color(0xFF90CAF9)
                            )
                        }

                        // Weather & Temp
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.width(105.dp)
                        ) {
                            Icon(
                                imageVector = when {
                                    isDownpour -> Icons.Default.Thunderstorm
                                    day.weatherCode in 0..1 -> Icons.Default.WbSunny
                                    day.weatherCode in 2..3 -> Icons.Default.WbCloudy
                                    day.weatherCode in 51..67 || day.weatherCode in 80..82 -> Icons.Default.WaterDrop
                                    day.weatherCode >= 95 -> Icons.Default.Thunderstorm
                                    else -> Icons.Default.WbSunny
                                },
                                contentDescription = null,
                                tint = when {
                                    isDownpour -> Color(0xFFFF3333)
                                    isRainy -> Color(0xFF64B5F6)
                                    else -> Color(0xFFFFD54F)
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Column {
                                Text(
                                    text = "${day.tempMaxC.toInt()}° / ${day.tempMinC.toInt()}°",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                if (isDownpour) {
                                    Text(
                                        text = if (isTomorrow) "⛈️ ЛИВЕНЬ!" else "⛈️ ЛИВЕНЬ",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFFFF3333)
                                    )
                                } else if (isRainy) {
                                    Text(
                                        text = "🌧️ ${day.precipitationProbabilityPercent}%",
                                        fontSize = 9.sp,
                                        color = Color(0xFF81D4FA)
                                    )
                                }
                            }
                        }

                        // Waves Height & Status Badge (Accurate wave meters)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when {
                                        isHighWave -> Color(0xFFFF5252).copy(alpha = 0.25f)
                                        waveHeight >= 0.8 -> Color(0xFFFFB300).copy(alpha = 0.2f)
                                        else -> Color(0xFF00E5FF).copy(alpha = 0.15f)
                                    }
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "🌊", fontSize = 10.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Column {
                                    Text(
                                        text = String.format(Locale.US, "%.2f м", waveHeight),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        color = when {
                                            isHighWave -> Color(0xFFFF8A80)
                                            waveHeight >= 0.8 -> Color(0xFFFFD54F)
                                            else -> Color(0xFF80D8FF)
                                        }
                                    )
                                    Text(
                                        text = AppLocale.getSeaWaveState(waveHeight, currentLanguage),
                                        fontSize = 8.sp,
                                        color = Color(0xFFECEFF1)
                                    )
                                }
                            }
                        }

                        // Arrow
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowRight,
                            contentDescription = null,
                            tint = if (isSelected) Color(0xFF00E5FF) else Color(0xFF546E7A),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DaySelectorTab(
    day: DailyForecastDay,
    isSelected: Boolean,
    currentLanguage: AppLanguage,
    waveThreshold: Float,
    onSelect: () -> Unit
) {
    val waveHeight = day.waveHeightMaxMeters ?: 0.2
    val isHighWave = waveHeight >= waveThreshold
    val isDownpour = isHeavyRainOrDownpour(day)
    val isTomorrow = day.dayIndex == 1
    val borderColor = when {
        isSelected && isDownpour -> Color(0xFFFF5252)
        isSelected -> Color(0xFF00E5FF)
        isDownpour -> Color(0xFFFF3333)
        isHighWave -> Color(0xFFFF5252).copy(alpha = 0.5f)
        else -> Color.White.copy(alpha = 0.1f)
    }
    val bgColor = when {
        isSelected && isDownpour -> Color(0xFF6B1515)
        isSelected -> Color(0xFF00E5FF).copy(alpha = 0.16f)
        isDownpour -> Color(0xFF451010)
        else -> Color(0xFF101F33)
    }

    Surface(
        modifier = Modifier
            .width(88.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onSelect() }
            .testTag("day_tab_${day.dayIndex}"),
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = day.dayLabelRu,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) Color(0xFF00E5FF) else Color(0xFF90CAF9),
                textAlign = TextAlign.Center
            )

            Text(
                text = "${day.tempMaxC.toInt()}° / ${day.tempMinC.toInt()}°",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            // Wave height tag (Always accurately displayed)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        when {
                            isHighWave -> Color(0xFFFF5252).copy(alpha = 0.25f)
                            waveHeight >= 0.8 -> Color(0xFFFFB300).copy(alpha = 0.2f)
                            else -> Color(0xFF00E5FF).copy(alpha = 0.15f)
                        }
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = String.format(Locale.US, "%.1fм", waveHeight),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isHighWave) Color(0xFFFF8A80) else Color(0xFF80D8FF)
                )
            }

            // Downpour or Rain probability indicator
            if (isDownpour) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = Color(0xFFFF3333),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Text(
                        text = if (isTomorrow) "ЛИВЕНЬ!" else "ЛИВЕНЬ",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            } else if (day.precipitationProbabilityPercent > 30) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Umbrella,
                        contentDescription = "Rain",
                        tint = Color(0xFF64B5F6),
                        modifier = Modifier.size(10.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${day.precipitationProbabilityPercent}%",
                        fontSize = 9.sp,
                        color = Color(0xFF90CAF9)
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectedDayBanner(
    day: DailyForecastDay,
    currentLanguage: AppLanguage,
    onSelectForMap: (() -> Unit)? = null
) {
    val isDownpour = isHeavyRainOrDownpour(day)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDownpour) Color(0xFF2B1010) else Color(0xFF14243B)),
        border = BorderStroke(1.dp, if (isDownpour) Color(0xFFFF3333) else Color(0xFF00E5FF).copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = day.fullDateRu,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = day.weatherDescriptionRu,
                        fontSize = 13.sp,
                        color = if (isDownpour) Color(0xFFFF8A80) else Color(0xFFB0BEC5)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${day.tempMaxC.toInt()}°C",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFD54F)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "/ ${day.tempMinC.toInt()}°",
                        fontSize = 13.sp,
                        color = Color(0xFF90CAF9)
                    )
                }
            }

            // Downpour warning banner for selected day
            if (isDownpour) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF521111),
                    border = BorderStroke(1.2.dp, Color(0xFFFF3333))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("⛈️", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (day.dayIndex == 1) "🚨 ЗАВТРА ОЖИДАЕТСЯ СИЛЬНЫЙ ЛИВЕНЬ!" else "🚨 В ЭТОТ ДЕНЬ ОЖИДАЕТСЯ СИЛЬНЫЙ ЛИВЕНЬ!",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFFF5252)
                        )
                    }
                }
            }

            if (onSelectForMap != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectForMap() },
                    color = Color(0xFF00E5FF).copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🗺️", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when (currentLanguage) {
                                AppLanguage.RUSSIAN -> "Показать анимацию погоды этого дня на карте"
                                AppLanguage.ENGLISH -> "View this day's weather animation on map"
                                AppLanguage.GEORGIAN -> "ამ დღის ამინდის ანიმაციის ჩვენება რუკაზე"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00E5FF)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WaveMarineCard(
    day: DailyForecastDay,
    strings: AppStrings,
    threshold: Float,
    language: AppLanguage
) {
    val isAlert = (day.waveHeightMaxMeters ?: 0.0) >= threshold
    val waveMeters = day.waveHeightMaxMeters ?: 0.2

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1E33)),
        border = BorderStroke(1.dp, if (isAlert) Color(0xFFFF5252).copy(alpha = 0.6f) else Color(0xFF00E5FF).copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Waves,
                        contentDescription = strings.waves,
                        tint = if (isAlert) Color(0xFFFF5252) else Color(0xFF00E5FF),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.waves.uppercase(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isAlert) Color(0xFFFF5252) else Color(0xFF00E5FF),
                        letterSpacing = 1.sp
                    )
                }

                if (isAlert) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFFF5252).copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = ">= ${threshold}м",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFF5252)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.waveHeight,
                        fontSize = 12.sp,
                        color = Color(0xFF90CAF9)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = String.format(Locale.US, "%.2f %s", waveMeters, strings.meters),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isAlert) Color(0xFFFF8A80) else Color.White
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.waveDirection,
                        fontSize = 12.sp,
                        color = Color(0xFF90CAF9)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        day.waveDirectionDegrees?.let { deg ->
                            Icon(
                                imageVector = Icons.Default.Navigation,
                                contentDescription = "Direction",
                                tint = Color(0xFF00E5FF),
                                modifier = Modifier
                                    .size(16.dp)
                                    .rotate(deg.toFloat())
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = "${day.waveDirectionCompass ?: "—"} (${day.waveDirectionDegrees?.toInt() ?: 0}°)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Column(modifier = Modifier.weight(0.8f)) {
                    Text(
                        text = strings.wavePeriod,
                        fontSize = 12.sp,
                        color = Color(0xFF90CAF9)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = day.wavePeriodSeconds?.let { String.format(Locale.US, "%.1f %s", it, strings.seconds) } ?: "—",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = Color.White.copy(alpha = 0.05f)
            ) {
                Text(
                    text = "${strings.seaState}: ${AppLocale.getSeaWaveState(waveMeters, language)}",
                    fontSize = 12.sp,
                    color = Color(0xFFECEFF1),
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun WindDetailsCard(
    day: DailyForecastDay,
    strings: AppStrings,
    windUnit: String,
    language: AppLanguage
) {
    val speedValue = when (windUnit) {
        "m/s" -> day.windSpeedMaxKmH / 3.6
        "knots" -> day.windSpeedMaxKmH / 1.852
        else -> day.windSpeedMaxKmH
    }
    val unitLabel = when (windUnit) {
        "m/s" -> "м/с"
        "knots" -> "узл"
        else -> "км/ч"
    }

    val (_, beaufortText) = AppLocale.getBeaufortText(day.windSpeedMaxKmH, language)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1E33)),
        border = BorderStroke(1.dp, Color(0xFF64B5F6).copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Air,
                    contentDescription = strings.wind,
                    tint = Color(0xFF64B5F6),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.wind.uppercase(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF64B5F6),
                    letterSpacing = 1.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.windSpeed,
                        fontSize = 12.sp,
                        color = Color(0xFF90CAF9)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = String.format(Locale.US, "%.1f %s", speedValue, unitLabel),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.windDirection,
                        fontSize = 12.sp,
                        color = Color(0xFF90CAF9)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Navigation,
                            contentDescription = "Wind Direction",
                            tint = Color(0xFF64B5F6),
                            modifier = Modifier
                                .size(16.dp)
                                .rotate(day.windDirectionDegrees.toFloat())
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${day.windDirectionCompass} (${day.windDirectionDegrees.toInt()}°)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = Color.White.copy(alpha = 0.05f)
            ) {
                Text(
                    text = "${strings.beaufortScale}: $beaufortText",
                    fontSize = 12.sp,
                    color = Color(0xFFECEFF1),
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun AtmosphereDetailsCard(
    day: DailyForecastDay,
    strings: AppStrings,
    language: AppLanguage
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1E33)),
        border = BorderStroke(1.dp, Color(0xFFFFD54F).copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Thermostat,
                    contentDescription = strings.weather,
                    tint = Color(0xFFFFD54F),
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.weather.uppercase(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFFD54F),
                    letterSpacing = 1.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.temperature,
                        fontSize = 12.sp,
                        color = Color(0xFF90CAF9)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${day.tempMaxC.toInt()}°C / ${day.tempMinC.toInt()}°C",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.rain,
                        fontSize = 12.sp,
                        color = Color(0xFF90CAF9)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${day.precipitationProbabilityPercent}% (${String.format(Locale.US, "%.1f", day.precipitationSumMm)} мм)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (day.precipitationProbabilityPercent > 50) Color(0xFF81D4FA) else Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun HourlyForecastRibbon(
    hourlyPoints: List<HourlyForecastPoint>,
    strings: AppStrings,
    windUnit: String,
    language: AppLanguage
) {
    var isDetailedTableOpen by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1E33)),
        border = BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = strings.hourlyTimeline,
                        tint = Color(0xFF00E5FF),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (language) {
                            AppLanguage.RUSSIAN -> "ПОЧАСОВОЙ ГРАФИК ВОЛН И ПОГОДЫ (24 ЧАСА)"
                            AppLanguage.ENGLISH -> "24-HOUR HOURLY WAVES & WEATHER"
                            AppLanguage.GEORGIAN -> "24-საათიანი ტალღების და ამინდის გრაფიკი"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF00E5FF),
                        letterSpacing = 0.5.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF00E5FF).copy(alpha = 0.15f),
                    modifier = Modifier.clickable { isDetailedTableOpen = !isDetailedTableOpen }
                ) {
                    Text(
                        text = if (isDetailedTableOpen) "Свернуть" else "Таблица 24ч",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00E5FF),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Horizontal Ribbon
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(hourlyPoints.size) { idx ->
                    val point = hourlyPoints[idx]
                    val speedConverted = when (windUnit) {
                        "m/s" -> point.windSpeedKmH / 3.6
                        "knots" -> point.windSpeedKmH / 1.852
                        else -> point.windSpeedKmH
                    }
                    val gustsConverted = point.windGustsKmH?.let {
                        when (windUnit) {
                            "m/s" -> it / 3.6
                            "knots" -> it / 1.852
                            else -> it
                        }
                    }

                    val waveH = point.waveHeightMeters
                    val waveColor = when {
                        waveH >= 1.5 -> Color(0xFFFF5252)
                        waveH >= 1.0 -> Color(0xFFFF9800)
                        waveH >= 0.6 -> Color(0xFFFFD54F)
                        else -> Color(0xFF00E5FF)
                    }

                    Surface(
                        modifier = Modifier.width(90.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.04f),
                        border = BorderStroke(1.dp, waveColor.copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = point.timeLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF90CAF9)
                            )

                            // Weather code & Temp
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${point.temperatureC.toInt()}°",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            // Wave Badge (Exact meters)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(waveColor.copy(alpha = 0.18f))
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Navigation,
                                        contentDescription = "Wave Dir",
                                        tint = waveColor,
                                        modifier = Modifier
                                            .size(9.dp)
                                            .rotate(point.waveDirectionDegrees.toFloat())
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = String.format(Locale.US, "%.2fм", waveH),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        color = waveColor
                                    )
                                }
                            }

                            // Wave Period
                            point.wavePeriodSeconds?.let { period ->
                                Text(
                                    text = String.format(Locale.US, "Т: %.1fс", period),
                                    fontSize = 9.sp,
                                    color = Color(0xFFB0BEC5)
                                )
                            }

                            // Wind speed & gusts
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Navigation,
                                    contentDescription = "Wind Dir",
                                    tint = Color(0xFF64B5F6),
                                    modifier = Modifier
                                        .size(10.dp)
                                        .rotate(point.windDirectionDegrees.toFloat())
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = String.format(Locale.US, "%.0f", speedConverted),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFBBDEFB)
                                )
                                if (gustsConverted != null) {
                                    Text(
                                        text = " (${gustsConverted.toInt()})",
                                        fontSize = 8.sp,
                                        color = Color(0xFFFFAB91)
                                    )
                                }
                            }

                            // Rain %
                            if (point.precipitationProbabilityPercent > 15 || point.precipitationMm > 0) {
                                Text(
                                    text = "🌧️${point.precipitationProbabilityPercent}%",
                                    fontSize = 9.sp,
                                    color = Color(0xFF4FC3F7)
                                )
                            }
                        }
                    }
                }
            }

            // Expanded Full 24h Table
            if (isDetailedTableOpen) {
                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                Text(
                    text = "ПОЛНАЯ ТАБЛИЦА ПО ЧАСАМ:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF90CAF9)
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    hourlyPoints.forEach { pt ->
                        val speedConverted = when (windUnit) {
                            "m/s" -> pt.windSpeedKmH / 3.6
                            "knots" -> pt.windSpeedKmH / 1.852
                            else -> pt.windSpeedKmH
                        }
                        val waveColor = when {
                            pt.waveHeightMeters >= 1.5 -> Color(0xFFFF5252)
                            pt.waveHeightMeters >= 1.0 -> Color(0xFFFF9800)
                            pt.waveHeightMeters >= 0.6 -> Color(0xFFFFD54F)
                            else -> Color(0xFF00E5FF)
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White.copy(alpha = 0.03f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = pt.timeLabel,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF90CAF9),
                                    modifier = Modifier.width(42.dp)
                                )

                                Text(
                                    text = "${pt.temperatureC.toInt()}°C",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.width(36.dp)
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.width(85.dp)
                                ) {
                                    Text(text = "🌊", fontSize = 10.sp)
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = String.format(Locale.US, "%.2f м", pt.waveHeightMeters),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black,
                                        color = waveColor
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.width(85.dp)
                                ) {
                                    Text(text = "💨", fontSize = 10.sp)
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = String.format(Locale.US, "%.1f %s", speedConverted, windUnit),
                                        fontSize = 11.sp,
                                        color = Color(0xFFBBDEFB)
                                    )
                                }

                                Text(
                                    text = if (pt.precipitationProbabilityPercent > 0) "🌧️${pt.precipitationProbabilityPercent}%" else "☀️ 0%",
                                    fontSize = 10.sp,
                                    color = if (pt.precipitationProbabilityPercent > 30) Color(0xFF81D4FA) else Color(0xFFB0BEC5)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MaritimeSafetyCard(
    waveHeight: Double,
    windSpeedKmH: Double,
    strings: AppStrings,
    language: AppLanguage
) {
    val safety = AppLocale.evaluateSafety(waveHeight, windSpeedKmH, language)
    val safetyColor = when (safety.safetyLevel) {
        SafetyLevel.EXCELLENT -> Color(0xFF00E676)
        SafetyLevel.GOOD -> Color(0xFF66BB6A)
        SafetyLevel.MODERATE -> Color(0xFFFFB300)
        SafetyLevel.DANGEROUS -> Color(0xFFFF7043)
        SafetyLevel.STORM_WARNING -> Color(0xFFFF1744)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0E1E33)),
        border = BorderStroke(1.dp, safetyColor.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = strings.maritimeSafety,
                        tint = safetyColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.maritimeSafety.uppercase(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = safetyColor,
                        letterSpacing = 1.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = safetyColor.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = safety.ratingTitle,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = safetyColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = "• ${safety.boatRecommendationRu}",
                fontSize = 12.sp,
                color = Color(0xFFECEFF1)
            )

            Text(
                text = "• ${safety.shoreFishingRu}",
                fontSize = 12.sp,
                color = Color(0xFFB0BEC5)
            )

            Text(
                text = safety.detailedAdviceRu,
                fontSize = 12.sp,
                color = Color(0xFF90A4AE)
            )
        }
    }
}

@Composable
private fun TenDayForecastAlertOverviewCard(
    dailyList: List<DailyForecastDay>,
    highWaveDays: List<DailyForecastDay>,
    rainyDays: List<DailyForecastDay>,
    threshold: Float,
    currentLanguage: AppLanguage
) {
    // 10-day Wave & Storm Metrics
    val maxWaveDay = dailyList.maxByOrNull { it.waveHeightMaxMeters ?: 0.0 }
    val maxWaveHeight = maxWaveDay?.waveHeightMaxMeters ?: 0.2
    val minWaveDay = dailyList.minByOrNull { it.waveHeightMaxMeters ?: 0.0 }
    val minWaveHeight = minWaveDay?.waveHeightMaxMeters ?: 0.1
    val avgWaveHeight = if (dailyList.isNotEmpty()) {
        dailyList.map { it.waveHeightMaxMeters ?: 0.2 }.average()
    } else 0.2

    val totalRainMm = dailyList.sumOf { it.precipitationSumMm }
    val maxWindSpeed = dailyList.maxOfOrNull { it.windSpeedMaxKmH } ?: 15.0

    val tomorrowDay = dailyList.getOrNull(1)
    val isTomorrowDownpour = tomorrowDay?.let { isHeavyRainOrDownpour(it) } == true

    val isRoughSea = highWaveDays.isNotEmpty()
    val bannerBorderColor = if (isTomorrowDownpour) Color(0xFFFF3333) else if (isRoughSea || rainyDays.isNotEmpty()) Color(0xFFFFB300).copy(alpha = 0.6f) else Color(0xFF00E5FF).copy(alpha = 0.4f)
    val bannerBgColor = if (isTomorrowDownpour) Color(0xFF330E0E) else if (isRoughSea) Color(0xFF261814) else Color(0xFF0E2238)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bannerBgColor),
        border = BorderStroke(if (isTomorrowDownpour) 1.5.dp else 1.dp, bannerBorderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // High-priority red downpour alert if tomorrow has heavy rain / downpour
            if (isTomorrowDownpour && tomorrowDay != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF5A1010),
                    border = BorderStroke(1.5.dp, Color(0xFFFF3333))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🚨", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "ЗАВТРА ОЖИДАЕТСЯ СИЛЬНЫЙ ЛИВЕНЬ!",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFFF5252)
                            )
                            Text(
                                text = "Осадки: ~${String.format(Locale.US, "%.1f", tomorrowDay.precipitationSumMm)} мм (вероятность ${tomorrowDay.precipitationProbabilityPercent}%). Будьте предельно осторожны!",
                                fontSize = 10.5.sp,
                                color = Color(0xFFFFCDD2)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isRoughSea) Icons.Default.WarningAmber else Icons.Default.Waves,
                    contentDescription = "Overview",
                    tint = if (isRoughSea) Color(0xFFFFB300) else Color(0xFF00E5FF),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when (currentLanguage) {
                        AppLanguage.RUSSIAN -> "СВОДКА ВОЛНЕНИЯ И ШТОРМОВ НА 10 ДНЕЙ"
                        AppLanguage.ENGLISH -> "10-DAY WAVES & STORM SUMMARY"
                        AppLanguage.GEORGIAN -> "10 დღიანი ტალღებისა და შტორმის შეჯამება"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = if (isRoughSea) Color(0xFFFFD54F) else Color(0xFF00E5FF)
                )
            }

            // Sea status banner underneath the title
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = if (isRoughSea) Color(0xFFFF5252).copy(alpha = 0.18f) else Color(0xFF00E676).copy(alpha = 0.15f),
                border = BorderStroke(1.dp, if (isRoughSea) Color(0xFFFF5252).copy(alpha = 0.4f) else Color(0xFF00E676).copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isRoughSea) "⚠️" else "🌊",
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isRoughSea) {
                            when (currentLanguage) {
                                AppLanguage.RUSSIAN -> "Волнение! Ожидается неспокойное море в отдельные дни"
                                AppLanguage.ENGLISH -> "Rough Sea! Higher waves expected on certain days"
                                AppLanguage.GEORGIAN -> "ღელვა! მოსალოდნელია არასტაბილური ზღვა"
                            }
                        } else {
                            when (currentLanguage) {
                                AppLanguage.RUSSIAN -> "Море спокойное — благоприятный период для навигации"
                                AppLanguage.ENGLISH -> "Sea is calm — favorable navigation conditions"
                                AppLanguage.GEORGIAN -> "ზღვა მშვიდია — ხელსაყრელი პერიოდი ნავიგაციისთვის"
                            }
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isRoughSea) Color(0xFFFF8A80) else Color(0xFF69F0AE)
                    )
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

            // 1. Wave Status Summary (Always explicitly shown!)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "🌊 Пик волн: ${String.format(Locale.US, "%.2f м", maxWaveHeight)} (${maxWaveDay?.dayLabelRu ?: "—"})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (maxWaveHeight >= threshold) Color(0xFFFF8A80) else Color(0xFF80D8FF)
                    )
                    Text(
                        text = "Ср. волна: ${String.format(Locale.US, "%.2f м", avgWaveHeight)}",
                        fontSize = 11.sp,
                        color = Color(0xFF90CAF9)
                    )
                }

                if (highWaveDays.isNotEmpty()) {
                    val dayNames = highWaveDays.joinToString(", ") { "${it.dayLabelRu} (${String.format(Locale.US, "%.1fм", it.waveHeightMaxMeters ?: 0.0)})" }
                    Text(
                        text = "⚠️ Повышенные волны (≥ ${threshold}м): $dayNames",
                        fontSize = 11.sp,
                        color = Color(0xFFFFAB91),
                        fontWeight = FontWeight.Medium
                    )
                } else {
                    Text(
                        text = "✅ Все 10 дней волнение моря в норме (менее ${threshold}м). Спокойные окна: ${minWaveDay?.dayLabelRu} (${String.format(Locale.US, "%.2fм", minWaveHeight)}).",
                        fontSize = 11.sp,
                        color = Color(0xFFB9F6CA)
                    )
                }
            }

            // 2. Storm and Precipitation Summary
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                if (rainyDays.isNotEmpty()) {
                    val dayNames = rainyDays.joinToString(", ") { it.dayLabelRu }
                    Text(
                        text = "🌧️ Дожди/осадки: $dayNames (всего ~${String.format(Locale.US, "%.1f", totalRainMm)} мм)",
                        fontSize = 11.sp,
                        color = Color(0xFF81D4FA)
                    )
                } else {
                    Text(
                        text = "☀️ Осадков на 10 дней практически не ожидается (сухая погода).",
                        fontSize = 11.sp,
                        color = Color(0xFFECEFF1)
                    )
                }

                Text(
                    text = "💨 Макс. скорость ветра: ${maxWindSpeed.toInt()} км/ч",
                    fontSize = 11.sp,
                    color = Color(0xFFB0BEC5)
                )
            }
        }
    }
}

// =============================================================================
// 🎣 FISHING INTELLIGENCE CARD FOR SELECTED DAY (SEA VS RIVER)
// =============================================================================

private enum class FishingBiomeTab {
    SEA,
    RIVER
}

@Composable
private fun DayFishingIntelligenceCard(
    day: DailyForecastDay,
    report: SeaConditionReport,
    currentLanguage: AppLanguage
) {
    var selectedTab by remember { mutableStateOf(FishingBiomeTab.SEA) }
    val dayPlan = remember(day) {
        FishingForecastEngine.calculate10DayFishingPlans(listOf(day), currentLanguage).firstOrNull()
    }

    val waveHeight = day.waveHeightMaxMeters ?: 0.3
    val windSpeed = day.windSpeedMaxKmH
    val tempC = day.tempAvgC

    val isHighWave = waveHeight >= 1.0
    val isStormy = waveHeight >= 1.8 || windSpeed >= 40.0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("day_fishing_intelligence_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0A182B)),
        border = BorderStroke(1.5.dp, Color(0xFF00E5FF).copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header: Title & Day Label
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🎣", fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = when (currentLanguage) {
                                AppLanguage.RUSSIAN -> "ПРОГНОЗ КЛЁВА И СНАСТИ"
                                AppLanguage.ENGLISH -> "FISHING & TACKLE GUIDE"
                                AppLanguage.GEORGIAN -> "თევზაობისა და აღჭურვილობის გიდი"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF00E5FF),
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "${day.dayLabelRu} (${day.dateIso.substring(5)}) • ${String.format(Locale.US, "%.1fм волна, %d°C", waveHeight, tempC.toInt())}",
                            fontSize = 10.sp,
                            color = Color(0xFF90CAF9)
                        )
                    }
                }

                // Overall Bite Score Badge
                val overallScore = dayPlan?.biteScore ?: 80
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when {
                        overallScore >= 80 -> Color(0xFF00E676).copy(alpha = 0.2f)
                        overallScore >= 60 -> Color(0xFFFFD54F).copy(alpha = 0.2f)
                        else -> Color(0xFFFF5252).copy(alpha = 0.2f)
                    },
                    border = BorderStroke(
                        1.dp,
                        when {
                            overallScore >= 80 -> Color(0xFF00E676)
                            overallScore >= 60 -> Color(0xFFFFD54F)
                            else -> Color(0xFFFF5252)
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Клёв: $overallScore%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = when {
                                overallScore >= 80 -> Color(0xFF69F0AE)
                                overallScore >= 60 -> Color(0xFFFFE082)
                                else -> Color(0xFFFF8A80)
                            }
                        )
                    }
                }
            }

            // Expert Advice: Where is it better to fish today (Sea vs River)?
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isHighWave) Color(0xFF261A14) else Color(0xFF072138),
                border = BorderStroke(1.dp, if (isHighWave) Color(0xFFFF9100).copy(alpha = 0.5f) else Color(0xFF00E5FF).copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = if (isHighWave) "💡 СОВЕТ ЭКСПЕРТА: ВЫБОР ВОДОЁМА" else "✨ ВЫБОР ВОДОЁМА НА ЭТОТ ДЕНЬ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isHighWave) Color(0xFFFFD54F) else Color(0xFF80D8FF))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = when {
                            isStormy -> "🌊 На море шторм (волна ${String.format(Locale.US, "%.1f", waveHeight)}м, ветер ${windSpeed.toInt()} км/ч)! Выход в море и ловля с пирсов СТРОГО ЗАПРЕЩЕНЫ. 🏞️ РЕКОМЕНДАЦИЯ: Отправляйтесь на защищённые горные реки, озёра или заливы — там отличная активность форели, щуки, окуня и карпа!"
                            isHighWave -> "🌊 На море повышенное волнение (${String.format(Locale.US, "%.1f", waveHeight)}м). Лодка опасна. С берега можно ловить кефаль и горбыля. 🏞️ ЛУЧШИЙ ВЫБОР: Пресноводная рыбалка на реках и прудах (щука, судак, голавль)."
                            waveHeight < 0.5 -> "☀️ ИДЕАЛЬНЫЙ ШТИЛЬ (${String.format(Locale.US, "%.1f", waveHeight)}м)! Превосходные условия для морской рыбалки с лодки/катера и с пирсов (ставрида, сарган, кефаль, барабулька). На реках клёв также отличный!"
                            else -> "🎣 Море с лёгкой зыбью (${String.format(Locale.US, "%.1f", waveHeight)}м) — отличная активность морского карася (ласкиря) и кефали. На реках стабильный клёв хищника и мирной рыбы."
                        },
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.9f),
                        lineHeight = 15.sp
                    )
                }
            }

            // TAB SELECTOR: Sea Fish vs River Fish
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF06111E))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Sea Tab
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable { selectedTab = FishingBiomeTab.SEA },
                    shape = RoundedCornerShape(9.dp),
                    color = if (selectedTab == FishingBiomeTab.SEA) Color(0xFF00E5FF) else Color.Transparent
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🌊", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Морская рыба",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = if (selectedTab == FishingBiomeTab.SEA) Color(0xFF0A1628) else Color.White
                        )
                    }
                }

                // River Tab
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable { selectedTab = FishingBiomeTab.RIVER },
                    shape = RoundedCornerShape(9.dp),
                    color = if (selectedTab == FishingBiomeTab.RIVER) Color(0xFF00E676) else Color.Transparent
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🏞️", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Речная рыба",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = if (selectedTab == FishingBiomeTab.RIVER) Color(0xFF0A1628) else Color.White
                        )
                    }
                }
            }

            // CONTENT BASED ON SELECTED TAB
            if (selectedTab == FishingBiomeTab.SEA) {
                // Sea Section
                val marineList = dayPlan?.recommendedFish ?: emptyList()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🐟 АКТИВНЫЕ ВИДЫ ДЛЯ МОРЯ В ЭТУ ПОГОДУ:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF80D8FF),
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Индекс моря: ${dayPlan?.marineBiteScore ?: 80}%",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00E5FF)
                        )
                    }

                    if (marineList.isNotEmpty()) {
                        marineList.forEach { target ->
                            MarineFishTargetDetailCard(target = target, currentLanguage = currentLanguage)
                        }
                    } else {
                        Text(
                            text = "При текущих волнах активность морской рыбы снижена.",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            } else {
                // River & Lakes Section
                val freshList = dayPlan?.recommendedFreshwaterFish ?: emptyList()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🏞️ АКТИВНЫЕ РЕЧНЫЕ И ОЗЁРНЫЕ ВИДЫ:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF69F0AE),
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = "Индекс рек: ${dayPlan?.freshwaterBiteScore ?: 82}%",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00E676)
                        )
                    }

                    if (freshList.isNotEmpty()) {
                        freshList.forEach { target ->
                            FreshwaterFishTargetDetailCard(target = target, currentLanguage = currentLanguage)
                        }
                    } else {
                        Text(
                            text = "Данные по речной рыбе обновляются.",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MarineFishTargetDetailCard(
    target: RecommendedFishTarget,
    currentLanguage: AppLanguage
) {
    val fish = target.fish
    var isExpanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF05101D),
        border = BorderStroke(1.dp, Color(0xFF162D4A)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { isExpanded = !isExpanded }
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Text(text = fish.iconEmoji, fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = fish.getName(currentLanguage),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = "${fish.latinName} • ${fish.depthRu}",
                            fontSize = 10.sp,
                            color = Color(0xFF90CAF9)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF00E5FF).copy(alpha = 0.18f)
                ) {
                    Text(
                        text = "Активность: ${target.priorityScore}%",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00E5FF),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tackle & Rod info
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(text = "🎣 Снасти: ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFD54F))
                Text(text = target.getRecommendedRod(currentLanguage), fontSize = 11.sp, color = Color.White)
            }

            Spacer(modifier = Modifier.height(3.dp))

            // Baits info (На что ловить)
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(text = "🪱 На что ловить: ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF69F0AE))
                Text(text = target.getBestBaits(currentLanguage), fontSize = 11.sp, color = Color.White)
            }

            if (isExpanded) {
                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                Spacer(modifier = Modifier.height(6.dp))

                // Rig details
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(text = "⚙️ Оснастка: ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF80D8FF))
                    Text(text = target.getTackleAndRig(currentLanguage), fontSize = 10.sp, color = Color(0xFFECEFF1))
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Best hours
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(text = "⏰ Лучшее время: ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFAB91))
                    Text(text = target.getBestHours(currentLanguage), fontSize = 10.sp, color = Color(0xFFECEFF1))
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Tactical tip
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(text = "💡 Совет: ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFE082))
                    Text(text = target.getTacticalTip(currentLanguage), fontSize = 10.sp, color = Color(0xFFFFF9C4))
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = if (isExpanded) "Свернуть ▲" else "Подробнее о снастях и проводке ▼",
                    fontSize = 9.sp,
                    color = Color(0xFF00E5FF).copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun FreshwaterFishTargetDetailCard(
    target: RecommendedFreshwaterTarget,
    currentLanguage: AppLanguage
) {
    val fish = target.fish
    var isExpanded by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF051214),
        border = BorderStroke(1.dp, Color(0xFF14382A)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { isExpanded = !isExpanded }
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Text(text = fish.iconEmoji, fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = when (currentLanguage) {
                                AppLanguage.RUSSIAN -> fish.nameRu
                                AppLanguage.ENGLISH -> fish.nameEn
                                AppLanguage.GEORGIAN -> fish.nameKa
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                        Text(
                            text = "${fish.latinName} • ${target.waterTypeLabelRu}",
                            fontSize = 10.sp,
                            color = Color(0xFFA7FFEB)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF00E676).copy(alpha = 0.18f)
                ) {
                    Text(
                        text = "Активность: ${target.priorityScore}%",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00E676),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tackle & Rod info
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(text = "🎣 Снасти: ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFD54F))
                Text(text = target.getRecommendedRod(currentLanguage), fontSize = 11.sp, color = Color.White)
            }

            Spacer(modifier = Modifier.height(3.dp))

            // Baits info (На что ловить)
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(text = "🪱 На что ловить: ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF69F0AE))
                Text(text = target.getBestBaits(currentLanguage), fontSize = 11.sp, color = Color.White)
            }

            if (isExpanded) {
                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                Spacer(modifier = Modifier.height(6.dp))

                // Rig details
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(text = "⚙️ Оснастка: ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF80D8FF))
                    Text(text = target.getTackleAndRig(currentLanguage), fontSize = 10.sp, color = Color(0xFFECEFF1))
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Best hours
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(text = "⏰ Лучшее время: ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFAB91))
                    Text(text = target.getBestHours(currentLanguage), fontSize = 10.sp, color = Color(0xFFECEFF1))
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Tactical tip
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(text = "💡 Совет: ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFE082))
                    Text(text = target.getTacticalTip(currentLanguage), fontSize = 10.sp, color = Color(0xFFFFF9C4))
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = if (isExpanded) "Свернуть ▲" else "Подробнее о снастях и проводке ▼",
                    fontSize = 9.sp,
                    color = Color(0xFF00E676).copy(alpha = 0.8f)
                )
            }
        }
    }
}

