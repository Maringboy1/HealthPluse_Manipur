package com.example.hackathon.ui.patient

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.BackHandler
import com.example.hackathon.data.MedicineReminderManager
import com.example.hackathon.data.export.HealthCardExporter
import com.example.hackathon.data.model.DailyHealthLog
import com.example.hackathon.data.model.HealthCardData
import com.example.hackathon.data.model.PatientProfile
import com.example.hackathon.ui.shared.ModernScreenHeader
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

private const val HEALTH_CARD_PREFS = "health_card_prefs"
private const val HEALTH_CARD_CONSENT_KEY = "consent"

private fun hasHealthCardConsent(context: android.content.Context, uid: String): Boolean =
  context.getSharedPreferences(HEALTH_CARD_PREFS, android.content.Context.MODE_PRIVATE)
    .getBoolean("$HEALTH_CARD_CONSENT_KEY:${uid.ifBlank { "local" }}", false)

private fun grantHealthCardConsent(context: android.content.Context, uid: String) {
  context.getSharedPreferences(HEALTH_CARD_PREFS, android.content.Context.MODE_PRIVATE)
    .edit()
    .putBoolean("$HEALTH_CARD_CONSENT_KEY:${uid.ifBlank { "local" }}", true)
    .apply()
}

/**
 * Offline emergency health card: a QR plus the details a responder needs.
 * Everything here is generated on-device and works with no network.
 */
