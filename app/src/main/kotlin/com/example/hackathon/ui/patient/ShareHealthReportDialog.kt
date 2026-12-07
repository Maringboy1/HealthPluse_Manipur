package com.example.hackathon.ui.patient

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
<<<<<<< HEAD
import androidx.compose.foundation.layout.imePadding
=======
>>>>>>> origin/main
import androidx.compose.ui.window.DialogProperties
import com.example.hackathon.data.HealthDataManager
import com.example.hackathon.data.emergency.LiveEmergencyLocation
import com.example.hackathon.data.emergency.LiveLocationManager
import com.example.hackathon.data.model.CareTeamMember
import com.example.hackathon.data.model.DailyHealthLog
import com.example.hackathon.data.model.ManipurDistrict
import com.example.hackathon.data.model.PatientNote
import com.example.hackathon.data.permission.PermissionManager
import com.example.hackathon.data.voice.AudioNoteRecorder
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

enum class ShareRecipientMode { DOCTOR, ASHA_WORKER, BOTH }

internal const val ALL_DISTRICTS = "All districts"
private const val NOT_LISTED_DISTRICT = "Not listed"
private const val ALL_VILLAGES = "All villages"
private const val NOT_LISTED_VILLAGE = "Not listed"

@Composable
fun ShareHealthReportDialog(
  onDismissRequest: () -> Unit,
  recipientMode: ShareRecipientMode,
  onRecipientModeChange: (ShareRecipientMode) -> Unit,
  doctors: List<CareTeamMember>,
  ashas: List<CareTeamMember>,
  careTeamIds: Set<String>,
  selectedDoctorUid: String,
  selectedAshaUid: String,
  onSelectedDoctorUidChange: (String) -> Unit,
  onSelectedAshaUidChange: (String) -> Unit,
  checkInHistory: List<DailyHealthLog>,
  selectedCheckInIds: Set<String>,
  onSelectedCheckInIdsChange: (Set<String>) -> Unit,
  isLoadingCheckIns: Boolean,
  checkInLoadError: String?,
  shareVoiceFile: File?,
  onShareVoiceFileChange: (File?) -> Unit,
  shareVoiceDurationSec: Int,
  onShareVoiceDurationSecChange: (Int) -> Unit,
  isRecordingShareVoice: Boolean,
  onRecordingShareVoiceChange: (Boolean) -> Unit,
  includeLocation: Boolean,
  onIncludeLocationChange: (Boolean) -> Unit,
  isSharing: Boolean,
  onSharingChange: (Boolean) -> Unit,
  shareError: String?,
  onShareErrorChange: (String?) -> Unit,
  liveLocation: LiveEmergencyLocation,
  patientNotes: List<PatientNote>,
  onSent: () -> Unit
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var ashaDistrictFilter by remember { mutableStateOf(ALL_DISTRICTS) }
  var ashaVillageFilter by remember { mutableStateOf(ALL_VILLAGES) }

  val ashaDistrictOptions = remember(ashas) {
    buildList {
      add(ALL_DISTRICTS)
      ManipurDistrict.entries.forEach { add(it.displayName) }
      ashas.mapNotNull { it.district.takeIf(String::isNotBlank) }
        .distinctBy(::normalizedLocationLabel)
        .sortedBy { it.lowercase(Locale.getDefault()) }
        .forEach { add(it) }
      add(NOT_LISTED_DISTRICT)
    }.distinctBy(::normalizedLocationLabel)
  }
  val ashaVillageOptions = remember(ashas, ashaDistrictFilter) {
    buildList {
      add(ALL_VILLAGES)
      ashas
        .filter { matchesLocationFilter(it.district, ashaDistrictFilter) }
        .mapNotNull { it.assignedVillage.takeIf(String::isNotBlank) }
        .distinctBy(::normalizedLocationLabel)
        .sortedBy { it.lowercase(Locale.getDefault()) }
        .forEach { add(it) }
      add(NOT_LISTED_VILLAGE)
    }.distinctBy(::normalizedLocationLabel)
  }

  val shareAshaOptions = ashas
    .filter { matchesLocationFilter(it.district, ashaDistrictFilter) }
    .filter { matchesLocationFilter(it.assignedVillage, ashaVillageFilter) }
    .sortedWith(compareByDescending<CareTeamMember> { it.uid in careTeamIds }.thenBy { it.name })
  val shareDoctorOptions = doctors.sortedWith(
    compareByDescending<CareTeamMember> { it.uid in careTeamIds }.thenBy { it.name }
  )
  val selectedDoctor = shareDoctorOptions.firstOrNull { it.uid == selectedDoctorUid }
  val selectedAsha = shareAshaOptions.firstOrNull { it.uid == selectedAshaUid }
  val recipientReady = when (recipientMode) {
    ShareRecipientMode.ASHA_WORKER -> selectedAsha != null
    ShareRecipientMode.BOTH -> selectedDoctor != null && selectedAsha != null
    ShareRecipientMode.DOCTOR -> selectedDoctor != null
  }
  val selectedCheckIns = checkInHistory.filter { it.id in selectedCheckInIds }
  val selectedRangeStart = selectedCheckIns.minOfOrNull { it.timestamp } ?: 0L
  val selectedRangeEnd = selectedCheckIns.maxOfOrNull { it.timestamp } ?: 0L

  val shareLocationNow = System.currentTimeMillis()
  val shareLocationReady = liveLocation.isRealGpsFix &&
    liveLocation.latitude.isFinite() && liveLocation.latitude in -90.0..90.0 &&
    liveLocation.longitude.isFinite() && liveLocation.longitude in -180.0..180.0 &&
    liveLocation.accuracyMeters.isFinite() && liveLocation.accuracyMeters >= 0f &&
    liveLocation.timestamp in 1..shareLocationNow &&
    shareLocationNow - liveLocation.timestamp <= 5 * 60 * 1000L

  val locationPermissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestMultiplePermissions()
  ) { permissions ->
    if (permissions.values.any { it } && PermissionManager.hasLocationPermission(context)) {
      onIncludeLocationChange(true)
      onShareErrorChange(null)
      LiveLocationManager.requestExactLocation(context)
    } else {
      onIncludeLocationChange(false)
      onShareErrorChange("Location permission was not granted. You can still share without location.")
    }
  }

  Dialog(
    onDismissRequest = onDismissRequest,
<<<<<<< HEAD
    properties = DialogProperties(
      usePlatformDefaultWidth = false,
      decorFitsSystemWindows = false
    )
=======
    properties = DialogProperties(usePlatformDefaultWidth = false)
>>>>>>> origin/main
  ) {
    Surface(
      shape = RoundedCornerShape(28.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 6.dp,
      modifier = Modifier
        .fillMaxWidth(0.95f)
        .widthIn(max = 640.dp)
        .fillMaxHeight(0.9f)
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 16.dp, bottom = 8.dp)
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.primaryContainer,
              modifier = Modifier.size(38.dp)
            ) {
              Icon(
                imageVector = Icons.Default.LocalHospital,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(9.dp)
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
              text = "Share report",
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 20.sp,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismissRequest, enabled = !isSharing) {
              Icon(Icons.Default.Close, contentDescription = "Close")
            }
          }
        }

        Column(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
<<<<<<< HEAD
            .imePadding()
=======
>>>>>>> origin/main
            .padding(horizontal = 20.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Text(
            text = "To",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
          )
          SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
          ) {
            SegmentedButton(
              selected = recipientMode == ShareRecipientMode.DOCTOR,
              onClick = { onRecipientModeChange(ShareRecipientMode.DOCTOR) },
              shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
              modifier = Modifier.heightIn(min = 48.dp),
              label = {
                Text(
                  "Doctor",
                  style = MaterialTheme.typography.labelMedium,
                  maxLines = 1,
                  softWrap = false,
                  overflow = TextOverflow.Ellipsis
                )
              }
            )
            SegmentedButton(
              selected = recipientMode == ShareRecipientMode.ASHA_WORKER,
              onClick = { onRecipientModeChange(ShareRecipientMode.ASHA_WORKER) },
              shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
              modifier = Modifier.heightIn(min = 48.dp),
              label = {
                Text(
                  "ASHA",
                  style = MaterialTheme.typography.labelMedium,
                  maxLines = 1,
                  softWrap = false,
                  overflow = TextOverflow.Ellipsis
                )
              }
            )
            SegmentedButton(
              selected = recipientMode == ShareRecipientMode.BOTH,
              onClick = { onRecipientModeChange(ShareRecipientMode.BOTH) },
              shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
              modifier = Modifier.heightIn(min = 48.dp),
              label = {
                Text(
                  "Both",
                  style = MaterialTheme.typography.labelMedium,
                  maxLines = 1,
                  softWrap = false,
                  overflow = TextOverflow.Ellipsis
                )
              }
            )
          }

          if (recipientMode != ShareRecipientMode.ASHA_WORKER) {
            if (shareDoctorOptions.isNotEmpty()) {
              ProviderDropdown(
                label = "Approved doctor",
                emptyLabel = "Choose a doctor",
                options = shareDoctorOptions,
                selectedUid = selectedDoctorUid,
                onSelectedUidChange = onSelectedDoctorUidChange,
                description = { doctor ->
                  listOf(doctor.name, doctor.specialty, doctor.facility)
                    .filter(String::isNotBlank).joinToString(" · ")
                }
              )
            } else {
              Text(
                text = "No doctor available yet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
              )
            }
          }

          if (recipientMode != ShareRecipientMode.DOCTOR) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              LocationFilterDropdown(
                label = "District",
                options = ashaDistrictOptions,
                selected = ashaDistrictFilter,
                onSelected = { value ->
                  ashaDistrictFilter = value
                  ashaVillageFilter = ALL_VILLAGES
                  onSelectedAshaUidChange("")
                },
                modifier = Modifier.weight(1f)
              )
              LocationFilterDropdown(
                label = "Village",
                options = ashaVillageOptions,
                selected = ashaVillageFilter,
                onSelected = { value ->
                  ashaVillageFilter = value
                  onSelectedAshaUidChange("")
                },
                modifier = Modifier.weight(1f)
              )
            }
            ProviderDropdown(
              label = "Approved ASHA worker",
              emptyLabel = "Choose an ASHA worker",
              options = shareAshaOptions,
              selectedUid = selectedAshaUid,
              onSelectedUidChange = onSelectedAshaUidChange,
              description = { asha ->
                listOf(asha.name, asha.assignedVillage, asha.district)
                  .filter(String::isNotBlank).joinToString(" · ")
              }
            )
            if (shareAshaOptions.isEmpty()) {
              FilterEmptyState(
                message = if (ashas.isEmpty()) {
                  "No ASHA worker available."
                } else {
                  "No ASHA worker matches these filters."
                },
                onClear = {
                  ashaDistrictFilter = ALL_DISTRICTS
                  ashaVillageFilter = ALL_VILLAGES
                  onSelectedAshaUidChange("")
                }
              )
            }
          }
          if (!recipientReady) {
            Text(
              text = "Add a doctor or ASHA worker first.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.error
            )
          }

          Text(
            text = "Check-ins",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
              onClick = {
                val cutoff = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
                onSelectedCheckInIdsChange(
                  checkInHistory.filter { it.timestamp >= cutoff }.mapTo(mutableSetOf(), DailyHealthLog::id)
                )
              },
              enabled = checkInHistory.isNotEmpty() && !isLoadingCheckIns,
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(10.dp)
            ) { Text("Last 7 days", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
            OutlinedButton(
              onClick = {
                val cutoff = System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000
                onSelectedCheckInIdsChange(
                  checkInHistory.filter { it.timestamp >= cutoff }.mapTo(mutableSetOf(), DailyHealthLog::id)
                )
              },
              enabled = checkInHistory.isNotEmpty() && !isLoadingCheckIns,
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(10.dp)
            ) { Text("Last 30 days", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
              onClick = { onSelectedCheckInIdsChange(checkInHistory.mapTo(mutableSetOf(), DailyHealthLog::id)) },
              enabled = checkInHistory.isNotEmpty() && !isLoadingCheckIns,
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(10.dp)
            ) { Text("Select all", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
            OutlinedButton(
              onClick = { onSelectedCheckInIdsChange(emptySet()) },
              enabled = selectedCheckInIds.isNotEmpty() && !isLoadingCheckIns,
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(10.dp)
            ) { Text("Clear", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
          }
          when {
            isLoadingCheckIns -> Text(
              text = "Loading check-ins...",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            checkInHistory.isEmpty() -> Text(
              text = "No check-ins yet.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.error
            )
            else -> {
              Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
              ) {
                Column(
                  modifier = Modifier.fillMaxWidth().padding(6.dp),
                  verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                  checkInHistory.forEach { log ->
                    ShareHistoryRow(
                      log = log,
                      selected = log.id in selectedCheckInIds,
                      onToggle = {
                        onSelectedCheckInIdsChange(
                          if (log.id in selectedCheckInIds) selectedCheckInIds - log.id else selectedCheckInIds + log.id
                        )
                      }
                    )
                  }
                }
              }
              Text(
                text = if (selectedCheckIns.isEmpty()) {
                  "Select at least one check-in."
                } else {
                  "${selectedCheckIns.size} selected · ${careTeamDateLabel(selectedRangeStart)} to ${careTeamDateLabel(selectedRangeEnd)}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (selectedCheckIns.isEmpty()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 2.dp)
              )
            }
          }
          checkInLoadError?.let { message ->
            Text(
              text = message,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          Text(
            text = "Voice note",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Button(
              onClick = {
                if (isRecordingShareVoice) {
                  onShareVoiceDurationSecChange(AudioNoteRecorder.stopRecording())
                  onRecordingShareVoiceChange(false)
                } else {
                  val file = File(context.cacheDir, "share_voice_${System.currentTimeMillis()}.m4a")
                  if (AudioNoteRecorder.startRecording(context, file)) {
                    onShareVoiceFileChange(file)
                    onShareVoiceDurationSecChange(0)
                    onRecordingShareVoiceChange(true)
                    onShareErrorChange(null)
                  } else {
                    onShareErrorChange("Microphone is unavailable. You can share without a voice note.")
                  }
                }
              },
              enabled = !isSharing
            ) {
              Text(if (isRecordingShareVoice) "Stop recording" else "Record voice note")
            }
            if (shareVoiceFile != null && !isRecordingShareVoice) {
              TextButton(onClick = { AudioNoteRecorder.play(shareVoiceFile) }) {
                Text("Play (${shareVoiceDurationSec}s)")
              }
              TextButton(onClick = {
                AudioNoteRecorder.stopPlaying()
                onShareVoiceFileChange(null)
                onShareVoiceDurationSecChange(0)
              }) {
                Text("Remove")
              }
            }
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
              checked = includeLocation,
              enabled = !isSharing,
              onCheckedChange = { checked ->
                onShareErrorChange(null)
                if (!checked) {
                  onIncludeLocationChange(false)
                } else if (PermissionManager.hasLocationPermission(context)) {
                  onIncludeLocationChange(true)
                  LiveLocationManager.requestExactLocation(context)
                } else {
                  locationPermissionLauncher.launch(
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                  )
                }
              }
            )
            Text(
              text = "Include location",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.weight(1f)
            )
          }
          Text(
            text = when {
              !includeLocation -> "Optional."
              shareLocationReady -> "Location ready."
              else -> "Waiting for GPS."
            },
            style = MaterialTheme.typography.bodySmall,
            color = if (includeLocation && !shareLocationReady) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
          )
          shareError?.let { message ->
            Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          TextButton(
            enabled = !isSharing,
            onClick = onDismissRequest,
            modifier = Modifier.weight(1f).height(48.dp),
            shape = RoundedCornerShape(12.dp)
          ) {
            Text("Cancel")
          }
          Button(
            enabled = recipientReady && selectedCheckIns.isNotEmpty() &&
              selectedRangeStart > 0L && selectedRangeEnd >= selectedRangeStart &&
              !isLoadingCheckIns && !isSharing && (!includeLocation || shareLocationReady),
            onClick = {
              val doctor = selectedDoctor
              val asha = selectedAsha
              scope.launch {
                onSharingChange(true)
                onShareErrorChange(null)
                try {
                  if (isRecordingShareVoice) {
                    onShareVoiceDurationSecChange(AudioNoteRecorder.stopRecording())
                    onRecordingShareVoiceChange(false)
                  }
                  if (includeLocation && !shareLocationReady) {
                    onShareErrorChange("GPS is not ready. Turn location off or wait.")
                    return@launch
                  }
                  HealthDataManager.sendCareTeamUpdate(
                    context = context,
                    doctorId = doctor?.uid.orEmpty(),
                    doctorName = doctor?.name.orEmpty(),
                    doctorSpecialty = doctor?.specialty.orEmpty(),
                    ashaId = asha?.uid.orEmpty(),
                    ashaName = asha?.name.orEmpty(),
                    latestNote = patientNotes.firstOrNull(),
                    sharedLatitude = liveLocation.latitude.takeIf { includeLocation },
                    sharedLongitude = liveLocation.longitude.takeIf { includeLocation },
                    sharedLocationAccuracyMeters = liveLocation.accuracyMeters.toDouble().takeIf { includeLocation },
                    sharedLocationAt = liveLocation.timestamp.takeIf { includeLocation },
                    checkIns = selectedCheckIns,
                    rangeStart = selectedRangeStart,
                    rangeEnd = selectedRangeEnd,
                    voiceFile = shareVoiceFile,
                    voiceDurationSec = shareVoiceDurationSec
                  )
                  onSent()
                } catch (error: Exception) {
                  onShareErrorChange(error.localizedMessage ?: "Could not share the health update. Try again.")
                } finally {
                  onSharingChange(false)
                }
              }
            },
            modifier = Modifier.weight(1f).height(48.dp),
            shape = RoundedCornerShape(12.dp)
          ) {
            if (isSharing) {
              CircularProgressIndicator(modifier = Modifier.height(18.dp), strokeWidth = 2.dp)
            } else {
              Text("Send")
            }
          }
        }
      }
    }
  }
}

@Composable
private fun FilterEmptyState(message: String, onClear: () -> Unit) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Text(text = message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
    TextButton(onClick = onClear) {
      Text("Clear filters", fontWeight = FontWeight.SemiBold)
    }
  }
}

@Composable
internal fun LocationFilterDropdown(
  label: String,
  options: List<String>,
  selected: String,
  onSelected: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  var expanded by remember { mutableStateOf(false) }
  Box(modifier = modifier.fillMaxWidth()) {
    OutlinedTextField(
      value = selected,
      onValueChange = {},
      readOnly = true,
      shape = RoundedCornerShape(14.dp),
      label = { Text(label) },
      trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = "Show $label options") },
      textStyle = MaterialTheme.typography.bodySmall,
      modifier = Modifier.fillMaxWidth().clickable { expanded = true }
    )
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
      options.forEach { option ->
        DropdownMenuItem(
          text = { Text(option, style = MaterialTheme.typography.bodySmall) },
          onClick = {
            onSelected(option)
            expanded = false
          }
        )
      }
    }
  }
}

