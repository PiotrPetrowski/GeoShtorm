package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.data.model.SurvivalCategory
import com.example.data.model.SurvivalGuideItem

@Composable
fun SurvivalGuideThumbnail(
    guide: SurvivalGuideItem,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val categoryColors = getCategoryColors(guide.category, guide.dangerLevel)

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = categoryColors.first.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, categoryColors.second.copy(alpha = 0.6f)),
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
    ) {
        if (!guide.imageUrl.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(guide.imageUrl)
                    .crossfade(300)
                    .build(),
                contentDescription = guide.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(categoryColors.first, categoryColors.second)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            color = categoryColors.second,
                            modifier = Modifier.size(size / 3)
                        )
                    }
                },
                error = {
                    // Fallback thumbnail with emoji and styled category gradient
                    ThumbnailFallback(guide = guide, categoryColors = categoryColors)
                }
            )
        } else {
            ThumbnailFallback(guide = guide, categoryColors = categoryColors)
        }
    }
}

@Composable
private fun ThumbnailFallback(
    guide: SurvivalGuideItem,
    categoryColors: Pair<Color, Color>
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(categoryColors.second.copy(alpha = 0.3f), categoryColors.first),
                    radius = 80f
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = guide.iconEmoji,
            fontSize = 26.sp
        )
    }
}

@Composable
fun SurvivalGuideHeroImage(
    guide: SurvivalGuideItem,
    height: Dp = 180.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val categoryColors = getCategoryColors(guide.category, guide.dangerLevel)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = categoryColors.first,
        border = BorderStroke(1.dp, categoryColors.second.copy(alpha = 0.5f)),
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(14.dp))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!guide.imageUrl.isNullOrBlank()) {
                SubcomposeAsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(guide.imageUrl)
                        .crossfade(350)
                        .build(),
                    contentDescription = guide.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = {
                        HeroImageLoadingState(categoryColors = categoryColors, guide = guide)
                    },
                    error = {
                        HeroImageFallbackState(guide = guide, categoryColors = categoryColors)
                    }
                )
            } else {
                HeroImageFallbackState(guide = guide, categoryColors = categoryColors)
            }

            // Bottom Gradient Scrim with species details
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color(0xEB030B14))
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    guide.scientificName?.let { latin ->
                        Text(
                            text = latin,
                            color = Color(0xFFE0F7FA),
                            fontSize = 11.5.sp,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    Spacer(modifier = Modifier.size(6.dp))
                    Surface(
                        color = categoryColors.second.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(0.5.dp, categoryColors.second.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = guide.dangerLevel,
                            color = categoryColors.second,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroImageLoadingState(
    categoryColors: Pair<Color, Color>,
    guide: SurvivalGuideItem
) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val alpha by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(
                        categoryColors.first,
                        categoryColors.second.copy(alpha = alpha),
                        categoryColors.first
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CircularProgressIndicator(
                strokeWidth = 2.5.dp,
                color = categoryColors.second,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = "Загрузка фото ${guide.title}...",
                color = Color(0xFFB0BEC5),
                fontSize = 11.5.sp
            )
        }
    }
}

@Composable
private fun HeroImageFallbackState(
    guide: SurvivalGuideItem,
    categoryColors: Pair<Color, Color>
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        categoryColors.first,
                        categoryColors.second.copy(alpha = 0.35f),
                        Color(0xFF04101D)
                    )
                )
            )
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                color = categoryColors.second.copy(alpha = 0.2f),
                shape = CircleShape,
                border = BorderStroke(1.5.dp, categoryColors.second.copy(alpha = 0.6f)),
                modifier = Modifier.size(58.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = guide.iconEmoji, fontSize = 32.sp)
                }
            }

            Text(
                text = guide.title,
                color = Color.White,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            guide.scientificName?.let { latin ->
                Text(
                    text = latin,
                    color = Color(0xFF80DEEA),
                    fontSize = 12.sp,
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private fun getCategoryColors(category: SurvivalCategory, dangerLevel: String): Pair<Color, Color> {
    return when {
        dangerLevel == "СМЕРТЕЛЬНО" -> Pair(Color(0xFF2A0808), Color(0xFFEF4444))
        dangerLevel == "ВЫСОКИЙ РИСК" -> Pair(Color(0xFF2A1504), Color(0xFFF97316))
        category == SurvivalCategory.SURVIVAL -> Pair(Color(0xFF0F2618), Color(0xFF10B981))
        category == SurvivalCategory.WATER -> Pair(Color(0xFF061E2E), Color(0xFF00E5FF))
        category == SurvivalCategory.FIRST_AID -> Pair(Color(0xFF240A18), Color(0xFFF43F5E))
        category == SurvivalCategory.FIRE -> Pair(Color(0xFF2E1505), Color(0xFFFF9800))
        category == SurvivalCategory.ORIENTATION -> Pair(Color(0xFF0D1B2A), Color(0xFF38BDF8))
        else -> Pair(Color(0xFF071B2C), Color(0xFF00E5FF))
    }
}
