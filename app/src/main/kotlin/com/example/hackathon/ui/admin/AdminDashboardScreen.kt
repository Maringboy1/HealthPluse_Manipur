package com.example.hackathon.ui.admin

import android.graphics.BitmapFactory
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons

import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone



import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.hackathon.data.HealthDataManager
import com.example.hackathon.data.firebase.FirebaseHealthRepository
import com.example.hackathon.data.alerts.CommunityAlertsManager
import com.example.hackathon.data.model.AshaProfile
import com.example.hackathon.data.model.CommunityAlert
import com.example.hackathon.data.model.DoctorProfile
import com.google.firebase.firestore.FirebaseFirestore

import com.example.hackathon.ui.animation.scrollReveal
import com.example.hackathon.ui.theme.AppRadius
import com.example.hackathon.ui.shared.ModernScreenHeader
import com.example.hackathon.ui.shared.NoticeDateField
import com.example.hackathon.ui.shared.NoticeExpiryField
import com.example.hackathon.ui.shared.NoticeTimeField
import com.example.hackathon.ui.shared.RoleBottomBar
import com.example.hackathon.ui.shared.RoleBottomNavItem
import com.example.hackathon.ui.theme.LocalHealthColors
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
  adminName: String = "District SDO / Chief Medical Officer",
  onOpenApprovedProviders: () -> Unit = {},
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val repository = remember { FirebaseHealthRepository() }
  val animationsEnabled = remember(context) {
    Settings.Global.getFloat(context.contentResolver, Settings.Global.TRANSITION_ANIMATION_SCALE, 1f) > 0f &&
      Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
  }
  val tabTransitionDurationMillis = if (animationsEnabled) 180 else 0
  val pendingDoctors by HealthDataManager.pendingDoctors.collectAsState()
  val pendingAshas by HealthDataManager.pendingAshas.collectAsState()
  var approvedAshasMissingVillage by remember { mutableStateOf<List<AshaProfile>>(emptyList()) }

  DisposableEffect(Unit) {
    val doctorListener = repository.observePendingDoctors(
      onUpdate = HealthDataManager::replacePendingDoctors,
      onError = { error ->
        Toast.makeText(context, "Could not load pending doctor registrations: ${error.localizedMessage}", Toast.LENGTH_LONG).show()
      }
    )
    val ashaListener = repository.observePendingAshas(
      onUpdate = HealthDataManager::replacePendingAshas,
      onError = { error ->
        Toast.makeText(context, "Could not load pending ASHA registrations: ${error.localizedMessage}", Toast.LENGTH_LONG).show()
      }
    )
    val unassignedAshaListener = repository.observeApprovedAshasMissingVillage(
      onUpdate = { approvedAshasMissingVillage = it },
      onError = { error ->
        Toast.makeText(context, "Could not load ASHA village assignments: ${error.localizedMessage}", Toast.LENGTH_LONG).show()
      }
    )
    onDispose {
      doctorListener?.remove()
      ashaListener?.remove()
      unassignedAshaListener?.remove()
    }
  }

  // 0: Doctors Tab, 1: ASHA Workers Tab
  var selectedTab by remember { mutableIntStateOf(0) }

  // Modal inspection states
  var selectedDoctorForReview by remember { mutableStateOf<DoctorProfile?>(null) }
  var selectedAshaForReview by remember { mutableStateOf<AshaProfile?>(null) }
  var assignedVillageInput by remember { mutableStateOf("") }

  // Rejection Dialog states
  var showRejectDialog by remember { mutableStateOf(false) }
  var rejectionTargetType by remember { mutableStateOf("DOCTOR") }
  var rejectionTargetId by remember { mutableStateOf("") }
  var rejectionReasonInput by remember { mutableStateOf("") }

  // Email queue confirmation shown after the approval write succeeds
  var approvedNoticeTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

  val communityAlerts by CommunityAlertsManager.alerts.collectAsState()
  val activeCommunityAlerts = remember(communityAlerts) { CommunityAlertsManager.activeAlerts() }
  var showNoticeComposer by remember { mutableStateOf(false) }
  var noticePublishing by remember { mutableStateOf(false) }
  var noticePendingDelete by remember { mutableStateOf<CommunityAlert?>(null) }
  var noticeTitleInput by remember { mutableStateOf("") }
  var noticeMessageInput by remember { mutableStateOf("") }
  var noticeDistrictInput by remember { mutableStateOf("Imphal West") }
  var noticeVillageInput by remember { mutableStateOf("") }
  var noticePlaceInput by remember { mutableStateOf("") }
  var noticeEventDateInput by remember { mutableStateOf("") }
  var noticeEventTimeInput by remember { mutableStateOf("") }
  var noticeServiceInput by remember { mutableStateOf("") }
  var noticeEndDateInput by remember { mutableStateOf("") }

  LaunchedEffect(showNoticeComposer) {
    if (showNoticeComposer && noticeEventDateInput.isBlank() && noticeEndDateInput.isBlank()) {
      val now = Calendar.getInstance()
      val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
      noticeEventDateInput = dateFormat.format(now.time)
      now.add(Calendar.DAY_OF_YEAR, 7)
      noticeEndDateInput = dateFormat.format(now.time)
    }
  }

  // Counts for pending badge
  val pendingDoctorsCount = pendingDoctors.count { it.verificationStatus == "PENDING_APPROVAL" }
  val pendingAshasCount = pendingAshas.count { it.verificationStatus == "PENDING_APPROVAL" }


  fun approveDoctorRegistration(doctor: DoctorProfile) {
    if (doctor.uid.isBlank()) {
      Toast.makeText(context, "This registration has no Firebase user ID.", Toast.LENGTH_LONG).show()
      return
    }
    scope.launch {
      repository.updateDoctorVerificationStatus(
        doctor.uid,
        "APPROVED",
        adminName
      ).fold(
        onSuccess = {
          approvedNoticeTarget = doctor.email to doctor.name
          selectedDoctorForReview = null
          Toast.makeText(context, "Doctor account approved. Automatic email notification is queued when backend email is configured.", Toast.LENGTH_LONG).show()
        },
        onFailure = { error ->
          Toast.makeText(context, error.localizedMessage ?: "Could not approve this account.", Toast.LENGTH_LONG).show()
        }
      )
    }
  }

  fun approveAshaRegistration(asha: AshaProfile) {
    if (asha.uid.isBlank()) {
      Toast.makeText(context, "This registration has no Firebase user ID.", Toast.LENGTH_LONG).show()
      return
    }
    val assignedVillage = assignedVillageInput.trim()
    if (assignedVillage.isBlank()) {
      Toast.makeText(context, "Assign a village or ward before approving this ASHA account.", Toast.LENGTH_LONG).show()
      return
    }
    scope.launch {
      repository.updateAshaVerificationStatus(
        asha.uid,
        "APPROVED",
        adminName,
        assignedVillage = assignedVillage
      ).fold(
        onSuccess = {
          approvedNoticeTarget = asha.email to asha.name
          selectedAshaForReview = null
          Toast.makeText(context, "ASHA approved and assigned to $assignedVillage.", Toast.LENGTH_LONG).show()
        },
        onFailure = { error ->
          Toast.makeText(context, error.localizedMessage ?: "Could not approve this account.", Toast.LENGTH_LONG).show()
        }
      )
    }
  }

  fun saveAshaVillageAssignment(asha: AshaProfile) {
    val assignedVillage = assignedVillageInput.trim()
    if (assignedVillage.isBlank()) {
      Toast.makeText(context, "Enter the ASHA worker's assigned village or ward.", Toast.LENGTH_LONG).show()
      return
    }
    scope.launch {
      repository.updateAshaVerificationStatus(
        asha.uid,
        "APPROVED",
        adminName,
        assignedVillage = assignedVillage
      ).fold(
        onSuccess = {
          selectedAshaForReview = null
          Toast.makeText(context, "Village assignment saved. SOS alerts can now route to this ASHA.", Toast.LENGTH_LONG).show()
        },
        onFailure = { error ->
          Toast.makeText(context, error.localizedMessage ?: "Could not save the village assignment.", Toast.LENGTH_LONG).show()
        }
      )
    }
  }

  fun rejectRegistration() {
    if (rejectionTargetId.isBlank()) {
      Toast.makeText(context, "This registration has no Firebase user ID.", Toast.LENGTH_LONG).show()
      return
    }
    val reason = rejectionReasonInput.ifBlank { "Credentials could not be verified by District SDO" }
    scope.launch {
      val result = if (rejectionTargetType == "DOCTOR") {
        repository.updateDoctorVerificationStatus(rejectionTargetId, "REJECTED", adminName, reason)
      } else {
        repository.updateAshaVerificationStatus(rejectionTargetId, "REJECTED", adminName, reason)
      }
      result.fold(
        onSuccess = {
          showRejectDialog = false
          Toast.makeText(context, "Registration rejected.", Toast.LENGTH_SHORT).show()
        },
        onFailure = { error ->
          Toast.makeText(context, error.localizedMessage ?: "Could not reject this account.", Toast.LENGTH_LONG).show()
        }
      )
    }
  }

  fun clearNoticeForm() {
    noticeTitleInput = ""
    noticeMessageInput = ""
    noticeVillageInput = ""
    noticePlaceInput = ""
    noticeEventDateInput = ""
    noticeEventTimeInput = ""
    noticeServiceInput = ""
    noticeEndDateInput = ""
  }

  fun publishAdminNotice() {
    val endMillis = CommunityAlertsManager.parseEndDateMillis(noticeEndDateInput)
    val adminUid = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
    when {
      noticeTitleInput.isBlank() -> {
        Toast.makeText(context, "Enter a notice title.", Toast.LENGTH_SHORT).show()
      }
      noticeMessageInput.isBlank() -> {
        Toast.makeText(context, "Enter the notice text.", Toast.LENGTH_SHORT).show()
      }
      noticeDistrictInput.isBlank() || noticeVillageInput.isBlank() || noticePlaceInput.isBlank() -> {
        Toast.makeText(context, "Add district, village/ward and place.", Toast.LENGTH_SHORT).show()
      }
      noticeEventDateInput.isBlank() || noticeEventTimeInput.isBlank() -> {
        Toast.makeText(context, "Add the event date and time.", Toast.LENGTH_SHORT).show()
      }
      endMillis == null || endMillis <= System.currentTimeMillis() -> {
        Toast.makeText(context, "Choose an end date that is today or later.", Toast.LENGTH_SHORT).show()
      }
      adminUid.isNullOrBlank() -> {
        Toast.makeText(context, "Sign in as an administrator before publishing.", Toast.LENGTH_LONG).show()
      }
      else -> {
        noticePublishing = true
        scope.launch {
          val alert = CommunityAlertsManager.createAlert(
            type = com.example.hackathon.data.model.AlertType.GENERAL_NOTICE,
            title = noticeTitleInput.trim(),
            messageText = noticeMessageInput.trim(),
            district = noticeDistrictInput.trim(),
            villageOrWard = noticeVillageInput.trim(),
            place = noticePlaceInput.trim(),
            eventDate = noticeEventDateInput.trim(),
            eventTime = noticeEventTimeInput.trim(),
            service = noticeServiceInput.ifBlank { "District health notice" },
            ashaId = adminUid,
            ashaName = adminName,
            validUntil = endMillis,
            createdByUid = adminUid,
            createdByRole = "ADMIN",
            createdByAdminId = adminUid,
            publishImmediately = false
          )
          repository.createAdminCommunityNotice(alert).fold(
            onSuccess = { saved ->
              CommunityAlertsManager.markRemoteSynced(saved.id)
              showNoticeComposer = false
              clearNoticeForm()
              Toast.makeText(
                context,
                "Notice ${saved.id} published to all signed-in devices until ${CommunityAlertsManager.formatEndDate(endMillis)}.",
                Toast.LENGTH_LONG
              ).show()
            },
            onFailure = { error ->
              CommunityAlertsManager.markPublishFailed(alert.id)
              Toast.makeText(
                context,
                "Notice ${alert.id} is saved on this device and will retry when the connection is available. ${error.localizedMessage ?: ""}".trim(),
                Toast.LENGTH_LONG
              ).show()
            }
          )
          noticePublishing = false
        }
      }
    }
  }

  fun deleteAdminNotice(alert: CommunityAlert) {
    scope.launch {
      repository.deleteCommunityNotice(alert.id).fold(
        onSuccess = {
          CommunityAlertsManager.deleteAlert(alert.id)
          noticePendingDelete = null
          Toast.makeText(context, "Notice ${alert.id} removed from all devices.", Toast.LENGTH_SHORT).show()
        },
        onFailure = { error ->
          Toast.makeText(context, error.localizedMessage ?: "Could not delete this notice.", Toast.LENGTH_LONG).show()
        }
      )
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(bottom = 64.dp) // Room for the docked bottom bar
    ) {
      ModernScreenHeader(
        title = "Authority Approvals",
        onBack = onBack,
        leadingIcon = Icons.Default.VerifiedUser,
        actions = {
          IconButton(
            onClick = onOpenApprovedProviders,
            modifier = Modifier.size(48.dp)
          ) {
            Icon(
              imageVector = Icons.Default.Person,
              contentDescription = "Approved providers",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(22.dp)
            )
          }
        }
      )

      Crossfade(
        targetState = selectedTab,
        modifier = Modifier.weight(1f),
        animationSpec = tween(
          durationMillis = tabTransitionDurationMillis,
          easing = FastOutSlowInEasing
        ),
        label = "admin_approval_tab_content"
      ) { tab ->
        if (tab == 0) {
          if (pendingDoctors.isEmpty()) {
            EmptyPendingState(
              title = "No Pending Doctor Submissions",
              subtitle = "All incoming clinical applications have been verified and processed."
            )
          } else {
            LazyColumn(
              modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              item {
                Row(
                  modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = "INCOMING PHYSICIAN REGISTRATIONS (${pendingDoctors.size})",
                    modifier = Modifier.weight(1f),
                    fontFamily = ModernDisplayFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                  )
                  Text(
                    text = "Tap to Inspect & Verify",
                    fontSize = 11.sp,
                    maxLines = 1,
                    color = MaterialTheme.colorScheme.primary
                  )
                }
              }

              items(pendingDoctors, key = { it.uid.ifBlank { it.email } }) { doc ->
                DoctorApprovalCard(
                  doctor = doc,
                  onClick = { selectedDoctorForReview = doc },
                  onApprove = { approveDoctorRegistration(doc) },
                  onReject = {
                    rejectionTargetType = "DOCTOR"
                    rejectionTargetId = doc.uid
                    rejectionReasonInput = ""
                    showRejectDialog = true
                  }
                )
              }
            }
          }
        } else if (tab == 1) {
          if (pendingAshas.isEmpty() && approvedAshasMissingVillage.isEmpty()) {
            EmptyPendingState(
              title = "No ASHA Assignments Need Review",
              subtitle = "Pending registrations and village assignments are up to date."
            )
          } else {
            LazyColumn(
              modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              if (approvedAshasMissingVillage.isNotEmpty()) {
                item {
                  Text(
                    text = "APPROVED ASHAs NEED A VILLAGE (${approvedAshasMissingVillage.size})",
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                    fontFamily = ModernDisplayFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = LocalHealthColors.current.warning,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                  )
                }
                items(approvedAshasMissingVillage, key = { "unassigned-${it.uid.ifBlank { it.email }}" }) { asha ->
                  Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                  ) {
                    Row(
                      modifier = Modifier.fillMaxWidth().padding(16.dp),
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Icon(Icons.Default.LocationOn, contentDescription = null, tint = LocalHealthColors.current.warning)
                      Column(modifier = Modifier.weight(1f).padding(horizontal = 10.dp)) {
                        Text(asha.name.ifBlank { "ASHA worker" }, fontWeight = FontWeight.SemiBold)
                        Text(
                          text = "${asha.district.ifBlank { "District not recorded" }} · village not assigned",
                          style = MaterialTheme.typography.bodySmall,
                          color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                      }
                      OutlinedButton(
                        onClick = {
                          selectedAshaForReview = asha
                          assignedVillageInput = asha.assignedVillage
                        }
                      ) {
                        Text("Assign")
                      }
                    }
                  }
                }
              }

              if (pendingAshas.isNotEmpty()) {
                item {
                  Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Text(
                      text = "INCOMING ASHA SECTOR REGISTRATIONS (${pendingAshas.size})",
                      modifier = Modifier.weight(1f),
                      fontFamily = ModernDisplayFontFamily,
                      fontSize = 11.5.sp,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis
                    )
                    Text(
                      text = "Tap to Inspect & Verify",
                      fontSize = 11.sp,
                      maxLines = 1,
                      color = MaterialTheme.colorScheme.primary
                    )
                  }
                }
                items(pendingAshas, key = { it.uid.ifBlank { it.email } }) { asha ->
                  AshaApprovalCard(
                    asha = asha,
                    onClick = {
                      selectedAshaForReview = asha
                      assignedVillageInput = asha.assignedVillage
                    },
                    onReview = {
                      selectedAshaForReview = asha
                      assignedVillageInput = asha.assignedVillage
                    },
                    onReject = {
                      rejectionTargetType = "ASHA"
                      rejectionTargetId = asha.uid
                      rejectionReasonInput = ""
                      showRejectDialog = true
                    }
                  )
                }
              }
            }
          }
        } else {
          LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            item {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "COMMUNITY NOTICES (${activeCommunityAlerts.size})",
                    fontFamily = ModernDisplayFontFamily,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                  Text(
                    text = "Published notices reach every signed-in patient, ASHA and doctor.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                  onClick = { showNoticeComposer = true },
                  shape = RoundedCornerShape(14.dp),
                  modifier = Modifier.heightIn(min = 48.dp)
                ) {
                  Icon(Icons.Default.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Post notice")
                }
              }
            }

            if (activeCommunityAlerts.isEmpty()) {
              item {
                EmptyPendingState(
                  title = "No Active Notices",
                  subtitle = "Post a district notice with its location, date and time."
                )
              }
            }

            items(activeCommunityAlerts, key = { it.id }) { alert ->
              Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
              ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = alert.title,
                      fontFamily = ModernDisplayFontFamily,
                      fontWeight = FontWeight.Bold,
                      fontSize = 14.sp,
                      modifier = Modifier.weight(1f)
                    )
                    Text(alert.id, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                  Text(alert.messageText, fontSize = 12.5.sp)
                  Text(
                    text = "${alert.district} · ${alert.villageOrWard} · ${alert.place}",
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                  Text(
                    text = "${alert.eventDate} at ${alert.eventTime} · ${alert.service}",
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                  Text(
                    text = "Visible until ${CommunityAlertsManager.formatEndDate(alert.validUntil)}",
                    fontSize = 11.sp,
                    color = LocalHealthColors.current.warning
                  )
                  OutlinedButton(
                    onClick = { noticePendingDelete = alert },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = LocalHealthColors.current.danger),
                    border = BorderStroke(1.dp, LocalHealthColors.current.danger),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.heightIn(min = 44.dp)
                  ) {
                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Delete everywhere")
                  }
                }
              }
            }
          }
        }
      }
    }

    // =========================================================================
    // DOCKED FULL-WIDTH BOTTOM BAR (Doctor & ASHA approvals + Community Notices)
    // =========================================================================
    RoleBottomBar(
      items = listOf(
        RoleBottomNavItem(
          label = "Doctors",
          contentDescription = "Doctors",
          icon = Icons.Default.MedicalServices,
          badgeCount = pendingDoctorsCount
        ),
        RoleBottomNavItem(
          label = "ASHA",
          contentDescription = "ASHA workers",
          icon = Icons.Default.Badge,
          badgeCount = pendingAshasCount
        ),
        RoleBottomNavItem(
          label = "Notices",
          contentDescription = "Notices",
          icon = Icons.Default.Notifications,
          badgeCount = activeCommunityAlerts.size
        )
      ),
      selectedIndex = selectedTab,
      onSelect = { tab -> selectedTab = tab },
      selectedColor = MaterialTheme.colorScheme.primary,
      indicatorColor = MaterialTheme.colorScheme.primaryContainer,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
    )

    // =========================================================================
    // MODAL DOSSIER INSPECTION: DOCTOR
    // =========================================================================
    selectedDoctorForReview?.let { doc ->
      AlertDialog(
        onDismissRequest = { selectedDoctorForReview = null },
        modifier = Modifier
          .fillMaxWidth(0.94f)
          .heightIn(max = 720.dp),
        shape = RoundedCornerShape(AppRadius.section),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            ApprovalProfilePhoto(
              photoDocumentId = doc.photoDocumentId,
              fallbackIcon = Icons.Default.MedicalServices,
              size = 64.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = "Clinical Credential Dossier",
                fontFamily = ModernDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
              )
              Text(
                text = "Review license and clinical specialty",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        },
        text = {
          Column(
            modifier = Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            DossierDetailRow(
              "Profile Photo",
              when {
                doc.photoDocumentId.isNotBlank() -> "Uploaded for review"
                doc.photoStoragePath.isNotBlank() -> "Legacy photo unavailable on this free plan"
                else -> "Not uploaded"
              }
            )
            DossierDetailRow("Full Name", doc.name)
            if (doc.phone.isNotBlank()) DossierDetailRow("Phone Number", doc.phone)
            DossierDetailRow("Medical License / NMC", doc.licenseNumber)
            DossierDetailRow("Clinical Specialty", doc.department)
            DossierDetailRow("Email Address", doc.email)
            DossierDetailRow("Current Status", doc.verificationStatus)
            DossierDetailRow(
              "Applied At",
              SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(doc.createdAt))
            )

            Spacer(modifier = Modifier.height(4.dp))
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier.padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(Icons.Default.VerifiedUser, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Approval activates Doctor Portal access. After backend email setup, the system automatically sends an approval email to ${doc.email}.",
                  fontSize = 12.sp,
                  lineHeight = 16.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }
            }
          }
        },
        confirmButton = {
          Button(
            onClick = {
              approveDoctorRegistration(doc)
            },
            colors = ButtonDefaults.buttonColors(
              containerColor = LocalHealthColors.current.success,
              contentColor = LocalHealthColors.current.onSuccess
            ),
            shape = RoundedCornerShape(AppRadius.control),
            modifier = Modifier.heightIn(min = 48.dp)
          ) {
            Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text("Approve Doctor", fontWeight = FontWeight.Bold, fontSize = 13.sp)
          }
        },
        dismissButton = {
          OutlinedButton(
            onClick = {
              rejectionTargetType = "DOCTOR"
              rejectionTargetId = doc.uid
              rejectionReasonInput = ""
              selectedDoctorForReview = null
              showRejectDialog = true
            },
            colors = ButtonDefaults.outlinedButtonColors(
              containerColor = LocalHealthColors.current.dangerContainer.copy(alpha = 0.3f),
              contentColor = LocalHealthColors.current.danger
            ),
            border = BorderStroke(0.75.dp, LocalHealthColors.current.danger.copy(alpha = 0.45f)),
            shape = RoundedCornerShape(AppRadius.control),
            modifier = Modifier.heightIn(min = 48.dp)
          ) {
            Icon(Icons.Default.Close, null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text("Reject", fontWeight = FontWeight.Bold, fontSize = 13.sp)
          }
        }
      )
    }

    // =========================================================================
    // MODAL DOSSIER INSPECTION: ASHA WORKER
    // =========================================================================
    selectedAshaForReview?.let { asha ->
      AlertDialog(
        onDismissRequest = { selectedAshaForReview = null },
        modifier = Modifier
          .fillMaxWidth(0.94f)
          .heightIn(max = 720.dp),
        shape = RoundedCornerShape(AppRadius.section),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            ApprovalProfilePhoto(
              photoDocumentId = asha.photoDocumentId,
              fallbackIcon = Icons.Default.Badge,
              size = 64.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = if (asha.verificationStatus == "APPROVED") "Assign ASHA Village" else "ASHA Sector Dossier",
                fontFamily = ModernDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
              )
              Text(
                text = if (asha.verificationStatus == "APPROVED") {
                  "Add the missing village for SOS routing"
                } else {
                  "Review village sector and jurisdiction"
                },
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        },
        text = {
          Column(
            modifier = Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            DossierDetailRow(
              "Profile Photo",
              when {
                asha.photoDocumentId.isNotBlank() -> "Uploaded for review"
                asha.photoStoragePath.isNotBlank() -> "Legacy photo unavailable on this free plan"
                else -> "Not uploaded"
              }
            )
            DossierDetailRow("Legal Full Name", asha.name)
            DossierDetailRow("Email Address", asha.email)
            DossierDetailRow("Phone Number", asha.phone)
            DossierDetailRow("District", asha.district)
            OutlinedTextField(
              shape = RoundedCornerShape(16.dp),
              value = assignedVillageInput,
              onValueChange = { assignedVillageInput = it.take(200) },
              modifier = Modifier.fillMaxWidth(),
              label = { Text("Assigned village or ward") },
              supportingText = { Text("Must match the village in patients' saved profiles for SOS routing.") },
              singleLine = true
            )
            DossierDetailRow("Current Status", asha.verificationStatus)
            DossierDetailRow(
              "Applied At",
              SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(asha.createdAt))
            )

            Spacer(modifier = Modifier.height(4.dp))
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier.padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Icon(Icons.Default.VerifiedUser, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = if (asha.verificationStatus == "APPROVED") {
                    "This account is already approved. Saving updates the village used to route SOS alerts."
                  } else {
                    "Approval activates ASHA Portal access. After backend email setup, the system automatically sends an approval email to ${asha.email}."
                  },
                  fontSize = 12.sp,
                  lineHeight = 16.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }
            }
          }
        },
        confirmButton = {
          Button(
            onClick = {
              if (asha.verificationStatus == "APPROVED") {
                saveAshaVillageAssignment(asha)
              } else {
                approveAshaRegistration(asha)
              }
            },
            enabled = assignedVillageInput.isNotBlank(),
            colors = ButtonDefaults.buttonColors(
              containerColor = LocalHealthColors.current.success,
              contentColor = LocalHealthColors.current.onSuccess
            ),
            shape = RoundedCornerShape(AppRadius.control),
            modifier = Modifier.heightIn(min = 48.dp)
          ) {
            Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              if (asha.verificationStatus == "APPROVED") "Save assignment" else "Approve ASHA",
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp
            )
          }
        },
        dismissButton = {
          if (asha.verificationStatus == "APPROVED") {
            TextButton(onClick = { selectedAshaForReview = null }) {
              Text("Close")
            }
          } else {
            OutlinedButton(
              onClick = {
                rejectionTargetType = "ASHA"
                rejectionTargetId = asha.uid
                rejectionReasonInput = ""
                selectedAshaForReview = null
                showRejectDialog = true
              },
              colors = ButtonDefaults.outlinedButtonColors(
                containerColor = LocalHealthColors.current.dangerContainer.copy(alpha = 0.3f),
                contentColor = LocalHealthColors.current.danger
              ),
              border = BorderStroke(0.75.dp, LocalHealthColors.current.danger.copy(alpha = 0.45f)),
              shape = RoundedCornerShape(AppRadius.control),
              modifier = Modifier.heightIn(min = 48.dp)
            ) {
              Icon(Icons.Default.Close, null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(5.dp))
              Text("Reject", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
          }
        }
      )
    }

    // =========================================================================
    // REJECTION REASON DIALOG
    // =========================================================================
    if (showRejectDialog) {
      AlertDialog(
        onDismissRequest = { showRejectDialog = false },
        modifier = Modifier
          .fillMaxWidth(0.94f),
        shape = RoundedCornerShape(AppRadius.section),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        title = {
          Text(
            text = "Specify Rejection Reason",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
          )
        },
        text = {
          Column {
            Text(
              text = "Provide the administrative basis for rejection. This note will be recorded in the audit log and communicated to the applicant.",
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
              value = rejectionReasonInput,
              onValueChange = { rejectionReasonInput = it },
              placeholder = { Text("e.g. License not found on NMC registry, or incorrect sector assignment") },
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(AppRadius.control)
            )
          }
        },
        confirmButton = {
          Button(
            onClick = {
              rejectRegistration()
            },
            colors = ButtonDefaults.buttonColors(
              containerColor = LocalHealthColors.current.danger,
              contentColor = LocalHealthColors.current.onDanger
            ),
            shape = RoundedCornerShape(AppRadius.control),
            modifier = Modifier.heightIn(min = 44.dp)
          ) {
            Text("Confirm Rejection", fontWeight = FontWeight.Bold)
          }
        },
        dismissButton = {
          OutlinedButton(
            onClick = { showRejectDialog = false },
            shape = RoundedCornerShape(AppRadius.control),
            border = BorderStroke(
              0.75.dp,
              MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            ),
            modifier = Modifier.heightIn(min = 44.dp)
          ) {
            Text("Cancel")
          }
        }
      )
    }

    // =========================================================================
    // APPROVAL EMAIL DISPATCH CONFIRMATION DIALOG
    // =========================================================================
    approvedNoticeTarget?.let { (email, name) ->
      AlertDialog(
        onDismissRequest = { approvedNoticeTarget = null },
        shape = RoundedCornerShape(AppRadius.section),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        icon = {
          Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = LocalHealthColors.current.success, modifier = Modifier.size(36.dp))
        },
        title = {
          Text(
            text = "Account Approved",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            textAlign = TextAlign.Center
          )
        },
        text = {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = "$name has been activated. Once the backend and email sender are configured, an automatic email will be queued for:",
              fontSize = 12.5.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(
                text = email,
                fontFamily = ModernDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 8.dp)
              )
            }
          }
        },
        confirmButton = {
          Button(
            onClick = { approvedNoticeTarget = null },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(AppRadius.control),
            modifier = Modifier.heightIn(min = 44.dp)
          ) {
            Text("Done")
          }
        }
      )
    }

    if (showNoticeComposer) {
      AlertDialog(
        onDismissRequest = { showNoticeComposer = false },
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxWidth(0.94f),
        title = {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Campaign, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Post District Community Notice", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp)
          }
        },
        text = {
          Column(
            modifier = Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Text(
              text = "This notice is sent to every signed-in patient, ASHA worker and doctor. Add the exact place and timing so it can be read aloud locally.",
              fontSize = 12.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
              value = noticeTitleInput,
              onValueChange = { noticeTitleInput = it },
              label = { Text("Notice title") },
              singleLine = true,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
              value = noticeMessageInput,
              onValueChange = { noticeMessageInput = it },
              label = { Text("Notice text / instructions") },
              minLines = 3,
              maxLines = 5,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              OutlinedTextField(
                value = noticeDistrictInput,
                onValueChange = { noticeDistrictInput = it },
                label = { Text("District") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
              )
              OutlinedTextField(
                value = noticeVillageInput,
                onValueChange = { noticeVillageInput = it },
                label = { Text("Village / Ward") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
              )
            }
            OutlinedTextField(
              value = noticePlaceInput,
              onValueChange = { noticePlaceInput = it },
              label = { Text("Place / venue") },
              singleLine = true,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              NoticeDateField(
                value = noticeEventDateInput,
                onValueChange = { noticeEventDateInput = it },
                modifier = Modifier.weight(1f)
              )
              NoticeTimeField(
                value = noticeEventTimeInput,
                onValueChange = { noticeEventTimeInput = it },
                modifier = Modifier.weight(1f)
              )
            }
            OutlinedTextField(
              value = noticeServiceInput,
              onValueChange = { noticeServiceInput = it },
              label = { Text("Service / programme") },
              singleLine = true,
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier.fillMaxWidth()
            )
            NoticeExpiryField(
              value = noticeEndDateInput,
              onValueChange = { noticeEndDateInput = it },
              label = "End date"
            )
          }
        },
        confirmButton = {
          Button(
            onClick = { publishAdminNotice() },
            enabled = !noticePublishing,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.heightIn(min = 48.dp)
          ) {
            Text(if (noticePublishing) "Publishing..." else "Publish to all devices", fontWeight = FontWeight.Bold)
          }
        },
        dismissButton = {
          TextButton(onClick = { showNoticeComposer = false }) { Text("Cancel") }
        }
      )
    }

    noticePendingDelete?.let { alert ->
      AlertDialog(
        onDismissRequest = { noticePendingDelete = null },
        icon = { Icon(Icons.Default.Delete, contentDescription = null, tint = LocalHealthColors.current.danger, modifier = Modifier.size(28.dp)) },
        title = { Text("Delete notice ${alert.id}?", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold) },
        text = {
          Text(
            text = "This removes “${alert.title}” from Firestore and from this device. Other signed-in devices remove it on their next sync.",
            fontSize = 12.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        },
        confirmButton = {
          Button(
            onClick = { deleteAdminNotice(alert) },
            colors = ButtonDefaults.buttonColors(containerColor = LocalHealthColors.current.danger),
            shape = RoundedCornerShape(12.dp)
          ) { Text("Delete everywhere") }
        },
        dismissButton = { TextButton(onClick = { noticePendingDelete = null }) { Text("Cancel") } }
      )
    }
  }
}

