package com.example.hackathon.data.model.mch

import java.util.Calendar
import java.util.Locale

enum class MchReminderKind {
  ANC,
  VACCINATION
}

data class MchReminderRequest(
  val id: String,
  val kind: MchReminderKind,
  val patientUid: String,
  val dueAt: Long,
  val title: String,
  val message: String,
  val enabled: Boolean = true
)

object MchReminderInputs {
  const val DEFAULT_LEAD_DAYS = 1
  const val DEFAULT_HOUR = 9

  fun isValidDueDate(dueAt: Long, now: Long = System.currentTimeMillis()): Boolean = dueAt > now

  fun triggerAtForDueDate(
    dueAt: Long,
    now: Long,
    leadDays: Int = DEFAULT_LEAD_DAYS,
    hour: Int = DEFAULT_HOUR
  ): Long {
    val calendar = Calendar.getInstance().apply {
      timeInMillis = dueAt - leadDays * MchSchedule.DAY_MS
      set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
    return if (calendar.timeInMillis <= now) dueAt else calendar.timeInMillis
  }

  fun reminderId(kind: MchReminderKind, entityId: String): String =
    "MCH-${kind.name.uppercase(Locale.ROOT)}-$entityId"

  fun requestCode(patientUid: String, reminderId: String, action: String): Int =
    "${patientUid.trim().ifBlank { "local-device" }}:$reminderId:$action".hashCode() and Int.MAX_VALUE

  fun content(kind: MchReminderKind, label: String): Pair<String, String> = when (kind) {
    MchReminderKind.ANC -> "ANC visit due" to "$label is due. Review your visit date and notes."
    MchReminderKind.VACCINATION -> "Vaccine dose due" to "$label is due. Check your child's vaccination record."
  }
}
