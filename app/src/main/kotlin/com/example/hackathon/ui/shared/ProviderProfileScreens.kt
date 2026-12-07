package com.example.hackathon.ui.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hackathon.data.model.AshaProfile
import com.example.hackathon.data.model.DoctorProfile
import com.example.hackathon.ui.admin.ApprovalProfilePhoto
import com.example.hackathon.ui.theme.AppRadius
import com.example.hackathon.ui.theme.LocalHealthColors
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import kotlinx.coroutines.launch

@Composable
fun DoctorProfileScreen(
  profile: DoctorProfile?,
  fallbackName: String,
  isLoading: Boolean,
  onBack: () -> Unit,
  onSave: suspend (DoctorProfile) -> Result<Unit>,
  onLogout: () -> Unit,
  modifier: Modifier = Modifier
) {
  var draft by remember(profile, fallbackName) {
    mutableStateOf(profile ?: DoctorProfile(name = fallbackName))
  }
  var feedback by remember { mutableStateOf<String?>(null) }
  var isSaving by remember { mutableStateOf(false) }
  val scope = rememberCoroutineScope()

  ProfileShell(
    modifier = modifier,
    title = "Doctor profile",
    name = draft.name.ifBlank { fallbackName },
    subtitle = "Medical officer",
    status = draft.verificationStatus,
    photoDocumentId = draft.photoDocumentId,
    onBack = onBack
  ) {
    if (isLoading) {
      LoadingRow("Loading your professional profile...")
    } else {
      ProfileSection("Account details") {
        ProfileInfoRow("Email", draft.email)
        ProfileInfoRow("Phone number", draft.phone)
        ProfileInfoRow("Medical license", draft.licenseNumber, fixed = true)
      }

      ProfileSection("Edit your details") {
        ProfileTextField("Full name", draft.name) { draft = draft.copy(name = it) }
        ProfileTextField("Phone number", draft.phone, KeyboardType.Phone) { draft = draft.copy(phone = it) }
        ProfileTextField("Department", draft.department) { draft = draft.copy(department = it) }
        ProfileTextField("Hospital / clinic", draft.hospital) { draft = draft.copy(hospital = it) }
        ProfileTextField(
          "Years of experience",
          draft.experienceYears.takeIf { it > 0 }?.toString().orEmpty(),
          KeyboardType.Number
        ) { draft = draft.copy(experienceYears = it.filter(Char::isDigit).take(2).toIntOrNull() ?: 0) }

        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
          horizontalArrangement = Arrangement.End
        ) {
          Button(
            enabled = !isSaving,
            onClick = {
              feedback = null
              scope.launch {
                isSaving = true
                onSave(draft.copy(name = draft.name.trim()))
                  .onSuccess { feedback = "Your doctor profile is up to date." }
                  .onFailure { feedback = it.localizedMessage ?: "Could not save your profile. Try again." }
                isSaving = false
              }
            },
            shape = RoundedCornerShape(14.dp)
          ) {
            if (isSaving) {
              CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
              Text("Save changes")
            }
          }
        }
        feedback?.let { ProfileFeedback(it) }
      }

      ProfileSection("Verification") {
        ProfileInfoRow("Status", draft.verificationStatus.replace('_', ' '), fixed = true)
        ProfileInfoRow("Reviewed by", draft.reviewedBy.ifBlank { "Not reviewed yet" }, fixed = true)
        if (draft.rejectionReason.isNotBlank()) {
          ProfileInfoRow("Review note", draft.rejectionReason, fixed = true)
        }
      }

      ProfileSignOut(onLogout)
    }
  }
}

@Composable
fun AshaProfileScreen(
  profile: AshaProfile?,
  fallbackName: String,
  isLoading: Boolean,
  rosterCount: Int,
  onBack: () -> Unit,
  onSave: suspend (AshaProfile) -> Result<Unit>,
  onLogout: () -> Unit,
  modifier: Modifier = Modifier
) {
  var draft by remember(profile, fallbackName) {
    mutableStateOf(profile ?: AshaProfile(name = fallbackName))
  }
  var feedback by remember { mutableStateOf<String?>(null) }
  var isSaving by remember { mutableStateOf(false) }
  val scope = rememberCoroutineScope()

  ProfileShell(
    modifier = modifier,
    title = "ASHA profile",
    name = draft.name.ifBlank { fallbackName },
    subtitle = "Accredited Social Health Activist",
    status = draft.verificationStatus,
    photoDocumentId = draft.photoDocumentId,
    onBack = onBack
  ) {
    if (isLoading) {
      LoadingRow("Loading your ASHA profile...")
    } else {
      ProfileSection("Account details") {
        ProfileInfoRow("Email", draft.email)
        ProfileInfoRow("Phone number", draft.phone)
        ProfileInfoRow(
          "Village roster",
          if (rosterCount == 1) "1 patient" else "$rosterCount patients",
          fixed = true
        )
      }

      ProfileSection("Edit your details") {
        ProfileTextField("Full name", draft.name) { draft = draft.copy(name = it) }
        ProfileTextField("Phone number", draft.phone, KeyboardType.Phone) { draft = draft.copy(phone = it) }
        ProfileTextField("District", draft.district) { draft = draft.copy(district = it) }
        ProfileTextField("PIN code", draft.pinCode) { draft = draft.copy(pinCode = it) }
        ProfileTextField("Sub-centre", draft.subCentre) { draft = draft.copy(subCentre = it) }

        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
          horizontalArrangement = Arrangement.End
        ) {
          Button(
            enabled = !isSaving,
            onClick = {
              feedback = null
              scope.launch {
                isSaving = true
                onSave(draft.copy(name = draft.name.trim()))
                  .onSuccess { feedback = "Your ASHA profile is up to date." }
                  .onFailure { feedback = it.localizedMessage ?: "Could not save your profile. Try again." }
                isSaving = false
              }
            },
            shape = RoundedCornerShape(14.dp)
          ) {
            if (isSaving) {
              CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
              Text("Save changes")
            }
          }
        }
        feedback?.let { ProfileFeedback(it) }
      }

      ProfileSection("Assignment and verification") {
        ProfileInfoRow("Assigned village", draft.assignedVillage.ifBlank { "Not assigned yet" }, fixed = true)
        ProfileInfoRow("Status", draft.verificationStatus.replace('_', ' '), fixed = true)
        ProfileInfoRow("Reviewed by", draft.reviewedBy.ifBlank { "Not reviewed yet" }, fixed = true)
        if (draft.rejectionReason.isNotBlank()) {
          ProfileInfoRow("Review note", draft.rejectionReason, fixed = true)
        }
      }

      ProfileSignOut(onLogout)
    }
  }
}

