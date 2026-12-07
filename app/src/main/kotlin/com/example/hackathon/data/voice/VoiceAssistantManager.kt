package com.example.hackathon.data.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.example.hackathon.R
import com.example.hackathon.data.localization.LocaleManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

object VoiceAssistantManager {
  private val _isListening = MutableStateFlow(false)
  val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

  private val _isPrompting = MutableStateFlow(false)
  val isPrompting: StateFlow<Boolean> = _isPrompting.asStateFlow()

  private val _lastTranscript = MutableStateFlow("")
  val lastTranscript: StateFlow<String> = _lastTranscript.asStateFlow()

  private val _targetRoute = MutableStateFlow<VoiceNavigationTarget?>(null)
  val targetRoute: StateFlow<VoiceNavigationTarget?> = _targetRoute.asStateFlow()

  private var speechRecognizer: SpeechRecognizer? = null
  private var listeningSession = 0

  fun startListening(context: Context, onRecognized: (VoiceNavigationTarget) -> Unit) {
    if (!SpeechRecognizer.isRecognitionAvailable(context)) return

    val session = ++listeningSession
    _isListening.value = false
    _isPrompting.value = true
    val prompt = when (LocaleManager.currentLanguage.value) {
      com.example.hackathon.data.localization.AppLanguage.HINDI ->
        "कृपया अपनी ज़रूरत बोलें। जैसे नज़दीकी स्वास्थ्य केंद्र, लक्षण जाँच, डॉक्टर, या आपातकालीन सहायता।"
      else ->
        "Tell me what you need. You can ask for a nearby health centre, a symptom check, a doctor, or emergency help."
    }

    LocaleManager.speakAloud(context, prompt, onCompletion = {
      if (session != listeningSession) return@speakAloud
      _isPrompting.value = false
      beginRecognition(context, session, onRecognized)
    })
  }

  private fun beginRecognition(
    context: Context,
    session: Int,
    onRecognized: (VoiceNavigationTarget) -> Unit
  ) {
    if (session != listeningSession) return
    if (!SpeechRecognizer.isRecognitionAvailable(context)) return

    try {
      speechRecognizer?.destroy()
      speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
        setRecognitionListener(object : RecognitionListener {
          override fun onReadyForSpeech(params: Bundle?) {
            if (session == listeningSession) _isListening.value = true
          }

          override fun onBeginningOfSpeech() {}
          override fun onRmsChanged(rmsdB: Float) {}
          override fun onBufferReceived(buffer: ByteArray?) {}

          override fun onEndOfSpeech() {
            if (session == listeningSession) _isListening.value = false
          }

          override fun onError(error: Int) {
            if (session == listeningSession) _isListening.value = false
          }

          override fun onResults(results: Bundle?) {
            if (session != listeningSession) return
            _isListening.value = false
            val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val recognizedText = matches?.firstOrNull().orEmpty()
            if (recognizedText.isNotBlank()) {
              processVoiceTranscript(context, recognizedText, onRecognized)
            }
          }

          override fun onPartialResults(partialResults: Bundle?) {}
          override fun onEvent(eventType: Int, params: Bundle?) {}
        })
      }

      val activeLang = LocaleManager.currentLanguage.value
      val localeStr = when (activeLang.code) {
        "hi" -> "hi-IN"
        "mni" -> "en-IN"
        else -> "en-IN"
      }

      val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeStr)
        putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your health request")
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
      }
      speechRecognizer?.startListening(intent)
    } catch (_: Exception) {
      _isListening.value = false
    }
  }

  fun stopListening() {
    listeningSession += 1
    _isListening.value = false
    _isPrompting.value = false
    LocaleManager.stopSpeaking()
    try {
      speechRecognizer?.stopListening()
      speechRecognizer?.cancel()
    } catch (_: Exception) {}
  }

  /**
   * Processes a recognized voice transcript (or simulated speech input) through the offline IntentRouter.
   */
  fun processVoiceTranscript(
    context: Context,
    transcript: String,
    onRecognized: (VoiceNavigationTarget) -> Unit
  ) {
    _lastTranscript.value = transcript
    val target = IntentRouter.routeVoiceInput(transcript)
    _targetRoute.value = target

    // Announce target via audio
    val announcement = when (target) {
      is VoiceNavigationTarget.DailyCheckIn -> "Opening Symptom Check"
      is VoiceNavigationTarget.Emergency -> "Opening emergency options. Call 108 directly for ambulance assistance."
      is VoiceNavigationTarget.DoctorConsult -> "Opening care team options"
      is VoiceNavigationTarget.MedicineReminders -> "Opening Medicine Reminders"
      is VoiceNavigationTarget.NearbyFacilities -> "Finding Nearby Health Centres"
      is VoiceNavigationTarget.MotherChild -> "Opening Mother and Child Care"
      is VoiceNavigationTarget.HealthSchemes -> "Opening Health Schemes"
      is VoiceNavigationTarget.MediBot -> "Asking MediBot clinical assistant"
    }
    LocaleManager.speakAloud(context, announcement, R.raw.welcome_en)
    onRecognized(target)
  }

  fun clearTarget() {
    _targetRoute.value = null
  }
}

