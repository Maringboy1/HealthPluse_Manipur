package com.example.hackathon.data.model.mch

import com.google.firebase.firestore.PropertyName
import kotlinx.serialization.Serializable

@Serializable
data class AncVisit(
  @get:PropertyName("id") val id: String = "",
  @get:PropertyName("patientUid") val patientUid: String = "",
  @get:PropertyName("guardianUid") val guardianUid: String = "",
  @get:PropertyName("motherProfileId") val motherProfileId: String = "",
  @get:PropertyName("milestoneKey") val milestoneKey: String = "",
  @get:PropertyName("title") val title: String = "",
  @get:PropertyName("dueAt") val dueAt: Long? = null,
  @get:PropertyName("completedAt") val completedAt: Long? = null,
  @get:PropertyName("systolic") val systolic: Int? = null,
  @get:PropertyName("diastolic") val diastolic: Int? = null,
  @get:PropertyName("hemoglobinGdl") val hemoglobinGdl: Double? = null,
  @get:PropertyName("weightKg") val weightKg: Double? = null,
  @get:PropertyName("facility") val facility: String = "",
  @get:PropertyName("notes") val notes: String = "",
  @get:PropertyName("shareWithAsha") val shareWithAsha: Boolean = false,
  @get:PropertyName("createdAt") val createdAt: Long = System.currentTimeMillis(),
  @get:PropertyName("updatedAt") val updatedAt: Long = System.currentTimeMillis()
)
