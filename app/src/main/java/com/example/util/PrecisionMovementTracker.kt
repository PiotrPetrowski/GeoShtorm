package com.example.util

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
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
 * 1. Speed is 100% computed from high-precision GPS satellite Doppler velocity and real coordinate delta.
 * 2. Strict stationary deadband eliminates GPS wander jitter when standing or sitting still (shows rock-solid 0.0 km/h).
 * 3. Step counter prioritizes official Android hardware step counter chip (Sensor.TYPE_STEP_COUNTER / DETECTOR),
 *    and never uses noisy raw accelerometers that cause false hundreds of steps.
 * 4. Step counts never fabricate or override true GPS navigation speed.
 */
class PrecisionMovementTracker : SensorEventListener {

    private var smoothedLat: Double? = null
    private var smoothedLon: Double? = null
    private var lastValidLocation: Location? = null
    private var lastRecordedTimeMs: Long = 0L

    // Stationary anchor to suppress GPS jitter when user is standing or sitting still
    private var stationaryAnchorLat: Double? = null
    private var stationaryAnchorLon: Double? = null
    private var isStationary: Boolean = true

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

        // NOTE: We deliberately DO NOT register raw Accelerometer for steps!
        // Raw accelerometer without dedicated ML produces wild false counts (e.g. 220 steps on 10 steps).
        // If hardware step sensor is absent, steps are calculated accurately from true GPS distance walked.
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

    fun resetOdometer() {
        accumulatedDistanceMeters = 0.0
        accumulatedWalkingDistanceMeters = 0.0
        lastArrowDistanceMeters = 0.0
        initialHardwareStepCounter = -1
        totalHardwareSteps = 0
        detectorStepCount = 0
        smoothedSpeedKmh = 0.0
        stationaryAnchorLat = smoothedLat
        stationaryAnchorLon = smoothedLon
        isStationary = true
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
        // GPS-calibrated fallback: 1 human step = ~0.74 meters
        return (accumulatedWalkingDistanceMeters / 0.74).toInt()
    }

    /**
     * Processes a new raw GPS fix through ultra-precise satellite Doppler velocity,
     * displacement gating, and stationary anti-wander filtering.
     */
    fun processLocation(rawLoc: Location): MovementUpdate {
        val now = System.currentTimeMillis()
        val accuracy = if (rawLoc.hasAccuracy()) rawLoc.accuracy.toDouble() else 8.0

        // Discard fixes with excessive inaccuracy if we already have a lock
        if (accuracy > 35.0 && smoothedLat != null) {
            return MovementUpdate(
                currentLatitude = smoothedLat ?: rawLoc.latitude,
                currentLongitude = smoothedLon ?: rawLoc.longitude,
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

        // Ignore rapid duplicate updates arriving in less than 250ms
        if (lastRecordedTimeMs > 0 && (now - lastRecordedTimeMs) < 250) {
            return MovementUpdate(
                currentLatitude = smoothedLat ?: rawLoc.latitude,
                currentLongitude = smoothedLon ?: rawLoc.longitude,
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

        if (lastValidLocation != null) {
            val dtSec = max(0.3, (now - lastRecordedTimeMs) / 1000.0)

            // Distance from stationary anchor to detect true breakout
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
                lastValidLocation!!.latitude, lastValidLocation!!.longitude,
                filteredLat, filteredLon,
                distResults
            )
            val rawDelta = distResults[0].toDouble()

            // Satellite Doppler Speed directly from GNSS receiver (m/s -> km/h)
            val hasNativeSpeed = rawLoc.hasSpeed() && rawLoc.speed >= 0.0f
            val nativeSpeedKmh = if (hasNativeSpeed) (rawLoc.speed * 3.6).toDouble() else 0.0

            // Calculated displacement speed (km/h)
            val displacementSpeedKmh = if (dtSec in 0.3..6.0 && rawDelta >= 1.0) {
                (rawDelta / dtSec) * 3.6
            } else 0.0

            // GPS Static Jitter Radius (wander radius while standing/sitting)
            val stationaryJitterRadius = max(3.5, accuracy * 0.5).coerceAtMost(18.0)

            // Stationary detection: Doppler speed < 0.7 km/h AND displacement within jitter bubble
            val isGpsStationary = if (hasNativeSpeed) {
                nativeSpeedKmh < 0.8 && distFromAnchor < stationaryJitterRadius
            } else {
                displacementSpeedKmh < 1.0 && distFromAnchor < stationaryJitterRadius
            }

            if (isGpsStationary) {
                isStationary = true
                smoothedSpeedKmh = 0.0
                stepDeltaMeters = 0.0
            } else {
                // Breakout from stationary -> Moving!
                isStationary = false
                stationaryAnchorLat = filteredLat
                stationaryAnchorLon = filteredLon

                // Determine target navigation speed
                val targetSpeed = if (hasNativeSpeed && nativeSpeedKmh >= 0.7) {
                    nativeSpeedKmh
                } else if (displacementSpeedKmh >= 0.8) {
                    displacementSpeedKmh.coerceAtMost(190.0)
                } else {
                    0.0
                }

                // Smooth responsive transition
                if (targetSpeed > 0.0) {
                    val speedDelta = targetSpeed - smoothedSpeedKmh
                    smoothedSpeedKmh = (smoothedSpeedKmh + speedDelta * 0.80).coerceAtLeast(0.0)
                } else {
                    smoothedSpeedKmh = 0.0
                }

                // Accumulate true GPS distance (filter physical anomalies > 200 km/h)
                val maxPhysicalDelta = dtSec * 60.0 // 216 km/h max
                if (rawDelta in 1.2..maxPhysicalDelta) {
                    accumulatedDistanceMeters += rawDelta
                    stepDeltaMeters = rawDelta

                    // Track walking distance for GPS-calibrated step counter when walking (1.0 .. 7.5 km/h)
                    if (smoothedSpeedKmh in 1.0..7.5) {
                        accumulatedWalkingDistanceMeters += rawDelta
                    }
                }

                // Update bearing from physical displacement
                if (rawDelta >= 1.5) {
                    calculatedBearing = FishingNavigationEngine.calculateBearing(
                        lastValidLocation!!.latitude, lastValidLocation!!.longitude,
                        filteredLat, filteredLon
                    )
                    currentBearing = calculatedBearing
                } else if (rawLoc.hasBearing() && rawLoc.bearing != 0.0f) {
                    currentBearing = rawLoc.bearing.toDouble()
                }
            }
        } else {
            // First valid location fix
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
