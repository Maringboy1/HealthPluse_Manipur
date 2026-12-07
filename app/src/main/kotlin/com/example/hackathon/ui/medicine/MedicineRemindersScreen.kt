package com.example.hackathon.ui.medicine

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
<<<<<<< HEAD
import com.example.hackathon.ui.shared.assetFileUri
=======
>>>>>>> origin/main
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material3.AlertDialog
<<<<<<< HEAD
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
=======
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
>>>>>>> origin/main
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
<<<<<<< HEAD
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
=======
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
>>>>>>> origin/main
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import com.example.hackathon.R
import com.example.hackathon.data.HealthDataManager
import com.example.hackathon.data.MedicineReminderManager
import com.example.hackathon.data.localization.LocaleManager
import com.example.hackathon.data.model.MedicineReminder
import com.example.hackathon.data.model.MedicineReminderAction
import com.example.hackathon.data.model.MedicineReminderEvent
import com.example.hackathon.data.permission.PermissionManager
import com.example.hackathon.ui.animation.scrollReveal
import com.example.hackathon.ui.shared.HealthDangerButton
import com.example.hackathon.ui.shared.HealthPrimaryButton
import com.example.hackathon.ui.shared.HealthSecondaryButton
import com.example.hackathon.ui.shared.HealthSectionHeader
import com.example.hackathon.ui.shared.HealthStatusPill
import com.example.hackathon.ui.shared.HealthSurfaceCard
import com.example.hackathon.ui.shared.HealthTone
import com.example.hackathon.ui.shared.ModernScreenHeader
import com.example.hackathon.ui.shared.SpeakerGifButton
import com.example.hackathon.ui.theme.AppRadius
import com.example.hackathon.ui.theme.AppSpacing
import com.example.hackathon.ui.theme.AppTouchTarget
import com.example.hackathon.ui.theme.LocalHealthColors
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

