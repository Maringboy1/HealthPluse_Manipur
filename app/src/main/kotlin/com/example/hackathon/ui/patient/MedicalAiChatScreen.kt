package com.example.hackathon.ui.patient

import com.example.hackathon.ui.shared.ScreenBackButton

<<<<<<< HEAD
import android.content.ClipData
import android.content.ClipboardManager
=======
>>>>>>> origin/main
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.provider.Settings
import android.util.Log
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import com.example.hackathon.data.ai.AiTextCleaner

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
<<<<<<< HEAD
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.collectIsDraggedAsState
=======
import androidx.compose.foundation.clickable
>>>>>>> origin/main
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
<<<<<<< HEAD
import androidx.compose.foundation.layout.imePadding
=======
>>>>>>> origin/main
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
<<<<<<< HEAD
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
=======
import androidx.compose.material.icons.Icons
>>>>>>> origin/main

import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
<<<<<<< HEAD
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
=======
>>>>>>> origin/main
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
<<<<<<< HEAD
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
=======
>>>>>>> origin/main
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
<<<<<<< HEAD
import androidx.compose.runtime.derivedStateOf
=======
>>>>>>> origin/main
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
<<<<<<< HEAD
import androidx.compose.ui.zIndex
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
=======
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
>>>>>>> origin/main
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.unit.sp
import com.example.hackathon.R
import com.example.hackathon.data.HealthDataManager
import com.example.hackathon.data.auth.ApiAuthTokenProvider
import com.example.hackathon.data.auth.ConsentPreferences
import com.example.hackathon.data.ai.MedicalAiService
import com.example.hackathon.data.ai.PersonalizedContextBuilder
import com.example.hackathon.data.localization.LocaleManager
import com.example.hackathon.data.model.ChatMessage
import com.example.hackathon.data.model.ChatSender
import com.example.hackathon.data.model.ChatSession
import com.example.hackathon.ui.theme.AppMotion
import com.example.hackathon.ui.theme.AppRadius
import com.example.hackathon.ui.theme.AppSpacing
import com.example.hackathon.ui.theme.HackathonAppTheme
<<<<<<< HEAD
import com.example.hackathon.ui.theme.LocalHealthColors
=======
>>>>>>> origin/main
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import com.example.hackathon.ui.theme.ThemeManager
import com.example.hackathon.ui.theme.rememberSystemAnimationsEnabled
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import android.util.Base64
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import java.net.HttpURLConnection
import java.net.URL

private const val MIN_THINKING_DURATION_MS = 4000L
private const val MEDIBOT_GIF_URI = "file:///android_asset/Medibot.gif"
private const val TTS_URL = "https://healthpulse-manipur.vercel.app/api/tts"
private const val TTS_MAX_TEXT_LENGTH = 1600

internal object MedibotChatHistoryStore {
  private const val PREFS_NAME = "medibot_chat_history"
  private const val SESSIONS_KEY = "sessions_v1"
  private const val MAX_SESSIONS = 100

  private var cachedSessions: List<ChatSession>? = null

  @Suppress("UNCHECKED_CAST")
  fun load(context: Context): List<ChatSession> {
    cachedSessions?.let { return it }
    val loaded = runCatching {
      val stored = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(SESSIONS_KEY, null).orEmpty()
      if (stored.isBlank()) {
        emptyList()
      } else {
        val bytes = Base64.decode(stored, Base64.DEFAULT)
        ObjectInputStream(ByteArrayInputStream(bytes)).use { input ->
          input.readObject() as? List<ChatSession> ?: emptyList()
        }
      }
    }.getOrElse { error ->
      Log.e("MedibotChatHistoryStore", "Could not load chat history", error)
      emptyList()
    }
    cachedSessions = loaded
    return loaded
  }

  fun save(context: Context, sessions: List<ChatSession>): List<ChatSession> {
    val trimmed = sessions
      .sortedByDescending { it.updatedAt }
      .take(MAX_SESSIONS)
    cachedSessions = trimmed
    runCatching {
      val bytes = ByteArrayOutputStream().use { buffer ->
        ObjectOutputStream(buffer).use { it.writeObject(trimmed) }
        buffer.toByteArray()
      }
      context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(SESSIONS_KEY, Base64.encodeToString(bytes, Base64.DEFAULT))
        .apply()
    }.onFailure { error ->
      Log.e("MedibotChatHistoryStore", "Could not save chat history", error)
    }
    return trimmed
  }

  fun upsert(context: Context, session: ChatSession): List<ChatSession> =
    save(context, listOf(session) + load(context).filterNot { it.id == session.id })

  fun delete(context: Context, sessionId: String): List<ChatSession> =
    save(context, load(context).filterNot { it.id == sessionId })
}

internal object MedibotActiveChatState {
  var sessionId: String? = null
  var messages: List<ChatMessage> = emptyList()
  var pendingSession: ChatSession? = null
  var appBackgrounded: Boolean = false

  fun resetForNewAppSession() {
    sessionId = null
    messages = emptyList()
  }
}

internal fun chatSessionTitle(text: String): String {
  val trimmed = text.trim().replace('\n', ' ')
  return if (trimmed.length > 34) trimmed.take(31) + "..." else trimmed.ifBlank { "MediBot chat" }
}

internal fun chatSessionPreview(session: ChatSession): String =
  session.messages.lastOrNull()?.text?.trim()?.replace('\n', ' ')?.ifBlank { "No messages yet" }
    ?: "No messages yet"

internal fun formatChatSessionTime(timestamp: Long): String =
  SimpleDateFormat("dd MMM • HH:mm", Locale.getDefault()).format(Date(timestamp))

private fun remainingThinkingMs(startedAt: Long): Long =
  (MIN_THINKING_DURATION_MS - (System.currentTimeMillis() - startedAt)).coerceAtLeast(0L)

private suspend fun fetchSpeechAudio(context: Context, text: String): File? = withContext(Dispatchers.IO) {
  val authorization = ApiAuthTokenProvider.authorizationHeader() ?: return@withContext null
  val connection = URL(TTS_URL).openConnection() as HttpURLConnection
  try {
    connection.requestMethod = "POST"
    connection.connectTimeout = 15000
    connection.readTimeout = 60000
    connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
    connection.setRequestProperty("Authorization", authorization)
    connection.doOutput = true
    val requestBody = JSONObject()
      .put("text", text.take(TTS_MAX_TEXT_LENGTH))
      .toString()
    connection.outputStream.use { output ->
      output.write(requestBody.toByteArray(Charsets.UTF_8))
    }
    if (connection.responseCode != HttpURLConnection.HTTP_OK) return@withContext null

    val audioFile = File.createTempFile("medibot-speech-", ".mp3", context.cacheDir)
    connection.inputStream.use { input ->
      audioFile.outputStream().use { output -> input.copyTo(output) }
    }
    if (audioFile.length() == 0L) {
      audioFile.delete()
      null
    } else {
      audioFile
    }
  } catch (error: Exception) {
    Log.e("MedicalAiTts", "Speech request failed", error)
    null
  } finally {
    connection.disconnect()
  }
}

