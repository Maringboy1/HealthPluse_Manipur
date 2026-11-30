package com.example.hackathon.data.model

data class MedicineReminder(
  val id: String,
  val name: String,
  val prescribedDose: String,
  val instructions: String,
  val hour: Int,
  val minute: Int,
  val enabled: Boolean = true
)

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
