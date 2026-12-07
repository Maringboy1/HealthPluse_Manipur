package com.example.hackathon.data.reports

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import java.io.File
import java.util.UUID
import kotlinx.coroutines.tasks.await

object SharedCaseReportUploader {
  private const val MAX_BYTES = 10L * 1024 * 1024

  suspend fun upload(
    patientUid: String,
    caseId: String,
    file: File
  ): Result<String> = runCatching {
    require(patientUid.isNotBlank()) { "Sign in as the patient before sharing a report." }
    require(caseId.isNotBlank()) { "Shared case is not ready for upload." }
    require(file.exists() && file.length() > 0L) { "This report file is no longer available." }
    require(file.length() <= MAX_BYTES) { "This report is too large to share. Choose a smaller image." }

    val reference = FirebaseStorage.getInstance().reference
      .child("shared-case-reports")
      .child(patientUid)
      .child(caseId)
      .child("${System.currentTimeMillis()}-${UUID.randomUUID()}.jpg")
    val metadata = StorageMetadata.Builder().setContentType("image/jpeg").build()
    reference.putFile(Uri.fromFile(file), metadata).await()
    reference.downloadUrl.await().toString()
  }
}
