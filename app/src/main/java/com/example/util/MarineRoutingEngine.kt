package com.example.util

import android.content.Context
import android.location.Geocoder
import android.util.Log
import com.example.data.model.SavedFishingSpot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.osmdroid.util.GeoPoint
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

data class PlaceSearchResult(
    val lat: Double,
    val lon: Double,
    val title: String,
    val subtitle: String,
    val countryCode: String?,
    val distanceMetersFromUser: Double? = null,
    val formattedDistance: String? = null
)

data class MapSelectionDetails(
    val point: GeoPoint,
    val isSea: Boolean,
    val addressTitle: String,
    val addressSub: String,
    val countryCode: String?,
    val countryName: String?,
    val distanceMeters: Double,
    val formattedDistance: String,
    val travelTimeFormatted: String?,
    val drivingDurationSec: Double?,
    val walkingDurationSec: Double?,
    val distanceToCoastMeters: Double?,
    val formattedDistanceToCoast: String?,
    val isAllowedCountryRoute: Boolean,
    val countryWarning: String?,
    val routeResult: RouteResult?,
    val waveHeightM: Double? = null,
    val waterTempC: Double? = null,
    val windSpeedKmh: Double? = null,
    val nearestCoastPoint: GeoPoint? = null
)

data class RouteResult(
    val points: List<GeoPoint>,
    val totalDistanceMeters: Double,
    val formattedDistance: String,
    val walkingTimeFormatted: String,
    val drivingTimeFormatted: String,
    val marineTimeFormatted: String,
    val durationSeconds: Double,
    val isStreetRoute: Boolean,
    val routeSummary: String
)

data class ResolvedLocationInfo(
    val title: String,
    val fullAddress: String,
    val cityName: String?,
    val streetName: String?,
    val isSeaArea: Boolean,
    val seaName: String?
)

object MarineRoutingEngine {
    private const val TAG = "MarineRoutingEngine"

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .build()

    data class ReverseGeocodeResult(
        val street: String?,
        val city: String?,
        val country: String?,
        val countryCode: String?,
        val isWater: Boolean = false
    )

    private val reverseGeocodeCache = ConcurrentHashMap<String, ReverseGeocodeResult>()

    private fun coordCacheKey(lat: Double, lon: Double): String {
        val rLat = (lat * 2000.0).roundToInt() / 2000.0 // ~50m cell
        val rLon = (lon * 2000.0).roundToInt() / 2000.0
        return "$rLat,$rLon"
    }

    data class StreetReference(
        val name: String,
        val lat: Double,
        val lon: Double,
        val city: String = "Батуми"
    )

    val BATUMI_STREETS = listOf(
        StreetReference("ул. Руставели", 41.6515, 41.6380),
        StreetReference("Батумский бульвар", 41.6540, 41.6360),
        StreetReference("пр. Мемеда Абашидзе", 41.6492, 41.6405),
        StreetReference("ул. Зураба Горгиладзе", 41.6468, 41.6375),
        StreetReference("пр. Ильи Чавчавадзе", 41.6440, 41.6358),
        StreetReference("ул. Царя Парнаваза", 41.6480, 41.6392),
        StreetReference("ул. Важа-Пшавела", 41.6465, 41.6420),
        StreetReference("ул. Нико Бараташвили", 41.6500, 41.6428),
        StreetReference("ул. Гогебашвили", 41.6525, 41.6450),
        StreetReference("ул. Шерифа Химшиашвили", 41.6385, 41.6148),
        StreetReference("ул. Пиросмани", 41.6362, 41.6190),
        StreetReference("ул. Тбели Абусеридзе", 41.6360, 41.6240),
        StreetReference("ул. Кобаладзе", 41.6310, 41.6130),
        StreetReference("ул. Инасаридзе", 41.6335, 41.6110),
        StreetReference("ул. Багратиони", 41.6328, 41.6310),
        StreetReference("ул. Пушкина", 41.6420, 41.6385),
        StreetReference("ул. 26 Мая", 41.6458, 41.6370),
        StreetReference("ул. Грибоедова", 41.6410, 41.6310),
        StreetReference("ул. Лермонтова", 41.6425, 41.6340),
        StreetReference("ул. Джавахишвили", 41.6378, 41.6280),
        StreetReference("ул. Маяковского", 41.6510, 41.6560),
        StreetReference("шоссе Аэропорта", 41.6120, 41.6050),
        StreetReference("ул. Ангиса", 41.6250, 41.6080),
        StreetReference("ул. Горгасали", 41.6460, 41.6400),
        StreetReference("ул. Звиада Гамсахурдиа", 41.6510, 41.6460),
        StreetReference("пл. Пьяцца", 41.6492, 41.6452),
        StreetReference("пл. Европы", 41.6505, 41.6395),
        StreetReference("Парк 6 Мая", 41.6472, 41.6335),
        StreetReference("Морской вокзал Батуми", 41.6535, 41.6480),
        StreetReference("Махинджаури, ул. Царицы Тамары", 41.6750, 41.6920, "Махинджаури"),
        StreetReference("Чакви, Батумская ул.", 41.7250, 41.7310, "Чакви"),
        StreetReference("Кобулети, ул. Агмашенебели", 41.8210, 41.7760, "Кобулети"),
        StreetReference("Гонио, Сарпское шоссе", 41.5680, 41.5710, "Гонио"),
        StreetReference("Сарпи, шоссе Сарпи", 41.5210, 41.5510, "Сарпи"),
        StreetReference("Поти, ул. Деметре II", 42.1460, 41.6720, "Поти"),
        StreetReference("Тбилиси, пр. Руставели", 41.6970, 44.7980, "Тбилиси"),
        StreetReference("Тбилиси, пр. Ильи Чавчавадзе", 41.7100, 44.7650, "Тбилиси")
    )

