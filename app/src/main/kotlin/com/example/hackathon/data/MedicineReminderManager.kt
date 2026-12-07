package com.example.hackathon.data

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

import com.example.hackathon.data.model.MedicineReminder
import com.example.hackathon.data.model.MedicineReminderAction
import com.example.hackathon.data.model.MedicineReminderEvent
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

object MedicineReminderManager {
  private const val PREFERENCES_NAME = "healthpulse_medicine_reminders"
  private const val CHANNEL_ID = "medicine_alarms_v2"
  private const val SNOOZE_MINUTES = 10L
  private const val MAX_HISTORY_ITEMS = 500
  private const val TAG = "MedicineReminderManager"
  private val ALARM_VIBRATION = longArrayOf(0, 700, 300, 700, 300, 1000)

  internal const val ACTION_DAILY_REMINDER = "com.example.hackathon.action.MEDICINE_DAILY_REMINDER"
  internal const val ACTION_SNOOZE_REMINDER = "com.example.hackathon.action.MEDICINE_SNOOZE_REMINDER"
  internal const val ACTION_MARK_TAKEN = "com.example.hackathon.action.MEDICINE_MARK_TAKEN"
  internal const val ACTION_SNOOZE = "com.example.hackathon.action.MEDICINE_SNOOZE"
  internal const val EXTRA_PATIENT_ID = "medicine_patient_id"
  internal const val EXTRA_REMINDER_ID = "medicine_reminder_id"

  private fun preferences(context: Context) =
    context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

  private fun scopedPatientId(patientId: String): String =
    patientId.trim().ifBlank { "local-device" }

  private fun remindersKey(patientId: String) = "${scopedPatientId(patientId)}:reminders"
  private fun historyKey(patientId: String) = "${scopedPatientId(patientId)}:history"

<<<<<<< HEAD
  private fun MedicineReminder.toJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("name", name)
    put("prescribedDose", prescribedDose)
    put("instructions", instructions)
    put("hour", hour)
    put("minute", minute)
    put("enabled", enabled)
    put("doseTimes", JSONArray().apply { doseTimes.forEach { put(it) } })
    put("foodTiming", foodTiming)
    put("courseDays", courseDays)
    put("startedAt", startedAt)
  }

