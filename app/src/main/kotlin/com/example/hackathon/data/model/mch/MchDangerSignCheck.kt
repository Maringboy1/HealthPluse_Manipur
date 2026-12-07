package com.example.hackathon.data.model.mch

import com.google.firebase.firestore.PropertyName
import kotlinx.serialization.Serializable

@Serializable
data class MchDangerSignCheck(
  @get:PropertyName("id") val id: String = "",
  @get:PropertyName("patientUid") val patientUid: String = "",
  @get:PropertyName("guardianUid") val guardianUid: String = "",
  @get:PropertyName("motherProfileId") val motherProfileId: String = "",
  @get:PropertyName("childProfileId") val childProfileId: String? = null,
  @get:PropertyName("signs") val signs: List<String> = emptyList(),
  @get:PropertyName("guidance") val guidance: String = "",
  @get:PropertyName("notes") val notes: String = "",
  @get:PropertyName("emergencyReviewAdvised") val emergencyReviewAdvised: Boolean = false,
  @get:PropertyName("occurredAt") val occurredAt: Long = System.currentTimeMillis(),
  @get:PropertyName("reviewedAt") val reviewedAt: Long? = null,
  @get:PropertyName("shareWithAsha") val shareWithAsha: Boolean = false,
  @get:PropertyName("createdAt") val createdAt: Long = System.currentTimeMillis(),
  @get:PropertyName("updatedAt") val updatedAt: Long = System.currentTimeMillis()
)
