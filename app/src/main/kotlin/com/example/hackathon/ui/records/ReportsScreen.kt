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
<<<<<<< HEAD
=======
import androidx.compose.animation.AnimatedVisibility
>>>>>>> origin/main
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
<<<<<<< HEAD
import androidx.compose.foundation.layout.PaddingValues
=======
>>>>>>> origin/main
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
<<<<<<< HEAD
import androidx.compose.foundation.layout.heightIn
=======
>>>>>>> origin/main
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
<<<<<<< HEAD
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
=======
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
>>>>>>> origin/main
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
<<<<<<< HEAD
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.example.hackathon.R
import com.example.hackathon.data.HealthDataManager
import com.example.hackathon.data.firebase.FirebaseHealthRepository
import com.example.hackathon.data.model.CareTeamMember
import com.example.hackathon.data.model.DailyHealthLog
import com.example.hackathon.ui.shared.BpTrendReport
import com.example.hackathon.ui.shared.ModernScreenHeader
=======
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
>>>>>>> origin/main
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
<<<<<<< HEAD
import kotlinx.coroutines.launch
=======
>>>>>>> origin/main
import org.json.JSONArray
import org.json.JSONObject

data class MedicalReportItem(
  val id: String,
  val title: String,
  val facility: String,
  val date: String,
<<<<<<< HEAD
  val fileType: String,
=======
  val fileType: String, // "ECG", "LAB_PANEL", "ULTRASOUND", "PRESCRIPTION"
>>>>>>> origin/main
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

<<<<<<< HEAD
private fun shareSelectedReports(
  context: Context,
  reports: List<MedicalReportItem>,
  unavailableMessage: String,
  chooserTitle: String,
  subject: String,
  body: String
) {
=======
private fun shareSelectedReports(context: Context, reports: List<MedicalReportItem>) {
>>>>>>> origin/main
  val uris = reports.mapNotNull { report ->
    val file = report.localFilePath?.let(::File)?.takeIf(File::isFile) ?: return@mapNotNull null
    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
  }
<<<<<<< HEAD
  check(uris.isNotEmpty()) { unavailableMessage }

  val sharedClipData = ClipData.newUri(context.contentResolver, subject, uris.first()).apply {
=======
  check(uris.isNotEmpty()) { "The selected report files are no longer available on this device." }

  val sharedClipData = ClipData.newUri(context.contentResolver, "Selected health reports", uris.first()).apply {
>>>>>>> origin/main
    uris.drop(1).forEach { addItem(ClipData.Item(it)) }
  }
  val sendIntent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
    type = "image/jpeg"
    putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
<<<<<<< HEAD
    putExtra(Intent.EXTRA_SUBJECT, subject)
    putExtra(Intent.EXTRA_TEXT, body)
    clipData = sharedClipData
    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
  }
  context.startActivity(Intent.createChooser(sendIntent, chooserTitle))
=======
    putExtra(Intent.EXTRA_SUBJECT, "Health reports")
    putExtra(Intent.EXTRA_TEXT, "Health reports selected by the patient.")
    clipData = sharedClipData
    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
  }
  context.startActivity(Intent.createChooser(sendIntent, "Share selected reports"))
>>>>>>> origin/main
}

@Composable
fun ReportsScreen(
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val patient by HealthDataManager.patientProfile.collectAsState()
  val dailyLogs by HealthDataManager.dailyLogs.collectAsState()

<<<<<<< HEAD
=======
  var selectedTab by remember { mutableIntStateOf(0) } // 0: Reports & Prescriptions, 1: Past Check-ins (Edit/Undo)
  var editingLog by remember { mutableStateOf<DailyHealthLog?>(null) }
  var editNotesText by remember { mutableStateOf("") }

>>>>>>> origin/main
  val reports = remember(patient.uid) {
    mutableStateListOf<MedicalReportItem>().apply {
      addAll(loadMedicalReports(context, patient.uid))
    }
  }
<<<<<<< HEAD
  var pendingDelete by remember { mutableStateOf<MedicalReportItem?>(null) }
  var shareBatch by remember { mutableStateOf<List<MedicalReportItem>?>(null) }

  val imageUnavailableLabel = stringResource(R.string.reports_image_unavailable)
  val compressFailedLabel = stringResource(R.string.reports_compress_failed)
  val saveFailedLabel = stringResource(R.string.reports_save_failed)
  val reportTitleLabel = stringResource(R.string.reports_file_title)
  val reportSourceLabel = stringResource(R.string.reports_file_source)
  val shareUnavailableLabel = stringResource(R.string.reports_share_unavailable)
  val chooserTitle = stringResource(R.string.reports_chooser_title)
  val shareSubject = stringResource(R.string.reports_share_subject)
  val shareBody = stringResource(R.string.reports_share_body)
  val healthIdMissingLabel = stringResource(R.string.reports_health_id_missing)
=======
>>>>>>> origin/main

  val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.GetContent()
  ) { uri: Uri? ->
    uri?.let { selectedUri ->
      runCatching {
        val bitmap = context.contentResolver.openInputStream(selectedUri)?.use { stream ->
          BitmapFactory.decodeStream(stream)
<<<<<<< HEAD
        } ?: error(imageUnavailableLabel)
=======
        } ?: error("The selected image could not be opened.")
>>>>>>> origin/main
        val reportsDir = File(context.filesDir, "reports/${patient.uid.ifBlank { "local" }}")
          .apply { mkdirs() }
        val reportId = "REP-${System.currentTimeMillis()}"
        val file = File(reportsDir, "$reportId.jpg")
        val compressed = FileOutputStream(file).use { out ->
          bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
        }
        bitmap.recycle()
<<<<<<< HEAD
        check(compressed) { compressFailedLabel }
=======
        check(compressed) { "The selected image could not be compressed." }
>>>>>>> origin/main
        reports.add(
          0,
          MedicalReportItem(
            id = reportId,
<<<<<<< HEAD
            title = reportTitleLabel,
            facility = reportSourceLabel,
=======
            title = "Attached Medical Photo (Compressed)",
            facility = "Uploaded by Patient / ASHA",
>>>>>>> origin/main
            date = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date()),
            fileType = "PHOTO",
            isIncludedInShare = true,
            localFilePath = file.absolutePath
          )
        )
        persistMedicalReports(context, patient.uid, reports)
      }.onFailure { error ->
<<<<<<< HEAD
        Toast.makeText(context, error.localizedMessage ?: saveFailedLabel, Toast.LENGTH_LONG).show()
=======
        Toast.makeText(context, error.localizedMessage ?: "Could not save this report photo.", Toast.LENGTH_LONG).show()
>>>>>>> origin/main
      }
    }
  }

