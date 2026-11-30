package com.example.hackathon

import com.example.hackathon.util.formatFeelings
import com.example.hackathon.util.hasUrgentFeeling
import com.example.hackathon.util.parseFeelings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FeelingOptionsTest {

  @Test
  fun formatFeelings_ordersCanonicalLabelsFirst() {
    val formatted = formatFeelings(setOf("Fever", "Severe", "Fair", "Cough"))
    assertEquals("Fair, Severe, Cough, Fever", formatted)
  }

  @Test
  fun parseFeelings_stripsLegacyEmojiPrefixes() {
    assertEquals(setOf("Fair", "Unwell"), parseFeelings("\uD83D\uDE10 Fair, \uD83D\uDE37 Unwell"))
  }

  @Test
  fun hasUrgentFeeling_detectsAnyUrgentSelection() {
    assertTrue(hasUrgentFeeling("Fair, Unwell"))
    assertTrue(hasUrgentFeeling("Severe Pain"))
    assertFalse(hasUrgentFeeling("Great, Okay"))
  }
}
