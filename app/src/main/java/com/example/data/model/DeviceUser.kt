package com.example.data.model

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.location.Location
import android.os.BatteryManager
import android.os.Build
import java.util.Locale
import java.util.UUID

/**
 * Модель пользователя/устройства на карте:
 * Содержит название телефона, модель, координаты и состояние сети.
 */
data class DeviceUser(
    val deviceId: String,
    val phoneName: String,
    val manufacturer: String,
    val model: String,
    val androidVersion: String,
    val customName: String = "",
    val latitude: Double,
    val longitude: Double,
    val altitudeMeters: Double = 0.0,
    val speedKmh: Double = 0.0,
    val bearing: Double = 0.0,
    val batteryPercent: Int = 100,
    val lastSeenTimestamp: Long = System.currentTimeMillis(),
    val isMyDevice: Boolean = false,
    val statusText: String = "В сети"
) {
    /**
     * Отображаемое имя: либо пользовательское имя, либо модель телефона
     */
    val displayName: String
        get() = if (customName.isNotBlank()) customName else phoneName

    /**
     * Краткое обозначение времени последней активности
     */
    val lastSeenText: String
        get() {
            val diffSec = (System.currentTimeMillis() - lastSeenTimestamp) / 1000
            return when {
                diffSec < 30 -> "Только что"
                diffSec < 120 -> "1 мин назад"
                diffSec < 3600 -> "${diffSec / 60} мин назад"
                diffSec < 86400 -> "${diffSec / 3600} ч назад"
                else -> "В сети недавно"
            }
        }

    val isOnline: Boolean
        get() = (System.currentTimeMillis() - lastSeenTimestamp) < 180_000 // 3 минуты

    companion object {
        /**
         * Получает реальное название телефона и понятную модель
         */
        fun getDevicePhoneName(context: Context? = null): String {
            // 1. Попытка прочитать пользовательское имя телефона в настройках системы
            if (context != null) {
                try {
                    val cr = context.contentResolver
                    val customDevName = android.provider.Settings.Global.getString(cr, "device_name")
                    if (!customDevName.isNullOrBlank() && customDevName != "Android") {
                        return customDevName
                    }
                    val secDevName = android.provider.Settings.Secure.getString(cr, "bluetooth_name")
                    if (!secDevName.isNullOrBlank() && secDevName != "Android") {
                        return secDevName
                    }
                } catch (e: Throwable) {}
            }

            val rawManufacturer = Build.MANUFACTURER.replaceFirstChar {
                if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
            }
            val rawModel = Build.MODEL

            return formatMarketingPhoneName(rawManufacturer, rawModel)
        }

        fun formatMarketingPhoneName(manufacturer: String, model: String): String {
            val upperModel = model.uppercase(Locale.US)
            val upperManuf = manufacturer.uppercase(Locale.US)

            // Распространенные модели Huawei, Xiaomi, Samsung, Poco, Realme
            val friendlyModel = when {
                upperModel.contains("JLN-LX1") || upperModel.contains("JLN-LX3") -> "Nova 9 SE ($model)"
                upperModel.contains("NEN-LX1") -> "Nova 8i ($model)"
                upperModel.contains("NAM-LX9") -> "Nova 9 ($model)"
                upperModel.contains("VOG-L29") -> "P30 Pro ($model)"
                upperModel.contains("ELS-NX9") -> "P40 Pro ($model)"
                upperModel.contains("2209116AG") || upperModel.contains("2209116AI") -> "Redmi Note 11 ($model)"
                upperModel.contains("2201116SG") -> "Redmi Note 11 Pro ($model)"
                upperModel.contains("23021RAAEG") -> "Redmi Note 12 ($model)"
                upperModel.contains("23076RN4BI") -> "Redmi 12 ($model)"
                upperModel.contains("M2102J20SG") -> "POCO X3 Pro ($model)"
                upperModel.contains("22101316G") -> "POCO X5 Pro ($model)"
                upperModel.contains("SM-S918") -> "Galaxy S23 Ultra ($model)"
                upperModel.contains("SM-S928") -> "Galaxy S24 Ultra ($model)"
                upperModel.contains("SM-A546") -> "Galaxy A54 ($model)"
                upperModel.contains("SM-A536") -> "Galaxy A53 ($model)"
                upperModel.contains("SM-G998") -> "Galaxy S21 Ultra ($model)"
                else -> model
            }

            return if (friendlyModel.startsWith(manufacturer, ignoreCase = true)) {
                friendlyModel
            } else {
                "$manufacturer $friendlyModel"
            }
        }

        fun getDeviceAndroidVersion(): String {
            return "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
        }

        fun getDeviceBatteryPercent(context: Context): Int {
            return try {
                val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
                val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
                if (level >= 0 && scale > 0) {
                    ((level.toFloat() / scale.toFloat()) * 100).toInt().coerceIn(0, 100)
                } else 100
            } catch (e: Throwable) {
                100
            }
        }

        fun calculateDistanceMeters(myLat: Double, myLon: Double, userLat: Double, userLon: Double): Float {
            val res = FloatArray(1)
            Location.distanceBetween(myLat, myLon, userLat, userLon, res)
            return res[0]
        }

        fun calculateBearing(myLat: Double, myLon: Double, userLat: Double, userLon: Double): Float {
            val res = FloatArray(2)
            Location.distanceBetween(myLat, myLon, userLat, userLon, res)
            return (res[1] + 360f) % 360f
        }

        fun formatDistance(meters: Float): String {
            return if (meters < 1000f) {
                "${meters.toInt()} м"
            } else {
                String.format(Locale.US, "%.1f км", meters / 1000f)
            }
        }

        fun getBearingDirectionRu(bearingDeg: Float): String {
            val deg = (bearingDeg % 360f + 360f) % 360f
            return when {
                deg >= 337.5 || deg < 22.5 -> "Север (С • ${deg.toInt()}°)"
                deg < 67.5 -> "Северо-Восток (СВ • ${deg.toInt()}°)"
                deg < 112.5 -> "Восток (В • ${deg.toInt()}°)"
                deg < 157.5 -> "Юго-Восток (ЮВ • ${deg.toInt()}°)"
                deg < 202.5 -> "Юг (Ю • ${deg.toInt()}°)"
                deg < 247.5 -> "Юго-Запад (ЮЗ • ${deg.toInt()}°)"
                deg < 292.5 -> "Запад (З • ${deg.toInt()}°)"
                else -> "Северо-Запад (СЗ • ${deg.toInt()}°)"
            }
        }
    }
}