private val approvalPhotoCache = mutableMapOf<String, ImageBitmap>()
private val approvalPhotoFailures = mutableSetOf<String>()

@Composable
internal fun ApprovalProfilePhoto(
  photoDocumentId: String,
  fallbackIcon: ImageVector,
  size: Dp
) {
  val photo by produceState<ImageBitmap?>(initialValue = null, key1 = photoDocumentId) {
    value = null
    if (photoDocumentId.isBlank()) return@produceState
    approvalPhotoCache[photoDocumentId]?.let {
      value = it
      return@produceState
    }
    if (photoDocumentId in approvalPhotoFailures) return@produceState
    val firestore = runCatching { FirebaseFirestore.getInstance() }.getOrNull()
    firestore?.collection("approval_photos")?.document(photoDocumentId)?.get()
      ?.addOnSuccessListener { snapshot ->
        val bytes = runCatching { snapshot.getBlob("image")?.toBytes() }.getOrNull()
        val bitmap = bytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() }
        if (bitmap != null) {
          approvalPhotoCache[photoDocumentId] = bitmap
        } else {
          approvalPhotoFailures += photoDocumentId
        }
        value = bitmap
      }
      ?.addOnFailureListener {
        approvalPhotoFailures += photoDocumentId
        value = null
      }
  }

  Box(
    modifier = Modifier
      .size(size)
      .clip(CircleShape)
      .background(MaterialTheme.colorScheme.primaryContainer),
    contentAlignment = Alignment.Center
  ) {
    if (photo != null) {
      Image(
        bitmap = photo!!,
        contentDescription = "Uploaded profile photo",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize()
      )
    } else {
      Icon(fallbackIcon, contentDescription = "Profile photo unavailable", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(size * 0.52f))
    }
  }
}