private fun buildAiResponseText(text: String, headingColor: Color) = buildAnnotatedString {
  text.lines().forEachIndexed { lineIndex, line ->
    if (lineIndex > 0) append("\n")
    val trimmed = line.trimStart()
    if (!trimmed.startsWith("• ")) {
      append(line)
      return@forEachIndexed
    }

    val content = trimmed.removePrefix("• ")
    val headingEnd = listOf(content.indexOf(':'), content.indexOf(" - "), content.indexOf(" – "))
      .filter { it in 1..64 }
      .minOrNull()
    append("• ")
    if (headingEnd == null) {
      append(content)
    } else {
      withStyle(
        SpanStyle(
          color = headingColor,
          fontWeight = FontWeight.ExtraBold,
          fontSize = 17.sp
        )
      ) {
        append(content.substring(0, headingEnd).trim())
      }
      append(content.substring(headingEnd))
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicalAiChatScreen(
  modifier: Modifier = Modifier,
  initialQuery: String? = null,
  onOpenHistory: () -> Unit = {},
  onBackClick: () -> Unit = {}
) {
  val context = LocalContext.current
  val gifImageLoader = remember {
    ImageLoader.Builder(context)
      .components { add(GifDecoder.Factory()) }
      .build()
  }
  val aiService = remember { MedicalAiService() }
  val scope = rememberCoroutineScope()
  val listState = rememberLazyListState()
  val keyboardController = LocalSoftwareKeyboardController.current

  var inputText by remember { mutableStateOf("") }
  // Explicit opt-in only; the toggle now lives in Profile. ConsentPreferences defaults to false.
  val useNonIdentifyingContext = remember(context) {
    ConsentPreferences.hasAiPersonalizationOptIn(context)
  }
  var isInputFocused by remember { mutableStateOf(false) }
  var isTyping by remember { mutableStateOf(false) }
<<<<<<< HEAD
  var streamingMessageId by remember { mutableStateOf<String?>(null) }
  var newestMessageIndex by remember { mutableStateOf(0) }
  var speechJob by remember { mutableStateOf<Job?>(null) }
  var responseJob by remember { mutableStateOf<Job?>(null) }
  var requestToken by remember { mutableStateOf(0) }
  var activeSpeechPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
  var activeSpeechFile by remember { mutableStateOf<File?>(null) }
  var speakingMessageId by remember { mutableStateOf<String?>(null) }
  var isSpeechLoading by remember { mutableStateOf(false) }
  var isHistoryPressed by remember { mutableStateOf(false) }
  var autoFollow by remember { mutableStateOf(true) }
  var unreadCount by remember { mutableStateOf(0) }
  val snackbarHostState = remember { SnackbarHostState() }
  val haptics = LocalHapticFeedback.current
  val clipboardManager = remember(context) {
    context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
  }
=======
  var streamingMessageIndex by remember { mutableStateOf<Int?>(null) }
  var newestMessageIndex by remember { mutableStateOf(0) }
  var speechJob by remember { mutableStateOf<Job?>(null) }
  var activeSpeechPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
  var activeSpeechFile by remember { mutableStateOf<File?>(null) }
  var speakingMessageIndex by remember { mutableStateOf<Int?>(null) }
  var isSpeechLoading by remember { mutableStateOf(false) }
  var isHistoryPressed by remember { mutableStateOf(false) }
>>>>>>> origin/main
  val historyAnimationsEnabled = remember(context) {
    Settings.Global.getFloat(
      context.contentResolver,
      Settings.Global.ANIMATOR_DURATION_SCALE,
      1f
    ) > 0f
  }
  val historyIconScale by animateFloatAsState(
    targetValue = if (isHistoryPressed) 0.92f else 1f,
    animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
    label = "historyIconPress"
  )

<<<<<<< HEAD
  val isAtBottom by remember { derivedStateOf { !listState.canScrollForward } }
  val isDragged by listState.interactionSource.collectIsDraggedAsState()
  val isBusy = isTyping || streamingMessageId != null || isSpeechLoading || speakingMessageId != null

  LaunchedEffect(isDragged) {
    if (isDragged && !isAtBottom) autoFollow = false
  }
  LaunchedEffect(isAtBottom) {
    if (isAtBottom) {
      autoFollow = true
      unreadCount = 0
    }
  }

=======
>>>>>>> origin/main
  val rememberedSessions = remember { MedibotChatHistoryStore.load(context) }
  val rememberedSession = remember(rememberedSessions) {
    val rememberedId = MedibotActiveChatState.sessionId
    rememberedSessions.firstOrNull { it.id == rememberedId }
  }
  var activeSessionId by remember { mutableStateOf(rememberedSession?.id) }

  val messages = remember { mutableStateListOf<ChatMessage>() }

  LaunchedEffect(rememberedSession) {
    if (rememberedSession != null && messages.isEmpty()) {
      messages.addAll(rememberedSession.messages)
      newestMessageIndex = messages.lastIndex.coerceAtLeast(0)
      activeSessionId = rememberedSession.id
      MedibotActiveChatState.sessionId = rememberedSession.id
      MedibotActiveChatState.messages = messages.toList()
    }
  }

  fun stopSpeech() {
    speechJob?.cancel()
    speechJob = null
    activeSpeechPlayer?.let { player ->
      runCatching { if (player.isPlaying) player.stop() }
      runCatching { player.release() }
    }
    activeSpeechPlayer = null
    activeSpeechFile?.delete()
    activeSpeechFile = null
    LocaleManager.stopSpeaking()
<<<<<<< HEAD
    speakingMessageId = null
=======
    speakingMessageIndex = null
>>>>>>> origin/main
    isSpeechLoading = false
  }

  fun persistActiveSession() {
    if (messages.isEmpty()) return
    val allSessions = MedibotChatHistoryStore.load(context)
    val existing = allSessions.firstOrNull { it.id == activeSessionId }
    val firstUserText = messages.firstOrNull { it.sender == ChatSender.PATIENT }?.text.orEmpty()
    val sessionId = activeSessionId ?: java.util.UUID.randomUUID().toString().also { activeSessionId = it }
    val now = System.currentTimeMillis()
    val session = ChatSession(
      id = sessionId,
      title = existing?.title?.takeIf { it.isNotBlank() } ?: chatSessionTitle(firstUserText),
      createdAt = existing?.createdAt ?: now,
      updatedAt = now,
      messages = messages.toList()
    )
    MedibotChatHistoryStore.upsert(context, session)
    MedibotActiveChatState.sessionId = session.id
    MedibotActiveChatState.messages = messages.toList()
  }

  fun startNewChat(skipPersist: Boolean = false) {
    if (!skipPersist) persistActiveSession()
<<<<<<< HEAD
    requestToken += 1
    responseJob?.cancel()
    responseJob = null
=======
>>>>>>> origin/main
    stopSpeech()
    messages.clear()
    activeSessionId = null
    inputText = ""
    isTyping = false
<<<<<<< HEAD
    streamingMessageId = null
    newestMessageIndex = 0
    autoFollow = true
    unreadCount = 0
=======
    streamingMessageIndex = null
    newestMessageIndex = 0
>>>>>>> origin/main
    MedibotActiveChatState.resetForNewAppSession()
  }

  fun resumeSession(session: ChatSession) {
<<<<<<< HEAD
    requestToken += 1
    responseJob?.cancel()
    responseJob = null
=======
>>>>>>> origin/main
    stopSpeech()
    messages.clear()
    messages.addAll(session.messages)
    activeSessionId = session.id
    inputText = ""
    isTyping = false
<<<<<<< HEAD
    streamingMessageId = null
    newestMessageIndex = messages.lastIndex.coerceAtLeast(0)
    autoFollow = true
    unreadCount = 0
=======
    streamingMessageIndex = null
    newestMessageIndex = messages.lastIndex.coerceAtLeast(0)
>>>>>>> origin/main
    MedibotActiveChatState.sessionId = session.id
    MedibotActiveChatState.messages = messages.toList()
    persistActiveSession()
  }

<<<<<<< HEAD
  fun copyToClipboard(text: String) {
    val clean = text.trim()
    if (clean.isEmpty()) return
    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    clipboardManager.setPrimaryClip(ClipData.newPlainText("MediBot message", clean))
    scope.launch { snackbarHostState.showSnackbar("Copied to clipboard") }
  }

  fun jumpToLatest() {
    autoFollow = true
    unreadCount = 0
    scope.launch {
      val target = (listState.layoutInfo.totalItemsCount - 1).coerceAtLeast(0)
      if (target > 0) listState.animateScrollToItem(target)
    }
  }

  fun stopGenerating() {
    requestToken += 1
    responseJob?.cancel()
    responseJob = null
    stopSpeech()
    isTyping = false
    streamingMessageId = null
  }

=======
>>>>>>> origin/main
  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) persistActiveSession()
  }

  DisposableEffect(Unit) {
    onDispose {
      stopSpeech()
      persistActiveSession()
    }
  }

  val lifecycleOwner = LocalLifecycleOwner.current
  DisposableEffect(lifecycleOwner) {
    var hasStarted = false
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_STOP -> persistActiveSession()
        Lifecycle.Event.ON_START -> {
          if (!hasStarted) {
            hasStarted = true
          } else {
            val pendingSession = MedibotActiveChatState.pendingSession
            when {
              pendingSession != null -> {
                MedibotActiveChatState.pendingSession = null
                MedibotActiveChatState.appBackgrounded = false
                resumeSession(pendingSession)
              }
              MedibotActiveChatState.appBackgrounded -> {
                MedibotActiveChatState.appBackgrounded = false
                persistActiveSession()
                startNewChat(skipPersist = true)
              }
            }
          }
        }
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  // Common quick-start questions with direct prompt choices
  val commonQuestions = listOf(
    "Assess Symptoms" to "Can you assess my current symptoms and tell me what they mean?",
    "Check blood pressure" to "How do I interpret my blood pressure reading?",
    "Medicine Times" to "Review my current medicines and tell me when my next dose is due.",
    "CMHT Benefits" to "What healthcare services are covered under my Manipur CMHT health card?",
    "Headache & Dizzy" to "What is causing my tension headache and dizziness, and how can I relieve it?",
    "108 Red-Flags" to "What are the dangerous red flag symptoms where I must call 108 emergency?"
  )

<<<<<<< HEAD
  suspend fun streamBotResponse(
    rawText: String,
    actions: List<String>,
    remainingThinkingMs: Long = 0L,
    token: Int
  ) {
    if (remainingThinkingMs > 0L) delay(remainingThinkingMs)
    isTyping = false
    val cleanText = AiTextCleaner.clean(rawText)
    val botId = java.util.UUID.randomUUID().toString()
    val botMsgIndex = messages.size
    messages.add(
      ChatMessage(
        id = botId,
=======
  suspend fun streamBotResponse(rawText: String, actions: List<String>, remainingThinkingMs: Long = 0L) {
    if (remainingThinkingMs > 0L) delay(remainingThinkingMs)
    isTyping = false
    val cleanText = AiTextCleaner.clean(rawText)
    val botMsgIndex = messages.size
    messages.add(
      ChatMessage(
>>>>>>> origin/main
        sender = ChatSender.AI_DOCTOR_ASSISTANT,
        text = "",
        actionButtons = emptyList()
      )
    )
    newestMessageIndex = botMsgIndex
<<<<<<< HEAD
    streamingMessageId = botId
    if (!autoFollow) unreadCount += 1

    var completed = false
=======
    streamingMessageIndex = botMsgIndex

>>>>>>> origin/main
    try {
      val words = cleanText.split(' ')
      val builder = StringBuilder()
      words.forEachIndexed { index, word ->
<<<<<<< HEAD
        if (token != requestToken) return
        if (index > 0) builder.append(' ')
        builder.append(word)
        if (index % 2 == 1 || index == words.lastIndex) {
          messages.getOrNull(botMsgIndex)?.let { current ->
            if (current.id == botId) {
              messages[botMsgIndex] = current.copy(text = builder.toString())
            }
          }
          if (autoFollow && (index % 10 == 1 || index == words.lastIndex)) {
=======
        if (index > 0) builder.append(' ')
        builder.append(word)
        if (index % 2 == 1 || index == words.lastIndex) {
          messages[botMsgIndex] = messages[botMsgIndex].copy(text = builder.toString())
          if (index % 10 == 1 || index == words.lastIndex) {
>>>>>>> origin/main
            listState.scrollToItem(messages.size - 1)
          }
          delay(28)
        }
      }

<<<<<<< HEAD
      messages.getOrNull(botMsgIndex)?.let { current ->
        if (current.id == botId) {
          messages[botMsgIndex] = current.copy(text = cleanText, actionButtons = actions)
        }
      }
      completed = true
      if (autoFollow) listState.animateScrollToItem(messages.size - 1)
    } finally {
      val finalIndex = messages.indexOfFirst { it.id == botId }
      val wasPresent = finalIndex >= 0
      if (wasPresent) {
        val current = messages[finalIndex]
        if (completed) {
          messages[finalIndex] = current.copy(text = cleanText, actionButtons = actions)
        } else if (current.text.isBlank()) {
          messages.removeAt(finalIndex)
        } else {
          messages[finalIndex] = current.copy(actionButtons = emptyList())
        }
      }
      if (token == requestToken) {
        if (streamingMessageId == botId) streamingMessageId = null
        isTyping = false
      }
      if (wasPresent) persistActiveSession()
=======
      messages[botMsgIndex] = messages[botMsgIndex].copy(
        text = cleanText,
        actionButtons = actions
      )
      listState.animateScrollToItem(messages.size - 1)
    } finally {
      messages.getOrNull(botMsgIndex)?.let { current ->
        messages[botMsgIndex] = current.copy(text = cleanText, actionButtons = actions)
      }
      streamingMessageIndex = null
      isTyping = false
      persistActiveSession()
>>>>>>> origin/main
    }
  }

  fun sendMessage(text: String) {
<<<<<<< HEAD
    val trimmed = text.trim()
    if (trimmed.isEmpty() || isTyping || streamingMessageId != null) return
    stopSpeech()
    keyboardController?.hide()
    autoFollow = true
    unreadCount = 0

    val userMsg = ChatMessage(
      sender = ChatSender.PATIENT,
      text = trimmed
=======
    if (text.isBlank() || isTyping) return
    keyboardController?.hide()
    val userMsg = ChatMessage(
      sender = ChatSender.PATIENT,
      text = text
>>>>>>> origin/main
    )
    messages.add(userMsg)
    newestMessageIndex = messages.lastIndex
    inputText = ""
    isTyping = true
<<<<<<< HEAD

    val token = requestToken + 1
    requestToken = token
    persistActiveSession()

    responseJob = scope.launch {
=======
    persistActiveSession()

    scope.launch {
>>>>>>> origin/main
      val requestStartedAt = System.currentTimeMillis()
      try {
        val history = messages.dropLast(1).takeLast(6).map {
          (if (it.sender == ChatSender.PATIENT) "user" else "model") to it.text
        }
        val personalizedContext = if (useNonIdentifyingContext) {
          val activeMember = HealthDataManager.activeFamilyMember.value
          val patient = HealthDataManager.patientProfile.value
          // Only blood group and allergies are stored here. The app has no broad condition
          // labels to send, so none are invented or read from free-text fields.
          PersonalizedContextBuilder.build(
            bloodGroup = activeMember.bloodGroup.ifBlank { patient.bloodGroup },
            allergies = activeMember.allergies.ifBlank { patient.allergies }
          ).ifBlank { null }
        } else {
          null
        }
<<<<<<< HEAD
        val aiAnswer = aiService.answerMedicalQuestion(trimmed, history, personalizedContext)
        streamBotResponse(
          rawText = aiAnswer.text,
          actions = aiAnswer.suggestedActions,
          remainingThinkingMs = remainingThinkingMs(requestStartedAt),
          token = token
=======
        val aiAnswer = aiService.answerMedicalQuestion(text, history, personalizedContext)
        streamBotResponse(
          rawText = aiAnswer.text,
          actions = aiAnswer.suggestedActions,
          remainingThinkingMs = remainingThinkingMs(requestStartedAt)
>>>>>>> origin/main
        )
      } catch (error: CancellationException) {
        throw error
      } catch (t: Throwable) {
        Log.e("MedicalAiChatScreen", "AI request failed before response", t)
        streamBotResponse(
          rawText = "I couldn't reach the live AI service. Check your connection and try again.",
          actions = listOf("Try again"),
<<<<<<< HEAD
          remainingThinkingMs = remainingThinkingMs(requestStartedAt),
          token = token
        )
      } finally {
        if (requestToken == token) {
          isTyping = false
          responseJob = null
        }
=======
          remainingThinkingMs = remainingThinkingMs(requestStartedAt)
        )
      } finally {
        isTyping = false
>>>>>>> origin/main
      }
    }
  }

  LaunchedEffect(Unit) {
    aiService.checkConnection()
  }

  LaunchedEffect(initialQuery) {
    if (!initialQuery.isNullOrBlank()) {
      sendMessage(initialQuery)
    }
  }

<<<<<<< HEAD
  LaunchedEffect(messages.size, isTyping) {
    if (autoFollow) {
      val target = (listState.layoutInfo.totalItemsCount - 1).coerceAtLeast(0)
      if (target > 0) listState.animateScrollToItem(target)
=======
  LaunchedEffect(messages.size) {
    if (messages.size > 1) {
      listState.animateScrollToItem(messages.size - 1)
>>>>>>> origin/main
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
<<<<<<< HEAD
    // Header content stays crisp above the fade overlay (zIndex 1).
    Box(
      modifier = Modifier
        .align(Alignment.TopCenter)
        .fillMaxWidth()
        .zIndex(1f)
    ) {
      val onlineColor = LocalHealthColors.current.success
      val headerStatus = when {
        isTyping -> "Thinking…"
        streamingMessageId != null -> "Writing…"
        speakingMessageId != null -> "Speaking…"
        else -> "AI health assistant"
      }
=======
    Surface(
      modifier = Modifier
        .align(Alignment.TopCenter)
        .fillMaxWidth(),
      shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 3.dp
    ) {
>>>>>>> origin/main
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .statusBarsPadding()
<<<<<<< HEAD
          .heightIn(min = 76.dp)
          .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        ScreenBackButton(onBack = onBackClick)
        Spacer(modifier = Modifier.width(4.dp))
        Box {
          AsyncImage(
            model = MEDIBOT_GIF_URI,
            contentDescription = "MediBot",
            imageLoader = gifImageLoader,
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .size(46.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primaryContainer)
              .border(
                width = 2.dp,
                brush = Brush.linearGradient(
                  listOf(
                    MaterialTheme.colorScheme.primary,
                    MaterialTheme.colorScheme.tertiary
                  )
                ),
                shape = CircleShape
              )
          )
          Box(
            modifier = Modifier
              .align(Alignment.BottomEnd)
              .size(12.dp)
              .clip(CircleShape)
              .background(if (isBusy) MaterialTheme.colorScheme.primary else onlineColor)
              .border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
          )
        }
=======
          .heightIn(min = 72.dp)
          .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        ScreenBackButton(onBack = onBackClick)
        Spacer(modifier = Modifier.width(6.dp))
        AsyncImage(
          model = MEDIBOT_GIF_URI,
          contentDescription = "MediBot",
          imageLoader = gifImageLoader,
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer)
        )
>>>>>>> origin/main
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "MediBot",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
          )
<<<<<<< HEAD
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (isBusy) MaterialTheme.colorScheme.primary else onlineColor)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = headerStatus,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
        Spacer(modifier = Modifier.width(4.dp))
        IconButton(
          onClick = { startNewChat() },
          modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.72f))
        ) {
          Icon(
            imageVector = Icons.Rounded.AddComment,
            contentDescription = "Start new chat",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(21.dp)
          )
        }
        Spacer(modifier = Modifier.width(2.dp))
=======
          Text(
            text = if (isTyping) "MediBot is thinking ..." else "Health information assistant",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
          )
        }
        Spacer(modifier = Modifier.width(4.dp))
>>>>>>> origin/main
        IconButton(
          onClick = {
            if (isHistoryPressed) return@IconButton
            if (!historyAnimationsEnabled) {
              onOpenHistory()
            } else {
              isHistoryPressed = true
              scope.launch {
                delay(120)
                onOpenHistory()
                isHistoryPressed = false
              }
            }
          },
          modifier = Modifier
<<<<<<< HEAD
            .size(46.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.72f))
=======
            .size(50.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f))
>>>>>>> origin/main
            .graphicsLayer {
              val scale = if (historyAnimationsEnabled) historyIconScale else 1f
              scaleX = scale
              scaleY = scale
            }
        ) {
          Icon(
<<<<<<< HEAD
            imageVector = Icons.Rounded.History,
            contentDescription = "Chat history",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(21.dp)
=======
            imageVector = Icons.Default.History,
            contentDescription = "Chat history",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
>>>>>>> origin/main
          )
        }
      }
    }

<<<<<<< HEAD
    // Frosted glass fade drawn above the message list but below the header content,
    // so messages fade out as they scroll underneath — mirrors the bottom composer bar.
    Box(
      modifier = Modifier
        .align(Alignment.TopCenter)
        .fillMaxWidth()
        .height(120.dp)
        .zIndex(0.5f)
        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
        .background(
          Brush.verticalGradient(
            0f to MaterialTheme.colorScheme.background.copy(alpha = 0.98f),
            0.6f to MaterialTheme.colorScheme.background.copy(alpha = 0.92f),
            0.82f to MaterialTheme.colorScheme.background.copy(alpha = 0.55f),
            1f to Color.Transparent
          )
        )
    )

    LazyColumn(
      state = listState,
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 120.dp, bottom = 140.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      itemsIndexed(messages, key = { _, msg -> msg.id }) { index, msg ->
=======
    LazyColumn(
      state = listState,
      modifier = Modifier
        .fillMaxSize()
        .padding(top = 112.dp, bottom = 104.dp),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      itemsIndexed(messages, key = { index, _ -> "chat-message-$index" }) { index, msg ->
>>>>>>> origin/main
        val isUser = msg.sender == ChatSender.PATIENT
        AnimatedVisibility(
          visible = true,
          enter = if (index == newestMessageIndex) {
            fadeIn(animationSpec = tween(180)) + slideInVertically(
              initialOffsetY = { it / 18 },
              animationSpec = tween(180, easing = FastOutSlowInEasing)
            )
          } else {
            EnterTransition.None
          },
          label = "newChatMessage"
        ) {
          if (isUser) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.End
            ) {
<<<<<<< HEAD
              Box(
                modifier = Modifier
                  .widthIn(max = 296.dp)
                  .clip(
                    RoundedCornerShape(
                      topStart = 20.dp,
                      topEnd = 20.dp,
                      bottomEnd = 5.dp,
                      bottomStart = 20.dp
                    )
                  )
                  .background(
                    Brush.linearGradient(
                      listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.tertiary
                      )
                    )
                  )
                  .pointerInput(msg.id) {
                    detectTapGestures(onLongPress = { copyToClipboard(msg.text) })
                  }
=======
              Surface(
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 4.dp, bottomStart = 20.dp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.widthIn(max = 290.dp)
>>>>>>> origin/main
              ) {
                Text(
                  text = msg.text,
                  color = MaterialTheme.colorScheme.onPrimary,
<<<<<<< HEAD
                  style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = ModernDisplayFontFamily,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 22.sp
                  ),
=======
                  style = MaterialTheme.typography.bodyLarge,
>>>>>>> origin/main
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)
                )
              }
            }
          } else {
<<<<<<< HEAD
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(end = 20.dp),
              horizontalArrangement = Arrangement.Start,
              verticalAlignment = Alignment.Top
            ) {
              AsyncImage(
                model = MEDIBOT_GIF_URI,
                contentDescription = "MediBot",
                imageLoader = gifImageLoader,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(30.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.primaryContainer)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Column(modifier = Modifier.weight(1f)) {
                Surface(
                  shape = RoundedCornerShape(
                    topStart = 5.dp,
                    topEnd = 20.dp,
                    bottomEnd = 20.dp,
                    bottomStart = 20.dp
                  ),
                  color = MaterialTheme.colorScheme.surface,
                  border = BorderStroke(
                    0.75.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                  ),
                  tonalElevation = 0.dp,
                  shadowElevation = 0.dp,
                  modifier = Modifier.pointerInput(msg.id) {
                    detectTapGestures(onLongPress = { copyToClipboard(msg.text) })
                  }
                ) {
                  Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)) {
                    if (msg.text.isNotBlank()) {
                      Text(
                        text = buildAiResponseText(
                          text = msg.text,
                          headingColor = MaterialTheme.colorScheme.onSurface
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.bodyLarge.copy(
                          fontFamily = ModernDisplayFontFamily,
                          fontWeight = FontWeight.Medium,
                          lineHeight = 22.sp
                        )
                      )
                    }
                    if (streamingMessageId == msg.id) {
                      Box(modifier = Modifier.padding(top = 2.dp)) {
                        BlinkingWritingCursor()
                      }
                    }
                  }
                }

                AnimatedVisibility(
                  visible = streamingMessageId != msg.id && msg.text.isNotBlank(),
=======
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                if (msg.text.isNotBlank()) {
                  Text(
                    text = buildAiResponseText(
                      text = msg.text,
                      headingColor = MaterialTheme.colorScheme.onSurface
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyLarge.copy(
                      fontFamily = ModernDisplayFontFamily,
                      fontWeight = FontWeight.Bold
                    )
                  )
                }
                AnimatedVisibility(
                  visible = streamingMessageIndex != index,
>>>>>>> origin/main
                  enter = fadeIn(animationSpec = tween(180)),
                  exit = fadeOut(animationSpec = tween(120))
                ) {
                  Row(
                    modifier = Modifier.padding(top = 6.dp),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Surface(
<<<<<<< HEAD
                      shape = RoundedCornerShape(percent = 50),
                      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                      border = BorderStroke(
                        0.75.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                      ),
                      tonalElevation = 0.dp,
                      shadowElevation = 0.dp
                    ) {
                      Row(
                        modifier = Modifier.padding(horizontal = 2.dp, vertical = 1.dp),
                        verticalAlignment = Alignment.CenterVertically
                      ) {
                        IconButton(
                          onClick = {
                            if (speakingMessageId == msg.id || isSpeechLoading) {
                              stopSpeech()
                            } else {
                              stopSpeech()
                              speakingMessageId = msg.id
                              isSpeechLoading = true
                              speechJob = scope.launch {
                                val audio = fetchSpeechAudio(context, msg.text)
                                if (!isActive) {
                                  audio?.delete()
                                  return@launch
                                }
                                isSpeechLoading = false
                                if (audio != null) {
                                  activeSpeechFile = audio
                                  val player = MediaPlayer()
                                  try {
                                    player.setDataSource(audio.absolutePath)
                                    player.setOnCompletionListener { mediaPlayer ->
                                      mediaPlayer.release()
                                      activeSpeechPlayer = null
                                      activeSpeechFile?.delete()
                                      activeSpeechFile = null
                                      speakingMessageId = null
                                    }
                                    player.setOnErrorListener { mediaPlayer, _, _ ->
                                      mediaPlayer.release()
                                      activeSpeechPlayer = null
                                      activeSpeechFile?.delete()
                                      activeSpeechFile = null
                                      speakingMessageId = null
                                      true
                                    }
                                    player.prepare()
                                    player.start()
                                    activeSpeechPlayer = player
                                  } catch (error: Exception) {
                                    runCatching { player.release() }
                                    activeSpeechPlayer = null
                                    activeSpeechFile?.delete()
                                    activeSpeechFile = null
                                    LocaleManager.speakAloud(context, msg.text) {
                                      speakingMessageId = null
                                    }
                                  }
                                } else {
                                  LocaleManager.speakAloud(context, msg.text) {
                                    speakingMessageId = null
                                  }
                                }
                              }
                            }
                          },
                          modifier = Modifier.size(38.dp)
                        ) {
                          when {
                            isSpeechLoading && speakingMessageId == msg.id -> CircularProgressIndicator(
                              modifier = Modifier.size(16.dp),
                              strokeWidth = 1.8.dp
                            )
                            speakingMessageId == msg.id -> Icon(
                              imageVector = Icons.Rounded.Stop,
                              contentDescription = "Stop response audio",
                              tint = MaterialTheme.colorScheme.error,
                              modifier = Modifier.size(18.dp)
                            )
                            else -> Icon(
                              imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                              contentDescription = "Read response aloud",
                              tint = MaterialTheme.colorScheme.primary,
                              modifier = Modifier.size(18.dp)
                            )
                          }
                        }
                        IconButton(
                          onClick = { copyToClipboard(msg.text) },
                          modifier = Modifier.size(38.dp)
                        ) {
                          Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy response",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                          )
                        }
                        IconButton(
                          onClick = {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                              type = "text/plain"
                              putExtra(Intent.EXTRA_TEXT, msg.text)
                            }
                            context.startActivity(
                              Intent.createChooser(shareIntent, "Share MediBot response")
                            )
                          },
                          enabled = msg.text.isNotBlank(),
                          modifier = Modifier.size(38.dp)
                        ) {
                          Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share response",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                          )
                        }
=======
                      shape = RoundedCornerShape(AppRadius.control),
                      color = MaterialTheme.colorScheme.surface,
                      border = BorderStroke(
                        0.75.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                      ),
                      tonalElevation = 0.dp,
                      modifier = Modifier.size(40.dp)
                    ) {
                      IconButton(
                        onClick = {
                          if (speakingMessageIndex == index || isSpeechLoading) {
                            stopSpeech()
                          } else {
                            stopSpeech()
                            speakingMessageIndex = index
                            isSpeechLoading = true
                            speechJob = scope.launch {
                              val audio = fetchSpeechAudio(context, msg.text)
                              if (!isActive) {
                                audio?.delete()
                                return@launch
                              }
                              isSpeechLoading = false
                              if (audio != null) {
                                activeSpeechFile = audio
                                val player = MediaPlayer()
                                try {
                                  player.setDataSource(audio.absolutePath)
                                  player.setOnCompletionListener { mediaPlayer ->
                                    mediaPlayer.release()
                                    activeSpeechPlayer = null
                                    activeSpeechFile?.delete()
                                    activeSpeechFile = null
                                    speakingMessageIndex = null
                                  }
                                  player.setOnErrorListener { mediaPlayer, _, _ ->
                                    mediaPlayer.release()
                                    activeSpeechPlayer = null
                                    activeSpeechFile?.delete()
                                    activeSpeechFile = null
                                    speakingMessageIndex = null
                                    true
                                  }
                                  player.prepare()
                                  player.start()
                                  activeSpeechPlayer = player
                                } catch (error: Exception) {
                                  runCatching { player.release() }
                                  activeSpeechPlayer = null
                                  activeSpeechFile?.delete()
                                  activeSpeechFile = null
                                  LocaleManager.speakAloud(context, msg.text) {
                                    speakingMessageIndex = null
                                  }
                                }
                              } else {
                                LocaleManager.speakAloud(context, msg.text) {
                                  speakingMessageIndex = null
                                }
                              }
                            }
                          }
                        },
                        modifier = Modifier.size(40.dp)
                      ) {
                        when {
                          isSpeechLoading && speakingMessageIndex == index -> CircularProgressIndicator(
                            modifier = Modifier.size(17.dp),
                            strokeWidth = 1.8.dp
                          )
                          speakingMessageIndex == index -> Icon(
                            imageVector = Icons.Filled.Stop,
                            contentDescription = "Stop response audio",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(17.dp)
                          )
                          else -> Icon(
                            painter = painterResource(R.drawable.voice),
                            contentDescription = "Read response aloud",
                            modifier = Modifier.size(17.dp)
                          )
                        }
                      }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                      shape = RoundedCornerShape(AppRadius.control),
                      color = MaterialTheme.colorScheme.surface,
                      border = BorderStroke(
                        0.75.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                      ),
                      tonalElevation = 0.dp,
                      modifier = Modifier.size(40.dp)
                    ) {
                      IconButton(
                        onClick = {
                          val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, msg.text)
                          }
                          context.startActivity(
                            Intent.createChooser(shareIntent, "Share MediBot response")
                          )
                        },
                        enabled = msg.text.isNotBlank(),
                        modifier = Modifier.size(40.dp)
                      ) {
                        Icon(
                          imageVector = Icons.Filled.Share,
                          contentDescription = "Share response",
                          tint = MaterialTheme.colorScheme.primary,
                          modifier = Modifier.size(17.dp)
                        )
>>>>>>> origin/main
                      }
                    }
                  }
                }
              }
            }
          }
        }
<<<<<<< HEAD
      }
=======
>>>>>>> origin/main

      if (isTyping) {
        item(key = "thinking-indicator") {
          AnimatedVisibility(
            visible = true,
            enter = fadeIn(animationSpec = tween(160)) + expandVertically(
              animationSpec = tween(180, easing = FastOutSlowInEasing)
            ),
            label = "thinkingIndicator"
          ) {
            ModernAiThinkingBubble(gifImageLoader = gifImageLoader)
          }
        }
      }
    }

    // Pinned input area - stays at the bottom, directly above the keyboard
<<<<<<< HEAD
    Box(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
    ) {
      Box(
        modifier = Modifier
          .matchParentSize()
          .background(
            Brush.verticalGradient(
              listOf(
                Color.Transparent,
                MaterialTheme.colorScheme.background.copy(alpha = 0.92f),
                MaterialTheme.colorScheme.background
              )
            )
          )
      )
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .imePadding()
          .navigationBarsPadding()
          .padding(horizontal = 14.dp, vertical = 6.dp)
      ) {
        AnimatedVisibility(
          visible = !isAtBottom && messages.isNotEmpty(),
          enter = fadeIn(animationSpec = tween(140)) + expandVertically(
            animationSpec = tween(180, easing = FastOutSlowInEasing)
          ),
          exit = fadeOut(animationSpec = tween(100)) + shrinkVertically(
            animationSpec = tween(140)
          ),
          label = "jumpToLatest"
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.End
          ) {
            Surface(
              onClick = { jumpToLatest() },
              shape = RoundedCornerShape(percent = 50),
              color = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
              shadowElevation = 6.dp
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.Rounded.KeyboardArrowDown,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = when {
                    unreadCount == 0 -> "Jump to latest"
                    unreadCount == 1 -> "1 new message"
                    else -> "$unreadCount new messages"
                  },
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.SemiBold
=======
    Column(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
      // Dynamic Suggestion Questions floating horizontally in a modern row directly above input
      val currentSuggestions = remember(messages.size, isTyping) {
        val lastBotMsg = messages.lastOrNull { it.sender == ChatSender.AI_DOCTOR_ASSISTANT && it.actionButtons.isNotEmpty() }
        if (lastBotMsg != null && lastBotMsg.actionButtons.isNotEmpty()) {
          lastBotMsg.actionButtons.map { action ->
            val label = if (action.length > 24) action.take(21) + "..." else action
            label to action
          }
        } else {
          commonQuestions
        }
      }

      AnimatedVisibility(
        visible = currentSuggestions.isNotEmpty() && !isTyping && !isInputFocused,
        enter = fadeIn(animationSpec = tween(160)) + expandVertically(
          animationSpec = tween(180, easing = FastOutSlowInEasing)
        ),
        exit = fadeOut(animationSpec = tween(120)) + shrinkVertically(animationSpec = tween(150)),
        label = "chatSuggestions"
      ) {
        LazyRow(
          modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
          items(currentSuggestions) { (chipLabel, promptQuery) ->
            Surface(
              shape = RoundedCornerShape(percent = 50),
              color = MaterialTheme.colorScheme.surfaceVariant,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier.clickable { sendMessage(promptQuery) }
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.Default.AutoAwesome,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = chipLabel,
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1
>>>>>>> origin/main
                )
              }
            }
          }
        }
<<<<<<< HEAD

        // Dynamic suggestion prompts floating horizontally above the composer.
        val currentSuggestions = remember(
          messages.size,
          isTyping,
          messages.lastOrNull()?.actionButtons
        ) {
          val lastBotMsg = messages.lastOrNull {
            it.sender == ChatSender.AI_DOCTOR_ASSISTANT && it.actionButtons.isNotEmpty()
          }
          if (lastBotMsg != null) {
            lastBotMsg.actionButtons.map { action ->
              val label = if (action.length > 24) action.take(21) + "..." else action
              label to action
            }
          } else {
            commonQuestions
          }
        }

        AnimatedVisibility(
          visible = currentSuggestions.isNotEmpty() && !isBusy && !isInputFocused,
          enter = fadeIn(animationSpec = tween(160)) + expandVertically(
            animationSpec = tween(180, easing = FastOutSlowInEasing)
          ),
          exit = fadeOut(animationSpec = tween(120)) + shrinkVertically(animationSpec = tween(150)),
          label = "chatSuggestions"
        ) {
          LazyRow(
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
          ) {
            items(currentSuggestions) { (chipLabel, promptQuery) ->
              Surface(
                shape = RoundedCornerShape(percent = 50),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(
                  0.75.dp,
                  MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                ),
                modifier = Modifier.clickable { sendMessage(promptQuery) }
              ) {
                Row(
                  modifier = Modifier.padding(start = 6.dp, end = 13.dp, top = 6.dp, bottom = 6.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Box(
                    modifier = Modifier
                      .size(22.dp)
                      .clip(CircleShape)
                      .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.AutoAwesome,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(12.dp)
                    )
                  }
                  Spacer(modifier = Modifier.width(7.dp))
                  Text(
                    text = chipLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                  )
                }
              }
            }
          }
        }

        // Modern single-surface composer with auto-growing input.
        Surface(
          shape = RoundedCornerShape(28.dp),
          color = MaterialTheme.colorScheme.surface,
          border = BorderStroke(
            1.dp,
            if (isInputFocused) {
              MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
            } else {
              MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            }
          ),
          tonalElevation = 0.dp,
          shadowElevation = 8.dp,
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(start = 4.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.Bottom
          ) {
            IconButton(
              onClick = {
                scope.launch {
                  snackbarHostState.showSnackbar("Photo attachment is coming soon")
                }
              },
              modifier = Modifier.size(44.dp)
            ) {
              Icon(
                imageVector = Icons.Rounded.AddPhotoAlternate,
                contentDescription = "Attach a photo (coming soon)",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(21.dp)
              )
            }

            BasicTextField(
              value = inputText,
              onValueChange = { inputText = it },
              modifier = Modifier
                .weight(1f)
                .heightIn(min = 44.dp, max = 120.dp)
                .padding(vertical = 11.dp)
                .onFocusChanged { isInputFocused = it.isFocused },
              textStyle = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 15.sp,
                lineHeight = 21.sp,
                fontFamily = ModernDisplayFontFamily,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
              ),
              cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
              maxLines = 4,
              keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Send),
              keyboardActions = KeyboardActions(
                onSend = { if (inputText.isNotBlank()) sendMessage(inputText) }
              ),
              decorationBox = { innerTextField ->
                Box {
                  if (inputText.isBlank()) {
                    Text(
                      text = "Message MediBot…",
                      fontSize = 14.sp,
                      fontFamily = ModernDisplayFontFamily,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                  }
                  innerTextField()
                }
              }
            )

            Spacer(modifier = Modifier.width(4.dp))

            Box(
              modifier = Modifier.size(46.dp),
              contentAlignment = Alignment.Center
            ) {
              if (isBusy) {
                IconButton(
                  onClick = { stopGenerating() },
                  modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.errorContainer)
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Stop,
                    contentDescription = "Stop generating",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(19.dp)
                  )
                }
              } else {
                IconButton(
                  onClick = { sendMessage(inputText) },
                  enabled = inputText.isNotBlank(),
                  modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                      if (inputText.isNotBlank()) {
                        Brush.linearGradient(
                          listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.tertiary
                          )
                        )
                      } else {
                        SolidColor(MaterialTheme.colorScheme.surfaceVariant)
                      }
                    )
                ) {
                  Icon(
                    imageVector = Icons.Rounded.ArrowUpward,
                    contentDescription = "Send message",
                    tint = if (inputText.isNotBlank()) {
                      MaterialTheme.colorScheme.onPrimary
                    } else {
                      MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                    },
                    modifier = Modifier.size(20.dp)
                  )
                }
              }
            }
          }
        }
      }
    }

    SnackbarHost(
      hostState = snackbarHostState,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(start = 16.dp, end = 16.dp, bottom = 132.dp)
    )
