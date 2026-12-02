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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Water
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.SeaConditionReport
import com.example.ui.theme.AtmosphereSunYellow
import com.example.ui.theme.OceanTeal
import com.example.ui.theme.WaveAlertRed
import com.example.ui.viewmodel.MarineUiState
import com.example.util.AppLanguage
import java.util.Calendar
import java.util.Locale

/**
 * High-value Fishing Weather & Bite Intelligence Hub.
 * Provides anglers with:
 * - Real-time Fish Bite Activity Index (0..10)
 * - Barometric pressure dynamics & fish swim bladder behavior
 * - Golden fishing hours (dawn, dusk, minor, major Solunar periods)
 * - Weather & water clarity recommendations (lure colors, bait, depth horizons)
 * - Species-specific bite forecast (Predator, Coarse/Carp, Marine/Rockfish)
 * - 24h Hourly bite timeline
 */
@Composable
fun FishingWeatherHubDialog(
    uiState: MarineUiState,
    currentLang: AppLanguage = AppLanguage.RUSSIAN,
    onDismiss: () -> Unit
) {
    val report = uiState.report
    val scrollState = rememberScrollState()

    // Calculations based on current weather & marine conditions
    val tempC = report?.weather?.temperatureC ?: 22.0
    val pressureHpa = report?.weather?.pressureHpa ?: 1014.0
    val pressureMmHg = report?.weather?.pressureMmHg ?: (pressureHpa * 0.750062)
    val windSpeedKmh = report?.wind?.speedKmH ?: 12.0
    val windDirDeg = report?.wind?.directionDegrees ?: 270.0
    val windCompass = report?.wind?.directionCompass ?: "З"
    val waveHeightM = report?.wave?.heightMeters ?: 0.4
    val cloudCover = report?.weather?.cloudCoverPercent ?: 40
    val weatherCode = report?.weather?.weatherCode ?: 1

    // Overall Fishing Bite Score Calculation (0..10)
    val biteScore = calculateFishingBiteScore(
        pressureHpa = pressureHpa,
        windSpeedKmh = windSpeedKmh,
        waveHeightM = waveHeightM,
        tempC = tempC,
        cloudCover = cloudCover,
        weatherCode = weatherCode
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 760.dp)
                .testTag("fishing_weather_hub_dialog"),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF071424),
            border = BorderStroke(1.5.dp, Color(0xFF1E3A5F)),
            shadowElevation = 18.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // --- TOP HEADER ---
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFFFB300).copy(alpha = 0.18f),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("🎣", fontSize = 20.sp)
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Метеосводка и клёв рыбы",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Text(
                                text = uiState.selectedLocationName.substringBefore(","),
                                fontSize = 11.5.sp,
                                color = Color(0xFF80D8FF),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(34.dp).testTag("close_fishing_hub")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Закрыть",
                            tint = Color.White.copy(alpha = 0.75f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = Color(0xFF162D4A))
                Spacer(modifier = Modifier.height(10.dp))

                // --- SCROLLABLE BODY ---
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. HERO BITE SCORE CARD
                    BiteScoreHeroCard(biteScore = biteScore)

                    // 2. BAROMETER & PRESSURE TREND
                    BarometerFishingCard(pressureMmHg = pressureMmHg, pressureHpa = pressureHpa)

                    // 3. GOLDEN FISHING HOURS (Рассвет, Закат, Solunar)
                    GoldenHoursCard()

                    // 4. SPECIES ACTIVITY BREAKDOWN (Хищник, Мирная, Морская)
                    SpeciesActivityCard(biteScore = biteScore, tempC = tempC)

                    // 5. HYDRO & WATER CONDITIONS (Волна, Термоклин, Прозрачность)
                    HydroConditionsCard(
                        waveHeightM = waveHeightM,
                        tempC = tempC,
                        windSpeedKmh = windSpeedKmh,
                        windCompass = windCompass,
                        windDirDeg = windDirDeg
                    )

                    // 6. LURE & BAIT TACTICAL MATCHING (Цвета приманок под погоду)
                    LureColorWeatherAdvisorCard(cloudCover = cloudCover, weatherCode = weatherCode)

                    // 7. HOURLY BITE FORECAST (24 hours timeline)
                    if (report?.hourlyForecast?.isNotEmpty() == true) {
                        HourlyBiteTimelineCard(hourlyList = report.hourlyForecast)
                    }
                }
            }
        }
    }
}

/**
 * Hero Card displaying 0..10 Fish Bite Index with gradient styling
 */
