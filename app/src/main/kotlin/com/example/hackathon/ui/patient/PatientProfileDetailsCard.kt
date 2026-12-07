package com.example.hackathon.ui.patient

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hackathon.data.emergency.EmergencySosValidation
import com.example.hackathon.data.model.PatientProfile
import kotlinx.coroutines.launch

@Composable
fun PatientProfileDetailsCard(
  profile: PatientProfile,
  onSave: suspend (PatientProfile) -> Result<Unit>,
  modifier: Modifier = Modifier,
  borderless: Boolean = false
) {
  var isEditing by remember(profile) { mutableStateOf(false) }
  var name by remember(profile) { mutableStateOf(profile.name) }
  var age by remember(profile) { mutableStateOf(profile.age.takeIf { it > 0 }?.toString().orEmpty()) }
  var gender by remember(profile) { mutableStateOf(profile.gender) }
  var district by remember(profile) { mutableStateOf(profile.district) }
  var village by remember(profile) { mutableStateOf(profile.village) }
  var pinCode by remember(profile) { mutableStateOf(profile.pinCode) }
  var bloodGroup by remember(profile) { mutableStateOf(profile.bloodGroup) }
  var allergies by remember(profile) { mutableStateOf(profile.allergies) }
  var emergencyContact by remember(profile) { mutableStateOf(profile.emergencyContact) }
  var sosPhone by remember(profile) { mutableStateOf(profile.sosPhone) }
  var insurance by remember(profile) { mutableStateOf(profile.insurance) }
  var isSaving by remember { mutableStateOf(false) }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  val scope = rememberCoroutineScope()

  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(22.dp),
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
    border = if (borderless) {
      null
    } else {
      BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
    }
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Column {
          Text(
            text = "Personal details",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "Information used for care and emergencies",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        if (!isEditing) {
          TextButton(onClick = { errorMessage = null; isEditing = true }) {
            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text("Edit", fontWeight = FontWeight.Bold)
          }
        }
      }

      if (isEditing) {
        ProfileEditField("Full name", name, { name = it }, maxLength = 100)
        ProfileEditField(
          label = "Age",
          value = age,
          onValueChange = { age = it.filter(Char::isDigit).take(3) },
          keyboardType = KeyboardType.Number
        )
        ProfileSelectField(
          label = "Gender",
          value = gender,
          options = listOf("Female", "Male", "Other"),
          onSelected = { gender = it }
        )
        ProfileEditField("District", district, { district = it }, maxLength = 100)
        ProfileEditField("Village / locality", village, { village = it }, maxLength = 200)
        ProfileEditField("PIN code", pinCode, { pinCode = it }, maxLength = 12)
        ProfileSelectField(
          label = "Blood group",
          value = bloodGroup,
          options = listOf("A+", "B+", "O+", "AB+", "A-", "B-", "O-", "AB-"),
          onSelected = { bloodGroup = it }
        )
        ProfileEditField("Allergies", allergies, { allergies = it }, maxLength = 500)
        ProfileEditField("Emergency contact", emergencyContact, { emergencyContact = it }, maxLength = 30)
        ProfileEditField(
          label = "Custom SOS phone number (optional)",
          value = sosPhone,
          onValueChange = { sosPhone = it.filter { ch -> ch.isDigit() || ch == '+' || ch == ' ' || ch == '-' } },
          maxLength = 20,
          keyboardType = KeyboardType.Phone
        )
        ProfileEditField("Health cover / insurance", insurance, { insurance = it }, maxLength = 120)

        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically
        ) {
          TextButton(
            enabled = !isSaving,
            onClick = {
              name = profile.name
              age = profile.age.takeIf { it > 0 }?.toString().orEmpty()
              gender = profile.gender
              district = profile.district
              village = profile.village
              pinCode = profile.pinCode
              bloodGroup = profile.bloodGroup
              allergies = profile.allergies
              emergencyContact = profile.emergencyContact
              sosPhone = profile.sosPhone
              insurance = profile.insurance
              errorMessage = null
              isEditing = false
            }
          ) {
            Text("Cancel")
          }
          Button(
            enabled = !isSaving,
            onClick = {
              val parsedAge = age.toIntOrNull()
              errorMessage = when {
                name.isBlank() || name.length > 100 -> "Enter your name (up to 100 characters)."
                parsedAge == null || parsedAge !in 0..120 -> "Enter an age from 0 to 120."
                gender !in listOf("Female", "Male", "Other") -> "Choose a gender."
                district.isBlank() || district.length > 100 -> "Enter your district (up to 100 characters)."
                village.isBlank() || village.length > 200 -> "Enter your village or locality."
                bloodGroup !in listOf("A+", "B+", "O+", "AB+", "A-", "B-", "O-", "AB-") -> "Choose a blood group."
                pinCode.length > 12 -> "PIN code must be 12 characters or fewer."
                allergies.length > 500 -> "Allergy details must be 500 characters or fewer."
                emergencyContact.length > 30 -> "Emergency contact must be 30 characters or fewer."
                sosPhone.length > 20 -> "SOS phone number must be 20 characters or fewer."
                sosPhone.isNotBlank() && EmergencySosValidation.normalizeIndianPhone(sosPhone) == null ->
                  "Enter a valid 10-digit SOS phone number."
                insurance.length > 120 -> "Health cover details must be 120 characters or fewer."
                else -> null
              }
              if (errorMessage == null) {
                val editedProfile = profile.copy(
                  name = name.trim(),
                  age = parsedAge!!,
                  gender = gender,
                  district = district.trim(),
                  village = village.trim(),
                  pinCode = pinCode.trim(),
                  bloodGroup = bloodGroup,
                  allergies = allergies.trim(),
                  emergencyContact = emergencyContact.trim(),
                  sosPhone = sosPhone.trim(),
                  insurance = insurance.trim()
                )
                scope.launch {
                  isSaving = true
                  onSave(editedProfile)
                    .onSuccess {
                      errorMessage = null
                      isEditing = false
                    }
                    .onFailure { error ->
                      errorMessage = error.localizedMessage
                        ?: "Your profile could not be saved. Check your connection and try again."
                    }
                  isSaving = false
                }
              }
            }
          ) {
            if (isSaving) {
              CircularProgressIndicator(
                modifier = Modifier.padding(horizontal = 10.dp),
                strokeWidth = 2.dp
              )
            } else {
              Text("Save details")
            }
          }
        }
        errorMessage?.let { message ->
          Text(
            text = message,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 2.dp)
          )
        }
      } else {
        ProfileSection("Identity") {
          ProfileValueRow("Name", profile.name)
          ProfileValueRow("Phone number", profile.phone, fixed = true)
          ProfileValueRow("Age", profile.age.takeIf { it > 0 }?.toString() ?: "Not added")
          ProfileValueRow("Gender", profile.gender.ifBlank { "Not added" })
        }
        ProfileSection("Location") {
          ProfileValueRow("District", profile.district.ifBlank { "Not added" })
          ProfileValueRow("Village / locality", profile.village.ifBlank { "Not added" })
          ProfileValueRow("PIN code", profile.pinCode.ifBlank { "Not added" })
        }
        ProfileSection("Health and safety") {
          ProfileValueRow("Blood group", profile.bloodGroup.ifBlank { "Not added" })
          ProfileValueRow("Allergies", profile.allergies.ifBlank { "None recorded" })
          ProfileValueRow("Emergency contact", profile.emergencyContact.ifBlank { "Not added" })
          ProfileValueRow("Custom SOS phone", profile.sosPhone.ifBlank { "Not added" })
        }
        ProfileSection("Coverage") {
          ProfileValueRow("Health cover / insurance", profile.insurance.ifBlank { "Not added" })
        }
        Text(
          text = "Phone number and account password are not editable from this screen.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

@Composable
private fun ProfileSection(
  title: String,
  content: @Composable ColumnScope.() -> Unit
) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(
        modifier = Modifier
          .width(3.dp)
          .height(14.dp)
          .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp))
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = title,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
      )
    }
    Column(content = content)
  }
}

