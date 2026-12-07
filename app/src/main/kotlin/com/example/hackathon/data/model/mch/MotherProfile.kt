package com.example.hackathon.data.model.mch

import com.google.firebase.firestore.PropertyName
import kotlinx.serialization.Serializable

@Serializable
data class MotherProfile(
  @get:PropertyName("id") val id: String = "",
  @get:PropertyName("patientUid") val patientUid: String = "",
  @get:PropertyName("guardianUid") val guardianUid: String = "",
  @get:PropertyName("fullName") val fullName: String = "",
  @get:PropertyName("dateOfBirth") val dateOfBirth: Long? = null,
  @get:PropertyName("lmpDate") val lmpDate: Long? = null,
  @get:PropertyName("edd") val edd: Long? = null,
  @get:PropertyName("currentGestationalWeek") val currentGestationalWeek: Int? = null,
  @get:PropertyName("village") val village: String? = null,
  @get:PropertyName("ward") val ward: String? = null,
  @get:PropertyName("shareWithAsha") val shareWithAsha: Boolean = false,
  @get:PropertyName("bloodGroup") val bloodGroup: String? = null,
  @get:PropertyName("allergies") val allergies: String? = null,
  @get:PropertyName("notes") val notes: String = "",
  @get:PropertyName("createdAt") val createdAt: Long = System.currentTimeMillis(),
  @get:PropertyName("updatedAt") val updatedAt: Long = System.currentTimeMillis()
)
