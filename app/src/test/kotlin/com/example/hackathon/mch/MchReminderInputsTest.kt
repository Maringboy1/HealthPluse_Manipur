package com.example.hackathon.mch

import com.example.hackathon.data.model.mch.MchReminderInputs
import com.example.hackathon.data.model.mch.MchReminderKind
import com.example.hackathon.data.model.mch.MchSchedule
import java.text.SimpleDateFormat
import java.util.Date
import java.util.TimeZone
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MchReminderInputsTest {

  private val originalTimeZone = TimeZone.getDefault()

  @Before
  fun useUtc() {
    TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
  }

  @After
  fun restoreTimeZone() {
    TimeZone.setDefault(originalTimeZone)
  }

  private fun utc(value: String): Long =
    SimpleDateFormat("yyyy-MM-dd HH:mm").apply { timeZone = TimeZone.getTimeZone("UTC") }
      .parse(value)?.time ?: error("Invalid test timestamp")

  private fun display(timestamp: Long): String =
    SimpleDateFormat("yyyy-MM-dd HH:mm").apply { timeZone = TimeZone.getTimeZone("UTC") }
      .format(Date(timestamp))

  @Test
  fun dueDateReminderIsScheduledOneDayEarlierAtNine() {
    val dueAt = utc("2026-06-10 12:00")
    val now = utc("2026-06-01 00:00")
    assertEquals(
      "2026-06-09 09:00",
      display(MchReminderInputs.triggerAtForDueDate(dueAt, now))
    )
    assertEquals(
      "2026-06-07 09:00",
      display(MchReminderInputs.triggerAtForDueDate(dueAt, now, leadDays = 3, hour = 9))
    )
  }

  @Test
  fun pastLeadTimeFallsBackToDueDateAndInvalidDatesAreRejected() {
    val dueAt = utc("2026-06-10 12:00")
    val now = dueAt - 2 * 60 * 60 * 1000L
    assertEquals(dueAt, MchReminderInputs.triggerAtForDueDate(dueAt, now))
    assertTrue(MchReminderInputs.isValidDueDate(dueAt, now))
    assertFalse(MchReminderInputs.isValidDueDate(now - 1L, now))
    assertFalse(MchReminderInputs.isValidDueDate(now, now))
  }

  @Test
  fun reminderIdsAndRequestCodesAreDeterministicAndPatientScoped() {
    assertEquals(
      "MCH-ANC-visit-1",
      MchReminderInputs.reminderId(MchReminderKind.ANC, "visit-1")
    )
    assertEquals(
      "MCH-VACCINATION-dose-1",
      MchReminderInputs.reminderId(MchReminderKind.VACCINATION, "dose-1")
    )
    val code = MchReminderInputs.requestCode("pat-1", "dose-1", "ACTION")
    assertEquals(code, MchReminderInputs.requestCode("pat-1", "dose-1", "ACTION"))
    assertEquals(code, MchReminderInputs.requestCode(" pat-1 ", "dose-1", "ACTION"))
    assertNotEquals(code, MchReminderInputs.requestCode("pat-2", "dose-1", "ACTION"))
    assertTrue(code >= 0)
  }

  @Test
  fun reminderContentNamesTheDueMilestoneOrVaccine() {
    val anc = MchReminderInputs.content(MchReminderKind.ANC, "ANC 2 (14 - 26 Weeks)")
    assertTrue(anc.first.contains("ANC"))
    assertTrue(anc.second.contains("ANC 2 (14 - 26 Weeks)"))
    val vaccine = MchReminderInputs.content(MchReminderKind.VACCINATION, "BCG (Tuberculosis)")
    assertTrue(vaccine.first.contains("Vaccine"))
    assertTrue(vaccine.second.contains("BCG (Tuberculosis)"))
    assertEquals(7 * MchSchedule.DAY_MS, MchSchedule.WEEK_MS)
  }
}
