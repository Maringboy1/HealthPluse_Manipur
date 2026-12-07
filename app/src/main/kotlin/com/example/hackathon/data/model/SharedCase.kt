package com.example.hackathon.data.model

import com.google.firebase.firestore.PropertyName
import kotlinx.serialization.Serializable

@Serializable
data class SharedCase(
  @get:PropertyName("id") val id: String = "",
  @get:PropertyName("patientId") val patientId: String = "",
  @get:PropertyName("patientName") val patientName: String = "",
  @get:PropertyName("patientAge") val patientAge: Int = 0,
  @get:PropertyName("patientGender") val patientGender: String = "",
  @get:PropertyName("patientVillage") val patientVillage: String = "",
  @get:PropertyName("doctorId") val doctorId: String = "",
  @get:PropertyName("doctorName") val doctorName: String = "",
  @get:PropertyName("ashaId") val ashaId: String = "",
  @get:PropertyName("ashaName") val ashaName: String = "",
  @get:PropertyName("doctorSpecialty") val doctorSpecialty: String = "Not shared",
  @get:PropertyName("riskLevel") val riskLevel: String = "UNASSESSED", // NORMAL, MODERATE, CRITICAL_RED, UNASSESSED
  @get:PropertyName("chiefComplaint") val chiefComplaint: String = "",
  @get:PropertyName("briefJson") val briefJson: String = "",
  @get:PropertyName("sharedNotes") val sharedNotes: List<PatientNote> = emptyList(),
  @get:PropertyName("sharedReports") val sharedReports: List<String> = emptyList(),
  @get:PropertyName("isRevoked") val isRevoked: Boolean = false,
  @get:PropertyName("createdAt") val createdAt: Long = System.currentTimeMillis(),
  @get:PropertyName("doctorReply") val doctorReply: String = "",
  @get:PropertyName("doctorReviewed") val doctorReviewed: Boolean = false,
  @get:PropertyName("syncStatus") val syncStatus: String = "QUEUED",
  @get:PropertyName("patientPhotoUri") val patientPhotoUri: String = "",
  @get:PropertyName("sharedLatitude") val sharedLatitude: Double? = null,
  @get:PropertyName("sharedLongitude") val sharedLongitude: Double? = null,
  @get:PropertyName("sharedLocationAccuracyMeters") val sharedLocationAccuracyMeters: Double? = null,
  @get:PropertyName("sharedLocationAt") val sharedLocationAt: Long? = null,
  @get:PropertyName("rangeStart") val rangeStart: Long = 0L,
  @get:PropertyName("rangeEnd") val rangeEnd: Long = 0L,
  @get:PropertyName("includedCheckIns") val includedCheckIns: List<SharedCheckIn> = emptyList(),
  @get:PropertyName("voiceNoteUrl") val voiceNoteUrl: String = "",
  @get:PropertyName("voiceNoteDurationSec") val voiceNoteDurationSec: Int = 0,
  @get:PropertyName("providerVoiceReplyUrl") val providerVoiceReplyUrl: String = "",
  @get:PropertyName("providerVoiceReplyDurationSec") val providerVoiceReplyDurationSec: Int = 0,
  @get:PropertyName("replyProviderName") val replyProviderName: String = "",
  @get:PropertyName("replyProviderRole") val replyProviderRole: String = ""
)

@Serializable
data class SharedCheckIn(
  @get:PropertyName("id") val id: String = "",
  @get:PropertyName("timestamp") val timestamp: Long = 0L,
  @get:PropertyName("overallFeeling") val overallFeeling: String = "",
  @get:PropertyName("systolic") val systolic: Int = 0,
  @get:PropertyName("diastolic") val diastolic: Int = 0,
  @get:PropertyName("pulse") val pulse: Int = 0,
  @get:PropertyName("strokeFaceDroop") val strokeFaceDroop: Boolean = false,
  @get:PropertyName("strokeArmWeakness") val strokeArmWeakness: Boolean = false,
  @get:PropertyName("strokeSpeechDifficulty") val strokeSpeechDifficulty: Boolean = false,
  @get:PropertyName("strokeSevereHeadache") val strokeSevereHeadache: Boolean = false,
  @get:PropertyName("balanceDizziness") val balanceDizziness: Boolean = false,
  @get:PropertyName("chestPainBreathlessness") val chestPainBreathlessness: Boolean = false,
  @get:PropertyName("restedBeforeReading") val restedBeforeReading: Boolean? = null,
  @get:PropertyName("medicationTakenStatus") val medicationTakenStatus: String? = null,
  @get:PropertyName("triggerTags") val triggerTags: List<String> = emptyList(),
  @get:PropertyName("patientNotes") val patientNotes: String = "",
  @get:PropertyName("audioNoteUrl") val audioNoteUrl: String = "",
  @get:PropertyName("audioDurationSec") val audioDurationSec: Int = 0
)