<<<<<<< HEAD
  val selectedReports = reports.filter { it.isIncludedInShare }
  val deleteTitle = stringResource(R.string.reports_delete_title)
  val deleteBody = stringResource(R.string.reports_delete_body)
  val deleteLabel = stringResource(R.string.reports_delete)
  val cancelLabel = stringResource(R.string.reports_cancel)
  val deletedMessage = stringResource(R.string.reports_deleted)
  val openAppLabel = stringResource(R.string.reports_share_app)

  Box(
=======
  Column(
>>>>>>> origin/main
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
<<<<<<< HEAD
    Column(modifier = Modifier.fillMaxSize()) {
      ModernScreenHeader(
        title = stringResource(R.string.reports_title),
        subtitle = stringResource(
          R.string.reports_header_subtitle,
          patient.name,
          patient.insurance.ifBlank { healthIdMissingLabel }
        ),
        onBack = onBackClick,
        actions = {
          IconButton(
            onClick = { photoPickerLauncher.launch("image/*") },
            modifier = Modifier.size(48.dp)
          ) {
            Icon(
              imageVector = Icons.Default.AddAPhoto,
              contentDescription = stringResource(R.string.reports_add_title),
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp)
            )
          }
        }
      )

      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        item {
          Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
            tonalElevation = 1.dp
          ) {
            Column(
              modifier = Modifier.padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = stringResource(R.string.reports_count, reports.size),
                    fontFamily = ModernDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  Text(
                    text = stringResource(R.string.reports_select_hint),
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Button(
                  onClick = { shareBatch = selectedReports },
                  enabled = selectedReports.isNotEmpty(),
                  modifier = Modifier
                    .weight(1f)
                    .height(40.dp),
                  shape = RoundedCornerShape(14.dp)
                ) {
                  Icon(
                    Icons.Default.Share,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                  )
                  Spacer(Modifier.width(6.dp))
                  Text(
                    text = stringResource(R.string.reports_share_selected, selectedReports.size),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                  )
                }
                OutlinedButton(
                  onClick = {
                    runCatching {
                      shareSelectedReports(
                        context = context,
                        reports = selectedReports,
                        unavailableMessage = shareUnavailableLabel,
                        chooserTitle = chooserTitle,
                        subject = shareSubject,
                        body = shareBody
                      )
                    }
                      .onFailure { error ->
                        Toast.makeText(
                          context,
                          error.localizedMessage ?: openAppLabel,
=======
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
>>>>>>> origin/main
                          Toast.LENGTH_LONG
                        ).show()
                      }
                  },
<<<<<<< HEAD
                  enabled = selectedReports.isNotEmpty(),
                  modifier = Modifier
                    .weight(1f)
                    .height(40.dp),
                  shape = RoundedCornerShape(14.dp)
                ) {
                  Text(
                    text = openAppLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                  )
                }
              }
            }
          }
        }

        if (reports.isEmpty()) {
          item { EmptyReportsCard(onAdd = { photoPickerLauncher.launch("image/*") }) }
        } else {
          items(reports.chunked(2), key = { chunk -> chunk.first().id }) { chunk ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              chunk.forEach { report ->
                ReportFileCard(
                  modifier = Modifier.weight(1f),
                  report = report,
                  onToggleSelected = {
                    val index = reports.indexOf(report)
                    if (index != -1) {
                      reports[index] = report.copy(isIncludedInShare = !report.isIncludedInShare)
                      persistMedicalReports(context, patient.uid, reports)
                    }
                  },
                  onDelete = { pendingDelete = report },
                  onShare = { shareBatch = listOf(report) }
                )
              }
            }
          }
        }

        item {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = stringResource(R.string.reports_health_trend),
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 16.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = stringResource(R.string.reports_trend_subtitle),
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            BpTrendReport(logs = dailyLogs)
          }
        }
      }
    }

    pendingDelete?.let { report ->
      AlertDialog(
        onDismissRequest = { pendingDelete = null },
        title = { Text(deleteTitle, fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold) },
        text = { Text(deleteBody, fontSize = 13.sp) },
        confirmButton = {
          TextButton(
            onClick = {
              reports.remove(report)
              report.localFilePath?.let { path -> runCatching { File(path).delete() } }
              persistMedicalReports(context, patient.uid, reports)
              pendingDelete = null
              Toast.makeText(context, deletedMessage, Toast.LENGTH_SHORT).show()
            }
          ) {
            Text(deleteLabel, fontWeight = FontWeight.Bold)
          }
        },
        dismissButton = {
          TextButton(onClick = { pendingDelete = null }) { Text(cancelLabel) }
        }
      )
    }

    shareBatch?.let { batch ->
      ShareReportRecipientDialog(
        reports = batch,
        onDismiss = { shareBatch = null }
      )
    }
  }
}

