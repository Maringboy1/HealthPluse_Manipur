package com.example.hackathon.data.voice

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.example.hackathon.data.permission.PermissionManager

/** Why device speech-to-text did not produce a usable candidate. */
sealed interface SpeechToTextFailure {
  val reason: String
  val message: String

  data object NoPermission : SpeechToTextFailure {
    override val reason = "no_permission"
    override val message = "Microphone permission is needed for speech-to-text."
  }

  data object RecognizerUnavailable : SpeechToTextFailure {
    override val reason = "recognizer_unavailable"
    override val message = "Device speech-to-text is not available on this phone."
  }

  data class LanguageUnavailable(val languageTag: String) : SpeechToTextFailure {
    override val reason = "language_unavailable"
    override val message = "Device speech-to-text is not available for this language."
  }

  data object NoSpeech : SpeechToTextFailure {
    override val reason = "no_speech"
    override val message = "No speech was heard. Try again."
  }

  data object Cancelled : SpeechToTextFailure {
    override val reason = "cancelled"
    override val message = "Speech-to-text was cancelled."
  }

  data class Error(val errorCode: Int) : SpeechToTextFailure {
    override val reason = "error"
    override val message = "Speech-to-text failed (code $errorCode). Please try again."
  }
}

/** A candidate is always reviewed by the user before it is applied to a note. */
sealed interface SpeechToTextOutcome {
  data class Success(val text: String) : SpeechToTextOutcome
  data class Failure(val failure: SpeechToTextFailure) : SpeechToTextOutcome
}

/**
 * Wraps the platform [SpeechRecognizer]. It never invents or translates text: a successful
 * result is only the best recognition string returned by the device recognizer, and a
 * language is only used when the device advertises support for it.
 */
object DeviceSpeechToTextManager {

  private var session = 0
  private var recognizer: SpeechRecognizer? = null
  private var activeCallback: ((SpeechToTextOutcome) -> Unit)? = null

  /**
   * Starts a recognition session. Every outcome is delivered exactly once through
   * [onOutcome], including explicit failures. Call [cancel] to stop listening.
   */
  fun startListening(
    context: Context,
    languageTag: String,
    onOutcome: (SpeechToTextOutcome) -> Unit
  ) {
    cancel()

    if (!PermissionManager.hasAudioPermission(context)) {
      onOutcome(SpeechToTextOutcome.Failure(SpeechToTextFailure.NoPermission))
      return
    }
    if (!SpeechRecognizer.isRecognitionAvailable(context)) {
      onOutcome(SpeechToTextOutcome.Failure(SpeechToTextFailure.RecognizerUnavailable))
      return
    }

    val sessionId = ++session
    querySupportedLanguageTags(context) { supportedTags ->
      if (sessionId != session) return@querySupportedLanguageTags

      if (!SpeechToTextPolicy.languageSupported(supportedTags, languageTag)) {
        finish(sessionId, SpeechToTextOutcome.Failure(SpeechToTextFailure.LanguageUnavailable(languageTag)))
        return@querySupportedLanguageTags
      }

      beginRecognition(context, sessionId, languageTag, onOutcome)
    }
  }

  /** Cancels an active session and reports [SpeechToTextFailure.Cancelled] once. */
  fun cancel() {
    val callback = activeCallback ?: return
    val recognizerToStop = recognizer
    session++
    activeCallback = null
    recognizer = null
    try {
      recognizerToStop?.stopListening()
      recognizerToStop?.cancel()
      recognizerToStop?.destroy()
    } catch (_: Exception) {
      // The callback still receives the cancellation reason.
    }
    callback(SpeechToTextOutcome.Failure(SpeechToTextFailure.Cancelled))
  }

  private fun beginRecognition(
    context: Context,
    sessionId: Int,
    languageTag: String,
    onOutcome: (SpeechToTextOutcome) -> Unit
  ) {
    val newRecognizer = try {
      SpeechRecognizer.createSpeechRecognizer(context.applicationContext)
    } catch (_: Exception) {
      null
    }
    if (newRecognizer == null) {
      finish(sessionId, SpeechToTextOutcome.Failure(SpeechToTextFailure.RecognizerUnavailable))
      return
    }

    recognizer = newRecognizer
    activeCallback = onOutcome
    newRecognizer.setRecognitionListener(object : RecognitionListener {
      override fun onReadyForSpeech(params: Bundle?) = Unit
      override fun onBeginningOfSpeech() = Unit
      override fun onRmsChanged(rmsdB: Float) = Unit
      override fun onBufferReceived(buffer: ByteArray?) = Unit
      override fun onEndOfSpeech() = Unit

      override fun onError(error: Int) {
        if (sessionId != session) return
        val failure = when (error) {
          SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> SpeechToTextFailure.NoPermission
          SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
          SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE ->
            SpeechToTextFailure.LanguageUnavailable(languageTag)
          SpeechRecognizer.ERROR_NO_MATCH,
          SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> SpeechToTextFailure.NoSpeech
          else -> SpeechToTextFailure.Error(error)
        }
        finish(sessionId, SpeechToTextOutcome.Failure(failure))
      }

      override fun onResults(results: Bundle?) {
        if (sessionId != session) return
        val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
          ?.firstOrNull()
          ?.trim()
          .orEmpty()
        if (text.isEmpty()) {
          finish(sessionId, SpeechToTextOutcome.Failure(SpeechToTextFailure.NoSpeech))
          return
        }
        finish(sessionId, SpeechToTextOutcome.Success(text))
      }

      override fun onPartialResults(partialResults: Bundle?) = Unit
      override fun onEvent(eventType: Int, params: Bundle?) = Unit
    })

    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
      putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
      putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
      putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, languageTag)
      putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your note")
      putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
    }

    try {
      newRecognizer.startListening(intent)
    } catch (error: Exception) {
      finish(sessionId, SpeechToTextOutcome.Failure(SpeechToTextFailure.Error(-1)))
    }
  }

  private fun finish(sessionId: Int, outcome: SpeechToTextOutcome) {
    if (sessionId != session) return
    session++
    val callback = activeCallback
    val recognizerToStop = recognizer
    activeCallback = null
    recognizer = null
    try {
      recognizerToStop?.stopListening()
      recognizerToStop?.destroy()
    } catch (_: Exception) {
      // Outcome delivery still happens below.
    }
    callback?.invoke(outcome)
  }

  private fun querySupportedLanguageTags(context: Context, onResult: (List<String>) -> Unit) {
    val intent = RecognizerIntent.getVoiceDetailsIntent(context)
      ?: run { onResult(emptyList()); return }
    try {
      context.sendOrderedBroadcast(
        intent,
        null,
        object : BroadcastReceiver() {
          override fun onReceive(context: Context, intent: Intent) {
            val tags = getResultExtras(true)
              ?.getStringArrayList(RecognizerIntent.EXTRA_SUPPORTED_LANGUAGES)
              .orEmpty()
            onResult(tags)
          }
        },
        Handler(Looper.getMainLooper()),
        Activity.RESULT_OK,
        null,
        null
      )
    } catch (_: Exception) {
      onResult(emptyList())
    }
  }
}
