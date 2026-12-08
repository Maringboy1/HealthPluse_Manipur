package com.example.hackathon.ui.patient
import com.example.hackathon.ui.theme.LocalHealthColors

import com.example.hackathon.ui.shared.ModernScreenHeader

import android.Manifest
import android.app.DatePickerDialog
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hackathon.data.HealthDataManager
import com.example.hackathon.data.firebase.FirebaseHealthRepository
import com.example.hackathon.data.model.CareTeamMember
import com.example.hackathon.data.model.DailyHealthLog
import com.example.hackathon.data.model.PatientNote
import com.example.hackathon.data.permission.PermissionManager
import com.example.hackathon.data.voice.AudioNoteRecorder
import com.example.hackathon.ui.admin.ApprovalProfilePhoto
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.launch

private enum class CheckInRangeMode {
  LAST_7,
  LAST_20,
  LAST_30,
  CUSTOM,
  MANUAL
}

private const val SHARE_DAY_MS = 24L * 60L * 60L * 1000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareDailyCheckInScreen(
  onBackClick: () -> Unit,
  onShared: () -> Unit = onBackClick
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val repository = remember { FirebaseHealthRepository() }
  val profile by HealthDataManager.patientProfile.collectAsState()

  var step by remember { mutableIntStateOf(0) }
  var refreshToken by remember { mutableIntStateOf(0) }
  var selectedRole by remember { mutableStateOf("DOCTOR") }
  var searchQuery by remember { mutableStateOf("") }
  var doctors by remember { mutableStateOf<List<CareTeamMember>>(emptyList()) }
  var ashas by remember { mutableStateOf<List<CareTeamMember>>(emptyList()) }
  var careTeam by remember { mutableStateOf<List<CareTeamMember>>(emptyList()) }
  var selectedDoctor by remember { mutableStateOf<CareTeamMember?>(null) }
  var selectedAsha by remember { mutableStateOf<CareTeamMember?>(null) }
  var isLoadingProviders by remember { mutableStateOf(true) }
  var providerError by remember { mutableStateOf<String?>(null) }

  var checkInHistory by remember { mutableStateOf<List<DailyHealthLog>>(emptyList()) }
  var selectedCheckInIds by remember { mutableStateOf<Set<String>>(emptySet()) }
  var rangeMode by remember { mutableStateOf(CheckInRangeMode.LAST_7) }
  var customStart by remember { mutableLongStateOf(System.currentTimeMillis() - 30L * SHARE_DAY_MS) }
  var customEnd by remember { mutableLongStateOf(System.currentTimeMillis()) }
  var isLoadingCheckIns by remember { mutableStateOf(true) }
  var checkInError by remember { mutableStateOf<String?>(null) }

  var addTextNote by remember { mutableStateOf(false) }
  var textNote by remember { mutableStateOf("") }
  var addVoiceNote by remember { mutableStateOf(false) }
  var voiceFile by remember { mutableStateOf<File?>(null) }
  var voiceDurationSec by remember { mutableIntStateOf(0) }
  var isRecordingVoice by remember { mutableStateOf(false) }
  var isSharing by remember { mutableStateOf(false) }
  var shareError by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(profile.uid, refreshToken) {
    isLoadingProviders = true
    isLoadingCheckIns = true
    providerError = null
    checkInError = null

    if (profile.uid.isBlank()) {
      providerError = "Sign in with a patient account to share a check-in."
      checkInError = providerError
      isLoadingProviders = false
      isLoadingCheckIns = false
      return@LaunchedEffect
    }

    val doctorResult = repository.fetchApprovedDoctors()
    val ashaResult = repository.fetchApprovedAshas()
    val teamResult = repository.fetchPatientCareTeam(profile.uid)
    doctors = doctorResult.getOrDefault(emptyList()).sortedBy(CareTeamMember::name)
    ashas = ashaResult.getOrDefault(emptyList()).sortedBy(CareTeamMember::name)
    careTeam = teamResult.getOrDefault(emptyList())
    providerError = listOfNotNull(
      doctorResult.exceptionOrNull()?.let { "Could not load doctors." },
      ashaResult.exceptionOrNull()?.let { "Could not load ASHA workers." },
      teamResult.exceptionOrNull()?.let { "Could not load your care team." }
    ).firstOrNull()
    isLoadingProviders = false

    val historyResult = repository.fetchDailyCheckInHistory()
    val remoteLogs = historyResult.getOrDefault(emptyList())
    val remoteIds = remoteLogs.mapTo(mutableSetOf(), DailyHealthLog::id)
    val localPending = HealthDataManager.dailyLogs.value.filter { log ->
      log.id !in remoteIds && log.timestamp > 0L &&
        (log.patientId.isBlank() || log.patientId == profile.uid)
    }
    checkInHistory = (remoteLogs + localPending)
      .distinctBy { it.id }
      .sortedByDescending { it.timestamp }
    checkInError = historyResult.exceptionOrNull()?.let {
      "Could not load backend history. On-device check-ins are shown."
    }
    if (selectedCheckInIds.isEmpty()) {
      val cutoff = System.currentTimeMillis() - 7L * SHARE_DAY_MS
      selectedCheckInIds = checkInHistory.filter { it.timestamp >= cutoff }
        .mapTo(mutableSetOf(), DailyHealthLog::id)
    }
    isLoadingCheckIns = false
  }

  DisposableEffect(Unit) {
    onDispose {
      if (AudioNoteRecorder.isRecording()) AudioNoteRecorder.stopRecording()
      AudioNoteRecorder.stopPlaying()
    }
  }

  fun stopVoiceIfRecording() {
    if (isRecordingVoice) {
      voiceDurationSec = AudioNoteRecorder.stopRecording()
      isRecordingVoice = false
    }
  }

  fun startRecorder() {
    val file = File(context.cacheDir, "share_checkin_voice_${System.currentTimeMillis()}.m4a")
    if (AudioNoteRecorder.startRecording(context, file)) {
      voiceFile = file
      voiceDurationSec = 0
      isRecordingVoice = true
      shareError = null
    } else {
      shareError = "Microphone is unavailable. You can continue without a voice note."
    }
  }

  val audioPermissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) { granted ->
    if (granted) {
      startRecorder()
    } else {
      shareError = "Microphone permission is needed to add a voice note."
    }
  }

  fun beginVoiceRecording() {
    if (PermissionManager.hasAudioPermission(context)) {
      startRecorder()
    } else {
      audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }
  }

  val teamIds = careTeam.mapTo(mutableSetOf(), CareTeamMember::uid)
  val currentProviders = if (selectedRole == "DOCTOR") doctors else ashas
  val query = searchQuery.trim()
  val filteredProviders = currentProviders
    .filter { member ->
      query.isBlank() || listOf(member.name, member.email, member.specialty, member.facility, member.district, member.assignedVillage)
        .any { it.contains(query, ignoreCase = true) }
    }
    .sortedWith(compareByDescending<CareTeamMember> { it.uid in teamIds }.thenBy { it.name })
  val teamProviders = filteredProviders.filter { it.uid in teamIds }
  val otherProviders = filteredProviders.filter { it.uid !in teamIds }
  val selectedCheckIns = checkInHistory
    .filter { it.id in selectedCheckInIds }
    .sortedByDescending { it.timestamp }
  val visibleCheckIns = if (rangeMode == CheckInRangeMode.CUSTOM) {
    checkInHistory.filter { it.timestamp in customStart..customEnd }
  } else {
    checkInHistory
  }
  val selectedRangeStart = selectedCheckIns.minOfOrNull { it.timestamp } ?: 0L
  val selectedRangeEnd = selectedCheckIns.maxOfOrNull { it.timestamp } ?: 0L
  val recipientSummary = buildList {
    selectedDoctor?.let { add("Dr. ${it.name}") }
    selectedAsha?.let { add("ASHA ${it.name}") }
  }.joinToString(" and ")
  val noteSummary = buildList {
    if (addTextNote && textNote.isNotBlank()) add("Text note")
    if (addVoiceNote && voiceFile != null) add("Voice note (${voiceDurationSec}s)")
  }.ifEmpty { listOf("No note") }.joinToString(" + ")

  fun toggleRecipient(member: CareTeamMember) {
    if (selectedRole == "DOCTOR") {
      selectedDoctor = if (selectedDoctor?.uid == member.uid) null else member
    } else {
      selectedAsha = if (selectedAsha?.uid == member.uid) null else member
    }
  }

  fun applyRange(mode: CheckInRangeMode) {
    rangeMode = mode
    val now = System.currentTimeMillis()
    when (mode) {
      CheckInRangeMode.LAST_7,
      CheckInRangeMode.LAST_20,
      CheckInRangeMode.LAST_30 -> {
        val days = when (mode) {
          CheckInRangeMode.LAST_7 -> 7L
          CheckInRangeMode.LAST_20 -> 20L
          else -> 30L
        }
        val cutoff = now - days * SHARE_DAY_MS
        customStart = cutoff
        customEnd = now
        selectedCheckInIds = checkInHistory
          .filter { it.timestamp in cutoff..now }
          .mapTo(mutableSetOf(), DailyHealthLog::id)
      }
      CheckInRangeMode.CUSTOM -> {
        selectedCheckInIds = checkInHistory.filter { it.timestamp in customStart..customEnd }
          .mapTo(mutableSetOf(), DailyHealthLog::id)
      }
      CheckInRangeMode.MANUAL -> Unit
    }
  }

  fun updateCustomStart(millis: Long) {
    customStart = millis
    if (customEnd < millis) customEnd = millis
    rangeMode = CheckInRangeMode.CUSTOM
    selectedCheckInIds = checkInHistory.filter { it.timestamp in customStart..customEnd }
      .mapTo(mutableSetOf(), DailyHealthLog::id)
  }

  fun updateCustomEnd(millis: Long) {
    customEnd = millis
    if (customStart > millis) customStart = millis
    rangeMode = CheckInRangeMode.CUSTOM
    selectedCheckInIds = checkInHistory.filter { it.timestamp in customStart..customEnd }
      .mapTo(mutableSetOf(), DailyHealthLog::id)
  }

  val canContinue = when (step) {
    0 -> selectedDoctor != null || selectedAsha != null
    1 -> selectedCheckIns.isNotEmpty() && selectedRangeStart > 0L
    2 -> true
    else -> false
  }

  suspend fun submitShare(includeVoice: Boolean): Boolean {
    val note = if (addTextNote && textNote.isNotBlank()) {
      PatientNote(
        id = "NOTE-${UUID.randomUUID()}",
        patientId = profile.uid,
        typedText = textNote.trim()
      )
    } else {
      null
    }
    val sharedCase = HealthDataManager.sendCareTeamUpdate(
      context = context,
      doctorId = selectedDoctor?.uid.orEmpty(),
      doctorName = selectedDoctor?.name.orEmpty(),
      doctorSpecialty = selectedDoctor?.specialty.orEmpty(),
      ashaId = selectedAsha?.uid.orEmpty(),
      ashaName = selectedAsha?.name.orEmpty(),
      latestNote = note,
      checkIns = selectedCheckIns,
      rangeStart = selectedRangeStart,
      rangeEnd = selectedRangeEnd,
      voiceFile = if (includeVoice) voiceFile else null,
      voiceDurationSec = if (includeVoice) voiceDurationSec else 0
    )
    return includeVoice && sharedCase.voiceNoteUrl.isBlank()
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      ModernScreenHeader(
        title = "Share check-in",
        subtitle = "Send check-in details to your care team",
        onBack = onBackClick
      )

      Column(
        modifier = Modifier
          .fillMaxSize()
          .navigationBarsPadding()
          .imePadding()
      ) {
        AnimatedContent(
          targetState = step,
          modifier = Modifier.weight(1f),
          transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(120)) },
          label = "shareStep"
        ) { currentStep ->
          Column(modifier = Modifier.fillMaxSize()) {
            when (currentStep) {
        0 -> {
          StepHeading(
            title = "Who should receive this?",
            supporting = "Pick a doctor or ASHA worker from your care team."
          )
          if (selectedDoctor != null || selectedAsha != null) {
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp)
            ) {
              selectedDoctor?.let { doctor ->
                FilterChip(
                  selected = true,
                  onClick = { selectedDoctor = null },
                  label = { Text("Dr. ${doctor.name}") },
                  leadingIcon = { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
              }
              selectedAsha?.let { asha ->
                FilterChip(
                  selected = true,
                  onClick = { selectedAsha = null },
                  label = { Text("ASHA ${asha.name}") },
                  leadingIcon = { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
              }
            }
          }
          SingleChoiceSegmentedButtonRow(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp, vertical = 8.dp)
          ) {
            val roleColors = SegmentedButtonDefaults.colors(
              activeContainerColor = MaterialTheme.colorScheme.primary,
              activeContentColor = MaterialTheme.colorScheme.onPrimary,
              activeBorderColor = MaterialTheme.colorScheme.primary,
              inactiveContainerColor = MaterialTheme.colorScheme.surface,
              inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
              inactiveBorderColor = MaterialTheme.colorScheme.outlineVariant
            )
            SegmentedButton(
              selected = selectedRole == "DOCTOR",
              onClick = { selectedRole = "DOCTOR" },
              shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
              colors = roleColors,
              icon = { Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(18.dp)) }
            ) {
              Text("Doctors", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
            }
            SegmentedButton(
              selected = selectedRole == "ASHA_WORKER",
              onClick = { selectedRole = "ASHA_WORKER" },
              shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
              colors = roleColors,
              icon = { Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(18.dp)) }
            ) {
              Text("ASHA workers", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
            }
          }
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp, vertical = 6.dp),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            textStyle = MaterialTheme.typography.bodyMedium.copy(
              fontFamily = ModernDisplayFontFamily,
              fontSize = 13.sp
            ),
            placeholder = {
              Text(
                text = "Search name or place",
                fontFamily = ModernDisplayFontFamily,
                fontSize = 12.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            },
            leadingIcon = {
              Icon(
                Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
              )
            },
            trailingIcon = {
              if (query.isNotBlank()) {
                IconButton(onClick = { searchQuery = "" }) {
                  Icon(
                    Icons.Default.Close,
                    contentDescription = "Clear search",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                  )
                }
              }
            },
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = MaterialTheme.colorScheme.surface,
              unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
              focusedTextColor = MaterialTheme.colorScheme.onSurface,
              unfocusedTextColor = MaterialTheme.colorScheme.onSurface
            )
          )
          providerError?.let { StepMessage(text = it, isError = true, onRetry = { refreshToken += 1 }) }
          if (isLoadingProviders) {
            BoxStepLoading(Modifier.weight(1f))
          } else {
            LazyColumn(
              modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 20.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              if (teamProviders.isNotEmpty()) {
                item {
                  Text(
                    text = "On your team",
                    fontFamily = ModernDisplayFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = LocalHealthColors.current.success,
                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                  )
                }
                items(teamProviders, key = { "team-${it.uid}" }) { member ->
                  RecipientRow(
                    member = member,
                    role = selectedRole,
                    selected = if (selectedRole == "DOCTOR") selectedDoctor?.uid == member.uid else selectedAsha?.uid == member.uid,
                    onToggle = { toggleRecipient(member) }
                  )
                }
              }
              if (otherProviders.isNotEmpty()) {
                item {
                  Text(
                    text = if (teamProviders.isEmpty()) "Approved providers" else "Other approved providers",
                    fontFamily = ModernDisplayFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
                  )
                }
                items(otherProviders, key = { "all-${it.uid}" }) { member ->
                  RecipientRow(
                    member = member,
                    role = selectedRole,
                    selected = if (selectedRole == "DOCTOR") selectedDoctor?.uid == member.uid else selectedAsha?.uid == member.uid,
                    onToggle = { toggleRecipient(member) }
                  )
                }
              }
              if (filteredProviders.isEmpty()) {
                item {
                  StepMessage(
                    text = if (query.isBlank()) "No approved providers are listed yet." else "No providers match “$query”.",
                    isError = false,
                    onRetry = null
                  )
                }
              }
            }
          }
        }
        1 -> {
          StepHeading(
            title = "Choose the check-ins",
            supporting = "Select the visits you want to share and the time range."
          )
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
              RangeButton("Last 7 days", rangeMode == CheckInRangeMode.LAST_7, Modifier.weight(1f)) {
                applyRange(CheckInRangeMode.LAST_7)
              }
              RangeButton("Last 30 days", rangeMode == CheckInRangeMode.LAST_30, Modifier.weight(1f)) {
                applyRange(CheckInRangeMode.LAST_30)
              }
              RangeButton("Custom range", rangeMode == CheckInRangeMode.CUSTOM, Modifier.weight(1f)) {
                applyRange(CheckInRangeMode.CUSTOM)
              }
            }
            if (rangeMode == CheckInRangeMode.CUSTOM) {
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                  onClick = {
                    showShareDatePicker(context, customStart, endOfDay = false) { updateCustomStart(it) }
                  },
                  modifier = Modifier.weight(1f),
                  shape = RoundedCornerShape(12.dp)
                ) { Text("From: ${formatShareDate(customStart)}", fontSize = 11.sp, maxLines = 1) }
                OutlinedButton(
                  onClick = {
                    showShareDatePicker(context, customEnd, endOfDay = true) { updateCustomEnd(it) }
                  },
                  modifier = Modifier.weight(1f),
                  shape = RoundedCornerShape(12.dp)
                ) { Text("To: ${formatShareDate(customEnd)}", fontSize = 11.sp, maxLines = 1) }
              }
            }
            Text(
              text = when {
                isLoadingCheckIns -> "Loading check-ins..."
                selectedCheckIns.isEmpty() -> "Select at least one check-in."
                else -> "${selectedCheckIns.size} selected · ${formatShareDate(selectedRangeStart)} to ${formatShareDate(selectedRangeEnd)}"
              },
              fontFamily = ModernDisplayFontFamily,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = if (selectedCheckIns.isEmpty()) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
            checkInError?.let { StepMessage(text = it, isError = false, onRetry = { refreshToken += 1 }) }
          }
          if (isLoadingCheckIns) {
            BoxStepLoading(Modifier.weight(1f))
          } else {
            LazyColumn(
              modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 20.dp, vertical = 6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              items(visibleCheckIns, key = { it.id }) { log ->
                ShareCheckInRow(
                  log = log,
                  selected = log.id in selectedCheckInIds,
                  onToggle = {
                    rangeMode = CheckInRangeMode.MANUAL
                    selectedCheckInIds = if (log.id in selectedCheckInIds) {
                      selectedCheckInIds - log.id
                    } else {
                      selectedCheckInIds + log.id
                    }
                  }
                )
              }
              if (visibleCheckIns.isEmpty()) {
                item {
                  StepMessage(
                    text = if (rangeMode == CheckInRangeMode.CUSTOM) {
                      "No check-ins in this date range."
                    } else {
                      "No check-ins recorded yet."
                    },
                    isError = false,
                    onRetry = null
                  )
                }
              }
            }
          }
        }
        2 -> {
          StepHeading(
            title = "Add a note",
            supporting = "Add context that helps your care team understand your day."
          )
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .weight(1f)
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
              tonalElevation = 2.dp
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable {
                  addTextNote = !addTextNote
                  if (!addTextNote) textNote = ""
                }) {
                  Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                      Icon(Icons.Default.Description, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(20.dp))
                    }
                  }
                  Spacer(modifier = Modifier.size(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text("Text note", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold)
                    Text(
                      text = "Write anything your care team should know.",
                      fontSize = 12.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                  Switch(checked = addTextNote, onCheckedChange = { addTextNote = it; if (!it) textNote = "" })
                }
                if (addTextNote) {
                  OutlinedTextField(
                    value = textNote,
                    onValueChange = { textNote = it },
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    shape = RoundedCornerShape(18.dp),
                    label = { Text("Your note") },
                    placeholder = { Text("For example: BP was high after work today.") },
                    maxLines = 6
                  )
                }
              }
            }
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
              tonalElevation = 2.dp
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable {
                  if (addVoiceNote) {
                    stopVoiceIfRecording()
                    AudioNoteRecorder.stopPlaying()
                    voiceFile = null
                    voiceDurationSec = 0
                    addVoiceNote = false
                  } else {
                    addVoiceNote = true
                  }
                }) {
                  Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                    Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                      Icon(Icons.Default.Mic, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(20.dp))
                    }
                  }
                  Spacer(modifier = Modifier.size(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text("Voice note", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold)
                    Text(
                      text = "Record up to 60 seconds.",
                      fontSize = 12.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                  }
                  Switch(checked = addVoiceNote, onCheckedChange = {
                    if (it) addVoiceNote = true else {
                      stopVoiceIfRecording()
                      AudioNoteRecorder.stopPlaying()
                      voiceFile = null
                      voiceDurationSec = 0
                      addVoiceNote = false
                    }
                  })
                }
                if (addVoiceNote) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                  ) {
                    Button(
                      onClick = {
                        if (isRecordingVoice) {
                          stopVoiceIfRecording()
                        } else {
                          beginVoiceRecording()
                        }
                      },
                      shape = RoundedCornerShape(12.dp)
                    ) {
                      Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                      )
                      Spacer(modifier = Modifier.size(6.dp))
                      Text(if (isRecordingVoice) "Stop recording" else "Record voice note")
                    }
                    if (voiceFile != null && !isRecordingVoice) {
                      TextButton(onClick = { AudioNoteRecorder.play(voiceFile!!) }) {
                        Text("Play (${voiceDurationSec}s)")
                      }
                      TextButton(onClick = {
                        AudioNoteRecorder.stopPlaying()
                        voiceFile = null
                        voiceDurationSec = 0
                      }) { Text("Remove") }
                    }
                  }
                  if (isRecordingVoice) {
                    Text(
                      text = "Recording... tap stop when you are done.",
                      fontSize = 12.sp,
                      color = MaterialTheme.colorScheme.error
                    )
                  }
                }
              }
            }
            shareError?.let { StepMessage(text = it, isError = true, onRetry = null) }
          }
        }
        else -> {
          StepHeading(
            title = "Confirm sharing details",
            supporting = "Review what will be shared before you send."
          )
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .weight(1f)
              .verticalScroll(rememberScrollState())
              .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Surface(
              shape = RoundedCornerShape(20.dp),
              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
              tonalElevation = 1.dp
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    Box(Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                      Icon(
                        Icons.Default.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(18.dp)
                      )
                    }
                  }
                  Spacer(Modifier.size(10.dp))
                  Text(
                    text = "Share summary",
                    fontFamily = ModernDisplayFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                SummaryLine("Recipients", recipientSummary)
                SummaryLine("Check-ins", "${selectedCheckIns.size} selected")
                SummaryLine(
                  "Date range",
                  "${formatShareDate(selectedRangeStart)} to ${formatShareDate(selectedRangeEnd)}"
                )
                SummaryLine("Notes", noteSummary)
              }
            }
            Text(
              text = "Included check-ins",
              fontFamily = ModernDisplayFontFamily,
              fontSize = 15.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(top = 2.dp)
            )
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
              Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                selectedCheckIns.forEach { log ->
                  ShareCheckInRow(log = log, selected = true, onToggle = {}, readOnly = true)
                }
              }
            }
            shareError?.let { StepMessage(text = it, isError = true, onRetry = null) }
          }
        }
      }
          }
        }

      HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
      )

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedButton(
          onClick = {
            if (step == 0) onBackClick() else step -= 1
          },
          enabled = !isSharing,
          modifier = Modifier
            .weight(1f)
            .height(52.dp),
          shape = RoundedCornerShape(16.dp)
        ) {
          Text(
            if (step == 3) "Cancel" else "Back",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.SemiBold
          )
        }
        Button(
          onClick = {
            when (step) {
              0, 1, 2 -> step += 1
              else -> {
                scope.launch {
                  isSharing = true
                  shareError = null
                  try {
                    stopVoiceIfRecording()
                    val voiceUploadFailed = if (addVoiceNote && voiceFile != null) {
                      submitShare(includeVoice = true)
                    } else {
                      submitShare(includeVoice = false)
                      false
                    }
                    val baseMessage = "Details saved on this phone. Will send when connected."
                    Toast.makeText(
                      context,
                      if (voiceUploadFailed) {
                        "$baseMessage Voice note could not be uploaded, so it was not included."
                      } else {
                        baseMessage
                      },
                      Toast.LENGTH_LONG
                    ).show()
                    onShared()
                  } catch (error: Exception) {
                    shareError = error.localizedMessage ?: "Could not share the check-in details. Try again."
                  } finally {
                    isSharing = false
                  }
                }
              }
            }
          },
          enabled = if (step == 3) {
            !isSharing && selectedCheckIns.isNotEmpty() && (selectedDoctor != null || selectedAsha != null)
          } else {
            canContinue
          },
          modifier = Modifier
            .weight(1.4f)
            .height(52.dp),
          shape = RoundedCornerShape(16.dp)
        ) {
          if (isSharing) {
            CircularProgressIndicator(
              modifier = Modifier.size(20.dp),
              strokeWidth = 2.dp,
              color = MaterialTheme.colorScheme.onPrimary
            )
          } else {
            Text(
              text = when (step) {
                0, 1 -> "Continue"
                2 -> "Review details"
                else -> "Confirm and share"
              },
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
        }
      }
    }
  }
}

