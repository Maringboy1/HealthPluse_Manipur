package com.example.hackathon.data.model

/**
 * Honest delivery/review state for a shared care case.
 *
 * These states deliberately do not claim "Delivered" or "Viewed" unless a real event exists.
 * A successful cloud write is reported as "Sent to cloud"; a reply or review is reported as
 * "Reviewed". Read receipts require a separate provider-side event and are not inferred here.
 */
enum class CareCaseStatus {
  WAITING,
  FAILED,
  SENT_TO_CLOUD,
  REVIEWED;

  val label: String
    get() = when (this) {
      WAITING -> "Waiting"
      FAILED -> "Not sent"
      SENT_TO_CLOUD -> "Sent to cloud"
      REVIEWED -> "Reviewed"
    }

  companion object {
    fun from(
      syncStatus: String?,
      doctorReviewed: Boolean = false,
      hasReply: Boolean = false
    ): CareCaseStatus {
      if (doctorReviewed || hasReply) return REVIEWED
      return when (syncStatus?.trim()?.uppercase()) {
        "SENT", "SYNCED" -> SENT_TO_CLOUD
        "FAILED", "ERROR" -> FAILED
        else -> WAITING
      }
    }

    fun from(case: SharedCase): CareCaseStatus = from(
      syncStatus = case.syncStatus,
      doctorReviewed = case.doctorReviewed,
      hasReply = case.doctorReply.isNotBlank() || case.providerVoiceReplyUrl.isNotBlank()
    )
  }
}
