package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.util.MarineUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("GeoShtorm", appName)
  }

  @Test
  fun `test compass direction russian conversion`() {
    assertEquals("С", MarineUtils.degreesToCompassRu(0.0))
    assertEquals("СВ", MarineUtils.degreesToCompassRu(45.0))
    assertEquals("В", MarineUtils.degreesToCompassRu(90.0))
    assertEquals("ЮВ", MarineUtils.degreesToCompassRu(135.0))
    assertEquals("Ю", MarineUtils.degreesToCompassRu(180.0))
    assertEquals("ЮЗ", MarineUtils.degreesToCompassRu(225.0))
    assertEquals("З", MarineUtils.degreesToCompassRu(270.0))
    assertEquals("СЗ", MarineUtils.degreesToCompassRu(315.0))
  }

  @Test
  fun `test beaufort scale calculation`() {
    val (calmBf, calmText) = MarineUtils.calculateBeaufortScale(0.5)
    assertEquals(0, calmBf)
    assertTrue(calmText.contains("Штиль"))

    val (stormBf, stormText) = MarineUtils.calculateBeaufortScale(80.0)
    assertEquals(9, stormBf)
    assertTrue(stormText.contains("Шторм"))
  }

  @Test
  fun `test fishing safety evaluation`() {
    val safetyCalm = MarineUtils.evaluateFishingSafety(0.3, 10.0)
    assertEquals(com.example.data.model.SafetyLevel.EXCELLENT, safetyCalm.safetyLevel)

    val safetyStorm = MarineUtils.evaluateFishingSafety(2.5, 60.0)
    assertEquals(com.example.data.model.SafetyLevel.STORM_WARNING, safetyStorm.safetyLevel)
  }

  @Test
  fun `test daily forecast date formatting`() {
    assertEquals("СЕГОДНЯ", MarineUtils.formatDailyCardLabel("2026-08-20", 0))
    assertEquals("ЗАВТРА", MarineUtils.formatDailyCardLabel("2026-08-21", 1))

    val dayLabel = MarineUtils.formatDailyCardLabel("2026-08-22", 2)
    assertNotNull(dayLabel)
    assertTrue(dayLabel.isNotEmpty())

    val fullDate = MarineUtils.formatFullDateRussian("2026-08-20", 0)
    assertTrue(fullDate.startsWith("Сегодня, "))
  }
}