@Composable
fun MedicineRemindersScreen(
  onBackClick: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
<<<<<<< HEAD
=======
  val gifImageLoader = remember(context) {
    ImageLoader.Builder(context)
      .components { add(GifDecoder.Factory()) }
      .build()
  }
>>>>>>> origin/main
  val lifecycleOwner = LocalLifecycleOwner.current
  val patient by HealthDataManager.patientProfile.collectAsState()
  val patientId = patient.uid.ifBlank { "local-device" }
  val medicines = remember { mutableStateListOf<MedicineReminder>() }
  val history = remember { mutableStateListOf<MedicineReminderEvent>() }

  var showAddDialog by remember { mutableStateOf(false) }
  var reminderToDelete by remember { mutableStateOf<MedicineReminder?>(null) }
  var eventToDelete by remember { mutableStateOf<MedicineReminderEvent?>(null) }
  var showClearHistoryDialog by remember { mutableStateOf(false) }
  var medicineName by remember { mutableStateOf("") }
  var prescribedDose by remember { mutableStateOf("") }
  var instructions by remember { mutableStateOf("") }
<<<<<<< HEAD
  var timesPerDay by remember { mutableIntStateOf(1) }
  val doseHours = remember { mutableStateListOf(8, 13, 18, 21) }
  val doseMinutes = remember { mutableStateListOf(0, 0, 0, 0) }
  val doseTimeChosen = remember { mutableStateListOf(false, false, false, false) }
  var foodTiming by remember { mutableStateOf("After food") }
  var courseDays by remember { mutableIntStateOf(0) }
=======
  var selectedHour by remember { mutableIntStateOf(8) }
  var selectedMinute by remember { mutableIntStateOf(0) }
  var timeSelected by remember { mutableStateOf(false) }
>>>>>>> origin/main

  fun refreshReminders() {
    medicines.clear()
    medicines.addAll(MedicineReminderManager.loadReminders(context, patientId))
    history.clear()
    history.addAll(MedicineReminderManager.loadHistory(context, patientId).take(12))
  }

  LaunchedEffect(patientId) {
    refreshReminders()
    MedicineReminderManager.scheduleAll(context, patientId)
  }

  DisposableEffect(lifecycleOwner, patientId) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) refreshReminders()
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  val notificationPermissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) { granted ->
    if (granted) {
      MedicineReminderManager.scheduleAll(context, patientId)
    } else {
      Toast.makeText(
        context,
        "Reminder saved. Allow notifications in Settings to receive alerts.",
        Toast.LENGTH_LONG
      ).show()
    }
  }

  val exactAlarmPermissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.StartActivityForResult()
  ) {
    MedicineReminderManager.scheduleAll(context, patientId)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
      !PermissionManager.hasNotificationPermission(context)
    ) {
      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  fun beginAddingReminder() {
    medicineName = ""
    prescribedDose = ""
    instructions = ""
<<<<<<< HEAD
    val defaultHours = listOf(8, 13, 18, 21)
    doseHours.indices.forEach { index ->
      doseHours[index] = defaultHours[index]
      doseMinutes[index] = 0
      doseTimeChosen[index] = false
    }
    timesPerDay = 1
    foodTiming = "After food"
    courseDays = 0
=======
    selectedHour = 8
    selectedMinute = 0
    timeSelected = false
>>>>>>> origin/main
    showAddDialog = true
  }

  fun saveReminder() {
    val trimmedName = medicineName.trim()
<<<<<<< HEAD
    val trimmedDose = prescribedDose.trim()
    val allTimesChosen = (0 until timesPerDay).all { doseTimeChosen[it] }
    if (trimmedName.isBlank() || trimmedDose.isBlank() || !allTimesChosen) return
    val minutes = (0 until timesPerDay)
      .map { doseHours[it] * 60 + doseMinutes[it] }
      .sorted()
    if (minutes.distinct().size != timesPerDay) {
      Toast.makeText(context, "Choose a different time for each dose.", Toast.LENGTH_SHORT).show()
      return
    }
    val first = minutes.first()
    val reminder = MedicineReminder(
      id = UUID.randomUUID().toString(),
      name = trimmedName,
      prescribedDose = trimmedDose,
      instructions = instructions.trim(),
      hour = first / 60,
      minute = first % 60,
      doseTimes = minutes.drop(1),
      foodTiming = foodTiming,
      courseDays = courseDays,
      startedAt = System.currentTimeMillis()
=======
    if (trimmedName.isBlank() || !timeSelected) return
    val reminder = MedicineReminder(
      id = UUID.randomUUID().toString(),
      name = trimmedName,
      prescribedDose = prescribedDose.trim(),
      instructions = instructions.trim(),
      hour = selectedHour,
      minute = selectedMinute
>>>>>>> origin/main
    )
    if (!MedicineReminderManager.saveReminder(context, patientId, reminder)) {
      Toast.makeText(context, "Could not save this reminder. Please try again.", Toast.LENGTH_LONG).show()
      return
    }
    MedicineReminderManager.scheduleAll(context, patientId)
    refreshReminders()
    showAddDialog = false
<<<<<<< HEAD
    Toast.makeText(
      context,
      "Reminder saved for ${if (timesPerDay == 1) "1 time" else "$timesPerDay times"} a day.",
      Toast.LENGTH_SHORT
    ).show()
=======
    Toast.makeText(context, "Daily reminder saved.", Toast.LENGTH_SHORT).show()
>>>>>>> origin/main
    if (!PermissionManager.hasExactAlarmPermission(context)) {
      Toast.makeText(
        context,
        "Allow Alarms & reminders so medicine alarms sound at the set time.",
        Toast.LENGTH_LONG
      ).show()
      val settingsIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
      } else {
        Intent(
          Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
          Uri.parse("package:${context.packageName}")
        )
      }
      exactAlarmPermissionLauncher.launch(settingsIntent)
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
      !PermissionManager.hasNotificationPermission(context)
    ) {
      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }

  val takenCount = medicines.count { MedicineReminderManager.wasTakenToday(context, patientId, it.id) }
  val todayProgress = if (medicines.isEmpty()) 0f else takenCount.toFloat() / medicines.size

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    ModernScreenHeader(
      title = "Medicines",
      subtitle = if (medicines.isEmpty()) {
        "Add your first reminder"
<<<<<<< HEAD
      } else if (takenCount == medicines.size) {
        "All ${medicines.size} taken today"
      } else {
        "$takenCount of ${medicines.size} taken today"
=======
      } else {
        "${medicines.size} daily · $takenCount taken"
>>>>>>> origin/main
      },
      onBack = onBackClick,
      actions = {
        SpeakerGifButton(
          onClick = {
            val spokenSchedule = if (medicines.isEmpty()) {
              "No medication schedule has been added."
            } else {
              "Your medicine reminders: " + medicines.joinToString(". ") {
<<<<<<< HEAD
                val times = it.allDoseMinutes.joinToString(" and ") { minutes ->
                  formatReminderTime(context, minutes / 60, minutes % 60)
                }
                val food = it.foodTiming.takeIf(String::isNotBlank)?.let { timing -> ", $timing" }.orEmpty()
                "${it.name} at $times$food"
=======
                "${it.name}, ${formatReminderTime(context, it.hour, it.minute)}"
>>>>>>> origin/main
              }
            }
            LocaleManager.speakAloud(context, spokenSchedule, R.raw.welcome_en)
          },
          contentDescription = "Listen to schedule"
        )
<<<<<<< HEAD
        Surface(
          onClick = { beginAddingReminder() },
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.primary,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
          modifier = Modifier.size(AppTouchTarget.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Default.Add,
              contentDescription = "Add medicine",
              tint = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.size(26.dp)
            )
          }
        }
=======
        HealthSecondaryButton(
          text = "Add",
          onClick = { beginAddingReminder() },
          tonal = true,
          leadingIcon = Icons.Default.Add,
          modifier = Modifier.widthIn(min = 120.dp)
        )
>>>>>>> origin/main
      }
    )

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
<<<<<<< HEAD
        .weight(1f)
        .imePadding(),
=======
        .weight(1f),
>>>>>>> origin/main
      contentPadding = PaddingValues(
        start = AppSpacing.lg,
        end = AppSpacing.lg,
        top = AppSpacing.md,
        bottom = 96.dp
      ),
      verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
    ) {
      if (medicines.isNotEmpty()) {
        item {
<<<<<<< HEAD
          MedicineTodayOverview(
            takenCount = takenCount,
            totalCount = medicines.size,
            progress = todayProgress,
            modifier = Modifier.scrollReveal()
          )
=======
          HealthSurfaceCard(
            modifier = Modifier.scrollReveal(),
            tonalElevation = 0.dp
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Today",
                style = MaterialTheme.typography.titleMedium
              )
              HealthStatusPill(
                text = if (takenCount == medicines.size) {
                  "All taken"
                } else {
                  "$takenCount of ${medicines.size} taken"
                },
                tone = if (takenCount == medicines.size) HealthTone.SUCCESS else HealthTone.INFO
              )
            }
            Spacer(modifier = Modifier.height(AppSpacing.md))
            LinearProgressIndicator(
              progress = { todayProgress.coerceIn(0f, 1f) },
              modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(percent = 50)),
              color = LocalHealthColors.current.success,
              trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            Spacer(modifier = Modifier.height(AppSpacing.sm))
            Text(
              text = "Mark each reminder when it is taken. Progress is stored on this device.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
>>>>>>> origin/main
        }

        item {
          HealthSectionHeader(
            title = "Daily schedule",
            subtitle = "Your repeating medicine times"
          )
        }

        items(medicines, key = { it.id }) { reminder ->
          val isTakenToday = MedicineReminderManager.wasTakenToday(context, patientId, reminder.id)
          MedicineReminderCard(
            reminder = reminder,
            isTakenToday = isTakenToday,
            formattedTime = formatReminderTime(context, reminder.hour, reminder.minute),
<<<<<<< HEAD
            allTimesText = reminder.allDoseMinutes.joinToString(" · ") { minutes ->
              formatReminderTime(context, minutes / 60, minutes % 60)
            },
            onListen = {
              val doseText = reminder.prescribedDose.takeIf(String::isNotBlank)
                ?.let { " Dose as entered: $it." }.orEmpty()
              val foodText = reminder.foodTiming.takeIf(String::isNotBlank)
                ?.let { " Take $it." }.orEmpty()
              val courseText = if (reminder.courseDays > 0) {
                " Course length ${reminder.courseDays} days."
              } else {
                ""
              }
              val instructionText = reminder.instructions.takeIf(String::isNotBlank)
                ?.let { " $it" }.orEmpty()
              val timesText = reminder.allDoseMinutes.joinToString(" and ") { minutes ->
                formatReminderTime(context, minutes / 60, minutes % 60)
              }
              LocaleManager.speakAloud(
                context,
                "${patient.name.ifBlank { "Patient" }}, your scheduled reminder is ${reminder.name} at $timesText.$doseText$foodText$courseText$instructionText",
=======
            onListen = {
              val doseText = reminder.prescribedDose.takeIf(String::isNotBlank)
                ?.let { " Dose as entered: $it." }.orEmpty()
              val instructionText = reminder.instructions.takeIf(String::isNotBlank)
                ?.let { " $it" }.orEmpty()
              LocaleManager.speakAloud(
                context,
                "${patient.name.ifBlank { "Patient" }}, your scheduled reminder is ${reminder.name} at ${formatReminderTime(context, reminder.hour, reminder.minute)}.$doseText$instructionText",
>>>>>>> origin/main
                R.raw.med_reminder_alarm
              )
            },
            onSnooze = {
              MedicineReminderManager.snooze(context, patientId, reminder.id)
              refreshReminders()
              Toast.makeText(context, "Reminder snoozed for 10 minutes.", Toast.LENGTH_SHORT).show()
            },
            onMarkTaken = {
              MedicineReminderManager.markTaken(context, patientId, reminder.id)
              refreshReminders()
            },
            onDelete = { reminderToDelete = reminder }
          )
        }
      } else {
        item {
          EmptyMedicinesCard(
            modifier = Modifier.scrollReveal(),
<<<<<<< HEAD
=======
            imageLoader = gifImageLoader,
>>>>>>> origin/main
            onAdd = { beginAddingReminder() }
          )
        }
      }

      if (history.isNotEmpty()) {
        item {
          HealthSectionHeader(
            title = "Activity",
            subtitle = "Recent taken and snoozed reminders",
            actionLabel = "Clear all",
            onAction = { showClearHistoryDialog = true }
          )
        }
        items(
          items = history,
          key = { "${it.reminderId}:${it.action}:${it.timestamp}" }
        ) { event ->
          MedicineActivityRow(
            event = event,
            onDelete = { eventToDelete = event }
          )
        }
      }
    }
  }

  if (showAddDialog) {
    AlertDialog(
      onDismissRequest = { showAddDialog = false },
      title = {
        Text(
          text = "Add medicine",
          fontFamily = ModernDisplayFontFamily,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold
        )
      },
      text = {
        Column(
          modifier = Modifier
<<<<<<< HEAD
            .heightIn(max = 540.dp)
=======
            .heightIn(max = 420.dp)
>>>>>>> origin/main
            .verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
        ) {
          Text(
            text = "Use the dose from your care instructions.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          OutlinedTextField(
            shape = RoundedCornerShape(AppRadius.control),
            value = medicineName,
            onValueChange = { medicineName = it },
            label = { Text("Medicine name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          OutlinedTextField(
            shape = RoundedCornerShape(AppRadius.control),
            value = prescribedDose,
            onValueChange = { prescribedDose = it },
<<<<<<< HEAD
            label = { Text(stringResource(R.string.dose_required)) },
            supportingText = { Text(stringResource(R.string.dose_required_helper)) },
            isError = prescribedDose.isBlank(),
=======
            label = { Text("Dose (optional)") },
>>>>>>> origin/main
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          OutlinedTextField(
            shape = RoundedCornerShape(AppRadius.control),
            value = instructions,
            onValueChange = { instructions = it },
            label = { Text("Instructions (optional)") },
            modifier = Modifier.fillMaxWidth()
          )
<<<<<<< HEAD

          Text(
            text = "Take how many times a day",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
          ) {
            listOf(1, 2, 3, 4).forEach { count ->
              MedicineChoiceChip(
                label = "${count}×",
                selected = timesPerDay == count,
                onClick = { timesPerDay = count },
                modifier = Modifier.weight(1f)
              )
            }
          }

          repeat(timesPerDay) { index ->
            OutlinedButton(
              onClick = {
                TimePickerDialog(
                  context,
                  { _, hour, minute ->
                    doseHours[index] = hour
                    doseMinutes[index] = minute
                    doseTimeChosen[index] = true
                  },
                  doseHours[index],
                  doseMinutes[index],
                  android.text.format.DateFormat.is24HourFormat(context)
                ).show()
              },
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = AppTouchTarget.dp),
              shape = RoundedCornerShape(AppRadius.control)
            ) {
              Icon(
                imageVector = Icons.Default.Alarm,
                contentDescription = null,
                modifier = Modifier.size(17.dp)
              )
              Spacer(modifier = Modifier.width(AppSpacing.sm))
              Text(
                text = if (doseTimeChosen[index]) {
                  "Dose ${index + 1}: ${formatReminderTime(context, doseHours[index], doseMinutes[index])}"
                } else {
                  "Dose ${index + 1}: choose time"
                }
              )
            }
          }

          Text(
            text = "Food timing",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
          ) {
            MedicineChoiceChip(
              label = "Before food",
              selected = foodTiming == "Before food",
              onClick = { foodTiming = "Before food" },
              modifier = Modifier.weight(1f)
            )
            MedicineChoiceChip(
              label = "After food",
              selected = foodTiming == "After food",
              onClick = { foodTiming = "After food" },
              modifier = Modifier.weight(1f)
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
          ) {
            MedicineChoiceChip(
              label = "With food",
              selected = foodTiming == "With food",
              onClick = { foodTiming = "With food" },
              modifier = Modifier.weight(1f)
            )
            MedicineChoiceChip(
              label = "Anytime",
              selected = foodTiming == "Anytime",
              onClick = { foodTiming = "Anytime" },
              modifier = Modifier.weight(1f)
            )
          }

          Text(
            text = "Course length",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
          ) {
            listOf(0 to "Ongoing", 3 to "3 days", 7 to "7 days").forEach { (days, label) ->
              MedicineChoiceChip(
                label = label,
                selected = courseDays == days,
                onClick = { courseDays = days },
                modifier = Modifier.weight(1f)
              )
            }
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
          ) {
            listOf(14 to "14 days", 30 to "30 days").forEach { (days, label) ->
              MedicineChoiceChip(
                label = label,
                selected = courseDays == days,
                onClick = { courseDays = days },
                modifier = Modifier.weight(1f)
              )
            }
          }
=======
          OutlinedButton(
            onClick = {
              TimePickerDialog(
                context,
                { _, hour, minute ->
                  selectedHour = hour
                  selectedMinute = minute
                  timeSelected = true
                },
                selectedHour,
                selectedMinute,
                android.text.format.DateFormat.is24HourFormat(context)
              ).show()
            },
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = AppTouchTarget.dp),
            shape = RoundedCornerShape(AppRadius.control)
          ) {
            Icon(
              imageVector = Icons.Default.Alarm,
              contentDescription = null,
              modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(AppSpacing.sm))
            Text(
              text = if (timeSelected) {
                "Daily at ${formatReminderTime(context, selectedHour, selectedMinute)}"
              } else {
                "Choose time"
              }
            )
          }
>>>>>>> origin/main
        }
      },
      confirmButton = {
        HealthPrimaryButton(
          text = "Save",
          onClick = { saveReminder() },
<<<<<<< HEAD
          enabled = medicineName.isNotBlank() && prescribedDose.isNotBlank() &&
            (0 until timesPerDay).all { doseTimeChosen[it] },
=======
          enabled = medicineName.isNotBlank() && timeSelected,
>>>>>>> origin/main
          modifier = Modifier
        )
      },
      dismissButton = {
        TextButton(onClick = { showAddDialog = false }) {
          Text("Cancel")
        }
      }
    )
  }

  reminderToDelete?.let { reminder ->
    AlertDialog(
      onDismissRequest = { reminderToDelete = null },
      title = { Text("Remove reminder?") },
      text = { Text("Remove the daily reminder for ${reminder.name} and cancel its alerts?") },
      confirmButton = {
        HealthDangerButton(
          text = "Remove",
          onClick = {
            MedicineReminderManager.deleteReminder(context, patientId, reminder.id)
            reminderToDelete = null
            refreshReminders()
          },
          modifier = Modifier
        )
      },
      dismissButton = {
        TextButton(onClick = { reminderToDelete = null }) {
          Text("Cancel")
        }
      }
    )
  }

  eventToDelete?.let { event ->
    AlertDialog(
      onDismissRequest = { eventToDelete = null },
      title = { Text("Delete activity?") },
      text = { Text("Remove this entry from Activity?") },
      confirmButton = {
        HealthDangerButton(
          text = "Delete",
          onClick = {
            MedicineReminderManager.deleteHistoryEvent(context, patientId, event)
            eventToDelete = null
            refreshReminders()
          },
          modifier = Modifier
        )
      },
      dismissButton = {
        TextButton(onClick = { eventToDelete = null }) {
          Text("Cancel")
        }
      }
    )
  }

  if (showClearHistoryDialog) {
    AlertDialog(
      onDismissRequest = { showClearHistoryDialog = false },
      title = { Text("Clear Activity?") },
      text = { Text("Remove all medicine activity history?") },
      confirmButton = {
        HealthDangerButton(
          text = "Clear",
          onClick = {
            MedicineReminderManager.clearHistory(context, patientId)
            showClearHistoryDialog = false
            refreshReminders()
          },
          modifier = Modifier
        )
      },
      dismissButton = {
        TextButton(onClick = { showClearHistoryDialog = false }) {
          Text("Cancel")
        }
      }
    )
  }
}

@Composable
<<<<<<< HEAD
private fun MedicineTodayOverview(
  takenCount: Int,
  totalCount: Int,
  progress: Float,
  modifier: Modifier = Modifier
) {
  val health = LocalHealthColors.current
  val allTaken = totalCount > 0 && takenCount >= totalCount
  val remaining = (totalCount - takenCount).coerceAtLeast(0)

  Box(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(AppRadius.section))
      .background(
        Brush.linearGradient(
          colors = listOf(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.secondaryContainer
          )
        )
      )
      .padding(AppSpacing.lg)
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
          progress = { progress.coerceIn(0f, 1f) },
          modifier = Modifier.fillMaxSize(),
          color = if (allTaken) health.success else MaterialTheme.colorScheme.primary,
          trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
          strokeWidth = 6.dp
        )
        Text(
          text = "$takenCount/$totalCount",
          fontFamily = ModernDisplayFontFamily,
          fontWeight = FontWeight.Bold,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface
        )
      }
      Spacer(Modifier.width(AppSpacing.lg))
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)
      ) {
        Text(
          text = "Today's medicines",
          fontFamily = ModernDisplayFontFamily,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = if (allTaken) {
            "All doses taken. Keep it up."
          } else {
            "$remaining ${if (remaining == 1) "dose" else "doses"} left today."
          },
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(AppSpacing.xs))
        HealthStatusPill(
          text = if (allTaken) "All taken" else "$takenCount of $totalCount taken",
          tone = if (allTaken) HealthTone.SUCCESS else HealthTone.INFO
        )
      }
    }
  }
}

