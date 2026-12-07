package com.example.hackathon.ui.patient


import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
<<<<<<< HEAD
import androidx.compose.animation.animateContentSize
=======
>>>>>>> origin/main
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically

import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
<<<<<<< HEAD
import androidx.compose.foundation.layout.imePadding
=======
>>>>>>> origin/main
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons

import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
<<<<<<< HEAD
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Campaign
=======
import androidx.compose.material.icons.filled.Call
>>>>>>> origin/main
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
<<<<<<< HEAD
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
=======
>>>>>>> origin/main
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Map
<<<<<<< HEAD
import androidx.compose.material.icons.filled.MedicalServices
=======
>>>>>>> origin/main
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.QrCode
<<<<<<< HEAD
import androidx.compose.material.icons.filled.Schedule
=======
>>>>>>> origin/main
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Sync
<<<<<<< HEAD
import androidx.compose.material.icons.filled.Vaccines
=======
>>>>>>> origin/main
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
<<<<<<< HEAD
import androidx.compose.material3.FilterChipDefaults
=======
>>>>>>> origin/main
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults

import androidx.compose.material3.MaterialTheme
<<<<<<< HEAD
import androidx.compose.material3.ModalBottomSheet
=======
>>>>>>> origin/main
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
<<<<<<< HEAD
import androidx.compose.material3.rememberModalBottomSheetState
=======
>>>>>>> origin/main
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
<<<<<<< HEAD
import androidx.compose.ui.res.stringResource
=======
>>>>>>> origin/main
import androidx.compose.ui.semantics.Role

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import com.example.hackathon.R
import com.example.hackathon.HomeShortcut
import com.example.hackathon.data.HealthDataManager
<<<<<<< HEAD
import com.example.hackathon.data.health.BpTrendRange
import com.example.hackathon.data.health.BpTrendState
=======
>>>>>>> origin/main
import com.example.hackathon.data.firebase.FirebaseHealthRepository
import com.example.hackathon.data.alerts.CommunityAlertsManager
import com.example.hackathon.data.model.CommunityAlert
import com.example.hackathon.data.model.AlertType
import com.example.hackathon.data.emergency.LiveLocationManager
import com.example.hackathon.data.localization.LocaleManager
import com.example.hackathon.data.model.DailyHealthLog
import com.example.hackathon.data.model.FamilyMember
import com.example.hackathon.data.model.PatientNote
import com.example.hackathon.data.model.PatientProfile
import com.example.hackathon.data.model.SharedCase
import com.example.hackathon.data.permission.PermissionManager
import com.example.hackathon.data.repository.FacilitiesRepository
import com.example.hackathon.data.sync.SyncManager
import com.example.hackathon.data.voice.AudioNoteRecorder
import com.example.hackathon.ui.animation.scrollReveal
<<<<<<< HEAD
import com.example.hackathon.ui.shared.HealthSecondaryButton
import com.example.hackathon.ui.shared.ModernScreenHeader
import com.example.hackathon.ui.shared.assetFileUri
import com.example.hackathon.ui.theme.AppRadius
import com.example.hackathon.ui.theme.AppSpacing
import com.example.hackathon.ui.theme.AppTouchTarget
=======
import com.example.hackathon.ui.theme.AppRadius
import com.example.hackathon.ui.theme.AppSpacing
import com.example.hackathon.ui.theme.AppTouchTarget
import com.example.hackathon.ui.theme.HeroGradientEndDark
import com.example.hackathon.ui.theme.HeroGradientEndLight
import com.example.hackathon.ui.theme.HeroGradientMidDark
import com.example.hackathon.ui.theme.HeroGradientMidLight
import com.example.hackathon.ui.theme.HeroGradientStartDark
import com.example.hackathon.ui.theme.HeroGradientStartLight
>>>>>>> origin/main
import com.example.hackathon.ui.theme.LocalAppThemeIsDark
import com.example.hackathon.ui.theme.LocalHealthColors
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import com.example.hackathon.ui.theme.ModernThemeToggleButton
<<<<<<< HEAD
import androidx.lifecycle.viewmodel.compose.viewModel
=======
import com.example.hackathon.util.hasUrgentFeeling
>>>>>>> origin/main
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
<<<<<<< HEAD
=======
import kotlin.math.roundToInt
>>>>>>> origin/main
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

data class OnlineDoctor(
  val id: String,
  val name: String,
  val specialty: String,
  val facility: String,
  val isOnline: Boolean
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun PatientHomeScreen(
  patientName: String = "Patient",
  onNavigateToDailyCheckIn: () -> Unit,
  onOpenHomeShortcut: (HomeShortcut) -> Unit,
  onOpenMedicineReminders: () -> Unit,
  onNavigateToAiChat: (query: String?) -> Unit,
  onNavigateToFacilities: () -> Unit = {},
  onOpenHealthcareMap: () -> Unit = {},
  onNavigateToEmergencySos: () -> Unit = {},

  onNavigateToReports: () -> Unit = {},
  onNavigateToHealthPass: () -> Unit = {},
<<<<<<< HEAD
  onNavigateToHealthCard: () -> Unit = {},
=======
>>>>>>> origin/main
  onNavigateToLiveTracking: () -> Unit = {},
  onBottomChromeVisibilityChange: (Boolean) -> Unit = {},
  onLogout: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var isBottomBarVisible by remember { mutableStateOf(true) }
  var showAccountScreen by remember { mutableStateOf(false) }
  BackHandler(enabled = showAccountScreen) { showAccountScreen = false }

  var showConsultDoctorDialog by remember { mutableStateOf(false) }
  var showAddNoteDialog by remember { mutableStateOf(false) }
  var showAddMemberDialog by remember { mutableStateOf(false) }
  var showNoticesDialog by remember { mutableStateOf(false) }
  var showCheckInHistory by remember { mutableStateOf(false) }
  var checkInHistory by remember { mutableStateOf<List<DailyHealthLog>>(emptyList()) }
  var isLoadingCheckInHistory by remember { mutableStateOf(false) }
  var checkInHistoryError by remember { mutableStateOf<String?>(null) }
  var checkInHistoryRefreshKey by remember { mutableIntStateOf(0) }
  var activeDiagnosticDialog by remember { mutableStateOf<String?>(null) }
  var noticeClock by remember { mutableLongStateOf(System.currentTimeMillis()) }
  var currentNoticeIndex by remember { mutableIntStateOf(0) }

  var boxBreathingPhase by remember { mutableStateOf("Inhale") }
  var boxBreathingCountdown by remember { mutableIntStateOf(4) }
  var isBoxBreathingActive by remember { mutableStateOf(false) }

  LaunchedEffect(isBoxBreathingActive) {
    if (isBoxBreathingActive) {
      while (isBoxBreathingActive) {
        boxBreathingPhase = "Inhale"
        for (i in 4 downTo 1) {
          boxBreathingCountdown = i
          delay(1000)
        }
        boxBreathingPhase = "Hold"
        for (i in 4 downTo 1) {
          boxBreathingCountdown = i
          delay(1000)
        }
        boxBreathingPhase = "Exhale"
        for (i in 4 downTo 1) {
          boxBreathingCountdown = i
          delay(1000)
        }
        boxBreathingPhase = "Rest"
        for (i in 4 downTo 1) {
          boxBreathingCountdown = i
          delay(1000)
        }
      }
    }
  }

  // New family member dialog state
  var newMemberName by remember { mutableStateOf("") }
  var newMemberRelationship by remember { mutableStateOf("Not specified") }
  var newMemberAge by remember { mutableStateOf("") }
  var newMemberGender by remember { mutableStateOf("Not specified") }
  var newMemberBloodGroup by remember { mutableStateOf("Not specified") }
  var newMemberAllergies by remember { mutableStateOf("") }

  // State collectors
  val activeMember by HealthDataManager.activeFamilyMember.collectAsState()
  val familyMembers by HealthDataManager.familyMembers.collectAsState()
  val patientProfile by HealthDataManager.patientProfile.collectAsState()
  val dailyLogs by HealthDataManager.dailyLogs.collectAsState()
  val sharedCases by HealthDataManager.sharedCases.collectAsState()
  val syncStatus by SyncManager.syncStatus.collectAsState()
  val liveLocation by LiveLocationManager.liveLocation.collectAsState()
  val alertsList by CommunityAlertsManager.alerts.collectAsState()
  val rotatingNotices = remember(alertsList, noticeClock) {
    alertsList
      .filter { it.isActionable() && it.validFrom <= noticeClock && it.validUntil > noticeClock }
      .sortedByDescending { it.createdAt }
      .take(3)
  }
  val safeNoticeIndex = if (rotatingNotices.isEmpty()) 0 else currentNoticeIndex.coerceIn(0, rotatingNotices.lastIndex)
  val currentCommunityNotice = rotatingNotices.getOrNull(safeNoticeIndex)
  val repository = remember { FirebaseHealthRepository() }
  val gifImageLoader = remember(context) {
    ImageLoader.Builder(context)
      .components { add(GifDecoder.Factory()) }
      .build()
  }
  DisposableEffect(patientProfile.uid) {
    val registration = if (patientProfile.uid.isBlank()) null else {
      repository.observeSharedCasesForPatient(
        patientId = patientProfile.uid,
        onUpdate = HealthDataManager::replacePatientSharedCases,
        onError = {}
      )
    }
    onDispose { registration?.remove() }
  }
  LaunchedEffect(showCheckInHistory, checkInHistoryRefreshKey) {
    if (!showCheckInHistory) return@LaunchedEffect
    isLoadingCheckInHistory = true
    checkInHistoryError = null
    repository.fetchDailyCheckInHistory().fold(
      onSuccess = { history ->
        checkInHistory = history
        isLoadingCheckInHistory = false
      },
      onFailure = { error ->
        checkInHistoryError = error.localizedMessage
          ?: "Could not load your saved check-ins. Check your connection and try again."
        isLoadingCheckInHistory = false
      }
    )
  }

  val backendCheckInIds = checkInHistory.map { it.id }.toSet()
  val pendingCheckInLogs = dailyLogs.filter { log ->
    log.id !in backendCheckInIds && log.timestamp > 0L &&
      (log.patientId.isBlank() || log.patientId == patientProfile.uid)
  }
  val displayedCheckInHistory = remember(checkInHistory, pendingCheckInLogs) {
    (checkInHistory + pendingCheckInLogs).sortedByDescending { it.timestamp }
  }
  val pendingCheckInIds = pendingCheckInLogs.map { it.id }.toSet()

  val todayStartMillis = remember {
    Calendar.getInstance().apply {
      set(Calendar.HOUR_OF_DAY, 0)
      set(Calendar.MINUTE, 0)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis
  }
  val todaysCheckIns = dailyLogs.filter { log ->
    log.timestamp >= todayStartMillis &&
      (log.patientId.isBlank() || log.patientId == patientProfile.uid)
  }
  val latestDailyLog = todaysCheckIns.maxByOrNull { it.timestamp }
    ?: dailyLogs.filter { it.timestamp > 0L }.maxByOrNull { it.timestamp }
  val checkInDoneToday = todaysCheckIns.isNotEmpty()
  val todayStatusColor = if (checkInDoneToday) LocalHealthColors.current.success else LocalHealthColors.current.danger
  val todayStatusBackgroundColor = if (checkInDoneToday) LocalHealthColors.current.successContainer else LocalHealthColors.current.dangerContainer

  // 5-second countdown state for Emergency SMS on Home
  var isEmergencyCountingDown by remember { mutableStateOf(false) }
  var emergencyCountdownSeconds by remember { mutableIntStateOf(5) }

  LaunchedEffect(isEmergencyCountingDown) {
    if (isEmergencyCountingDown) {
      emergencyCountdownSeconds = 5
      while (emergencyCountdownSeconds > 0 && isEmergencyCountingDown) {
        delay(1000)
        emergencyCountdownSeconds--
      }
      if (isEmergencyCountingDown && emergencyCountdownSeconds == 0) {
        isEmergencyCountingDown = false
        com.example.hackathon.data.emergency.EmergencyManager.triggerEmergencySos(
          context = context,
          patientName = activeMember.name,
          bloodGroup = activeMember.bloodGroup,
          allergies = activeMember.allergies,
          customContactNumber = patientProfile.sosPhone.ifBlank { patientProfile.emergencyContact }
        )
      }
    }
  }

  // Smooth scroll tracker
  val scrollState = rememberScrollState()


  LaunchedEffect(isBottomBarVisible, showAccountScreen, onBottomChromeVisibilityChange) {
    onBottomChromeVisibilityChange(isBottomBarVisible && !showAccountScreen)
  }

  LaunchedEffect(Unit) {
    LiveLocationManager.requestExactLocation(context)
  }

  LaunchedEffect(Unit) {
    while (true) {
      delay(60_000)
      noticeClock = System.currentTimeMillis()
      CommunityAlertsManager.purgeExpired(noticeClock)
    }
  }

  LaunchedEffect(rotatingNotices.size) {
    currentNoticeIndex = 0
    if (rotatingNotices.size <= 1) return@LaunchedEffect
    while (true) {
      delay(5_000)
<<<<<<< HEAD
      if (!showNoticesDialog) {
        currentNoticeIndex = (currentNoticeIndex + 1) % rotatingNotices.size
      }
=======
      currentNoticeIndex = (currentNoticeIndex + 1) % rotatingNotices.size
>>>>>>> origin/main
    }
  }

  // Gallery photo picker for patient profile
  val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
    uri?.let {
      val persistentPath = try {
        PhotoPersistenceHelper.copyUriToInternalStorage(context, it)
      } catch (e: Exception) {
        it.toString()
      }
      HealthDataManager.updatePatientPhoto(persistentPath)
      Toast.makeText(context, "Profile photo updated", Toast.LENGTH_SHORT).show()
    }
  }

  Scaffold(
    modifier = modifier
      .fillMaxSize(),
    contentWindowInsets = WindowInsets(0.dp),
    containerColor = MaterialTheme.colorScheme.background,
    // TOP BAR REMOVED COMPLETELY as requested by user! Clean edge-to-edge aesthetic.
    topBar = {},
    bottomBar = {}
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {

      // SWITCH BETWEEN FULL SCREEN ACCOUNT VIEW AND MAIN DASHBOARD VIEW
      if (showAccountScreen) {
        PatientProfileScreen(
          profile = patientProfile,
          patientName = patientName,
          activeMember = activeMember,
          familyMembers = familyMembers,
          syncStatus = syncStatus,
          onPickPhoto = { galleryLauncher.launch("image/*") },
          onSaveProfile = { editedProfile ->
            repository.updatePatientProfile(editedProfile).onSuccess {
              HealthDataManager.updatePatientProfile(editedProfile)
            }
          },
          onAddMember = { showAddMemberDialog = true },
          onSelectMember = { member -> HealthDataManager.setActiveFamilyMember(member) },
          onSignOutMember = { member ->
            val removed = HealthDataManager.removeFamilyMember(member.id)
            Toast.makeText(
              context,
              if (removed) "${member.name} has been signed out from this device."
              else "This account cannot be signed out from the household list.",
              Toast.LENGTH_SHORT
            ).show()
          },
<<<<<<< HEAD
          onOpenHealthCard = onNavigateToHealthCard,
=======
>>>>>>> origin/main
          onLogout = onLogout,
          onBack = { showAccountScreen = false }
        )
      } else {
      // Main dashboard: one primary check-in action, clear emergency access, and a small set of shortcuts.
      Column(
        modifier = Modifier
          .fillMaxSize()
          .verticalScroll(scrollState)
          .padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 14.dp)
      ) {

        // Top Greeting Header inside content (replaces fixed header)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp, top = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .weight(1f)
              .heightIn(min = AppTouchTarget.dp)
              .clickable(
                onClickLabel = "Open account",
                role = Role.Button
              ) { showAccountScreen = true }
          ) {
            PatientAvatarView(
              photoUri = if (activeMember.relationship == "Self") patientProfile.photoUri else null,
              name = activeMember.name,
              gender = activeMember.gender,
              size = 44.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  text = "Hello, ${activeMember.name}",
                  style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(6.dp))
                AsyncImage(
                  model = "file:///android_asset/beating_heart.gif",
                  contentDescription = "Beating heart",
                  imageLoader = gifImageLoader,
                  modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(9.dp))
                )
              }
              val locationSubtitle = liveLocation.resolvedAddress.ifBlank {
                patientProfile.village.takeIf(String::isNotBlank)
                  ?: patientProfile.district.takeIf(String::isNotBlank)
                  ?: "Location unavailable"
              }
              Text(
                text = "${activeMember.relationship} • $locationSubtitle",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
              )
            }
          }

          IconButton(onClick = onOpenHealthcareMap) {
            AsyncImage(
              model = "file:///android_asset/location.gif",
              contentDescription = "Nearby care",
              imageLoader = gifImageLoader,
              contentScale = ContentScale.Crop,
              modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(10.dp))
            )
          }
          ModernThemeToggleButton()
        }

        val isDarkTheme = LocalAppThemeIsDark.current
