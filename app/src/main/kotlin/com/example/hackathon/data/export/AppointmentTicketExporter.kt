package com.example.hackathon.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.hackathon.data.appointment.BookingTicket
import com.example.hackathon.R
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.io.File
import java.io.FileOutputStream

object AppointmentTicketExporter {

  fun ticketQrPayload(ticket: BookingTicket): String = listOf(
    "HEALTHPULSE-TICKET",
    ticket.ticketNumber,
    ticket.hash,
    ticket.hospital,
    ticket.date,
    ticket.time,
    ticket.amount,
    ticket.transactionId
  ).joinToString("|")

  fun upiPaymentUri(
    vpa: String,
    payeeName: String,
    amount: String,
    note: String
  ): String = Uri.Builder()
    .scheme("upi")
    .authority("pay")
    .appendQueryParameter("pa", vpa)
    .appendQueryParameter("pn", payeeName)
    .appendQueryParameter("am", amount)
    .appendQueryParameter("cu", "INR")
    .appendQueryParameter("tn", note)
    .build()
    .toString()

  fun qrBitmap(ticket: BookingTicket, size: Int = 512): Bitmap? =
    qrBitmapForPayload(ticketQrPayload(ticket), size)

  fun qrBitmapForPayload(payload: String, size: Int = 512): Bitmap? = try {
    val hints = mapOf(EncodeHintType.MARGIN to 1)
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

  fun generateAndSharePdf(context: Context, ticket: BookingTicket) {
    val file = generatePdf(context, ticket) ?: return
    try {
      val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
      val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, "HealthPulse appointment ticket")
        putExtra(Intent.EXTRA_TEXT, "Ticket ${ticket.ticketNumber}")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
      context.startActivity(Intent.createChooser(intent, "Share appointment ticket"))
    } catch (_: Exception) {
      file.delete()
    }
  }

  fun generatePdf(context: Context, ticket: BookingTicket): File? = try {
    val pdf = PdfDocument()
    val page = pdf.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
    val canvas = page.canvas

    val ticketLeft = 70f
    val ticketTop = 95f
    val ticketWidth = 455f
    val ticketHeight = 560f
    val ticketRight = ticketLeft + ticketWidth
    val ticketBottom = ticketTop + ticketHeight
    val corner = 24f

    val navy = Color.parseColor("#0B2C6B")
    val healthcareBlue = Color.parseColor("#1E6FB8")
    val teal = Color.parseColor("#1FA97A")
    val lightBlue = Color.parseColor("#DCEBFA")
    val darkText = Color.parseColor("#1F2937")

    val lilyOptions = BitmapFactory.Options().apply { inSampleSize = 4 }
    val logoOptions = BitmapFactory.Options().apply { inSampleSize = 2 }
    val lily = BitmapFactory.decodeResource(context.resources, R.drawable.lily_bg, lilyOptions)
    val logo = BitmapFactory.decodeResource(context.resources, R.drawable.ticket_logo, logoOptions)
    val qr = qrBitmap(ticket, 256)

    val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    backgroundPaint.color = Color.parseColor("#F3F8FD")
    canvas.drawRect(0f, 0f, 595f, 842f, backgroundPaint)

    // Scale the ticket up 20% and centre it on the page.
    val ticketScale = 1.20f
    canvas.save()
    canvas.scale(ticketScale, ticketScale, 297.5f, 145f)

    val clipPath = android.graphics.Path().apply {
      addRoundRect(android.graphics.RectF(ticketLeft, ticketTop, ticketRight, ticketBottom), corner, corner, android.graphics.Path.Direction.CW)
    }
    canvas.save()
    canvas.clipPath(clipPath)

    if (lily != null) {
      val lilyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { alpha = 30 }
      canvas.drawBitmap(lily, null, android.graphics.RectF(ticketLeft, ticketTop, ticketRight, ticketBottom), lilyPaint)
    }
    val overlayPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    overlayPaint.color = Color.parseColor("#FFFFFF")
    overlayPaint.alpha = 199
    canvas.drawRect(ticketLeft, ticketTop, ticketRight, ticketBottom, overlayPaint)
    canvas.restore()

    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.parseColor("#FFFFFF")
      style = Paint.Style.STROKE
      strokeWidth = 1.5f
    }
    canvas.drawRoundRect(ticketLeft, ticketTop, ticketRight, ticketBottom, corner, corner, borderPaint)