=======
>>>>>>> origin/main
  fun loadReminders(context: Context, patientId: String): List<MedicineReminder> {
    val json = preferences(context).getString(remindersKey(patientId), "[]") ?: "[]"
    return runCatching {
      val array = JSONArray(json)
      buildList {
        for (index in 0 until array.length()) {
          val item = array.optJSONObject(index) ?: continue
          val reminder = MedicineReminder(
            id = item.optString("id"),
            name = item.optString("name"),
            prescribedDose = item.optString("prescribedDose"),
            instructions = item.optString("instructions"),
            hour = item.optInt("hour", -1),
            minute = item.optInt("minute", -1),
<<<<<<< HEAD
            enabled = item.optBoolean("enabled", true),
            doseTimes = item.optJSONArray("doseTimes")?.let { times ->
              buildList {
                for (timeIndex in 0 until times.length()) {
                  val minutes = times.optInt(timeIndex, -1)
                  if (minutes in 0 until 24 * 60) add(minutes)
                }
              }
            }.orEmpty(),
            foodTiming = item.optString("foodTiming"),
            courseDays = item.optInt("courseDays", 0),
            startedAt = item.optLong("startedAt", 0L)
=======
            enabled = item.optBoolean("enabled", true)
>>>>>>> origin/main
          )
          if (reminder.id.isNotBlank() && reminder.name.isNotBlank() &&
            reminder.hour in 0..23 && reminder.minute in 0..59
          ) {
            add(reminder)
          }
        }
      }
    }.getOrDefault(emptyList())
  }

  fun saveReminder(context: Context, patientId: String, reminder: MedicineReminder): Boolean {
    if (reminder.id.isBlank() || reminder.name.isBlank() ||
      reminder.hour !in 0..23 || reminder.minute !in 0..59
    ) return false

<<<<<<< HEAD
    val current = loadReminders(context, patientId)
    val previous = current.firstOrNull { it.id == reminder.id }
    val reminders = current.filterNot { it.id == reminder.id } + reminder
    val array = JSONArray().apply {
      reminders.forEach { item -> put(item.toJson()) }
    }
    val saved = preferences(context).edit()
      .putString(remindersKey(patientId), array.toString())
      .commit()
    // Clear alarms for any times that were removed or changed.
    if (saved && previous != null) cancelReminder(context, patientId, previous)
    return saved
  }

  fun deleteReminder(context: Context, patientId: String, reminderId: String) {
    val reminders = loadReminders(context, patientId)
    val target = reminders.firstOrNull { it.id == reminderId }
    val remaining = reminders.filterNot { it.id == reminderId }
    val array = JSONArray().apply {
      remaining.forEach { item -> put(item.toJson()) }
    }
    preferences(context).edit().putString(remindersKey(patientId), array.toString()).apply()
    if (target != null) {
      cancelReminder(context, patientId, target)
    } else {
      cancelSnooze(context, patientId, reminderId)
      NotificationManagerCompat.from(context).cancel(notificationId(patientId, reminderId))
    }
=======
    val reminders = loadReminders(context, patientId)
      .filterNot { it.id == reminder.id } + reminder
    val array = JSONArray().apply {
      reminders.forEach { item ->
        put(JSONObject().apply {
          put("id", item.id)
          put("name", item.name)
          put("prescribedDose", item.prescribedDose)
          put("instructions", item.instructions)
          put("hour", item.hour)
          put("minute", item.minute)
          put("enabled", item.enabled)
        })
      }
    }
    return preferences(context).edit().putString(remindersKey(patientId), array.toString()).commit()
  }

  fun deleteReminder(context: Context, patientId: String, reminderId: String) {
    val reminders = loadReminders(context, patientId).filterNot { it.id == reminderId }
    val array = JSONArray().apply {
      reminders.forEach { item ->
        put(JSONObject().apply {
          put("id", item.id)
          put("name", item.name)
          put("prescribedDose", item.prescribedDose)
          put("instructions", item.instructions)
          put("hour", item.hour)
          put("minute", item.minute)
          put("enabled", item.enabled)
        })
      }
    }
    preferences(context).edit().putString(remindersKey(patientId), array.toString()).apply()
    cancelReminder(context, patientId, reminderId)
>>>>>>> origin/main
  }

  fun loadHistory(context: Context, patientId: String): List<MedicineReminderEvent> {
    val json = preferences(context).getString(historyKey(patientId), "[]") ?: "[]"
    return runCatching {
      val array = JSONArray(json)
      buildList {
        for (index in 0 until array.length()) {
          val item = array.optJSONObject(index) ?: continue
          val action = runCatching {
            MedicineReminderAction.valueOf(item.optString("action"))
          }.getOrNull() ?: continue
          val reminderId = item.optString("reminderId")
          val timestamp = item.optLong("timestamp", 0L)
          if (reminderId.isNotBlank() && timestamp > 0L) {
            add(
              MedicineReminderEvent(
                reminderId = reminderId,
                medicineName = item.optString("medicineName"),
                action = action,
                timestamp = timestamp
              )
            )
          }
        }
      }.sortedByDescending { it.timestamp }
    }.getOrDefault(emptyList())
  }

  fun deleteHistoryEvent(
    context: Context,
    patientId: String,
    event: MedicineReminderEvent
  ) {
    val retained = loadHistory(context, patientId).filterNot { it == event }
    saveHistory(context, patientId, retained)
  }

  fun clearHistory(context: Context, patientId: String) {
    preferences(context).edit().remove(historyKey(patientId)).apply()
  }

  fun wasTakenToday(context: Context, patientId: String, reminderId: String): Boolean {
    val today = localDayKey(System.currentTimeMillis())
    return loadHistory(context, patientId).any {
      it.reminderId == reminderId &&
        it.action == MedicineReminderAction.TAKEN &&
        localDayKey(it.timestamp) == today
    }
  }

  fun markTaken(context: Context, patientId: String, reminderId: String) {
    val reminder = loadReminders(context, patientId).firstOrNull { it.id == reminderId }
    if (reminder != null && !wasTakenToday(context, patientId, reminderId)) {
      recordEvent(
        context,
        patientId,
        MedicineReminderEvent(
          reminderId = reminder.id,
          medicineName = reminder.name,
          action = MedicineReminderAction.TAKEN,
          timestamp = System.currentTimeMillis()
        )
      )
    }
    cancelSnooze(context, patientId, reminderId)
    NotificationManagerCompat.from(context).cancel(notificationId(patientId, reminderId))
  }

  fun snooze(context: Context, patientId: String, reminderId: String) {
    val reminder = loadReminders(context, patientId).firstOrNull { it.id == reminderId } ?: return
    recordEvent(
      context,
      patientId,
      MedicineReminderEvent(
        reminderId = reminder.id,
        medicineName = reminder.name,
        action = MedicineReminderAction.SNOOZED,
        timestamp = System.currentTimeMillis()
      )
    )
    NotificationManagerCompat.from(context).cancel(notificationId(patientId, reminderId))
    scheduleSnooze(context, patientId, reminderId)
  }

  fun scheduleAll(context: Context, patientId: String) {
    ensureNotificationChannel(context)
    loadReminders(context, patientId).filter { it.enabled }.forEach {
      scheduleDaily(context, patientId, it)
    }
  }

  fun scheduleAllForDevice(context: Context) {
    ensureNotificationChannel(context)
    val prefs = preferences(context)
    prefs.all.keys
      .filter { it.endsWith(":reminders") }
      .map { it.removeSuffix(":reminders") }
      .distinct()
      .forEach { patientId -> scheduleAll(context, patientId) }
  }

  fun clearForPatient(context: Context, patientId: String) {
<<<<<<< HEAD
    loadReminders(context, patientId).forEach { cancelReminder(context, patientId, it) }
=======
    loadReminders(context, patientId).forEach { cancelReminder(context, patientId, it.id) }
>>>>>>> origin/main
    preferences(context).edit()
      .remove(remindersKey(patientId))
      .remove(historyKey(patientId))
      .apply()
  }

  private fun recordEvent(
    context: Context,
    patientId: String,
    event: MedicineReminderEvent
  ) {
    val retained = (listOf(event) + loadHistory(context, patientId)).take(MAX_HISTORY_ITEMS)
    saveHistory(context, patientId, retained)
  }

  private fun saveHistory(
    context: Context,
    patientId: String,
    events: List<MedicineReminderEvent>
  ) {
    val array = JSONArray().apply {
      events.forEach { item ->
        put(JSONObject().apply {
          put("reminderId", item.reminderId)
          put("medicineName", item.medicineName)
          put("action", item.action.name)
          put("timestamp", item.timestamp)
        })
      }
    }
    preferences(context).edit().putString(historyKey(patientId), array.toString()).apply()
  }

  private fun scheduleDaily(context: Context, patientId: String, reminder: MedicineReminder) {
<<<<<<< HEAD
    if (!reminder.enabled) return
    val now = System.currentTimeMillis()
    val courseEnd = if (reminder.courseDays > 0) {
      val start = reminder.startedAt.takeIf { it > 0L } ?: now
      start + reminder.courseDays * 24L * 60L * 60L * 1000L
    } else {
      Long.MAX_VALUE
    }
    if (now > courseEnd) return

    reminder.allDoseMinutes.forEach { minutes ->
      val nextTime = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, minutes / 60)
        set(Calendar.MINUTE, minutes % 60)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (timeInMillis <= now) add(Calendar.DAY_OF_YEAR, 1)
      }.timeInMillis
      armAlarm(context, patientId, reminder.id, ACTION_DAILY_REMINDER, nextTime, minutes)
    }
