package com.example.hackathon.data.alerts

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.example.hackathon.data.model.AlertType
import com.example.hackathon.data.model.AlertStatus
import com.example.hackathon.data.model.CommunityAlert
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class AudioPlaybackType {
  ASHA_VOICE_RECORDING,
  RECORDED_TEMPLATE_CLIP,
  SYSTEM_TTS,
  TEXT_ONLY_NO_AUDIO
}

data class AudioResolutionResult(
  val type: AudioPlaybackType,
  val sourceUri: String? = null,
  val explanation: String
)

object CommunityAlertsManager {

  private const val PREFS_NAME = "community_alerts_prefs"
  private const val PREFS_KEY = "community_alerts_v1"
  private const val PENDING_PREFS_KEY = "community_alerts_pending_v1"
  private const val DEMO_SEEDED_KEY = "community_demo_notices_seeded_v2"
  private const val DAY_MILLIS = 24 * 60 * 60 * 1000L

  private val _alerts = MutableStateFlow<List<CommunityAlert>>(emptyList())
  val alerts: StateFlow<List<CommunityAlert>> = _alerts.asStateFlow()

  private var appContext: Context? = null
  private var publisher: ((CommunityAlert) -> Unit)? = null
  private val pendingLocalNoticeIds = mutableSetOf<String>()

  /**
   * Loads notices saved on this device so they survive restarts and work offline.
   * Call once from the app entry point before screens start collecting [alerts].
   */
  fun initialize(context: Context) {
    if (appContext != null) return
    appContext = context.applicationContext
    loadPersistedAlerts()
    loadPendingNoticeIds()
    purgeExpired()
    seedDemoNoticesIfNeeded()
  }

  fun setPublisher(publish: ((CommunityAlert) -> Unit)?) {
    publisher = publish
  }

  private fun seedDemoNoticesIfNeeded() {
    val preferences = prefs() ?: return
    if (preferences.getBoolean(DEMO_SEEDED_KEY, false)) return

    val now = System.currentTimeMillis()
    val expiresAt = now + DAY_MILLIS
    val legacyDemoIds = setOf("DEMO-HEALTH-CAMP", "DEMO-VACCINATION-DAY", "DEMO-WATER-NOTICE")
    val existingIds = _alerts.value.mapTo(mutableSetOf()) { it.id }

    val demos = listOf(
      CommunityAlert(
        id = "DEMO-POLIO-IMMUNIZATION",
        type = AlertType.IMMUNIZATION,
        title = "Polio Vaccination Drive Today Across 13 Districts",
        messageText = "Sub-National Immunisation Days (SNIDs) underway today at 2,134 polio booths for children under 5, with house-to-house visits on Nov 23–24.",
        district = "Manipur",
        villageOrWard = "All 13 districts",
        place = "2,134 polio booths across Manipur",
        eventDate = "Nov 22, 2026",
        eventTime = "Today",
        service = "Polio immunization",
        createdByAshaName = "Directorate of Family Welfare Services, Manipur",
        createdByRole = "ADMIN",
        status = AlertStatus.PUBLISHED,
        createdAt = now,
        validFrom = now,
        validUntil = expiresAt
      ),
      CommunityAlert(
        id = "DEMO-TELEMANAS",
        type = AlertType.ADVISORY,
        title = "24/7 Tele-MANAS Mental Health Support",
        messageText = "Free, confidential telephonic mental health counselling is available round the clock under NHM Manipur's Tele-MANAS program.",
        district = "Manipur",
        villageOrWard = "Statewide",
        place = "Tele-MANAS helpline",
        eventDate = "Round the clock",
        eventTime = "24/7",
        service = "Mental health support",
        createdByAshaName = "NHM Manipur",
        createdByRole = "ADMIN",
        status = AlertStatus.PUBLISHED,
        createdAt = now - 60_000L,
        validFrom = now,
        validUntil = expiresAt
      ),
      CommunityAlert(
        id = "DEMO-FREE-EMERGENCY",
        type = AlertType.URGENT,
        title = "Immediate & Free Emergency Treatment Directive",
        messageText = "All health facilities must ensure immediate, free emergency medical treatment for acid attack victims without delay.",
        district = "Manipur",
        villageOrWard = "Statewide",
        place = "All health facilities",
        eventDate = "Effective immediately",
        eventTime = "Immediate",
        service = "Emergency care",
        createdByAshaName = "Directorate of Health Services, Manipur",
        createdByRole = "ADMIN",
        status = AlertStatus.PUBLISHED,
        createdAt = now - 120_000L,
        validFrom = now,
        validUntil = expiresAt
      )
    )

    val newDemos = demos.filterNot { it.id in existingIds }
    if (newDemos.isNotEmpty() || _alerts.value.any { it.id in legacyDemoIds }) {
      _alerts.value = (newDemos + _alerts.value)
        .filterNot { it.id in legacyDemoIds }
        .distinctBy { it.id }
        .sortedByDescending { it.createdAt }
      persist()
    }
    preferences.edit().putBoolean(DEMO_SEEDED_KEY, true).apply()
  }

