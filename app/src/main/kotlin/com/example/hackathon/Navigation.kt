package com.example.hackathon

import android.content.Context
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.hackathon.ui.asha.AshaDashboardScreen
import com.example.hackathon.ui.auth.LoginScreen
import com.example.hackathon.ui.doctor.DoctorDashboardScreen
import com.example.hackathon.ui.emergency.EmergencySosScreen
import com.example.hackathon.ui.emergency.LiveEmergencyTrackingScreen
import com.example.hackathon.ui.facilities.HealthcareMapScreen
import com.example.hackathon.ui.facilities.NearbyFacilitiesScreen
import com.example.hackathon.ui.language.LanguageSelectScreen
import com.example.hackathon.ui.mch.MotherChildScreen
import com.example.hackathon.ui.medicine.MedicineRemindersScreen
import com.example.hackathon.ui.pass.HealthPassScreen
import com.example.hackathon.data.HealthDataManager
import com.example.hackathon.data.appointment.AppointmentRequestStore
import com.example.hackathon.data.auth.ConsentPreferences
import com.example.hackathon.ui.auth.ConsentAcknowledgementDialog
import com.example.hackathon.ui.patient.DailyCheckInScreen
<<<<<<< HEAD
import com.example.hackathon.ui.patient.EmergencyHealthCardScreen
=======
>>>>>>> origin/main
import com.example.hackathon.ui.patient.HomeShortcutPlaceholderScreen
import com.example.hackathon.ui.patient.MedicalAiChatScreen
import com.example.hackathon.ui.patient.MedibotChatHistoryScreen
import com.example.hackathon.ui.patient.OnlineAppointmentScreen
import com.example.hackathon.ui.patient.PatientBottomBar
import com.example.hackathon.ui.patient.PatientHomeScreen
import com.example.hackathon.ui.patient.PatientNotificationsScreen
import com.example.hackathon.ui.patient.PatientTab
import com.example.hackathon.ui.patient.ShareDailyCheckInScreen
import com.example.hackathon.ui.patient.SeenUpdatesStore
import com.example.hackathon.ui.patient.CareTeamScreen
import com.example.hackathon.ui.permission.AppPermissionsScreen
import com.example.hackathon.ui.records.ReportsScreen
import com.example.hackathon.ui.role.RoleSelectionScreen
import com.example.hackathon.ui.schemes.HealthSchemeDetailScreen
import com.example.hackathon.ui.schemes.HealthSchemesScreen
import com.example.hackathon.ui.welcome.AppIconSplashScreen
import com.example.hackathon.data.firebase.FirebaseHealthRepository
import com.example.hackathon.data.firebase.ProviderAccessRemovedException
import com.example.hackathon.data.sync.SyncManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MainNavigation() {
  val context = LocalContext.current
  val configuration = LocalConfiguration.current
  val contentMaxWidth = if (configuration.screenWidthDp >= 600) 720.dp else 10_000.dp
  val systemAnimationsEnabled = remember(context) {
    Settings.Global.getFloat(
      context.contentResolver,
      Settings.Global.TRANSITION_ANIMATION_SCALE,
      1f
    ) > 0f && Settings.Global.getFloat(
      context.contentResolver,
      Settings.Global.ANIMATOR_DURATION_SCALE,
      1f
    ) > 0f
  }
  val prefs = remember { context.getSharedPreferences("healthpulse_prefs", Context.MODE_PRIVATE) }
  val scope = rememberCoroutineScope()
  val repository = remember { FirebaseHealthRepository() }
  var sessionResolutionError by remember { mutableStateOf<String?>(null) }
  var activeProviderRole by remember { mutableStateOf<String?>(null) }
  // Modern Opening Screen is always the initial screen
  val backStack = rememberNavBackStack(AppSplashNavKey)
  var patientChromeVisible by remember { mutableStateOf(true) }
  var patientChromeReady by remember { mutableStateOf(false) }
  var patientBarCollapsed by remember { mutableStateOf(false) }
  var patientScrollTick by remember { mutableIntStateOf(0) }
  var unseenUpdateCount by remember { mutableIntStateOf(0) }
  var unseenUpdatesRefresh by remember { mutableIntStateOf(0) }
  var showSignOutWarning by remember { mutableStateOf(false) }
  var pendingSignOutCount by remember { mutableIntStateOf(0) }
  var pendingSignOutAction by remember { mutableStateOf<(() -> Unit)?>(null) }
  var pendingConsentAction by remember { mutableStateOf<(() -> Unit)?>(null) }
  val currentKey = backStack.lastOrNull()
  val sharedCases by HealthDataManager.sharedCases.collectAsState()
  val currentPatientTab = when (currentKey) {
    is PatientHomeNavKey -> PatientTab.HOME
    MedicineRemindersNavKey -> PatientTab.MEDICINES
    is OnlineAppointmentNavKey -> PatientTab.APPOINTMENTS
    CareTeamNavKey -> PatientTab.CARE_TEAM
    PatientNotificationsNavKey -> PatientTab.UPDATES
    else -> null
  }
  val isPatientTabDestination = currentPatientTab != null
  val isSplashDestination = currentKey is AppSplashNavKey
  val selectedPatientTab = if (patientChromeVisible && patientChromeReady && isPatientTabDestination) {
    currentPatientTab
  } else {
    null
  }

  // Wait for the splash exit transition before revealing patient chrome. The bar
  // then fades/slides in on the home screen instead of appearing over the splash.
  LaunchedEffect(isSplashDestination, isPatientTabDestination) {
    if (isSplashDestination || !isPatientTabDestination) {
      patientChromeReady = false
    } else if (!patientChromeReady) {
      delay(260)
      patientChromeReady = true
    }
  }

  LaunchedEffect(currentPatientTab, patientChromeVisible) {
    if (patientChromeVisible) patientBarCollapsed = false
  }

  // The floating bar returns as soon as scrolling settles, so it is always
  // present on first load and whenever the patient stops interacting.
  LaunchedEffect(patientBarCollapsed, patientScrollTick, selectedPatientTab) {
    if (patientBarCollapsed) {
      delay(800)
      patientBarCollapsed = false
    }
  }

  val patientBottomBarScrollConnection = remember(selectedPatientTab) {
    object : NestedScrollConnection {
      override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
        if (selectedPatientTab != null &&
          source == NestedScrollSource.UserInput &&
          available.y != 0f
        ) {
          // Hide while content moves, then restore the floating bar as soon as
          // scrolling settles. A new scroll event restarts the idle timer.
          patientScrollTick += 1
          patientBarCollapsed = available.y > 0f
        }
        return Offset.Zero
      }
    }
  }

  LaunchedEffect(sharedCases, selectedPatientTab, unseenUpdatesRefresh) {
    if (selectedPatientTab != null) {
      unseenUpdateCount = SeenUpdatesStore.unseenCount(context, sharedCases)
    }
  }

  val selectPatientTab: (PatientTab) -> Unit = { tab ->
    when (tab) {
      PatientTab.HOME -> {
        if (currentKey !is PatientHomeNavKey) {
          backStack.removeLastOrNull()
          if (backStack.none { it is PatientHomeNavKey }) {
            backStack.add(PatientHomeNavKey())
          }
        }
      }
      PatientTab.MEDICINES -> {
        if (currentKey != MedicineRemindersNavKey) {
          if (currentKey !is PatientHomeNavKey) backStack.removeLastOrNull()
          backStack.add(MedicineRemindersNavKey)
        }
      }
      PatientTab.APPOINTMENTS -> {
        if (currentKey !is OnlineAppointmentNavKey) {
          if (currentKey !is PatientHomeNavKey) backStack.removeLastOrNull()
          backStack.add(OnlineAppointmentNavKey())
        }
      }
      PatientTab.CARE_TEAM -> {
        if (currentKey != CareTeamNavKey) {
          if (currentKey !is PatientHomeNavKey) backStack.removeLastOrNull()
          backStack.add(CareTeamNavKey)
        }
      }
      PatientTab.UPDATES -> {
        if (currentKey != PatientNotificationsNavKey) {
          if (currentKey !is PatientHomeNavKey) backStack.removeLastOrNull()
          backStack.add(PatientNotificationsNavKey)
        }
      }
    }
  }
  val clearSession: suspend () -> Unit = {
    activeProviderRole = null
    repository.signOut(context, repository.currentUserId)
    prefs.edit().remove("user_role").remove("user_name").apply()
  }
  val finishSignOutToRoleSelection: suspend () -> Unit = {
    clearSession()
    backStack.clear()
    if (BuildConfig.IS_ADMIN_APP) {
      backStack.add(LoginNavKey(role = UserRole.ADMIN_AUTHORITY))
    } else {
      backStack.add(RoleSelectionNavKey)
    }
  }
  val signOutToRoleSelection: () -> Unit = {
    val finish: () -> Unit = {
      scope.launch { finishSignOutToRoleSelection() }
      Unit
    }
    pendingSignOutCount = SyncManager.unsyncedRecordCount(context)
    if (pendingSignOutCount > 0) {
      pendingSignOutAction = finish
      showSignOutWarning = true
    } else {
      finish()
    }
  }
  val signOutToProviderRegistration: (UserRole) -> Unit = { role ->
    val finish: () -> Unit = {
      scope.launch {
        clearSession()
        backStack.clear()
        backStack.add(RoleSelectionNavKey)
        backStack.add(LoginNavKey(role = role, startOnRegistration = true))
      }
      Unit
    }
    pendingSignOutCount = SyncManager.unsyncedRecordCount(context)
    if (pendingSignOutCount > 0) {
      pendingSignOutAction = finish
      showSignOutWarning = true
    } else {
      finish()
    }
  }
  val handleSessionFailure: (Throwable) -> Unit = { error ->
    val removedRole = (error as? ProviderAccessRemovedException)?.removedRole
    if (repository.isRemovedProviderSessionError(error) && !BuildConfig.IS_ADMIN_APP &&
      (removedRole == "DOCTOR" || removedRole == "ASHA_WORKER")
    ) {
      Toast.makeText(
        context,
        error.localizedMessage ?: "Your access was removed. Register again to request access.",
        Toast.LENGTH_LONG
      ).show()
      signOutToProviderRegistration(
        if (removedRole == "DOCTOR") UserRole.DOCTOR else UserRole.ASHA_WORKER
      )
    } else if (repository.isRemovedProviderSessionError(error)) {
      Toast.makeText(
        context,
        error.localizedMessage ?: "Your access was removed. Register again to request access.",
        Toast.LENGTH_LONG
      ).show()
      signOutToRoleSelection()
    } else {
      sessionResolutionError = error.localizedMessage
        ?: "Your account could not be verified. Check your connection and try again."
      backStack.clear()
      backStack.add(SessionRecoveryNavKey)
    }
  }

  DisposableEffect(activeProviderRole) {
    if (activeProviderRole == null || BuildConfig.IS_ADMIN_APP) {
      onDispose { }
    } else {
      val disposeAccessListener = repository.observeProviderAccess { removedRole ->
        scope.launch {
          Toast.makeText(
            context,
            "Your access was removed by the district authority. Register again to request access.",
            Toast.LENGTH_LONG
          ).show()
          signOutToProviderRegistration(
            if (removedRole == "DOCTOR") UserRole.DOCTOR else UserRole.ASHA_WORKER
          )
        }
      }
      onDispose { disposeAccessListener?.invoke() }
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .nestedScroll(patientBottomBarScrollConnection)
  ) {
    Box(
      modifier = Modifier
        .align(Alignment.TopCenter)
        .fillMaxSize()
        .widthIn(max = contentMaxWidth)
    ) {
      NavDisplay(
          backStack = backStack,
      onBack = {
        when (backStack.lastOrNull()) {
          is PatientHomeNavKey,
          is DoctorDashboardNavKey,
          is AshaDashboardNavKey,
          is AdminDashboardNavKey -> Unit
          is LoginNavKey -> {
            if (!BuildConfig.IS_ADMIN_APP || backStack.size > 1) {
              backStack.removeLastOrNull()
            }
          }
          is MedibotChatHistoryNavKey -> backStack.removeLastOrNull()
          else -> backStack.removeLastOrNull()
        }
      },
      transitionSpec = {
        if (systemAnimationsEnabled) {
          (slideInHorizontally(
            initialOffsetX = { fullWidth -> fullWidth },
            animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
          ) + fadeIn(animationSpec = tween(220))).togetherWith(
            slideOutHorizontally(
              targetOffsetX = { fullWidth -> -(fullWidth / 4) },
              animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
            ) + fadeOut(animationSpec = tween(220))
          )
        } else {
          EnterTransition.None togetherWith ExitTransition.None
        }
      },
      popTransitionSpec = {
        if (systemAnimationsEnabled) {
          (slideInHorizontally(
            initialOffsetX = { fullWidth -> -fullWidth },
            animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
          ) + fadeIn(animationSpec = tween(200))).togetherWith(
            slideOutHorizontally(
              targetOffsetX = { fullWidth -> fullWidth },
              animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
            ) + fadeOut(animationSpec = tween(200))
          )
        } else {
          EnterTransition.None togetherWith ExitTransition.None
        }
      },
      predictivePopTransitionSpec = { _ ->
        if (systemAnimationsEnabled) {
          (slideInHorizontally(
            initialOffsetX = { fullWidth -> -fullWidth },
            animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
          ) + fadeIn(animationSpec = tween(200))).togetherWith(
            slideOutHorizontally(
              targetOffsetX = { fullWidth -> fullWidth },
              animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
            ) + fadeOut(animationSpec = tween(200))
          )
        } else {
          EnterTransition.None togetherWith ExitTransition.None
        }
      },
      entryProvider =
        entryProvider {
          // The map splash is the entry point before first-run setup or session restoration.
          entry<AppSplashNavKey> {
            AppIconSplashScreen(
              onSplashComplete = {
                val hasSeenWelcome = prefs.getBoolean("has_seen_welcome", false)
                if (!hasSeenWelcome) {
                  // Begin first-run setup after the map splash.
                  backStack.clear()
                  backStack.add(LanguageSelectNavKey)
                } else if (BuildConfig.IS_ADMIN_APP && repository.currentUserId.isNullOrBlank()) {
                  backStack.clear()
                  backStack.add(LoginNavKey(role = UserRole.ADMIN_AUTHORITY))
                } else if (
                  !BuildConfig.IS_ADMIN_APP &&
                  !prefs.getBoolean("permission_onboarding_completed", false) &&
                  repository.currentUserId.isNullOrBlank()
                ) {
                  backStack.clear()
                  backStack.add(PermissionsNavKey)
                } else {
                  val currentUid = repository.currentUserId
                  if (currentUid.isNullOrBlank()) {
                    // User has completed onboarding but is not signed in: route to role selection.
                    backStack.clear()
                    backStack.add(RoleSelectionNavKey)
                  } else {
                    scope.launch {
                      repository.resolveCurrentSession().fold(
                        onSuccess = { (role, name) ->
                          prefs.edit().putString("user_role", role).putString("user_name", name).apply()
                          activeProviderRole = when (role) {
                            "DOCTOR" -> "DOCTOR"
                            "ASHA_WORKER" -> "ASHA_WORKER"
                            else -> null
                          }
                          val targetKey = when (role) {
                            "DOCTOR" -> DoctorDashboardNavKey(doctorName = name)
                            "ASHA_WORKER" -> AshaDashboardNavKey(ashaName = name)
                            "ADMIN_AUTHORITY" -> AdminDashboardNavKey(adminName = name)
                            else -> PatientHomeNavKey(patientName = name)
                          }
                          backStack.clear()
                          backStack.add(targetKey)
                        },
                        onFailure = handleSessionFailure
                      )
                    }
                  }
                }
              }
            )
          }

          entry<LanguageSelectNavKey> {
            LanguageSelectScreen(
              onLanguageConfirmed = {
                if (BuildConfig.IS_ADMIN_APP) {
                  prefs.edit()
                    .putBoolean("has_seen_welcome", true)
                    .putBoolean("permission_onboarding_completed", true)
                    .apply()
                  backStack.add(LoginNavKey(role = UserRole.ADMIN_AUTHORITY))
                } else {
                  backStack.add(PermissionsNavKey)
                }
              }
            )
          }

          entry<PermissionsNavKey> {
            AppPermissionsScreen(
              onPermissionsCompleted = {
                prefs.edit()
                  .putBoolean("has_seen_welcome", true)
                  .putBoolean("permission_onboarding_completed", true)
                  .apply()
                backStack.clear()
                backStack.add(RoleSelectionNavKey)
              },
              onBackClick = { backStack.removeLastOrNull() }
            )
          }

          entry<RoleSelectionNavKey> {
            RoleSelectionScreen(
              onRoleSelected = { role ->
                prefs.edit().putString("user_role", role.name).apply()
                backStack.add(LoginNavKey(role = role))
              }
            )
          }

          entry<SessionRecoveryNavKey> {
            Column(
              modifier = Modifier.fillMaxSize().padding(24.dp),
              verticalArrangement = Arrangement.Center,
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              Text(
                text = "Couldn't verify your sign-in",
                style = MaterialTheme.typography.headlineSmall
              )
              Text(
                text = sessionResolutionError
                  ?: "Check your internet connection and try again.",
                modifier = Modifier.padding(vertical = 12.dp)
              )
              Button(
                onClick = {
                  scope.launch {
                    repository.resolveCurrentSession().fold(
                      onSuccess = { (role, name) ->
                        prefs.edit().putString("user_role", role).putString("user_name", name).apply()
                        activeProviderRole = when (role) {
                          "DOCTOR" -> "DOCTOR"
                          "ASHA_WORKER" -> "ASHA_WORKER"
                          else -> null
                        }
                        val targetKey = when (role) {
                          "DOCTOR" -> DoctorDashboardNavKey(doctorName = name)
                          "ASHA_WORKER" -> AshaDashboardNavKey(ashaName = name)
                          "ADMIN_AUTHORITY" -> AdminDashboardNavKey(adminName = name)
                          else -> PatientHomeNavKey(patientName = name)
                        }
                        backStack.clear()
                        backStack.add(targetKey)
                      },
                      onFailure = handleSessionFailure
                    )
                  }
                }
              ) {
                Text("Try again")
              }
              TextButton(onClick = signOutToRoleSelection) {
                Text("Sign out")
              }
            }
          }

          entry<AdminDashboardNavKey> { key ->
            com.example.hackathon.ui.admin.AdminDashboardScreen(
              adminName = key.adminName,
              onOpenApprovedProviders = { backStack.add(AdminApprovedProvidersNavKey) },
              onBack = signOutToRoleSelection
            )
          }

          entry<AdminApprovedProvidersNavKey> {
            com.example.hackathon.ui.admin.ApprovedProvidersScreen(
              onBack = { backStack.removeLastOrNull() }
            )
          }

          entry<LoginNavKey> { key ->
            LoginScreen(
              role = key.role,
              startOnRegistration = key.startOnRegistration,
              onLoginSuccess = { userName ->
                prefs.edit()
                  .putString("user_role", key.role.name)
                  .putString("user_name", userName)
                  .apply()
                activeProviderRole = when (key.role) {
                  UserRole.DOCTOR -> "DOCTOR"
                  UserRole.ASHA_WORKER -> "ASHA_WORKER"
                  else -> null
                }
                val enterDashboard: () -> Unit = {
                  when (key.role) {
                    UserRole.PATIENT -> backStack.add(PatientHomeNavKey(patientName = userName))
                    UserRole.DOCTOR -> backStack.add(DoctorDashboardNavKey(doctorName = userName))
                    UserRole.ASHA_WORKER -> backStack.add(AshaDashboardNavKey(ashaName = userName))
                    UserRole.ADMIN_AUTHORITY -> backStack.add(AdminDashboardNavKey(adminName = userName))
                  }
                  Unit
                }
                val uid = repository.currentUserId.orEmpty()
                if (uid.isNotBlank() && ConsentPreferences.isAcknowledgedFor(context, uid)) {
                  enterDashboard()
                } else {
                  pendingConsentAction = enterDashboard
                }
              },
              onBackClick = {
                pendingConsentAction = null
                backStack.removeLastOrNull()
              }
            )
          }

          entry<PatientHomeNavKey> { key ->
            PatientHomeScreen(
              patientName = key.patientName,
              onNavigateToDailyCheckIn = {
                backStack.add(DailyCheckInNavKey)
              },
              onOpenHomeShortcut = { shortcut ->
<<<<<<< HEAD
                if (shortcut == HomeShortcut.SHARE) {
                  backStack.add(ShareDailyCheckInNavKey)
                } else {
                  backStack.add(HomeShortcutPlaceholderNavKey(shortcut))
                }
=======
                backStack.add(HomeShortcutPlaceholderNavKey(shortcut))
>>>>>>> origin/main
              },
              onOpenMedicineReminders = {
                backStack.add(MedicineRemindersNavKey)
              },
              onNavigateToAiChat = { query ->
                backStack.add(MedicalAiChatNavKey(initialQuery = query))
              },
              onNavigateToFacilities = {
                backStack.add(NearbyFacilitiesNavKey)
              },
              onOpenHealthcareMap = {
                backStack.add(HealthcareMapNavKey)
              },
              onNavigateToEmergencySos = {
                backStack.add(EmergencySosNavKey)
              },
              onNavigateToReports = {
                backStack.add(ReportsNavKey)
              },
              onNavigateToHealthPass = {
                backStack.add(HealthPassNavKey)
              },
<<<<<<< HEAD
              onNavigateToHealthCard = {
                backStack.add(HealthCardNavKey)
              },
=======
>>>>>>> origin/main
              onNavigateToLiveTracking = {
                backStack.add(LiveEmergencyTrackingNavKey)
              },
              onBottomChromeVisibilityChange = { visible ->
                patientChromeVisible = visible
              },
              onLogout = signOutToRoleSelection,
              onBack = signOutToRoleSelection
            )
          }

          entry<CareTeamNavKey> {
            CareTeamScreen(
              onBackClick = { backStack.removeLastOrNull() },
              onOpenUpdates = { backStack.add(PatientNotificationsNavKey) },
              onOpenShare = { backStack.add(ShareDailyCheckInNavKey) },
              onOpenMotherChild = { backStack.add(MotherChildNavKey) },
              onOpenHealthSchemes = { backStack.add(HealthSchemesNavKey) }
            )
          }

          entry<PatientNotificationsNavKey> {
            PatientNotificationsScreen(
              onBackClick = { backStack.removeLastOrNull() },
              onUpdateSeen = { unseenUpdatesRefresh++ }
            )
          }

          entry<DailyCheckInNavKey> {
            DailyCheckInScreen(
              onNavigateToDoctorSummary = {
                backStack.removeLastOrNull()
              },
              onNavigateToEmergency = {
                backStack.add(EmergencySosNavKey)
              }
            )
          }

          entry<ShareDailyCheckInNavKey> {
            ShareDailyCheckInScreen(
              onBackClick = { backStack.removeLastOrNull() },
              onShared = { backStack.removeLastOrNull() }
            )
          }

          entry<OnlineAppointmentNavKey> { key ->
            OnlineAppointmentScreen(
              initialFacilityId = key.facilityId,
              initialFacilityName = key.facilityName,
              initialFacilityDistrict = key.facilityDistrict,
              onBack = { backStack.removeLastOrNull() },
              onPaymentOpenChange = { open ->
                patientChromeVisible = !open && isPatientTabDestination
              },
              onSubmit = { request ->
                AppointmentRequestStore.save(
                  context = context,
                  facilityId = request.facilityId,
                  facilityName = request.facilityName,
                  facilityDistrict = request.facilityDistrict,
                  doctorName = request.doctorName,
                  date = request.dateIso,
                  time = request.time,
                  mode = request.mode,
                  reason = request.reason
                )
                Toast.makeText(
                  context,
                  "Draft saved on this phone. Continue in the booking service; nothing is confirmed until it shows a confirmed ticket.",
                  Toast.LENGTH_LONG
                ).show()
              }
            )
          }

          entry<HomeShortcutPlaceholderNavKey> { key ->
            HomeShortcutPlaceholderScreen(
              shortcut = key.shortcut,
              onBack = { backStack.removeLastOrNull() }
            )
          }

          entry<MedicalAiChatNavKey> { key ->
            MedicalAiChatScreen(
              initialQuery = key.initialQuery,
              onOpenHistory = { backStack.add(MedibotChatHistoryNavKey) },
              onBackClick = { backStack.removeLastOrNull() }
            )
          }

          entry<MedibotChatHistoryNavKey> {
            MedibotChatHistoryScreen(
              onSessionSelected = { backStack.removeLastOrNull() },
              onBackClick = { backStack.removeLastOrNull() }
            )
          }

          entry<DoctorDashboardNavKey> { key ->
            DoctorDashboardScreen(
              doctorName = key.doctorName,
              onLogout = signOutToRoleSelection,
              onBack = signOutToRoleSelection
            )
          }

          entry<NearbyFacilitiesNavKey> {
            NearbyFacilitiesScreen(
              onBackClick = { backStack.removeLastOrNull() },
              onOpenInteractiveMap = { backStack.add(HealthcareMapNavKey) }
            )
          }

          entry<HealthcareMapNavKey> {
            HealthcareMapScreen(
              onBackClick = { backStack.removeLastOrNull() },
              onBookAppointment = { facility, district, code ->
                while (backStack.isNotEmpty() && backStack.last() !is PatientHomeNavKey) {
                  backStack.removeLastOrNull()
                }
                if (backStack.none { it is PatientHomeNavKey }) {
                  backStack.add(PatientHomeNavKey())
                }
                backStack.add(
                  OnlineAppointmentNavKey(
                    facilityId = code,
                    facilityName = facility,
                    facilityDistrict = district
                  )
                )
              }
            )
          }

          entry<MotherChildNavKey> {
            MotherChildScreen(
              onBackClick = {
                backStack.removeLastOrNull()
              },
              onNavigateToEmergency = {
                backStack.add(EmergencySosNavKey)
              }
            )
          }

          entry<MedicineRemindersNavKey> {
            MedicineRemindersScreen(
              onBackClick = { backStack.removeLastOrNull() }
            )
          }

          entry<EmergencySosNavKey> {
            EmergencySosScreen(
              onBackClick = {
                backStack.removeLastOrNull()
              }
            )
          }

          entry<HealthSchemesNavKey> {
            HealthSchemesScreen(
              onSchemeClick = { schemeId ->
                backStack.add(HealthSchemeDetailNavKey(schemeId = schemeId))
              },
              onBackClick = {
                backStack.removeLastOrNull()
              }
            )
          }

          entry<HealthSchemeDetailNavKey> { key ->
            HealthSchemeDetailScreen(
              schemeId = key.schemeId,
              onBackClick = {
                backStack.removeLastOrNull()
              }
            )
          }

          entry<AshaDashboardNavKey> { key ->
            AshaDashboardScreen(
              ashaName = key.ashaName,
              onLogout = signOutToRoleSelection,
              onBack = signOutToRoleSelection
            )
          }

          entry<ReportsNavKey> {
            ReportsScreen(
              onBackClick = {
                backStack.removeLastOrNull()
              }
            )
          }

          entry<HealthPassNavKey> {
            HealthPassScreen(
              onBackClick = {
                backStack.removeLastOrNull()
              }
            )
          }

<<<<<<< HEAD
          entry<HealthCardNavKey> {
            val profile by HealthDataManager.patientProfile.collectAsState()
            val logs by HealthDataManager.dailyLogs.collectAsState()
            EmergencyHealthCardScreen(
              profile = profile,
              latestLog = logs.maxByOrNull { it.timestamp },
              patientName = profile.name,
              onBack = { backStack.removeLastOrNull() }
            )
          }

=======
>>>>>>> origin/main
          entry<LiveEmergencyTrackingNavKey> {
            LiveEmergencyTrackingScreen(
              onBackClick = {
                backStack.removeLastOrNull()
              }
            )
          }
        },
      )
    }
  if (selectedPatientTab != null) {
    PatientBottomBar(
      selectedTab = selectedPatientTab,
      unseenUpdateCount = unseenUpdateCount,
      onTabClick = selectPatientTab,
      collapsed = patientBarCollapsed,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .widthIn(max = contentMaxWidth)
        .fillMaxWidth()
    )
  }

  if (pendingConsentAction != null) {
    ConsentAcknowledgementDialog(
      onAcknowledge = {
        ConsentPreferences.recordAcknowledgement(context, repository.currentUserId.orEmpty())
        val action = pendingConsentAction
        pendingConsentAction = null
        action?.invoke()
      }
    )
  }

  if (showSignOutWarning) {
    AlertDialog(
      onDismissRequest = {
        showSignOutWarning = false
        pendingSignOutAction = null
      },
      title = { Text("Unsent health records") },
      text = {
        Text(
          "$pendingSignOutCount record(s) on this phone have not been sent to the cloud. " +
            "Signing out will remove them from this device."
        )
      },
      confirmButton = {
        TextButton(
          onClick = {
            showSignOutWarning = false
            val action = pendingSignOutAction
            pendingSignOutAction = null
            action?.invoke()
          }
        ) {
          Text("Sign out anyway")
        }
      },
      dismissButton = {
        TextButton(onClick = {
          showSignOutWarning = false
          pendingSignOutAction = null
        }) {
          Text("Stay signed in")
        }
      }
    )
  }
  }
}
