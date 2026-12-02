package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.Save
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
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.SavedFishingSpot
import com.example.ui.theme.AtmosphereSunYellow
import com.example.ui.theme.BrandNavyPrimary
import com.example.ui.theme.OceanTeal
import com.example.util.FishingNavigationEngine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import androidx.compose.material.icons.filled.Map
import com.example.ui.components.LargeMapPickerDialog

@Composable
fun SaveFishingSpotDialog(
    latitude: Double,
    longitude: Double,
    depthMeters: Double,
    distanceToCoastMeters: Double,
    weatherDesc: String,
    temperatureC: Double,
    windSpeedKmh: Double,
    waveHeightMeters: Double,
    onDismiss: () -> Unit,
    onSaveSpot: (SavedFishingSpot) -> Unit
) {
    val dateStr = remember {
        SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())
    }

    var currentLat by remember { mutableDoubleStateOf(latitude) }
    var currentLon by remember { mutableDoubleStateOf(longitude) }
    var isLargeMapPickerOpen by remember { mutableStateOf(false) }

    val liveShore = remember(currentLat, currentLon) {
        FishingNavigationEngine.calculateDistanceToCoast(currentLat, currentLon)
    }
    val liveDistance = remember(currentLat, currentLon, liveShore.distanceMeters) {
        if (currentLat == latitude && currentLon == longitude) distanceToCoastMeters
        else liveShore.distanceMeters
    }
    val liveDepth = remember(currentLat, currentLon, liveDistance) {
        if (currentLat == latitude && currentLon == longitude) depthMeters
        else FishingNavigationEngine.estimateWaterDepth(currentLat, currentLon, liveDistance)
    }

    var spotName by remember {
        mutableStateOf("Точка клева ($dateStr)")
    }
    var fishSpecies by remember { mutableStateOf("") }
    var fishWeightText by remember { mutableStateOf("") }
    var catchCountText by remember { mutableStateOf("1") }
    var notes by remember { mutableStateOf("") }

    if (isLargeMapPickerOpen) {
        LargeMapPickerDialog(
            initialLat = currentLat,
            initialLon = currentLon,
            userLat = latitude,
            userLon = longitude,
            onConfirm = { pickedLat, pickedLon ->
                currentLat = pickedLat
                currentLon = pickedLon
                isLargeMapPickerOpen = false
            },
            onDismiss = { isLargeMapPickerOpen = false }
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1B2B)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .border(1.dp, OceanTeal.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                .testTag("save_fishing_spot_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "🎣", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "СОХРАНИТЬ МЕСТО",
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

                // Auto Recorded GPS & Environment Stats Box
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF0A121E),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF203045)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "⚡ Координаты точки:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = AtmosphereSunYellow
                            )
                            
                            // Button to open Large Map Picker
                            Button(
                                onClick = { isLargeMapPickerOpen = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .height(30.dp)
                                    .testTag("btn_pick_on_large_map")
                            ) {
                                Icon(
                                    Icons.Default.Map,
                                    contentDescription = null,
                                    tint = Color(0xFF0A1628),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Выбрать на карте",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0A1628)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "📍 GPS: %.5f, %.5f".format(Locale.US, currentLat, currentLon),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Text(
                                text = "🌊 Глубина: %.1f м".format(Locale.US, liveDepth),
                                fontSize = 11.sp,
                                color = OceanTeal,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "🏖️ До берега: ${FishingNavigationEngine.formatDistance(liveDistance)}",
                                fontSize = 11.sp,
                                color = Color(0xFF80DEEA)
                            )
                            Text(
                                text = "💨 Ветер: %.0f км/ч • Волны: %.1f м".format(Locale.US, windSpeedKmh, waveHeightMeters),
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "🌤️ $weatherDesc • ${temperatureC.toInt()}°C • $dateStr",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Spot Name
                OutlinedTextField(
                    value = spotName,
                    onValueChange = { spotName = it },
                    label = { Text("Название точки", color = Color.White.copy(alpha = 0.7f)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = OceanTeal,
                        unfocusedBorderColor = Color(0xFF263B54)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Fish Species & Weight
                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = fishSpecies,
                        onValueChange = { fishSpecies = it },
                        label = { Text("Вид рыбы (ставрида...)", color = Color.White.copy(alpha = 0.7f)) },
                        placeholder = { Text("Ставрида / Луфарь", color = Color.Gray) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = OceanTeal,
                            unfocusedBorderColor = Color(0xFF263B54)
                        ),
                        modifier = Modifier.weight(1.3f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = fishWeightText,
                        onValueChange = { fishWeightText = it },
                        label = { Text("Вес (кг)", color = Color.White.copy(alpha = 0.7f)) },
                        placeholder = { Text("1.5", color = Color.Gray) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = OceanTeal,
                            unfocusedBorderColor = Color(0xFF263B54)
                        ),
                        modifier = Modifier.weight(0.8f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Catch Count
                OutlinedTextField(
                    value = catchCountText,
                    onValueChange = { catchCountText = it },
                    label = { Text("Количество пойманной рыбы (шт)", color = Color.White.copy(alpha = 0.7f)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = OceanTeal,
                        unfocusedBorderColor = Color(0xFF263B54)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Notes
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Заметка (наживка, снасть, особенности)", color = Color.White.copy(alpha = 0.7f)) },
                    placeholder = { Text("Клевало на пилькер 14г в толще воды", color = Color.Gray) },
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = OceanTeal,
                        unfocusedBorderColor = Color(0xFF263B54)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Save Action Button
                Button(
                    onClick = {
                        val spot = SavedFishingSpot(
                            name = spotName.ifBlank { "Рыбная точка $dateStr" },
                            latitude = currentLat,
                            longitude = currentLon,
                            depthMeters = liveDepth,
                            distanceToShoreMeters = liveDistance,
                            weatherDesc = weatherDesc,
                            tempC = temperatureC,
                            windSpeedKmh = windSpeedKmh,
                            waveHeightM = waveHeightMeters,
                            fishSpecies = fishSpecies,
                            fishWeightKg = fishWeightText.toDoubleOrNull() ?: 0.0,
                            catchCount = catchCountText.toIntOrNull() ?: 0,
                            notes = notes,
                            timestamp = System.currentTimeMillis()
                        )
                        onSaveSpot(spot)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = OceanTeal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("confirm_save_spot_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = null,
                        tint = Color(0xFF0A1628),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "СОХРАНИТЬ В МОИ МЕСТА",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0A1628),
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
