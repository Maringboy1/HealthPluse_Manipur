package com.example.hackathon.mch

import com.example.hackathon.data.model.mch.AncVisit
import com.example.hackathon.data.model.mch.ChildProfile
import com.example.hackathon.data.model.mch.GrowthRecord
import com.example.hackathon.data.model.mch.MchDangerSignCheck
import com.example.hackathon.data.model.mch.MotherProfile
import com.example.hackathon.data.model.mch.VaccinationRecord
import com.example.hackathon.data.sync.MchSyncPayloads
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MchSyncPayloadMappingTest {

  @Test
  fun entityTypesMapToDistinctRemoteCollections() {
    assertEquals(6, MchSyncPayloads.entityTypes.size)
    assertEquals("mch_mothers", MchSyncPayloads.collectionFor(MchSyncPayloads.MOTHER))
    assertEquals("mch_children", MchSyncPayloads.collectionFor(MchSyncPayloads.CHILD))
    assertEquals("mch_anc_visits", MchSyncPayloads.collectionFor(MchSyncPayloads.ANC_VISIT))
    assertEquals("mch_vaccinations", MchSyncPayloads.collectionFor(MchSyncPayloads.VACCINATION))
    assertEquals("mch_growth_records", MchSyncPayloads.collectionFor(MchSyncPayloads.GROWTH))
    assertEquals("mch_danger_signs", MchSyncPayloads.collectionFor(MchSyncPayloads.DANGER_SIGN))
    assertFalse(MchSyncPayloads.isMchEntity("CHECK_IN"))
    assertFalse(MchSyncPayloads.isMchEntity("PATIENT_NOTE"))
    assertFalse(MchSyncPayloads.isMchEntity("SHARED_CASE"))
    assertFalse(MchSyncPayloads.isMchEntity("AUDIT_LOG"))
    assertNull(MchSyncPayloads.collectionFor("UNKNOWN"))
  }

  @Test
  fun payloadsCarryOwnershipConsentAndDueFields() {
    val motherJson = MchSyncPayloads.toJson(
      MotherProfile(id = "m1", patientUid = "pat-1", shareWithAsha = true, lmpDate = 100L)
    )
    assertEquals("pat-1", motherJson.getString("patientUid"))
    assertTrue(motherJson.getBoolean("shareWithAsha"))
    assertEquals(100L, motherJson.getLong("lmpDate"))
    assertEquals(JSONObject.NULL, motherJson.get("edd"))

    val visitJson = MchSyncPayloads.toJson(
      AncVisit(id = "v1", patientUid = "pat-1", dueAt = 200L, completedAt = 300L)
    )
    assertEquals(200L, visitJson.getLong("dueAt"))
    assertEquals(300L, visitJson.getLong("completedAt"))
    assertFalse(visitJson.getBoolean("shareWithAsha"))

    val vaccineJson = MchSyncPayloads.toJson(
      VaccinationRecord(id = "x1", patientUid = "pat-1", childProfileId = "c1", dueAt = 400L)
    )
    assertEquals("DUE", vaccineJson.getString("status"))
    assertEquals(JSONObject.NULL, vaccineJson.get("administeredAt"))

    val dangerJson = MchSyncPayloads.toJson(
      MchDangerSignCheck(id = "d1", patientUid = "pat-1", signs = listOf("preg_bleeding"))
    )
    assertEquals(1, dangerJson.getJSONArray("signs").length())
    assertEquals("preg_bleeding", dangerJson.getJSONArray("signs").getString(0))
  }

  @Test
  fun normalizationFillsDeterministicDefaultsWithoutOverwritingValues() {
    val partial = JSONObject().apply {
      put("id", "g1")
      put("patientUid", "pat-1")
      put("weightKg", 3.4)
    }
    val normalized = MchSyncPayloads.normalize(MchSyncPayloads.GROWTH, partial)
    assertEquals("g1", normalized.getString("id"))
    assertEquals("pat-1", normalized.getString("patientUid"))
    assertEquals(3.4, normalized.getDouble("weightKg"), 0.0)
    assertFalse(normalized.getBoolean("shareWithAsha"))
    assertEquals(JSONObject.NULL, normalized.get("heightCm"))
    assertEquals("", normalized.getString("childProfileId"))
    assertTrue(normalized.getLong("createdAt") > 0L)
    assertTrue(normalized.getLong("updatedAt") > 0L)

    val unchanged = JSONObject().put("entityType", "UNKNOWN")
    assertEquals(unchanged, MchSyncPayloads.normalize("UNKNOWN", unchanged))

    MchSyncPayloads.toJson(ChildProfile(id = "c1"))
    MchSyncPayloads.toJson(GrowthRecord(id = "g2"))
  }
}
