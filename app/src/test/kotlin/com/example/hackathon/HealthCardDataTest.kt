package com.example.hackathon

import com.example.hackathon.data.model.HealthCardData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HealthCardDataTest {

  private fun sampleCard() = HealthCardData(
    patientId = "uid-123456789",
    name = "Chaoba Devi",
    age = 34,
    gender = "Female",
    bloodGroup = "O+",
    allergies = "Penicillin",
    emergencyContact = "+91 98620 12345",
    medicines = listOf("Amlodipine 5mg", "IFA tablet"),
    bp = "140/90",
    pulse = "88 bpm",
    vitalsNote = "BP taken after rest",
    vitalsAt = 1_733_480_000_000L,
    issuedAt = 1_733_500_000_000L,
    nonce = "abc123"
  )

  @Test
  fun payloadRoundTripKeepsEmergencyFields() {
    val decoded = HealthCardData.fromPayload(sampleCard().toPayload())
    requireNotNull(decoded)

    assertEquals("uid-123456789", decoded.patientId)
    assertEquals("Chaoba Devi", decoded.name)
    assertEquals(34, decoded.age)
    assertEquals("O+", decoded.bloodGroup)
    assertEquals("Penicillin", decoded.allergies)
    assertEquals("+91 98620 12345", decoded.emergencyContact)
    assertEquals(listOf("Amlodipine 5mg", "IFA tablet"), decoded.medicines)
    assertEquals("140/90", decoded.bp)
    assertEquals("88 bpm", decoded.pulse)
    assertEquals("abc123", decoded.nonce)
  }

  @Test
  fun payloadStaysSmallEnoughToScan() {
    val payload = sampleCard().toPayload()
    assertTrue("payload should stay compact but was ${payload.length} chars", payload.length < 700)
  }

  @Test
  fun medicinesAreCappedAtFive() {
    val card = sampleCard().copy(
      medicines = (1..9).map { "Medicine number $it 10mg" }
    )
    val decoded = HealthCardData.fromPayload(card.toPayload())
    requireNotNull(decoded)
    assertEquals(5, decoded.medicines.size)
  }

  @Test
  fun unknownPayloadIsRejected() {
    assertNull(HealthCardData.fromPayload("not a health card"))
    assertNull(HealthCardData.fromPayload("""{"ver":99,"id":"x","n":"y"}"""))
    assertNull(HealthCardData.fromPayload("{}"))
  }

  @Test
  fun emptyCardIsaNotACard() {
    assertTrue(!HealthCardData().hasAnyContent)
  }
}
