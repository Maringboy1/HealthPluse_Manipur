package com.example.hackathon.data.repository

import com.example.hackathon.data.model.FacilityLocationValidation
import com.example.hackathon.data.model.HealthcareFacility
import com.example.hackathon.data.model.ManipurDistrict

/** Local, explicitly chosen needs. These are keyword flags, not symptoms entered by a clinician. */
enum class FacilitySuggestionNeed(val label: String) {
  BLOOD_PRESSURE("blood pressure"),
  STROKE("stroke"),
  FEVER("fever"),
  MATERNAL("maternal care")
}

data class FacilitySuggestionInput(
  val emergency: Boolean = false,
  val needs: Set<FacilitySuggestionNeed> = emptySet(),
  val userLatitude: Double? = null,
  val userLongitude: Double? = null,
  val limit: Int = DEFAULT_LIMIT
) {
  companion object {
    const val DEFAULT_LIMIT = 3
  }
}

data class FacilitySuggestion(
  val facility: HealthcareFacility,
  val reason: String,
  val distanceKm: Double? = null,
  val addressOnly: Boolean = true,
  val score: Int = 0
)

/**
 * On-device, rule-based suggestions from an offline facility directory.
 *
 * It makes no network calls, sends no patient reports, invokes no AI endpoint, and never invents
 * coordinates. A facility whose coordinate status is `not_verified` is never distance-ranked; it
 * can only appear as an address-only match with no distance. Results are hints for a human to
 * verify, not diagnoses or certified recommendations.
 */
object FacilitySuggestionEngine {

  private const val MAX_LIMIT = 5
  private const val NOT_VERIFIED = "not_verified"
  private val SHORT_BP = Regex("(?i)\\bbp\\b")
  private val SHORT_ANC = Regex("(?i)\\banc\\b")

  private val NEED_KEYWORDS = mapOf(
    FacilitySuggestionNeed.BLOOD_PRESSURE to listOf(
      "blood pressure", "hypertension", "cardiology", "blood bank", "bp"
    ),
    FacilitySuggestionNeed.STROKE to listOf(
      "stroke", "neurology", "neuro", "thrombolysis"
    ),
    FacilitySuggestionNeed.FEVER to listOf(
      "fever", "pyrexia", "infectious disease", "fever clinic"
    ),
    FacilitySuggestionNeed.MATERNAL to listOf(
      "maternal", "antenatal", "pregnan", "obstetric", "maternity", "anc", "gynaec", "gynec"
    )
  )

  fun suggest(
    facilities: List<HealthcareFacility>,
    input: FacilitySuggestionInput
  ): List<FacilitySuggestion> {
    if (facilities.isEmpty()) return emptyList()

    val hasUserFix = input.userLatitude != null && input.userLongitude != null &&
      FacilityLocationValidation.isPlausibleFacilityCoordinates(
        input.userLatitude,
        input.userLongitude
      )

    val scored = facilities.mapNotNull { facility ->
      buildSuggestion(facility, input, hasUserFix)
    }

    return scored
      .sortedWith(
        compareByDescending<FacilitySuggestion> { it.score }
          .thenBy { it.distanceKm ?: Double.POSITIVE_INFINITY }
          .thenBy { it.facility.name }
      )
      .take(input.limit.coerceIn(1, MAX_LIMIT))
  }

  private fun buildSuggestion(
    facility: HealthcareFacility,
    input: FacilitySuggestionInput,
    hasUserFix: Boolean
  ): FacilitySuggestion? {
    val reasons = mutableListOf<String>()
    var score = 0

    if (input.emergency && isEmergencyListed(facility)) {
      score += 100
      reasons += "Rule: emergency service is listed in this offline directory; call 108 for transport and confirm with the facility."
    }

    input.needs.forEach { need ->
      val matchedKeyword = findKeyword(facility, need)
      if (matchedKeyword != null) {
        score += 20
        reasons += "Rule: directory lists \"$matchedKeyword\" for ${need.label}; confirm the service with the facility."
      }
    }

    if (reasons.isEmpty()) return null

    val distanceRankable = hasUserFix && isDistanceRankable(facility)
    val distanceKm = if (distanceRankable) {
      ManipurDistrict.distanceBetweenKm(
        input.userLatitude!!,
        input.userLongitude!!,
        facility.latitude,
        facility.longitude
      ).takeIf { it.isFinite() }
    } else {
      null
    }

    reasons += if (distanceKm != null) {
      "Distance uses directory coordinates; confirm before travel."
    } else {
      "Address only · map pin not verified; no distance shown."
    }

    return FacilitySuggestion(
      facility = facility,
      reason = reasons.joinToString(" "),
      distanceKm = distanceKm,
      addressOnly = distanceKm == null,
      score = score
    )
  }

  private fun isEmergencyListed(facility: HealthcareFacility): Boolean =
    facility.emergency24x7 || facility.is24x7 || facility.emergencyServiceListed ||
      facilityText(facility).let { text ->
        text.contains("emergency", ignoreCase = true) || text.contains("trauma", ignoreCase = true)
      }

  private fun findKeyword(facility: HealthcareFacility, need: FacilitySuggestionNeed): String? {
    val text = facilityText(facility)
    return NEED_KEYWORDS.getValue(need).firstOrNull { keyword ->
      when (keyword) {
        "bp" -> SHORT_BP.containsMatchIn(text)
        "anc" -> SHORT_ANC.containsMatchIn(text)
        else -> text.contains(keyword, ignoreCase = true)
      }
    }
  }

  private fun facilityText(facility: HealthcareFacility): String =
    (listOf(facility.name, facility.type) +
      facility.services +
      facility.specialties +
      facility.knownServices +
      facility.aliases +
      listOf(facility.directoryNotes))
      .joinToString(" | ")

  /**
   * Only directory records whose coordinates are not marked `not_verified` may take part in
   * distance ranking, and only when the stored numbers are finite, plausible Manipur coordinates.
   * An unverified record stays address-only even if a stale number is present in the model.
   */
  private fun isDistanceRankable(facility: HealthcareFacility): Boolean =
    !facility.coordinateStatus.equals(NOT_VERIFIED, ignoreCase = true) &&
      FacilityLocationValidation.isPlausibleFacilityCoordinates(
        facility.latitude,
        facility.longitude
      )
}
