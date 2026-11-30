package com.example.hackathon.data.ai

import java.util.Locale

/**
 * Builds the optional, explicitly enabled non-identifying health context for AI requests.
 *
 * This is a pure Kotlin helper: it performs no I/O, reads no Android/Firestore state, and accepts
 * only individual values supplied by the caller. It never receives a profile object, so it cannot
 * read a name, phone number, village, health card number, exact address, patient UID, or any other
 * exact identifier. Those fields are deliberately not part of the output.
 *
 * The output is assembled only from small allow-listed labels: a canonical ABO/Rh blood group,
 * broad condition labels, and broad allergy categories. Identifiers embedded in a source string
 * are discarded with the unrecognized remainder of that string rather than echoed back.
 */
object PersonalizedContextBuilder {
  private const val MAX_CONDITION_LABELS = 4
  private const val MAX_ALLERGY_LABELS = 3

  private val bloodGroupPattern = Regex("^(A|B|AB|O)[+-]$", RegexOption.IGNORE_CASE)

  private val conditionAliases = listOf(
    "high blood pressure" to "High blood pressure",
    "hypertension" to "High blood pressure",
    "diabetes" to "Diabetes",
    "diabetic" to "Diabetes",
    "asthma" to "Asthma",
    "heart disease" to "Heart disease",
    "kidney disease" to "Kidney disease",
    "thyroid" to "Thyroid condition",
    "high cholesterol" to "High cholesterol"
  )

  private val allergyAliases = listOf(
    "penicillin" to "Penicillin-type antibiotics",
    "amoxicillin" to "Penicillin-type antibiotics",
    "beta-lactam" to "Penicillin-type antibiotics",
    "sulfa" to "Sulfa antibiotics",
    "nsaid" to "NSAID painkillers",
    "ibuprofen" to "NSAID painkillers",
    "aspirin" to "NSAID painkillers",
    "iodine" to "Iodine/contrast dye",
    "peanut" to "Peanuts",
    "shellfish" to "Shellfish",
    "latex" to "Latex"
  )

  /**
   * Returns a short context string, or an empty string when nothing recognizable was supplied.
   * Only the three allow-listed categories above can appear in the result.
   */
  fun build(
    bloodGroup: String? = null,
    conditionLabels: Collection<String> = emptyList(),
    allergies: String? = null
  ): String {
    val parts = mutableListOf<String>()

    val normalizedBloodGroup = bloodGroup?.trim()?.uppercase(Locale.ROOT).orEmpty()
    if (bloodGroupPattern.matches(normalizedBloodGroup)) {
      parts += "Blood group: $normalizedBloodGroup"
    }

    val conditions = conditionLabels
      .mapNotNull { label ->
        conditionAliases.firstOrNull { (keyword, _) -> label.contains(keyword, ignoreCase = true) }?.second
      }
      .distinct()
      .take(MAX_CONDITION_LABELS)
    if (conditions.isNotEmpty()) {
      parts += "Conditions: ${conditions.joinToString(", ")}"
    }

    val allergyText = allergies.orEmpty()
    val allergyCategories = allergyAliases
      .filter { (keyword, _) -> allergyText.contains(keyword, ignoreCase = true) }
      .map { (_, label) -> label }
      .distinct()
      .take(MAX_ALLERGY_LABELS)
    if (allergyCategories.isNotEmpty()) {
      parts += "Allergies: ${allergyCategories.joinToString(", ")}"
    }

    return parts.joinToString("; ")
  }
}
