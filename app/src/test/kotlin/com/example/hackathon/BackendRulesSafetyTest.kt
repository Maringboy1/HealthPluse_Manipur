package com.example.hackathon

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Text-level guards for the backend rules that the app's honest flows depend on. */
class BackendRulesSafetyTest {
  private fun rulesFile(name: String): File {
    val moduleDir = File(System.getProperty("user.dir", "."))
    val candidates = listOf(
      File(name),
      File("..", name),
      moduleDir.resolve(name),
      moduleDir.parentFile?.resolve(name)
    ).filterNotNull()
    return candidates.firstOrNull { it.isFile }
      ?: error("Could not find $name from ${moduleDir.absolutePath}")
  }

  private val storageRules by lazy { rulesFile("storage.rules").readText() }
  private val firestoreRules by lazy { rulesFile("firestore.rules").readText() }

  @Test
  fun voiceFirstNotesHaveAnOwnerScopedStorageRule() {
    assertTrue(storageRules.contains("match /voice-checkin-audio/{patientUid}/{noteId}/{fileName}"))
    assertTrue(storageRules.contains("request.auth.uid == patientUid"))
    assertTrue(storageRules.contains("validVoiceUpload()"))
    assertTrue(storageRules.contains("audio/.*"))
  }

  @Test
  fun sharedCaseVoiceRepliesHaveANarrowStorageRule() {
    assertTrue(storageRules.contains("match /shared-case-audio/{patientUid}/{caseId}/{kind}/{fileName}"))
    assertTrue(storageRules.contains("kind == 'prescription'"))
    assertTrue(storageRules.contains("caseDoctorApproved(caseId)"))
    assertTrue(storageRules.contains("caseAshaApproved(caseId)"))
  }

  @Test
  fun firestoreAcceptsVoiceOnlyRepliesWithoutClaimingReceipts() {
    assertTrue(firestoreRules.contains("function validSharedCaseReply(data)"))
    assertTrue(firestoreRules.contains("providerVoiceReplyUrl"))
    assertTrue(firestoreRules.contains("providerVoiceReplyDurationSec"))
    assertFalse(firestoreRules.contains("read receipt", ignoreCase = true))
  }

  @Test
  fun appointmentWritesRemainDeniedUntilABackendIsDesigned() {
    val appointmentBlock = firestoreRules.substringAfter("match /appointments/{appointmentId}")
      .substringBefore("match /{document=**}")
    assertTrue(appointmentBlock.contains("allow create, update, delete: if false;"))
  }

  @Test
  fun noHardCodedDeliveryCountsRemain() {
    assertFalse(firestoreRules.contains("deliveredDeviceCount = 25"))
    assertFalse(storageRules.contains("deliveredDeviceCount = 25"))
  }
}