@Composable
private fun EmptyMedicinesCard(
  modifier: Modifier = Modifier,
  onAdd: () -> Unit
) {
  val context = LocalContext.current
  val imageLoader = remember(context) {
    ImageLoader.Builder(context).components { add(GifDecoder.Factory()) }.build()
  }
=======
private fun EmptyMedicinesCard(
  modifier: Modifier = Modifier,
  imageLoader: ImageLoader,
  onAdd: () -> Unit
) {
>>>>>>> origin/main
  HealthSurfaceCard(modifier = modifier, tonalElevation = 0.dp) {
    Column(
      modifier = Modifier.fillMaxWidth(),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Box(
        modifier = Modifier
          .size(56.dp)
          .clip(RoundedCornerShape(AppRadius.control))
          .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
      ) {
        AsyncImage(
<<<<<<< HEAD
          model = assetFileUri("gif_files", "medicine.gif"),
=======
          model = "file:///android_asset/medicine.gif",
>>>>>>> origin/main
          contentDescription = null,
          imageLoader = imageLoader,
          contentScale = ContentScale.Fit,
          modifier = Modifier.size(36.dp)
        )
      }
      Spacer(modifier = Modifier.height(AppSpacing.md))
      Text(
        text = "No medicines added",
        fontFamily = ModernDisplayFontFamily,
        style = MaterialTheme.typography.titleMedium,
<<<<<<< HEAD
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center
=======
        fontWeight = FontWeight.Bold
>>>>>>> origin/main
      )
      Text(
        text = "Add a medicine and time to build your daily schedule.",
        style = MaterialTheme.typography.bodySmall,
<<<<<<< HEAD
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = AppSpacing.xs, start = AppSpacing.md, end = AppSpacing.md)
=======
        color = MaterialTheme.colorScheme.onSurfaceVariant
>>>>>>> origin/main
      )
      Spacer(modifier = Modifier.height(AppSpacing.lg))
      HealthPrimaryButton(
        text = "Add medicine",
        onClick = onAdd,
<<<<<<< HEAD
        leadingContent = {
          AsyncImage(
            model = assetFileUri("", "add_medicine.png"),
            contentDescription = null,
            imageLoader = imageLoader,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(18.dp)
          )
        },
        modifier = Modifier.fillMaxWidth(0.8f)
      )
    }
  }
}

