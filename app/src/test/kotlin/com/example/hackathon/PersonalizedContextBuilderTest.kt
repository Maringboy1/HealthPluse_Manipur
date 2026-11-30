package com.example.hackathon

import com.example.hackathon.data.ai.PersonalizedContextBuilder
import com.example.hackathon.data.ai.clinicalPromptContext
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure JVM checks for the explicit, non-identifying AI personalization path.
 * No Android classes, Firebase, or network are used here.
 */
class PersonalizedContextBuilderTest {

  private val excludedIdentifiers = listOf(
    "Asha Devi",
    "9876543210",
    "Phayeng",
    "CMHT-MN-2024-9842",
    "12 MG Road",
    "PAT-000123",
    "SECRET-ID-XYZ",
    "asha.devi@example.com"
  )

  private fun assertNoIdentifiers(context: String) {
    excludedIdentifiers.forEach { identifier ->
      assertFalse(
        "Non-identifying context must not contain '$identifier'",
        context.contains(identifier, ignoreCase = true)
      )
    }
  }

  @Test
  fun build_keepsOnlyBroadFactsEvenWhenIdentifiersAreEmbeddedInSources() {
    val context = PersonalizedContextBuilder.build(
      bloodGroup = "A+ (Asha Devi, 9876543210, CMHT-MN-2024-9842, 12 MG Road, UID PAT-000123, SECRET-ID-XYZ)",
      conditionLabels = listOf(
        "Hypertension noted for Asha Devi of Phayeng, SECRET-ID-XYZ",
        "Diabetes; patient UID PAT-000123"
      ),
      allergies = "Penicillin allergy - asha.devi@example.com, village Phayeng, card CMHT-MN-2024-9842"
    )

    assertNoIdentifiers(context)
    assertFalse("A blood group string with identifiers must be discarded", context.contains("Blood group:"))
    assertEquals("A canonical blood group is allowed", "Blood group: A+", PersonalizedContextBuilder.build(bloodGroup = "A+"))
    assertTrue("Broad condition label is allowed", context.contains("High blood pressure"))
    assertTrue("Second broad condition label is allowed", context.contains("Diabetes"))
    assertTrue("Broad allergy category is allowed", context.contains("Penicillin-type antibiotics"))
  }

  @Test
  fun build_discardsUnrecognizedSourcesInsteadOfEchoingFreeText() {
    val context = PersonalizedContextBuilder.build(
      bloodGroup = "Not provided / A+ for Asha Devi",
      conditionLabels = listOf("SECRET-ID-XYZ lives at 12 MG Road", "patient notes: 9876543210"),
      allergies = "Asha Devi from Phayeng, UID PAT-000123"
    )

    assertNoIdentifiers(context)
    assertEquals("", context)
  }

  @Test
  fun build_isEmptyWithoutOptInData() {
    assertEquals("", PersonalizedContextBuilder.build())
    assertEquals("", PersonalizedContextBuilder.build(bloodGroup = "  ", allergies = "None"))
  }

  @Test
  fun promptContext_includesPersonalizedContextOnlyWhenNonBlank() {
    val base = "ANONYMIZED CLINICAL DEMOGRAPHICS:\nAge Band: Adult"

    assertEquals(base, clinicalPromptContext(base, null))
    assertEquals(base, clinicalPromptContext(base, ""))
    assertEquals(base, clinicalPromptContext(base, "   \n  "))

    val withOptIn = clinicalPromptContext(base, "Blood group: A+; Allergies: Penicillin-type antibiotics")
    assertTrue("Baseline context must remain", withOptIn.contains(base))
    assertTrue("Opt-in context must be marked as optional", withOptIn.contains("OPTIONAL NON-IDENTIFYING"))
    assertTrue("Opt-in context must contain broad facts", withOptIn.contains("Blood group: A+"))
    assertNoIdentifiers(withOptIn)
  }
}
