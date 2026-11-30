package com.example.hackathon.mch

import com.example.hackathon.data.model.mch.AncVisit
import com.example.hackathon.data.model.mch.ChildProfile
import com.example.hackathon.data.model.mch.GrowthRecord
import com.example.hackathon.data.model.mch.MchDangerSignCheck
import com.example.hackathon.data.model.mch.MchIds
import com.example.hackathon.data.model.mch.MchSnapshot
import com.example.hackathon.data.model.mch.MotherProfile
import com.example.hackathon.data.model.mch.VaccinationRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MchModelsTest {

  @Test
  fun motherProfileHasExplicitConsentAndNullableClinicalFields() {
    val profile = MotherProfile()
    assertFalse(profile.shareWithAsha)
    assertNull(profile.lmpDate)
    assertNull(profile.edd)
    assertNull(profile.bloodGroup)
    assertTrue(profile.id.isEmpty())
    assertTrue(profile.createdAt > 0L)

    val shared = profile.copy(shareWithAsha = true, village = "Phayeng", ward = "Ward 3")
    assertTrue(shared.shareWithAsha)
    assertEquals("Phayeng", shared.village)
    assertEquals("Ward 3", shared.ward)
    assertFalse(profile.shareWithAsha)
  }

  @Test
  fun dueAndCompletionFieldsAreIndependentAndNullable() {
    val visit = AncVisit(dueAt = 1_000L)
    assertNull(visit.completedAt)
    assertNull(visit.systolic)
    assertNull(visit.hemoglobinGdl)
    assertEquals(2_000L, visit.copy(completedAt = 2_000L).completedAt)

    val dose = VaccinationRecord(dueAt = 3_000L)
    assertEquals("DUE", dose.status)
    assertNull(dose.administeredAt)
    val given = dose.copy(administeredAt = 4_000L, status = "ADMINISTERED")
    assertEquals(4_000L, given.administeredAt)
    assertEquals("ADMINISTERED", given.status)
  }

  @Test
  fun childGrowthAndDangerSignsKeepStableOwnershipIds() {
    val child = ChildProfile(id = "child-1", patientUid = "pat-1", guardianUid = "pat-1")
    assertEquals("child-1", child.id)
    assertEquals("pat-1", child.patientUid)
    assertEquals("pat-1", child.guardianUid)

    val growth = GrowthRecord(childProfileId = "child-1", weightKg = 3.2, heightCm = null)
    assertEquals(3.2, growth.weightKg ?: 0.0, 0.0)
    assertNull(growth.heightCm)

    val check = MchDangerSignCheck(
      patientUid = "pat-1",
      motherProfileId = "mother-1",
      signs = listOf("preg_bleeding", "preg_baby_moving")
    )
    assertEquals(2, check.signs.size)
    assertFalse(check.emergencyReviewAdvised)
    assertTrue(check.copy(emergencyReviewAdvised = true).emergencyReviewAdvised)
  }

  @Test
  fun generatedIdsAreStableInShapeAndUnique() {
    assertTrue(MchIds.mother().startsWith("MCH-MOTHER-"))
    assertTrue(MchIds.child().startsWith("MCH-CHILD-"))
    assertTrue(MchIds.ancVisit().startsWith("MCH-ANC-"))
    assertTrue(MchIds.vaccination().startsWith("MCH-VAX-"))
    assertTrue(MchIds.growth().startsWith("MCH-GROWTH-"))
    assertTrue(MchIds.dangerSign().startsWith("MCH-DANGER-"))
    assertEquals("SYNC-MCH_MOTHER-mother-1", MchIds.sync("MCH_MOTHER", "mother-1"))
    assertNotEquals(MchIds.vaccination(), MchIds.vaccination())
  }

  @Test
  fun snapshotDefaultsToEmptyLists() {
    val snapshot = MchSnapshot()
    assertTrue(snapshot.mothers.isEmpty())
    assertTrue(snapshot.children.isEmpty())
    assertTrue(snapshot.ancVisits.isEmpty())
    assertTrue(snapshot.vaccinations.isEmpty())
    assertTrue(snapshot.growthRecords.isEmpty())
    assertTrue(snapshot.dangerSignChecks.isEmpty())
  }
}
