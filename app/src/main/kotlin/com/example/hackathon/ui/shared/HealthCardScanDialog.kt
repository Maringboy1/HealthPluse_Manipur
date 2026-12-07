package com.example.hackathon.ui.shared

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hackathon.data.model.HealthCardData
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private sealed interface ScanState {
  data object Idle : ScanState
  data object Decoding : ScanState
  data object Unreadable : ScanState
  data class Success(val card: HealthCardData) : ScanState
}

private const val STALE_CARD_DAYS = 30L

/**
 * Reads an offline emergency health card from a photo of the QR.
 *
 * There is no live-camera decoder in this app, so the card is captured with the
 * system photo picker/camera and decoded here with zxing. QR codes are
 * rotation-independent, so EXIF rotation does not need to be handled.
 */
@Composable
fun HealthCardScanDialog(onDismiss: () -> Unit) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var state by remember { mutableStateOf<ScanState>(ScanState.Idle) }

  val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
    if (uri == null) return@rememberLauncherForActivityResult
    state = ScanState.Decoding
    scope.launch {
      val decoded = withContext(Dispatchers.IO) { decodeHealthCard(context, uri) }
      state = if (decoded == null) ScanState.Unreadable else ScanState.Success(decoded)
    }
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    shape = RoundedCornerShape(22.dp),
    containerColor = MaterialTheme.colorScheme.surface,
    title = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Default.QrCode,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
          text = "Scan health card",
          fontFamily = ModernDisplayFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 17.sp
        )
      }
    },
    text = {
      Column(
        modifier = Modifier
          .heightIn(max = 460.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        when (val current = state) {
          ScanState.Idle -> {
            Text(
              text = "Take or choose a clear photo of the patient's emergency health card. " +
                "It works without internet.",
              fontFamily = ModernDisplayFontFamily,
              fontSize = 13.sp,
              lineHeight = 19.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            EmergencyHint()
          }

          ScanState.Decoding -> {
            Row(
              modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically
            ) {
              CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
              Spacer(Modifier.width(10.dp))
              Text("Reading card…", fontFamily = ModernDisplayFontFamily, fontSize = 13.sp)
            }
          }

          ScanState.Unreadable -> {
            Text(
              text = "No HealthPulse card was found in that image.",
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp,
              color = MaterialTheme.colorScheme.error
            )
            Text(
              text = "Move closer, avoid glare and keep the whole QR visible, then try again.",
              fontFamily = ModernDisplayFontFamily,
              fontSize = 12.5.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          is ScanState.Success -> ScannedCard(current.card)
        }
      }
    },
    confirmButton = {
      when (state) {
        is ScanState.Success -> Button(
          onClick = onDismiss,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
          Text("Done", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold)
        }

        else -> Button(
          onClick = { picker.launch("image/*") },
          enabled = state != ScanState.Decoding,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
          Text(
            text = if (state == ScanState.Unreadable) "Choose another photo" else "Choose photo",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold
          )
        }
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Close", fontFamily = ModernDisplayFontFamily)
      }
    }
  )
}

@Composable
private fun EmergencyHint() {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
  ) {
    Text(
      text = "Tip: the patient can open Home → Emergency health card to show the QR.",
      fontFamily = ModernDisplayFontFamily,
      fontSize = 11.5.sp,
      lineHeight = 16.sp,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(10.dp)
    )
  }
}

@Composable
private fun ScannedCard(card: HealthCardData) {
  val ageMs = card.issuedAt.takeIf { it > 0L }?.let { System.currentTimeMillis() - it }
  val isStale = ageMs != null && ageMs > STALE_CARD_DAYS * 24L * 60L * 60L * 1000L

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
      Text(
        text = "EMERGENCY HEALTH CARD",
        fontFamily = ModernDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 10.5.sp,
        letterSpacing = 1.1.sp,
        color = MaterialTheme.colorScheme.primary
      )
      Text(
        text = card.name.ifBlank { "Patient" },
        fontFamily = ModernDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = listOfNotNull(
          card.age.takeIf { it > 0 }?.let { "$it years" },
          card.gender.takeIf { it.isNotBlank() },
          card.patientId.takeIf { it.isNotBlank() }?.let { "ID ${it.takeLast(6)}" }
        ).joinToString(" · ").ifBlank { "No demographic details" },
        fontFamily = ModernDisplayFontFamily,
        fontSize = 11.5.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      ScanRow("Blood group", card.bloodGroup.ifBlank { "not recorded" }, danger = true)
      ScanRow("Allergies", card.allergies.ifBlank { "none recorded" })
      ScanRow("Emergency contact", card.emergencyContact.ifBlank { "not recorded" })
      if (card.medicines.isNotEmpty()) {
        ScanRow("Medicines", card.medicines.joinToString(", "))
      }
      if (card.bp.isNotBlank() || card.pulse.isNotBlank() || card.vitalsNote.isNotBlank()) {
        ScanRow(
          "Last vitals",
          listOfNotNull(
            card.bp.takeIf { it.isNotBlank() }?.let { "BP $it" },
            card.pulse.takeIf { it.isNotBlank() }?.let { "Pulse $it" },
            card.vitalsNote.takeIf { it.isNotBlank() }
          ).joinToString(", ")
        )
      }

      if (card.issuedAt > 0L) {
        Text(
          text = "Issued " + SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault())
            .format(Date(card.issuedAt)),
          fontFamily = ModernDisplayFontFamily,
          fontSize = 10.5.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      if (isStale) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = MaterialTheme.colorScheme.error.copy(alpha = 0.10f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f))
        ) {
          Text(
            text = "This card is more than $STALE_CARD_DAYS days old. Confirm details with the patient.",
            fontFamily = ModernDisplayFontFamily,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(8.dp)
          )
        }
      }

      Text(
        text = "Read from the patient's own device. Decision support only.",
        fontFamily = ModernDisplayFontFamily,
        fontSize = 10.5.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Start
      )
    }
  }
}

