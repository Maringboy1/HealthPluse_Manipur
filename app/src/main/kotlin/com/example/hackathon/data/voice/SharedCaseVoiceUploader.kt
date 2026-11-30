package com.example.hackathon.data.voice

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import java.io.File
import kotlinx.coroutines.tasks.await

object SharedCaseVoiceUploader {
  private const val MAX_BYTES = 10L * 1024 * 1024

  suspend fun upload(patientUid: String, caseId: String, kind: String, file: File): Result<String> = runCatching {
    require(patientUid.isNotBlank()) { "Sign in as the patient before uploading a voice note." }
    require(caseId.isNotBlank()) { "Shared case is not ready for upload." }
    require(kind == "patient" || kind == "prescription") { "Unsupported voice note type." }
    require(file.exists() && file.length() > 0L) { "Voice note was not recorded." }
    require(file.length() <= MAX_BYTES) { "Voice note is too large to upload." }

    val reference = FirebaseStorage.getInstance().reference
      .child("shared-case-audio")
      .child(patientUid)
      .child(caseId)
      .child(kind)
      .child("${System.currentTimeMillis()}.m4a")
    val metadata = StorageMetadata.Builder().setContentType("audio/mp4").build()
    reference.putFile(Uri.fromFile(file), metadata).await()
    reference.downloadUrl.await().toString()
  }
}
