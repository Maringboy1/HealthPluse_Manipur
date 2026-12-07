package com.example.hackathon

import com.example.hackathon.data.HealthDataManager
import com.example.hackathon.data.CareConnectionManager
import com.example.hackathon.data.model.PatientProfile
import com.example.hackathon.data.model.SharedCase
import com.example.hackathon.ui.asha.VillagePatient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AshaAndPatientProfileTest {

  @Test
  fun testPatientProfile_photoUriUpdate() {
    val initialProfile = HealthDataManager.patientProfile.value
    assertNotNull("Patient profile must be initialized", initialProfile)

    val samplePhotoUri = "file:///data/user/0/com.example.hackathon/files/profiles/selfie_12345.jpg"
    HealthDataManager.updatePatientPhoto(samplePhotoUri)

    val updatedProfile = HealthDataManager.patientProfile.value
    assertEquals("Photo URI must be updated in HealthDataManager", samplePhotoUri, updatedProfile.photoUri)
  }

  @Test
  fun testSharedCase_carriesPatientPhotoUri() {
    val samplePhotoUri = "file:///data/user/0/com.example.hackathon/files/profiles/selfie_chaoba.jpg"
    val sharedCase = SharedCase(
      id = "SC-TEST-99",
      patientId = "pat-chaoba-101",
      patientName = "Chaoba Devi",
      patientAge = 28,
      patientGender = "Female",
      patientVillage = "Phayeng",
      patientPhotoUri = samplePhotoUri,
      doctorId = "dr-thokchom",
      doctorName = "Dr. Thokchom Ibohal Singh, MD",
      doctorSpecialty = "Cardiology",
      riskLevel = "CRITICAL_RED",
      chiefComplaint = "Palpitations and headache"
    )

    assertEquals("SharedCase must include patientPhotoUri", samplePhotoUri, sharedCase.patientPhotoUri)
    assertEquals("SharedCase risk level matches", "CRITICAL_RED", sharedCase.riskLevel)
  }

  @Test
  fun healthSummaryDoesNotInventCheckInOrCareTeamData() {
    val patient = PatientProfile(
      uid = "patient-uid",
      name = "Test Patient",
      age = 0,
      gender = "Not specified",
      bloodGroup = "Not specified",
      allergies = "None"
    )

    val summary = CareConnectionManager.buildCareSummary(patient, emptyList())

    assertEquals("UNASSESSED", CareConnectionManager.determineRiskLevel(emptyList()))
    assertTrue(summary.contains("No check-ins recorded"))
    assertTrue(summary.contains("Care team: Not selected"))
    assertTrue(!summary.contains("Chaoba Devi"))
    assertTrue(!summary.contains("Dr. Thokchom"))
  }

  @Test
  fun testVillagePatient_pregnancyAndReminderTracking() {
    val pregnantPatient = VillagePatient(
      id = "VIL-01",
      name = "Chaoba Devi",
      age = 28,
      gender = "Female",
      householdId = "HH-084",
      category = "Antenatal (ANC)",
      phone = "+91 98620 12345",
      pregnancyStage = "3rd Trimester (28 wks)",
      eddDate = "14 Feb 2027",
      overdueTask = "ANC Visit 2 & Tetanus Booster Due",
      isHighRisk = true,
      highRiskReason = "Gestational Hypertension (BP 142/92)",
      pendingReminder = "Take morning Amlodipine 5mg & attend Sub-Centre ANC checkup"
    )

    assertTrue("Maternal patient should be flagged as high risk", pregnantPatient.isHighRisk)
    assertEquals("Trimester matches", "3rd Trimester (28 wks)", pregnantPatient.pregnancyStage)
    assertEquals("EDD matches", "14 Feb 2027", pregnantPatient.eddDate)
    assertNotNull("Pending reminder exists", pregnantPatient.pendingReminder)
  }
}
