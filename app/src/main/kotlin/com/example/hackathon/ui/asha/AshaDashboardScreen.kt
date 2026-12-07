package com.example.hackathon.ui.asha
import com.example.hackathon.ui.theme.AppRadius
import com.example.hackathon.ui.theme.AppSpacing
import com.example.hackathon.ui.theme.LocalHealthColors

import androidx.activity.compose.BackHandler
<<<<<<< HEAD
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
=======
import android.content.Intent
import android.net.Uri
import android.widget.Toast
>>>>>>> origin/main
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
<<<<<<< HEAD
import androidx.compose.foundation.layout.WindowInsets
=======
>>>>>>> origin/main
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
<<<<<<< HEAD
import androidx.compose.foundation.layout.imePadding
=======
>>>>>>> origin/main
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material.icons.Icons

import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PregnantWoman
import androidx.compose.material.icons.filled.Schedule
<<<<<<< HEAD
import androidx.compose.material.icons.filled.QrCode
=======
>>>>>>> origin/main
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.material3.rememberModalBottomSheetState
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
<<<<<<< HEAD
import androidx.compose.runtime.saveable.rememberSaveable
=======
>>>>>>> origin/main
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
<<<<<<< HEAD
import androidx.compose.ui.semantics.Role
=======
>>>>>>> origin/main
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hackathon.R
import com.example.hackathon.data.firebase.FirebaseHealthRepository
import com.example.hackathon.data.emergency.AshaPushTokenRegistration
import com.example.hackathon.data.alerts.CommunityAlertsManager
import com.example.hackathon.data.localization.LocaleManager
import com.example.hackathon.data.model.AlertStatus
import com.example.hackathon.data.model.AlertType
import com.example.hackathon.data.model.AshaProfile
<<<<<<< HEAD
import com.example.hackathon.ui.admin.ApprovalProfilePhoto
=======
>>>>>>> origin/main
import com.example.hackathon.data.model.CommunityAlert
import com.example.hackathon.data.model.mch.MchSchedule
import com.example.hackathon.data.model.mch.MchSnapshot
import com.example.hackathon.data.voice.AudioNoteRecorder
import com.example.hackathon.ui.shared.AshaProfileScreen
import com.example.hackathon.ui.shared.AshaTab
import com.example.hackathon.ui.shared.NoticeExpiryField
import com.example.hackathon.ui.shared.PrescriptionReplySection
import com.example.hackathon.ui.shared.RoleBottomBar
import com.example.hackathon.ui.shared.RoleBottomNavItem
<<<<<<< HEAD
=======
import com.example.hackathon.ui.shared.ScreenBackButton
>>>>>>> origin/main
import com.example.hackathon.ui.shared.SharedCaseEvidenceSection
import com.example.hackathon.ui.shared.formatSharedCaseRange
import com.example.hackathon.ui.patient.PatientAvatarView

import com.example.hackathon.ui.animation.scrollReveal
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import com.example.hackathon.ui.theme.ModernThemeToggleButton
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

data class VillagePatient(
  val id: String,
  val name: String,
  val age: Int,
  val gender: String,
  val householdId: String,
  val category: String,
  val phone: String,
  val pregnancyStage: String? = null,
  val eddDate: String? = null,
  val overdueTask: String? = null,
  val isHighRisk: Boolean = false,
  val highRiskReason: String? = null,
  val pendingReminder: String? = null,
  val photoUri: String? = null,
  val lastVisitDate: String = "",
  val bloodGroup: String = "",
  val bp: String = "",
  val weightKg: String = "",
  val pulseBpm: Int = 0,
  val spo2Percent: Int = 0,
  val hemoglobin: String = "",
  val address: String = "",
  val medications: List<String> = emptyList(),
  val immunizations: List<String> = emptyList(),
  val emergencyContact: String = "",
  val doctorName: String = ""
)

data class AshaVisitLog(
  val patientName: String,
  val date: String,
  val notes: String,
  val bp: String,
  val weight: String,
  val ifaDistributed: Boolean,
<<<<<<< HEAD
  val dangerSignsChecked: Boolean,
  val pulse: String = "",
  val spo2: String = ""
)

private const val ASHA_VISIT_PREFS = "asha_visit_logs"

/** Loads the visit logs this ASHA worker saved on this device, newest last. */
private fun loadAshaVisitLogs(context: Context, ownerKey: String): List<AshaVisitLog> {
  val raw = context
    .getSharedPreferences(ASHA_VISIT_PREFS, Context.MODE_PRIVATE)
    .getString(ownerKey, null)
    ?: return emptyList()
  return runCatching {
    val array = JSONArray(raw)
    buildList {
      for (index in 0 until array.length()) {
        val item = array.getJSONObject(index)
        add(
          AshaVisitLog(
            patientName = item.optString("patientName"),
            date = item.optString("date"),
            notes = item.optString("notes"),
            bp = item.optString("bp"),
            weight = item.optString("weight"),
            ifaDistributed = item.optBoolean("ifaDistributed"),
            dangerSignsChecked = item.optBoolean("dangerSignsChecked"),
            pulse = item.optString("pulse"),
            spo2 = item.optString("spo2")
          )
        )
      }
    }
  }.getOrDefault(emptyList())
}

/** Appends a visit log and keeps the most recent 200 entries for this worker. */
private fun saveAshaVisitLog(context: Context, ownerKey: String, log: AshaVisitLog) {
  val updated = (loadAshaVisitLogs(context, ownerKey) + log).takeLast(200)
  val array = JSONArray().apply {
    updated.forEach { entry ->
      put(
        JSONObject().apply {
          put("patientName", entry.patientName)
          put("date", entry.date)
          put("notes", entry.notes)
          put("bp", entry.bp)
          put("weight", entry.weight)
          put("ifaDistributed", entry.ifaDistributed)
          put("dangerSignsChecked", entry.dangerSignsChecked)
          put("pulse", entry.pulse)
          put("spo2", entry.spo2)
        }
      )
    }
  }
  context.getSharedPreferences(ASHA_VISIT_PREFS, Context.MODE_PRIVATE)
    .edit()
    .putString(ownerKey, array.toString())
    .apply()
}

private fun ashaVisitOwnerKey(asha: AshaProfile?, fallback: String): String {
  val key = asha?.uid?.takeIf { it.isNotBlank() }
    ?: asha?.email?.takeIf { it.isNotBlank() }
    ?: fallback.takeIf { it.isNotBlank() }
  return key ?: "local-asha"
}

private const val ASHA_PATIENTS_PREFS = "asha_added_patients"

/** Village patients registered by this ASHA worker, persisted across app restarts. */
private fun loadLocallyAddedPatients(context: Context, ownerKey: String): List<VillagePatient> {
  val raw = context
    .getSharedPreferences(ASHA_PATIENTS_PREFS, Context.MODE_PRIVATE)
    .getString(ownerKey, null)
    ?: return emptyList()
  return runCatching {
    val array = JSONArray(raw)
    buildList {
      for (index in 0 until array.length()) {
        val item = array.getJSONObject(index)
        add(
          VillagePatient(
            id = item.optString("id"),
            name = item.optString("name"),
            age = item.optInt("age"),
            gender = item.optString("gender"),
            householdId = item.optString("householdId"),
            category = item.optString("category"),
            phone = item.optString("phone"),
            address = item.optString("address"),
            overdueTask = item.optString("overdueTask").takeIf { it.isNotBlank() },
            isHighRisk = item.optBoolean("isHighRisk"),
            photoUri = item.optString("photoUri").takeIf { it.isNotBlank() },
            bloodGroup = item.optString("bloodGroup"),
            bp = item.optString("bp"),
            weightKg = item.optString("weightKg"),
            pulseBpm = item.optInt("pulseBpm"),
            spo2Percent = item.optInt("spo2Percent"),
            lastVisitDate = item.optString("lastVisitDate")
          )
        )
      }
    }
  }.getOrDefault(emptyList())
}

private fun saveLocallyAddedPatients(
  context: Context,
  ownerKey: String,
  patients: List<VillagePatient>
) {
  val array = JSONArray().apply {
    patients.forEach { patient ->
      put(
        JSONObject().apply {
          put("id", patient.id)
          put("name", patient.name)
          put("age", patient.age)
          put("gender", patient.gender)
          put("householdId", patient.householdId)
          put("category", patient.category)
          put("phone", patient.phone)
          put("address", patient.address)
          put("overdueTask", patient.overdueTask.orEmpty())
          put("isHighRisk", patient.isHighRisk)
          put("photoUri", patient.photoUri.orEmpty())
          put("bloodGroup", patient.bloodGroup)
          put("bp", patient.bp)
          put("weightKg", patient.weightKg)
          put("pulseBpm", patient.pulseBpm)
          put("spo2Percent", patient.spo2Percent)
          put("lastVisitDate", patient.lastVisitDate)
        }
      )
    }
  }
  context.getSharedPreferences(ASHA_PATIENTS_PREFS, Context.MODE_PRIVATE)
    .edit()
    .putString(ownerKey, array.toString())
    .apply()
}

=======
  val dangerSignsChecked: Boolean
)

>>>>>>> origin/main
private fun formatMchDate(timestamp: Long?): String? =
  timestamp?.let { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(it)) }

