package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.ArrowOutward
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SouthEast
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Tsunami
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Water
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Thunderstorm
import com.example.data.model.DailyForecastDay
import com.example.data.model.AtmosphereCondition
import com.example.data.model.FishingSafetyInfo
import com.example.data.model.HourlyForecastPoint
import com.example.data.model.SafetyLevel
import com.example.data.model.SeaConditionReport
import com.example.data.model.WaveCondition
import com.example.data.model.WindCondition
import com.example.ui.theme.AtmosphereSunContainer
import com.example.ui.theme.AtmosphereSunYellow
import com.example.ui.theme.BrandNavyDark
import com.example.ui.theme.BrandNavyPrimary
import com.example.ui.theme.BrandOnSkyContainer
import com.example.ui.theme.BrandSkyContainer
import com.example.ui.theme.OceanTeal
import com.example.ui.theme.PolishLightBorder
import com.example.ui.theme.WaveAlertGreen
import com.example.ui.theme.WaveAlertOrange
import com.example.ui.theme.WaveAlertRed
import java.util.Locale

/**
 * Hero Marine & Weather Summary Card (Matching the Professional Polish Design Theme)
 */
@Composable
fun HeroMarineConditionCard(
    report: SeaConditionReport,
    windUnit: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hero_marine_card"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Top Row: Weather info + Update Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Weather icon & Temperature
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(AtmosphereSunContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (report.weather.weatherCode <= 2) Icons.Default.WbSunny else Icons.Default.WbCloudy,
                            contentDescription = null,
                            tint = AtmosphereSunYellow,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Column {
                        Text(
                            text = String.format(Locale.US, "%+.0f°C", report.weather.temperatureC),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = report.weather.weatherDescriptionRu,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Update Timestamp
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "ОБНОВЛЕНО",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = report.formattedUpdatedTime,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 2-Column Grid: Waves & Wind (The Professional Polish theme core component)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Waves Card
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    color = BrandSkyContainer.copy(alpha = 0.45f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BrandSkyContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Default.Waves,
                                contentDescription = null,
                                tint = BrandOnSkyContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "ВОЛНЫ",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black,
                                color = BrandOnSkyContainer.copy(alpha = 0.75f),
                                letterSpacing = 0.8.sp,
                                fontSize = 11.sp
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.1f", report.wave.heightMeters),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "метра",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.Navigation,
                                contentDescription = null,
                                tint = BrandNavyPrimary,
                                modifier = Modifier
                                    .size(12.dp)
                                    .rotate(report.wave.directionDegrees.toFloat())
                            )
                            Text(
                                text = "${report.wave.directionCompass} (${report.wave.directionDegrees.toInt()}°)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = BrandNavyPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }

                // 2. Wind Card
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    color = BrandSkyContainer.copy(alpha = 0.45f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BrandSkyContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Default.Air,
                                contentDescription = null,
                                tint = BrandOnSkyContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "ВЕТЕР",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black,
                                color = BrandOnSkyContainer.copy(alpha = 0.75f),
                                letterSpacing = 0.8.sp,
                                fontSize = 11.sp
                            )
                        }

                        val (speedVal, speedUnitLabel) = when (windUnit) {
                            "m/s" -> Pair(report.wind.speedMS, "м/с")
                            "knots" -> Pair(report.wind.speedKnots, "узл")
                            else -> Pair(report.wind.speedKmH, "км/ч")
                        }

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.0f", speedVal),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = speedUnitLabel,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.Navigation,
                                contentDescription = null,
                                tint = BrandNavyPrimary,
                                modifier = Modifier
                                    .size(12.dp)
                                    .rotate(report.wind.directionDegrees.toFloat())
                            )
                            Text(
                                text = "${report.wind.directionCompass} (${report.wind.directionDegrees.toInt()}°)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = BrandNavyPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WaveDetailsCard(
    wave: WaveCondition,
    thresholdMeters: Float,
    modifier: Modifier = Modifier
) {
    val isAlert = wave.heightMeters >= thresholdMeters

    val cardBorderColor by animateColorAsState(
        targetValue = if (isAlert) WaveAlertRed else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
        label = "wave_card_border"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("wave_details_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(if (isAlert) 1.5.dp else 1.dp, cardBorderColor)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(BrandSkyContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Tsunami,
                            contentDescription = "Волны",
                            tint = BrandNavyPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "ДЕТАЛИ ВОЛНЕНИЯ",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = BrandNavyPrimary,
                            letterSpacing = 1.sp,
                            fontSize = 11.sp
                        )
                        Text(
                            text = wave.seaStateBeaufort,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Alert Badge
                if (isAlert) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = WaveAlertRed.copy(alpha = 0.12f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, WaveAlertRed)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Warning,
                                contentDescription = null,
                                tint = WaveAlertRed,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "ШТОРМ > %.1f м".format(thresholdMeters),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = WaveAlertRed
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Wave Numbers Display
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Wave Height Display
                Column {
                    Text(
                        text = "Высота волны",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = String.format(Locale("ru"), "%.1f", wave.heightMeters),
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Black,
                            color = if (isAlert) WaveAlertRed else BrandNavyPrimary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "м",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                }

                // Direction Badge
                DirectionArrowBadge(
                    degrees = wave.directionDegrees,
                    compassRu = wave.directionCompass,
                    label = "Направление",
                    color = BrandNavyPrimary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(12.dp))

            // Additional Wave Specs Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                WaveSpecItem(
                    title = "Период волны",
                    value = wave.periodSeconds?.let { String.format(Locale("ru"), "%.1f с", it) } ?: "—"
                )
                WaveSpecItem(
                    title = "Ветровая волна",
                    value = wave.windWaveHeightMeters?.let { String.format(Locale("ru"), "%.1f м", it) } ?: "—"
                )
                WaveSpecItem(
                    title = "Зыбь (Swell)",
                    value = wave.swellWaveHeightMeters?.let { String.format(Locale("ru"), "%.1f м", it) } ?: "—"
                )
            }
        }
    }
}

@Composable
fun WindDetailsCard(
    wind: WindCondition,
    windUnit: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("wind_details_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(BrandSkyContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Air,
                            contentDescription = "Ветер",
                            tint = BrandNavyPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "ДЕТАЛИ ВЕТРА",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = BrandNavyPrimary,
                            letterSpacing = 1.sp,
                            fontSize = 11.sp
                        )
                        Text(
                            text = wind.beaufortScaleText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Wind Value
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Скорость ветра",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        val displayValue = when (windUnit) {
                            "m/s" -> wind.speedMS
                            "knots" -> wind.speedKnots
                            else -> wind.speedKmH
                        }
                        val unitLabel = when (windUnit) {
                            "m/s" -> "м/с"
                            "knots" -> "узл"
                            else -> "км/ч"
                        }
                        Text(
                            text = String.format(Locale("ru"), "%.1f", displayValue),
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = unitLabel,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                }

                // Direction Badge
                DirectionArrowBadge(
                    degrees = wind.directionDegrees,
                    compassRu = wind.directionCompass,
                    label = "Направление",
                    color = OceanTeal
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(12.dp))

            // Unit Conversions & Gusts
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                WaveSpecItem(
                    title = "Порывы ветра",
                    value = wind.gustsKmH?.let { String.format(Locale("ru"), "до %.1f км/ч", it) } ?: "—"
                )
                WaveSpecItem(
                    title = "Скорость в м/с",
                    value = String.format(Locale("ru"), "%.1f м/с", wind.speedMS)
                )
                WaveSpecItem(
                    title = "Узлы (knots)",
                    value = String.format(Locale("ru"), "%.1f узл", wind.speedKnots)
                )
            }
        }
    }
}