@Composable
private fun StepHeading(title: String, supporting: String? = null) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 20.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp)
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer
      ) {
        Box(Modifier.size(34.dp), contentAlignment = Alignment.Center) {
          Icon(
            Icons.Default.Description,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(18.dp)
          )
        }
      }
      Spacer(Modifier.size(10.dp))
      Text(
        text = title,
        fontFamily = ModernDisplayFontFamily,
        fontSize = 19.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f)
      )
    }
    if (!supporting.isNullOrBlank()) {
      Text(
        text = supporting,
        fontFamily = ModernDisplayFontFamily,
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 44.dp)
      )
    }
  }
}

@Composable
private fun StepMessage(text: String, isError: Boolean, onRetry: (() -> Unit)?) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = if (isError) {
      MaterialTheme.colorScheme.errorContainer
    } else {
      MaterialTheme.colorScheme.primaryContainer
    },
    modifier = Modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Icon(
        imageVector = if (isError) Icons.Default.Info else Icons.Default.Info,
        contentDescription = null,
        tint = if (isError) {
          MaterialTheme.colorScheme.onErrorContainer
        } else {
          MaterialTheme.colorScheme.onPrimaryContainer
        },
        modifier = Modifier.size(18.dp)
      )
      Text(
        text = text,
        fontFamily = ModernDisplayFontFamily,
        fontSize = 12.sp,
        color = if (isError) {
          MaterialTheme.colorScheme.onErrorContainer
        } else {
          MaterialTheme.colorScheme.onPrimaryContainer
        },
        modifier = Modifier.weight(1f)
      )
      if (onRetry != null) {
        TextButton(onClick = onRetry) { Text("Retry") }
      }
    }
  }
}

