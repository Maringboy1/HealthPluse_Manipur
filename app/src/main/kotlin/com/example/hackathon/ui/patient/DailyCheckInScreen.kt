package com.example.hackathon.ui.patient
import com.example.hackathon.ui.theme.LocalHealthColors

import com.example.hackathon.ui.shared.ScreenBackButton

import android.Manifest
import android.content.pm.PackageManager
import android.content.Intent
import android.net.Uri
import android.os.SystemClock
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons

import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.North
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SentimentDissatisfied
import androidx.compose.material.icons.filled.SentimentNeutral
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material.icons.filled.Sick
import androidx.compose.material.icons.filled.SouthEast
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.TripOrigin
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.example.hackathon.ui.shared.SpeakerGifButton
<<<<<<< HEAD
=======
import androidx.compose.material3.LinearProgressIndicator
>>>>>>> origin/main
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import com.example.hackathon.ui.theme.ModernThemeToggleButton
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.hackathon.R
import com.example.hackathon.data.HealthDataManager
import com.example.hackathon.data.localization.LocaleManager
import com.example.hackathon.data.permission.PermissionManager
import com.example.hackathon.data.model.DailyHealthLog
import com.example.hackathon.data.model.DoctorVisitSummary
import com.example.hackathon.data.model.PatientNote
import com.example.hackathon.data.question.AdaptiveQuestion
import com.example.hackathon.data.question.QuestionRepository
import com.example.hackathon.data.safety.RedFlagCheckResult
import com.example.hackathon.data.safety.RedFlagRules
import com.example.hackathon.data.voice.AudioNoteRecorder
import com.example.hackathon.data.voice.DailyCheckInAudioUploader
import com.example.hackathon.data.voice.DeviceSpeechToTextManager
import com.example.hackathon.data.voice.SpeechToTextOutcome
import com.example.hackathon.data.voice.SpeechToTextPolicy
import com.example.hackathon.data.voice.VoiceAssistantManager
import com.example.hackathon.data.voice.VoiceFirstCheckInUploader
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import com.example.hackathon.util.formatFeelings
import com.example.hackathon.util.hasUrgentFeeling
import com.example.hackathon.util.parseFeelings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

enum class CheckInStep {
  FEELING_SELECT,
  BLOOD_PRESSURE_STROKE,
  PROBLEM_SELECT,
  FEEL_FINE_WELLBEING,
  COMMON_QUESTIONS,
  ADAPTIVE_QUESTION,
  RED_FLAG_INTERCEPT,
  TRIAGE_RESULT,
  NOTES_OPTIONAL,
  SUMMARY_CONFIRM
}

/** Upload status for a voice-only note. Never set to SENT before upload succeeds. */
enum class VoiceFirstUploadState {
  NOT_SAVED,
  SAVED_ON_PHONE,
  UPLOADING,
  SENT_TO_CLOUD,
  UPLOAD_FAILED
}

data class HealthProblemTile(
  val id: String,
  val titleKey: String,
  val defaultLabel: String,
  val icon: ImageVector,
  val iconColor: Color,
  val containerColor: Color,
  val isFeelFine: Boolean = false
)

@Composable
private fun CheckInQuestionCard(
  eyebrow: String,
  question: String,
  helper: String? = null,
  accent: Color = MaterialTheme.colorScheme.primary,
  icon: ImageVector = Icons.Default.CheckCircle,
  content: @Composable ColumnScope.() -> Unit
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      tonalElevation = 1.dp
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(23.dp))
          }
          Spacer(modifier = Modifier.width(10.dp))
          Surface(
            color = accent.copy(alpha = 0.13f),
            shape = RoundedCornerShape(percent = 50),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.24f))
          ) {
            Text(
              text = eyebrow,
              fontFamily = ModernDisplayFontFamily,
              fontSize = 11.sp,
              fontWeight = FontWeight.ExtraBold,
              color = accent,
              letterSpacing = 0.3.sp,
              modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
            )
          }
        }
        Text(
          text = question,
          fontFamily = ModernDisplayFontFamily,
          fontSize = 22.sp,
          fontWeight = FontWeight.ExtraBold,
          color = MaterialTheme.colorScheme.onSurface,
          lineHeight = 29.sp,
          letterSpacing = (-0.3).sp
        )
        if (!helper.isNullOrBlank()) {
          Text(
            text = helper,
            fontFamily = ModernDisplayFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 18.sp
          )
        }
      }
    }
    content()
  }
}

@Composable
private fun ModernYesNoButtons(onAnswer: (Boolean) -> Unit) {
  val selectedContentColor = MaterialTheme.colorScheme.onPrimary
  Row(
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
  ) {
    Button(
      onClick = { onAnswer(true) },
      shape = RoundedCornerShape(18.dp),
      colors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = selectedContentColor
      ),
      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
      modifier = Modifier.weight(1f).height(64.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(selectedContentColor.copy(alpha = 0.16f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            Icons.Default.Check,
            contentDescription = null,
            tint = selectedContentColor,
            modifier = Modifier.size(17.dp)
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.Start) {
          Text(
            "Yes",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
          )
          Text(
            "I have this now",
            fontFamily = ModernDisplayFontFamily,
            fontSize = 10.sp,
            color = selectedContentColor.copy(alpha = 0.82f)
          )
        }
      }
    }
    OutlinedButton(
      onClick = { onAnswer(false) },
      shape = RoundedCornerShape(18.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)),
      colors = ButtonDefaults.outlinedButtonColors(
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        contentColor = MaterialTheme.colorScheme.onSurface
      ),
      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
      modifier = Modifier.weight(1f).height(64.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            Icons.Default.Close,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(17.dp)
          )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.Start) {
          Text(
            "No",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
          )
          Text(
            "I do not have this",
            fontFamily = ModernDisplayFontFamily,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }
  }
}

@Composable
private fun ModernBinaryAnswerButtons(onAnswer: (String) -> Unit) {
  Row(
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
  ) {
    Button(
      onClick = { onAnswer("yes") },
      shape = RoundedCornerShape(18.dp),
      colors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
      ),
      contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
      modifier = Modifier.weight(1f).height(64.dp)
    ) {
      Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(20.dp))
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        "YES",
        fontFamily = ModernDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp
      )
    }
    OutlinedButton(
      onClick = { onAnswer("no") },
      shape = RoundedCornerShape(18.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)),
      colors = ButtonDefaults.outlinedButtonColors(
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        contentColor = MaterialTheme.colorScheme.onSurface
      ),
      contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
      modifier = Modifier.weight(1f).height(64.dp)
    ) {
      Icon(Icons.Default.Close, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        "NO",
        fontFamily = ModernDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp
      )
    }
  }
}

