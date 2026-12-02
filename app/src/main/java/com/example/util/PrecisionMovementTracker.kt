package com.example.util

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import org.osmdroid.util.GeoPoint
import kotlin.math.abs
import kotlin.math.max

data class TrackPoint(
    val geoPoint: GeoPoint,
    val heading: Double,
    val speedKmh: Double,
    val timestamp: Long,
    val isArrowPoint: Boolean = false
)

data class MovementUpdate(
    val currentLatitude: Double,
    val currentLongitude: Double,
    val smoothedSpeedKmh: Double,
    val bearing: Double,
    val totalTraveledMeters: Double,
    val stepCount: Int,
    val isGpsActive: Boolean,
    val accuracyMeters: Double,
    val trackPoints: List<TrackPoint>,
    val arrowPoints: List<TrackPoint>
)

/**
 * Ultra-precise GPS Navigation Speedometer, Distance Odometer & Calibrated Step Counter.
 *
 * Accuracy Highlights:
 * 1. Guaranteed 0.0 km/h on startup, after odometer reset, and whenever stationary.
 * 2. Ignores stale cached GPS fixes, IP geolocation fixes, and coarse cell/Wi-Fi network jumps.
 * 3. Requires sustained physical displacement outside the stationary jitter radius (or consecutive
 *    high-accuracy Doppler fixes) before raising speed above 0.0 km/h.
 * 4. Automatically decays speed back to 0.0 km/h if movement stops or GPS updates pause.
 */
class PrecisionMovementTracker : SensorEventListener {

    private var smoothedLat: Double? = null
    private var smoothedLon: Double? = null
    private var lastValidLocation: Location? = null
    private var lastRecordedTimeMs: Long = 0L
    private var lastMovingTimeMs: Long = 0L

    // Stationary anchor to suppress GPS jitter when user is standing or sitting still
    private var stationaryAnchorLat: Double? = null
    private var stationaryAnchorLon: Double? = null
    private var isStationary: Boolean = true
    private var consecutiveMovingFixes: Int = 0
    private var consecutiveStationaryFixes: Int = 0

    // True GPS accumulated distance
    private var accumulatedDistanceMeters: Double = 0.0
    private var accumulatedWalkingDistanceMeters: Double = 0.0
    private var lastArrowDistanceMeters: Double = 0.0
    private var smoothedSpeedKmh: Double = 0.0
    private var currentBearing: Double = 0.0

    // Hardware Step counting & GPS fallback
    private var hasHardwareStepSensor: Boolean = false
    private var initialHardwareStepCounter: Int = -1
    private var totalHardwareSteps: Int = 0
    private var detectorStepCount: Int = 0
    private var lastStepDetectorTimeMs: Long = 0L

    private val trackHistory = mutableListOf<TrackPoint>()
    private val arrowMarkers = mutableListOf<TrackPoint>()

    fun registerSensors(context: Context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager ?: return

        // 1. First priority: Hardware Step Counter (built-in sensor hub with on-chip DSP filtering)
        val stepCounter = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        if (stepCounter != null) {
            val registered = sensorManager.registerListener(this, stepCounter, SensorManager.SENSOR_DELAY_NORMAL)
            if (registered) {
                hasHardwareStepSensor = true
                return
            }
        }

        // 2. Second priority: Hardware Step Detector
        val stepDetector = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)
        if (stepDetector != null) {
            val registered = sensorManager.registerListener(this, stepDetector, SensorManager.SENSOR_DELAY_NORMAL)
            if (registered) {
                hasHardwareStepSensor = true
                return
            }
        }

