package com.example.hackathon.ui.records

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import com.example.hackathon.ui.theme.ModernThemeToggleButton
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.hackathon.data.HealthDataManager
import com.example.hackathon.data.model.DailyHealthLog
import com.example.hackathon.ui.shared.ModernScreenHeader
import com.example.hackathon.ui.theme.LocalHealthColors
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject

data class MedicalReportItem(
  val id: String,
  val title: String,
  val facility: String,
  val date: String,
  val fileType: String, // "ECG", "LAB_PANEL", "ULTRASOUND", "PRESCRIPTION"
  var isIncludedInShare: Boolean = true,
  val localFilePath: String? = null
)

private const val MEDICAL_REPORTS_PREFERENCES = "medical_reports"

private fun loadMedicalReports(context: Context, patientId: String): List<MedicalReportItem> {
  val key = "reports_${patientId.ifBlank { "local" }}"
  val saved = context.getSharedPreferences(MEDICAL_REPORTS_PREFERENCES, Context.MODE_PRIVATE)
    .getString(key, null) ?: return emptyList()
  return runCatching {
    val json = JSONArray(saved)
    (0 until json.length()).mapNotNull { index ->
      val item = json.getJSONObject(index)
      val filePath = item.optString("localFilePath").takeIf(String::isNotBlank) ?: return@mapNotNull null
      if (!File(filePath).isFile) return@mapNotNull null
      MedicalReportItem(
        id = item.optString("id"),
        title = item.optString("title"),
        facility = item.optString("facility"),
        date = item.optString("date"),
        fileType = item.optString("fileType", "PHOTO"),
        isIncludedInShare = item.optBoolean("isIncludedInShare", true),
        localFilePath = filePath
      )
    }
  }.getOrDefault(emptyList())
}

private fun persistMedicalReports(context: Context, patientId: String, reports: List<MedicalReportItem>) {
  val json = JSONArray().apply {
    reports.forEach { report ->
      put(JSONObject().apply {
        put("id", report.id)
        put("title", report.title)
        put("facility", report.facility)
        put("date", report.date)
        put("fileType", report.fileType)
        put("isIncludedInShare", report.isIncludedInShare)
        put("localFilePath", report.localFilePath.orEmpty())
      })
    }
  }
  val key = "reports_${patientId.ifBlank { "local" }}"
  context.getSharedPreferences(MEDICAL_REPORTS_PREFERENCES, Context.MODE_PRIVATE)
    .edit()
    .putString(key, json.toString())
    .apply()
}

private fun shareSelectedReports(context: Context, reports: List<MedicalReportItem>) {
  val uris = reports.mapNotNull { report ->
    val file = report.localFilePath?.let(::File)?.takeIf(File::isFile) ?: return@mapNotNull null
    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
  }
  check(uris.isNotEmpty()) { "The selected report files are no longer available on this device." }

  val sharedClipData = ClipData.newUri(context.contentResolver, "Selected health reports", uris.first()).apply {
    uris.drop(1).forEach { addItem(ClipData.Item(it)) }
  }
  val sendIntent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
    type = "image/jpeg"
    putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
    putExtra(Intent.EXTRA_SUBJECT, "Health reports")
    putExtra(Intent.EXTRA_TEXT, "Health reports selected by the patient.")
    clipData = sharedClipData
    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
  }
  context.startActivity(Intent.createChooser(sendIntent, "Share selected reports"))
}

