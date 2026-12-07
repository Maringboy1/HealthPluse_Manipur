package com.example.hackathon.data.ai

import com.example.hackathon.data.HealthDataManager
import com.example.hackathon.data.auth.ApiAuthTokenProvider
import com.example.hackathon.data.model.DailyHealthLog
import com.example.hackathon.data.model.DoctorVisitSummary
import com.example.hackathon.data.model.PatientProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Result structure returned by MedicalAiService containing AI clinical guidance
 * and interactive quick-choice action buttons for the patient.
 */
data class AiAnswer(
  val text: String,
  val suggestedActions: List<String> = emptyList()
)

/**
 * Adds the optional, explicitly enabled non-identifying context to the existing anonymized
 * prompt context. Null or blank values never reach the prompt.
 */
fun clinicalPromptContext(anonymizedContext: String, personalizedContext: String?): String {
  val extra = personalizedContext?.trim().orEmpty()
  return if (extra.isEmpty()) {
    anonymizedContext
  } else {
    buildString {
      append(anonymizedContext.trimEnd())
      appendLine()
      appendLine("OPTIONAL NON-IDENTIFYING HEALTH CONTEXT (user opted in):")
      append(extra)
    }
  }
}

/**
 * Privacy sanitizer to ensure no personal identifiers reach external AI models.
 */
object PrivacySanitizer {
  fun sanitize(text: String): String {
    var out = text
    val patient = HealthDataManager.patientProfile.value
    val activeMember = HealthDataManager.activeFamilyMember.value
    listOf(patient.name, activeMember.name).forEach {
      if (it.isNotBlank() && it.length > 2) {
        out = out.replace(Regex("(?i)\\b${Regex.escape(it)}\\b"), "[PATIENT]")
      }
    }
    // Replace 10-digit phone numbers and +91 numbers
    out = out.replace(Regex("\\b[6-9]\\d{9}\\b"), "[PHONE]")
    out = out.replace(Regex("\\+91\\s?[6-9]\\d{9}"), "[PHONE]")
    if (patient.emergencyContact.isNotBlank()) {
      val parts = patient.emergencyContact.split("(", ")", ",")
      parts.forEach { part ->
        val trimmed = part.trim()
        if (trimmed.length > 3) {
          out = out.replace(trimmed, "[EMERGENCY_CONTACT]")
        }
      }
    }
    if (patient.insurance.isNotBlank()) {
      out = out.replace(patient.insurance, "[HEALTH_CARD]")
    }
    out = out.replace(Regex("(?i)CMHT-[A-Z0-9-]+"), "[HEALTH_CARD]")
    out = out.replace(Regex("(?i)PMJAY-[A-Z0-9-]+"), "[HEALTH_CARD]")
    out = out.replace(Regex("(?i)\\b\\d{4}\\s?\\d{4}\\s?\\d{4}\\b"), "[ID_NUMBER]")
    if (patient.village.isNotBlank()) {
      out = out.replace(Regex("(?i)\\b${Regex.escape(patient.village)}\\b"), "[VILLAGE]")
    }
    if (patient.district.isNotBlank()) {
      out = out.replace(Regex("(?i)\\b${Regex.escape(patient.district)}\\b"), "[DISTRICT]")
    }
    return out
  }
}

object AiTextCleaner {
  fun clean(text: String): String {
    return text
      .replace(Regex("(?m)^\\s*#{1,6}\\s*"), "")
      .replace(Regex("\\*{2,3}|_{2,3}"), "")
      .replace(Regex("(?m)^\\s*(?:[-*+]|\\d+[.)])\\s+"), "• ")
      .replace(Regex("(?m)^\\s*>\\s*"), "")
      .replace(Regex("(?m)^\\s*(?:---+|===+|___+)\\s*$"), "")
      .replace(Regex("(?m)^\\s*\\|.*\\|\\s*$")) { line ->
        if (line.value.contains(Regex("-{3,}|[:]{1}:?"))) {
          ""
        } else {
          val cells = line.value.trim().trim('|').replace(Regex("\\s*\\|\\s*"), " • ").trim().replace(Regex("\\s+"), " ")
          "• $cells"
        }
      }
      .replace(Regex("\\*([^*]+)\\*"), "$1")
      .replace(Regex("(?<!\\w)[*_](?!\\w)"), "")
      .replace("`", "")
      .replace(Regex("[ \\t]+\\n"), "\n")
      .replace(Regex("\\n{3,}"), "\n\n")
      .trim()
  }

