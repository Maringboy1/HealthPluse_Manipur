package com.example.hackathon.data.voice

/**
 * Pure-JVM policy for device speech-to-text notes.
 *
 * A transcript is never attached to a patient note just because the device language is
 * English or Hindi. It is only a transcript when it actually came from the device
 * recognizer AND the patient explicitly confirmed the candidate text.
 */
object SpeechToTextPolicy {

  /**
   * True only for a non-blank candidate that came from the device recognizer and was
   * explicitly accepted by the user. Language alone is never enough.
   */
  fun isConfirmedDeviceTranscript(
    candidate: String?,
    confirmedByUser: Boolean,
    cameFromDeviceRecognizer: Boolean
  ): Boolean {
    return confirmedByUser && cameFromDeviceRecognizer && !candidate.isNullOrBlank()
  }

  /**
   * Returns the text that may be stored as a confirmed transcript, or null when the
   * candidate must not be treated as a transcript.
   */
  fun confirmedTranscriptForNote(
    candidate: String?,
    confirmedByUser: Boolean,
    cameFromDeviceRecognizer: Boolean
  ): String? = candidate
    ?.takeIf { isConfirmedDeviceTranscript(it, confirmedByUser, cameFromDeviceRecognizer) }
    ?.trim()

  /**
   * Checks a requested BCP-47/ISO language tag against the recognizer's advertised
   * language tags. An empty device list means "unavailable", never "assume supported".
   */
  fun languageSupported(supportedTags: Collection<String>, requestedTag: String): Boolean {
    val requested = requestedTag.trim().substringBefore('-').substringBefore('_').lowercase()
    if (requested.isEmpty()) return false
    return supportedTags.any { tag ->
      val supported = tag.trim().substringBefore('-').substringBefore('_').lowercase()
      supported.isNotEmpty() && supported == requested
    }
  }
}
