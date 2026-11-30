package com.example.hackathon

import com.example.hackathon.data.voice.SpeechToTextPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeechToTextPolicyTest {

  @Test
  fun languageAloneNeverMakesATranscript() {
    assertFalse(SpeechToTextPolicy.isConfirmedDeviceTranscript("I feel fine", confirmedByUser = false, cameFromDeviceRecognizer = true))
    assertFalse(SpeechToTextPolicy.isConfirmedDeviceTranscript(null, confirmedByUser = true, cameFromDeviceRecognizer = true))
    assertFalse(SpeechToTextPolicy.isConfirmedDeviceTranscript("I feel fine", confirmedByUser = true, cameFromDeviceRecognizer = false))
    assertFalse(SpeechToTextPolicy.isConfirmedDeviceTranscript("   ", confirmedByUser = true, cameFromDeviceRecognizer = true))
  }

  @Test
  fun onlyConfirmedDeviceTextIsAStoredTranscript() {
    assertTrue(SpeechToTextPolicy.isConfirmedDeviceTranscript("I feel fine", confirmedByUser = true, cameFromDeviceRecognizer = true))
    assertEquals("I feel fine", SpeechToTextPolicy.confirmedTranscriptForNote("  I feel fine  ", true, true))
    assertEquals(null, SpeechToTextPolicy.confirmedTranscriptForNote("  I feel fine  ", false, true))
  }

  @Test
  fun unsupportedRecognizerLanguagesAreNotAssumed() {
    val deviceLanguages = listOf("en-US", "hi-IN")
    assertFalse(SpeechToTextPolicy.languageSupported(deviceLanguages, "mni"))
    assertFalse(SpeechToTextPolicy.languageSupported(deviceLanguages, "mrg"))
    assertTrue(SpeechToTextPolicy.languageSupported(deviceLanguages, "en-IN"))
    assertFalse(SpeechToTextPolicy.languageSupported(emptyList(), "en-IN"))
  }
}