@Composable
private fun BoxStepLoading(modifier: Modifier = Modifier) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
    Spacer(modifier = Modifier.size(10.dp))
    Text(
      text = "Loading...",
      fontFamily = ModernDisplayFontFamily,
      fontSize = 12.sp,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
  }
}

@Composable
private fun RangeButton(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
  Surface(
    onClick = onClick,
    modifier = modifier.height(38.dp),
    shape = RoundedCornerShape(12.dp),
    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
    border = BorderStroke(
      1.dp,
      if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    )
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = text,
        fontFamily = ModernDisplayFontFamily,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        maxLines = 1
      )
    }
  }
}

@Composable
private fun RecipientRow(
  member: CareTeamMember,
  role: String,
  selected: Boolean,
  onToggle: () -> Unit
) {
  val displayName = if (role == "DOCTOR" && !member.name.startsWith("Dr.", ignoreCase = true)) {
    "Dr. ${member.name}"
  } else {
    member.name.ifBlank { "Provider no longer listed" }
  }
  val details = if (role == "DOCTOR") {
    listOf(member.specialty, member.facility, member.district)
      .filter { it.isNotBlank() }
      .joinToString(" · ")
      .ifBlank { member.email }
  } else {
    listOf(member.assignedVillage, member.district)
      .filter { it.isNotBlank() }
      .joinToString(" · ")
      .ifBlank { member.email }
  }
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (selected) {
      MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
    } else {
      MaterialTheme.colorScheme.surface
    },
    border = BorderStroke(
      1.dp,
      if (selected) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
      } else {
        MaterialTheme.colorScheme.outlineVariant
      }
    ),
    tonalElevation = if (selected) 0.dp else 1.dp,
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onToggle)
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      ApprovalProfilePhoto(
        photoDocumentId = member.photoDocumentId,
        fallbackIcon = Icons.Default.Person,
        size = 42.dp
      )
      Spacer(Modifier.size(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = displayName,
          fontFamily = ModernDisplayFontFamily,
          fontSize = 13.5.sp,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        if (details.isNotBlank()) {
          Text(
            text = details,
            fontFamily = ModernDisplayFontFamily,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
      Spacer(Modifier.size(10.dp))
      SelectionIndicator(selected = selected)
    }
  }
}

@Composable
private fun SelectionIndicator(selected: Boolean, size: Int = 24) {
  Box(
    modifier = Modifier
      .size(size.dp)
      .clip(CircleShape)
      .background(
        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
      )
      .then(
        if (selected) {
          Modifier
        } else {
          Modifier.border(2.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
        }
      ),
    contentAlignment = Alignment.Center
  ) {
    if (selected) {
      Icon(
        Icons.Default.Check,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onPrimary,
        modifier = Modifier.size((size * 0.58f).dp)
      )
    }
  }
}

@Composable
private fun ShareCheckInRow(
  log: DailyHealthLog,
  selected: Boolean,
  onToggle: () -> Unit,
  readOnly: Boolean = false
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = if (selected) {
      MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
    } else {
      MaterialTheme.colorScheme.surface
    },
    border = BorderStroke(
      1.dp,
      if (selected) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
      } else {
        MaterialTheme.colorScheme.outlineVariant
      }
    ),
    tonalElevation = if (selected) 0.dp else 1.dp,
    modifier = if (readOnly) {
      Modifier.fillMaxWidth()
    } else {
      Modifier.fillMaxWidth().clickable(onClick = onToggle)
    }
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.secondaryContainer
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = SimpleDateFormat("dd", Locale.getDefault()).format(Date(log.timestamp)),
            fontFamily = ModernDisplayFontFamily,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSecondaryContainer
          )
          Text(
            text = SimpleDateFormat("MMM", Locale.getDefault()).format(Date(log.timestamp)),
            fontFamily = ModernDisplayFontFamily,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
          )
        }
      }
      Spacer(Modifier.size(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = log.overallFeeling.ifBlank { "Daily check-in" },
          fontFamily = ModernDisplayFontFamily,
          fontSize = 12.5.sp,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = buildList {
            if (log.vitalsSnapshot.isNotBlank()) add(log.vitalsSnapshot)
            if (log.bodyRegion.isNotBlank()) add(log.bodyRegion)
            if (log.primarySymptoms.isNotEmpty()) add(log.primarySymptoms.joinToString(", "))
            if (log.audioNoteUrl.isNotBlank() || log.audioDurationSec > 0) add("Voice note")
          }.joinToString(" · ").ifBlank { "Daily check-in" },
          fontFamily = ModernDisplayFontFamily,
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
      }
      Spacer(Modifier.size(10.dp))
      SelectionIndicator(selected = selected, size = 22)
    }
  }
}

