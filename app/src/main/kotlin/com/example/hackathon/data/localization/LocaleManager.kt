package com.example.hackathon.data.localization

import android.content.Context
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import com.example.hackathon.R
<<<<<<< HEAD
import com.example.hackathon.data.auth.ApiAuthTokenProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
=======
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
>>>>>>> origin/main
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

object LocaleManager {
<<<<<<< HEAD
  private const val HOSTED_TTS_URL = "https://healthpulse-manipur.vercel.app/api/tts"
  private const val HOSTED_TTS_MAX_CHARS = 1600

  private val speechScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private var hostedSpeechJob: Job? = null

=======
>>>>>>> origin/main
  private val _currentLanguage = MutableStateFlow(AppLanguage.ENGLISH)
  val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

  private val _meiteiScript = MutableStateFlow(MeiteiScript.MEETEI_MAYEK)
  val meiteiScript: StateFlow<MeiteiScript> = _meiteiScript.asStateFlow()

  fun setMeiteiScript(script: MeiteiScript) {
    _meiteiScript.value = script
  }

  private data class PendingSpeech(
    val context: Context,
    val text: String,
    val language: AppLanguage,
    val fallbackAudioResId: Int?,
    val onCompletion: (() -> Unit)?
  )

  private var tts: TextToSpeech? = null
  private var isTtsReady = false
  private var mediaPlayer: MediaPlayer? = null
  private val mainHandler = Handler(Looper.getMainLooper())
  private val utteranceIds = AtomicInteger()
  private val utteranceCompletions = ConcurrentHashMap<String, PendingSpeech>()
  private val pendingSpeeches = mutableListOf<PendingSpeech>()

