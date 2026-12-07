package com.example.hackathon.ui.mch
import com.example.hackathon.ui.theme.LocalHealthColors

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import com.example.hackathon.ui.shared.ModernScreenHeader
import com.example.hackathon.ui.shared.SpeakerGifButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hackathon.R
import com.example.hackathon.data.HealthDataManager
import com.example.hackathon.data.localization.LocaleManager
import com.example.hackathon.data.model.mch.AncVisit
import com.example.hackathon.data.model.mch.ChildProfile
import com.example.hackathon.data.model.mch.GrowthRecord
import com.example.hackathon.data.model.mch.MchDangerSignCheck
import com.example.hackathon.data.model.mch.MchSchedule
import com.example.hackathon.data.model.mch.MchStatus
import com.example.hackathon.data.model.mch.MotherProfile
import com.example.hackathon.data.model.mch.VaccinationRecord
import com.example.hackathon.data.safety.RedFlagRules
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class MchTab(val label: String) {
  PROFILE("Profile"),
  ANC("ANC"),
  DANGER("Danger Signs"),
  VACCINES("Vaccines"),
  GROWTH("Growth")
}

private val mchDangerSignOptions = listOf(
  "preg_bleeding" to "Vaginal bleeding or fluid leakage",
  "preg_swelling_headache" to "Severe persistent headache with swelling of face, fingers or feet",
  "preg_baby_moving" to "Reduced or absent movements of baby",
  "fever_neck_rash" to "High fever with chills or rash",
  "cough_breathing" to "Severe difficulty breathing",
  "drink" to "Unable to keep fluids or food down"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MotherChildScreen(
  onBackClick: () -> Unit,
  onNavigateToEmergency: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val profile by HealthDataManager.patientProfile.collectAsState()
  val activeMember by HealthDataManager.activeFamilyMember.collectAsState()
  val loaded by HealthDataManager.mchDataLoaded.collectAsState()
  val mothers by HealthDataManager.mchMothers.collectAsState()
  val children by HealthDataManager.mchChildren.collectAsState()
  val visits by HealthDataManager.mchAncVisits.collectAsState()
  val vaccinations by HealthDataManager.mchVaccinations.collectAsState()
  val growthRecords by HealthDataManager.mchGrowthRecords.collectAsState()
  val dangerChecks by HealthDataManager.mchDangerSignChecks.collectAsState()

  var selectedTab by remember { mutableStateOf(MchTab.PROFILE) }
  var errorMessage by remember { mutableStateOf<String?>(null) }
  val checkedDangerSigns = remember { mutableStateListOf<String>() }
  var dangerNotes by remember { mutableStateOf("") }
  var dangerShare by remember { mutableStateOf(false) }

  val patientUid = activeMember.id.ifBlank { profile.uid }
  val mother = mothers.firstOrNull { it.patientUid == patientUid || it.guardianUid == patientUid }

  fun reportError(message: String) {
    errorMessage = message
  }

  fun runSave(action: () -> Unit) {
    try {
      action()
      errorMessage = null
    } catch (e: Exception) {
      errorMessage = e.message ?: "Could not save this record on the phone."
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      ModernScreenHeader(
        title = "Mother & Child Health",
        subtitle = "Profiles, ANC visits, danger signs, vaccines and growth",
        onBack = onBackClick,
        actions = {
          SpeakerGifButton(
            onClick = {
              LocaleManager.speakAloud(
                context,
                "Mother and child care. Save your pregnancy profile, antenatal visits, danger signs, child vaccines and growth records.",
                R.raw.welcome_en
              )
            },
            contentDescription = "Listen",
            modifier = Modifier.heightIn(min = 48.dp)
          )
        }
      )
    }
  ) { innerPadding ->
    if (!loaded) {
      Box(
        modifier = Modifier.fillMaxSize().padding(innerPadding),
        contentAlignment = Alignment.Center
      ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
      }
      return@Scaffold
    }

    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .verticalScroll(rememberScrollState())
<<<<<<< HEAD
        .imePadding()
=======
>>>>>>> origin/main
        .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
      errorMessage?.let { message ->
        Surface(
          color = LocalHealthColors.current.dangerContainer,
          border = BorderStroke(1.dp, LocalHealthColors.current.danger),
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Text("Could not complete the action", color = LocalHealthColors.current.danger, fontWeight = FontWeight.Bold)
            Text(message, color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(4.dp))
            MchActionButton(text = "Dismiss", onClick = { errorMessage = null })
          }
        }
        Spacer(Modifier.height(12.dp))
      }

      if (patientUid.isBlank()) {
        MchStateMessage("Records will be saved on this phone. Sign in to sync them with your health record.")
        Spacer(Modifier.height(12.dp))
      }

      PrimaryScrollableTabRow(selectedTabIndex = selectedTab.ordinal, edgePadding = 0.dp) {
        MchTab.entries.forEach { tab ->
          Tab(
            selected = selectedTab == tab,
            onClick = { selectedTab = tab },
            text = { Text(tab.label) },
            modifier = Modifier.heightIn(min = 48.dp)
          )
        }
      }
      Spacer(Modifier.height(16.dp))

      when (selectedTab) {
        MchTab.PROFILE -> MchProfileTab(
          patientUid = patientUid,
          mother = mother,
          children = children.filter { it.patientUid == patientUid || it.guardianUid == patientUid },
          onSaveMother = { value -> runSave { HealthDataManager.saveMotherProfile(value, context) } },
          onSaveChild = { value -> runSave { HealthDataManager.saveChildProfile(value, context) } },
          onError = ::reportError
        )

        MchTab.ANC -> MchAncTab(
          mother = mother,
          visits = visits.filter { it.motherProfileId == mother?.id },
          onSave = { value -> runSave { HealthDataManager.saveAncVisit(value, context) } },
          onError = ::reportError
        )

        MchTab.DANGER -> MchDangerTab(
          patientUid = patientUid,
          mother = mother,
          checkedSigns = checkedDangerSigns,
          notes = dangerNotes,
          onNotesChange = { dangerNotes = it },
          shareWithAsha = dangerShare,
          onShareChange = { dangerShare = it },
          checks = dangerChecks.filter { it.patientUid == patientUid || it.guardianUid == patientUid },
          onSave = { value ->
            runSave {
              HealthDataManager.saveDangerSignCheck(value, context)
              checkedDangerSigns.clear()
              dangerNotes = ""
            }
          },
          onError = ::reportError,
          onNavigateToEmergency = onNavigateToEmergency
        )

        MchTab.VACCINES -> MchVaccinesTab(
          children = children.filter { it.patientUid == patientUid || it.guardianUid == patientUid },
          vaccinations = vaccinations,
          onSave = { value -> runSave { HealthDataManager.saveVaccinationRecord(value, context) } },
          onError = ::reportError
        )

        MchTab.GROWTH -> MchGrowthTab(
          children = children.filter { it.patientUid == patientUid || it.guardianUid == patientUid },
          records = growthRecords,
          onSave = { value -> runSave { HealthDataManager.saveGrowthRecord(value, context) } },
          onError = ::reportError
        )
      }
      Spacer(Modifier.height(24.dp))
    }
  }
}

