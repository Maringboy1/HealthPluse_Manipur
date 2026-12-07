package com.example.hackathon.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.hackathon.data.ai.CalculatedBriefFacts
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object PdfBriefExporter {

  fun generateAndSharePdf(context: Context, facts: CalculatedBriefFacts) {
    val file = generatePdf(context, facts) ?: return
    sharePdf(context, file)
  }

  fun generatePdf(context: Context, facts: CalculatedBriefFacts): File? {
    return try {
      val pdfDoc = PdfDocument()
      // A4 page size in points: 595 x 842
      val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
      val page = pdfDoc.startPage(pageInfo)
      val canvas = page.canvas

      val paint = Paint(Paint.ANTI_ALIAS_FLAG)

      // Header Banner
      paint.color = Color.parseColor("#0284C7") // Medical Cyan-Blue
      canvas.drawRect(0f, 0f, 595f, 65f, paint)

      paint.color = Color.WHITE
      paint.textSize = 18f
      paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      canvas.drawText("HealthPulse Manipur — Clinical Pre-Consultation Brief", 24f, 32f, paint)

      paint.textSize = 10f
      paint.typeface = Typeface.DEFAULT
      canvas.drawText("Local pre-consultation brief • not an official or certified record", 24f, 50f, paint)

      var y = 90f

      // Patient Demographics Box
      paint.color = Color.parseColor("#F8FAFC")
      canvas.drawRoundRect(24f, y, 571f, y + 68f, 8f, 8f, paint)
      paint.color = Color.parseColor("#E2E8F0")
      paint.style = Paint.Style.STROKE
      paint.strokeWidth = 1f
      canvas.drawRoundRect(24f, y, 571f, y + 68f, 8f, 8f, paint)
      paint.style = Paint.Style.FILL

      paint.color = Color.parseColor("#0F172A")
      paint.textSize = 13f
      paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      canvas.drawText("PATIENT: ${facts.patientName} (${facts.gender}, ${facts.age} yrs)", 36f, y + 22f, paint)

      paint.textSize = 10f
      paint.typeface = Typeface.DEFAULT
      paint.color = Color.parseColor("#475569")
      canvas.drawText("Blood Group: ${facts.bloodGroup}  |  Village: ${facts.village}  |  ID: ${facts.patientId}", 36f, y + 40f, paint)
      canvas.drawText("Evaluation Scope: ${facts.period.label} (${facts.startDateFormatted} to ${facts.endDateFormatted})  |  Entries: ${facts.totalEntries}", 36f, y + 56f, paint)

      y += 85f

      // High Alert Allergy Box
      paint.color = Color.parseColor("#FEF2F2")
      canvas.drawRoundRect(24f, y, 571f, y + 36f, 6f, 6f, paint)
      paint.color = Color.parseColor("#EF4444")
      paint.style = Paint.Style.STROKE
      canvas.drawRoundRect(24f, y, 571f, y + 36f, 6f, 6f, paint)
      paint.style = Paint.Style.FILL

      paint.textSize = 10f
      paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      paint.color = Color.parseColor("#DC2626")
      canvas.drawText("CRITICAL CONTRAINDICATION ALERT: ${facts.allergies}", 36f, y + 22f, paint)

      y += 50f

      // Section 1: Symptom Chronology
      paint.color = Color.parseColor("#0284C7")
      paint.textSize = 12f
      paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      canvas.drawText("1. PRIMARY SYMPTOM CHRONOLOGY & FREQUENCY", 24f, y, paint)
      y += 18f

      paint.color = Color.parseColor("#1E293B")
      paint.textSize = 10f
      paint.typeface = Typeface.DEFAULT

      facts.symptomDayCounts.forEach { (symptom, count) ->
        canvas.drawText("• $symptom: Logged on $count of ${facts.totalEntries} days during this interval.", 36f, y, paint)
        y += 15f
      }
      canvas.drawText("• Pain Intensity Trend: ${facts.severityTrend} (Average: ${String.format(Locale.US, "%.1f", facts.averagePainSeverity)}/10, Peak: ${facts.peakPainSeverity}/10).", 36f, y, paint)
      y += 24f

      // Section 2: Red Flags
      paint.color = Color.parseColor("#0284C7")
      paint.textSize = 12f
      paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      canvas.drawText("2. CLINICAL SAFETY & DETERMINISTIC RED FLAGS", 24f, y, paint)
      y += 18f

      paint.textSize = 10f
      paint.typeface = Typeface.DEFAULT
      if (facts.redFlagEvents.isNotEmpty()) {
        paint.color = Color.parseColor("#DC2626")
        facts.redFlagEvents.forEach { (reason, time) ->
          canvas.drawText("[RED FLAG] $reason (Timestamp: $time)", 36f, y, paint)
          y += 15f
        }
      } else {
        paint.color = Color.parseColor("#16A34A")
        canvas.drawText("[OK] Zero deterministic emergency red flags triggered during this period.", 36f, y, paint)
        y += 15f
      }
      y += 10f

      // Section 3: Medication Adherence
      paint.color = Color.parseColor("#0284C7")
      paint.textSize = 12f
      paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      canvas.drawText("3. ADHERENCE & ACTIVE REGIMEN", 24f, y, paint)
      y += 18f

      paint.color = Color.parseColor("#1E293B")
      paint.textSize = 10f
      paint.typeface = Typeface.DEFAULT
      canvas.drawText("• Self-Reported Medication Adherence: ${facts.medicineAdherenceRate}%", 36f, y, paint)
      y += 15f
      facts.currentMedicines.forEach { med ->
        canvas.drawText("• Regimen: $med", 36f, y, paint)
        y += 15f
      }
      y += 10f

      // Section 4: Patient's Own Words (Text notes only)
      paint.color = Color.parseColor("#0284C7")
      paint.textSize = 12f
      paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      canvas.drawText("4. PATIENT'S OWN WORDS & TEXT NOTES (UNVERIFIED REPORT)", 24f, y, paint)
      y += 18f

      paint.color = Color.parseColor("#1E293B")
      paint.textSize = 10f
      paint.typeface = Typeface.DEFAULT

      val textNotes = facts.patientOwnNotes.filter { it.typedText.isNotBlank() }
      if (textNotes.isNotEmpty()) {
        textNotes.forEach { note ->
          canvas.drawText("• \"${note.typedText}\" (Recorded: ${note.languageCode})", 36f, y, paint)
          y += 15f
        }
      } else {
        canvas.drawText("• No typed supplemental notes recorded.", 36f, y, paint)
        y += 15f
      }

      val audioNotesCount = facts.patientOwnNotes.count { it.audioFilePath.isNotBlank() }
      if (audioNotesCount > 0) {
        paint.color = Color.parseColor("#64748B")
        canvas.drawText("ℹ $audioNotesCount audio note(s) attached — accessible in-app with playback controls.", 36f, y, paint)
        y += 15f
      }

      // Footer
      paint.color = Color.parseColor("#94A3B8")
      paint.textSize = 8.5f
      canvas.drawText("Notice: Generated by HealthPulse Manipur. Factual pre-consultation aid for licensed medical practitioners.", 24f, 820f, paint)

      pdfDoc.finishPage(page)

      val targetFile = File(context.cacheDir, "healthpulse_clinical_brief_${facts.patientId}.pdf")
      FileOutputStream(targetFile).use { out ->
        pdfDoc.writeTo(out)
      }
      pdfDoc.close()
      targetFile
    } catch (e: Exception) {
      null
    }
  }

  private fun sharePdf(context: Context, file: File) {
    try {
      val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
      val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, "HealthPulse Manipur Clinical Brief")
        putExtra(Intent.EXTRA_TEXT, "Pre-consultation clinical summary generated by HealthPulse Manipur.")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
      val chooser = Intent.createChooser(shareIntent, "Share Clinical Brief PDF")
      chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      context.startActivity(chooser)
    } catch (_: Exception) {}
  }
}

