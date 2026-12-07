package com.example.hackathon.data.model

import org.json.JSONArray
import org.json.JSONObject

/**
 * Compact, self-contained payload embedded in the offline emergency health card QR.
 *
 * Design rules:
 *  - Small enough to scan from a phone screen (target under ~500 characters).
 *  - Contains only what a responder needs in an emergency: identity, blood group,
 *    allergies, emergency contact, current medicines and the latest vitals.
 *  - Never contains clinical notes, photos or full history, so a lost card leaks little.
 */
data class HealthCardData(
  val patientId: String = "",
  val name: String = "",
  val age: Int = 0,
  val gender: String = "",
  val bloodGroup: String = "",
  val allergies: String = "",
  val emergencyContact: String = "",
  val medicines: List<String> = emptyList(),
  val bp: String = "",
  val pulse: String = "",
  val vitalsNote: String = "",
  val vitalsAt: Long = 0L,
  val issuedAt: Long = System.currentTimeMillis(),
  val nonce: String = ""
) {
  fun toPayload(): String = JSONObject().apply {
    put("ver", VERSION)
    put("id", patientId.take(64))
    put("n", name.trim().take(48))
    if (age > 0) put("a", age)
    if (gender.isNotBlank()) put("g", gender.trim().take(10))
    if (bloodGroup.isNotBlank()) put("bg", bloodGroup.trim().take(8))
    if (allergies.isNotBlank()) put("al", allergies.trim().take(70))
    if (emergencyContact.isNotBlank()) put("ec", emergencyContact.trim().take(40))
    if (medicines.isNotEmpty()) {
      put("m", JSONArray(medicines.take(5).map { it.trim().take(36) }))
    }
    if (bp.isNotBlank() || pulse.isNotBlank() || vitalsNote.isNotBlank()) {
      put(
        "v",
        JSONObject().apply {
          if (bp.isNotBlank()) put("bp", bp.trim().take(12))
          if (pulse.isNotBlank()) put("p", pulse.trim().take(8))
          if (vitalsNote.isNotBlank()) put("note", vitalsNote.trim().take(48))
          if (vitalsAt > 0L) put("t", vitalsAt)
        }
      )
    }
    put("iat", issuedAt)
    if (nonce.isNotBlank()) put("non", nonce.take(16))
  }.toString()

  val hasAnyContent: Boolean
    get() = patientId.isNotBlank() || name.isNotBlank()

  companion object {
    const val VERSION = 1

    fun fromPayload(raw: String): HealthCardData? = runCatching {
      val json = JSONObject(raw.trim())
      if (json.optInt("ver", 0) != VERSION) return@runCatching null

      val medicines = json.optJSONArray("m")?.let { array ->
        buildList {
          for (index in 0 until array.length()) {
            array.optString(index).takeIf { it.isNotBlank() }?.let(::add)
          }
        }
      }.orEmpty()

      val vitals = json.optJSONObject("v")

      HealthCardData(
        patientId = json.optString("id"),
        name = json.optString("n"),
        age = json.optInt("a", 0),
        gender = json.optString("g"),
        bloodGroup = json.optString("bg"),
        allergies = json.optString("al"),
        emergencyContact = json.optString("ec"),
        medicines = medicines,
        bp = vitals?.optString("bp").orEmpty(),
        pulse = vitals?.optString("p").orEmpty(),
        vitalsNote = vitals?.optString("note").orEmpty(),
        vitalsAt = vitals?.optLong("t", 0L) ?: 0L,
        issuedAt = json.optLong("iat", 0L),
        nonce = json.optString("non")
      ).takeIf { it.hasAnyContent }
    }.getOrNull()
  }
}
