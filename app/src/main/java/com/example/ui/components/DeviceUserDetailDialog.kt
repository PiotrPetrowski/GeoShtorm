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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.DeviceUser
import java.util.Locale

/**
 * Диалог подробной информации о выбранном пользователе/телефоне на карте:
 * Показывает:
 * 1. Что за телефон (модель, производитель, версия ОС, заряд батареи);
 * 2. Расстояние от меня до выбранного пользователя;
 * 3. Направление (пеленг) к нему;
 * 4. Кнопку прокладки маршрута прямо к пользователю.
 */
@Composable
fun DeviceUserDetailDialog(
    user: DeviceUser,
    myLat: Double,
    myLon: Double,
    onNavigateToUser: (Double, Double, String) -> Unit,
    onCenterOnUser: (Double, Double) -> Unit,
    onDismiss: () -> Unit
) {
    val distanceMeters = DeviceUser.calculateDistanceMeters(myLat, myLon, user.latitude, user.longitude)
    val distanceText = DeviceUser.formatDistance(distanceMeters)
    val bearingDeg = DeviceUser.calculateBearing(myLat, myLon, user.latitude, user.longitude)
    val bearingText = DeviceUser.getBearingDirectionRu(bearingDeg)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .widthIn(max = 520.dp)
                    .heightIn(max = 680.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFF061322))
                    .border(1.6.dp, if (user.isMyDevice) Color(0xFF00E5FF) else Color(0xFF00E676), RoundedCornerShape(26.dp)),
                color = Color(0xFF061322)
            ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                // Заголовок с кнопкой закрытия
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (user.isMyDevice) Color(0x3300E5FF) else Color(0x3300E676),
                            border = BorderStroke(1.5.dp, if (user.isMyDevice) Color(0xFF00E5FF) else Color(0xFF00E676)),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.PhoneAndroid,
                                    contentDescription = null,
                                    tint = if (user.isMyDevice) Color(0xFF00E5FF) else Color(0xFF00E676),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = if (user.isMyDevice) "ВАШ ТЕЛЕФОН" else "ПОЛЬЗОВАТЕЛЬ НА КАРТЕ",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (user.isMyDevice) Color(0xFF00E5FF) else Color(0xFF00E676),
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = user.displayName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Закрыть",
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // КАРТОЧКА ДИСТАНЦИИ ("расстояние от меня до выбранного пользователя")
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF091E36),
                    border = BorderStroke(1.4.dp, Color(0xFF00E5FF).copy(alpha = 0.8f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "РАССТОЯНИЕ ОТ МЕНЯ ДО ПОЛЬЗОВАТЕЛЯ",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF81D4FA),
                            letterSpacing = 0.5.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = distanceText,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFFFD54F),
                            letterSpacing = 0.5.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.Explore,
                                contentDescription = null,
                                tint = Color(0xFF00E676),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Курс: $bearingText",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE0E0E0)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // ИНФОРМАЦИЯ О ТЕЛЕФОНЕ ("что за телефон")
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF091829),
                    border = BorderStroke(1.dp, Color(0xFF1D354E))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "📱 ИНФОРМАЦИЯ ОБ УСТРОЙСТВЕ",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00E676),
                            letterSpacing = 0.5.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        InfoRowItem(label = "Телефон:", value = user.phoneName)
                        HorizontalDivider(color = Color(0xFF14273C), thickness = 0.8.dp, modifier = Modifier.padding(vertical = 6.dp))
                        InfoRowItem(label = "Бренд:", value = user.manufacturer)
                        HorizontalDivider(color = Color(0xFF14273C), thickness = 0.8.dp, modifier = Modifier.padding(vertical = 6.dp))
                        InfoRowItem(label = "Модель:", value = user.model)
                        HorizontalDivider(color = Color(0xFF14273C), thickness = 0.8.dp, modifier = Modifier.padding(vertical = 6.dp))
                        InfoRowItem(label = "Версия ОС:", value = user.androidVersion)
                        HorizontalDivider(color = Color(0xFF14273C), thickness = 0.8.dp, modifier = Modifier.padding(vertical = 6.dp))
                        InfoRowItem(
                            label = "Батарея:",
                            value = "${user.batteryPercent}% 🔋"
                        )
                        HorizontalDivider(color = Color(0xFF14273C), thickness = 0.8.dp, modifier = Modifier.padding(vertical = 6.dp))
                        InfoRowItem(
                            label = "Скорость:",
                            value = if (user.speedKmh > 1.0) "${user.speedKmh.toInt()} км/ч" else "Стоит на месте"
                        )
                        HorizontalDivider(color = Color(0xFF14273C), thickness = 0.8.dp, modifier = Modifier.padding(vertical = 6.dp))
                        InfoRowItem(label = "Статус:", value = "🟢 ${user.statusText} (${user.lastSeenText})")
                        HorizontalDivider(color = Color(0xFF14273C), thickness = 0.8.dp, modifier = Modifier.padding(vertical = 6.dp))
                        InfoRowItem(
                            label = "Координаты:",
                            value = String.format(Locale.US, "%.4f°, %.4f°", user.latitude, user.longitude)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // КНОПКИ ДЕЙСТВИЙ
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Показать на карте
                    OutlinedButton(
                        onClick = {
                            onCenterOnUser(user.latitude, user.longitude)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.2.dp, Color(0xFF00E5FF)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color(0xFF082035),
                            contentColor = Color(0xFF00E5FF)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PinDrop, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("На карте", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    // Построить маршрут к пользователю
                    Button(
                        onClick = {
                            onNavigateToUser(user.latitude, user.longitude, user.phoneName)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00E676),
                            contentColor = Color(0xFF02121E)
                        ),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Icon(Icons.Default.AltRoute, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Маршрут к нему", fontSize = 13.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
        }
    }
}
}

@Composable
private fun InfoRowItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.5.sp,
            color = Color(0xFF81D4FA)
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Всплывающий список всех обнаруженных телефонов в сети
 */
@Composable
fun AllDevicesListDialog(
    users: List<DeviceUser>,
    myLat: Double,
    myLon: Double,
    onSelectUser: (DeviceUser) -> Unit,
    onFitAllUsers: (() -> Unit)? = null,
    onRefreshSync: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 620.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF061322))
                .border(1.4.dp, Color(0xFF00E5FF).copy(alpha = 0.8f), RoundedCornerShape(24.dp)),
            color = Color(0xFF061322)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.PhoneAndroid,
                            contentDescription = null,
                            tint = Color(0xFF00E5FF),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "ПОЛЬЗОВАТЕЛИ НА КАРТЕ",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Text(
                                text = "Активно устройств: ${users.size}",
                                fontSize = 11.5.sp,
                                color = Color(0xFF81D4FA)
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onRefreshSync != null) {
                            IconButton(
                                onClick = onRefreshSync,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Обновить сеть", tint = Color(0xFF00E676))
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Action Bar: Fit all users on map
                if (onFitAllUsers != null && users.isNotEmpty()) {
                    Button(
                        onClick = {
                            onDismiss()
                            onFitAllUsers()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00E676),
                            contentColor = Color(0xFF02121E)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                    ) {
                        Icon(Icons.Default.Explore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Показать всех пользователей на карте",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(users, key = { it.deviceId }) { user ->
                        val distMeters = DeviceUser.calculateDistanceMeters(myLat, myLon, user.latitude, user.longitude)
                        val distText = DeviceUser.formatDistance(distMeters)

                        Surface(
                            onClick = { onSelectUser(user) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (user.isMyDevice) Color(0xFF0C2742) else Color(0xFF08192A),
                            border = BorderStroke(
                                1.2.dp,
                                if (user.isMyDevice) Color(0xFF00E5FF) else Color(0xFF1B3854)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (user.isMyDevice) Color(0x3300E5FF) else Color(0x3300E676),
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.PhoneAndroid,
                                                contentDescription = null,
                                                tint = if (user.isMyDevice) Color(0xFF00E5FF) else Color(0xFF00E676),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column {
                                        Text(
                                            text = if (user.isMyDevice) "★ ${user.phoneName} (Вы)" else user.phoneName,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (user.isMyDevice) Color(0xFF00E5FF) else Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${user.manufacturer} • ${user.androidVersion}",
                                            fontSize = 11.sp,
                                            color = Color(0xFF81D4FA),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = distText,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFFFFD54F)
                                    )
                                    Text(
                                        text = "🟢 ${user.lastSeenText}",
                                        fontSize = 10.5.sp,
                                        color = Color(0xFF00E676)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