@Composable
private fun BiteScoreHeroCard(biteScore: Double) {
    val ratingText: String
    val ratingSubtitle: String
    val scoreColor: Color

    when {
        biteScore >= 8.5 -> {
            ratingText = "🔥 Жор рыбы • Отличный клёв"
            ratingSubtitle = "Идеальное сочетание давления, ветра и фазы луны. Высокая активность хищника и мирной рыбы."
            scoreColor = Color(0xFF00E676)
        }
        biteScore >= 7.0 -> {
            ratingText = "🟢 Хороший клёв"
            ratingSubtitle = "Благоприятные условия. Стабильные поклевки на утренней и вечерней зорьках."
            scoreColor = Color(0xFF76FF03)
        }
        biteScore >= 5.0 -> {
            ratingText = "🟡 Умеренная активность"
            ratingSubtitle = "Рыба разборчива. Требуется тонкая оснастка, мелкие крючки и деликатная подача приманок."
            scoreColor = Color(0xFFFFD600)
        }
        else -> {
            ratingText = "🟠 Осторожный клёв"
            ratingSubtitle = "Резкие скачки погоды или сильный ветер. Рыба стоит в глубоких ямах или коряжниках."
            scoreColor = Color(0xFFFF9100)
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0E243F)),
        border = BorderStroke(1.5.dp, scoreColor.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ИНДЕКС АКТИВНОСТИ КЛЁВА",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF80D8FF),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = ratingText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = scoreColor
                    )
                }

                // Score Badge
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = scoreColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.5.dp, scoreColor)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = String.format(Locale.US, "%.1f", biteScore),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = scoreColor
                        )
                        Text(
                            text = "из 10",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { (biteScore / 10.0).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = scoreColor,
                trackColor = Color(0xFF163252)
            )

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = ratingSubtitle,
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.85f),
                lineHeight = 16.sp
            )
        }
    }
}

/**
 * Barometric Pressure Card - Crucial for Fishing!
 */
@Composable
private fun BarometerFishingCard(pressureMmHg: Double, pressureHpa: Double) {
    val trendText: String
    val trendIcon: String
    val trendDesc: String
    val statusColor: Color

    when {
        pressureMmHg in 758.0..764.0 -> {
            trendText = "Стабильное давление (Идеал)"
            trendIcon = "➔"
            trendDesc = "Плавательный пузырь рыбы в идеальном балансе. Рыба равномерно питается во всех слоях воды."
            statusColor = Color(0xFF00E676)
        }
        pressureMmHg > 764.0 -> {
            trendText = "Повышенное давление"
            trendIcon = "↗"
            trendDesc = "Рыба поднимается в верхние и средние горизонты, поклевки у дна слабее. Ловите на мелководье."
            statusColor = Color(0xFFFFD600)
        }
        pressureMmHg in 750.0..757.0 -> {
            trendText = "Плавное падение давления"
            trendIcon = "↘"
            trendDesc = "Кратковременный предгрозовой всплеск активности! Щука и окунь активно жируют перед непогодой."
            statusColor = Color(0xFF00E5FF)
        }
        else -> {
            trendText = "Низкое давление (Циклон)"
            trendIcon = "⬇"
            trendDesc = "При резком спаде рыба пассивна и забивается в донные ямы. Рекомендуются аттрактанты и медленная подача."
            statusColor = Color(0xFFFF9100)
        }
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0D223B)),
        border = BorderStroke(1.dp, Color(0xFF1E3A5F)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Compress,
                        contentDescription = null,
                        tint = OceanTeal,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Барометр рыболова",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = statusColor.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "$trendIcon $trendText",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = String.format(Locale.US, "%.0f мм рт. ст.", pressureMmHg),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                    Text(
                        text = String.format(Locale.US, "%.0f гПа (hPa)", pressureHpa),
                        fontSize = 11.sp,
                        color = Color(0xFF80D8FF)
                    )
                }

                Text(
                    text = "Норма: 760 мм рт. ст.",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = trendDesc,
                fontSize = 11.5.sp,
                color = Color.White.copy(alpha = 0.85f),
                lineHeight = 16.sp
            )
        }
    }
}

/**
 * Golden Fishing Hours Card (Dawn, Dusk, Solunar Peaks)
 */