@Composable
private fun ProfileValueRow(label: String, value: String, fixed: Boolean = false) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.weight(0.9f)
    )
    Spacer(modifier = Modifier.width(10.dp))
    Row(
      modifier = Modifier.weight(1.1f),
      horizontalArrangement = Arrangement.End,
      verticalAlignment = Alignment.CenterVertically
    ) {
      if (fixed) {
        Icon(
          imageVector = Icons.Default.Lock,
          contentDescription = "Cannot be edited here",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(end = 5.dp).size(14.dp)
        )
      }
      Text(
        text = value.ifBlank { "Not added" },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
        fontWeight = FontWeight.Medium,
        textAlign = TextAlign.End,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun ProfileEditField(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  maxLength: Int = Int.MAX_VALUE,
  keyboardType: KeyboardType = KeyboardType.Text
) {
  OutlinedTextField(
    value = value,
    onValueChange = { onValueChange(it.take(maxLength)) },
    label = { Text(label) },
    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
    singleLine = true,
    shape = RoundedCornerShape(14.dp),
    keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
  )
}

@Composable
private fun ProfileSelectField(
  label: String,
  value: String,
  options: List<String>,
  onSelected: (String) -> Unit
) {
  var expanded by remember { mutableStateOf(false) }
  Box(modifier = Modifier.fillMaxWidth()) {
    OutlinedTextField(
      value = value,
      onValueChange = {},
      readOnly = true,
      label = { Text(label) },
      trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = "Show $label options") },
      modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp).clickable { expanded = true },
      singleLine = true,
      shape = RoundedCornerShape(14.dp)
    )
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
      options.forEach { option ->
        DropdownMenuItem(
          text = { Text(option) },
          onClick = {
            onSelected(option)
            expanded = false
          }
        )
      }
    }
  }
}
