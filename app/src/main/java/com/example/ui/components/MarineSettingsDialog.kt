package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Anchor
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import android.content.Intent
import android.provider.Settings
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.GpsOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AtmosphereSunYellow
import com.example.ui.theme.OceanTeal
import com.example.ui.viewmodel.MarineUiState
import com.example.util.AppLanguage
import java.util.Locale

@Composable
fun MarineSettingsDialog(
    uiState: MarineUiState,
    onUpdateLanguage: (String) -> Unit,
    onUpdateWaveAlertEnabled: (Boolean) -> Unit,
    onUpdateWaveThreshold: (Float) -> Unit,
    onUpdateRainAlertEnabled: (Boolean) -> Unit,
    onUpdateFishingAlertEnabled: (Boolean) -> Unit = {},
    onUpdateWindUnit: (String) -> Unit,
    onUpdateDepthUnit: (String) -> Unit = {},
    onUpdatePressureUnit: (String) -> Unit = {},
    onUpdateTemperatureUnit: (String) -> Unit = {},
    onUpdateSolunarEnabled: (Boolean) -> Unit = {},
    onUpdateAnchorAlarmEnabled: (Boolean) -> Unit = {},
    onUpdateAnchorAlarmRadius: (Int) -> Unit = {},
    onUpdatePressureDropAlertEnabled: (Boolean) -> Unit = {},
    onUpdateSoundAlerts: (Boolean) -> Unit = {},
    onUpdateVibrationAlerts: (Boolean) -> Unit = {},
    onToggleGpsMode: (Boolean) -> Unit = {},
    onRequestEnableLocation: () -> Unit = {},
    onUpdateLocationPromptNotificationEnabled: (Boolean) -> Unit = {},
    onUpdateBackgroundSpeedTracking: (Boolean) -> Unit = {},
    onUpdateSpeedAlarmEnabled: (Boolean) -> Unit = {},
    onUpdateSpeedAlarmThreshold: (Float) -> Unit = {},
    onUpdateNightModeRed: (Boolean) -> Unit = {},
    onUpdateOfflineSurvivalCache: (Boolean) -> Unit = {},
    onUpdateSosEmergencyNumber: (String) -> Unit = {},
    onOpenSurvivalEncyclopedia: () -> Unit = {},
    onOpenEmergencySos: () -> Unit = {},
    onResetOdometer: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val settings = uiState.settings
    val scrollState = rememberScrollState()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 720.dp)
                .testTag("marine_settings_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF091728),
            border = BorderStroke(1.5.dp, Color(0xFF1E3A5F)),
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Настройки",
                            tint = OceanTeal,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Настройки приложения",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp).testTag("settings_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Закрыть",
                            tint = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = Color(0xFF162D4A))
                Spacer(modifier = Modifier.height(12.dp))

                // Scrollable Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 0. Geolocation & GPS Card (Moved from top screen as requested by user)
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0D223B)),
                        border = BorderStroke(1.dp, Color(0xFF1E3A5F)),
                        modifier = Modifier.fillMaxWidth().testTag("settings_geolocation_card")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (uiState.isUsingGps) Icons.Default.GpsFixed else Icons.Default.GpsOff,
                                        contentDescription = null,
                                        tint = if (uiState.isUsingGps) OceanTeal else Color(0xFFFFB300),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "📍 Геолокация и GPS",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color.White
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (uiState.isGeolocationActive) OceanTeal.copy(alpha = 0.2f) else Color(0xFFFFB300).copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, if (uiState.isGeolocationActive) OceanTeal else Color(0xFFFFB300))
                                ) {
                                    Text(
                                        text = if (uiState.isGeolocationActive) "GPS активен" else "Ручной выбор",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (uiState.isGeolocationActive) OceanTeal else Color(0xFFFFB300),
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Switch: Auto GPS mode
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = "Автоопределение по GPS",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = if (uiState.isUsingGps) "Спутники GPS отслеживают судно и обновляют погоду" else "Выбрана точка вручную: ${uiState.selectedLocationName.substringBefore(",")}",
                                        fontSize = 11.sp,
                                        color = Color(0xFFB0BEC5)
                                    )
                                }
                                Switch(
                                    checked = uiState.isUsingGps,
                                    onCheckedChange = { onToggleGpsMode(it) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = OceanTeal)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = Color(0xFF162D4A))
                            Spacer(modifier = Modifier.height(10.dp))

                            // Switch: Location reminder notification
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = "Оповещение о геолокации",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Уведомлять при отключении датчика GPS",
                                        fontSize = 11.sp,
                                        color = Color(0xFFB0BEC5)
                                    )
                                }
                                Switch(
                                    checked = settings.locationPromptNotificationEnabled,
                                    onCheckedChange = onUpdateLocationPromptNotificationEnabled,
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = OceanTeal)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Action buttons: Open Android settings or locate now
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val context = LocalContext.current
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFF071424),
                                    border = BorderStroke(1.dp, Color(0xFF1E3A5F)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            try {
                                                context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                                            } catch (e: Exception) {
                                                onRequestEnableLocation()
                                            }
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 9.dp, horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text("⚙️ Настройки GPS", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF80D8FF))
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = OceanTeal.copy(alpha = 0.15f),
                                    border = BorderStroke(1.dp, OceanTeal),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            onToggleGpsMode(true)
                                            onRequestEnableLocation()
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 9.dp, horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text("🎯 Найти меня", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = OceanTeal)
                                    }
                                }
                            }
                        }
                    }

                    // 0.1. СКОРОСТЬ, НАВИГАЦИЯ И ФОНОВЫЙ ТРЕКЕР (Background Speed Tracker & Speed Alarm)
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0D223B)),
                        border = BorderStroke(1.2.dp, Color(0xFF00E5FF).copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().testTag("settings_speed_tracker_card")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("⚡", fontSize = 18.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Фоновый режим (скорость и волны)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color.White
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (settings.backgroundSpeedTrackingEnabled) Color(0xFF00E676).copy(alpha = 0.2f) else Color.White.copy(alpha = 0.1f),
                                    border = BorderStroke(1.dp, if (settings.backgroundSpeedTrackingEnabled) Color(0xFF00E676) else Color(0xFF78909C))
                                ) {
                                    Text(
                                        text = if (settings.backgroundSpeedTrackingEnabled) "🟢 Активен в фоне" else "⚪ Выключен",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (settings.backgroundSpeedTrackingEnabled) Color(0xFF00E676) else Color(0xFFB0BEC5),
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Switch: Background Speed & Waves Tracking Mode
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = "Фоновый режим скорости и волн",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Показывает скорость (0.0 при стоянке, км/ч и узлы) и высоту волн ниже скорости в шторке и на экране блокировки",
                                        fontSize = 11.sp,
                                        color = Color(0xFFB0BEC5)
                                    )
                                }
                                Switch(
                                    checked = settings.backgroundSpeedTrackingEnabled,
                                    onCheckedChange = onUpdateBackgroundSpeedTracking,
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFF00E5FF))
                                )
                            }

                            if (settings.backgroundSpeedTrackingEnabled) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color(0xFF071424),
                                        border = BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.4f)),
                                        modifier = Modifier.clickable { onResetOdometer() }
                                    ) {
                                        Text(
                                            text = "🔄 Сбросить путь (одометр)",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF80D8FF),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = Color(0xFF162D4A), modifier = Modifier.padding(vertical = 10.dp))

                            // Switch: Speed Limit Alarm
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = "Сигнализация превышения скорости",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Звуковой сигнал при превышении лимита (в портах, зонах купания, троллинге)",
                                        fontSize = 11.sp,
                                        color = Color(0xFFB0BEC5)
                                    )
                                }
                                Switch(
                                    checked = settings.speedAlarmEnabled,
                                    onCheckedChange = onUpdateSpeedAlarmEnabled,
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = AtmosphereSunYellow)
                                )
                            }

                            if (settings.speedAlarmEnabled) {
                                Spacer(modifier = Modifier.height(6.dp))
                                val knotsVal = settings.speedAlarmThresholdKmh / 1.852f
                                Text(
                                    text = "Порог тревоги: ${settings.speedAlarmThresholdKmh.toInt()} км/ч (%.1f узлов)".format(Locale.US, knotsVal),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AtmosphereSunYellow
                                )
                                Slider(
                                    value = settings.speedAlarmThresholdKmh,
                                    onValueChange = { onUpdateSpeedAlarmThreshold(it.toInt().toFloat()) },
                                    valueRange = 5f..80f,
                                    colors = SliderDefaults.colors(thumbColor = AtmosphereSunYellow, activeTrackColor = AtmosphereSunYellow)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(10, 15, 25, 40, 60).forEach { limit ->
                                        FilterChip(
                                            selected = settings.speedAlarmThresholdKmh.toInt() == limit,
                                            onClick = { onUpdateSpeedAlarmThreshold(limit.toFloat()) },
                                            label = { Text("$limit км/ч", fontSize = 10.5.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = AtmosphereSunYellow,
                                                selectedLabelColor = Color(0xFF071424),
                                                containerColor = Color(0xFF071424),
                                                labelColor = Color.White
                                            )
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = Color(0xFF162D4A), modifier = Modifier.padding(vertical = 10.dp))

                            // Switch: Night Mode Red HUD
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = "🔴 Морской ночной режим (Red HUD)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Рубиновый спектр приборов: не ослепляет ночное зрение при ночной вахте и в темном лесу",
                                        fontSize = 11.sp,
                                        color = Color(0xFFB0BEC5)
                                    )
                                }
                                Switch(
                                    checked = settings.nightModeRedEnabled,
                                    onCheckedChange = onUpdateNightModeRed,
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Color(0xFFFF1744))
                                )
                            }
                        }
                    }

                    // 1. Language Selection
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0D223B)),
                        border = BorderStroke(1.dp, Color(0xFF1E3A5F)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "🌐 Язык интерфейса",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    AppLanguage.RUSSIAN to "🇷🇺 Русский",
                                    AppLanguage.ENGLISH to "🇬🇧 English",
                                    AppLanguage.GEORGIAN to "🇬🇪 ქართული"
                                ).forEach { (lang, label) ->
                                    val isSel = uiState.currentLanguage == lang
                                    FilterChip(
                                        selected = isSel,
                                        onClick = { onUpdateLanguage(lang.code) },
                                        label = { Text(label, fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = OceanTeal,
                                            selectedLabelColor = Color(0xFF071424),
                                            containerColor = Color(0xFF071424),
                                            labelColor = Color.White
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // 2. Units of Measurement
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0D223B)),
                        border = BorderStroke(1.dp, Color(0xFF1E3A5F)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "📏 Единицы измерения",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            // Wind Speed Unit
                            Text(text = "Скорость ветра", fontSize = 12.sp, color = Color(0xFF80D8FF))
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("km/h" to "км/ч", "knots" to "узлы", "m/s" to "м/с").forEach { (code, label) ->
                                    FilterChip(
                                        selected = settings.windSpeedUnit == code,
                                        onClick = { onUpdateWindUnit(code) },
                                        label = { Text(label, fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = OceanTeal,
                                            selectedLabelColor = Color(0xFF071424),
                                            containerColor = Color(0xFF071424),
                                            labelColor = Color.White
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Depth Unit
                            Text(text = "Глубина", fontSize = 12.sp, color = Color(0xFF80D8FF))
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("m" to "Метры (м)", "ft" to "Футы (ft)").forEach { (code, label) ->
                                    FilterChip(
                                        selected = settings.depthUnit == code,
                                        onClick = { onUpdateDepthUnit(code) },
                                        label = { Text(label, fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = OceanTeal,
                                            selectedLabelColor = Color(0xFF071424),
                                            containerColor = Color(0xFF071424),
                                            labelColor = Color.White
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Pressure Unit
                            Text(text = "Атмосферное давление", fontSize = 12.sp, color = Color(0xFF80D8FF))
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("mmHg" to "мм рт. ст.", "hPa" to "гПа (hPa)").forEach { (code, label) ->
                                    FilterChip(
                                        selected = settings.pressureUnit == code,
                                        onClick = { onUpdatePressureUnit(code) },
                                        label = { Text(label, fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = OceanTeal,
                                            selectedLabelColor = Color(0xFF071424),
                                            containerColor = Color(0xFF071424),
                                            labelColor = Color.White
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Temperature Unit
                            Text(text = "Температура", fontSize = 12.sp, color = Color(0xFF80D8FF))
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("C" to "°C Цельсий", "F" to "°F Фаренгейт").forEach { (code, label) ->
                                    FilterChip(
                                        selected = settings.temperatureUnit == code,
                                        onClick = { onUpdateTemperatureUnit(code) },
                                        label = { Text(label, fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = OceanTeal,
                                            selectedLabelColor = Color(0xFF071424),
                                            containerColor = Color(0xFF071424),
                                            labelColor = Color.White
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // 3. Storm & Safety Alerts
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0D223B)),
                        border = BorderStroke(1.dp, Color(0xFF1E3A5F)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Security, contentDescription = null, tint = OceanTeal, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Морская безопасность и штормы",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Wave Alert Switch
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "Предупреждение о волнах", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                                    Text(text = "Оповещение при опасной высоте волн", fontSize = 11.sp, color = Color(0xFFB0BEC5))
                                }
                                Switch(
                                    checked = settings.waveAlertEnabled,
                                    onCheckedChange = onUpdateWaveAlertEnabled,
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = OceanTeal)
                                )
                            }

                            if (settings.waveAlertEnabled) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Порог высоты волны: %.1f м".format(Locale.US, settings.waveThresholdMeters),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OceanTeal
                                )
                                Slider(
                                    value = settings.waveThresholdMeters,
                                    onValueChange = { onUpdateWaveThreshold((Math.round(it * 10) / 10f)) },
                                    valueRange = 0.5f..5.0f,
                                    colors = SliderDefaults.colors(thumbColor = OceanTeal, activeTrackColor = OceanTeal)
                                )
                            }

                            HorizontalDivider(color = Color(0xFF162D4A), modifier = Modifier.padding(vertical = 10.dp))

                            // Anchor Alarm
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "Сигнализация дрейфа якоря", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                                    Text(text = "Оповещение при сносе с точки стоянки", fontSize = 11.sp, color = Color(0xFFB0BEC5))
                                }
                                Switch(
                                    checked = settings.anchorAlarmEnabled,
                                    onCheckedChange = onUpdateAnchorAlarmEnabled,
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = OceanTeal)
                                )
                            }

                            if (settings.anchorAlarmEnabled) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Безопасный радиус: ${settings.anchorAlarmRadiusMeters} м",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AtmosphereSunYellow
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(15, 30, 50, 100).forEach { r ->
                                        FilterChip(
                                            selected = settings.anchorAlarmRadiusMeters.toInt() == r,
                                            onClick = { onUpdateAnchorAlarmRadius(r) },
                                            label = { Text("$r м", fontSize = 11.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = AtmosphereSunYellow,
                                                selectedLabelColor = Color(0xFF071424),
                                                containerColor = Color(0xFF071424),
                                                labelColor = Color.White
                                            )
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = Color(0xFF162D4A), modifier = Modifier.padding(vertical = 10.dp))

                            // Rain & Thunder Alert
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "Оповещения о дожде и грозах", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                                    Text(text = "Заблаговременные штормовые уведомления", fontSize = 11.sp, color = Color(0xFFB0BEC5))
                                }
                                Switch(
                                    checked = settings.rainAlertEnabled,
                                    onCheckedChange = onUpdateRainAlertEnabled,
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = OceanTeal)
                                )
                            }

                            HorizontalDivider(color = Color(0xFF162D4A), modifier = Modifier.padding(vertical = 10.dp))

                            // Pressure Drop Alert
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "Падение атмосферного давления", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                                    Text(text = "Предупреждает о резких шквалах и спаде клёва", fontSize = 11.sp, color = Color(0xFFB0BEC5))
                                }
                                Switch(
                                    checked = settings.pressureDropAlertEnabled,
                                    onCheckedChange = onUpdatePressureDropAlertEnabled,
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = OceanTeal)
                                )
                            }
                        }
                    }

                    // 4. Fishing & Solunar Engine
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0D223B)),
                        border = BorderStroke(1.dp, Color(0xFF1E3A5F)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "🎣 Рыбалка и Solunar",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            // Solunar Switch
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "Solunar Engine (Лунная активность)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                                    Text(text = "Учёт фаз луны и приливов в прогнозе клёва", fontSize = 11.sp, color = Color(0xFFB0BEC5))
                                }
                                Switch(
                                    checked = settings.solunarEnabled,
                                    onCheckedChange = onUpdateSolunarEnabled,
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = OceanTeal)
                                )
                            }

                            HorizontalDivider(color = Color(0xFF162D4A), modifier = Modifier.padding(vertical = 10.dp))

                            // Fishing Alert Switch
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "Оповещение лучшего клёва", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                                    Text(text = "Уведомлять в пиковые часы активности рыбы", fontSize = 11.sp, color = Color(0xFFB0BEC5))
                                }
                                Switch(
                                    checked = settings.fishingAlertEnabled,
                                    onCheckedChange = onUpdateFishingAlertEnabled,
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = OceanTeal)
                                )
                            }
                        }
                    }

                    // 5. Sound & Vibration
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0D223B)),
                        border = BorderStroke(1.dp, Color(0xFF1E3A5F)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "🔊 Звуки и вибрация",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "Звуковые сигналы", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                                    Text(text = "Морской рожок при штормовом предупреждении", fontSize = 11.sp, color = Color(0xFFB0BEC5))
                                }
                                Switch(
                                    checked = settings.soundAlerts,
                                    onCheckedChange = onUpdateSoundAlerts,
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = OceanTeal)
                                )
                            }

                            HorizontalDivider(color = Color(0xFF162D4A), modifier = Modifier.padding(vertical = 10.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "Тактильный отклик (Вибрация)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color.White)
                                    Text(text = "Вибросигнал при критических событиях", fontSize = 11.sp, color = Color(0xFFB0BEC5))
                                }
                                Switch(
                                    checked = settings.vibrationAlerts,
                                    onCheckedChange = onUpdateVibrationAlerts,
                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = OceanTeal)
                                )
                            }
                        }
                    }

                    // 7. Marine Wave Model Information (Windy / ECMWF WAM)
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF071B2F)),
                        border = BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(text = "🌊", fontSize = 18.sp)
                                Column {
                                    Text(
                                        text = "Модель волн: ECMWF WAM (Windy)",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = Color(0xFF00E5FF)
                                    )
                                    Text(
                                        text = "Европейский центр среднесрочных прогнозов (ECMWF WAM 0.25°)",
                                        fontSize = 10.5.sp,
                                        color = Color(0xFF90CAF9)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Приложение синхронизировано с эталонной моделью волн ECMWF WAM (используемой в Windy). Это гарантирует максимальную точность высоты волн, зыби и штормовых накатов как на открытой воде, так и у побережья.",
                                fontSize = 11.sp,
                                color = Color(0xFFCFD8DC),
                                lineHeight = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
