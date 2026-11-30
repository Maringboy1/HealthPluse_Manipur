package com.example.hackathon.data.voice

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import java.io.File
import kotlinx.coroutines.tasks.await

object DailyCheckInAudioUploader {
  private const val MAX_BYTES = 10L * 1024 * 1024

  suspend fun upload(patientUid: String, checkInId: String, file: File): Result<String> = runCatching {
    require(patientUid.isNotBlank()) { "Sign in as the patient before saving a voice note." }
    require(checkInId.isNotBlank()) { "Check-in is not ready for upload." }
    require(file.exists() && file.length() > 0L) { "Voice note was not recorded." }
    require(file.length() <= MAX_BYTES) { "Voice note is too large to upload." }

    val reference = FirebaseStorage.getInstance().reference
      .child("daily-checkin-audio")
      .child(patientUid)
      .child(checkInId)
      .child("audio.m4a")
    reference.putFile(Uri.fromFile(file), audioMetadata()).await()
    reference.downloadUrl.await().toString()
  }

  suspend fun copyToSharedCase(
    patientUid: String,
    caseId: String,
    checkInId: String,
    sourceUrl: String
  ): Result<String> = runCatching {
    require(patientUid.isNotBlank()) { "Sign in as the patient before sharing a voice note." }
    require(caseId.isNotBlank()) { "Shared case is not ready." }
    require(checkInId.isNotBlank()) { "Check-in is not ready." }
    require(sourceUrl.contains("://")) { "Voice note is not uploaded yet." }

    val storage = FirebaseStorage.getInstance()
    val bytes = storage.getReferenceFromUrl(sourceUrl).getBytes(MAX_BYTES).await()
    val reference = storage.reference
      .child("shared-case-audio")
      .child(patientUid)
      .child(caseId)
      .child("checkin-$checkInId")
      .child("audio.m4a")
    reference.putBytes(bytes, audioMetadata()).await()
    reference.downloadUrl.await().toString()
  }

  private fun audioMetadata(): StorageMetadata =
    StorageMetadata.Builder().setContentType("audio/mp4").build()
}
