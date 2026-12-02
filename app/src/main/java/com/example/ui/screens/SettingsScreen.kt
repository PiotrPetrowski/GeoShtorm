package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.content.Intent
import android.provider.Settings
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.AppSettings
import com.example.ui.theme.BrandNavyPrimary
import com.example.ui.theme.BrandSkyContainer
import com.example.ui.theme.OceanTeal
import com.example.ui.theme.WaveAlertRed
import com.example.util.AppLanguage
import com.example.util.LocStrings
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onUpdateLanguage: (String) -> Unit = {},
    onUpdateNotificationsEnabled: (Boolean) -> Unit = {},
    onUpdateForecast10DayEnabled: (Boolean) -> Unit = {},
    onUpdateWave10DayAlertEnabled: (Boolean) -> Unit = {},
    onUpdateWaveAlertEnabled: (Boolean) -> Unit,
    onUpdateWaveThreshold: (Float) -> Unit,
    onUpdateRainAlertEnabled: (Boolean) -> Unit,
    onUpdateFishingAlertEnabled: (Boolean) -> Unit = {},
    onUpdateLocationPromptNotificationEnabled: (Boolean) -> Unit = {},
    onToggleGpsMode: (Boolean) -> Unit = {},
    onRequestEnableLocation: () -> Unit = {},
    onUpdateWindUnit: (String) -> Unit,
    onUpdateSoundAlerts: (Boolean) -> Unit,
    onUpdateCustomApiKey: (String) -> Unit,
    onTestCriticalWaveAlert: () -> Unit = {},
    onUpdateBackgroundSpeedTracking: (Boolean) -> Unit = {},
    onUpdateSpeedAlarmEnabled: (Boolean) -> Unit = {},
    onUpdateSpeedAlarmThreshold: (Float) -> Unit = {},
    onUpdateNightModeRed: (Boolean) -> Unit = {},
    onUpdateOfflineSurvivalCache: (Boolean) -> Unit = {},
    onUpdateSosEmergencyNumber: (String) -> Unit = {},
    onResetOdometer: () -> Unit = {}
) {
    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current
    val currentLang = AppLanguage.fromCode(settings.appLanguage)
    val strings = LocStrings.get(currentLang)

    var manualThresholdText by remember(settings.waveThresholdMeters) {
        mutableStateOf(String.format(Locale.US, "%.1f", settings.waveThresholdMeters))
    }

    var apiKeyText by remember(settings.customApiKey) {
        mutableStateOf(settings.customApiKey)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = strings.settingsTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // --- 0. SECTION: INTERFACE LANGUAGE ---
            SettingsSectionHeader(
                title = strings.language,
                icon = Icons.Default.Language,
                iconTint = BrandNavyPrimary
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        val isSelected = currentLang == lang
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onUpdateLanguage(lang.code) }
                                .testTag("settings_lang_${lang.code}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) OceanTeal.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            border = androidx.compose.foundation.BorderStroke(
                                if (isSelected) 1.5.dp else 1.dp,
                                if (isSelected) OceanTeal else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = lang.flagEmoji, fontSize = 20.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = lang.nativeName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = lang.displayName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (isSelected) {
                                    Surface(
                                        shape = CircleShape,
                                        color = OceanTeal,
                                        modifier = Modifier.size(22.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("✓", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- 1. SECTION: NOTIFICATIONS & ALERTS ---
            SettingsSectionHeader(
                title = strings.notificationsSection,
                icon = Icons.Default.NotificationsActive,
                iconTint = BrandNavyPrimary
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    // 1.0 MASTER NOTIFICATIONS SWITCH
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (settings.notificationsEnabled) BrandNavyPrimary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.NotificationsActive,
                                        contentDescription = null,
                                        tint = if (settings.notificationsEnabled) BrandNavyPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = strings.allNotifications,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = strings.allNotificationsDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = settings.notificationsEnabled,
                            onCheckedChange = onUpdateNotificationsEnabled,
                            modifier = Modifier.testTag("master_notifications_switch")
                        )
                    }

                    // 1.05 10-DAY WAVE ALERTS TOGGLE (Controlled by user)
                    AnimatedVisibility(visible = settings.notificationsEnabled) {
                        Column {
                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(text = "📅", fontSize = 20.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = strings.wave10DayAlert,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = strings.wave10DayAlertDesc,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = settings.wave10DayAlertEnabled,
                                    onCheckedChange = onUpdateWave10DayAlertEnabled,
                                    modifier = Modifier.testTag("wave_10day_alert_switch")
                                )
                            }
                        }
                    }

                    AnimatedVisibility(visible = settings.notificationsEnabled) {
                        Column {
                            Spacer(modifier = Modifier.height(14.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                            Spacer(modifier = Modifier.height(14.dp))

                            // 1.1 WAVE ALERT SETTING
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(text = "🌊", fontSize = 20.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = strings.waveAlert,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = strings.waveAlertDesc,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = settings.waveAlertEnabled,
                                    onCheckedChange = onUpdateWaveAlertEnabled,
                                    modifier = Modifier.testTag("wave_alert_switch")
                                )
                            }

                            AnimatedVisibility(visible = settings.waveAlertEnabled) {
                                Column {
                                    Spacer(modifier = Modifier.height(14.dp))
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                                    Spacer(modifier = Modifier.height(14.dp))

                                    Text(
                                        text = "${strings.waveAlertThreshold}:",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Preset Quick Chips (0.5m, 1.0m, 1.5m, 2.0m, 2.5m)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val presets = listOf(0.8f, 1.2f, 1.5f, 2.0f, 2.5f)
                                        presets.forEach { preset ->
                                            val isSelected = Math.abs(settings.waveThresholdMeters - preset) < 0.05f
                                            val isCritical = preset >= 2.0f
                                            Surface(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .clickable {
                                                        onUpdateWaveThreshold(preset)
                                                        manualThresholdText = String.format(Locale.US, "%.1f", preset)
                                                    }
                                                    .testTag("threshold_chip_${preset}"),
                                                shape = RoundedCornerShape(12.dp),
                                                color = when {
                                                    isSelected && isCritical -> WaveAlertRed
                                                    isSelected -> BrandNavyPrimary
                                                    isCritical -> WaveAlertRed.copy(alpha = 0.15f)
                                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                                }
                                            ) {
                                                Box(
                                                    modifier = Modifier.padding(vertical = 8.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "${preset} м",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = when {
                                                            isSelected -> Color.White
                                                            isCritical -> WaveAlertRed
                                                            else -> MaterialTheme.colorScheme.onSurface
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // Interactive Threshold Slider
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Slider(
                                            value = settings.waveThresholdMeters,
                                            onValueChange = { newThreshold ->
                                                val rounded = (Math.round(newThreshold * 10) / 10.0).toFloat()
                                                onUpdateWaveThreshold(rounded)
                                                manualThresholdText = String.format(Locale.US, "%.1f", rounded)
                                            },
                                            valueRange = 0.2f..5.0f,
                                            steps = 47,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("wave_threshold_slider")
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (settings.waveThresholdMeters >= 1.5f) WaveAlertRed.copy(alpha = 0.15f) else BrandSkyContainer
                                        ) {
                                            Text(
                                                text = String.format(Locale.US, "%.1f м", settings.waveThresholdMeters),
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (settings.waveThresholdMeters >= 1.5f) WaveAlertRed else BrandNavyPrimary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Direct Manual Numeric Input Field
                                    OutlinedTextField(
                                        value = manualThresholdText,
                                        onValueChange = { input ->
                                            manualThresholdText = input
                                            val parsed = input.replace(',', '.').toFloatOrNull()
                                            if (parsed != null && parsed in 0.1f..20.0f) {
                                                onUpdateWaveThreshold(parsed)
                                            }
                                        },
                                        label = { Text(strings.waveAlertThreshold) },
                                        trailingIcon = { Text("м", modifier = Modifier.padding(end = 12.dp)) },
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.Decimal,
                                            imeAction = ImeAction.Done
                                        ),
                                        keyboardActions = KeyboardActions(
                                            onDone = { focusManager.clearFocus() }
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("manual_threshold_input"),
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp)
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Information & Critical Push Banner
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (settings.waveThresholdMeters >= 1.5f) WaveAlertRed.copy(alpha = 0.1f) else OceanTeal.copy(alpha = 0.1f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(text = if (settings.waveThresholdMeters >= 2.0f) "🚨" else "🌊", fontSize = 18.sp)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "Push-мониторинг текущей локации",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (settings.waveThresholdMeters >= 1.5f) WaveAlertRed else BrandNavyPrimary
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = "При превышении волнами ${String.format(Locale.US, "%.1f", settings.waveThresholdMeters)} м в прогнозе для вашей текущей локации система автоматически отправляет экстренное push-предупреждение с высоким приоритетом, звуком и вибрацией.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Button to test push notification
                                    Button(
                                        onClick = onTestCriticalWaveAlert,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (settings.waveThresholdMeters >= 1.5f) WaveAlertRed else BrandNavyPrimary
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("test_critical_wave_push_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.NotificationsActive,
                                            contentDescription = null,
                                            tint = Color.White
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Проверить push-уведомление (Тест)",
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(16.dp))

                            // 1.2 RAIN ALERT SETTING
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(text = "🌧️", fontSize = 20.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = strings.rainAlert,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = strings.rainAlertDesc,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = settings.rainAlertEnabled,
                                    onCheckedChange = onUpdateRainAlertEnabled,
                                    modifier = Modifier.testTag("rain_alert_switch")
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    Spacer(modifier = Modifier.height(14.dp))

                    // 1.3 FISHING 10-DAY SMART ALERTS SETTING
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = "🎣", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = when (currentLang) {
                                        AppLanguage.RUSSIAN -> "Умные оповещения о клёве рыбы"
                                        AppLanguage.ENGLISH -> "Smart Fishing Forecast Alerts"
                                        AppLanguage.GEORGIAN -> "ჭკვიანი შეტყობინებები კენკვაზე"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = when (currentLang) {
                                        AppLanguage.RUSSIAN -> "Оповещать за 1-10 дней о лучших днях для рыбалки, часах клёва, рыбе и снастях"
                                        AppLanguage.ENGLISH -> "Notify 1-10 days ahead about ideal fishing days, target fish, hours and tackle"
                                        AppLanguage.GEORGIAN -> "შეტყობინება 1-10 დღით ადრე საუკეთესო თევზაობის დღეებზე, საათებსა და ანკესზე"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = settings.fishingAlertEnabled,
                            onCheckedChange = onUpdateFishingAlertEnabled,
                            modifier = Modifier.testTag("fishing_alert_switch")
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    // 1.4 Уведомление о геолокации (User setting: включить или выключить)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f).padding(end = 12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFFF9100).copy(alpha = 0.15f),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.NotificationsActive,
                                        contentDescription = null,
                                        tint = Color(0xFFFF9100),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = when (currentLang) {
                                        AppLanguage.RUSSIAN -> "Оповещение о геолокации"
                                        AppLanguage.ENGLISH -> "Location Reminder Alert"
                                        AppLanguage.GEORGIAN -> "გეოლოკაციის შეხსენება"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = when (currentLang) {
                                        AppLanguage.RUSSIAN -> "Уведомление в шторке и окне, если на телефоне выключена геолокация"
                                        AppLanguage.ENGLISH -> "Show notification when location services are disabled on the device"
                                        AppLanguage.GEORGIAN -> "შეტყობინება, როდესაც გეოლოკაცია გამორთულია მოწყობილობაზე"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = settings.locationPromptNotificationEnabled,
                            onCheckedChange = onUpdateLocationPromptNotificationEnabled,
                            modifier = Modifier.testTag("location_prompt_notification_switch")
                        )
                    }
                }
            }

            // --- 1.5 SECTION: 10-DAY FORECAST ---
            SettingsSectionHeader(
                title = strings.forecast10DayToggle,
                icon = Icons.Default.DateRange,
                iconTint = BrandNavyPrimary
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = OceanTeal.copy(alpha = 0.15f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.DateRange,
                                        contentDescription = null,
                                        tint = OceanTeal,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = strings.forecast10DayToggle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = strings.forecast10DayToggleDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = settings.forecast10DayEnabled,
                            onCheckedChange = onUpdateForecast10DayEnabled,
                            modifier = Modifier.testTag("forecast_10day_switch")
                        )
                    }
                }
            }

            // --- 2. SECTION: LOCATION SOURCE ---
            SettingsSectionHeader(
                title = strings.locationSection,
                icon = Icons.Default.MyLocation,
                iconTint = BrandNavyPrimary
            )

            Card(
                modifier = Modifier.fillMaxWidth().testTag("settings_location_section_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f).padding(end = 10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = OceanTeal.copy(alpha = 0.15f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.MyLocation,
                                        contentDescription = null,
                                        tint = OceanTeal,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = strings.gpsCurrentLocation,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = strings.gpsLocationDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = settings.locationMode == "GPS",
                            onCheckedChange = { isChecked ->
                                onToggleGpsMode(isChecked)
                            },
                            modifier = Modifier.testTag("settings_gps_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                    Spacer(modifier = Modifier.height(14.dp))

                    val context = LocalContext.current
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    try {
                                        context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                                    } catch (e: Exception) {
                                        onRequestEnableLocation()
                                    }
                                }
                                .testTag("btn_open_system_location_settings")
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "⚙️ Системные настройки GPS",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = OceanTeal.copy(alpha = 0.15f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, OceanTeal),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    onToggleGpsMode(true)
                                    onRequestEnableLocation()
                                }
                                .testTag("btn_locate_me_now")
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "🎯 Найти координаты",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OceanTeal
                                )
                            }
                        }
                    }
                }
            }

            // --- 3. SECTION: UNITS & MEASUREMENTS ---
            SettingsSectionHeader(
                title = strings.unitsSection,
                icon = Icons.Default.Speed,
                iconTint = BrandNavyPrimary
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "${strings.windSpeedUnit}:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val units = listOf(
                            Pair("km/h", "км/ч"),
                            Pair("m/s", "м/с"),
                            Pair("knots", "узлы")
                        )
                        units.forEach { (unitKey, label) ->
                            val isSelected = settings.windSpeedUnit == unitKey
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onUpdateWindUnit(unitKey) }
                                    .testTag("unit_${unitKey}_chip"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) BrandNavyPrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // --- 3.1. SECTION: SPEED, NAVIGATION & BACKGROUND TRACKER ---
            SettingsSectionHeader(
                title = "Скорость, навигация и фоновый режим",
                icon = Icons.Default.Speed,
                iconTint = OceanTeal
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    // Row: Background Speed Tracking
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Фоновый режим скорости GPS",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (settings.backgroundSpeedTrackingEnabled) Color(0xFF00E676).copy(alpha = 0.2f) else Color.LightGray.copy(alpha = 0.3f)
                                ) {
                                    Text(
                                        text = if (settings.backgroundSpeedTrackingEnabled) "АКТИВЕН" else "ВЫКЛ",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (settings.backgroundSpeedTrackingEnabled) Color(0xFF00C853) else Color.Gray,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Непрерывная фиксация скорости (км/ч и узлы), одометра и курса в шторке уведомлений и при заблокированном экране",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.backgroundSpeedTrackingEnabled,
                            onCheckedChange = onUpdateBackgroundSpeedTracking
                        )
                    }

                    if (settings.backgroundSpeedTrackingEnabled) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                onClick = onResetOdometer,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandSkyContainer, contentColor = BrandNavyPrimary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("🔄 Сбросить путь (одометр)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp))

                    // Row: Speed Limit Warning
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = "Предупреждение о превышении скорости",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Звуковой сигнал при превышении порога хода (акватории с лимитом, зоны пляжей, троллинг)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.speedAlarmEnabled,
                            onCheckedChange = onUpdateSpeedAlarmEnabled
                        )
                    }

                    if (settings.speedAlarmEnabled) {
                        Spacer(modifier = Modifier.height(8.dp))
                        val knots = settings.speedAlarmThresholdKmh / 1.852f
                        Text(
                            text = "Порог тревоги: ${settings.speedAlarmThresholdKmh.toInt()} км/ч (%.1f узлов)".format(Locale.US, knots),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = OceanTeal
                        )
                        Slider(
                            value = settings.speedAlarmThresholdKmh,
                            onValueChange = { onUpdateSpeedAlarmThreshold(it.toInt().toFloat()) },
                            valueRange = 5f..80f
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp))

                    // Row: Night Vision Red HUD
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = "🔴 Ночной морской режим (Red HUD)",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Рубиновая подсветка для сохранения ночного зрения глаз на воде и в темном лесу/горах",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.nightModeRedEnabled,
                            onCheckedChange = onUpdateNightModeRed
                        )
                    }
                }
            }

            // --- 4. SECTION: API KEY CONFIGURATION ---
            SettingsSectionHeader(
                title = strings.apiKeySection,
                icon = Icons.Default.Key,
                iconTint = BrandNavyPrimary
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF22C55E))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Open-Meteo Marine & ECMWF Waves (OK)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF166534)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = apiKeyText,
                        onValueChange = {
                            apiKeyText = it
                            onUpdateCustomApiKey(it)
                        },
                        label = { Text("API Key") },
                        placeholder = { Text("Optional API key...") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_api_key_input")
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingsSectionHeader(
    title: String,
    icon: ImageVector,
    iconTint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 4.dp)
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 1.sp,
            fontSize = 11.sp
        )
    }
}
