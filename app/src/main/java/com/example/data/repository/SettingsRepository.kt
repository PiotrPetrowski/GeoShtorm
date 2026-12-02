package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "geoshtorm_settings")

data class AppSettings(
    val waveAlertEnabled: Boolean = true,
    val waveThresholdMeters: Float = 0.8f,
    val rainAlertEnabled: Boolean = true,
    val fishingAlertEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true, // Activated by default in background mode
    val forecast10DayEnabled: Boolean = true, // 10-day forecast visibility toggle
    val wave10DayAlertEnabled: Boolean = true, // 10-day wave and weather alert toggle
    val locationMode: String = "GPS", // "GPS" or "MANUAL"
    val manualLatitude: Double = 43.5855, // Sochi / Black Sea default
    val manualLongitude: Double = 39.7231,
    val manualLocationName: String = "Черное море (Сочи)",
    val customApiKey: String = "",
    val windSpeedUnit: String = "km/h", // "km/h", "m/s", "knots"
    val depthUnit: String = "m", // "m", "ft"
    val pressureUnit: String = "mmHg", // "mmHg", "hPa", "mbar"
    val temperatureUnit: String = "C", // "C", "F"
    val solunarEnabled: Boolean = true,
    val anchorAlarmEnabled: Boolean = false,
    val anchorAlarmRadiusMeters: Float = 30f, // 15m, 30m, 50m, 100m
    val pressureDropAlertEnabled: Boolean = false,
    val fishingType: String = "boat", // "shore", "boat", "trolling", "sup", "jig"
    val soundAlerts: Boolean = false,
    val vibrationAlerts: Boolean = false,
    val locationPromptNotificationEnabled: Boolean = false,
    val homeBaseLatitude: Double = 0.0,
    val homeBaseLongitude: Double = 0.0,
    val homeBaseName: String = "Базовый причал / Дом",
    val isHomeBaseConfigured: Boolean = false,
    val nightModeRedEnabled: Boolean = false,
    val backgroundSpeedTrackingEnabled: Boolean = true,
    val speedAlarmEnabled: Boolean = false,
    val speedAlarmThresholdKmh: Float = 25f,
    val offlineSurvivalCacheEnabled: Boolean = true,
    val sosEmergencyNumber: String = "112",
    val appLanguage: String = "ru", // "ru", "en", "ka"
    val isLanguageConfigured: Boolean = false, // false on initial install to show prompt
    val lastNotifiedDateWave: String = "",
    val lastNotifiedDateRain: String = "",
    val lastNotifiedDateFishing: String = "",
    val lastGpsLatitude: Double = 0.0,
    val lastGpsLongitude: Double = 0.0,
    val lastGpsLocationName: String = ""
)

class SettingsRepository(private val context: Context) {

