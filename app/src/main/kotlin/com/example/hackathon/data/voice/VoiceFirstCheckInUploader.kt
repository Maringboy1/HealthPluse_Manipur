package com.example.hackathon.data.voice

import android.net.Uri
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import java.io.File
import kotlinx.coroutines.tasks.await

/**
 * Uploads a voice-only check-in note. The file is owner-scoped in Storage rules and is
 * not treated as a check-in answer: it is an audio attachment the care team can listen to.
 */
object VoiceFirstCheckInUploader {
  private const val MAX_BYTES = 10L * 1024 * 1024

  suspend fun upload(patientUid: String, noteId: String, file: File): Result<String> = runCatching {
    require(patientUid.isNotBlank()) { "Sign in before saving a voice note." }
    require(noteId.isNotBlank()) { "Voice note is not ready for upload." }
    require(file.exists() && file.length() > 0L) { "Voice note was not recorded." }
    require(file.length() <= MAX_BYTES) { "Voice note is too large to upload." }

    val reference = FirebaseStorage.getInstance().reference
      .child("voice-checkin-audio")
      .child(patientUid)
      .child(noteId)
      .child("audio.m4a")
    val metadata = StorageMetadata.Builder().setContentType("audio/mp4").build()
    reference.putFile(Uri.fromFile(file), metadata).await()
    reference.downloadUrl.await().toString()
  }
}