  fun initTts(context: Context) {
    if (tts != null) return
    tts = TextToSpeech(context.applicationContext) { status ->
      if (status == TextToSpeech.SUCCESS) {
        isTtsReady = true
        updateTtsLocale(_currentLanguage.value)
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
          override fun onStart(utteranceId: String?) = Unit

          override fun onDone(utteranceId: String?) {
            utteranceId?.let { completeSpeech(it, failed = false) }
          }

          @Suppress("OVERRIDE_DEPRECATION")
          override fun onError(utteranceId: String?) {
            utteranceId?.let { completeSpeech(it, failed = true) }
          }

          override fun onError(utteranceId: String?, errorCode: Int) {
            utteranceId?.let { completeSpeech(it, failed = true) }
          }
        })

        val queued = synchronized(pendingSpeeches) {
          pendingSpeeches.toList().also { pendingSpeeches.clear() }
        }
        queued.forEach(::speakPending)
      } else {
        isTtsReady = false
        tts?.shutdown()
        tts = null
        val queued = synchronized(pendingSpeeches) {
          pendingSpeeches.toList().also { pendingSpeeches.clear() }
        }
        queued.forEach(::finishWithFallback)
      }
    }
  }

  fun setLanguage(language: AppLanguage, context: Context? = null) {
    _currentLanguage.value = language
    updateTtsLocale(language)
    context?.let { ctx ->
      runCatching {
        // Maring is future support only: keep Android system locale in English for now
        val locale = when (language) {
          AppLanguage.HINDI -> Locale.Builder().setLanguage("hi").setRegion("IN").build()
          AppLanguage.MEITEI -> Locale.Builder().setLanguage("mni").setRegion("IN").build()
          AppLanguage.MARING -> Locale.Builder().setLanguage("en").setRegion("IN").build()
          else -> Locale.Builder().setLanguage("en").setRegion("IN").build()
        }
        Locale.setDefault(locale)
        val config = ctx.resources.configuration
        config.setLocale(locale)
        ctx.createConfigurationContext(config)
      }
    }
  }

  private fun updateTtsLocale(language: AppLanguage) {
    if (!isTtsReady || tts == null) return
    val engine = tts ?: return
    val loc = when (language) {
      AppLanguage.HINDI -> Locale.Builder().setLanguage("hi").setRegion("IN").build()
      else -> Locale.Builder().setLanguage("en").setRegion("IN").build()
    }
    val supported = runCatching { engine.setLanguage(loc) }
      .getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
    if (supported == TextToSpeech.LANG_MISSING_DATA || supported == TextToSpeech.LANG_NOT_SUPPORTED) {
      runCatching { engine.setLanguage(Locale.US) }
    }
    selectNaturalVoice(engine, loc)?.let { voice ->
      runCatching { engine.voice = voice }
    }
    runCatching { engine.setSpeechRate(0.87f) }
    runCatching { engine.setPitch(1.03f) }
  }

  private fun selectNaturalVoice(engine: TextToSpeech, loc: Locale): Voice? {
    val voices = runCatching { engine.voices?.toList() }.getOrNull().orEmpty()
    if (voices.isEmpty()) return null
    val localMatches = voices.filter {
      it.locale.language.equals(loc.language, ignoreCase = true) && !it.isNetworkConnectionRequired
    }
    val matches = localMatches.ifEmpty {
      voices.filter { it.locale.language.equals(loc.language, ignoreCase = true) }
    }
    return matches.maxWithOrNull(
      compareBy<Voice> { it.quality }
        .thenBy { if (it.locale.country.equals(loc.country, ignoreCase = true)) 1 else 0 }
    )
  }

  /**
   * Speaks text using the selected TTS voice where available. Meitei audio clips remain the
   * preferred path when one is supplied; callers can omit a clip to use the English TTS fallback.
   */
  fun speakAloud(
    context: Context,
    text: String,
    audioResId: Int? = null,
    onCompletion: (() -> Unit)? = null
  ) {
    val language = _currentLanguage.value
    val pending = PendingSpeech(context.applicationContext, text, language, audioResId, onCompletion)
    if (language == AppLanguage.MEITEI && audioResId != null && audioResId != 0) {
      playAudioClip(context, audioResId) { onCompletion?.invoke() }
      return
    }

    if (isTtsReady && tts != null) {
      speakPending(pending)
    } else {
      if (tts == null) initTts(context)
      synchronized(pendingSpeeches) { pendingSpeeches += pending }
    }
  }

  private fun speakPending(pending: PendingSpeech) {
    val engine = tts
    if (!isTtsReady || engine == null) {
      finishWithFallback(pending)
      return
    }

    updateTtsLocale(pending.language)
    val speechText = naturalizeSpeech(pending.text)
    if (speechText.isBlank()) {
      pending.onCompletion?.invoke()
      return
    }
    val utteranceId = "HP_VOICE_${utteranceIds.incrementAndGet()}"
    if (pending.onCompletion != null || pending.fallbackAudioResId != null) {
      utteranceCompletions[utteranceId] = pending
    }
    val result = engine.speak(speechText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    if (result == TextToSpeech.ERROR) {
      utteranceCompletions.remove(utteranceId)
      finishWithFallback(pending)
    }
  }

  private fun naturalizeSpeech(text: String): String =
    text.trim()
      .replace(" • ", ". ")
      .replace("•", ", ")
      .replace("–", " to ")
      .replace("—", ", ")
      .replace(Regex("\\s+"), " ")

  private fun completeSpeech(utteranceId: String, failed: Boolean) {
    val pending = utteranceCompletions.remove(utteranceId) ?: return
    mainHandler.post {
      if (failed) finishWithFallback(pending) else pending.onCompletion?.invoke()
    }
  }

  private fun finishWithFallback(pending: PendingSpeech) {
    val fallback = pending.fallbackAudioResId
    if (fallback != null && fallback != 0) {
      playAudioClip(pending.context, fallback) { pending.onCompletion?.invoke() }
    } else {
<<<<<<< HEAD
      playHostedFallback(pending)
    }
  }

  /** Uses the authenticated hosted TTS endpoint when device speech synthesis is unavailable. */
  private fun playHostedFallback(pending: PendingSpeech) {
    val speechText = naturalizeSpeech(pending.text).take(HOSTED_TTS_MAX_CHARS)
    if (speechText.isBlank()) {
      pending.onCompletion?.invoke()
      return
    }
    hostedSpeechJob?.cancel()
    hostedSpeechJob = speechScope.launch {
      val audioFile = fetchHostedSpeech(pending.context, speechText)
      withContext(Dispatchers.Main) {
        if (audioFile == null) {
          pending.onCompletion?.invoke()
        } else {
          playAudioFile(audioFile) { pending.onCompletion?.invoke() }
        }
      }
    }
  }

  private suspend fun fetchHostedSpeech(context: Context, text: String): File? {
    val authorization = ApiAuthTokenProvider.authorizationHeader() ?: return null
    return withContext(Dispatchers.IO) {
      val connection = URL(HOSTED_TTS_URL).openConnection() as HttpURLConnection
      try {
        connection.requestMethod = "POST"
        connection.connectTimeout = 15000
        connection.readTimeout = 60000
        connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
        connection.setRequestProperty("Authorization", authorization)
        connection.doOutput = true
        connection.outputStream.use { output ->
          output.write(JSONObject().put("text", text).toString().toByteArray(Charsets.UTF_8))
        }
        if (connection.responseCode != HttpURLConnection.HTTP_OK) return@withContext null
        val audioFile = File.createTempFile("healthpulse-speech-", ".mp3", context.cacheDir)
        connection.inputStream.use { input ->
          audioFile.outputStream().use { output -> input.copyTo(output) }
        }
        audioFile.takeIf { it.length() > 0L } ?: runCatching { audioFile.delete() }.let { null }
      } catch (_: Exception) {
        null
      } finally {
        connection.disconnect()
      }
    }
  }

  private fun playAudioFile(file: File, onCompletion: () -> Unit = {}) {
    try {
      stopAudioClip()
      mediaPlayer = MediaPlayer().apply {
        setDataSource(file.absolutePath)
        prepare()
        setOnCompletionListener {
          release()
          if (mediaPlayer === it) mediaPlayer = null
          file.delete()
          onCompletion()
        }
        setOnErrorListener { failedPlayer, _, _ ->
          failedPlayer.release()
          if (mediaPlayer === failedPlayer) mediaPlayer = null
          file.delete()
          onCompletion()
          true
        }
        start()
      }
    } catch (_: Exception) {
      runCatching { file.delete() }
      onCompletion()
=======
      pending.onCompletion?.invoke()
>>>>>>> origin/main
    }
  }

  fun playAudioClip(context: Context, resId: Int, onCompletion: () -> Unit = {}) {
    try {
      mediaPlayer?.stop()
      mediaPlayer?.release()
      mediaPlayer = MediaPlayer.create(context.applicationContext, resId)
      val player = mediaPlayer
      if (player == null) {
        onCompletion()
        return
      }
      player.setOnCompletionListener {
        it.release()
        if (mediaPlayer === it) mediaPlayer = null
        onCompletion()
      }
      player.setOnErrorListener { failedPlayer, _, _ ->
        failedPlayer.release()
        if (mediaPlayer === failedPlayer) mediaPlayer = null
        onCompletion()
        true
      }
      player.start()
    } catch (_: Exception) {
      onCompletion()
    }
  }

  fun stopSpeaking() {
<<<<<<< HEAD
    hostedSpeechJob?.cancel()
    hostedSpeechJob = null
=======
>>>>>>> origin/main
    tts?.stop()
    stopAudioClip()
    utteranceCompletions.clear()
    synchronized(pendingSpeeches) { pendingSpeeches.clear() }
  }

  fun stopAudioClip() {
    try {
      mediaPlayer?.stop()
      mediaPlayer?.release()
      mediaPlayer = null
    } catch (_: Exception) {}
  }

  fun getString(key: String): String {
    val lang = _currentLanguage.value
    // If Maring is selected, fall back directly to English (no fake translations)
    if (lang == AppLanguage.MARING) {
      return dictionary[key]?.get(AppLanguage.ENGLISH) ?: key
    }
    return dictionary[key]?.get(lang) ?: dictionary[key]?.get(AppLanguage.ENGLISH) ?: key
  }

  private val dictionary = mapOf(
    "app_title" to mapOf(
      AppLanguage.ENGLISH to "HealthPulse Manipur",
      AppLanguage.HINDI to "हेल्थपल्स मणिपुर",
      AppLanguage.MEITEI to "ꯍꯦꯜꯊꯄꯜꯁ ꯃꯅꯤꯄꯨꯔ"
    ),
    "select_lang_title" to mapOf(
      AppLanguage.ENGLISH to "Choose Your Language",
      AppLanguage.HINDI to "अपनी भाषा चुनें",
      AppLanguage.MEITEI to "ꯂꯣꯟ ꯈꯟꯕꯤꯌꯨ (Choose Language)"
    ),
    "select_lang_desc" to mapOf(
      AppLanguage.ENGLISH to "Tap speaker to hear audio, then tap your language to enter",
      AppLanguage.HINDI to "आवाज़ सुनने के लिए स्पीकर दबाएं, फिर अपनी भाषा चुनें",
      AppLanguage.MEITEI to "ꯈꯣꯟꯖꯦꯜ ꯇꯥꯅꯕ ꯁ꯭ꯄꯤꯀꯔ ꯅꯝꯕꯤꯌꯨ, ꯃꯗꯨꯒꯤ ꯃꯇꯨꯡꯗ ꯂꯣꯟ ꯈꯟꯕꯤꯌꯨ"
    ),
    "continue_btn" to mapOf(
      AppLanguage.ENGLISH to "Continue",
      AppLanguage.HINDI to "आगे बढ़ें",
      AppLanguage.MEITEI to "ꯃꯈꯥ ꯇꯥꯅꯥ ꯆꯠꯊꯕꯤꯌꯨ"
    ),
    "tile_symptom_check" to mapOf(
      AppLanguage.ENGLISH to "Symptom Check",
      AppLanguage.HINDI to "लक्षण जांच",
      AppLanguage.MEITEI to "ꯍꯛꯆꯥꯡꯒꯤ ꯈꯨꯗꯝ ꯌꯦꯡꯕ"
    ),
    "tile_talk_doctor" to mapOf(
      AppLanguage.ENGLISH to "Talk to Doctor",
      AppLanguage.HINDI to "डॉक्टर से बात करें",
      AppLanguage.MEITEI to "ꯗꯣꯛꯇꯔꯒ ꯋꯥꯔꯤ ꯁꯥꯅꯕ"
    ),
    "tile_emergency" to mapOf(
      AppLanguage.ENGLISH to "Emergency (108 SOS)",
      AppLanguage.HINDI to "आपातकालीन 108",
      AppLanguage.MEITEI to "ꯈꯨꯗꯣꯡꯊꯤꯕ ꯱꯰꯸"
    ),
    "tile_facilities" to mapOf(
      AppLanguage.ENGLISH to "Nearby Health Centres",
      AppLanguage.HINDI to "नजदीकी अस्पताल/PHC",
      AppLanguage.MEITEI to "ꯅꯛꯅꯕ ꯍꯣꯁꯄꯤꯇꯥꯜ/PHC"
    ),
    "tile_medicine" to mapOf(
      AppLanguage.ENGLISH to "Medicine Reminders",
      AppLanguage.HINDI to "दवा याद दिलाना",
      AppLanguage.MEITEI to "ꯍꯤꯗꯥꯛ ꯊꯛꯄ ꯅꯤꯡꯁꯤꯡꯍꯟꯕ"
    ),
    "tile_mch" to mapOf(
      AppLanguage.ENGLISH to "Mother & Child Care",
      AppLanguage.HINDI to "माँ और बच्चा देखभाल",
      AppLanguage.MEITEI to "ꯃꯃꯥ ꯑꯃꯁꯨꯡ ꯑꯉꯥꯡ"
    ),
    "tile_records" to mapOf(
      AppLanguage.ENGLISH to "My Health Records",
      AppLanguage.HINDI to "स्वास्थ्य रिकॉर्ड",
      AppLanguage.MEITEI to "ꯍꯛꯁꯦꯜꯒꯤ ꯔꯦꯀꯣꯔꯗ"
    ),
    "tile_schemes" to mapOf(
      AppLanguage.ENGLISH to "Health Schemes (CMHT / PM-JAY)",
      AppLanguage.HINDI to "स्वास्थ्य योजनाएं (CMHT/PM-JAY)",
      AppLanguage.MEITEI to "ꯁꯔꯀꯥꯔꯒꯤ ꯊꯧꯔꯥꯡ (CMHT)"
    ),
    "tile_tips" to mapOf(
      AppLanguage.ENGLISH to "Health Tips & Habits",
      AppLanguage.HINDI to "स्वास्थ्य सुझाव",
      AppLanguage.MEITEI to "ꯍꯛꯁꯦꯜꯒꯤ ꯄꯥꯎꯇꯥꯛ"
    ),
    "tap_and_hold_hint" to mapOf(
      AppLanguage.ENGLISH to "Tap and hold any tile to hear it read aloud",
      AppLanguage.HINDI to "बोलकर सुनने के लिए किसी भी बटन को दबाए रखें",
      AppLanguage.MEITEI to "ꯇꯥꯅꯕꯒꯤꯗꯃꯛ ꯇꯥꯏꯜ ꯑꯗꯨ ꯊꯨꯝꯗꯨꯅꯥ ꯊꯝꯕꯤꯌꯨ"
    ),
    "disclaimer_text" to mapOf(
      AppLanguage.ENGLISH to "Clinical Guidance, Not a Final Diagnosis. In severe emergencies, visit nearest PHC or call 108.",
      AppLanguage.HINDI to "यह केवल प्राथमिक मार्गदर्शन है, डॉक्टरी निदान नहीं। गंभीर स्थिति में तुरंत 108 डायल करें।",
      AppLanguage.MEITEI to "ꯃꯁꯤ ꯑꯍꯥꯟꯕ ꯄꯥꯎꯇꯥꯛꯅꯤ, ꯑꯔꯣꯏꯕ ꯗꯣꯛꯇꯔ ꯆꯦꯛꯑꯞ ꯅꯠꯇꯦ। ꯈꯨꯗꯣꯡꯊꯤꯕꯗ ꯱꯰꯸ ꯀꯧꯕꯤꯌꯨ।"
    )
  )
}

