package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BrandNavyDark
import com.example.ui.theme.BrandNavyPrimary
import com.example.ui.theme.OceanCoral
import com.example.ui.theme.OceanTeal
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WaveWindCompassDial(
    waveDegrees: Double,
    windDegrees: Double,
    waveCompassRu: String,
    windCompassRu: String,
    modifier: Modifier = Modifier,
    size: Dp = 160.dp
) {
    val animatedWaveAngle by animateFloatAsState(
        targetValue = waveDegrees.toFloat(),
        animationSpec = tween(durationMillis = 800),
        label = "wave_angle_anim"
    )

    val animatedWindAngle by animateFloatAsState(
        targetValue = windDegrees.toFloat(),
        animationSpec = tween(durationMillis = 800),
        label = "wind_angle_anim"
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "РОЗА НАПРАВЛЕНИЙ",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Black,
            color = BrandNavyPrimary,
            letterSpacing = 1.sp,
            fontSize = 11.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier.size(size),
            contentAlignment = Alignment.Center
        ) {
            // Compass Rose Background Dial
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                val radius = (this.size.minDimension / 2f) - 10f

                // Outer circle
                drawCircle(
                    color = Color.Gray.copy(alpha = 0.25f),
                    radius = radius,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )

                // Inner reference circles
                drawCircle(
                    color = Color.Gray.copy(alpha = 0.12f),
                    radius = radius * 0.65f,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )

                // Degree ticks
                for (i in 0 until 360 step 30) {
                    val angleRad = (i - 90) * (PI / 180f)
                    val tickLen = if (i % 90 == 0) 12f else 6f
                    val startX = center.x + (radius - tickLen) * cos(angleRad).toFloat()
                    val startY = center.y + (radius - tickLen) * sin(angleRad).toFloat()
                    val endX = center.x + radius * cos(angleRad).toFloat()
                    val endY = center.y + radius * sin(angleRad).toFloat()

                    drawLine(
                        color = if (i % 90 == 0) Color.Gray.copy(alpha = 0.7f) else Color.Gray.copy(alpha = 0.35f),
                        start = Offset(startX, startY),
                        end = Offset(endX, endY),
                        strokeWidth = if (i % 90 == 0) 2.dp.toPx() else 1.dp.toPx()
                    )
                }

                // Wave direction arrow (Navy Primary)
                rotate(degrees = animatedWaveAngle, pivot = center) {
                    val arrowLength = radius * 0.85f
                    val arrowWidth = 14f
                    val arrowPath = Path().apply {
                        moveTo(center.x, center.y - arrowLength)
                        lineTo(center.x - arrowWidth, center.y - arrowLength * 0.45f)
                        lineTo(center.x - arrowWidth / 3f, center.y - arrowLength * 0.45f)
                        lineTo(center.x - arrowWidth / 3f, center.y + arrowLength * 0.3f)
                        lineTo(center.x + arrowWidth / 3f, center.y + arrowLength * 0.3f)
                        lineTo(center.x + arrowWidth / 3f, center.y - arrowLength * 0.45f)
                        lineTo(center.x + arrowWidth, center.y - arrowLength * 0.45f)
                        close()
                    }
                    drawPath(
                        path = arrowPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(BrandNavyPrimary, BrandNavyDark)
                        )
                    )
                }

                // Wind direction arrow (Teal)
                rotate(degrees = animatedWindAngle, pivot = center) {
                    val arrowLength = radius * 0.7f
                    val headSize = 12f
                    val windPath = Path().apply {
                        moveTo(center.x, center.y - arrowLength)
                        lineTo(center.x - headSize, center.y - arrowLength + headSize * 1.4f)
                        lineTo(center.x + headSize, center.y - arrowLength + headSize * 1.4f)
                        close()
                    }
                    drawPath(
                        path = windPath,
                        color = OceanTeal
                    )
                    drawLine(
                        color = OceanTeal,
                        start = Offset(center.x, center.y - arrowLength),
                        end = Offset(center.x, center.y + arrowLength * 0.4f),
                        strokeWidth = 2.5f
                    )
                }

                // Center hub
                drawCircle(
                    color = BrandNavyPrimary,
                    radius = 5.dp.toPx(),
                    center = center
                )
            }

            // Cardinal direction labels (С, В, Ю, З)
            Text(
                text = "С",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = OceanCoral,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 2.dp)
            )
            Text(
                text = "Ю",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 2.dp)
            )
            Text(
                text = "В",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 4.dp)
            )
            Text(
                text = "З",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Legend row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Wave indicator
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(BrandNavyPrimary)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Волна: $waveCompassRu (${waveDegrees.toInt()}°)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = BrandNavyPrimary
                )
            }

            // Wind indicator
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(OceanTeal)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Ветер: $windCompassRu (${windDegrees.toInt()}°)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = OceanTeal
                )
            }
        }
    }
}

@Composable
fun DirectionArrowBadge(
    degrees: Double,
    compassRu: String,
    label: String,
    color: Color = BrandNavyPrimary,
    modifier: Modifier = Modifier
) {
    val animatedDegrees by animateFloatAsState(
        targetValue = degrees.toFloat(),
        animationSpec = tween(durationMillis = 600),
        label = "arrow_badge_rot"
    )

    Surface(
        modifier = modifier.testTag("direction_badge_${label.lowercase()}"),
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.12f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .rotate(animatedDegrees),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(20.dp)) {
                    val path = Path().apply {
                        moveTo(size.width / 2f, 0f)
                        lineTo(0f, size.height)
                        lineTo(size.width / 2f, size.height * 0.7f)
                        lineTo(size.width, size.height)
                        close()
                    }
                    drawPath(path = path, color = color)
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "$compassRu (${degrees.toInt()}°)",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

