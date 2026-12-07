package com.example.hackathon.data.appointment

import android.content.Context
import org.json.JSONObject

/**
 * On-device draft storage for appointment requests.
 *
 * Firestore currently denies client writes to /appointments, so a prepared request is not
 * a booking, is not sent to a clinic, and must never be labelled as confirmed.
 */
object AppointmentRequestStore {
  private const val PREFS_NAME = "healthpulse_appointment_drafts"
  private const val KEY_LATEST = "latest_request"

  data class StoredRequest(
    val facilityId: String,
    val facilityName: String,
    val facilityDistrict: String,
    val doctorName: String,
    val date: String,
    val time: String,
    val mode: String,
    val reason: String,
    val savedAt: Long
  )

  fun save(
    context: Context,
    facilityId: String,
    facilityName: String,
    facilityDistrict: String,
    doctorName: String,
    date: String,
    time: String,
    mode: String,
    reason: String
  ) {
    val json = JSONObject().apply {
      put("facilityId", facilityId)
      put("facilityName", facilityName)
      put("facilityDistrict", facilityDistrict)
      put("doctorName", doctorName)
      put("date", date)
      put("time", time)
      put("mode", mode)
      put("reason", reason)
      put("savedAt", System.currentTimeMillis())
    }
    context.applicationContext
      .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .putString(KEY_LATEST, json.toString())
      .apply()
  }

  fun latest(context: Context): StoredRequest? {
    val raw = context.applicationContext
      .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .getString(KEY_LATEST, null)
      ?.takeIf { it.isNotBlank() }
      ?: return null
    return runCatching {
      val json = JSONObject(raw)
      StoredRequest(
        facilityId = json.optString("facilityId"),
        facilityName = json.optString("facilityName"),
        facilityDistrict = json.optString("facilityDistrict"),
        doctorName = json.optString("doctorName"),
        date = json.optString("date"),
        time = json.optString("time"),
        mode = json.optString("mode"),
        reason = json.optString("reason"),
        savedAt = json.optLong("savedAt")
      )
    }.getOrNull()
  }

  fun clear(context: Context) {
    context.applicationContext
      .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      .edit()
      .remove(KEY_LATEST)
      .apply()
  }
}