  fun splitHeader(text: String): Pair<String?, String> {
    val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
    val first = lines.firstOrNull().orEmpty()
    val isHeader = first.length <= 64 &&
      !first.endsWith(".") &&
      !first.endsWith("?") &&
      !first.endsWith("!") &&
      !first.endsWith(":")
    return if (isHeader) {
      first to lines.drop(1).joinToString("\n")
    } else {
      null to text
    }
  }
}

private const val VERCEL_CHAT_URL = "https://healthpulse-manipur.vercel.app/api/chat"

<<<<<<< HEAD
private const val FRIENDLY_ASSISTANT_MODE = "FRIENDLY HEALTHPULSE ASSISTANT MODE: " +
  "You are a warm, conversational assistant for patients. " +
  "Answer harmless everyday questions too, not only medical questions. " +
  "For health questions, do not refuse just because details are missing; " +
  "give practical general guidance and ask one short clarifying question if needed. " +
  "Keep emergency safety advice when red flags are present. " +
  "Never claim a diagnosis and never invent details. " +
  "Keep answers brief and plain-language."

=======
>>>>>>> origin/main
class MedicalAiService {
  private fun logAiError(message: String, throwable: Throwable? = null) {
    try {
      android.util.Log.e("MedicalAiService", message, throwable)
    } catch (_: RuntimeException) {
      // Unit tests and non-Android runtime stubs can throw when Log is unavailable.
    }
  }

  private fun logAi(message: String) {
    try {
      android.util.Log.i("MedicalAiService", message)
    } catch (_: RuntimeException) {
      // Unit tests and non-Android runtime stubs can throw when Log is unavailable.
    }
  }

  private suspend fun checkVercelHealth(): Boolean = withContext(Dispatchers.IO) {
    val connection = URL(VERCEL_CHAT_URL).openConnection() as HttpURLConnection
    connection.requestMethod = "GET"
    connection.connectTimeout = 8000
    connection.readTimeout = 8000
    try {
      val responseCode = connection.responseCode
      if (responseCode !in 200..299) return@withContext false
      val body = connection.inputStream.bufferedReader().use { it.readText() }
      JSONObject(body).optBoolean("online", false)
    } catch (error: Exception) {
      logAiError("Could not reach the AI backend.", error)
      false
    } finally {
      connection.disconnect()
    }
  }

  private suspend fun askVercel(payload: JSONObject): String = withContext(Dispatchers.IO) {
    val authorization = ApiAuthTokenProvider.authorizationHeader()
      ?: throw IOException("Sign in is required before using the live AI service.")
    repeat(2) { attempt ->
      val connection = URL(VERCEL_CHAT_URL).openConnection() as HttpURLConnection
      connection.requestMethod = "POST"
      connection.connectTimeout = 10000
      connection.readTimeout = 20000
      connection.doOutput = true
      connection.useCaches = false
      connection.instanceFollowRedirects = false
      connection.setRequestProperty("Content-Type", "application/json")
      connection.setRequestProperty("Accept", "application/json")
      connection.setRequestProperty("User-Agent", "HealthPulseManipur/1.0")
      connection.setRequestProperty("Authorization", authorization)
      try {
        connection.outputStream.use { stream ->
          stream.write(payload.toString().toByteArray(Charsets.UTF_8))
        }
        val responseCode = connection.responseCode
        val stream = if (responseCode in 200..299) connection.inputStream else connection.errorStream
        val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        if (responseCode !in 200..299) {
          logAiError("AI backend HTTP $responseCode on attempt ${attempt + 1}: ${body.take(200)}")
        } else {
          val text = JSONObject(body).optString("text").trim()
          if (text.isNotBlank()) {
            logAi("Cloud AI response accepted on attempt ${attempt + 1}: ${text.length} chars")
            return@withContext text
          }
          logAiError("Cloud AI returned empty text on attempt ${attempt + 1}")
        }
      } catch (error: CancellationException) {
        throw error
      } catch (error: Exception) {
        logAiError("Cloud AI attempt ${attempt + 1} failed: ${error.javaClass.simpleName}: ${error.message}", error)
      } finally {
        connection.disconnect()
      }
      if (attempt == 0) delay(600)
    }
    throw IOException("AI backend did not return a usable response after 2 attempts")
  }

