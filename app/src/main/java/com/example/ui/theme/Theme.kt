package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = Color(0xFF90CDFF),
    onPrimary = Color(0xFF003355),
    primaryContainer = Color(0xFF004B77),
    onPrimaryContainer = Color(0xFFD1E4FF),
    secondary = OceanTealContainer,
    onSecondary = Color(0xFF00363D),
    secondaryContainer = Color(0xFF004F58),
    onSecondaryContainer = Color(0xFF97F0FF),
    tertiary = Color(0xFFFFB4AB),
    background = PolishDarkBackground,
    onBackground = PolishDarkOnSurface,
    surface = PolishDarkSurface,
    onSurface = PolishDarkOnSurface,
    surfaceVariant = PolishDarkSurfaceVariant,
    onSurfaceVariant = PolishDarkOnSurfaceVariant,
    outline = PolishDarkBorder,
    outlineVariant = Color(0xFF334155),
    error = WaveAlertRed
  )

private val LightColorScheme =
  lightColorScheme(
    primary = BrandNavyPrimary,
    onPrimary = Color.White,
    primaryContainer = BrandSkyContainer,
    onPrimaryContainer = BrandOnSkyContainer,
    secondary = OceanTeal,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCE8E9),
    onSecondaryContainer = Color(0xFF051F23),
    tertiary = OceanCoral,
    background = PolishLightBackground,
    onBackground = PolishLightOnSurface,
    surface = PolishLightSurface,
    onSurface = PolishLightOnSurface,
    surfaceVariant = PolishLightSurfaceVariant,
    onSurfaceVariant = PolishLightOnSurfaceVariant,
    outline = PolishLightBorder,
    outlineVariant = Color(0xFFCBD5E1),
    error = WaveAlertRed
  )

@Composable
fun GeoShtormTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  GeoShtormTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}