@Composable
fun EmergencyHealthCardScreen(
  profile: PatientProfile,
  latestLog: DailyHealthLog?,
  patientName: String,
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  BackHandler(enabled = true) { onBack() }
  val context = LocalContext.current

  var consented by rememberSaveable(profile.uid) {
    mutableStateOf(hasHealthCardConsent(context, profile.uid))
  }
  var revealed by rememberSaveable { mutableStateOf(true) }
  var issuedAt by rememberSaveable { mutableLongStateOf(System.currentTimeMillis()) }
  var nonce by rememberSaveable { mutableStateOf(newNonce()) }
  var shareMessage by remember { mutableStateOf<String?>(null) }

  val displayName = profile.name.ifBlank { patientName }.trim()
  val medicines = remember(profile.uid) {
    runCatching {
      MedicineReminderManager.loadReminders(context, profile.uid)
        .filter { it.enabled }
        .map { reminder ->
          listOf(reminder.name, reminder.prescribedDose)
            .filter { it.isNotBlank() }
            .joinToString(" ")
        }
    }.getOrDefault(emptyList())
  }

  val card = HealthCardData(
    patientId = profile.uid,
    name = displayName,
    age = profile.age,
    gender = profile.gender,
    bloodGroup = profile.bloodGroup,
    allergies = profile.allergies,
    emergencyContact = profile.emergencyContact.ifBlank { profile.sosPhone },
    medicines = medicines,
    bp = latestLog?.takeIf { it.systolic > 0 && it.diastolic > 0 }
      ?.let { "${it.systolic}/${it.diastolic}" }
      .orEmpty(),
    pulse = latestLog?.takeIf { it.pulse > 0 }?.let { "${it.pulse} bpm" }.orEmpty(),
    vitalsNote = latestLog?.vitalsSnapshot.orEmpty(),
    vitalsAt = latestLog?.timestamp ?: 0L,
    issuedAt = issuedAt,
    nonce = nonce
  )

  val qr = remember(card.toPayload(), revealed) {
    if (revealed) HealthCardExporter.qrBitmap(card.toPayload()) else null
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    ModernScreenHeader(
      title = "Emergency health card",
      subtitle = "Works offline · show to any doctor or ASHA",
      onBack = onBack,
      actions = {
        IconButton(onClick = { revealed = !revealed }) {
          Icon(
            imageVector = if (revealed) Icons.Default.VisibilityOff else Icons.Default.Visibility,
            contentDescription = if (revealed) "Hide card" else "Show card",
            tint = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    )

    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 18.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      if (!consented) {
        ConsentCard(
          onAllow = {
            grantHealthCardConsent(context, profile.uid)
            consented = true
          }
        )
      } else if (!revealed) {
        HiddenCard(onShow = { revealed = true })
      } else {
        QrCard(card = card, qrBitmap = qr)

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Button(
            onClick = {
              shareMessage = if (HealthCardExporter.shareCard(context, card)) {
                "Health card shared."
              } else {
                "Could not create the health card image."
              }
            },
            modifier = Modifier.weight(1f).height(50.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
          ) {
            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Share", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold)
          }

          OutlinedButton(
            onClick = {
              issuedAt = System.currentTimeMillis()
              nonce = newNonce()
              shareMessage = "New card generated. Old screenshots are marked outdated when scanned."
            },
            modifier = Modifier.weight(1f).height(50.dp),
            shape = RoundedCornerShape(14.dp)
          ) {
            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Renew", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold)
          }
        }

        shareMessage?.let { message ->
          Text(
            text = message,
            fontFamily = ModernDisplayFontFamily,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }

        Text(
          text = "This card is stored on this device only. Anyone who scans it can read these " +
            "details, so only show it when needed. It is decision support, not a medical record.",
          fontFamily = ModernDisplayFontFamily,
          fontSize = 11.5.sp,
          lineHeight = 16.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

private fun newNonce(): String = Random.nextLong(0x100000000000L, 0x7FFFFFFFFFFFL).toString(36)

@Composable
private fun ConsentCard(onAllow: () -> Unit) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(22.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Text(
        text = "Show your emergency details?",
        fontFamily = ModernDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = "The card shows your name, age, blood group, allergies, emergency contact, " +
          "current medicines and last vitals as a QR code. A doctor, ASHA worker or paramedic " +
          "can scan it without internet.",
        fontFamily = ModernDisplayFontFamily,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Text(
        text = "No reports, notes or photos are included.",
        fontFamily = ModernDisplayFontFamily,
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Spacer(Modifier.height(2.dp))
      Button(
        onClick = onAllow,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(14.dp)
      ) {
        Text("Create my health card", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
private fun HiddenCard(onShow: () -> Unit) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    shape = RoundedCornerShape(22.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Icon(
        imageVector = Icons.Default.VisibilityOff,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(34.dp)
      )
      Text(
        text = "Card hidden",
        fontFamily = ModernDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = "Your QR and details are not shown.",
        fontFamily = ModernDisplayFontFamily,
        fontSize = 12.5.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
      )
      OutlinedButton(onClick = onShow, shape = RoundedCornerShape(12.dp)) {
        Text("Show card", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
private fun QrCard(card: HealthCardData, qrBitmap: android.graphics.Bitmap?) {
  // Intentionally white-on-dark-card so the code stays scannable in every app theme.
  Surface(
    color = Color.White,
    shape = RoundedCornerShape(26.dp),
    border = BorderStroke(1.dp, Color(0xFFE2E8F0))
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Text(
        text = "EMERGENCY HEALTH CARD",
        fontFamily = ModernDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        letterSpacing = 1.2.sp,
        color = Color(0xFF0F766E)
      )

      if (qrBitmap != null) {
        Image(
          bitmap = qrBitmap.asImageBitmap(),
          contentDescription = "Emergency health card QR code",
          contentScale = ContentScale.Fit,
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .padding(6.dp)
        )
      } else {
        Box(
          modifier = Modifier.fillMaxWidth().aspectRatio(1f),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = "QR could not be created",
            fontFamily = ModernDisplayFontFamily,
            fontSize = 13.sp,
            color = Color(0xFF991B1B)
          )
        }
      }

      Text(
        text = card.name.ifBlank { "Patient" },
        fontFamily = ModernDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        color = Color(0xFF0F172A)
      )
      Text(
        text = listOfNotNull(
          card.age.takeIf { it > 0 }?.let { "$it years" },
          card.gender.takeIf { it.isNotBlank() },
          card.patientId.takeIf { it.isNotBlank() }?.let { "ID ${it.takeLast(6)}" }
        ).joinToString(" · ").ifBlank { "Emergency details" },
        fontFamily = ModernDisplayFontFamily,
        fontSize = 12.sp,
        color = Color(0xFF475569)
      )

      CardDivider()

      CardLine("Blood group", card.bloodGroup.ifBlank { "not recorded" }, emphasize = true)
      CardLine("Allergies", card.allergies.ifBlank { "none recorded" })
      CardLine("Emergency contact", card.emergencyContact.ifBlank { "not recorded" })
      if (card.medicines.isNotEmpty()) {
        CardLine("Medicines", card.medicines.joinToString(", "))
      }
      if (card.bp.isNotBlank() || card.pulse.isNotBlank()) {
        CardLine(
          "Last vitals",
          listOfNotNull(
            card.bp.takeIf { it.isNotBlank() }?.let { "BP $it" },
            card.pulse.takeIf { it.isNotBlank() }?.let { "Pulse $it" }
          ).joinToString(", ")
        )
      }

      CardDivider()

      Text(
        text = "Issued " + SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault())
          .format(Date(card.issuedAt)),
        fontFamily = ModernDisplayFontFamily,
        fontSize = 10.5.sp,
        color = Color(0xFF64748B),
        textAlign = TextAlign.Center
      )
      Text(
        text = "Show this to a doctor, ASHA worker or paramedic in an emergency.",
        fontFamily = ModernDisplayFontFamily,
        fontSize = 10.5.sp,
        color = Color(0xFF64748B),
        textAlign = TextAlign.Center
      )
    }
  }
}

@Composable
private fun CardDivider() {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(1.dp)
      .background(Color(0xFFE2E8F0))
  )
}

@Composable
private fun CardLine(label: String, value: String, emphasize: Boolean = false) {
  Row(modifier = Modifier.fillMaxWidth()) {
    Text(
      text = label,
      fontFamily = ModernDisplayFontFamily,
      fontSize = 11.5.sp,
      fontWeight = FontWeight.Medium,
      color = Color(0xFF64748B),
      modifier = Modifier.width(118.dp)
    )
    Text(
      text = value,
      fontFamily = ModernDisplayFontFamily,
      fontSize = if (emphasize) 14.sp else 12.sp,
      fontWeight = if (emphasize) FontWeight.Bold else FontWeight.Medium,
      color = if (emphasize) Color(0xFFB91C1C) else Color(0xFF0F172A)
    )
  }
}
