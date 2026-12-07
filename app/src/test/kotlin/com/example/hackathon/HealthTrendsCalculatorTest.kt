package com.example.hackathon

import com.example.hackathon.data.health.BloodPressureTrendCalculator
import com.example.hackathon.data.health.BpTrendRange
import com.example.hackathon.data.model.DailyHealthLog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class HealthTrendsCalculatorTest {

  private val utc = TimeZone.getTimeZone("UTC")
  private val now = atUtc(2026, Calendar.DECEMBER, 3, 23, 0)

  private fun atUtc(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long =
    Calendar.getInstance(utc).apply {
      clear()
      set(year, month, day, hour, minute, 0)
    }.timeInMillis

  private fun reading(dayOffset: Int, hour: Int, systolic: Int, diastolic: Int): DailyHealthLog {
    val timestamp = Calendar.getInstance(utc).apply {
      timeInMillis = now
      add(Calendar.DAY_OF_MONTH, dayOffset)
      set(Calendar.HOUR_OF_DAY, hour)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    return DailyHealthLog(
      id = "log-$dayOffset-$hour",
      timestamp = timestamp,
      systolic = systolic,
      diastolic = diastolic
    )
  }

  @Test
  fun sevenDayRange_excludesOlderReadingsAndMapsDayOffsets() {
    val state = BloodPressureTrendCalculator.calculate(
      logs = listOf(
        reading(dayOffset = -7, hour = 9, systolic = 200, diastolic = 120),
        reading(dayOffset = -6, hour = 9, systolic = 120, diastolic = 80),
        reading(dayOffset = 0, hour = 9, systolic = 130, diastolic = 85)
      ),
      range = BpTrendRange.SEVEN_DAYS,
      nowMillis = now,
      timeZone = utc
    )

    assertEquals(2, state.readingCount)
    assertEquals(listOf(0, 6), state.points.map { it.dayOffset })
    assertFalse(state.points.any { it.systolic == 200 })
  }

  @Test
  fun thirtyDayRange_includesTwentyNineDaysBack() {
    val state = BloodPressureTrendCalculator.calculate(
      logs = listOf(
        reading(dayOffset = -30, hour = 9, systolic = 200, diastolic = 120),
        reading(dayOffset = -29, hour = 9, systolic = 118, diastolic = 76)
      ),
      range = BpTrendRange.THIRTY_DAYS,
      nowMillis = now,
      timeZone = utc
    )

    assertEquals(1, state.readingCount)
    assertFalse(state.hasTrend)
    assertEquals(listOf(0), state.points.map { it.dayOffset })
  }

  @Test
  fun perDayAveraging_groupsMultipleReadingsForTheSameDay() {
    val state = BloodPressureTrendCalculator.calculate(
      logs = listOf(
        reading(dayOffset = -1, hour = 9, systolic = 130, diastolic = 85),
        reading(dayOffset = 0, hour = 8, systolic = 120, diastolic = 80),
        reading(dayOffset = 0, hour = 20, systolic = 140, diastolic = 90)
      ),
      range = BpTrendRange.SEVEN_DAYS,
      nowMillis = now,
      timeZone = utc
    )

    val today = state.points.first { it.dayOffset == 6 }
    assertEquals(130, today.systolic)
    assertEquals(85, today.diastolic)
    assertEquals(2, today.readingCount)
    assertEquals(listOf(5, 6), state.points.map { it.dayOffset })
    assertEquals(130, state.averageSystolic)
    assertEquals(85, state.averageDiastolic)
    assertEquals(140, state.latestSystolic)
    assertEquals(90, state.latestDiastolic)
  }

  @Test
  fun missingDays_areSkippedWithoutInterpolation() {
    val state = BloodPressureTrendCalculator.calculate(
      logs = listOf(
        reading(dayOffset = -6, hour = 9, systolic = 118, diastolic = 78),
        reading(dayOffset = -3, hour = 9, systolic = 124, diastolic = 81),
        reading(dayOffset = 0, hour = 9, systolic = 129, diastolic = 84)
      ),
      range = BpTrendRange.SEVEN_DAYS,
      nowMillis = now,
      timeZone = utc
    )

    assertEquals(3, state.points.size)
    assertEquals(listOf(0, 3, 6), state.points.map { it.dayOffset })
  }

  @Test
  fun fewerThanTwoReadings_isEmptyState() {
    val state = BloodPressureTrendCalculator.calculate(
      logs = listOf(reading(dayOffset = 0, hour = 9, systolic = 128, diastolic = 82)),
      range = BpTrendRange.SEVEN_DAYS,
      nowMillis = now,
      timeZone = utc
    )

    assertEquals(1, state.readingCount)
    assertFalse(state.hasTrend)
    assertEquals(1, state.points.size)
    assertEquals(128, state.latestSystolic)
  }

  @Test
  fun twoReadingsOnTheSameDayAreEnoughToShowTrend() {
    val state = BloodPressureTrendCalculator.calculate(
      logs = listOf(
        reading(dayOffset = 0, hour = 8, systolic = 126, diastolic = 80),
        reading(dayOffset = 0, hour = 20, systolic = 132, diastolic = 86)
      ),
      range = BpTrendRange.SEVEN_DAYS,
      nowMillis = now,
      timeZone = utc
    )

    assertEquals(2, state.readingCount)
    assertTrue(state.hasTrend)
    assertEquals(1, state.points.size)
    assertEquals(129, state.points.single().systolic)
    assertEquals(83, state.points.single().diastolic)
  }
}
