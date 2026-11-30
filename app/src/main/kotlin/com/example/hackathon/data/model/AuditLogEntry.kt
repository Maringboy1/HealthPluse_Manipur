package com.example.hackathon.data.model

import com.google.firebase.firestore.PropertyName
import kotlinx.serialization.Serializable

@Serializable
data class AuditLogEntry(
  @get:PropertyName("id") val id: String = "",
  @get:PropertyName("caseId") val caseId: String = "",
  @get:PropertyName("patientId") val patientId: String = "",
  @get:PropertyName("doctorId") val doctorId: String = "",
  @get:PropertyName("doctorName") val doctorName: String = "",
  @get:PropertyName("action") val action: String = "VIEWED_BRIEF", // VIEWED_BRIEF, LISTENED_NOTE, REVIEWED_CASE, REPLIED
  @get:PropertyName("timestamp") val timestamp: Long = System.currentTimeMillis()
)

