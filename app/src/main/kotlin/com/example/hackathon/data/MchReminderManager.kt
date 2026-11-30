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
import com.example.hackathon.data.model.mch.AncVisit
import com.example.hackathon.data.model.mch.MchReminderInputs
import com.example.hackathon.data.model.mch.MchReminderKind
import com.example.hackathon.data.model.mch.MchReminderRequest
import com.example.hackathon.data.model.mch.VaccinationRecord
import org.json.JSONArray
import org.json.JSONObject

object MchReminderManager {
  private const val PREFERENCES_NAME = "healthpulse_mch_reminders"
  private const val CHANNEL_ID = "mch_due_reminders_v1"
  private const val TAG = "MchReminderManager"

  internal const val ACTION_MCH_DUE = "com.example.hackathon.action.MCH_DUE_REMINDER"
  internal const val EXTRA_PATIENT_ID = "mch_patient_id"
  internal const val EXTRA_REMINDER_ID = "mch_reminder_id"

  private fun preferences(context: Context) =
    context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

  private fun scopedPatientId(patientUid: String): String = patientUid.trim().ifBlank { "local-device" }

  private fun remindersKey(patientUid: String) = "${scopedPatientId(patientUid)}:reminders"

  private fun alarmSoundUri(context: Context): Uri =
    Uri.parse("android.resource://${context.packageName}/raw/red_flag_alert")

