package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.DirectionsBoat
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Water
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.OceanTeal
import com.example.util.MapSelectionDetails

@Composable
fun MapPointDetailCard(
    details: MapSelectionDetails,
    isLoading: Boolean = false,
    onSaveSpot: (Double, Double, String) -> Unit,
    onToggleRoute: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("map_point_detail_card"),
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFA091424),
        border = BorderStroke(
            1.5.dp,
            if (details.isSea) OceanTeal.copy(alpha = 0.8f) else Color(0xFFFFB300).copy(alpha = 0.8f)
        ),
        shadowElevation = 14.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header Row: Type Badge + Close button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (details.isSea) OceanTeal.copy(alpha = 0.2f) else Color(0xFFFFB300).copy(alpha = 0.2f),
                        border = BorderStroke(
                            1.dp,
                            if (details.isSea) OceanTeal else Color(0xFFFFB300)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (details.isSea) Icons.Default.DirectionsBoat else Icons.Default.Place,
                                contentDescription = null,
                                tint = if (details.isSea) OceanTeal else Color(0xFFFFB300),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (details.isSea) "МОРЕ" else "СУША",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                color = if (details.isSea) OceanTeal else Color(0xFFFFB300),
                                letterSpacing = 0.5.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    if (isLoading) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                color = OceanTeal,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Определение адреса...",
                                fontSize = 11.5.sp,
                                color = Color(0xFF90A4AE)
                            )
                        }
                    } else {
                        Text(
                            text = if (details.isSea) "Координаты на воде" else "Адрес на суше",
                            fontSize = 11.5.sp,
                            color = Color(0xFF90A4AE)
                        )
                    }
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(28.dp)
                        .testTag("close_point_card_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Закрыть",
                        tint = Color(0xFFB0BEC5),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Address Title
            Text(
                text = details.addressTitle,
                fontSize = 16.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Subtitle
            if (details.addressSub.isNotEmpty()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = details.addressSub,
                    fontSize = 12.sp,
                    color = Color(0xFFB0BEC5),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Key Metrics Chips: Distance, Time, Distance to Shore
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Distance from user chip
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF0F2238),
                    border = BorderStroke(1.dp, Color(0xFF1E3A5F))
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp)
                    ) {
                        Text(
                            text = "РАССТОЯНИЕ ОТ ВАС",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF78909C),
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = details.formattedDistance,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }

                // If at SEA: Show Distance to Coast (До суши сколько метров или км)
                if (details.isSea && details.formattedDistanceToCoast != null) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF0A2B3D),
                        border = BorderStroke(1.dp, OceanTeal.copy(alpha = 0.6f))
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp)
                        ) {
                            Text(
                                text = "🏖️ ДО СУШИ",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = OceanTeal,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = details.formattedDistanceToCoast,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF80D8FF)
                            )
                        }
                    }
                }

                // If on LAND: Show Travel Time (Сколько минут или часов до выбранного места)
                if (!details.isSea && details.travelTimeFormatted != null) {
                    Surface(
                        modifier = Modifier.weight(1.3f),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF2A200B),
                        border = BorderStroke(1.dp, Color(0xFFFFB300).copy(alpha = 0.6f))
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp)
                        ) {
                            Text(
                                text = "⏱️ ВРЕМЯ В ПУТИ",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFD54F),
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = details.travelTimeFormatted,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFFE082),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Cross-border restriction notice (if user is in Georgia and selected point outside Georgia)
            if (!details.isSea && !details.isAllowedCountryRoute && details.countryWarning != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF331B00),
                    border = BorderStroke(1.dp, Color(0xFFFF9100))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color(0xFFFF9100),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = details.countryWarning,
                            fontSize = 11.5.sp,
                            color = Color(0xFFFFCC80),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // If SEA: Marine note
            if (details.isSea) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "🌊 Морская акватория: автомобильные дороги отсутствуют. Показано расстояние до берега и от вашего местоположения.",
                    fontSize = 11.sp,
                    color = Color(0xFF80CBC4),
                    lineHeight = 14.sp
                )
            }

            // If LAND with active route
            if (!details.isSea && details.isAllowedCountryRoute && details.routeResult != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🛣️", fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Дорога проложена на карте (желтая линия)",
                        fontSize = 11.sp,
                        color = Color(0xFFFFD54F),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onSaveSpot(details.point.latitude, details.point.longitude, details.addressTitle)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .testTag("save_selected_point_button"),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFF2E4B70)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFCFD8DC)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.AddLocationAlt,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = OceanTeal
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Сохранить", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                if (!details.isSea && details.isAllowedCountryRoute) {
                    Button(
                        onClick = onToggleRoute,
                        modifier = Modifier
                            .weight(1.2f)
                            .height(38.dp)
                            .testTag("route_action_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFFB300),
                            contentColor = Color.Black
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Directions,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = Color.Black
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (details.routeResult != null) "Маршрут построен" else "Построить дорогу",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}
