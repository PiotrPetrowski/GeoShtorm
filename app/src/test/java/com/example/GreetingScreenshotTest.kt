package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.model.AtmosphereCondition
import com.example.data.model.FishingSafetyInfo
import com.example.data.model.SafetyLevel
import com.example.data.model.WaveCondition
import com.example.data.model.WindCondition
import com.example.ui.components.WaveDetailsCard
import com.example.ui.theme.GeoShtormTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    val sampleWave = WaveCondition(
      heightMeters = 1.4,
      directionDegrees = 135.0,
      directionCompass = "ЮВ",
      directionFullRu = "Юго-Восточный",
      periodSeconds = 5.6,
      windWaveHeightMeters = 0.9,
      swellWaveHeightMeters = 0.5,
      seaStateBeaufort = "3 балла — Легкое волнение",
      isAlertExceeded = false,
      alertThresholdMeters = 1.5f
    )

    composeTestRule.setContent {
      GeoShtormTheme {
        WaveDetailsCard(
          wave = sampleWave,
          thresholdMeters = 1.5f
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