        hasHardwareStepSensor = false
    }

    fun unregisterSensors(context: Context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager ?: return
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return
        val now = System.currentTimeMillis()

        when (event.sensor.type) {
            Sensor.TYPE_STEP_COUNTER -> {
                if (event.values.isNotEmpty()) {
                    val rawSteps = event.values[0].toInt()
                    if (initialHardwareStepCounter < 0) {
                        initialHardwareStepCounter = rawSteps
                    } else if (rawSteps >= initialHardwareStepCounter) {
                        totalHardwareSteps = rawSteps - initialHardwareStepCounter
                    }
                }
            }
            Sensor.TYPE_STEP_DETECTOR -> {
                if (event.values.isNotEmpty() && event.values[0] > 0.5f) {
                    // Debounce: Human cadence cannot physically exceed 3.5 steps/second (280ms)
                    if (now - lastStepDetectorTimeMs >= 280L) {
                        lastStepDetectorTimeMs = now
                        detectorStepCount++
                    }
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    /**
     * Resets instantaneous speed cleanly to 0.0 km/h while preserving odometer totals.
     * Used on service/session startup so initial speed is always strictly zero.
     */
    fun resetSpeedOnly() {
        smoothedSpeedKmh = 0.0
        isStationary = true
        consecutiveMovingFixes = 0
        consecutiveStationaryFixes = 0
        lastValidLocation = null
        lastRecordedTimeMs = 0L
        lastMovingTimeMs = 0L
        stationaryAnchorLat = smoothedLat
        stationaryAnchorLon = smoothedLon
    }

    fun resetOdometer() {
        accumulatedDistanceMeters = 0.0
        accumulatedWalkingDistanceMeters = 0.0
        lastArrowDistanceMeters = 0.0
        initialHardwareStepCounter = -1
        totalHardwareSteps = 0
        detectorStepCount = 0
        resetSpeedOnly()
    }

    /**
     * Zeroes speed if no real movement has been observed within [maxIdleMs].
     * Returns true if speed transitioned from non-zero to 0.0.
     */
    fun decayIfIdle(maxIdleMs: Long = 4500L): Boolean {
        if (smoothedSpeedKmh > 0.0 && lastMovingTimeMs > 0L) {
            val idleMs = System.currentTimeMillis() - lastMovingTimeMs
            if (idleMs >= maxIdleMs) {
                smoothedSpeedKmh = 0.0
                isStationary = true
                consecutiveMovingFixes = 0
                consecutiveStationaryFixes = 0
                stationaryAnchorLat = smoothedLat
                stationaryAnchorLon = smoothedLon
                return true
            }
        }
        return false
    }

    fun clearTrackHistory() {
        trackHistory.clear()
        arrowMarkers.clear()
        lastArrowDistanceMeters = accumulatedDistanceMeters
    }

    fun getTrackPoints(): List<TrackPoint> = trackHistory.toList()
    fun getArrowPoints(): List<TrackPoint> = arrowMarkers.toList()
    fun getTotalDistanceMeters(): Double = accumulatedDistanceMeters

    /**
     * Total steps: either from hardware sensor if available, or derived directly
     * from actual GPS walking distance (1 step ~ 0.74m).
     */
    fun getTotalSteps(): Int {
        if (hasHardwareStepSensor) {
            val hw = if (totalHardwareSteps > 0) totalHardwareSteps else detectorStepCount
            if (hw > 0) return hw
        }
        return (accumulatedWalkingDistanceMeters / 0.74).toInt()
    }

    private fun currentSnapshot(accuracy: Double, isGpsActive: Boolean = true): MovementUpdate {
        return MovementUpdate(
            currentLatitude = smoothedLat ?: 0.0,
            currentLongitude = smoothedLon ?: 0.0,
            smoothedSpeedKmh = smoothedSpeedKmh,
            bearing = currentBearing,
            totalTraveledMeters = accumulatedDistanceMeters,
            stepCount = getTotalSteps(),
            isGpsActive = isGpsActive,
            accuracyMeters = accuracy,
            trackPoints = getTrackPoints(),
            arrowPoints = getArrowPoints()
        )
    }

    /**
     * Processes a new raw GPS fix through satellite Doppler velocity,
     * displacement gating, and stationary anti-wander filtering.
     */
    fun processLocation(rawLoc: Location): MovementUpdate {
        val now = System.currentTimeMillis()
        val accuracy = if (rawLoc.hasAccuracy() && rawLoc.accuracy > 0f) rawLoc.accuracy.toDouble() else 12.0

        // Reject stale cached fixes (> 12 seconds old) so cached locations never produce fake startup speed
        val fixAgeMs = if (rawLoc.time > 0L) now - rawLoc.time else 0L
        if (fixAgeMs > 12_000L) {
            if (smoothedLat == null || smoothedLon == null) {
                smoothedLat = rawLoc.latitude
                smoothedLon = rawLoc.longitude
                stationaryAnchorLat = rawLoc.latitude
                stationaryAnchorLon = rawLoc.longitude
            }
            decayIfIdle()
            return currentSnapshot(accuracy, isGpsActive = false).copy(
                currentLatitude = smoothedLat ?: rawLoc.latitude,
                currentLongitude = smoothedLon ?: rawLoc.longitude
            )
        }

        // Ignore coarse IP geolocation or coarse Wi-Fi/Cell network jumps for speed calculation
        val isCoarseProvider = rawLoc.provider == "ip_geolocation" ||
            (rawLoc.provider == LocationManager.NETWORK_PROVIDER && accuracy > 18.0)
        if (isCoarseProvider) {
            if (smoothedLat == null || smoothedLon == null) {
                smoothedLat = rawLoc.latitude
                smoothedLon = rawLoc.longitude
                stationaryAnchorLat = rawLoc.latitude
                stationaryAnchorLon = rawLoc.longitude
            }
            decayIfIdle()
            return currentSnapshot(accuracy, isGpsActive = false).copy(
                currentLatitude = smoothedLat ?: rawLoc.latitude,
                currentLongitude = smoothedLon ?: rawLoc.longitude
            )
        }

        // Discard fixes with excessive inaccuracy once we already have a lock
        if (accuracy > 28.0 && smoothedLat != null) {
            decayIfIdle()
            return currentSnapshot(accuracy)
        }

        // Ignore rapid duplicate updates arriving in less than 250ms
        if (lastRecordedTimeMs > 0L && (now - lastRecordedTimeMs) < 250L) {
            return currentSnapshot(accuracy)
        }

        // 1. Position Filtering (Adaptive EMA weighted by accuracy)
        val alpha = when {
            accuracy <= 5.0 -> 0.85
            accuracy <= 12.0 -> 0.65
            else -> 0.45
        }

        val filteredLat: Double
        val filteredLon: Double

        if (smoothedLat == null || smoothedLon == null) {
            filteredLat = rawLoc.latitude
            filteredLon = rawLoc.longitude
            smoothedLat = filteredLat
            smoothedLon = filteredLon
            stationaryAnchorLat = filteredLat
            stationaryAnchorLon = filteredLon
        } else {
            filteredLat = smoothedLat!! + alpha * (rawLoc.latitude - smoothedLat!!)
            filteredLon = smoothedLon!! + alpha * (rawLoc.longitude - smoothedLon!!)
            smoothedLat = filteredLat
            smoothedLon = filteredLon
        }

        // 2. High-Precision Speed Calculation via GPS Satellite Doppler & Displacement
        var calculatedBearing = currentBearing
        var stepDeltaMeters = 0.0

        val prevValidLoc = lastValidLocation
        if (prevValidLoc != null && lastRecordedTimeMs > 0L) {
            val dtSec = max(0.3, (now - lastRecordedTimeMs) / 1000.0)

            // Distance from stationary anchor to detect real departure from static bubble
            val anchorDistResults = FloatArray(1)
            Location.distanceBetween(
                stationaryAnchorLat ?: filteredLat,
                stationaryAnchorLon ?: filteredLon,
                filteredLat, filteredLon,
                anchorDistResults
            )
            val distFromAnchor = anchorDistResults[0].toDouble()

            // Distance from previous valid position
            val distResults = FloatArray(1)
            Location.distanceBetween(
                prevValidLoc.latitude, prevValidLoc.longitude,
                filteredLat, filteredLon,
                distResults
            )
            val rawDelta = distResults[0].toDouble()

            // Satellite Doppler Speed directly from GNSS receiver (m/s -> km/h), filtered for valid speed accuracy
            val hasReliableSpeedAccuracy = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && rawLoc.hasSpeedAccuracy()) {
                rawLoc.speedAccuracyMetersPerSecond <= 2.5f
            } else {
                true
            }
            val hasNativeSpeed = rawLoc.hasSpeed() && rawLoc.speed >= 0.0f && hasReliableSpeedAccuracy
            val nativeSpeedKmh = if (hasNativeSpeed) (rawLoc.speed * 3.6).toDouble() else 0.0

            // Calculated displacement speed (km/h)
            val displacementSpeedKmh = if (dtSec in 0.3..8.0 && rawDelta >= 1.2) {
                (rawDelta / dtSec) * 3.6
            } else 0.0

            // Physical plausibility cap (200 km/h max)
            val validDisplacementKmh = if (displacementSpeedKmh <= 200.0) displacementSpeedKmh else 0.0

            // Stationary bubble radius scaled to GPS accuracy (minimum 5.0m to absorb GNSS drift)
            val stationaryJitterRadius = max(5.0, accuracy * 0.65).coerceIn(5.0, 22.0)

            if (isStationary) {
                // Require genuine real-world movement (displacement outside jitter bubble OR strong consecutive Doppler with delta)
                val movedOutsideBubble = distFromAnchor >= stationaryJitterRadius && validDisplacementKmh >= 1.2
                val strongConsecutiveDoppler = hasNativeSpeed && nativeSpeedKmh >= 2.2 && accuracy <= 15.0 && rawDelta >= 0.8

                if (movedOutsideBubble || strongConsecutiveDoppler) {
                    consecutiveMovingFixes++
                } else {
                    consecutiveMovingFixes = 0
                }

                // Require at least 2 consecutive moving fixes before leaving 0.0 km/h
                if (consecutiveMovingFixes < 2) {
                    smoothedSpeedKmh = 0.0
                    stepDeltaMeters = 0.0
                    isStationary = true
                } else {
                    // Confirmed breakout from stationary -> Moving!
                    isStationary = false
                    consecutiveStationaryFixes = 0
                    lastMovingTimeMs = now
                    stationaryAnchorLat = filteredLat
                    stationaryAnchorLon = filteredLon

                    val targetSpeed = when {
                        hasNativeSpeed && nativeSpeedKmh >= 1.0 && accuracy <= 20.0 -> nativeSpeedKmh.coerceAtMost(200.0)
                        validDisplacementKmh >= 1.2 -> validDisplacementKmh
                        else -> 0.0
                    }

                    smoothedSpeedKmh = targetSpeed
                    if (smoothedSpeedKmh <= 0.0) {
                        isStationary = true
                        consecutiveMovingFixes = 0
                    }
                }
            } else {
                // Currently moving: check if user has slowed to a stop
                val instantSpeed = when {
                    hasNativeSpeed && accuracy <= 20.0 -> nativeSpeedKmh.coerceAtMost(200.0)
                    else -> validDisplacementKmh
                }

                val looksStopped = instantSpeed < 0.7 ||
                    (instantSpeed < 1.2 && rawDelta < 1.0 && distFromAnchor < stationaryJitterRadius)

                if (looksStopped) {
                    consecutiveStationaryFixes++
                    if (instantSpeed < 0.4 || consecutiveStationaryFixes >= 2) {
                        isStationary = true
                        smoothedSpeedKmh = 0.0
                        consecutiveMovingFixes = 0
                        stationaryAnchorLat = filteredLat
                        stationaryAnchorLon = filteredLon
                    } else {
                        smoothedSpeedKmh = (smoothedSpeedKmh * 0.5).coerceAtLeast(0.0)
                    }
                } else {
                    consecutiveStationaryFixes = 0
                    lastMovingTimeMs = now
                    stationaryAnchorLat = filteredLat
                    stationaryAnchorLon = filteredLon

                    val speedDelta = instantSpeed - smoothedSpeedKmh
                    smoothedSpeedKmh = (smoothedSpeedKmh + speedDelta * 0.75).coerceAtLeast(0.0)
                }
            }

            // Accumulate distance & bearing only while confirmed moving
            if (!isStationary && smoothedSpeedKmh >= 0.8) {
                val maxPhysicalDelta = dtSec * 60.0 // 216 km/h max
                if (rawDelta in 1.2..maxPhysicalDelta) {
                    accumulatedDistanceMeters += rawDelta
                    stepDeltaMeters = rawDelta

                    // Track walking distance for GPS-calibrated step counter (1.0 .. 7.5 km/h)
                    if (smoothedSpeedKmh in 1.0..7.5) {
                        accumulatedWalkingDistanceMeters += rawDelta
                    }
                }

                if (rawDelta >= 1.5) {
                    calculatedBearing = FishingNavigationEngine.calculateBearing(
                        prevValidLoc.latitude, prevValidLoc.longitude,
                        filteredLat, filteredLon
                    )
                    currentBearing = calculatedBearing
                } else if (rawLoc.hasBearing() && rawLoc.bearing != 0.0f) {
                    currentBearing = rawLoc.bearing.toDouble()
                }
            }
        } else {
            // First fresh valid location fix: speed MUST remain strictly 0.0 km/h
            smoothedSpeedKmh = 0.0
            isStationary = true
            consecutiveMovingFixes = 0
            consecutiveStationaryFixes = 0
            if (rawLoc.hasBearing() && rawLoc.bearing != 0.0f) {
                currentBearing = rawLoc.bearing.toDouble()
            }
        }

        // 3. Update Last Valid Location
        val newValidLoc = Location(rawLoc).apply {
            latitude = filteredLat
            longitude = filteredLon
        }
        lastValidLocation = newValidLoc
        lastRecordedTimeMs = now

        // 4. Record to Track History & Direction Arrows
        val currentGeoPoint = GeoPoint(filteredLat, filteredLon)
        val shouldAddArrow = (accumulatedDistanceMeters - lastArrowDistanceMeters) >= 15.0 && stepDeltaMeters > 0.0

        if (shouldAddArrow) {
            lastArrowDistanceMeters = accumulatedDistanceMeters
            val arrowPt = TrackPoint(
                geoPoint = currentGeoPoint,
                heading = currentBearing,
                speedKmh = smoothedSpeedKmh,
                timestamp = now,
                isArrowPoint = true
            )
            arrowMarkers.add(arrowPt)
            trackHistory.add(arrowPt)
        } else if (stepDeltaMeters > 0.0 || trackHistory.isEmpty()) {
            trackHistory.add(
                TrackPoint(
                    geoPoint = currentGeoPoint,
                    heading = currentBearing,
                    speedKmh = smoothedSpeedKmh,
                    timestamp = now,
                    isArrowPoint = false
                )
            )
        }

        // Limit track history in memory to last 3000 points
        if (trackHistory.size > 3000) {
            trackHistory.removeAt(0)
        }
        if (arrowMarkers.size > 200) {
            arrowMarkers.removeAt(0)
        }

        return MovementUpdate(
            currentLatitude = filteredLat,
            currentLongitude = filteredLon,
            smoothedSpeedKmh = smoothedSpeedKmh,
            bearing = currentBearing,
            totalTraveledMeters = accumulatedDistanceMeters,
            stepCount = getTotalSteps(),
            isGpsActive = true,
            accuracyMeters = accuracy,
            trackPoints = getTrackPoints(),
            arrowPoints = getArrowPoints()
        )
    }
}