@Composable
private fun ProfileShell(
  modifier: Modifier,
  title: String,
  name: String,
  subtitle: String,
  status: String,
  photoDocumentId: String = "",
  onBack: () -> Unit,
  content: @Composable () -> Unit
) {
  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
<<<<<<< HEAD
      .imePadding()
=======
>>>>>>> origin/main
      .padding(horizontal = 20.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    ModernScreenHeader(
      title = title,
      onBack = onBack,
      modifier = Modifier.fillMaxWidth()
    )

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          brush = Brush.linearGradient(
            colors = listOf(
              MaterialTheme.colorScheme.primaryContainer,
              MaterialTheme.colorScheme.secondaryContainer
            )
          ),
          shape = RoundedCornerShape(AppRadius.section)
        )
        .padding(20.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        ApprovalProfilePhoto(
          photoDocumentId = photoDocumentId,
          fallbackIcon = Icons.Default.Person,
          size = 58.dp
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = name,
            fontFamily = ModernDisplayFontFamily,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.86f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
    }

    Surface(
      shape = RoundedCornerShape(14.dp),
      color = if (status == "APPROVED") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = Icons.Default.CheckCircle,
          contentDescription = null,
          tint = if (status == "APPROVED") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
          text = "Status: ${status.replace('_', ' ')}",
          fontWeight = FontWeight.Bold,
          fontSize = 12.5.sp,
          color = if (status == "APPROVED") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
        )
      }
    }

    content()
    Spacer(modifier = Modifier.height(28.dp))
  }
}

@Composable
private fun ProfileSection(title: String, content: @Composable () -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text = title,
      fontFamily = ModernDisplayFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 14.sp,
      color = MaterialTheme.colorScheme.onSurface
    )
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        content()
      }
    }
  }
}

@Composable
private fun ProfileTextField(
  label: String,
  value: String,
  keyboardType: KeyboardType = KeyboardType.Text,
  onValueChange: (String) -> Unit
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    singleLine = true,
    shape = RoundedCornerShape(16.dp),
    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
  )
}

@Composable
private fun ProfileInfoRow(label: String, value: String, fixed: Boolean = false) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween
  ) {
    Text(
      text = label,
      fontSize = 12.sp,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.weight(0.9f)
    )
    Row(
      modifier = Modifier.weight(1.1f),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.End
    ) {
      if (fixed) {
        Icon(
          imageVector = Icons.Default.Lock,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(end = 4.dp).size(14.dp)
        )
      }
      Text(
        text = value.ifBlank { "Not added" },
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun LoadingRow(message: String) {
  Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
      Spacer(modifier = Modifier.width(12.dp))
      Text(text = message, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@Composable
private fun ProfileFeedback(message: String) {
  Text(
    text = message,
    fontSize = 12.sp,
    fontWeight = FontWeight.Medium,
    color = MaterialTheme.colorScheme.primary,
    modifier = Modifier.padding(top = 8.dp)
  )
}

@Composable
private fun ProfileSignOut(onLogout: () -> Unit) {
  Button(
    onClick = onLogout,
    colors = ButtonDefaults.buttonColors(
      containerColor = LocalHealthColors.current.danger,
      contentColor = LocalHealthColors.current.onDanger
    ),
    shape = RoundedCornerShape(14.dp),
    modifier = Modifier.fillMaxWidth().height(48.dp)
  ) {
    Icon(
      imageVector = Icons.AutoMirrored.Filled.ExitToApp,
      contentDescription = null,
      modifier = Modifier.size(18.dp)
    )
    Spacer(modifier = Modifier.width(8.dp))
    Text("Sign out", fontWeight = FontWeight.Bold, fontSize = 14.sp)
  }
}
