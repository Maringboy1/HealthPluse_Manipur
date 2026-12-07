package com.example.hackathon.data.model.mch

import com.google.firebase.firestore.PropertyName
import kotlinx.serialization.Serializable

@Serializable
data class GrowthRecord(
  @get:PropertyName("id") val id: String = "",
  @get:PropertyName("patientUid") val patientUid: String = "",
  @get:PropertyName("guardianUid") val guardianUid: String = "",
  @get:PropertyName("childProfileId") val childProfileId: String = "",
  @get:PropertyName("measuredAt") val measuredAt: Long = System.currentTimeMillis(),
  @get:PropertyName("weightKg") val weightKg: Double? = null,
  @get:PropertyName("heightCm") val heightCm: Double? = null,
  @get:PropertyName("headCircumferenceCm") val headCircumferenceCm: Double? = null,
  @get:PropertyName("notes") val notes: String = "",
  @get:PropertyName("shareWithAsha") val shareWithAsha: Boolean = false,
  @get:PropertyName("createdAt") val createdAt: Long = System.currentTimeMillis(),
  @get:PropertyName("updatedAt") val updatedAt: Long = System.currentTimeMillis()
)