    var x = ticketLeft + 20f
    var y = ticketTop + 34f
    if (logo != null) {
      canvas.drawBitmap(logo, null, android.graphics.RectF(x, y - 26f, x + 42f, y + 16f), Paint(Paint.ANTI_ALIAS_FLAG))
    }
    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = navy
      textSize = 18f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText("HealthPulse Manipur", x + 52f, y, titlePaint)
    val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = healthcareBlue
      textSize = 11f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText("Patient Ticket / Consultation Receipt", x + 52f, y + 18f, subtitlePaint)

    y += 42f
    val cardLeft = ticketLeft + 16f
    val cardRight = ticketRight - 16f
    val cardTop = y
    val cardBottom = cardTop + 215f
    val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFFFFF"); alpha = 224 }
    canvas.drawRoundRect(cardLeft, cardTop, cardRight, cardBottom, 18f, 18f, cardPaint)
    val cardBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.parseColor("#FFFFFF")
      style = Paint.Style.STROKE
      strokeWidth = 1f
    }
    canvas.drawRoundRect(cardLeft, cardTop, cardRight, cardBottom, 18f, 18f, cardBorder)

    val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = healthcareBlue
      textSize = 10f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = navy
      textSize = 12f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val detailX = cardLeft + 16f
    val detailMaxWidth = cardRight - detailX - 12f
    var detailY = cardTop + 20f
    fun wrapLines(text: String, paint: Paint, maxWidth: Float): List<String> {
      val result = mutableListOf<String>()
      text.split("\n").forEach { paragraph ->
        var line = ""
        paragraph.split(" ").forEach { word ->
          val candidate = if (line.isEmpty()) word else "$line $word"
          if (paint.measureText(candidate) <= maxWidth) {
            line = candidate
          } else {
            if (line.isNotEmpty()) result.add(line)
            line = word
          }
        }
        if (line.isNotEmpty()) result.add(line)
      }
      return result.ifEmpty { listOf("") }
    }
    fun detail(label: String, value: String) {
      canvas.drawText("$label:", detailX, detailY, labelPaint)
      val valueX = detailX + labelPaint.measureText("$label: ") + 4f
      val valueMaxWidth = (cardRight - 16f) - valueX
      val lines = wrapLines(value.ifBlank { "Not provided" }, valuePaint, valueMaxWidth.coerceAtLeast(40f))
      var first = true
      lines.forEach { line ->
        canvas.drawText(line, if (first) valueX else detailX, detailY, valuePaint)
        detailY += 15f
        first = false
      }
      detailY += 2f
    }
    detail("Patient Name", ticket.patientName.ifBlank { "Not provided" })
    detail("Phone No.", ticket.patientPhone.ifBlank { "Not provided" })
    detail("Gender", ticket.patientGender.ifBlank { "Not provided" })
    detail("Age", ticket.patientAge.ifBlank { "Not provided" })
    detail("Hospital", listOf(ticket.hospital, ticket.district).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { "Not provided" })
    detail("Date & Time to Visit", listOf(ticket.date, ticket.time).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { "Not provided" })
    detail("Reason of Appointment", ticket.reason.ifBlank { "Not provided" })
    detail("Amount paid", ticket.amount.ifBlank { "Not provided" })
    detail("UPI Transaction ID", ticket.transactionId.ifBlank { "Not provided" })

    if (qr != null) {
      val qrSize = 88f
      val qrLeft = cardRight - qrSize - 14f
      val qrTop = cardTop + 18f
      val qrPaint = Paint(Paint.ANTI_ALIAS_FLAG)
      canvas.drawBitmap(qr, null, android.graphics.RectF(qrLeft, qrTop, qrLeft + qrSize, qrTop + qrSize), qrPaint)
      val qrBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = lightBlue
        style = Paint.Style.STROKE
        strokeWidth = 1f
      }
      canvas.drawRoundRect(qrLeft - 2f, qrTop - 2f, qrLeft + qrSize + 2f, qrTop + qrSize + 2f, 8f, 8f, qrBorder)
    }

    val transactionTop = cardBottom + 14f
    val transactionBottom = transactionTop + 46f
    val transactionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FFFFFF"); alpha = 224 }
    canvas.drawRoundRect(cardLeft, transactionTop, cardRight, transactionBottom, 16f, 16f, transactionPaint)
    val txBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.parseColor("#FFFFFF")
      style = Paint.Style.STROKE
      strokeWidth = 1f
    }
    canvas.drawRoundRect(cardLeft, transactionTop, cardRight, transactionBottom, 16f, 16f, txBorder)

    val txLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = healthcareBlue
      textSize = 10f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      textAlign = Paint.Align.CENTER
    }
    val txValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = navy
      textSize = 12f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      textAlign = Paint.Align.CENTER
    }
    val col1 = cardLeft + (cardRight - cardLeft) * 0.18f
    val col2 = cardLeft + (cardRight - cardLeft) * 0.5f
    val col3 = cardLeft + (cardRight - cardLeft) * 0.82f
    canvas.drawText("Date", col1, transactionTop + 20f, txLabelPaint)
    canvas.drawText("Time", col2, transactionTop + 20f, txLabelPaint)
    canvas.drawText("UPI Transaction ID", col3, transactionTop + 20f, txLabelPaint)
    canvas.drawText(ticket.date.ifBlank { "-" }, col1, transactionTop + 40f, txValuePaint)
    canvas.drawText(ticket.time.ifBlank { "-" }, col2, transactionTop + 40f, txValuePaint)
    canvas.drawText(
      ticket.transactionId.ifBlank { ticket.hash.take(12).uppercase() }.take(18).ifBlank { "-" },
      col3,
      transactionTop + 40f,
      txValuePaint
    )

    val footerTop = transactionBottom + 12f
    val footerBottom = ticketBottom - 10f
    val wavePath1 = android.graphics.Path().apply {
      moveTo(ticketLeft, footerTop + (footerBottom - footerTop) * 0.46f)
      quadTo(ticketLeft + ticketWidth * 0.28f, footerTop + (footerBottom - footerTop) * 0.06f, ticketLeft + ticketWidth * 0.58f, footerTop + (footerBottom - footerTop) * 0.38f)
      quadTo(ticketLeft + ticketWidth * 0.82f, footerTop + (footerBottom - footerTop) * 0.62f, ticketRight, footerTop + (footerBottom - footerTop) * 0.32f)
      lineTo(ticketRight, footerBottom)
      lineTo(ticketLeft, footerBottom)
      close()
    }
    val wavePaint1 = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = navy; style = Paint.Style.FILL }
    canvas.drawPath(wavePath1, wavePaint1)

    val wavePath2 = android.graphics.Path().apply {
      moveTo(ticketLeft, footerTop + (footerBottom - footerTop) * 0.64f)
      quadTo(ticketLeft + ticketWidth * 0.25f, footerTop + (footerBottom - footerTop) * 0.30f, ticketLeft + ticketWidth * 0.52f, footerTop + (footerBottom - footerTop) * 0.56f)
      quadTo(ticketLeft + ticketWidth * 0.78f, footerTop + (footerBottom - footerTop) * 0.84f, ticketRight, footerTop + (footerBottom - footerTop) * 0.50f)
      lineTo(ticketRight, footerBottom)
      lineTo(ticketLeft, footerBottom)
      close()
    }
    val wavePaint2 = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = teal; style = Paint.Style.FILL; alpha = 224 }
    canvas.drawPath(wavePath2, wavePaint2)

    val footerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.WHITE
      textSize = 22f
      typeface = Typeface.create("cursive", Typeface.BOLD_ITALIC)
      textAlign = Paint.Align.CENTER
    }
    canvas.drawText("Thank You", ticketLeft + ticketWidth / 2f, footerTop + (footerBottom - footerTop) * 0.72f, footerTextPaint)

    canvas.restore()

    val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.parseColor("#64748B")
      textSize = 9f
    }
    canvas.drawText("Generated by HealthPulse Manipur. Keep this ticket for reference only.", 24f, 825f, notePaint)

    pdf.finishPage(page)
    val file = File(context.cacheDir, "healthpulse_ticket_${ticket.ticketNumber}.pdf")
    FileOutputStream(file).use { out -> pdf.writeTo(out) }
    pdf.close()
    file
  } catch (_: Exception) {
    null
  }

}
