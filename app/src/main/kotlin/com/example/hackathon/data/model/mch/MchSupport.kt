package com.example.hackathon.data.model.mch

import java.util.UUID

object MchIds {
  fun mother(): String = "MCH-MOTHER-${UUID.randomUUID()}"
  fun child(): String = "MCH-CHILD-${UUID.randomUUID()}"
  fun ancVisit(): String = "MCH-ANC-${UUID.randomUUID()}"
  fun vaccination(): String = "MCH-VAX-${UUID.randomUUID()}"
  fun growth(): String = "MCH-GROWTH-${UUID.randomUUID()}"
  fun dangerSign(): String = "MCH-DANGER-${UUID.randomUUID()}"
  fun sync(entityType: String, entityId: String): String = "SYNC-$entityType-$entityId"
}

data class MchSnapshot(
  val mothers: List<MotherProfile> = emptyList(),
  val children: List<ChildProfile> = emptyList(),
  val ancVisits: List<AncVisit> = emptyList(),
  val vaccinations: List<VaccinationRecord> = emptyList(),
  val growthRecords: List<GrowthRecord> = emptyList(),
  val dangerSignChecks: List<MchDangerSignCheck> = emptyList()
)
