package com.example.hackathon

import com.example.hackathon.data.HealthDataManager
import com.example.hackathon.data.ai.AiTextCleaner
import com.example.hackathon.data.ai.MedicalAiService
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

class MedicalAiBotIntegrationTest {

  private val aiService = MedicalAiService()

  /**
   * Live AI calls are opt-in so the default JVM suite stays hermetic:
   *   ./gradlew test -Dhealthpulse.liveAiTest=true
   * or HEALTHPULSE_RUN_LIVE_AI_TEST=true ./gradlew test
   */
  private fun liveAiTestEnabled(): Boolean =
    System.getProperty("healthpulse.liveAiTest").equals("true", ignoreCase = true) ||
      System.getenv("HEALTHPULSE_RUN_LIVE_AI_TEST").equals("true", ignoreCase = true)

  @Test
  fun testPatientClinicalContext_doesNotInventPersonalDetails() {
    val context = HealthDataManager.buildActivePatientClinicalContext()

    assertTrue("Must state when medication data is unavailable", context.contains("Medication data has not been provided"))
    assertTrue("Must use a neutral location when not provided", context.contains("Not provided"))
    assertFalse("Must not seed a patient identity", context.contains("Chaoba Devi"))
    assertFalse("Must not seed a blood group", context.contains("A+"))
    assertFalse("Must not seed an allergy", context.contains("Penicillin"))
    assertFalse("Must not seed a facility location", context.contains("Manipur"))
    assertFalse("Must not seed vitals", context.contains("126/84"))
    assertFalse("Must not seed medication names", context.contains("Amlodipine") || context.contains("Paracetamol"))
  }

  @Test
  fun testInitialBotGreeting_isConciseAndAddressesPatient() {
    val greeting = HealthDataManager.buildInitialBotGreeting()
    val options = HealthDataManager.getInitialActionButtons()

    assertTrue("Greeting must identify as HealthPulse Manipur AI Bot", greeting.contains("HealthPulse Manipur AI Bot"))
    assertFalse("Greeting must not use a seeded patient name", greeting.contains("Chaoba Devi"))
    assertTrue("Greeting must be short sentences", greeting.length < 250)

    assertTrue("Initial buttons must not be empty", options.isNotEmpty())
    assertTrue("Should offer a symptom-related option", options.any { it.contains("symptom", ignoreCase = true) })
    assertTrue("Should offer care-team sharing", options.any { it.contains("share", ignoreCase = true) })
  }

  @Test
  fun testSuggestedActions_generatesRelevantChoicesForTopics() {
    val headacheActions = aiService.generateSuggestedActions("I have a throbbing headache and feel dizzy")
    assertTrue("Should have headache severity buttons", headacheActions.any { it.contains("Mild") || it.contains("Severe") })
    assertFalse("Should not suggest a medicine without patient medication data", headacheActions.any { it.contains("Paracetamol") })

    val bpActions = aiService.generateSuggestedActions("My blood pressure reading is 126/84")
    assertTrue("Should offer a generic blood-pressure action", bpActions.any { it.contains("blood-pressure", ignoreCase = true) })
    assertFalse("Should not assume a specific reading", bpActions.any { it.contains("126/84") })
    assertFalse("Should not suggest a medicine without patient medication data", bpActions.any { it.contains("Amlodipine") })

    val medicineActions = aiService.generateSuggestedActions("What medicines am I taking today?")
    assertTrue("Should mention dose timing", medicineActions.any { it.contains("timing", ignoreCase = true) || it.contains("schedule", ignoreCase = true) })
    assertTrue("Should mention allergy warning", medicineActions.any { it.contains("allergy", ignoreCase = true) })
  }

