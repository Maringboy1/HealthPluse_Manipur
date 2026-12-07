package com.example.hackathon

import com.example.hackathon.data.ai.BriefFactsCalculator
import com.example.hackathon.data.ai.BriefPeriod
import com.example.hackathon.data.model.DailyHealthLog
import com.example.hackathon.data.model.PatientProfile
import com.example.hackathon.data.safety.RedFlagRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RedFlagAndAdaptiveFlowTest {

  @Test
  fun testRedFlagRules_detectsChestPainWithBreathlessness() {
    val result = RedFlagRules.evaluate(
      narrative = "Patient reports chest flutter and shortness of breath when climbing stairs",
      symptoms = listOf("Chest Pain", "Breathlessness"),
      painSeverity = 6
    )
    assertTrue("Should trigger red flag", result.isRedFlag)
    assertTrue("Should have clinical explanation", result.clinicalExplanation != null)
    assertTrue("Should have 108 emergency action", result.emergencyAction?.contains("108") == true)
  }

  @Test
  fun testRedFlagRules_detectsConvulsionsAndHeavyBleeding() {
    val convulsionResult = RedFlagRules.evaluate(
      narrative = "Had a sudden convulsion fit this morning",
      symptoms = emptyList(),
      painSeverity = 4
    )
    assertTrue("Should trigger for convulsion", convulsionResult.isRedFlag)

    val bleedingResult = RedFlagRules.evaluate(
      narrative = "Noticed coughing blood in sink",
      symptoms = listOf("Cough"),
      painSeverity = 5
    )
    assertTrue("Should trigger for coughing blood", bleedingResult.isRedFlag)
  }

  @Test
  fun testRedFlagRules_doesNotTreatBenefitsAsSeizure() {
    val result = RedFlagRules.evaluate("What are the benefits of the CMHT health card?")
    assertFalse("Benefits must not trigger a convulsion red flag", result.isRedFlag)

    val seizure = RedFlagRules.evaluate("The patient had fits this morning")
    assertTrue("Fits must still trigger a convulsion red flag", seizure.isRedFlag)
  }

  @Test
  fun testRedFlagRules_doesNotTriageEducationalHealthQuestions() {
    val epilepsy = RedFlagRules.evaluate("What is epilepsy?")
    assertFalse("Definitions must reach the AI instead of opening an emergency alert", epilepsy.isRedFlag)

    val bleeding = RedFlagRules.evaluate("Tell me about heavy bleeding and when it needs care")
    assertFalse("Educational bleeding questions must not open an emergency alert", bleeding.isRedFlag)

    val activeSeizure = RedFlagRules.evaluate("I had a seizure this morning")
    assertTrue("A reported seizure must still trigger a red flag", activeSeizure.isRedFlag)
  }

  @Test
  fun testRedFlagRules_evaluatesAdaptiveQuestionAnswers() {
    val pregBleeding = RedFlagRules.evaluateAnswer("preg_bleeding", "yes", "yes")
    assertTrue("Obstetric bleeding must be red flag", pregBleeding.isRedFlag)

    val chestPressure = RedFlagRules.evaluateAnswer("chest_heavy", "yes", "yes")
    assertTrue("Heavy chest pressure must be red flag", chestPressure.isRedFlag)

    val normalAnswer = RedFlagRules.evaluateAnswer("cough_breathing", "no", "yes")
    assertFalse("Normal answer must not trigger red flag", normalAnswer.isRedFlag)
  }

  @Test
  fun testBriefFactsCalculator_computesTrendsAndFacts() {
    val patient = PatientProfile(
      uid = "test-patient-1",
      name = "Chaoba Devi",
      age = 28,
      gender = "Female",
      bloodGroup = "A+",
      allergies = "Penicillin"
    )

    val logs = listOf(
      DailyHealthLog(
        id = "L1",
        patientId = "test-patient-1",
        timestamp = System.currentTimeMillis() - 86400000L * 3,
        bodyRegion = "Chest & Heart",
        primarySymptoms = listOf("Palpitations"),
        painSeverity = 3
      ),
      DailyHealthLog(
        id = "L2",
        patientId = "test-patient-1",
        timestamp = System.currentTimeMillis() - 86400000L * 2,
        bodyRegion = "Chest & Heart",
        primarySymptoms = listOf("Palpitations", "Fatigue"),
        painSeverity = 4
      ),
      DailyHealthLog(
        id = "L3",
        patientId = "test-patient-1",
        timestamp = System.currentTimeMillis() - 86400000L,
        bodyRegion = "Chest & Heart",
        primarySymptoms = listOf("Palpitations"),
        painSeverity = 5
      )
    )

    val facts = BriefFactsCalculator.compute(
      patient = patient,
      allLogs = logs,
      period = BriefPeriod.LAST_7_DAYS,
      focusProblem = "Chest & Heart"
    )

    assertEquals("Should calculate 3 total entries", 3, facts.totalEntries)
    assertEquals("Peak pain should be 5", 5, facts.peakPainSeverity)
    assertEquals("Should identify Palpitations present on 3 days", 3, facts.symptomDayCounts["Palpitations"])
    assertEquals("Trend should be Worsening from 3 to 5", "Worsening", facts.severityTrend)

    val doctorNarrative = BriefFactsCalculator.generateDoctorNarrative(facts)
    assertTrue("Narrative must state patient name", doctorNarrative.contains("Chaoba Devi"))
    assertTrue("Narrative must state allergy contraindication", doctorNarrative.contains("Penicillin"))
  }
}