@Composable
private fun MchCard(
  title: String,
  subtitle: String? = null,
  content: @Composable ColumnScope.() -> Unit
) {
  Card(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
      if (subtitle != null) {
        Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Spacer(Modifier.height(12.dp))
      content()
    }
  }
}

@Composable
private fun MchStateMessage(text: String) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant,
    shape = MaterialTheme.shapes.medium,
    modifier = Modifier.fillMaxWidth()
  ) {
    Text(
      text,
      fontSize = 13.sp,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.padding(14.dp)
    )
  }
}

@Composable
private fun MchField(
  label: String,
  value: String,
  onValueChange: (String) -> Unit,
  supportingText: String? = null
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label) },
    shape = RoundedCornerShape(14.dp),
    singleLine = true,
    supportingText = supportingText?.let { hint -> { Text(hint, fontSize = 11.sp) } },
    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
  )
  Spacer(Modifier.height(8.dp))
}

@Composable
private fun MchShareToggle(checked: Boolean, onChange: (Boolean) -> Unit) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 48.dp)
      .clickable { onChange(!checked) }
      .padding(horizontal = 4.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Checkbox(
      checked = checked,
      onCheckedChange = onChange,
      colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
    )
    Text("Allow ASHA worker to view this record", fontSize = 13.sp)
  }
}