<<<<<<< HEAD
        val heroBackground = Color(0xFF9C6B00)
=======
        val heroGradientColors = if (isDarkTheme) {
          listOf(
            HeroGradientStartDark,
            HeroGradientMidDark,
            HeroGradientEndDark
          )
        } else {
          listOf(
            HeroGradientStartLight,
            HeroGradientMidLight,
            HeroGradientEndLight
          )
        }
>>>>>>> origin/main
        val heroOnColor = if (isDarkTheme) {
          MaterialTheme.colorScheme.onPrimaryContainer
        } else {
          MaterialTheme.colorScheme.onPrimary
        }
        val heroButtonContentColor = if (isDarkTheme) {
          MaterialTheme.colorScheme.primaryContainer
        } else {
          MaterialTheme.colorScheme.primary
        }

        // The first-time reveal keeps the dashboard readable while giving long lists a little depth.
        Card(
          shape = RoundedCornerShape(24.dp),
          elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
          modifier = Modifier.fillMaxWidth().scrollReveal()
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 300.dp)
<<<<<<< HEAD
              .background(heroBackground)
=======
              .background(
                Brush.linearGradient(
                  colors = heroGradientColors
                )
              )
>>>>>>> origin/main
              .padding(horizontal = 22.dp, vertical = 20.dp)
          ) {
            // Large, faint background pulse. It is drawn before the card boxes so
            // the shortcut/status cards sit visibly on top of it.
            AsyncImage(
              model = "file:///android_asset/heart_beat_pulse.gif",
              contentDescription = null,
              imageLoader = gifImageLoader,
              contentScale = ContentScale.Fit,
              modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 14.dp, y = (-18).dp)
                .size(176.dp)
                .clip(RoundedCornerShape(28.dp))
                .alpha(0.44f)
                .zIndex(0f)
            )
            Column(modifier = Modifier.fillMaxWidth().zIndex(1f)) {
              Column(modifier = Modifier.padding(end = 42.dp)) {
                Text(
                  text = "Daily check-in",
                  fontFamily = ModernDisplayFontFamily,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  color = heroOnColor,
                  maxLines = 1
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                  horizontalArrangement = Arrangement.spacedBy(7.dp),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = todayStatusBackgroundColor,
                    contentColor = todayStatusColor,
                    modifier = Modifier.weight(1f)
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                      verticalAlignment = Alignment.CenterVertically
                    ) {
<<<<<<< HEAD
=======
                      AsyncImage(
                        model = "file:///android_asset/beating_heart.gif",
                        contentDescription = null,
                        imageLoader = gifImageLoader,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                          .size(22.dp)
                          .clip(RoundedCornerShape(8.dp))
                      )
                      Spacer(modifier = Modifier.width(6.dp))
>>>>>>> origin/main
                      Text(
                        text = if (checkInDoneToday) "Today: Done" else "Today: Not done",
                        fontFamily = ModernDisplayFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = todayStatusColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                      )
                    }
                  }
                  Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = heroOnColor.copy(alpha = 0.16f),
                    modifier = Modifier.weight(1.25f)
                  ) {
                    Row(
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                      verticalAlignment = Alignment.CenterVertically
                    ) {
<<<<<<< HEAD
=======
                      AsyncImage(
                        model = "file:///android_asset/heart_beat_pulse.gif",
                        contentDescription = null,
                        imageLoader = gifImageLoader,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                          .size(22.dp)
                          .clip(RoundedCornerShape(8.dp))
                      )
                      Spacer(modifier = Modifier.width(5.dp))
>>>>>>> origin/main
                      Text(
                        text = "Last: ${formatCompactCheckInTimestamp(latestDailyLog?.timestamp ?: 0L)}",
                        fontFamily = ModernDisplayFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = heroOnColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                      )
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(16.dp))

              Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                  HomeShortcutBox(
                    modifier = Modifier.weight(1f),
                    label = "History",
                    icon = Icons.Default.History,
                    imageLoader = gifImageLoader,
<<<<<<< HEAD
                    gifUri = assetFileUri("gif_files", "history.gif"),
                    onClick = { showCheckInHistory = true }
                  )
                  HomeShortcutBox(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.tile_medicine),
                    icon = Icons.Default.Medication,
                    imageLoader = gifImageLoader,
                    gifUri = assetFileUri("gif_files", "medicine.gif"),
=======
                    gifUri = "file:///android_asset/history.gif",
                    onClick = { onOpenHomeShortcut(HomeShortcut.HISTORY) }
                  )
                  HomeShortcutBox(
                    modifier = Modifier.weight(1f),
                    label = "Medicine Reminder",
                    icon = Icons.Default.Medication,
                    imageLoader = gifImageLoader,
                    gifUri = "file:///android_asset/medicine.gif",
>>>>>>> origin/main
                    onClick = onOpenMedicineReminders
                  )
                  HomeShortcutBox(
                    modifier = Modifier.weight(1f),
                    label = "Facility map",
                    icon = Icons.Default.Map,
                    imageLoader = gifImageLoader,
<<<<<<< HEAD
                    gifUri = assetFileUri("gif_files", "facility_map.gif"),
=======
>>>>>>> origin/main
                    onClick = onOpenHealthcareMap
                  )
                }
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                  HomeShortcutBox(
                    modifier = Modifier.weight(1f),
                    label = "Share",
                    icon = Icons.Default.Share,
                    imageLoader = gifImageLoader,
<<<<<<< HEAD
                    gifUri = assetFileUri("gif_files", "share.gif"),
=======
                    gifUri = "file:///android_asset/share.gif",
>>>>>>> origin/main
                    onClick = { onOpenHomeShortcut(HomeShortcut.SHARE) }
                  )
                  HomeShortcutBox(
                    modifier = Modifier.weight(1f),
                    label = "Physiotherapy",
                    icon = Icons.Default.FitnessCenter,
                    imageLoader = gifImageLoader,
<<<<<<< HEAD
                    gifUri = assetFileUri("gif_files", "physiotherapy.gif"),
=======
>>>>>>> origin/main
                    onClick = { onOpenHomeShortcut(HomeShortcut.PHYSIOTHERAPY) }
                  )
                  HomeShortcutBox(
                    modifier = Modifier.weight(1f),
<<<<<<< HEAD
                    label = stringResource(R.string.reports_title),
                    icon = Icons.AutoMirrored.Filled.ShowChart,
                    imageLoader = gifImageLoader,
                    gifUri = assetFileUri("gif_files", "medical_test.gif"),
                    trendValues = dailyLogs.mapNotNull { it.systolic.takeIf { value -> value > 0 } }.takeLast(8),
                    onClick = onNavigateToReports
=======
                    label = "Add later",
                    icon = Icons.Default.Add,
                    imageLoader = gifImageLoader
>>>>>>> origin/main
                  )
                }
              }

              Spacer(modifier = Modifier.height(12.dp))

