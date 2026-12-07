package com.example.hackathon.data.health

import com.example.hackathon.data.model.DailyHealthLog
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.roundToInt

/** The ranges offered by the Health Trends card. */
enum class BpTrendRange(val days: Int) {
  SEVEN_DAYS(7),
  THIRTY_DAYS(30),
  /** Doctor reports: plot every shared reading, regardless of age. */
  ALL(3650)
}

/** One plotted day. Values are the average of every reading recorded that day. */
data class BpDayPoint(
  val dayStartMillis: Long,
  val dayOffset: Int,
  val systolic: Int,
  val diastolic: Int,
  val readingCount: Int
)

/**
 * Immutable state rendered by the Health Trends card. When [readingCount] is below two the
 * card shows its empty state instead of a chart.
 */
data class BpTrendState(
  val range: BpTrendRange = BpTrendRange.SEVEN_DAYS,
  val windowStartMillis: Long = 0L,
  val todayStartMillis: Long = 0L,
  val points: List<BpDayPoint> = emptyList(),
  val readingCount: Int = 0,
  val latestSystolic: Int? = null,
  val latestDiastolic: Int? = null,
  val latestTimestamp: Long? = null,
  val averageSystolic: Int? = null,
  val averageDiastolic: Int? = null
) {
  val hasTrend: Boolean get() = readingCount >= 2
}

/**
 * Pure calculation used by the card and by unit tests. Readings are grouped by local calendar
 * day, each day is averaged once, and days without a reading are simply absent from [points].
 * A line drawn through [points] therefore connects only real readings.
 */
object BloodPressureTrendCalculator {

  fun calculate(
    logs: List<DailyHealthLog>,
    range: BpTrendRange,
    nowMillis: Long,
    timeZone: TimeZone = TimeZone.getDefault()
  ): BpTrendState {
    val todayStart = startOfDay(nowMillis, timeZone)
    val windowStart = startOfDay(nowMillis, timeZone).let { start ->
      Calendar.getInstance(timeZone).apply {
        timeInMillis = start
        add(Calendar.DAY_OF_MONTH, -(range.days - 1))
      }.timeInMillis
    }

    val dayOffsets = HashMap<Long, Int>(range.days)
    Calendar.getInstance(timeZone).apply {
      timeInMillis = windowStart
      repeat(range.days) { index ->
        dayOffsets[startOfDay(timeInMillis, timeZone)] = index
        add(Calendar.DAY_OF_MONTH, 1)
      }
    }

    val readings = logs
      .asSequence()
      .filter { it.systolic > 0 && it.diastolic > 0 }
      .filter { it.timestamp in windowStart..nowMillis }
      .sortedBy { it.timestamp }
      .toList()

    if (readings.isEmpty()) {
      return BpTrendState(
        range = range,
        windowStartMillis = windowStart,
        todayStartMillis = todayStart
      )
    }

    val byDay = readings.groupBy { startOfDay(it.timestamp, timeZone) }
    val points = byDay.mapNotNull { (dayStart, dayReadings) ->
      val offset = dayOffsets[dayStart] ?: return@mapNotNull null
      BpDayPoint(
        dayStartMillis = dayStart,
        dayOffset = offset,
        systolic = dayReadings.map { it.systolic }.average().roundToInt(),
        diastolic = dayReadings.map { it.diastolic }.average().roundToInt(),
        readingCount = dayReadings.size
      )
    }.sortedBy { it.dayOffset }

    val latest = readings.last()
    return BpTrendState(
      range = range,
      windowStartMillis = windowStart,
      todayStartMillis = todayStart,
      points = points,
      readingCount = readings.size,
      latestSystolic = latest.systolic,
      latestDiastolic = latest.diastolic,
      latestTimestamp = latest.timestamp,
      averageSystolic = readings.map { it.systolic }.average().roundToInt(),
      averageDiastolic = readings.map { it.diastolic }.average().roundToInt()
    )
  }

  fun startOfDay(timestamp: Long, timeZone: TimeZone = TimeZone.getDefault()): Long =
    Calendar.getInstance(timeZone).apply {
      timeInMillis = timestamp
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}