@Composable
private fun ProviderDropdown(
  label: String,
  emptyLabel: String,
  options: List<CareTeamMember>,
  selectedUid: String,
  onSelectedUidChange: (String) -> Unit,
  description: (CareTeamMember) -> String
) {
  var expanded by remember { mutableStateOf(false) }
  val selected = options.firstOrNull { it.uid == selectedUid }
  Box(modifier = Modifier.fillMaxWidth()) {
    OutlinedTextField(
      value = selected?.name ?: emptyLabel,
      onValueChange = {},
      readOnly = true,
      enabled = options.isNotEmpty(),
      shape = RoundedCornerShape(14.dp),
      label = { Text(label) },
      trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = "Show $label options") },
      textStyle = MaterialTheme.typography.bodySmall,
      modifier = Modifier
        .fillMaxWidth()
        .clickable(enabled = options.isNotEmpty()) { expanded = true }
        .semantics {
          contentDescription = "Select $label"
          role = Role.DropdownList
          stateDescription = if (expanded) "Expanded" else "Collapsed"
        }
    )
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
      options.forEach { provider ->
        DropdownMenuItem(
          text = {
            Text(
              text = description(provider),
              style = MaterialTheme.typography.bodySmall,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          },
          onClick = {
            onSelectedUidChange(provider.uid)
            expanded = false
          }
        )
      }
    }
  }
}