<<<<<<< HEAD
              // Offline emergency QR health card: one tap from the home screen.
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .background(heroOnColor.copy(alpha = 0.14f))
                  .clickable(onClickLabel = "Open emergency health card") { onNavigateToHealthCard() }
                  .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(
                  imageVector = Icons.Default.QrCode,
                  contentDescription = null,
                  tint = heroOnColor,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Emergency health card",
                    fontFamily = ModernDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = heroOnColor
                  )
                  Text(
                    text = "Offline QR · blood group, allergies, medicines",
                    fontFamily = ModernDisplayFontFamily,
                    fontSize = 11.sp,
                    color = heroOnColor.copy(alpha = 0.82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
                Text(
                  text = "Show",
                  fontFamily = ModernDisplayFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 12.sp,
                  color = heroOnColor
                )
              }

              Spacer(modifier = Modifier.height(12.dp))

=======
>>>>>>> origin/main
              Button(
                onClick = onNavigateToDailyCheckIn,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = heroOnColor,
                  contentColor = heroButtonContentColor
                ),
                modifier = Modifier.fillMaxWidth().height(52.dp)
              ) {
                Box(
                  modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(heroButtonContentColor.copy(alpha = 0.09f)),
                  contentAlignment = Alignment.Center
                ) {
                  AsyncImage(
<<<<<<< HEAD
                    model = assetFileUri("gif_files", "daily_check_in.gif"),
=======
                    model = "file:///android_asset/daily_check_in.gif",
>>>>>>> origin/main
                    contentDescription = null,
                    imageLoader = gifImageLoader,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                      .size(30.dp)
                      .clip(RoundedCornerShape(10.dp))
                  )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                  text = "Start daily check-in",
                  fontFamily = ModernDisplayFontFamily,
                  fontWeight = FontWeight.Bold,
                  fontSize = 14.sp
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

<<<<<<< HEAD
        ClinicalOverviewCard(gifImageLoader)
=======
        ClinicalOverviewCard(dailyLogs, gifImageLoader)
>>>>>>> origin/main

        Spacer(modifier = Modifier.height(14.dp))

        // EMERGENCY 108 AMBULANCE SOS CARD
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.5.dp, LocalHealthColors.current.dangerContainer),
          modifier = Modifier.fillMaxWidth().scrollReveal()
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.Top
            ) {
              Row(verticalAlignment = Alignment.Top) {
                Box(
                  modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(LocalHealthColors.current.dangerContainer),
                  contentAlignment = Alignment.Center
                ) {
                  AsyncImage(
<<<<<<< HEAD
                    model = assetFileUri("gif_files", "SOS_main top icon.gif"),
=======
                    model = "file:///android_asset/sos_main_top_icon.gif",
>>>>>>> origin/main
                    contentDescription = "Emergency SOS",
                    imageLoader = gifImageLoader,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                      .size(34.dp)
                      .clip(RoundedCornerShape(11.dp))
                  )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.padding(top = 2.dp)) {
                  Text("Emergency 108 Ambulance", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = MaterialTheme.colorScheme.error)
                  Text("Call 108 or send an SMS to your configured emergency contact", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 5-second countdown banner if activated
            AnimatedVisibility(visible = isEmergencyCountingDown) {
              Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = LocalHealthColors.current.dangerContainer),
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
              ) {
                Row(
                  modifier = Modifier.padding(10.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text("Sending emergency SMS in ${emergencyCountdownSeconds}s...", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = LocalHealthColors.current.danger)
                  Button(
                    onClick = {
                      isEmergencyCountingDown = false
                      Toast.makeText(context, "Emergency SOS alert cancelled", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.heightIn(min = AppTouchTarget.dp),
                    colors = ButtonDefaults.buttonColors(
                      containerColor = MaterialTheme.colorScheme.surface,
                      contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    border = BorderStroke(1.dp, LocalHealthColors.current.danger),
                    shape = RoundedCornerShape(6.dp)
                  ) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurface, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                  }
                }
              }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
              Button(
                onClick = {
                  val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:108"))
                  context.startActivity(intent)
                },
                colors = ButtonDefaults.buttonColors(containerColor = LocalHealthColors.current.danger),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp),
                modifier = Modifier.weight(1f).height(46.dp)
              ) {
                Box(
                  modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(LocalHealthColors.current.onDanger.copy(alpha = 0.18f)),
                  contentAlignment = Alignment.Center
                ) {
                  AsyncImage(
                    model = "file:///android_asset/call.gif",
                    contentDescription = null,
                    imageLoader = gifImageLoader,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                      .size(26.dp)
                      .clip(RoundedCornerShape(8.dp))
                  )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "CALL 108 NOW",
                  fontFamily = ModernDisplayFontFamily,
                  fontSize = 11.5.sp,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1
                )
              }

              OutlinedButton(
                onClick = {
                  if (!isEmergencyCountingDown) {
                    isEmergencyCountingDown = true
                  }
                },
                border = BorderStroke(1.dp, LocalHealthColors.current.danger),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp),
                modifier = Modifier.weight(1f).height(46.dp)
              ) {
                Box(
                  modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(LocalHealthColors.current.danger.copy(alpha = 0.10f)),
                  contentAlignment = Alignment.Center
                ) {
<<<<<<< HEAD
                  AsyncImage(
                    model = "file:///android_asset/sos.gif",
                    contentDescription = "SOS",
                    imageLoader = gifImageLoader,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                      .size(22.dp)
                      .clip(RoundedCornerShape(6.dp))
=======
                  Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = LocalHealthColors.current.danger,
                    modifier = Modifier.size(18.dp)
>>>>>>> origin/main
                  )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = if (isEmergencyCountingDown) "Sending in ${emergencyCountdownSeconds}s..." else "Send SOS Alert (5s)",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = LocalHealthColors.current.danger,
                  maxLines = 1
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          CommunityNoticeCard(
            notice = currentCommunityNotice,
            currentIndex = safeNoticeIndex,
            totalNotices = rotatingNotices.size,
            onOpenAll = { showNoticesDialog = true },
<<<<<<< HEAD
            onSelectNotice = { index -> currentNoticeIndex = index },
=======
>>>>>>> origin/main
            imageLoader = gifImageLoader,
            modifier = Modifier.fillMaxWidth()
          )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Spacer(modifier = Modifier.height(14.dp))

        Spacer(modifier = Modifier.height(86.dp))
      }
    }

    AnimatedVisibility(
      visible = isBottomBarVisible && !showAccountScreen,
      enter = fadeIn(animationSpec = tween(200)),
      exit = fadeOut(animationSpec = tween(160)),
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(end = 16.dp, bottom = 86.dp)
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier
          .size(56.dp)
          .clickable { onNavigateToAiChat(null) }
      ) {
        Box(contentAlignment = Alignment.Center) {
          AsyncImage(
            model = "file:///android_asset/Medibot.gif",
            contentDescription = "MediBot",
            imageLoader = gifImageLoader,
            modifier = Modifier
              .size(44.dp)
              .clip(RoundedCornerShape(14.dp))
          )
        }
      }
    }
  }
}

  // Add Family Member Dialog
  if (showAddMemberDialog) {
    AlertDialog(
      onDismissRequest = { showAddMemberDialog = false },
<<<<<<< HEAD
      properties = DialogProperties(decorFitsSystemWindows = false),
      title = { Text("Add Household Member") },
      text = {
        Column(
          modifier = Modifier
            .imePadding()
            .heightIn(max = 460.dp)
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
=======
      title = { Text("Add Household Member") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
>>>>>>> origin/main
          OutlinedTextField(
            value = newMemberName,
            onValueChange = { newMemberName = it },
            label = { Text("Full Name") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
          )
          OutlinedTextField(
            value = newMemberRelationship,
            onValueChange = { newMemberRelationship = it },
            label = { Text("Relationship (Child, Mother, Spouse, etc.)") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = newMemberAge,
              onValueChange = { newMemberAge = it },
              label = { Text("Age") },
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
              value = newMemberBloodGroup,
              onValueChange = { newMemberBloodGroup = it },
              label = { Text("Blood") },
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.weight(1f)
            )
          }
        }
      },
      confirmButton = {
        Button(
          onClick = {
            if (newMemberName.isNotBlank()) {
              HealthDataManager.addFamilyMember(
                FamilyMember(
                  id = "FM-${UUID.randomUUID().toString().take(4)}",
                  name = newMemberName,
                  relationship = newMemberRelationship,
                  age = newMemberAge.toIntOrNull() ?: 0,
                  gender = newMemberGender,
                  bloodGroup = newMemberBloodGroup,
                  allergies = newMemberAllergies,
                  avatarInitial = newMemberName.trim().take(1).uppercase().ifEmpty { "P" }
                )
              )
              showAddMemberDialog = false
              Toast.makeText(context, "$newMemberName added to family profile", Toast.LENGTH_SHORT).show()
            }
          },
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
          Text("Add Member")
        }
      },
      dismissButton = {
        TextButton(onClick = { showAddMemberDialog = false }) { Text("Cancel") }
      }
    )
  }

  if (showNoticesDialog) {
    val actionableAlerts = alertsList
      .filter { it.isActionable() && it.validFrom <= noticeClock && it.validUntil > noticeClock }
      .sortedByDescending { it.createdAt }
<<<<<<< HEAD
    ModalBottomSheet(
      onDismissRequest = { showNoticesDialog = false },
      sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
      containerColor = MaterialTheme.colorScheme.surface,
      tonalElevation = 2.dp
    ) {
      CommunityNoticesSheet(
        alerts = actionableAlerts,
        initialNoticeId = currentCommunityNotice?.id,
        onClose = { showNoticesDialog = false }
      )
    }
=======
    AlertDialog(
      onDismissRequest = { showNoticesDialog = false },
      modifier = Modifier.fillMaxWidth(0.95f),
      properties = DialogProperties(usePlatformDefaultWidth = false),
      text = {
        if (actionableAlerts.isEmpty()) {
          Text("No active community notices at this time.", fontSize = 13.sp)
        } else {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 320.dp, max = 470.dp)
              .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            actionableAlerts.forEach { alert ->
              val categoryColor = when (alert.type) {
                AlertType.URGENT -> MaterialTheme.colorScheme.error
                AlertType.IMMUNIZATION -> MaterialTheme.colorScheme.tertiary
                AlertType.ADVISORY -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.secondary
              }
              Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Surface(
                      shape = RoundedCornerShape(percent = 50),
                      color = categoryColor.copy(alpha = 0.12f)
                    ) {
                      Text(
                        text = alert.type.displayName.uppercase(),
                        fontFamily = ModernDisplayFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = categoryColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                      )
                    }
                    Text(
                      text = CommunityAlertsManager.expiryCountdown(alert.validUntil),
                      fontFamily = ModernDisplayFontFamily,
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 11.sp,
                      color = MaterialTheme.colorScheme.primary
                    )
                  }
                  Spacer(modifier = Modifier.height(9.dp))
                  Text(
                    text = alert.title,
                    fontFamily = ModernDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  Spacer(modifier = Modifier.height(5.dp))
                  Text(
                    text = alert.messageText,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                  Spacer(modifier = Modifier.height(10.dp))
                  Text(
                    text = "SOURCE",
                    fontFamily = ModernDisplayFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                  Text(
                    text = alert.createdByAshaName.ifBlank { "Health Department" },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = "${alert.place} · ${alert.eventDate} · ${alert.eventTime}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                  )
                  Spacer(modifier = Modifier.height(10.dp))
                  Button(
                    onClick = {
                      LocaleManager.speakAloud(context, alert.messageText, R.raw.welcome_en)
                      CommunityAlertsManager.markAlertHeard(alert.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LocalHealthColors.current.success),
                    shape = RoundedCornerShape(9.dp),
                    modifier = Modifier.fillMaxWidth()
                  ) {
                    Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Listen to notice", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                  }
                }
              }
            }
          }
        }
      },
      confirmButton = {
        TextButton(onClick = { showNoticesDialog = false }) {
          Text("Close", fontWeight = FontWeight.Bold)
        }
      }
    )
>>>>>>> origin/main
  }

  if (showCheckInHistory) {
    CheckInHistoryScreen(
      history = displayedCheckInHistory,
      isLoading = isLoadingCheckInHistory,
      error = checkInHistoryError,
      pendingIds = pendingCheckInIds,
      onRetry = { checkInHistoryRefreshKey++ },
      onDismiss = { showCheckInHistory = false }
    )
  }

  if (activeDiagnosticDialog != null) {
    val isBreathingGuide = activeDiagnosticDialog == "MIND"
    val cameraAvailable = context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    val microphoneAvailable = context.packageManager.hasSystemFeature(PackageManager.FEATURE_MICROPHONE)
    val flashAvailable = context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)

    AlertDialog(
      onDismissRequest = {
        isBoxBreathingActive = false
        activeDiagnosticDialog = null
      },
      title = {
        Text(
          when (activeDiagnosticDialog) {
            "PPG" -> "Pulse and oxygen readings"
            "ANEMIA" -> "Anemia screening"
            "COUGH" -> "Lung screening"
            else -> "Guided breathing"
          },
          fontWeight = FontWeight.Bold
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          if (isBreathingGuide) {
            Text("Follow a comfortable 4-second inhale, hold, exhale, and rest cycle. No microphone, camera, or other sensor is used.")
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.secondaryContainer,
              modifier = Modifier.size(112.dp).align(Alignment.CenterHorizontally)
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
              ) {
                Text(
                  if (isBoxBreathingActive) boxBreathingPhase else "Ready",
                  fontWeight = FontWeight.Bold
                )
                Text(
                  if (isBoxBreathingActive) boxBreathingCountdown.toString() else "4",
                  fontSize = 28.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
            Text("This guide does not measure heart rate, oxygen, stress, or breathing. Stop if you feel uncomfortable.")
            Text("For mental-health support in India, call Tele-MANAS at 14416.")
          } else {
            Text(
              when (activeDiagnosticDialog) {
                "PPG" -> "This app cannot measure pulse or blood oxygen using this phone. Use a validated medical device and consult a health professional."
                "ANEMIA" -> "A phone camera cannot measure hemoglobin. Anemia screening requires an appropriate clinical assessment or blood test."
                else -> "Phone microphone audio cannot reliably screen for lung disease. Please consult a health professional for symptoms or concerns."
              }
            )
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.surfaceVariant
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
              ) {
                Text("Device availability", fontWeight = FontWeight.Bold)
                Text("Camera: ${if (cameraAvailable) "available" else "not detected"}")
                Text("Microphone: ${if (microphoneAvailable) "available" else "not detected"}")
                Text("Flash: ${if (flashAvailable) "available" else "not detected"}")
              }
            }
            Text("Hardware availability does not make these components medical measuring devices.")
          }
        }
      },
      confirmButton = {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          if (isBreathingGuide) {
            Button(onClick = { isBoxBreathingActive = !isBoxBreathingActive }) {
              Text(if (isBoxBreathingActive) "Stop guide" else "Start guide")
            }
          }
          TextButton(
            onClick = {
              isBoxBreathingActive = false
              activeDiagnosticDialog = null
            }
          ) {
            Text("Close")
          }
        }
      }
    )
  }
}