  // Track daily submissions per worker (max 5/day limit)
  private val dailySubmissions = mutableMapOf<String, Int>()

  /**
   * Parses a notice end date and returns end-of-day millis. Returns null for an invalid date.
   */
  fun parseEndDateMillis(input: String): Long? {
    val trimmed = input.trim()
    if (trimmed.isBlank()) return null
    val patterns = listOf("yyyy-MM-dd", "dd-MM-yyyy", "dd/MM/yyyy")
    patterns.forEach { pattern ->
      val parsed = runCatching {
        SimpleDateFormat(pattern, Locale.US).apply { isLenient = false }.parse(trimmed)
      }.getOrNull()
      if (parsed != null) {
        return Calendar.getInstance().apply {
          time = parsed
          set(Calendar.HOUR_OF_DAY, 23)
          set(Calendar.MINUTE, 59)
          set(Calendar.SECOND, 59)
          set(Calendar.MILLISECOND, 999)
        }.timeInMillis
      }
    }
    return null
  }

  fun formatEndDate(validUntil: Long): String =
    SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(validUntil))

  fun activeAlerts(now: Long = System.currentTimeMillis()): List<CommunityAlert> =
    _alerts.value.filter { it.status == AlertStatus.PUBLISHED && it.validUntil > now }

  fun purgeExpired(now: Long = System.currentTimeMillis()) {
    val updated = _alerts.value.map { alert ->
      if (alert.status == AlertStatus.PUBLISHED && alert.validUntil <= now) {
        alert.copy(status = AlertStatus.EXPIRED)
      } else {
        alert
      }
    }
    if (updated != _alerts.value) {
      _alerts.value = updated
      persist()
    }
  }

  /**
   * Human-readable validity summary used by the notice composer and cards.
   */
  fun expiryCountdown(validUntil: Long, now: Long = System.currentTimeMillis()): String {
    if (validUntil <= now) return "Ended"
    val daysLeft = ((validUntil - now + DAY_MILLIS - 1) / DAY_MILLIS).toInt()
    val date = formatEndDate(validUntil)
    return when (daysLeft) {
      0, 1 -> "Ends today · $date"
      2 -> "Ends tomorrow · $date"
      else -> "Ends in $daysLeft days · $date"
    }
  }

  /**
   * Merges notices received from Firestore with the local cache.
   * Local-only notices stay visible while offline, and per-device flags are preserved.
   */
  fun mergeRemoteAlerts(remoteAlerts: List<CommunityAlert>) {
    val localById = _alerts.value.associateBy { it.id }
    val mergedRemote = remoteAlerts.map { remote ->
      val local = localById[remote.id]
      remote.copy(
        audioFilePath = remote.audioFilePath ?: local?.audioFilePath,
        isHeardByCurrentUser = local?.isHeardByCurrentUser ?: remote.isHeardByCurrentUser,
        isAttending = local?.isAttending ?: remote.isAttending,
        reminderScheduled = local?.reminderScheduled ?: remote.reminderScheduled
      )
    }
    val remoteIds = mergedRemote.mapTo(mutableSetOf()) { it.id }
    pendingLocalNoticeIds.removeAll(remoteIds)
    persistPendingNoticeIds()
    val pendingLocalOnly = _alerts.value.filter { it.id !in remoteIds && it.id in pendingLocalNoticeIds }
    val merged = (mergedRemote + pendingLocalOnly)
      .distinctBy { it.id }
      .sortedByDescending { it.createdAt }
    if (merged != _alerts.value) {
      _alerts.value = merged
      persist()
    }
    purgeExpired()
  }

  private fun loadPersistedAlerts() {
    val prefs = prefs() ?: return
    val raw = prefs.getString(PREFS_KEY, null) ?: return
    val loaded = runCatching {
      val array = JSONArray(raw)
      buildList {
        for (index in 0 until array.length()) {
          array.optJSONObject(index)?.toCommunityAlert()?.let(::add)
        }
      }
    }.getOrElse {
      Log.w("CommunityAlerts", "Could not read saved notices.", it)
      emptyList()
    }
    if (loaded.isNotEmpty()) {
      _alerts.value = loaded
        .distinctBy { it.id }
        .sortedByDescending { it.createdAt }
    }
  }

  private fun persist() {
    val prefs = prefs() ?: return
    val array = JSONArray()
    _alerts.value.forEach { array.put(it.toJson()) }
    prefs.edit().putString(PREFS_KEY, array.toString()).apply()
  }

  private fun loadPendingNoticeIds() {
    val raw = prefs()?.getString(PENDING_PREFS_KEY, null) ?: return
    pendingLocalNoticeIds.clear()
    runCatching {
      val array = JSONArray(raw)
      for (index in 0 until array.length()) {
        array.optString(index).takeIf { it.isNotBlank() }?.let(pendingLocalNoticeIds::add)
      }
    }
  }

  private fun persistPendingNoticeIds() {
    val prefs = prefs() ?: return
    val array = JSONArray()
    pendingLocalNoticeIds.forEach(array::put)
    prefs.edit().putString(PENDING_PREFS_KEY, array.toString()).apply()
  }

  fun markRemoteSynced(alertId: String) {
    if (pendingLocalNoticeIds.remove(alertId)) {
      persistPendingNoticeIds()
    }
  }

  fun markPublishFailed(alertId: String) {
    if (_alerts.value.any { it.id == alertId } && pendingLocalNoticeIds.add(alertId)) {
      persistPendingNoticeIds()
    }
  }

  fun pendingNoticeAlerts(): List<CommunityAlert> =
    _alerts.value.filter { it.id in pendingLocalNoticeIds }

  fun deleteAlert(alertId: String) {
    if (_alerts.value.none { it.id == alertId } && !pendingLocalNoticeIds.remove(alertId)) return
    _alerts.value = _alerts.value.filterNot { it.id == alertId }
    pendingLocalNoticeIds.remove(alertId)
    persist()
    persistPendingNoticeIds()
  }

  private fun prefs(): SharedPreferences? =
    appContext?.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  private fun CommunityAlert.toJson(): JSONObject = JSONObject().apply {
    put("id", id)
    put("type", type.name)
    put("title", title)
    put("messageText", messageText)
    put("district", district)
    put("villageOrWard", villageOrWard)
    put("place", place)
    put("eventDate", eventDate)
    put("eventTime", eventTime)
    put("service", service)
    audioFilePath?.let { put("audioFilePath", it) }
    audioTemplateId?.let { put("audioTemplateId", it) }
    put("createdByAshaId", createdByAshaId)
    put("createdByAshaName", createdByAshaName)
    put("createdByUid", createdByUid)
    put("createdByRole", createdByRole)
    put("createdByAdminId", createdByAdminId)
    approvedByDoctorId?.let { put("approvedByDoctorId", it) }
    approvedByDoctorName?.let { put("approvedByDoctorName", it) }
    approvalTimestamp?.let { put("approvalTimestamp", it) }
    put("status", status.name)
    put("createdAt", createdAt)
    put("validFrom", validFrom)
    put("validUntil", validUntil)
    put("deliveredDeviceCount", deliveredDeviceCount)
    put("heardCount", heardCount)
    put("unreachedHouseholdsCount", unreachedHouseholdsCount)
    put("isHeardByCurrentUser", isHeardByCurrentUser)
    put("isAttending", isAttending)
    put("reminderScheduled", reminderScheduled)
  }

  private fun JSONObject.toCommunityAlert(): CommunityAlert? = runCatching {
    CommunityAlert(
      id = getString("id"),
      type = AlertType.valueOf(optString("type", AlertType.GENERAL_NOTICE.name)),
      title = optString("title"),
      messageText = optString("messageText"),
      district = optString("district"),
      villageOrWard = optString("villageOrWard"),
      place = optString("place"),
      eventDate = optString("eventDate"),
      eventTime = optString("eventTime"),
      service = optString("service"),
      audioFilePath = optString("audioFilePath").takeIf { it.isNotBlank() },
      audioTemplateId = optString("audioTemplateId").takeIf { it.isNotBlank() },
      createdByAshaId = optString("createdByAshaId"),
      createdByAshaName = optString("createdByAshaName"),
      createdByUid = optString("createdByUid"),
      createdByRole = optString("createdByRole"),
      createdByAdminId = optString("createdByAdminId"),
      approvedByDoctorId = optString("approvedByDoctorId").takeIf { it.isNotBlank() },
      approvedByDoctorName = optString("approvedByDoctorName").takeIf { it.isNotBlank() },
      approvalTimestamp = if (has("approvalTimestamp") && !isNull("approvalTimestamp")) getLong("approvalTimestamp") else null,
      status = AlertStatus.valueOf(optString("status", AlertStatus.PUBLISHED.name)),
      createdAt = optLong("createdAt", System.currentTimeMillis()),
      validFrom = optLong("validFrom", System.currentTimeMillis()),
      validUntil = optLong("validUntil", System.currentTimeMillis() + 7 * DAY_MILLIS),
      deliveredDeviceCount = optInt("deliveredDeviceCount", 0),
      heardCount = optInt("heardCount", 0),
      unreachedHouseholdsCount = optInt("unreachedHouseholdsCount", 0),
      isHeardByCurrentUser = optBoolean("isHeardByCurrentUser", false),
      isAttending = optBoolean("isAttending", false),
      reminderScheduled = optBoolean("reminderScheduled", false)
    )
  }.getOrNull()

  /**
   * Check if ASHA worker is within daily alert submission limit (max 5 alerts/day)
   */
  fun canAshaPostAlert(ashaId: String): Boolean {
    val count = dailySubmissions[ashaId] ?: 0
    return count < 5
  }

  /**
   * Creates a new community alert. Outbreak warnings require physician approval before publishing.
   */
  fun createAlert(
    type: AlertType,
    title: String,
    messageText: String,
    district: String,
    villageOrWard: String,
    place: String,
    eventDate: String,
    eventTime: String,
    service: String,
    audioFilePath: String? = null,
    ashaId: String = "",
    ashaName: String = "",
    validUntil: Long? = null,
    createdByUid: String = ashaId,
    createdByRole: String = "ASHA",
    createdByAdminId: String = "",
    publishImmediately: Boolean = true
  ): CommunityAlert {
    if (createdByRole != "ADMIN") {
      val currentCount = dailySubmissions[ashaId] ?: 0
      dailySubmissions[ashaId] = currentCount + 1
    }

    val isOutbreak = type == AlertType.OUTBREAK_WARNING
    val initialStatus = if (isOutbreak) AlertStatus.PENDING_APPROVAL else AlertStatus.PUBLISHED
    val now = System.currentTimeMillis()

    val alert = CommunityAlert(
      id = "ALT-${UUID.randomUUID().toString().take(6).uppercase()}",
      type = type,
      title = title,
      messageText = messageText,
      district = district,
      villageOrWard = villageOrWard,
      place = place,
      eventDate = eventDate,
      eventTime = eventTime,
      service = service,
      audioFilePath = audioFilePath,
      createdByAshaId = ashaId,
      createdByAshaName = ashaName,
      createdByUid = createdByUid,
      createdByRole = createdByRole,
      createdByAdminId = createdByAdminId,
      status = initialStatus,
      createdAt = now,
      validFrom = now,
      validUntil = validUntil ?: (now + (7 * 24 * 60 * 60 * 1000L)),
      deliveredDeviceCount = 0,
      heardCount = 0,
      unreachedHouseholdsCount = 0
    )

    pendingLocalNoticeIds.add(alert.id)
    persistPendingNoticeIds()
    _alerts.value = listOf(alert) + _alerts.value
    persist()
    if (publishImmediately) publisher?.invoke(alert)
    return alert
  }

  /**
   * Approves an outbreak alert by doctor or health-officer.
   */
  fun approveOutbreakAlert(alertId: String, doctorId: String, doctorName: String) {
    var changed: CommunityAlert? = null
    _alerts.value = _alerts.value.map { alert ->
      if (alert.id == alertId && alert.type == AlertType.OUTBREAK_WARNING) {
        alert.copy(
          status = AlertStatus.PUBLISHED,
          approvedByDoctorId = doctorId,
          approvedByDoctorName = doctorName,
          approvalTimestamp = System.currentTimeMillis()
        ).also { changed = it }
      } else alert
    }
    val updated = changed
    if (updated != null) {
      persist()
      publisher?.invoke(updated)
    }
  }

  /**
   * Recalls an alert with an audit notice.
   */
  fun recallAlert(alertId: String) {
    var changed: CommunityAlert? = null
    _alerts.value = _alerts.value.map { alert ->
      if (alert.id == alertId && alert.createdByRole != "ADMIN") {
        alert.copy(status = AlertStatus.RECALLED).also { changed = it }
      } else alert
    }
    val updated = changed
    if (updated != null) {
      persist()
      publisher?.invoke(updated)
    }
  }

  /**
   * Marks an alert heard once it plays to the end and updates sync metrics.
   */
  fun markAlertHeard(alertId: String) {
    var changed = false
    _alerts.value = _alerts.value.map { alert ->
      if (alert.id == alertId && !alert.isHeardByCurrentUser) {
        changed = true
        alert.copy(
          isHeardByCurrentUser = true,
          heardCount = alert.heardCount + 1,
          unreachedHouseholdsCount = (alert.unreachedHouseholdsCount - 1).coerceAtLeast(0)
        )
      } else alert
    }
    if (changed) persist()
  }

  /**
   * Toggles "I will come" participation flag for health camps / vaccination days.
   */
  fun toggleAttending(alertId: String, attending: Boolean) {
    var changed: CommunityAlert? = null
    _alerts.value = _alerts.value.map { alert ->
      if (alert.id == alertId) alert.copy(isAttending = attending).also { changed = it } else alert
    }
    if (changed != null) {
      persist()
    }
  }

  /**
   * Resolves audio playback priority:
   * 1. ASHA's own recorded voice message
   * 2. Recorded native-speaker template clip
   * 3. System Text-To-Speech (English & Hindi only)
   * 4. Text only (Meitei without audio or no audio available; no synthetic fake audio)
   */
  fun resolveAudioPlayback(alert: CommunityAlert, languageCode: String): AudioResolutionResult {
    if (!alert.audioFilePath.isNullOrBlank()) {
      return AudioResolutionResult(
        type = AudioPlaybackType.ASHA_VOICE_RECORDING,
        sourceUri = alert.audioFilePath,
        explanation = "Playing ASHA worker's voice recording (${alert.createdByAshaName})"
      )
    }

    if (!alert.audioTemplateId.isNullOrBlank()) {
      return AudioResolutionResult(
        type = AudioPlaybackType.RECORDED_TEMPLATE_CLIP,
        sourceUri = alert.audioTemplateId,
        explanation = "Playing recorded native-speaker health audio template"
      )
    }

    if (languageCode.equals("en", ignoreCase = true) || languageCode.equals("hi", ignoreCase = true)) {
      return AudioResolutionResult(
        type = AudioPlaybackType.SYSTEM_TTS,
        explanation = "Speaking alert via system speech synthesizer"
      )
    }

    // Meitei or Maring without recorded audio -> text only with note
    return AudioResolutionResult(
      type = AudioPlaybackType.TEXT_ONLY_NO_AUDIO,
      explanation = "Audio not available for this alert in this dialect (Text display only)"
    )
  }

  /**
   * Builds privacy-preserving offline fallback SMS for households without smartphones.
   * STRICT PRIVACY RULE: Zero personal names, zero household identities, zero medical case details.
   */
  fun buildFallbackSms(alert: CommunityAlert): String {
    return "[HEALTH NOTICE: ${alert.district}/${alert.villageOrWard}]\n" +
      "${alert.title}\n" +
      "Place: ${alert.place}\n" +
      "Date: ${alert.eventDate} (${alert.eventTime})\n" +
      "Service: ${alert.service}\n" +
      "Contact your local ASHA worker or health centre for assistance."
  }
}