    private object PreferencesKeys {
        val WAVE_ALERT_ENABLED = booleanPreferencesKey("wave_alert_enabled")
        val WAVE_THRESHOLD = floatPreferencesKey("wave_threshold")
        val RAIN_ALERT_ENABLED = booleanPreferencesKey("rain_alert_enabled")
        val FISHING_ALERT_ENABLED = booleanPreferencesKey("fishing_alert_enabled")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val FORECAST_10DAY_ENABLED = booleanPreferencesKey("forecast_10day_enabled")
        val WAVE_10DAY_ALERT_ENABLED = booleanPreferencesKey("wave_10day_alert_enabled")
        val LOCATION_MODE = stringPreferencesKey("location_mode")
        val MANUAL_LAT = doublePreferencesKey("manual_lat")
        val MANUAL_LON = doublePreferencesKey("manual_lon")
        val MANUAL_NAME = stringPreferencesKey("manual_name")
        val CUSTOM_API_KEY = stringPreferencesKey("custom_api_key")
        val WIND_UNIT = stringPreferencesKey("wind_unit")
        val DEPTH_UNIT = stringPreferencesKey("depth_unit")
        val PRESSURE_UNIT = stringPreferencesKey("pressure_unit")
        val TEMP_UNIT = stringPreferencesKey("temp_unit")
        val SOLUNAR_ENABLED = booleanPreferencesKey("solunar_enabled")
        val ANCHOR_ALARM_ENABLED = booleanPreferencesKey("anchor_alarm_enabled")
        val ANCHOR_ALARM_RADIUS = floatPreferencesKey("anchor_alarm_radius")
        val PRESSURE_DROP_ALERT = booleanPreferencesKey("pressure_drop_alert")
        val FISHING_TYPE = stringPreferencesKey("fishing_type")
        val SOUND_ALERTS = booleanPreferencesKey("sound_alerts")
        val VIBRATION_ALERTS = booleanPreferencesKey("vibration_alerts")
        val LOCATION_PROMPT_NOTIFICATION_ENABLED = booleanPreferencesKey("location_prompt_notification_enabled")
        val HOME_BASE_LAT = doublePreferencesKey("home_base_lat")
        val HOME_BASE_LON = doublePreferencesKey("home_base_lon")
        val HOME_BASE_NAME = stringPreferencesKey("home_base_name")
        val IS_HOME_BASE_CONFIGURED = booleanPreferencesKey("is_home_base_configured")
        val NIGHT_MODE_RED = booleanPreferencesKey("night_mode_red")
        val BACKGROUND_SPEED_TRACKING = booleanPreferencesKey("background_speed_tracking")
        val SPEED_ALARM_ENABLED = booleanPreferencesKey("speed_alarm_enabled")
        val SPEED_ALARM_THRESHOLD = floatPreferencesKey("speed_alarm_threshold")
        val OFFLINE_SURVIVAL_CACHE = booleanPreferencesKey("offline_survival_cache")
        val SOS_EMERGENCY_NUMBER = stringPreferencesKey("sos_emergency_number")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val IS_LANGUAGE_CONFIGURED = booleanPreferencesKey("is_language_configured")
        val LAST_NOTIFIED_DATE_WAVE = stringPreferencesKey("last_notified_date_wave")
        val LAST_NOTIFIED_DATE_RAIN = stringPreferencesKey("last_notified_date_rain")
        val LAST_NOTIFIED_DATE_FISHING = stringPreferencesKey("last_notified_date_fishing")
        val LAST_GPS_LAT = doublePreferencesKey("last_gps_lat")
        val LAST_GPS_LON = doublePreferencesKey("last_gps_lon")
        val LAST_GPS_NAME = stringPreferencesKey("last_gps_name")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { preferences ->
        AppSettings(
            waveAlertEnabled = preferences[PreferencesKeys.WAVE_ALERT_ENABLED] ?: true,
            waveThresholdMeters = preferences[PreferencesKeys.WAVE_THRESHOLD] ?: 0.8f,
            rainAlertEnabled = preferences[PreferencesKeys.RAIN_ALERT_ENABLED] ?: true,
            fishingAlertEnabled = preferences[PreferencesKeys.FISHING_ALERT_ENABLED] ?: true,
            notificationsEnabled = preferences[PreferencesKeys.NOTIFICATIONS_ENABLED] ?: true,
            forecast10DayEnabled = preferences[PreferencesKeys.FORECAST_10DAY_ENABLED] ?: true,
            wave10DayAlertEnabled = preferences[PreferencesKeys.WAVE_10DAY_ALERT_ENABLED] ?: true,
            locationMode = preferences[PreferencesKeys.LOCATION_MODE] ?: "GPS",
            manualLatitude = preferences[PreferencesKeys.MANUAL_LAT] ?: 43.5855,
            manualLongitude = preferences[PreferencesKeys.MANUAL_LON] ?: 39.7231,
            manualLocationName = preferences[PreferencesKeys.MANUAL_NAME] ?: "Черное море (Сочи)",
            customApiKey = preferences[PreferencesKeys.CUSTOM_API_KEY] ?: "",
            windSpeedUnit = preferences[PreferencesKeys.WIND_UNIT] ?: "km/h",
            depthUnit = preferences[PreferencesKeys.DEPTH_UNIT] ?: "m",
            pressureUnit = preferences[PreferencesKeys.PRESSURE_UNIT] ?: "mmHg",
            temperatureUnit = preferences[PreferencesKeys.TEMP_UNIT] ?: "C",
            solunarEnabled = preferences[PreferencesKeys.SOLUNAR_ENABLED] ?: true,
            anchorAlarmEnabled = preferences[PreferencesKeys.ANCHOR_ALARM_ENABLED] ?: false,
            anchorAlarmRadiusMeters = preferences[PreferencesKeys.ANCHOR_ALARM_RADIUS] ?: 30f,
            pressureDropAlertEnabled = preferences[PreferencesKeys.PRESSURE_DROP_ALERT] ?: false,
            fishingType = preferences[PreferencesKeys.FISHING_TYPE] ?: "boat",
            soundAlerts = preferences[PreferencesKeys.SOUND_ALERTS] ?: false,
            vibrationAlerts = preferences[PreferencesKeys.VIBRATION_ALERTS] ?: false,
            locationPromptNotificationEnabled = preferences[PreferencesKeys.LOCATION_PROMPT_NOTIFICATION_ENABLED] ?: false,
            homeBaseLatitude = preferences[PreferencesKeys.HOME_BASE_LAT] ?: 0.0,
            homeBaseLongitude = preferences[PreferencesKeys.HOME_BASE_LON] ?: 0.0,
            homeBaseName = preferences[PreferencesKeys.HOME_BASE_NAME] ?: "Базовый причал / Дом",
            isHomeBaseConfigured = preferences[PreferencesKeys.IS_HOME_BASE_CONFIGURED] ?: false,
            nightModeRedEnabled = preferences[PreferencesKeys.NIGHT_MODE_RED] ?: false,
            backgroundSpeedTrackingEnabled = preferences[PreferencesKeys.BACKGROUND_SPEED_TRACKING] ?: true,
            speedAlarmEnabled = preferences[PreferencesKeys.SPEED_ALARM_ENABLED] ?: false,
            speedAlarmThresholdKmh = preferences[PreferencesKeys.SPEED_ALARM_THRESHOLD] ?: 25f,
            offlineSurvivalCacheEnabled = preferences[PreferencesKeys.OFFLINE_SURVIVAL_CACHE] ?: true,
            sosEmergencyNumber = preferences[PreferencesKeys.SOS_EMERGENCY_NUMBER] ?: "112",
            appLanguage = preferences[PreferencesKeys.APP_LANGUAGE] ?: "ru",
            isLanguageConfigured = preferences[PreferencesKeys.IS_LANGUAGE_CONFIGURED] ?: false,
            lastNotifiedDateWave = preferences[PreferencesKeys.LAST_NOTIFIED_DATE_WAVE] ?: "",
            lastNotifiedDateRain = preferences[PreferencesKeys.LAST_NOTIFIED_DATE_RAIN] ?: "",
            lastNotifiedDateFishing = preferences[PreferencesKeys.LAST_NOTIFIED_DATE_FISHING] ?: "",
            lastGpsLatitude = preferences[PreferencesKeys.LAST_GPS_LAT] ?: 0.0,
            lastGpsLongitude = preferences[PreferencesKeys.LAST_GPS_LON] ?: 0.0,
            lastGpsLocationName = preferences[PreferencesKeys.LAST_GPS_NAME] ?: ""
        )
    }

