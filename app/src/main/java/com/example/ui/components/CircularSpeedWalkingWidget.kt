package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsBoat
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.util.Locale

enum class MovementActivityType(
    val titleRu: String,
    val iconEmoji: String
) {
    STATIONARY("Стоит", "🛑"),
    WALKING("Ходьба", "🚶‍♂️"),
    RUNNING("Бег", "🏃"),
    BOAT_SPEED("Катер", "🚤"),
    FAST_TRANSIT("Ход", "⚡")
}

fun detectMovementActivity(speedKmh: Double, stepCount: Int): MovementActivityType {
    return when {
        speedKmh < 0.8 -> MovementActivityType.STATIONARY
        speedKmh in 0.8..6.5 -> MovementActivityType.WALKING
        speedKmh in 6.5..15.0 -> MovementActivityType.RUNNING
        speedKmh in 15.0..45.0 -> MovementActivityType.BOAT_SPEED
        else -> MovementActivityType.FAST_TRANSIT
    }
}

/**
 * High-tech Circular Marine Speedometer & Walking/Steps HUD Widget.
 * Positioned in bottom-left corner of the interactive sea map.
 */
@Composable
fun CircularSpeedWalkingWidget(
    speedKmh: Double,
    distanceMeters: Double,
    stepCount: Int,
    onResetOdometer: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isDetailDialogOpen by remember { mutableStateOf(false) }
    var speedUnitKnots by remember { mutableStateOf(false) }

    val activityType = remember(speedKmh, stepCount) {
        detectMovementActivity(speedKmh, stepCount)
    }

    val displaySpeed = if (speedUnitKnots) speedKmh * 0.539957 else speedKmh
    val unitLabel = if (speedUnitKnots) "узлов" else "км/ч"

    val maxGaugeSpeed = if (speedUnitKnots) 30f else 50f
    val sweepProgress = (displaySpeed.toFloat() / maxGaugeSpeed).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = sweepProgress,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "speed_arc_progress"
    )

    Column(
        modifier = modifier.testTag("circular_speed_walking_widget"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Main Circle Gauge
        Surface(
            modifier = Modifier
                .size(86.dp)
                .shadow(elevation = 12.dp, shape = CircleShape, ambientColor = Color(0xFF00E5FF), spotColor = Color(0xFF00E5FF))
                .clip(CircleShape)
                .clickable { isDetailDialogOpen = true }
                .testTag("circular_speed_gauge_btn"),
            color = Color(0xFF071424).copy(alpha = 0.94f),
            border = BorderStroke(2.dp, Color(0xFF00E5FF).copy(alpha = 0.55f))
        ) {
            Box(
                modifier = Modifier.padding(3.dp),
                contentAlignment = Alignment.Center
            ) {
                // Background & Dynamic Arc Canvas
                Canvas(modifier = Modifier.size(76.dp)) {
                    val strokeWidth = 5.dp.toPx()
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

                    // Track arc (240 degrees)
                    drawArc(
                        color = Color(0xFF132B47),
                        startAngle = 150f,
                        sweepAngle = 240f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Active speed progress arc
                    val activeColor = when {
                        speedKmh < 1.0 -> Color(0xFF80D8FF)
                        speedKmh < 7.0 -> Color(0xFF00E676) // Green for walking
                        speedKmh < 20.0 -> Color(0xFF00E5FF) // Cyan for running/cruising
                        else -> Color(0xFFFFB300) // Amber for fast speed
                    }

                    if (animatedProgress > 0.01f) {
                        drawArc(
                            color = activeColor,
                            startAngle = 150f,
                            sweepAngle = 240f * animatedProgress,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                }

                // Inner Speed Data
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Activity Emoji
                    Text(
                        text = activityType.iconEmoji,
                        fontSize = 11.sp,
                        lineHeight = 11.sp
                    )

                    // Digital Speed Value
                    Text(
                        text = if (displaySpeed < 10) String.format(Locale.US, "%.1f", displaySpeed) else String.format(Locale.US, "%.0f", displaySpeed),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        color = Color.White,
                        lineHeight = 20.sp
                    )

                    // Unit Label
                    Text(
                        text = unitLabel,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00E5FF),
                        lineHeight = 9.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Mini Status Badge (Ходьба / Шаги / Дистанция)
        Surface(
            modifier = Modifier
                .clickable { isDetailDialogOpen = true }
                .testTag("walking_status_pill"),
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF0A1E35).copy(alpha = 0.92f),
            border = BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.35f)),
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = activityType.titleRu,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = when (activityType) {
                        MovementActivityType.WALKING -> Color(0xFF00E676)
                        MovementActivityType.RUNNING -> Color(0xFF00E5FF)
                        MovementActivityType.BOAT_SPEED -> Color(0xFFFFB300)
                        MovementActivityType.FAST_TRANSIT -> Color(0xFFFF5252)
                        MovementActivityType.STATIONARY -> Color.White.copy(alpha = 0.7f)
                    }
                )
                if (stepCount > 0) {
                    Text(
                        text = " • 👣 $stepCount",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                } else if (distanceMeters > 5) {
                    val distStr = if (distanceMeters >= 1000) "%.1f км".format(distanceMeters / 1000.0) else "%.0f м".format(distanceMeters)
                    Text(
                        text = " • 🏁 $distStr",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }

    // Detail Speed & Walking Trip Dialog
    if (isDetailDialogOpen) {
        Dialog(
            onDismissRequest = { isDetailDialogOpen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .clip(RoundedCornerShape(24.dp))
                    .testTag("speed_walking_detail_dialog"),
                color = Color(0xFF071424),
                border = BorderStroke(1.5.dp, Color(0xFF00E5FF).copy(alpha = 0.6f)),
                shadowElevation = 24.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "⏱️", fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Спидометр и Ходьба",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                                Text(
                                    text = "Точный GPS-трекинг и шагомер",
                                    fontSize = 11.sp,
                                    color = Color(0xFF00E5FF)
                                )
                            }
                        }
                        IconButton(
                            onClick = { isDetailDialogOpen = false },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.White)
                        }
                    }

                    HorizontalDivider(
                        color = Color(0xFF1A334F),
                        modifier = Modifier.padding(vertical = 14.dp)
                    )

                    // Big Current Speed Showcase
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF0D253F),
                        border = BorderStroke(1.dp, Color(0xFF00E5FF).copy(alpha = 0.3f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = activityType.iconEmoji,
                                    fontSize = 28.sp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "Режим: ${activityType.titleRu}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF00E5FF)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = String.format(Locale.US, "%.1f", displaySpeed),
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace,
                                color = Color.White
                            )

                            Text(
                                text = unitLabel.uppercase(),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF80D8FF)
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Unit Switcher
                            Row(
                                modifier = Modifier
                                    .background(Color(0xFF071424), RoundedCornerShape(10.dp))
                                    .padding(4.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (!speedUnitKnots) Color(0xFF00E5FF) else Color.Transparent,
                                    modifier = Modifier.clickable { speedUnitKnots = false }
                                ) {
                                    Text(
                                        text = "км/ч",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (!speedUnitKnots) Color(0xFF071424) else Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (speedUnitKnots) Color(0xFF00E5FF) else Color.Transparent,
                                    modifier = Modifier.clickable { speedUnitKnots = true }
                                ) {
                                    Text(
                                        text = "Узлы (Knots)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (speedUnitKnots) Color(0xFF071424) else Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Stats Grid: Distance, Steps, Calories
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Distance Card
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF0F2642),
                            border = BorderStroke(1.dp, Color(0xFF1E466F))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = "🏁 Дистанция", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                                Spacer(modifier = Modifier.height(4.dp))
                                val distFormatted = if (distanceMeters >= 1000) "%.2f км".format(distanceMeters / 1000.0) else "%.0f м".format(distanceMeters)
                                Text(
                                    text = distFormatted,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF00E5FF)
                                )
                            }
                        }

                        // Steps Card
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF0F2642),
                            border = BorderStroke(1.dp, Color(0xFF1E466F))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = "👣 Шаги", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "$stepCount",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF00E676)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Reset Odometer Button
                    Button(
                        onClick = {
                            onResetOdometer()
                            isDetailDialogOpen = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E3A5F)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Сбросить", tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Сбросить одометр и шаги",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