<<<<<<< HEAD
private data class NoticeVisualStyle(
  val accent: Color,
  val container: Color,
  val icon: ImageVector,
  val urgent: Boolean
)

@Composable
private fun noticeVisualStyle(type: AlertType): NoticeVisualStyle {
  val health = LocalHealthColors.current
  return when (type) {
    AlertType.URGENT, AlertType.OUTBREAK_WARNING -> NoticeVisualStyle(
      accent = health.danger,
      container = health.dangerContainer,
      icon = Icons.Default.Warning,
      urgent = true
    )
    AlertType.IMMUNIZATION, AlertType.VACCINATION_DAY -> NoticeVisualStyle(
      accent = MaterialTheme.colorScheme.secondary,
      container = MaterialTheme.colorScheme.secondaryContainer,
      icon = Icons.Default.Vaccines,
      urgent = false
    )
    AlertType.HEALTH_CAMP -> NoticeVisualStyle(
      accent = MaterialTheme.colorScheme.tertiary,
      container = MaterialTheme.colorScheme.tertiaryContainer,
      icon = Icons.Default.Event,
      urgent = false
    )
    AlertType.ADVISORY -> NoticeVisualStyle(
      accent = MaterialTheme.colorScheme.primary,
      container = MaterialTheme.colorScheme.primaryContainer,
      icon = Icons.Default.Notifications,
      urgent = false
    )
    else -> NoticeVisualStyle(
      accent = health.info,
      container = health.infoContainer,
      icon = Icons.Default.Campaign,
      urgent = false
    )
  }
}