@Composable
private fun ShareHistoryRow(
  log: DailyHealthLog,
  selected: Boolean,
  onToggle: () -> Unit
) {
  val bp = if (log.systolic > 0 && log.diastolic > 0) {
    "BP ${log.systolic}/${log.diastolic}"
  } else {
    log.vitalsSnapshot.takeIf(String::isNotBlank)
  }
  val symptoms = log.primarySymptoms
    .map { if (it == "blood_pressure_stroke_check") "BP & stroke check" else it }
    .take(3)
    .joinToString(", ")
  Surface(
    modifier = Modifier.fillMaxWidth().clickable(onClick = onToggle),
    shape = RoundedCornerShape(10.dp),
    color = if (selected) {
      MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    } else {
      MaterialTheme.colorScheme.surface
    },
    border = BorderStroke(
      1.dp,
      if (selected) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.32f)
      } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
      }
    )
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 7.dp),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Checkbox(checked = selected, onCheckedChange = { onToggle() })
      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = careTeamDateTimeLabel(log.timestamp),
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.5.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = log.overallFeeling.ifBlank { "Feeling not recorded" },
            fontSize = 10.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Text(
          text = listOfNotNull(bp, symptoms.ifBlank { log.bodyRegion }).joinToString(" · "),
          fontSize = 10.5.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(top = 1.dp)
        )
        if (log.patientNotes.isNotBlank()) {
          Text(
            text = "“${log.patientNotes}”",
            fontSize = 10.5.sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 1.dp)
          )
        }
      }
    }
  }
}

private fun careTeamDateLabel(timestamp: Long): String {
  if (timestamp <= 0L) return "Choose date"
  return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(timestamp))
}

private fun careTeamDateTimeLabel(timestamp: Long): String {
  if (timestamp <= 0L) return "No date"
  return SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(timestamp))
}

private fun normalizedLocationLabel(value: String): String =
  value.trim().lowercase(Locale.getDefault()).replace(Regex("[^\\p{L}\\p{N}]+"), " ").trim()

private fun matchesLocationFilter(value: String, filter: String): Boolean = when (filter) {
  ALL_DISTRICTS, ALL_VILLAGES -> true
  NOT_LISTED_DISTRICT, NOT_LISTED_VILLAGE -> value.isBlank() || value.equals("Not listed", ignoreCase = true)
  else -> normalizedLocationLabel(value) == normalizedLocationLabel(filter)
}
