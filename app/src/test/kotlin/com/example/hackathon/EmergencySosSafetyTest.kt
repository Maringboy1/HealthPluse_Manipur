package com.example.hackathon

import com.example.hackathon.data.emergency.EmergencySosValidation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EmergencySosSafetyTest {

  @Test
  fun extractsAndNormalizesIndianMobileFromNameAndPhoneField() {
    assertEquals(
      "+919862012345",
      EmergencySosValidation.normalizeIndianPhone("Ningthoujam Shanti Devi (+91 98620 12345)")
    )
    assertEquals("+919862012345", EmergencySosValidation.normalizeIndianPhone("09862012345"))
  }

  @Test
  fun rejectsMissingMalformedAndAmbiguousPhoneNumbers() {
    assertNull(EmergencySosValidation.normalizeIndianPhone(null))
    assertNull(EmergencySosValidation.normalizeIndianPhone("Contact only"))
    assertNull(EmergencySosValidation.normalizeIndianPhone("9876543210 / 9862012345"))
    assertNull(EmergencySosValidation.normalizeIndianPhone("1234567890"))
  }

  @Test
  fun acceptsOnlyRecentNonFutureLocationFixes() {
    val now = 1_000_000L
    assertTrue(EmergencySosValidation.isRecentLocation(now - 5 * 60 * 1000L, now))
    assertFalse(EmergencySosValidation.isRecentLocation(now - 5 * 60 * 1000L - 1, now))
    assertFalse(EmergencySosValidation.isRecentLocation(now + 1, now))
    assertFalse(EmergencySosValidation.isRecentLocation(0L, now))
  }
}