=======
>>>>>>> origin/main
@Composable
private fun CommunityNoticeCard(
  notice: CommunityAlert?,
  currentIndex: Int,
  totalNotices: Int,
  onOpenAll: () -> Unit,
<<<<<<< HEAD
  onSelectNotice: (Int) -> Unit,
  imageLoader: ImageLoader,
  modifier: Modifier = Modifier
) {
  val style = notice?.let { noticeVisualStyle(it.type) }
  val accent = style?.accent ?: MaterialTheme.colorScheme.secondary
  val urgent = style?.urgent == true
  val activeCountText = stringResource(R.string.community_notices_active, totalNotices)
  val emptyTitle = stringResource(R.string.community_notices_all_caught_up)
  val emptyBody = stringResource(R.string.community_notices_empty_body)
  val tapToRead = stringResource(R.string.community_notices_tap_to_read)
  val cardContainer = if (urgent) {
    LocalHealthColors.current.dangerContainer.copy(alpha = 0.30f)
  } else {
    MaterialTheme.colorScheme.surface
  }
  val cardBorder = if (urgent) {
    LocalHealthColors.current.danger.copy(alpha = 0.30f)
  } else {
    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
  }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = cardContainer),
    border = BorderStroke(1.dp, cardBorder),
    modifier = modifier
      .clickable(onClickLabel = tapToRead, onClick = onOpenAll)
      .scrollReveal()
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(4.dp)
          .background(accent.copy(alpha = if (urgent) 0.9f else 0.55f))
      )
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(42.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(style?.container ?: MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
          ) {
            AsyncImage(
              model = assetFileUri("gif_files", "community_notice.gif"),
              contentDescription = null,
              imageLoader = imageLoader,
              contentScale = ContentScale.Fit,
              modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(R.string.community_notices_title),
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 14.5.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = stringResource(R.string.community_notices_subtitle),
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
          if (totalNotices > 0) {
            Surface(
              shape = RoundedCornerShape(percent = 50),
              color = accent.copy(alpha = 0.12f)
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              ) {
                Box(
                  modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(accent)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = activeCountText,
                  fontFamily = ModernDisplayFontFamily,
                  fontWeight = FontWeight.ExtraBold,
                  fontSize = 10.5.sp,
                  color = accent,
                  maxLines = 1
                )
              }
            }
          }
        }

        Crossfade(
          targetState = notice,
          animationSpec = tween(360, easing = FastOutSlowInEasing)
        ) { activeNotice ->
          if (activeNotice == null) {
            Column(
              modifier = Modifier.fillMaxWidth().heightIn(min = 78.dp),
              verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
              Text(
                text = emptyTitle,
                fontFamily = ModernDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = emptyBody,
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 16.sp
              )
            }
          } else {
            val noticeStyle = noticeVisualStyle(activeNotice.type)
            Column(
              modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp),
              verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                  shape = RoundedCornerShape(percent = 50),
                  color = noticeStyle.accent.copy(alpha = 0.12f),
                  modifier = Modifier.weight(1f, fill = false)
                ) {
                  Text(
                    text = activeNotice.type.displayName.uppercase(),
                    fontFamily = ModernDisplayFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    color = noticeStyle.accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = CommunityAlertsManager.expiryCountdown(activeNotice.validUntil),
                  fontFamily = ModernDisplayFontFamily,
                  fontWeight = FontWeight.SemiBold,
                  fontSize = 10.5.sp,
                  color = MaterialTheme.colorScheme.primary,
                  maxLines = 1
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = activeNotice.title,
                fontFamily = ModernDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = activeNotice.messageText,
                fontSize = 12.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 17.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
              )
              Spacer(modifier = Modifier.height(10.dp))
              Row(verticalAlignment = Alignment.CenterVertically) {
                val dotCount = if (totalNotices == 0) 1 else totalNotices
                repeat(dotCount) { index ->
                  val selected = index == currentIndex
                  val dotWidth by animateDpAsState(
                    targetValue = if (selected) 16.dp else 6.dp,
                    animationSpec = tween(300, easing = FastOutSlowInEasing),
                    label = "notice_dot_width"
                  )
                  val dotColor = if (selected) {
                    noticeStyle.accent
                  } else {
                    MaterialTheme.colorScheme.outlineVariant
                  }
                  Box(
                    modifier = Modifier
                      .size(width = 20.dp, height = 20.dp)
                      .clip(CircleShape)
                      .clickable { onSelectNotice(index) },
                    contentAlignment = Alignment.Center
                  ) {
                    Box(
                      modifier = Modifier
                        .width(dotWidth)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                    )
                  }
                }
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                  imageVector = Icons.Default.Person,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                  text = activeNotice.createdByAshaName.ifBlank { activeNotice.place },
                  fontSize = 10.5.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f)
                )
                Icon(
                  imageVector = Icons.Default.ChevronRight,
                  contentDescription = null,
                  tint = noticeStyle.accent,
                  modifier = Modifier.size(16.dp)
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
private fun CommunityNoticesSheet(
  alerts: List<CommunityAlert>,
  initialNoticeId: String?,
  onClose: () -> Unit
) {
  val context = LocalContext.current
  val showFilters = alerts.size > 3
  var filterKey by remember { mutableStateOf("all") }
  var expandedId by remember(initialNoticeId) {
    mutableStateOf(
      initialNoticeId?.takeIf { id -> alerts.any { it.id == id } } ?: alerts.firstOrNull()?.id
    )
  }
  var playingId by remember { mutableStateOf<String?>(null) }
  val filteredAlerts = remember(alerts, filterKey) {
    when (filterKey) {
      "urgent" -> alerts.filter {
        it.type == AlertType.URGENT || it.type == AlertType.OUTBREAK_WARNING
      }
      "camps" -> alerts.filter {
        it.type == AlertType.HEALTH_CAMP ||
          it.type == AlertType.VACCINATION_DAY ||
          it.type == AlertType.IMMUNIZATION
      }
      else -> alerts
    }
  }
  DisposableEffect(Unit) {
    onDispose { LocaleManager.stopSpeaking() }
  }

  val closeLabel = stringResource(R.string.community_notices_close)
  val emptyTitle = stringResource(R.string.community_notices_all_caught_up)
  val emptyBody = stringResource(R.string.community_notices_empty_body)

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .then(if (alerts.isEmpty()) Modifier else Modifier.fillMaxHeight(0.86f))
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = AppSpacing.xl, end = AppSpacing.lg, top = AppSpacing.sm, bottom = AppSpacing.md),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(R.string.community_notices_title),
          fontFamily = ModernDisplayFontFamily,
          fontWeight = FontWeight.Bold,
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = stringResource(R.string.community_notices_active, alerts.size),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      IconButton(
        onClick = onClose,
        modifier = Modifier.size(AppTouchTarget.dp)
      ) {
        Icon(
          imageVector = Icons.Default.Close,
          contentDescription = closeLabel,
          tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    if (showFilters) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = AppSpacing.xl)
          .padding(bottom = AppSpacing.sm),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
      ) {
        val filterOptions = listOf(
          "all" to stringResource(R.string.community_notices_filter_all),
          "urgent" to stringResource(R.string.community_notices_filter_urgent),
          "camps" to stringResource(R.string.community_notices_filter_camps)
        )
        filterOptions.forEach { (key, label) ->
          FilterChip(
            selected = filterKey == key,
            onClick = {
              filterKey = key
              expandedId = when (key) {
                "urgent" -> alerts.firstOrNull {
                  it.type == AlertType.URGENT || it.type == AlertType.OUTBREAK_WARNING
                }?.id
                "camps" -> alerts.firstOrNull {
                  it.type == AlertType.HEALTH_CAMP ||
                    it.type == AlertType.VACCINATION_DAY ||
                    it.type == AlertType.IMMUNIZATION
                }?.id
                else -> alerts.firstOrNull()?.id
              }
            },
            label = {
              Text(
                text = label,
                fontFamily = ModernDisplayFontFamily,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold
              )
            }
          )
        }
      }
    }

    if (alerts.isEmpty()) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = AppSpacing.xl, vertical = AppSpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
      ) {
        Box(
          modifier = Modifier
            .size(64.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Notifications,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(30.dp)
          )
        }
        Text(
          text = emptyTitle,
          fontFamily = ModernDisplayFontFamily,
          fontWeight = FontWeight.Bold,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = emptyBody,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(AppSpacing.xs))
        HealthSecondaryButton(text = closeLabel, onClick = onClose)
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxWidth().weight(1f),
        contentPadding = PaddingValues(
          start = AppSpacing.xl,
          end = AppSpacing.xl,
          bottom = AppSpacing.xxl
        ),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
      ) {
        items(filteredAlerts, key = { it.id }) { alert ->
          NoticeSheetRow(
            alert = alert,
            expanded = alert.id == expandedId,
            playing = playingId == alert.id,
            onToggle = {
              expandedId = if (expandedId == alert.id) null else alert.id
            },
            onListen = {
              if (playingId == alert.id) {
                LocaleManager.stopSpeaking()
                playingId = null
              } else {
                playingId = alert.id
                LocaleManager.speakAloud(context, alert.messageText, R.raw.welcome_en) {
                  if (playingId == alert.id) playingId = null
                }
              }
              CommunityAlertsManager.markAlertHeard(alert.id)
            },
            onMarkRead = { CommunityAlertsManager.markAlertHeard(alert.id) }
          )
        }
      }
    }
  }
}

@Composable
private fun NoticeSheetRow(
  alert: CommunityAlert,
  expanded: Boolean,
  playing: Boolean,
  onToggle: () -> Unit,
  onListen: () -> Unit,
  onMarkRead: () -> Unit
) {
  val style = noticeVisualStyle(alert.type)
  val heard = alert.isHeardByCurrentUser
  val source = alert.createdByAshaName.ifBlank {
    alert.place.ifBlank { stringResource(R.string.community_notices_health_department) }
  }
  val venue = listOf(alert.place, alert.district).filter { it.isNotBlank() }.joinToString(" · ")
  val whenText = listOf(alert.eventDate, alert.eventTime).filter { it.isNotBlank() }.joinToString(" · ")
  val toggleLabel = stringResource(
    if (expanded) R.string.community_notices_collapse else R.string.community_notices_expand
  )

  Surface(
    shape = RoundedCornerShape(AppRadius.card),
    color = if (expanded) {
      MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    } else {
      MaterialTheme.colorScheme.surface
    },
    border = BorderStroke(
      1.dp,
      if (expanded) style.accent.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    ),
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClickLabel = toggleLabel, onClick = onToggle)
      .animateContentSize()
=======
  imageLoader: ImageLoader,
  modifier: Modifier = Modifier
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier.clickable(onClick = onOpenAll).scrollReveal()
>>>>>>> origin/main
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
<<<<<<< HEAD
            .size(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(style.container),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = style.icon,
            contentDescription = null,
            tint = style.accent,
            modifier = Modifier.size(20.dp)
=======
            .size(44.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer),
          contentAlignment = Alignment.Center
        ) {
          AsyncImage(
            model = "file:///android_asset/community_notice.gif",
            contentDescription = null,
            imageLoader = imageLoader,
            contentScale = ContentScale.Fit,
            modifier = Modifier
              .size(34.dp)
              .clip(RoundedCornerShape(11.dp))
>>>>>>> origin/main
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
<<<<<<< HEAD
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Text(
              text = alert.type.displayName.uppercase(),
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.ExtraBold,
              fontSize = 10.sp,
              color = style.accent,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f, fill = false)
            )
            if (!heard) {
              Surface(
                shape = RoundedCornerShape(percent = 50),
                color = style.accent.copy(alpha = 0.14f)
              ) {
                Text(
                  text = stringResource(R.string.community_notices_new),
                  fontFamily = ModernDisplayFontFamily,
                  fontWeight = FontWeight.ExtraBold,
                  fontSize = 9.sp,
                  color = style.accent,
                  maxLines = 1,
                  modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = alert.title,
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = if (expanded) 3 else 2,
            overflow = TextOverflow.Ellipsis
          )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
          imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(20.dp)
        )
      }

      if (expanded) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
          text = alert.messageText,
          fontSize = 13.sp,
          lineHeight = 19.sp,
          color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          if (venue.isNotBlank()) {
            NoticeMetaRow(icon = Icons.Default.Place, text = venue)
          }
          if (whenText.isNotBlank()) {
            NoticeMetaRow(icon = Icons.Default.Schedule, text = whenText)
          }
          if (alert.service.isNotBlank()) {
            NoticeMetaRow(icon = Icons.Default.MedicalServices, text = alert.service)
          }
          NoticeMetaRow(icon = Icons.Default.Person, text = source)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
        ) {
          Button(
            onClick = onListen,
            shape = RoundedCornerShape(AppRadius.control),
            colors = ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            modifier = Modifier.heightIn(min = 44.dp)
          ) {
            Icon(
              imageVector = if (playing) Icons.Default.Stop else Icons.Default.PlayArrow,
              contentDescription = null,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(
                if (playing) R.string.community_notices_playing else R.string.community_notices_listen
              ),
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold
            )
          }
          if (heard) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 4.dp)
            ) {
              Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = LocalHealthColors.current.success,
                modifier = Modifier.size(15.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = stringResource(R.string.community_notices_read),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = LocalHealthColors.current.success
              )
            }
          } else {
            TextButton(
              onClick = onMarkRead,
              modifier = Modifier.heightIn(min = 44.dp)
            ) {
              Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(15.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = stringResource(R.string.community_notices_mark_read),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
=======
          Text(
            text = "Community Notices",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "Live ASHA & health updates",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Surface(
          shape = RoundedCornerShape(percent = 50),
          color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.10f)
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
          ) {
            Box(
              modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondary)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "LIVE",
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.ExtraBold,
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.secondary
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Crossfade(
        targetState = notice,
        animationSpec = tween(520, easing = FastOutSlowInEasing)
      ) { activeNotice ->
        Column(modifier = Modifier.fillMaxWidth().heightIn(min = 82.dp)) {
          if (activeNotice == null) {
            Text(
              text = "No active notices right now",
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "New ASHA announcements will appear here automatically.",
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              lineHeight = 15.sp
            )
          } else {
            Text(
              text = activeNotice.type.displayName.uppercase(),
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.ExtraBold,
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
              text = activeNotice.title,
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 13.5.sp,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
              text = activeNotice.messageText,
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              lineHeight = 15.sp,
              maxLines = 2
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = activeNotice.createdByAshaName.ifBlank { activeNotice.place },
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                modifier = Modifier.weight(1f, fill = false)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = CommunityAlertsManager.expiryCountdown(activeNotice.validUntil),
                fontFamily = ModernDisplayFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.primary
>>>>>>> origin/main
              )
            }
          }
        }
<<<<<<< HEAD
      } else {
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = alert.messageText,
          fontSize = 11.5.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = CommunityAlertsManager.expiryCountdown(alert.validUntil),
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.5.sp,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1
          )
          Spacer(modifier = Modifier.width(AppSpacing.sm))
          Text(
            text = source,
            fontSize = 10.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
          )
=======
      }

      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
      ) {
        val dotCount = if (totalNotices == 0) 3 else totalNotices
        repeat(dotCount) { index ->
          val selected = index == currentIndex
          val dotWidth by animateDpAsState(
            targetValue = if (selected) 18.dp else 6.dp,
            animationSpec = tween(320, easing = FastOutSlowInEasing)
          )
          val dotColor = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
          Box(
            modifier = Modifier
              .width(dotWidth)
              .height(6.dp)
              .clip(CircleShape)
              .background(dotColor)
          )
          if (index != dotCount - 1) {
            Spacer(modifier = Modifier.width(5.dp))
          }
>>>>>>> origin/main
        }
      }
    }
  }
}

