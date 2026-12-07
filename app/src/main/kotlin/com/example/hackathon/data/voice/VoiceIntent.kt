package com.example.hackathon.data.voice

sealed class VoiceNavigationTarget {
  data object DailyCheckIn : VoiceNavigationTarget()
  data object Emergency : VoiceNavigationTarget()
  data object DoctorConsult : VoiceNavigationTarget()
  data object MedicineReminders : VoiceNavigationTarget()
  data object NearbyFacilities : VoiceNavigationTarget()
  data object MotherChild : VoiceNavigationTarget()
  data object HealthSchemes : VoiceNavigationTarget()
  data class MediBot(val query: String) : VoiceNavigationTarget()
}

object IntentRouter {

  fun routeVoiceInput(rawInput: String): VoiceNavigationTarget {
    val q = rawInput.lowercase().trim()

    // 1. Emergency Intent (Highest priority)
    val emergencyKeywords = listOf(
      "emergency", "108", "sos", "ambulance", "accident", "bleeding", "unconscious",
      "convulsion", "seizure", "severe", "आपातकालीन", "एंबुलेंस", "गंभीर",
      "ꯈꯨꯗꯣꯡꯊꯤꯕ", "꯱꯰꯸", "ambulance", "khat", "mang"
    )
    if (emergencyKeywords.any { q.contains(it) }) {
      return VoiceNavigationTarget.Emergency
    }

    // 2. Symptom Check Intent
    val symptomKeywords = listOf(
      "symptom", "pain", "unwell", "fever", "headache", "chest", "body", "sick", "triage",
      "लक्षण", "दर्द", "बुखार", "बीमार", "जांच",
      "ꯑꯅꯥꯕ", "ꯈꯨꯗꯝ", "ꯍꯛꯆꯥꯡ", "ꯌꯦꯡꯕ", "khang", "natna", "taksa"
    )
    if (symptomKeywords.any { q.contains(it) }) {
      return VoiceNavigationTarget.DailyCheckIn
    }

    // 3. Talk to Doctor Intent
    val doctorKeywords = listOf(
      "doctor", "dr", "physician", "appointment", "consult", "call doctor",
      "डाक्टर", "परामर्श", "ꯗꯣꯛꯇꯔ", "ꯋꯥꯔꯤ", "puimina"
    )
    if (doctorKeywords.any { q.contains(it) }) {
      return VoiceNavigationTarget.DoctorConsult
    }

    // 4. Medicine Reminders Intent
    val medicineKeywords = listOf(
      "medicine", "pill", "tablet", "reminder", "dose", "syrup",
      "दवा", "गोली", "याद", "ꯍꯤꯗꯥꯛ", "ꯅꯤꯡꯁꯤꯡ", "damai", "damui"
    )
    if (medicineKeywords.any { q.contains(it) }) {
      return VoiceNavigationTarget.MedicineReminders
    }

    // 5. Nearby Facilities (Hospital / PHC / CHC) Intent
    val hospitalKeywords = listOf(
      "hospital", "phc", "chc", "centre", "clinic", "health centre", "rims", "jnims", "sub-centre",
      "अस्पताल", "स्वास्थ्य केंद्र", "ꯍꯣꯁꯄꯤꯇꯥꯜ", "ꯁꯦꯟꯇꯔ", "clinic"
    )
    if (hospitalKeywords.any { q.contains(it) }) {
      return VoiceNavigationTarget.NearbyFacilities
    }

    // 6. Mother & Child Care Intent
    val mchKeywords = listOf(
      "mother", "child", "baby", "pregnant", "pregnancy", "anc", "vaccine", "vaccination", "immunization",
      "माँ", "बच्चा", "गर्भवती", "टीका", "ꯇꯤꯀꯥ", "ꯃꯃꯥ", "ꯑꯉꯥꯡ", "nau", "nu"
    )
    if (mchKeywords.any { q.contains(it) }) {
      return VoiceNavigationTarget.MotherChild
    }

    // 7. Government Health Schemes
    val schemeKeywords = listOf(
      "scheme", "pmjay", "cmht", "card", "ayushman", "insurance", "financial aid",
      "योजना", "आयुष्मान", "ꯁꯔꯀꯥꯔ", "ꯊꯧꯔꯥꯡ"
    )
    if (schemeKeywords.any { q.contains(it) }) {
      return VoiceNavigationTarget.HealthSchemes
    }

    // 8. Open-ended health question -> routes directly to MediBot
    return VoiceNavigationTarget.MediBot(rawInput)
  }
}

