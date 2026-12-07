package com.example.hackathon.data

import android.content.Context
<<<<<<< HEAD
import com.example.hackathon.R
=======
>>>>>>> origin/main
import com.example.hackathon.data.model.DailyHealthLog
import com.example.hackathon.data.model.PatientNote
import com.example.hackathon.data.model.PatientProfile
import com.example.hackathon.data.model.SharedCase
import com.example.hackathon.data.model.SharedCheckIn
import com.example.hackathon.util.hasUrgentFeeling
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

object CareConnectionManager {

  fun buildCareSummary(
    patient: PatientProfile,
    logs: List<DailyHealthLog>,
    latestNote: PatientNote? = null,
    ashaName: String = "",
    doctorName: String = "",
    sharedLatitude: Double? = null,
    sharedLongitude: Double? = null,
    sharedLocationAccuracyMeters: Double? = null
  ): String {
    val latestLog = logs.maxByOrNull { it.timestamp }
    val activeSymptoms = latestLog?.primarySymptoms.orEmpty().ifEmpty {
      logs.flatMap { it.primarySymptoms }.distinct()
    }
    val careTeam = listOfNotNull(
      ashaName.takeIf(String::isNotBlank)?.let { "ASHA $it" },
      doctorName.takeIf(String::isNotBlank)?.let { "Doctor $it" }
    ).joinToString(", ").ifBlank { "Not selected" }
    val summaryParts = mutableListOf(
      "Patient: ${patient.name}",
      "Age/Gender: ${patient.age} yrs, ${patient.gender.ifBlank { "Not recorded" }}",
      "Blood group: ${patient.bloodGroup.ifBlank { "Not recorded" }}",
      "Allergies: ${patient.allergies.ifBlank { "Not recorded" }}",
      "Feeling now: ${latestLog?.overallFeeling ?: "No check-ins recorded"}",
      "Main symptoms: ${if (activeSymptoms.isNotEmpty()) activeSymptoms.joinToString(", ") else "No major symptoms recorded"}",
      "Vitals: ${latestLog?.vitalsSnapshot?.ifBlank { "No recent vitals recorded" } ?: "No recent vitals recorded"}",
      "Care team: $careTeam",
      "Extra note: ${latestNote?.transcriptText?.ifBlank { latestNote.typedText } ?: latestLog?.patientNotes?.ifBlank { "No additional note" } ?: "No additional note"}",
      "Check-in history: ${logs.sortedByDescending { it.timestamp }.take(3).joinToString("; ") { "${it.overallFeeling}, pain ${it.painSeverity}/10" }.ifBlank { "none recorded" }}"
    )
    if (sharedLatitude != null && sharedLongitude != null) {
      val accuracy = sharedLocationAccuracyMeters?.let { " (±${it.toInt()} m)" }.orEmpty()
      summaryParts += "Patient-approved current location: https://maps.google.com/?q=$sharedLatitude,$sharedLongitude$accuracy"
    }
    return summaryParts.joinToString("\n")
  }

  fun determineRiskLevel(logs: List<DailyHealthLog>): String {
    val latest = logs.maxByOrNull { it.timestamp } ?: return "UNASSESSED"
    val highPain = latest.painSeverity >= 7
    val redFlagSymptoms = latest.primarySymptoms.any {
      it.equals("chest pain", true) ||
        it.equals("shortness of breath", true) ||
        it.equals("severe bleeding", true) ||
        it.equals("unconsciousness", true)
    }
    val severeFeeling = hasUrgentFeeling(latest.overallFeeling)

    return when {
      highPain || redFlagSymptoms || severeFeeling -> "CRITICAL_RED"
      latest.painSeverity >= 4 -> "MODERATE"
      else -> "NORMAL"
    }
  }

