package com.example.hackathon

import com.example.hackathon.data.HealthDataManager
import com.example.hackathon.data.ai.PrivacySanitizer
import com.example.hackathon.data.model.FamilyMember
import com.example.hackathon.data.model.PatientProfile
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrivacyAnonymizerTest {

  @Test
  fun testAnonymizedClinicalContext_stripsAllIdentifiers() {
    val anonymized = HealthDataManager.buildAnonymizedClinicalContext()
    val patient = HealthDataManager.patientProfile.value
    val activeMember = HealthDataManager.activeFamilyMember.value

    // Verify patient identity is NOT exposed
    assertFalse("Must not expose patient name", patient.name.isNotBlank() && anonymized.contains(patient.name))
    assertFalse("Must not expose active member name", activeMember.name.isNotBlank() && anonymized.contains(activeMember.name))
    assertFalse("Must not expose hardcoded mock name Chaoba", anonymized.contains("Chaoba"))
    assertFalse("Must not expose patient email", patient.email.isNotBlank() && anonymized.contains(patient.email))
    assertFalse("Must not expose emergency contact", patient.emergencyContact.isNotBlank() && anonymized.contains(patient.emergencyContact))
    assertFalse("Must not expose emergency contact phone", anonymized.contains("98620"))
    assertFalse("Must not expose insurance/card details", patient.insurance.isNotBlank() && anonymized.contains(patient.insurance))
    assertFalse("Must not expose card ID", anonymized.contains("882194"))
    assertFalse("Must not expose village name", anonymized.contains("Phayeng"))

    // Verify clinical demographic facts ARE present
    assertTrue("Must include Age Band", anonymized.contains("Age Band:"))
    assertTrue("Must include a biological sex field", anonymized.contains("Biological Sex:"))
    assertTrue("Must include General Allergy Class", anonymized.contains("General Allergy Class:"))
    assertTrue("Must include Symptom Duration", anonymized.contains("Symptom Duration:"))
    assertTrue("Must include Peak Pain Severity", anonymized.contains("Peak Pain Severity:"))
  }

  @Test
  fun testPrivacySanitizer_stripsNamesPhonesAndCards() {
    val oldProfile = HealthDataManager.patientProfile.value
    val oldMember = HealthDataManager.activeFamilyMember.value
    try {
      HealthDataManager.updatePatientProfile(
        PatientProfile(
          name = "Asha Example",
          phone = "9876543210",
          village = "Example Village",
          district = "Example District",
          insurance = "CMHT-MN-2024-9842"
        )
      )
      HealthDataManager.setActiveFamilyMember(
        FamilyMember("test", "Asha Example", "Self", 30, "Not specified", "", "", "A")
      )
      val rawPrompt = "My name is Asha Example, phone 9876543210 from Example Village, card CMHT-MN-2024-9842. I have fever."
      val sanitized = PrivacySanitizer.sanitize(rawPrompt)

      assertFalse("Sanitized text must not contain patient name", sanitized.contains("Asha Example"))
      assertFalse("Sanitized text must not contain raw phone number", sanitized.contains("9876543210"))
      assertFalse("Sanitized text must not contain village name", sanitized.contains("Example Village"))
      assertFalse("Sanitized text must not contain health card ID", sanitized.contains("CMHT-MN-2024-9842"))

      assertTrue("Must contain [PATIENT] token", sanitized.contains("[PATIENT]"))
      assertTrue("Must contain [PHONE] token", sanitized.contains("[PHONE]"))
      assertTrue("Must contain [VILLAGE] token", sanitized.contains("[VILLAGE]"))
      assertTrue("Must contain [HEALTH_CARD] token", sanitized.contains("[HEALTH_CARD]"))
      assertTrue("Must retain clinical symptom", sanitized.contains("fever"))
    } finally {
      HealthDataManager.updatePatientProfile(oldProfile)
      HealthDataManager.setActiveFamilyMember(oldMember)
    }
  }
}