@Composable
fun AtmosphereCard(
    weather: AtmosphereCondition,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("atmosphere_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(AtmosphereSunContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (weather.weatherCode <= 2) Icons.Default.WbSunny else Icons.Default.WbCloudy,
                            contentDescription = "Погода",
                            tint = AtmosphereSunYellow,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "ПОГОДА И АТМОСФЕРА",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = BrandNavyPrimary,
                            letterSpacing = 1.sp,
                            fontSize = 11.sp
                        )
                        Text(
                            text = weather.weatherDescriptionRu,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Temp Display
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Температура воздуха",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = String.format(Locale("ru"), "%+.1f°C", weather.temperatureC),
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "Ощущается как",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = String.format(Locale("ru"), "%+.1f°C", weather.apparentTemperatureC),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(12.dp))

            // Weather specs: Precipitation, Humidity, Pressure
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                WaveSpecItem(
                    title = "Осадки",
                    value = String.format(Locale("ru"), "%.1f мм", weather.precipitationMm)
                )
                WaveSpecItem(
                    title = "Влажность",
                    value = "${weather.humidityPercent}%"
                )
                WaveSpecItem(
                    title = "Давление",
                    value = String.format(Locale("ru"), "%.0f мм рт.ст.", weather.pressureMmHg)
                )
            }
        }
    }
}

