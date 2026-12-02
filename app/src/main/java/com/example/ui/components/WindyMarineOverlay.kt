package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AtmosphereSunYellow
import com.example.ui.theme.OceanTeal
import com.example.util.FishingNavigationEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.util.Locale
import java.util.Random
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Returns Windy-style color based strictly on wave height:
 * - 0.0 - 0.4 m: Cyan / Teal (Штиль)
 * - 0.4 - 0.9 m: Lime / Green (Легкая зыбь)
 * - 0.9 - 1.5 m: Yellow / Amber (Умеренное волнение)
 * - 1.5 - 2.5 m: Vivid Orange (Заметное волнение)
 * - 2.5 - 3.5 m: Red / Crimson (Сильное волнение)
 * - > 3.5 m: Dark Red / Magenta (ШТОРМ! Чем больше волна — тем краснее)
 */
fun getWindyWaveColor(waveHeightMeters: Double): Color {
    return when {
        waveHeightMeters < 0.35 -> Color(0xFF00E5FF) // Light Cyan
        waveHeightMeters < 0.70 -> Color(0xFF00E676) // Bright Green / Lime
        waveHeightMeters < 1.20 -> Color(0xFFFFD600) // Vivid Yellow
        waveHeightMeters < 1.80 -> Color(0xFFFF9100) // Deep Amber
        waveHeightMeters < 2.50 -> Color(0xFFFF3D00) // Coral / Red-Orange
        waveHeightMeters < 3.50 -> Color(0xFFFF1744) // Bright Crimson
        else -> Color(0xFFD50000) // Intense Dark Red / Purple-Red (Storm)
    }
}

fun getWaveHeightLabel(waveHeightMeters: Double): String {
    return when {
        waveHeightMeters < 0.35 -> "Штиль / Рябь"
        waveHeightMeters < 0.70 -> "Слабое волнение"
        waveHeightMeters < 1.20 -> "Умеренные волны"
        waveHeightMeters < 1.80 -> "Заметное волнение"
        waveHeightMeters < 2.50 -> "Высокие волны"
        waveHeightMeters < 3.50 -> "Опасное волнение"
        else -> "ШТОРМ / Опасность!"
    }
}

data class FlowParticle(
    var xPercent: Float,
    var yPercent: Float,
    var speed: Float,
    var length: Float,
    var alpha: Float,
    var offsetPhase: Float
)

data class CloudEntity(
    val baseX: Float,
    val baseY: Float,
    val scale: Float,
    val speed: Float,
    val seed: Int
)

private fun safeMod(value: Float): Float {
    val m = value % 1f
    return if (m < 0f) m + 1f else m
}

