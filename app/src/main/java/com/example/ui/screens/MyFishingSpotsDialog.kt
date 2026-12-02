package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.window.Dialog
import com.example.data.model.SavedFishingSpot
import com.example.ui.theme.AtmosphereSunYellow
import com.example.ui.theme.OceanTeal
import com.example.util.FishingNavigationEngine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MyFishingSpotsDialog(
    spots: List<SavedFishingSpot>,
    userLat: Double,
    userLon: Double,
    onDismiss: () -> Unit,
    onSelectSpotOnMap: (SavedFishingSpot) -> Unit,
    onNavigateToSpot: (SavedFishingSpot) -> Unit,
    onDeleteSpot: (SavedFishingSpot) -> Unit
) {
    val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0D1826)),
            border = BorderStroke(1.dp, OceanTeal.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(560.dp)
                .padding(vertical = 12.dp)
                .testTag("my_fishing_spots_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "📍", fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "МОИ РЫБНЫЕ МЕСТА",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = CircleShape,
                            color = OceanTeal.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "${spots.size}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = OceanTeal,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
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

                Spacer(modifier = Modifier.height(12.dp))

                if (spots.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "🎣", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "У вас пока нет сохраненных мест",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.8f),
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Нажмите «🎣 СОХРАНИТЬ РЫБНОЕ МЕСТО» во время рыбалки, чтобы зафиксировать координаты, глубину и улов.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.5f),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(spots, key = { it.id }) { spot ->
                            FishingSpotCard(
                                spot = spot,
                                userLat = userLat,
                                userLon = userLon,
                                dateFormat = dateFormat,
                                onSelectOnMap = { onSelectSpotOnMap(spot) },
                                onNavigate = { onNavigateToSpot(spot) },
                                onDelete = { onDeleteSpot(spot) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FishingSpotCard(
    spot: SavedFishingSpot,
    userLat: Double,
    userLon: Double,
    dateFormat: SimpleDateFormat,
    onSelectOnMap: () -> Unit,
    onNavigate: () -> Unit,
    onDelete: () -> Unit
) {
    val results = FloatArray(1)
    android.location.Location.distanceBetween(userLat, userLon, spot.latitude, spot.longitude, results)
    val distanceToSpotM = results[0].toDouble()
    val formattedDistToSpot = FishingNavigationEngine.formatDistance(distanceToSpotM)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF132236),
        border = BorderStroke(1.dp, Color(0xFF223850)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = spot.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Удалить",
                        tint = Color(0xFFFF5252),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Sub info chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🌊 Глубина: %.1fм".format(Locale.US, spot.depthMeters),
                    fontSize = 11.sp,
                    color = OceanTeal,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "• До берега: ${FishingNavigationEngine.formatDistance(spot.distanceToShoreMeters)}",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Text(
                    text = "• 📍 $formattedDistToSpot от вас",
                    fontSize = 11.sp,
                    color = AtmosphereSunYellow,
                    fontWeight = FontWeight.Bold
                )
            }

            if (spot.fishSpecies.isNotBlank() || spot.catchCount > 0) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = "🐟", fontSize = 12.sp)
                    Text(
                        text = buildString {
                            if (spot.fishSpecies.isNotBlank()) append(spot.fishSpecies)
                            if (spot.fishWeightKg > 0) append(" (${spot.fishWeightKg} кг)")
                            if (spot.catchCount > 0) append(" • ${spot.catchCount} шт.")
                        },
                        fontSize = 11.sp,
                        color = Color(0xFF81D4FA),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (spot.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "📝 ${spot.notes}",
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.6f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "📅 ${dateFormat.format(Date(spot.timestamp))}",
                fontSize = 10.sp,
                color = Color.White.copy(alpha = 0.4f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onSelectOnMap,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, OceanTeal),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.PinDrop,
                        contentDescription = null,
                        tint = OceanTeal,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "На карте", fontSize = 11.sp, color = OceanTeal, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onNavigate,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OceanTeal),
                    modifier = Modifier.weight(1.3f)
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsWalk,
                        contentDescription = null,
                        tint = Color(0xFF0A1628),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Пойти ($formattedDistToSpot)",
                        fontSize = 11.5.sp,
                        color = Color(0xFF0A1628),
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}