private fun buildMchVillagePatients(snapshot: MchSnapshot, now: Long): List<VillagePatient> {
  val dangerByMother = snapshot.dangerSignChecks
    .filter { it.motherProfileId.isNotBlank() }
    .groupBy { it.motherProfileId }
  val dangerByChild = snapshot.dangerSignChecks
    .filterNot { it.childProfileId.isNullOrBlank() }
    .groupBy { it.childProfileId.orEmpty() }

  val mothers = snapshot.mothers.map { mother ->
    val visits = snapshot.ancVisits.filter { it.motherProfileId == mother.id }
    val latestVisit = visits.maxByOrNull { it.updatedAt }
    val dueVisit = visits
      .filter { it.completedAt == null && it.dueAt != null && it.dueAt <= now }
      .minByOrNull { it.dueAt ?: Long.MAX_VALUE }
    val week = mother.lmpDate?.let { MchSchedule.gestationalWeekAt(it, now) }
      ?: mother.currentGestationalWeek
    val edd = mother.edd ?: mother.lmpDate?.let(MchSchedule::expectedDeliveryDate)
    val danger = dangerByMother[mother.id].orEmpty().firstOrNull {
      it.reviewedAt == null && (it.emergencyReviewAdvised || it.signs.isNotEmpty())
    }
    VillagePatient(
      id = mother.id,
      name = mother.fullName.ifBlank { "Mother record" },
      age = 0,
      gender = "Female",
      householdId = "",
      category = "Antenatal (ANC)",
      phone = "",
      pregnancyStage = week?.let { "Week $it" },
      eddDate = formatMchDate(edd),
      overdueTask = dueVisit?.let { "ANC: ${it.title.ifBlank { it.milestoneKey }}" },
      isHighRisk = danger != null,
      highRiskReason = danger?.guidance?.ifBlank { "Danger sign review needed" },
      bloodGroup = mother.bloodGroup?.takeIf { it.isNotBlank() } ?: "Not shared",
      bp = if (latestVisit?.systolic != null && latestVisit.diastolic != null) {
        "${latestVisit.systolic}/${latestVisit.diastolic}"
      } else {
        "Not shared"
      },
      weightKg = latestVisit?.weightKg?.let { "$it kg" } ?: "Not shared",
      hemoglobin = latestVisit?.hemoglobinGdl?.let { "$it g/dL" } ?: "Not shared",
      address = listOfNotNull(
        mother.village?.takeIf { it.isNotBlank() },
        mother.ward?.takeIf { it.isNotBlank() }
      ).joinToString(", ").ifBlank { "Not shared" }
    )
  }

  val children = snapshot.children.map { child ->
    val vaccines = snapshot.vaccinations.filter { it.childProfileId == child.id }
    val growth = snapshot.growthRecords
      .filter { it.childProfileId == child.id }
      .maxByOrNull { it.measuredAt }
    val dueVaccine = vaccines
      .filter { it.administeredAt == null && it.dueAt != null && it.dueAt <= now }
      .minByOrNull { it.dueAt ?: Long.MAX_VALUE }
    val immunizations = vaccines
      .filter { it.administeredAt != null }
      .map { it.label.ifBlank { it.vaccineCode } } + vaccines
      .filter { it.administeredAt == null && it.dueAt != null && it.dueAt <= now }
      .sortedBy { it.dueAt ?: Long.MAX_VALUE }
      .map { "Due: ${it.label.ifBlank { it.vaccineCode }}" }
    val danger = dangerByChild[child.id].orEmpty().firstOrNull {
      it.reviewedAt == null && (it.emergencyReviewAdvised || it.signs.isNotEmpty())
    }
    VillagePatient(
      id = child.id,
      name = child.fullName.ifBlank { "Child record" },
      age = 0,
      gender = child.gender?.takeIf { it.isNotBlank() } ?: "Not specified",
      householdId = "",
      category = "Infant (UIP)",
      phone = "",
      overdueTask = dueVaccine?.let { "Vaccine: ${it.label.ifBlank { it.vaccineCode }}" },
      isHighRisk = danger != null,
      highRiskReason = danger?.guidance?.ifBlank { "Danger sign review needed" },
      bloodGroup = "Not shared",
      bp = "Not shared",
      weightKg = growth?.weightKg?.let { "$it kg" }
        ?: child.birthWeightKg?.let { "$it kg at birth" }
        ?: "Not shared",
      hemoglobin = "Not shared",
      address = listOfNotNull(
        child.village?.takeIf { it.isNotBlank() },
        child.ward?.takeIf { it.isNotBlank() }
      ).joinToString(", ").ifBlank { "Not shared" },
      immunizations = immunizations
    )
  }

  return mothers + children
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AshaDashboardScreen(
  ashaName: String = "ASHA worker",
  onLogout: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val repository = remember { FirebaseHealthRepository() }
  val ashaId = remember { repository.currentUserId.orEmpty() }
  LaunchedEffect(ashaId) {
    if (ashaId.isNotBlank()) {
      AshaPushTokenRegistration.syncCurrentDevice(context, ashaId)
    }
  }
  var liveSharedCases by remember { mutableStateOf<List<com.example.hackathon.data.model.SharedCase>>(emptyList()) }
  var sharedMchSnapshot by remember { mutableStateOf(MchSnapshot()) }
  var selectedLiveCase by remember { mutableStateOf<com.example.hackathon.data.model.SharedCase?>(null) }
<<<<<<< HEAD
  var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0: Roster, 1: Overdue, 2: Alerts, 3: Log Visit, 4: Area Stats
=======
  var selectedTab by remember { mutableIntStateOf(0) } // 0: Roster, 1: Overdue, 2: Alerts, 3: Log Visit, 4: Area Stats
>>>>>>> origin/main
  var showAshaAccountScreen by remember { mutableStateOf(false) }
  BackHandler(enabled = showAshaAccountScreen) { showAshaAccountScreen = false }
  var ashaProfile by remember { mutableStateOf<AshaProfile?>(null) }
  var isAshaProfileLoading by remember { mutableStateOf(false) }
  var selectedPatientForDetails by remember { mutableStateOf<VillagePatient?>(null) }

  LaunchedEffect(showAshaAccountScreen) {
    if (!showAshaAccountScreen) return@LaunchedEffect
    isAshaProfileLoading = true
    repository.fetchOwnAshaProfile().fold(
      onSuccess = { ashaProfile = it },
      onFailure = { ashaProfile = null }
    )
    isAshaProfileLoading = false
  }

<<<<<<< HEAD
  // Keep the top-header avatar in sync with the uploaded profile photo.
  LaunchedEffect(ashaId) {
    if (ashaId.isBlank() || ashaProfile?.photoDocumentId?.isNotBlank() == true) return@LaunchedEffect
    repository.fetchOwnAshaProfile().onSuccess { ashaProfile = it }
  }

=======
>>>>>>> origin/main
  DisposableEffect(ashaId) {
    if (ashaId.isBlank()) {
      Toast.makeText(context, "ASHA session is unavailable. Sign in again.", Toast.LENGTH_LONG).show()
      onDispose { }
    } else {
      val registration = repository.observeSharedCasesForAsha(
        ashaId = ashaId,
        onUpdate = { liveSharedCases = it },
        onError = { error ->
          Toast.makeText(context, "Could not load live patient updates: ${error.localizedMessage}", Toast.LENGTH_LONG).show()
        }
      )
      val mchRegistration = repository.observeSharedMchRecords(
        onUpdate = { sharedMchSnapshot = it },
        onError = { error ->
          Toast.makeText(context, "Could not load shared mother and child records: ${error.localizedMessage}", Toast.LENGTH_LONG).show()
        }
      )
      onDispose {
        registration?.remove()
        mchRegistration?.remove()
      }
    }
  }

  // Search and Filter State
<<<<<<< HEAD
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var selectedCategoryFilter by rememberSaveable { mutableStateOf("All") }
=======
  var searchQuery by remember { mutableStateOf("") }
  var selectedCategoryFilter by remember { mutableStateOf("All") }
>>>>>>> origin/main

  // Community Alerts
  val alertsList by CommunityAlertsManager.alerts.collectAsState()
  var noticeClock by remember { mutableLongStateOf(System.currentTimeMillis()) }
  val activeAlerts = alertsList.filter { it.isActionable() }
  val pendingNoticeIds = remember(alertsList, noticeClock) {
    CommunityAlertsManager.pendingNoticeAlerts().map { it.id }.toSet()
  }

  LaunchedEffect(Unit) {
    while (true) {
      delay(60_000)
      noticeClock = System.currentTimeMillis()
      CommunityAlertsManager.purgeExpired(noticeClock)
    }
  }
  var showCreateAlertDialog by remember { mutableStateOf(false) }
  var alertStep by remember { mutableIntStateOf(1) }
  var alertType by remember { mutableStateOf(AlertType.HEALTH_CAMP) }
  var alertTitle by remember { mutableStateOf("") }
  var alertMessage by remember { mutableStateOf("") }
  var alertPlace by remember { mutableStateOf("") }
  var alertDate by remember { mutableStateOf("") }
  var alertTime by remember { mutableStateOf("") }
  var alertService by remember { mutableStateOf("") }
  var alertDistrict by remember { mutableStateOf("") }
  var alertVillageOrWard by remember { mutableStateOf("") }
  var alertEndDate by remember { mutableStateOf("") }
  var isRecordingVoice by remember { mutableStateOf(false) }
  var alertVoiceFile by remember { mutableStateOf<File?>(null) }
  var alertDurationSec by remember { mutableIntStateOf(0) }

  val sharedCasePatients = liveSharedCases.filterNot { it.isRevoked }.map { sharedCase ->
    val highRisk = sharedCase.riskLevel == "CRITICAL_RED" || sharedCase.riskLevel == "HIGH"
    val latestCheckIn = sharedCase.includedCheckIns.maxByOrNull { it.timestamp }
    VillagePatient(
      id = sharedCase.id,
      name = sharedCase.patientName,
      age = sharedCase.patientAge,
      gender = sharedCase.patientGender,
      householdId = "",
      category = "Shared care case",
      phone = "",
      overdueTask = null,
      isHighRisk = highRisk,
      highRiskReason = sharedCase.chiefComplaint.takeIf { highRisk },
      pendingReminder = null,
      bloodGroup = "Not shared",
      bp = latestCheckIn?.let { "${it.systolic}/${it.diastolic}" } ?: "Not shared",
      weightKg = "Not shared",
      pulseBpm = latestCheckIn?.pulse ?: 0,
      spo2Percent = 0,
      hemoglobin = "Not shared",
      address = sharedCase.patientVillage.ifBlank { "Not shared" },
      lastVisitDate = "Not recorded",
      medications = emptyList(),
      doctorName = sharedCase.doctorName
    )
  }
  val mchPatients = buildMchVillagePatients(sharedMchSnapshot, System.currentTimeMillis())
<<<<<<< HEAD
  val visitOwnerKey = ashaVisitOwnerKey(ashaProfile, ashaName)
  val locallyAddedPatients = remember(visitOwnerKey) {
    mutableStateListOf<VillagePatient>().apply {
      addAll(loadLocallyAddedPatients(context, visitOwnerKey))
    }
  }
  val villagePatients = (sharedCasePatients + mchPatients + locallyAddedPatients).distinctBy { it.id }

  var showHealthCardScan by remember { mutableStateOf(false) }

  // Register New Patient Form
  var showRegisterDialog by remember { mutableStateOf(false) }
  var newPatientName by rememberSaveable { mutableStateOf("") }
  var newPatientAge by rememberSaveable { mutableStateOf("") }
  var newPatientGender by rememberSaveable { mutableStateOf("Not specified") }
  var newPatientCategory by rememberSaveable { mutableStateOf("Not specified") }
  var newPatientPhone by rememberSaveable { mutableStateOf("") }
  var newPatientAddress by rememberSaveable { mutableStateOf("") }

  // Visit Logging State
  var visitPatientName by rememberSaveable { mutableStateOf("") }
  var visitBp by rememberSaveable { mutableStateOf("") }
  var visitWeight by rememberSaveable { mutableStateOf("") }
  var visitPulse by rememberSaveable { mutableStateOf("") }
  var visitSpo2 by rememberSaveable { mutableStateOf("") }
  var visitIfaDistributed by rememberSaveable { mutableStateOf(false) }
  var visitDangerSignsChecked by rememberSaveable { mutableStateOf(false) }
  var visitNotes by rememberSaveable { mutableStateOf("") }
  var showVisitLoggedDialog by remember { mutableStateOf(false) }
  var lastSavedVisitName by rememberSaveable { mutableStateOf("") }
  var savedVisitCount by rememberSaveable { mutableIntStateOf(0) }
  val savedVisitLogs = remember(visitOwnerKey, showVisitLoggedDialog) {
    loadAshaVisitLogs(context, visitOwnerKey)
  }
=======
  val locallyAddedPatients = remember { mutableStateListOf<VillagePatient>() }
  val villagePatients = (sharedCasePatients + mchPatients + locallyAddedPatients).distinctBy { it.id }

  // Register New Patient Form
  var showRegisterDialog by remember { mutableStateOf(false) }
  var newPatientName by remember { mutableStateOf("") }
  var newPatientAge by remember { mutableStateOf("") }
  var newPatientGender by remember { mutableStateOf("Not specified") }
  var newPatientCategory by remember { mutableStateOf("Not specified") }
  var newPatientPhone by remember { mutableStateOf("") }
  var newPatientAddress by remember { mutableStateOf("") }

  // Visit Logging State
  var visitPatientName by remember { mutableStateOf("") }
  var visitBp by remember { mutableStateOf("") }
  var visitWeight by remember { mutableStateOf("") }
  var visitPulse by remember { mutableStateOf("") }
  var visitSpo2 by remember { mutableStateOf("") }
  var visitIfaDistributed by remember { mutableStateOf(false) }
  var visitDangerSignsChecked by remember { mutableStateOf(false) }
  var visitNotes by remember { mutableStateOf("") }
  var showVisitLoggedDialog by remember { mutableStateOf(false) }
>>>>>>> origin/main

  // Reminder State
  var reminderToastMessage by remember { mutableStateOf<String?>(null) }

  fun preparePatientReminder(patient: VillagePatient) {
    val phone = patient.phone.trim()
    if (phone.isBlank()) {
      Toast.makeText(context, "No phone number is available for this patient.", Toast.LENGTH_LONG).show()
      return
    }
    val content = patient.pendingReminder ?: patient.overdueTask ?: "Health follow-up"
    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$phone"))
      .putExtra("sms_body", "Health follow-up reminder: $content")
    try {
      context.startActivity(intent)
      reminderToastMessage = "SMS draft opened. Review and send it to deliver the reminder."
    } catch (error: Exception) {
      Toast.makeText(
        context,
        error.localizedMessage ?: "Could not open an SMS application.",
        Toast.LENGTH_LONG
      ).show()
    }
  }

<<<<<<< HEAD
  // Debounce the roster search so typing stays smooth on large village lists.
  var debouncedSearchQuery by remember { mutableStateOf("") }
  LaunchedEffect(searchQuery) {
    delay(220)
    debouncedSearchQuery = searchQuery
  }

  val filteredPatients = remember(villagePatients, selectedCategoryFilter, debouncedSearchQuery) {
    villagePatients.filter { patient ->
      val matchesCategory = when (selectedCategoryFilter) {
        "All" -> true
        "High Risk" -> patient.isHighRisk
        else -> patient.category.contains(selectedCategoryFilter, ignoreCase = true)
      }
      val matchesSearch = debouncedSearchQuery.isBlank() ||
        patient.name.contains(debouncedSearchQuery, ignoreCase = true) ||
        patient.householdId.contains(debouncedSearchQuery, ignoreCase = true) ||
        patient.category.contains(debouncedSearchQuery, ignoreCase = true) ||
        patient.address.contains(debouncedSearchQuery, ignoreCase = true)
      matchesCategory && matchesSearch
    }
  }

  val overdueList = remember(villagePatients) { villagePatients.filter { it.overdueTask != null } }
=======
  val filteredPatients = villagePatients.filter { patient ->
    val matchesCategory = when (selectedCategoryFilter) {
      "All" -> true
      "High Risk" -> patient.isHighRisk
      else -> patient.category.contains(selectedCategoryFilter, ignoreCase = true)
    }
    val matchesSearch = searchQuery.isBlank() ||
      patient.name.contains(searchQuery, ignoreCase = true) ||
      patient.householdId.contains(searchQuery, ignoreCase = true) ||
      patient.category.contains(searchQuery, ignoreCase = true) ||
      patient.address.contains(searchQuery, ignoreCase = true)
    matchesCategory && matchesSearch
  }

  val overdueList = villagePatients.filter { it.overdueTask != null }
>>>>>>> origin/main

  Box(
    modifier = modifier.fillMaxSize()
  ) {
    Scaffold(
      modifier = Modifier.fillMaxSize(),
<<<<<<< HEAD
      contentWindowInsets = WindowInsets(0.dp),
=======
>>>>>>> origin/main
      containerColor = MaterialTheme.colorScheme.background,
      topBar = {},
      bottomBar = {}
    ) { innerPadding ->
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
      ) {
        if (showAshaAccountScreen) {
          AshaProfileScreen(
            profile = ashaProfile,
            fallbackName = ashaName,
            isLoading = isAshaProfileLoading,
            rosterCount = villagePatients.size,
            onBack = { showAshaAccountScreen = false },
            onSave = { updated ->
              repository.updateOwnAshaProfile(updated).onSuccess { ashaProfile = updated }
            },
            onLogout = onLogout
          )
        } else {
          when (selectedTab) {

            // TAB 0: MODERN VILLAGE PATIENT ROSTER
            0 -> {
              LazyColumn(
<<<<<<< HEAD
                modifier = Modifier
                  .fillMaxSize()
                  .imePadding(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
=======
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 96.dp),
>>>>>>> origin/main
                verticalArrangement = Arrangement.spacedBy(12.dp)
              ) {
                item(key = "header") {
                  AshaTopHeader(
                    ashaName = ashaName,
<<<<<<< HEAD
                    onOpenAccount = { showAshaAccountScreen = true },
                    photoDocumentId = ashaProfile?.photoDocumentId.orEmpty()
=======
                    onBack = onBack,
                    onOpenAccount = { showAshaAccountScreen = true }
>>>>>>> origin/main
                  )
                }

                if (liveSharedCases.isNotEmpty()) {
                  item(key = "live_shared_cases") {
                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                      Text(
                        text = "Shared health reports",
                        fontFamily = ModernDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                      )
                      liveSharedCases.forEach { sharedCase ->
                        val isCritical = sharedCase.riskLevel == "CRITICAL_RED"
                        val riskContainer = when (sharedCase.riskLevel) {
                          "CRITICAL_RED" -> LocalHealthColors.current.dangerContainer
                          "UNASSESSED" -> MaterialTheme.colorScheme.surfaceVariant
                          else -> LocalHealthColors.current.successContainer
                        }
                        val riskColor = when (sharedCase.riskLevel) {
                          "CRITICAL_RED" -> LocalHealthColors.current.danger
                          "UNASSESSED" -> MaterialTheme.colorScheme.onSurfaceVariant
                          else -> LocalHealthColors.current.success
                        }
                        Card(
                          modifier = Modifier
                            .fillMaxWidth()
                            .scrollReveal()
                            .clickable(
                              onClick = { selectedLiveCase = sharedCase },
                              onClickLabel = "Open shared health report"
                            ),
                          shape = RoundedCornerShape(AppRadius.card),
                          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                          border = BorderStroke(
                            0.75.dp,
                            if (isCritical) {
                              LocalHealthColors.current.danger.copy(alpha = 0.5f)
                            } else {
                              MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
                            }
                          ),
                          elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                          Column(modifier = Modifier.padding(AppSpacing.md)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                              Box(
                                modifier = Modifier
                                  .size(40.dp)
                                  .clip(CircleShape)
                                  .background(
                                    if (isCritical) {
                                      LocalHealthColors.current.dangerContainer
                                    } else {
                                      MaterialTheme.colorScheme.primaryContainer
                                    }
                                  ),
                                contentAlignment = Alignment.Center
                              ) {
                                Text(
                                  text = sharedCase.patientName.take(1),
                                  fontFamily = ModernDisplayFontFamily,
                                  fontWeight = FontWeight.Bold,
                                  fontSize = 15.sp,
                                  color = if (isCritical) {
                                    LocalHealthColors.current.danger
                                  } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                  }
                                )
                              }
                              Spacer(modifier = Modifier.width(AppSpacing.sm))
                              Column(modifier = Modifier.weight(1f)) {
                                Text(
                                  text = sharedCase.patientName,
                                  fontFamily = ModernDisplayFontFamily,
                                  fontWeight = FontWeight.Bold,
                                  fontSize = 14.sp,
                                  color = MaterialTheme.colorScheme.onSurface,
                                  maxLines = 1
                                )
                                Text(
                                  text = "Patient-shared update • ${formatSharedCaseRange(sharedCase.rangeStart, sharedCase.rangeEnd)}",
                                  fontFamily = ModernDisplayFontFamily,
                                  fontSize = 11.sp,
                                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                                  maxLines = 1
                                )
                              }
                              Spacer(modifier = Modifier.width(AppSpacing.xs))
                              Surface(
                                color = riskContainer,
                                shape = RoundedCornerShape(AppRadius.control),
                                border = BorderStroke(0.75.dp, riskColor.copy(alpha = 0.4f))
                              ) {
                                Text(
                                  text = when (sharedCase.riskLevel) {
                                    "CRITICAL_RED" -> "Priority Red"
                                    "UNASSESSED" -> "Not assessed"
                                    else -> "Normal"
                                  },
                                  fontFamily = ModernDisplayFontFamily,
                                  fontWeight = FontWeight.Bold,
                                  fontSize = 10.sp,
                                  color = riskColor,
                                  maxLines = 1,
                                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                              }
                            }

                            Spacer(modifier = Modifier.height(AppSpacing.sm))
                            Surface(
                              color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                              shape = RoundedCornerShape(AppRadius.control),
                              border = BorderStroke(
                                0.75.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                              ),
                              tonalElevation = 0.dp,
                              modifier = Modifier.fillMaxWidth()
                            ) {
                              Text(
                                text = sharedCase.chiefComplaint.ifBlank { "Health summary shared with the care team." },
                                fontFamily = ModernDisplayFontFamily,
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(AppSpacing.md)
                              )
                            }

                            Spacer(modifier = Modifier.height(AppSpacing.sm))
                            Button(
                              onClick = { selectedLiveCase = sharedCase },
                              shape = RoundedCornerShape(AppRadius.control),
                              colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                              ),
                              modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
                            ) {
                              Text(
                                "View report & send prescription",
                                fontFamily = ModernDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                              )
                            }
                            if (sharedCase.sharedLatitude != null && sharedCase.sharedLongitude != null) {
                              val mapUri = Uri.parse(
                                "https://maps.google.com/?q=${sharedCase.sharedLatitude},${sharedCase.sharedLongitude}"
                              )
                              Spacer(modifier = Modifier.height(AppSpacing.xs))
                              OutlinedButton(
                                onClick = {
                                  runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, mapUri)) }
                                    .onFailure {
                                      Toast.makeText(context, "No map app is available to open this location.", Toast.LENGTH_LONG).show()
                                    }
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
                                modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
                              ) {
                                Text(
                                  "Open patient-shared map location",
                                  fontFamily = ModernDisplayFontFamily,
                                  fontWeight = FontWeight.Bold,
                                  fontSize = 12.5.sp
                                )
                              }
                            }
                          }
                        }
                      }
                    }
                  }
                }

                // Ambient Village GPS Beacon Banner
                item(key = "proximity_beacon") {
                  Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                  ) {
                    Row(
                      modifier = Modifier.padding(14.dp),
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Box(
                        modifier = Modifier
                          .size(38.dp)
                          .clip(CircleShape)
                          .background(MaterialTheme.colorScheme.secondary),
                        contentAlignment = Alignment.Center
                      ) {
                        Icon(Icons.Default.LocationOn, null, tint = MaterialTheme.colorScheme.onSecondary, modifier = Modifier.size(20.dp))
                      }
                      Spacer(modifier = Modifier.width(12.dp))
                      Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                          Text(
                            text = "Shared case roster",
                            fontFamily = ModernDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.secondary
                          )
                          Spacer(modifier = Modifier.width(6.dp))
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                          text = "${villagePatients.size} records in roster • ${villagePatients.count { it.isHighRisk }} high-priority",
                          fontFamily = ModernDisplayFontFamily,
                          fontSize = 11.sp,
                          color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                      }
                    }
                  }
                }

                // Quick Reminder Alert Banner (when triggered)
                if (reminderToastMessage != null) {
                  item(key = "reminder_banner") {
                    reminderToastMessage?.let { msg ->
                      Surface(
                        color = LocalHealthColors.current.successContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, LocalHealthColors.current.success),
                        modifier = Modifier.fillMaxWidth()
                      ) {
                        Row(
                          modifier = Modifier.padding(12.dp),
                          verticalAlignment = Alignment.CenterVertically
                        ) {
                          Icon(Icons.Default.CheckCircle, null, tint = LocalHealthColors.current.success, modifier = Modifier.size(18.dp))
                          Spacer(modifier = Modifier.width(8.dp))
                          Text(
                            text = msg,
                            fontFamily = ModernDisplayFontFamily,
                            fontSize = 12.sp,
                            color = LocalHealthColors.current.success,
                            fontWeight = FontWeight.Bold
                          )
                        }
                      }
                    }
                  }
                }

                // Search Bar & Register Button
                item(key = "search_and_register") {
                  Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Column(modifier = Modifier.weight(1f)) {
                        Text(
                          text = "Village Patient Roster",
                          fontFamily = ModernDisplayFontFamily,
                          fontWeight = FontWeight.Bold,
                          fontSize = 18.sp,
                          color = MaterialTheme.colorScheme.onSurface,
                          maxLines = 1,
                          softWrap = false,
                          overflow = TextOverflow.Ellipsis
                        )
                        Text(
                          text = "${filteredPatients.size} records currently in view",
                          fontFamily = ModernDisplayFontFamily,
                          fontSize = 11.5.sp,
                          color = MaterialTheme.colorScheme.onSurfaceVariant,
                          maxLines = 1,
                          softWrap = false,
                          overflow = TextOverflow.Ellipsis
                        )
                      }

                      Button(
                        onClick = { showRegisterDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                      ) {
<<<<<<< HEAD
                        coil.compose.AsyncImage(
                          model = "file:///android_asset/add_medicine.png",
                          contentDescription = null,
                          contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                          modifier = Modifier.size(16.dp)
                        )
=======
                        Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
>>>>>>> origin/main
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                          "Register",
                          fontFamily = ModernDisplayFontFamily,
                          fontSize = 11.5.sp,
                          fontWeight = FontWeight.Bold,
                          maxLines = 1,
                          softWrap = false,
                          overflow = TextOverflow.Ellipsis
                        )
                      }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                      value = searchQuery,
                      onValueChange = { searchQuery = it },
                      placeholder = { Text("Search patient name, HH id, condition...", fontFamily = ModernDisplayFontFamily, fontSize = 12.5.sp) },
                      leadingIcon = { Icon(Icons.Default.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                      trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                          IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                              imageVector = Icons.Default.Close,
                              contentDescription = "Clear search",
                              modifier = Modifier.size(16.dp)
                            )
                          }
                        }
                      },
                      modifier = Modifier.fillMaxWidth(),
                      shape = RoundedCornerShape(14.dp),
                      singleLine = true,
                      colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.secondary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                      )
                    )
