package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.AtmosphereSunYellow
import com.example.ui.theme.OceanTeal
import com.example.util.FishingNavigationEngine
import java.util.Locale

@Composable
fun FishingTripSummaryDialog(
    durationSeconds: Long,
    distanceMeters: Double,
    maxSpeedKmh: Double,
    avgSpeedKmh: Double,
    avgDepthMeters: Double,
    initialCatchCount: Int,
    onDismiss: () -> Unit,
    onSaveTrip: (Int, String) -> Unit
) {
    var catchCountText by remember { mutableStateOf(initialCatchCount.toString()) }
    var tripTitle by remember { mutableStateOf("Морская рыбалка") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0D1B2A)),
            border = BorderStroke(1.dp, OceanTeal.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .testTag("fishing_trip_summary_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Title
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🎣", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ИТОГИ РЫБАЛКИ",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Закрыть",
                            tint = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Stats Cards Grid
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Row 1: Time & Distance
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatBox(
                            icon = "⏱️",
                            label = "ВРЕМЯ В МОРЕ",
                            value = FishingNavigationEngine.formatElapsedTimeRu(durationSeconds),
                            valueColor = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        StatBox(
                            icon = "📏",
                            label = "ПРОЙДЕНО",
                            value = FishingNavigationEngine.formatDistance(distanceMeters),
                            valueColor = OceanTeal,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Row 2: Max Speed & Avg Speed
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatBox(
                            icon = "🚤",
                            label = "МАКС. СКОРОСТЬ",
                            value = String.format(Locale.US, "%.1f км/ч", maxSpeedKmh),
                            valueColor = AtmosphereSunYellow,
                            modifier = Modifier.weight(1f)
                        )
                        StatBox(
                            icon = "📊",
                            label = "СРЕДНЯЯ СКОРОСТЬ",
                            value = String.format(Locale.US, "%.1f км/ч", avgSpeedKmh),
                            valueColor = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Row 3: Avg Depth & Catch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatBox(
                            icon = "🌊",
                            label = "СРЕДНЯЯ ГЛУБИНА",
                            value = String.format(Locale.US, "%.1f м", avgDepthMeters),
                            valueColor = Color(0xFF81D4FA),
                            modifier = Modifier.weight(1f)
                        )
                        StatBox(
                            icon = "🐟",
                            label = "ПОЙМАНО РЫБ",
                            value = "${catchCountText.toIntOrNull() ?: 0} шт",
                            valueColor = Color(0xFF00E676),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Catch Count input
                OutlinedTextField(
                    value = catchCountText,
                    onValueChange = { catchCountText = it },
                    label = { Text("Улов (количество рыб)", color = Color.White.copy(alpha = 0.7f)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = OceanTeal,
                        unfocusedBorderColor = Color(0xFF263B54)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Confirm Save
                Button(
                    onClick = {
                        val catchCount = catchCountText.toIntOrNull() ?: 0
                        onSaveTrip(catchCount, tripTitle)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OceanTeal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("save_trip_summary_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color(0xFF0A1628),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "СОХРАНИТЬ РЫБАЛКУ",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0A1628),
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun StatBox(
    icon: String,
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF132236),
        border = BorderStroke(1.dp, Color(0xFF203248)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = icon, fontSize = 13.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = label,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                color = valueColor
            )
        }
    }
}
