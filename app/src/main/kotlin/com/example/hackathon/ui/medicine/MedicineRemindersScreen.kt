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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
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
  val gifImageLoader = remember(context) {
    ImageLoader.Builder(context)
      .components { add(GifDecoder.Factory()) }
      .build()
  }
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
  var selectedHour by remember { mutableIntStateOf(8) }
  var selectedMinute by remember { mutableIntStateOf(0) }
  var timeSelected by remember { mutableStateOf(false) }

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
    selectedHour = 8
    selectedMinute = 0
    timeSelected = false
    showAddDialog = true
  }

  fun saveReminder() {
    val trimmedName = medicineName.trim()
    if (trimmedName.isBlank() || !timeSelected) return
    val reminder = MedicineReminder(
      id = UUID.randomUUID().toString(),
      name = trimmedName,
      prescribedDose = prescribedDose.trim(),
      instructions = instructions.trim(),
      hour = selectedHour,
      minute = selectedMinute
    )
    if (!MedicineReminderManager.saveReminder(context, patientId, reminder)) {
      Toast.makeText(context, "Could not save this reminder. Please try again.", Toast.LENGTH_LONG).show()
      return
    }
    MedicineReminderManager.scheduleAll(context, patientId)
    refreshReminders()
    showAddDialog = false
    Toast.makeText(context, "Daily reminder saved.", Toast.LENGTH_SHORT).show()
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
      } else {
        "${medicines.size} daily · $takenCount taken"
      },
      onBack = onBackClick,
      actions = {
        SpeakerGifButton(
          onClick = {
            val spokenSchedule = if (medicines.isEmpty()) {
              "No medication schedule has been added."
            } else {
              "Your medicine reminders: " + medicines.joinToString(". ") {
                "${it.name}, ${formatReminderTime(context, it.hour, it.minute)}"
              }
            }
            LocaleManager.speakAloud(context, spokenSchedule, R.raw.welcome_en)
          },
          contentDescription = "Listen to schedule"
        )
        HealthSecondaryButton(
          text = "Add",
          onClick = { beginAddingReminder() },
          tonal = true,
          leadingIcon = Icons.Default.Add,
          modifier = Modifier.widthIn(min = 120.dp)
        )
      }
    )

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .weight(1f),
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
            onListen = {
              val doseText = reminder.prescribedDose.takeIf(String::isNotBlank)
                ?.let { " Dose as entered: $it." }.orEmpty()
              val instructionText = reminder.instructions.takeIf(String::isNotBlank)
                ?.let { " $it" }.orEmpty()
              LocaleManager.speakAloud(
                context,
                "${patient.name.ifBlank { "Patient" }}, your scheduled reminder is ${reminder.name} at ${formatReminderTime(context, reminder.hour, reminder.minute)}.$doseText$instructionText",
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
            imageLoader = gifImageLoader,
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
            .heightIn(max = 420.dp)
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
            label = { Text("Dose (optional)") },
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
        }
      },
      confirmButton = {
        HealthPrimaryButton(
          text = "Save",
          onClick = { saveReminder() },
          enabled = medicineName.isNotBlank() && timeSelected,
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
private fun EmptyMedicinesCard(
  modifier: Modifier = Modifier,
  imageLoader: ImageLoader,
  onAdd: () -> Unit
) {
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
          model = "file:///android_asset/medicine.gif",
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
        fontWeight = FontWeight.Bold
      )
      Text(
        text = "Add a medicine and time to build your daily schedule.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Spacer(modifier = Modifier.height(AppSpacing.lg))
      HealthPrimaryButton(
        text = "Add medicine",
        onClick = onAdd,
        leadingIcon = Icons.Default.Add,
        modifier = Modifier.fillMaxWidth(0.7f)
      )
    }
  }
}

@Composable
private fun MedicineReminderCard(
  reminder: MedicineReminder,
  isTakenToday: Boolean,
  formattedTime: String,
  onListen: () -> Unit,
  onSnooze: () -> Unit,
  onMarkTaken: () -> Unit,
  onDelete: () -> Unit
) {
  val health = LocalHealthColors.current
  val detail = listOfNotNull(
    reminder.prescribedDose.takeIf(String::isNotBlank)?.let { "Dose $it" },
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
              text = "Daily",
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
