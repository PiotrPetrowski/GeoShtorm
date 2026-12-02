package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.location.Location
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.util.FishingNavigationEngine
import com.example.util.LocationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class EmergencyScenario(
    val title: String,
    val icon: String,
    val summary: String
) {
    GENERAL_SOS(
        title = "Общий SOS",
        icon = "🚨",
        summary = "Экстренная помощь, угроза жизни или безопасности"
    ),
    MARINE_MAYDAY(
        title = "Бедствие на воде",
        icon = "🚤",
        summary = "Отказ мотора, течь, уносит течением или ветром в море"
    ),
    MEDICAL(
        title = "Медпомощь",
        icon = "🏥",
        summary = "Травма, ожог, переохлаждение, человек без сознания"
    ),
    LOST_SAR(
        title = "Потеря ориентира",
        icon = "🧭",
        summary = "Потерялись в море/горах/лесу, требуется эвакуация"
    )
}

/**
 * Converts decimal coordinates to Nautical Degrees-Minutes-Seconds (DMS) format.
 * Standard format used by Coast Guard, Maritime Rescue, and international SAR.
 */
fun formatCoordinatesDms(lat: Double, lon: Double): String {
    fun toDms(value: Double, posChar: Char, negChar: Char): String {
        val hemisphere = if (value >= 0) posChar else negChar
        val absVal = kotlin.math.abs(value)
        val degrees = absVal.toInt()
        val minutesDouble = (absVal - degrees) * 60.0
        val minutes = minutesDouble.toInt()
        val seconds = (minutesDouble - minutes) * 60.0
        return String.format(Locale.US, "%d°%02d'%04.1f\"%c", degrees, minutes, seconds, hemisphere)
    }
    return "${toDms(lat, 'N', 'S')}, ${toDms(lon, 'E', 'W')}"
}

/**
 * Generates the pre-formatted SMS distress template for emergency services.
 */
fun generateEmergencySmsTemplate(
    scenario: EmergencyScenario,
    lat: Double,
    lon: Double,
    accuracyMeters: Float?,
    altitudeMeters: Double?,
    locationName: String?,
    distanceToCoastMeters: Double?,
    timestamp: Date = Date()
): String {
    val dms = formatCoordinatesDms(lat, lon)
    val timeFormat = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault())
    val formattedTime = timeFormat.format(timestamp)
    val mapLink = "https://maps.google.com/?q=%.5f,%.5f".format(Locale.US, lat, lon)

    val coastInfo = distanceToCoastMeters?.let { meters ->
        if (meters > 50.0) {
            val distKm = meters / 1000.0
            "В акватории (%.1f км от берега)".format(Locale.US, distKm)
        } else {
            "Береговая зона / суша"
        }
    } ?: "Морская/прибрежная зона"

    val accStr = accuracyMeters?.let { "Точность GPS: ±%.0f м".format(it) } ?: "GPS координаты зафиксированы"
    val altStr = altitudeMeters?.let { if (it != 0.0) "Высота: %.0f м".format(it) else null }

    val header = when (scenario) {
        EmergencyScenario.GENERAL_SOS -> "🚨 SOS! ТРЕБУЕТСЯ СРОЧНАЯ ПОМОЩЬ!"
        EmergencyScenario.MARINE_MAYDAY -> "🚨 MAYDAY! БЕДСТВИЕ НА ВОДЕ!"
        EmergencyScenario.MEDICAL -> "🚨 SOS! СРОЧНО ТРЕБУЕТСЯ СКОРАЯ ПОМОЩЬ!"
        EmergencyScenario.LOST_SAR -> "🚨 SOS! ПОТЕРЯЛИ ОРИЕНТИР, ТРЕБУЕТСЯ ЭВАКУАЦИЯ!"
    }

    val situationDetails = when (scenario) {
        EmergencyScenario.GENERAL_SOS -> "Срочно направьте спасателей службы 112 / МЧС!"
        EmergencyScenario.MARINE_MAYDAY -> "Отказ мотора / авария на судне / снос в открытое море. Требуется спасательный катер или буксир!"
        EmergencyScenario.MEDICAL -> "Травма / человеку плохо / требуется неотложная медицинская помощь!"
        EmergencyScenario.LOST_SAR -> "Потеря ориентира в темноте / тумане. Нужна поисково-спасательная помощь."
    }

    val sb = StringBuilder()
    sb.append(header).append("\n")
    sb.append(situationDetails).append("\n\n")
    sb.append("📍 Координаты: %.5f, %.5f".format(Locale.US, lat, lon)).append("\n")
    sb.append("⚓ DMS: $dms").append("\n")
    sb.append("🎯 $accStr")
    if (altStr != null) {
        sb.append(" • ").append(altStr)
    }
    sb.append("\n")
    if (!locationName.isNullOrBlank()) {
        sb.append("🏙 Район: $locationName\n")
    }
    sb.append("🌊 $coastInfo\n")
    sb.append("🗺 Карта: $mapLink\n")
    sb.append("⏱ Время: $formattedTime\n")
    sb.append("Отправлено через Marine SOS Service")

    return sb.toString()
}