@Composable
private fun MchActionButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  danger: Boolean = false
) {
  Button(
    onClick = onClick,
    modifier = modifier.fillMaxWidth().heightIn(min = 48.dp),
    colors = if (danger) {
      ButtonDefaults.buttonColors(containerColor = LocalHealthColors.current.danger)
    } else {
      ButtonDefaults.buttonColors()
    }
  ) {
    Text(text)
  }
}

private fun parseMchDate(input: String): Long? = runCatching {
  SimpleDateFormat("dd/MM/yyyy", Locale.UK).apply { isLenient = false }.parse(input.trim())?.time
}.getOrNull()

private fun formatMchDate(timestamp: Long?): String =
  if (timestamp == null) "" else SimpleDateFormat("dd/MM/yyyy", Locale.UK).format(Date(timestamp))

@Composable
private fun MchProfileTab(
  patientUid: String,
  mother: MotherProfile?,
  children: List<ChildProfile>,
  onSaveMother: (MotherProfile) -> Unit,
  onSaveChild: (ChildProfile) -> Unit,
  onError: (String) -> Unit
) {
  var motherId by remember { mutableStateOf<String?>(null) }
  var motherName by remember { mutableStateOf("") }
  var lmpDate by remember { mutableStateOf("") }
  var birthDate by remember { mutableStateOf("") }
  var bloodGroup by remember { mutableStateOf("") }
  var allergies by remember { mutableStateOf("") }
  var village by remember { mutableStateOf("") }
  var ward by remember { mutableStateOf("") }
  var motherNotes by remember { mutableStateOf("") }
  var motherShare by remember { mutableStateOf(false) }

  LaunchedEffect(mother?.id) {
    motherId = mother?.id
    motherName = mother?.fullName.orEmpty()
    lmpDate = formatMchDate(mother?.lmpDate)
    birthDate = formatMchDate(mother?.dateOfBirth)
    bloodGroup = mother?.bloodGroup.orEmpty()
    allergies = mother?.allergies.orEmpty()
    village = mother?.village.orEmpty()
    ward = mother?.ward.orEmpty()
    motherNotes = mother?.notes.orEmpty()
    motherShare = mother?.shareWithAsha == true
  }

  var childName by remember { mutableStateOf("") }
  var childBirthDate by remember { mutableStateOf("") }
  var childGender by remember { mutableStateOf("") }
  var childWeight by remember { mutableStateOf("") }
  var childShare by remember { mutableStateOf(false) }

  MchCard(
    title = "Mother profile",
    subtitle = "Used to calculate ANC due dates and expected delivery date."
  ) {
    MchField("Mother's name", motherName, { motherName = it })
    MchField(
      label = "Last menstrual period (DD/MM/YYYY)",
      value = lmpDate,
      onValueChange = { lmpDate = it },
      supportingText = "Required for ANC milestone due dates."
    )
    MchField("Date of birth (DD/MM/YYYY)", birthDate, { birthDate = it })
    MchField("Blood group", bloodGroup, { bloodGroup = it })
    MchField("Known allergies", allergies, { allergies = it })
    MchField("Village", village, { village = it })
    MchField("Ward", ward, { ward = it })
    MchField("Notes", motherNotes, { motherNotes = it })
    MchShareToggle(motherShare) { motherShare = it }
    Spacer(Modifier.height(8.dp))
    MchActionButton(
      text = if (motherId == null) "Save mother profile" else "Update mother profile",
      onClick = {
        val parsedLmp = parseMchDate(lmpDate)
        if (parsedLmp == null) {
          onError("Enter the last menstrual period as DD/MM/YYYY.")
          return@MchActionButton
        }
        val parsedBirthDate = if (birthDate.isBlank()) null else parseMchDate(birthDate)
        if (birthDate.isNotBlank() && parsedBirthDate == null) {
          onError("Enter date of birth as DD/MM/YYYY or leave it blank.")
          return@MchActionButton
        }
        onSaveMother(
          MotherProfile(
            id = motherId.orEmpty(),
            patientUid = patientUid,
            fullName = motherName.trim(),
            dateOfBirth = parsedBirthDate,
            lmpDate = parsedLmp,
            village = village.trim().ifBlank { null },
            ward = ward.trim().ifBlank { null },
            shareWithAsha = motherShare,
            bloodGroup = bloodGroup.trim().ifBlank { null },
            allergies = allergies.trim().ifBlank { null },
            notes = motherNotes.trim()
          )
        )
      }
    )
  }

  Spacer(Modifier.height(12.dp))

  MchCard(title = "Children", subtitle = "Add each child once to track vaccines and growth.") {
    if (children.isEmpty()) {
      MchStateMessage("No child profile saved yet. Add a child below to begin vaccination tracking.")
      Spacer(Modifier.height(12.dp))
    } else {
      children.forEach { child ->
        Text(child.fullName, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Text(
          "Born ${formatMchDate(child.dateOfBirth).ifBlank { "date not recorded" }}",
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
      }
    }
    MchField("Child's name", childName, { childName = it })
    MchField(
      label = "Date of birth (DD/MM/YYYY)",
      value = childBirthDate,
      onValueChange = { childBirthDate = it },
      supportingText = "Required for vaccine due dates."
    )
    MchField("Gender", childGender, { childGender = it })
    MchField("Birth weight in kg", childWeight, { childWeight = it })
    MchShareToggle(childShare) { childShare = it }
    Spacer(Modifier.height(8.dp))
    MchActionButton(
      text = "Add child profile",
      onClick = {
        val parsedBirth = parseMchDate(childBirthDate)
        if (parsedBirth == null) {
          onError("Enter the child's date of birth as DD/MM/YYYY.")
          return@MchActionButton
        }
        onSaveChild(
          ChildProfile(
            patientUid = patientUid,
            motherProfileId = mother?.id.orEmpty(),
            fullName = childName.trim(),
            dateOfBirth = parsedBirth,
            gender = childGender.trim().ifBlank { null },
            birthWeightKg = childWeight.toDoubleOrNull(),
            shareWithAsha = childShare
          )
        )
        childName = ""
        childBirthDate = ""
        childGender = ""
        childWeight = ""
        childShare = false
      }
    )
  }
}

@Composable
private fun MchAncTab(
  mother: MotherProfile?,
  visits: List<AncVisit>,
  onSave: (AncVisit) -> Unit,
  onError: (String) -> Unit
) {
  var editingKey by remember { mutableStateOf<String?>(null) }
  var visitDate by remember { mutableStateOf("") }
  var notes by remember { mutableStateOf("") }
  var systolic by remember { mutableStateOf("") }
  var diastolic by remember { mutableStateOf("") }
  var hemoglobin by remember { mutableStateOf("") }
  var weight by remember { mutableStateOf("") }
  var facility by remember { mutableStateOf("") }
  var shareWithAsha by remember { mutableStateOf(false) }

  if (mother == null) {
    MchStateMessage("Save a mother profile with a last menstrual period date to see ANC milestones and due dates.")
    return
  }

  MchCard(
    title = "Antenatal care milestones",
    subtitle = "Under Pradhan Mantri Surakshit Matritva Abhiyan (PMSMA)."
  ) {
    MchSchedule.ancMilestones.forEach { milestone ->
      val visit = visits.firstOrNull { it.milestoneKey == milestone.key }
      val dueAt = MchSchedule.ancDueAt(mother.lmpDate ?: 0L, milestone.key)
        .takeIf { mother.lmpDate != null }
      val status = when {
        visit?.completedAt != null -> "Completed on ${formatMchDate(visit.completedAt)}"
        dueAt != null -> "Due ${formatMchDate(dueAt)}"
        else -> "Due date unavailable"
      }
      Text(milestone.title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
      Text(milestone.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text(status, fontSize = 12.sp, color = if (visit?.completedAt != null) LocalHealthColors.current.success else LocalHealthColors.current.warning)
      Spacer(Modifier.height(8.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Button(
          onClick = {
            editingKey = milestone.key
            visitDate = formatMchDate(visit?.completedAt ?: System.currentTimeMillis())
            notes = visit?.notes.orEmpty()
            systolic = visit?.systolic?.toString().orEmpty()
            diastolic = visit?.diastolic?.toString().orEmpty()
            hemoglobin = visit?.hemoglobinGdl?.toString().orEmpty()
            weight = visit?.weightKg?.toString().orEmpty()
            facility = visit?.facility.orEmpty()
            shareWithAsha = visit?.shareWithAsha == true
          },
          modifier = Modifier.weight(1f).heightIn(min = 48.dp)
        ) {
          Text(if (visit?.completedAt == null) "Record visit" else "Edit visit")
        }
        if (visit?.completedAt != null) {
          OutlinedButton(
            onClick = { onSave(visit.copy(completedAt = null, updatedAt = System.currentTimeMillis())) },
            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
          ) {
            Text("Mark not done")
          }
        }
      }

      if (editingKey == milestone.key) {
        Spacer(Modifier.height(8.dp))
        MchField("Visit date (DD/MM/YYYY)", visitDate, { visitDate = it })
        MchField("Facility", facility, { facility = it })
        MchField("Systolic BP", systolic, { systolic = it })
        MchField("Diastolic BP", diastolic, { diastolic = it })
        MchField("Haemoglobin in g/dL", hemoglobin, { hemoglobin = it })
        MchField("Weight in kg", weight, { weight = it })
        MchField("Notes", notes, { notes = it })
        MchShareToggle(shareWithAsha) { shareWithAsha = it }
        MchActionButton(
          text = "Save completed visit",
          onClick = {
            val completedAt = parseMchDate(visitDate)
            if (completedAt == null) {
              onError("Enter the visit date as DD/MM/YYYY.")
              return@MchActionButton
            }
            onSave(
              (visit ?: AncVisit()).copy(
                patientUid = mother.patientUid,
                guardianUid = mother.guardianUid,
                motherProfileId = mother.id,
                milestoneKey = milestone.key,
                title = milestone.title,
                dueAt = dueAt,
                completedAt = completedAt,
                systolic = systolic.toIntOrNull(),
                diastolic = diastolic.toIntOrNull(),
                hemoglobinGdl = hemoglobin.toDoubleOrNull(),
                weightKg = weight.toDoubleOrNull(),
                facility = facility.trim(),
                notes = notes.trim(),
                shareWithAsha = shareWithAsha
              )
            )
            editingKey = null
          }
        )
      }
      Spacer(Modifier.height(16.dp))
    }
  }
}

@Composable
private fun MchDangerTab(
  patientUid: String,
  mother: MotherProfile?,
  checkedSigns: SnapshotStateList<String>,
  notes: String,
  onNotesChange: (String) -> Unit,
  shareWithAsha: Boolean,
  onShareChange: (Boolean) -> Unit,
  checks: List<MchDangerSignCheck>,
  onSave: (MchDangerSignCheck) -> Unit,
  onError: (String) -> Unit,
  onNavigateToEmergency: () -> Unit
) {
  val guidance = checkedSigns.mapNotNull { questionId ->
    RedFlagRules.evaluateAnswer(questionId, "Yes", "Yes").takeIf { it.isRedFlag }
  }

  MchCard(
    title = "Obstetric danger-sign check",
    subtitle = "Select what is happening now. This check does not contact anyone."
  ) {
    mchDangerSignOptions.forEach { (questionId, label) ->
      val checked = checkedSigns.contains(questionId)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 48.dp)
          .clickable {
            if (checked) checkedSigns.remove(questionId) else checkedSigns.add(questionId)
          },
        verticalAlignment = Alignment.CenterVertically
      ) {
        Checkbox(
          checked = checked,
          onCheckedChange = {
            if (checked) checkedSigns.remove(questionId) else checkedSigns.add(questionId)
          },
          colors = CheckboxDefaults.colors(checkedColor = LocalHealthColors.current.danger)
        )
        Text(label, fontSize = 13.sp)
      }
    }
    MchField("Notes", notes, onNotesChange)
    MchShareToggle(shareWithAsha, onShareChange)
    Spacer(Modifier.height(8.dp))
    MchActionButton(
      text = "Save danger-sign check",
      onClick = {
        if (checkedSigns.isEmpty()) {
          onError("Select at least one danger sign before saving.")
          return@MchActionButton
        }
        onSave(
          MchDangerSignCheck(
            patientUid = patientUid,
            motherProfileId = mother?.id.orEmpty(),
            signs = checkedSigns.toList(),
            guidance = guidance.joinToString("\n") { "${it.triggerReason}: ${it.emergencyAction}" },
            notes = notes.trim(),
            emergencyReviewAdvised = guidance.isNotEmpty(),
            shareWithAsha = shareWithAsha
          )
        )
      }
    )
  }

  if (guidance.isNotEmpty()) {
    Spacer(Modifier.height(12.dp))
    Surface(
      color = LocalHealthColors.current.dangerContainer,
      border = BorderStroke(1.dp, LocalHealthColors.current.danger),
      shape = MaterialTheme.shapes.medium,
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(14.dp)) {
        Text("Danger sign flagged", color = LocalHealthColors.current.danger, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        guidance.forEach { result ->
          Spacer(Modifier.height(6.dp))
          Text(result.triggerReason.orEmpty(), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
          Text(result.emergencyAction.orEmpty(), fontSize = 12.sp)
        }
        Spacer(Modifier.height(10.dp))
        Text(
          "Seek in-person care at the nearest health facility. Opening emergency help does not send a message or call anyone.",
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(8.dp))
        MchActionButton(
          text = "Open emergency help",
          onClick = onNavigateToEmergency,
          danger = true
        )
      }
    }
  }

  Spacer(Modifier.height(12.dp))
  MchCard(title = "Saved checks", subtitle = "For your records and future care-team review.") {
    if (checks.isEmpty()) {
      MchStateMessage("No danger-sign checks saved yet.")
    } else {
      checks.take(5).forEach { check ->
        Text(
          formatMchDate(check.occurredAt),
          fontWeight = FontWeight.SemiBold,
          fontSize = 12.sp
        )
        Text(
          check.signs.mapNotNull { id -> mchDangerSignOptions.firstOrNull { it.first == id }?.second }
            .joinToString(", ")
            .ifBlank { "Signs not listed" },
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
          if (check.shareWithAsha) "Shared with ASHA worker" else "Private on this phone",
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
      }
    }
  }
}

@Composable
private fun MchVaccinesTab(
  children: List<ChildProfile>,
  vaccinations: List<VaccinationRecord>,
  onSave: (VaccinationRecord) -> Unit,
  onError: (String) -> Unit
) {
  var selectedChildId by remember { mutableStateOf(children.firstOrNull()?.id.orEmpty()) }
  var editingCode by remember { mutableStateOf<String?>(null) }
  var doseDate by remember { mutableStateOf("") }
  var batch by remember { mutableStateOf("") }
  var facility by remember { mutableStateOf("") }
  var notes by remember { mutableStateOf("") }
  var shareWithAsha by remember { mutableStateOf(false) }

  LaunchedEffect(children.map { it.id }) {
    if (children.none { it.id == selectedChildId }) {
      selectedChildId = children.firstOrNull()?.id.orEmpty()
    }
  }

  val selectedChild = children.firstOrNull { it.id == selectedChildId }
  if (selectedChild == null) {
    MchStateMessage("Add a child profile in the Profile tab to track vaccine doses.")
    return
  }

  MchCard(
    title = "Universal Immunization Programme",
    subtitle = "Government of Manipur child vaccine tracker."
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      children.forEach { child ->
        FilterChip(
          selected = child.id == selectedChildId,
          onClick = {
            selectedChildId = child.id
            editingCode = null
          },
          label = { Text(child.fullName) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
          ),
          modifier = Modifier.heightIn(min = 48.dp)
        )
      }
    }
    Spacer(Modifier.height(12.dp))

    MchSchedule.vaccineDoses.forEach { dose ->
      val record = vaccinations.firstOrNull {
        it.childProfileId == selectedChild.id && it.vaccineCode == dose.code
      }
      val dueAt = selectedChild.dateOfBirth?.let { MchSchedule.vaccineDueAt(it, dose.code) }
      val status = when {
        record?.administeredAt != null -> "Administered ${formatMchDate(record.administeredAt)}"
        record?.status == MchStatus.DUE && record.dueAt != null -> "Marked due ${formatMchDate(record.dueAt)}"
        dueAt != null -> "Due ${formatMchDate(dueAt)}"
        else -> "Due date unavailable"
      }
      Text(dose.windowLabel, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
      Text(dose.label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
      Text(status, fontSize = 12.sp, color = if (record?.administeredAt != null) LocalHealthColors.current.success else LocalHealthColors.current.warning)
      Spacer(Modifier.height(8.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        OutlinedButton(
          onClick = {
            onSave(
              (record ?: VaccinationRecord()).copy(
                patientUid = selectedChild.patientUid,
                guardianUid = selectedChild.guardianUid,
                childProfileId = selectedChild.id,
                vaccineCode = dose.code,
                label = dose.label,
                windowLabel = dose.windowLabel,
                dueAt = dueAt,
                administeredAt = null,
                status = MchStatus.DUE,
                shareWithAsha = record?.shareWithAsha == true
              )
            )
          },
          modifier = Modifier.weight(1f).heightIn(min = 48.dp)
        ) {
          Text("Mark due")
        }
        Button(
          onClick = {
            editingCode = dose.code
            doseDate = formatMchDate(record?.administeredAt ?: System.currentTimeMillis())
            batch = record?.batchNumber.orEmpty()
            facility = record?.facility.orEmpty()
            notes = record?.notes.orEmpty()
            shareWithAsha = record?.shareWithAsha == true
          },
          modifier = Modifier.weight(1f).heightIn(min = 48.dp)
        ) {
          Text("Record dose")
        }
      }

      if (editingCode == dose.code) {
        Spacer(Modifier.height(8.dp))
        MchField("Administered on (DD/MM/YYYY)", doseDate, { doseDate = it })
        MchField("Batch number", batch, { batch = it })
        MchField("Facility", facility, { facility = it })
        MchField("Notes", notes, { notes = it })
        MchShareToggle(shareWithAsha) { shareWithAsha = it }
        MchActionButton(
          text = "Save administered dose",
          onClick = {
            val administeredAt = parseMchDate(doseDate)
            if (administeredAt == null) {
              onError("Enter the dose date as DD/MM/YYYY.")
              return@MchActionButton
            }
            onSave(
              (record ?: VaccinationRecord()).copy(
                patientUid = selectedChild.patientUid,
                guardianUid = selectedChild.guardianUid,
                childProfileId = selectedChild.id,
                vaccineCode = dose.code,
                label = dose.label,
                windowLabel = dose.windowLabel,
                dueAt = dueAt,
                administeredAt = administeredAt,
                status = MchStatus.ADMINISTERED,
                batchNumber = batch.trim().ifBlank { null },
                facility = facility.trim(),
                notes = notes.trim(),
                shareWithAsha = shareWithAsha
              )
            )
            editingCode = null
          }
        )
      }
      Spacer(Modifier.height(16.dp))
    }
  }
}

@Composable
private fun MchGrowthTab(
  children: List<ChildProfile>,
  records: List<GrowthRecord>,
  onSave: (GrowthRecord) -> Unit,
  onError: (String) -> Unit
) {
  var selectedChildId by remember { mutableStateOf(children.firstOrNull()?.id.orEmpty()) }
  var measuredDate by remember { mutableStateOf(formatMchDate(System.currentTimeMillis())) }
  var weight by remember { mutableStateOf("") }
  var height by remember { mutableStateOf("") }
  var head by remember { mutableStateOf("") }
  var notes by remember { mutableStateOf("") }
  var shareWithAsha by remember { mutableStateOf(false) }

  LaunchedEffect(children.map { it.id }) {
    if (children.none { it.id == selectedChildId }) {
      selectedChildId = children.firstOrNull()?.id.orEmpty()
    }
  }

  val selectedChild = children.firstOrNull { it.id == selectedChildId }
  if (selectedChild == null) {
    MchStateMessage("Add a child profile in the Profile tab to record growth measurements.")
    return
  }

  val childRecords = records.filter { it.childProfileId == selectedChild.id }

  MchCard(title = "Growth measurements", subtitle = "Record what you measured. Values are not a diagnosis.") {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      children.forEach { child ->
        FilterChip(
          selected = child.id == selectedChildId,
          onClick = { selectedChildId = child.id },
          label = { Text(child.fullName) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
          ),
          modifier = Modifier.heightIn(min = 48.dp)
        )
      }
    }
    Spacer(Modifier.height(12.dp))
    MchField("Measured on (DD/MM/YYYY)", measuredDate, { measuredDate = it })
    MchField("Weight in kg", weight, { weight = it })
    MchField("Height in cm", height, { height = it })
    MchField("Head circumference in cm", head, { head = it })
    MchField("Notes", notes, { notes = it })
    MchShareToggle(shareWithAsha) { shareWithAsha = it }
    Spacer(Modifier.height(8.dp))
    MchActionButton(
      text = "Save measurement",
      onClick = {
        val measuredAt = parseMchDate(measuredDate)
        if (measuredAt == null) {
          onError("Enter the measurement date as DD/MM/YYYY.")
          return@MchActionButton
        }
        if (weight.isBlank() && height.isBlank() && head.isBlank()) {
          onError("Enter at least one measurement.")
          return@MchActionButton
        }
        onSave(
          GrowthRecord(
            patientUid = selectedChild.patientUid,
            guardianUid = selectedChild.guardianUid,
            childProfileId = selectedChild.id,
            measuredAt = measuredAt,
            weightKg = weight.toDoubleOrNull(),
            heightCm = height.toDoubleOrNull(),
            headCircumferenceCm = head.toDoubleOrNull(),
            notes = notes.trim(),
            shareWithAsha = shareWithAsha
          )
        )
        weight = ""
        height = ""
        head = ""
        notes = ""
      }
    )
  }

  Spacer(Modifier.height(12.dp))
  MchCard(title = "Measurement history") {
    if (childRecords.isEmpty()) {
      MchStateMessage("No growth measurements saved for ${selectedChild.fullName} yet.")
    } else {
      childRecords.take(8).forEach { record ->
        Text(formatMchDate(record.measuredAt), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        Text(
          listOfNotNull(
            record.weightKg?.let { "Weight $it kg" },
            record.heightCm?.let { "Height $it cm" },
            record.headCircumferenceCm?.let { "Head $it cm" }
          ).joinToString("  |  ").ifBlank { "No values recorded" },
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (record.notes.isNotBlank()) {
          Text(record.notes, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
        }
        Spacer(Modifier.height(8.dp))
      }
    }
  }
}
