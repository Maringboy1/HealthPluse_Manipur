package com.example.hackathon.ui.patient

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.hackathon.data.HealthDataManager
import com.example.hackathon.data.firebase.FirebaseHealthRepository
import com.example.hackathon.data.model.CareCaseStatus
import com.example.hackathon.data.model.SharedCase
import com.example.hackathon.data.voice.AudioNoteRecorder
import com.example.hackathon.ui.animation.scrollReveal
import com.example.hackathon.ui.shared.HealthSecondaryButton
import com.example.hackathon.ui.shared.HealthSectionHeader
import com.example.hackathon.ui.shared.HealthStateCard
import com.example.hackathon.ui.shared.HealthStatusPill
import com.example.hackathon.ui.shared.HealthSurfaceCard
import com.example.hackathon.ui.shared.HealthTone
import com.example.hackathon.ui.shared.ModernScreenHeader
import com.example.hackathon.ui.theme.AppMotion
import com.example.hackathon.ui.theme.AppRadius
import com.example.hackathon.ui.theme.AppSpacing
import com.example.hackathon.ui.theme.AppTouchTarget
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import com.example.hackathon.ui.theme.rememberSystemAnimationsEnabled
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object SeenUpdatesStore {
  private const val PREFS_NAME = "healthpulse_seen_updates"
  private const val SEEN_KEYS = "seen_keys"

  private fun preferences(context: Context) =
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private fun hasReply(sharedCase: SharedCase): Boolean =
    !sharedCase.isRevoked &&
      (providerReplyText(sharedCase).isNotBlank() || sharedCase.providerVoiceReplyUrl.isNotBlank())

  private fun updateKey(sharedCase: SharedCase): String = listOf(
    sharedCase.patientId,
    sharedCase.id,
    sharedCase.doctorReply,
    sharedCase.providerVoiceReplyUrl,
    sharedCase.replyProviderName,
    sharedCase.replyProviderRole
  ).joinToString("|")

  fun unseenCount(context: Context, cases: List<SharedCase>): Int {
    val seen = preferences(context).getStringSet(SEEN_KEYS, emptySet()).orEmpty()
    return cases.count { hasReply(it) && updateKey(it) !in seen }
  }

  /** Marks one specific update as seen. Never call this from screen composition. */
  fun markSeen(context: Context, sharedCase: SharedCase) {
    if (!hasReply(sharedCase)) return
    val preferences = preferences(context)
    val seen = preferences.getStringSet(SEEN_KEYS, emptySet()).orEmpty().toMutableSet()
    seen.add(updateKey(sharedCase))
    preferences.edit().putStringSet(SEEN_KEYS, seen).apply()
  }

  fun markAllSeen(context: Context, cases: List<SharedCase>) {
    val withReplies = cases.filter(::hasReply)
    if (withReplies.isEmpty()) return
    val preferences = preferences(context)
    val seen = preferences.getStringSet(SEEN_KEYS, emptySet()).orEmpty().toMutableSet()
    withReplies.forEach { seen.add(updateKey(it)) }
    preferences.edit().putStringSet(SEEN_KEYS, seen).apply()
  }
}

@Composable
fun PatientNotificationsScreen(
  onBackClick: () -> Unit = {},
  onUpdateSeen: () -> Unit = {}
) {
  val profile by HealthDataManager.patientProfile.collectAsState()
  val sharedCases by HealthDataManager.sharedCases.collectAsState()
  val repository = remember { FirebaseHealthRepository() }

  DisposableEffect(profile.uid) {
    val registration = if (profile.uid.isBlank()) null else {
      repository.observeSharedCasesForPatient(
        patientId = profile.uid,
        onUpdate = HealthDataManager::replacePatientSharedCases,
        onError = {}
      )
    }
    onDispose { registration?.remove() }
  }

  val updates = remember(sharedCases) {
    sharedCases
      .filterNot { it.isRevoked }
      .sortedByDescending { it.createdAt }
  }
  val appContext = LocalContext.current.applicationContext
  LaunchedEffect(updates) {
    if (updates.isEmpty()) return@LaunchedEffect
    SeenUpdatesStore.markAllSeen(appContext, updates)
    onUpdateSeen()
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    ModernScreenHeader(
      title = "Updates",
      subtitle = if (updates.isEmpty()) null else "${updates.size} shared",
      onBack = onBackClick
    )

    LazyColumn(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
      contentPadding = androidx.compose.foundation.layout.PaddingValues(
        start = AppSpacing.lg,
        end = AppSpacing.lg,
        top = AppSpacing.md,
        bottom = 96.dp
      )
    ) {
      if (updates.isEmpty()) {
        item {
          HealthStateCard(
            title = "No updates yet",
            message = "Doctor and ASHA replies will appear here.",
            icon = Icons.Default.Notifications,
            tone = HealthTone.NEUTRAL,
            modifier = Modifier.scrollReveal()
          )
        }
      } else {
        item {
          HealthSectionHeader(
            title = "Care updates",
            subtitle = "Replies shared by your care team"
          )
        }
        items(updates, key = { it.id }) { sharedCase ->
          SharedCaseHistoryCard(
            sharedCase = sharedCase,
            onUpdateSeen = onUpdateSeen
          )
        }
      }
    }
  }
}