=======
      }

      // Slim modern composer: one flat surface, no nested text-field outline.
      Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
          0.75.dp,
          MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        ),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
          verticalAlignment = Alignment.CenterVertically
        ) {
          OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            placeholder = {
              Text(
                "Ask HealthPulse AI anything...",
                fontSize = 13.5.sp,
                fontFamily = ModernDisplayFontFamily,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
              )
            },
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .onFocusChanged { isInputFocused = it.isFocused },
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { sendMessage(inputText) }),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = Color.Transparent,
              unfocusedBorderColor = Color.Transparent,
              focusedContainerColor = Color.Transparent,
              unfocusedContainerColor = Color.Transparent,
              focusedTextColor = MaterialTheme.colorScheme.onSurface,
              unfocusedTextColor = MaterialTheme.colorScheme.onSurface
            )
          )

          Spacer(modifier = Modifier.width(6.dp))

          // Slim send control with a 48dp touch target and a smaller visual pill.
          Box(
            modifier = Modifier.size(48.dp),
            contentAlignment = Alignment.Center
          ) {
            IconButton(
              onClick = { sendMessage(inputText) },
              enabled = inputText.isNotBlank() && !isTyping,
              modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(
                  if (inputText.isNotBlank()) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = "Send",
                tint = if (inputText.isNotBlank()) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(17.dp)
              )
            }
          }
        }
      }
    }
