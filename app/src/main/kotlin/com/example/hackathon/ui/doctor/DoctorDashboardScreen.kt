package com.example.hackathon.ui.doctor
import com.example.hackathon.ui.theme.LocalHealthColors

import androidx.activity.compose.BackHandler
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material.icons.Icons

import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Queue
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hackathon.R
import com.example.hackathon.data.HealthDataManager
import com.example.hackathon.data.alerts.CommunityAlertsManager
import com.example.hackathon.data.firebase.FirebaseHealthRepository
import com.example.hackathon.data.localization.LocaleManager
import com.example.hackathon.data.model.AlertType
import com.example.hackathon.data.model.DoctorProfile
import com.example.hackathon.data.model.DoctorVisitSummary
import com.example.hackathon.data.model.SharedCase
import com.example.hackathon.ui.shared.DoctorProfileScreen
import com.example.hackathon.ui.shared.NoticeExpiryField
import com.example.hackathon.ui.shared.PrescriptionReplySection
import com.example.hackathon.ui.shared.ScreenBackButton
import com.example.hackathon.ui.shared.SharedCaseEvidenceSection
import com.example.hackathon.ui.shared.formatSharedCaseRange
import com.example.hackathon.data.voice.AudioNoteRecorder
import com.example.hackathon.ui.patient.PatientAvatarView

import com.example.hackathon.ui.animation.scrollReveal
import com.example.hackathon.ui.theme.AppRadius
import com.example.hackathon.ui.theme.AppSpacing
import com.example.hackathon.ui.theme.BodoniFontFamily
import com.example.hackathon.ui.shared.AshaTab
import com.example.hackathon.ui.shared.DoctorTab
import com.example.hackathon.ui.shared.RoleBottomBar
import com.example.hackathon.ui.shared.RoleBottomNavItem
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import com.example.hackathon.ui.theme.ModernThemeToggleButton
import java.io.File
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class PatientQueueItem(
  val id: String,
  val name: String,
  val age: Int,
  val gender: String,
  val time: String,
  val complaint: String,
  val status: QueueStatus,
  val vitals: String,
  val allergies: String,
  val voiceTranscript: String? = null,
  val isRealCase: Boolean = false,
  val sharedCase: SharedCase? = null,
  val ppgVitals: String = "Not measured",
  val eyelidHemoglobin: String = "Not measured",
  val acousticLung: String = "Not screened",
  val rppgStress: String = "Not measured"
)