@Composable
private fun SharedCaseHistoryCard(
  sharedCase: SharedCase,
  onUpdateSeen: () -> Unit
) {
  val appContext = LocalContext.current
  val status = careCaseStatusFor(sharedCase)
  val hasReply = providerReplyText(sharedCase).isNotBlank() || sharedCase.providerVoiceReplyUrl.isNotBlank()
  val recipients = listOfNotNull(
    sharedCase.doctorName.takeIf(String::isNotBlank)?.let { "Dr. $it" },
    sharedCase.ashaName.takeIf(String::isNotBlank)?.let { "ASHA $it" }
  ).joinToString(" · ").ifBlank { "Care team" }
  val summary = sharedCase.chiefComplaint.takeIf(String::isNotBlank)
    ?: sharedCase.sharedNotes.firstOrNull()?.transcriptText?.takeIf(String::isNotBlank)
    ?: sharedCase.sharedNotes.firstOrNull()?.typedText?.takeIf(String::isNotBlank)

  HealthSurfaceCard(modifier = Modifier, tonalElevation = 0.dp) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = shortDateTimeLabel(sharedCase.createdAt),
        fontFamily = ModernDisplayFontFamily,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f, fill = false)
      )
      Spacer(modifier = Modifier.width(AppSpacing.sm))
      HealthStatusPill(text = status.label, tone = statusTone(status))
    }

    Text(
      text = recipients,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(top = AppSpacing.xs)
    )

    if (summary != null) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = AppSpacing.md)
      ) {
        Box(
          modifier = Modifier
            .width(3.dp)
            .heightIn(min = 36.dp)
            .background(
              MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
              RoundedCornerShape(percent = 50)
            )
        )
        Spacer(modifier = Modifier.width(AppSpacing.md))
        Text(
          text = summary.trim(),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 3,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )
      }
    }

    if (hasReply) {
      ProviderReplyCard(
        sharedCase = sharedCase,
        modifier = Modifier.padding(top = AppSpacing.md),
        onOpened = {
          SeenUpdatesStore.markSeen(appContext, sharedCase)
          onUpdateSeen()
        }
      )
    } else {
      HealthStatusPill(
        text = "Awaiting reply",
        tone = HealthTone.NEUTRAL,
        modifier = Modifier.padding(top = AppSpacing.md)
      )
    }
  }
}

private fun careCaseStatusFor(sharedCase: SharedCase): CareCaseStatus =
  CareCaseStatus.from(sharedCase)

private fun statusTone(status: CareCaseStatus): HealthTone = when (status) {
  CareCaseStatus.WAITING -> HealthTone.WARNING
  CareCaseStatus.FAILED -> HealthTone.DANGER
  CareCaseStatus.SENT_TO_CLOUD -> HealthTone.INFO
  CareCaseStatus.REVIEWED -> HealthTone.SUCCESS
}