@Composable
private fun DoctorApprovalCard(
  doctor: DoctorProfile,
  onClick: () -> Unit,
  onApprove: () -> Unit,
  onReject: () -> Unit
) {
  val isPending = doctor.verificationStatus == "PENDING_APPROVAL"
  val isApproved = doctor.verificationStatus == "APPROVED"
  val isRejected = doctor.verificationStatus == "REJECTED"

  Card(
    shape = RoundedCornerShape(AppRadius.card),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(
      0.75.dp,
      when {
        isApproved -> LocalHealthColors.current.success.copy(alpha = 0.45f)
        isRejected -> LocalHealthColors.current.danger.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
      }
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick, onClickLabel = "Open doctor credential dossier")
      .scrollReveal()
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
      ) {
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
          ApprovalProfilePhoto(
            photoDocumentId = doctor.photoDocumentId,
            fallbackIcon = Icons.Default.Person,
            size = 52.dp
          )
          Spacer(modifier = Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = doctor.name,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 14.5.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "License: ${doctor.licenseNumber}",
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.primary
            )
          }
        }

        // Status Badge
        Surface(
          shape = RoundedCornerShape(AppRadius.control),
          color = when {
            isApproved -> LocalHealthColors.current.successContainer
            isRejected -> LocalHealthColors.current.dangerContainer
            else -> LocalHealthColors.current.warningContainer
          },
          border = BorderStroke(
            0.75.dp,
            when {
              isApproved -> LocalHealthColors.current.success.copy(alpha = 0.45f)
              isRejected -> LocalHealthColors.current.danger.copy(alpha = 0.45f)
              else -> LocalHealthColors.current.warning.copy(alpha = 0.45f)
            }
          )
        ) {
          Text(
            text = when {
              isApproved -> "APPROVED"
              isRejected -> "REJECTED"
              else -> "PENDING REVIEW"
            },
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = when {
              isApproved -> LocalHealthColors.current.success
              isRejected -> LocalHealthColors.current.danger
              else -> LocalHealthColors.current.warning
            },
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          Icon(Icons.Default.Phone, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = doctor.phone,
            fontSize = 11.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          Icon(Icons.Default.MedicalServices, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = doctor.department,
            fontSize = 11.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      Spacer(modifier = Modifier.height(4.dp))

      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Email, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = doctor.email,
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      if (isPending) {
        Spacer(modifier = Modifier.height(12.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          OutlinedButton(
            onClick = onReject,
            colors = ButtonDefaults.outlinedButtonColors(
              containerColor = LocalHealthColors.current.dangerContainer.copy(alpha = 0.3f),
              contentColor = LocalHealthColors.current.danger
            ),
            border = BorderStroke(0.75.dp, LocalHealthColors.current.danger.copy(alpha = 0.45f)),
            shape = RoundedCornerShape(AppRadius.control),
            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
          ) {
            Icon(Icons.Default.Close, null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text("Reject", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
          }

          Button(
            onClick = onApprove,
            colors = ButtonDefaults.buttonColors(
              containerColor = LocalHealthColors.current.success,
              contentColor = LocalHealthColors.current.onSuccess
            ),
            shape = RoundedCornerShape(AppRadius.control),
            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
          ) {
            Icon(Icons.Default.Check, null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text("Approve", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
private fun AshaApprovalCard(
  asha: AshaProfile,
  onClick: () -> Unit,
  onReview: () -> Unit,
  onReject: () -> Unit
) {
  val isPending = asha.verificationStatus == "PENDING_APPROVAL"
  val isApproved = asha.verificationStatus == "APPROVED"
  val isRejected = asha.verificationStatus == "REJECTED"

  Card(
    shape = RoundedCornerShape(AppRadius.card),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(
      0.75.dp,
      when {
        isApproved -> LocalHealthColors.current.success.copy(alpha = 0.45f)
        isRejected -> LocalHealthColors.current.danger.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
      }
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick, onClickLabel = "Open ASHA credential dossier")
      .scrollReveal()
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
      ) {
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
          ApprovalProfilePhoto(
            photoDocumentId = asha.photoDocumentId,
            fallbackIcon = Icons.Default.Badge,
            size = 52.dp
          )
          Spacer(modifier = Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = asha.name,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 14.5.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = asha.district,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.primary
            )
          }
        }

        // Status Badge
        Surface(
          shape = RoundedCornerShape(AppRadius.control),
          color = when {
            isApproved -> LocalHealthColors.current.successContainer
            isRejected -> LocalHealthColors.current.dangerContainer
            else -> LocalHealthColors.current.warningContainer
          },
          border = BorderStroke(
            0.75.dp,
            when {
              isApproved -> LocalHealthColors.current.success.copy(alpha = 0.45f)
              isRejected -> LocalHealthColors.current.danger.copy(alpha = 0.45f)
              else -> LocalHealthColors.current.warning.copy(alpha = 0.45f)
            }
          )
        ) {
          Text(
            text = when {
              isApproved -> "APPROVED"
              isRejected -> "REJECTED"
              else -> "PENDING REVIEW"
            },
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = when {
              isApproved -> LocalHealthColors.current.success
              isRejected -> LocalHealthColors.current.danger
              else -> LocalHealthColors.current.warning
            },
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))


      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          Icon(Icons.Default.Email, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = asha.email,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          Icon(Icons.Default.Phone, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = asha.phone,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      if (isPending) {
        Spacer(modifier = Modifier.height(12.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          OutlinedButton(
            onClick = onReject,
            colors = ButtonDefaults.outlinedButtonColors(
              containerColor = LocalHealthColors.current.dangerContainer.copy(alpha = 0.3f),
              contentColor = LocalHealthColors.current.danger
            ),
            border = BorderStroke(0.75.dp, LocalHealthColors.current.danger.copy(alpha = 0.45f)),
            shape = RoundedCornerShape(AppRadius.control),
            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
          ) {
            Icon(Icons.Default.Close, null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text("Reject", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
          }

          Button(
            onClick = onReview,
            colors = ButtonDefaults.buttonColors(
              containerColor = LocalHealthColors.current.success,
              contentColor = LocalHealthColors.current.onSuccess
            ),
            shape = RoundedCornerShape(AppRadius.control),
            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
          ) {
            Icon(Icons.Default.LocationOn, null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text("Assign & review", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
private fun DossierDetailRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.Top
  ) {
    Text(
      text = label,
      modifier = Modifier.weight(0.9f),
      fontSize = 12.sp,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Text(
      text = value.ifBlank { "Not specified" },
      modifier = Modifier.weight(1.1f),
      fontFamily = ModernDisplayFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 13.sp,
      textAlign = TextAlign.End,
      color = MaterialTheme.colorScheme.onSurface
    )
  }
}

@Composable
private fun EmptyPendingState(title: String, subtitle: String) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .padding(32.dp),
    contentAlignment = Alignment.Center
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Box(
        modifier = Modifier
          .size(64.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
      ) {
        Icon(Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
      }
      Spacer(modifier = Modifier.height(14.dp))
      Text(
        text = title,
        fontFamily = ModernDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = subtitle,
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
      )
    }
  }
}
