package com.example.hackathon.ui.voice
import com.example.hackathon.ui.theme.LocalHealthColors


import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp

import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier




import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.hackathon.data.voice.VoiceAssistantManager
import com.example.hackathon.data.voice.VoiceNavigationTarget









import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FloatingVoiceButton(
  onNavigate: (VoiceNavigationTarget) -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val isListening by VoiceAssistantManager.isListening.collectAsState()
  val isPrompting by VoiceAssistantManager.isPrompting.collectAsState()
  var showDialog by remember { mutableStateOf(false) }
  var manualInputText by remember { mutableStateOf("") }

  FloatingActionButton(
    onClick = {
      if (isListening || isPrompting) {
        showDialog = false
        VoiceAssistantManager.stopListening()
      } else {
        showDialog = true
        VoiceAssistantManager.startListening(context) { target ->
          showDialog = false
          onNavigate(target)
        }
      }
    },
    modifier = modifier
      .size(60.dp)
      .semantics { contentDescription = "Voice help. Tap to hear instructions and speak." },
    shape = RoundedCornerShape(20.dp),
    containerColor = if (isListening) LocalHealthColors.current.danger else MaterialTheme.colorScheme.primary,
    contentColor = MaterialTheme.colorScheme.onPrimary,
    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp, pressedElevation = 6.dp)
  ) {
    Icon(
      imageVector = when {
        isPrompting -> Icons.AutoMirrored.Filled.VolumeUp
        isListening -> Icons.Default.GraphicEq
        else -> Icons.Default.Mic
      },
      contentDescription = when {
        isPrompting -> "Speaking instructions"
        isListening -> "Stop listening"
        else -> "Start voice help"
      },
      modifier = Modifier.size(27.dp)
    )
  }

  if (showDialog) {
    AlertDialog(
      onDismissRequest = {
        showDialog = false
        VoiceAssistantManager.stopListening()
      },
      properties = DialogProperties(decorFitsSystemWindows = false),
      confirmButton = {},
      dismissButton = {
        TextButton(onClick = {
          showDialog = false
          VoiceAssistantManager.stopListening()
        }) {
          Text("Close", color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
        }
      },
      containerColor = MaterialTheme.colorScheme.surface,
      shape = RoundedCornerShape(24.dp),
      title = {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (isListening) LocalHealthColors.current.danger.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = when {
                  isPrompting -> Icons.AutoMirrored.Filled.VolumeUp
                  isListening -> Icons.Default.GraphicEq
                  else -> Icons.Default.Mic
                },
                contentDescription = null,
                tint = if (isListening) LocalHealthColors.current.danger else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "Voice Assistant",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "Spoken health guidance",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          IconButton(onClick = {
            showDialog = false
            VoiceAssistantManager.stopListening()
          }) {
            Icon(Icons.Default.Close, "Close", tint = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      },
      text = {
        Column(modifier = Modifier.fillMaxWidth().imePadding()) {
          // Dynamic Wave Visualizer / Status Banner
          Surface(
            color = if (isListening) LocalHealthColors.current.danger.copy(alpha = 0.08f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, if (isListening) LocalHealthColors.current.danger.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              if (isListening) {
                Icon(Icons.Default.Mic, contentDescription = "Listening", tint = LocalHealthColors.current.danger, modifier = Modifier.size(20.dp))
              } else {
                Box(
                  modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(LocalHealthColors.current.success)
                )
              }

              Spacer(modifier = Modifier.width(10.dp))
              Text(
                text = when {
                  isPrompting -> "Listen to the instructions; the microphone starts next."
                  isListening -> "Listening. Speak your health request."
                  else -> "Ready. Tap the microphone or type your request."
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isListening) LocalHealthColors.current.danger else MaterialTheme.colorScheme.onSurface
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Voice simulation or text input
          OutlinedTextField(
            value = manualInputText,
            onValueChange = { manualInputText = it },
            placeholder = { Text("Speak or type: e.g. fever, emergency, doctor...", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            trailingIcon = {
              IconButton(onClick = {
                if (manualInputText.isNotBlank()) {
                  VoiceAssistantManager.processVoiceTranscript(context, manualInputText) { target ->
                    showDialog = false
                    onNavigate(target)
                  }
                }
              }) {
                Icon(Icons.AutoMirrored.Filled.Send, "Send", tint = MaterialTheme.colorScheme.primary)
              }
            },
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
              focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
              unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
              focusedTextColor = MaterialTheme.colorScheme.onSurface,
              unfocusedTextColor = MaterialTheme.colorScheme.onSurface
            )
          )

          Spacer(modifier = Modifier.height(14.dp))

          Text(
            text = "Quick Voice Intents (Tap to Test):",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )

          Spacer(modifier = Modifier.height(8.dp))

          // Multi-language voice chips
          val sampleChips = listOf(
            "Symptom Check" to "I have body pain and fever",
            "Emergency 108" to "Emergency ambulance 108",
            "Talk to Doctor" to "I want to talk to doctor",
            "Medicine Reminder" to "When should I take my medicine?",
            "Nearby Health Centre" to "Find nearest PHC or Hospital",
            "Mother & Child" to "Antenatal checkup for pregnant mother",
            "CMHT / PM-JAY Scheme" to "How does CMHT scheme work?",
            "Ask MediBot" to "Why do palpitations happen?"
          )

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            sampleChips.forEach { (label, phrase) ->
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.clickable {
                  VoiceAssistantManager.processVoiceTranscript(context, phrase) { target ->
                    showDialog = false
                    onNavigate(target)
                  }
                }
              ) {
                Text(
                  text = label,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Medium,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                )
              }
            }
          }
        }
      }
    )
  }
}