<<<<<<< HEAD
@Composable
private fun NoticeMetaRow(icon: ImageVector, text: String) {
  Row(
    verticalAlignment = Alignment.Top,
    horizontalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(14.dp).padding(top = 1.dp)
    )
    Text(
      text = text,
      fontSize = 11.5.sp,
      lineHeight = 16.sp,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.weight(1f)
    )
  }
}

=======
>>>>>>> origin/main
private fun checkInMonthBounds(monthKey: String): Pair<Long, Long>? {
  val parsed = SimpleDateFormat("yyyy-MM", Locale.getDefault()).parse(monthKey) ?: return null
  val start = Calendar.getInstance().apply {
    time = parsed
    set(Calendar.DAY_OF_MONTH, 1)
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
  }
  val end = Calendar.getInstance().apply {
    timeInMillis = start.timeInMillis
    add(Calendar.MONTH, 1)
  }
  return start.timeInMillis to end.timeInMillis
}

<<<<<<< HEAD
private enum class CheckInHistoryFilter(val label: String, val days: Int?) {
  LAST_7("Last 7 days", 7),
  LAST_30("Last 30 days", 30),
  LAST_90("Last 90 days", 90),
  ALL("All time", null)
}

=======
>>>>>>> origin/main
@Composable
private fun CheckInHistoryScreen(
  history: List<DailyHealthLog>,
  isLoading: Boolean,
  error: String?,
  pendingIds: Set<String>,
  onRetry: () -> Unit,
  onDismiss: () -> Unit
) {
  BackHandler(enabled = true) { onDismiss() }

<<<<<<< HEAD
  var filter by remember { mutableStateOf(CheckInHistoryFilter.LAST_30) }
  val filteredHistory = remember(history, filter) {
    val cutoff = filter.days?.let { System.currentTimeMillis() - it * 24L * 60L * 60L * 1000L }
    if (cutoff == null) history else history.filter { it.timestamp >= cutoff }
  }
=======
  var monthFilter by remember { mutableStateOf("ALL") }
  var monthMenuExpanded by remember { mutableStateOf(false) }
  val monthOptions = remember(history) {
    val monthFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())
    val labelFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    val currentKey = monthFormat.format(Date())
    val lastKey = monthFormat.format(Calendar.getInstance().apply { add(Calendar.MONTH, -1) }.time)
    val savedMonths = history.asSequence()
      .map { monthFormat.format(Date(it.timestamp)) }
      .filter { it != currentKey && it != lastKey }
      .distinct()
      .sortedDescending()
      .map { key -> key to labelFormat.format(monthFormat.parse(key) ?: Date()) }
      .toList()
    listOf("ALL" to "All time", "THIS" to "This month", "LAST" to "Last month") + savedMonths
  }
  val filteredHistory = remember(history, monthFilter) {
    val bounds = when (monthFilter) {
      "ALL" -> null
      "THIS" -> checkInMonthBounds(SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date()))
      "LAST" -> checkInMonthBounds(
        SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(
          Calendar.getInstance().apply { add(Calendar.MONTH, -1) }.time
        )
      )
      else -> checkInMonthBounds(monthFilter)
    }
    if (bounds == null) {
      history
    } else {
      history.filter { it.timestamp >= bounds.first && it.timestamp < bounds.second }
    }
  }
  val selectedMonthLabel = monthOptions.first { it.first == monthFilter }.second
>>>>>>> origin/main

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .statusBarsPadding()
  ) {
<<<<<<< HEAD
    Column(modifier = Modifier.fillMaxSize()) {
      ModernScreenHeader(
        title = "Check-in history",
        subtitle = when {
          isLoading -> "Loading saved check-ins…"
          history.isEmpty() -> "Your daily check-ins will appear here"
          else -> "${filteredHistory.size} of ${history.size} ${if (history.size == 1) "entry" else "entries"}"
        },
        onBack = onDismiss
      )

      LazyRow(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        items(CheckInHistoryFilter.entries.toList(), key = { it.name }) { option ->
          val selected = filter == option
          FilterChip(
            selected = selected,
            onClick = { filter = option },
            label = {
              Text(
                option.label,
                fontFamily = ModernDisplayFontFamily,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 12.sp
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
          )
        }
      }

      if (error != null && filteredHistory.isEmpty() && !isLoading) {
        Column(
          modifier = Modifier.fillMaxWidth().weight(1f).padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
        ) {
          Icon(Icons.Default.CloudOff, contentDescription = null, tint = LocalHealthColors.current.warning, modifier = Modifier.size(32.dp))
          Spacer(modifier = Modifier.height(8.dp))
          Text(error, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
          Spacer(modifier = Modifier.height(10.dp))
          TextButton(onClick = onRetry) { Text("Try again") }
        }
      } else if (isLoading) {
        Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
      } else if (filteredHistory.isEmpty()) {
        Column(
          modifier = Modifier.fillMaxWidth().weight(1f).padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
        ) {
          Box(
            modifier = Modifier
              .size(64.dp)
              .clip(RoundedCornerShape(20.dp))
              .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Default.History, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(30.dp))
          }
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = if (history.isEmpty()) "No check-ins saved yet" else "No check-ins in ${filter.label.lowercase()}",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = if (history.isEmpty()) {
              "Your daily check-ins will appear here and can be shared with your care team."
            } else {
              "Try a wider time range to see older check-ins."
            },
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
          )
        }
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxWidth().weight(1f),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          if (error != null || pendingIds.isNotEmpty()) {
            item {
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = LocalHealthColors.current.warningContainer,
                modifier = Modifier.fillMaxWidth()
              ) {
                Text(
                  text = if (error != null) {
                    "Backend unavailable. On-device check-ins below are waiting to upload."
                  } else {
                    "Some check-ins are waiting to upload. Open history again after syncing."
                  },
                  fontSize = 11.5.sp,
                  color = LocalHealthColors.current.onWarningContainer,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
              }
            }
          }
          items(filteredHistory, key = { it.id }) { log ->
            CheckInHistoryItem(log = log, waitingToUpload = log.id in pendingIds)
          }
          item { Spacer(modifier = Modifier.height(16.dp)) }
        }
      }
=======
    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Default.History, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(21.dp))
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Daily check-in history",
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 20.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = if (isLoading) {
                "Loading saved check-ins…"
              } else if (monthFilter == "ALL") {
                "${history.size} saved ${if (history.size == 1) "entry" else "entries"}, newest first"
              } else {
                "${filteredHistory.size} of ${history.size} saved ${if (history.size == 1) "entry" else "entries"} • $selectedMonthLabel"
              },
              fontSize = 12.5.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
          OutlinedButton(
            onClick = { monthMenuExpanded = true },
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = "Period: $selectedMonthLabel",
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 12.5.sp,
              modifier = Modifier.weight(1f)
            )
            Icon(
              Icons.Default.ArrowDropDown,
              contentDescription = "Choose check-in period",
              modifier = Modifier.size(17.dp)
            )
          }
          DropdownMenu(
            expanded = monthMenuExpanded,
            onDismissRequest = { monthMenuExpanded = false }
          ) {
            monthOptions.forEach { (key, label) ->
              DropdownMenuItem(
                text = { Text(label, fontSize = 12.5.sp) },
                onClick = {
                  monthFilter = key
                  monthMenuExpanded = false
                }
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (error != null && filteredHistory.isEmpty()) {
          Column(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
          ) {
            Icon(Icons.Default.CloudOff, contentDescription = null, tint = LocalHealthColors.current.warning, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = error,
              fontSize = 12.5.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            TextButton(onClick = onRetry) { Text("Try again") }
          }
        } else if (isLoading) {
          Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
          }
        } else if (filteredHistory.isEmpty()) {
          Column(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
          ) {
            Icon(Icons.Default.Description, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(36.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = if (monthFilter == "ALL") "No check-ins saved yet" else "No check-ins in $selectedMonthLabel",
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.5.sp
            )
            Text(
              text = if (monthFilter == "ALL") {
                "Your daily check-ins will appear here and can be shared with your care team."
              } else {
                "Choose All time or another period to see your saved check-ins."
              },
              fontSize = 11.5.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center
            )
          }
        } else {
          if (error != null || pendingIds.isNotEmpty()) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = LocalHealthColors.current.warningContainer,
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(
                text = if (error != null) {
                  "Backend unavailable. On-device check-ins below are waiting to upload."
                } else {
                  "Some check-ins are waiting to upload. Open history again after syncing."
                },
                fontSize = 11.sp,
                color = LocalHealthColors.current.onWarningContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
              )
            }
            Spacer(modifier = Modifier.height(10.dp))
          }
          LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            items(filteredHistory, key = { it.id }) { log ->
              CheckInHistoryItem(log = log, waitingToUpload = log.id in pendingIds)
            }
          }
        }
>>>>>>> origin/main
    }
  }
}

