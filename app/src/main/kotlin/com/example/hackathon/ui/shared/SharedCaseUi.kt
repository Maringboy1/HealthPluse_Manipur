package com.example.hackathon.ui.shared

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hackathon.data.HealthDataManager
import com.example.hackathon.data.firebase.FirebaseHealthRepository
import com.example.hackathon.data.model.SharedCase
import com.example.hackathon.data.model.SharedCheckIn
import com.example.hackathon.data.voice.AudioNoteRecorder
import com.example.hackathon.data.voice.SharedCaseVoiceUploader
import com.example.hackathon.ui.theme.AppRadius
import com.example.hackathon.ui.theme.AppSpacing
import com.example.hackathon.ui.theme.LocalHealthColors
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import com.example.hackathon.util.hasUrgentFeeling
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private fun sharedCaseDate(timestamp: Long): String {
  if (timestamp <= 0L) return "Not specified"
  return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(timestamp))
}

fun formatSharedCaseRange(start: Long, end: Long): String {
  if (start <= 0L || end < start) return "Date range not shared"
  return "${sharedCaseDate(start)} to ${sharedCaseDate(end)}"
}

private fun checkInTime(timestamp: Long): String {
  return SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(timestamp))
}

@Composable
private fun DossierSectionTitle(title: String, subtitle: String? = null) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = title,
      fontFamily = ModernDisplayFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 15.sp,
      color = MaterialTheme.colorScheme.onSurface
    )
    subtitle?.let {
      Text(
        text = it,
        fontFamily = ModernDisplayFontFamily,
        fontSize = 11.5.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}

@Composable
private fun OverviewLine(label: String, value: String, valueColor: Color? = null) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(
      text = label,
      fontFamily = ModernDisplayFontFamily,
      fontSize = 12.sp,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.weight(1f)
    )
    Text(
      text = value,
      fontFamily = ModernDisplayFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 12.sp,
      color = valueColor ?: MaterialTheme.colorScheme.onSurface
    )
  }
}

@Composable
private fun CheckInPill(text: String, tone: PillTone = PillTone.NEUTRAL) {
  val (container, content, border) = when (tone) {
    PillTone.TAKEN -> Triple(
      LocalHealthColors.current.successContainer,
      LocalHealthColors.current.success,
      LocalHealthColors.current.success.copy(alpha = 0.4f)
    )
    PillTone.MISSED -> Triple(
      LocalHealthColors.current.dangerContainer,
      LocalHealthColors.current.danger,
      LocalHealthColors.current.danger.copy(alpha = 0.4f)
    )
    PillTone.NEUTRAL -> Triple(
      MaterialTheme.colorScheme.surface,
      MaterialTheme.colorScheme.onSurfaceVariant,
      MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    )
  }
  Surface(
    shape = RoundedCornerShape(AppRadius.control),
    color = container,
    border = BorderStroke(0.75.dp, border)
  ) {
    Text(
      text = text,
      fontFamily = ModernDisplayFontFamily,
      fontSize = 10.5.sp,
      color = content,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
    )
  }
}

private enum class PillTone { NEUTRAL, TAKEN, MISSED }