@Composable
private fun MedicineChoiceChip(
  label: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    onClick = onClick,
    modifier = modifier.heightIn(min = 40.dp),
    shape = RoundedCornerShape(AppRadius.control),
    color = if (selected) {
      MaterialTheme.colorScheme.primary
    } else {
      MaterialTheme.colorScheme.surface
    },
    contentColor = if (selected) {
      MaterialTheme.colorScheme.onPrimary
    } else {
      MaterialTheme.colorScheme.onSurface
    },
    border = BorderStroke(
      1.dp,
      if (selected) {
        MaterialTheme.colorScheme.primary
      } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
      }
    )
  ) {
    Box(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
=======
        leadingIcon = Icons.Default.Add,
        modifier = Modifier.fillMaxWidth(0.7f)
>>>>>>> origin/main
      )
    }
  }
}

@Composable
private fun MedicineReminderCard(
  reminder: MedicineReminder,
  isTakenToday: Boolean,
  formattedTime: String,
<<<<<<< HEAD
  allTimesText: String,
=======
>>>>>>> origin/main
  onListen: () -> Unit,
  onSnooze: () -> Unit,
  onMarkTaken: () -> Unit,
  onDelete: () -> Unit
) {
  val health = LocalHealthColors.current
  val detail = listOfNotNull(
    reminder.prescribedDose.takeIf(String::isNotBlank)?.let { "Dose $it" },
<<<<<<< HEAD
    allTimesText.takeIf { reminder.timesPerDay > 1 },
    reminder.foodTiming.takeIf(String::isNotBlank),
    if (reminder.courseDays > 0) "${reminder.courseDays}-day course" else "Ongoing course",
=======
>>>>>>> origin/main
    reminder.instructions.takeIf(String::isNotBlank)
  ).joinToString(" · ")

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(AppRadius.card)),
    shape = RoundedCornerShape(AppRadius.card),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
    tonalElevation = 0.dp
  ) {
    Column(
      modifier = Modifier.padding(AppSpacing.lg),
      verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
    ) {
      Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Surface(
          shape = RoundedCornerShape(AppRadius.control),
          color = if (isTakenToday) health.successContainer else MaterialTheme.colorScheme.primaryContainer
        ) {
          Column(modifier = Modifier.padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm)) {
            Text(
              text = formattedTime,
              fontFamily = ModernDisplayFontFamily,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = if (isTakenToday) health.onSuccessContainer else MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
<<<<<<< HEAD
              text = if (reminder.timesPerDay > 1) "${reminder.timesPerDay}× daily" else "Daily",
=======
              text = "Daily",
>>>>>>> origin/main
              style = MaterialTheme.typography.labelSmall,
              color = if (isTakenToday) health.onSuccessContainer else MaterialTheme.colorScheme.onPrimaryContainer
            )
          }
        }
        Spacer(modifier = Modifier.width(AppSpacing.md))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = reminder.name,
            fontFamily = ModernDisplayFontFamily,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
          )
          if (detail.isNotBlank()) {
            Text(
              text = detail,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(top = AppSpacing.xs)
            )
          }
          Spacer(modifier = Modifier.height(AppSpacing.sm))
          HealthStatusPill(
            text = if (isTakenToday) "Taken today" else "Pending",
            tone = if (isTakenToday) HealthTone.SUCCESS else HealthTone.INFO
          )
        }
        IconButton(
          onClick = onDelete,
          modifier = Modifier.size(AppTouchTarget.dp)
        ) {
          Icon(
            imageVector = Icons.Default.DeleteOutline,
            contentDescription = "Remove ${reminder.name} reminder",
            tint = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
        ) {
          HealthSecondaryButton(
            text = "Listen",
            onClick = onListen,
            leadingIcon = Icons.AutoMirrored.Filled.VolumeUp,
            modifier = Modifier.weight(1f)
          )
          HealthSecondaryButton(
            text = "Snooze 10m",
            onClick = onSnooze,
            enabled = !isTakenToday,
            leadingIcon = Icons.Default.Snooze,
            modifier = Modifier.weight(1f)
          )
        }
        HealthPrimaryButton(
          text = if (isTakenToday) "Taken" else "Mark taken",
          onClick = onMarkTaken,
          enabled = !isTakenToday,
          leadingIcon = if (isTakenToday) Icons.Default.CheckCircle else Icons.Default.Check,
          modifier = Modifier.fillMaxWidth()
        )
      }
    }
  }
}