@Composable
private fun CheckInHistoryItem(log: DailyHealthLog, waitingToUpload: Boolean = false) {
  val context = LocalContext.current
<<<<<<< HEAD
  val danger = log.hasDangerousVitals() || log.painSeverity >= 7
  val statusColor = when {
    danger -> LocalHealthColors.current.danger
=======
  val strokeSigns = buildList {
    if (log.strokeFaceDroop) add("Face droop")
    if (log.strokeArmWeakness) add("Arm weakness")
    if (log.strokeSpeechDifficulty) add("Speech trouble")
    if (log.strokeSevereHeadache) add("Severe headache / vision change")
  }
  val dangerPressure = log.hasDangerousVitals()
  val severityColor = when {
    strokeSigns.isNotEmpty() || dangerPressure -> LocalHealthColors.current.danger
    log.painSeverity >= 7 -> LocalHealthColors.current.danger
>>>>>>> origin/main
    log.painSeverity >= 4 -> LocalHealthColors.current.warning
    else -> LocalHealthColors.current.success
  }
  val symptomLabels = log.primarySymptoms.map {
<<<<<<< HEAD
    if (it == "blood_pressure_stroke_check") "BP & stroke check" else it
  }
  val bpText = if (log.systolic > 0 && log.diastolic > 0) {
    buildString {
      append("BP ${log.systolic}/${log.diastolic} mmHg")
      if (log.pulse > 0) append(" · Pulse ${log.pulse} bpm")
    }
  } else {
    log.vitalsSnapshot.ifBlank { "BP / pulse not recorded" }
  }
  val detailText = listOfNotNull(
    log.bodyRegion.takeIf(String::isNotBlank),
    symptomLabels.takeIf(List<String>::isNotEmpty)?.joinToString(", "),
    log.duration.takeIf(String::isNotBlank)
  ).joinToString(" · ").ifBlank { "Daily check-in saved on this device" }
=======
    if (it == "blood_pressure_stroke_check") "Blood pressure & stroke check" else it
  }
>>>>>>> origin/main
  val audioSource = when {
    log.audioNoteLocalPath.isNotBlank() && File(log.audioNoteLocalPath).exists() -> log.audioNoteLocalPath
    log.audioNoteUrl.isNotBlank() -> log.audioNoteUrl
    else -> ""
  }
<<<<<<< HEAD

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.18f)),
    tonalElevation = 1.dp,
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
      Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = statusColor.copy(alpha = 0.12f)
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
              color = statusColor
            )
            Text(
              text = SimpleDateFormat("MMM", Locale.getDefault()).format(Date(log.timestamp)),
              fontFamily = ModernDisplayFontFamily,
              fontSize = 9.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = statusColor.copy(alpha = 0.85f)
            )
          }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = log.overallFeeling.ifBlank { "Daily check-in" },
              fontFamily = ModernDisplayFontFamily,
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f)
            )
            Surface(shape = RoundedCornerShape(percent = 50), color = statusColor.copy(alpha = 0.12f)) {
              Text(
                text = if (danger) "Attention" else if (log.painSeverity >= 4) "Moderate" else "Recorded",
                fontFamily = ModernDisplayFontFamily,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = statusColor,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
              )
            }
          }
          Text(
            text = formatCheckInTimestamp(log.timestamp),
            fontSize = 10.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
          )
          Text(
            text = bpText,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 3.dp)
          )
          Text(
            text = detailText,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 1.dp)
          )
          if (waitingToUpload) {
            Surface(
              shape = RoundedCornerShape(7.dp),
              color = LocalHealthColors.current.warningContainer,
              modifier = Modifier.padding(top = 6.dp)
            ) {
              Text(
                text = "Waiting to upload",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = LocalHealthColors.current.onWarningContainer,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
=======
  val bpText = if (log.systolic > 0 && log.diastolic > 0) {
    buildString {
      append("BP: ${log.systolic}/${log.diastolic} mmHg")
      if (log.pulse > 0) append(" • Pulse: ${log.pulse} bpm")
    }
  } else {
    log.vitalsSnapshot.ifBlank { "BP / pulse: not recorded" }
  }
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = severityColor.copy(alpha = 0.045f)),
    border = BorderStroke(1.dp, severityColor.copy(alpha = 0.24f))
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(4.dp)
          .background(
            Brush.horizontalGradient(
              listOf(severityColor, severityColor.copy(alpha = 0.38f), severityColor.copy(alpha = 0f))
            )
          )
      )
      Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = formatCheckInTimestamp(log.timestamp),
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          if (audioSource.isNotBlank()) {
            Spacer(modifier = Modifier.width(6.dp))
            Box(
              modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                Icons.Default.PlayArrow,
                contentDescription = "Voice note attached",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(13.dp)
>>>>>>> origin/main
              )
            }
          }
        }
<<<<<<< HEAD
      }
      if (log.patientNotes.isNotBlank()) {
        Text(
          text = "“${log.patientNotes}”",
          fontSize = 11.5.sp,
          fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(top = 8.dp)
        )
      }
      if (audioSource.isNotBlank()) {
        Spacer(modifier = Modifier.height(8.dp))
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.secondaryContainer,
=======
        Spacer(modifier = Modifier.width(6.dp))
        Surface(
          shape = RoundedCornerShape(percent = 50),
          color = severityColor.copy(alpha = 0.12f)
        ) {
          Text(
            text = log.overallFeeling.ifBlank { "Not recorded" },
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = severityColor,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
          )
        }
      }
      if (waitingToUpload) {
        Spacer(modifier = Modifier.height(6.dp))
        Surface(shape = RoundedCornerShape(7.dp), color = LocalHealthColors.current.warningContainer) {
          Text(
            text = "Waiting to upload",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = LocalHealthColors.current.onWarningContainer,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
          )
        }
      }
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = bpText,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = "Stroke signs: ${strokeSigns.joinToString(", ").ifBlank { "none reported" }}",
        fontSize = 12.sp,
        color = if (strokeSigns.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else LocalHealthColors.current.danger,
        modifier = Modifier.padding(top = 3.dp)
      )
      Text(
        text = if (symptomLabels.isEmpty()) {
          "Symptoms: Not recorded"
        } else {
          "Symptoms: ${symptomLabels.joinToString(", ")}"
        },
        fontSize = 12.5.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 3.dp)
      )
      Text(
        text = "Pain ${log.painSeverity}/10 • ${log.bodyRegion.ifBlank { "General" }} • ${log.duration.ifBlank { "Not recorded" }}",
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 3.dp)
      )
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 6.dp)) {
        val medsLabel = when (log.medicationTakenStatus) {
          "YES" -> "Meds: Taken"
          "MISSED" -> "Meds: Missed"
          "NOT_YET" -> "Meds: Not yet"
          else -> "Meds: Not recorded"
        }
        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
          Text(medsLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
        }
        log.restedBeforeReading?.let { rested ->
          Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
            Text("Rested: ${if (rested) "Yes" else "No"}", fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
          }
        }
        if (log.triggerTags.isNotEmpty()) {
          Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
            Text(
              text = "Triggers: ${log.triggerTags.joinToString(", ")}",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
            )
          }
        }
      }
      if (audioSource.isNotBlank()) {
        Spacer(modifier = Modifier.height(10.dp))
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.secondaryContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
>>>>>>> origin/main
          modifier = Modifier.fillMaxWidth().clickable {
            AudioNoteRecorder.stopPlaying()
            val localFile = File(audioSource)
            val started = if (localFile.exists()) {
              AudioNoteRecorder.play(localFile)
            } else {
              AudioNoteRecorder.playUrl(context, audioSource)
            }
            if (!started) {
              Toast.makeText(context, "Voice note could not be played. Check your connection.", Toast.LENGTH_SHORT).show()
            }
          }
        ) {
          Row(
<<<<<<< HEAD
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier.size(34.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
=======
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier.size(38.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
>>>>>>> origin/main
              contentAlignment = Alignment.Center
            ) {
              Icon(
                Icons.Default.PlayArrow,
                contentDescription = "Play check-in voice note",
                tint = MaterialTheme.colorScheme.onPrimary,
<<<<<<< HEAD
                modifier = Modifier.size(19.dp)
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
=======
                modifier = Modifier.size(22.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
>>>>>>> origin/main
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Listen to voice note",
                fontFamily = ModernDisplayFontFamily,
<<<<<<< HEAD
                fontSize = 12.sp,
=======
                fontSize = 13.sp,
>>>>>>> origin/main
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
              )
              Text(
<<<<<<< HEAD
                text = "Recorded with this check-in · ${log.audioDurationSec}s",
                fontSize = 10.5.sp,
=======
                text = "Recorded with this check-in • ${log.audioDurationSec}s",
                fontSize = 11.sp,
>>>>>>> origin/main
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.82f)
              )
            }
          }
        }
      }
<<<<<<< HEAD
=======
      if (log.patientNotes.isNotBlank()) {
        Text(
        text = "“${log.patientNotes}”",
        fontSize = 12.sp,
          fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(top = 5.dp)
        )
      }
      }
>>>>>>> origin/main
    }
  }
}

private fun DailyHealthLog.hasDangerousVitals(): Boolean =
  systolic >= 180 || diastolic >= 120 || (systolic in 1..89) || (diastolic in 1..59)

@Composable
private fun ClinicalOverviewCard(
<<<<<<< HEAD
  imageLoader: ImageLoader
) {
  val viewModel: HealthTrendsViewModel = viewModel()
  val trendState by viewModel.uiState.collectAsState()

  ClinicalOverviewCardContent(
    state = trendState,
    imageLoader = imageLoader,
    onSelectRange = viewModel::selectRange
  )
}

@Composable
internal fun ClinicalOverviewCardContent(
  state: BpTrendState,
  imageLoader: ImageLoader,
  onSelectRange: (BpTrendRange) -> Unit,
  ranges: List<BpTrendRange> = listOf(BpTrendRange.SEVEN_DAYS, BpTrendRange.THIRTY_DAYS)
) {
  val teal = MaterialTheme.colorScheme.secondary
  val tealSoft = MaterialTheme.colorScheme.secondaryContainer

  // The container is intentionally compact so the graph and summary fit without clipping.
  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(
      containerColor = Color(0xFFFFE082).copy(alpha = 0.35f)
    ),
=======
  logs: List<DailyHealthLog>,
  imageLoader: ImageLoader
) {
  val now = System.currentTimeMillis()
  val sevenDaysAgo = now - 7L * 24 * 60 * 60 * 1000
  val thirtyDaysAgo = now - 30L * 24 * 60 * 60 * 1000
  val logs7 = logs.filter { it.timestamp >= sevenDaysAgo }
  val logs30 = logs.filter { it.timestamp >= thirtyDaysAgo }

  fun averageBp(items: List<DailyHealthLog>): String {
    val valid = items.filter { it.systolic > 0 && it.diastolic > 0 }
    if (valid.isEmpty()) return "No data"
    val systolic = valid.map { it.systolic }.average().roundToInt()
    val diastolic = valid.map { it.diastolic }.average().roundToInt()
    return "$systolic/$diastolic"
  }

  fun averagePulse(items: List<DailyHealthLog>): String {
    val valid = items.filter { it.pulse > 0 }
    if (valid.isEmpty()) return "No data"
    return "${valid.map { it.pulse }.average().roundToInt()}"
  }

  fun isUrgent(log: DailyHealthLog): Boolean =
    log.balanceDizziness || log.strokeFaceDroop || log.strokeArmWeakness ||
      log.strokeSpeechDifficulty || log.strokeSevereHeadache || log.chestPainBreathlessness ||
      log.systolic >= 180 || (log.systolic in 1..90) || log.diastolic >= 120 ||
      hasUrgentFeeling(log.overallFeeling)

  val medsLogs = logs30.filter { it.medicationTakenStatus != null }
  val medsTaken = medsLogs.count { it.medicationTakenStatus == "YES" }
  val urgentCount = logs30.count(::isUrgent)
  val teal = MaterialTheme.colorScheme.secondary
  val tealSoft = MaterialTheme.colorScheme.secondaryContainer

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
    ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
>>>>>>> origin/main
    modifier = Modifier.fillMaxWidth().scrollReveal()
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)).background(tealSoft),
            contentAlignment = Alignment.Center
          ) {
            AsyncImage(
<<<<<<< HEAD
              model = assetFileUri("gif_files", "clinical_overview.gif"),
=======
              model = "file:///android_asset/clinical_overview.gif",
>>>>>>> origin/main
              contentDescription = null,
              imageLoader = imageLoader,
              contentScale = ContentScale.Fit,
              modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(12.dp))
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
<<<<<<< HEAD
              text = stringResource(R.string.health_trends_title),
=======
              text = "Clinical Overview",
>>>>>>> origin/main
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 16.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "Your check-in trends at a glance",
              fontFamily = ModernDisplayFontFamily,
              fontSize = 11.5.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
        Surface(shape = RoundedCornerShape(percent = 50), color = tealSoft) {
          Text(
            text = "TRENDS",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp,
            color = teal,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
          )
        }
      }

