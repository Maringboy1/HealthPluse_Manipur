package com.example.hackathon.data.model

import com.google.firebase.firestore.PropertyName
import kotlinx.serialization.Serializable

@Serializable
data class DailyHealthLog(
  @get:PropertyName("id") val id: String = "",
  @get:PropertyName("patientId") val patientId: String = "",
  @get:PropertyName("timestamp") val timestamp: Long = System.currentTimeMillis(),
  @get:PropertyName("overallFeeling") val overallFeeling: String = "Fair", // Great, Fair, Unwell, Severe Pain
  @get:PropertyName("bodyRegion") val bodyRegion: String = "General", // Head, Chest, Abdomen, Back, Limbs, General
  @get:PropertyName("primarySymptoms") val primarySymptoms: List<String> = emptyList(),
  @get:PropertyName("painSeverity") val painSeverity: Int = 3, // 1 to 10
  @get:PropertyName("duration") val duration: String = "Today", // Today, 2-3 Days, 1 Week+, Chronic
  @get:PropertyName("vitalsSnapshot") val vitalsSnapshot: String = "", // e.g. "BP: 120/80, HR: 74 bpm"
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
  @get:PropertyName("audioNoteLocalPath") val audioNoteLocalPath: String = "",
  @get:PropertyName("audioDurationSec") val audioDurationSec: Int = 0,
  @get:PropertyName("aiPreliminaryFeedback") val aiPreliminaryFeedback: String = "",
  @get:PropertyName("triageLevel") val triageLevel: String = "NORMAL",
  @get:PropertyName("primaryCategory") val primaryCategory: String = "General",
  @get:PropertyName("problemCategories") val problemCategories: List<String> = emptyList()
)