  fun ensureNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
    val channel = NotificationChannel(
      CHANNEL_ID,
      "Mother and child due dates",
      NotificationManager.IMPORTANCE_HIGH
    ).apply {
      description = "Reminders for ANC visits and vaccine due dates."
      setSound(
        alarmSoundUri(context),
        AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_ALARM)
          .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
          .build()
      )
      enableVibration(true)
      lockscreenVisibility = Notification.VISIBILITY_PUBLIC
    }
    manager.createNotificationChannel(channel)
  }

  fun loadReminders(context: Context, patientUid: String): List<MchReminderRequest> {
    val raw = preferences(context).getString(remindersKey(patientUid), "[]") ?: "[]"
    return runCatching {
      val array = JSONArray(raw)
      buildList {
        for (index in 0 until array.length()) {
          val item = array.optJSONObject(index) ?: continue
          val kind = runCatching {
            MchReminderKind.valueOf(item.optString("kind"))
          }.getOrNull() ?: continue
          val id = item.optString("id")
          val dueAt = item.optLong("dueAt", 0L)
          if (id.isBlank() || dueAt <= 0L) continue
          add(
            MchReminderRequest(
              id = id,
              kind = kind,
              patientUid = item.optString("patientUid"),
              dueAt = dueAt,
              title = item.optString("title"),
              message = item.optString("message"),
              enabled = item.optBoolean("enabled", true)
            )
          )
        }
      }
    }.getOrDefault(emptyList())
  }

  fun scheduleDueDate(context: Context, request: MchReminderRequest): Boolean {
    if (request.id.isBlank() || request.dueAt <= 0L) return false
    ensureNotificationChannel(context)
    if (!request.enabled) {
      cancelReminder(context, request.patientUid, request.id)
      return false
    }
    val reminders = loadReminders(context, request.patientUid)
      .filterNot { it.id == request.id } + request
    val saved = preferences(context).edit().putString(
      remindersKey(request.patientUid),
      JSONArray().apply {
        reminders.forEach { item ->
          put(JSONObject().apply {
            put("id", item.id)
            put("kind", item.kind.name)
            put("patientUid", item.patientUid)
            put("dueAt", item.dueAt)
            put("title", item.title)
            put("message", item.message)
            put("enabled", item.enabled)
          })
        }
      }.toString()
    ).commit()
    if (!saved) return false
    armAlarm(context, request)
    return true
  }

  fun scheduleAncReminder(context: Context, patientUid: String, visit: AncVisit): Boolean {
    val dueAt = visit.dueAt ?: return false
    val owner = patientUid.ifBlank { visit.patientUid }
    val content = MchReminderInputs.content(MchReminderKind.ANC, visit.title.ifBlank { visit.milestoneKey })
    return scheduleDueDate(
      context,
      MchReminderRequest(
        id = MchReminderInputs.reminderId(MchReminderKind.ANC, visit.id),
        kind = MchReminderKind.ANC,
        patientUid = owner,
        dueAt = dueAt,
        title = content.first,
        message = content.second
      )
    )
  }

  fun scheduleVaccineReminder(context: Context, patientUid: String, record: VaccinationRecord): Boolean {
    val dueAt = record.dueAt ?: return false
    val owner = patientUid.ifBlank { record.patientUid }
    val content = MchReminderInputs.content(MchReminderKind.VACCINATION, record.label)
    return scheduleDueDate(
      context,
      MchReminderRequest(
        id = MchReminderInputs.reminderId(MchReminderKind.VACCINATION, record.id),
        kind = MchReminderKind.VACCINATION,
        patientUid = owner,
        dueAt = dueAt,
        title = content.first,
        message = content.second
      )
    )
  }

  fun updateAncReminder(context: Context, patientUid: String, visit: AncVisit): Boolean {
    val owner = patientUid.ifBlank { visit.patientUid }
    cancelReminder(context, owner, MchReminderInputs.reminderId(MchReminderKind.ANC, visit.id))
    return scheduleAncReminder(context, owner, visit)
  }

  fun updateVaccineReminder(context: Context, patientUid: String, record: VaccinationRecord): Boolean {
    val owner = patientUid.ifBlank { record.patientUid }
    cancelReminder(context, owner, MchReminderInputs.reminderId(MchReminderKind.VACCINATION, record.id))
    return scheduleVaccineReminder(context, owner, record)
  }

  fun cancelReminder(context: Context, patientUid: String, reminderId: String) {
    val reminders = loadReminders(context, patientUid).filterNot { it.id == reminderId }
    preferences(context).edit().putString(
      remindersKey(patientUid),
      JSONArray().apply {
        reminders.forEach { item ->
          put(JSONObject().apply {
            put("id", item.id)
            put("kind", item.kind.name)
            put("patientUid", item.patientUid)
            put("dueAt", item.dueAt)
            put("title", item.title)
            put("message", item.message)
            put("enabled", item.enabled)
          })
        }
      }.toString()
    ).apply()
    cancelAlarm(context, patientUid, reminderId)
    NotificationManagerCompat.from(context).cancel(notificationId(patientUid, reminderId))
  }

  fun cancelAllForPatient(context: Context, patientUid: String) {
    loadReminders(context, patientUid).forEach { cancelReminder(context, patientUid, it.id) }
  }

  fun clearForPatient(context: Context, patientUid: String) {
    cancelAllForPatient(context, patientUid)
    preferences(context).edit().remove(remindersKey(patientUid)).apply()
  }

  fun scheduleAllForDevice(context: Context) {
    ensureNotificationChannel(context)
    val now = System.currentTimeMillis()
    preferences(context).all.keys
      .filter { it.endsWith(":reminders") }
      .map { it.removeSuffix(":reminders") }
      .distinct()
      .forEach { patientUid ->
        loadReminders(context, patientUid)
          .filter { it.enabled && MchReminderInputs.isValidDueDate(it.dueAt, now) }
          .forEach { request -> armAlarm(context, request) }
      }
  }

  fun onReminderAlarm(context: Context, patientUid: String, reminderId: String) {
    val request = loadReminders(context, patientUid).firstOrNull { it.id == reminderId && it.enabled }
      ?: return
    showNotification(context, request)
  }

  private fun armAlarm(context: Context, request: MchReminderRequest) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val pendingIntent = broadcastPendingIntent(context, request.patientUid, request.id) ?: return
    val triggerAt = MchReminderInputs.triggerAtForDueDate(
      dueAt = request.dueAt,
      now = System.currentTimeMillis()
    )
    val canUseExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
    if (canUseExact) {
      alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
    } else {
      alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
    }
  }

  private fun cancelAlarm(context: Context, patientUid: String, reminderId: String) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val pendingIntent = broadcastPendingIntent(context, patientUid, reminderId) ?: return
    alarmManager.cancel(pendingIntent)
    pendingIntent.cancel()
  }

  private fun broadcastPendingIntent(
    context: Context,
    patientUid: String,
    reminderId: String
  ): PendingIntent? {
    val intent = Intent(context, MchReminderReceiver::class.java).apply {
      action = ACTION_MCH_DUE
      putExtra(EXTRA_PATIENT_ID, scopedPatientId(patientUid))
      putExtra(EXTRA_REMINDER_ID, reminderId)
    }
    return PendingIntent.getBroadcast(
      context,
      requestCode(patientUid, reminderId),
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
  }

  private fun showNotification(context: Context, request: MchReminderRequest) {
    ensureNotificationChannel(context)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
      ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) !=
      PackageManager.PERMISSION_GRANTED
    ) return
    if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return

    val notificationId = notificationId(request.patientUid, request.id)
    val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
    val builder = NotificationCompat.Builder(context, CHANNEL_ID)
      .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
      .setContentTitle(request.title)
      .setContentText(request.message)
      .setStyle(NotificationCompat.BigTextStyle().bigText(request.message))
      .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
      .setCategory(NotificationCompat.CATEGORY_REMINDER)
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setSound(alarmSoundUri(context), AudioManager.STREAM_ALARM)
      .setAutoCancel(true)
    launchIntent?.let {
      builder.setContentIntent(
        PendingIntent.getActivity(
          context,
          notificationId,
          it,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
      )
    }
    runCatching { NotificationManagerCompat.from(context).notify(notificationId, builder.build()) }
      .onFailure { error -> Log.w(TAG, "Could not post the MCH due-date notification", error) }
  }

  private fun notificationId(patientUid: String, reminderId: String): Int =
    (requestCode(patientUid, reminderId) + 1) and Int.MAX_VALUE

  private fun requestCode(patientUid: String, reminderId: String): Int =
    MchReminderInputs.requestCode(patientUid, reminderId, ACTION_MCH_DUE)
}

class MchReminderReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent?) {
    when (intent?.action) {
      Intent.ACTION_BOOT_COMPLETED,
      Intent.ACTION_MY_PACKAGE_REPLACED,
      Intent.ACTION_TIME_CHANGED,
      Intent.ACTION_TIMEZONE_CHANGED,
      AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED -> MchReminderManager.scheduleAllForDevice(context)

      MchReminderManager.ACTION_MCH_DUE -> {
        val patientUid = intent.getStringExtra(MchReminderManager.EXTRA_PATIENT_ID) ?: return
        val reminderId = intent.getStringExtra(MchReminderManager.EXTRA_REMINDER_ID) ?: return
        MchReminderManager.onReminderAlarm(context, patientUid, reminderId)
      }
    }
  }
}
