package com.example.hackathon.ui.admin
import com.example.hackathon.ui.theme.LocalHealthColors

import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
<<<<<<< HEAD
import androidx.compose.foundation.layout.imePadding
=======
>>>>>>> origin/main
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
<<<<<<< HEAD
import androidx.compose.ui.window.DialogProperties
=======
>>>>>>> origin/main
import com.example.hackathon.data.firebase.FirebaseHealthRepository
import com.example.hackathon.data.model.AshaProfile
import com.example.hackathon.data.model.DoctorProfile
import com.example.hackathon.data.model.ManipurDistrict
import com.example.hackathon.ui.shared.ModernScreenHeader
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class ApprovedProviderRemovalTarget(
  val uid: String,
  val name: String,
  val role: String
)

private data class DoctorDistrictTarget(
  val uid: String,
  val name: String
)

private sealed interface ApprovedProviderDetails {
  data class Doctor(val profile: DoctorProfile) : ApprovedProviderDetails
  data class Asha(val profile: AshaProfile) : ApprovedProviderDetails
}

@Composable
fun ApprovedProvidersScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val repository = remember { FirebaseHealthRepository() }
  val animationsEnabled = remember(context) {
    Settings.Global.getFloat(context.contentResolver, Settings.Global.TRANSITION_ANIMATION_SCALE, 1f) > 0f &&
      Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
  }
  val tabTransitionDurationMillis = if (animationsEnabled) 180 else 0

  var selectedTab by remember { mutableIntStateOf(0) }
  var approvedDoctors by remember { mutableStateOf<List<DoctorProfile>>(emptyList()) }
  var approvedAshas by remember { mutableStateOf<List<AshaProfile>>(emptyList()) }
  var isLoading by remember { mutableStateOf(true) }
  var loadError by remember { mutableStateOf<String?>(null) }
  var refreshKey by remember { mutableIntStateOf(0) }
  var detailsTarget by remember { mutableStateOf<ApprovedProviderDetails?>(null) }
  var districtTarget by remember { mutableStateOf<DoctorDistrictTarget?>(null) }
  var selectedDistrict by remember { mutableStateOf("") }
  var showDistrictMenu by remember { mutableStateOf(false) }
  var districtError by remember { mutableStateOf<String?>(null) }
  var isAssigningDistrict by remember { mutableStateOf(false) }
  var removalTarget by remember { mutableStateOf<ApprovedProviderRemovalTarget?>(null) }
  var removalReason by remember { mutableStateOf("") }
  var isRemoving by remember { mutableStateOf(false) }
  var listenersReady by remember { mutableStateOf(!animationsEnabled) }

  LaunchedEffect(Unit) {
    if (animationsEnabled) {
      delay(120)
      listenersReady = true
    }
  }

  LaunchedEffect(refreshKey) {
    isLoading = true
    loadError = null
  }

  DisposableEffect(refreshKey, listenersReady) {
    if (!listenersReady) {
      onDispose { }
    } else {
      var pendingResponses = 2
      val markResponseReceived = {
        pendingResponses -= 1
        if (pendingResponses <= 0) isLoading = false
      }
      val showError = { error: Exception ->
        loadError = error.localizedMessage ?: "Could not load approved providers."
        isLoading = false
      }
      val doctorListener = repository.observeApprovedDoctors(
        onUpdate = { doctors ->
          approvedDoctors = doctors.sortedBy { it.name.trim().lowercase(Locale.getDefault()) }
          markResponseReceived()
        },
        onError = showError
      )
      val ashaListener = repository.observeApprovedAshas(
        onUpdate = { ashas ->
          approvedAshas = ashas.sortedBy { it.name.trim().lowercase(Locale.getDefault()) }
          markResponseReceived()
        },
        onError = showError
      )
      onDispose {
        doctorListener?.remove()
        ashaListener?.remove()
      }
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      ModernScreenHeader(
        title = "Approved Providers",
        subtitle = "Doctors and ASHA workers with active access",
        onBack = onBack
      )

      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 16.dp, vertical = 8.dp)
      ) {
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          SegmentedButton(
            selected = selectedTab == 0,
            onClick = { selectedTab = 0 },
            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
            modifier = Modifier.heightIn(min = 48.dp),
            label = {
              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(Icons.Default.MedicalServices, contentDescription = null, modifier = Modifier.size(18.dp))
                Text("Doctors (${approvedDoctors.size})", fontWeight = FontWeight.SemiBold)
              }
            }
          )
          SegmentedButton(
            selected = selectedTab == 1,
            onClick = { selectedTab = 1 },
            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
            modifier = Modifier.heightIn(min = 48.dp),
            label = {
              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(Icons.Default.Badge, contentDescription = null, modifier = Modifier.size(18.dp))
                Text("ASHA workers (${approvedAshas.size})", fontWeight = FontWeight.SemiBold)
              }
            }
          )
        }

        Spacer(modifier = Modifier.height(12.dp))

        when {
          loadError != null -> ApprovedProvidersErrorState(
            message = loadError.orEmpty(),
            onRetry = { refreshKey += 1 }
          )
          isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = "Loading approved providers…",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
          else -> Crossfade(
            targetState = selectedTab,
            modifier = Modifier.weight(1f),
            animationSpec = tween(
              durationMillis = tabTransitionDurationMillis,
              easing = FastOutSlowInEasing
            ),
            label = "approved_provider_tab_content"
          ) { tab ->
            if (tab == 0) {
              ApprovedDoctorList(
                doctors = approvedDoctors,
                onOpenDetails = { doctor ->
                  detailsTarget = ApprovedProviderDetails.Doctor(doctor)
                },
                onRemove = { doctor ->
                  removalTarget = ApprovedProviderRemovalTarget(
                    uid = doctor.uid,
                    name = doctor.name.ifBlank { "this doctor" },
                    role = "DOCTOR"
                  )
                  removalReason = ""
                }
              )
            } else {
              ApprovedAshaList(
                ashas = approvedAshas,
                onOpenDetails = { asha ->
                  detailsTarget = ApprovedProviderDetails.Asha(asha)
                },
                onRemove = { asha ->
                  removalTarget = ApprovedProviderRemovalTarget(
                    uid = asha.uid,
                    name = asha.name.ifBlank { "this ASHA worker" },
                    role = "ASHA_WORKER"
                  )
                  removalReason = ""
                }
              )
            }
          }
        }
      }
    }

    detailsTarget?.let { target ->
      val name = when (target) {
        is ApprovedProviderDetails.Doctor -> target.profile.name.ifBlank { "Doctor" }
        is ApprovedProviderDetails.Asha -> target.profile.name.ifBlank { "ASHA worker" }
      }
      val roleLabel = when (target) {
        is ApprovedProviderDetails.Doctor -> "Approved Doctor"
        is ApprovedProviderDetails.Asha -> "Approved ASHA Worker"
      }
      val photoDocumentId = when (target) {
        is ApprovedProviderDetails.Doctor -> target.profile.photoDocumentId
        is ApprovedProviderDetails.Asha -> target.profile.photoDocumentId
      }
      val fallbackIcon = when (target) {
        is ApprovedProviderDetails.Doctor -> Icons.Default.MedicalServices
        is ApprovedProviderDetails.Asha -> Icons.Default.Badge
      }
      AlertDialog(
        onDismissRequest = { detailsTarget = null },
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            ApprovalProfilePhoto(
              photoDocumentId = photoDocumentId,
              fallbackIcon = fallbackIcon,
              size = 56.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = name,
                fontFamily = ModernDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = roleLabel,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        },
        text = {
          Column(
            modifier = Modifier
              .heightIn(max = 360.dp)
              .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            when (target) {
              is ApprovedProviderDetails.Doctor -> {
                val doctor = target.profile
                ProviderDetailRow("Email", doctor.email)
                ProviderDetailRow("Phone", doctor.phone)
                ProviderDetailRow("License", doctor.licenseNumber)
                ProviderDetailRow("Specialty", doctor.department)
                ProviderDetailRow("Facility", doctor.hospital)
                ProviderDetailRow("District", doctor.district.ifBlank { "Not assigned" })
                FilledTonalButton(
                  onClick = {
                    districtTarget = DoctorDistrictTarget(uid = doctor.uid, name = name)
                    selectedDistrict = ManipurDistrict.entries.firstOrNull {
                      it.displayName.equals(doctor.district, ignoreCase = true)
                    }?.displayName.orEmpty()
                    districtError = null
                    showDistrictMenu = false
                    detailsTarget = null
                  },
                  shape = RoundedCornerShape(10.dp),
                  modifier = Modifier.heightIn(min = 44.dp)
                ) {
                  Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = if (doctor.district.isBlank()) "Assign district" else "Change district",
                    fontSize = 12.sp
                  )
                }
                ProviderDetailRow("Experience", if (doctor.experienceYears > 0) "${doctor.experienceYears} years" else "")
                ProviderDetailRow("Status", doctor.verificationStatus)
                ProviderDetailRow("Applied", formatProviderTimestamp(doctor.createdAt))
                ProviderDetailRow("Approved by", doctor.reviewedBy)
                ProviderDetailRow("Approved on", formatProviderTimestamp(doctor.reviewedAt))
              }
              is ApprovedProviderDetails.Asha -> {
                val asha = target.profile
                ProviderDetailRow("Email", asha.email)
                ProviderDetailRow("Phone", asha.phone)
                ProviderDetailRow("District", asha.district)
                ProviderDetailRow("PIN code", asha.pinCode)
                ProviderDetailRow("Sub-centre", asha.subCentre)
                ProviderDetailRow("Assigned village", asha.assignedVillage)
                ProviderDetailRow("Status", asha.verificationStatus)
                ProviderDetailRow("Applied", formatProviderTimestamp(asha.createdAt))
                ProviderDetailRow("Approved by", asha.reviewedBy)
                ProviderDetailRow("Approved on", formatProviderTimestamp(asha.reviewedAt))
              }
            }
          }
        },
        confirmButton = {
          Button(onClick = { detailsTarget = null }) {
            Text("Done")
          }
        },
        dismissButton = {
          FilledTonalButton(
            onClick = {
              detailsTarget = null
              removalTarget = when (target) {
                is ApprovedProviderDetails.Doctor -> ApprovedProviderRemovalTarget(
                  uid = target.profile.uid,
                  name = name,
                  role = "DOCTOR"
                )
                is ApprovedProviderDetails.Asha -> ApprovedProviderRemovalTarget(
                  uid = target.profile.uid,
                  name = name,
                  role = "ASHA_WORKER"
                )
              }
              removalReason = ""
            },
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
              containerColor = LocalHealthColors.current.danger.copy(alpha = 0.1f),
              contentColor = LocalHealthColors.current.danger
            )
          ) {
            Icon(
              imageVector = Icons.Default.DeleteOutline,
              contentDescription = null,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Remove")
          }
        }
      )
    }

    districtTarget?.let { target ->
      AlertDialog(
        onDismissRequest = {
          if (!isAssigningDistrict) {
            districtTarget = null
            districtError = null
            showDistrictMenu = false
          }
        },
        title = {
          Text(
            text = "Assign district",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold
          )
        },
        text = {
          Column {
            Text(
              text = "Choose the district where ${target.name} practices. Patients use it to filter their care team.",
              fontSize = 13.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            Box {
              Surface(
                onClick = { showDistrictMenu = true },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text(
                    text = selectedDistrict.ifBlank { "Select a Manipur district" },
                    fontSize = 14.sp,
                    color = if (selectedDistrict.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                  )
                  Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Choose district",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              }
              DropdownMenu(
                expanded = showDistrictMenu,
                onDismissRequest = { showDistrictMenu = false }
              ) {
                ManipurDistrict.entries.forEach { district ->
                  DropdownMenuItem(
                    text = { Text(district.displayName) },
                    onClick = {
                      selectedDistrict = district.displayName
                      districtError = null
                      showDistrictMenu = false
                    }
                  )
                }
              }
            }
            districtError?.let { error ->
              Spacer(modifier = Modifier.height(8.dp))
              Text(text = error, fontSize = 12.sp, color = LocalHealthColors.current.danger)
            }
          }
        },
        confirmButton = {
          Button(
            onClick = {
              isAssigningDistrict = true
              districtError = null
              scope.launch {
                val result = repository.assignDoctorDistrict(target.uid, selectedDistrict)
                isAssigningDistrict = false
                result.fold(
                  onSuccess = {
                    Toast.makeText(context, "District assigned to ${target.name}.", Toast.LENGTH_LONG).show()
                    districtTarget = null
                    selectedDistrict = ""
                    showDistrictMenu = false
                  },
                  onFailure = { error ->
                    districtError = error.localizedMessage ?: "Could not assign the district. Try again."
                  }
                )
              }
            },
            enabled = selectedDistrict.isNotBlank() && !isAssigningDistrict,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.heightIn(min = 48.dp)
          ) {
            if (isAssigningDistrict) {
              CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary
              )
            } else {
              Text("Assign")
            }
          }
        },
        dismissButton = {
          TextButton(
            onClick = {
              districtTarget = null
              districtError = null
              showDistrictMenu = false
            },
            enabled = !isAssigningDistrict
          ) {
            Text("Cancel")
          }
        }
      )
    }

    removalTarget?.let { target ->
      AlertDialog(
        onDismissRequest = {
          if (!isRemoving) {
            removalTarget = null
            removalReason = ""
          }
        },
<<<<<<< HEAD
        properties = DialogProperties(decorFitsSystemWindows = false),
=======
>>>>>>> origin/main
        title = {
          Text(
            text = "Remove ${target.name}?",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold
          )
        },
        text = {
<<<<<<< HEAD
          Column(
            modifier = Modifier
              .imePadding()
              .heightIn(max = 440.dp)
              .verticalScroll(rememberScrollState())
          ) {
=======
          Column {
>>>>>>> origin/main
            Text(
              text = "Their app access will end immediately, their public directory entry will be removed, and they must submit a new registration before using the app again.",
              fontSize = 13.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
              shape = RoundedCornerShape(16.dp),
              value = removalReason,
              onValueChange = { value ->
                if (value.length <= 300) removalReason = value
              },
              label = { Text("Reason (optional)") },
              minLines = 2,
              maxLines = 4,
              modifier = Modifier.fillMaxWidth()
            )
          }
        },
        confirmButton = {
          Button(
            onClick = {
              isRemoving = true
              scope.launch {
                val result = if (target.role == "DOCTOR") {
                  repository.removeApprovedDoctorAccess(target.uid, removalReason)
                } else {
                  repository.removeApprovedAshaAccess(target.uid, removalReason)
                }
                isRemoving = false
                result.fold(
                  onSuccess = {
                    Toast.makeText(context, "${target.name} was removed. App access is revoked.", Toast.LENGTH_LONG).show()
                    removalTarget = null
                    removalReason = ""
                  },
                  onFailure = { error ->
                    Toast.makeText(
                      context,
                      error.localizedMessage ?: "Could not remove access. Try again.",
                      Toast.LENGTH_LONG
                    ).show()
                  }
                )
              }
            },
            enabled = !isRemoving,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.heightIn(min = 48.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = LocalHealthColors.current.danger,
              contentColor = LocalHealthColors.current.onDanger
            )
          ) {
            if (isRemoving) {
              CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = LocalHealthColors.current.onDanger
              )
            } else {
              Text("Remove")
            }
          }
        },
        dismissButton = {
          TextButton(
            onClick = {
              removalTarget = null
              removalReason = ""
            },
            enabled = !isRemoving
          ) {
            Text("Cancel")
          }
        }
      )
    }
  }
}