  // Dynamic status tracking for live AI connection
  private val _isOnline = MutableStateFlow(false)
  val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

  suspend fun checkConnection() {
    _isOnline.value = checkVercelHealth()
  }

  /**
   * Generates a high-yield clinical pre-consultation summary from the patient's
   * daily health logs, vitals, and profile for the visiting doctor.
   */
  suspend fun generateDoctorSummary(
    patient: PatientProfile,
    doctorName: String,
    appointmentTime: String,
    logs: List<DailyHealthLog>
  ): DoctorVisitSummary {
    val primarySymptomsList = logs.flatMap { it.primarySymptoms }.distinct()
    val maxSeverity = logs.maxOfOrNull { it.painSeverity } ?: 0
    val mostRecentLog = logs.lastOrNull()
    val chiefComplaint = if (primarySymptomsList.isNotEmpty()) {
      primarySymptomsList.joinToString(", ")
    } else {
      mostRecentLog?.patientNotes?.take(60) ?: "No health check-ins recorded"
    }

    val redFlagCheck = com.example.hackathon.data.safety.RedFlagRules.evaluate(
      narrative = mostRecentLog?.patientNotes.orEmpty(),
      symptoms = primarySymptomsList,
      painSeverity = maxSeverity
    )

    val riskLevel = when {
      logs.isEmpty() -> "UNASSESSED"
      redFlagCheck.isRedFlag -> "CRITICAL RED TRIAGE"
      maxSeverity >= 8 -> "High Priority"
      maxSeverity >= 5 -> "Moderate"
      else -> "Normal"
    }

    val keyObservations = mutableListOf<String>()
    if (redFlagCheck.isRedFlag) {
      keyObservations.add("[RED FLAG TRIAGE ALERT]: ${redFlagCheck.triggerReason}. Urgent in-person evaluation indicated.")
    }
    keyObservations.add("Patient logged $chiefComplaint over past ${logs.size} recorded day(s).")
    keyObservations.add("Peak severity reported: $maxSeverity/10 (${if (maxSeverity > 6) "Severe Discomfort" else "Moderate"}).")
    if (patient.allergies.isNotBlank() && !patient.allergies.equals("None", ignoreCase = true)) {
      keyObservations.add("CRITICAL ALLERGY ALERT: ${patient.allergies}. Cross-check against intended prescriptions.")
    }

    val clinicalSummaryText = buildString {
      appendLine("CLINICAL SYNTHESIS FOR PHYSICIAN REVIEW")
      appendLine("==========================================")
      appendLine("Patient: ${patient.name} (${patient.age} ${patient.gender}) • Blood Group: ${patientBloodGroupOrFallback(patient.bloodGroup)}")
      appendLine("Appointment: $appointmentTime with $doctorName")
      appendLine("Chief Complaint: $chiefComplaint")
      appendLine("Triage Category: $riskLevel (Peak Severity: $maxSeverity/10)")
      appendLine()
      appendLine("HISTORY OF PRESENTING COMPLAINT:")
      logs.takeLast(3).forEachIndexed { idx, log ->
        val dateLabel = if (idx == logs.size - 1) "Most Recent" else "Day -${logs.size - 1 - idx}"
        appendLine("• [$dateLabel] Reported feeling ${log.overallFeeling}. Primary: ${log.primarySymptoms.joinToString(", ")}. Notes: \"${log.patientNotes}\"")
      }
      appendLine()
      appendLine("FOCUS FOR CLINICIAN REVIEW:")
      if (primarySymptomsList.any { it.contains("Chest", true) || it.contains("Palpitation", true) }) {
        appendLine("• Cardiovascular focus flagged for clinician review. Consider discussing resting 12-lead ECG and orthostatic blood pressure evaluation.")
      } else if (primarySymptomsList.any { it.contains("Headache", true) || it.contains("Dizziness", true) }) {
        appendLine("• Neurological & vascular focus flagged for clinician review. Consider discussing cranial nerve screening, funduscopic evaluation, and hydration assessment.")
      } else {
        appendLine("• No shared vital-sign data is available. This is not a diagnosis.")
      }
      appendLine()
      appendLine("SUMMARY FOR CLINICIAN REVIEW:")
      appendLine("Patient provided daily self-assessments before the visit. This summary may help the clinician focus history-taking and review; it is not a diagnosis.")
    }

    val recommendedFocus = when {
      primarySymptomsList.any { it.contains("Chest", true) || it.contains("Palpitations", true) } ->
        "12-Lead ECG • Blood Pressure Profile • Troponin/Electrolytes"
      primarySymptomsList.any { it.contains("Headache", true) || it.contains("Dizziness", true) } ->
        "Blood Pressure Check • Neurological Exam • Cervical Spine Range"
      else -> "General Physical • Comprehensive Metabolic Panel • Vitals Review"
    }

    return DoctorVisitSummary(
      id = "VS-${System.currentTimeMillis().toString().takeLast(6)}",
      patientId = patient.uid,
      patientName = patient.name,
      patientAge = patient.age,
      patientGender = patient.gender,
      patientBloodGroup = patientBloodGroupOrFallback(patient.bloodGroup),
      knownAllergies = patient.allergies.ifBlank { "Not provided" },
      doctorId = "",
      doctorName = doctorName,
      appointmentTime = appointmentTime,
      chiefComplaint = chiefComplaint,
      riskLevel = riskLevel,
      aiClinicalSummary = clinicalSummaryText,
      aiKeyObservations = keyObservations,
      aiRecommendedFocus = recommendedFocus,
      recentLogsCount = logs.size,
      doctorReviewed = false
    )
  }

