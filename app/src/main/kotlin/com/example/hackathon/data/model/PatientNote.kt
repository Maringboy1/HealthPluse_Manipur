package com.example.hackathon.data.model

import com.google.firebase.firestore.PropertyName
import kotlinx.serialization.Serializable

@Serializable
data class PatientNote(
  @get:PropertyName("id") val id: String = "",
  @get:PropertyName("patientId") val patientId: String = "",
  @get:PropertyName("timestamp") val timestamp: Long = System.currentTimeMillis(),
  @get:PropertyName("audioFilePath") val audioFilePath: String = "",
  @get:PropertyName("audioDurationSec") val audioDurationSec: Int = 0,
  @get:PropertyName("typedText") val typedText: String = "",
  @get:PropertyName("transcriptText") val transcriptText: String = "",
  @get:PropertyName("isTranscribed") val isTranscribed: Boolean = false,
  @get:PropertyName("languageCode") val languageCode: String = "en",
  @get:PropertyName("isAssistedEntry") val isAssistedEntry: Boolean = false,
  @get:PropertyName("assistedByRole") val assistedByRole: String = "", // ASHA, Family, etc.
  @get:PropertyName("assistedByName") val assistedByName: String = "",
  @get:PropertyName("syncStatus") val syncStatus: String = "SAVED_LOCAL" // SAVED_LOCAL, SYNCED
)

