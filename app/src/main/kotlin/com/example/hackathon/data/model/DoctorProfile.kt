package com.example.hackathon.data.model

import com.google.firebase.firestore.PropertyName
import kotlinx.serialization.Serializable

@Serializable
data class DoctorProfile(
  @get:PropertyName("uid") val uid: String = "",
  @get:PropertyName("email") val email: String = "",
  @get:PropertyName("name") val name: String = "",
  @get:PropertyName("licenseNumber") val licenseNumber: String = "",
  @get:PropertyName("department") val department: String = "",
  @get:PropertyName("hospital") val hospital: String = "",
  @get:PropertyName("photoUri") val photoUri: String = "",
  @get:PropertyName("photoStoragePath") val photoStoragePath: String = "",
  @get:PropertyName("experienceYears") val experienceYears: Int = 0,
  @get:PropertyName("isOnDuty") val isOnDuty: Boolean = true,
  @get:PropertyName("verificationStatus") val verificationStatus: String = "PENDING_APPROVAL", // PENDING_APPROVAL, APPROVED, REJECTED, REMOVED
  @get:PropertyName("reviewedBy") val reviewedBy: String = "",
  @get:PropertyName("reviewedAt") val reviewedAt: Long = 0L,
  @get:PropertyName("rejectionReason") val rejectionReason: String = "",
  @get:PropertyName("removedBy") val removedBy: String = "",
  @get:PropertyName("removedAt") val removedAt: Long = 0L,
  @get:PropertyName("removalReason") val removalReason: String = "",
  @get:PropertyName("createdAt") val createdAt: Long = System.currentTimeMillis(),
  @get:PropertyName("phone") val phone: String = "",
  @get:PropertyName("photoDocumentId") val photoDocumentId: String = "",
  @get:PropertyName("district") val district: String = ""
)