@Composable
fun SharedCaseClinicalOverviewCard(case: SharedCase) {
  val logs = case.includedCheckIns
  val now = System.currentTimeMillis()
  val sevenDaysAgo = now - 7L * 24 * 60 * 60 * 1000
  val thirtyDaysAgo = now - 30L * 24 * 60 * 60 * 1000
  val logs7 = logs.filter { it.timestamp >= sevenDaysAgo }
  val logs30 = logs.filter { it.timestamp >= thirtyDaysAgo }

  fun averageBp(items: List<SharedCheckIn>): String {
    val valid = items.filter { it.systolic > 0 && it.diastolic > 0 }
    if (valid.isEmpty()) return "No data"
    return "${valid.map { it.systolic }.average().roundToInt()}/${valid.map { it.diastolic }.average().roundToInt()} mmHg"
  }

  fun averagePulse(items: List<SharedCheckIn>): String {
    val valid = items.filter { it.pulse > 0 }
    if (valid.isEmpty()) return "No data"
    return "${valid.map { it.pulse }.average().roundToInt()} bpm"
  }

  fun isUrgent(checkIn: SharedCheckIn): Boolean =
    checkIn.balanceDizziness || checkIn.strokeFaceDroop || checkIn.strokeArmWeakness ||
      checkIn.strokeSpeechDifficulty || checkIn.strokeSevereHeadache || checkIn.chestPainBreathlessness ||
      checkIn.systolic >= 180 || (checkIn.systolic in 1..90) || checkIn.diastolic >= 120 ||
      hasUrgentFeeling(checkIn.overallFeeling)

  val medsLogs = logs30.filter { it.medicationTakenStatus != null }
  val medsTaken = medsLogs.count { it.medicationTakenStatus == "YES" }
  val urgentCount = logs30.count(::isUrgent)

  Card(
    shape = RoundedCornerShape(AppRadius.card),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(
      0.75.dp,
      MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(AppSpacing.md),
      verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            Icons.Default.Analytics,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
          )
        }
        Spacer(modifier = Modifier.size(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Clinical overview",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "Calculated from shared check-ins.",
            fontFamily = ModernDisplayFontFamily,
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(AppRadius.control),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(
          0.75.dp,
          MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
        ),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(AppSpacing.md),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          OverviewLine("7-day average BP", averageBp(logs7))
          OverviewLine("30-day average BP", averageBp(logs30))
          OverviewLine("7-day average pulse", averagePulse(logs7))
          OverviewLine("30-day average pulse", averagePulse(logs30))
          OverviewLine(
            "Medication entries",
            if (medsLogs.isEmpty()) "No medication data" else "$medsTaken/${medsLogs.size} days"
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(AppRadius.control),
        color = if (urgentCount > 0) {
          LocalHealthColors.current.dangerContainer
        } else {
          LocalHealthColors.current.successContainer
        },
        border = BorderStroke(
          0.75.dp,
          if (urgentCount > 0) {
            LocalHealthColors.current.danger.copy(alpha = 0.4f)
          } else {
            LocalHealthColors.current.success.copy(alpha = 0.4f)
          }
        ),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            Icons.Default.Warning,
            contentDescription = null,
            tint = if (urgentCount > 0) {
              LocalHealthColors.current.danger
            } else {
              LocalHealthColors.current.success
            },
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.size(8.dp))
          Text(
            text = "Flagged urgent check-ins (30 days): $urgentCount",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = if (urgentCount > 0) {
              LocalHealthColors.current.danger
            } else {
              LocalHealthColors.current.success
            }
          )
        }
      }
    }
  }
}