=======
    val nextTime = Calendar.getInstance().apply {
      set(Calendar.HOUR_OF_DAY, reminder.hour)
      set(Calendar.MINUTE, reminder.minute)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
      if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
    }.timeInMillis
    armAlarm(context, patientId, reminder.id, ACTION_DAILY_REMINDER, nextTime)
>>>>>>> origin/main
  }

  private fun scheduleSnooze(context: Context, patientId: String, reminderId: String) {
    val triggerAt = System.currentTimeMillis() + SNOOZE_MINUTES * 60_000L
    armAlarm(context, patientId, reminderId, ACTION_SNOOZE_REMINDER, triggerAt)
  }

  private fun armAlarm(
    context: Context,
    patientId: String,
    reminderId: String,
    action: String,
<<<<<<< HEAD
    triggerAt: Long,
    slot: Int = 0
  ) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val pendingIntent = broadcastPendingIntent(context, patientId, reminderId, action, slot) ?: return
=======
    triggerAt: Long
  ) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val pendingIntent = broadcastPendingIntent(context, patientId, reminderId, action) ?: return
>>>>>>> origin/main
    val canUseExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
    if (canUseExact) {
      alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
    } else {
      alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
    }
  }

  private fun cancelSnooze(context: Context, patientId: String, reminderId: String) {
    cancelAlarm(context, patientId, reminderId, ACTION_SNOOZE_REMINDER)
  }