@Composable
fun WindyMarineOverlay(
    waveHeightMeters: Double,
    waveDirectionDegrees: Double,
    windSpeedKmH: Double,
    windDirectionDegrees: Double,
    weatherCode: Int,
    precipitationMm: Double = 0.0,
    cloudCoverPercent: Int = 0,
    isOverlayVisible: Boolean = true,
    showWeatherEffects: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (!isOverlayVisible) return

    // Monotonic continuous time clock synced to display frame rate for ultra-smooth 60/120fps motion
    var animTime by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (isActive) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val deltaSec = (frameNanos - lastNanos) / 1_000_000_000f
                    // Smooth speed scaling based on wave height & wind speed
                    val speedFactor = 0.25f + (waveHeightMeters.toFloat() * 0.12f) + (windSpeedKmH.toFloat() * 0.005f)
                    animTime += deltaSec * speedFactor.coerceIn(0.2f, 1.2f)
                }
                lastNanos = frameNanos
            }
        }
    }

    // Strict and accurate weather condition detection
    // Rain, snow, and thunder trigger accurately based on WMO weather codes and precipitation
    val isThunderstorm = weatherCode in listOf(95, 96, 99)
    val isRain = weatherCode in listOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99) || precipitationMm > 0.05
    val isSnow = weatherCode in listOf(71, 73, 75, 77, 85, 86) || (weatherCode in 70..79)
    val isHail = weatherCode in listOf(96, 99)
    val isClearSky = (weatherCode in listOf(0, 1)) && !isRain && !isSnow && cloudCoverPercent < 20
    val hasClouds = (cloudCoverPercent >= 15) || (weatherCode in listOf(1, 2, 3, 51, 53, 55, 61, 63, 65, 80, 81, 82, 95, 96, 99))
    val isDarkStormClouds = isThunderstorm || (isRain && cloudCoverPercent >= 60) || cloudCoverPercent >= 80

    // Cloud system configurations: staggered positions, varying sizes and speeds
    val cloudEntities = remember {
        val r = Random(777)
        List(12) { i ->
            CloudEntity(
                baseX = r.nextFloat(),
                baseY = r.nextFloat(),
                scale = 0.75f + r.nextFloat() * 0.7f,
                speed = 0.5f + r.nextFloat() * 0.6f,
                seed = r.nextInt(1000)
            )
        }
    }

    // Lightning Simulation strictly for verified Thunderstorms
    var lightningAlpha by remember { mutableFloatStateOf(0f) }
    var showLightningBolt by remember { mutableStateOf(false) }

    LaunchedEffect(isThunderstorm) {
        if (isThunderstorm) {
            val random = Random()
            while (isActive) {
                delay(random.nextInt(4000) + 3000L)
                showLightningBolt = true
                lightningAlpha = 0.7f
                delay(70)
                lightningAlpha = 0.2f
                delay(50)
                lightningAlpha = 0.85f
                delay(100)
                lightningAlpha = 0f
                showLightningBolt = false
            }
        } else {
            lightningAlpha = 0f
            showLightningBolt = false
        }
    }

    // Pre-allocated particles for wave flows (staggered phases prevent clustering)
    val waveParticles = remember {
        val random = Random(42)
        List(42) {
            FlowParticle(
                xPercent = random.nextFloat(),
                yPercent = random.nextFloat(),
                speed = 0.6f + random.nextFloat() * 0.8f,
                length = 35f + random.nextFloat() * 45f,
                alpha = 0.45f + random.nextFloat() * 0.45f,
                offsetPhase = random.nextFloat()
            )
        }
    }

    // Pre-allocated particles for precipitation
    val weatherParticles = remember {
        val random = Random(123)
        List(45) {
            FlowParticle(
                xPercent = random.nextFloat(),
                yPercent = random.nextFloat(),
                speed = 0.8f + random.nextFloat() * 0.8f,
                length = 18f + random.nextFloat() * 22f,
                alpha = 0.35f + random.nextFloat() * 0.45f,
                offsetPhase = random.nextFloat()
            )
        }
    }

    val waveColor = getWindyWaveColor(waveHeightMeters)
    val waveDirRad = Math.toRadians((waveDirectionDegrees + 180.0) % 360.0)
    val windDirRad = Math.toRadians((windDirectionDegrees + 180.0) % 360.0)

    val waveDx = cos(waveDirRad).toFloat()
    val waveDy = sin(waveDirRad).toFloat()
    val windDx = cos(windDirRad).toFloat()
    val windDy = sin(windDirRad).toFloat()

    Box(modifier = modifier.fillMaxSize()) {
        // Soft sky flash for thunderstorm (not blinding, subtle atmosphere)
        if (lightningAlpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF80D8FF).copy(alpha = lightningAlpha * 0.25f))
            )
        }

        // Canvas for Windy Wave Flow & Weather Effects
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // 1. WINDY WAVE FLOW STREAMS (Realistic ocean swell crests & undulating ripples)
            waveParticles.forEach { p ->
                val currentP = safeMod(animTime * p.speed + p.offsetPhase)
                val posX = safeMod(p.xPercent + currentP * waveDx * 0.7f) * width
                val posY = safeMod(p.yPercent + currentP * waveDy * 0.7f) * height

                val lineLen = p.length * (1f + (waveHeightMeters.toFloat() * 0.25f))
                val endX = posX + waveDx * lineLen
                val endY = posY + waveDy * lineLen

                val strokeWidth = (2.2f + (waveHeightMeters.toFloat() * 1.5f)).coerceIn(2.0f, 7.5f)
                // Sine-based smooth fade-in and fade-out with zero teleportation artifacts
                val lifeAlpha = sin(currentP * PI.toFloat()).coerceIn(0f, 1f)
                val alpha = (p.alpha * lifeAlpha).coerceIn(0.04f, 0.90f)

                // Perpendicular vector for curved wave crest
                val perpX = -waveDy
                val perpY = waveDx
                val crestHalfSpan = lineLen * 0.45f

                val waveCrestPath = Path().apply {
                    val x1 = posX - perpX * crestHalfSpan
                    val y1 = posY - perpY * crestHalfSpan
                    val cx = posX + waveDx * (strokeWidth * 1.8f)
                    val cy = posY + waveDy * (strokeWidth * 1.8f)
                    val x2 = posX + perpX * crestHalfSpan
                    val y2 = posY + perpY * crestHalfSpan

                    moveTo(x1, y1)
                    quadraticBezierTo(cx, cy, x2, y2)
                }

                // Draw curved wave crest ripple
                drawPath(
                    path = waveCrestPath,
                    color = waveColor.copy(alpha = alpha),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Soft central propulsion trail
                drawLine(
                    color = waveColor.copy(alpha = alpha * 0.45f),
                    start = Offset(posX, posY),
                    end = Offset(endX, endY),
                    strokeWidth = strokeWidth * 0.55f,
                    cap = StrokeCap.Round
                )

                // Direction chevrons on moderate/higher waves
                if (waveHeightMeters > 0.7) {
                    val arrowSize = strokeWidth * 1.5f
                    val a1X = endX + (cos(waveDirRad + Math.PI * 0.85) * arrowSize).toFloat()
                    val a1Y = endY + (sin(waveDirRad + Math.PI * 0.85) * arrowSize).toFloat()
                    val a2X = endX + (cos(waveDirRad - Math.PI * 0.85) * arrowSize).toFloat()
                    val a2Y = endY + (sin(waveDirRad - Math.PI * 0.85) * arrowSize).toFloat()

                    drawLine(
                        color = waveColor.copy(alpha = alpha * 0.85f),
                        start = Offset(endX, endY),
                        end = Offset(a1X, a1Y),
                        strokeWidth = strokeWidth * 0.75f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = waveColor.copy(alpha = alpha * 0.85f),
                        start = Offset(endX, endY),
                        end = Offset(a2X, a2Y),
                        strokeWidth = strokeWidth * 0.75f,
                        cap = StrokeCap.Round
                    )
                }
            }

            // 2. WEATHER ANIMATIONS OVERLAY (Rain / Snow / Lightning / Clear Sky Shimmer)
            if (showWeatherEffects) {
                if (isRain) {
                    // Smooth falling rain drops following wind direction
                    weatherParticles.forEach { p ->
                        val currentP = safeMod(animTime * p.speed * 2.8f + p.offsetPhase)
                        val rx = safeMod(p.xPercent + currentP * windDx * 0.35f) * width
                        val ry = safeMod(currentP * 1.2f) * height

                        val dropLen = p.length * 1.3f
                        val rainAlpha = (sin(currentP * PI.toFloat()) * p.alpha).coerceIn(0.1f, 0.65f)

                        drawLine(
                            color = Color(0xFF80D8FF).copy(alpha = rainAlpha),
                            start = Offset(rx, ry),
                            end = Offset(rx + windDx * (dropLen * 0.25f), ry + dropLen),
                            strokeWidth = 2.0f,
                            cap = StrokeCap.Round
                        )
                    }
                } else if (isSnow) {
                    // Swaying gentle snowflakes
                    weatherParticles.forEach { p ->
                        val currentP = safeMod(animTime * p.speed * 0.8f + p.offsetPhase)
                        val sx = safeMod(p.xPercent + sin(currentP * 6f) * 0.04f + currentP * windDx * 0.2f) * width
                        val sy = safeMod(currentP) * height
                        val flakeAlpha = (sin(currentP * PI.toFloat()) * p.alpha).coerceIn(0.1f, 0.85f)

                        drawCircle(
                            color = Color.White.copy(alpha = flakeAlpha),
                            radius = (2.2f + p.speed * 2.0f),
                            center = Offset(sx, sy)
                        )
                    }
                } else if (isHail) {
                    weatherParticles.take(20).forEach { p ->
                        val currentP = safeMod(animTime * p.speed * 3.2f + p.offsetPhase)
                        val hx = safeMod(p.xPercent * width)
                        val hy = safeMod(currentP) * height
                        drawCircle(
                            color = Color(0xFFE0F7FA).copy(alpha = 0.8f),
                            radius = 3.2f,
                            center = Offset(hx, hy)
                        )
                    }
                } else if (isClearSky) {
                    // Sunny water glint ripples (subtle atmospheric shimmer)
                    weatherParticles.take(15).forEach { p ->
                        val currentP = safeMod(animTime * p.speed * 0.5f + p.offsetPhase)
                        val glintAlpha = (sin(currentP * PI.toFloat()) * 0.35f).coerceIn(0f, 0.35f)
                        val gx = safeMod(p.xPercent) * width
                        val gy = safeMod(p.yPercent) * height
                        drawCircle(
                            color = Color(0xFFFFE082).copy(alpha = glintAlpha),
                            radius = (3.0f + sin(currentP * PI.toFloat()) * 4.0f),
                            center = Offset(gx, gy)
                        )
                    }
                }

                // 3. ANIMATED HIGH-QUALITY VOLUMETRIC CLOUDS (Плавные анимированные живые облака)
                if (hasClouds) {
                    val countToDraw = when {
                        cloudCoverPercent >= 75 -> 10
                        cloudCoverPercent >= 45 -> 7
                        cloudCoverPercent >= 20 -> 5
                        else -> 3
                    }

                    val windSpeedFactor = (windSpeedKmH.toFloat() / 22f).coerceIn(0.4f, 2.0f)

                    cloudEntities.take(countToDraw).forEachIndexed { index, cloud ->
                        val layerSpeed = cloud.speed * 0.016f * windSpeedFactor
                        // Continuous horizontal drift across screen with edge wrap
                        val progress = safeMod(animTime * layerSpeed + cloud.baseX)
                        val screenX = progress * (width + 380f) - 190f
                        // Natural wave bobbing for organic flight
                        val bobbing = sin(animTime * 0.85f + cloud.seed) * 10f
                        val screenY = (cloud.baseY * (height * 0.75f)) + bobbing

                        // Morphing breathing pulse
                        val pulse = 1f + sin(animTime * 0.7f + index) * 0.04f
                        val effectiveScale = cloud.scale * pulse

                        val cloudAlpha = when {
                            isDarkStormClouds -> 0.44f
                            cloudCoverPercent >= 70 -> 0.35f
                            cloudCoverPercent >= 40 -> 0.26f
                            else -> 0.18f
                        }

                        drawRealisticAnimatedCloud(
                            centerX = screenX,
                            centerY = screenY,
                            scale = effectiveScale,
                            alpha = cloudAlpha,
                            isDarkStormCloud = isDarkStormClouds,
                            animTime = animTime,
                            seed = cloud.seed,
                            lightningFlashAlpha = if (isThunderstorm) lightningAlpha else 0f
                        )
                    }
                }

                // Thunderstorm branching lightning
                if (showLightningBolt) {
                    drawLightningBolt(width, height)
                }
            }
        }
    }
}

