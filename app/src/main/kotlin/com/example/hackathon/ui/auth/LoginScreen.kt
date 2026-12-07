package com.example.hackathon.ui.auth
import com.example.hackathon.ui.theme.LocalHealthColors

import com.example.hackathon.ui.shared.ScreenBackButton

import android.Manifest
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
<<<<<<< HEAD
=======
import androidx.compose.foundation.layout.imeNestedScroll
>>>>>>> origin/main
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hackathon.R
import com.example.hackathon.UserRole
import com.example.hackathon.data.HealthDataManager
import com.example.hackathon.data.firebase.FirebaseHealthRepository
import com.example.hackathon.data.firebase.ProviderAccessRemovedException
import com.example.hackathon.data.model.DoctorProfile
import com.example.hackathon.data.model.ManipurDistrict
import com.example.hackathon.data.model.PatientProfile
import com.example.hackathon.data.permission.PermissionManager
import com.example.hackathon.ui.patient.PatientAvatarView
import com.example.hackathon.ui.patient.PhotoPersistenceHelper

import com.example.hackathon.ui.theme.HackathonAppTheme
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
  role: UserRole,
  onLoginSuccess: (userName: String) -> Unit,
  onBackClick: () -> Unit,
  startOnRegistration: Boolean = false,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val isDoctor = role == UserRole.DOCTOR
  val isAsha = role == UserRole.ASHA_WORKER
  val isAdmin = role == UserRole.ADMIN_AUTHORITY
  val authTabTitles = if (isAdmin) {
    listOf("Sign In")
  } else {
<<<<<<< HEAD
    listOf("Sign In", if (isDoctor) "Clinical Intake" else if (isAsha) "New ASHA" else "New Registration")
=======
    listOf("Sign In", if (isDoctor) "Clinical Intake" else if (isAsha) "ASHA Roster" else "New Registration")
>>>>>>> origin/main
  }
  var selectedTab by remember(startOnRegistration) {
    mutableIntStateOf(if (startOnRegistration && (isDoctor || isAsha)) 1 else 0)
  }
  val scrollState = rememberScrollState()
  val scope = rememberCoroutineScope()
  var isLoading by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }

  // Bring validation errors back into view when a submit button fails.
  LaunchedEffect(errorMessage) {
    errorMessage?.let { message ->
      scope.launch { scrollState.animateScrollTo(0) }
      Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }
  }

  // Profile Picture / Selfie State
  var profilePhotoUri by remember {
    mutableStateOf<String?>(
      if (role == UserRole.PATIENT) HealthDataManager.patientProfile.value.photoUri.ifBlank { null } else null
    )
  }

  // Camera Selfie Launcher
  val selfieCameraLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.TakePicturePreview()
  ) { bitmap ->
    if (bitmap != null) {
      try {
        val savedUri = PhotoPersistenceHelper.saveBitmapToInternalStorage(context, bitmap)
        profilePhotoUri = savedUri
        if (role == UserRole.PATIENT) HealthDataManager.updatePatientPhoto(savedUri)
      } catch (_: Exception) {
        errorMessage = "Could not save that photo. Please try again or choose another image."
      }
    } else if ((isDoctor || isAsha) && profilePhotoUri.isNullOrBlank()) {
      errorMessage = "No photo was captured. Add a photo for administrator review."
    }
  }

  val cameraPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    if (granted) {
      selfieCameraLauncher.launch(null)
    } else {
      errorMessage = "Camera access was not granted. You can still choose a photo from Gallery."
    }
  }

  // Gallery Photo Picker Launcher
  val galleryLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.GetContent()
  ) { uri ->
    if (uri != null) {
      try {
        val savedUri = PhotoPersistenceHelper.copyUriToInternalStorage(context, uri)
        profilePhotoUri = savedUri
        if (role == UserRole.PATIENT) HealthDataManager.updatePatientPhoto(savedUri)
      } catch (e: Exception) {
        if (role == UserRole.PATIENT) {
          val uriString = uri.toString()
          profilePhotoUri = uriString
          HealthDataManager.updatePatientPhoto(uriString)
        } else {
          errorMessage = "Could not save that photo. Please choose another image."
        }
      }
    }
  }

  // Phone OTP Authentication Fields
  var phoneNumber by remember { mutableStateOf("") }
  var otpCode by remember { mutableStateOf("") }
  var isOtpSent by remember { mutableStateOf(false) }
  var useOtpLogin by remember { mutableStateOf(false) }

  // Shared Credential Fields
  var identifier by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var passwordVisible by remember { mutableStateOf(false) }
  var rememberMe by remember { mutableStateOf(true) }
  var termsAgreed by remember { mutableStateOf(false) }

  // Patient Specific Questions
  var patientName by remember { mutableStateOf("") }
  var patientAge by remember { mutableStateOf("") }
  var patientGender by remember { mutableStateOf("Female") }
  var patientDistrict by remember { mutableStateOf("Imphal West") }
  var showDistrictPicker by remember { mutableStateOf(false) }
  var patientVillage by remember { mutableStateOf("Phayeng, Ward 3") }
  var patientPincode by remember { mutableStateOf("795146") }
  var patientAssignedPhc by remember { mutableStateOf("Phayeng Primary Health Sub-Centre") }
  var patientBloodGroup by remember { mutableStateOf("A+") }
  var patientAllergies by remember { mutableStateOf("") }
  var patientEmergencyContact by remember { mutableStateOf("") }
  var patientHealthCardId by remember { mutableStateOf("") }

  // Doctor Specific Questions (NMC / Manipur State Medical Council)
  var doctorName by remember { mutableStateOf("") }
  var doctorPhone by remember { mutableStateOf("") }
  var doctorLicenseNumber by remember { mutableStateOf("") }
  var doctorSpecialty by remember { mutableStateOf("") }
  var showDoctorSpecialtyMenu by remember { mutableStateOf(false) }
  var doctorDistrict by remember { mutableStateOf("") }
  var showDoctorDistrictMenu by remember { mutableStateOf(false) }
  var ashaName by remember { mutableStateOf("") }
  var ashaPhone by remember { mutableStateOf("") }
  var ashaDistrict by remember { mutableStateOf("") }
  var showAshaDistrictMenu by remember { mutableStateOf(false) }

  val repository = remember { FirebaseHealthRepository() }

  fun performAuth() {
    errorMessage = null

    if (isAdmin && selectedTab != 0) {
      selectedTab = 0
      errorMessage = "Admin accounts are provisioned by an authorized administrator. Sign-up is disabled."
      return
    }
    if (identifier.isBlank()) {
      errorMessage = when {
        isAdmin -> "Please enter your administrator email address."
        role == UserRole.PATIENT -> "Please enter your mobile phone number."
        else -> "Please enter your email address."
      }
      return
    }
    if (password.isBlank()) {
      errorMessage = "Please enter your Password."
      return
    }

    if (selectedTab != 0) {
      if (isDoctor) {
        if (doctorName.isBlank()) {
          errorMessage = "Please enter your Full Name and Title."
          return
        }
        if (doctorPhone.isBlank()) {
          errorMessage = "Please enter your phone number."
          return
        }
        if (doctorLicenseNumber.isBlank()) {
          errorMessage = "Please enter your Medical License or NMC number."
          return
        }
        if (doctorSpecialty.isBlank()) {
          errorMessage = "Please enter your clinical specialty."
          return
        }
        if (doctorDistrict.isBlank()) {
          errorMessage = "Please select your district."
          return
        }
      } else if (isAsha) {
        if (ashaName.isBlank()) {
          errorMessage = "Please enter your full name."
          return
        }
        if (ashaPhone.isBlank()) {
          errorMessage = "Please enter your phone number."
          return
        }
        if (ashaDistrict.isBlank()) {
          errorMessage = "Please select your district."
          return
        }
      } else {
        if (patientName.isBlank()) {
          errorMessage = "Please enter your Full Name."
          return
        }
        if (patientAge.isBlank()) {
          errorMessage = "Please enter your Age."
          return
        }
      }
    }
    if (selectedTab != 0 && (isDoctor || isAsha) && profilePhotoUri.isNullOrBlank()) {
      errorMessage = "Add a profile photo for administrator review."
      return
    }

    isLoading = true

    scope.launch {
      try {
        if (selectedTab == 0) {
          // Sign In
          val result = if (role == UserRole.PATIENT) {
            repository.signInPatient(identifier.trim(), password)
          } else {
            val expectedRole = when (role) {
              UserRole.PATIENT -> "PATIENT"
              UserRole.DOCTOR -> "DOCTOR"
              UserRole.ASHA_WORKER -> "ASHA_WORKER"
              UserRole.ADMIN_AUTHORITY -> "ADMIN_AUTHORITY"
            }
            repository.signIn(identifier.trim(), password, expectedRole)
          }
          result.fold(
            onSuccess = { name ->
              isLoading = false
              if (role == UserRole.PATIENT && profilePhotoUri != null) {
                HealthDataManager.updatePatientPhoto(profilePhotoUri!!)
              }
              onLoginSuccess(name.ifBlank { identifier.trim() })
            },
            onFailure = { err ->
              isLoading = false
              if ((isDoctor || isAsha) && err is ProviderAccessRemovedException) {
                identifier = identifier.trim()
                selectedTab = 1
              }
              errorMessage = err.localizedMessage ?: "Sign in failed. Please check your credentials or connection."
            }
          )
        } else {
          // Full Registration / Intake
          if (isDoctor) {
            val profile = DoctorProfile(
              uid = "",
              email = identifier.trim(),
              name = doctorName.trim(),
              phone = doctorPhone.trim(),
              licenseNumber = doctorLicenseNumber.trim(),
              department = doctorSpecialty.trim(),
              district = doctorDistrict
            )
            val result = repository.registerDoctor(password, profile, profilePhotoUri.orEmpty())
            result.fold(
              onSuccess = { name ->
                isLoading = false
                errorMessage = "Registration submitted! Dr. $name, your medical credentials (License: ${doctorLicenseNumber.trim()}) are under review by the State Health Authority. You will receive an approval email once verified."
              },
              onFailure = { err ->
                isLoading = false
                errorMessage = err.localizedMessage ?: "Doctor registration failed. Please check your connection."
              }
            )
          } else if (isAsha) {
            val profile = com.example.hackathon.data.model.AshaProfile(
              uid = "",
              email = identifier.trim(),
              name = ashaName.trim(),
              phone = ashaPhone.trim(),
              district = ashaDistrict
            )
            val result = repository.registerAsha(password, profile, profilePhotoUri.orEmpty())
            result.fold(
              onSuccess = { name ->
                isLoading = false
                errorMessage = "Registration submitted! ASHA $name, your sector assignment is pending review by the State Health Authority. You will receive confirmation once approved."
              },
              onFailure = { err ->
                isLoading = false
                errorMessage = err.localizedMessage ?: "ASHA registration failed. Please check your connection."
              }
            )
          } else {
            val finalPhotoUri = profilePhotoUri ?: HealthDataManager.patientProfile.value.photoUri
            val profile = PatientProfile(
              uid = "",
              email = identifier.trim(),
              phone = phoneNumber.ifBlank { identifier.trim() },
              district = patientDistrict,
              pinCode = patientPincode.trim(),
              village = patientVillage.trim(),
              name = patientName.trim(),
              age = patientAge.toIntOrNull() ?: 0,
              gender = patientGender,
              bloodGroup = patientBloodGroup,
              allergies = patientAllergies.ifBlank { "None" },
              emergencyContact = patientEmergencyContact.trim(),
              insurance = if (patientHealthCardId.isNotBlank()) "CMHT Health Card #${patientHealthCardId.trim()}" else "",
              photoUri = finalPhotoUri
            )
            if (finalPhotoUri.isNotBlank()) {
              HealthDataManager.updatePatientPhoto(finalPhotoUri)
            }
            val result = repository.registerPatient(password, profile)
            result.fold(
              onSuccess = { name ->
                isLoading = false
                onLoginSuccess(name.ifBlank { patientName.trim() })
              },
              onFailure = { err ->
                isLoading = false
                errorMessage = err.localizedMessage ?: "Patient registration failed. Please check your connection."
              }
            )
          }
        }
      } catch (e: Exception) {
        isLoading = false
        errorMessage = e.localizedMessage ?: "An unexpected error occurred during authentication."
      } finally {
        isLoading = false
      }
    }
  }

  val badgeRes = when (role) {
    UserRole.DOCTOR -> R.drawable.male_doctor
    UserRole.ASHA_WORKER -> R.drawable.asha_worker
    else -> if (patientGender.equals("Male", ignoreCase = true)) R.drawable.male_patient else R.drawable.female_patient
  }

  BoxWithConstraints(
    modifier = modifier
      .fillMaxSize()
      .imePadding()
      .background(MaterialTheme.colorScheme.background)
  ) {
    // Adapt the decorative header and form width to available space.
    // Use the configuration rather than BoxWithConstraints bounds: the parent's imePadding()
    // shrinks maxHeight when the keyboard opens, which would otherwise resize the header.
    val configuration = LocalConfiguration.current
    val isCompactLayout = configuration.screenHeightDp.dp < 560.dp || configuration.screenWidthDp > configuration.screenHeightDp
    val headerHeight = if (isCompactLayout) 104.dp else 170.dp
    val badgeSize = if (isCompactLayout) 58.dp else 76.dp
    val formMaxWidth = if (isAdmin) 520.dp else 560.dp
    val horizontalPadding = if (maxWidth < 400.dp) 12.dp else 20.dp

    Column(
      modifier = Modifier
        .fillMaxSize()
<<<<<<< HEAD
        .verticalScroll(scrollState),
=======
        .verticalScroll(scrollState)
        .imeNestedScroll(),
>>>>>>> origin/main
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 4.dp, top = 4.dp)
      ) {
        ScreenBackButton(onBack = onBackClick)
      }
      if (!isAdmin) {
        // Scenic Top Header with Soft Gradient Fade-Out
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(headerHeight)
        ) {
          Image(
            painter = painterResource(R.drawable.bg_kangla),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(
                    MaterialTheme.colorScheme.scrim.copy(alpha = 0.25f),
                    MaterialTheme.colorScheme.background.copy(alpha = 0.75f),
                    MaterialTheme.colorScheme.background
                  )
                )
              )
          )
        }
      } else {
        Spacer(
          modifier = Modifier.height(
            ((configuration.screenHeightDp.dp - 280.dp).coerceAtLeast(24.dp) / 2)
              .coerceAtMost(if (isCompactLayout) 40.dp else 96.dp)
          )
        )
      }

      Column(
        modifier = Modifier
          .widthIn(max = formMaxWidth)
          .fillMaxWidth()
          .padding(horizontal = horizontalPadding),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        if (!isAdmin) {
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 0.dp,
            border = BorderStroke(3.dp, MaterialTheme.colorScheme.surface),
            modifier = Modifier.size(badgeSize)
          ) {
            Image(
              painter = painterResource(badgeRes),
              contentDescription = "Role Badge",
              modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          Text(
<<<<<<< HEAD
            text = if (selectedTab == 0) "Welcome Back" else if (isDoctor) "Clinical Intake" else if (isAsha) "New ASHA" else "Patient Registration",
=======
            text = if (selectedTab == 0) "Welcome Back" else if (isDoctor) "Clinical Intake" else if (isAsha) "ASHA Roster" else "Patient Registration",
>>>>>>> origin/main
            style = MaterialTheme.typography.headlineSmall.copy(
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 26.sp,
              letterSpacing = (-0.4).sp,
              lineHeight = 32.sp
            ),
            color = MaterialTheme.colorScheme.onBackground
          )

          Text(
            text = if (selectedTab == 0) {
              when {
<<<<<<< HEAD
                isDoctor -> "Sign in to your clinical workspace"
                isAsha -> "Sign in to your village roster"
                else -> "Sign in with your phone number"
=======
                isDoctor -> "Sign in to manage clinical triage and consultation queue"
                isAsha -> "Sign in to access your village sector roster"
                else -> "Sign in with your mobile phone number and password"
>>>>>>> origin/main
              }
            } else {
              if (isDoctor) "Submit your medical license and specialty for review"
              else if (isAsha) "Submit your contact details and district for review"
              else "Complete your intake to create your offline emergency health pass"
            },
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, lineHeight = 20.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
          )
        }

        // Main Card Container with Modern Rounded Corners
        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(if (isAdmin) 16.dp else 22.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
          Column(modifier = Modifier.padding(20.dp)) {

          if (!isAdmin) {
            // Material 3 tabs; selection and error-clearing behavior are unchanged.
            TabRow(
              selectedTabIndex = selectedTab,
              containerColor = MaterialTheme.colorScheme.surfaceVariant,
              contentColor = MaterialTheme.colorScheme.primary,
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
            ) {
              authTabTitles.forEachIndexed { index, title ->
                Tab(
                  selected = selectedTab == index,
                  onClick = {
                    selectedTab = index
                    errorMessage = null
                  },
                  selectedContentColor = MaterialTheme.colorScheme.onSurface,
                  unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.height(56.dp),
                  text = {
                    Text(
                      text = title,
                      fontFamily = ModernDisplayFontFamily,
                      fontSize = 14.sp,
                      fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                      maxLines = 1
                    )
                  }
                )
              }
            }
          }

          // Status / Error Alert if any
          AnimatedVisibility(visible = errorMessage != null) {
            errorMessage?.let { msg ->
              val isInfo = msg.contains("PENDING", ignoreCase = true) || msg.contains("submitted", ignoreCase = true)
              val alertColor = if (isInfo) LocalHealthColors.current.warning else LocalHealthColors.current.danger
              val alertBg = if (isInfo) LocalHealthColors.current.warningContainer else LocalHealthColors.current.danger.copy(alpha = 0.08f)
              val alertIcon = if (isInfo) Icons.Default.Schedule else Icons.Default.Shield

              Surface(
                color = alertBg,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, alertColor.copy(alpha = 0.4f)),
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(top = 12.dp)
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(
                    imageVector = alertIcon,
                    contentDescription = if (isInfo) "Information" else "Error",
                    tint = alertColor,
                    modifier = Modifier.size(16.dp)
                  )
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = msg.removePrefix("PENDING_VERIFICATION: ").removePrefix("APPLICATION_REJECTED: "),
                    color = alertColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                  )
                }
              }
            }
          }

          if (selectedTab == 0) {
            // =========================================================
            // TAB 0: RETURNING USER SIGN IN (Clean, realistic, only what's needed)
            // =========================================================
            Spacer(modifier = Modifier.height(if (isAdmin) 2.dp else 14.dp))

<<<<<<< HEAD
            // The admin build has no role badge/header above the card, so keep one title here.
            if (isAdmin) {
              Text(
                text = "Admin Portal Sign In",
                fontFamily = ModernDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.height(8.dp))
            }
=======
            Text(
              text = when {
                isAdmin -> "Admin Portal Sign In"
                isDoctor -> "Doctor Portal Sign In"
                isAsha -> "ASHA Worker Sign In"
                else -> "Patient Sign In"
              },
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = if (isAdmin) 18.sp else 14.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
>>>>>>> origin/main

            OutlinedTextField(
              value = identifier,
              onValueChange = { identifier = it },
              label = {
                Text(when {
                  isAdmin -> "Administrator Email"
                  isDoctor -> "Portal Email"
                  isAsha -> "ASHA Worker Email"
                  else -> "Mobile Phone Number"
                })
              },
              placeholder = {
                Text(when {
                  isAdmin -> "admin@example.com"
                  isDoctor -> "doctor@hospital.org"
                  isAsha -> "asha@example.org"
                  else -> "+91 98620 12345"
                })
              },
              leadingIcon = {
                Icon(
                  if (role == UserRole.PATIENT) Icons.Default.Phone else Icons.Default.Email,
                  null,
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(18.dp)
                )
              },
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp),
              singleLine = true,
              keyboardOptions = KeyboardOptions(
                keyboardType = if (role == UserRole.PATIENT) KeyboardType.Phone else KeyboardType.Email
              ),
              colors = modernFieldColors()
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (!useOtpLogin) {
              OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = {
                                  Text(
                                    when {
                                      isAdmin -> "Administrator Password"
                                      isDoctor -> "4-Digit Clinical PIN or Password"
                                      else -> "Security PIN or Password"
                                    }
                                  )
                                },
                placeholder = { Text("••••••••") },
                leadingIcon = { Icon(Icons.Default.Lock, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                  IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                      imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                      contentDescription = "Toggle password",
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(18.dp)
                    )
                  }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = modernFieldColors()
              )
            } else {
              OutlinedTextField(
                value = otpCode,
                onValueChange = { if (it.length <= 6) otpCode = it },
                label = { Text("6-Digit SMS OTP Code") },
                placeholder = { Text("123456") },
                leadingIcon = { Icon(Icons.Default.Pin, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                  Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                      .padding(end = 8.dp)
                      .clickable {
                        otpCode = "123456"
                        errorMessage = null
                      }
                  ) {
                    Text(
                      text = "Auto-fill",
                      fontFamily = ModernDisplayFontFamily,
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                  }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = modernFieldColors()
              )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (!isAdmin) {
              // Remember Me & OTP Mode Toggle
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Checkbox(
                    checked = rememberMe,
                    onCheckedChange = { rememberMe = it },
                    colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                  )
                  Text("Remember me", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                TextButton(
                  onClick = {
                    useOtpLogin = !useOtpLogin
                    if (useOtpLogin) {
                      isOtpSent = true
                      otpCode = "123456"
                    }
                  }
                ) {
                  Text(
                    text = if (useOtpLogin) "Use Password / PIN" else "Sign In with SMS OTP",
                    fontFamily = ModernDisplayFontFamily,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Modern Responsive Sign In Button
            Button(
              onClick = { performAuth() },
              enabled = !isLoading,
              modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
              shape = RoundedCornerShape(14.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
              ),
              elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) {
              if (isLoading) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
              } else {
                Text(
                  text = when {
                    isAdmin -> "Sign In to Admin Portal"
                    isDoctor -> "Sign In to Doctor Console"
                    isAsha -> "Sign In to ASHA Portal"
                    else -> "Sign In to HealthPulse"
                  },
                  fontFamily = ModernDisplayFontFamily,
                  fontSize = 15.sp,
                  fontWeight = FontWeight.Bold
                )
              }
            }
          } else {
            // =========================================================
            // TAB 1: NEW REGISTRATION & INTAKE (Realistic Health Profile)
            // =========================================================
            Spacer(modifier = Modifier.height(14.dp))

            if (selectedTab != 0) {
              // Profile photo used for identity review
              Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(
                  modifier = Modifier.padding(14.dp),
                  horizontalAlignment = Alignment.CenterHorizontally
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                  ) {
                    Text(
                      text = if (isDoctor || isAsha) "Profile Photo for Admin Review (Required)" else "Medical ID Photo / Selfie",
                      fontFamily = ModernDisplayFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 14.sp,
                      color = MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.weight(1f),
                      maxLines = 2
                    )
                    if (profilePhotoUri != null) {
                      Surface(
                        color = LocalHealthColors.current.success.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(6.dp)
                      ) {
                        Row(
                          modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                          verticalAlignment = Alignment.CenterVertically
                        ) {
                          Icon(Icons.Default.Check, null, tint = LocalHealthColors.current.success, modifier = Modifier.size(12.dp))
                          Spacer(modifier = Modifier.width(4.dp))
                          Text(
                            "Photo Attached",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = LocalHealthColors.current.success,
                            maxLines = 1,
                            softWrap = false
                          )
                        }
                      }
                    }
                  }

                  Spacer(modifier = Modifier.height(10.dp))

                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Box(
                      modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                      contentAlignment = Alignment.Center
                    ) {
                      PatientAvatarView(
                        photoUri = profilePhotoUri,
                        name = when {
                          isDoctor -> doctorName.ifBlank { "Doctor" }
                          isAsha -> ashaName.ifBlank { "ASHA worker" }
                          else -> patientName.ifBlank { "Patient" }
                        },
                        gender = if (isAsha) "Female" else patientGender,
                        defaultIconRes = if (isAsha) R.drawable.asha_worker else if (isDoctor) R.drawable.male_doctor else null,
                        size = 60.dp
                      )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = if (isDoctor || isAsha) {
<<<<<<< HEAD
                          "Required for admin review."
                        } else {
                          "Used in your health profile."
=======
                          "Required for application review. Camera access is requested only when you tap Camera; Gallery remains available."
                        } else {
                          "Used in your health profile and care summaries."
>>>>>>> origin/main
                        },
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 14.sp
                      )
                      Spacer(modifier = Modifier.height(8.dp))
                      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                          onClick = {
                            if (PermissionManager.hasCameraPermission(context)) {
                              selfieCameraLauncher.launch(null)
                            } else {
                              cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                          },
                          shape = RoundedCornerShape(10.dp),
                          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                          modifier = Modifier.weight(1f).height(36.dp)
                        ) {
                          Icon(Icons.Default.PhotoCamera, null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                          Spacer(modifier = Modifier.width(4.dp))
                          Text("Camera", fontFamily = ModernDisplayFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                          onClick = { galleryLauncher.launch("image/*") },
                          shape = RoundedCornerShape(10.dp),
                          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                          modifier = Modifier.weight(1f).height(36.dp)
                        ) {
                          Icon(Icons.Default.PhotoLibrary, null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurface)
                          Spacer(modifier = Modifier.width(4.dp))
                          Text("Gallery", fontFamily = ModernDisplayFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                        }
                      }
                    }
                  }
                }
              }
            }

            if (isAsha) {
              Spacer(modifier = Modifier.height(14.dp))

              Text(
                text = "ASHA Worker Details",
                fontFamily = ModernDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.height(8.dp))

              OutlinedTextField(
                value = ashaName,
                onValueChange = { ashaName = it },
                label = { Text("Full Name") },
                leadingIcon = { Icon(Icons.Default.Person, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = modernFieldColors()
              )

              Spacer(modifier = Modifier.height(8.dp))

              OutlinedTextField(
                value = ashaPhone,
                onValueChange = { ashaPhone = it },
                label = { Text("Phone Number") },
                placeholder = { Text("+91 98620 12345") },
                leadingIcon = { Icon(Icons.Default.Phone, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                colors = modernFieldColors()
              )

              Spacer(modifier = Modifier.height(8.dp))

              Box {
                Surface(
                  onClick = { showAshaDistrictMenu = true },
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                  ) {
                    Column {
                      Text("District", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                      Text(
                        text = ashaDistrict.ifBlank { "Select your district" },
                        fontSize = 14.sp,
                        color = if (ashaDistrict.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                      )
                    }
                    Icon(Icons.Default.LocationOn, contentDescription = "Choose district", tint = MaterialTheme.colorScheme.primary)
                  }
                }

                DropdownMenu(
                  expanded = showAshaDistrictMenu,
                  onDismissRequest = { showAshaDistrictMenu = false }
                ) {
                  ManipurDistrict.entries.forEach { district ->
                    DropdownMenuItem(
                      text = { Text(district.displayName) },
                      onClick = {
                        ashaDistrict = district.displayName
                        showAshaDistrictMenu = false
                      }
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(8.dp))

              OutlinedTextField(
                value = identifier,
                onValueChange = { identifier = it },
                label = { Text("Email Address") },
                placeholder = { Text("asha@example.org") },
                leadingIcon = { Icon(Icons.Default.Email, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                colors = modernFieldColors()
              )

              Spacer(modifier = Modifier.height(8.dp))

              OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Account Password") },
                placeholder = { Text("Create portal password") },
                leadingIcon = { Icon(Icons.Default.Lock, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                  IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                      imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                      contentDescription = "Toggle password"
                    )
                  }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = modernFieldColors()
              )

              Spacer(modifier = Modifier.height(16.dp))

              Button(
                onClick = { performAuth() },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                  disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
              ) {
                if (isLoading) {
                  CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                  Text("Submit ASHA Application", fontFamily = ModernDisplayFontFamily, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
              }
            } else if (!isDoctor) {
              Spacer(modifier = Modifier.height(14.dp))

              // 2. Personal Identification
              Text(
                text = "Patient Identification",
                fontFamily = ModernDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.height(6.dp))

              OutlinedTextField(
                value = patientName,
                onValueChange = { patientName = it },
                label = { Text("Legal Full Name") },
                placeholder = { Text("e.g. Chaoba Devi") },
                leadingIcon = { Icon(Icons.Default.Person, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = modernFieldColors()
              )

              Spacer(modifier = Modifier.height(8.dp))

              OutlinedTextField(
                value = identifier,
                onValueChange = { identifier = it },
                label = { Text("Mobile Phone Number") },
                placeholder = { Text("+91 98620 12345") },
                leadingIcon = { Icon(Icons.Default.Phone, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                colors = modernFieldColors()
              )

              Spacer(modifier = Modifier.height(8.dp))

              // Age & Gender
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                OutlinedTextField(
                  value = patientAge,
                  onValueChange = { if (it.length <= 3) patientAge = it },
                  label = { Text("Age") },
                  placeholder = { Text("28") },
                  modifier = Modifier.weight(1f),
                  shape = RoundedCornerShape(12.dp),
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  singleLine = true,
                  colors = modernFieldColors()
                )

                // Gender Chips Row
                Column(modifier = Modifier.weight(2f)) {
                  Text(
                    text = "Gender",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 4.dp)
                  )
                  Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("Female", "Male", "Other").forEach { g ->
                      val isSelected = patientGender == g
                      Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                          .weight(1f)
                          .clickable { patientGender = g }
                      ) {
                        Text(
                          text = g,
                          fontFamily = ModernDisplayFontFamily,
                          fontSize = 12.sp,
                          fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                          color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                          textAlign = TextAlign.Center,
                          modifier = Modifier.padding(vertical = 10.dp)
                        )
                      }
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(10.dp))

              // 3. Manipur Residential Locality & Health Routing
              Text(
                text = "Manipur Residential & Health Routing",
                fontFamily = ModernDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.height(6.dp))

              // District Dropdown / Selector Card
              Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, if (showDistrictPicker) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable { showDistrictPicker = !showDistrictPicker }
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                      Text("Manipur District", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                      Text(patientDistrict, fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                  }
                  Text(
                    text = if (showDistrictPicker) "Close" else "Change",
                    fontFamily = ModernDisplayFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                  )
                }
              }

              // District Chips expansion if tapped
              AnimatedVisibility(visible = showDistrictPicker) {
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.surface,
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                  modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
                ) {
                  Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                      text = "Select your Manipur District:",
                      fontFamily = ModernDisplayFontFamily,
                      fontSize = 12.sp,
                      fontWeight = FontWeight.SemiBold,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.padding(bottom = 6.dp)
                    )
                    FlowRow(
                      horizontalArrangement = Arrangement.spacedBy(6.dp),
                      verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                      ManipurDistrict.entries.forEach { dist ->
                        val isSelected = patientDistrict.equals(dist.displayName, ignoreCase = true)
                        Surface(
                          shape = RoundedCornerShape(percent = 50),
                          color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                          border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                          modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable {
                              patientDistrict = dist.displayName
                              showDistrictPicker = false
                            }
                        ) {
                          Text(
                            text = dist.displayName,
                            fontFamily = ModernDisplayFontFamily,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                          )
                        }
                      }
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(8.dp))

              // Village / Leikai / Ward field
              OutlinedTextField(
                value = patientVillage,
                onValueChange = { patientVillage = it },
                label = { Text("Village / Leikai / Ward") },
                placeholder = { Text("e.g. Phayeng Ward 3, Uripok Achom Leikai, Kwakeithel") },
                leadingIcon = { Icon(Icons.Default.LocationOn, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = modernFieldColors()
              )

              Spacer(modifier = Modifier.height(8.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                OutlinedTextField(
                  value = patientPincode,
                  onValueChange = { if (it.length <= 6) patientPincode = it },
                  label = { Text("PIN Code") },
                  placeholder = { Text("795146") },
                  leadingIcon = { Icon(Icons.Default.Pin, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                  modifier = Modifier.weight(1f),
                  shape = RoundedCornerShape(12.dp),
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  singleLine = true,
                  colors = modernFieldColors()
                )

                OutlinedTextField(
                  value = patientAssignedPhc,
                  onValueChange = { patientAssignedPhc = it },
                  label = { Text("Assigned PHC / Sub-Centre") },
                  placeholder = { Text("e.g. Phayeng Sub-Centre") },
                  leadingIcon = { Icon(Icons.Default.LocalHospital, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                  modifier = Modifier.weight(2f),
                  shape = RoundedCornerShape(12.dp),
                  singleLine = true,
                  colors = modernFieldColors()
                )
              }

              Spacer(modifier = Modifier.height(12.dp))

              // 4. Clinical Emergency Triage Essentials
              Text(
                text = "Clinical Triage & Emergency Info",
                fontFamily = ModernDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.height(6.dp))

              // Blood Group selector chips
              Text(
                text = "Blood Group: $patientBloodGroup",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Spacer(modifier = Modifier.height(4.dp))
              FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                listOf("A+", "B+", "O+", "AB+", "A-", "B-", "O-", "AB-").forEach { bg ->
                  val isSelected = patientBloodGroup == bg
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.clickable { patientBloodGroup = bg }
                  ) {
                    Text(
                      text = bg,
                      fontFamily = ModernDisplayFontFamily,
                      fontSize = 12.sp,
                      fontWeight = FontWeight.Bold,
                      color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(10.dp))

              OutlinedTextField(
                value = patientAllergies,
                onValueChange = { patientAllergies = it },
                label = { Text("Known Allergies & Conditions") },
                placeholder = { Text("e.g. Penicillin, Asthma, Diabetes, or None") },
                leadingIcon = { Icon(Icons.Default.Shield, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = modernFieldColors()
              )

              Spacer(modifier = Modifier.height(8.dp))

              OutlinedTextField(
                value = patientEmergencyContact,
                onValueChange = { patientEmergencyContact = it },
                label = { Text("Emergency Contact (Name & Phone)") },
                placeholder = { Text("e.g. Ningthoujam Shanti Devi (+91 98620 12345)") },
                leadingIcon = { Icon(Icons.Default.Phone, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = modernFieldColors()
              )

              Spacer(modifier = Modifier.height(8.dp))

              OutlinedTextField(
                value = patientHealthCardId,
                onValueChange = { patientHealthCardId = it },
                label = { Text("CMHT / PM-JAY / ABHA Card ID") },
                placeholder = { Text("e.g. CMHT-MN-882194") },
                leadingIcon = { Icon(Icons.Default.CreditCard, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = modernFieldColors()
              )

              Spacer(modifier = Modifier.height(10.dp))

              OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Create 4-Digit PIN or Password") },
                placeholder = { Text("••••••••") },
                leadingIcon = { Icon(Icons.Default.Lock, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                  IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                      imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                      contentDescription = "Toggle password",
                      tint = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.size(18.dp)
                    )
                  }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = modernFieldColors()
              )

              Spacer(modifier = Modifier.height(16.dp))

              Button(
                onClick = { performAuth() },
                enabled = !isLoading,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                  disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
              ) {
                if (isLoading) {
                  CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                  Text(
                    text = "Complete Registration",
                    fontFamily = ModernDisplayFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                  )
                }
              }
            } else {
              // DOCTOR REGISTRATION FIELDS
              Text(
                text = "Clinical Credential Verification",
                fontFamily = ModernDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.height(8.dp))

              OutlinedTextField(
                value = doctorName,
                onValueChange = { doctorName = it },
                label = { Text("Full Name (with Title)") },
                placeholder = { Text("e.g. Dr. Thokchom Ibohal Singh, MD") },
                leadingIcon = { Icon(Icons.Default.Person, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = modernFieldColors()
              )

              Spacer(modifier = Modifier.height(10.dp))

              OutlinedTextField(
                value = doctorPhone,
                onValueChange = { doctorPhone = it },
                label = { Text("Phone Number") },
                placeholder = { Text("+91 98620 12345") },
                leadingIcon = { Icon(Icons.Default.Phone, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                colors = modernFieldColors()
              )

              Spacer(modifier = Modifier.height(10.dp))

              OutlinedTextField(
                value = doctorLicenseNumber,
                onValueChange = { doctorLicenseNumber = it },
                label = { Text("Medical License No. / NMC Registry") },
                placeholder = { Text("e.g. M-SMC-4821") },
                leadingIcon = { Icon(Icons.Default.Badge, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = modernFieldColors()
              )

              Spacer(modifier = Modifier.height(10.dp))

              Box {
                Surface(
                  onClick = { showDoctorSpecialtyMenu = true },
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.surface,
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                  ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(Icons.Default.MedicalServices, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                      Spacer(modifier = Modifier.width(12.dp))
                      Column {
                        Text("Clinical Specialty", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                          text = doctorSpecialty.ifBlank { "Select a specialty" },
                          fontSize = 14.sp,
                          color = if (doctorSpecialty.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                        )
                      }
                    }
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Choose clinical specialty", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                }

                DropdownMenu(
                  expanded = showDoctorSpecialtyMenu,
                  onDismissRequest = { showDoctorSpecialtyMenu = false }
                ) {
                  listOf(
                    "General Medicine",
                    "Family Medicine",
                    "General Surgery",
                    "Cardiology",
                    "Neurology",
                    "Neurosurgery",
                    "Paediatrics",
                    "Obstetrics & Gynaecology",
                    "Orthopaedics",
                    "Emergency Medicine",
                    "Dermatology",
                    "ENT",
                    "Ophthalmology",
                    "Psychiatry",
                    "Anaesthesiology",
                    "Radiology",
                    "Other"
                  ).forEach { specialty ->
                    DropdownMenuItem(
                      text = { Text(specialty) },
                      onClick = {
                        doctorSpecialty = specialty
                        showDoctorSpecialtyMenu = false
                      }
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(10.dp))

              Box {
                Surface(
                  onClick = { showDoctorDistrictMenu = true },
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                  ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(Icons.Default.LocationOn, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                      Spacer(modifier = Modifier.width(12.dp))
                      Column {
                        Text("Practice District", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                          text = doctorDistrict.ifBlank { "Select your district" },
                          fontSize = 14.sp,
                          color = if (doctorDistrict.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                        )
                      }
                    }
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Choose district", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                }

                DropdownMenu(
                  expanded = showDoctorDistrictMenu,
                  onDismissRequest = { showDoctorDistrictMenu = false }
                ) {
                  ManipurDistrict.entries.forEach { district ->
                    DropdownMenuItem(
                      text = { Text(district.displayName) },
                      onClick = {
                        doctorDistrict = district.displayName
                        showDoctorDistrictMenu = false
                      }
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(10.dp))

              OutlinedTextField(
                value = identifier,
                onValueChange = { identifier = it },
                label = { Text("Doctor Portal Email") },
                placeholder = { Text("doctor@hospital.org") },
                leadingIcon = { Icon(Icons.Default.Email, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = modernFieldColors()
              )

              Spacer(modifier = Modifier.height(10.dp))

              OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Account Password") },
                placeholder = { Text("Create portal password") },
                leadingIcon = { Icon(Icons.Default.Lock, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                  IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                      imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                      contentDescription = "Toggle password"
                    )
                  }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = modernFieldColors()
              )

              Spacer(modifier = Modifier.height(16.dp))

              Button(
                onClick = { performAuth() },
                enabled = !isLoading,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                  containerColor = MaterialTheme.colorScheme.primary,
                  disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                  disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
              ) {
                if (isLoading) {
                  CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                  Text(
                    text = "Submit Clinical Verification",
                    fontFamily = ModernDisplayFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                  )
                }
              }
            }
          }


        }
      }

      // Extra bottom room keeps the submit button reachable with the keyboard open.
      Spacer(modifier = Modifier.height(80.dp))
    }
  }
}
}

@Composable
private fun modernFieldColors() = OutlinedTextFieldDefaults.colors(
  focusedBorderColor = MaterialTheme.colorScheme.primary,
  unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
  focusedLabelColor = MaterialTheme.colorScheme.primary,
  unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
  cursorColor = MaterialTheme.colorScheme.primary,
  focusedContainerColor = MaterialTheme.colorScheme.surface,
  unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
  focusedTextColor = MaterialTheme.colorScheme.onSurface,
  unfocusedTextColor = MaterialTheme.colorScheme.onSurface
)

@Preview(showBackground = true, showSystemUi = true, name = "Patient Login")
@Composable
fun PatientLoginPreview() {
  HackathonAppTheme {
    LoginScreen(
      role = UserRole.PATIENT,
      onLoginSuccess = {},
      onBackClick = {}
    )
  }
}

@Preview(showBackground = true, showSystemUi = true, name = "Doctor Login")
@Composable
fun DoctorLoginPreview() {
  HackathonAppTheme {
    LoginScreen(
      role = UserRole.DOCTOR,
      onLoginSuccess = {},
      onBackClick = {}
    )
  }
}
