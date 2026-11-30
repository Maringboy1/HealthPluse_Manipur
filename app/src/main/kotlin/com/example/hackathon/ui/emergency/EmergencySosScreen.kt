package com.example.hackathon.ui.emergency


import android.Manifest
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Phone

import androidx.compose.material.icons.filled.Security
import android.widget.Toast
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.example.hackathon.ui.shared.ModernScreenHeader
import com.example.hackathon.ui.shared.SpeakerGifButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip

import com.example.hackathon.ui.theme.AppTouchTarget
import com.example.hackathon.ui.theme.ModernThemeToggleButton
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hackathon.R
import com.example.hackathon.data.HealthDataManager
import com.example.hackathon.data.emergency.EmergencyManager
import com.example.hackathon.data.permission.PermissionManager
import com.example.hackathon.data.emergency.EmergencySosValidation
import com.example.hackathon.data.emergency.LiveLocationManager
import com.example.hackathon.ui.patient.PatientAvatarView
import com.example.hackathon.data.localization.LocaleManager
import com.example.hackathon.ui.theme.HackathonAppTheme
import com.example.hackathon.ui.theme.LocalHealthColors

@Composable
fun EmergencySosScreen(
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val sosState by EmergencyManager.sosState.collectAsState()
  val patientProfile by HealthDataManager.patientProfile.collectAsState()
  val activeMember by HealthDataManager.activeFamilyMember.collectAsState()
  val configuredSosContact = patientProfile.sosPhone.ifBlank { patientProfile.emergencyContact }
  val customSosNumber = remember(configuredSosContact) {
    EmergencySosValidation.normalizeIndianPhone(configuredSosContact)
  }
  val scrollState = rememberScrollState()

  LaunchedEffect(Unit) {
    LiveLocationManager.requestExactLocation(context)
  }

  // 5-second countdown with Cancel button before sending emergency SMS
  var isCountingDown by remember { mutableStateOf(false) }
  var countdownSeconds by remember { mutableIntStateOf(5) }
  var smsPermissionMessage by remember { mutableStateOf<String?>(null) }
  val smsPermissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) { granted ->
    smsPermissionMessage = if (granted) {
      null
    } else {
      "SMS permission was not granted. You can still call 108 directly."
    }
  }

  fun beginEmergencySmsCountdown() {
    if (!PermissionManager.hasSmsPermission(context)) {
      smsPermissionMessage = "SMS permission is needed to submit a contact alert. You can still call 108."
      smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
      return
    }
    smsPermissionMessage = null
    isCountingDown = true
  }

  LaunchedEffect(isCountingDown) {
    if (isCountingDown) {
      countdownSeconds = 5
      while (countdownSeconds > 0 && isCountingDown) {
        delay(1000)
        countdownSeconds--
      }
      if (isCountingDown && countdownSeconds == 0) {
        isCountingDown = false
        EmergencyManager.triggerEmergencySos(
          context = context,
          patientName = activeMember.name.ifBlank { patientProfile.name },
          bloodGroup = activeMember.bloodGroup,
          allergies = activeMember.allergies,
          customContactNumber = configuredSosContact,
          sendSms = PermissionManager.hasSmsPermission(context)
        )
      }
    }
  }


  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      ModernScreenHeader(
        title = "Emergency SOS",
        onBack = onBackClick,
        titleColor = LocalHealthColors.current.danger,
        actions = {
          SpeakerGifButton(
            onClick = {
              LocaleManager.speakAloud(
                context,
                "Emergency SOS activated. The app can open the 108 dialer, but location sharing is not configured.",
                R.raw.red_flag_alert
              )
            },
            contentDescription = "Listen"
          )
        }
      )
    }
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .verticalScroll(scrollState)
        .padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {

      // Static emergency marker keeps the SOS screen calm and immediately actionable.
      Box(
        modifier = Modifier
          .size(110.dp)
          .clip(CircleShape)
          .background(LocalHealthColors.current.dangerContainer),
        contentAlignment = Alignment.Center
      ) {
        Box(
          modifier = Modifier
            .size(80.dp)
            .clip(CircleShape)
            .background(LocalHealthColors.current.danger),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Emergency,
            contentDescription = "SOS",
            tint = LocalHealthColors.current.onDanger,
            modifier = Modifier.size(44.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      Text(
        text = "Rural Emergency SOS • ꯱꯰꯸",
        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center
      )

      Text(
        text = "Call 108 directly for ambulance assistance. You can also send an SMS with your location to your configured emergency contact; delivery is not confirmed.",
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
      )

      // Verified Patient Emergency Identity & Photo Card
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 16.dp)
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(56.dp)
              .clip(CircleShape)
              .border(2.dp, LocalHealthColors.current.danger, CircleShape),
            contentAlignment = Alignment.Center
          ) {
            PatientAvatarView(
              photoUri = patientProfile.photoUri,
              name = activeMember.name.ifBlank { patientProfile.name.ifBlank { "Patient" } },
              gender = activeMember.gender,
              size = 56.dp
            )
          }

          Spacer(modifier = Modifier.width(12.dp))

          Column(modifier = Modifier.weight(1f)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(
                text = activeMember.name.ifBlank { patientProfile.name.ifBlank { "Patient" } },
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
              )
              Surface(
                color = LocalHealthColors.current.dangerContainer,
                shape = RoundedCornerShape(6.dp)
              ) {
                Text(
                  text = "Blood: ${activeMember.bloodGroup.ifBlank { patientProfile.bloodGroup.ifBlank { "Not shared" } }}",
                  color = LocalHealthColors.current.danger,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
              }
            }

            Spacer(modifier = Modifier.height(3.dp))
            Text(
              text = "Age: ${activeMember.age}y • ${activeMember.gender.ifBlank { "Not shared" }}",
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "Allergies: ${activeMember.allergies.ifBlank { patientProfile.allergies.ifBlank { "Not shared" } }}",
              fontSize = 11.sp,
              color = LocalHealthColors.current.danger,
              fontWeight = FontWeight.Medium
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(top = 4.dp)
            ) {
              Icon(
                imageVector = Icons.Default.PhotoCamera,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(13.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Photo is not included in the emergency SMS.",
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
              )
            }
          }
        }
      }

      // Primary Action: Instant Dial 108
      Button(
        onClick = {
          val canSendSms = PermissionManager.hasSmsPermission(context)
          if (!canSendSms) {
            smsPermissionMessage = "SMS permission is not granted. Opening the 108 dialer only."
            smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
          }
          val dialIntent = EmergencyManager.triggerEmergencySos(
            context = context,
            patientName = activeMember.name.ifBlank { patientProfile.name },
            bloodGroup = activeMember.bloodGroup,
            allergies = activeMember.allergies,
            customContactNumber = configuredSosContact,
            sendSms = canSendSms
          )
          context.startActivity(dialIntent)
        },
        modifier = Modifier
          .fillMaxWidth()
          .height(56.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = LocalHealthColors.current.danger),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(22.dp))
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = "CALL 108 AMBULANCE NOW",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
          )
        }
      }

      if (customSosNumber != null) {
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
          onClick = {
            context.startActivity(
              Intent(Intent.ACTION_DIAL, Uri.parse("tel:$customSosNumber"))
            )
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.5.dp, LocalHealthColors.current.danger),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = LocalHealthColors.current.danger)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(19.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "CALL MY SOS CONTACT  ·  $customSosNumber",
              fontSize = 14.sp,
              fontWeight = FontWeight.Bold
            )
          }
        }
      } else {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Add a custom SOS phone number in your profile to call it directly from here.",
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          lineHeight = 15.sp
        )
      }

      Spacer(modifier = Modifier.height(12.dp))

      // 5-Second Countdown Banner with Cancel Button
      AnimatedVisibility(visible = isCountingDown) {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = LocalHealthColors.current.dangerContainer),
          border = BorderStroke(1.5.dp, LocalHealthColors.current.danger),
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(LocalHealthColors.current.danger),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = "$countdownSeconds",
                    color = LocalHealthColors.current.onDanger,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                  )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text(
                    text = "Submitting emergency SMS request in ${countdownSeconds}s",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = LocalHealthColors.current.danger
                  )
                  Text(
                    text = "SMS text contains GPS map link & clinical summary only.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
              Button(
                onClick = {
                  isCountingDown = false
                  countdownSeconds = 5
                  Toast.makeText(context, "Emergency SMS request cancelled", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.surface,
                  contentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier.heightIn(min = AppTouchTarget.dp),
                border = BorderStroke(1.dp, LocalHealthColors.current.danger),
                shape = RoundedCornerShape(8.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp)
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.Close, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(14.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Cancel", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
              }
            }
          }
        }
      }

      // Secondary Action: Send an emergency SMS to the configured contact.
      OutlinedButton(
        onClick = {
          if (!isCountingDown) beginEmergencySmsCountdown()
        },
        enabled = !isCountingDown,
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, LocalHealthColors.current.danger),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = LocalHealthColors.current.danger)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.AutoMirrored.Filled.Message, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = if (isCountingDown) "Submitting SMS request in ${countdownSeconds}s (Tap Cancel to stop)..." else "Submit emergency SMS to configured contact",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
          )
        }
      }

      smsPermissionMessage?.let { message ->
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = message,
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          fontWeight = FontWeight.Medium
        )
      }

      Spacer(modifier = Modifier.height(20.dp))

      // SMS submission status; carrier delivery is not confirmed.
      AnimatedVisibility(visible = sosState.smsRequestSubmitted) {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = LocalHealthColors.current.successContainer),
          border = BorderStroke(1.dp, LocalHealthColors.current.success),
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
        ) {
          Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .border(2.dp, LocalHealthColors.current.success, CircleShape),
              contentAlignment = Alignment.Center
            ) {
              PatientAvatarView(
                photoUri = patientProfile.photoUri,
                name = activeMember.name.ifBlank { patientProfile.name.ifBlank { "Patient" } },
                gender = activeMember.gender,
                size = 44.dp
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = LocalHealthColors.current.success, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Emergency SMS request submitted",
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                  color = LocalHealthColors.current.success
                )
              }
              Text(
                text = "Sent to ${sosState.smsSentTo.joinToString(", ")}. Carrier delivery is not confirmed.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }

      // Location & GPS Information Card
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.weight(1f)
            ) {
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .clip(RoundedCornerShape(8.dp))
                  .background(LocalHealthColors.current.dangerContainer),
                contentAlignment = Alignment.Center
              ) {
                Icon(Icons.Default.LocationOn, null, tint = LocalHealthColors.current.danger, modifier = Modifier.size(20.dp))
              }
              Spacer(modifier = Modifier.width(10.dp))
              Column {
                Text("Your Current Location (GPS)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                Text("Included in SMS to your configured emergency contact when available.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
            IconButton(
              onClick = {
                LiveLocationManager.requestExactLocation(context)
                Toast.makeText(context, "Refreshing exact GPS fix...", Toast.LENGTH_SHORT).show()
              },
              modifier = Modifier.size(48.dp)
            ) {
              Icon(Icons.Default.NearMe, contentDescription = "Refresh GPS", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = sosState.gpsCoordinates,
              fontSize = 13.sp,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(10.dp)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Emergency, contentDescription = null, tint = LocalHealthColors.current.danger, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(
              text = "Village ASHA alert",
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
          }
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = sosState.ashaNotificationMessage.ifBlank {
              "When you send SOS, HealthPulse attempts to alert approved ASHA workers assigned to your saved village. Delivery depends on their app, notification permission, and network access."
            },
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = 17.sp
          )
        }
      }

      Spacer(modifier = Modifier.height(18.dp))

      // Safety Notice Footer
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(Icons.Default.Security, contentDescription = null, tint = LocalHealthColors.current.success, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Emergency SOS uses SMS and the 108 dialer. Delivery and ambulance dispatch are not confirmed by this app. Location is included only in an SMS you submit.",
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          lineHeight = 15.sp
        )
      }
    }
  }
}

@Preview(showBackground = true)
@Composable
fun EmergencySosScreenPreview() {
  HackathonAppTheme {
    EmergencySosScreen(onBackClick = {})
  }
}
