package com.example.hackathon

import com.example.hackathon.data.alerts.AudioPlaybackType
import com.example.hackathon.data.alerts.CommunityAlertsManager
import com.example.hackathon.data.model.AlertType
import com.example.hackathon.data.model.AlertStatus
import com.example.hackathon.data.model.CommunityAlert
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CommunityAlertsTest {

  @Test
  fun testOutbreakAlert_blockedUntilApproved() {
    val alert = CommunityAlertsManager.createAlert(
      type = AlertType.OUTBREAK_WARNING,
      title = "Dengue Fever Outbreak Alert",
      messageText = "Cases of high fever with thrombocytopenia observed in Ward 3.",
      district = "Imphal West",
      villageOrWard = "Phayeng Ward 3",
      place = "Phayeng Village",
      eventDate = "Immediate",
      eventTime = "Active Advisory",
      service = "Epidemic Vector Surveillance"
    )

    // Verify outbreak alert is blocked in PENDING_APPROVAL
    assertEquals("Outbreak alert must be PENDING_APPROVAL on creation", AlertStatus.PENDING_APPROVAL, alert.status)
    assertFalse("Outbreak alert must not be actionable before doctor approval", alert.isActionable())

    // Approve the alert by health officer
    CommunityAlertsManager.approveOutbreakAlert(
      alertId = alert.id,
      doctorId = "dr-khuman-102",
      doctorName = "Dr. Khuman, Chief Medical Officer"
    )

    val updatedAlert = CommunityAlertsManager.alerts.value.first { it.id == alert.id }
    assertEquals("Status must transition to PUBLISHED after approval", AlertStatus.PUBLISHED, updatedAlert.status)
    assertTrue("Approved alert must now be actionable", updatedAlert.isActionable())
    assertEquals("Must store approving doctor ID", "dr-khuman-102", updatedAlert.approvedByDoctorId)
  }

  @Test
  fun testHealthCampAlert_publishedImmediately() {
    val campAlert = CommunityAlertsManager.createAlert(
      type = AlertType.HEALTH_CAMP,
      title = "General Health & Eye Checkup Camp",
      messageText = "Free eye screening and spectacles distribution.",
      district = "Bishnupur",
      villageOrWard = "Moirang Ward 2",
      place = "Moirang CHC",
      eventDate = "Sunday",
      eventTime = "09:00 AM - 04:00 PM",
      service = "Ophthalmology"
    )

    assertEquals("Health camp alerts must be published immediately", AlertStatus.PUBLISHED, campAlert.status)
    assertTrue("Health camp alert must be actionable", campAlert.isActionable())
  }

  @Test
  fun testAudioPlaybackFallbackOrder() {
    val baseAlert = CommunityAlert(
      id = "test-alert",
      type = AlertType.HEALTH_CAMP,
      title = "Camp",
      messageText = "Message",
      district = "Ukhrul",
      villageOrWard = "Hunphun",
      place = "CHC",
      eventDate = "Tomorrow",
      eventTime = "10 AM",
      service = "Dental"
    )

    // 1. ASHA recording priority
    val withVoice = baseAlert.copy(audioFilePath = "/data/user/0/app/files/voice.aac")
    val res1 = CommunityAlertsManager.resolveAudioPlayback(withVoice, "en")
    assertEquals(AudioPlaybackType.ASHA_VOICE_RECORDING, res1.type)

    // 2. Template clip priority when no ASHA recording
    val withTemplate = baseAlert.copy(audioFilePath = null, audioTemplateId = "tmpl_immunization_meitei")
    val res2 = CommunityAlertsManager.resolveAudioPlayback(withTemplate, "mni")
    assertEquals(AudioPlaybackType.RECORDED_TEMPLATE_CLIP, res2.type)

    // 3. System TTS for English & Hindi when no audio clip exists
    val textOnlyEn = baseAlert.copy(audioFilePath = null, audioTemplateId = null)
    val res3En = CommunityAlertsManager.resolveAudioPlayback(textOnlyEn, "en")
    val res3Hi = CommunityAlertsManager.resolveAudioPlayback(textOnlyEn, "hi")
    assertEquals(AudioPlaybackType.SYSTEM_TTS, res3En.type)
    assertEquals(AudioPlaybackType.SYSTEM_TTS, res3Hi.type)

    // 4. Meitei and Maring: Text-only (no fake/synthetic audio)
    val res4Mni = CommunityAlertsManager.resolveAudioPlayback(textOnlyEn, "mni")
    val res4Mrg = CommunityAlertsManager.resolveAudioPlayback(textOnlyEn, "mrg")
    assertEquals(AudioPlaybackType.TEXT_ONLY_NO_AUDIO, res4Mni.type)
    assertEquals(AudioPlaybackType.TEXT_ONLY_NO_AUDIO, res4Mrg.type)
  }

  @Test
  fun testAlertExpiry() {
    val pastTime = System.currentTimeMillis() - 10000L
    val expiredAlert = CommunityAlert(
      id = "exp-01",
      type = AlertType.GENERAL_NOTICE,
      title = "Past Event",
      messageText = "Old notice",
      district = "Thoubal",
      villageOrWard = "Thoubal Bazar",
      place = "PHC",
      eventDate = "Yesterday",
      eventTime = "10 AM",
      service = "General",
      validUntil = pastTime
    )

    assertTrue("Alert must be expired", expiredAlert.isExpired())
    assertFalse("Expired alert must not be actionable", expiredAlert.isActionable())
  }

  @Test
  fun testFallbackSms_containsZeroPii() {
    val alert = CommunityAlert(
      id = "sms-01",
      type = AlertType.VACCINATION_DAY,
      title = "Pulse Polio Sunday",
      messageText = "Immunization for children under 5",
      district = "Kakching",
      villageOrWard = "Waikhong",
      place = "Sub-Centre",
      eventDate = "Sunday",
      eventTime = "09:00 AM",
      service = "Polio Immunization"
    )

    val sms = CommunityAlertsManager.buildFallbackSms(alert)

    // Must contain event info
    assertTrue(sms.contains("Pulse Polio Sunday"))
    assertTrue(sms.contains("Kakching/Waikhong"))
    assertTrue(sms.contains("Sub-Centre"))

    // Must not contain any personal names or case details
    assertFalse("SMS must not contain patient names", sms.contains("Chaoba") || sms.contains("Patient"))
    assertFalse("SMS must not contain health card IDs", sms.contains("CMHT") || sms.contains("PMJAY"))

    assertFalse("Must not imply a demo phone number is configured", sms.contains("[DEMO NUMBER]"))
  }

  @Test
  fun testRemoteDeletion_removesCachedNoticeAfterSync() {
    val alert = CommunityAlertsManager.createAlert(
      type = AlertType.GENERAL_NOTICE,
      title = "Sync deletion test",
      messageText = "Checks that a Firestore delete reaches the local cache.",
      district = "Imphal West",
      villageOrWard = "Test Ward",
      place = "Test Hall",
      eventDate = "2026-11-20",
      eventTime = "10:00",
      service = "District health notice"
    )

    CommunityAlertsManager.mergeRemoteAlerts(emptyList())
    assertTrue("A locally queued notice must survive until it is published", CommunityAlertsManager.alerts.value.any { it.id == alert.id })

    CommunityAlertsManager.markRemoteSynced(alert.id)
    CommunityAlertsManager.mergeRemoteAlerts(emptyList())
    assertFalse("A notice removed from Firestore must be removed locally", CommunityAlertsManager.alerts.value.any { it.id == alert.id })
  }

  @Test
  fun testAdminNoticeWaitsForExplicitPublishResult() {
    var publishCalls = 0
    CommunityAlertsManager.setPublisher { publishCalls++ }
    val alert = CommunityAlertsManager.createAlert(
      type = AlertType.GENERAL_NOTICE,
      title = "Admin controlled publish",
      messageText = "Checks that admin posting does not fire the legacy publisher.",
      district = "Imphal West",
      villageOrWard = "Test Ward",
      place = "Test Hall",
      eventDate = "2026-11-20",
      eventTime = "10:00",
      service = "District health notice",
      createdByUid = "admin-uid",
      createdByRole = "ADMIN",
      createdByAdminId = "admin-uid",
      publishImmediately = false
    )

    assertEquals("Admin notice must not use the fire-and-forget publisher", 0, publishCalls)
    assertEquals("Admin notice must record the real creator", "admin-uid", alert.createdByUid)
    assertTrue("Admin notice must remain retryable", CommunityAlertsManager.pendingNoticeAlerts().any { it.id == alert.id })

    CommunityAlertsManager.markRemoteSynced(alert.id)
    assertFalse("Successful publish must clear retry state", CommunityAlertsManager.pendingNoticeAlerts().any { it.id == alert.id })
    CommunityAlertsManager.setPublisher(null)
  }
}
