package com.example.hackathon.data.model.mch

import com.google.firebase.firestore.PropertyName
import kotlinx.serialization.Serializable

@Serializable
data class VaccinationRecord(
  @get:PropertyName("id") val id: String = "",
  @get:PropertyName("patientUid") val patientUid: String = "",
  @get:PropertyName("guardianUid") val guardianUid: String = "",
  @get:PropertyName("childProfileId") val childProfileId: String = "",
  @get:PropertyName("vaccineCode") val vaccineCode: String = "",
  @get:PropertyName("label") val label: String = "",
  @get:PropertyName("windowLabel") val windowLabel: String = "",
  @get:PropertyName("dueAt") val dueAt: Long? = null,
  @get:PropertyName("administeredAt") val administeredAt: Long? = null,
  @get:PropertyName("status") val status: String = MchStatus.DUE,
  @get:PropertyName("batchNumber") val batchNumber: String? = null,
  @get:PropertyName("facility") val facility: String = "",
  @get:PropertyName("notes") val notes: String = "",
  @get:PropertyName("shareWithAsha") val shareWithAsha: Boolean = false,
  @get:PropertyName("createdAt") val createdAt: Long = System.currentTimeMillis(),
  @get:PropertyName("updatedAt") val updatedAt: Long = System.currentTimeMillis()
)