@Composable
private fun MedicineActivityRow(
  event: MedicineReminderEvent,
  onDelete: () -> Unit
) {
  val health = LocalHealthColors.current
  val isTaken = event.action == MedicineReminderAction.TAKEN
  val containerColor = if (isTaken) health.successContainer else MaterialTheme.colorScheme.primaryContainer
  val contentColor = if (isTaken) health.onSuccessContainer else MaterialTheme.colorScheme.onPrimaryContainer

  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(AppRadius.control)),
    shape = RoundedCornerShape(AppRadius.control),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
    tonalElevation = 0.dp
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(AppSpacing.md),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)
    ) {
      Surface(
        modifier = Modifier.size(40.dp),
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = if (isTaken) Icons.Default.CheckCircle else Icons.Default.Snooze,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
          )
        }
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "${event.medicineName} · ${if (isTaken) "Taken" else "Snoozed"}",
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = formatHistoryTimestamp(event.timestamp),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      IconButton(onClick = onDelete, modifier = Modifier.size(AppTouchTarget.dp)) {
        Icon(
          imageVector = Icons.Default.DeleteOutline,
          contentDescription = "Delete ${event.medicineName} activity",
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(20.dp)
        )
      }
    }
  }
}

private fun formatReminderTime(context: android.content.Context, hour: Int, minute: Int): String {
  val time = Calendar.getInstance().apply {
    set(Calendar.HOUR_OF_DAY, hour)
    set(Calendar.MINUTE, minute)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
  }.time
  return android.text.format.DateFormat.getTimeFormat(context).format(time)
}

private fun formatHistoryTimestamp(timestamp: Long): String =
  SimpleDateFormat("EEE, d MMM • h:mm a", Locale.getDefault()).format(Date(timestamp))
