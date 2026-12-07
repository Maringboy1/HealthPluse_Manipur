package com.example.hackathon.data.model

import kotlinx.serialization.Serializable

enum class AlertType(val displayName: String) {
  HEALTH_CAMP("Health Camp"),
  VACCINATION_DAY("Vaccination Day"),
  GENERAL_NOTICE("General Health Notice"),
  OUTBREAK_WARNING("Outbreak / Disease Warning"),
  IMMUNIZATION("Immunization"),
  ADVISORY("Advisory"),
  URGENT("Urgent")
}

enum class AlertStatus {
  PENDING_APPROVAL,
  PUBLISHED,
  RECALLED,
  EXPIRED
}

@Serializable
data class CommunityAlert(
  val id: String,
  val type: AlertType,
  val title: String,
  val messageText: String,
  val district: String,
  val villageOrWard: String,
  val place: String,
  val eventDate: String,
  val eventTime: String,
  val service: String,
  val audioFilePath: String? = null,
  val audioTemplateId: String? = null,
  val createdByAshaId: String = "",
  val createdByAshaName: String = "",
  val createdByUid: String = "",
  val createdByRole: String = "",
  val createdByAdminId: String = "",
  val approvedByDoctorId: String? = null,
  val approvedByDoctorName: String? = null,
  val approvalTimestamp: Long? = null,
  val status: AlertStatus = AlertStatus.PUBLISHED,
  val createdAt: Long = System.currentTimeMillis(),
  val validFrom: Long = System.currentTimeMillis(),
  val validUntil: Long = System.currentTimeMillis() + (7 * 24 * 60 * 60 * 1000L),
  val deliveredDeviceCount: Int = 0,
  val heardCount: Int = 0,
  val unreachedHouseholdsCount: Int = 0,
  val isHeardByCurrentUser: Boolean = false,
  val isAttending: Boolean = false,
  val reminderScheduled: Boolean = false
) {
  fun isExpired(): Boolean = System.currentTimeMillis() > validUntil

  fun isActionable(): Boolean = status == AlertStatus.PUBLISHED && !isExpired()
}