  /**
   * Requests an informational answer from the HealthPulse AI chat endpoint.
   *
   * The baseline context is anonymized (age band, biological sex, general allergy class, symptoms,
   * severity, and vitals). [personalizedContext] is optional, off by default at the call site, and
   * is added only when non-blank; it must already have been built from non-identifying fields by
   * [PersonalizedContextBuilder]. This function is not a diagnosis and does not produce offline
   * AI answers: a failed or unauthenticated request returns a fixed unavailable message.
   */
  suspend fun answerMedicalQuestion(
    question: String,
    history: List<Pair<String, String>> = emptyList(),
    personalizedContext: String? = null
  ): AiAnswer {
    // 1. DETERMINISTIC CLINICAL SAFETY CHECK (Runs before any AI call)
    val redFlag = com.example.hackathon.data.safety.RedFlagRules.evaluate(question)
    if (redFlag.isRedFlag) {
      val emergencyText = buildString {
        appendLine("**CRITICAL RED-FLAG MEDICAL ALERT**")
        appendLine("==========================================")
        appendLine("**Flag Triggered**: ${redFlag.triggerReason}")
        appendLine()
        appendLine("**Clinical Risk Assessment**:")
        appendLine(redFlag.clinicalExplanation)
        appendLine()
        appendLine("**REQUIRED IMMEDIATE ACTION**:")
        appendLine(redFlag.emergencyAction)
        appendLine()
        appendLine("• Call 108 or seek immediate local emergency care. The SOS button can attempt to notify an approved ASHA worker assigned to your saved village when the notification service is configured and connected; it does not dispatch an ambulance.")
        appendLine()
        appendLine("*Notice: ${redFlag.guidanceDisclaimer}*")
      }
      return AiAnswer(
        text = emergencyText,
        suggestedActions = listOf(
          "Call 108 Emergency Now",
          "Seek the nearest emergency department",
          "Contact your care team"
        )
      )
    }

    // 2. BUILD ANONYMIZED CLINICAL CONTEXT (Strict Privacy: Zero Identifiers)
    val anonymizedContext = HealthDataManager.buildAnonymizedClinicalContext()
<<<<<<< HEAD
    val promptContext = FRIENDLY_ASSISTANT_MODE + "\n\n" +
      clinicalPromptContext(anonymizedContext, personalizedContext)
=======
    val promptContext = clinicalPromptContext(anonymizedContext, personalizedContext)
>>>>>>> origin/main
    val sanitizedQuestion = PrivacySanitizer.sanitize(question)
    val sanitizedHistory = history.takeLast(6).map { (role, msg) ->
      (if (role.equals("user", ignoreCase = true)) "user" else "assistant") to PrivacySanitizer.sanitize(msg)
    }
    val payload = JSONObject().apply {
      put("question", sanitizedQuestion)
      put("context", promptContext)
      put("history", JSONArray().apply {
        sanitizedHistory.forEach { (role, text) ->
          put(JSONObject().apply {
            put("role", role)
            put("text", text)
          })
        }
      })
    }
    logAi("AI request started: question ${sanitizedQuestion.length} chars, context ${promptContext.length} chars")
    val aiResponse = try {
      askVercel(payload)
    } catch (error: CancellationException) {
      throw error
    } catch (error: Exception) {
      logAiError("Cloud AI request failed: ${error.javaClass.simpleName}: ${error.message}", error)
      _isOnline.value = false
      return AiAnswer(
        text = "Live AI guidance is unavailable right now. This is not medical advice. " +
          "If symptoms are severe or sudden, call 108 or seek urgent local care. " +
          "Otherwise, contact your care team and try again later.",
        suggestedActions = listOf("Try again", "Call 108 Emergency Now", "Contact your care team")
      )
    }
    logAi("Cloud AI response used for answer")
    _isOnline.value = true
    return AiAnswer(
      text = AiTextCleaner.clean(aiResponse),
      suggestedActions = generateSuggestedActions(question)
    )
  }