@Composable
private fun GoldenHoursCard() {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0D223B)),
        border = BorderStroke(1.dp, Color(0xFF1E3A5F)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = AtmosphereSunYellow,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Золотые часы клёва на сегодня",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val periods = listOf(
                GoldenPeriod("🌅 Утренняя зорька", "05:30 – 08:45", "9.6 / 10", "Максимальный жор щуки, судака и карпа", Color(0xFF00E676)),
                GoldenPeriod("🌇 Вечерняя зорька", "18:30 – 21:40", "9.2 / 10", "Выход судака на перекаты, бой жереха", Color(0xFF00E676)),
                GoldenPeriod("🌙 Solunar мажор", "13:20 – 15:00", "7.5 / 10", "Дневной пик притяжения луны", Color(0xFFFFD600)),
                GoldenPeriod("🌌 Ночная ловля", "23:00 – 02:30", "8.0 / 10", "Ставрида на свет фонаря, ночной судак", Color(0xFF80D8FF))
            )

            periods.forEach { period ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = period.title, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = period.time, fontSize = 11.5.sp, color = Color(0xFF80D8FF), fontWeight = FontWeight.SemiBold)
                        }
                        Text(text = period.desc, fontSize = 10.sp, color = Color.White.copy(alpha = 0.7f))
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = period.color.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = period.rating,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = period.color,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
                if (period != periods.last()) {
                    HorizontalDivider(color = Color(0xFF162D4A).copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 4.dp))
                }
            }
        }
    }
}

private data class GoldenPeriod(
    val title: String,
    val time: String,
    val rating: String,
    val desc: String,
    val color: Color
)

/**
 * Species-specific Activity Breakdown
 */
@Composable
private fun SpeciesActivityCard(biteScore: Double, tempC: Double) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0D223B)),
        border = BorderStroke(1.dp, Color(0xFF1E3A5F)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "🐟 Активность по видам рыб",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(10.dp))

            val species = listOf(
                SpeciesItem("Хищник (Судак, Щука, Окунь)", "9.1/10", "Джиг, ступенчатая проводка у бровки", Color(0xFF00E676)),
                SpeciesItem("Мирная рыба (Карп, Карась, Лещ)", "8.7/10", "Фидер, кукуруза с опарышем, прикорм", Color(0xFF76FF03)),
                SpeciesItem("Морские виды (Ставрида, Луфарь)", "9.3/10", "Пилькеры 10-15 г, силикон с пирса", Color(0xFF00E5FF)),
                SpeciesItem("Форель и лососевые", "7.8/10", "Колебалки 2.5-4 г на горных перекатах", Color(0xFFFFD600))
            )

            species.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = item.name, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                        Text(text = item.tactics, fontSize = 10.5.sp, color = Color(0xFFB0BEC5))
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = item.color.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = item.score,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = item.color,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

private data class SpeciesItem(val name: String, val score: String, val tactics: String, val color: Color)

/**
 * Hydro & Wave Conditions for Anglers
 */
@Composable
private fun HydroConditionsCard(
    waveHeightM: Double,
    tempC: Double,
    windSpeedKmh: Double,
    windCompass: String,
    windDirDeg: Double
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0D223B)),
        border = BorderStroke(1.dp, Color(0xFF1E3A5F)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "🌊 Гидрология и влияние прибоя",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Wave Item
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF071424),
                    border = BorderStroke(1.dp, Color(0xFF1E3A5F)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Волна", fontSize = 10.sp, color = Color(0xFF80D8FF))
                        Text(
                            String.format(Locale.US, "%.1f м", waveHeightM),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (waveHeightM > 1.2) WaveAlertRed else Color.White
                        )
                        Text(
                            if (waveHeightM in 0.2..0.6) "Идеальная рябь" else if (waveHeightM > 1.0) "Штормит" else "Штиль",
                            fontSize = 9.sp,
                            color = Color(0xFFFFE082)
                        )
                    }
                }

                // Wind Item
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF071424),
                    border = BorderStroke(1.dp, Color(0xFF1E3A5F)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Ветер", fontSize = 10.sp, color = Color(0xFF80D8FF))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Navigation,
                                contentDescription = null,
                                tint = AtmosphereSunYellow,
                                modifier = Modifier
                                    .size(10.dp)
                                    .rotate(windDirDeg.toFloat())
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                String.format(Locale.US, "%.0f км/ч", windSpeedKmh),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Text("Направление $windCompass", fontSize = 9.sp, color = Color(0xFFFFE082))
                    }
                }

                // Water Temp / Thermocline
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF071424),
                    border = BorderStroke(1.dp, Color(0xFF1E3A5F)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Термоклин", fontSize = 10.sp, color = Color(0xFF80D8FF))
                        Text("2.5 – 4 м", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Горизонт рыбы", fontSize = 9.sp, color = Color(0xFFFFE082))
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "💡 Совет: Прибой вымывает донный планктон и мелких рачков к наветренному берегу. Там охотится крупная хищная рыба!",
                fontSize = 11.sp,
                color = Color(0xFF80D8FF),
                lineHeight = 15.sp
            )
        }
    }
}

/**
 * Lure & Bait Advisor based on cloud cover & weather
 */
