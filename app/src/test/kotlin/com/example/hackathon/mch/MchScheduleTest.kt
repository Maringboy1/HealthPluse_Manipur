package com.example.hackathon.mch

import com.example.hackathon.data.model.mch.MchSchedule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MchScheduleTest {

  private val lmp = 1_800_000_000_000L
  private val birth = 1_800_500_000_000L

  @Test
  fun ancMilestonesMatchExistingScheduleAndDeriveDueDatesFromLmp() {
    assertEquals(4, MchSchedule.ancMilestones.size)
    assertEquals(
      "Registration, Blood & Urine Tests, TT injection 1, Folic Acid tablets.",
      MchSchedule.ancMilestones.first().description
    )
    assertEquals(lmp + 12 * MchSchedule.WEEK_MS, MchSchedule.ancDueAt(lmp, "ANC_1"))
    assertEquals(lmp + 26 * MchSchedule.WEEK_MS, MchSchedule.ancDueAt(lmp, "ANC_2"))
    assertEquals(lmp + 34 * MchSchedule.WEEK_MS, MchSchedule.ancDueAt(lmp, "ANC_3"))
    assertEquals(lmp + 36 * MchSchedule.WEEK_MS, MchSchedule.ancDueAt(lmp, "ANC_4"))
    assertEquals(lmp + 40 * MchSchedule.WEEK_MS, MchSchedule.ancWindowEndAt(lmp, "ANC_4"))
    assertNull(MchSchedule.ancDueAt(lmp, "ANC_9"))
  }

  @Test
  fun vaccinationDueDatesAreDerivedFromDateOfBirth() {
    assertEquals(20, MchSchedule.vaccineDoses.size)
    assertEquals(birth, MchSchedule.vaccineDueAt(birth, "BCG"))
    assertEquals(birth + 6 * MchSchedule.WEEK_MS, MchSchedule.vaccineDueAt(birth, "PENTA_1"))
    assertEquals(birth + 10 * MchSchedule.WEEK_MS, MchSchedule.vaccineDueAt(birth, "ROTA_2"))
    assertEquals(birth + 14 * MchSchedule.WEEK_MS, MchSchedule.vaccineDueAt(birth, "OPV_3"))
    assertEquals(birth + 39 * MchSchedule.WEEK_MS, MchSchedule.vaccineDueAt(birth, "MR_1"))
    assertEquals(birth + 70 * MchSchedule.WEEK_MS, MchSchedule.vaccineDueAt(birth, "DPT_BOOSTER_1"))
    assertNull(MchSchedule.vaccineDueAt(birth, "UNKNOWN"))
  }

  @Test
  fun expectedDeliveryAndGestationalWeekAreBounded() {
    assertEquals(lmp + 40 * MchSchedule.WEEK_MS, MchSchedule.expectedDeliveryDate(lmp))
    assertEquals(20, MchSchedule.gestationalWeekAt(lmp, lmp + 20 * MchSchedule.WEEK_MS))
    assertEquals(0, MchSchedule.gestationalWeekAt(lmp, lmp - MchSchedule.WEEK_MS))
    assertEquals(45, MchSchedule.gestationalWeekAt(lmp, lmp + 60 * MchSchedule.WEEK_MS))
    assertTrue(MchSchedule.DAY_MS == 86_400_000L)
  }
}
