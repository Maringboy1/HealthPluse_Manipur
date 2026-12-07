package com.example.hackathon.data.model

data class MedicineReminder(
  val id: String,
  val name: String,
  val prescribedDose: String,
  val instructions: String,
  val hour: Int,
  val minute: Int,
<<<<<<< HEAD
  val enabled: Boolean = true,
  /** Additional daily dose times in minutes from midnight; the first time stays in hour/minute. */
  val doseTimes: List<Int> = emptyList(),
  /** e.g. "Before food", "After food", "With food", "Anytime". */
  val foodTiming: String = "",
  /** 0 means an ongoing course. */
  val courseDays: Int = 0,
  val startedAt: Long = 0L
) {
  /** Every dose time for the day, sorted and de-duplicated, in minutes from midnight. */
  val allDoseMinutes: List<Int>
    get() = (listOf(hour * 60 + minute) + doseTimes)
      .filter { it in 0 until 24 * 60 }
      .distinct()
      .sorted()

  val timesPerDay: Int get() = allDoseMinutes.size
}
=======
  val enabled: Boolean = true
)
>>>>>>> origin/main

enum class MedicineReminderAction {
  TAKEN,
  SNOOZED
}

data class MedicineReminderEvent(
  val reminderId: String,
  val medicineName: String,
  val action: MedicineReminderAction,
  val timestamp: Long
)
