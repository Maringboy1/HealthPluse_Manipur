package com.example.hackathon.data.model.mch

object MchStatus {
  const val DUE = "DUE"
  const val ADMINISTERED = "ADMINISTERED"
  const val COMPLETED = "COMPLETED"
}

object MchSchedule {
  const val DAY_MS = 24L * 60L * 60L * 1000L
  const val WEEK_MS = 7L * DAY_MS

  data class AncMilestone(
    val key: String,
    val title: String,
    val description: String,
    val dueWeek: Int,
    val windowStartWeek: Int,
    val windowEndWeek: Int
  )

  data class VaccineDose(
    val code: String,
    val label: String,
    val windowLabel: String,
    val dueWeek: Int,
    val description: String
  )

  val ancMilestones = listOf(
    AncMilestone(
      key = "ANC_1",
      title = "ANC 1 (First 12 Weeks)",
      description = "Registration, Blood & Urine Tests, TT injection 1, Folic Acid tablets.",
      dueWeek = 12,
      windowStartWeek = 0,
      windowEndWeek = 12
    ),
    AncMilestone(
      key = "ANC_2",
      title = "ANC 2 (14 - 26 Weeks)",
      description = "Physical checkup, Ultrasound scan, Blood Pressure, Iron-Folic tablets.",
      dueWeek = 26,
      windowStartWeek = 14,
      windowEndWeek = 26
    ),
    AncMilestone(
      key = "ANC_3",
      title = "ANC 3 (28 - 34 Weeks)",
      description = "Pre-eclampsia screening, TT Booster dose, Gestational Diabetes check.",
      dueWeek = 34,
      windowStartWeek = 28,
      windowEndWeek = 34
    ),
    AncMilestone(
      key = "ANC_4",
      title = "ANC 4 (36 Weeks to Delivery)",
      description = "Birth preparedness plan, Booking institutional delivery at PHC/Hospital under JSSK.",
      dueWeek = 36,
      windowStartWeek = 36,
      windowEndWeek = 40
    )
  )

  val vaccineDoses = listOf(
    VaccineDose("BCG", "BCG (Tuberculosis)", "At Birth", 0, "Tuberculosis protection at birth."),
    VaccineDose("OPV_0", "OPV-0 (Polio)", "At Birth", 0, "Birth dose of oral polio vaccine."),
    VaccineDose("HEP_B_BIRTH", "Hepatitis B (Birth Dose)", "At Birth", 0, "Hepatitis B birth dose."),
    VaccineDose("PENTA_1", "Pentavalent 1", "6 Weeks", 6, "Diphtheria, tetanus, pertussis, hepatitis B and Hib."),
    VaccineDose("ROTA_1", "Rotavirus 1", "6 Weeks", 6, "First rotavirus dose."),
    VaccineDose("PCV_1", "PCV 1", "6 Weeks", 6, "First pneumococcal conjugate dose."),
    VaccineDose("OPV_1", "OPV 1", "6 Weeks", 6, "First follow-up oral polio dose."),
    VaccineDose("PENTA_2", "Pentavalent 2", "10 Weeks", 10, "Second pentavalent dose."),
    VaccineDose("ROTA_2", "Rotavirus 2", "10 Weeks", 10, "Second rotavirus dose."),
    VaccineDose("OPV_2", "OPV 2", "10 Weeks", 10, "Second follow-up oral polio dose."),
    VaccineDose("PENTA_3", "Pentavalent 3", "14 Weeks", 14, "Third pentavalent dose."),
    VaccineDose("FIPV_1", "fIPV 1", "14 Weeks", 14, "First fractional inactivated polio dose."),
    VaccineDose("PCV_2", "PCV 2", "14 Weeks", 14, "Second pneumococcal conjugate dose."),
    VaccineDose("OPV_3", "OPV 3", "14 Weeks", 14, "Third follow-up oral polio dose."),
    VaccineDose("MR_1", "MR 1 (Measles-Rubella)", "9 - 12 Months", 39, "First measles-rubella dose."),
    VaccineDose("PCV_BOOSTER", "PCV Booster", "9 - 12 Months", 39, "Pneumococcal conjugate booster."),
    VaccineDose("VITAMIN_A_1", "Vitamin A Dose 1", "9 - 12 Months", 39, "First vitamin A dose."),
    VaccineDose("DPT_BOOSTER_1", "DPT Booster 1", "16 - 24 Months", 70, "Diphtheria, tetanus and pertussis booster."),
    VaccineDose("MR_2", "MR 2", "16 - 24 Months", 70, "Second measles-rubella dose."),
    VaccineDose("OPV_BOOSTER", "OPV Booster", "16 - 24 Months", 70, "Oral polio booster dose.")
  )

  fun expectedDeliveryDate(lmpDate: Long): Long = lmpDate + 40 * WEEK_MS

  fun gestationalWeekAt(lmpDate: Long, now: Long = System.currentTimeMillis()): Int {
    val weeks = ((now - lmpDate) / WEEK_MS).toInt()
    return weeks.coerceIn(0, 45)
  }

  fun ancDueAt(lmpDate: Long, milestoneKey: String): Long? =
    ancMilestones.firstOrNull { it.key == milestoneKey }?.let { lmpDate + it.dueWeek * WEEK_MS }

  fun ancWindowEndAt(lmpDate: Long, milestoneKey: String): Long? =
    ancMilestones.firstOrNull { it.key == milestoneKey }?.let { lmpDate + it.windowEndWeek * WEEK_MS }

  fun vaccineDueAt(dateOfBirth: Long, vaccineCode: String): Long? =
    vaccineDoses.firstOrNull { it.code == vaccineCode }?.let { dateOfBirth + it.dueWeek * WEEK_MS }
}
