package com.example.hackathon.data.model.mch

import com.google.firebase.firestore.PropertyName
import kotlinx.serialization.Serializable

@Serializable
data class ChildProfile(
  @get:PropertyName("id") val id: String = "",
  @get:PropertyName("patientUid") val patientUid: String = "",
  @get:PropertyName("guardianUid") val guardianUid: String = "",
  @get:PropertyName("motherProfileId") val motherProfileId: String = "",
  @get:PropertyName("fullName") val fullName: String = "",
  @get:PropertyName("dateOfBirth") val dateOfBirth: Long? = null,
  @get:PropertyName("gender") val gender: String? = null,
  @get:PropertyName("birthWeightKg") val birthWeightKg: Double? = null,
  @get:PropertyName("village") val village: String? = null,
  @get:PropertyName("ward") val ward: String? = null,
  @get:PropertyName("shareWithAsha") val shareWithAsha: Boolean = false,
  @get:PropertyName("notes") val notes: String = "",
  @get:PropertyName("createdAt") val createdAt: Long = System.currentTimeMillis(),
  @get:PropertyName("updatedAt") val updatedAt: Long = System.currentTimeMillis()
)