@Composable
fun SharedCaseEvidenceSection(case: SharedCase) {
  val context = androidx.compose.ui.platform.LocalContext.current
  Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
    DossierSectionTitle(
      title = "Shared check-ins",
      subtitle = "Range: ${formatSharedCaseRange(case.rangeStart, case.rangeEnd)} • ${case.includedCheckIns.size} check-in(s) included"
    )
    SharedCaseClinicalOverviewCard(case)
    case.includedCheckIns.forEach { checkIn ->
      Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AppRadius.control),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(
          0.75.dp,
          MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
        )
      ) {
        Column(
          modifier = Modifier.padding(AppSpacing.md),
          verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
        ) {
          Text(
            text = "${checkInTime(checkIn.timestamp)} • ${checkIn.overallFeeling.ifBlank { "Feeling not recorded" }}",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "BP ${checkIn.systolic}/${checkIn.diastolic} • Pulse ${checkIn.pulse} bpm",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.5.sp,
            color = MaterialTheme.colorScheme.primary
          )
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val medsLabel = when (checkIn.medicationTakenStatus) {
              "YES" -> "Meds: Taken"
              "MISSED" -> "Meds: Missed"
              "NOT_YET" -> "Meds: Not yet"
              else -> "Meds: Not recorded"
            }
            CheckInPill(
              text = medsLabel,
              tone = when (checkIn.medicationTakenStatus) {
                "YES" -> PillTone.TAKEN
                "MISSED" -> PillTone.MISSED
                else -> PillTone.NEUTRAL
              }
            )
            checkIn.restedBeforeReading?.let { rested ->
              CheckInPill(text = "Rested: ${if (rested) "Yes" else "No"}")
            }
            if (checkIn.triggerTags.isNotEmpty()) {
              CheckInPill(text = "Triggers: ${checkIn.triggerTags.joinToString(", ")}")
            }
          }
          val strokeSigns = buildList {
            if (checkIn.balanceDizziness) add("balance/dizziness")
            if (checkIn.strokeSevereHeadache) add("vision/headache")
            if (checkIn.strokeFaceDroop) add("face droop")
            if (checkIn.strokeArmWeakness) add("arm weakness")
            if (checkIn.strokeSpeechDifficulty) add("speech difficulty")
            if (checkIn.chestPainBreathlessness) add("chest pain/breathlessness")
          }
          Text(
            text = if (strokeSigns.isEmpty()) "No stroke signs flagged" else "Stroke signs: ${strokeSigns.joinToString(", ")}",
            fontFamily = ModernDisplayFontFamily,
            fontSize = 11.5.sp,
            color = if (strokeSigns.isEmpty()) {
              MaterialTheme.colorScheme.onSurfaceVariant
            } else {
              LocalHealthColors.current.danger
            }
          )
          if (checkIn.patientNotes.isNotBlank()) {
            Text(
              text = "Notes: ${checkIn.patientNotes}",
              fontFamily = ModernDisplayFontFamily,
              fontSize = 11.5.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
          }
          if (checkIn.audioNoteUrl.isNotBlank()) {
            Surface(
              shape = RoundedCornerShape(AppRadius.control),
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                IconButton(onClick = { AudioNoteRecorder.playUrl(context, checkIn.audioNoteUrl) }) {
                  Icon(Icons.Default.PlayArrow, contentDescription = "Play check-in voice note")
                }
                Text(
                  text = "Patient voice note (${checkIn.audioDurationSec}s)",
                  fontFamily = ModernDisplayFontFamily,
                  fontSize = 11.5.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }
            }
          }
        }
      }
    }
    if (case.voiceNoteUrl.isNotBlank()) {
      Surface(
        shape = RoundedCornerShape(AppRadius.control),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(onClick = { AudioNoteRecorder.playUrl(context, case.voiceNoteUrl) }) {
            Icon(Icons.Default.PlayArrow, contentDescription = "Play patient voice note")
          }
          Text(
            text = "Patient voice note (${case.voiceNoteDurationSec}s)",
            fontFamily = ModernDisplayFontFamily,
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
        }
      }
    }
    if (case.doctorReply.isNotBlank()) {
      Surface(
        shape = RoundedCornerShape(AppRadius.control),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = "Prescription: ${case.doctorReply}",
          fontFamily = ModernDisplayFontFamily,
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(AppSpacing.sm)
        )
      }
    }
    if (case.providerVoiceReplyUrl.isNotBlank()) {
      Surface(
        shape = RoundedCornerShape(AppRadius.control),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          IconButton(onClick = { AudioNoteRecorder.playUrl(context, case.providerVoiceReplyUrl) }) {
            Icon(Icons.Default.PlayArrow, contentDescription = "Play voice prescription")
          }
          Text(
            text = "Voice prescription from ${case.replyProviderName.ifBlank { case.replyProviderRole.ifBlank { "care team" } }} (${case.providerVoiceReplyDurationSec}s)",
            fontFamily = ModernDisplayFontFamily,
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
        }
      }
    }
  }
}

