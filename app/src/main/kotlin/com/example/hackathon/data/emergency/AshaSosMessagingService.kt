package com.example.hackathon.data.emergency

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.hackathon.R
import com.example.hackathon.ui.asha.AshaSosAlertActivity
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.suspendCancellableCoroutine
import java.security.MessageDigest
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class AshaSosMessagingService : FirebaseMessagingService() {
  override fun onNewToken(token: String) {
    AshaPushTokenRegistration.registerTokenForCurrentUser(this, token)
  }

  override fun onMessageReceived(message: RemoteMessage) {
    val data = message.data
    if (data["type"] != TYPE_VILLAGE_SOS) return

    val targetAshaUid = data["ashaUid"] ?: return
    val signedInUid = runCatching { FirebaseAuth.getInstance().currentUser?.uid }.getOrNull()
    if (signedInUid != targetAshaUid) return

    val alertId = data["alertId"].orEmpty()
    if (alertId.isBlank()) return

    val village = data["village"].orEmpty()
    val district = data["district"].orEmpty()
    val locationLabel = listOf(village, district).filter(String::isNotBlank).joinToString(", ")
      .ifBlank { "your assigned area" }
    showSosNotification(
      alertId = alertId,
      locationLabel = locationLabel,
      mapsUrl = data["mapsUrl"].orEmpty()
    )
  }

  private fun showSosNotification(alertId: String, locationLabel: String, mapsUrl: String) {
    if (!NotificationManagerCompat.from(this).areNotificationsEnabled()) return
    createEmergencyChannel()

    val notificationId = alertId.hashCode().takeIf { it != 0 } ?: System.currentTimeMillis().toInt()
    val openAppIntent = Intent(this, AshaSosAlertActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      data = Uri.parse("healthpulse://sos/$alertId")
      putExtra(AshaSosAlertActivity.EXTRA_ALERT_ID, alertId)
    }
    val contentIntent = PendingIntent.getActivity(
      this,
      notificationId,
      openAppIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val notification = NotificationCompat.Builder(this, CHANNEL_ID)
      .setSmallIcon(android.R.drawable.ic_dialog_alert)
      .setContentTitle("Village emergency SOS")
      .setContentText("Emergency help requested in $locationLabel.")
      .setStyle(
        NotificationCompat.BigTextStyle()
          .bigText("Emergency help has been requested in $locationLabel. Please open HealthPulse and follow up.")
      )
      .setCategory(NotificationCompat.CATEGORY_ALARM)
      .setPriority(NotificationCompat.PRIORITY_MAX)
      .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
      .setAutoCancel(true)
      .setContentIntent(contentIntent)
      .setVibrate(VIBRATION_PATTERN)
      .apply {
        val mapUri = Uri.parse(mapsUrl)
        if (mapUri.scheme == "https" && mapUri.host == "maps.google.com") {
          val mapIntent = Intent(Intent.ACTION_VIEW, mapUri)
          val mapPendingIntent = PendingIntent.getActivity(
            this@AshaSosMessagingService,
            notificationId + 1,
            mapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
          )
          addAction(android.R.drawable.ic_menu_directions, "View location", mapPendingIntent)
        }
      }
      .build()

    runCatching { NotificationManagerCompat.from(this).notify(notificationId, notification) }
      .onFailure { Log.w(TAG, "Could not display village SOS notification", it) }
  }

  private fun createEmergencyChannel() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val channel = NotificationChannel(
      CHANNEL_ID,
      CHANNEL_NAME,
      NotificationManager.IMPORTANCE_HIGH
    ).apply {
      description = "Urgent SOS alerts for ASHA workers assigned to a village."
      enableVibration(true)
      vibrationPattern = VIBRATION_PATTERN
      lockscreenVisibility = Notification.VISIBILITY_PRIVATE
    }
    getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
  }

  companion object {
    const val TYPE_VILLAGE_SOS = "VILLAGE_SOS"
    const val CHANNEL_ID = "asha_village_emergency_alerts_v1"
    private const val CHANNEL_NAME = "Village emergency alerts"
    private const val TAG = "AshaSosMessaging"
    private val VIBRATION_PATTERN = longArrayOf(0, 500, 250, 500, 250, 700)
  }
}

object AshaPushTokenRegistration {
  fun syncCurrentDevice(context: Context, expectedUid: String) {
    if (expectedUid.isBlank()) return
    val signedInUid = runCatching { FirebaseAuth.getInstance().currentUser?.uid }.getOrNull()
    if (signedInUid != expectedUid) return

    runCatching { FirebaseMessaging.getInstance().token }
      .onSuccess { tokenTask ->
        tokenTask
          .addOnSuccessListener { token -> registerTokenForCurrentUser(context, token, expectedUid) }
          .addOnFailureListener { Log.w(TAG, "Could not obtain this device's push token", it) }
      }
      .onFailure { Log.w(TAG, "Firebase Messaging is unavailable", it) }
  }

  fun registerTokenForCurrentUser(context: Context, token: String, expectedUid: String? = null) {
    if (token.isBlank()) return
    val uid = runCatching { FirebaseAuth.getInstance().currentUser?.uid }.getOrNull() ?: return
    if (expectedUid != null && uid != expectedUid) return

    val appContext = context.applicationContext
    val notificationsEnabled = NotificationManagerCompat.from(appContext).areNotificationsEnabled()
    runCatching { FirebaseFirestore.getInstance() }
      .onSuccess { firestore ->
        firestore.collection("asha_workers").document(uid).get()
          .addOnSuccessListener { profile ->
            if (profile.getString("verificationStatus") != "APPROVED") return@addOnSuccessListener
            val tokenDocumentId = tokenDocumentId(token)
            firestore.collection("asha_devices").document(uid)
              .collection("tokens").document(tokenDocumentId)
              .set(
                mapOf(
                  "token" to token,
                  "platform" to "android",
                  "notificationsEnabled" to notificationsEnabled,
                  "updatedAt" to FieldValue.serverTimestamp()
                )
              )
              .addOnFailureListener { Log.w(TAG, "Could not register ASHA notification token", it) }
          }
          .addOnFailureListener { Log.w(TAG, "Could not verify the ASHA account for notifications", it) }
      }
      .onFailure { Log.w(TAG, "Firestore is unavailable for ASHA notification registration", it) }
  }

  suspend fun unregisterCurrentDevice(uid: String) {
    if (uid.isBlank()) return
    val signedInUid = runCatching { FirebaseAuth.getInstance().currentUser?.uid }.getOrNull()
    if (signedInUid != uid) return

    val token = FirebaseMessaging.getInstance().token.awaitResult()
    FirebaseFirestore.getInstance().collection("asha_devices").document(uid)
      .collection("tokens").document(tokenDocumentId(token)).delete().awaitResult()
  }

  private fun tokenDocumentId(token: String): String = MessageDigest.getInstance("SHA-256")
    .digest(token.toByteArray())
    .joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }

  private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
    addOnCompleteListener { task ->
      if (task.isSuccessful) {
        continuation.resume(task.result)
      } else {
        continuation.resumeWithException(task.exception ?: IllegalStateException("Push token operation failed."))
      }
    }
  }

  private const val TAG = "AshaPushRegistration"
}