/**
 * Dispatches the emergency SMS via Android native messaging client with fallback.
 */
fun launchEmergencySms(context: Context, recipientNumber: String, messageBody: String) {
    val cleanNumber = recipientNumber.trim()
    val smsUri = Uri.parse("smsto:$cleanNumber")
    val smsIntent = Intent(Intent.ACTION_SENDTO, smsUri).apply {
        putExtra("sms_body", messageBody)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    try {
        context.startActivity(smsIntent)
    } catch (e: Exception) {
        try {
            val fallbackIntent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("sms:$cleanNumber")
                putExtra("sms_body", messageBody)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallbackIntent)
        } catch (e2: Exception) {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, messageBody)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Отправить экстренное сообщение"))
        }
    }
}

/**
 * Copies the text to clipboard with feedback toast.
 */
fun copyDistressTextToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    val clip = ClipData.newPlainText("SOS Emergency Distress", text)
    clipboard?.setPrimaryClip(clip)
    Toast.makeText(context, "Текст SOS и координаты скопированы в буфер", Toast.LENGTH_SHORT).show()
}

/**
 * Shares the distress template via system share sheet (WhatsApp, Telegram, Radio, Email).
 */
fun shareEmergencyDistress(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(Intent.createChooser(intent, "Экстренная передача координат"))
}

/**
 * Calls emergency number via dialer.
 */
