package com.example.hackathon.data.model

import com.google.firebase.firestore.PropertyName
import kotlinx.serialization.Serializable

@Serializable
data class DoctorVisitSummary(
  @get:PropertyName("id") val id: String = "",
  @get:PropertyName("patientId") val patientId: String = "",
  @get:PropertyName("patientName") val patientName: String = "",
  @get:PropertyName("patientAge") val patientAge: Int = 0,
  @get:PropertyName("patientGender") val patientGender: String = "",
  @get:PropertyName("patientBloodGroup") val patientBloodGroup: String = "",
  @get:PropertyName("knownAllergies") val knownAllergies: String = "",
  @get:PropertyName("doctorId") val doctorId: String = "",
  @get:PropertyName("doctorName") val doctorName: String = "",
  @get:PropertyName("appointmentTime") val appointmentTime: String = "",
  @get:PropertyName("chiefComplaint") val chiefComplaint: String = "",
  @get:PropertyName("riskLevel") val riskLevel: String = "Normal", // Low, Moderate, High Priority
  @get:PropertyName("aiClinicalSummary") val aiClinicalSummary: String = "",
  @get:PropertyName("aiKeyObservations") val aiKeyObservations: List<String> = emptyList(),
  @get:PropertyName("aiRecommendedFocus") val aiRecommendedFocus: String = "",
  @get:PropertyName("recentLogsCount") val recentLogsCount: Int = 1,
  @get:PropertyName("timestamp") val timestamp: Long = System.currentTimeMillis(),
  @get:PropertyName("doctorReviewed") val doctorReviewed: Boolean = false
)

