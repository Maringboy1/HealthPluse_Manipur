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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Sync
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults

import androidx.compose.material3.MaterialTheme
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
import com.example.hackathon.ui.theme.AppRadius
import com.example.hackathon.ui.theme.AppSpacing
import com.example.hackathon.ui.theme.AppTouchTarget
import com.example.hackathon.ui.theme.HeroGradientEndDark
import com.example.hackathon.ui.theme.HeroGradientEndLight
import com.example.hackathon.ui.theme.HeroGradientMidDark
import com.example.hackathon.ui.theme.HeroGradientMidLight
import com.example.hackathon.ui.theme.HeroGradientStartDark
import com.example.hackathon.ui.theme.HeroGradientStartLight
import com.example.hackathon.ui.theme.LocalAppThemeIsDark
import com.example.hackathon.ui.theme.LocalHealthColors
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import com.example.hackathon.ui.theme.ModernThemeToggleButton
import com.example.hackathon.util.hasUrgentFeeling
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import kotlin.math.roundToInt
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
      currentNoticeIndex = (currentNoticeIndex + 1) % rotatingNotices.size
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
              .background(
                Brush.linearGradient(
                  colors = heroGradientColors
                )
              )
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
                    gifUri = "file:///android_asset/history.gif",
                    onClick = { onOpenHomeShortcut(HomeShortcut.HISTORY) }
                  )
                  HomeShortcutBox(
                    modifier = Modifier.weight(1f),
                    label = "Medicine Reminder",
                    icon = Icons.Default.Medication,
                    imageLoader = gifImageLoader,
                    gifUri = "file:///android_asset/medicine.gif",
                    onClick = onOpenMedicineReminders
                  )
                  HomeShortcutBox(
                    modifier = Modifier.weight(1f),
                    label = "Facility map",
                    icon = Icons.Default.Map,
                    imageLoader = gifImageLoader,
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
                    gifUri = "file:///android_asset/share.gif",
                    onClick = { onOpenHomeShortcut(HomeShortcut.SHARE) }
                  )
                  HomeShortcutBox(
                    modifier = Modifier.weight(1f),
                    label = "Physiotherapy",
                    icon = Icons.Default.FitnessCenter,
                    imageLoader = gifImageLoader,
                    onClick = { onOpenHomeShortcut(HomeShortcut.PHYSIOTHERAPY) }
                  )
                  HomeShortcutBox(
                    modifier = Modifier.weight(1f),
                    label = "Add later",
                    icon = Icons.Default.Add,
                    imageLoader = gifImageLoader
                  )
                }
              }

              Spacer(modifier = Modifier.height(12.dp))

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
                    model = "file:///android_asset/daily_check_in.gif",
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

        ClinicalOverviewCard(dailyLogs, gifImageLoader)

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
                    model = "file:///android_asset/sos_main_top_icon.gif",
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
                  Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = LocalHealthColors.current.danger,
                    modifier = Modifier.size(18.dp)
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
      title = { Text("Add Household Member") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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

@Composable
private fun CommunityNoticeCard(
  notice: CommunityAlert?,
  currentIndex: Int,
  totalNotices: Int,
  onOpenAll: () -> Unit,
  imageLoader: ImageLoader,
  modifier: Modifier = Modifier
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier.clickable(onClick = onOpenAll).scrollReveal()
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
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
          )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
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
              )
            }
          }
        }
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
        }
      }
    }
  }
}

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

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .statusBarsPadding()
  ) {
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
    }
  }
}

@Composable
private fun CheckInHistoryItem(log: DailyHealthLog, waitingToUpload: Boolean = false) {
  val context = LocalContext.current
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
    log.painSeverity >= 4 -> LocalHealthColors.current.warning
    else -> LocalHealthColors.current.success
  }
  val symptomLabels = log.primarySymptoms.map {
    if (it == "blood_pressure_stroke_check") "Blood pressure & stroke check" else it
  }
  val audioSource = when {
    log.audioNoteLocalPath.isNotBlank() && File(log.audioNoteLocalPath).exists() -> log.audioNoteLocalPath
    log.audioNoteUrl.isNotBlank() -> log.audioNoteUrl
    else -> ""
  }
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
              )
            }
          }
        }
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
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier.size(38.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                Icons.Default.PlayArrow,
                contentDescription = "Play check-in voice note",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(22.dp)
              )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Listen to voice note",
                fontFamily = ModernDisplayFontFamily,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
              )
              Text(
                text = "Recorded with this check-in • ${log.audioDurationSec}s",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.82f)
              )
            }
          }
        }
      }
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
    }
  }
}

private fun DailyHealthLog.hasDangerousVitals(): Boolean =
  systolic >= 180 || diastolic >= 120 || (systolic in 1..89) || (diastolic in 1..59)

@Composable
private fun ClinicalOverviewCard(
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
              model = "file:///android_asset/clinical_overview.gif",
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
              text = "Clinical Overview",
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
  onClick: (() -> Unit)? = null
) {
  // No click action means this tile is an explicit placeholder, so it is never clickable.
  val isPlaceholder = onClick == null
  val boxShape = RoundedCornerShape(AppRadius.card)
  val containerColor = if (isPlaceholder) {
    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f)
  } else {
    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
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

  val tileModifier = modifier.height(100.dp)

  if (onClick != null) {
    Surface(
      onClick = onClick,
      modifier = tileModifier,
      shape = boxShape,
      color = containerColor,
      contentColor = contentColor,
      border = BorderStroke(1.dp, outlineColor),
      tonalElevation = 0.dp
    ) {
      HomeShortcutBoxContent(label, icon, imageLoader, gifUri, contentColor, isPlaceholder = false)
    }
  } else {
    Surface(
      modifier = tileModifier,
      shape = boxShape,
      color = containerColor,
      contentColor = contentColor,
      border = BorderStroke(1.dp, outlineColor),
      tonalElevation = 0.dp
    ) {
      HomeShortcutBoxContent(label, icon, imageLoader, gifUri, contentColor, isPlaceholder = true)
    }
  }
}

@Composable
private fun HomeShortcutBoxContent(
  label: String,
  icon: ImageVector,
  imageLoader: ImageLoader,
  gifUri: String?,
  contentColor: Color,
  isPlaceholder: Boolean
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = AppSpacing.xs, vertical = AppSpacing.sm),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center
  ) {
    Box(
      modifier = Modifier
        .size(42.dp)
        .clip(RoundedCornerShape(13.dp))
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
            .clip(RoundedCornerShape(12.dp))
        )
      } else {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = contentColor,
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
      maxLines = 2,
      overflow = TextOverflow.Ellipsis
    )
  }
}