@Composable
fun ProviderReplyCard(
  sharedCase: SharedCase,
  modifier: Modifier = Modifier,
  onOpened: () -> Unit = {}
) {
  val context = LocalContext.current
  val motionEnabled = rememberSystemAnimationsEnabled()
  var replyVisible by remember { mutableStateOf(false) }
  val replyText = providerReplyText(sharedCase)
  val hasVoiceReply = sharedCase.providerVoiceReplyUrl.isNotBlank()
  val providerName = replyProviderTitle(sharedCase)
  val providerRole = replyProviderRole(sharedCase)
  val isDoctorReply = providerRole == "Doctor"
  val replyAccent = if (isDoctorReply) {
    MaterialTheme.colorScheme.primary
  } else {
    MaterialTheme.colorScheme.secondary
  }
  val replyContainer = if (isDoctorReply) {
    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
  } else {
    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
  }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .background(replyContainer, RoundedCornerShape(AppRadius.card))
      .border(
        BorderStroke(1.dp, replyAccent.copy(alpha = if (isDoctorReply) 0.35f else 0.22f)),
        RoundedCornerShape(AppRadius.card)
      )
      .padding(AppSpacing.md),
    verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Surface(
        shape = RoundedCornerShape(AppRadius.control),
        color = replyAccent.copy(alpha = 0.12f),
        contentColor = replyAccent
      ) {
        Text(
          text = if (isDoctorReply) "DOCTOR REPLY" else "PROVIDER REPLY",
          fontFamily = ModernDisplayFontFamily,
          fontWeight = FontWeight.ExtraBold,
          style = MaterialTheme.typography.labelSmall,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs)
        )
      }
      HealthStatusPill(
        text = providerRole,
        tone = if (isDoctorReply) HealthTone.INFO else HealthTone.NEUTRAL
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
    ) {
      Surface(
        modifier = Modifier.size(36.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
        contentColor = replyAccent
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = if (providerRole == "ASHA worker") Icons.Default.Person else Icons.Default.Description,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
          )
        }
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = providerName,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = shortDateTimeLabel(sharedCase.createdAt),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    HealthSecondaryButton(
      text = if (replyVisible) "Hide reply" else "View reply",
      onClick = {
        if (!replyVisible) onOpened()
        replyVisible = !replyVisible
      },
      tonal = true,
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = AppTouchTarget.dp)
    )

    AnimatedVisibility(
      visible = replyVisible,
      enter = if (motionEnabled) {
        fadeIn(animationSpec = tween(AppMotion.State, easing = FastOutSlowInEasing)) +
          expandVertically(animationSpec = tween(AppMotion.State, easing = FastOutSlowInEasing))
      } else {
        EnterTransition.None
      },
      exit = if (motionEnabled) {
        fadeOut(animationSpec = tween(AppMotion.Press, easing = FastOutSlowInEasing)) +
          shrinkVertically(animationSpec = tween(AppMotion.Press, easing = FastOutSlowInEasing))
      } else {
        ExitTransition.None
      }
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        if (replyText.isNotBlank()) {
          SelectionContainer {
            Text(
              text = replyText,
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurface
            )
          }
        }

        if (hasVoiceReply) {
          HealthSecondaryButton(
            text = if (sharedCase.providerVoiceReplyDurationSec > 0) {
              "Play voice · ${sharedCase.providerVoiceReplyDurationSec}s"
            } else {
              "Play voice prescription"
            },
            onClick = {
              try {
                AudioNoteRecorder.playUrl(context, sharedCase.providerVoiceReplyUrl)
              } catch (error: Exception) {
                Toast.makeText(context, "Voice prescription could not be played.", Toast.LENGTH_SHORT).show()
              }
            },
            leadingIcon = Icons.Default.PlayArrow,
            modifier = Modifier.fillMaxWidth()
          )
        }
      }
    }

    Text(
      text = "Prescription message only. Collect medicines at a pharmacy or clinic.",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
  }
}

private fun providerReplyText(sharedCase: SharedCase): String {
  val reply = sharedCase.doctorReply.trim()
  return if (reply.equals("Voice prescription", ignoreCase = true)) "" else reply
}

private fun replyProviderTitle(sharedCase: SharedCase): String {
  val name = sharedCase.replyProviderName.trim()
    .ifBlank { sharedCase.doctorName.trim() }
    .ifBlank { sharedCase.ashaName.trim() }
    .ifBlank { "Care team" }
  return when (replyProviderRole(sharedCase)) {
    "Doctor" -> if (name.startsWith("Dr.", ignoreCase = true)) name else "Dr. $name"
    "ASHA worker" -> if (name.startsWith("ASHA", ignoreCase = true)) name else "ASHA $name"
    else -> name
  }
}

private fun replyProviderRole(sharedCase: SharedCase): String {
  val storedRole = sharedCase.replyProviderRole.trim()
  if (storedRole.isNotBlank()) {
    return when {
      storedRole.contains("doctor", ignoreCase = true) -> "Doctor"
      storedRole.contains("asha", ignoreCase = true) -> "ASHA worker"
      else -> "Care team"
    }
  }
  return when {
    sharedCase.doctorName.isNotBlank() -> "Doctor"
    sharedCase.ashaName.isNotBlank() -> "ASHA worker"
    else -> "Care team"
  }
}

private fun shortDateTimeLabel(timestamp: Long): String {
  if (timestamp <= 0L) return "No date"
  return SimpleDateFormat("d MMM · HH:mm", Locale.getDefault()).format(Date(timestamp))
}