@Composable
fun FishingSafetyCard(
    safety: FishingSafetyInfo,
    modifier: Modifier = Modifier
) {
    val levelColor = when (safety.safetyLevel) {
        SafetyLevel.EXCELLENT -> WaveAlertGreen
        SafetyLevel.GOOD -> Color(0xFF0284C7)
        SafetyLevel.MODERATE -> WaveAlertOrange
        SafetyLevel.DANGEROUS -> WaveAlertRed
        SafetyLevel.STORM_WARNING -> Color(0xFFB91C1C)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("fishing_safety_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = levelColor.copy(alpha = 0.07f)
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, levelColor.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(levelColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Water,
                            contentDescription = "Безопасность",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "ИНДЕКС ВЫХОДА В МОРЕ",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 1.sp,
                        fontSize = 11.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = levelColor
                ) {
                    Text(
                        text = safety.ratingTitle,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "• ${safety.boatRecommendationRu}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "• ${safety.shoreFishingRu}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = safety.detailedAdviceRu,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
fun HourlyForecastStrip(
    forecast: List<HourlyForecastPoint>,
    modifier: Modifier = Modifier
) {
    if (forecast.isEmpty()) return

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hourly_forecast_strip"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "ПОЧАСОВОЙ ПРОГНОЗ ВОЛН И ВЕТРА (24 ЧАСА)",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Black,
                color = BrandNavyPrimary,
                letterSpacing = 1.sp,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                forecast.forEach { point ->
                    HourlyForecastItem(point)
                }
            }
        }
    }
}

@Composable
fun HourlyForecastItem(point: HourlyForecastPoint) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier.width(80.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = point.timeLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Wave height
            Text(
                text = String.format(Locale("ru"), "%.1f м", point.waveHeightMeters),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.ExtraBold,
                color = if (point.waveHeightMeters >= 1.0) WaveAlertOrange else BrandNavyPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Wind direction arrow
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .rotate(point.windDirectionDegrees.toFloat()),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Navigation,
                    contentDescription = null,
                    tint = OceanTeal,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Wind speed
            Text(
                text = String.format(Locale("ru"), "%.0f км/ч", point.windSpeedKmH),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Temperature
            Text(
                text = String.format(Locale("ru"), "%+.0f°", point.temperatureC),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun WaveSpecItem(
    title: String,
    value: String
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * 10-Day Marine & Weather Forecast Carousel and Detail Section (ECMWF Waves & Open-Meteo)
 */
@Composable
fun TenDayForecastSection(
    dailyForecast: List<DailyForecastDay>,
    selectedDayIndex: Int,
    onSelectDay: (Int) -> Unit,
    windUnit: String = "km/h",
    modifier: Modifier = Modifier
) {
    if (dailyForecast.isEmpty()) return

    val safeIndex = if (selectedDayIndex in dailyForecast.indices) selectedDayIndex else 0
    val selectedDay = dailyForecast[safeIndex]

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. Horizontal 10-Day Carousel Card ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ten_day_forecast_carousel_card"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.DateRange,
                            contentDescription = null,
                            tint = BrandNavyPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ПРОГНОЗ НА 10 ДНЕЙ",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = BrandNavyPrimary,
                            letterSpacing = 1.sp,
                            fontSize = 11.sp
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = BrandSkyContainer
                    ) {
                        Text(
                            text = "ECMWF WAVES",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = BrandOnSkyContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            fontSize = 10.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Horizontal scrollable strip of 10 compact cards
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    dailyForecast.forEachIndexed { index, day ->
                        val isSelected = index == safeIndex
                        CompactDailyForecastCard(
                            day = day,
                            isSelected = isSelected,
                            windUnit = windUnit,
                            onClick = { onSelectDay(index) }
                        )
                    }
                }
            }
        }

        // --- 2. Detailed View for the Selected Day ---
        SelectedDayDetailedForecastCard(
            day = selectedDay,
            windUnit = windUnit
        )
    }
}

@Composable
private fun CompactDailyForecastCard(
    day: DailyForecastDay,
    isSelected: Boolean,
    windUnit: String,
    onClick: () -> Unit
) {
    val containerColor = if (isSelected) {
        BrandNavyPrimary
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    }

    val contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
    val subContentColor = if (isSelected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant

    val formattedWind = formatWindValueByUnit(day.windSpeedMaxKmH, windUnit)

    Surface(
        modifier = Modifier
            .width(105.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("daily_card_${day.dayIndex}"),
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = androidx.compose.foundation.BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) OceanTeal else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        ),
        shadowElevation = if (isSelected) 4.dp else 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Day label (СЕГОДНЯ, ЗАВТРА, 22 АВГ, ПТ)
            Text(
                text = day.dayLabelRu,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Black,
                color = contentColor,
                maxLines = 1,
                fontSize = 11.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Weather Icon
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) Color.White.copy(alpha = 0.2f) else AtmosphereSunContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when {
                        day.weatherCode in 0..1 -> Icons.Default.WbSunny
                        day.weatherCode in 2..3 -> Icons.Default.WbCloudy
                        day.weatherCode in 51..67 || day.weatherCode in 80..82 -> Icons.Default.WaterDrop
                        day.weatherCode >= 95 -> Icons.Default.Thunderstorm
                        else -> Icons.Default.WbSunny
                    },
                    contentDescription = null,
                    tint = if (isSelected) Color.White else AtmosphereSunYellow,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Wave height
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "🌊 ",
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp
                )
                Text(
                    text = if (day.isWaterDataAvailable && day.waveHeightMaxMeters != null) {
                        String.format(Locale("ru"), "%.1f м", day.waveHeightMaxMeters)
                    } else {
                        "—"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Black,
                    color = if (isSelected) Color.White else if ((day.waveHeightMaxMeters ?: 0.0) >= 1.2) WaveAlertOrange else BrandNavyPrimary,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Wind speed
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "💨 ",
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 10.sp
                )
                Text(
                    text = formattedWind,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = subContentColor,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Temperature max
            Text(
                text = String.format(Locale("ru"), "%+.0f°", day.tempMaxC),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = contentColor
            )
        }
    }
}

@Composable
fun SelectedDayDetailedForecastCard(
    day: DailyForecastDay,
    windUnit: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("selected_day_detail_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, OceanTeal.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header with Full Date and Weather Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ДЕТАЛЬНЫЙ ПРОГНОЗ",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = OceanTeal,
                        letterSpacing = 1.sp,
                        fontSize = 10.sp
                    )
                    Text(
                        text = day.fullDateRu,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AtmosphereSunContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when {
                                day.weatherCode in 0..1 -> Icons.Default.WbSunny
                                day.weatherCode in 2..3 -> Icons.Default.WbCloudy
                                day.weatherCode in 51..67 || day.weatherCode in 80..82 -> Icons.Default.WaterDrop
                                day.weatherCode >= 95 -> Icons.Default.Thunderstorm
                                else -> Icons.Default.WbSunny
                            },
                            contentDescription = null,
                            tint = AtmosphereSunYellow,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = String.format(Locale("ru"), "%+.0f°C", day.tempMaxC),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = BrandNavyDark
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "🌤️ ${day.weatherDescriptionRu}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            Spacer(modifier = Modifier.height(16.dp))

            // Grid of Detailed Metrics
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Wave Details Row
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "🌊", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Морское волнение",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = if (day.isWaterDataAvailable && day.waveHeightMaxMeters != null) {
                                    String.format(Locale("ru"), "до %.1f м", day.waveHeightMaxMeters)
                                } else {
                                    "Нет данных"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Black,
                                color = if ((day.waveHeightMaxMeters ?: 0.0) >= 1.2) WaveAlertOrange else BrandNavyPrimary
                            )
                        }

                        if (day.isWaterDataAvailable && day.waveHeightMaxMeters != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                WaveSpecItem(
                                    title = "🧭 Направление волн",
                                    value = day.waveDirectionCompass?.let { "$it (${day.waveDirectionDegrees?.toInt() ?: 0}°)" } ?: "Нет данных"
                                )
                                WaveSpecItem(
                                    title = "⏱️ Период волны",
                                    value = day.wavePeriodSeconds?.let { String.format(Locale("ru"), "%.1f сек", it) } ?: "Нет данных"
                                )
                                WaveSpecItem(
                                    title = "📍 Румб",
                                    value = day.waveDirectionFullRu ?: "Нет данных"
                                )
                            }
                        }
                    }
                }

                // Wind Details Row
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = "💨", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Скорость и порывы ветра",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = formatWindValueByUnit(day.windSpeedMaxKmH, windUnit),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Black,
                                color = BrandNavyPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            WaveSpecItem(
                                title = "🧭 Направление ветра",
                                value = "${day.windDirectionCompass} (${day.windDirectionDegrees.toInt()}°)"
                            )
                            WaveSpecItem(
                                title = "💨 Средняя скорость",
                                value = formatWindValueByUnit(day.windSpeedAvgKmH, windUnit)
                            )
                            WaveSpecItem(
                                title = "📍 Румб",
                                value = day.windDirectionFullRu.substringBefore(" (")
                            )
                        }
                    }
                }

                // Temperature & Precipitation Row
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            WaveSpecItem(
                                title = "🌡️ Температура воздуха",
                                value = String.format(Locale("ru"), "%+.0f° ... %+.0f°C", day.tempMinC, day.tempMaxC)
                            )
                            WaveSpecItem(
                                title = "🌧️ Осадки",
                                value = if (day.precipitationSumMm > 0.0) {
                                    String.format(Locale("ru"), "%.1f мм (%d%%)", day.precipitationSumMm, day.precipitationProbabilityPercent)
                                } else {
                                    if (day.precipitationProbabilityPercent > 0) "${day.precipitationProbabilityPercent}% (без осадков)" else "0 мм (без осадков)"
                                }
                            )
                        }
                    }
                }
            }

            // Hourly breakdown for this specific day (if points exist)
            if (day.hourlyForecast.isNotEmpty()) {
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = "ПОЧАСОВОЙ ГРАФИК ДНЯ (${day.dayLabelRu.uppercase()})",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    color = BrandNavyPrimary,
                    letterSpacing = 1.sp,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    day.hourlyForecast.forEach { point ->
                        HourlyForecastItem(point)
                    }
                }
            }
        }
    }
}

fun formatWindValueByUnit(speedKmH: Double, unit: String): String {
    return when (unit) {
        "m/s" -> String.format(Locale("ru"), "%.1f м/с", speedKmH / 3.6)
        "knots" -> String.format(Locale("ru"), "%.1f уз", speedKmH / 1.852)
        else -> String.format(Locale("ru"), "%.0f км/ч", speedKmH)
    }
}