/**
 * Draws a realistic jagged branching lightning bolt across the canvas
 */
private fun DrawScope.drawLightningBolt(width: Float, height: Float) {
    val random = Random()
    var startX = width * (0.3f + random.nextFloat() * 0.4f)
    var startY = 0f

    val boltPath = Path().apply {
        moveTo(startX, startY)
        val segments = 8
        val segHeight = (height * 0.65f) / segments

        for (i in 0 until segments) {
            val offsetX = (random.nextFloat() - 0.5f) * 70f
            startX += offsetX
            startY += segHeight
            lineTo(startX, startY)
        }
    }

    // Core bright blue-white bolt
    drawPath(
        path = boltPath,
        color = Color(0xFFFFFFFF),
        style = Stroke(width = 4.5f, cap = StrokeCap.Round)
    )
    // Outer electric cyan glow
    drawPath(
        path = boltPath,
        color = Color(0xFF00E5FF).copy(alpha = 0.7f),
        style = Stroke(width = 11f, cap = StrokeCap.Round)
    )
}

/**
 * Draws ultra-realistic, multi-lobed organic cloud formations with soft volumetric lighting,
 * dynamic harmonic breathing animations, feathering, and thunderstorm interior radiance.
 */
private fun DrawScope.drawRealisticAnimatedCloud(
    centerX: Float,
    centerY: Float,
    scale: Float,
    alpha: Float,
    isDarkStormCloud: Boolean,
    animTime: Float,
    seed: Int,
    lightningFlashAlpha: Float = 0f
) {
    val baseRadius = 55f * scale

    // Color palettes for realistic volumetric rendering:
    // Fair weather: soft pristine cumulus with warm sunlit crests and subtle azure-tinted under-shading
    // Storm weather: moody, deep thunderhead charcoal slate with electric lightning illumination
    val ambientShadowColor = if (isDarkStormCloud) {
        Color(0xBB19222D).copy(alpha = (alpha * 0.95f).coerceIn(0.20f, 0.75f))
    } else {
        Color(0x66607D8B).copy(alpha = (alpha * 0.60f).coerceIn(0.10f, 0.40f))
    }

    val mainBodyColor = if (isDarkStormCloud) {
        Color(0xDD2A3845).copy(alpha = (alpha * 0.92f).coerceIn(0.25f, 0.85f))
    } else {
        Color(0xEEFFFFFF).copy(alpha = (alpha * 0.85f).coerceIn(0.18f, 0.68f))
    }

    val highlightColor = if (isDarkStormCloud) {
        Color(0xAA455A64).copy(alpha = (alpha * 0.88f).coerceIn(0.20f, 0.70f))
    } else {
        Color(0xFFFFFDE7).copy(alpha = (alpha * 0.95f).coerceIn(0.22f, 0.80f)) // Soft warm sunlight
    }

    val softOuterFeatherColor = if (isDarkStormCloud) {
        Color(0x33263238).copy(alpha = (alpha * 0.40f).coerceIn(0.06f, 0.30f))
    } else {
        Color(0x44ECEFF1).copy(alpha = (alpha * 0.45f).coerceIn(0.08f, 0.35f))
    }

    // 1. Soft atmospheric outer feathering (gives vaporous, airy cloud edges)
    drawCircle(
        color = softOuterFeatherColor,
        radius = baseRadius * 1.55f,
        center = Offset(centerX, centerY + baseRadius * 0.1f)
    )
    drawCircle(
        color = softOuterFeatherColor,
        radius = baseRadius * 1.35f,
        center = Offset(centerX - baseRadius * 0.65f, centerY + baseRadius * 0.15f)
    )
    drawCircle(
        color = softOuterFeatherColor,
        radius = baseRadius * 1.35f,
        center = Offset(centerX + baseRadius * 0.65f, centerY + baseRadius * 0.15f)
    )

    // 2. Volumetric bottom shadow billows (realistic cloud depth)
    val shadowWobble = kotlin.math.sin(animTime * 1.1f + seed) * (baseRadius * 0.04f)
    drawCircle(
        color = ambientShadowColor,
        radius = baseRadius * 0.95f,
        center = Offset(centerX, centerY + baseRadius * 0.38f + shadowWobble)
    )
    drawCircle(
        color = ambientShadowColor,
        radius = baseRadius * 0.82f,
        center = Offset(centerX - baseRadius * 0.72f, centerY + baseRadius * 0.35f)
    )
    drawCircle(
        color = ambientShadowColor,
        radius = baseRadius * 0.85f,
        center = Offset(centerX + baseRadius * 0.74f, centerY + baseRadius * 0.35f)
    )

    // 3. Main dense cumulus body lobes with organic harmonic breathing
    val lobe1Puff = 1f + 0.05f * kotlin.math.sin(animTime * 1.3f + seed)
    val lobe2Puff = 1f + 0.06f * kotlin.math.sin(animTime * 1.4f + seed + 1.2f)
    val lobe3Puff = 1f + 0.05f * kotlin.math.sin(animTime * 1.2f + seed + 2.4f)
    val lobe4Puff = 1f + 0.06f * kotlin.math.sin(animTime * 1.5f + seed + 3.6f)

    // Center core dome
    drawCircle(
        color = mainBodyColor,
        radius = baseRadius * 1.08f * lobe1Puff,
        center = Offset(centerX, centerY)
    )

    // Left flank lobe
    drawCircle(
        color = mainBodyColor,
        radius = baseRadius * 0.86f * lobe2Puff,
        center = Offset(centerX - baseRadius * 0.80f, centerY + baseRadius * 0.10f)
    )

    // Far left small wisp
    drawCircle(
        color = mainBodyColor.copy(alpha = mainBodyColor.alpha * 0.85f),
        radius = baseRadius * 0.58f,
        center = Offset(centerX - baseRadius * 1.35f, centerY + baseRadius * 0.22f)
    )

    // Right flank lobe
    drawCircle(
        color = mainBodyColor,
        radius = baseRadius * 0.90f * lobe3Puff,
        center = Offset(centerX + baseRadius * 0.82f, centerY + baseRadius * 0.12f)
    )

    // Far right small wisp
    drawCircle(
        color = mainBodyColor.copy(alpha = mainBodyColor.alpha * 0.85f),
        radius = baseRadius * 0.56f,
        center = Offset(centerX + baseRadius * 1.38f, centerY + baseRadius * 0.24f)
    )

    // 4. Sunlit top crests / highlight crowns
    drawCircle(
        color = highlightColor,
        radius = baseRadius * 0.78f * lobe4Puff,
        center = Offset(centerX - baseRadius * 0.40f, centerY - baseRadius * 0.42f)
    )
    drawCircle(
        color = highlightColor,
        radius = baseRadius * 0.84f * lobe1Puff,
        center = Offset(centerX + baseRadius * 0.42f, centerY - baseRadius * 0.38f)
    )
    drawCircle(
        color = highlightColor.copy(alpha = highlightColor.alpha * 0.95f),
        radius = baseRadius * 0.70f,
        center = Offset(centerX + baseRadius * 0.05f, centerY - baseRadius * 0.56f)
    )

    // 5. Thunderstorm internal lightning radiance
    if (isDarkStormCloud && lightningFlashAlpha > 0f) {
        val flashColor = Color(0xFFE0F7FA).copy(alpha = (lightningFlashAlpha * 0.75f).coerceIn(0f, 0.85f))
        drawCircle(
            color = flashColor,
            radius = baseRadius * 1.15f,
            center = Offset(centerX, centerY)
        )
    }
}