fun dialEmergencyNumber(context: Context, phoneNumber: String) {
    val dialIntent = Intent(Intent.ACTION_DIAL).apply {
        data = Uri.parse("tel:${phoneNumber.trim()}")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(dialIntent)
    } catch (e: Exception) {
        Toast.makeText(context, "Не удалось запустить звонок", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun EmergencySmsDialog(
    initialLat: Double,
    initialLon: Double,
    initialUserLocation: Location?,
    locationName: String?,
    defaultEmergencyNumber: String = "112",
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var capturedLat by remember { mutableStateOf(initialUserLocation?.latitude ?: initialLat) }
    var capturedLon by remember { mutableStateOf(initialUserLocation?.longitude ?: initialLon) }
    var capturedAccuracy by remember { mutableStateOf(initialUserLocation?.accuracy) }
    var capturedAltitude by remember { mutableStateOf(initialUserLocation?.altitude) }
    var isRefreshingLocation by remember { mutableStateOf(false) }

    val normalizedDefault = defaultEmergencyNumber.trim().ifBlank { "112" }
    val isStandardPreset = normalizedDefault == "112" || normalizedDefault == "911"
    var selectedScenario by remember { mutableStateOf(EmergencyScenario.GENERAL_SOS) }
    var selectedRecipient by remember(normalizedDefault) {
        mutableStateOf(if (isStandardPreset) normalizedDefault else "112")
    }
    var customRecipientNumber by remember(normalizedDefault) {
        mutableStateOf(if (isStandardPreset) "" else normalizedDefault)
    }
    var isUsingCustomNumber by remember(normalizedDefault) {
        mutableStateOf(!isStandardPreset)
    }

    // Shore distance calculation
    val shoreData = remember(capturedLat, capturedLon) {
        FishingNavigationEngine.calculateDistanceToCoast(capturedLat, capturedLon)
    }

    // Generated message body (user can also edit if desired)
    var messageBody by remember(selectedScenario, capturedLat, capturedLon, capturedAccuracy, capturedAltitude) {
        mutableStateOf(
            generateEmergencySmsTemplate(
                scenario = selectedScenario,
                lat = capturedLat,
                lon = capturedLon,
                accuracyMeters = capturedAccuracy,
                altitudeMeters = capturedAltitude,
                locationName = locationName,
                distanceToCoastMeters = shoreData.distanceMeters
            )
        )
    }

    // Function to actively capture fresh GPS fix
    fun refreshGpsFix() {
        coroutineScope.launch {
            isRefreshingLocation = true
            try {
                val helper = LocationHelper(context)
                val freshLoc = withContext(Dispatchers.IO) { helper.getCurrentLocation() }
                if (freshLoc != null) {
                    capturedLat = freshLoc.latitude
                    capturedLon = freshLoc.longitude
                    capturedAccuracy = freshLoc.accuracy
                    capturedAltitude = freshLoc.altitude
                    Toast.makeText(context, "GPS координаты обновлены!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Использованы последние известные координаты", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Не удалось обновить GPS", Toast.LENGTH_SHORT).show()
            } finally {
                isRefreshingLocation = false
            }
        }
    }

    // Auto-refresh GPS on open if no accuracy known
    LaunchedEffect(Unit) {
        if (capturedAccuracy == null) {
            refreshGpsFix()
        }
    }

    val activeRecipient = if (isUsingCustomNumber && customRecipientNumber.isNotBlank()) {
        customRecipientNumber.trim()
    } else {
        selectedRecipient
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xF6091829),
            border = BorderStroke(1.8.dp, Color(0xFFFF5252)),
            shadowElevation = 24.dp,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .padding(vertical = 16.dp)
                .testTag("emergency_sms_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFD32F2F))
                        ) {
                            Text("🆘", fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Экстренное SOS SMS",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            Text(
                                text = "Шаблон для службы спасения $activeRecipient",
                                fontSize = 11.sp,
                                color = Color(0xFFFF8A80)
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

                Spacer(modifier = Modifier.height(14.dp))

                // 1. Captured GPS Coordinates Banner
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0C243B)),
                    border = BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.MyLocation,
                                    contentDescription = null,
                                    tint = Color(0xFF00E5FF),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Захваченные GPS координаты:",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF00E5FF)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (isRefreshingLocation) "Поиск GPS..." else "Обновить",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFD54F),
                                    modifier = Modifier
                                        .clickable { refreshGpsFix() }
                                        .padding(4.dp)
                                )
                                IconButton(
                                    onClick = { refreshGpsFix() },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Refresh,
                                        contentDescription = "Обновить координаты",
                                        tint = Color(0xFFFFD54F),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "%.5f, %.5f".format(Locale.US, capturedLat, capturedLon),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            fontFamily = FontFamily.Monospace
                        )

                        Text(
                            text = formatCoordinatesDms(capturedLat, capturedLon),
                            fontSize = 11.sp,
                            color = Color.LightGray,
                            fontFamily = FontFamily.Monospace
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val accText = capturedAccuracy?.let { "Точность: ±%.0f м".format(it) } ?: "GPS активен"
                            Text(
                                text = "🎯 $accText",
                                fontSize = 11.sp,
                                color = Color(0xFF00E676)
                            )

                            Text(
                                text = if (shoreData.distanceMeters > 50.0) "🌊 ${shoreData.formattedDistance} от берега" else "📍 Береговая линия / Суша",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFFFD54F)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 2. Emergency Scenario Selector
                Text(
                    text = "Тип экстренной ситуации:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(6.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 4.dp)
                ) {
                    items(EmergencyScenario.values()) { scenario ->
                        val isSelected = scenario == selectedScenario
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) Color(0xFFD32F2F) else Color(0xFF0C243B),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) Color(0xFFFF5252) else Color(0x4000E5FF)
                            ),
                            modifier = Modifier
                                .clickable {
                                    selectedScenario = scenario
                                    messageBody = generateEmergencySmsTemplate(
                                        scenario = scenario,
                                        lat = capturedLat,
                                        lon = capturedLon,
                                        accuracyMeters = capturedAccuracy,
                                        altitudeMeters = capturedAltitude,
                                        locationName = locationName,
                                        distanceToCoastMeters = shoreData.distanceMeters
                                    )
                                }
                                .testTag("scenario_chip_${scenario.name}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(scenario.icon, fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = scenario.title,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Black else FontWeight.Normal,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 3. Recipient Selection
                Text(
                    text = "Номер экстренной службы / Получатель:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // 112 Chip
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (!isUsingCustomNumber && selectedRecipient == "112") Color(0xFFD32F2F) else Color(0xFF0C243B),
                        border = BorderStroke(1.dp, if (!isUsingCustomNumber && selectedRecipient == "112") Color(0xFFFF5252) else Color(0x4000E5FF)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                isUsingCustomNumber = false
                                selectedRecipient = "112"
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("112", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color.White)
                            Text("Служба спасения", fontSize = 9.sp, color = Color.LightGray)
                        }
                    }

                    // 911 Chip
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (!isUsingCustomNumber && selectedRecipient == "911") Color(0xFFD32F2F) else Color(0xFF0C243B),
                        border = BorderStroke(1.dp, if (!isUsingCustomNumber && selectedRecipient == "911") Color(0xFFFF5252) else Color(0x4000E5FF)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                isUsingCustomNumber = false
                                selectedRecipient = "911"
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("911", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color.White)
                            Text("International", fontSize = 9.sp, color = Color.LightGray)
                        }
                    }

                    // Custom Number Chip
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isUsingCustomNumber) Color(0xFF007AFF) else Color(0xFF0C243B),
                        border = BorderStroke(1.dp, if (isUsingCustomNumber) Color(0xFF00E5FF) else Color(0x4000E5FF)),
                        modifier = Modifier
                            .weight(1f)
                            .clickable { isUsingCustomNumber = true }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Свой", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("Контакт / капитан", fontSize = 9.sp, color = Color.LightGray)
                        }
                    }
                }

                if (isUsingCustomNumber) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customRecipientNumber,
                        onValueChange = { customRecipientNumber = it },
                        placeholder = { Text("+7... / +995... / номер диспетчера", fontSize = 12.sp, color = Color.Gray) },
                        label = { Text("Номер телефона получателя", fontSize = 11.sp, color = Color(0xFF00E5FF)) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF00E5FF),
                            unfocusedBorderColor = Color(0x5000E5FF)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 4. Pre-formatted Message Template Preview & Editor
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Сформированный текст SOS SMS:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Можно редактировать",
                        fontSize = 10.sp,
                        color = Color(0xFF81D4FA)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = messageBody,
                    onValueChange = { messageBody = it },
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color.White,
                        lineHeight = 16.sp
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFFFF5252),
                        unfocusedBorderColor = Color(0x60FF5252),
                        focusedContainerColor = Color(0xFF05101C),
                        unfocusedContainerColor = Color(0xFF05101C)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 140.dp, max = 220.dp)
                        .testTag("emergency_sms_text_field")
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 5. Action Buttons (Dispatch SMS, Copy, Share, Call)
                // Primary: OPEN IN SMS APP (DISPATCH)
                Button(
                    onClick = {
                        launchEmergencySms(context, activeRecipient, messageBody)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("send_emergency_sms_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Send,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ОТКРЫТЬ В SMS ($activeRecipient)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Secondary row: Copy & Share
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            copyDistressTextToClipboard(context, messageBody)
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFF00E5FF)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF00E5FF)),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("copy_emergency_sms_button")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Скопировать", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            shareEmergencyDistress(context, messageBody)
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFFFFD54F)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFFD54F)),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("share_emergency_sms_button")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Поделиться", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Urgent Direct Call Button (112)
                OutlinedButton(
                    onClick = {
                        dialEmergencyNumber(context, activeRecipient)
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFFFF5252).copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF8A80)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .testTag("call_emergency_number_button")
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Экстренный вызов: $activeRecipient", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Info footer
                Text(
                    text = "💡 Экстренные SMS на 112 работают во многих странах даже при слабом GSM-сигнале и отсутствии мобильного интернета. Координаты передаются спасателям напрямую.",
                    fontSize = 10.sp,
                    color = Color.LightGray.copy(alpha = 0.7f),
                    lineHeight = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