  fun sendHealthUpdateToCareTeam(
    context: Context? = null,
    patient: PatientProfile,
    logs: List<DailyHealthLog>,
    ashaName: String = "",
    ashaId: String = "",
    doctorName: String,
    doctorSpecialty: String,
    latestNote: PatientNote? = null,
    doctorId: String,
    sharedLatitude: Double? = null,
    sharedLongitude: Double? = null,
    sharedLocationAccuracyMeters: Double? = null,
    sharedLocationAt: Long? = null,
    caseId: String = "",
    checkIns: List<DailyHealthLog> = logs,
    rangeStart: Long = 0L,
    rangeEnd: Long = 0L,
    voiceNoteUrl: String = "",
    voiceNoteDurationSec: Int = 0,
<<<<<<< HEAD
    sharedCheckInAudioUrls: Map<String, String> = emptyMap(),
    sharedReports: List<String> = emptyList(),
    attachedReportTitles: List<String> = emptyList()
=======
    sharedCheckInAudioUrls: Map<String, String> = emptyMap()
>>>>>>> origin/main
  ): SharedCase {
    require(patient.uid.isNotBlank()) { "Patient must be signed in before sharing health details." }
    require(doctorId.isNotBlank() || ashaId.isNotBlank()) {
      "Select an approved doctor or ASHA worker before sharing health details."
    }
<<<<<<< HEAD
    if (checkIns.isNotEmpty()) {
      require(rangeStart > 0L && rangeEnd >= rangeStart) { "Select a valid check-in date range." }
    }
    require(checkIns.isNotEmpty() || sharedReports.isNotEmpty()) {
      "Select at least one report or check-in before sharing."
    }
=======
    require(rangeStart > 0L && rangeEnd >= rangeStart) { "Select a valid check-in date range." }
    require(checkIns.isNotEmpty()) { "No check-ins are available in the selected date range." }
>>>>>>> origin/main
    val locationValues = listOf(sharedLatitude, sharedLongitude, sharedLocationAccuracyMeters, sharedLocationAt)
    require(locationValues.all { it == null } || locationValues.all { it != null }) {
      "Share a complete GPS location or turn location sharing off."
    }
    if (sharedLatitude != null && sharedLongitude != null && sharedLocationAccuracyMeters != null) {
      require(sharedLatitude.isFinite() && sharedLatitude in -90.0..90.0)
      require(sharedLongitude.isFinite() && sharedLongitude in -180.0..180.0)
      require(sharedLocationAccuracyMeters.isFinite() && sharedLocationAccuracyMeters >= 0.0)
      val locationTime = requireNotNull(sharedLocationAt)
      val now = System.currentTimeMillis()
      require(locationTime in 1..now && now - locationTime <= 5 * 60 * 1000L) {
        "The shared location must be recent."
      }
    }
    val latestLog = logs.maxByOrNull { it.timestamp }
    val riskLevel = determineRiskLevel(logs)
    val summary = buildCareSummary(
      patient = patient,
      logs = logs,
      latestNote = latestNote,
      ashaName = ashaName,
      doctorName = doctorName,
      sharedLatitude = sharedLatitude,
      sharedLongitude = sharedLongitude,
      sharedLocationAccuracyMeters = sharedLocationAccuracyMeters
<<<<<<< HEAD
    ) + if (attachedReportTitles.isEmpty()) "" else
      "\n" + (context?.getString(
        R.string.reports_attached_label,
        attachedReportTitles.joinToString(", ")
      ) ?: attachedReportTitles.joinToString(", "))
=======
    )
>>>>>>> origin/main