@Composable
private fun ApprovedDoctorList(
  doctors: List<DoctorProfile>,
  onOpenDetails: (DoctorProfile) -> Unit,
  onRemove: (DoctorProfile) -> Unit
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    item {
      Text(
        text = "APPROVED DOCTORS (${doctors.size})",
        fontFamily = ModernDisplayFontFamily,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
      )
    }
    if (doctors.isEmpty()) {
      item {
        ApprovedProvidersEmptyState(
          title = "No approved doctors",
          subtitle = "Approved doctors will appear here when they are ready to manage."
        )
      }
    } else {
      items(doctors, key = { it.uid.ifBlank { it.email } }) { doctor ->
        ApprovedProviderCard(
          photoDocumentId = doctor.photoDocumentId,
          fallbackIcon = Icons.Default.MedicalServices,
          name = doctor.name.ifBlank { "Doctor" },
          primary = doctor.department.ifBlank { "Clinical specialty not recorded" },
          secondary = doctor.hospital.ifBlank { "Facility not recorded" },
          onOpenDetails = { onOpenDetails(doctor) },
          onRemove = { onRemove(doctor) }
        )
      }
    }
  }
}

@Composable
private fun ApprovedAshaList(
  ashas: List<AshaProfile>,
  onOpenDetails: (AshaProfile) -> Unit,
  onRemove: (AshaProfile) -> Unit
) {
  LazyColumn(
    modifier = Modifier.fillMaxSize(),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    item {
      Text(
        text = "APPROVED ASHA WORKERS (${ashas.size})",
        fontFamily = ModernDisplayFontFamily,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
      )
    }
    if (ashas.isEmpty()) {
      item {
        ApprovedProvidersEmptyState(
          title = "No approved ASHA workers",
          subtitle = "Approved ASHA workers will appear here with their assigned village."
        )
      }
    } else {
      items(ashas, key = { it.uid.ifBlank { it.email } }) { asha ->
        ApprovedProviderCard(
          photoDocumentId = asha.photoDocumentId,
          fallbackIcon = Icons.Default.Badge,
          name = asha.name.ifBlank { "ASHA worker" },
          primary = asha.assignedVillage.ifBlank { "Village not assigned" },
          secondary = asha.district.ifBlank { "District not recorded" },
          onOpenDetails = { onOpenDetails(asha) },
          onRemove = { onRemove(asha) }
        )
      }
    }
  }
}