  @Test
  fun testAiTextCleaner_producesPlainFriendlyAnswer() {
    val raw = "### CMHT Cover\n**Benefits**\n- Free consultation\n1. Carry your card\n---\n| Service | Cost |\n|---|---|\n| Consult | Free |"
    val cleaned = AiTextCleaner.clean(raw)
    val (header, body) = AiTextCleaner.splitHeader(cleaned)

    assertEquals("CMHT Cover", header)
    assertFalse("No markdown bold", cleaned.contains("**"))
    assertFalse("No markdown headers", cleaned.contains("#"))
    assertFalse("No horizontal rules", cleaned.contains("---"))
    assertFalse("No markdown tables", cleaned.contains("|"))
    assertTrue("Dash bullets become dots", body.contains("• Free consultation"))
    assertTrue("Numbered lists become dots", body.contains("• Carry your card"))
    assertTrue("Table rows become dot points", body.contains("• Consult • Free"))
  }

  @Test
  fun testRedFlagSafety_interceptsEmergencyBeforeAi() = runBlocking {
    val emergencyQuery = "I have sudden crushing chest pain radiating to left shoulder and cannot breathe"
    val answer = aiService.answerMedicalQuestion(emergencyQuery)

    assertTrue("Must return Critical Red Flag alert", answer.text.contains("CRITICAL RED-FLAG"))
    assertTrue("Must instruct 108 Emergency", answer.text.contains("108"))
    assertTrue("Must provide 108 action button", answer.suggestedActions.any { it.contains("108") })
  }

  @Test
  fun testClinicalEngine_failsClosedWithoutAuthenticatedLiveAi() = runBlocking {
    assumeTrue(
      "Fail-closed test is skipped in the live-AI run",
      !liveAiTestEnabled()
    )
    val answer = aiService.answerMedicalQuestion("How can I relieve my tension headache?")

    assertTrue(
      "Must not invent a live answer when signed out",
      answer.text.contains("Live AI guidance is unavailable", ignoreCase = true)
    )
    assertTrue("Must state that it is not medical advice", answer.text.contains("not medical advice", ignoreCase = true))
    assertTrue("Must offer safe next actions", answer.suggestedActions.isNotEmpty())
  }

  @Test
  fun testLiveAiCall_answersMedicalQuestion() = runBlocking {
    assumeTrue(
      "Live AI test is opt-in: set -Dhealthpulse.liveAiTest=true or HEALTHPULSE_RUN_LIVE_AI_TEST=true",
      liveAiTestEnabled()
    )
    val answer = aiService.answerMedicalQuestion("Why do I have palpitations after stairs?")
    println(">>> LIVE AI ANSWER: ${answer.text.take(150)}...")
    assertTrue("Should return non-empty answer", answer.text.isNotBlank())
    assertTrue("Should generate suggested actions", answer.suggestedActions.isNotEmpty())
  }

  @Test
  fun testFacilityOperatingInfo_24x7HospitalIsOpen() {
    val rimsHospital = com.example.hackathon.data.model.HealthcareFacility(
      id = "FAC-01",
      name = "RIMS Hospital",
      type = "Tertiary Medical College",
      district = "Imphal West",
      address = "Lamphelpat",
      phoneNumber = "0385-2414629",
      ambulanceNumber = "108",
      distanceKm = "3.8 km",
      ashaWorker = "Ningthoujam Shanti Devi",
      ashaPhone = "9862012345",
      latitude = 24.8197,
      longitude = 93.9189,
      services = listOf("Emergency"),
      is24x7 = true,
      verified = true,
      bedCapacity = 1074
    )
    val opInfo = rimsHospital.getOperatingInfo()
    assertTrue("24/7 Hospital must be open", opInfo.isOpen)
    assertEquals("OPEN 24/7", opInfo.label)
    assertTrue("Detail must indicate 24 hours", opInfo.detail.contains("24 Hours"))
  }

  @Test
  fun testLiveLocationDistanceCalculation_producesValidDistance() {
    val formattedDist = com.example.hackathon.data.emergency.LiveLocationManager.getFormattedDistanceTo(
      24.8197,
      93.9189
    )
    assertTrue("Distance must not be blank", formattedDist.isNotBlank())
    assertTrue("Distance must end with km or m", formattedDist.endsWith("km") || formattedDist.endsWith("m"))
  }
}
