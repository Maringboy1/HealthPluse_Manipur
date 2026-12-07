package com.example.hackathon.data.auth

import android.content.Context

/**
 * Device-local acknowledgement and AI preference storage.
 *
 * An acknowledgement here records that the user saw the on-device notice. It is not
 * legal consent, DPDP compliance proof, or permission to send health data anywhere.
 */
object ConsentPreferences {
  private const val PREFS_NAME = "healthpulse_consent_prefs"
  private const val KEY_ACKNOWLEDGED_UID = "acknowledged_uid"
  private const val KEY_ACKNOWLEDGED_VERSION = "acknowledged_version"
  private const val KEY_ACKNOWLEDGED_AT = "acknowledged_at"
  private const val KEY_AI_PERSONALIZATION = "ai_personalization_opt_in"

  const val NOTICE_VERSION = "healthpulse_notice_v1"

  private fun prefs(context: Context) =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun isAcknowledgedFor(context: Context, uid: String, version: String = NOTICE_VERSION): Boolean {
    if (uid.isBlank()) return false
    val stored = prefs(context)
    return stored.getString(KEY_ACKNOWLEDGED_UID, "") == uid &&
      stored.getString(KEY_ACKNOWLEDGED_VERSION, "") == version
  }

  fun recordAcknowledgement(context: Context, uid: String, version: String = NOTICE_VERSION) {
    if (uid.isBlank()) return
    prefs(context).edit()
      .putString(KEY_ACKNOWLEDGED_UID, uid)
      .putString(KEY_ACKNOWLEDGED_VERSION, version)
      .putLong(KEY_ACKNOWLEDGED_AT, System.currentTimeMillis())
      .apply()
  }

  fun hasAiPersonalizationOptIn(context: Context): Boolean =
    prefs(context).getBoolean(KEY_AI_PERSONALIZATION, false)

  fun setAiPersonalizationOptIn(context: Context, enabled: Boolean) {
    prefs(context).edit().putBoolean(KEY_AI_PERSONALIZATION, enabled).apply()
  }

  fun clearLocalState(context: Context) {
    prefs(context).edit().clear().apply()
  }
}
