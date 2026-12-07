package com.example.hackathon.data.safety

data class RedFlagCheckResult(
  val isRedFlag: Boolean,
  val triggerReason: String? = null,
  val clinicalExplanation: String? = null,
  val emergencyAction: String? = null,
  val guidanceDisclaimer: String = "Clinical Guidance, Not a Medical Diagnosis. In life-threatening emergencies, visit the nearest PHC/Hospital or call 108 immediately."
)

object RedFlagRules {

  private val chestWithBreathlessnessKeywords = listOf(
    "chest pain and breath", "chest flutter and breath", "chest and breathless",
    "heart and breath", "chest pain shortness", "सीने में दर्द और सांस",
    "ꯊꯕꯥꯛ ꯑꯅꯥꯕ ꯑꯃꯁꯨꯡ ꯁ꯭ꯕꯥꯁ ꯍꯣꯟꯕ ꯋꯥꯕ"
  )

  private val convulsionKeywords = listOf(
    "convulsion", "convulsing", "seizure", "fits", "epilepsy",
    "दौरा", "मिर्गी", "ꯀꯨꯄꯊꯤꯕ", "ꯈꯣꯡ ꯎꯠꯄ"
  )

  private val heavyBleedingKeywords = listOf(
    "heavy bleeding", "profuse bleed", "hemorrhage", "coughing blood", "vomiting blood",
    "भारी रक्तस्राव", "खून बहना", "ꯏ ꯌꯥꯝꯅ ꯊꯣꯛꯄ", "ꯏ ꯍꯥꯗꯣꯛꯄ"
  )

  private val unconsciousKeywords = listOf(
    "unconscious", "passed out", "fainted", "unresponsive", "coma", "not waking",
    "बेहोश", "अचेत", "ꯈꯣꯛ ꯍꯣꯠꯂꯛꯇꯕ", "ꯃꯤꯠ ꯎꯗꯕ"
  )

  private val severeBreathingKeywords = listOf(
    "severe breathing", "cannot breathe", "gasping for air", "choking", "blue lips", "cyanosis",
    "सांस नहीं आ रही", "दम घुटना", "ꯁ꯭ꯕꯥꯁ ꯍꯣꯟꯕ ꯌꯥꯗꯕ"
  )

<<<<<<< HEAD
  private val informationalPhrases = listOf(
    "what is", "what are", "what does", "define", "meaning of",
    "tell me about", "explain", "difference between",
    "benefits of", "symptoms of", "causes of", "risk of",
    "i want to know", "i am curious", "i'm curious",
    "just wondering", "learn about", "read about"
  )

  private val reportedEventPhrases = listOf(
    "i have", "i am", "i'm", "my ", "we have", "patient has",
    "patient had", "had a", "having ", "sudden", "this morning",
    "today", "right now", "felt ", "feel ", "noticed", "woke",
    "collapsed", "passed out", "fainted", "coughing blood",
    "vomiting blood", "cannot breathe", "can't breathe",
    "shortness of breath", "chest pain"
  )

=======
>>>>>>> origin/main
  private fun containsKeyword(text: String, keyword: String): Boolean {
    val normalized = keyword.lowercase()
    if (normalized.any { it.code > 127 }) return text.contains(normalized)
    return Regex("(^|[^a-z0-9])${Regex.escape(normalized)}([^a-z0-9]|$)").containsMatchIn(text)
  }

  /**
<<<<<<< HEAD
   * Educational questions can mention red-flag terms without describing an active emergency.
   * Keep the deterministic alert for reported events, but let informational questions reach the AI.
   */
  private fun isEducationalQuestion(text: String): Boolean {
    val hasInformationalIntent = informationalPhrases.any(text::contains)
    val hasReportedEvent = reportedEventPhrases.any(text::contains)
    return hasInformationalIntent || (text.contains("?") && !hasReportedEvent)
  }