    val briefJson = JSONObject().apply {
      put("summary", summary)
      put("riskLevel", riskLevel)
      put("latestFeeling", latestLog?.overallFeeling ?: "No check-ins recorded")
      put("chiefComplaint", latestLog?.bodyRegion ?: "No check-in submitted")
      put("mainSymptoms", latestLog?.primarySymptoms.orEmpty())
      put("ashaName", ashaName)
      put("doctorName", doctorName)
      put("lastUpdatedAt", System.currentTimeMillis())
      put("checkInHistoryCount", checkIns.size)
<<<<<<< HEAD
      put("reports", JSONArray(sharedReports))
=======
>>>>>>> origin/main
      put("rangeStart", rangeStart)
      put("rangeEnd", rangeEnd)
      put(
        "checkInHistory",
        JSONArray(
          checkIns.sortedByDescending { it.timestamp }.map { log ->
            JSONObject().apply {
              put("timestamp", log.timestamp)
              put("feeling", log.overallFeeling)
              put("systolic", log.systolic)
              put("diastolic", log.diastolic)
              put("pulse", log.pulse)
              put("strokeFaceDroop", log.strokeFaceDroop)
              put("strokeArmWeakness", log.strokeArmWeakness)
              put("strokeSpeechDifficulty", log.strokeSpeechDifficulty)
               put("strokeSevereHeadache", log.strokeSevereHeadache)
               put("balanceDizziness", log.balanceDizziness)
               put("chestPainBreathlessness", log.chestPainBreathlessness)
               log.restedBeforeReading?.let { put("restedBeforeReading", it) }
               log.medicationTakenStatus?.let { put("medicationTakenStatus", it) }
               put("triggerTags", org.json.JSONArray(log.triggerTags))
               put("notes", log.patientNotes)
            }
          }
        )
      )
      if (sharedLatitude != null && sharedLongitude != null) {
        put("sharedLocationUrl", "https://maps.google.com/?q=$sharedLatitude,$sharedLongitude")
      }
    }.toString()

    val careCase = SharedCase(
      id = caseId.ifBlank { "CASE-${UUID.randomUUID()}" },
      patientId = patient.uid,
      patientName = patient.name,
      patientAge = patient.age,
      patientGender = patient.gender,
      patientVillage = patient.village,
      doctorId = doctorId,
      doctorName = doctorName,
      ashaId = ashaId,
      ashaName = ashaName,
      doctorSpecialty = doctorSpecialty,
      riskLevel = riskLevel,
      chiefComplaint = latestLog?.bodyRegion?.ifBlank { "General health check" } ?: "No check-in submitted",
      briefJson = briefJson,
      sharedNotes = listOfNotNull(latestNote),
<<<<<<< HEAD
      sharedReports = listOf(summary) + sharedReports,
=======
      sharedReports = listOf(summary),
>>>>>>> origin/main
      isRevoked = false,
      createdAt = System.currentTimeMillis(),
      doctorReply = "",
      doctorReviewed = false,
      syncStatus = "QUEUED",
      sharedLatitude = sharedLatitude,
      sharedLongitude = sharedLongitude,
      sharedLocationAccuracyMeters = sharedLocationAccuracyMeters,
      sharedLocationAt = sharedLocationAt,
      rangeStart = rangeStart,
      rangeEnd = rangeEnd,
      includedCheckIns = checkIns.sortedBy { it.timestamp }.map { log ->
        SharedCheckIn(
          id = log.id,
          timestamp = log.timestamp,
          overallFeeling = log.overallFeeling,
          systolic = log.systolic,
          diastolic = log.diastolic,
          pulse = log.pulse,
          strokeFaceDroop = log.strokeFaceDroop,
          strokeArmWeakness = log.strokeArmWeakness,
          strokeSpeechDifficulty = log.strokeSpeechDifficulty,
           strokeSevereHeadache = log.strokeSevereHeadache,
           balanceDizziness = log.balanceDizziness,
           chestPainBreathlessness = log.chestPainBreathlessness,
           restedBeforeReading = log.restedBeforeReading,
           medicationTakenStatus = log.medicationTakenStatus,
           triggerTags = log.triggerTags,
           patientNotes = log.patientNotes,
          audioNoteUrl = sharedCheckInAudioUrls[log.id] ?: log.audioNoteUrl,
          audioDurationSec = log.audioDurationSec
        )
      },
      voiceNoteUrl = voiceNoteUrl,
      voiceNoteDurationSec = voiceNoteDurationSec
    )

    HealthDataManager.shareCaseWithDoctor(careCase, context)
    return careCase
  }

  fun buildRoleSpecificMessage(role: String, patient: PatientProfile, logs: List<DailyHealthLog>): String {
    val summary = buildCareSummary(patient, logs)
    return when (role.lowercase()) {
      "doctor" -> "Doctor update:\n$summary\n\nPlease review the latest symptoms and decide next steps."
      "asha" -> "ASHA update:\n$summary\n\nPlease follow up and help the patient with next steps and local support."
      else -> "Patient update:\n$summary\n\nKeep your care team informed and contact the clinic if symptoms worsen."
    }
  }
}
