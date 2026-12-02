package com.example.data.repository

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.data.model.DeviceUser
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.math.abs

/**
 * Репозиторий глобальной синхронизации пользователей между телефонами:
 * Когда приложение устанавливается на другой телефон, оно автоматически
 * передает координаты и модель телефона в общую сеть и загружает местоположения
 * всех остальных телефонов в реальном времени.
 */
class DeviceUserRepository private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences("device_users_prefs", Context.MODE_PRIVATE)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val myDeviceId: String = getOrCreateDeviceId()
    val myPhoneName: String = DeviceUser.getDevicePhoneName(appContext)
    val myManufacturer: String = Build.MANUFACTURER.replaceFirstChar {
        if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
    }
    val myModel: String = Build.MODEL
    val myAndroidVersion: String = DeviceUser.getDeviceAndroidVersion()

    // Внутренняя персистентная карта всех обнаруженных устройств
    private val fleetMap = ConcurrentHashMap<String, DeviceUser>()

    private val _usersList = MutableStateFlow<List<DeviceUser>>(emptyList())
    val usersList: StateFlow<List<DeviceUser>> = _usersList.asStateFlow()

    // Событие обнаружения нового пользователя для мгновенного показа на карте
    private val _newUserDiscoveredEvent = MutableSharedFlow<DeviceUser>(extraBufferCapacity = 10)
    val newUserDiscoveredEvent: SharedFlow<DeviceUser> = _newUserDiscoveredEvent.asSharedFlow()

    @Volatile
    private var lastLat: Double = 0.0
    @Volatile
    private var lastLon: Double = 0.0
    @Volatile
    private var lastSpeedKmh: Double = 0.0
    @Volatile
    private var lastHeading: Double = 0.0
    @Volatile
    private var hasRealCoordinates: Boolean = false

    @Volatile
    private var lastBroadcastTime: Long = 0L
    @Volatile
    private var lastBroadcastLat: Double = 0.0
    @Volatile
    private var lastBroadcastLon: Double = 0.0

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .writeTimeout(6, TimeUnit.SECONDS)
            .build()
    }

    // Надежный глобальный открытый канал реального времени для синхронизации флота пользователей
    private val cloudRelayUrl = "https://ntfy.sh/geoshtorm_marine_fleet_v2_sync_prod"

    init {
        loadCachedUsers()
        refreshLocation()
        startPeriodicSync()
    }

    companion object {
        @Volatile
        private var instance: DeviceUserRepository? = null

        fun getInstance(context: Context): DeviceUserRepository {
            return instance ?: synchronized(this) {
                instance ?: DeviceUserRepository(context).also { instance = it }
            }
        }
    }

    /**
     * Немедленно опрашивает ВСЕ системные провайдеры геолокации для быстрого получения координат
     * при первой установке на новом устройстве.
     */
    @SuppressLint("MissingPermission")
    fun refreshLocation() {
        try {
            val hasFine = ContextCompat.checkSelfPermission(
                appContext,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            val hasCoarse = ContextCompat.checkSelfPermission(
                appContext,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED

            if (!hasFine && !hasCoarse) return

            val locManager = appContext.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

            // 1. Проверяем кэшированные последние координаты из всех провайдеров
            if (locManager != null) {
                val lastGps = try { locManager.getLastKnownLocation(LocationManager.GPS_PROVIDER) } catch (e: Throwable) { null }
                val lastNet = try { locManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) } catch (e: Throwable) { null }
                val lastPassive = try { locManager.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER) } catch (e: Throwable) { null }

                val best = listOfNotNull(lastGps, lastNet, lastPassive)
                    .filter { it.latitude != 0.0 && it.longitude != 0.0 }
                    .maxByOrNull { it.time }

                if (best != null) {
                    applyNewCoordinates(best.latitude, best.longitude, (best.speed * 3.6).toDouble(), best.bearing.toDouble())
                }
            }

            // 2. Опрашиваем FusedLocationClient (быстрый кэш и текущая позиция)
            try {
                val fused = LocationServices.getFusedLocationProviderClient(appContext)
                fused.lastLocation.addOnSuccessListener { loc: Location? ->
                    if (loc != null && loc.latitude != 0.0 && loc.longitude != 0.0) {
                        applyNewCoordinates(loc.latitude, loc.longitude, (loc.speed * 3.6).toDouble(), loc.bearing.toDouble())
                    }
                }
                fused.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null).addOnSuccessListener { loc: Location? ->
                    if (loc != null && loc.latitude != 0.0 && loc.longitude != 0.0) {
                        applyNewCoordinates(loc.latitude, loc.longitude, (loc.speed * 3.6).toDouble(), loc.bearing.toDouble())
                    }
                }
            } catch (e: Throwable) {}

            // 3. Подключаем слушатели на случай холодного старта нового телефона (Network и GPS)
            if (locManager != null) {
                val listener = object : LocationListener {
                    override fun onLocationChanged(loc: Location) {
                        if (loc.latitude != 0.0 && loc.longitude != 0.0) {
                            applyNewCoordinates(loc.latitude, loc.longitude, (loc.speed * 3.6).toDouble(), loc.bearing.toDouble())
                        }
                    }
                    @Deprecated("Deprecated in Java")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {}
                }

                if (locManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    try {
                        locManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 2000L, 1f, listener, Looper.getMainLooper())
                    } catch (e: Throwable) {}
                }
                if (locManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    try {
                        locManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2000L, 1f, listener, Looper.getMainLooper())
                    } catch (e: Throwable) {}
                }
            }
        } catch (e: Throwable) {
            Log.w("DeviceUserRepo", "refreshLocation exception: ${e.message}")
        }
    }

    private fun getOrCreateDeviceId(): String {
        val existing = prefs.getString("my_device_uuid", null)
        if (!existing.isNullOrBlank()) return existing
        val newId = "dev_" + UUID.randomUUID().toString().replace("-", "").take(12)
        prefs.edit().putString("my_device_uuid", newId).apply()
        return newId
    }

    fun updateMyLocation(
        latitude: Double,
        longitude: Double,
        speedKmh: Double = 0.0,
        heading: Double = 0.0
    ) {
        if (latitude == 0.0 && longitude == 0.0) return
        applyNewCoordinates(latitude, longitude, speedKmh, heading)
    }

    private fun applyNewCoordinates(
        latitude: Double,
        longitude: Double,
        speedKmh: Double,
        heading: Double
    ) {
        lastLat = latitude
        lastLon = longitude
        lastSpeedKmh = speedKmh
        lastHeading = heading
        hasRealCoordinates = true

        scope.launch {
            broadcastMyLocationToCloud()
            fetchUsersFromCloud()
        }
    }

    fun forceSyncNow() {
        scope.launch {
            if (hasRealCoordinates) {
                broadcastMyLocationToCloud(force = true)
            }
            fetchUsersFromCloud()
        }
    }

    /**
     * Фоновая периодическая синхронизация (каждые 4 секунды)
     */
    private fun startPeriodicSync() {
        scope.launch {
            while (isActive) {
                try {
                    if (hasRealCoordinates) {
                        broadcastMyLocationToCloud()
                    }
                    fetchUsersFromCloud()
                } catch (e: Throwable) {
                    Log.w("DeviceUserRepo", "Sync cycle warning: ${e.message}")
                }
                delay(4_000)
            }
        }
    }

    /**
     * Отправляет местоположение и модель этого телефона в облако с защитой от флуда
     */
    private suspend fun broadcastMyLocationToCloud(force: Boolean = false) = withContext(Dispatchers.IO) {
        if (!hasRealCoordinates || (lastLat == 0.0 && lastLon == 0.0)) return@withContext

        val now = System.currentTimeMillis()
        val timeSinceLast = now - lastBroadcastTime
        val distMoved = if (lastBroadcastLat != 0.0 && lastBroadcastLon != 0.0) {
            DeviceUser.calculateDistanceMeters(lastBroadcastLat, lastBroadcastLon, lastLat, lastLon)
        } else {
            100f
        }

        // Дросселирование: отправляем не чаще одного раза в 3 секунды, если устройство не сдвинулось
        if (!force && timeSinceLast < 3000L && distMoved < 2.0f) {
            return@withContext
        }

        lastBroadcastTime = now
        lastBroadcastLat = lastLat
        lastBroadcastLon = lastLon

        try {
            val battery = DeviceUser.getDeviceBatteryPercent(appContext)
            val jsonPayload = JSONObject().apply {
                put("deviceId", myDeviceId)
                put("phoneName", myPhoneName)
                put("manufacturer", myManufacturer)
                put("model", myModel)
                put("androidVersion", myAndroidVersion)
                put("latitude", lastLat)
                put("longitude", lastLon)
                put("speedKmh", lastSpeedKmh)
                put("bearing", lastHeading)
                put("batteryPercent", battery)
                put("lastSeenTimestamp", now)
                put("statusText", "В сети")
            }.toString()

            val request = Request.Builder()
                .url(cloudRelayUrl)
                .post(jsonPayload.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            httpClient.newCall(request).execute().use { response ->
                // Response body is closed automatically
            }
        } catch (e: Throwable) {
            Log.d("DeviceUserRepo", "Cloud broadcast fallback: ${e.message}")
        }
    }

    /**
     * Загружает всех активных реальных пользователей из сети
     */
    private suspend fun fetchUsersFromCloud() = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        try {
            val pollUrl = "$cloudRelayUrl/json?poll=1&since=all"
            val request = Request.Builder()
                .url(pollUrl)
                .get()
                .build()

            httpClient.newCall(request).execute().use { response ->
                val inputStream = response.body?.byteStream()
                if (inputStream != null) {
                    val reader = BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8))
                    reader.useLines { lines ->
                        lines.forEach { line ->
                            val trimmed = line.trim()
                            if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
                                try {
                                    val eventObj = JSONObject(trimmed)
                                    val event = eventObj.optString("event", "")
                                    if (event == "message" || !eventObj.has("event")) {
                                        val msgContent = if (eventObj.has("message")) {
                                            eventObj.optString("message", "")
                                        } else {
                                            trimmed
                                        }

                                        if (msgContent.startsWith("{")) {
                                            val obj = JSONObject(msgContent)
                                            val devId = obj.optString("deviceId", "")
                                            val lat = obj.optDouble("latitude", 0.0)
                                            val lon = obj.optDouble("longitude", 0.0)
                                            val timestamp = obj.optLong("lastSeenTimestamp", now)

                                            // Фильтруем валидные координаты и таймстемпы за последние 24 часа
                                            val timeDiff = abs(now - timestamp)
                                            if (devId.isNotBlank() && lat != 0.0 && lon != 0.0 && timeDiff < 86_400_000L) {
                                                val isMe = devId == myDeviceId
                                                val rawManuf = obj.optString("manufacturer", "Android")
                                                val rawModel = obj.optString("model", "Device")
                                                val friendlyModel = DeviceUser.formatMarketingPhoneName(rawManuf, rawModel)
                                                val incomingName = obj.optString("phoneName", "")
                                                val resolvedPhoneName = if (incomingName.isNotBlank() && incomingName != "Android Смартфон" && !incomingName.endsWith(" Device")) {
                                                    incomingName
                                                } else {
                                                    friendlyModel
                                                }

                                                val candidate = DeviceUser(
                                                    deviceId = devId,
                                                    phoneName = resolvedPhoneName,
                                                    manufacturer = rawManuf,
                                                    model = rawModel,
                                                    androidVersion = obj.optString("androidVersion", "Android"),
                                                    customName = obj.optString("customName", ""),
                                                    latitude = lat,
                                                    longitude = lon,
                                                    speedKmh = obj.optDouble("speedKmh", 0.0),
                                                    bearing = obj.optDouble("bearing", 0.0),
                                                    batteryPercent = obj.optInt("batteryPercent", 90),
                                                    lastSeenTimestamp = timestamp,
                                                    isMyDevice = isMe,
                                                    statusText = if (isMe) "Мой телефон" else "В сети"
                                                )

                                                if (!isMe && !devId.startsWith("peer_") && !devId.startsWith("sim_") && !devId.startsWith("fake")) {
                                                    val existing = fleetMap[devId]
                                                    val isBrandNew = existing == null
                                                    if (existing == null || candidate.lastSeenTimestamp >= existing.lastSeenTimestamp) {
                                                        fleetMap[devId] = candidate
                                                        if (isBrandNew) {
                                                            _newUserDiscoveredEvent.tryEmit(candidate)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } catch (e: Throwable) {
                                    // Ignore individual malformed message lines
                                }
                            }
                        }
                    }
                }
            }
        } catch (e: Throwable) {
            Log.d("DeviceUserRepo", "Fetch cloud users error: ${e.message}")
        }

        // Очищаем устаревшие записи старше 24 часов
        fleetMap.entries.removeIf { (abs(now - it.value.lastSeenTimestamp) > 86_400_000L) }

        val combined = mutableListOf<DeviceUser>()

        // 1. Мое собственное реальное устройство
        if (hasRealCoordinates && lastLat != 0.0 && lastLon != 0.0) {
            val myUser = DeviceUser(
                deviceId = myDeviceId,
                phoneName = myPhoneName,
                manufacturer = myManufacturer,
                model = myModel,
                androidVersion = myAndroidVersion,
                latitude = lastLat,
                longitude = lastLon,
                speedKmh = lastSpeedKmh,
                bearing = lastHeading,
                batteryPercent = DeviceUser.getDeviceBatteryPercent(appContext),
                lastSeenTimestamp = System.currentTimeMillis(),
                isMyDevice = true,
                statusText = "Ваш телефон (вы здесь)"
            )
            combined.add(myUser)
        }

        // 2. Все реальные телефоны других пользователей из накопленного флота
        val otherRemote = fleetMap.values
            .filter { !it.isMyDevice && !it.deviceId.startsWith("peer_") && !it.deviceId.startsWith("sim_") && !it.deviceId.startsWith("fake") }
            .sortedByDescending { it.lastSeenTimestamp }

        combined.addAll(otherRemote)

        withContext(Dispatchers.Main) {
            _usersList.value = combined
        }
        cacheUsers(combined)
    }

    private fun cacheUsers(list: List<DeviceUser>) {
        try {
            val arr = JSONArray()
            list.forEach { u ->
                val obj = JSONObject().apply {
                    put("deviceId", u.deviceId)
                    put("phoneName", u.phoneName)
                    put("manufacturer", u.manufacturer)
                    put("model", u.model)
                    put("androidVersion", u.androidVersion)
                    put("customName", u.customName)
                    put("latitude", u.latitude)
                    put("longitude", u.longitude)
                    put("speedKmh", u.speedKmh)
                    put("bearing", u.bearing)
                    put("batteryPercent", u.batteryPercent)
                    put("lastSeenTimestamp", u.lastSeenTimestamp)
                    put("isMyDevice", u.isMyDevice)
                    put("statusText", u.statusText)
                }
                arr.put(obj)
            }
            prefs.edit().putString("cached_users_json", arr.toString()).apply()
        } catch (e: Throwable) {
            Log.w("DeviceUserRepo", "Cache write error: ${e.message}")
        }
    }

    private fun loadCachedUsers() {
        try {
            val jsonStr = prefs.getString("cached_users_json", null) ?: return
            val arr = JSONArray(jsonStr)
            val list = mutableListOf<DeviceUser>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val devId = obj.getString("deviceId")
                if (devId.startsWith("peer_") || devId.startsWith("sim_") || devId.startsWith("fake")) {
                    continue
                }
                val isMe = devId == myDeviceId
                val user = DeviceUser(
                    deviceId = devId,
                    phoneName = obj.optString("phoneName", "Смартфон"),
                    manufacturer = obj.optString("manufacturer", ""),
                    model = obj.optString("model", ""),
                    androidVersion = obj.optString("androidVersion", ""),
                    customName = obj.optString("customName", ""),
                    latitude = obj.optDouble("latitude", 0.0),
                    longitude = obj.optDouble("longitude", 0.0),
                    speedKmh = obj.optDouble("speedKmh", 0.0),
                    bearing = obj.optDouble("bearing", 0.0),
                    batteryPercent = obj.optInt("batteryPercent", 100),
                    lastSeenTimestamp = obj.optLong("lastSeenTimestamp", System.currentTimeMillis()),
                    isMyDevice = isMe,
                    statusText = obj.optString("statusText", "В сети")
                )
                if (!isMe) {
                    fleetMap[devId] = user
                }
                list.add(user)
            }
            if (list.isNotEmpty()) {
                _usersList.value = list
            }
        } catch (e: Throwable) {
            Log.w("DeviceUserRepo", "Cache read error: ${e.message}")
        }
    }
}