@Composable
private fun SummaryLine(label: String, value: String) {
  Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
    Text(
      text = label,
      fontFamily = ModernDisplayFontFamily,
      fontSize = 12.sp,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.weight(0.32f)
    )
    Text(
      text = value.ifBlank { "Not selected" },
      fontFamily = ModernDisplayFontFamily,
      fontSize = 12.5.sp,
      fontWeight = FontWeight.Medium,
      modifier = Modifier.weight(0.68f)
    )
  }
}

private fun formatShareDate(timestamp: Long): String {
  if (timestamp <= 0L) return "Not set"
  return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(timestamp))
}

private fun showShareDatePicker(
  context: Context,
  current: Long,
  endOfDay: Boolean,
  onSelected: (Long) -> Unit
) {
  val initial = Calendar.getInstance().apply { timeInMillis = current }
  val dialog = DatePickerDialog(
    context,
    { _, year, month, dayOfMonth ->
      val selected = Calendar.getInstance().apply {
        clear()
        set(
          year,
          month,
          dayOfMonth,
          if (endOfDay) 23 else 0,
          if (endOfDay) 59 else 0,
          if (endOfDay) 59 else 0
        )
        set(Calendar.MILLISECOND, if (endOfDay) 999 else 0)
      }
      onSelected(selected.timeInMillis)
    },
    initial.get(Calendar.YEAR),
    initial.get(Calendar.MONTH),
    initial.get(Calendar.DAY_OF_MONTH)
  )
  dialog.datePicker.maxDate = System.currentTimeMillis()
  dialog.show()
}