<<<<<<< HEAD
      HealthTrendsBody(
        state = state,
        onSelectRange = onSelectRange,
        modifier = Modifier.fillMaxWidth().height(236.dp),
        ranges = ranges
      )
=======
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        ClinicalMetricTile(
          label = "7-DAY AVG BP",
          value = averageBp(logs7),
          unit = if (averageBp(logs7) == "No data") "" else "mmHg",
          accent = teal,
          background = tealSoft,
          modifier = Modifier.weight(1f)
        )
        ClinicalMetricTile(
          label = "30-DAY AVG BP",
          value = averageBp(logs30),
          unit = if (averageBp(logs30) == "No data") "" else "mmHg",
          accent = teal,
          background = tealSoft,
          modifier = Modifier.weight(1f)
        )
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        ClinicalMetricTile(
          label = "7-DAY AVG PULSE",
          value = averagePulse(logs7),
          unit = if (averagePulse(logs7) == "No data") "" else "bpm",
          accent = LocalHealthColors.current.info,
          background = LocalHealthColors.current.infoContainer,
          modifier = Modifier.weight(1f)
        )
        ClinicalMetricTile(
          label = "30-DAY AVG PULSE",
          value = averagePulse(logs30),
          unit = if (averagePulse(logs30) == "No data") "" else "bpm",
          accent = LocalHealthColors.current.info,
          background = LocalHealthColors.current.infoContainer,
          modifier = Modifier.weight(1f)
        )
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        ClinicalMetricTile(
          label = "MEDS TAKEN",
          value = if (medsLogs.isEmpty()) "No data" else "$medsTaken/${medsLogs.size}",
          unit = if (medsLogs.isEmpty()) "" else "days",
          accent = LocalHealthColors.current.success,
          background = LocalHealthColors.current.successContainer,
          modifier = Modifier.weight(1f)
        )
        ClinicalMetricTile(
          label = "URGENT FLAGS",
          value = "$urgentCount",
          unit = "in 30 days",
          accent = if (urgentCount > 0) LocalHealthColors.current.danger else LocalHealthColors.current.success,
          background = if (urgentCount > 0) LocalHealthColors.current.dangerContainer else LocalHealthColors.current.successContainer,
          modifier = Modifier.weight(1f)
        )
      }
    }
  }
}

@Composable
private fun ClinicalMetricTile(
  label: String,
  value: String,
  unit: String,
  accent: Color,
  background: Color,
  modifier: Modifier = Modifier
) {
  Surface(
    shape = RoundedCornerShape(AppRadius.card),
    color = background,
    contentColor = accent,
    border = BorderStroke(
      1.dp,
      MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    ),
    tonalElevation = 0.dp,
    modifier = modifier.heightIn(min = 78.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
      verticalArrangement = Arrangement.Center
    ) {
      Text(
        text = label,
        fontFamily = ModernDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        color = accent.copy(alpha = 0.82f),
        maxLines = 1,
        softWrap = false
      )
      Spacer(modifier = Modifier.height(AppSpacing.xs))
      Row(verticalAlignment = Alignment.Bottom) {
        Text(
          text = value,
          fontFamily = ModernDisplayFontFamily,
          fontWeight = FontWeight.ExtraBold,
          fontSize = 18.sp,
          color = accent,
          maxLines = 1
        )
        if (unit.isNotBlank()) {
          Spacer(modifier = Modifier.width(AppSpacing.xs))
          Text(
            text = unit,
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = accent.copy(alpha = 0.76f),
            maxLines = 1,
            modifier = Modifier.padding(bottom = 2.dp)
          )
        }
      }
>>>>>>> origin/main
    }
  }
}

private fun formatCheckInTimestamp(timestamp: Long): String {
  if (timestamp <= 0L) return "Not recorded"
  return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(timestamp))
}

private fun formatCompactCheckInTimestamp(timestamp: Long): String {
  if (timestamp <= 0L) return "Not yet"
  return SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(timestamp))
}

@Composable
private fun HomeShortcutBox(
  modifier: Modifier = Modifier,
  label: String,
  icon: ImageVector,
  imageLoader: ImageLoader,
  gifUri: String? = null,
<<<<<<< HEAD
  trendValues: List<Int> = emptyList(),
=======
>>>>>>> origin/main
  onClick: (() -> Unit)? = null
) {
  // No click action means this tile is an explicit placeholder, so it is never clickable.
  val isPlaceholder = onClick == null
<<<<<<< HEAD
  val boxShape = RoundedCornerShape(22.dp)
  val containerColor = if (isPlaceholder) {
    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
  } else {
    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.62f)
=======
  val boxShape = RoundedCornerShape(AppRadius.card)
  val containerColor = if (isPlaceholder) {
    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f)
  } else {
    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
>>>>>>> origin/main
  }
  val contentColor = if (isPlaceholder) {
    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
  } else {
    MaterialTheme.colorScheme.onPrimaryContainer
  }
  val outlineColor = if (isPlaceholder) {
    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
  } else {
    MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
  }

<<<<<<< HEAD
  val tileModifier = modifier.height(88.dp)
=======
  val tileModifier = modifier.height(100.dp)
>>>>>>> origin/main

  if (onClick != null) {
    Surface(
      onClick = onClick,
      modifier = tileModifier,
      shape = boxShape,
      color = containerColor,
      contentColor = contentColor,
      border = BorderStroke(1.dp, outlineColor),
<<<<<<< HEAD
      tonalElevation = 2.dp
    ) {
      HomeShortcutBoxContent(label, icon, imageLoader, gifUri, trendValues, contentColor, isPlaceholder = false)
=======
      tonalElevation = 0.dp
    ) {
      HomeShortcutBoxContent(label, icon, imageLoader, gifUri, contentColor, isPlaceholder = false)
>>>>>>> origin/main
    }
  } else {
    Surface(
      modifier = tileModifier,
      shape = boxShape,
      color = containerColor,
      contentColor = contentColor,
      border = BorderStroke(1.dp, outlineColor),
<<<<<<< HEAD
      tonalElevation = 2.dp
    ) {
      HomeShortcutBoxContent(label, icon, imageLoader, gifUri, trendValues, contentColor, isPlaceholder = true)
=======
      tonalElevation = 0.dp
    ) {
      HomeShortcutBoxContent(label, icon, imageLoader, gifUri, contentColor, isPlaceholder = true)
>>>>>>> origin/main
    }
  }
}

@Composable
private fun HomeShortcutBoxContent(
  label: String,
  icon: ImageVector,
  imageLoader: ImageLoader,
  gifUri: String?,
<<<<<<< HEAD
  trendValues: List<Int>,
=======
>>>>>>> origin/main
  contentColor: Color,
  isPlaceholder: Boolean
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
<<<<<<< HEAD
      .padding(horizontal = AppSpacing.xs, vertical = 4.dp),
=======
      .padding(horizontal = AppSpacing.xs, vertical = AppSpacing.sm),
>>>>>>> origin/main
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    Box(
      modifier = Modifier
<<<<<<< HEAD
        .size(40.dp)
        .clip(RoundedCornerShape(12.dp))
=======
        .size(42.dp)
        .clip(RoundedCornerShape(13.dp))
>>>>>>> origin/main
        .background(
          if (isPlaceholder) {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)
          } else {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.13f)
          }
        ),
      contentAlignment = Alignment.Center
    ) {
      if (gifUri != null) {
        AsyncImage(
          model = gifUri,
          contentDescription = null,
          imageLoader = imageLoader,
          contentScale = ContentScale.Fit,
          modifier = Modifier
            .size(34.dp)
<<<<<<< HEAD
            .clip(RoundedCornerShape(10.dp))
        )
      } else if (trendValues.size >= 2) {
        Canvas(modifier = Modifier.size(36.dp)) {
          val min = trendValues.minOf { it }.toFloat()
          val max = trendValues.maxOf { it }.toFloat()
          val span = (max - min).coerceAtLeast(1f)
          val step = size.width / (trendValues.size - 1)
          for (i in 0 until trendValues.size - 1) {
            val x1 = step * i
            val y1 = size.height - ((trendValues[i] - min) / span) * size.height * 0.8f - size.height * 0.1f
            val x2 = step * (i + 1)
            val y2 = size.height - ((trendValues[i + 1] - min) / span) * size.height * 0.8f - size.height * 0.1f
            drawLine(contentColor, androidx.compose.ui.geometry.Offset(x1, y1), androidx.compose.ui.geometry.Offset(x2, y2), strokeWidth = 3f)
          }
        }
=======
            .clip(RoundedCornerShape(12.dp))
        )
>>>>>>> origin/main
      } else {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = contentColor,
<<<<<<< HEAD
          modifier = Modifier.size(16.dp)
        )
      }
    }
    Spacer(modifier = Modifier.height(4.dp))
    Text(
      text = label,
      fontFamily = ModernDisplayFontFamily,
      fontSize = 10.5.sp,
      fontWeight = FontWeight.SemiBold,
      color = contentColor,
      textAlign = TextAlign.Center,
      lineHeight = 12.sp,
=======
          modifier = Modifier.size(19.dp)
        )
      }
    }
    Spacer(modifier = Modifier.height(AppSpacing.sm))
    Text(
      text = label,
      fontFamily = ModernDisplayFontFamily,
      fontSize = 11.5.sp,
      fontWeight = FontWeight.SemiBold,
      color = contentColor,
      textAlign = TextAlign.Center,
      lineHeight = 14.sp,
>>>>>>> origin/main
      maxLines = 2,
      overflow = TextOverflow.Ellipsis
    )
  }
}
