package com.example.ui.components

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Point
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.view.MotionEvent
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Overlay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Stationary Meteorological Cloud, Rain, Thunder & Lightning Overlay for osmdroid MapView.
 *
 * User requirements:
 * 1. Clouds do NOT drift across screen; they are geographically anchored to map coordinates where cloud clusters exist.
 * 2. Over/around the cloud cluster is a distinct circle (окружность) and an arrow showing movement direction.
 * 3. If the cloud/storm cluster is moving in the user's direction, the circle MUST BE RED (красный предупреждающий круг).
 *    If moving away/neutral, circle is cyan/teal.
 * 4. All meteorological information is displayed directly on the map overlay card WITHOUT opening additional windows.
 */
class CloudClusterMapOverlay(
    private val context: Context,
    private val getRadarData: () -> CloudRadarData?,
    private val getCityPoint: () -> GeoPoint?,
    private val isAtCloudEpicenter: () -> Boolean = { false },
    private val onCloudClick: () -> Unit = {}
) : Overlay() {

    private val cloudPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val radarGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val vectorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 4.0f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }

    private val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 3.8f
        style = Paint.Style.STROKE
    }

    private val circleHaloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 10f
        style = Paint.Style.STROKE
    }

    private val circleFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val distanceLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 3.5f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        pathEffect = DashPathEffect(floatArrayOf(16f, 10f), 0f)
    }

    private val badgeBackgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(242, 6, 18, 36)
        style = Paint.Style.FILL
    }

    private val badgeBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeWidth = 2.2f
        style = Paint.Style.STROKE
    }

    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 28f
        isFakeBoldText = true
    }

    private val alertWarningPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(255, 23, 68)
        textSize = 24f
        isFakeBoldText = true
    }

    private val alertSafePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(0, 229, 255)
        textSize = 23f
        isFakeBoldText = true
    }

    private val detailsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(224, 242, 254)
        textSize = 21f
    }

    private val subDetailsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(176, 190, 197)
        textSize = 19f
    }

    private val lightningPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(255, 235, 59)
        strokeWidth = 3.5f
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val rainDropPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(190, 128, 216, 255)
        strokeWidth = 2.5f
        strokeCap = Paint.Cap.ROUND
    }

    override fun draw(canvas: Canvas, mapView: MapView, shadow: Boolean) {
        if (shadow) return
        val radar = getRadarData() ?: return
        if (radar.cloudCoverPercent < 8) return

        val projection = mapView.projection ?: return

        // 1. Epicenter coordinates of main cloud / storm mass
        val epicenterGeo = GeoPoint(radar.cloudLat, radar.cloudLon)
        val epicenterPt = Point()
        projection.toPixels(epicenterGeo, epicenterPt)
        val cx = epicenterPt.x.toFloat()
        val cy = epicenterPt.y.toFloat()

        // 2. Physical radius on screen clamped safely
        val physicalRadiusKm = when {
            radar.cloudCoverPercent >= 80 -> 24.0
            radar.cloudCoverPercent >= 55 -> 18.0
            radar.cloudCoverPercent >= 30 -> 13.0
            else -> 9.0
        }

        val edgeGeo = calculateDestinationPoint(radar.cloudLat, radar.cloudLon, physicalRadiusKm, 90.0)
        val edgePt = Point()
        projection.toPixels(GeoPoint(edgeGeo.first, edgeGeo.second), edgePt)
        val rawPixelRadius = hypot((edgePt.x - epicenterPt.x).toDouble(), (edgePt.y - epicenterPt.y).toDouble()).toFloat()
        val effectiveRadius = rawPixelRadius.coerceIn(50f, 260f)

        // 3. User location & direction calculation
        val userGeo = getCityPoint()
        var isMovingTowardsUser = radar.isApproachingCity || radar.hasCloudsMovingTowardsMe
        var userDistKm = radar.distanceToCloudsKm

        if (userGeo != null) {
            val userPt = Point()
            projection.toPixels(userGeo, userPt)
            val userX = userPt.x.toFloat()
            val userY = userPt.y.toFloat()

            // Bearing from cloud to user
            val dLon = Math.toRadians(userGeo.longitude - radar.cloudLon)
            val bearingY = sin(dLon) * cos(Math.toRadians(userGeo.latitude))
            val bearingX = cos(Math.toRadians(radar.cloudLat)) * sin(Math.toRadians(userGeo.latitude)) -
                    sin(Math.toRadians(radar.cloudLat)) * cos(Math.toRadians(userGeo.latitude)) * cos(dLon)
            val bearingToUserDeg = (Math.toDegrees(kotlin.math.atan2(bearingY, bearingX)) + 360.0) % 360.0
            val headingDiff = abs(((radar.headingDegrees - bearingToUserDeg + 180.0) % 360.0) - 180.0)

            if (headingDiff <= 65.0) {
                isMovingTowardsUser = true
            }

            // Connection line between user and storm cluster within 100km
            if (userDistKm <= 100.0) {
                distanceLinePaint.color = if (isMovingTowardsUser) Color.argb(180, 255, 23, 68) else Color.argb(160, 0, 229, 255)
                canvas.drawLine(userX, userY, cx, cy, distanceLinePaint)
            }
        }

        // Color definitions based on whether it is moving towards user:
        // RED = Moving towards user!
        // CYAN / TEAL = Safe / Moving away
        val themeColor = if (isMovingTowardsUser) Color.rgb(255, 23, 68) else Color.rgb(0, 229, 255)
        val themeHaloColor = if (isMovingTowardsUser) Color.argb(60, 255, 23, 68) else Color.argb(45, 0, 229, 255)
        val themeFillColor = if (isMovingTowardsUser) Color.argb(22, 255, 23, 68) else Color.argb(16, 0, 229, 255)

        // 4. ORGANIC CLOUD GRAPHICS (Stationary at map coordinates)
        val isThunderstorm = radar.thunderProbabilityPercent >= 35 || radar.lightningProbabilityPercent >= 30
        val isRain = radar.rainProbabilityPercent >= 35
        val alphaScale = (radar.cloudCoverPercent / 100f).coerceIn(0.35f, 0.95f)

        // Draw cloud body puffs
        val puffs = listOf(
            Triple(0f, 0f, 1.0f),
            Triple(0.50f, -0.30f, 0.75f),
            Triple(-0.45f, 0.32f, 0.70f),
            Triple(0.32f, 0.45f, 0.65f),
            Triple(-0.48f, -0.38f, 0.68f),
            Triple(0.12f, -0.65f, 0.58f)
        )

        puffs.forEach { (dxFrac, dyFrac, sizeFrac) ->
            val px = cx + dxFrac * effectiveRadius
            val py = cy + dyFrac * effectiveRadius
            val pr = effectiveRadius * sizeFrac

            val (cCore, cBody, cEdge) = when {
                isThunderstorm -> Triple(
                    Color.argb((220 * alphaScale).toInt(), 70, 80, 100),   // Dark thunderhead slate
                    Color.argb((170 * alphaScale).toInt(), 45, 55, 75),
                    Color.argb((80 * alphaScale).toInt(), 30, 40, 60)
                )
                isRain -> Triple(
                    Color.argb((210 * alphaScale).toInt(), 160, 185, 210), // Heavy rain cloud grey-blue
                    Color.argb((150 * alphaScale).toInt(), 130, 155, 185),
                    Color.argb((60 * alphaScale).toInt(), 100, 130, 160)
                )
                else -> Triple(
                    Color.argb((210 * alphaScale).toInt(), 250, 252, 255), // Clean white cumulus
                    Color.argb((145 * alphaScale).toInt(), 220, 235, 248),
                    Color.argb((50 * alphaScale).toInt(), 180, 210, 235)
                )
            }

            val cloudShader = RadialGradient(
                px, py, pr,
                intArrayOf(cCore, cBody, cEdge, Color.TRANSPARENT),
                floatArrayOf(0.0f, 0.40f, 0.78f, 1.0f),
                Shader.TileMode.CLAMP
            )
            cloudPaint.shader = cloudShader
            canvas.drawCircle(px, py, pr, cloudPaint)
        }

        // Precipitation radar core inside cloud
        if (isRain || isThunderstorm) {
            val coreRadius = effectiveRadius * 0.65f
            val coreColor = if (isThunderstorm) Color.argb((140 * alphaScale).toInt(), 255, 140, 0) else Color.argb((130 * alphaScale).toInt(), 0, 229, 255)
            val coreShader = RadialGradient(
                cx, cy, coreRadius,
                intArrayOf(coreColor, Color.TRANSPARENT),
                floatArrayOf(0.0f, 1.0f),
                Shader.TileMode.CLAMP
            )
            radarGlowPaint.shader = coreShader
            canvas.drawCircle(cx, cy, coreRadius, radarGlowPaint)

            // Draw rain streaks under cloud
            val rainDx = (cos(Math.toRadians(radar.headingDegrees - 90.0)) * 6.0f).toFloat()
            val rainDy = 12.0f
            for (i in -2..2) {
                val dropX = cx + (i * effectiveRadius * 0.22f)
                val dropY = cy + effectiveRadius * 0.25f
                canvas.drawLine(dropX, dropY, dropX + rainDx, dropY + rainDy, rainDropPaint)
            }
        }

        // Lightning bolt inside thunderstorm
        if (isThunderstorm) {
            val boltPath = Path().apply {
                moveTo(cx - 10f, cy - effectiveRadius * 0.40f)
                lineTo(cx + 4f, cy - 6f)
                lineTo(cx - 4f, cy - 2f)
                lineTo(cx + 12f, cy + effectiveRadius * 0.38f)
            }
            canvas.drawPath(boltPath, lightningPaint)
        }

        // 5. THE CIRCLE (ОКРУЖНОСТЬ НАД/ВОКРУГ ТУЧИ)
        // RED if moving towards user, CYAN if safe
        val circleRadius = effectiveRadius * 1.08f

        // Subtle inner fill
        circleFillPaint.color = themeFillColor
        canvas.drawCircle(cx, cy, circleRadius, circleFillPaint)

        // Outer glow halo
        circleHaloPaint.color = themeHaloColor
        canvas.drawCircle(cx, cy, circleRadius, circleHaloPaint)

        // Main sharp circle
        circlePaint.color = themeColor
        canvas.drawCircle(cx, cy, circleRadius, circlePaint)

        // 6. MOVEMENT VECTOR ARROW (СТРЕЛКА НАПРАВЛЕНИЯ ДВИЖЕНИЯ ТУЧИ)
        val headingRad = Math.toRadians(radar.headingDegrees - 90.0)
        val arrowStartDist = circleRadius
        val arrowEndDist = circleRadius + 64f

        val sx = cx + (cos(headingRad) * arrowStartDist).toFloat()
        val sy = cy + (sin(headingRad) * arrowStartDist).toFloat()
        val ex = cx + (cos(headingRad) * arrowEndDist).toFloat()
        val ey = cy + (sin(headingRad) * arrowEndDist).toFloat()

        vectorPaint.color = themeColor
        canvas.drawLine(sx, sy, ex, ey, vectorPaint)

        // Arrow head
        val headAngle1 = headingRad + PI * 0.82
        val headAngle2 = headingRad - PI * 0.82
        val headSize = 22f
        val ax1 = ex + (cos(headAngle1) * headSize).toFloat()
        val ay1 = ey + (sin(headAngle1) * headSize).toFloat()
        val ax2 = ex + (cos(headAngle2) * headSize).toFloat()
        val ay2 = ey + (sin(headAngle2) * headSize).toFloat()

        val headPath = Path().apply {
            moveTo(ex, ey)
            lineTo(ax1, ay1)
            lineTo(ax2, ay2)
            close()
        }
        val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = themeColor
            style = Paint.Style.FILL
        }
        canvas.drawPath(headPath, headPaint)

        // Speed tag alongside the arrow tip
        val speedText = "${radar.headingSpeedKmH.toInt()} км/ч"
        val speedBadgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            isFakeBoldText = true
        }
        val speedW = speedBadgePaint.measureText(speedText) + 16f
        val speedH = 34f
        val speedBg = RectF(ex + 8f, ey - speedH / 2f, ex + 8f + speedW, ey + speedH / 2f)
        canvas.drawRoundRect(speedBg, 8f, 8f, badgeBackgroundPaint)
        badgeBorderPaint.color = themeColor
        canvas.drawRoundRect(speedBg, 8f, 8f, badgeBorderPaint)
        canvas.drawText(speedText, speedBg.left + 8f, speedBg.centerY() + 7f, speedBadgePaint)

        // 7. COMPREHENSIVE INFORMATION BADGE DIRECTLY ON MAP (БЕЗ ДОПОЛНИТЕЛЬНЫХ ОКОН)
        // All information displayed right on top of the cluster
        val stormTitle = when {
            isThunderstorm -> "⚡ ГРОЗОВОЙ ФРОНТ (Гром ${radar.thunderProbabilityPercent}% • Молнии ${radar.lightningProbabilityPercent}%)"
            isRain -> "🌧️ ЛИВНЕВЫЙ ЦИКЛОН (Осадки ${radar.rainProbabilityPercent}%)"
            else -> "☁️ СКОПЛЕНИЕ ОБЛАКОВ (${radar.cloudCoverPercent}%)"
        }

        val trajectoryStatus = if (isMovingTowardsUser) {
            "⚠️ ИДЁТ НА ВАС! • ${radar.etaTextRu}"
        } else {
            "➔ Уходит в сторону (${radar.headingDirectionRu})"
        }

        val lineDistSpeed = "📏 Расстояние: ${radar.distanceToCloudsKm} км  •  💨 Смещение: ${radar.headingSpeedKmH.toInt()} км/ч"
        val linePrecip = "💧 Дождь: ${radar.rainProbabilityPercent}%   ⚡ Молнии: ${radar.lightningProbabilityPercent}%   🔊 Гром: ${radar.thunderProbabilityPercent}%"

        val twTitle = titlePaint.measureText(stormTitle)
        val twStatus = (if (isMovingTowardsUser) alertWarningPaint else alertSafePaint).measureText(trajectoryStatus)
        val twMetrics = detailsPaint.measureText(lineDistSpeed)
        val twPrecip = subDetailsPaint.measureText(linePrecip)

        val cardWidth = maxOf(twTitle, twStatus, twMetrics, twPrecip) + 40f
        val cardHeight = 126f

        val cardLeft = cx - cardWidth / 2f
        val cardTop = cy - circleRadius - cardHeight - 14f
        val cardRect = RectF(cardLeft, cardTop, cardLeft + cardWidth, cardTop + cardHeight)

        // Card glass background
        canvas.drawRoundRect(cardRect, 18f, 18f, badgeBackgroundPaint)

        // Glowing border: RED if approaching, CYAN if safe
        badgeBorderPaint.color = themeColor
        canvas.drawRoundRect(cardRect, 18f, 18f, badgeBorderPaint)

        // Card text lines
        canvas.drawText(stormTitle, cardLeft + 20f, cardTop + 30f, titlePaint)
        canvas.drawText(trajectoryStatus, cardLeft + 20f, cardTop + 60f, if (isMovingTowardsUser) alertWarningPaint else alertSafePaint)
        canvas.drawText(lineDistSpeed, cardLeft + 20f, cardTop + 88f, detailsPaint)
        canvas.drawText(linePrecip, cardLeft + 20f, cardTop + 114f, subDetailsPaint)

        // 8. SECONDARY SATELLITE STORM / CLOUD CLUSTERS FROM RADAR ECHO BLIPS
        if (radar.cityLat != 0.0 && radar.echoBlips.isNotEmpty()) {
            val secondaryStorms = radar.echoBlips
                .filter { (it.isFrontal || it.thunderProbabilityPercent >= 30 || it.rainProbabilityPercent >= 40) && it.distanceKm >= 14.0 }
                .take(4)

            secondaryStorms.forEach { blip ->
                val (bLat, bLon) = calculateDestinationPoint(radar.cityLat, radar.cityLon, blip.distanceKm, blip.bearingDeg)
                val blipPt = Point()
                projection.toPixels(GeoPoint(bLat, bLon), blipPt)
                val bx = blipPt.x.toFloat()
                val by = blipPt.y.toFloat()

                // Skip if off-screen or too close to main cluster
                if (hypot((bx - cx).toDouble(), (by - cy).toDouble()) > 100.0) {
                    val bRadius = (effectiveRadius * 0.55f).coerceIn(35f, 130f)
                    val blipMovingTowardsMe = blip.isMovingTowardsMe
                    val bThemeColor = if (blipMovingTowardsMe) Color.rgb(255, 23, 68) else Color.rgb(0, 229, 255)

                    // Secondary cloud circle fill & contour
                    circleFillPaint.color = if (blipMovingTowardsMe) Color.argb(22, 255, 23, 68) else Color.argb(16, 0, 229, 255)
                    canvas.drawCircle(bx, by, bRadius, circleFillPaint)

                    val bCirclePaint = Paint(circlePaint).apply {
                        color = bThemeColor
                        strokeWidth = 3.0f
                    }
                    canvas.drawCircle(bx, by, bRadius, bCirclePaint)

                    // Secondary movement arrow
                    val bArrowLen = bRadius + 40f
                    val bEx = bx + (cos(headingRad) * bArrowLen).toFloat()
                    val bEy = by + (sin(headingRad) * bArrowLen).toFloat()
                    vectorPaint.color = bThemeColor
                    canvas.drawLine(bx, by, bEx, bEy, vectorPaint)

                    // Arrow head
                    val bHeadSize = 16f
                    val bAx1 = bEx + (cos(headingRad + PI * 0.82) * bHeadSize).toFloat()
                    val bAy1 = bEy + (sin(headingRad + PI * 0.82) * bHeadSize).toFloat()
                    val bAx2 = bEx + (cos(headingRad - PI * 0.82) * bHeadSize).toFloat()
                    val bAy2 = bEy + (sin(headingRad - PI * 0.82) * bHeadSize).toFloat()
                    val bHeadPath = Path().apply {
                        moveTo(bEx, bEy)
                        lineTo(bAx1, bAy1)
                        lineTo(bAx2, bAy2)
                        close()
                    }
                    val bHeadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = bThemeColor
                        style = Paint.Style.FILL
                    }
                    canvas.drawPath(bHeadPath, bHeadPaint)

                    // Secondary info pill on map
                    val bTitle = when {
                        blip.thunderProbabilityPercent >= 30 -> "⚡ Гроза ${blip.thunderProbabilityPercent}%"
                        blip.rainProbabilityPercent >= 40 -> "🌧️ Дождь ${blip.rainProbabilityPercent}%"
                        else -> "☁️ Туча"
                    }
                    val bStatus = if (blipMovingTowardsMe) "⚠️ НА ВАС!" else "➔ Мимо"
                    val bPillText = "$bTitle • $bStatus • ${blip.distanceKm.toInt()} км"

                    val bTextPaint = Paint(detailsPaint).apply {
                        textSize = 19f
                        isFakeBoldText = true
                        color = if (blipMovingTowardsMe) Color.rgb(255, 100, 120) else Color.rgb(224, 242, 254)
                    }
                    val bTextW = bTextPaint.measureText(bPillText) + 20f
                    val bPillRect = RectF(bx - bTextW / 2f, by - bRadius - 38f, bx + bTextW / 2f, by - bRadius - 6f)
                    canvas.drawRoundRect(bPillRect, 10f, 10f, badgeBackgroundPaint)
                    val bPillBorder = Paint(badgeBorderPaint).apply { color = bThemeColor; strokeWidth = 1.6f }
                    canvas.drawRoundRect(bPillRect, 10f, 10f, bPillBorder)
                    canvas.drawText(bPillText, bPillRect.left + 10f, bPillRect.centerY() + 6f, bTextPaint)
                }
            }
        }
    }

    override fun onSingleTapConfirmed(e: MotionEvent, mapView: MapView): Boolean {
        // No extra windows opened per user requirement ("без дополнительных открываюших окон")
        return false
    }
}