  /**
   * Contextually generates smart clickable option buttons based on the user's inquiry topic.
   */
  fun generateSuggestedActions(topic: String): List<String> {
    val q = topic.lowercase()
    return when {
      q.contains("headache") || q.contains("migraine") || q.contains("dizzy") -> listOf(
        "Mild Pain (1-3)",
        "Moderate Pain (4-6)",
        "Severe Pain (7-10)",
        "When should I seek urgent care?",
        "How do I share this with my care team?"
      )
      q.contains("bp") || q.contains("blood pressure") || q.contains("hypertension") -> listOf(
        "How do I record a blood-pressure reading?",
        "Diet & hydration for BP",
        "When should I speak with a clinician?"
      )
      q.contains("chest") || q.contains("heart") || q.contains("palpitation") -> listOf(
        "Describe when the symptoms began",
        "Are the symptoms getting worse?",
        "Seek urgent care for severe chest symptoms",
        "When should I call emergency services?"
      )
      q.contains("fever") || q.contains("temperature") || q.contains("infection") || q.contains("chills") -> listOf(
        "How long have I had a fever?",
        "What symptoms need urgent care?",
        "I also have chills or body aches",
        "How do I contact a health professional?"
      )
      q.contains("medicine") || q.contains("tablet") || q.contains("dose") || q.contains("paracetamol") || q.contains("amlodipine") -> listOf(
        "Where can I see my medication schedule?",
        "How can I ask a pharmacist about a dose?",
        "Where can I record an allergy?",
        "What should I do about a missed dose?"
      )
      q.contains("cmht") || q.contains("pm-jay") || q.contains("scheme") || q.contains("card") || q.contains("benefit") -> listOf(
        "How can I check current scheme benefits?",
        "How do I confirm whether a facility participates?",
        "How to renew CMHT card?",
        "ASHA worker verification"
      )
      q.contains("stomach") || q.contains("digest") || q.contains("gut") || q.contains("abdomen") -> listOf(
        "Mild cramping after food",
        "Safe fluids & ORS hydration",
        "Foods to avoid",
        "When to see a doctor?"
      )
      else -> listOf(
        "How to relieve my symptoms?",
        "Check my medicine timings",
        "Check red flag danger signs",
        "Prepare questions for my clinician"
      )
    }
  }

  private fun patientBloodGroupOrFallback(bg: String): String =
    if (bg.isNotBlank()) bg else "Not provided"
}
