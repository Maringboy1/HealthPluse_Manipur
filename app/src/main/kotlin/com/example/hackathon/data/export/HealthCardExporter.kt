package com.example.hackathon.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import androidx.core.content.FileProvider
import com.example.hackathon.data.model.HealthCardData
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.io.File
import java.io.FileOutputStream

/** Renders and shares the offline emergency health card QR. */
object HealthCardExporter {

  /**
   * High-contrast QR bitmap. Always black on white so it scans from a dark-themed
   * screen and from a printed sheet.
   */
  fun qrBitmap(payload: String, size: Int = 720): Bitmap? = try {
    val hints = mapOf(
      EncodeHintType.MARGIN to 1,
      EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M.name,
      EncodeHintType.CHARACTER_SET to "UTF-8"
    )
    val matrix = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, size, size, hints)
    Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888).apply {
      for (y in 0 until size) {
        for (x in 0 until size) {
          setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
        }
      }
    }
  } catch (_: Exception) {
    null
  }

  /** Writes the QR to cache and opens the system share sheet with details as text. */
  fun shareCard(context: Context, data: HealthCardData): Boolean {
    val bitmap = qrBitmap(data.toPayload()) ?: return false
    val directory = File(context.cacheDir, "health_card").apply { mkdirs() }
    val file = File(directory, "health-card-${data.patientId.takeLast(8).ifBlank { "patient" }}.png")
    val written = runCatching {
      FileOutputStream(file).use { stream ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
      }
    }.isSuccess
    if (!written) return false

    val uri = runCatching {
      FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }.getOrNull() ?: return false

    val share = Intent(Intent.ACTION_SEND).apply {
      type = "image/png"
      putExtra(Intent.EXTRA_STREAM, uri)
      putExtra(Intent.EXTRA_SUBJECT, "Emergency health card — ${data.name.ifBlank { "patient" }}")
      putExtra(Intent.EXTRA_TEXT, plainTextSummary(data))
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    return runCatching {
      context.startActivity(Intent.createChooser(share, "Share health card"))
    }.isSuccess
  }

  fun plainTextSummary(data: HealthCardData): String = buildString {
    appendLine("EMERGENCY HEALTH CARD")
    appendLine("Name: ${data.name.ifBlank { "—" }}")
    if (data.age > 0 || data.gender.isNotBlank()) {
      appendLine("Age / sex: ${data.age.takeIf { it > 0 } ?: "—"} / ${data.gender.ifBlank { "—" }}")
    }
    appendLine("Blood group: ${data.bloodGroup.ifBlank { "—" }}")
    appendLine("Allergies: ${data.allergies.ifBlank { "None recorded" }}")
    appendLine("Emergency contact: ${data.emergencyContact.ifBlank { "—" }}")
    if (data.medicines.isNotEmpty()) {
      appendLine("Current medicines: ${data.medicines.joinToString(", ")}")
    }
    if (data.bp.isNotBlank() || data.pulse.isNotBlank()) {
      appendLine(
        "Last vitals: " + listOfNotNull(
          data.bp.takeIf { it.isNotBlank() }?.let { "BP $it" },
          data.pulse.takeIf { it.isNotBlank() }?.let { "Pulse $it" }
        ).joinToString(", ")
      )
    }
    if (data.issuedAt > 0L) {
      appendLine("Card issued: ${java.text.SimpleDateFormat("d MMM yyyy, HH:mm", java.util.Locale.getDefault()).format(java.util.Date(data.issuedAt))}")
    }
    append("Generated on this device. It works without internet.")
  }
}