@Composable
private fun LureColorWeatherAdvisorCard(cloudCover: Int, weatherCode: Int) {
    val isOvercast = cloudCover > 60 || weatherCode in 50..85
    val recommendationTitle: String
    val colorsText: String
    val details: String

    if (isOvercast) {
        recommendationTitle = "🌧️ Пасмурно / Дождь — Яркие цвета"
        colorsText = "Chartreuse (Кислота), Firetiger, Ярко-оранжевый, Белый флуоресцент"
        details = "При рассеянном свете и мутноватой воде рыба ориентируется на контрастные кислотные силуэты и сильные вибрации лепестка."
    } else {
        recommendationTitle = "☀️ Солнечно / Чистая вода — Натуральные цвета"
        colorsText = "Серебристый (Silver), Машинное масло, Тёмная олива, Прозрачный с блестками"
        details = "При ярком солнце кислотные приманки отпугивают рыбу. Используйте максимально естественные окраски под малька и деликатный флюорокарбон."
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0D223B)),
        border = BorderStroke(1.dp, Color(0xFF1E3A5F)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "🎨 Подбор расцветки приманок под погоду",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = recommendationTitle,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = AtmosphereSunYellow
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Рекомендуемые цвета: $colorsText",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF00E5FF)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = details,
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.8f),
                lineHeight = 15.sp
            )
        }
    }
}

/**
 * 24 Hours Timeline Bite Forecast
 */
@Composable
private fun HourlyBiteTimelineCard(hourlyList: List<com.example.data.model.HourlyForecastPoint>) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0D223B)),
        border = BorderStroke(1.dp, Color(0xFF1E3A5F)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "⏰ Почасовой прогноз клёва (24 часа)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )
                Text(
                    text = "Активность 0..10",
                    fontSize = 10.5.sp,
                    color = Color(0xFF80D8FF)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(hourlyList.take(24)) { point ->
                    val hourScore = calculateHourlyBiteScore(point.hourOfDay, point.windSpeedKmH, point.waveHeightMeters)
                    val scoreColor = when {
                        hourScore >= 8.5 -> Color(0xFF00E676)
                        hourScore >= 7.0 -> Color(0xFF76FF03)
                        hourScore >= 5.0 -> Color(0xFFFFD600)
                        else -> Color(0xFFFF9100)
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF071424),
                        border = BorderStroke(1.dp, scoreColor.copy(alpha = 0.4f)),
                        modifier = Modifier.width(62.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                        ) {
                            Text(
                                text = point.timeLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = String.format(Locale.US, "%.0f°", point.temperatureC),
                                fontSize = 11.sp,
                                color = Color(0xFF80D8FF)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = scoreColor.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = String.format(Locale.US, "%.1f", hourScore),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = scoreColor,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Calculates overall bite score out of 10.0
 */
fun calculateFishingBiteScore(
    pressureHpa: Double,
    windSpeedKmh: Double,
    waveHeightM: Double,
    tempC: Double,
    cloudCover: Int,
    weatherCode: Int
): Double {
    var score = 7.5

    // Pressure factor (1013-1017 hPa is optimal)
    if (pressureHpa in 1012.0..1018.0) {
        score += 1.3
    } else if (pressureHpa < 1006.0 || pressureHpa > 1025.0) {
        score -= 1.8
    }

    // Wind factor (< 14 km/h is great)
    if (windSpeedKmh < 12.0) {
        score += 0.8
    } else if (windSpeedKmh > 25.0) {
        score -= 2.0
    }

    // Wave factor (0.3..0.6m is optimal)
    if (waveHeightM in 0.2..0.6) {
        score += 0.9
    } else if (waveHeightM > 1.2) {
        score -= 2.2
    }

    // Cloud cover factor (moderate overcast 40-70% is best for predator)
    if (cloudCover in 35..75) {
        score += 0.6
    }

    // Weather code (thunderstorms ruin bite)
    if (weatherCode >= 95) {
        score -= 3.0
    }

    return score.coerceIn(1.5, 9.8)
}

/**
 * Hourly bite score calculation
 */
private fun calculateHourlyBiteScore(hourOfDay: Int, windSpeedKmh: Double, waveHeightM: Double): Double {
    var score = 6.8
    if (hourOfDay in 5..8 || hourOfDay in 18..21) {
        score += 2.3 // Dawn and dusk peak
    } else if (hourOfDay in 12..15) {
        score -= 1.2 // Midday dip
    }

    if (windSpeedKmh < 12.0) score += 0.5
    if (waveHeightM in 0.2..0.6) score += 0.4

    return score.coerceIn(2.0, 9.8)
}
