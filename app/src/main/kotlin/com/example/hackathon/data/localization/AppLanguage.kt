package com.example.hackathon.data.localization

import com.example.hackathon.R

enum class MeiteiScript(val label: String) {
  MEETEI_MAYEK("ꯃꯤꯇꯩ ꯃꯌꯦꯛ (Meetei Mayek)")
}

enum class AppLanguage(
  val code: String, // Valid BCP-47 / ISO 639-3 code
  val displayName: String,
  val nativeName: String,
  val regionInfo: String,
  val sampleAudioResId: Int,
  val ttsLocaleTag: String?,
  val isFutureSupportOnly: Boolean = false
) {
  ENGLISH(
    code = "en",
    displayName = "English",
    nativeName = "English",
    regionInfo = "Universal Language",
    sampleAudioResId = R.raw.welcome_en,
    ttsLocaleTag = "en_IN"
  ),
  HINDI(
    code = "hi",
    displayName = "Hindi",
    nativeName = "हिन्दी",
    regionInfo = "राष्ट्रव्यापी उपयोग",
    sampleAudioResId = R.raw.welcome_hi,
    ttsLocaleTag = "hi_IN"
  ),
  MEITEI(
    code = "mni",
    displayName = "Manipuri",
    nativeName = "ꯃꯤꯇꯩꯂꯣꯟ",
    regionInfo = "A state language or regional language spoken in Manipur",
    sampleAudioResId = R.raw.welcome_mni,
    ttsLocaleTag = null // Android TTS lacks native mni voice; uses bundled audio
  ),
  MARING(
    code = "mrg", // ISO 639-3: mrg (Maring Naga)
    displayName = "Maring",
    nativeName = "Maring",
    regionInfo = "A local language spoken in Manipur",
    sampleAudioResId = R.raw.welcome_en,
    ttsLocaleTag = "en_IN",
    isFutureSupportOnly = true
  )
}