<<<<<<< HEAD

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                      onClick = { showHealthCardScan = true },
                      shape = RoundedCornerShape(12.dp),
                      modifier = Modifier.fillMaxWidth().height(42.dp)
                    ) {
                      Icon(
                        imageVector = Icons.Default.QrCode,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                      )
                      Spacer(modifier = Modifier.width(8.dp))
                      Text(
                        text = "Scan a patient health card",
                        fontFamily = ModernDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                      )
                    }
=======
>>>>>>> origin/main
                  }
                }

                // Category Filter Chips
                item(key = "category_chips") {
                  val categories = listOf(
                    "All" to villagePatients.size,
                    "Antenatal (ANC)" to villagePatients.count { it.category.contains("Antenatal") },
                    "Infant (UIP)" to villagePatients.count { it.category.contains("Infant") },
                    "Elderly / NCD" to villagePatients.count { it.category.contains("Elderly") },
                    "High Risk" to villagePatients.count { it.isHighRisk }
                  )
                  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { (cat, count) ->
                      val isSelected = selectedCategoryFilter == cat
                      FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategoryFilter = cat },
                        label = {
                          Text(
                            text = "$cat ($count)",
                            fontFamily = ModernDisplayFontFamily,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                          )
                        },
                        shape = RoundedCornerShape(percent = 50),
                        colors = FilterChipDefaults.filterChipColors(
                          selectedContainerColor = MaterialTheme.colorScheme.secondary,
                          selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                        )
                      )
                    }
                  }
                }

                // Empty State
                if (filteredPatients.isEmpty()) {
                  item(key = "empty_roster") {
                    Box(
                      modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                      contentAlignment = Alignment.Center
                    ) {
                      Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.People, null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(44.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                          text = "No matching patient records found",
                          fontFamily = ModernDisplayFontFamily,
                          fontWeight = FontWeight.Bold,
                          fontSize = 14.sp,
                          color = MaterialTheme.colorScheme.onSurface
                        )
                      }
                    }
                  }
                }

                // Modern Patient Cards
                items(filteredPatients, key = { it.id }) { patient ->
                  Card(
                    modifier = Modifier.fillMaxWidth().scrollReveal(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                      1.2.dp,
                      if (patient.isHighRisk) LocalHealthColors.current.danger.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
                    )
                  ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                      // Top Row: Avatar + Name + Household ID & Category Badge
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                      ) {
                        Row(
                          verticalAlignment = Alignment.CenterVertically,
                          modifier = Modifier.weight(1f)
                        ) {
                          Box(
                            modifier = Modifier
                              .size(44.dp)
                              .clip(CircleShape)
                              .border(
                                1.5.dp,
                                if (patient.isHighRisk) LocalHealthColors.current.danger else MaterialTheme.colorScheme.secondary,
                                CircleShape
                              ),
                            contentAlignment = Alignment.Center
                          ) {
                            PatientAvatarView(photoUri = patient.photoUri, name = patient.name, gender = patient.gender, size = 44.dp)
                          }
                          Spacer(modifier = Modifier.width(10.dp))
                          Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                              Text(
                                text = patient.name,
                                fontFamily = ModernDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                              )
                              if (patient.isHighRisk) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(color = LocalHealthColors.current.danger, shape = RoundedCornerShape(4.dp)) {
                                  Text(
                                    text = "HIGH RISK",
                                    color = LocalHealthColors.current.onDanger,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                  )
                                }
                              }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                              Surface(
                                modifier = Modifier.widthIn(max = 80.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(4.dp)
                              ) {
                                Text(
                                  text = patient.householdId,
                                  fontFamily = ModernDisplayFontFamily,
                                  fontSize = 10.5.sp,
                                  fontWeight = FontWeight.Bold,
                                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                                  maxLines = 1,
                                  overflow = TextOverflow.Ellipsis,
                                  modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                              }
                              Spacer(modifier = Modifier.width(6.dp))
                              Text(
                                text = "${patient.age.takeIf { it > 0 }?.let { "${it}y" } ?: "Age not shared"} • ${patient.gender.ifBlank { "Gender not shared" }}",
                                fontFamily = ModernDisplayFontFamily,
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                              )
                            }
                            Text(
                              text = "Blood: ${patient.bloodGroup.ifBlank { "Not shared" }}",
                              fontFamily = ModernDisplayFontFamily,
                              fontSize = 11.5.sp,
                              color = MaterialTheme.colorScheme.onSurfaceVariant,
                              maxLines = 1,
                              overflow = TextOverflow.Ellipsis
                            )
                          }
                        }

                        // Category Pill
                        Surface(
                          modifier = Modifier.widthIn(max = 110.dp),
                          color = when {
                            patient.category.contains("Antenatal") -> MaterialTheme.colorScheme.primaryContainer
                            patient.category.contains("Infant") -> MaterialTheme.colorScheme.secondaryContainer
                            else -> MaterialTheme.colorScheme.tertiaryContainer
                          },
                          shape = RoundedCornerShape(percent = 50)
                        ) {
                          Text(
                            text = patient.category,
                            fontFamily = ModernDisplayFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = when {
                              patient.category.contains("Antenatal") -> MaterialTheme.colorScheme.onPrimaryContainer
                              patient.category.contains("Infant") -> MaterialTheme.colorScheme.onSecondaryContainer
                              else -> MaterialTheme.colorScheme.onTertiaryContainer
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                          )
                        }
                      }

                      // Category Clinical Highlights
                      if (patient.pregnancyStage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
                          shape = RoundedCornerShape(10.dp),
                          modifier = Modifier.fillMaxWidth()
                        ) {
                          Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                          ) {
                            Icon(Icons.Default.PregnantWoman, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                              text = "${patient.pregnancyStage} • EDD: ${patient.eddDate ?: "TBD"}",
                              fontFamily = ModernDisplayFontFamily,
                              fontSize = 11.5.sp,
                              fontWeight = FontWeight.Bold,
                              color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                          }
                        }
                      }

                      // High Risk Alert Strip
                      if (patient.isHighRisk && patient.highRiskReason != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                          color = LocalHealthColors.current.dangerContainer,
                          shape = RoundedCornerShape(10.dp),
                          border = BorderStroke(1.dp, LocalHealthColors.current.danger.copy(alpha = 0.3f)),
                          modifier = Modifier.fillMaxWidth()
                        ) {
                          Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                          ) {
                            Icon(Icons.Default.Warning, null, tint = LocalHealthColors.current.danger, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                              text = patient.highRiskReason,
                              fontFamily = ModernDisplayFontFamily,
                              fontSize = 12.sp,
                              fontWeight = FontWeight.SemiBold,
                              color = LocalHealthColors.current.danger
                            )
                          }
                        }
                      }

                      // Overdue Task Strip
                      if (patient.overdueTask != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                          color = LocalHealthColors.current.warningContainer,
                          shape = RoundedCornerShape(10.dp),
                          border = BorderStroke(1.dp, LocalHealthColors.current.warning.copy(alpha = 0.3f)),
                          modifier = Modifier.fillMaxWidth()
                        ) {
                          Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                          ) {
                            Icon(Icons.Default.NotificationsActive, null, tint = LocalHealthColors.current.warning, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                              text = patient.overdueTask,
                              fontFamily = ModernDisplayFontFamily,
                              fontSize = 12.sp,
                              fontWeight = FontWeight.Bold,
                              color = LocalHealthColors.current.warning
                            )
                          }
                        }
                      }

                      // Key Vitals Ribbon
                      Spacer(modifier = Modifier.height(10.dp))
                      Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                      ) {
                        Column(
                          modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                          verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                              text = "BP: ${patient.bp.ifBlank { "Not shared" }}",
                              modifier = Modifier.weight(1f),
                              fontFamily = ModernDisplayFontFamily,
                              fontSize = 12.sp,
                              fontWeight = FontWeight.SemiBold,
                              color = MaterialTheme.colorScheme.onSurface,
                              maxLines = 1,
                              overflow = TextOverflow.Ellipsis
                            )
                            Text(
                              text = "Wt: ${patient.weightKg.ifBlank { "Not shared" }}",
                              modifier = Modifier.weight(1f),
                              fontFamily = ModernDisplayFontFamily,
                              fontSize = 12.sp,
                              color = MaterialTheme.colorScheme.onSurfaceVariant,
                              maxLines = 1,
                              overflow = TextOverflow.Ellipsis
                            )
                          }
                          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                              text = "SpO2: ${patient.spo2Percent.takeIf { it > 0 }?.let { "$it%" } ?: "Not shared"}",
                              modifier = Modifier.weight(1f),
                              fontFamily = ModernDisplayFontFamily,
                              fontSize = 12.sp,
                              color = MaterialTheme.colorScheme.onSurfaceVariant,
                              maxLines = 1,
                              overflow = TextOverflow.Ellipsis
                            )
                            Text(
                              text = "Visited: ${patient.lastVisitDate.ifBlank { "Not recorded" }}",
                              modifier = Modifier.weight(1f),
                              fontFamily = ModernDisplayFontFamily,
                              fontSize = 12.sp,
                              color = MaterialTheme.colorScheme.onSurfaceVariant,
                              maxLines = 1,
                              overflow = TextOverflow.Ellipsis
                            )
                          }
                        }
                      }

                      Spacer(modifier = Modifier.height(12.dp))

                      // Action Buttons Row
                      Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                      ) {
                        Row(
                          modifier = Modifier.fillMaxWidth(),
                          horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                          Button(
                            onClick = { preparePatientReminder(patient) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(48.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                          ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                              text = "Prepare Reminder",
                              fontFamily = ModernDisplayFontFamily,
                              fontSize = 12.sp,
                              fontWeight = FontWeight.Bold,
                              maxLines = 1,
                              overflow = TextOverflow.Ellipsis
                            )
                          }

                          OutlinedButton(
                            onClick = {
                              visitPatientName = patient.name
                              visitBp = patient.bp.replace(" mmHg", "")
                              visitWeight = patient.weightKg
                              visitPulse = patient.pulseBpm.takeIf { it > 0 }?.let { "$it bpm" }.orEmpty()
                              visitSpo2 = patient.spo2Percent.takeIf { it > 0 }?.let { "$it%" }.orEmpty()
                              selectedTab = 3
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
                            modifier = Modifier.weight(1f).height(48.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                          ) {
                            Icon(Icons.Default.EditNote, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                              "Log Visit",
                              fontFamily = ModernDisplayFontFamily,
                              fontSize = 12.sp,
                              color = MaterialTheme.colorScheme.secondary,
                              fontWeight = FontWeight.Bold,
                              maxLines = 1,
                              overflow = TextOverflow.Ellipsis
                            )
                          }
                        }

                        Row(
                          modifier = Modifier.fillMaxWidth(),
                          horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                          Button(
                            onClick = { selectedPatientForDetails = patient },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(48.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                          ) {
                            Text("Details", fontFamily = ModernDisplayFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                          }

                          OutlinedButton(
                            enabled = patient.phone.isNotBlank(),
                            onClick = {
                              val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${patient.phone}"))
                              context.startActivity(intent)
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(48.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                          ) {
                            Icon(Icons.Default.Call, contentDescription = null, tint = LocalHealthColors.current.success, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Call", fontFamily = ModernDisplayFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                          }
                        }
                      }
                    }
                  }
                }
              }
            }

            // TAB 1: OVERDUE CASES TRACKER
            1 -> {
              LazyColumn(
<<<<<<< HEAD
                modifier = Modifier
                  .fillMaxSize()
                  .imePadding(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
=======
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 96.dp),
>>>>>>> origin/main
                verticalArrangement = Arrangement.spacedBy(12.dp)
              ) {
                item(key = "overdue_header") {
                  AshaTopHeader(
                    ashaName = ashaName,
<<<<<<< HEAD
                    onOpenAccount = { showAshaAccountScreen = true },
                    photoDocumentId = ashaProfile?.photoDocumentId.orEmpty()
=======
                    onBack = onBack,
                    onOpenAccount = { showAshaAccountScreen = true }
>>>>>>> origin/main
                  )
                }

                item(key = "overdue_banner") {
                  Surface(
                    color = LocalHealthColors.current.dangerContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, LocalHealthColors.current.danger.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                  ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.NotificationsActive, null, tint = LocalHealthColors.current.danger, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                          text = "Overdue Village Cases (${overdueList.size})",
                          fontFamily = ModernDisplayFontFamily,
                          fontWeight = FontWeight.Bold,
                          fontSize = 16.sp,
                          color = LocalHealthColors.current.danger
                        )
                      }
                      Spacer(modifier = Modifier.height(4.dp))
                      Text(
                        text = "Immediate outreach required for missed antenatal checkups and childhood immunizations.",
                        fontFamily = ModernDisplayFontFamily,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                      )
                    }
                  }
                }

                items(overdueList, key = { it.id }) { patient ->
                  Card(
                    modifier = Modifier.fillMaxWidth().scrollReveal(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.2.dp, LocalHealthColors.current.danger.copy(alpha = 0.5f))
                  ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                      ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                          PatientAvatarView(photoUri = patient.photoUri, name = patient.name, gender = patient.gender, size = 42.dp)
                          Spacer(modifier = Modifier.width(10.dp))
                          Column {
                            Text(
                              text = patient.name,
                              fontFamily = ModernDisplayFontFamily,
                              fontWeight = FontWeight.Bold,
                              fontSize = 15.sp,
                              color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                              text = "${patient.householdId} • ${patient.category}",
                              fontFamily = ModernDisplayFontFamily,
                              fontSize = 11.sp,
                              color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                          }
                        }

                        Surface(color = LocalHealthColors.current.dangerContainer, shape = RoundedCornerShape(6.dp)) {
                          Text(
                            text = "ACTION DUE",
                            fontFamily = ModernDisplayFontFamily,
                            color = LocalHealthColors.current.danger,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                          )
                        }
                      }

                      Spacer(modifier = Modifier.height(10.dp))

                      Surface(
                        color = LocalHealthColors.current.dangerContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                      ) {
                        Text(
                          text = patient.overdueTask ?: "Overdue follow-up",
                          fontFamily = ModernDisplayFontFamily,
                          color = LocalHealthColors.current.danger,
                          fontSize = 12.5.sp,
                          fontWeight = FontWeight.Bold,
                          modifier = Modifier.padding(10.dp)
                        )
                      }

                      Spacer(modifier = Modifier.height(6.dp))
                      Text(
                        text = "Address: ${patient.address} • Last Visited: ${patient.lastVisitDate}",
                        fontFamily = ModernDisplayFontFamily,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                      )

                      Spacer(modifier = Modifier.height(14.dp))

                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                      ) {
                        Button(
                          onClick = {
                            preparePatientReminder(patient)
                          },
                          colors = ButtonDefaults.buttonColors(
                            containerColor = LocalHealthColors.current.warning
                          ),
                          shape = RoundedCornerShape(10.dp),
                          modifier = Modifier.weight(1.2f),
                          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                        ) {
                          Icon(Icons.Default.NotificationsActive, null, modifier = Modifier.size(15.dp))
                          Spacer(modifier = Modifier.width(4.dp))
                          Text("Prepare SMS", fontFamily = ModernDisplayFontFamily, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                          onClick = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${patient.phone}"))
                            context.startActivity(intent)
                          },
                          enabled = patient.phone.isNotBlank(),
                          colors = ButtonDefaults.buttonColors(containerColor = LocalHealthColors.current.success),
                          shape = RoundedCornerShape(10.dp),
                          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                          Icon(Icons.Default.Call, null, modifier = Modifier.size(15.dp))
                          Spacer(modifier = Modifier.width(4.dp))
                          Text("Call", fontFamily = ModernDisplayFontFamily, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                          onClick = { selectedPatientForDetails = patient },
                          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                          shape = RoundedCornerShape(10.dp),
                          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                          Text("Details", fontFamily = ModernDisplayFontFamily, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        }
                      }
                    }
                  }
                }
              }
            }

            // TAB 2: VOICE-FIRST COMMUNITY ALERTS
            2 -> {
              LazyColumn(
<<<<<<< HEAD
                modifier = Modifier
                  .fillMaxSize()
                  .imePadding(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
=======
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 96.dp),
>>>>>>> origin/main
                verticalArrangement = Arrangement.spacedBy(12.dp)
              ) {
                item(key = "alerts_header") {
                  AshaTopHeader(
                    ashaName = ashaName,
<<<<<<< HEAD
                    onOpenAccount = { showAshaAccountScreen = true },
                    photoDocumentId = ashaProfile?.photoDocumentId.orEmpty()
=======
                    onBack = onBack,
                    onOpenAccount = { showAshaAccountScreen = true }
>>>>>>> origin/main
                  )
                }

                item(key = "alerts_title_row") {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Column {
                      Text(
                        text = "Village Voice Alerts",
                        fontFamily = ModernDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                      )
                      Text(
                        text = "Create health camp and advisory notices for the care team. Delivery to phones is not confirmed here.",
                        fontFamily = ModernDisplayFontFamily,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                      )
                    }

                    Button(
                      onClick = {
                        if (CommunityAlertsManager.canAshaPostAlert(ashaId)) {
                          alertStep = 1
                          alertType = AlertType.HEALTH_CAMP
                          alertTitle = ""
                          alertMessage = ""
                          alertPlace = ""
                          alertDate = ""
                          alertTime = ""
                          alertService = ""
                          alertDistrict = ""
                          alertVillageOrWard = ""
                          alertEndDate = ""
                          alertVoiceFile = null
                          alertDurationSec = 0
                          showCreateAlertDialog = true
                        } else {
                          Toast.makeText(context, "Daily alert limit reached (Max 5/day)", Toast.LENGTH_SHORT).show()
                        }
                      },
                      colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                      shape = RoundedCornerShape(10.dp),
                      contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                      Icon(Icons.Default.Campaign, null, modifier = Modifier.size(16.dp))
                      Spacer(modifier = Modifier.width(6.dp))
                      Text("New Alert", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                  }
                }

                items(activeAlerts, key = { it.id }) { alert ->
                  Card(
                    modifier = Modifier.fillMaxWidth().scrollReveal(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                  ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                      ) {
                        Column(modifier = Modifier.weight(1f)) {
                          Text(
                            text = alert.title,
                            fontFamily = ModernDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                          )
                          Spacer(modifier = Modifier.height(2.dp))
                          Text(
                            text = "${alert.place} • ${alert.eventDate}",
                            fontFamily = ModernDisplayFontFamily,
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.SemiBold
                          )
                          Text(
                            text = CommunityAlertsManager.expiryCountdown(alert.validUntil),
                            fontFamily = ModernDisplayFontFamily,
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                          )
                        }

                        Surface(
                          color = when (alert.status) {
                            AlertStatus.PUBLISHED -> LocalHealthColors.current.successContainer
                            AlertStatus.PENDING_APPROVAL -> LocalHealthColors.current.warningContainer
                            AlertStatus.RECALLED -> MaterialTheme.colorScheme.surfaceVariant
                            AlertStatus.EXPIRED -> MaterialTheme.colorScheme.surfaceVariant
                          },
                          shape = RoundedCornerShape(6.dp)
                        ) {
                          Text(
                            text = when (alert.status) {
                              AlertStatus.PUBLISHED -> "LIVE"
                              AlertStatus.PENDING_APPROVAL -> "Doctor Review"
                              AlertStatus.RECALLED -> "Recalled"
                              AlertStatus.EXPIRED -> "Expired"
                            },
                            fontFamily = ModernDisplayFontFamily,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (alert.status) {
                              AlertStatus.PUBLISHED -> LocalHealthColors.current.success
                              AlertStatus.PENDING_APPROVAL -> LocalHealthColors.current.warning
                              AlertStatus.RECALLED -> MaterialTheme.colorScheme.onSurfaceVariant
                              AlertStatus.EXPIRED -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                          )
                        }
                      }

                      Spacer(modifier = Modifier.height(8.dp))
                      Text(
                        text = alert.messageText,
                        fontFamily = ModernDisplayFontFamily,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                      )

                      Spacer(modifier = Modifier.height(10.dp))

                      // Reach information: only show a ratio when real delivery receipts exist.
                      Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                      ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                          val hasDeliveryReceipts = alert.deliveredDeviceCount > 0
                          Text(
                            text = when {
                              alert.id in pendingNoticeIds -> "Pending upload"
                              hasDeliveryReceipts -> "Reported reach: ${alert.heardCount} of ${alert.deliveredDeviceCount} receipts"
                              alert.heardCount > 0 -> "Reported reach: ${alert.heardCount}"
                              else -> "No delivery receipts available"
                            },
                            fontFamily = ModernDisplayFontFamily,
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                          )
                          if (hasDeliveryReceipts) {
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                              progress = { (alert.heardCount.toFloat() / alert.deliveredDeviceCount).coerceIn(0f, 1f) },
                              modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(percent = 50)),
                              color = MaterialTheme.colorScheme.secondary,
                              trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                            )
                          }
                        }
                      }

                      Spacer(modifier = Modifier.height(12.dp))

                      Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                      ) {
                        Button(
                          onClick = {
                            val audioRes = CommunityAlertsManager.resolveAudioPlayback(alert, "mni")
                            LocaleManager.speakAloud(context, alert.messageText, R.raw.welcome_en)
                            Toast.makeText(context, audioRes.explanation, Toast.LENGTH_SHORT).show()
                          },
                          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                          shape = RoundedCornerShape(10.dp),
                          modifier = Modifier.weight(1f)
                        ) {
                          Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(16.dp))
                          Spacer(modifier = Modifier.width(4.dp))
                          Text("Listen Audio", fontFamily = ModernDisplayFontFamily, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                        }

                        if (alert.status == AlertStatus.PUBLISHED) {
                          OutlinedButton(
                            onClick = {
                              CommunityAlertsManager.recallAlert(alert.id)
                              Toast.makeText(context, "Alert recalled on this device. The update will retry when connected.", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, LocalHealthColors.current.danger)
                          ) {
                            Text("Recall Alert", fontFamily = ModernDisplayFontFamily, fontSize = 11.5.sp, color = LocalHealthColors.current.danger, fontWeight = FontWeight.Bold)
                          }
                        }
                      }
                    }
                  }
                }
              }
            }

            // TAB 3: OFFLINE HOME VISIT LOGGING
            3 -> {
              Column(
                modifier = Modifier
                  .fillMaxSize()
                  .verticalScroll(rememberScrollState())
<<<<<<< HEAD
                  .imePadding()
                  .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 8.dp)
              ) {
                AshaTopHeader(
                  ashaName = ashaName,
                    onOpenAccount = { showAshaAccountScreen = true },
                    photoDocumentId = ashaProfile?.photoDocumentId.orEmpty()
                )

                Text("Log Home Visit", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(
                  if (savedVisitLogs.isEmpty()) {
                    "Record observations and vitals. Saved visits stay on this device."
                  } else {
                    "${savedVisitLogs.size} visit${if (savedVisitLogs.size == 1) "" else "s"} saved on this device."
                  },
                  fontFamily = ModernDisplayFontFamily,
                  fontSize = 11.5.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
=======
                  .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 8.dp)
              ) {
                AshaTopHeader(
                  ashaName = ashaName,
                  onBack = onBack,
                    onOpenAccount = { showAshaAccountScreen = true }
                )

                Text("Log Home Visit (Draft Only)", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
                Text("Draft observations and vitals in this session. Nothing is saved or sent in this build.", fontFamily = ModernDisplayFontFamily, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
>>>>>>> origin/main

                Spacer(modifier = Modifier.height(14.dp))

                Card(
                  modifier = Modifier.fillMaxWidth().scrollReveal(),
                  shape = RoundedCornerShape(18.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                  Column(modifier = Modifier.padding(18.dp)) {
                    Text("Select Patient:", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      items(villagePatients) { p ->
                        val isSelected = visitPatientName == p.name
                        Surface(
                          color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                          shape = RoundedCornerShape(percent = 50),
                          modifier = Modifier.clickable {
                            visitPatientName = p.name
                            visitBp = p.bp.replace(" mmHg", "")
                            visitWeight = p.weightKg
                            visitPulse = p.pulseBpm.takeIf { it > 0 }?.let { "$it bpm" }.orEmpty()
                            visitSpo2 = p.spo2Percent.takeIf { it > 0 }?.let { "$it%" }.orEmpty()
                          }
                        ) {
                          Text(
                            text = p.name,
                            fontFamily = ModernDisplayFontFamily,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                          )
                        }
                      }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                      value = visitPatientName,
                      onValueChange = { visitPatientName = it },
                      label = { Text("Patient Name") },
                      modifier = Modifier.fillMaxWidth(),
                      shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                      OutlinedTextField(
                        value = visitBp,
                        onValueChange = { visitBp = it },
                        label = { Text("Blood Pressure") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                      )
                      OutlinedTextField(
                        value = visitWeight,
                        onValueChange = { visitWeight = it },
                        label = { Text("Weight") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                      )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                      OutlinedTextField(
                        value = visitPulse,
                        onValueChange = { visitPulse = it },
                        label = { Text("Pulse / Heart Rate") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                      )
                      OutlinedTextField(
                        value = visitSpo2,
                        onValueChange = { visitSpo2 = it },
                        label = { Text("SpO2 %") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                      )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                      shape = RoundedCornerShape(12.dp),
                      modifier = Modifier.fillMaxWidth()
                    ) {
                      Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                          modifier = Modifier.fillMaxWidth(),
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                          Text("IFA Tablets Distributed (30 Days)", fontFamily = ModernDisplayFontFamily, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                          Checkbox(
                            checked = visitIfaDistributed,
                            onCheckedChange = { visitIfaDistributed = it }
                          )
                        }

                        Row(
                          modifier = Modifier.fillMaxWidth(),
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                          Text("Maternal/Infant Danger Signs Screened", fontFamily = ModernDisplayFontFamily, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                          Checkbox(
                            checked = visitDangerSignsChecked,
                            onCheckedChange = { visitDangerSignsChecked = it }
                          )
                        }
                      }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                      value = visitNotes,
                      onValueChange = { visitNotes = it },
                      label = { Text("Visit Notes / Advice Given") },
                      modifier = Modifier.fillMaxWidth(),
                      shape = RoundedCornerShape(12.dp),
                      maxLines = 3
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
<<<<<<< HEAD
                      onClick = {
                        if (visitPatientName.isBlank()) {
                          Toast.makeText(context, "Select or enter a patient before saving the visit.", Toast.LENGTH_SHORT).show()
                        } else {
                          val log = AshaVisitLog(
                            patientName = visitPatientName.trim(),
                            date = SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.getDefault()).format(Date()),
                            notes = visitNotes.trim(),
                            bp = visitBp.trim(),
                            weight = visitWeight.trim(),
                            ifaDistributed = visitIfaDistributed,
                            dangerSignsChecked = visitDangerSignsChecked,
                            pulse = visitPulse.trim(),
                            spo2 = visitSpo2.trim()
                          )
                          saveAshaVisitLog(context, visitOwnerKey, log)
                          lastSavedVisitName = log.patientName
                          savedVisitCount = loadAshaVisitLogs(context, visitOwnerKey).size
                          showVisitLoggedDialog = true
                        }
                      },
=======
                      onClick = { showVisitLoggedDialog = true },
>>>>>>> origin/main
                      colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                      modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                      shape = RoundedCornerShape(12.dp)
                    ) {
<<<<<<< HEAD
                      Text("Save Visit Log", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
=======
                      Text("Review Visit Draft", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp)
>>>>>>> origin/main
                    }
                  }
                }
                Spacer(modifier = Modifier.height(96.dp))
              }
            }

            // TAB 4: WEEKLY AREA HEALTH SURVEILLANCE & STATS
            4 -> {
              Column(
                modifier = Modifier
                  .fillMaxSize()
                  .verticalScroll(rememberScrollState())
<<<<<<< HEAD
                  .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 8.dp)
              ) {
                AshaTopHeader(
                  ashaName = ashaName,
                    onOpenAccount = { showAshaAccountScreen = true },
                    photoDocumentId = ashaProfile?.photoDocumentId.orEmpty()
=======
                  .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 8.dp)
              ) {
                AshaTopHeader(
                  ashaName = ashaName,
                  onBack = onBack,
                    onOpenAccount = { showAshaAccountScreen = true }
>>>>>>> origin/main
                )

                Text("Area Health Surveillance & Stats", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
                Text("Metrics from cases shared with your account", fontFamily = ModernDisplayFontFamily, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Spacer(modifier = Modifier.height(14.dp))

                // KPI Metric Cards
                val stats = listOf(
                  Triple("Records in roster", villagePatients.size.toString(), MaterialTheme.colorScheme.secondary),
                  Triple("High-priority shared cases", villagePatients.count { it.isHighRisk }.toString(), LocalHealthColors.current.warning),
                  Triple("ANC visits", sharedMchSnapshot.ancVisits.count { it.completedAt != null }.toString(), MaterialTheme.colorScheme.primary),
                  Triple("Vaccination records", sharedMchSnapshot.vaccinations.count { it.administeredAt != null }.toString(), LocalHealthColors.current.success)
                )

                stats.forEach { (label, value, color) ->
                  Card(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(vertical = 4.dp)
                      .scrollReveal(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                  ) {
                    Row(
                      modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Column {
                        Text(label, fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Medium, fontSize = 13.5.sp, color = MaterialTheme.colorScheme.onSurface)
                        Text("Based on records currently shared with you.", fontFamily = ModernDisplayFontFamily, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                      }
                      Text(value, fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = color)
                    }
                  }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Village Surveillance Indicator
                Card(
                  modifier = Modifier.fillMaxWidth().scrollReveal(),
                  shape = RoundedCornerShape(16.dp),
                  colors = CardDefaults.cardColors(containerColor = LocalHealthColors.current.successContainer.copy(alpha = 0.5f)),
                  border = BorderStroke(1.dp, LocalHealthColors.current.success.copy(alpha = 0.4f))
                ) {
                  Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Icon(Icons.Default.CheckCircle, null, tint = LocalHealthColors.current.success, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                      Text(
                        text = "Disease surveillance data",
                        fontFamily = ModernDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = LocalHealthColors.current.success
                      )
                      Text(
                        text = "No surveillance reports are available for this account.",
                        fontFamily = ModernDisplayFontFamily,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                      )
                    }
                  }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Monthly Incentive Tracker Card
                Card(
                  modifier = Modifier.fillMaxWidth().scrollReveal(),
                  shape = RoundedCornerShape(16.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                  Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      horizontalArrangement = Arrangement.SpaceBetween,
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Text(
                        text = "ASHA NHM Incentive Earnings",
                        fontFamily = ModernDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                      )
                      Text(
                        text = "Not synced",
                        fontFamily = ModernDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.secondary
                      )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                      text = "Incentive records will appear here when the health authority syncs them.",
                      fontFamily = ModernDisplayFontFamily,
                      fontSize = 11.5.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      lineHeight = 18.sp
                    )
                  }
                }

                Spacer(modifier = Modifier.height(96.dp))
              }
            }
          }
        }
      }
    }

    // MODERN PATIENT DETAILS MODAL BOTTOM SHEET
    if (selectedPatientForDetails != null) {
      val patient = selectedPatientForDetails!!
      val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

      ModalBottomSheet(
        onDismissRequest = { selectedPatientForDetails = null },
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
          // Header: Avatar, Name, Household, Category
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .border(2.dp, if (patient.isHighRisk) LocalHealthColors.current.danger else MaterialTheme.colorScheme.secondary, CircleShape),
              contentAlignment = Alignment.Center
            ) {
              PatientAvatarView(photoUri = patient.photoUri, name = patient.name, gender = patient.gender, size = 56.dp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = patient.name,
                  fontFamily = ModernDisplayFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 17.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
                if (patient.isHighRisk) {
                  Spacer(modifier = Modifier.width(6.dp))
                  Surface(color = LocalHealthColors.current.danger, shape = RoundedCornerShape(4.dp)) {
                    Text(
                      text = "HIGH RISK",
                      color = LocalHealthColors.current.onDanger,
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                      modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                  }
                }
              }
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "${patient.age.takeIf { it > 0 }?.let { "${it}y" } ?: "Age not shared"} • ${patient.gender.ifBlank { "Gender not shared" }} • Blood Group: ${patient.bloodGroup.ifBlank { "Not shared" }}",
                fontFamily = ModernDisplayFontFamily,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Text(
                text = "ID: MN-${patient.id} • Household: ${patient.householdId}",
                fontFamily = ModernDisplayFontFamily,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.SemiBold
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // High Risk Details Banner (if applicable)
          if (patient.isHighRisk && patient.highRiskReason != null) {
            Surface(
              color = LocalHealthColors.current.dangerContainer,
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, LocalHealthColors.current.danger.copy(alpha = 0.4f)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(Icons.Default.Warning, null, tint = LocalHealthColors.current.danger, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                  Text("High-Risk Clinical Warning:", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = LocalHealthColors.current.danger)
                  Text(patient.highRiskReason, fontFamily = ModernDisplayFontFamily, fontSize = 11.5.sp, color = LocalHealthColors.current.danger)
                }
              }
            }
            Spacer(modifier = Modifier.height(12.dp))
          }

          // Clinical Biometrics & Vitals Grid
          Text("Latest Shared Vitals:", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
          Spacer(modifier = Modifier.height(8.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Surface(
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant
            ) {
              Column(modifier = Modifier.padding(10.dp)) {
                Text("Blood Pressure", fontFamily = ModernDisplayFontFamily, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(patient.bp, fontFamily = ModernDisplayFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (patient.isHighRisk) LocalHealthColors.current.danger else MaterialTheme.colorScheme.onSurface)
              }
            }

            Surface(
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant
            ) {
              Column(modifier = Modifier.padding(10.dp)) {
                Text("Pulse Rate", fontFamily = ModernDisplayFontFamily, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(patient.pulseBpm.takeIf { it > 0 }?.let { "$it bpm" } ?: "Not shared", fontFamily = ModernDisplayFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }

            Surface(
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant
            ) {
              Column(modifier = Modifier.padding(10.dp)) {
                Text("SpO2 %", fontFamily = ModernDisplayFontFamily, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(patient.spo2Percent.takeIf { it > 0 }?.let { "$it%" } ?: "Not shared", fontFamily = ModernDisplayFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
          }

          Spacer(modifier = Modifier.height(8.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Surface(
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant
            ) {
              Column(modifier = Modifier.padding(10.dp)) {
                Text("Weight", fontFamily = ModernDisplayFontFamily, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(patient.weightKg, fontFamily = ModernDisplayFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
              }
            }

            Surface(
              modifier = Modifier.weight(1f),
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant
            ) {
              Column(modifier = Modifier.padding(10.dp)) {
                Text("Hemoglobin", fontFamily = ModernDisplayFontFamily, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(patient.hemoglobin, fontFamily = ModernDisplayFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Category-Specific Clinical Timeline
          if (patient.pregnancyStage != null) {
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.PregnantWoman, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Maternal & ANC Tracking", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("• Pregnancy Stage: ${patient.pregnancyStage}", fontFamily = ModernDisplayFontFamily, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurface)
                Text("• Expected Delivery Date (EDD): ${patient.eddDate ?: "TBD"}", fontFamily = ModernDisplayFontFamily, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurface)
                Text("• Overdue Alert: ${patient.overdueTask ?: "None • On schedule"}", fontFamily = ModernDisplayFontFamily, fontSize = 11.5.sp, color = if (patient.overdueTask != null) LocalHealthColors.current.danger else LocalHealthColors.current.success)
              }
            }
            Spacer(modifier = Modifier.height(12.dp))
          }

          if (patient.immunizations.isNotEmpty()) {
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(Icons.Default.MedicalServices, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Immunization & Vaccine History", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)
                }
                Spacer(modifier = Modifier.height(6.dp))
                patient.immunizations.forEach { imm ->
                  Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                    Icon(
                      imageVector = if (imm.contains("Due")) Icons.Default.NotificationsActive else Icons.Default.Check,
                      contentDescription = null,
                      tint = if (imm.contains("Due")) LocalHealthColors.current.warning else LocalHealthColors.current.success,
                      modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(imm, fontFamily = ModernDisplayFontFamily, fontSize = 11.sp, color = if (imm.contains("Due")) LocalHealthColors.current.warning else MaterialTheme.colorScheme.onSurface)
                  }
                }
              }
            }
            Spacer(modifier = Modifier.height(12.dp))
          }

          // Current Medications
          if (patient.medications.isNotEmpty()) {
            Card(
              shape = RoundedCornerShape(14.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Text("Active Prescriptions & Supplies:", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(4.dp))
                patient.medications.forEach { med ->
                  Text("• $med", fontFamily = ModernDisplayFontFamily, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
              }
            }
            Spacer(modifier = Modifier.height(12.dp))
          }

          // Address & Emergency Contact
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Text("Location & Emergency Responder Contact:", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
              Spacer(modifier = Modifier.height(4.dp))
              Text("Address: ${patient.address}", fontFamily = ModernDisplayFontFamily, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text("Kin Contact: ${patient.emergencyContact}", fontFamily = ModernDisplayFontFamily, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Text(
                "Assigned Doctor: ${patient.doctorName.ifBlank { "Not shared" }}",
                fontFamily = ModernDisplayFontFamily,
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.SemiBold
              )
            }
          }

          Spacer(modifier = Modifier.height(16.dp))

          // Modal Action Dock
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Button(
              enabled = patient.phone.isNotBlank(),
              onClick = {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${patient.phone}"))
                context.startActivity(intent)
              },
              colors = ButtonDefaults.buttonColors(containerColor = LocalHealthColors.current.success),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f),
              contentPadding = PaddingValues(vertical = 10.dp)
            ) {
              Icon(Icons.Default.Call, null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                "Call Patient",
                fontFamily = ModernDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
              )
            }

            Button(
              onClick = {
                visitPatientName = patient.name
                visitBp = patient.bp.replace(" mmHg", "")
                visitWeight = patient.weightKg
                visitPulse = patient.pulseBpm.takeIf { it > 0 }?.let { "$it bpm" }.orEmpty()
                visitSpo2 = patient.spo2Percent.takeIf { it > 0 }?.let { "$it%" }.orEmpty()
                selectedPatientForDetails = null
                selectedTab = 3
              },
              colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.weight(1f),
              contentPadding = PaddingValues(vertical = 10.dp)
            ) {
              Icon(Icons.Default.EditNote, null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                "Log Home Visit",
                fontFamily = ModernDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
              )
            }
          }

          Spacer(modifier = Modifier.height(28.dp))
        }
      }
    }

    if (!showAshaAccountScreen) {
      RoleBottomBar(
        items = listOf(
          RoleBottomNavItem(
            label = AshaTab.PATIENTS.label,
            contentDescription = "Patient roster",
            icon = Icons.Default.People
          ),
          RoleBottomNavItem(
            label = AshaTab.OVERDUE.label,
            contentDescription = "Overdue visits",
            icon = Icons.Default.NotificationsActive,
            badgeCount = overdueList.size
          ),
          RoleBottomNavItem(
            label = AshaTab.ALERTS.label,
            contentDescription = "Community alerts",
            icon = Icons.Default.Campaign
          ),
          RoleBottomNavItem(
            label = AshaTab.LOG_VISIT.label,
            contentDescription = "Log a home visit",
            icon = Icons.Default.EditNote
          ),
          RoleBottomNavItem(
            label = AshaTab.AREA_STATS.label,
            contentDescription = "Area statistics",
            icon = Icons.Default.Assessment
          )
        ),
        selectedIndex = selectedTab,
        onSelect = { index ->
          selectedTab = index
          showAshaAccountScreen = false
        },
        selectedColor = MaterialTheme.colorScheme.secondary,
        indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
        badgeColor = MaterialTheme.colorScheme.error,
<<<<<<< HEAD
        floating = true,
=======
>>>>>>> origin/main
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .fillMaxWidth()
      )
    }
  }

  // 4-STEP COMMUNITY ALERT CREATION MODAL
  if (showCreateAlertDialog) {
    AlertDialog(
      onDismissRequest = { showCreateAlertDialog = false },
      properties = DialogProperties(usePlatformDefaultWidth = false),
      modifier = Modifier.fillMaxWidth(0.94f),
      title = {
        Text("Create Village Voice Alert (Step $alertStep of 4)", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp)
      },
      text = {
        Column(
          modifier = Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          when (alertStep) {
            1 -> {
              Text("Choose Alert Category:", fontFamily = ModernDisplayFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold)
              AlertType.entries.forEach { type ->
                val isSelected = alertType == type
                Surface(
                  color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                  shape = RoundedCornerShape(8.dp),
                  border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.secondary else Color.Transparent),
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable { alertType = type }
                ) {
                  Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Icon(
                      imageVector = if (type == AlertType.OUTBREAK_WARNING) Icons.Default.Warning else Icons.Default.Campaign,
                      contentDescription = null,
                      tint = if (type == AlertType.OUTBREAK_WARNING) LocalHealthColors.current.danger else MaterialTheme.colorScheme.secondary,
                      modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                      Text(type.displayName, fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                      if (type == AlertType.OUTBREAK_WARNING) {
                        Text("Requires Physician Verification before broadcast", fontFamily = ModernDisplayFontFamily, fontSize = 10.sp, color = LocalHealthColors.current.danger)
                      }
                    }
                  }
                }
              }
            }
            2 -> {
              Text("Alert Details & Fields:", fontFamily = ModernDisplayFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold)
              OutlinedTextField(
                shape = RoundedCornerShape(16.dp),
                value = alertTitle,
                onValueChange = { alertTitle = it },
                label = { Text("Event Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
              )
              OutlinedTextField(
                shape = RoundedCornerShape(16.dp),
                value = alertPlace,
                onValueChange = { alertPlace = it },
                label = { Text("Place / Location") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
              )
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                  shape = RoundedCornerShape(16.dp),
                  value = alertDate,
                  onValueChange = { alertDate = it },
                  label = { Text("Date") },
                  modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                  shape = RoundedCornerShape(16.dp),
                  value = alertTime,
                  onValueChange = { alertTime = it },
                  label = { Text("Time") },
                  modifier = Modifier.weight(1f)
                )
              }
              OutlinedTextField(
                shape = RoundedCornerShape(16.dp),
                value = alertService,
                onValueChange = { alertService = it },
                label = { Text("Service Description") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
              )
              OutlinedTextField(
                shape = RoundedCornerShape(16.dp),
                value = alertMessage,
                onValueChange = { alertMessage = it },
                label = { Text("Notice text / instructions") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
              )
              NoticeExpiryField(
                value = alertEndDate,
                onValueChange = { alertEndDate = it },
                label = "End date"
              )
            }
            3 -> {
              Text("Targeting (Districts & Villages):", fontFamily = ModernDisplayFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold)
              Text("Select target district & village cluster (Strictly wards, never individuals):", fontFamily = ModernDisplayFontFamily, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
              OutlinedTextField(
                shape = RoundedCornerShape(16.dp),
                value = alertDistrict,
                onValueChange = { alertDistrict = it },
                label = { Text("District") },
                modifier = Modifier.fillMaxWidth()
              )
              OutlinedTextField(
                shape = RoundedCornerShape(16.dp),
                value = alertVillageOrWard,
                onValueChange = { alertVillageOrWard = it },
                label = { Text("Village / Ward") },
                modifier = Modifier.fillMaxWidth()
              )
            }
            4 -> {
              Text("Voice Message & Confirmation:", fontFamily = ModernDisplayFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold)
              Surface(
                color = if (isRecordingVoice) LocalHealthColors.current.dangerContainer else MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(
                  modifier = Modifier.padding(12.dp),
                  horizontalAlignment = Alignment.CenterHorizontally
                ) {
                  IconButton(
                    onClick = {
                      if (isRecordingVoice) {
                        alertDurationSec = AudioNoteRecorder.stopRecording()
                        isRecordingVoice = false
                      } else {
                        val file = File(context.cacheDir, "alert_voice_${System.currentTimeMillis()}.m4a")
                        alertVoiceFile = file
                        if (AudioNoteRecorder.startRecording(context, file)) {
                          isRecordingVoice = true
                        }
                      }
                    }
                  ) {
                    Icon(
                      imageVector = if (isRecordingVoice) Icons.Default.Stop else Icons.Default.Mic,
                      contentDescription = if (isRecordingVoice) {
                        "Stop voice announcement"
                      } else {
                        "Record voice announcement"
                      },
                      tint = if (isRecordingVoice) LocalHealthColors.current.danger else MaterialTheme.colorScheme.secondary,
                      modifier = Modifier.size(32.dp)
                    )
                  }
                  Text(
                    text = if (isRecordingVoice) "Recording voice... (Max 60s)" else if (alertVoiceFile != null) "Voice message recorded (${alertDurationSec}s)" else "Tap mic to record voice announcement",
                    fontFamily = ModernDisplayFontFamily,
                    fontSize = 11.sp,
                    color = if (isRecordingVoice) LocalHealthColors.current.danger else MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }

              Text(
                text = "Summary: ${if (alertTitle.isNotBlank()) alertTitle else alertType.displayName} at $alertPlace on $alertDate.",
                fontFamily = ModernDisplayFontFamily,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (alertStep < 4) {
              alertStep++
            } else {
              val endMillis = CommunityAlertsManager.parseEndDateMillis(alertEndDate)
              when {
                alertEndDate.isBlank() -> {
                  Toast.makeText(context, "Enter an end date (YYYY-MM-DD).", Toast.LENGTH_SHORT).show()
                }
                endMillis == null -> {
                  Toast.makeText(context, "End date must be YYYY-MM-DD, DD-MM-YYYY or DD/MM/YYYY.", Toast.LENGTH_LONG).show()
                }
                endMillis <= System.currentTimeMillis() -> {
                  Toast.makeText(context, "End date must be today or later.", Toast.LENGTH_SHORT).show()
                }
                else -> {
                  val finalTitle = alertTitle.ifBlank { alertType.displayName }
                  val finalMessage = alertMessage.ifBlank {
                    "$finalTitle at $alertPlace on $alertDate ($alertTime). Service: $alertService."
                  }
                  CommunityAlertsManager.createAlert(
                    type = alertType,
                    title = finalTitle,
                    messageText = finalMessage,
                    district = alertDistrict,
                    villageOrWard = alertVillageOrWard,
                    place = alertPlace,
                    eventDate = alertDate,
                    eventTime = alertTime,
                    service = alertService,
                    audioFilePath = alertVoiceFile?.absolutePath,
                    ashaId = ashaId,
                    ashaName = ashaName,
                    validUntil = endMillis,
                    createdByUid = ashaId,
                    createdByRole = "ASHA"
                  )
                  showCreateAlertDialog = false
                  Toast.makeText(
                    context,
                    "Notice saved locally until ${CommunityAlertsManager.formatEndDate(endMillis)}. Publishing will retry when connected; it expires after that date.",
                    Toast.LENGTH_LONG
                  ).show()
                }
              }
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
        ) {
          Text(if (alertStep < 4) "Next" else "Save Notice", fontFamily = ModernDisplayFontFamily)
        }
      },
      dismissButton = {
        TextButton(onClick = { if (alertStep > 1) alertStep-- else showCreateAlertDialog = false }) {
          Text(if (alertStep > 1) "Back" else "Cancel", fontFamily = ModernDisplayFontFamily)
        }
      }
    )
  }

  // Dialog: Register New Patient
  if (showRegisterDialog) {
    AlertDialog(
      onDismissRequest = { showRegisterDialog = false },
<<<<<<< HEAD
      properties = DialogProperties(decorFitsSystemWindows = false),
      title = { Text("Register Village Patient", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold) },
      text = {
        Column(
          modifier = Modifier
            .imePadding()
            .heightIn(max = 460.dp)
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
=======
      title = { Text("Register Village Patient", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold) },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
>>>>>>> origin/main
          OutlinedTextField(
            shape = RoundedCornerShape(16.dp),
            value = newPatientName,
            onValueChange = { newPatientName = it },
            label = { Text("Full Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              shape = RoundedCornerShape(16.dp),
              value = newPatientAge,
              onValueChange = { newPatientAge = it },
              label = { Text("Age") },
              singleLine = true,
              modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
              shape = RoundedCornerShape(16.dp),
              value = newPatientGender,
              onValueChange = { newPatientGender = it },
              label = { Text("Gender") },
              singleLine = true,
              modifier = Modifier.weight(1f)
            )
          }
          OutlinedTextField(
            shape = RoundedCornerShape(16.dp),
            value = newPatientPhone,
            onValueChange = { newPatientPhone = it },
            label = { Text("Contact Phone") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          OutlinedTextField(
            shape = RoundedCornerShape(16.dp),
            value = newPatientAddress,
            onValueChange = { newPatientAddress = it },
            label = { Text("Address / Leikai") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (newPatientName.isNotBlank()) {
              locallyAddedPatients.add(
                VillagePatient(
                  id = "VIL-${System.currentTimeMillis().toString().takeLast(4)}",
                  name = newPatientName,
                  age = newPatientAge.toIntOrNull() ?: 0,
                  gender = newPatientGender,
                  householdId = "",
                  category = newPatientCategory,
                  phone = newPatientPhone,
                  address = newPatientAddress,
                  overdueTask = null,
                  isHighRisk = false
                )
              )
<<<<<<< HEAD
              saveLocallyAddedPatients(context, visitOwnerKey, locallyAddedPatients.toList())
              newPatientName = ""
              newPatientAge = ""
              newPatientGender = ""
              newPatientPhone = ""
              newPatientAddress = ""
=======
>>>>>>> origin/main
            }
            showRegisterDialog = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
        ) {
          Text("Register", fontFamily = ModernDisplayFontFamily)
        }
      },
      dismissButton = {
        TextButton(onClick = { showRegisterDialog = false }) { Text("Cancel", fontFamily = ModernDisplayFontFamily) }
      }
    )
  }

<<<<<<< HEAD
  if (showHealthCardScan) {
    com.example.hackathon.ui.shared.HealthCardScanDialog(onDismiss = { showHealthCardScan = false })
  }

=======
>>>>>>> origin/main
  // Dialog: Visit Logged Confirmation
  if (showVisitLoggedDialog) {
    AlertDialog(
      onDismissRequest = { showVisitLoggedDialog = false },
<<<<<<< HEAD
      icon = {
        Icon(
          Icons.Default.CheckCircle,
          contentDescription = null,
          tint = LocalHealthColors.current.success,
          modifier = Modifier.size(28.dp)
        )
      },
      title = { Text("Visit saved", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold) },
      text = {
        Text(
          "The home visit for $lastSavedVisitName was saved on this device. " +
            "$savedVisitCount visit${if (savedVisitCount == 1) "" else "s"} " +
            "now stored for this ASHA account.",
=======
      title = { Text("Visit Draft — Not Saved", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold) },
      text = {
        Text(
          "Details for $visitPatientName are prepared in this session only. This build does not save the visit or send it to a health centre.",
>>>>>>> origin/main
          fontFamily = ModernDisplayFontFamily
        )
      },
      confirmButton = {
        Button(
          onClick = { showVisitLoggedDialog = false },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
        ) {
<<<<<<< HEAD
          Text("Done", fontFamily = ModernDisplayFontFamily)
=======
          Text("OK", fontFamily = ModernDisplayFontFamily)
>>>>>>> origin/main
        }
      }
    )
  }

  selectedLiveCase?.let { liveCase ->
    AlertDialog(
      onDismissRequest = { selectedLiveCase = null },
      modifier = Modifier
        .fillMaxWidth(0.94f)
        .heightIn(max = 720.dp),
      shape = RoundedCornerShape(AppRadius.section),
      containerColor = MaterialTheme.colorScheme.surface,
      tonalElevation = 0.dp,
      properties = DialogProperties(usePlatformDefaultWidth = false),
      title = {
        Column {
          Text(
            text = "Shared health report",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = liveCase.patientName,
            fontFamily = ModernDisplayFontFamily,
            fontSize = 12.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      },
      text = {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
        ) {
          SharedCaseEvidenceSection(case = liveCase)
          PrescriptionReplySection(
            case = liveCase,
            role = "ASHA_WORKER",
            repository = repository,
            onUpdated = { selectedLiveCase = null }
          )
        }
      },
      confirmButton = {
        Button(
          onClick = { selectedLiveCase = null },
          shape = RoundedCornerShape(AppRadius.control),
          modifier = Modifier.heightIn(min = 44.dp)
        ) {
          Text("Done", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold)
        }
      }
    )
  }
}

@Composable
fun AshaTopHeader(
  ashaName: String,
  onOpenAccount: () -> Unit,
<<<<<<< HEAD
  modifier: Modifier = Modifier,
  photoDocumentId: String = ""
=======
  onBack: () -> Unit,
  modifier: Modifier = Modifier
>>>>>>> origin/main
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(bottom = 10.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
<<<<<<< HEAD
    // Left: Circular role ASHA badge + Name (Clickable -> onOpenAccount)
=======
    ScreenBackButton(
      onBack = onBack,
      contentDescription = "Back"
    )
    Spacer(modifier = Modifier.width(6.dp))
    // Left: Circular role ASHA badge + Name + Sub-Centre (Clickable -> onOpenAccount)
>>>>>>> origin/main
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .weight(1f, fill = false)
<<<<<<< HEAD
        .clip(RoundedCornerShape(14.dp))
        .clickable(onClickLabel = "Open ASHA account") { onOpenAccount() }
        .padding(vertical = 2.dp, horizontal = 2.dp)
    ) {
      Box(
=======
        .clip(RoundedCornerShape(12.dp))
        .clickable { onOpenAccount() }
        .padding(vertical = 2.dp, horizontal = 2.dp)
    ) {
      Image(
        painter = painterResource(R.drawable.asha_worker),
        contentDescription = "ASHA Badge",
        contentScale = ContentScale.Crop,
>>>>>>> origin/main
        modifier = Modifier
          .size(44.dp)
          .clip(CircleShape)
          .border(1.5.dp, MaterialTheme.colorScheme.secondary, CircleShape)
<<<<<<< HEAD
      ) {
        ApprovalProfilePhoto(
          photoDocumentId = photoDocumentId,
          fallbackIcon = Icons.Default.Person,
          fallbackDrawableRes = R.drawable.asha_worker,
          size = 44.dp
        )
      }
      Spacer(modifier = Modifier.width(10.dp))
      Column {
        Text(
          text = "ASHA worker",
          fontFamily = ModernDisplayFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 9.5.sp,
          letterSpacing = 0.7.sp,
          color = MaterialTheme.colorScheme.secondary,
          maxLines = 1
        )
        Text(
          text = ashaName,
          fontFamily = ModernDisplayFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 15.sp,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
=======
      )
      Spacer(modifier = Modifier.width(10.dp))
      Text(
        text = ashaName,
        fontFamily = ModernDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
>>>>>>> origin/main
    }

    // Right: ASHA View pill + Modern Theme Toggle Button on exact same horizontal line
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Surface(
        shape = RoundedCornerShape(percent = 50),
        color = MaterialTheme.colorScheme.secondaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
        modifier = Modifier.height(32.dp)
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 9.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(6.dp)
              .clip(CircleShape)
              .background(LocalHealthColors.current.success)
          )
          Spacer(modifier = Modifier.width(5.dp))
          Text(
            text = "ASHA View",
            fontFamily = ModernDisplayFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
          )
        }
      }

      ModernThemeToggleButton(modifier = Modifier.height(32.dp))
    }
  }
}