    suspend fun updateLastGpsLocation(lat: Double, lon: Double, name: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LAST_GPS_LAT] = lat
            preferences[PreferencesKeys.LAST_GPS_LON] = lon
            preferences[PreferencesKeys.LAST_GPS_NAME] = name
        }
    }

    suspend fun updateWaveAlertEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.WAVE_ALERT_ENABLED] = enabled
        }
    }

    suspend fun updateWaveThreshold(threshold: Float) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.WAVE_THRESHOLD] = threshold
        }
    }

    suspend fun updateRainAlertEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.RAIN_ALERT_ENABLED] = enabled
        }
    }

    suspend fun updateFishingAlertEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.FISHING_ALERT_ENABLED] = enabled
        }
    }

    suspend fun updateNotificationsEnabled(enabled: Boolean) {
        try {
            context.getSharedPreferences("geoshtorm_quick_prefs", Context.MODE_PRIVATE)
                .edit()
                .putBoolean("notifications_enabled", enabled)
                .apply()
        } catch (e: Throwable) {}
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun updateForecast10DayEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.FORECAST_10DAY_ENABLED] = enabled
        }
    }

    suspend fun updateWave10DayAlertEnabled(enabled: Boolean) {
        try {
            context.getSharedPreferences("geoshtorm_quick_prefs", Context.MODE_PRIVATE)
                .edit()
                .putBoolean("wave_10day_alert_enabled", enabled)
                .apply()
        } catch (e: Throwable) {}
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.WAVE_10DAY_ALERT_ENABLED] = enabled
        }
    }

    suspend fun updateLanguage(langCode: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.APP_LANGUAGE] = langCode
            preferences[PreferencesKeys.IS_LANGUAGE_CONFIGURED] = true
        }
    }

    suspend fun recordNotificationSent(
        waveDateIso: String? = null,
        rainDateIso: String? = null,
        fishingDateIso: String? = null
    ) {
        context.dataStore.edit { preferences ->
            if (waveDateIso != null) {
                preferences[PreferencesKeys.LAST_NOTIFIED_DATE_WAVE] = waveDateIso
            }
            if (rainDateIso != null) {
                preferences[PreferencesKeys.LAST_NOTIFIED_DATE_RAIN] = rainDateIso
            }
            if (fishingDateIso != null) {
                preferences[PreferencesKeys.LAST_NOTIFIED_DATE_FISHING] = fishingDateIso
            }
        }
    }

    suspend fun updateLocationMode(mode: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LOCATION_MODE] = mode
        }
    }

    suspend fun updateManualLocation(lat: Double, lon: Double, name: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.MANUAL_LAT] = lat
            preferences[PreferencesKeys.MANUAL_LON] = lon
            preferences[PreferencesKeys.MANUAL_NAME] = name
        }
    }

    suspend fun updateCustomApiKey(apiKey: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.CUSTOM_API_KEY] = apiKey.trim()
        }
    }

    suspend fun updateWindUnit(unit: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.WIND_UNIT] = unit
        }
    }

    suspend fun updateDepthUnit(unit: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.DEPTH_UNIT] = unit
        }
    }

    suspend fun updatePressureUnit(unit: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.PRESSURE_UNIT] = unit
        }
    }

    suspend fun updateTemperatureUnit(unit: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.TEMP_UNIT] = unit
        }
    }

    suspend fun updateSolunarEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SOLUNAR_ENABLED] = enabled
        }
    }

    suspend fun updateAnchorAlarmEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ANCHOR_ALARM_ENABLED] = enabled
        }
    }

    suspend fun updateAnchorAlarmRadius(radius: Float) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ANCHOR_ALARM_RADIUS] = radius
        }
    }

    suspend fun updatePressureDropAlert(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.PRESSURE_DROP_ALERT] = enabled
        }
    }

    suspend fun updateFishingType(type: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.FISHING_TYPE] = type
        }
    }

    suspend fun updateSoundAlerts(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SOUND_ALERTS] = enabled
        }
    }

    suspend fun updateVibrationAlerts(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.VIBRATION_ALERTS] = enabled
        }
    }

    suspend fun updateLocationPromptNotificationEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LOCATION_PROMPT_NOTIFICATION_ENABLED] = enabled
        }
    }

    suspend fun updateLastNotifiedDateWave(dateIso: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LAST_NOTIFIED_DATE_WAVE] = dateIso
        }
    }

    suspend fun updateHomeBase(lat: Double, lon: Double, name: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.HOME_BASE_LAT] = lat
            preferences[PreferencesKeys.HOME_BASE_LON] = lon
            preferences[PreferencesKeys.HOME_BASE_NAME] = name
            preferences[PreferencesKeys.IS_HOME_BASE_CONFIGURED] = true
        }
    }

    suspend fun clearHomeBase() {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.HOME_BASE_LAT] = 0.0
            preferences[PreferencesKeys.HOME_BASE_LON] = 0.0
            preferences[PreferencesKeys.HOME_BASE_NAME] = "Базовый причал / Дом"
            preferences[PreferencesKeys.IS_HOME_BASE_CONFIGURED] = false
        }
    }

    suspend fun updateNightModeRed(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.NIGHT_MODE_RED] = enabled
        }
    }

    suspend fun updateBackgroundSpeedTracking(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.BACKGROUND_SPEED_TRACKING] = enabled
        }
    }

    suspend fun updateSpeedAlarmEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SPEED_ALARM_ENABLED] = enabled
        }
    }

    suspend fun updateSpeedAlarmThreshold(threshold: Float) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SPEED_ALARM_THRESHOLD] = threshold
        }
    }

    suspend fun updateOfflineSurvivalCache(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.OFFLINE_SURVIVAL_CACHE] = enabled
        }
    }

    suspend fun updateSosEmergencyNumber(number: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.SOS_EMERGENCY_NUMBER] = number
        }
    }
}