@Composable
private fun ModernCompactChoiceButton(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  OutlinedButton(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(
      width = if (selected) 1.5.dp else 1.dp,
      color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    ),
    colors = ButtonDefaults.outlinedButtonColors(
      containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
      contentColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
    ),
    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
    modifier = modifier.height(46.dp)
  ) {
    Row(
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically
    ) {
      if (selected) {
        Icon(
          Icons.Default.Check,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
      }
      Text(
        text = label,
        fontFamily = ModernDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun FeelingEmojiOptions(selectedLabels: Set<String>, onToggle: (String) -> Unit) {
  val options = listOf(
    "😄" to "Great",
    "🙂" to "Okay",
    "😐" to "Fair",
    "😷" to "Unwell",
    "🤒" to "Severe"
  )
  Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
    options.forEach { (emoji, label) ->
      FeelingTile(
        emoji = emoji,
        label = label,
        isSelected = label in selectedLabels,
        modifier = Modifier.weight(1f),
        onClick = { onToggle(label) }
      )
    }
  }
}

@Composable
private fun FeelingTile(
  emoji: String,
  label: String,
  isSelected: Boolean,
  modifier: Modifier = Modifier,
  onClick: () -> Unit
) {
  OutlinedButton(
    onClick = onClick,
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(
      width = if (isSelected) 2.dp else 1.dp,
      color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    ),
    colors = ButtonDefaults.outlinedButtonColors(
      containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
      contentColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
    ),
    contentPadding = PaddingValues(horizontal = 2.dp, vertical = 6.dp),
    modifier = modifier
      .height(82.dp)
      .semantics(mergeDescendants = true) {
        contentDescription = "$label, ${if (isSelected) "selected" else "not selected"}"
      }
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.fillMaxWidth()
    ) {
      Text(emoji, fontSize = 25.sp, maxLines = 1)
      Text(
        text = label,
        fontFamily = ModernDisplayFontFamily,
        fontSize = 10.5.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(top = 2.dp)
      )
    }
  }
}

@Composable
private fun VisualAnswerTile(
  icon: ImageVector,
  label: String,
  tint: Color,
  containerColor: Color,
  isSelected: Boolean,
  modifier: Modifier = Modifier,
  onClick: () -> Unit
) {
  val scale by animateFloatAsState(
    targetValue = if (isSelected) 0.97f else 1f,
    animationSpec = tween(120, easing = FastOutSlowInEasing),
    label = "visualAnswerScale"
  )
  OutlinedButton(
    onClick = onClick,
    shape = RoundedCornerShape(20.dp),
    border = BorderStroke(
      width = if (isSelected) 2.dp else 1.dp,
      color = if (isSelected) tint else MaterialTheme.colorScheme.outlineVariant
    ),
    colors = ButtonDefaults.outlinedButtonColors(
      containerColor = if (isSelected) containerColor
      else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
      contentColor = if (isSelected) tint else MaterialTheme.colorScheme.onSurface
    ),
    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp),
    modifier = modifier
      .height(104.dp)
      .graphicsLayer {
        scaleX = scale
        scaleY = scale
      }
      .semantics(mergeDescendants = true) {
        contentDescription = "$label, ${if (isSelected) "selected" else "not selected"}"
      }
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.fillMaxWidth()
    ) {
      Box(
        modifier = Modifier
          .size(46.dp)
          .clip(CircleShape)
          .background(if (isSelected) tint.copy(alpha = 0.16f) else containerColor),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = if (isSelected) tint else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(25.dp)
        )
      }
      Spacer(modifier = Modifier.height(7.dp))
      Text(
        text = label,
        fontFamily = ModernDisplayFontFamily,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun CompactCall108Button(onCall108: () -> Unit) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = LocalHealthColors.current.dangerContainer,
    border = BorderStroke(1.dp, LocalHealthColors.current.danger.copy(alpha = 0.32f)),
    modifier = Modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(
        Icons.Default.Call,
        contentDescription = null,
        tint = LocalHealthColors.current.danger,
        modifier = Modifier.size(20.dp)
      )
      Spacer(modifier = Modifier.width(8.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Need help now?",
          fontFamily = ModernDisplayFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 12.5.sp,
          color = LocalHealthColors.current.danger
        )
        Text(
          text = "Call 108 if symptoms feel severe.",
          fontSize = 10.5.sp,
          color = LocalHealthColors.current.danger
        )
      }
      Button(
        onClick = onCall108,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = LocalHealthColors.current.danger),
        modifier = Modifier.height(38.dp)
      ) {
        Text("CALL 108", fontSize = 11.sp, fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
private fun VoiceNoteRecorderCard(
  isRecording: Boolean,
  isPlaying: Boolean,
  seconds: Int,
  hasRecording: Boolean,
  message: String?,
  enabled: Boolean,
  onToggleRecording: () -> Unit,
  onPlay: () -> Unit,
  onClear: () -> Unit
) {
  val progress = (seconds.coerceAtMost(50).toFloat() / 50f)
  val panelColor = if (isRecording) LocalHealthColors.current.dangerContainer else MaterialTheme.colorScheme.surfaceVariant
  val panelBorder = if (isRecording) {
    LocalHealthColors.current.danger.copy(alpha = 0.32f)
  } else {
    MaterialTheme.colorScheme.outlineVariant
  }

  Box(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(panelColor)
      .border(1.dp, panelBorder, RoundedCornerShape(16.dp))
      .padding(14.dp)
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(if (isRecording) LocalHealthColors.current.danger else MaterialTheme.colorScheme.primary),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
            contentDescription = null,
            tint = LocalHealthColors.current.onDanger,
            modifier = Modifier.size(20.dp)
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = when {
              isRecording -> "Recording your voice"
              hasRecording -> "Voice note ready"
              else -> "Add a voice note"
            },
            fontFamily = ModernDisplayFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (isRecording) LocalHealthColors.current.danger else MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = when {
              isRecording -> "$seconds of 50 seconds"
              hasRecording -> "$seconds second voice note saved"
              else -> "Optional • up to 50 seconds"
            },
            fontSize = 11.sp,
            color = if (isRecording) LocalHealthColors.current.danger else MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      when {
        isRecording -> {
          Text(
            text = "Speak clearly into the phone. Recording stops at 50 seconds.",
            fontSize = 11.5.sp,
            color = LocalHealthColors.current.danger
          )
          Spacer(modifier = Modifier.height(8.dp))
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(6.dp)
              .clip(RoundedCornerShape(percent = 50))
              .background(LocalHealthColors.current.danger.copy(alpha = 0.18f))
          ) {
            Box(
              modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(6.dp)
                .background(LocalHealthColors.current.danger)
            )
          }
          Spacer(modifier = Modifier.height(10.dp))
          Button(
            onClick = onToggleRecording,
            enabled = enabled,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = LocalHealthColors.current.danger),
            modifier = Modifier.fillMaxWidth().height(44.dp)
          ) {
            Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(17.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Stop recording", fontWeight = FontWeight.Bold)
          }
        }

        hasRecording -> {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
              onClick = onPlay,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.weight(1f).height(44.dp)
            ) {
              Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(17.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(if (isPlaying) "Playing…" else "Play note", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            OutlinedButton(
              onClick = onToggleRecording,
              enabled = enabled,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.weight(1f).height(44.dp)
            ) {
              Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(17.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Re-record", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
          }
          Spacer(modifier = Modifier.height(2.dp))
          TextButton(onClick = onClear, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text("Remove voice note", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
          }
        }

        else -> {
          Text(
            text = "1. Tap start  2. Speak about your symptoms  3. Tap stop",
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(modifier = Modifier.height(10.dp))
          Button(
            onClick = onToggleRecording,
            enabled = enabled,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().height(44.dp)
          ) {
            Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(17.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Start recording", fontWeight = FontWeight.Bold)
          }
        }
      }

      if (message != null) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = message,
          fontSize = 11.sp,
          color = if (isRecording) LocalHealthColors.current.danger else MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

@Composable
private fun VoiceFirstCheckInPanel(
  isRecording: Boolean,
  isPlaying: Boolean,
  seconds: Int,
  hasRecording: Boolean,
  recorderMessage: String?,
  enabled: Boolean,
  uploadState: VoiceFirstUploadState,
  statusMessage: String?,
  onToggleRecording: () -> Unit,
  onPlay: () -> Unit,
  onClear: () -> Unit,
  onSave: () -> Unit,
  onRetry: () -> Unit,
  onRecordAnother: () -> Unit,
  onBackToQuestions: () -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "Voice note only",
        fontFamily = ModernDisplayFontFamily,
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
      )
      TextButton(onClick = onBackToQuestions) {
        Text("Back to questions", fontWeight = FontWeight.Bold, fontSize = 12.sp)
      }
    }

    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(16.dp),
      color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Text(
          text = "No questions needed",
          fontFamily = ModernDisplayFontFamily,
          fontSize = 12.sp,
          fontWeight = FontWeight.ExtraBold,
          color = MaterialTheme.colorScheme.primary
        )
        Text(
          text = "Record what you want to say. Your voice note is an attachment, not an answer or a diagnosis.",
          fontSize = 14.sp,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = "It is saved on this phone until it can be sent.",
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    VoiceNoteRecorderCard(
      isRecording = isRecording,
      isPlaying = isPlaying,
      seconds = seconds,
      hasRecording = hasRecording,
      message = recorderMessage,
      enabled = enabled,
      onToggleRecording = onToggleRecording,
      onPlay = onPlay,
      onClear = onClear
    )

    if (hasRecording && uploadState == VoiceFirstUploadState.NOT_SAVED) {
      Button(
        onClick = onSave,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().height(52.dp)
      ) {
        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("Save voice note", fontWeight = FontWeight.Bold)
      }
    }

    if (uploadState != VoiceFirstUploadState.NOT_SAVED) {
      val sent = uploadState == VoiceFirstUploadState.SENT_TO_CLOUD
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = if (sent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(
          1.dp,
          if (sent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Text(
            text = statusMessage.orEmpty(),
            fontFamily = ModernDisplayFontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = if (sent) "Sent to cloud" else "Will send when connected",
            fontSize = 12.sp,
            color = if (sent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      if (!sent) {
        OutlinedButton(
          onClick = onRetry,
          enabled = enabled,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.fillMaxWidth().height(46.dp)
        ) {
          Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Try sending again", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
      }

      OutlinedButton(
        onClick = onRecordAnother,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().height(46.dp)
      ) {
        Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(17.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Record another note", fontWeight = FontWeight.Bold, fontSize = 13.sp)
      }
    }
  }
}

@Composable
private fun GuidedSpeechToTextCard(
  isListening: Boolean,
  candidateText: String?,
  message: String?,
  onStart: () -> Unit,
  onStop: () -> Unit,
  onUse: () -> Unit,
  onDiscard: () -> Unit
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            Icons.Default.Mic,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(19.dp)
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Speech to text",
            fontFamily = ModernDisplayFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "Uses the phone's speech recognizer. Check the words before using them.",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      if (candidateText.isNullOrBlank()) {
        Button(
          onClick = onStart,
          enabled = !isListening,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(44.dp)
        ) {
          Icon(Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(17.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (isListening) "Listening…" else "Speak your note", fontWeight = FontWeight.Bold)
        }
        if (isListening) {
          TextButton(onClick = onStop, modifier = Modifier.fillMaxWidth()) {
            Text("Stop listening", fontWeight = FontWeight.Bold, fontSize = 12.sp)
          }
        }
      } else {
        Text(
          text = "Candidate text — not added to your note yet",
          fontSize = 11.5.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.surface
        ) {
          Text(
            text = candidateText,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(12.dp)
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          Button(
            onClick = onUse,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).height(44.dp)
          ) {
            Text("Use this text", fontWeight = FontWeight.Bold, fontSize = 12.sp)
          }
          OutlinedButton(
            onClick = onDiscard,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.weight(1f).height(44.dp)
          ) {
            Text("Discard", fontWeight = FontWeight.Bold, fontSize = 12.sp)
          }
        }
      }

      if (!message.isNullOrBlank()) {
        Text(
          text = message,
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DailyCheckInScreen(
  onNavigateToDoctorSummary: () -> Unit,
  onNavigateToEmergency: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val patient by HealthDataManager.patientProfile.collectAsState()
  val currentLanguage by LocaleManager.currentLanguage.collectAsState()
  val scope = rememberCoroutineScope()

  // --- Step Navigation State ---
  var currentStep by remember { mutableStateOf(CheckInStep.FEELING_SELECT) }
  var selectedInitialFeelings by remember { mutableStateOf(emptySet<String>()) }
  val selectedProblems = remember { mutableStateListOf<String>() }

  var systolicInput by remember { mutableStateOf("") }
  var diastolicInput by remember { mutableStateOf("") }
  var strokeFaceDroop by remember { mutableStateOf(false) }
  var strokeArmWeakness by remember { mutableStateOf(false) }
  var strokeSpeechDifficulty by remember { mutableStateOf(false) }
  var strokeSevereHeadache by remember { mutableStateOf(false) }
  var balanceDizziness by remember { mutableStateOf(false) }
  var chestPainBreathlessness by remember { mutableStateOf(false) }
  var restedBeforeReading by remember { mutableStateOf<Boolean?>(null) }
  val triggerTags = remember { mutableStateListOf<String>() }
  var checkInFeeling by remember { mutableStateOf("😐 Fair") }
  var checkInNotes by remember { mutableStateOf("") }
  var checkInError by remember { mutableStateOf<String?>(null) }
  var bpStep by remember { mutableIntStateOf(-1) }
  var isSavingCheckIn by remember { mutableStateOf(false) }
  val selectedFeelingLabels = remember(checkInFeeling) { parseFeelings(checkInFeeling) }

  fun toggleFeelingLabel(label: String) {
    val next = if (label in selectedFeelingLabels) selectedFeelingLabels - label else selectedFeelingLabels + label
    checkInFeeling = formatFeelings(next)
  }

  // Step 1: Recent problem quick recall
  val lastLog = HealthDataManager.dailyLogs.collectAsState().value.lastOrNull()

  // "I feel fine" answers
  var sleptWell by remember { mutableStateOf<Boolean?>(null) }
  var unusualFatigue by remember { mutableStateOf<Boolean?>(null) }

  // Step 2: Common questions
  var durationAnswer by remember { mutableStateOf("") }
  var severityScore by remember { mutableIntStateOf(0) }
  var trendAnswer by remember { mutableStateOf("") } // Better, Same, Worse
  val commonQuestionsAnswered = durationAnswer.isNotBlank() && severityScore > 0 && trendAnswer.isNotBlank()

  // Step 3: Adaptive questions
  var adaptiveQuestions by remember { mutableStateOf<List<AdaptiveQuestion>>(emptyList()) }
  var currentQuestionIndex by remember { mutableIntStateOf(0) }
  val questionAnswers = remember { mutableStateListOf<Pair<String, String>>() }
  var stepperCount by remember { mutableIntStateOf(1) }

  // Step 4: Red flag result
  var redFlagResult by remember { mutableStateOf<RedFlagCheckResult?>(null) }

  // Step 6: Patient Voice / Text Notes
  var isRecordingAudio by remember { mutableStateOf(false) }
  var isPlayingAudio by remember { mutableStateOf(false) }
  var recordedAudioFile by remember { mutableStateOf<File?>(null) }
  var recordedSeconds by remember { mutableIntStateOf(0) }
  var noteTypedText by remember { mutableStateOf("") }
  var showTypeInstead by remember { mutableStateOf(false) }
  var isAssistedEntry by remember { mutableStateOf(false) }
  var assistedRole by remember { mutableStateOf("ASHA Worker") }
  var noteDailyLimitReached by remember { mutableStateOf(false) }
  var audioNoteMessage by remember { mutableStateOf<String?>(null) }

  // Voice-first path: an audio attachment saved without answering the questions.
  var voiceFirstMode by remember { mutableStateOf(false) }
  var isSavingVoiceFirst by remember { mutableStateOf(false) }
  var voiceFirstNoteId by remember { mutableStateOf("") }
  var voiceFirstLocalPath by remember { mutableStateOf("") }
  var voiceFirstUploadState by remember { mutableStateOf(VoiceFirstUploadState.NOT_SAVED) }
  var voiceFirstMessage by remember { mutableStateOf<String?>(null) }

  // Device speech-to-text: a candidate is never applied without explicit confirmation.
  var isSttListening by remember { mutableStateOf(false) }
  var pendingSttAfterPermission by remember { mutableStateOf(false) }
  var startSttWhenReady by remember { mutableStateOf(false) }
  var candidateTranscript by remember { mutableStateOf<String?>(null) }
  var candidateFromDeviceRecognizer by remember { mutableStateOf(false) }
  var transcriptConfirmedByUser by remember { mutableStateOf(false) }
  var confirmedDeviceTranscript by remember { mutableStateOf<String?>(null) }
  var sttMessage by remember { mutableStateOf<String?>(null) }

  fun handleCheckInBack() {
    when (currentStep) {
      CheckInStep.FEELING_SELECT -> Unit
      CheckInStep.BLOOD_PRESSURE_STROKE -> {
        if (bpStep > 0) {
          checkInError = null
          bpStep -= 1
        } else {
          checkInError = null
          currentStep = CheckInStep.FEELING_SELECT
        }
      }
      CheckInStep.PROBLEM_SELECT -> {
        currentStep = CheckInStep.BLOOD_PRESSURE_STROKE
        bpStep = 9
      }
      CheckInStep.FEEL_FINE_WELLBEING -> {
        selectedProblems.clear()
        currentStep = CheckInStep.PROBLEM_SELECT
      }
      CheckInStep.COMMON_QUESTIONS -> {
        currentStep = CheckInStep.PROBLEM_SELECT
      }
      CheckInStep.ADAPTIVE_QUESTION -> {
        if (currentQuestionIndex > 0) {
          currentQuestionIndex -= 1
          if (questionAnswers.isNotEmpty()) {
            questionAnswers.removeAt(questionAnswers.lastIndex)
          }
        } else {
          currentStep = CheckInStep.COMMON_QUESTIONS
        }
      }
      CheckInStep.RED_FLAG_INTERCEPT,
      CheckInStep.TRIAGE_RESULT -> {
        currentStep = CheckInStep.ADAPTIVE_QUESTION
      }
      CheckInStep.NOTES_OPTIONAL -> {
        currentStep = CheckInStep.TRIAGE_RESULT
      }
      CheckInStep.SUMMARY_CONFIRM -> {
        currentStep = CheckInStep.NOTES_OPTIONAL
      }
    }
  }

  BackHandler(
    enabled = currentStep != CheckInStep.FEELING_SELECT &&
      (currentStep != CheckInStep.BLOOD_PRESSURE_STROKE || bpStep > 0)
  ) {
    handleCheckInBack()
  }

  fun stopVoiceRecording() {
    val duration = AudioNoteRecorder.stopRecording()
    isRecordingAudio = false
    recordedSeconds = duration
    val file = recordedAudioFile
    if (file != null && duration > 0 && file.isFile && file.length() > 0L) {
      audioNoteMessage = "Voice note recorded on this device. Review it before saving."
    } else {
      file?.delete()
      recordedAudioFile = null
      recordedSeconds = 0
      audioNoteMessage = "The recording was too short or could not be saved. Please try again."
    }
  }

  fun startVoiceRecording() {
    recordedAudioFile?.delete()
    val target = File(context.filesDir, "notes/note_${System.currentTimeMillis()}.m4a")
    if (AudioNoteRecorder.startRecording(context, target)) {
      recordedAudioFile = target
      recordedSeconds = 0
      audioNoteMessage = null
      isPlayingAudio = false
      isRecordingAudio = true
      scope.launch {
        while (isRecordingAudio && recordedSeconds < 50) {
          delay(1000)
          if (isRecordingAudio) recordedSeconds += 1
        }
        if (isRecordingAudio) stopVoiceRecording()
      }
    } else {
      target.delete()
      audioNoteMessage = "Could not start recording. Check microphone access and try again."
    }
  }

  val audioPermissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) { granted ->
    if (pendingSttAfterPermission) {
      pendingSttAfterPermission = false
      if (granted) {
        startSttWhenReady = true
      } else {
        isSttListening = false
        sttMessage = "Microphone permission is needed for speech-to-text."
      }
    } else if (granted) {
      startVoiceRecording()
    } else {
      audioNoteMessage = "Microphone permission is needed to record a voice note."
    }
  }

  fun handleDeviceSpeechOutcome(outcome: SpeechToTextOutcome) {
    isSttListening = false
    when (outcome) {
      is SpeechToTextOutcome.Success -> {
        candidateTranscript = outcome.text
        candidateFromDeviceRecognizer = true
        transcriptConfirmedByUser = false
        confirmedDeviceTranscript = null
        sttMessage = "Check these words. Nothing is added until you tap \"Use this text\"."
      }
      is SpeechToTextOutcome.Failure -> {
        candidateTranscript = null
        candidateFromDeviceRecognizer = false
        transcriptConfirmedByUser = false
        confirmedDeviceTranscript = null
        sttMessage = outcome.failure.message
      }
    }
  }

  fun startDeviceSpeechToText() {
    if (isSttListening) return
    if (!PermissionManager.hasAudioPermission(context)) {
      pendingSttAfterPermission = true
      audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
      return
    }
    candidateTranscript = null
    candidateFromDeviceRecognizer = false
    transcriptConfirmedByUser = false
    confirmedDeviceTranscript = null
    sttMessage = null
    isSttListening = true
    // Ask the recognizer for the app language itself. TTS locale tags are deliberately
    // NOT reused here: Maring falls back to English audio for speech output, and that
    // must never be presented as Maring speech recognition.
    val languageTag = when (currentLanguage.code) {
      "en" -> "en-IN"
      "hi" -> "hi-IN"
      else -> currentLanguage.code
    }
    DeviceSpeechToTextManager.startListening(context, languageTag) { outcome ->
      handleDeviceSpeechOutcome(outcome)
    }
  }

  LaunchedEffect(startSttWhenReady) {
    if (startSttWhenReady) {
      startSttWhenReady = false
      startDeviceSpeechToText()
    }
  }

  fun useCandidateTranscript() {
    val candidate = candidateTranscript?.trim()
    if (candidate.isNullOrBlank()) return
    val accepted = candidate.take(300)
    noteTypedText = accepted
    showTypeInstead = true
    transcriptConfirmedByUser = true
    confirmedDeviceTranscript = accepted
    candidateTranscript = null
    // Keep the device provenance: it qualifies the accepted transcript, not the candidate.
    sttMessage = "Added to your note. Review it before saving."
  }

  fun discardCandidateTranscript() {
    candidateTranscript = null
    candidateFromDeviceRecognizer = false
    transcriptConfirmedByUser = false
    confirmedDeviceTranscript = null
    sttMessage = "Candidate discarded. Your note was not changed."
  }

  fun uploadVoiceFirstFile(file: File, noteId: String) {
    isSavingVoiceFirst = true
    voiceFirstUploadState = VoiceFirstUploadState.UPLOADING
    voiceFirstMessage = "Voice note saved on this phone"
    scope.launch {
      val upload = VoiceFirstCheckInUploader.upload(patient.uid, noteId, file)
      voiceFirstUploadState = if (upload.isSuccess) {
        VoiceFirstUploadState.SENT_TO_CLOUD
      } else {
        VoiceFirstUploadState.UPLOAD_FAILED
      }
      voiceFirstMessage = if (upload.isSuccess) {
        "Sent to cloud"
      } else {
        "Voice note saved on this phone. Will send when connected."
      }
      isSavingVoiceFirst = false
    }
  }

  fun saveVoiceFirstNote() {
    val file = recordedAudioFile?.takeIf { it.exists() && it.length() > 0L }
    if (file == null || recordedSeconds <= 0) {
      voiceFirstMessage = "Record a voice note first."
      return
    }
    if (isSavingVoiceFirst) return

    val noteId = "VOICE-${System.currentTimeMillis()}"
    val savedPath = file.absolutePath
    val duration = recordedSeconds
    voiceFirstNoteId = noteId
    voiceFirstLocalPath = savedPath
    AudioNoteRecorder.stopPlaying()
    recordedAudioFile = null
    recordedSeconds = 0
    isPlayingAudio = false
    isRecordingAudio = false
    audioNoteMessage = null

    // Save only a patient note. A DailyHealthLog would require BP, pain and stroke
    // answers (its clinical fields are non-null), so creating one would fabricate
    // check-in answers and queue them for sync. The audio is an attachment, not an
    // answer or a diagnosis. HealthDataManager is intentionally left unchanged.
    HealthDataManager.addPatientNote(
      PatientNote(
        id = noteId,
        patientId = patient.uid,
        timestamp = System.currentTimeMillis(),
        audioFilePath = savedPath,
        audioDurationSec = duration,
        typedText = "",
        transcriptText = "",
        isTranscribed = false,
        languageCode = currentLanguage.code,
        isAssistedEntry = isAssistedEntry,
        assistedByRole = if (isAssistedEntry) assistedRole else "",
        assistedByName = if (isAssistedEntry) assistedRole else "",
        syncStatus = "SAVED_LOCAL"
      ),
      context
    )

    voiceFirstUploadState = VoiceFirstUploadState.SAVED_ON_PHONE
    voiceFirstMessage = "Voice note saved on this phone"
    uploadVoiceFirstFile(file, noteId)
  }

  fun retryVoiceFirstUpload() {
    val file = File(voiceFirstLocalPath).takeIf { it.isFile && it.length() > 0L }
    val noteId = voiceFirstNoteId
    if (file == null || noteId.isBlank() || isSavingVoiceFirst) return
    uploadVoiceFirstFile(file, noteId)
  }

  fun prepareNewVoiceFirstRecording() {
    AudioNoteRecorder.stopPlaying()
    if (voiceFirstUploadState == VoiceFirstUploadState.NOT_SAVED) recordedAudioFile?.delete()
    recordedAudioFile = null
    recordedSeconds = 0
    isRecordingAudio = false
    isPlayingAudio = false
    voiceFirstNoteId = ""
    voiceFirstLocalPath = ""
    voiceFirstUploadState = VoiceFirstUploadState.NOT_SAVED
    voiceFirstMessage = null
    audioNoteMessage = null
  }

  fun exitVoiceFirstMode() {
    AudioNoteRecorder.stopPlaying()
    isPlayingAudio = false
    if (isRecordingAudio) stopVoiceRecording()
    if (voiceFirstUploadState == VoiceFirstUploadState.NOT_SAVED) {
      recordedAudioFile?.delete()
      recordedAudioFile = null
      recordedSeconds = 0
    }
    voiceFirstMode = false
  }

  val recordingOnDispose by rememberUpdatedState(isRecordingAudio)
  val recordedFileOnDispose by rememberUpdatedState(recordedAudioFile)
  DisposableEffect(Unit) {
    onDispose {
      if (recordingOnDispose) {
        AudioNoteRecorder.stopRecording()
        recordedFileOnDispose?.delete()
      }
      AudioNoteRecorder.stopPlaying()
      DeviceSpeechToTextManager.cancel()
    }
  }

  // Check per-day limit on start
  LaunchedEffect(patient.uid) {
    val count = HealthDataManager.countNotesToday(patient.uid)
    noteDailyLimitReached = count >= 5
  }

  val systolicValue = systolicInput.toIntOrNull() ?: 0
  val diastolicValue = diastolicInput.toIntOrNull() ?: 0
  val hasUrgentSymptom = balanceDizziness || strokeSevereHeadache || strokeFaceDroop ||
    strokeArmWeakness || strokeSpeechDifficulty || chestPainBreathlessness
  val hasDangerPressure = systolicValue >= 180 || (systolicValue in 1..90) || diastolicValue >= 120
  val hasNonNormalFeeling = hasUrgentFeeling(checkInFeeling)
  val needsCall108 = hasUrgentSymptom || hasDangerPressure || hasNonNormalFeeling

  fun validateBloodPressureInput(): Boolean {
    checkInError = null
    if (systolicValue !in 50..260 || diastolicValue !in 30..160) {
      checkInError = "Enter SBP 50–260 and DBP 30–160."
      return false
    }
    return true
  }

  fun saveBloodPressureCheckIn() {
    if (!validateBloodPressureInput()) {
      bpStep = 0
      return
    }
    checkInError = null
    isSavingCheckIn = true
    val vitalsText = "BP: $systolicValue/$diastolicValue mmHg"
    val log = DailyHealthLog(
      id = "CHECKIN-${System.currentTimeMillis()}",
      patientId = patient.uid,
      timestamp = System.currentTimeMillis(),
      overallFeeling = checkInFeeling,
      bodyRegion = selectedProblems.firstOrNull() ?: "General",
      primarySymptoms = selectedProblems.ifEmpty { listOf("blood_pressure_stroke_check") },
      painSeverity = 0,
      duration = "Today",
      vitalsSnapshot = vitalsText,
      systolic = systolicValue,
      diastolic = diastolicValue,
       strokeFaceDroop = strokeFaceDroop,
       strokeArmWeakness = strokeArmWeakness,
       strokeSpeechDifficulty = strokeSpeechDifficulty,
       strokeSevereHeadache = strokeSevereHeadache,
       balanceDizziness = balanceDizziness,
       chestPainBreathlessness = chestPainBreathlessness,
       restedBeforeReading = restedBeforeReading,
       triggerTags = triggerTags.toList(),
       patientNotes = checkInNotes.trim(),
      triageLevel = if (needsCall108) "EMERGENCY" else "NORMAL",
      primaryCategory = "Blood pressure & stroke",
      problemCategories = selectedProblems.ifEmpty { listOf("blood_pressure_stroke_check") }
    )
    scope.launch {
      val voiceFile = recordedAudioFile?.takeIf { it.exists() && it.length() > 0L }
      val voiceUrl = if (voiceFile != null && recordedSeconds > 0) {
        DailyCheckInAudioUploader.upload(patient.uid, log.id, voiceFile).fold(
          onSuccess = { url -> url },
          onFailure = { error ->
            Toast.makeText(
              context,
              "Voice note could not be uploaded: ${error.message ?: "Unknown error"}. It stays on this device.",
              Toast.LENGTH_LONG
            ).show()
            ""
          }
        )
      } else {
        ""
      }
      HealthDataManager.addDailyLog(
        log.copy(
          audioNoteUrl = voiceUrl,
          audioNoteLocalPath = voiceFile?.absolutePath.orEmpty(),
          audioDurationSec = if (voiceFile != null) recordedSeconds else 0
        ),
        context
      )
      isSavingCheckIn = false
      Toast.makeText(
        context,
        if (needsCall108) "Check-in saved. Call 108 now if you feel unwell or have symptoms." else "Check-in saved and queued for upload.",
        Toast.LENGTH_LONG
      ).show()
      onNavigateToDoctorSummary()
    }
  }

  // Large Problem Tiles (13 items including "I feel fine")
  val problemTiles = listOf(
    HealthProblemTile("fever", "prob_fever", "Fever", Icons.Default.Thermostat, LocalHealthColors.current.danger, LocalHealthColors.current.dangerContainer),
    HealthProblemTile("cough_cold", "prob_cough", "Cough / Cold", Icons.Default.Sick, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer),
    HealthProblemTile("stomach", "prob_stomach", "Stomach", Icons.Default.Accessibility, LocalHealthColors.current.warning, LocalHealthColors.current.warningContainer),
    HealthProblemTile("headache", "prob_headache", "Headache", Icons.Default.Psychology, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer),
    HealthProblemTile("chest_heart", "prob_chest", "Chest / Heart", Icons.Default.Favorite, LocalHealthColors.current.danger, LocalHealthColors.current.dangerContainer),
    HealthProblemTile("pregnancy", "prob_pregnancy", "Pregnancy", Icons.Default.Face, LocalHealthColors.current.danger, LocalHealthColors.current.dangerContainer),
    HealthProblemTile("child_health", "prob_child", "Child's Health", Icons.Default.ChildCare, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer),
    HealthProblemTile("injury", "prob_injury", "Injury / Wound", Icons.Default.Healing, LocalHealthColors.current.danger, LocalHealthColors.current.dangerContainer),
    HealthProblemTile("diabetes_bp", "prob_bp", "Diabetes / BP", Icons.Default.Speed, LocalHealthColors.current.warning, LocalHealthColors.current.warningContainer),
    HealthProblemTile("skin", "prob_skin", "Skin / Rash", Icons.Default.Face, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer),
    HealthProblemTile("body_pain", "prob_body_pain", "Body Pain", Icons.AutoMirrored.Filled.DirectionsWalk, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer),
    HealthProblemTile("other", "prob_other", "Other Issue", Icons.Default.MoreHoriz, MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.surfaceVariant),
    HealthProblemTile("feel_fine", "prob_feel_fine", "I feel fine", Icons.Default.CheckCircle, LocalHealthColors.current.success, LocalHealthColors.current.successContainer, isFeelFine = true)
  )
  val initialFeelingTiles = listOf(
    HealthProblemTile("fever", "feel_fever", "Fever", Icons.Default.Thermostat, LocalHealthColors.current.danger, LocalHealthColors.current.dangerContainer),
    HealthProblemTile("cough_cold", "feel_cough", "Cough", Icons.Default.Sick, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer),
    HealthProblemTile("headache", "feel_headache", "Headache", Icons.Default.Psychology, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer),
    HealthProblemTile("body_pain", "feel_body_pain", "Body pain", Icons.AutoMirrored.Filled.DirectionsWalk, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer),
    HealthProblemTile("stomach", "feel_stomach", "Stomach", Icons.Default.Accessibility, LocalHealthColors.current.warning, LocalHealthColors.current.warningContainer),
    HealthProblemTile("chest_heart", "feel_chest", "Chest", Icons.Default.Favorite, LocalHealthColors.current.danger, LocalHealthColors.current.dangerContainer),
    HealthProblemTile("breathing", "feel_breathing", "Breathing", Icons.Default.Air, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer),
    HealthProblemTile("feel_fine", "feel_fine", "Fine", Icons.Default.CheckCircle, LocalHealthColors.current.success, LocalHealthColors.current.successContainer, isFeelFine = true)
  )
  val lastProblemId = lastLog?.primarySymptoms?.firstOrNull()
    ?.takeIf { symptomId -> problemTiles.any { it.id == symptomId && !it.isFeelFine } }
  val lastProblem = lastProblemId?.let { symptomId ->
    problemTiles.firstOrNull { it.id == symptomId }?.defaultLabel
  }
<<<<<<< HEAD
  val adaptiveQuestionProgress = if (adaptiveQuestions.isEmpty()) {
    1f
  } else {
    (currentQuestionIndex + 1).toFloat() / adaptiveQuestions.size
  }
  val checkInProgress by animateFloatAsState(
    targetValue = when (currentStep) {
      // The check-in is 11 steps in total: the feeling question plus the 11 BP/stroke
      // sub-steps (-1 through 9). The final "Anything else?" step must read exactly 100%.
      CheckInStep.FEELING_SELECT -> 1f / 11f
      CheckInStep.BLOOD_PRESSURE_STROKE ->
        (bpStep + 2).coerceIn(1, 11) / 11f

      // Once the question phase starts, the ring follows the real question count and reaches
      // exactly 100% on the last question. Later result/summary screens keep that completion.
      CheckInStep.ADAPTIVE_QUESTION -> 0.5f + (adaptiveQuestionProgress * 0.5f)
      CheckInStep.RED_FLAG_INTERCEPT,
      CheckInStep.TRIAGE_RESULT,
      CheckInStep.NOTES_OPTIONAL,
      CheckInStep.SUMMARY_CONFIRM -> 1f
=======
  val bpAccent = if (bpStep in 1..7) LocalHealthColors.current.danger else MaterialTheme.colorScheme.primary
  val checkInProgress by animateFloatAsState(
    targetValue = when (currentStep) {
      CheckInStep.BLOOD_PRESSURE_STROKE ->
        (1f + (bpStep + 2).coerceAtMost(11) / 11f) / CheckInStep.entries.size
>>>>>>> origin/main

      else -> (currentStep.ordinal + 1).toFloat() / CheckInStep.entries.size
    },
    animationSpec = tween(220, easing = FastOutSlowInEasing),
    label = "checkInProgress"
  )

  // Auto-play audio on question step change
  fun speakCurrentQuestion(text: String) {
    LocaleManager.speakAloud(context, text, R.raw.welcome_en)
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .imePadding()
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 3.dp
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .statusBarsPadding()
          .heightIn(min = 72.dp)
          .padding(horizontal = 12.dp, vertical = 14.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          ScreenBackButton(
            onBack = {
              if (currentStep == CheckInStep.FEELING_SELECT) {
                onNavigateToDoctorSummary()
              } else {
                handleCheckInBack()
              }
            },
            contentDescription = "Back"
          )
          Spacer(modifier = Modifier.width(6.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Daily Check-In",
              fontFamily = ModernDisplayFontFamily,
              fontSize = 21.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
<<<<<<< HEAD
=======
            Text(
              text = "HealthPulse",
              fontFamily = ModernDisplayFontFamily,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
>>>>>>> origin/main
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            if (currentStep == CheckInStep.NOTES_OPTIONAL) {
              TextButton(onClick = { currentStep = CheckInStep.SUMMARY_CONFIRM }) {
                Text(
                  "Skip",
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  fontWeight = FontWeight.Bold,
                  fontSize = 12.sp
                )
              }
              Spacer(modifier = Modifier.width(4.dp))
            }

            Box(
              modifier = Modifier.size(42.dp),
              contentAlignment = Alignment.Center
            ) {
              CircularProgressIndicator(
                progress = { checkInProgress },
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeWidth = 4.dp
              )
              Text(
                text = "${(checkInProgress * 100).toInt()}%",
                fontFamily = ModernDisplayFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
              )
            }
            Spacer(modifier = Modifier.width(6.dp))

            SpeakerGifButton(
              onClick = {
                when (currentStep) {
                  CheckInStep.FEELING_SELECT -> speakCurrentQuestion("How do you feel today? Select all that apply.")
                  CheckInStep.BLOOD_PRESSURE_STROKE -> speakCurrentQuestion(
                    when (bpStep) {
                      -1 -> "Rest for five minutes before measuring your blood pressure."
                      0 -> "Blood pressure today? Enter SBP and DBP."
                      1 -> "Loss of balance or severe dizziness?"
                      2 -> "Vision change or severe headache?"
                      3 -> "Face drooping?"
                      4 -> "Arm weak or numb?"
                      5 -> "Trouble speaking or confusion?"
                      6 -> "Time is critical. Call 108 if any stroke sign is new."
                      7 -> "Chest pain or breathlessness?"
                      8 -> "How do you feel? Select all that apply."
                      9 -> "Add an optional voice note or note, then save."
                      else -> "Blood pressure and stroke check-in."
                    }
                  )
                  CheckInStep.PROBLEM_SELECT -> speakCurrentQuestion("What is the problem today?")
                  CheckInStep.FEEL_FINE_WELLBEING -> speakCurrentQuestion("Slept well and feeling well?")
                  CheckInStep.COMMON_QUESTIONS -> speakCurrentQuestion("How long? Better or worse?")
                  CheckInStep.ADAPTIVE_QUESTION -> {
                    val q = adaptiveQuestions.getOrNull(currentQuestionIndex)
                    if (q != null) {
                      val txt = q.text[currentLanguage.code] ?: q.text["en"].orEmpty()
                      speakCurrentQuestion(txt)
                    }
                  }
                  else -> speakCurrentQuestion("HealthPulse quiet check-in")
                }
              },
              contentDescription = "Listen Question",
              modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
              iconSize = 22.dp
            )
          }
        }
      }
    }

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f)
    ) {
      if (voiceFirstMode) {
        VoiceFirstCheckInPanel(
          isRecording = isRecordingAudio,
          isPlaying = isPlayingAudio,
          seconds = recordedSeconds,
          hasRecording = recordedAudioFile != null && !isRecordingAudio,
          recorderMessage = audioNoteMessage,
          enabled = !isSavingCheckIn && !isSavingVoiceFirst,
          uploadState = voiceFirstUploadState,
          statusMessage = voiceFirstMessage,
          onToggleRecording = {
            if (isRecordingAudio) {
              stopVoiceRecording()
            } else if (PermissionManager.hasAudioPermission(context)) {
              startVoiceRecording()
            } else {
              audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
          },
          onPlay = {
            recordedAudioFile?.let { file ->
              AudioNoteRecorder.stopPlaying()
              isPlayingAudio = true
              val started = AudioNoteRecorder.play(file) { isPlayingAudio = false }
              if (!started) isPlayingAudio = false
            }
          },
          onClear = {
            AudioNoteRecorder.stopPlaying()
            isPlayingAudio = false
            recordedAudioFile?.delete()
            recordedAudioFile = null
            recordedSeconds = 0
            audioNoteMessage = null
          },
          onSave = { saveVoiceFirstNote() },
          onRetry = { retryVoiceFirstUpload() },
          onRecordAnother = { prepareNewVoiceFirstRecording() },
          onBackToQuestions = { exitVoiceFirstMode() }
        )
      } else {
      AnimatedContent(
        targetState = currentStep,
        transitionSpec = {
          (slideInHorizontally(
            initialOffsetX = { width -> width / 12 },
            animationSpec = tween(220, easing = FastOutSlowInEasing)
          ) + fadeIn(animationSpec = tween(180))).togetherWith(
            slideOutHorizontally(
              targetOffsetX = { width -> -width / 12 },
              animationSpec = tween(160, easing = FastOutSlowInEasing)
            ) + fadeOut(animationSpec = tween(120))
          )
        },
        label = "step_transition"
      ) { step ->
        when (step) {

          // ==========================================
          // STEP 1: HOW THE PATIENT FEELS RIGHT NOW
          // ==========================================
          CheckInStep.FEELING_SELECT -> {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
<<<<<<< HEAD
=======
              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
              ) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      Icons.Default.Mic,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = "Just want to speak?",
                        fontFamily = ModernDisplayFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                      )
                      Text(
                        text = "Record a voice note without answering the questions.",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                      )
                    }
                  }
                  Button(
                    onClick = { voiceFirstMode = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                  ) {
                    Text("Record voice note only", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                  }
                }
              }

>>>>>>> origin/main
              CheckInQuestionCard(
                eyebrow = "QUICK CHECK",
                question = "How do you feel today?",
                helper = "Select all that apply",
                icon = Icons.Default.SentimentNeutral
              ) {
                val feelFineId = initialFeelingTiles.firstOrNull { it.isFeelFine }?.id.orEmpty()
                FlowRow(
                  modifier = Modifier.fillMaxWidth(),
                  maxItemsInEachRow = 2,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                  initialFeelingTiles.forEachIndexed { index, tile ->
                    AnimatedVisibility(
                      visible = true,
                      enter = fadeIn(animationSpec = tween(220, delayMillis = index * 20)) +
                        slideInVertically(
                          initialOffsetY = { it / 4 },
                          animationSpec = tween(220, delayMillis = index * 20)
                        )
                    ) {
                      VisualAnswerTile(
                        icon = tile.icon,
                        label = tile.defaultLabel,
                        tint = tile.iconColor,
                        containerColor = tile.containerColor,
                        isSelected = tile.id in selectedInitialFeelings,
                        onClick = {
                          selectedInitialFeelings = when {
                            tile.isFeelFine ->
                              if (tile.id in selectedInitialFeelings) emptySet() else setOf(tile.id)

                            else -> {
                              val withoutFeelFine = selectedInitialFeelings - feelFineId
                              if (tile.id in withoutFeelFine) withoutFeelFine - tile.id else withoutFeelFine + tile.id
                            }
                          }
                          checkInError = null
                        },
                        modifier = Modifier.fillMaxWidth(0.47f)
                      )
                    }
                  }
                }
                Button(
                  onClick = {
                    val selectedTiles = initialFeelingTiles.filter { it.id in selectedInitialFeelings }
                    if (selectedTiles.isEmpty()) return@Button
                    val feelFineSelected = selectedTiles.any { it.isFeelFine }
                    selectedProblems.clear()
                    if (feelFineSelected) {
                      selectedProblems.add("feel_fine")
                      checkInFeeling = "Great"
                    } else {
                      selectedProblems.addAll(selectedTiles.map { it.id })
                      checkInFeeling = formatFeelings(selectedTiles.map { it.defaultLabel }.toSet())
                    }
                    bpStep = -1
                    currentStep = CheckInStep.BLOOD_PRESSURE_STROKE
                  },
                  enabled = selectedInitialFeelings.isNotEmpty(),
                  shape = RoundedCornerShape(16.dp),
                  modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                  Text("Continue", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold)
                  Spacer(modifier = Modifier.width(6.dp))
                  Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(17.dp))
                }
              }
            }
          }

          // ==========================================
          // STEP 2: BLOOD PRESSURE AND STROKE CHECK-IN
          // ==========================================
          CheckInStep.BLOOD_PRESSURE_STROKE -> {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "Blood pressure & stroke check",
                  fontFamily = ModernDisplayFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 12.5.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = { handleCheckInBack() }) {
                  Text("Back", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
              }
<<<<<<< HEAD
=======
               LinearProgressIndicator(
                 progress = { (bpStep + 2).coerceAtMost(11) / 11f },
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(percent = 50)),
                color = bpAccent,
                trackColor = bpAccent.copy(alpha = 0.14f)
              )

>>>>>>> origin/main
              when (bpStep) {
                -1 -> CheckInQuestionCard(
                  eyebrow = "BEFORE YOU MEASURE",
                  question = "Rest for 5 minutes first.",
                  helper = "Sit quietly for five minutes before taking your blood pressure. Avoid walking, exercise, smoking, or caffeine just before the reading.",
                  icon = Icons.Default.Accessibility
                ) {
                  Button(
                    onClick = {
                      restedBeforeReading = true
                      checkInError = null
                      bpStep = 0
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                  ) {
                    Text("I have rested", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(17.dp))
                  }
                }

                0 -> CheckInQuestionCard(
                  eyebrow = "BLOOD PRESSURE",
                  question = "Blood pressure today?",
                  icon = Icons.Default.Bloodtype
                ) {
                  Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                      value = systolicInput,
                      onValueChange = { systolicInput = it.filter(Char::isDigit) },
                      label = { Text("SBP (mmHg)", fontFamily = ModernDisplayFontFamily) },
                      placeholder = { Text("e.g. 120", fontFamily = ModernDisplayFontFamily) },
                      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                      singleLine = true,
                      shape = RoundedCornerShape(16.dp),
                      modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                      value = diastolicInput,
                      onValueChange = { diastolicInput = it.filter(Char::isDigit) },
                      label = { Text("DBP (mmHg)", fontFamily = ModernDisplayFontFamily) },
                      placeholder = { Text("e.g. 80", fontFamily = ModernDisplayFontFamily) },
                      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                      singleLine = true,
                      shape = RoundedCornerShape(16.dp),
                      modifier = Modifier.weight(1f)
                    )
                  }
                  if (checkInError != null) {
                    Text(
                      text = checkInError.orEmpty(),
                      fontFamily = ModernDisplayFontFamily,
                      fontSize = 11.5.sp,
                      fontWeight = FontWeight.Bold,
                      color = LocalHealthColors.current.danger
                    )
                  }
                  Button(
                    onClick = {
                      if (validateBloodPressureInput()) bpStep = 1
                    },
                    enabled = systolicInput.isNotBlank() && diastolicInput.isNotBlank(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                  ) {
                    Text("Continue", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(17.dp))
                  }
                }

                1 -> CheckInQuestionCard(
                  eyebrow = "BE-FAST: BALANCE",
                  question = "Loss of balance or severe dizziness?",
                  helper = "A sudden spinning, falling, or inability to walk straight is urgent.",
                  accent = LocalHealthColors.current.danger,
                  icon = Icons.AutoMirrored.Filled.DirectionsWalk
                ) {
                  ModernYesNoButtons { answeredYes ->
                    balanceDizziness = answeredYes
                    bpStep = 2
                  }
                }

                2 -> CheckInQuestionCard(
                  eyebrow = "BE-FAST: EYES",
                  question = "Vision change or severe headache?",
                  helper = "New vision loss or a sudden worst-ever headache is urgent.",
                  accent = LocalHealthColors.current.danger,
                  icon = Icons.Default.Visibility
                ) {
                  ModernYesNoButtons { answeredYes ->
                    strokeSevereHeadache = answeredYes
                    bpStep = 3
                  }
                }

                3 -> CheckInQuestionCard(
                  eyebrow = "BE-FAST: FACE",
                  question = "Face drooping?",
                  helper = "Think about a smile: did one side of the face feel different or look uneven?",
                  accent = LocalHealthColors.current.danger,
                  icon = Icons.Default.Face
                ) {
                  ModernYesNoButtons { answeredYes ->
                    strokeFaceDroop = answeredYes
                    bpStep = 4
                  }
                }

                4 -> CheckInQuestionCard(
                  eyebrow = "BE-FAST: ARMS",
                  question = "Arm weak or numb?",
                  helper = "Notice whether one arm felt heavy, weak, or lost feeling.",
                  accent = LocalHealthColors.current.danger,
                  icon = Icons.Default.Accessibility
                ) {
                  ModernYesNoButtons { answeredYes ->
                    strokeArmWeakness = answeredYes
                    bpStep = 5
                  }
                }

                5 -> CheckInQuestionCard(
                  eyebrow = "BE-FAST: SPEECH",
                  question = "Trouble speaking or confusion?",
                  helper = "Slurred words, trouble finding words, or not understanding others matter.",
                  accent = LocalHealthColors.current.danger,
                  icon = Icons.Default.Psychology
                ) {
                  ModernYesNoButtons { answeredYes ->
                    strokeSpeechDifficulty = answeredYes
                    bpStep = 6
                  }
                }

                6 -> CheckInQuestionCard(
                  eyebrow = "BE-FAST: TIME",
                  question = "Is this time-critical?",
                  helper = "If a BE-FAST sign is new, call 108 now. Stroke care works best within 4.5 hours.",
                  accent = LocalHealthColors.current.danger,
                  icon = Icons.Default.Emergency
                ) {
                  if (hasUrgentSymptom) {
                    CompactCall108Button(
                      onCall108 = {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:108")))
                      }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                  }
                  Button(
                    onClick = { bpStep = 7 },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                  ) {
                    Text("Continue", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(17.dp))
                  }
                }

                7 -> CheckInQuestionCard(
                  eyebrow = "HEART SAFEGUARD",
                  question = "Chest pain or breathlessness?",
                  helper = "Chest pressure, tightness, or breathlessness needs urgent care.",
                  accent = LocalHealthColors.current.danger,
                  icon = Icons.Default.Favorite
                ) {
                  ModernYesNoButtons { answeredYes ->
                    chestPainBreathlessness = answeredYes
                    bpStep = 8
                  }
                }

                8 -> CheckInQuestionCard(
                  eyebrow = "HOW YOU FEEL",
                  question = "How do you feel?",
                  helper = "Select all that apply.",
                  accent = LocalHealthColors.current.success,
                  icon = Icons.Default.SentimentSatisfied
                ) {
                  FeelingEmojiOptions(selectedFeelingLabels) { label ->
                    toggleFeelingLabel(label)
                  }
                  Button(
                    onClick = { bpStep = 9 },
                    enabled = selectedFeelingLabels.isNotEmpty(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                  ) {
                    Text("Continue", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(17.dp))
                  }
                }

                9 -> {
                  CheckInQuestionCard(
                    eyebrow = "FINAL STEP",
                    question = "Anything else?",
                    helper = "A short voice note is optional. Recording stops at 50 seconds.",
                    icon = Icons.Default.Mic
                  ) {
                    OutlinedTextField(
                      value = checkInNotes,
                      onValueChange = { checkInNotes = it },
                      label = { Text("Optional note", fontFamily = ModernDisplayFontFamily) },
                      placeholder = { Text("Briefly describe any symptom or side effect.", fontFamily = ModernDisplayFontFamily) },
                      shape = RoundedCornerShape(16.dp),
                      modifier = Modifier.fillMaxWidth().height(96.dp)
                    )

                    Text(
                      text = "Quick trigger tags (optional)",
                      fontFamily = ModernDisplayFontFamily,
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurface
                    )
                    val tagOptions = listOf("High-salt food", "Poor sleep", "High stress", "Skipped meal", "Felt dizzy standing up")
                    FlowRow(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                      verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                      tagOptions.forEach { tag ->
                        val selected = triggerTags.contains(tag)
                        FilterChip(
                          selected = selected,
                          onClick = {
                            if (selected) triggerTags.remove(tag) else triggerTags.add(tag)
                          },
                          label = { Text(tag, fontFamily = ModernDisplayFontFamily, fontSize = 11.5.sp) },
                          shape = RoundedCornerShape(16.dp)
                        )
                      }
                    }

                    VoiceNoteRecorderCard(
                      isRecording = isRecordingAudio,
                      isPlaying = isPlayingAudio,
                      seconds = recordedSeconds,
                      hasRecording = recordedAudioFile != null && !isRecordingAudio,
                      message = audioNoteMessage,
                      enabled = !isSavingCheckIn,
                      onToggleRecording = {
                        if (isRecordingAudio) {
                          stopVoiceRecording()
                        } else if (ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                          ) == PackageManager.PERMISSION_GRANTED) {
                          startVoiceRecording()
                        } else {
                          audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                      },
                      onPlay = {
                        recordedAudioFile?.let { file ->
                          AudioNoteRecorder.stopPlaying()
                          isPlayingAudio = true
                          val started = AudioNoteRecorder.play(file) { isPlayingAudio = false }
                          if (!started) isPlayingAudio = false
                        }
                      },
                      onClear = {
                        AudioNoteRecorder.stopPlaying()
                        isPlayingAudio = false
                        recordedAudioFile?.delete()
                        recordedAudioFile = null
                        recordedSeconds = 0
                        audioNoteMessage = null
                      }
                    )

                    if (needsCall108) {
                      Spacer(modifier = Modifier.height(8.dp))
                      CompactCall108Button(
                        onCall108 = {
                          context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:108")))
                        }
                      )
                      Spacer(modifier = Modifier.height(10.dp))
                    }

                    Button(
                      onClick = { saveBloodPressureCheckIn() },
                      shape = RoundedCornerShape(16.dp),
                      enabled = !isSavingCheckIn,
                      modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                      if (isSavingCheckIn) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                      } else {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save check-in", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold)
                      }
                    }
                  }
                }
              }
            }
          }

          // ==========================================
          // STEP 1: WHAT IS YOUR HEALTH PROBLEM TODAY?
          // ==========================================
          CheckInStep.PROBLEM_SELECT -> {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
            ) {
              if (lastProblemId != null && lastProblem != null) {
                Card(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                      selectedProblems.clear()
                      selectedProblems.add(lastProblemId)
                      adaptiveQuestions = QuestionRepository.getQuestionsForProblem(context, lastProblemId)
                      currentQuestionIndex = 0
                      questionAnswers.clear()
                      currentStep = CheckInStep.COMMON_QUESTIONS
                    },
                  shape = RoundedCornerShape(16.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text("Repeat: $lastProblem", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                      Text("Start with the same concern", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Repeat last check-in", tint = MaterialTheme.colorScheme.primary)
                  }
                }
                Spacer(modifier = Modifier.height(14.dp))
              }

              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp
              ) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  Text(
                    "QUESTION",
                    fontFamily = ModernDisplayFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.primary
                  )
                  Text(
                    "What is your health problem today?",
                    fontFamily = ModernDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  Text(
                    "Select all that apply.",
                    fontFamily = ModernDisplayFontFamily,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }

              Spacer(modifier = Modifier.height(12.dp))

              FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                problemTiles.forEach { tile ->
                  val isSelected = selectedProblems.contains(tile.id)
                  val tileBackground by animateColorAsState(
                    targetValue = if (isSelected) tile.containerColor else MaterialTheme.colorScheme.surface,
                    animationSpec = tween(180),
                    label = "${tile.id}Background"
                  )
                  val tileBorder by animateColorAsState(
                    targetValue = if (isSelected) tile.iconColor else MaterialTheme.colorScheme.outlineVariant,
                    animationSpec = tween(180),
                    label = "${tile.id}Border"
                  )
                  Card(
                    modifier = Modifier
                      .fillMaxWidth(0.485f)
                      .height(72.dp)
                      .clickable {
                        if (tile.isFeelFine) {
                          selectedProblems.clear()
                          selectedProblems.add("feel_fine")
                          currentStep = CheckInStep.FEEL_FINE_WELLBEING
                        } else {
                          if (isSelected) selectedProblems.remove(tile.id)
                          else selectedProblems.add(tile.id)
                        }
                      },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = tileBackground),
                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, tileBorder)
                  ) {
                    Row(
                      modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Box(
                        modifier = Modifier
                          .size(38.dp)
                          .clip(CircleShape)
                          .background(tile.containerColor),
                        contentAlignment = Alignment.Center
                      ) {
                        Icon(tile.icon, contentDescription = tile.defaultLabel, tint = tile.iconColor)
                      }
                      Spacer(modifier = Modifier.width(8.dp))
                      Text(
                        text = tile.defaultLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2
                      )
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              // Continue Button
              Button(
                onClick = {
                  if (selectedProblems.isNotEmpty()) {
                    val primaryProb = selectedProblems.first()
                    adaptiveQuestions = QuestionRepository.getQuestionsForProblem(context, primaryProb)
                    currentQuestionIndex = 0
                    currentStep = CheckInStep.COMMON_QUESTIONS
                  }
                },
                enabled = selectedProblems.isNotEmpty(),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(16.dp)
              ) {
                Text("Continue (${selectedProblems.size} selected)", fontWeight = FontWeight.Bold, fontSize = 15.sp)
              }
            }
          }

          // ==========================================
          // "I FEEL FINE" WELLBEING QUESTIONS
          // ==========================================
          CheckInStep.FEEL_FINE_WELLBEING -> {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center
            ) {
              Icon(Icons.Default.CheckCircle, contentDescription = null, tint = LocalHealthColors.current.success, modifier = Modifier.size(64.dp))
              Spacer(modifier = Modifier.height(12.dp))
              Text("Glad you feel fine!", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurface)
              Text("Two quick checks for your health record", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

              Spacer(modifier = Modifier.height(24.dp))

              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp
              ) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  Text(
                    "QUESTION 1",
                    fontFamily = ModernDisplayFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.primary
                  )
                  Text(
                    "Slept well?",
                    fontFamily = ModernDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                }
              }
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ModernCompactChoiceButton(
                  label = "Yes, rested",
                  selected = sleptWell == true,
                  onClick = { sleptWell = true },
                  modifier = Modifier.weight(1f)
                )
                ModernCompactChoiceButton(
                  label = "No / Restless",
                  selected = sleptWell == false,
                  onClick = { sleptWell = false },
                  modifier = Modifier.weight(1f)
                )
              }

              Spacer(modifier = Modifier.height(12.dp))

              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp
              ) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  Text(
                    "QUESTION 2",
                    fontFamily = ModernDisplayFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.primary
                  )
                  Text(
                    "Weak or tired?",
                    fontFamily = ModernDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                }
              }
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ModernCompactChoiceButton(
                  label = "No, normal",
                  selected = unusualFatigue == false,
                  onClick = { unusualFatigue = false },
                  modifier = Modifier.weight(1f)
                )
                ModernCompactChoiceButton(
                  label = "Yes, tired",
                  selected = unusualFatigue == true,
                  onClick = { unusualFatigue = true },
                  modifier = Modifier.weight(1f)
                )
              }

              Spacer(modifier = Modifier.height(24.dp))

              Button(
                onClick = {
                  val fineLog = DailyHealthLog(
                    id = "LOG-${System.currentTimeMillis()}",
                    patientId = patient.uid,
                    timestamp = System.currentTimeMillis(),
                    overallFeeling = "Great",
                    bodyRegion = "General",
                    primarySymptoms = listOf("Feeling Fine / Normal Wellbeing"),
                    painSeverity = 1,
                    duration = "Today",
                    vitalsSnapshot = "Slept: ${if (sleptWell == true) "Good" else "Restless"}, Fatigue: ${if (unusualFatigue == true) "Yes" else "None"}",
                    patientNotes = "Patient logged feeling fine.",
                    aiPreliminaryFeedback = "Vital routine check recorded. Maintain hydration and balanced meals."
                  )
                  HealthDataManager.addDailyLog(fineLog, context)
                  onNavigateToDoctorSummary()
                },
                enabled = sleptWell != null && unusualFatigue != null,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LocalHealthColors.current.success),
                shape = RoundedCornerShape(16.dp)
              ) {
                Text("Save Daily Record", fontWeight = FontWeight.Bold, fontSize = 15.sp)
              }
            }
          }

          // ==========================================
          // STEP 2: COMMON QUESTIONS (Duration, Severity, Trend)
          // ==========================================
          CheckInStep.COMMON_QUESTIONS -> {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
            ) {
              Text("Details", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
              Text("Duration, severity, and trend", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

              Spacer(modifier = Modifier.height(18.dp))

              // 1. Duration
              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp
              ) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  Text(
                    "QUESTION 1",
                    fontFamily = ModernDisplayFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.primary
                  )
                  Text(
                    "How long have you had this?",
                    fontFamily = ModernDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                }
              }
              Spacer(modifier = Modifier.height(8.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Today", "2-3 Days", "1 Week", "Long Time").forEach { d ->
                  ModernCompactChoiceButton(
                    label = d,
                    selected = durationAnswer == d,
                    onClick = { durationAnswer = d },
                    modifier = Modifier.weight(1f)
                  )
                }
              }

              Spacer(modifier = Modifier.height(20.dp))

              // 2. Severity (3 Face Icons)
              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp
              ) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  Text(
                    "QUESTION 2",
                    fontFamily = ModernDisplayFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.primary
                  )
                  Text(
                    "How bad is it?",
                    fontFamily = ModernDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                }
              }
              Spacer(modifier = Modifier.height(8.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val severities = listOf(
                  Triple("Mild", 3, Icons.Default.SentimentSatisfied),
                  Triple("Moderate", 5, Icons.Default.SentimentNeutral),
                  Triple("Severe", 8, Icons.Default.SentimentDissatisfied)
                )
                severities.forEach { (label, score, icon) ->
                  val selected = severityScore == score
                  Card(
                    modifier = Modifier
                      .weight(1f)
                      .clickable { severityScore = score },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                      containerColor = if (selected) {
                        when (score) {
                          3 -> LocalHealthColors.current.successContainer
                          5 -> LocalHealthColors.current.warningContainer
                          else -> LocalHealthColors.current.dangerContainer
                        }
                      } else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                      if (selected) 2.dp else 1.dp,
                      if (selected) {
                        when (score) {
                          3 -> LocalHealthColors.current.success
                          5 -> LocalHealthColors.current.warning
                          else -> LocalHealthColors.current.danger
                        }
                      } else MaterialTheme.colorScheme.outlineVariant
                    )
                  ) {
                    Column(
                      modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                      horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                      Icon(icon, contentDescription = label, modifier = Modifier.size(36.dp), tint = if (score > 6) LocalHealthColors.current.danger else MaterialTheme.colorScheme.primary)
                      Spacer(modifier = Modifier.height(6.dp))
                      Text(label, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(20.dp))

              // 3. Trend (Better, Same, Worse)
              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp
              ) {
                Column(
                  modifier = Modifier.padding(16.dp),
                  verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                  Text(
                    "QUESTION 3",
                    fontFamily = ModernDisplayFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.primary
                  )
                  Text(
                    "Better or worse?",
                    fontFamily = ModernDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                }
              }
              Spacer(modifier = Modifier.height(8.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Better", "Same", "Worse").forEach { t ->
                  ModernCompactChoiceButton(
                    label = t,
                    selected = trendAnswer == t,
                    onClick = { trendAnswer = t },
                    modifier = Modifier.weight(1f)
                  )
                }
              }

              Spacer(modifier = Modifier.height(28.dp))

              if (!commonQuestionsAnswered) {
                Text(
                  text = "Choose one answer in each row to continue.",
                  fontSize = 11.5.sp,
                  color = LocalHealthColors.current.warning,
                  modifier = Modifier.padding(bottom = 8.dp)
                )
              }

              Button(
                onClick = {
                  if (adaptiveQuestions.isNotEmpty()) {
                    currentStep = CheckInStep.ADAPTIVE_QUESTION
                  } else {
                    currentStep = CheckInStep.TRIAGE_RESULT
                  }
                },
                enabled = commonQuestionsAnswered,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(16.dp)
              ) {
                Text("Next: Specific Questions", fontWeight = FontWeight.Bold, fontSize = 15.sp)
              }
            }
          }

          // ==========================================
          // STEP 3: ADAPTIVE PROBLEM-SPECIFIC QUESTIONS
          // ==========================================
          CheckInStep.ADAPTIVE_QUESTION -> {
            val question = adaptiveQuestions.getOrNull(currentQuestionIndex)
            if (question != null) {
              val questionText = question.text[currentLanguage.code] ?: question.text["en"] ?: "Health question"

              Column(
                modifier = Modifier
                  .fillMaxSize()
                  .verticalScroll(rememberScrollState())
                  .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth(),
                  verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Text(
                      text = "QUESTION ${currentQuestionIndex + 1} OF ${adaptiveQuestions.size}",
                      fontFamily = ModernDisplayFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 11.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    TextButton(onClick = { handleCheckInBack() }) {
                      Text("Back", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                  }

                  Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    tonalElevation = 1.dp
                  ) {
                    Column(
                      modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                      horizontalAlignment = Alignment.CenterHorizontally,
                      verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                      Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(percent = 50)
                      ) {
                        Text(
                          text = "QUESTION",
                          fontFamily = ModernDisplayFontFamily,
                          fontWeight = FontWeight.ExtraBold,
                          fontSize = 10.sp,
                          color = MaterialTheme.colorScheme.primary,
                          modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                      }
                      Text(
                        text = questionText,
                        fontFamily = ModernDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                      )
                    }
                  }

                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    adaptiveQuestions.forEachIndexed { idx, _ ->
                      Box(
                        modifier = Modifier
                          .size(if (idx == currentQuestionIndex) 10.dp else 8.dp)
                          .clip(CircleShape)
                          .background(if (idx <= currentQuestionIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
                      )
                      if (idx != adaptiveQuestions.lastIndex) {
                        Spacer(modifier = Modifier.width(6.dp))
                      }
                    }
                  }

                  when (question.answerType) {
                    "yes_no" -> {
                      ModernBinaryAnswerButtons { answer ->
                        val check = RedFlagRules.evaluateAnswer(question.id, answer, question.redFlagCondition)
                        if (check.isRedFlag) {
                          redFlagResult = check
                          currentStep = CheckInStep.RED_FLAG_INTERCEPT
                        } else {
                          questionAnswers.add(Pair(question.id, answer))
                          if (currentQuestionIndex + 1 < adaptiveQuestions.size) currentQuestionIndex++
                          else currentStep = CheckInStep.TRIAGE_RESULT
                        }
                      }
                    }

                    "single_choice", "body_picture" -> {
                      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        question.options.forEach { opt ->
                          val label = opt.label[currentLanguage.code] ?: opt.label["en"] ?: opt.id
                          Card(
                            modifier = Modifier
                              .fillMaxWidth()
                              .height(64.dp)
                              .clickable {
                                val check = RedFlagRules.evaluateAnswer(question.id, opt.id, question.redFlagCondition)
                                if (check.isRedFlag) {
                                  redFlagResult = check
                                  currentStep = CheckInStep.RED_FLAG_INTERCEPT
                                } else {
                                  questionAnswers.add(Pair(question.id, opt.id))
                                  if (currentQuestionIndex + 1 < adaptiveQuestions.size) currentQuestionIndex++
                                  else currentStep = CheckInStep.TRIAGE_RESULT
                                }
                              },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant)
                          ) {
                            Row(
                              modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                              verticalAlignment = Alignment.CenterVertically
                            ) {
                              Icon(Icons.Default.TripOrigin, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                              Spacer(modifier = Modifier.width(12.dp))
                              Text(label, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                          }
                        }
                      }
                    }

                    "stepper" -> {
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                      ) {
                        IconButton(
                          onClick = { if (stepperCount > 0) stepperCount-- },
                          modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.outlineVariant)
                        ) {
                          Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = MaterialTheme.colorScheme.onSurface)
                        }

                        Text(
                          text = stepperCount.toString(),
                          fontWeight = FontWeight.Bold,
                          fontSize = 42.sp,
                          modifier = Modifier.padding(horizontal = 32.dp),
                          color = MaterialTheme.colorScheme.onSurface
                        )

                        IconButton(
                          onClick = { stepperCount++ },
                          modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                        ) {
<<<<<<< HEAD
                          coil.compose.AsyncImage(
                            model = "file:///android_asset/add_medicine.png",
                            contentDescription = "Increase",
                            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                            modifier = Modifier.size(24.dp)
                          )
=======
                          Icon(Icons.Default.Add, contentDescription = "Increase", tint = MaterialTheme.colorScheme.primary)
>>>>>>> origin/main
                        }
                      }

                      Spacer(modifier = Modifier.height(20.dp))

                      Button(
                        onClick = {
                          questionAnswers.add(Pair(question.id, stepperCount.toString()))
                          if (currentQuestionIndex + 1 < adaptiveQuestions.size) currentQuestionIndex++
                          else currentStep = CheckInStep.TRIAGE_RESULT
                        },
                        modifier = Modifier
                          .fillMaxWidth()
                          .height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(16.dp)
                      ) {
                        Text("Confirm Count: $stepperCount", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                      }
                    }
                  }
                }

                // Every clinical question needs an explicit answer before moving on.
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  TextButton(onClick = {
                    questionAnswers.add(Pair(question.id, "dont_know"))
                    if (currentQuestionIndex + 1 < adaptiveQuestions.size) currentQuestionIndex++
                    else currentStep = CheckInStep.TRIAGE_RESULT
                  }) {
                    Text("I don't know", color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }

                  Text(
                    text = "Question ${currentQuestionIndex + 1}/${adaptiveQuestions.size}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.outline
                  )

                  Text(
                    text = "Choose an answer",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
            }
          }

          // ==========================================
          // STEP 4: RED FLAG INTERCEPT SCREEN
          // ==========================================
          CheckInStep.RED_FLAG_INTERCEPT -> {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center
            ) {
              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.42f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.28f))
              ) {
                Column(
                  modifier = Modifier.padding(20.dp),
                  horizontalAlignment = Alignment.CenterHorizontally
                ) {
                  Box(
                    modifier = Modifier
                      .size(56.dp)
                      .clip(CircleShape)
                      .background(MaterialTheme.colorScheme.error.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      Icons.Default.Warning,
                      contentDescription = "Emergency",
                      tint = MaterialTheme.colorScheme.error,
                      modifier = Modifier.size(32.dp)
                    )
                  }
                  Spacer(modifier = Modifier.height(14.dp))
                  Text(
                    "Urgent care needed",
                    fontFamily = ModernDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                  )
                  Spacer(modifier = Modifier.height(8.dp))
                  Text(
                    text = redFlagResult?.triggerReason ?: "Acute clinical risk detected",
                    fontFamily = ModernDisplayFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                  )
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = redFlagResult?.clinicalExplanation ?: "Requires urgent evaluation at nearest emergency hospital.",
                    fontFamily = ModernDisplayFontFamily,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                  )

                  Spacer(modifier = Modifier.height(24.dp))

                  Button(
                    onClick = {
                      val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:108"))
                      context.startActivity(intent)
                    },
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(54.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(16.dp)
                  ) {
                    Icon(Icons.Default.Call, contentDescription = null)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                      "CALL 108 AMBULANCE",
                      fontFamily = ModernDisplayFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 15.sp
                    )
                  }

                  Spacer(modifier = Modifier.height(10.dp))

                  OutlinedButton(
                    onClick = onNavigateToEmergency,
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(52.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                      containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                      contentColor = MaterialTheme.colorScheme.error
                    ),
                    shape = RoundedCornerShape(16.dp)
                  ) {
                    Icon(Icons.Default.Emergency, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                      "SEND OFFLINE SOS",
                      fontFamily = ModernDisplayFontFamily,
                      color = MaterialTheme.colorScheme.error,
                      fontWeight = FontWeight.Bold,
                      fontSize = 14.sp
                    )
                  }

                  Spacer(modifier = Modifier.height(12.dp))

                  Text(
                    "ASHA contact is not linked. You can share this update with an approved worker from your care-team settings.",
                    fontFamily = ModernDisplayFontFamily,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                  )
                }
              }
            }
          }

          // ==========================================
          // STEP 5: TRIAGE RESULT (Green / Yellow / Red)
          // ==========================================
          CheckInStep.TRIAGE_RESULT -> {
            val isSevere = severityScore >= 8 || selectedProblems.contains("chest_heart")
            val isModerate = severityScore >= 5

            val triageColor = when {
              isSevere -> LocalHealthColors.current.danger
              isModerate -> LocalHealthColors.current.warning
              else -> LocalHealthColors.current.success
            }
            val triageBg = when {
              isSevere -> LocalHealthColors.current.dangerContainer
              isModerate -> LocalHealthColors.current.warningContainer
              else -> LocalHealthColors.current.successContainer
            }
            val triageTitle = when {
              isSevere -> "High Priority Review"
              isModerate -> "Moderate Discomfort"
              else -> "Mild / Stable Condition"
            }
            val triageNextStep = when {
              isSevere -> "Seek prompt medical evaluation at a nearby health centre or contact your care team."
              isModerate -> "Consider contacting a healthcare professional or rest with oral fluids."
              else -> "Rest at home, drink boiled warm water, and monitor symptoms."
            }

            Column(
              modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center
            ) {
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = triageBg),
                border = BorderStroke(1.5.dp, triageColor)
              ) {
                Column(
                  modifier = Modifier.padding(20.dp),
                  horizontalAlignment = Alignment.CenterHorizontally
                ) {
                  Icon(Icons.Default.LocalHospital, contentDescription = null, tint = triageColor, modifier = Modifier.size(52.dp))
                  Spacer(modifier = Modifier.height(10.dp))
                  Text(triageTitle, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = triageColor)
                  Spacer(modifier = Modifier.height(8.dp))
                  Text(triageNextStep, textAlign = TextAlign.Center, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                }
              }

              Spacer(modifier = Modifier.height(16.dp))

              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
              ) {
                Text(
                  text = "Notice: Guidance only, not a formal medical diagnosis.",
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.padding(12.dp)
                )
              }

              Spacer(modifier = Modifier.height(28.dp))

              Button(
                onClick = { currentStep = CheckInStep.NOTES_OPTIONAL },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(16.dp)
              ) {
                Text("Next: Add Doctor Note", fontWeight = FontWeight.Bold, fontSize = 15.sp)
              }
            }
          }

          // ==========================================
          // STEP 6: OPTIONAL PATIENT NOTES (AUDIO + TEXT)
          // ==========================================
          CheckInStep.NOTES_OPTIONAL -> {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Text("Add a note for your doctor", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
              Text("Record up to 50 seconds or type.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

              Spacer(modifier = Modifier.height(20.dp))

              // Assisted Mode Toggle (ASHA Worker / Family)
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Column {
                    Text("Assisted Entry Mode", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                    Text("ASHA worker or family entering for patient", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                  Switch(
                    checked = isAssistedEntry,
                    onCheckedChange = { isAssistedEntry = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.primary)
                  )
                }
              }

              Spacer(modifier = Modifier.height(20.dp))

              // Audio Record Box
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, if (isRecordingAudio) LocalHealthColors.current.danger else MaterialTheme.colorScheme.outlineVariant)
              ) {
                Column(
                  modifier = Modifier.padding(20.dp),
                  horizontalAlignment = Alignment.CenterHorizontally
                ) {
                  if (recordedAudioFile != null && !isRecordingAudio) {
                    Text("Audio Note Recorded (${recordedSeconds}s)", fontWeight = FontWeight.Bold, color = LocalHealthColors.current.success)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                      IconButton(
                        onClick = {
                          if (isPlayingAudio) {
                            AudioNoteRecorder.stopPlaying()
                            isPlayingAudio = false
                          } else {
                            recordedAudioFile?.let { f ->
                              isPlayingAudio = AudioNoteRecorder.startPlaying(f) {
                                isPlayingAudio = false
                              }
                            }
                          }
                        },
                        modifier = Modifier
                          .size(48.dp)
                          .clip(CircleShape)
                          .background(MaterialTheme.colorScheme.primaryContainer)
                      ) {
                        Icon(if (isPlayingAudio) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Play", tint = MaterialTheme.colorScheme.primary)
                      }
                      IconButton(
                        onClick = {
                          AudioNoteRecorder.stopPlaying()
                          isPlayingAudio = false
                          recordedAudioFile?.delete()
                          recordedAudioFile = null
                          recordedSeconds = 0
                          audioNoteMessage = null
                        },
                        modifier = Modifier
                          .size(48.dp)
                          .clip(CircleShape)
                          .background(MaterialTheme.colorScheme.surfaceVariant)
                      ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Re-record", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                      }
                    }
                  } else {
                    IconButton(
                      onClick = {
                        if (isRecordingAudio) {
                          stopVoiceRecording()
                        } else {
                          val hasPermission = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                          ) == PackageManager.PERMISSION_GRANTED
                          if (hasPermission) {
                            startVoiceRecording()
                          } else {
                            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                          }
                        }
                      },
                      modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(if (isRecordingAudio) LocalHealthColors.current.danger else MaterialTheme.colorScheme.primaryContainer)
                    ) {
                      Icon(
                        if (isRecordingAudio) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = if (isRecordingAudio) "Stop voice note recording" else "Record voice note",
                        tint = if (isRecordingAudio) LocalHealthColors.current.onDanger else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                      )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                      text = if (isRecordingAudio) "Recording: ${recordedSeconds}s / 50s" else "Tap Mic to Record Note",
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 13.sp,
                      color = if (isRecordingAudio) LocalHealthColors.current.danger else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                  audioNoteMessage?.let { message ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                      text = message,
                      fontSize = 11.sp,
                      color = if (message.startsWith("Voice note recorded")) LocalHealthColors.current.success else LocalHealthColors.current.danger,
                      textAlign = TextAlign.Center
                    )
                  }
                  if (recordedAudioFile != null && !isRecordingAudio) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Audio is saved privately and shared only when you share a health report.",
                      fontSize = 10.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      textAlign = TextAlign.Center
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              // Type Instead option (max 300 chars)
              if (!showTypeInstead) {
                TextButton(onClick = { showTypeInstead = true }) {
                  Text("Type note instead (Max 300 characters)", color = MaterialTheme.colorScheme.primary, fontSize = 13.sp)
                }
              } else {
                OutlinedTextField(
                  value = noteTypedText,
                  onValueChange = {
                    if (it.length <= 300) {
                      noteTypedText = it
                      // A manually edited note is not a confirmed device transcript.
                      confirmedDeviceTranscript = null
                      transcriptConfirmedByUser = false
                      candidateFromDeviceRecognizer = false
                    }
                  },
                  label = { Text("Note for doctor (optional)") },
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(16.dp),
                  maxLines = 3,
                  colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = MaterialTheme.colorScheme.primary)
                )
                Text(
                  text = "${noteTypedText.length}/300 chars",
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.outline,
                  modifier = Modifier.align(Alignment.End)
                )
              }

              Spacer(modifier = Modifier.height(12.dp))

              GuidedSpeechToTextCard(
                isListening = isSttListening,
                candidateText = candidateTranscript,
                message = sttMessage,
                onStart = { startDeviceSpeechToText() },
                onStop = { DeviceSpeechToTextManager.cancel() },
                onUse = { useCandidateTranscript() },
                onDiscard = { discardCandidateTranscript() }
              )

              Spacer(modifier = Modifier.height(14.dp))

              // Emergency reminder banner
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                  containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.38f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.24f))
              ) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    Icons.Default.Emergency,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    "Emergency? Call 108. Voice notes are not checked for danger.",
                    fontFamily = ModernDisplayFontFamily,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.error
                  )
                }
              }

              Spacer(modifier = Modifier.height(24.dp))

              Button(
                onClick = { currentStep = CheckInStep.SUMMARY_CONFIRM },
                enabled = !isRecordingAudio,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(16.dp)
              ) {
                Text("Review Summary", fontWeight = FontWeight.Bold, fontSize = 15.sp)
              }
            }
          }

          // ==========================================
          // STEP 7: "IS THIS CORRECT?" SUMMARY & SAVE
          // ==========================================
          CheckInStep.SUMMARY_CONFIRM -> {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
            ) {
              Text("Is this correct?", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.onSurface)
              Text("Review before saving and sending to doctor", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

              Spacer(modifier = Modifier.height(18.dp))

              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
              ) {
                Column(modifier = Modifier.padding(16.dp)) {
                  Text("PROBLEMS REPORTED", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(selectedProblems.joinToString(", ").ifBlank { "General Health Check" }, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)

                  Spacer(modifier = Modifier.height(12.dp))
                  Text("TIMELINE & INTENSITY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                  Spacer(modifier = Modifier.height(4.dp))
                  Text("Duration: $durationAnswer • Severity: $severityScore/10 • Trend: $trendAnswer", fontSize = 13.sp)

                  if (questionAnswers.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("SPECIFIC ANSWERS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    questionAnswers.forEach { (qId, ans) ->
                      Text("• $qId: $ans", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                  }

                  if (recordedAudioFile != null || noteTypedText.isNotBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("PATIENT NOTE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(4.dp))
                    if (recordedAudioFile != null) Text("• Audio recorded (${recordedSeconds}s)", fontSize = 12.sp)
                    if (noteTypedText.isNotBlank()) Text("• \"$noteTypedText\"", fontSize = 12.sp)
                  }
                }
              }

              Spacer(modifier = Modifier.height(24.dp))

              Button(
                onClick = {
                  if (isSavingCheckIn) return@Button
                  isSavingCheckIn = true
                  val logId = "LOG-${System.currentTimeMillis()}"
                  val voiceFile = recordedAudioFile?.takeIf { it.exists() && it.length() > 0L }
                  val voiceDuration = if (voiceFile != null) recordedSeconds else 0
                  scope.launch {
                    val voiceUrl = if (voiceFile != null && voiceDuration > 0) {
                      DailyCheckInAudioUploader.upload(patient.uid, logId, voiceFile).fold(
                        onSuccess = { url -> url },
                        onFailure = { error ->
                          Toast.makeText(
                            context,
                            "Voice note could not be uploaded: ${error.message ?: "Unknown error"}. It stays on this device.",
                            Toast.LENGTH_LONG
                          ).show()
                          ""
                        }
                      )
                    } else {
                      ""
                    }
                    val newLog = DailyHealthLog(
                      id = logId,
                      patientId = patient.uid,
                      timestamp = System.currentTimeMillis(),
                      overallFeeling = if (severityScore > 6) "Unwell" else "Fair",
                      bodyRegion = selectedProblems.firstOrNull() ?: "General",
                      primarySymptoms = selectedProblems.distinct(),
                      painSeverity = severityScore,
                      duration = durationAnswer,
                      vitalsSnapshot = "Trend: $trendAnswer, QVersion: ${QuestionRepository.VERSION}",
                      patientNotes = noteTypedText.ifBlank { "Voice note attached" },
                      aiPreliminaryFeedback = "Check-in logged successfully with Question Set v${QuestionRepository.VERSION}.",
                      audioNoteUrl = voiceUrl,
                      audioNoteLocalPath = voiceFile?.absolutePath.orEmpty(),
                      audioDurationSec = voiceDuration
                    )
                    HealthDataManager.addDailyLog(newLog, context)

                    // Save Note if recorded
                    if (voiceFile != null || noteTypedText.isNotBlank()) {
                      val noteId = "NOTE-${System.currentTimeMillis()}"
                      // isTranscribed means only this: the patient accepted text that the
                      // device recognizer actually produced. Never infer it from language.
                      val confirmedTranscript = SpeechToTextPolicy.confirmedTranscriptForNote(
                        candidate = confirmedDeviceTranscript,
                        confirmedByUser = transcriptConfirmedByUser,
                        cameFromDeviceRecognizer = candidateFromDeviceRecognizer
                      )
                      val patientNote = PatientNote(
                        id = noteId,
                        patientId = patient.uid,
                        timestamp = System.currentTimeMillis(),
                        audioFilePath = voiceFile?.absolutePath.orEmpty(),
                        audioDurationSec = voiceDuration,
                        typedText = noteTypedText,
                        transcriptText = confirmedTranscript.orEmpty(),
                        isTranscribed = confirmedTranscript != null,
                        languageCode = currentLanguage.code,
                        isAssistedEntry = isAssistedEntry,
                        assistedByRole = if (isAssistedEntry) assistedRole else "",
                        assistedByName = if (isAssistedEntry) assistedRole else "",
                        syncStatus = "SAVED_LOCAL"
                      )
                      HealthDataManager.addPatientNote(patientNote, context)
                    }

                    LocaleManager.speakAloud(context, "Check-in complete and saved to your health profile.", R.raw.welcome_en)
                    onNavigateToDoctorSummary()
                  }
                },
                enabled = !isSavingCheckIn,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(16.dp)
              ) {
                Text("Save and Finish", fontWeight = FontWeight.Bold, fontSize = 16.sp)
              }
            }
          }
        }
      }
      }
    }
  }
}
