package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.util.Log
import com.example.data.api.ApiClient
import com.example.data.model.MarineHotspot
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

data class ResolvedLocation(
    val latitude: Double,
    val longitude: Double,
    val displayName: String,
    val isGps: Boolean = true
)

class LocationHelper(private val context: Context) {

    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager

    fun isLocationServiceEnabled(): Boolean {
        val lm = locationManager ?: return false
        return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            lm.isLocationEnabled
        } else {
            lm.isProviderEnabled(LocationManager.GPS_PROVIDER) || lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        }
    }

    fun hasLocationPermission(): Boolean {
        val fine = androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        val coarse = androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun isGeolocationFullyActive(): Boolean {
        return hasLocationPermission() && isLocationServiceEnabled()
    }

    companion object {
        fun hasLocationPermission(context: Context): Boolean {
            val fine = androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            val coarse = androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            return fine || coarse
        }

        fun isLocationServiceEnabled(context: Context): Boolean {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
            return if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                lm.isLocationEnabled
            } else {
                lm.isProviderEnabled(LocationManager.GPS_PROVIDER) || lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
            }
        }

        fun isGeolocationFullyActive(context: Context): Boolean {
            return hasLocationPermission(context) && isLocationServiceEnabled(context)
        }
    }

    private val fusedLocationClient: FusedLocationProviderClient? by lazy {
        try {
            LocationServices.getFusedLocationProviderClient(context)
        } catch (e: Throwable) {
            null
        }
    }

    /**
     * Continuous real-time high-accuracy location flow for instant movement detection and speed tracking.
     * Uses FusedLocationProviderClient exclusively when available to prevent conflicting provider jitter.
     */
    @SuppressLint("MissingPermission")
    fun getLocationUpdates(intervalMs: Long = 1000L): Flow<Location> = callbackFlow {
        val client = fusedLocationClient
        var fusedCallback: LocationCallback? = null
        var managerListener: LocationListener? = null
        var lastEmittedLoc: Location? = null

        try {
            if (client != null) {
                val req = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, intervalMs)
                    .setMinUpdateIntervalMillis(500L)
                    .setMinUpdateDistanceMeters(0f)
                    .build()

                fusedCallback = object : LocationCallback() {
                    override fun onLocationResult(result: LocationResult) {
                        val loc = result.lastLocation ?: return
                        // Reject gross outliers (e.g. accuracy > 35m if we already have a fix)
                        if (loc.hasAccuracy() && loc.accuracy > 35.0f && lastEmittedLoc != null) {
                            return
                        }
                        lastEmittedLoc = loc
                        trySend(loc)
                    }
                }
                client.requestLocationUpdates(req, fusedCallback, Looper.getMainLooper())
            } else {
                // Fallback for devices without Google Play Services
                locationManager?.let { mgr ->
                    managerListener = object : LocationListener {
                        override fun onLocationChanged(location: Location) {
                            if (location.hasAccuracy() && location.accuracy > 35.0f && lastEmittedLoc != null) {
                                return
                            }
                            lastEmittedLoc = location
                            trySend(location)
                        }
                        @Deprecated("Deprecated in Java")
                        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                        override fun onProviderEnabled(provider: String) {}
                        override fun onProviderDisabled(provider: String) {}
                    }
                    if (mgr.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                        try {
                            mgr.requestLocationUpdates(LocationManager.GPS_PROVIDER, intervalMs, 0f, managerListener!!, Looper.getMainLooper())
                        } catch (e: Throwable) {}
                    } else if (mgr.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                        try {
                            mgr.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, intervalMs, 0f, managerListener!!, Looper.getMainLooper())
                        } catch (e: Throwable) {}
                    }
                }
            }
        } catch (e: Throwable) {
            Log.e("LocationHelper", "Failed to start location updates", e)
        }

        awaitClose {
            try {
                fusedCallback?.let { client?.removeLocationUpdates(it) }
                managerListener?.let { locationManager?.removeUpdates(it) }
            } catch (e: Throwable) {}
        }
    }

    /**
     * Gets the best current location across Fused Location, Hardware GPS, Cellular/Wi-Fi Network,
     * or IP Geolocation fallback when GPS is not granted/available.
     * Prioritizes pinpoint accuracy on launch.
     */
    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): Location? = withContext(Dispatchers.IO) {
        // 1. Try to get high-accuracy device location first for true pinpoint precision
        val deviceLocation = tryGetDeviceLocation()
        if (deviceLocation != null) {
            return@withContext deviceLocation
        }

        // 2. If fresh device fix was not acquired, check cached system location
        val lastKnown = getLastKnownSystemLocation()
        if (lastKnown != null) {
            return@withContext lastKnown
        }

        // 3. Fallback to IP Geolocation
        val ipLocation = tryGetIpLocation()
        if (ipLocation != null) {
            return@withContext ipLocation
        }

        return@withContext null
    }

    @SuppressLint("MissingPermission")
    private suspend fun tryGetDeviceLocation(): Location? {
        // 1. Try FusedLocationProviderClient with HIGH_ACCURACY first for real-time pinpoint precision
        val fusedLoc = withTimeoutOrNull(4000L) {
            suspendCancellableCoroutine<Location?> { continuation ->
                try {
                    val client = fusedLocationClient
                    if (client == null) {
                        continuation.resume(null)
                        return@suspendCancellableCoroutine
                    }
                    val cts = CancellationTokenSource()
                    client.getCurrentLocation(
                        Priority.PRIORITY_HIGH_ACCURACY,
                        cts.token
                    ).addOnSuccessListener { loc ->
                        if (loc != null) continuation.resume(loc)
                        else {
                            client.lastLocation.addOnSuccessListener { lastLoc ->
                                continuation.resume(lastLoc)
                            }.addOnFailureListener {
                                continuation.resume(null)
                            }
                        }
                    }.addOnFailureListener {
                        continuation.resume(null)
                    }

                    continuation.invokeOnCancellation {
                        cts.cancel()
                    }
                } catch (e: Throwable) {
                    continuation.resume(null)
                }
            }
        }
        if (fusedLoc != null) return fusedLoc

        // 2. Try standard Android LocationManager (GPS_PROVIDER & NETWORK_PROVIDER)
        val managerLoc = withTimeoutOrNull(3000L) {
            suspendCancellableCoroutine<Location?> { continuation ->
                try {
                    val mgr = locationManager
                    if (mgr == null) {
                        continuation.resume(null)
                        return@suspendCancellableCoroutine
                    }

                    val providers = listOfNotNull(
                        LocationManager.GPS_PROVIDER.takeIf { mgr.isProviderEnabled(it) },
                        LocationManager.NETWORK_PROVIDER.takeIf { mgr.isProviderEnabled(it) },
                        LocationManager.PASSIVE_PROVIDER
                    )

                    if (providers.isEmpty()) {
                        continuation.resume(null)
                        return@suspendCancellableCoroutine
                    }

                    var hasResumed = false
                    val listener = object : LocationListener {
                        override fun onLocationChanged(location: Location) {
                            if (!hasResumed) {
                                hasResumed = true
                                mgr.removeUpdates(this)
                                continuation.resume(location)
                            }
                        }
                        @Deprecated("Deprecated in Java")
                        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                        override fun onProviderEnabled(provider: String) {}
                        override fun onProviderDisabled(provider: String) {}
                    }

                    for (provider in providers) {
                        try {
                            mgr.requestSingleUpdate(provider, listener, Looper.getMainLooper())
                        } catch (e: Throwable) {
                            // ignore individual provider failures
                        }
                    }

                    continuation.invokeOnCancellation {
                        try {
                            mgr.removeUpdates(listener)
                        } catch (e: Throwable) {}
                    }
                } catch (e: Throwable) {
                    continuation.resume(null)
                }
            }
        }
        if (managerLoc != null) return managerLoc

        // 3. Fallback to cached last known system location
        return getLastKnownSystemLocation()
    }

    @SuppressLint("MissingPermission")
    fun getLastKnownSystemLocation(): Location? {
        try {
            val mgr = locationManager ?: return null
            var bestLoc: Location? = null

            val providers = listOf(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER
            )

            for (provider in providers) {
                try {
                    val loc = mgr.getLastKnownLocation(provider)
                    if (loc != null) {
                        if (bestLoc == null || loc.time > bestLoc.time || loc.accuracy < bestLoc.accuracy) {
                            bestLoc = loc
                        }
                    }
                } catch (e: Throwable) {}
            }
            return bestLoc
        } catch (e: Throwable) {
            return null
        }
    }

    private fun isLocationFresh(location: Location): Boolean {
        val ageMs = System.currentTimeMillis() - location.time
        val isAccurate = location.accuracy > 0f && location.accuracy <= 250f
        return ageMs < 60 * 1000 && isAccurate
    }

    /**
     * IP Geolocation fallback when GPS permission is denied or running on devices without GPS.
     */
    suspend fun tryGetIpLocation(): Location? = withContext(Dispatchers.IO) {
        try {
            val ipResp = ApiClient.ipLocationService.getIpLocation()
            val lat = ipResp.latitude ?: ipResp.lat
            val lon = ipResp.longitude ?: ipResp.lon
            if (lat != null && lon != null) {
                val loc = Location("ip_geolocation").apply {
                    latitude = lat
                    longitude = lon
                    time = System.currentTimeMillis()
                }
                return@withContext loc
            }
        } catch (e: Throwable) {
            Log.w("LocationHelper", "IP Geolocation fallback failed: ${e.message}")
        }
        return@withContext null
    }

    /**
     * Resolves human-friendly City, Country, Coast, Sea, or Hotspot name in the selected language.
     */
    suspend fun resolveLocationName(
        latitude: Double,
        longitude: Double,
        language: AppLanguage,
        popularHotspots: List<MarineHotspot> = emptyList()
    ): String = withContext(Dispatchers.IO) {
        val langCode = language.code

        // 1. OpenStreetMap Nominatim Reverse Geocoding (Outstanding worldwide city/town/village/municipality coverage)
        try {
            val nominatim = ApiClient.nominatimService.reverseGeocode(
                latitude = latitude,
                longitude = longitude,
                acceptLanguage = langCode
            )
            val addr = nominatim.address
            if (addr != null) {
                val city = addr.city
                    ?: addr.town
                    ?: addr.village
                    ?: addr.municipality
                    ?: addr.suburb
                    ?: addr.county
                val country = addr.country
                val seaOrWater = addr.sea ?: addr.bay ?: addr.bodyOfWater
                val state = addr.state ?: addr.region

                if (!city.isNullOrBlank() && !country.isNullOrBlank()) {
                    return@withContext "$city, $country"
                } else if (!city.isNullOrBlank()) {
                    return@withContext if (!state.isNullOrBlank() && city != state) "$city, $state" else city
                } else if (!seaOrWater.isNullOrBlank() && !country.isNullOrBlank()) {
                    return@withContext "$seaOrWater ($country)"
                } else if (!seaOrWater.isNullOrBlank()) {
                    return@withContext seaOrWater
                } else if (!state.isNullOrBlank() && !country.isNullOrBlank()) {
                    return@withContext "$state, $country"
                } else if (!country.isNullOrBlank()) {
                    return@withContext country
                }
            }
            if (!nominatim.name.isNullOrBlank()) {
                return@withContext nominatim.name
            }
        } catch (e: Throwable) {
            Log.d("LocationHelper", "Nominatim reverse geocode error: ${e.message}")
        }

        // 2. BigDataCloud Online Reverse Geocoding API
        try {
            val geoDto = ApiClient.reverseGeocodingService.reverseGeocode(
                latitude = latitude,
                longitude = longitude,
                localityLanguage = langCode
            )
            val city = geoDto.city?.ifBlank { null }
                ?: geoDto.locality?.ifBlank { null }
            val region = geoDto.principalSubdivision?.ifBlank { null }
            val country = geoDto.countryName?.ifBlank { null }

            if (!city.isNullOrBlank() && !country.isNullOrBlank()) {
                return@withContext "$city, $country"
            } else if (!city.isNullOrBlank()) {
                return@withContext if (!region.isNullOrBlank() && city != region) "$city, $region" else city
            } else if (!region.isNullOrBlank() && !country.isNullOrBlank()) {
                return@withContext "$region, $country"
            } else if (!country.isNullOrBlank()) {
                return@withContext country
            }
        } catch (e: Throwable) {
            Log.d("LocationHelper", "BigDataCloud reverse geocode error: ${e.message}")
        }

        // 3. Android System Geocoder
        try {
            if (Geocoder.isPresent()) {
                val targetLocale = when (language) {
                    AppLanguage.RUSSIAN -> Locale("ru", "RU")
                    AppLanguage.ENGLISH -> Locale("en", "US")
                    AppLanguage.GEORGIAN -> Locale("ka", "GE")
                }
                val geocoder = Geocoder(context, targetLocale)
                val addresses: List<Address>? = geocoder.getFromLocation(latitude, longitude, 1)
                if (!addresses.isNullOrEmpty()) {
                    val addr = addresses[0]
                    val city = addr.locality
                        ?: addr.subAdminArea
                        ?: addr.adminArea
                        ?: addr.featureName
                    val country = addr.countryName

                    if (!city.isNullOrBlank() && !country.isNullOrBlank()) {
                        return@withContext "$city, $country"
                    } else if (!city.isNullOrBlank()) {
                        return@withContext city
                    } else if (!country.isNullOrBlank()) {
                        return@withContext country
                    }
                }
            }
        } catch (e: Throwable) {
            Log.d("LocationHelper", "Android Geocoder error: ${e.message}")
        }

        // 4. If out at open sea / water without town name, find the CLOSEST marine hotspot
        if (popularHotspots.isNotEmpty()) {
            val nearestSpotWithDistance = popularHotspots.map { spot ->
                Pair(spot, MarineUtils.calculateDistanceKm(latitude, longitude, spot.latitude, spot.longitude))
            }.minByOrNull { it.second }

            if (nearestSpotWithDistance != null) {
                val (spot, dist) = nearestSpotWithDistance
                if (dist <= 15.0) {
                    return@withContext "${spot.getName(language)} (${spot.getSeaName(language)})"
                } else if (dist <= 75.0) {
                    return@withContext when (language) {
                        AppLanguage.RUSSIAN -> "Р-н ${spot.nameRu}, ${spot.seaNameRu}"
                        AppLanguage.ENGLISH -> "Near ${spot.nameEn}, ${spot.seaNameEn}"
                        AppLanguage.GEORGIAN -> "${spot.nameKa}-ს მიდამოები, ${spot.seaNameKa}"
                    }
                }
            }
        }

        // 5. Coordinates formatted in selected language
        return@withContext MarineUtils.formatCoordinateName(latitude, longitude, language)
    }
}
