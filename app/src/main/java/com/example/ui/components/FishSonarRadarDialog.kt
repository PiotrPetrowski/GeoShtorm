package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.PhonelinkRing
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.SetMeal
import androidx.compose.material.icons.filled.Water
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AtmosphereSunYellow
import com.example.ui.theme.OceanTeal
import com.example.util.FishingNavigationEngine
import com.example.util.MarineRoutingEngine
import java.util.Locale

@Composable
fun FishSonarRadarDialog(
    latitude: Double,
    longitude: Double,
    locationName: String,
    waveHeightMeters: Double,
    waveDirectionDegrees: Double,
    windSpeedKmH: Double,
    windDirectionDegrees: Double,
    waterTempC: Double = 21.5,
    pressureHpa: Double = 1014.0,
    onDismiss: () -> Unit,
    onBuildRouteToSpot: () -> Unit,
    onOpenSaveDialog: () -> Unit
) {
    val shoreResult = remember(latitude, longitude) {
        FishingNavigationEngine.calculateDistanceToCoast(latitude, longitude)
    }
    val depthMeters = remember(latitude, longitude, shoreResult.distanceMeters) {
        FishingNavigationEngine.estimateWaterDepth(latitude, longitude, shoreResult.distanceMeters)
    }
    val solunar = remember(pressureHpa, windSpeedKmH, waveHeightMeters) {
        FishingNavigationEngine.calculateSolunarActivity(
            pressureHpa = pressureHpa,
            windSpeedKmh = windSpeedKmH,
            waveHeightM = waveHeightMeters,
            airTempC = 23.0,
            waterTempC = waterTempC
        )
    }

    // Determine target fish based on depth & wave
    val activeFish = remember(depthMeters, waveHeightMeters) {
        when {
            depthMeters < 5.0 -> listOf(
                "Кефаль-лобан" to "Песчаное/галечное мелководье, кормится у берега",
                "Морской карась (Ласкирь)" to "Пирсы, камни, насадка: креветка, червь",
                "Черноморский бычок" to "Донная ловля, каменистое дно",
                "Барабулька (Султанка)" to "Песчаные отмели, донные снасти"
            )
            depthMeters < 25.0 -> listOf(
                "Черноморская ставрида" to "Пелагический хищник, самодур и микро-пилькеры",
                "Сарган" to "Поверхностный слой, блесны и бомбарда",
                "Морской окунь (Смарида)" to "Средние глубины, силикон и креветка",
                "Каменный окунь" to "Скальные рифы и банки"
            )
            else -> listOf(
                "Луфарь" to "Активный хищник, воблеры и тяжелые пилькеры",
                "Пеламида / Черноморский тунец" to "Троллинг и глубоководный спиннинг",
                "Морская камбала (Калкан)" to "Глубоководный песчаный шельф",
                "Ставрида крупная" to "Глубинные стаи на банках"
            )
        }
    }

    val recommendedTackle = remember(depthMeters, windSpeedKmH, waveHeightMeters) {
        when {
            windSpeedKmH > 25.0 || waveHeightMeters > 1.5 -> "Тяжёлый пилькер 20-40г, донная снасть с грузилом «ложка», прочный шнур PE 1.2"
            depthMeters < 6.0 -> "Бомбарда 15-25г (тонущая), микроджиг 2-5г, силиконовые рачки, поплавочная морская удочка"
            depthMeters < 25.0 -> "Морской самодур (6-8 крючков с люрексом), пилькеры 10-18г, твичинг воблерами Minnow"
            else -> "Глубоководный джиг 30-50г, троллинговые воблеры с заглублением 4-8м"
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🎣", fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Эхолот & Радар Клёва",
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            fontSize = 16.sp
                        )
                        Text(
                            text = locationName.ifEmpty { "Выбранная точка моря" },
                            fontSize = 11.sp,
                            color = OceanTeal
                        )
                    }
                }

                IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.White.copy(alpha = 0.7f))
                }
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1. SOLUNAR FISH BITE INDEX
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF061220),
                        border = BorderStroke(1.5.dp, Color(solunar.ratingColorHex)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "АКТИВНОСТЬ КЛЁВА",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(solunar.ratingColorHex)
                                )
                                Text(
                                    text = "${solunar.scorePercent}% • ${solunar.ratingText}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(solunar.ratingColorHex)
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "🌅 Утро: ${solunar.morningPeak}",
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "🌆 Вечер: ${solunar.eveningPeak}",
                                    fontSize = 11.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // 2. BATHYMETRIC SONAR & DEPTH STATUS
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF061220),
                        border = BorderStroke(1.dp, Color(0xFF1B2B3E)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(text = "🌊", fontSize = 14.sp)
                                Text(
                                    text = "ПАРАМЕТРЫ ЭХОЛОТА И ДНА",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = OceanTeal
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(text = "Глубина эхолота:", fontSize = 9.sp, color = Color.White.copy(alpha = 0.6f))
                                    Text(
                                        text = "~%.1f м".format(Locale.US, depthMeters),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Black,
                                        color = AtmosphereSunYellow
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = "Температура воды:", fontSize = 9.sp, color = Color.White.copy(alpha = 0.6f))
                                    Text(
                                        text = "+%.1f°C".format(Locale.US, waterTempC),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF00E5FF)
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(text = "До берега:", fontSize = 9.sp, color = Color.White.copy(alpha = 0.6f))
                                    Text(
                                        text = MarineRoutingEngine.formatDistanceExact(shoreResult.distanceMeters),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. TARGET FISH ACTIVE SPECIES
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF061220),
                        border = BorderStroke(1.dp, Color(0xFF1B2B3E)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(text = "🐟", fontSize = 14.sp)
                                Text(
                                    text = "АКТИВНАЯ РЫБА НА ЭТОЙ ГЛУБИНЕ",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF80D8FF)
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            activeFish.forEach { (species, desc) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(OceanTeal)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            text = species,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = desc,
                                            fontSize = 10.sp,
                                            color = Color.White.copy(alpha = 0.7f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. RECOMMENDED TACKLE & BAIT
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF061220),
                        border = BorderStroke(1.dp, Color(0xFF1B2B3E)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(text = "🪝", fontSize = 14.sp)
                                Text(
                                    text = "РЕКОМЕНДУЕМЫЕ СНАСТИ И ПРИМАНКИ",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = AtmosphereSunYellow
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = recommendedTackle,
                                fontSize = 11.sp,
                                color = Color.White,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        onDismiss()
                        onBuildRouteToSpot()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AtmosphereSunYellow),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Navigation, contentDescription = null, tint = Color(0xFF0A1628), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("МАРШРУТ", color = Color(0xFF0A1628), fontWeight = FontWeight.Black, fontSize = 11.sp)
                }

                Button(
                    onClick = {
                        onDismiss()
                        onOpenSaveDialog()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OceanTeal),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.AddLocationAlt, contentDescription = null, tint = Color(0xFF0A1628), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("СОХРАНИТЬ", color = Color(0xFF0A1628), fontWeight = FontWeight.Black, fontSize = 11.sp)
                }
            }
        },
        dismissButton = {},
        containerColor = Color(0xFF0A1628)
    )
}