/**
 * Translucent Windy Color Bar Legend + Wave Direction Indicator
 */
@Composable
fun WindyLegendAndSourceHud(
    waveHeightM: Double,
    waveDirectionDeg: Double,
    windSpeedKmh: Double,
    windDirectionDeg: Double,
    weatherCode: Int,
    isThunderstorm: Boolean,
    isRain: Boolean,
    isSnow: Boolean,
    modifier: Modifier = Modifier
) {
    val waveColor = getWindyWaveColor(waveHeightM)
    val fromWaveDirRu = FishingNavigationEngine.getCompassDirectionRu(waveDirectionDeg)
    val toWaveDirRu = FishingNavigationEngine.getCompassDirectionRu((waveDirectionDeg + 180.0) % 360.0)
    val windDirRu = FishingNavigationEngine.getShortCompassDirection(windDirectionDeg)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF07111E).copy(alpha = 0.90f),
        border = BorderStroke(1.dp, waveColor.copy(alpha = 0.65f)),
        shadowElevation = 6.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            // Top Row: Wave Height + Direction + Weather Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Wave pulsing dot
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(waveColor)
                )

                Text(
                    text = "ВОЛНЫ: %.2f м".format(Locale.US, waveHeightM),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = waveColor
                )

                Text(
                    text = "•",
                    fontSize = 10.sp,
                    color = Color.White.copy(alpha = 0.5f)
                )

                // From -> To Direction
                Text(
                    text = "Откуда: ${FishingNavigationEngine.getShortCompassDirection(waveDirectionDeg)} (${waveDirectionDeg.toInt()}°)",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                if (isThunderstorm) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Color(0xFFFF1744)
                    ) {
                        Text(
                            text = "⚡ ГРОЗА / МОЛНИЯ",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                } else if (isRain) {
                    Text(text = "🌧️ Дождь", fontSize = 9.sp, color = Color(0xFF80D8FF), fontWeight = FontWeight.Bold)
                } else if (isSnow) {
                    Text(text = "❄️ Снег", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Sub-row: Wind details
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Air,
                    contentDescription = null,
                    tint = AtmosphereSunYellow,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = "Ветер: %.1f км/ч (%s %d°) • %s".format(
                        Locale.US,
                        windSpeedKmh,
                        windDirRu,
                        windDirectionDeg.toInt(),
                        getWaveHeightLabel(waveHeightM)
                    ),
                    fontSize = 9.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Windy Color Gradient Scale Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.width(220.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF00E5FF), // 0.2m Cyan
                                    Color(0xFF00E676), // 0.6m Green
                                    Color(0xFFFFD600), // 1.1m Yellow
                                    Color(0xFFFF9100), // 1.6m Amber
                                    Color(0xFFFF3D00), // 2.3m Orange
                                    Color(0xFFFF1744), // 3.2m Red
                                    Color(0xFFD50000)  // 4.0m+ Crimson
                                )
                            )
                        )
                )
            }

            Row(
                modifier = Modifier.width(220.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "0м", fontSize = 8.sp, color = Color(0xFF00E5FF), fontWeight = FontWeight.Bold)
                Text(text = "0.7м", fontSize = 8.sp, color = Color(0xFF00E676))
                Text(text = "1.5м", fontSize = 8.sp, color = Color(0xFFFFD600))
                Text(text = "2.5м", fontSize = 8.sp, color = Color(0xFFFF3D00))
                Text(text = "3.5м+", fontSize = 8.sp, color = Color(0xFFD50000), fontWeight = FontWeight.Bold)
            }
        }
    }
}
