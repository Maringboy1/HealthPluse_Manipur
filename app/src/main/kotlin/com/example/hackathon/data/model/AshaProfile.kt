package com.example.hackathon.data.model

import com.google.firebase.firestore.PropertyName
import kotlinx.serialization.Serializable

@Serializable
data class AshaProfile(
  @get:PropertyName("uid") val uid: String = "",
  @get:PropertyName("email") val email: String = "",
  @get:PropertyName("name") val name: String = "",
  @get:PropertyName("phone") val phone: String = "",
  @get:PropertyName("district") val district: String = "",
  @get:PropertyName("pinCode") val pinCode: String = "",
  @get:PropertyName("subCentre") val subCentre: String = "",
  @get:PropertyName("assignedVillage") val assignedVillage: String = "",
  @get:PropertyName("photoStoragePath") val photoStoragePath: String = "",
  @get:PropertyName("verificationStatus") val verificationStatus: String = "PENDING_APPROVAL", // PENDING_APPROVAL, APPROVED, REJECTED, REMOVED
  @get:PropertyName("reviewedBy") val reviewedBy: String = "",
  @get:PropertyName("reviewedAt") val reviewedAt: Long = 0L,
  @get:PropertyName("rejectionReason") val rejectionReason: String = "",
  @get:PropertyName("removedBy") val removedBy: String = "",
  @get:PropertyName("removedAt") val removedAt: Long = 0L,
  @get:PropertyName("removalReason") val removalReason: String = "",
  @get:PropertyName("createdAt") val createdAt: Long = System.currentTimeMillis(),
  @get:PropertyName("photoDocumentId") val photoDocumentId: String = ""
)