@Composable
private fun ScanRow(label: String, value: String, danger: Boolean = false) {
  Row(modifier = Modifier.fillMaxWidth()) {
    Text(
      text = label,
      fontFamily = ModernDisplayFontFamily,
      fontSize = 11.5.sp,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.width(112.dp)
    )
    Text(
      text = value,
      fontFamily = ModernDisplayFontFamily,
      fontSize = if (danger) 13.sp else 12.sp,
      fontWeight = if (danger) FontWeight.Bold else FontWeight.Medium,
      color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    )
  }
}

/** Decodes the first QR found in the image, or null when the image is unreadable. */
private fun decodeHealthCard(context: Context, uri: Uri): HealthCardData? {
  val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
    BitmapFactory.decodeStream(stream)
  } ?: return null

  val scaled = bitmap.scaleForScan()
  val width = scaled.width
  val height = scaled.height
  val pixels = IntArray(width * height)
  scaled.getPixels(pixels, 0, width, 0, 0, width, height)

  val source = RGBLuminanceSource(width, height, pixels)
  val binary = BinaryBitmap(HybridBinarizer(source))
  val text = runCatching {
    MultiFormatReader().apply {
      setHints(
        mapOf(
          DecodeHintType.TRY_HARDER to true,
          DecodeHintType.CHARACTER_SET to "UTF-8"
        )
      )
    }.decode(binary).text
  }.getOrNull()

  if (scaled !== bitmap) scaled.recycle()
  bitmap.recycle()
  return text?.let(HealthCardData::fromPayload)
}

private fun Bitmap.scaleForScan(maxSide: Int = 1600): Bitmap {
  val largest = maxOf(width, height)
  if (largest <= maxSide) return this
  val scale = maxSide.toFloat() / largest
  return Bitmap.createScaledBitmap(
    this,
    (width * scale).toInt().coerceAtLeast(1),
    (height * scale).toInt().coerceAtLeast(1),
    true
  )
}