@Composable
private fun ApprovedProviderCard(
  photoDocumentId: String,
  fallbackIcon: ImageVector,
  name: String,
  primary: String,
  secondary: String,
  onOpenDetails: () -> Unit,
  onRemove: () -> Unit
) {
  Card(
    onClick = onOpenDetails,
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    modifier = Modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      ApprovalProfilePhoto(
        photoDocumentId = photoDocumentId,
        fallbackIcon = fallbackIcon,
        size = 48.dp
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = name,
          fontFamily = ModernDisplayFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 14.sp,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = primary,
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = secondary,
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = "APPROVED",
          fontFamily = ModernDisplayFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 9.5.sp,
          color = LocalHealthColors.current.success
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
      FilledTonalButton(
        onClick = onRemove,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.heightIn(min = 48.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
          containerColor = LocalHealthColors.current.danger.copy(alpha = 0.1f),
          contentColor = LocalHealthColors.current.danger
        )
      ) {
        Icon(
          imageVector = Icons.Default.DeleteOutline,
          contentDescription = null,
          modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text("Remove", fontSize = 12.sp)
      }
    }
  }
}

@Composable
private fun ProviderDetailRow(label: String, value: String) {
  if (value.isBlank()) return
  Row(modifier = Modifier.fillMaxWidth()) {
    Text(
      text = label,
      fontSize = 12.sp,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.weight(0.4f)
    )
    Text(
      text = value,
      fontSize = 12.sp,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.weight(0.6f)
    )
  }
}

private fun formatProviderTimestamp(timestamp: Long): String {
  if (timestamp <= 0L) return ""
  return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(timestamp))
}

@Composable
private fun ApprovedProvidersEmptyState(title: String, subtitle: String) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.size(48.dp)
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Default.Person,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
          )
        }
      }
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = title,
        fontFamily = ModernDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = MaterialTheme.colorScheme.onSurface
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = subtitle,
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center
      )
    }
  }
}

@Composable
private fun ApprovedProvidersErrorState(message: String, onRetry: () -> Unit) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.errorContainer,
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
      Text(
        text = "Could not load approved providers",
        fontFamily = ModernDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        color = MaterialTheme.colorScheme.onErrorContainer
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = message,
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.onErrorContainer
      )
      Spacer(modifier = Modifier.height(12.dp))
      Button(onClick = onRetry, shape = RoundedCornerShape(10.dp)) {
        Text("Retry")
      }
    }
  }
}