@Composable
private fun EmptyReportsCard(onAdd: () -> Unit) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
    tonalElevation = 1.dp
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
        Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) {
          Icon(
            Icons.Default.Description,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(24.dp)
          )
        }
      }
      Text(
        text = stringResource(R.string.reports_empty_title),
        fontFamily = ModernDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = stringResource(R.string.reports_empty_body),
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
      )
      Button(
        onClick = onAdd,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.height(38.dp)
      ) {
        Text(stringResource(R.string.reports_add_title), fontSize = 12.sp, fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
private fun ReportFileCard(
  modifier: Modifier = Modifier,
  report: MedicalReportItem,
  onToggleSelected: () -> Unit,
  onDelete: () -> Unit,
  onShare: () -> Unit
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    border = BorderStroke(
      1.dp,
      if (report.isIncludedInShare) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
      } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
      }
    ),
    tonalElevation = 1.dp
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Row(verticalAlignment = Alignment.Top) {
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center
        ) {
          val thumbnail = remember(report.localFilePath) {
            report.localFilePath?.let { path ->
              runCatching {
                BitmapFactory.decodeFile(
                  path,
                  BitmapFactory.Options().apply { inSampleSize = 4 }
                )?.asImageBitmap()
              }.getOrNull()
            }
          }
          if (thumbnail != null) {
            Image(
              bitmap = thumbnail,
              contentDescription = null,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize()
            )
          } else {
            Icon(
              imageVector = when (report.fileType) {
                "ECG" -> Icons.Default.Description
                "PHOTO" -> Icons.Default.Image
                else -> Icons.Default.FolderShared
              },
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.size(22.dp)
            )
          }
        }
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = report.title,
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = report.date,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
          )
          Text(
            text = report.facility,
            fontSize = 9.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        Checkbox(
          checked = report.isIncludedInShare,
          onCheckedChange = { onToggleSelected() },
          modifier = Modifier.size(32.dp),
          colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End)
      ) {
        IconButton(
          onClick = onShare,
          modifier = Modifier.size(32.dp)
        ) {
          Icon(
            Icons.Default.Share,
            contentDescription = stringResource(R.string.reports_send),
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(16.dp)
          )
        }
        IconButton(
          onClick = onDelete,
          modifier = Modifier.size(32.dp)
        ) {
          Icon(
            Icons.Default.Delete,
            contentDescription = stringResource(R.string.reports_delete),
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(16.dp)
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShareReportRecipientDialog(
  reports: List<MedicalReportItem>,
  onDismiss: () -> Unit
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val repository = remember { FirebaseHealthRepository() }
  val profile by HealthDataManager.patientProfile.collectAsState()

  var role by remember { mutableStateOf("DOCTOR") }
  var doctors by remember { mutableStateOf<List<CareTeamMember>>(emptyList()) }
  var ashas by remember { mutableStateOf<List<CareTeamMember>>(emptyList()) }
  var careTeamIds by remember { mutableStateOf(emptySet<String>()) }
  var selectedDoctor by remember { mutableStateOf<CareTeamMember?>(null) }
  var selectedAsha by remember { mutableStateOf<CareTeamMember?>(null) }
  var isLoading by remember { mutableStateOf(true) }
  var isSending by remember { mutableStateOf(false) }
  var error by remember { mutableStateOf<String?>(null) }

  val doctorLabel = stringResource(R.string.reports_doctor)
  val ashaLabel = stringResource(R.string.reports_asha)
  val loadingLabel = stringResource(R.string.reports_loading)
  val noDoctorsLabel = stringResource(R.string.reports_no_doctors)
  val noAshaLabel = stringResource(R.string.reports_no_asha)
  val sendLabel = stringResource(R.string.reports_send)
  val sendingLabel = stringResource(R.string.reports_sending)
  val sharedLabel = stringResource(R.string.reports_shared)
  val failedLabel = stringResource(R.string.reports_share_error)
  val careTeamLabel = stringResource(R.string.reports_care_team)

  LaunchedEffect(profile.uid) {
    isLoading = true
    error = null
    val doctorResult = repository.fetchApprovedDoctors()
    val ashaResult = repository.fetchApprovedAshas()
    val teamResult = if (profile.uid.isBlank()) {
      Result.success(emptyList())
    } else {
      repository.fetchPatientCareTeam(profile.uid)
    }
    doctors = doctorResult.getOrDefault(emptyList())
    ashas = ashaResult.getOrDefault(emptyList())
    careTeamIds = teamResult.getOrDefault(emptyList()).map { it.uid }.toSet()
    error = listOfNotNull(
      doctorResult.exceptionOrNull()?.let { noDoctorsLabel },
      ashaResult.exceptionOrNull()?.let { noAshaLabel }
    ).firstOrNull()
    isLoading = false
  }

  val recipients = if (role == "DOCTOR") doctors else ashas
  val sortedRecipients = remember(recipients, careTeamIds) {
    recipients.sortedWith(
      compareByDescending<CareTeamMember> { it.uid in careTeamIds }.thenBy { it.name }
    )
  }
  val selectedRecipient = if (role == "DOCTOR") selectedDoctor else selectedAsha

  Dialog(
    onDismissRequest = { if (!isSending) onDismiss() },
    properties = DialogProperties(
      usePlatformDefaultWidth = false,
      dismissOnBackPress = !isSending,
      dismissOnClickOutside = !isSending
    )
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth(0.92f)
        .heightIn(max = 620.dp),
      shape = RoundedCornerShape(24.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 6.dp
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
              Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                Icon(
                  Icons.Default.Share,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                  modifier = Modifier.size(20.dp)
                )
              }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = stringResource(R.string.reports_share_title),
                fontFamily = ModernDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = stringResource(R.string.reports_share_subtitle),
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
          Spacer(Modifier.height(12.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
              selected = role == "DOCTOR",
              onClick = { role = "DOCTOR" },
              label = { Text(doctorLabel, fontSize = 11.sp, maxLines = 1) }
            )
            FilterChip(
              selected = role == "ASHA",
              onClick = { role = "ASHA" },
              label = { Text(ashaLabel, fontSize = 11.sp, maxLines = 1) }
            )
          }
        }

        if (isLoading) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            CircularProgressIndicator()
            Text(loadingLabel, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        } else {
          LazyColumn(
            modifier = Modifier
              .fillMaxWidth()
              .weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            items(sortedRecipients, key = { it.uid }) { member ->
              val selected = selectedRecipient?.uid == member.uid
              Surface(
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable(role = Role.Button) {
                    if (role == "DOCTOR") {
                      selectedDoctor = if (selected) null else member
                    } else {
                      selectedAsha = if (selected) null else member
                    }
                  },
                shape = RoundedCornerShape(16.dp),
                color = if (selected) {
                  MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                } else {
                  MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                },
                border = BorderStroke(
                  1.dp,
                  if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                ),
                tonalElevation = 1.dp
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    Box(Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                      Text(
                        text = member.name.take(1).uppercase(Locale.getDefault()),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                      )
                    }
                  }
                  Spacer(Modifier.width(10.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = member.name,
                      fontWeight = FontWeight.Bold,
                      fontSize = 12.sp,
                      color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                      text = member.specialty.takeIf(String::isNotBlank)
                        ?: member.district.takeIf(String::isNotBlank)
                        ?: if (role == "DOCTOR") doctorLabel else ashaLabel,
                      fontSize = 10.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                  }
                  if (member.uid in careTeamIds) {
                    Surface(
                      shape = RoundedCornerShape(999.dp),
                      color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                      Text(
                        text = careTeamLabel,
                        fontSize = 8.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                      )
                    }
=======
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
>>>>>>> origin/main
                  }
                }
              }
            }
          }
        }

<<<<<<< HEAD
        error?.let { message ->
          Text(
            text = message,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
          )
        }

        if (isSending) {
          LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
        ) {
          TextButton(onClick = onDismiss, enabled = !isSending) {
            Text(stringResource(R.string.reports_cancel))
          }
          Button(
            onClick = {
              val recipient = selectedRecipient ?: return@Button
              val files = reports.mapNotNull { report ->
                report.localFilePath?.let(::File)?.takeIf(File::isFile)
              }
              isSending = true
              scope.launch {
                runCatching {
                  val now = System.currentTimeMillis()
                  HealthDataManager.sendCareTeamUpdate(
                    context = context,
                    doctorId = if (role == "DOCTOR") recipient.uid else "",
                    doctorName = if (role == "DOCTOR") recipient.name else "",
                    doctorSpecialty = if (role == "DOCTOR") recipient.specialty else "",
                    ashaId = if (role == "ASHA") recipient.uid else "",
                    ashaName = if (role == "ASHA") recipient.name else "",
                    checkIns = emptyList(),
                    rangeStart = now,
                    rangeEnd = now,
                    reportFiles = files,
                    reportTitles = reports.map { it.title }
                  )
                }.onSuccess {
                  Toast.makeText(context, sharedLabel, Toast.LENGTH_SHORT).show()
                  onDismiss()
                }.onFailure {
                  error = failedLabel
                  isSending = false
                }
              }
            },
            enabled = selectedRecipient != null && !isSending && filesAvailable(reports)
          ) {
            Text(if (isSending) sendingLabel else sendLabel, fontWeight = FontWeight.Bold)
=======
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
>>>>>>> origin/main
          }
        }
      }
    }
<<<<<<< HEAD
  }
}

private fun filesAvailable(reports: List<MedicalReportItem>): Boolean {
  return reports.any { report ->
    report.localFilePath?.let(::File)?.isFile == true
=======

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
>>>>>>> origin/main
  }
}