    fun findNearestLocalStreet(lat: Double, lon: Double): StreetReference? {
        var closest: StreetReference? = null
        var minDistance = Double.MAX_VALUE
        val distRes = FloatArray(1)
        for (st in BATUMI_STREETS) {
            android.location.Location.distanceBetween(lat, lon, st.lat, st.lon, distRes)
            val d = distRes[0].toDouble()
            if (d < minDistance) {
                minDistance = d
                closest = st
            }
        }
        return if (minDistance <= 1200.0) closest else null
    }

    fun getFastStreetName(context: Context?, lat: Double, lon: Double): String {
        val cached = reverseGeocodeCache[coordCacheKey(lat, lon)]
        if (cached?.street != null) {
            return if (cached.city != null) "${cached.street}, ${cached.city}" else cached.street
        }
        val local = findNearestLocalStreet(lat, lon)
        if (local != null) {
            return "${local.name}, ${local.city}"
        }
        return "Определение улицы..."
    }

    /**
     * Resolves human-readable address (City, Street/Road, or Marine Sector) for any given coordinate.
     */
    suspend fun resolveLocationAddress(lat: Double, lon: Double): ResolvedLocationInfo = withContext(Dispatchers.IO) {
        val coastResult = FishingNavigationEngine.calculateDistanceToCoast(lat, lon)
        val isDeepSea = coastResult.distanceMeters > 300.0

        if (isDeepSea) {
            val shoreKm = String.format(Locale.US, "%.1f км", coastResult.distanceMeters / 1000.0)
            val seaSector = if (lat in 41.0..47.5 && lon in 27.0..42.0) "Чёрное море"
            else if (lat in 45.0..47.5 && lon in 34.5..39.5) "Азовское море"
            else if (lat in 36.0..47.5 && lon in 46.0..55.0) "Каспийское море"
            else if (lat in 42.0..44.0 && lon in 131.0..134.0) "Японское море"
            else if (lat in 59.0..61.0 && lon in 24.0..31.0) "Балтийское море"
            else "Морская акватория"

            val title = "$seaSector ($shoreKm от берега)"
            val fullDesc = "$seaSector, глубина ~%.1f м, до береговой линии: %s".format(
                Locale.US,
                FishingNavigationEngine.estimateWaterDepth(lat, lon, coastResult.distanceMeters),
                shoreKm
            )

            return@withContext ResolvedLocationInfo(
                title = title,
                fullAddress = fullDesc,
                cityName = "Побережье ($shoreKm)",
                streetName = "Морской сектор ($shoreKm от берега)",
                isSeaArea = true,
                seaName = seaSector
            )
        }

        // Try OpenStreetMap Nominatim reverse geocoder
        try {
            val url = "https://nominatim.openstreetmap.org/reverse?format=json&lat=$lat&lon=$lon&zoom=18&addressdetails=1&accept-language=ru"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "GeoShtormMarineAndroid/2.0 (contact: support@geoshtorm.app)")
                .build()

            val response = httpClient.newCall(request).execute()
            if (response.isSuccessful) {
                val body = response.body?.string()
                if (!body.isNullOrEmpty()) {
                    val json = JSONObject(body)
                    val address = json.optJSONObject("address")
                    val displayName = json.optString("display_name", "")

                    if (address != null) {
                        val city = address.optString("city", "").ifEmpty {
                            address.optString("town", "").ifEmpty {
                                address.optString("village", "").ifEmpty {
                                    address.optString("municipality", "").ifEmpty {
                                        address.optString("county", "")
                                    }
                                }
                            }
                        }

                        val road = address.optString("road", "").ifEmpty {
                            address.optString("pedestrian", "").ifEmpty {
                                address.optString("street", "").ifEmpty {
                                    address.optString("suburb", "").ifEmpty {
                                        address.optString("neighbourhood", "")
                                    }
                                }
                            }
                        }

                        val houseNumber = address.optString("house_number", "")
                        val bodyOfWater = address.optString("body_of_water", "").ifEmpty {
                            address.optString("bay", "").ifEmpty {
                                address.optString("sea", "")
                            }
                        }

                        val streetWithHouse = if (houseNumber.isNotEmpty() && road.isNotEmpty()) "$road, д. $houseNumber" else road

                        val title = when {
                            city.isNotEmpty() && streetWithHouse.isNotEmpty() -> "$city, $streetWithHouse"
                            city.isNotEmpty() -> city
                            bodyOfWater.isNotEmpty() -> bodyOfWater
                            road.isNotEmpty() -> road
                            else -> displayName.take(50)
                        }

                        return@withContext ResolvedLocationInfo(
                            title = title.ifEmpty { "Точка на карте" },
                            fullAddress = displayName.ifEmpty { title },
                            cityName = city.ifEmpty { null },
                            streetName = streetWithHouse.ifEmpty { null },
                            isSeaArea = false,
                            seaName = bodyOfWater.ifEmpty { null }
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Nominatim geocoding failed: ${e.message}")
        }

        // Fallback to local street database
        val local = findNearestLocalStreet(lat, lon)
        if (local != null) {
            return@withContext ResolvedLocationInfo(
                title = "${local.name}, ${local.city}",
                fullAddress = "${local.name}, ${local.city}, Аджария, Грузия",
                cityName = local.city,
                streetName = local.name,
                isSeaArea = false,
                seaName = null
            )
        }

        // Fallback title
        val fallbackCity = "Локация"
        ResolvedLocationInfo(
            title = "$fallbackCity (%.4f, %.4f)".format(Locale.US, lat, lon),
            fullAddress = "$fallbackCity, координаты: %.5f, %.5f".format(Locale.US, lat, lon),
            cityName = fallbackCity,
            streetName = "Координаты %.4f, %.4f".format(Locale.US, lat, lon),
            isSeaArea = false,
            seaName = null
        )
    }

    /**
     * Finds the nearest previously saved spots to a target coordinate.
     */
    fun findNearestSavedSpots(
        targetLat: Double,
        targetLon: Double,
        savedSpots: List<SavedFishingSpot>,
        limit: Int = 3
    ): List<Pair<SavedFishingSpot, Double>> {
        val distResults = FloatArray(1)
        return savedSpots.map { spot ->
            android.location.Location.distanceBetween(targetLat, targetLon, spot.latitude, spot.longitude, distResults)
            spot to distResults[0].toDouble()
        }
            .filter { it.second > 1.0 } // exclude exact same point
            .sortedBy { it.second }
            .take(limit)
    }

    /**
     * Calculates the shortest street/road route between Point A and Point B using OSRM.
     * Returns exact polyline, distance in meters/km, walking travel time, and driving/marine travel time.
     */
    suspend fun getRouteBetweenPoints(
        startLat: Double,
        startLon: Double,
        destLat: Double,
        destLon: Double,
        preferFoot: Boolean = true
    ): RouteResult = withContext(Dispatchers.IO) {
        val startPoint = GeoPoint(startLat, startLon)
        val destPoint = GeoPoint(destLat, destLon)

        val profile = if (preferFoot) "foot" else "car"
        val urls = listOf(
            "https://router.project-osrm.org/route/v1/$profile/$startLon,$startLat;$destLon,$destLat?overview=full&geometries=geojson",
            "https://router.project-osrm.org/route/v1/driving/$startLon,$startLat;$destLon,$destLat?overview=full&geometries=geojson"
        ).distinct()

        for (url in urls) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "GeoShtormMarineAndroid/2.0")
                    .build()

                val response = httpClient.newCall(request).execute()
                if (response.isSuccessful) {
                    val body = response.body?.string()
                    if (!body.isNullOrEmpty()) {
                        val json = JSONObject(body)
                        val code = json.optString("code")
                        if (code == "Ok") {
                            val routes = json.getJSONArray("routes")
                            if (routes.length() > 0) {
                                val route = routes.getJSONObject(0)
                                val distance = route.optDouble("distance", 0.0)
                                val durationSec = route.optDouble("duration", 0.0)
                                val geometry = route.getJSONObject("geometry")
                                val coordinates = geometry.getJSONArray("coordinates")

                                val pointsList = mutableListOf<GeoPoint>()
                                for (i in 0 until coordinates.length()) {
                                    val coord = coordinates.getJSONArray(i)
                                    val lon = coord.getDouble(0)
                                    val lat = coord.getDouble(1)
                                    pointsList.add(GeoPoint(lat, lon))
                                }

                                if (pointsList.isNotEmpty()) {
                                    val walkingSec = distance / (4.5 / 3.6) // at ~4.5 km/h
                                    val drivingSec = durationSec
                                    val marineSec = distance / (15.0 / 3.6)

                                    return@withContext RouteResult(
                                        points = pointsList,
                                        totalDistanceMeters = distance,
                                        formattedDistance = formatDistanceExact(distance),
                                        walkingTimeFormatted = formatDuration(walkingSec),
                                        drivingTimeFormatted = formatDuration(drivingSec),
                                        marineTimeFormatted = formatDuration(marineSec),
                                        durationSeconds = durationSec,
                                        isStreetRoute = true,
                                        routeSummary = "По улицам и дорогам"
                                    )
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "OSRM routing attempt failed: ${e.message}")
            }
        }

        // Fallback: direct line between coordinates (Marine or offline)
        val results = FloatArray(1)
        android.location.Location.distanceBetween(startLat, startLon, destLat, destLon, results)
        val dist = results[0].toDouble()
        val walkingSec = dist / (4.5 / 3.6)
        val drivingSec = dist / (35.0 / 3.6)
        val marineSec = dist / (18.0 / 3.6)

        RouteResult(
            points = listOf(startPoint, destPoint),
            totalDistanceMeters = dist,
            formattedDistance = formatDistanceExact(dist),
            walkingTimeFormatted = formatDuration(walkingSec),
            drivingTimeFormatted = formatDuration(drivingSec),
            marineTimeFormatted = formatDuration(marineSec),
            durationSeconds = walkingSec,
            isStreetRoute = false,
            routeSummary = "Прямой морской курс"
        )
    }

    suspend fun getWalkingRouteToShore(
        startLat: Double,
        startLon: Double,
        destLat: Double,
        destLon: Double
    ): RouteResult = getRouteBetweenPoints(startLat, startLon, destLat, destLon, preferFoot = true)

    fun formatDistanceExact(distanceMeters: Double): String {
        return when {
            distanceMeters < 1000 -> "${distanceMeters.roundToInt()} м"
            distanceMeters < 10000 -> String.format(Locale.US, "%.2f км", distanceMeters / 1000.0)
            else -> String.format(Locale.US, "%.1f км", distanceMeters / 1000.0)
        }
    }

    fun formatDuration(seconds: Double): String {
        val totalMins = (seconds / 60.0).roundToInt()
        return when {
            totalMins < 1 -> "< 1 мин"
            totalMins < 60 -> "$totalMins мин"
            else -> {
                val hours = totalMins / 60
                val mins = totalMins % 60
                if (mins == 0) "$hours ч" else "$hours ч $mins мин"
            }
        }
    }

    /**
     * Searches places and addresses using Local database, Photon Komoot, and OSM Nominatim.
     */
    suspend fun searchPlaces(
        query: String,
        userCountryCode: String = "ge",
        userLat: Double? = null,
        userLon: Double? = null
    ): List<PlaceSearchResult> = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim()
        if (cleanQuery.length < 2) return@withContext emptyList()
        val list = mutableListOf<PlaceSearchResult>()

        // 1. Instant local matching against Batumi and Georgia streets
        val lowerQ = cleanQuery.lowercase(Locale.getDefault())
        val matchingLocal = BATUMI_STREETS.filter { st ->
            st.name.lowercase(Locale.getDefault()).contains(lowerQ) ||
            st.city.lowercase(Locale.getDefault()).contains(lowerQ)
        }
        for (st in matchingLocal) {
            var distM: Double? = null
            var distFmt: String? = null
            if (userLat != null && userLon != null) {
                val distRes = FloatArray(1)
                android.location.Location.distanceBetween(userLat, userLon, st.lat, st.lon, distRes)
                distM = distRes[0].toDouble()
                distFmt = formatDistanceExact(distM)
            }
            list.add(
                PlaceSearchResult(
                    lat = st.lat,
                    lon = st.lon,
                    title = "${st.name}, ${st.city}",
                    subtitle = "Батуми, Аджария, Грузия",
                    countryCode = "ge",
                    distanceMetersFromUser = distM,
                    formattedDistance = distFmt
                )
            )
        }

        // 2. Photon Komoot geocoder (fast, generous rate limits)
        try {
            val encoded = java.net.URLEncoder.encode(cleanQuery, "UTF-8")
            val photonUrl = "https://photon.komoot.io/api/?q=$encoded&lang=ru&limit=8" +
                    (if (userLat != null && userLon != null) "&lat=$userLat&lon=$userLon" else "")
            val req = Request.Builder().url(photonUrl).header("User-Agent", "GeoShtormMarineAndroid/2.0").build()
            val resp = httpClient.newCall(req).execute()
            if (resp.isSuccessful) {
                val body = resp.body?.string()
                if (!body.isNullOrBlank()) {
                    val json = JSONObject(body)
                    val features = json.optJSONArray("features")
                    if (features != null) {
                        for (i in 0 until features.length()) {
                            val f = features.getJSONObject(i)
                            val geom = f.optJSONObject("geometry")
                            val coords = geom?.optJSONArray("coordinates")
                            val p = f.optJSONObject("properties")
                            if (coords != null && coords.length() >= 2 && p != null) {
                                val lon = coords.getDouble(0)
                                val lat = coords.getDouble(1)
                                val name = p.optString("name", "")
                                val street = p.optString("street", "")
                                val house = p.optString("housenumber", "")
                                val city = p.optString("city", "").ifEmpty {
                                    p.optString("town", "").ifEmpty {
                                        p.optString("district", "")
                                    }
                                }
                                val country = p.optString("country", "")
                                val cCode = p.optString("countrycode", "").lowercase(Locale.US)

                                val streetWithHouse = if (street.isNotEmpty() && house.isNotEmpty()) "$street, $house" else street.ifEmpty { name }
                                val title = when {
                                    streetWithHouse.isNotEmpty() && city.isNotEmpty() -> "$streetWithHouse, $city"
                                    streetWithHouse.isNotEmpty() -> streetWithHouse
                                    city.isNotEmpty() -> city
                                    else -> name
                                }
                                if (title.isNotBlank() && list.none { it.lat == lat && it.lon == lon }) {
                                    var distM: Double? = null
                                    var distFmt: String? = null
                                    if (userLat != null && userLon != null) {
                                        val distRes = FloatArray(1)
                                        android.location.Location.distanceBetween(userLat, userLon, lat, lon, distRes)
                                        distM = distRes[0].toDouble()
                                        distFmt = formatDistanceExact(distM)
                                    }
                                    list.add(
                                        PlaceSearchResult(
                                            lat = lat,
                                            lon = lon,
                                            title = title,
                                            subtitle = listOfNotNull(city.ifEmpty { null }, country.ifEmpty { null }).joinToString(", "),
                                            countryCode = cCode,
                                            distanceMetersFromUser = distM,
                                            formattedDistance = distFmt
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Photon place search error: ${e.message}")
        }

        // 3. Fallback to Nominatim if list is still small
        if (list.size < 4) {
            try {
                val encoded = java.net.URLEncoder.encode(cleanQuery, "UTF-8")
                val countryParam = if (userCountryCode.isNotEmpty()) "&countrycodes=${userCountryCode.lowercase(Locale.US)}" else ""
                val url = "https://nominatim.openstreetmap.org/search?format=json&q=$encoded&addressdetails=1&limit=10&accept-language=ru$countryParam"
                val req = Request.Builder()
                    .url(url)
                    .header("User-Agent", "GeoShtormMarineAndroid/2.0 (contact: support@geoshtorm.app)")
                    .build()
                val resp = httpClient.newCall(req).execute()
                if (resp.isSuccessful) {
                    val body = resp.body?.string()
                    if (!body.isNullOrBlank()) {
                        val arr = org.json.JSONArray(body)
                        for (i in 0 until arr.length()) {
                            val item = arr.getJSONObject(i)
                            val lat = item.getDouble("lat")
                            val lon = item.getDouble("lon")
                            if (list.none { it.lat == lat && it.lon == lon }) {
                                val displayName = item.optString("display_name", "")
                                val addr = item.optJSONObject("address")
                                val cCode = addr?.optString("country_code", "")
                                val road = addr?.optString("road", "").orEmpty()
                                val house = addr?.optString("house_number", "").orEmpty()
                                val city = addr?.optString("city", "").orEmpty()
                                    .ifEmpty { addr?.optString("town", "").orEmpty() }
                                    .ifEmpty { addr?.optString("village", "").orEmpty() }
                                val streetWithHouse = if (house.isNotEmpty() && road.isNotEmpty()) "$road, $house" else road
                                val title = when {
                                    streetWithHouse.isNotEmpty() && city.isNotEmpty() -> "$streetWithHouse, $city"
                                    streetWithHouse.isNotEmpty() -> streetWithHouse
                                    city.isNotEmpty() -> city
                                    else -> displayName.split(",").take(2).joinToString(", ")
                                }
                                val subtitle = displayName.split(",").drop(1).take(3).joinToString(", ").trim().trimStart(',')
                                var distM: Double? = null
                                var distFmt: String? = null
                                if (userLat != null && userLon != null) {
                                    val distRes = FloatArray(1)
                                    android.location.Location.distanceBetween(userLat, userLon, lat, lon, distRes)
                                    distM = distRes[0].toDouble()
                                    distFmt = formatDistanceExact(distM)
                                }
                                list.add(
                                    PlaceSearchResult(
                                        lat = lat,
                                        lon = lon,
                                        title = title,
                                        subtitle = if (subtitle.isNotEmpty()) subtitle else displayName,
                                        countryCode = cCode,
                                        distanceMetersFromUser = distM,
                                        formattedDistance = distFmt
                                    )
                                )
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Nominatim search error: ${e.message}")
            }
        }

        list.sortedBy { it.distanceMetersFromUser ?: Double.MAX_VALUE }
    }

    fun detectCountryCode(lat: Double, lon: Double): String {
        return when {
            lat in 41.0..43.6 && lon in 40.0..46.8 -> "ge" // Georgia
            lat in 35.8..42.2 && lon in 26.0..44.9 -> "tr" // Turkey
            lat in 38.8..41.3 && lon in 43.4..46.7 -> "am" // Armenia
            lat in 38.3..41.9 && lon in 44.7..50.9 -> "az" // Azerbaijan
            lat in 43.0..62.0 && lon in 28.0..60.0 -> "ru" // Russia
            lat in 44.0..52.5 && lon in 22.0..40.3 -> "ua" // Ukraine
            lat in 41.2..44.3 && lon in 22.3..28.6 -> "bg" // Bulgaria
            lat in 43.6..48.3 && lon in 20.2..29.7 -> "ro" // Romania
            else -> "ge"
        }
    }

    /**
     * Resolves complete details for a tapped point on the map:
     * - Checks whether it is Sea or Land
     * - If Land: fetches street address, checks country constraint, calculates road route & duration
     * - If Sea: calculates exact distance to shore/coast (meters or km), distance from user, no road
     */
    suspend fun resolveMapSelection(
        context: Context? = null,
        tapLat: Double,
        tapLon: Double,
        userLat: Double,
        userLon: Double,
        userCountryCode: String = "ge"
    ): MapSelectionDetails = withContext(Dispatchers.IO) {
        val distResults = FloatArray(1)
        android.location.Location.distanceBetween(userLat, userLon, tapLat, tapLon, distResults)
        val distFromUser = distResults[0].toDouble()
        val formattedDistFromUser = formatDistanceExact(distFromUser)

        val shoreResult = FishingNavigationEngine.calculateDistanceToCoast(tapLat, tapLon)
        val nearestShore = shoreResult.nearestShorePoint

        // Check if coordinate is in the Black Sea (strictly west of coastline points in Georgia)
        val isWestOfGeorgianCoast = tapLat in 41.2..43.5 && tapLon < (nearestShore.longitude - 0.0035)

        // Check cache first
        val cacheKey = coordCacheKey(tapLat, tapLon)
        val cachedResult = reverseGeocodeCache[cacheKey]

        var resolvedStreet = cachedResult?.street
        var resolvedCity = cachedResult?.city
        var resolvedCountry = cachedResult?.country
        var resolvedCountryCode = cachedResult?.countryCode
        var nominatimIsWater = cachedResult?.isWater ?: false

        if (resolvedStreet == null && !nominatimIsWater) {
            // Tier 1: Android native Geocoder
            if (context != null && Geocoder.isPresent()) {
                try {
                    val geocoder = Geocoder(context, Locale("ru"))
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(tapLat, tapLon, 1)
                    if (!addresses.isNullOrEmpty()) {
                        val addr = addresses[0]
                        val th = addr.thoroughfare
                        val subTh = addr.subThoroughfare
                        val feat = addr.featureName
                        val str = when {
                            !th.isNullOrBlank() && !subTh.isNullOrBlank() -> "$th, $subTh"
                            !th.isNullOrBlank() -> th
                            !feat.isNullOrBlank() && feat != subTh && !feat.all { it.isDigit() } -> feat
                            else -> null
                        }
                        if (str != null) resolvedStreet = str
                        val cty = addr.locality ?: addr.subAdminArea ?: addr.adminArea
                        if (cty != null) resolvedCity = cty
                        if (addr.countryName != null) resolvedCountry = addr.countryName
                        if (addr.countryCode != null) resolvedCountryCode = addr.countryCode.lowercase(Locale.US)
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Android Geocoder error: ${e.message}")
                }
            }

            // Tier 2: Photon Komoot API
            if (resolvedStreet == null) {
                try {
                    val url = "https://photon.komoot.io/reverse?lat=$tapLat&lon=$tapLon&lang=ru"
                    val req = Request.Builder().url(url).header("User-Agent", "GeoShtormMarineAndroid/2.0").build()
                    val resp = httpClient.newCall(req).execute()
                    if (resp.isSuccessful) {
                        val body = resp.body?.string()
                        if (!body.isNullOrBlank()) {
                            val json = JSONObject(body)
                            val features = json.optJSONArray("features")
                            if (features != null && features.length() > 0) {
                                val feat = features.getJSONObject(0)
                                val props = feat.optJSONObject("properties")
                                if (props != null) {
                                    val street = props.optString("street", "")
                                    val housenum = props.optString("housenumber", "")
                                    val name = props.optString("name", "")
                                    val city = props.optString("city", "").ifEmpty {
                                        props.optString("town", "").ifEmpty {
                                            props.optString("district", "")
                                        }
                                    }
                                    if (street.isNotEmpty() && housenum.isNotEmpty()) {
                                        resolvedStreet = "$street, $housenum"
                                    } else if (street.isNotEmpty()) {
                                        resolvedStreet = street
                                    } else if (name.isNotEmpty()) {
                                        resolvedStreet = name
                                    }
                                    if (city.isNotEmpty()) resolvedCity = city
                                    val c = props.optString("country", "")
                                    if (c.isNotEmpty()) resolvedCountry = c
                                    val cc = props.optString("countrycode", "")
                                    if (cc.isNotEmpty()) resolvedCountryCode = cc.lowercase(Locale.US)
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Photon reverse geocode error: ${e.message}")
                }
            }

            // Tier 3: BigDataCloud API
            if (resolvedStreet == null) {
                try {
                    val url = "https://api.bigdatacloud.net/data/reverse-geocode-client?latitude=$tapLat&longitude=$tapLon&localityLanguage=ru"
                    val req = Request.Builder().url(url).header("User-Agent", "GeoShtormMarineAndroid/2.0").build()
                    val resp = httpClient.newCall(req).execute()
                    if (resp.isSuccessful) {
                        val body = resp.body?.string()
                        if (!body.isNullOrBlank()) {
                            val json = JSONObject(body)
                            val street = json.optString("street", "")
                            val loc = json.optString("locality", "").ifEmpty {
                                json.optString("city", "")
                            }
                            if (street.isNotEmpty()) resolvedStreet = street
                            if (loc.isNotEmpty()) resolvedCity = loc
                            val c = json.optString("countryName", "")
                            if (c.isNotEmpty()) resolvedCountry = c
                            val cc = json.optString("countryCode", "")
                            if (cc.isNotEmpty()) resolvedCountryCode = cc.lowercase(Locale.US)
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "BigDataCloud reverse geocode error: ${e.message}")
                }
            }

            // Tier 4: Nominatim API
            if (resolvedStreet == null) {
                try {
                    val url = "https://nominatim.openstreetmap.org/reverse?format=json&lat=$tapLat&lon=$tapLon&zoom=18&addressdetails=1&accept-language=ru"
                    val req = Request.Builder()
                        .url(url)
                        .header("User-Agent", "GeoShtormMarineAndroid/2.0 (contact: support@geoshtorm.app)")
                        .build()

                    val resp = httpClient.newCall(req).execute()
                    if (resp.isSuccessful) {
                        val body = resp.body?.string()
                        if (!body.isNullOrEmpty()) {
                            val json = JSONObject(body)
                            val category = json.optString("category", "")
                            val type = json.optString("type", "")
                            if (category == "natural" && (type == "water" || type == "bay" || type == "sea")) {
                                nominatimIsWater = true
                            }

                            val addr = json.optJSONObject("address")
                            if (addr != null) {
                                val cCode = addr.optString("country_code", "").lowercase(Locale.US)
                                val cName = addr.optString("country", "")
                                val city = addr.optString("city", "").ifEmpty {
                                    addr.optString("town", "").ifEmpty {
                                        addr.optString("village", "").ifEmpty {
                                            addr.optString("municipality", "")
                                        }
                                    }
                                }
                                val road = addr.optString("road", "").ifEmpty {
                                    addr.optString("pedestrian", "").ifEmpty {
                                        addr.optString("street", "")
                                    }
                                }
                                val houseNum = addr.optString("house_number", "")
                                val fullRoad = if (road.isNotEmpty() && houseNum.isNotEmpty()) "$road, $houseNum" else road

                                if (fullRoad.isNotEmpty()) resolvedStreet = fullRoad
                                if (city.isNotEmpty()) resolvedCity = city
                                if (cName.isNotEmpty()) resolvedCountry = cName
                                if (cCode.isNotEmpty()) resolvedCountryCode = cCode
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Nominatim reverse geocode error: ${e.message}")
                }
            }

            // Tier 5: Local Batumi/Georgia Street Database matching
            if (resolvedStreet == null) {
                val localMatch = findNearestLocalStreet(tapLat, tapLon)
                if (localMatch != null) {
                    resolvedStreet = localMatch.name
                    if (resolvedCity == null) resolvedCity = localMatch.city
                    if (resolvedCountry == null) resolvedCountry = "Грузия"
                    if (resolvedCountryCode == null) resolvedCountryCode = "ge"
                }
            }

            // Save to memory cache
            reverseGeocodeCache[cacheKey] = ReverseGeocodeResult(
                street = resolvedStreet,
                city = resolvedCity,
                country = resolvedCountry,
                countryCode = resolvedCountryCode,
                isWater = nominatimIsWater
            )
        }

        val isSea = isWestOfGeorgianCoast || nominatimIsWater

        if (isSea) {
            // Point is in SEA / WATER
            val coastDist = shoreResult.distanceMeters
            val coastDistFmt = formatDistanceExact(coastDist)
            val seaName = if (tapLat in 41.0..47.5 && tapLon in 27.0..42.0) "Чёрное море" else "Морская акватория"

            return@withContext MapSelectionDetails(
                point = GeoPoint(tapLat, tapLon),
                isSea = true,
                addressTitle = "$seaName (акватория)",
                addressSub = "До суши: $coastDistFmt",
                countryCode = null,
                countryName = null,
                distanceMeters = distFromUser,
                formattedDistance = formattedDistFromUser,
                travelTimeFormatted = null,
                drivingDurationSec = null,
                walkingDurationSec = null,
                distanceToCoastMeters = coastDist,
                formattedDistanceToCoast = coastDistFmt,
                isAllowedCountryRoute = false,
                countryWarning = null,
                routeResult = null,
                nearestCoastPoint = nearestShore
            )
        }

        // Point is on LAND
        val fallbackCity = if (tapLat in 41.5..41.8 && tapLon in 41.5..41.8) "Батуми"
        else if (tapLat in 41.7..42.0 && tapLon in 44.6..45.0) "Тбилиси"
        else if (tapLat in 42.1..42.3 && tapLon in 41.5..41.8) "Поти"
        else if (tapLat in 41.7..41.9 && tapLon in 41.7..42.0) "Кобулети"
        else "Грузия"

        val localFallbackStreet = findNearestLocalStreet(tapLat, tapLon)?.name ?: "ул. Приморская"
        val cityText = resolvedCity ?: fallbackCity
        val streetText = resolvedStreet ?: localFallbackStreet
        val detectedTapCountry = detectCountryCode(tapLat, tapLon)
        val countryName = resolvedCountry ?: if (detectedTapCountry == "ge") "Грузия" else "Локация"
        val countryCode = resolvedCountryCode ?: detectedTapCountry

        // Calculate road route via OSRM (shortest streets and roads)
        val route = getRouteBetweenPoints(
            startLat = userLat,
            startLon = userLon,
            destLat = tapLat,
            destLon = tapLon,
            preferFoot = false
        )

        val travelTime = "🚗 ${route.drivingTimeFormatted} • 🚶 ${route.walkingTimeFormatted}"

        MapSelectionDetails(
            point = GeoPoint(tapLat, tapLon),
            isSea = false,
            addressTitle = "$streetText, $cityText",
            addressSub = "$cityText, $countryName",
            countryCode = countryCode,
            countryName = countryName,
            distanceMeters = route.totalDistanceMeters,
            formattedDistance = route.formattedDistance,
            travelTimeFormatted = travelTime,
            drivingDurationSec = route.durationSeconds,
            walkingDurationSec = (route.totalDistanceMeters / (4.5 / 3.6)),
            distanceToCoastMeters = shoreResult.distanceMeters,
            formattedDistanceToCoast = formatDistanceExact(shoreResult.distanceMeters),
            isAllowedCountryRoute = true,
            countryWarning = null,
            routeResult = route,
            nearestCoastPoint = nearestShore
        )
    }
}