  /**
=======
>>>>>>> origin/main
   * Deterministically evaluates whether a patient's symptoms, narrative, or query
   * indicates a critical medical red flag requiring immediate emergency response.
   */
  fun evaluate(
    narrative: String,
    symptoms: List<String> = emptyList(),
    painSeverity: Int = 0
  ): RedFlagCheckResult {
    val text = (narrative + " " + symptoms.joinToString(" ")).lowercase().trim()
<<<<<<< HEAD
    val educationalQuestion = isEducationalQuestion(text)
=======
>>>>>>> origin/main

    // 1. Chest Pain with Breathlessness
    val hasChestSymptom = symptoms.any { it.contains("Chest", true) || it.contains("Palpitations", true) }
    val hasBreathingSymptom = symptoms.any { it.contains("Breath", true) || it.contains("Dyspnea", true) }
<<<<<<< HEAD
    if ((hasChestSymptom && hasBreathingSymptom) ||
      (!educationalQuestion && chestWithBreathlessnessKeywords.any { containsKeyword(text, it) })
    ) {
=======
    if ((hasChestSymptom && hasBreathingSymptom) || chestWithBreathlessnessKeywords.any { containsKeyword(text, it) }) {
>>>>>>> origin/main
      return RedFlagCheckResult(
        isRedFlag = true,
        triggerReason = "Cardiovascular & Respiratory Compromise (Chest Discomfort + Dyspnea)",
        clinicalExplanation = "Co-occurrence of chest pain or palpitations with breathlessness carries high clinical risk of acute coronary syndrome (ACS) or pulmonary embolism.",
        emergencyAction = "Call 108 Ambulance immediately or proceed to the nearest Emergency Department (RIMS / JNIMS / District Hospital)."
      )
    }

    // 2. Convulsions / Seizures
<<<<<<< HEAD
    if (!educationalQuestion && convulsionKeywords.any { containsKeyword(text, it) }) {
=======
    if (convulsionKeywords.any { containsKeyword(text, it) }) {
>>>>>>> origin/main
      return RedFlagCheckResult(
        isRedFlag = true,
        triggerReason = "Neurological Emergency (Active Seizure / Convulsions)",
        clinicalExplanation = "Active or recurrent seizures require immediate airway stabilization and anticonvulsant management to prevent hypoxia or status epilepticus.",
        emergencyAction = "Place patient on their side (recovery position), do not insert objects in mouth, and call 108 immediately."
      )
    }

    // 3. Heavy Bleeding
<<<<<<< HEAD
    if (!educationalQuestion && heavyBleedingKeywords.any { containsKeyword(text, it) }) {
=======
    if (heavyBleedingKeywords.any { containsKeyword(text, it) }) {
>>>>>>> origin/main
      return RedFlagCheckResult(
        isRedFlag = true,
        triggerReason = "Hemorrhagic Emergency (Profuse / Uncontrolled Bleeding)",
        clinicalExplanation = "Uncontrolled external bleeding or internal hemorrhaging (hematemesis/hemoptysis) can precipitate hypovolemic shock within minutes.",
        emergencyAction = "Apply direct firm pressure with sterile gauze and dial 108 for urgent transport."
      )
    }

    // 4. Unconsciousness / Unresponsiveness
<<<<<<< HEAD
    if (!educationalQuestion && unconsciousKeywords.any { containsKeyword(text, it) }) {
=======
    if (unconsciousKeywords.any { containsKeyword(text, it) }) {
>>>>>>> origin/main
      return RedFlagCheckResult(
        isRedFlag = true,
        triggerReason = "Altered Mental Status (Unconscious / Unresponsive Patient)",
        clinicalExplanation = "Glasgow Coma Scale impairment demands urgent airway, breathing, and circulation (ABC) assessment.",
        emergencyAction = "Check breathing, keep airway open, and dispatch 108 emergency vehicle immediately."
      )
    }

    // 5. Severe Breathing Trouble / Cyanosis
<<<<<<< HEAD
    if (!educationalQuestion && severeBreathingKeywords.any { containsKeyword(text, it) }) {
=======
    if (severeBreathingKeywords.any { containsKeyword(text, it) }) {
>>>>>>> origin/main
      return RedFlagCheckResult(
        isRedFlag = true,
        triggerReason = "Acute Respiratory Failure / Severe Dyspnea",
        clinicalExplanation = "Critical inability to exchange oxygen requires immediate high-flow supplemental oxygen or ventilatory support.",
        emergencyAction = "Position patient upright, loosen tight clothing, and call 108 without delay."
      )
    }

    // 6. Critical Pain Severity (VAS 9-10)
    if (painSeverity >= 9) {
      return RedFlagCheckResult(
        isRedFlag = true,
        triggerReason = "Extreme Clinical Pain Level (VAS ${painSeverity}/10)",
        clinicalExplanation = "Pain reported at 9 or 10 on the Visual Analog Scale suggests acute peritonitis, arterial occlusion, fracture, or severe visceral trauma.",
        emergencyAction = "Requires urgent physician evaluation at the nearest Community Health Centre (CHC) or Hospital."
      )
    }

    return RedFlagCheckResult(isRedFlag = false)
  }

  /**
   * Evaluates individual adaptive question answers against red-flag criteria.
   */
  fun evaluateAnswer(
    questionId: String,
    answerValue: String,
    redFlagCondition: String?
  ): RedFlagCheckResult {
    if (redFlagCondition != null && answerValue.equals(redFlagCondition, ignoreCase = true)) {
      val (reason, explanation, action) = when {
        questionId.contains("preg_bleeding") -> Triple(
          "Obstetric Hemorrhage in Pregnancy",
          "Vaginal bleeding or fluid leakage in pregnancy is an obstetrical red flag carrying acute risk to mother and fetus.",
          "Call 108 Ambulance or go immediately to the nearest Maternity/District Hospital."
        )
        questionId.contains("preg_baby_moving") -> Triple(
          "Fetal Distress (Decreased Fetal Movements)",
          "Diminished or absent fetal movement requires immediate non-stress test (NST) and obstetric assessment.",
          "Proceed to nearest Health Centre or Hospital with labour room facilities immediately."
        )
        questionId.contains("preg_swelling_headache") -> Triple(
          "Suspected Severe Pre-Eclampsia",
          "Severe persistent headache and facial puffiness in pregnancy suggest severe hypertensive disorder / pre-eclampsia.",
          "Urgent blood pressure check and emergency hospital evaluation required."
        )
        questionId.contains("chest") -> Triple(
          "Acute Cardiac Sensation / Suspected ACS",
          "Chest pressure radiating to arms or accompanied by cold sweats requires immediate emergency response.",
          "Call 108 immediately. Sit down and rest quietly."
        )
        questionId.contains("cough_breathing") -> Triple(
          "Acute Severe Dyspnea / Respiratory Distress",
          "Severe respiratory distress requires immediate medical assessment and oxygen.",
          "Call 108 Ambulance immediately."
        )
        questionId.contains("cough_type") -> Triple(
          "Hemoptysis (Coughing Blood)",
          "Blood in sputum requires urgent hospital investigation for pulmonary lesion or infection.",
          "Visit the nearest Community Health Centre or District Hospital immediately."
        )
        questionId.contains("stomach_blood_stool") -> Triple(
          "Gastrointestinal Hemorrhage",
          "Blood in stool or black tarry stool indicates acute internal digestive tract bleeding.",
          "Seek emergency hospital care immediately."
        )
        questionId.contains("fever_neck_rash") -> Triple(
          "Suspected Meningitis / Severe Febrile Sepsis",
          "High fever with neck rigidity or rash requires urgent intravenous antibiotic evaluation.",
          "Emergency transport to District Hospital or RIMS/JNIMS."
        )
        questionId.contains("drink") -> Triple(
          "Severe Dehydration Risk (Inability to retain fluids)",
          "Complete inability to drink or persistent vomiting causes rapid circulatory dehydration.",
          "Visit nearest PHC for immediate intravenous fluid administration."
        )
        else -> Triple(
          "Clinical Danger Sign Flagged",
          "A reported symptom meets critical clinical warning criteria.",
          "Call 108 or contact your village ASHA worker immediately."
        )
      }
      return RedFlagCheckResult(
        isRedFlag = true,
        triggerReason = reason,
        clinicalExplanation = explanation,
        emergencyAction = action
      )
    }
    return RedFlagCheckResult(isRedFlag = false)
  }
}