@Composable
fun ReportsScreen(
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val patient by HealthDataManager.patientProfile.collectAsState()
  val dailyLogs by HealthDataManager.dailyLogs.collectAsState()

  var selectedTab by remember { mutableIntStateOf(0) } // 0: Reports & Prescriptions, 1: Past Check-ins (Edit/Undo)
  var editingLog by remember { mutableStateOf<DailyHealthLog?>(null) }
  var editNotesText by remember { mutableStateOf("") }

  val reports = remember(patient.uid) {
    mutableStateListOf<MedicalReportItem>().apply {
      addAll(loadMedicalReports(context, patient.uid))
    }
  }

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.GetContent()
  ) { uri: Uri? ->
    uri?.let { selectedUri ->
      runCatching {
        val bitmap = context.contentResolver.openInputStream(selectedUri)?.use { stream ->
          BitmapFactory.decodeStream(stream)
        } ?: error("The selected image could not be opened.")
        val reportsDir = File(context.filesDir, "reports/${patient.uid.ifBlank { "local" }}")
          .apply { mkdirs() }
        val reportId = "REP-${System.currentTimeMillis()}"
        val file = File(reportsDir, "$reportId.jpg")
        val compressed = FileOutputStream(file).use { out ->
          bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
        }
        bitmap.recycle()
        check(compressed) { "The selected image could not be compressed." }
        reports.add(
          0,
          MedicalReportItem(
            id = reportId,
            title = "Attached Medical Photo (Compressed)",
            facility = "Uploaded by Patient / ASHA",
            date = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()),
            fileType = "PHOTO",
            isIncludedInShare = true,
            localFilePath = file.absolutePath
          )
        )
        persistMedicalReports(context, patient.uid, reports)
      }.onFailure { error ->
        Toast.makeText(context, error.localizedMessage ?: "Could not save this report photo.", Toast.LENGTH_LONG).show()
      }
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    ModernScreenHeader(
      title = "Health Records & Reports",
      subtitle = "${patient.name} • ${patient.insurance.ifBlank { "Health ID not linked" }}",
      onBack = onBackClick,
      actions = {
        IconButton(
          onClick = { photoPickerLauncher.launch("image/*") },
          modifier = Modifier.size(48.dp)
        ) {
          Icon(
            imageVector = Icons.Default.AddAPhoto,
            contentDescription = "Attach Report",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
          )
        }
      }
    )
      TabRow(
        selectedTabIndex = selectedTab,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary
      ) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = { Text("Reports (${reports.size})", fontWeight = FontWeight.SemiBold, fontSize = 13.sp) }
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = { Text("Past Check-ins (${dailyLogs.size})", fontWeight = FontWeight.SemiBold, fontSize = 13.sp) }
        )
      }

      when (selectedTab) {
        // TAB 0: ATTACHED MEDICAL REPORTS & SHARING SELECTION
        0 -> {
          LazyColumn(
            modifier = Modifier
              .fillMaxSize()
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            item {
              Card(
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable { photoPickerLauncher.launch("image/*") },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
              ) {
                Row(
                  modifier = Modifier.padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(Icons.Default.UploadFile, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                  Spacer(modifier = Modifier.width(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text("Attach New Report or Prescription", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                    Text("Camera or Gallery • Auto-compressed for 2G/offline", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                  Icon(Icons.Default.AddAPhoto, null, tint = MaterialTheme.colorScheme.primary)
                }
              }
            }

            item {
              val selectedReports = reports.filter { it.isIncludedInShare }
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                  enabled = selectedReports.isNotEmpty(),
                  onClick = {
                    runCatching { shareSelectedReports(context, selectedReports) }
                      .onFailure { error ->
                        Toast.makeText(
                          context,
                          error.localizedMessage ?: "Could not open sharing for the selected reports.",
                          Toast.LENGTH_LONG
                        ).show()
                      }
                  },
                  modifier = Modifier.fillMaxWidth(),
                  colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                  Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text("Share selected reports (${selectedReports.size})")
                }
                Text(
                  "Choose an app and recipient in the next step. These files are not automatically attached to an in-app care-team update.",
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }

            if (reports.isEmpty()) {
              item {
                Card(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                  Column(modifier = Modifier.padding(16.dp)) {
                    Text("No reports added yet", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text("Attached reports will appear here.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                }
              }
            } else {
              item {
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                "Select the report photos you want to share:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            }

            items(reports) { item ->
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Checkbox(
                    checked = item.isIncludedInShare,
                    onCheckedChange = { checked ->
                      val index = reports.indexOf(item)
                      if (index != -1) {
                        reports[index] = item.copy(isIncludedInShare = checked)
                        persistMedicalReports(context, patient.uid, reports)
                      }
                    },
                    colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                  )

                  Spacer(modifier = Modifier.width(8.dp))

                  Box(
                    modifier = Modifier
                      .size(40.dp)
                      .clip(RoundedCornerShape(8.dp))
                      .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      when (item.fileType) {
                        "ECG" -> Icons.Default.Description
                        "PHOTO" -> Icons.Default.Image
                        else -> Icons.Default.FolderShared
                      },
                      null,
                      tint = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.size(20.dp)
                    )
                  }

                  Spacer(modifier = Modifier.width(10.dp))

                  Column(modifier = Modifier.weight(1f)) {
                    Text(item.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                    Text(item.facility, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(item.date, fontSize = 10.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Medium)
                  }
                }
              }
            }
          }
        }

        // TAB 1: PAST CHECK-INS WITH EDIT / UNDO OPTION (Task 10)
        1 -> {
          LazyColumn(
            modifier = Modifier
              .fillMaxSize()
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            item {
              Text(
                "Past Check-in Entries (Tap to Edit or Undo):",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
              )
            }

            if (dailyLogs.isEmpty()) {
              item {
                Card(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                  shape = RoundedCornerShape(12.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                  Column(
                    modifier = Modifier
                      .padding(24.dp)
                      .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                  ) {
                    Text(
                      text = "No Check-in Records Yet",
                      fontWeight = FontWeight.Bold,
                      fontSize = 14.sp,
                      color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = "Your daily health logs and symptoms will appear here once recorded.",
                      fontSize = 12.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                  }
                }
              }
            }

            items(dailyLogs.reversed()) { log ->
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Text(log.primarySymptoms.joinToString(", ").ifBlank { log.bodyRegion }, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Surface(
                      color = if (log.painSeverity > 6) MaterialTheme.colorScheme.errorContainer else LocalHealthColors.current.successContainer,
                      shape = RoundedCornerShape(6.dp)
                    ) {
                      Text(
                        text = "Pain: ${log.painSeverity}/10",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (log.painSeverity > 6) LocalHealthColors.current.danger else LocalHealthColors.current.success,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                      )
                    }
                  }

                  Spacer(modifier = Modifier.height(4.dp))
                  Text("Duration: ${log.duration} • ${log.vitalsSnapshot}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                  if (log.patientNotes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("\"${log.patientNotes}\"", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }

                  Spacer(modifier = Modifier.height(8.dp))

                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                      onClick = {
                        editingLog = log
                        editNotesText = log.patientNotes
                      },
                      shape = RoundedCornerShape(8.dp),
                      modifier = Modifier.height(34.dp)
                    ) {
                      Icon(Icons.Default.Edit, null, modifier = Modifier.size(14.dp))
                      Spacer(modifier = Modifier.width(4.dp))
                      Text("Edit Notes", fontSize = 11.sp)
                    }
                  }
                }
              }
            }
          }
        }
      }
    }

  // Dialog for editing past log notes
  editingLog?.let { log ->
    AlertDialog(
      onDismissRequest = { editingLog = null },
      title = { Text("Edit Check-in Entry") },
      text = {
        Column {
          Text("Update self-reported notes for this entry:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
          Spacer(modifier = Modifier.height(8.dp))
          OutlinedTextField(
            shape = RoundedCornerShape(16.dp),
            value = editNotesText,
            onValueChange = { editNotesText = it },
            modifier = Modifier.fillMaxWidth(),
            maxLines = 3
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val updated = log.copy(patientNotes = editNotesText)
            HealthDataManager.addDailyLog(updated, context)
            editingLog = null
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
          Text("Save Correction")
        }
      },
      dismissButton = {
        TextButton(onClick = { editingLog = null }) { Text("Cancel") }
      }
    )
  }
}