>>>>>>> origin/main

  }
}

@Composable
private fun BlinkingWritingCursor() {
  val animationsEnabled = rememberSystemAnimationsEnabled()
  val infiniteTransition = rememberInfiniteTransition(label = "writingCursor")
  val alpha by infiniteTransition.animateFloat(
    initialValue = if (animationsEnabled) 0.25f else 0.85f,
    targetValue = if (animationsEnabled) 1f else 0.85f,
    animationSpec = infiniteRepeatable<Float>(
      animation = tween<Float>(
        durationMillis = if (animationsEnabled) 520 else 0,
        easing = FastOutSlowInEasing
      ),
      repeatMode = RepeatMode.Reverse
    ),
    label = "cursorAlpha"
  )
  Box(
    modifier = Modifier
      .padding(start = 4.dp, bottom = 4.dp)
      .size(width = 7.dp, height = 16.dp)
      .graphicsLayer { this.alpha = alpha }
      .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp))
  )
}

@Composable
private fun ModernAiThinkingBubble(gifImageLoader: ImageLoader) {
  val animationsEnabled = rememberSystemAnimationsEnabled()
  val infiniteTransition = rememberInfiniteTransition(label = "thinkingDots")

  fun dotSpec(delayMillis: Int) = infiniteRepeatable<Float>(
    animation = tween<Float>(
      durationMillis = if (animationsEnabled) AppMotion.State * 3 else 0,
      delayMillis = if (animationsEnabled) delayMillis else 0,
      easing = FastOutSlowInEasing
    ),
    repeatMode = RepeatMode.Reverse
  )

  val dot1Alpha by infiniteTransition.animateFloat(
    initialValue = if (animationsEnabled) 0.25f else 0.72f,
    targetValue = if (animationsEnabled) 1f else 0.72f,
    animationSpec = dotSpec(0),
    label = "dot1"
  )
  val dot2Alpha by infiniteTransition.animateFloat(
    initialValue = if (animationsEnabled) 0.25f else 0.88f,
    targetValue = if (animationsEnabled) 1f else 0.88f,
    animationSpec = dotSpec(150),
    label = "dot2"
  )
  val dot3Alpha by infiniteTransition.animateFloat(
    initialValue = if (animationsEnabled) 0.25f else 0.72f,
    targetValue = if (animationsEnabled) 1f else 0.72f,
    animationSpec = dotSpec(300),
    label = "dot3"
  )

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = AppSpacing.xs)
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(bottom = AppSpacing.xs)
    ) {
      AsyncImage(
        model = MEDIBOT_GIF_URI,
        contentDescription = "MediBot is thinking",
        imageLoader = gifImageLoader,
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .size(30.dp)
          .clip(RoundedCornerShape(AppRadius.control))
          .background(MaterialTheme.colorScheme.primaryContainer)
      )
      Spacer(modifier = Modifier.width(AppSpacing.sm))
      Column {
        Text(
          text = "MediBot is thinking",
          fontFamily = ModernDisplayFontFamily,
          fontSize = 12.5.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary
        )
        Text(
          text = "Preparing a careful response",
          fontFamily = ModernDisplayFontFamily,
          fontSize = 10.5.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    Surface(
      shape = RoundedCornerShape(
        topStart = 6.dp,
        topEnd = AppRadius.section,
        bottomEnd = AppRadius.section,
        bottomStart = AppRadius.section
      ),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(
        0.75.dp,
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
      ),
      tonalElevation = 0.dp,
      shadowElevation = 0.dp
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        listOf(dot1Alpha, dot2Alpha, dot3Alpha).forEach { alpha ->
          Box(
            modifier = Modifier
              .size(6.dp)
              .graphicsLayer { this.alpha = alpha }
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary)
          )
        }
      }
    }
  }
}

@Preview(showBackground = true, showSystemUi = true, name = "Medical AI Chat")
@Composable
fun MedicalAiChatScreenPreview() {
  HackathonAppTheme {
    MedicalAiChatScreen()
  }
}