@Composable
fun PrescriptionReplySection(
  case: SharedCase,
  role: String,
  repository: FirebaseHealthRepository,
  onUpdated: (SharedCase) -> Unit
) {
  val context = androidx.compose.ui.platform.LocalContext.current
  val scope = rememberCoroutineScope()
  var replyText by remember { mutableStateOf("") }
  var voiceFile by remember { mutableStateOf<File?>(null) }
  var voiceDurationSec by remember { mutableIntStateOf(0) }
  var isRecording by remember { mutableStateOf(false) }
  var isSending by remember { mutableStateOf(false) }
  var message by remember { mutableStateOf<String?>(null) }

  fun targetVoiceFile(): File = File(context.cacheDir, "prescription_${case.id}_${System.currentTimeMillis()}.m4a")

  DisposableEffect(case.id) {
    onDispose {
      if (AudioNoteRecorder.isRecording()) AudioNoteRecorder.stopRecording()
      AudioNoteRecorder.stopPlaying()
    }
  }

  Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
    DossierSectionTitle(
      title = "Send prescription to patient",
      subtitle = "Typed note or an optional voice reply"
    )
    OutlinedTextField(
      shape = RoundedCornerShape(AppRadius.control),
      value = replyText,
      onValueChange = { replyText = it },
      label = { Text("Typed prescription") },
      textStyle = MaterialTheme.typography.bodyMedium.copy(
        fontFamily = ModernDisplayFontFamily,
        fontSize = 13.sp
      ),
      modifier = Modifier.fillMaxWidth(),
      enabled = !isSending
    )
    Button(
      onClick = {
        val reply = replyText.trim()
        if (reply.isBlank()) return@Button
        isSending = true
        message = null
        scope.launch {
          repository.updateSharedCaseReply(case.id, reply, role)
            .onSuccess {
              val updated = HealthDataManager.updateProviderReply(
                caseId = case.id,
                reply = reply,
                providerName = case.replyProviderName.ifBlank { role },
                providerRole = role
              )
              replyText = ""
              message = "Prescription sent to the patient."
              updated?.let(onUpdated) ?: onUpdated(case.copy(doctorReply = reply, doctorReviewed = true, replyProviderRole = role))
            }
            .onFailure { message = it.localizedMessage ?: "Could not send the prescription." }
          isSending = false
        }
      },
      enabled = replyText.isNotBlank() && !isSending,
      shape = RoundedCornerShape(AppRadius.control),
      colors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
      ),
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
    ) {
      if (isSending) {
        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
      } else {
        Text(
          "Send typed prescription",
          fontFamily = ModernDisplayFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 12.5.sp
        )
      }
    }

    Surface(
      shape = RoundedCornerShape(AppRadius.control),
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
      border = BorderStroke(
        0.75.dp,
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
      ),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = {
            if (isRecording) {
              voiceDurationSec = AudioNoteRecorder.stopRecording()
              isRecording = false
              message = "Voice prescription recorded (${voiceDurationSec}s)."
            } else {
              val file = targetVoiceFile()
              if (AudioNoteRecorder.startRecording(context, file)) {
                voiceFile = file
                voiceDurationSec = 0
                isRecording = true
                message = null
              } else {
                message = "Microphone is unavailable. Record a typed prescription instead."
              }
            }
          },
          enabled = !isSending
        ) {
          Icon(
            imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
            contentDescription = if (isRecording) "Stop recording voice prescription" else "Record voice prescription"
          )
        }
        Text(
          text = when {
            isRecording -> "Recording voice prescription..."
            voiceFile != null -> "Voice prescription recorded (${voiceDurationSec}s)"
            else -> "Optionally record a voice prescription"
          },
          fontFamily = ModernDisplayFontFamily,
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onSurface
        )
      }
    }

    if (voiceFile != null && !isRecording) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
      ) {
        OutlinedButton(
          onClick = { voiceFile?.let { AudioNoteRecorder.play(it) } },
          shape = RoundedCornerShape(AppRadius.control),
          border = BorderStroke(
            0.75.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
          ),
          modifier = Modifier.heightIn(min = 44.dp)
        ) {
          Icon(Icons.Default.PlayArrow, contentDescription = "Play voice prescription")
        }
        Button(
          onClick = {
            val file = voiceFile ?: return@Button
            isSending = true
            message = null
            scope.launch {
                runCatching { SharedCaseVoiceUploader.upload(case.patientId, case.id, "prescription", file).getOrElse { throw it } }
                .fold(
                  onSuccess = { url ->
                    repository.updateSharedCaseReply(
                      caseId = case.id,
                      reply = "Voice prescription",
                      role = role,
                      voiceUrl = url,
                      voiceDurationSec = voiceDurationSec
                    ).onSuccess {
                      val updated = HealthDataManager.updateProviderReply(
                        caseId = case.id,
                        reply = "Voice prescription",
                        providerName = case.replyProviderName.ifBlank { role },
                        providerRole = role,
                        voiceUrl = url,
                        voiceDurationSec = voiceDurationSec
                      )
                      message = "Voice prescription sent to the patient."
                      updated?.let(onUpdated) ?: onUpdated(
                        case.copy(
                          doctorReply = "Voice prescription",
                          doctorReviewed = true,
                          providerVoiceReplyUrl = url,
                          providerVoiceReplyDurationSec = voiceDurationSec,
                          replyProviderRole = role
                        )
                      )
                    }.onFailure { message = it.localizedMessage ?: "Could not send the voice prescription." }
                  },
                  onFailure = { message = it.localizedMessage ?: "Could not upload the voice prescription." }
                )
              isSending = false
            }
          },
          enabled = !isSending,
          shape = RoundedCornerShape(AppRadius.control),
          modifier = Modifier
            .weight(1f)
            .heightIn(min = 44.dp)
        ) {
          Text(
            "Send voice prescription",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp
          )
        }
      }
    }

    message?.let {
      Surface(
        shape = RoundedCornerShape(AppRadius.control),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = it,
          fontFamily = ModernDisplayFontFamily,
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(AppSpacing.sm)
        )
      }
    }
    Spacer(modifier = Modifier.height(2.dp))
  }
}