<<<<<<< HEAD
  private fun cancelReminder(context: Context, patientId: String, reminder: MedicineReminder) {
    val slots = reminder.allDoseMinutes.ifEmpty { listOf(reminder.hour * 60 + reminder.minute) }
    slots.forEach { minutes ->
      cancelAlarm(context, patientId, reminder.id, ACTION_DAILY_REMINDER, minutes)
    }
    cancelSnooze(context, patientId, reminder.id)
    NotificationManagerCompat.from(context).cancel(notificationId(patientId, reminder.id))
  }

  private fun cancelAlarm(
    context: Context,
    patientId: String,
    reminderId: String,
    action: String,
    slot: Int = 0
  ) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val pendingIntent = broadcastPendingIntent(context, patientId, reminderId, action, slot) ?: return
=======
  private fun cancelReminder(context: Context, patientId: String, reminderId: String) {
    cancelAlarm(context, patientId, reminderId, ACTION_DAILY_REMINDER)
    cancelSnooze(context, patientId, reminderId)
    NotificationManagerCompat.from(context).cancel(notificationId(patientId, reminderId))
  }

  private fun cancelAlarm(context: Context, patientId: String, reminderId: String, action: String) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val pendingIntent = broadcastPendingIntent(context, patientId, reminderId, action) ?: return
>>>>>>> origin/main
    alarmManager.cancel(pendingIntent)
    pendingIntent.cancel()
  }

  private fun broadcastPendingIntent(
    context: Context,
    patientId: String,
    reminderId: String,
<<<<<<< HEAD
    action: String,
    slot: Int = 0
=======
    action: String
>>>>>>> origin/main
  ): PendingIntent? {
    val intent = Intent(context, MedicineReminderReceiver::class.java).apply {
      this.action = action
      putExtra(EXTRA_PATIENT_ID, scopedPatientId(patientId))
      putExtra(EXTRA_REMINDER_ID, reminderId)
    }
<<<<<<< HEAD
    val requestCode = requestCode(patientId, reminderId, action, slot)
=======
    val requestCode = requestCode(patientId, reminderId, action)
>>>>>>> origin/main
    return PendingIntent.getBroadcast(
      context,
      requestCode,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
  }

  private fun notificationActionPendingIntent(
    context: Context,
    patientId: String,
    reminderId: String,
    action: String
  ): PendingIntent {
    val intent = Intent(context, MedicineReminderReceiver::class.java).apply {
      this.action = action
      putExtra(EXTRA_PATIENT_ID, scopedPatientId(patientId))
      putExtra(EXTRA_REMINDER_ID, reminderId)
    }
    return PendingIntent.getBroadcast(
      context,
      requestCode(patientId, reminderId, action),
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
  }

  private fun notificationId(patientId: String, reminderId: String): Int =
    requestCode(patientId, reminderId, "notification")

<<<<<<< HEAD
  private fun requestCode(patientId: String, reminderId: String, action: String, slot: Int = 0): Int =
    "${scopedPatientId(patientId)}:$reminderId:$action:$slot".hashCode() and Int.MAX_VALUE
=======
  private fun requestCode(patientId: String, reminderId: String, action: String): Int =
    "${scopedPatientId(patientId)}:$reminderId:$action".hashCode() and Int.MAX_VALUE
>>>>>>> origin/main

  private fun localDayKey(timestamp: Long): String = Calendar.getInstance().apply {
    timeInMillis = timestamp
  }.let {
    "${it.get(Calendar.YEAR)}-${it.get(Calendar.DAY_OF_YEAR)}"
  }

  internal fun onReminderAlarm(context: Context, patientId: String, reminderId: String, snoozed: Boolean) {
    val reminder = loadReminders(context, patientId).firstOrNull { it.id == reminderId && it.enabled } ?: return
    if (!snoozed) scheduleDaily(context, patientId, reminder)
    showNotification(context, patientId, reminder)
  }

  private fun showNotification(context: Context, patientId: String, reminder: MedicineReminder) {
    ensureNotificationChannel(context)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
      ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) !=
      PackageManager.PERMISSION_GRANTED
    ) return
    if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return

    val notificationId = notificationId(patientId, reminder.id)
    val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
    val contentIntent = launchIntent?.let {
      PendingIntent.getActivity(
        context,
        notificationId,
        it,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
      )
    }
    val alarmSound = alarmSoundUri(context)
<<<<<<< HEAD
    val foodNote = reminder.foodTiming.takeIf { it.isNotBlank() }?.let { " $it." }.orEmpty()
    val frequencyNote = if (reminder.timesPerDay > 1) {
      " ${reminder.timesPerDay} doses a day."
    } else {
      ""
    }
    val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
      .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
      .setContentTitle("Medicine reminder")
      .setContentText("${reminder.name} is due.$foodNote$frequencyNote Mark it taken or snooze for 10 minutes.")
=======
    val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
      .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
      .setContentTitle("Medicine reminder")
      .setContentText("${reminder.name} is due. Mark it taken or snooze for 10 minutes.")
>>>>>>> origin/main
      .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
      .setCategory(NotificationCompat.CATEGORY_ALARM)
      .setPriority(NotificationCompat.PRIORITY_MAX)
      .setSound(alarmSound, AudioManager.STREAM_ALARM)
      .setVibrate(ALARM_VIBRATION)
      .setOngoing(true)
      .addAction(
        android.R.drawable.checkbox_on_background,
        "Taken",
        notificationActionPendingIntent(context, patientId, reminder.id, ACTION_MARK_TAKEN)
      )
      .addAction(
        android.R.drawable.ic_lock_idle_alarm,
        "Snooze 10m",
        notificationActionPendingIntent(context, patientId, reminder.id, ACTION_SNOOZE)
      )
    if (contentIntent != null) notificationBuilder.setContentIntent(contentIntent)
    val notification = notificationBuilder.build()
    runCatching { NotificationManagerCompat.from(context).notify(notificationId, notification) }
      .onFailure { error -> Log.w(TAG, "Could not post the medicine alarm notification", error) }
  }

  private fun alarmSoundUri(context: Context): Uri =
    Uri.parse("android.resource://${context.packageName}/raw/med_reminder_alarm")

  fun ensureNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
    val channel = NotificationChannel(
      CHANNEL_ID,
      "Medicine alarms",
      NotificationManager.IMPORTANCE_HIGH
    ).apply {
      description = "Loud alarms for scheduled medicine doses."
      setSound(
        alarmSoundUri(context),
        AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_ALARM)
          .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
          .build()
      )
      enableVibration(true)
      vibrationPattern = ALARM_VIBRATION
      lockscreenVisibility = Notification.VISIBILITY_PUBLIC
    }
    manager.createNotificationChannel(channel)
  }
}

class MedicineReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent?) {
    when (intent?.action) {
      Intent.ACTION_BOOT_COMPLETED,
      Intent.ACTION_MY_PACKAGE_REPLACED,
      Intent.ACTION_TIME_CHANGED,
      Intent.ACTION_TIMEZONE_CHANGED,
      AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED -> MedicineReminderManager.scheduleAllForDevice(context)

      MedicineReminderManager.ACTION_DAILY_REMINDER,
      MedicineReminderManager.ACTION_SNOOZE_REMINDER -> {
        val patientId = intent.getStringExtra(MedicineReminderManager.EXTRA_PATIENT_ID) ?: return
        val reminderId = intent.getStringExtra(MedicineReminderManager.EXTRA_REMINDER_ID) ?: return
        val isSnooze = intent.action == MedicineReminderManager.ACTION_SNOOZE_REMINDER
        MedicineReminderManager.onReminderAlarm(context, patientId, reminderId, isSnooze)
      }

      MedicineReminderManager.ACTION_MARK_TAKEN -> {
        val patientId = intent.getStringExtra(MedicineReminderManager.EXTRA_PATIENT_ID) ?: return
        val reminderId = intent.getStringExtra(MedicineReminderManager.EXTRA_REMINDER_ID) ?: return
        MedicineReminderManager.markTaken(context, patientId, reminderId)
      }

      MedicineReminderManager.ACTION_SNOOZE -> {
        val patientId = intent.getStringExtra(MedicineReminderManager.EXTRA_PATIENT_ID) ?: return
        val reminderId = intent.getStringExtra(MedicineReminderManager.EXTRA_REMINDER_ID) ?: return
        MedicineReminderManager.snooze(context, patientId, reminderId)
      }
    }
  }
}