enum class QueueStatus(val label: String, val sortOrder: Int) {
  CRITICAL("Priority Red", 0),
  IN_CONSULT("In Consult", 1),
  WAITING("Waiting", 2),
  COMPLETED("Completed", 3)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DoctorDashboardScreen(
  doctorName: String = "Doctor",
  onLogout: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val repository = remember { FirebaseHealthRepository() }
  val doctorId = remember { repository.currentUserId.orEmpty() }
  val scope = rememberCoroutineScope()
  var selectedTab by remember { mutableIntStateOf(0) } // 0: Queue, 1: Patients, 2: Alerts, 3: Analytics
  var isOnDuty by remember { mutableStateOf(true) }
  var showDoctorAccountScreen by remember { mutableStateOf(false) }
  BackHandler(enabled = showDoctorAccountScreen) { showDoctorAccountScreen = false }
  var doctorProfile by remember { mutableStateOf<DoctorProfile?>(null) }
  var isDoctorProfileLoading by remember { mutableStateOf(false) }

  LaunchedEffect(showDoctorAccountScreen) {
    if (!showDoctorAccountScreen) return@LaunchedEffect
    isDoctorProfileLoading = true
    repository.fetchOwnDoctorProfile().fold(
      onSuccess = { doctorProfile = it },
      onFailure = { doctorProfile = null }
    )
    isDoctorProfileLoading = false
  }

  // Modal dialog states
  var showPrescriptionBuilder by remember { mutableStateOf(false) }
  var showReferralBuilder by remember { mutableStateOf(false) }
  var showAiSummaryModal by remember { mutableStateOf(false) }
  var showVoicePlayerModal by remember { mutableStateOf(false) }
  var selectedVoicePatient by remember { mutableStateOf<PatientQueueItem?>(null) }
  var isVoicePlaying by remember { mutableStateOf(false) }
  var showCaseDossierModal by remember { mutableStateOf(false) }
  var showTeleConsultModal by remember { mutableStateOf(false) }
  var selectedConsultPatient by remember { mutableStateOf<PatientQueueItem?>(null) }
  var selectedSharedCase by remember { mutableStateOf<SharedCase?>(null) }
  var patientSearchQuery by remember { mutableStateOf("") }
  var selectedFilterStatus by remember { mutableStateOf<QueueStatus?>(null) }
  var showCommunityNoticeDialog by remember { mutableStateOf(false) }
  var noticeTitle by remember { mutableStateOf("") }
  var noticeText by remember { mutableStateOf("") }
  var noticeEndDate by remember { mutableStateOf("") }
  var noticeClock by remember { mutableLongStateOf(System.currentTimeMillis()) }

  // Form states for e-prescription
  var rxMedicineName by remember { mutableStateOf("") }
  var rxPillShape by remember { mutableStateOf("") }
  var rxTiming by remember { mutableStateOf("") }
  var rxDuration by remember { mutableStateOf("") }
  var rxSuccessMsg by remember { mutableStateOf(false) }

  // Form states for referral
  var referralHospital by remember { mutableStateOf("") }
  var referralReason by remember { mutableStateOf("") }
  var referralUrgency by remember { mutableStateOf("") }
  var referralSent by remember { mutableStateOf(false) }

  val incomingAiSummary by HealthDataManager.doctorVisitSummary.collectAsState()
  val doctorSharedCases by HealthDataManager.doctorSharedCases.collectAsState()
  val communityAlerts by CommunityAlertsManager.alerts.collectAsState()
  val activeCommunityAlerts = communityAlerts.filter { it.isActionable() && it.validUntil > noticeClock }

  LaunchedEffect(Unit) {
    while (true) {
      delay(60_000)
      noticeClock = System.currentTimeMillis()
      CommunityAlertsManager.purgeExpired(noticeClock)
    }
  }

  DisposableEffect(doctorId) {
    val registration = if (doctorId.isBlank()) {
      Toast.makeText(context, "Doctor session is unavailable. Sign in again.", Toast.LENGTH_LONG).show()
      null
    } else {
      repository.observeSharedCasesForDoctor(
        doctorId = doctorId,
        onUpdate = HealthDataManager::replaceDoctorSharedCases,
        onError = { error ->
          Toast.makeText(context, "Could not load live patient cases: ${error.localizedMessage}", Toast.LENGTH_LONG).show()
        }
      )
    }
    onDispose { registration?.remove() }
  }

  // Live Shared Cases transmitted from patient app via local DB & Firestore sync queue
  val liveQueueItems = doctorSharedCases.map { sc ->
    val isCrit = sc.riskLevel == "CRITICAL_RED"
    PatientQueueItem(
      id = sc.id,
      name = "${sc.patientName} (${sc.patientVillage})",
      age = sc.patientAge,
      gender = sc.patientGender,
      time = formatSharedCaseRange(sc.rangeStart, sc.rangeEnd),
      complaint = sc.chiefComplaint,
      status = when {
        isCrit -> QueueStatus.CRITICAL
        sc.doctorReviewed -> QueueStatus.COMPLETED
        else -> QueueStatus.WAITING
      },
      vitals = sc.includedCheckIns.maxByOrNull { it.timestamp }?.let { latest ->
        if (latest.systolic > 0 && latest.diastolic > 0) {
          "BP ${latest.systolic}/${latest.diastolic} • Pulse ${latest.pulse} bpm"
        } else {
          "Vitals not recorded"
        }
      } ?: "Not shared",
      allergies = "Not shared",
      voiceTranscript = sc.sharedNotes.firstOrNull()?.transcriptText.orEmpty(),
      isRealCase = true,
      sharedCase = sc,
      ppgVitals = "Not measured",
      eyelidHemoglobin = "Not measured",
      acousticLung = "Not screened",
      rppgStress = "Not measured"
    )
  }

  val sortedQueue = liveQueueItems.sortedBy { it.status.sortOrder }
  val redAlertsCount = sortedQueue.count { it.status == QueueStatus.CRITICAL }

  Box(
    modifier = modifier.fillMaxSize()
  ) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      topBar = {},
      bottomBar = {}
    ) { innerPadding ->
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
      ) {

        // SWITCH: FULL SCREEN DOCTOR ACCOUNT VIEW OR REGULAR DASHBOARD TABS
        if (showDoctorAccountScreen) {
          DoctorProfileScreen(
            profile = doctorProfile,
            fallbackName = doctorName,
            isLoading = isDoctorProfileLoading,
            onBack = { showDoctorAccountScreen = false },
            onSave = { updated ->
              repository.updateOwnDoctorProfile(updated).onSuccess { doctorProfile = updated }
            },
            onLogout = onLogout
          )
        } else {
          // TAB 0: CLINICAL TRIAGE QUEUE (Sorted by Priority Red First)
          if (selectedTab == 0) {
            LazyColumn(
              modifier = Modifier.fillMaxSize(),
              contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 16.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
              item {
                DoctorTopHeader(
                  doctorName = doctorName,
                  isOnDuty = isOnDuty,
                  onToggleDuty = {
                    isOnDuty = !isOnDuty
                    if (isOnDuty) {
                      Toast.makeText(context, "Doctor is now In Duty (Receiving Triage)", Toast.LENGTH_SHORT).show()
                      LocaleManager.speakAloud(context, "In Duty mode active.", R.raw.welcome_en)
                    } else {
                      Toast.makeText(context, "Doctor is now Off Duty", Toast.LENGTH_SHORT).show()
                    }
                  },
                  onBack = onBack,
                  onOpenAccount = { showDoctorAccountScreen = true }
                )
              }

              item {
                // Physician Clinical HUD (High-priority KPIs with Bodoni Numbers)
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  val kpis = listOf(
                    Triple("${sortedQueue.size}", "Shared cases", MaterialTheme.colorScheme.primary),
                    Triple("$redAlertsCount", "Red Priority", MaterialTheme.colorScheme.error),
                    Triple(if (incomingAiSummary != null) "1" else "0", "AI handovers", MaterialTheme.colorScheme.tertiary),
                    Triple("${activeCommunityAlerts.size}", "Active notices", MaterialTheme.colorScheme.secondary)
                  )
                  kpis.forEach { (count, label, color) ->
                    Surface(
                      modifier = Modifier.weight(1f),
                      color = MaterialTheme.colorScheme.surface,
                      shape = RoundedCornerShape(14.dp),
                      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                      Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                      ) {
                        Text(
                          text = count,
                          fontFamily = BodoniFontFamily,
                          fontSize = 19.sp,
                          fontWeight = FontWeight.Bold,
                          color = color
                        )
                        Text(
                          text = label,
                          fontFamily = ModernDisplayFontFamily,
                          fontSize = 10.sp,
                          fontWeight = FontWeight.Medium,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                          maxLines = 1
                        )
                      }
                    }
                  }
                }
              }

              item {
                // Incoming pre-consultation summary alert
                incomingAiSummary?.let { summary ->
                  Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                  ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                      ) {
                        Row(
                          modifier = Modifier.weight(1f, fill = false),
                          verticalAlignment = Alignment.CenterVertically
                        ) {
                          Box(
                            modifier = Modifier
                              .size(32.dp)
                              .clip(CircleShape)
                              .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                          ) {
                            Icon(Icons.Default.Psychology, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                          }
                          Spacer(modifier = Modifier.width(8.dp))
                          Column(modifier = Modifier.padding(end = 8.dp)) {
                            Text(
                              text = "Pre-Consult Clinical AI Synthesis",
                              fontFamily = ModernDisplayFontFamily,
                              fontWeight = FontWeight.Bold,
                              fontSize = 13.sp,
                              maxLines = 1,
                              overflow = TextOverflow.Ellipsis,
                              color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                              text = "Patient-shared clinical handover",
                              fontFamily = ModernDisplayFontFamily,
                              fontSize = 10.sp,
                              maxLines = 1,
                              overflow = TextOverflow.Ellipsis,
                              color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                          }
                        }
                        Surface(
                          color = MaterialTheme.colorScheme.primary,
                          shape = RoundedCornerShape(percent = 50)
                        ) {
                          Text(
                            text = summary.patientName,
                            fontFamily = ModernDisplayFontFamily,
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                          )
                        }
                      }

                      Spacer(modifier = Modifier.height(10.dp))

                      Text(
                        text = "Chief Complaint: ${summary.chiefComplaint}",
                        fontFamily = ModernDisplayFontFamily,
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                      )
                      Text(
                        text = "Known Allergy: ${summary.knownAllergies}",
                        fontFamily = ModernDisplayFontFamily,
                        fontSize = 11.5.sp,
                        color = LocalHealthColors.current.danger,
                        fontWeight = FontWeight.Bold
                      )

                      Spacer(modifier = Modifier.height(12.dp))

                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                      ) {
                        Button(
                          onClick = { showAiSummaryModal = true },
                          shape = RoundedCornerShape(10.dp),
                          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                          modifier = Modifier.weight(1f).height(38.dp)
                        ) {
                          Text(
                            "Review AI Dossier",
                            fontFamily = ModernDisplayFontFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                          )
                        }

                        OutlinedButton(
                          onClick = {
                            selectedVoicePatient = liveQueueItems.firstOrNull()
                            isVoicePlaying = false
                            showVoicePlayerModal = true
                          },
                          shape = RoundedCornerShape(10.dp),
                          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                          modifier = Modifier.weight(1f).height(38.dp)
                        ) {
                          Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PlayArrow, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                              "Voice Note",
                              fontFamily = ModernDisplayFontFamily,
                              fontSize = 11.5.sp,
                              color = MaterialTheme.colorScheme.primary,
                              fontWeight = FontWeight.Bold,
                              maxLines = 1,
                              softWrap = false,
                              overflow = TextOverflow.Ellipsis
                            )
                          }
                        }
                      }
                    }
                  }
                }
              }

              item {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "Clinical Triage Queue (${sortedQueue.size})",
                    fontFamily = ModernDisplayFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                }
              }

              if (sortedQueue.isEmpty()) {
                item {
                  Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                  ) {
                    Column(
                      modifier = Modifier.padding(20.dp),
                      horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                      Text(
                        text = "No patient cases shared yet",
                        fontFamily = ModernDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                      )
                      Text(
                        text = "Cases will appear here when patients share their health summary with you.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                      )
                    }
                  }
                }
              }

              items(sortedQueue, key = { it.id }) { pt ->
                PatientQueueCard(
                  patient = pt,
                  onCardClick = {
                    if (pt.isRealCase && pt.sharedCase != null) {
                      HealthDataManager.recordDoctorAuditLog(
                        caseId = pt.sharedCase.id,
                        patientId = pt.sharedCase.patientId,
                        doctorId = doctorId,
                        doctorName = doctorName,
                        action = "VIEW_CASE_DOSSIER",
                        context = context
                      )
                      selectedSharedCase = pt.sharedCase
                      showCaseDossierModal = true
                    } else {
                      showAiSummaryModal = true
                    }
                  },
                  onListenVoice = {
                    selectedVoicePatient = pt
                    isVoicePlaying = false
                    showVoicePlayerModal = true
                  },
                  onTeleConsult = {
                    selectedConsultPatient = pt
                    showTeleConsultModal = true
                  },
                  onBuildPrescription = {
                    rxMedicineName = ""
                    showPrescriptionBuilder = true
                  },
                  onOneTapReferral = {
                    referralReason = pt.complaint
                    showReferralBuilder = true
                  }
                )
              }

              item {
                Spacer(modifier = Modifier.height(86.dp))
              }
            }
          }

          // TAB 1: PATIENTS DIRECTORY (Search & Filter)
          if (selectedTab == 1) {
            val filteredPatients = sortedQueue.filter { pt ->
              (patientSearchQuery.isBlank() || pt.name.contains(patientSearchQuery, ignoreCase = true) || pt.complaint.contains(patientSearchQuery, ignoreCase = true)) &&
                (selectedFilterStatus == null || pt.status == selectedFilterStatus)
            }

            LazyColumn(
              modifier = Modifier.fillMaxSize(),
              contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              item {
                DoctorTopHeader(
                  doctorName = doctorName,
                  isOnDuty = isOnDuty,
                  onToggleDuty = {
                    isOnDuty = !isOnDuty
                    if (isOnDuty) {
                      Toast.makeText(context, "Doctor is now In Duty (Receiving Triage)", Toast.LENGTH_SHORT).show()
                      LocaleManager.speakAloud(context, "In Duty mode active.", R.raw.welcome_en)
                    } else {
                      Toast.makeText(context, "Doctor is now Off Duty", Toast.LENGTH_SHORT).show()
                    }
                  },
                  onBack = onBack,
                  onOpenAccount = { showDoctorAccountScreen = true }
                )
              }

              item {
                Text(
                  text = "Patient Registry & Consult History",
                  fontFamily = ModernDisplayFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 17.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = "Patient-shared summaries and care updates.",
                  fontFamily = ModernDisplayFontFamily,
                  fontSize = 11.5.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }

              item {
                OutlinedTextField(
                  value = patientSearchQuery,
                  onValueChange = { patientSearchQuery = it },
                  placeholder = { Text("Search by name, village, or symptom...", fontFamily = ModernDisplayFontFamily, fontSize = 12.sp) },
                  leadingIcon = { Icon(Icons.Default.Search, null, tint = MaterialTheme.colorScheme.primary) },
                  trailingIcon = {
                    if (patientSearchQuery.isNotBlank()) {
                      IconButton(onClick = { patientSearchQuery = "" }) {
                        Icon(
                          imageVector = Icons.Default.Close,
                          contentDescription = "Clear search",
                          modifier = Modifier.size(16.dp)
                        )
                      }
                    }
                  },
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier.fillMaxWidth(),
                  colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                  )
                )
              }

              item {
                FlowRow(
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  FilterChip(
                    selected = selectedFilterStatus == null,
                    onClick = { selectedFilterStatus = null },
                    label = { Text("All (${sortedQueue.size})", fontFamily = ModernDisplayFontFamily, fontSize = 11.sp) },
                    shape = RoundedCornerShape(8.dp)
                  )
                  FilterChip(
                    selected = selectedFilterStatus == QueueStatus.CRITICAL,
                    onClick = { selectedFilterStatus = if (selectedFilterStatus == QueueStatus.CRITICAL) null else QueueStatus.CRITICAL },
                    label = { Text("Priority Red (${sortedQueue.count { it.status == QueueStatus.CRITICAL }})", fontFamily = ModernDisplayFontFamily, fontSize = 11.sp, color = LocalHealthColors.current.danger) },
                    shape = RoundedCornerShape(8.dp)
                  )
                  FilterChip(
                    selected = selectedFilterStatus == QueueStatus.WAITING,
                    onClick = { selectedFilterStatus = if (selectedFilterStatus == QueueStatus.WAITING) null else QueueStatus.WAITING },
                    label = { Text("Waiting (${sortedQueue.count { it.status == QueueStatus.WAITING }})", fontFamily = ModernDisplayFontFamily, fontSize = 11.sp) },
                    shape = RoundedCornerShape(8.dp)
                  )
                  FilterChip(
                    selected = selectedFilterStatus == QueueStatus.COMPLETED,
                    onClick = { selectedFilterStatus = if (selectedFilterStatus == QueueStatus.COMPLETED) null else QueueStatus.COMPLETED },
                    label = { Text("Reviewed (${sortedQueue.count { it.status == QueueStatus.COMPLETED }})", fontFamily = ModernDisplayFontFamily, fontSize = 11.sp, color = LocalHealthColors.current.success) },
                    shape = RoundedCornerShape(8.dp)
                  )
                }
              }

              items(filteredPatients, key = { it.id }) { pt ->
                PatientQueueCard(
                  patient = pt,
                  onCardClick = {
                    if (pt.isRealCase && pt.sharedCase != null) {
                      selectedSharedCase = pt.sharedCase
                      showCaseDossierModal = true
                    } else {
                      showAiSummaryModal = true
                    }
                  },
                  onListenVoice = {
                    selectedVoicePatient = pt
                    isVoicePlaying = false
                    showVoicePlayerModal = true
                  },
                  onTeleConsult = {
                    selectedConsultPatient = pt
                    showTeleConsultModal = true
                  },
                  onBuildPrescription = { showPrescriptionBuilder = true },
                  onOneTapReferral = { showReferralBuilder = true }
                )
              }

              item {
                Spacer(modifier = Modifier.height(86.dp))
              }
            }
          }

          // TAB 2: CRITICAL ALERTS (Red Priority Only)
          if (selectedTab == 2) {
            val criticalQueue = sortedQueue.filter { it.status == QueueStatus.CRITICAL }

            LazyColumn(
              modifier = Modifier.fillMaxSize(),
              contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 16.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
              item {
                DoctorTopHeader(
                  doctorName = doctorName,
                  isOnDuty = isOnDuty,
                  onToggleDuty = {
                    isOnDuty = !isOnDuty
                    if (isOnDuty) {
                      Toast.makeText(context, "Doctor is now In Duty (Receiving Triage)", Toast.LENGTH_SHORT).show()
                      LocaleManager.speakAloud(context, "In Duty mode active.", R.raw.welcome_en)
                    } else {
                      Toast.makeText(context, "Doctor is now Off Duty", Toast.LENGTH_SHORT).show()
                    }
                  },
                  onBack = onBack,
                  onOpenAccount = { showDoctorAccountScreen = true }
                )
              }

              item {
                Card(
                  shape = RoundedCornerShape(18.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                  modifier = Modifier.fillMaxWidth().scrollReveal()
                ) {
                  Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Column(modifier = Modifier.weight(1f)) {
                        Text(
                          text = "Community Notices",
                          fontFamily = ModernDisplayFontFamily,
                          fontWeight = FontWeight.Bold,
                          fontSize = 15.sp,
                          color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                          text = "Publish a text notice with an automatic end date",
                          fontFamily = ModernDisplayFontFamily,
                          fontSize = 11.sp,
                          color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                      }
                      Button(
                        onClick = {
                          noticeTitle = ""
                          noticeText = ""
                          noticeEndDate = ""
                          showCommunityNoticeDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                      ) {
                        Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Post Notice", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                      }
                    }
                    if (activeCommunityAlerts.isEmpty()) {
                      Text(
                        text = "No active community notices. Notices disappear automatically on their end date.",
                        fontFamily = ModernDisplayFontFamily,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                      )
                    } else {
                      activeCommunityAlerts.forEach { notice ->
                        Surface(
                          shape = RoundedCornerShape(12.dp),
                          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                          modifier = Modifier.fillMaxWidth()
                        ) {
                          Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                              text = notice.title,
                              fontFamily = ModernDisplayFontFamily,
                              fontWeight = FontWeight.Bold,
                              fontSize = 12.5.sp,
                              color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                              text = notice.messageText,
                              fontFamily = ModernDisplayFontFamily,
                              fontSize = 11.5.sp,
                              color = MaterialTheme.colorScheme.onSurfaceVariant,
                              maxLines = 3,
                              overflow = TextOverflow.Ellipsis
                            )
                            Text(
                              text = "${CommunityAlertsManager.expiryCountdown(notice.validUntil)} • ${notice.createdByAshaName.ifBlank { "Care team" }}",
                              fontFamily = ModernDisplayFontFamily,
                              fontSize = 10.sp,
                              fontWeight = FontWeight.SemiBold,
                              color = MaterialTheme.colorScheme.secondary
                            )
                          }
                        }
                      }
                    }
                  }
                }
              }

              item {
                Surface(
                  color = LocalHealthColors.current.dangerContainer.copy(alpha = 0.4f),
                  shape = RoundedCornerShape(16.dp),
                  border = BorderStroke(1.dp, LocalHealthColors.current.danger)
                ) {
                  Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Box(
                      modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(LocalHealthColors.current.danger),
                      contentAlignment = Alignment.Center
                    ) {
                      Icon(Icons.Default.Emergency, null, tint = LocalHealthColors.current.onDanger, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                      Text(
                        text = "Priority Red Triage Emergency Feed",
                        fontFamily = ModernDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = LocalHealthColors.current.danger
                      )
                      Text(
                        text = "Review critical cases and contact the patient or emergency services as appropriate. The app does not dispatch transport.",
                        fontFamily = ModernDisplayFontFamily,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface
                      )
                    }
                  }
                }
              }

              if (criticalQueue.isEmpty()) {
                item {
                  Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                  ) {
                    Column(
                      modifier = Modifier.padding(32.dp),
                      horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                      Icon(Icons.Default.CheckCircle, null, tint = LocalHealthColors.current.success, modifier = Modifier.size(48.dp))
                      Spacer(modifier = Modifier.height(10.dp))
                      Text(
                        text = "Zero Critical Red Emergencies",
                        fontFamily = ModernDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                      )
                      Text(
                        text = "Review patient-shared information. No unshared diagnostic readings are available.",
                        fontFamily = ModernDisplayFontFamily,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                      )
                    }
                  }
                }
              } else {
                items(criticalQueue, key = { it.id }) { pt ->
                  PatientQueueCard(
                    patient = pt,
                    onCardClick = {
                      if (pt.isRealCase && pt.sharedCase != null) {
                        selectedSharedCase = pt.sharedCase
                        showCaseDossierModal = true
                      } else {
                        showAiSummaryModal = true
                      }
                    },
                    onListenVoice = {
                    selectedVoicePatient = pt
                    isVoicePlaying = false
                    showVoicePlayerModal = true
                  },
                    onTeleConsult = {
                      selectedConsultPatient = pt
                      showTeleConsultModal = true
                    },
                    onBuildPrescription = { showPrescriptionBuilder = true },
                    onOneTapReferral = { showReferralBuilder = true }
                  )
                }
              }

              item {
                Spacer(modifier = Modifier.height(86.dp))
              }
            }
          }

          // TAB 3: VILLAGE-LEVEL PUBLIC HEALTH ANALYTICS
          if (selectedTab == 3) {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
              verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
              DoctorTopHeader(
                doctorName = doctorName,
                isOnDuty = isOnDuty,
                onToggleDuty = {
                  isOnDuty = !isOnDuty
                  if (isOnDuty) {
                    Toast.makeText(context, "Doctor is now In Duty (Receiving Triage)", Toast.LENGTH_SHORT).show()
                    LocaleManager.speakAloud(context, "In Duty mode active.", R.raw.welcome_en)
                  } else {
                    Toast.makeText(context, "Doctor is now Off Duty", Toast.LENGTH_SHORT).show()
                  }
                },
                onBack = onBack,
                  onOpenAccount = { showDoctorAccountScreen = true }
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column {
                  Text(
                    text = "Shared Case Overview",
                    fontFamily = BodoniFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  Text(
                    text = "Insights from patient records shared with you",
                    fontFamily = ModernDisplayFontFamily,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }

              // Metric 1: Village Health Index
              Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth().scrollReveal()
              ) {
                Column(modifier = Modifier.padding(16.dp)) {
                  Text(
                    text = "Shared patient cases: ${liveQueueItems.size}",
                    fontFamily = ModernDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                  )
                  Text(
                    text = "Count of current patient cases shared with your account.",
                    fontFamily = ModernDisplayFontFamily,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                }
              }

              // Metric 2: Active Fever Cluster Alert
              Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = LocalHealthColors.current.warningContainer.copy(alpha = 0.4f)),
                border = BorderStroke(1.dp, LocalHealthColors.current.warning),
                modifier = Modifier.fillMaxWidth().scrollReveal()
              ) {
                Column(modifier = Modifier.padding(16.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, null, tint = LocalHealthColors.current.warning, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = "High-priority shared cases: $redAlertsCount",
                      fontFamily = ModernDisplayFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 14.sp,
                      color = MaterialTheme.colorScheme.onSurface
                    )
                  }
                  Text(
                    text = "Based only on the risk level included in patient-shared cases.",
                    fontFamily = ModernDisplayFontFamily,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 4.dp)
                  )
                }
              }

              // No validated phone-based diagnostic readings are produced by this app.
              Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth().scrollReveal()
              ) {
                Column(modifier = Modifier.padding(16.dp)) {
                  Text(
                    text = "Screening data",
                    fontFamily = ModernDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.tertiary
                  )
                  Text(
                    text = "No screening metrics are available in the shared records.",
                    fontFamily = ModernDisplayFontFamily,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                }
              }

              // Metric 4: Antenatal Care (ANC) Coverage
              Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth().scrollReveal()
              ) {
                Column(modifier = Modifier.padding(16.dp)) {
                  Text(
                    text = "Antenatal care coverage",
                    fontFamily = ModernDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = LocalHealthColors.current.success
                  )
                  Text(
                    text = "Coverage cannot be calculated from the currently shared case data.",
                    fontFamily = ModernDisplayFontFamily,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                }
              }

              // Metric 5: 108 Emergency Transport Time
              Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth().scrollReveal()
              ) {
                Column(modifier = Modifier.padding(16.dp)) {
                  Text(
                    text = "108 Emergency Transport Time",
                    fontFamily = ModernDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  Text(
                    text = "No verified ambulance response-time data is available.",
                    fontFamily = ModernDisplayFontFamily,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                }
              }

              Spacer(modifier = Modifier.height(86.dp))
            }
          }
        }
      }
    }

    if (!showDoctorAccountScreen) {
      RoleBottomBar(
        items = listOf(
          RoleBottomNavItem(
            label = DoctorTab.QUEUE.label,
            contentDescription = DoctorTab.QUEUE.label,
            icon = Icons.Default.Queue
          ),
          RoleBottomNavItem(
            label = DoctorTab.PATIENTS.label,
            contentDescription = DoctorTab.PATIENTS.label,
            icon = Icons.Default.People
          ),
          RoleBottomNavItem(
            label = DoctorTab.ALERTS.label,
            contentDescription = DoctorTab.ALERTS.label,
            icon = Icons.Default.Notifications,
            badgeCount = redAlertsCount
          ),
          RoleBottomNavItem(
            label = DoctorTab.ANALYTICS.label,
            contentDescription = DoctorTab.ANALYTICS.label,
            icon = Icons.Default.Analytics
          )
        ),
        selectedIndex = selectedTab,
        onSelect = { index ->
          selectedTab = index
          showDoctorAccountScreen = false
        },
        badgeColor = LocalHealthColors.current.danger,
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .fillMaxWidth()
      )
    }
  }

  if (showCommunityNoticeDialog) {
    AlertDialog(
      onDismissRequest = { showCommunityNoticeDialog = false },
      properties = DialogProperties(usePlatformDefaultWidth = false),
      modifier = Modifier.fillMaxWidth(0.94f),
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Notifications, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(22.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Post Community Notice",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp
          )
        }
      },
      text = {
        Column(
          modifier = Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          OutlinedTextField(
            value = noticeTitle,
            onValueChange = { noticeTitle = it },
            label = { Text("Notice title", fontFamily = ModernDisplayFontFamily) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
          )
          OutlinedTextField(
            value = noticeText,
            onValueChange = { noticeText = it },
            label = { Text("Notice text", fontFamily = ModernDisplayFontFamily) },
            minLines = 4,
            maxLines = 6,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
          )
          NoticeExpiryField(
            value = noticeEndDate,
            onValueChange = { noticeEndDate = it },
            label = "End date"
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            val endMillis = CommunityAlertsManager.parseEndDateMillis(noticeEndDate)
            when {
              noticeTitle.isBlank() -> {
                Toast.makeText(context, "Enter a notice title.", Toast.LENGTH_SHORT).show()
              }
              noticeText.isBlank() -> {
                Toast.makeText(context, "Enter the notice text.", Toast.LENGTH_SHORT).show()
              }
              noticeEndDate.isBlank() -> {
                Toast.makeText(context, "Enter an end date (YYYY-MM-DD).", Toast.LENGTH_SHORT).show()
              }
              endMillis == null -> {
                Toast.makeText(context, "End date must be YYYY-MM-DD, DD-MM-YYYY or DD/MM/YYYY.", Toast.LENGTH_LONG).show()
              }
              endMillis <= System.currentTimeMillis() -> {
                Toast.makeText(context, "End date must be today or later.", Toast.LENGTH_SHORT).show()
              }
              else -> {
                CommunityAlertsManager.createAlert(
                  type = AlertType.GENERAL_NOTICE,
                  title = noticeTitle.trim(),
                  messageText = noticeText.trim(),
                  district = "All districts",
                  villageOrWard = "All villages and wards",
                  place = "Community",
                  eventDate = CommunityAlertsManager.formatEndDate(endMillis),
                  eventTime = "",
                  service = "Community notice",
                  ashaId = doctorId.ifBlank { "doctor-local" },
                  ashaName = doctorName.ifBlank { "Doctor" },
                  validUntil = endMillis,
                  createdByUid = doctorId,
                  createdByRole = "DOCTOR"
                )
                showCommunityNoticeDialog = false
                Toast.makeText(
                  context,
                  "Notice saved locally until ${CommunityAlertsManager.formatEndDate(endMillis)}. Publishing will retry when connected; it expires after that date.",
                  Toast.LENGTH_LONG
                ).show()
              }
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
        ) {
          Text("Publish Notice", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showCommunityNoticeDialog = false }) {
          Text("Cancel", fontFamily = ModernDisplayFontFamily)
        }
      }
    )
  }

  // -------------------------------------------------------------
  // MODAL 1: E-Prescription Builder (Picture + Audio Generation)
  // -------------------------------------------------------------
  if (showPrescriptionBuilder) {
    AlertDialog(
      onDismissRequest = { showPrescriptionBuilder = false },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Medication, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "E-Prescription Builder",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp
          )
        }
      },
      text = {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
          Text(
            text = "Prepares a picture, timing schedule, and Meitei/Manipuri audio guide on this device.",
            fontFamily = ModernDisplayFontFamily,
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )

          Spacer(modifier = Modifier.height(12.dp))

          OutlinedTextField(
            value = rxMedicineName,
            onValueChange = { rxMedicineName = it },
            label = { Text("Medication Name & Strength", fontFamily = ModernDisplayFontFamily) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
          )

          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text = "Visual Pill Shape Picture:",
            fontFamily = ModernDisplayFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          val pillShapes = listOf("Round Tablet", "Capsule", "Syrup Liquid", "Inhaler", "Drops", "Injection")
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(top = 4.dp)
          ) {
            pillShapes.forEach { sh ->
              FilterChip(
                selected = rxPillShape == sh,
                onClick = { rxPillShape = sh },
                label = { Text(sh, fontFamily = ModernDisplayFontFamily, fontSize = 11.sp) },
                shape = RoundedCornerShape(8.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text = "Dosage Timing Instructions:",
            fontFamily = ModernDisplayFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          val timingOptions = listOf("Morning after food", "Twice daily (M/N)", "Night before sleep", "SOS As Needed")
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(top = 4.dp)
          ) {
            timingOptions.forEach { tm ->
              FilterChip(
                selected = rxTiming == tm,
                onClick = { rxTiming = tm },
                label = { Text(tm, fontFamily = ModernDisplayFontFamily, fontSize = 11.sp) },
                shape = RoundedCornerShape(8.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          OutlinedTextField(
            value = rxDuration,
            onValueChange = { rxDuration = it },
            label = { Text("Course Duration (e.g. 7 Days)", fontFamily = ModernDisplayFontFamily) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
          )

          if (rxSuccessMsg) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
              color = LocalHealthColors.current.successContainer.copy(alpha = 0.4f),
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, LocalHealthColors.current.success),
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(Icons.Default.CheckCircle, null, tint = LocalHealthColors.current.success, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Rx guide generated on this device. It has not been sent to the patient.",
                  fontFamily = ModernDisplayFontFamily,
                  fontSize = 11.5.sp,
                  color = LocalHealthColors.current.success,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            rxSuccessMsg = true
            LocaleManager.speakAloud(context, "Prescription guide prepared on device for $rxMedicineName. $rxTiming for $rxDuration.", R.raw.med_reminder_alarm)
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
          shape = RoundedCornerShape(10.dp)
        ) {
          Text("Generate Picture & Audio Rx", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showPrescriptionBuilder = false; rxSuccessMsg = false }) {
          Text("Close", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold)
        }
      }
    )
  }

  // -------------------------------------------------------------
  // MODAL 2: One-Tap Tertiary Referral Builder
  // -------------------------------------------------------------
  if (showReferralBuilder) {
    AlertDialog(
      onDismissRequest = { showReferralBuilder = false },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Emergency, null, tint = LocalHealthColors.current.danger, modifier = Modifier.size(22.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "One-Tap Tertiary Referral",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp
          )
        }
      },
      text = {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
          Text(
            text = "Prepare a referral summary. This does not transmit it or book emergency transport.",
            fontFamily = ModernDisplayFontFamily,
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )

          Spacer(modifier = Modifier.height(12.dp))

          Text(
            text = "Destination Facility:",
            fontFamily = ModernDisplayFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          val hospitals = listOf(
            "Regional Institute of Medical Sciences (RIMS)",
            "Jawaharlal Nehru Institute (JNIMS)",
            "Churachandpur District Hospital",
            "Senapati District Hospital"
          )
          hospitals.forEach { hosp ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (referralHospital.contains(hosp.take(10))) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                .clickable { referralHospital = hosp }
                .padding(8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                Icons.Default.LocalHospital,
                null,
                tint = if (referralHospital.contains(hosp.take(10))) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = hosp,
                fontFamily = ModernDisplayFontFamily,
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          Text(
            text = "Transfer Urgency:",
            fontFamily = ModernDisplayFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          val urgencies = listOf("Immediate 108 Transport", "Priority OPD 24h", "Routine Referral")
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(top = 4.dp)
          ) {
            urgencies.forEach { ug ->
              FilterChip(
                selected = referralUrgency == ug,
                onClick = { referralUrgency = ug },
                label = { Text(ug, fontFamily = ModernDisplayFontFamily, fontSize = 11.sp) },
                shape = RoundedCornerShape(8.dp)
              )
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          OutlinedTextField(
            value = referralReason,
            onValueChange = { referralReason = it },
            label = { Text("Clinical Reason for Transfer", fontFamily = ModernDisplayFontFamily) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
          )

          if (referralSent) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
              color = LocalHealthColors.current.successContainer.copy(alpha = 0.4f),
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, LocalHealthColors.current.success),
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier.padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(Icons.Default.CheckCircle, null, tint = LocalHealthColors.current.success, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Referral draft prepared locally. It has not been transmitted and no transport was booked.",
                  fontFamily = ModernDisplayFontFamily,
                  fontSize = 11.5.sp,
                  color = LocalHealthColors.current.success,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            referralSent = true
            LocaleManager.speakAloud(context, "Referral draft prepared locally.", R.raw.welcome_en)
          },
          colors = ButtonDefaults.buttonColors(containerColor = LocalHealthColors.current.danger),
          shape = RoundedCornerShape(10.dp)
        ) {
          Text("Prepare Referral", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showReferralBuilder = false; referralSent = false }) {
          Text("Close", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold)
        }
      }
    )
  }

  // -------------------------------------------------------------
  // MODAL 3: Direct Tele-Consultation Connect
  // -------------------------------------------------------------
  if (showTeleConsultModal) {
    selectedConsultPatient?.let { pt ->
      AlertDialog(
        onDismissRequest = { showTeleConsultModal = false },
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Videocam, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Direct Tele-Consultation",
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 17.sp
            )
          }
        },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
              text = "Connect directly with ${pt.name} (${pt.age}y, ${pt.gender}) using bandwidth-adaptive channels:",
              fontFamily = ModernDisplayFontFamily,
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Channel 1: WebRTC Video
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  Toast.makeText(context, "Video consultation is not connected in this build.", Toast.LENGTH_LONG).show()
                }
            ) {
              Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(Icons.Default.Videocam, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text("Video Consultation", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                  Text("Not connected in this build", fontFamily = ModernDisplayFontFamily, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
              }
            }

            // Channel 2: VoIP Voice Call
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  Toast.makeText(context, "No phone number was shared. No call was started.", Toast.LENGTH_LONG).show()
                }
            ) {
              Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier.size(36.dp).clip(CircleShape).background(LocalHealthColors.current.success),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(Icons.Default.Call, null, tint = LocalHealthColors.current.onSuccess, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text("Phone Call", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                  Text("Unavailable because no number was shared", fontFamily = ModernDisplayFontFamily, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
              }
            }

            // Channel 3: Offline SMS Directives
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  showTeleConsultModal = false
                  Toast.makeText(
                    context,
                    "Patient contact details were not shared. No SMS was sent.",
                    Toast.LENGTH_LONG
                  ).show()
                }
            ) {
              Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier.size(36.dp).clip(CircleShape).background(LocalHealthColors.current.warning),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(Icons.AutoMirrored.Filled.Send, null, tint = LocalHealthColors.current.onWarning, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text("Send Urgent SMS Directives", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                  Text("Unavailable because no phone number was shared", fontFamily = ModernDisplayFontFamily, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
              }
            }
          }
        },
        confirmButton = {},
        dismissButton = {
          TextButton(onClick = { showTeleConsultModal = false }) {
            Text("Cancel", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold)
          }
        }
      )
    }
  }

  // -------------------------------------------------------------
  // MODAL 4: Patient Voice Note Player & Transcript
  // -------------------------------------------------------------
  if (showVoicePlayerModal) {
    val patient = selectedVoicePatient ?: liveQueueItems.firstOrNull()
    val transcriptText = patient?.voiceTranscript?.takeIf(String::isNotBlank)
      ?: "No voice transcript was included in this shared case."
    val patientName = patient?.name ?: "Patient"
    val voiceNote = patient?.sharedCase?.sharedNotes?.firstOrNull()
    val localAudioFile = voiceNote?.audioFilePath
      ?.takeIf(String::isNotBlank)
      ?.let(::File)
      ?.takeIf(File::exists)

    AlertDialog(
      onDismissRequest = {
        LocaleManager.stopAudioClip()
        AudioNoteRecorder.stopPlaying()
        isVoicePlaying = false
        showVoicePlayerModal = false
      },
      title = {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.Mic, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Voice Note • $patientName",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      },
      text = {
        Column {
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              IconButton(onClick = {
                if (isVoicePlaying) {
                  LocaleManager.stopAudioClip()
                  AudioNoteRecorder.stopPlaying()
                  isVoicePlaying = false
                } else {
                  if (patient?.isRealCase == true && patient.sharedCase?.sharedNotes?.isNotEmpty() == true) {
                    if (localAudioFile != null) {
                      AudioNoteRecorder.play(localAudioFile) {
                        isVoicePlaying = false
                      }
                    } else {
                      Toast.makeText(
                        context,
                        "The patient's audio is not uploaded and is unavailable on this device.",
                        Toast.LENGTH_LONG
                      ).show()
                    }
                  } else {
                    Toast.makeText(context, "No patient audio recording is available.", Toast.LENGTH_LONG).show()
                  }
                  isVoicePlaying = localAudioFile != null
                }
              }) {
                Icon(
                  imageVector = if (isVoicePlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                  contentDescription = if (isVoicePlaying) "Stop Audio" else "Play Audio",
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(28.dp)
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Text(
                  text = when {
                    isVoicePlaying -> "Playing patient recording..."
                    localAudioFile != null -> "Patient voice note • ${voiceNote.audioDurationSec}s"
                    else -> "Audio recording unavailable"
                  },
                  fontFamily = ModernDisplayFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 12.5.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = if (localAudioFile != null) {
                    "Recorded during check-in"
                  } else {
                    "Audio remains on the patient's device; only shared text is available."
                  },
                  fontFamily = ModernDisplayFontFamily,
                  fontSize = 10.5.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(12.dp))

          Text(
            text = "Speech-to-Text Clinical Transcript:",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
          Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
          ) {
            Text(
              text = transcriptText,
              fontFamily = ModernDisplayFontFamily,
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.padding(10.dp),
              lineHeight = 17.sp
            )
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            LocaleManager.stopAudioClip()
            AudioNoteRecorder.stopPlaying()
            isVoicePlaying = false
            showVoicePlayerModal = false
          },
          shape = RoundedCornerShape(10.dp)
        ) {
          Text("Close", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold)
        }
      }
    )
  }

  // -------------------------------------------------------------
  // MODAL 5: Pre-Consultation AI Synthesis
  // -------------------------------------------------------------
  incomingAiSummary?.let { summary ->
    if (showAiSummaryModal) {
      AlertDialog(
        onDismissRequest = { showAiSummaryModal = false },
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Psychology, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "Pre-Consultation Clinical Synthesis",
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 16.sp
            )
          }
        },
        text = {
          Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            Text(
              text = summary.aiClinicalSummary,
              fontFamily = ModernDisplayFontFamily,
              fontSize = 12.sp,
              lineHeight = 17.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
          }
        },
        confirmButton = {
          Button(
            onClick = { showAiSummaryModal = false },
            shape = RoundedCornerShape(10.dp)
          ) {
            Text("Done", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold)
          }
        }
      )
    }
  }

  // -------------------------------------------------------------
  // MODAL 6: Live Case Dossier
  // -------------------------------------------------------------
  if (showCaseDossierModal) {
    selectedSharedCase?.let { sc ->
      Dialog(
        onDismissRequest = { showCaseDossierModal = false },
        properties = DialogProperties(usePlatformDefaultWidth = false)
      ) {
        Surface(
          modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 16.dp),
          shape = RoundedCornerShape(AppRadius.section),
          color = MaterialTheme.colorScheme.surface,
          tonalElevation = 0.dp,
          shadowElevation = 8.dp
        ) {
          Column(modifier = Modifier.fillMaxSize()) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.md, vertical = AppSpacing.md),
              verticalAlignment = Alignment.CenterVertically
            ) {
              PatientAvatarView(
                photoUri = sc.patientPhotoUri,
                name = sc.patientName,
                gender = sc.patientGender,
                size = 48.dp
              )
              Spacer(modifier = Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "Shared health report",
                  fontFamily = ModernDisplayFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 15.5.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = "${sc.patientName} (${sc.patientAge}y ${sc.patientGender})",
                  fontFamily = ModernDisplayFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = "Shared report • Village: ${sc.patientVillage} • Device acknowledgement only",
                  fontFamily = ModernDisplayFontFamily,
                  fontSize = 11.5.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                  color = when (sc.riskLevel) {
                    "CRITICAL_RED" -> LocalHealthColors.current.dangerContainer
                    "UNASSESSED" -> MaterialTheme.colorScheme.surfaceVariant
                    else -> LocalHealthColors.current.successContainer
                  },
                  shape = RoundedCornerShape(AppRadius.control),
                  border = BorderStroke(
                    0.75.dp,
                    when (sc.riskLevel) {
                      "CRITICAL_RED" -> LocalHealthColors.current.danger.copy(alpha = 0.5f)
                      "UNASSESSED" -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                      else -> LocalHealthColors.current.success.copy(alpha = 0.5f)
                    }
                  )
                ) {
                  Text(
                    text = when (sc.riskLevel) {
                      "CRITICAL_RED" -> "Priority Red"
                      "UNASSESSED" -> "Risk not assessed"
                      else -> "Triage normal"
                    },
                    fontFamily = ModernDisplayFontFamily,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = when (sc.riskLevel) {
                      "CRITICAL_RED" -> LocalHealthColors.current.danger
                      "UNASSESSED" -> MaterialTheme.colorScheme.onSurfaceVariant
                      else -> LocalHealthColors.current.success
                    },
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                  )
                }
              }
              IconButton(onClick = { showCaseDossierModal = false }) {
                Icon(
                  Icons.Default.Close,
                  contentDescription = "Close shared health report",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }

            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            )

            Column(
              modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.md, vertical = AppSpacing.md),
              verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
            ) {
              ReportSectionSurface(title = "Chief complaint") {
                Text(
                  text = sc.chiefComplaint,
                  fontFamily = ModernDisplayFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 14.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }

              // Clinical readings are shown only when explicitly shared by a patient or clinician.
              ReportSectionSurface(title = "Phone-based screening (unavailable)") {
                ReportInfoLine(
                  icon = Icons.Default.Favorite,
                  iconTint = LocalHealthColors.current.danger,
                  text = "Pulse / oxygen: not measured by this app"
                )
                ReportInfoLine(
                  icon = Icons.Default.Visibility,
                  iconTint = LocalHealthColors.current.warning,
                  text = "Hemoglobin: requires a clinical test"
                )
                ReportInfoLine(
                  icon = Icons.Default.Mic,
                  iconTint = MaterialTheme.colorScheme.primary,
                  text = "Lung screening: unavailable on this phone"
                )
              }

              ReportSectionSurface(title = "1-Page Layer 1 Factual Briefing") {
                Text("• Patient: ${sc.patientName}, Age ${sc.patientAge}, ${sc.patientGender}, Resident of ${sc.patientVillage} Village.", fontFamily = ModernDisplayFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                Text("• Reported Symptoms: ${sc.chiefComplaint}", fontFamily = ModernDisplayFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                Text("• Self-Reported Vitals: Blood pressure and pulse entered by the patient from their own reading.", fontFamily = ModernDisplayFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                Text("• Sharing acknowledgement: recorded on the patient's device only; this is not legal consent.", fontFamily = ModernDisplayFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }

              if (sc.sharedLatitude != null && sc.sharedLongitude != null) {
                val mapUri = Uri.parse("https://maps.google.com/?q=${sc.sharedLatitude},${sc.sharedLongitude}")
                val accuracyText = sc.sharedLocationAccuracyMeters?.let { "±${it.toInt()} m" } ?: "accuracy unavailable"
                ReportSectionSurface(
                  title = "Patient-shared location",
                  subtitle = accuracyText
                ) {
                  OutlinedButton(
                    onClick = {
                      runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, mapUri)) }
                        .onFailure { Toast.makeText(context, "No map app is available to open this location.", Toast.LENGTH_LONG).show() }
                    },
                    shape = RoundedCornerShape(AppRadius.control),
                    border = BorderStroke(
                      0.75.dp,
                      MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                      containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                      contentColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                      .fillMaxWidth()
                      .heightIn(min = 44.dp)
                  ) {
                    Text(
                      "Open shared map location",
                      fontFamily = ModernDisplayFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 12.5.sp
                    )
                  }
                }
              }

              BloodPressureTrendCard(case = sc)
              SharedCaseEvidenceSection(case = sc)
              PrescriptionReplySection(
                case = sc,
                role = "DOCTOR",
                repository = repository,
                onUpdated = { showCaseDossierModal = false }
              )
            }

            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            )

            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.md, vertical = AppSpacing.md),
              horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
            ) {
              OutlinedButton(
                onClick = { showCaseDossierModal = false },
                shape = RoundedCornerShape(AppRadius.control),
                border = BorderStroke(
                  0.75.dp,
                  MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                ),
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
              ) {
                Text(
                  "Close",
                  fontFamily = ModernDisplayFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp
                )
              }
              Button(
                onClick = { showCaseDossierModal = false },
                shape = RoundedCornerShape(AppRadius.control),
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 48.dp)
              ) {
                Text(
                  "Done",
                  fontFamily = ModernDisplayFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ReportSectionSurface(
  title: String,
  subtitle: String? = null,
  content: @Composable ColumnScope.() -> Unit
) {
  Surface(
    shape = RoundedCornerShape(AppRadius.card),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    border = BorderStroke(
      0.75.dp,
      MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    ),
    tonalElevation = 0.dp,
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(AppSpacing.md),
      verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
    ) {
      Text(
        text = title,
        fontFamily = ModernDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        color = MaterialTheme.colorScheme.primary
      )
      subtitle?.let {
        Text(
          text = it,
          fontFamily = ModernDisplayFontFamily,
          fontSize = 11.5.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      content()
    }
  }
}

@Composable
private fun ReportInfoLine(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  iconTint: androidx.compose.ui.graphics.Color,
  text: String
) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
    Spacer(modifier = Modifier.width(8.dp))
    Text(
      text = text,
      fontFamily = ModernDisplayFontFamily,
      fontSize = 12.5.sp,
      color = MaterialTheme.colorScheme.onSurface
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PatientQueueCard(
  patient: PatientQueueItem,
  onCardClick: () -> Unit = {},
  onListenVoice: () -> Unit,
  onTeleConsult: () -> Unit = {},
  onBuildPrescription: () -> Unit,
  onOneTapReferral: () -> Unit
) {
  val isCritical = patient.status == QueueStatus.CRITICAL
  val statusColor = when (patient.status) {
    QueueStatus.CRITICAL -> MaterialTheme.colorScheme.error
    QueueStatus.IN_CONSULT -> MaterialTheme.colorScheme.primary
    QueueStatus.WAITING -> LocalHealthColors.current.warning
    QueueStatus.COMPLETED -> LocalHealthColors.current.success
  }

  val statusContainer = when (patient.status) {
    QueueStatus.CRITICAL -> LocalHealthColors.current.dangerContainer
    QueueStatus.IN_CONSULT -> MaterialTheme.colorScheme.primaryContainer
    QueueStatus.WAITING -> LocalHealthColors.current.warningContainer
    QueueStatus.COMPLETED -> LocalHealthColors.current.successContainer
  }

  Card(
    shape = RoundedCornerShape(AppRadius.card),
    colors = CardDefaults.cardColors(
      containerColor = if (isCritical) {
        LocalHealthColors.current.dangerContainer.copy(alpha = 0.35f)
      } else {
        MaterialTheme.colorScheme.surface
      }
    ),
    border = BorderStroke(
      width = 0.75.dp,
      color = if (isCritical) {
        LocalHealthColors.current.danger.copy(alpha = 0.65f)
      } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
      }
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onCardClick, onClickLabel = "Open shared health report")
      .scrollReveal()
  ) {
    Column(modifier = Modifier.padding(AppSpacing.md)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape)
              .background(if (isCritical) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = patient.name.take(1),
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 16.sp,
              color = if (isCritical) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp)) {
            Text(
              text = patient.name,
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "${patient.age} yrs • ${patient.gender} • ${patient.time}",
              fontFamily = ModernDisplayFontFamily,
              fontSize = 11.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (patient.isRealCase) {
              Surface(
                shape = RoundedCornerShape(AppRadius.control),
                color = LocalHealthColors.current.successContainer,
                border = BorderStroke(
                  0.75.dp,
                  LocalHealthColors.current.success.copy(alpha = 0.45f)
                )
              ) {
                Text(
                  text = "SHARED REPORT",
                  fontFamily = ModernDisplayFontFamily,
                  fontSize = 9.5.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = LocalHealthColors.current.success,
                  maxLines = 1,
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
              }
            }
          }
        }

        Surface(
          color = statusContainer,
          shape = RoundedCornerShape(AppRadius.control),
          border = BorderStroke(0.75.dp, statusColor.copy(alpha = 0.45f))
        ) {
          Text(
            text = patient.status.label,
            fontFamily = ModernDisplayFontFamily,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = statusColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = "Chief Complaint: ${patient.complaint}",
        fontFamily = ModernDisplayFontFamily,
        fontSize = 12.5.sp,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.SemiBold
      )

      Spacer(modifier = Modifier.height(6.dp))

      // Phone-based clinical measurements are unavailable in this build.
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        // Pulse and oxygen measurements are unavailable.
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.Favorite, null, tint = LocalHealthColors.current.danger, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = patient.ppgVitals,
              fontFamily = ModernDisplayFontFamily,
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurface
            )
          }
        }

        // Hemoglobin must come from a clinical test.
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.Visibility, null, tint = LocalHealthColors.current.warning, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = patient.eyelidHemoglobin,
              fontFamily = ModernDisplayFontFamily,
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurface
            )
          }
        }

        // Phone audio is not a validated lung screening.
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
          border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.Mic, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = patient.acousticLung,
              fontFamily = ModernDisplayFontFamily,
              fontSize = 12.sp,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurface
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = "Vitals: ${patient.vitals}",
        fontFamily = ModernDisplayFontFamily,
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      if (patient.allergies.isNotBlank()) {
        Surface(
          color = LocalHealthColors.current.dangerContainer.copy(alpha = 0.3f),
          shape = RoundedCornerShape(6.dp),
          modifier = Modifier.padding(top = 4.dp)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.Warning, null, tint = LocalHealthColors.current.danger, modifier = Modifier.size(12.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Allergies: ${patient.allergies}",
              fontFamily = ModernDisplayFontFamily,
              fontSize = 12.sp,
              color = LocalHealthColors.current.danger,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Four calm, evenly weighted actions with one shared shape and 48dp targets.
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
        ) {
          OutlinedButton(
            onClick = onListenVoice,
            shape = RoundedCornerShape(AppRadius.control),
            colors = ButtonDefaults.outlinedButtonColors(
              containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
              contentColor = MaterialTheme.colorScheme.onSurface
            ),
            border = BorderStroke(
              0.75.dp,
              MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            ),
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            contentPadding = PaddingValues(horizontal = 8.dp)
          ) {
            Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              "Audio",
              fontFamily = ModernDisplayFontFamily,
              fontSize = 12.5.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis
            )
          }

          OutlinedButton(
            onClick = onTeleConsult,
            shape = RoundedCornerShape(AppRadius.control),
            colors = ButtonDefaults.outlinedButtonColors(
              containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
              contentColor = MaterialTheme.colorScheme.primary
            ),
            border = BorderStroke(
              0.75.dp,
              MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            ),
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            contentPadding = PaddingValues(horizontal = 8.dp)
          ) {
            Icon(Icons.Default.Videocam, null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              "Consult",
              fontFamily = ModernDisplayFontFamily,
              fontSize = 12.5.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
        ) {
          Button(
            onClick = onBuildPrescription,
            shape = RoundedCornerShape(AppRadius.control),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            contentPadding = PaddingValues(horizontal = 8.dp)
          ) {
            Icon(Icons.Default.Medication, null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              "Prescription",
              fontFamily = ModernDisplayFontFamily,
              fontSize = 12.5.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }

          OutlinedButton(
            onClick = onOneTapReferral,
            shape = RoundedCornerShape(AppRadius.control),
            colors = ButtonDefaults.outlinedButtonColors(
              containerColor = if (isCritical) {
                LocalHealthColors.current.dangerContainer.copy(alpha = 0.35f)
              } else {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
              },
              contentColor = if (isCritical) LocalHealthColors.current.danger else MaterialTheme.colorScheme.primary
            ),
            border = BorderStroke(
              0.75.dp,
              if (isCritical) {
                LocalHealthColors.current.danger.copy(alpha = 0.45f)
              } else {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
              }
            ),
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            contentPadding = PaddingValues(horizontal = 8.dp)
          ) {
            Icon(
              Icons.AutoMirrored.Filled.Send,
              null,
              modifier = Modifier.size(16.dp),
              tint = if (isCritical) LocalHealthColors.current.danger else MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              "Refer",
              fontFamily = ModernDisplayFontFamily,
              fontSize = 12.5.sp,
              color = if (isCritical) LocalHealthColors.current.danger else MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }
    }
  }
}

@Composable
fun DoctorTopHeader(
  doctorName: String,
  isOnDuty: Boolean,
  onToggleDuty: () -> Unit,
  onOpenAccount: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(bottom = 12.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    ScreenBackButton(
      onBack = onBack,
      contentDescription = "Back"
    )
    Spacer(modifier = Modifier.width(6.dp))
    // Left: Circular role doctor badge + Doctor Profile (Clicking opens Doctor Account View!)
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .weight(1f, fill = false)
        .clip(RoundedCornerShape(12.dp))
        .clickable { onOpenAccount() }
        .padding(vertical = 2.dp, horizontal = 2.dp)
    ) {
      val doctorAvatarRes = if (doctorName.contains("Devi", ignoreCase = true) || doctorName.contains("Female", ignoreCase = true)) R.drawable.female_doctor else R.drawable.male_doctor
      Image(
        painter = painterResource(doctorAvatarRes),
        contentDescription = "Doctor Profile",
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .size(38.dp)
          .clip(CircleShape)
          .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = doctorName,
        fontFamily = ModernDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.5.sp,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }

    // Right: In-Duty Medical Badge Toggle & Theme Toggle on the exact same horizontal line
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Surface(
        shape = RoundedCornerShape(percent = 50),
        color = if (isOnDuty) LocalHealthColors.current.success.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, if (isOnDuty) LocalHealthColors.current.success else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
          .height(30.dp)
          .clip(RoundedCornerShape(percent = 50))
          .clickable { onToggleDuty() }
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 7.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(16.dp)
              .clip(CircleShape)
              .background(if (isOnDuty) LocalHealthColors.current.success else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = if (isOnDuty) Icons.Default.MedicalServices else Icons.Default.Schedule,
              contentDescription = null,
              tint = if (isOnDuty) LocalHealthColors.current.onSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(10.dp)
            )
          }
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = if (isOnDuty) "In Duty" else "Off Duty",
            fontFamily = ModernDisplayFontFamily,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (isOnDuty) LocalHealthColors.current.success else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
          )
          Spacer(modifier = Modifier.width(3.dp))
          Box(
            modifier = Modifier
              .size(5.dp)
              .clip(CircleShape)
              .background(if (isOnDuty) LocalHealthColors.current.success else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
          )
        }
      }

      ModernThemeToggleButton(modifier = Modifier.height(30.dp))
    }
  }
}
