package com.example.hackathon.data.model

data class SyncQueueItem(
  val id: String,
  val entityType: String, // CHECK_IN, PATIENT_NOTE, SHARED_CASE, AUDIT_LOG
  val entityId: String,
  val payloadJson: String,
  val status: String = "PENDING", // PENDING, SYNCING, SYNCED, FAILED
  val retryCount: Int = 0,
  val lastAttemptTimestamp: Long = 0L,
  val errorMessage: String = ""
)

