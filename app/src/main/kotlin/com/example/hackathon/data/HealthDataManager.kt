package com.example.hackathon.data

import android.content.Context
<<<<<<< HEAD
import com.example.hackathon.R
=======
>>>>>>> origin/main
import com.example.hackathon.data.model.AshaProfile
import com.example.hackathon.data.model.AuditLogEntry
import com.example.hackathon.data.model.DailyHealthLog
import com.example.hackathon.data.model.DoctorProfile
import com.example.hackathon.data.model.DoctorVisitSummary
import com.example.hackathon.data.model.FamilyMember
import com.example.hackathon.data.model.PatientNote
import com.example.hackathon.data.model.PatientProfile
import com.example.hackathon.data.model.SharedCase
import com.example.hackathon.data.model.SyncQueueItem
import com.example.hackathon.data.model.mch.AncVisit
import com.example.hackathon.data.model.mch.ChildProfile
import com.example.hackathon.data.model.mch.GrowthRecord
import com.example.hackathon.data.model.mch.MchDangerSignCheck
import com.example.hackathon.data.model.mch.MchIds
import com.example.hackathon.data.model.mch.MchReminderInputs
import com.example.hackathon.data.model.mch.MchReminderKind
import com.example.hackathon.data.model.mch.MchReminderRequest
import com.example.hackathon.data.model.mch.MchSchedule
import com.example.hackathon.data.model.mch.MchSnapshot
import com.example.hackathon.data.model.mch.MotherProfile
import com.example.hackathon.data.model.mch.VaccinationRecord
import com.example.hackathon.data.persistence.LocalHealthDatabaseHelper
<<<<<<< HEAD
import com.example.hackathon.data.reports.SharedCaseReportUploader
=======
>>>>>>> origin/main
import com.example.hackathon.data.sync.MchSyncPayloads
import com.example.hackathon.data.sync.SyncManager
import com.example.hackathon.data.voice.DailyCheckInAudioUploader
import com.example.hackathon.data.voice.SharedCaseVoiceUploader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

object HealthDataManager {
  private var dbHelper: LocalHealthDatabaseHelper? = null
  private var appContext: Context? = null

  private val _patientProfile = MutableStateFlow(PatientProfile())
  val patientProfile: StateFlow<PatientProfile> = _patientProfile.asStateFlow()

  private val _dailyLogs = MutableStateFlow<List<DailyHealthLog>>(emptyList())
  val dailyLogs: StateFlow<List<DailyHealthLog>> = _dailyLogs.asStateFlow()

  // Patient Voice & Text Notes
  private val _patientNotes = MutableStateFlow<List<PatientNote>>(emptyList())
  val patientNotes: StateFlow<List<PatientNote>> = _patientNotes.asStateFlow()

  // Shared Cases (Patient side)
  private val _sharedCases = MutableStateFlow<List<SharedCase>>(emptyList())
  val sharedCases: StateFlow<List<SharedCase>> = _sharedCases.asStateFlow()

  // Shared Cases (Doctor side)
  private val _doctorSharedCases = MutableStateFlow<List<SharedCase>>(emptyList())
  val doctorSharedCases: StateFlow<List<SharedCase>> = _doctorSharedCases.asStateFlow()

  // Family profiles are populated from the signed-in user's account.
  val defaultFamilyMembers = emptyList<FamilyMember>()
  private val _familyMembers = MutableStateFlow(defaultFamilyMembers)
  val familyMembers: StateFlow<List<FamilyMember>> = _familyMembers.asStateFlow()

  private val _activeFamilyMember = MutableStateFlow(
    FamilyMember("", "", "Self", 0, "Not specified", "Not specified", "", "")
  )
  val activeFamilyMember: StateFlow<FamilyMember> = _activeFamilyMember.asStateFlow()

  // Master all-member lists for distinct per-member health storage
  private val _allDailyLogs = MutableStateFlow<List<DailyHealthLog>>(emptyList())
  private val _allPatientNotes = MutableStateFlow<List<PatientNote>>(emptyList())

  fun addFamilyMember(member: FamilyMember) {
    _familyMembers.value = _familyMembers.value + member
    setActiveFamilyMember(member)
  }

  fun setActiveFamilyMember(member: FamilyMember) {
    _activeFamilyMember.value = member
    refreshMemberData(member.id)
    appContext?.let(::persistFamilyMembers)
  }

  fun removeFamilyMember(memberId: String): Boolean {
    val context = appContext ?: return false
    val member = _familyMembers.value.firstOrNull { it.id == memberId } ?: return false
    if (memberId == _patientProfile.value.uid || member.relationship == "Self") return false

    val remaining = _familyMembers.value.filterNot { it.id == memberId }
    _familyMembers.value = remaining
    if (_activeFamilyMember.value.id == memberId) {
      val fallback = remaining.firstOrNull { it.relationship == "Self" || it.id == _patientProfile.value.uid }
        ?: remaining.firstOrNull()
        ?: FamilyMember("", "", "Self", 0, "Not specified", "Not specified", "", "")
      setActiveFamilyMember(fallback)
    }
    persistFamilyMembers(context)

    MedicineReminderManager.clearForPatient(context, memberId)
    MchReminderManager.clearForPatient(context, memberId)
    dbHelper?.clearAccountData(memberId)
    context.getSharedPreferences("medical_reports", Context.MODE_PRIVATE)
      .edit()
      .remove("reports_$memberId")
      .apply()
    File(context.filesDir, "reports/$memberId").deleteRecursively()
    return true
  }

  private fun persistFamilyMembers(context: Context) {
    val array = JSONArray()
    _familyMembers.value.forEach { member ->
      array.put(
        JSONObject()
          .put("id", member.id)
          .put("name", member.name)
          .put("relationship", member.relationship)
          .put("age", member.age)
          .put("gender", member.gender)
          .put("bloodGroup", member.bloodGroup)
          .put("allergies", member.allergies)
          .put("avatarInitial", member.avatarInitial)
      )
    }
    context.getSharedPreferences("healthpulse_prefs", Context.MODE_PRIVATE)
      .edit()
      .putString("family_members_v1", array.toString())
      .putString("active_family_member_id", _activeFamilyMember.value.id)
      .apply()
  }

  private fun decodeFamilyMembers(raw: String?): List<FamilyMember> {
    if (raw.isNullOrBlank()) return emptyList()
    return runCatching {
      val array = JSONArray(raw)
      (0 until array.length()).mapNotNull { index ->
        val item = array.optJSONObject(index) ?: return@mapNotNull null
        FamilyMember(
          id = item.optString("id"),
          name = item.optString("name"),
          relationship = item.optString("relationship").ifBlank { "Not specified" },
          age = item.optInt("age"),
          gender = item.optString("gender").ifBlank { "Not specified" },
          bloodGroup = item.optString("bloodGroup").ifBlank { "Not specified" },
          allergies = item.optString("allergies"),
          avatarInitial = item.optString("avatarInitial")
        )
      }
    }.getOrDefault(emptyList())
  }

  private fun refreshMemberData(memberId: String) {
    _dailyLogs.value = _allDailyLogs.value.filter {
      it.patientId == memberId
    }
    _patientNotes.value = _allPatientNotes.value.filter {
      it.patientId == memberId
    }
  }

  // Current Feeling Status (synced with Home screen Hero Card)
  private val _currentFeeling = MutableStateFlow("")
  val currentFeeling: StateFlow<String> = _currentFeeling.asStateFlow()

  fun setCurrentFeeling(feeling: String) {
    _currentFeeling.value = feeling
  }

  /**
   * Builds an exhaustive clinical context for internal in-app doctor visits.
   */
  fun buildActivePatientClinicalContext(): String {
    val active = _activeFamilyMember.value
    val profile = _patientProfile.value
    val currentLogs = _dailyLogs.value
    val recentLog = currentLogs.lastOrNull()
    val allSymptoms = currentLogs.flatMap { it.primarySymptoms }.distinct()
    val maxPain = currentLogs.maxOfOrNull { it.painSeverity } ?: 0

    return buildString {
      appendLine("PATIENT IDENTITY:")
      appendLine("• Name: ${active.name}")
      appendLine("• Household Member Role: ${active.relationship}")
      appendLine("• Age & Gender: ${active.age} years old, ${active.gender}")
      appendLine("• Blood Group: ${active.bloodGroup}")
      appendLine("• Verified Allergies: ${active.allergies} (CRITICAL SAFETY RULE: Never suggest or prescribe penicillin or beta-lactam antimicrobials)")
      appendLine("• Health Card: ${profile.insurance}")
      appendLine("• Location: ${profile.district.ifBlank { "Not provided" }} / ${profile.village.ifBlank { "Not provided" }}")
      appendLine()
      appendLine("CURRENT CLINICAL STATUS:")
      appendLine("• Today's Self-Reported Feeling: ${_currentFeeling.value}")
      if (recentLog != null) {
        appendLine("• Latest Recorded Vitals: ${recentLog.vitalsSnapshot}")
        appendLine("• Active Reported Symptoms: ${if (allSymptoms.isNotEmpty()) allSymptoms.joinToString(", ") else "None recorded"}")
        appendLine("• Peak Pain Severity: $maxPain/10")
        appendLine("• Patient's Notes: \"${recentLog.patientNotes}\"")
      }
      appendLine()
      appendLine("PRESCRIBED MEDICATIONS:")
      appendLine("• Medication data has not been provided.")
    }
  }

  /**
   * PRIVACY-COMPLIANT CLINICAL CONTEXT FOR AI REQUESTS.
   * Strips all patient identifiers (name, phone, village, health card number, photo,
   * emergency contact, and exact calendar dates) before dispatch to the Gemini model.
   * Transmits ONLY anonymized clinical facts: age band, biological sex, general allergy class,
   * symptoms, duration, severity, and vitals.
   */
  fun buildAnonymizedClinicalContext(): String {
    val active = _activeFamilyMember.value
    val currentLogs = _dailyLogs.value
    val recentLog = currentLogs.lastOrNull()
    val allSymptoms = currentLogs.flatMap { it.primarySymptoms }.distinct()
    val maxPain = currentLogs.maxOfOrNull { it.painSeverity } ?: 0

    val ageBand = when {
      active.age < 1 -> "Infant (< 1 yr)"
      active.age in 1..12 -> "Child (1-12 yrs)"
      active.age in 13..17 -> "Adolescent (13-17 yrs)"
      active.age in 18..35 -> "Young Adult (18-35 yrs)"
      active.age in 36..55 -> "Adult (36-55 yrs)"
      active.age in 56..70 -> "Older Adult (56-70 yrs)"
      else -> "Elderly (70+ yrs)"
    }

    val generalAllergyClass = when {
      active.allergies.contains("penicillin", ignoreCase = true) ||
      active.allergies.contains("amoxicillin", ignoreCase = true) ||
      active.allergies.contains("beta-lactam", ignoreCase = true) ->
        "Beta-lactam antibiotic allergy (Contraindicated: Penicillins, Amoxicillin)"
      active.allergies.isBlank() || active.allergies.equals("None", ignoreCase = true) ->
        "No known drug allergies reported"
      else -> "Drug allergy flagged on record"
    }

    val durationDays = currentLogs.size
    val durationText = if (durationDays > 0) "$durationDays recorded day(s)" else "Acute / new onset"

    return buildString {
      appendLine("ANONYMIZED CLINICAL DEMOGRAPHICS:")
      appendLine("• Age Band: $ageBand")
      appendLine("• Biological Sex: ${active.gender}")
      appendLine("• General Allergy Class: $generalAllergyClass")
      appendLine()
      appendLine("ANONYMIZED OBSERVATIONS:")
      appendLine("• Symptom Duration: $durationText")
      appendLine("• Reported Symptoms: ${if (allSymptoms.isNotEmpty()) allSymptoms.joinToString(", ") else "None recorded"}")
      appendLine("• Peak Pain Severity: $maxPain/10")
      if (recentLog != null && recentLog.vitalsSnapshot.isNotBlank()) {
        appendLine("• Vitals Snapshot: ${recentLog.vitalsSnapshot}")
      }
    }
  }

  fun buildInitialBotGreeting(): String {
    val active = _activeFamilyMember.value
    val greetingName = active.name.takeIf(String::isNotBlank)?.let { "$it. " }.orEmpty()
    return "Hello ${greetingName}I am your HealthPulse Manipur AI Bot. How are you feeling today? Tap a quick option below or describe your symptoms."
  }

  fun getInitialActionButtons(): List<String> {
    return listOf(
      "How to relieve my headache?",
      "How do I record my symptoms?",
      "What should I ask my doctor?",
      "How can I share my health summary?",
      "When should I call emergency services?"
    )
  }

  // Active AI Clinical Summary Transmitted to Doctor
  private val _doctorVisitSummary = MutableStateFlow<DoctorVisitSummary?>(null)
  val doctorVisitSummary: StateFlow<DoctorVisitSummary?> = _doctorVisitSummary.asStateFlow()

  private val _mchDataLoaded = MutableStateFlow(false)
  val mchDataLoaded: StateFlow<Boolean> = _mchDataLoaded.asStateFlow()

  private val _mchMothers = MutableStateFlow<List<MotherProfile>>(emptyList())
  val mchMothers: StateFlow<List<MotherProfile>> = _mchMothers.asStateFlow()

  private val _mchChildren = MutableStateFlow<List<ChildProfile>>(emptyList())
  val mchChildren: StateFlow<List<ChildProfile>> = _mchChildren.asStateFlow()

  private val _mchAncVisits = MutableStateFlow<List<AncVisit>>(emptyList())
  val mchAncVisits: StateFlow<List<AncVisit>> = _mchAncVisits.asStateFlow()

  private val _mchVaccinations = MutableStateFlow<List<VaccinationRecord>>(emptyList())
  val mchVaccinations: StateFlow<List<VaccinationRecord>> = _mchVaccinations.asStateFlow()

  private val _mchGrowthRecords = MutableStateFlow<List<GrowthRecord>>(emptyList())
  val mchGrowthRecords: StateFlow<List<GrowthRecord>> = _mchGrowthRecords.asStateFlow()

  private val _mchDangerSignChecks = MutableStateFlow<List<MchDangerSignCheck>>(emptyList())
  val mchDangerSignChecks: StateFlow<List<MchDangerSignCheck>> = _mchDangerSignChecks.asStateFlow()

  /**
   * Initializes SQLite database persistence and loads state across app restarts.
   */
  fun init(context: Context) {
    if (dbHelper != null) return
    appContext = context.applicationContext
    val helper = LocalHealthDatabaseHelper(context.applicationContext)
    dbHelper = helper

    // Remove only known legacy sample records and preserve user-created local records.
    helper.removeLegacyDemoData()

    // 2. Load Patient Profile
    val savedProfile = helper.loadPatientProfile()
    if (savedProfile != null) {
      _patientProfile.value = savedProfile
    }

    // 3. Load Daily Health Logs
    val savedLogs = helper.loadDailyLogs()
    _allDailyLogs.value = savedLogs

    // 4. Load Doctor Visit Summary
    val savedSummary = helper.loadDoctorSummary()
    _doctorVisitSummary.value = savedSummary

    // 5. Load Patient Notes
    _allPatientNotes.value = helper.loadPatientNotes(_patientProfile.value.uid)
    val prefs = context.getSharedPreferences("healthpulse_prefs", Context.MODE_PRIVATE)
    val savedMembers = decodeFamilyMembers(prefs.getString("family_members_v1", null))
    val self = if (_patientProfile.value.uid.isNotBlank()) familyMemberFor(_patientProfile.value) else null
    _familyMembers.value = if (self != null) {
      listOf(self) + savedMembers.filterNot { it.id == self.id || it.relationship == "Self" }
    } else {
      savedMembers
    }
    val activeId = prefs.getString("active_family_member_id", null)
    _activeFamilyMember.value = _familyMembers.value.firstOrNull { it.id == activeId }
      ?: self
      ?: _familyMembers.value.firstOrNull()
      ?: FamilyMember("", "", "Self", 0, "Not specified", "Not specified", "", "")
    persistFamilyMembers(context)
    refreshMemberData(_activeFamilyMember.value.id)

    // 6. Load Shared Cases
    _sharedCases.value = helper.loadSharedCasesForPatient(_patientProfile.value.uid)
    _doctorSharedCases.value = emptyList()

    reloadMchFromDb(helper)

    // Check pending sync items count
    SyncManager.checkLocalPendingCount(context)
  }

  private fun reloadMchFromDb(helper: LocalHealthDatabaseHelper) {
    val uid = _patientProfile.value.uid
    val mothers = helper.loadMotherProfiles(uid)
    val children = helper.loadChildProfiles(uid)
    _mchMothers.value = mothers
    _mchChildren.value = children
    _mchAncVisits.value = mothers.flatMap { helper.loadAncVisits(it.id) }
    _mchVaccinations.value = children.flatMap { helper.loadVaccinations(it.id) }
    _mchGrowthRecords.value = children.flatMap { helper.loadGrowthRecords(it.id) }
    _mchDangerSignChecks.value = helper.loadDangerSignChecks(uid)
    _mchDataLoaded.value = true
  }

  private fun clearMchMemory() {
    _mchMothers.value = emptyList()
    _mchChildren.value = emptyList()
    _mchAncVisits.value = emptyList()
    _mchVaccinations.value = emptyList()
    _mchGrowthRecords.value = emptyList()
    _mchDangerSignChecks.value = emptyList()
    _mchDataLoaded.value = true
  }

  fun updatePatientProfile(profile: PatientProfile) {
    _patientProfile.value = profile
    dbHelper?.savePatientProfile(profile)
    dbHelper?.let(::reloadMchFromDb)

    val self = familyMemberFor(profile)
    _familyMembers.value = if (_familyMembers.value.any { it.id == profile.uid }) {
      _familyMembers.value.map { member -> if (member.id == profile.uid) self else member }
    } else {
      listOf(self) + _familyMembers.value
    }
    if (_activeFamilyMember.value.id == profile.uid || _activeFamilyMember.value.relationship == "Self") {
      _activeFamilyMember.value = self
    }
    appContext?.let(::persistFamilyMembers)
  }

  fun replacePatientSharedCases(cases: List<SharedCase>) {
    _sharedCases.value = cases
    cases.forEach { dbHelper?.saveSharedCase(it) }
  }

  fun replaceDoctorSharedCases(cases: List<SharedCase>) {
    _doctorSharedCases.value = cases
    cases.forEach { dbHelper?.saveSharedCase(it) }
  }

  fun replacePendingDoctors(doctors: List<DoctorProfile>) {
    _pendingDoctors.value = doctors
  }

  fun replacePendingAshas(ashas: List<AshaProfile>) {
    _pendingAshas.value = ashas
  }

  private fun familyMemberFor(profile: PatientProfile) = FamilyMember(
    id = profile.uid,
    name = profile.name,
    relationship = "Self",
    age = profile.age,
    gender = profile.gender.ifBlank { "Not specified" },
    bloodGroup = profile.bloodGroup.ifBlank { "Not specified" },
    allergies = profile.allergies,
    avatarInitial = profile.name.take(1).uppercase().ifBlank { "P" }
  )

  fun clearDemoDataForLiveUser(
    uid: String,
    name: String,
    email: String,
    isDoctor: Boolean
  ) {
    _dailyLogs.value = emptyList()
    _allDailyLogs.value = emptyList()
    _patientNotes.value = emptyList()
    _allPatientNotes.value = emptyList()
    _sharedCases.value = emptyList()
    _doctorSharedCases.value = emptyList()
    _doctorVisitSummary.value = null
    clearMchMemory()
    _familyMembers.value = emptyList()
    _activeFamilyMember.value = FamilyMember("", "", "Self", 0, "Not specified", "Not specified", "", "")

    if (isDoctor) {
      _patientProfile.value = PatientProfile()
    } else {
      val freshProfile = PatientProfile(
        uid = uid,
        email = email,
        name = name,
        age = 0,
        gender = "Not specified",
        bloodGroup = "Not specified",
        allergies = "",
        emergencyContact = "",
        sosPhone = "",
        insurance = ""
      )
      _patientProfile.value = freshProfile
      val self = familyMemberFor(freshProfile)
      _familyMembers.value = listOf(self)
      _activeFamilyMember.value = self
    }
    appContext?.let(::persistFamilyMembers)
  }

  /**
   * Clears ALL local data associated with a user account:
   * - In-memory StateFlows
   * - SQLite rows (profile, logs, notes, shared cases, audit logs, sync queue)
   * - Media files (profile photo, audio notes, PDFs)
   * - SharedPreferences (role/name)
   */
  suspend fun clearAllData(uid: String, context: Context) {
    if (uid.isNotBlank()) {
      MedicineReminderManager.clearForPatient(context, uid)
      MchReminderManager.clearForPatient(context, uid)
    }
    val profileBeforeClear = _patientProfile.value
    _patientProfile.value = PatientProfile()

    // 1. Clear in-memory StateFlows (same as clearDemoDataForLiveUser)
    _dailyLogs.value = emptyList()
    _allDailyLogs.value = emptyList()
    _patientNotes.value = emptyList()
    _allPatientNotes.value = emptyList()
    _sharedCases.value = emptyList()
    _doctorSharedCases.value = emptyList()
    _doctorVisitSummary.value = null
    clearMchMemory()
    _familyMembers.value = emptyList()
    _activeFamilyMember.value = FamilyMember("", "", "Self", 0, "Not specified", "Not specified", "", "")
    _currentFeeling.value = ""

    if (uid.isNotBlank()) {
      dbHelper?.clearAccountData(uid)
    }

    // 3. Delete media files
    // Profile photo
    val currentProfile = profileBeforeClear
    if (currentProfile.photoUri?.isNotBlank() == true) {
      val photoFile = File(currentProfile.photoUri)
      photoFile.delete()
    }
    // Audio notes stored in files/notes/
    val notesDir = File(context.filesDir, "notes")
    notesDir.listFiles()?.forEach { it.delete() }
    // Profile photos stored in files/profiles/
    val profilesDir = File(context.filesDir, "profiles")
    profilesDir.listFiles()?.forEach { it.delete() }
    // Patient report photos and their index are kept separately for each account.
    File(context.filesDir, "reports/$uid").deleteRecursively()
    context.getSharedPreferences("medical_reports", Context.MODE_PRIVATE)
      .edit()
      .remove("reports_$uid")
      .apply()
    // PDF briefs in cache
    val cacheDir = context.cacheDir
    cacheDir.listFiles()?.forEach { if (it.name.startsWith("healthpulse_clinical_brief")) it.delete() }

    // 4. Clear SharedPreferences (role/name)
    val prefs = context.getSharedPreferences("healthpulse_prefs", Context.MODE_PRIVATE).edit()
    prefs
      .remove("user_role")
      .remove("user_name")
      .remove("family_members_v1")
      .remove("active_family_member_id")
      .apply()

    runCatching {
      com.example.hackathon.data.emergency.LiveLocationManager.stopTracking(context)
    }
    runCatching {
      androidx.work.WorkManager.getInstance(context.applicationContext)
        .cancelUniqueWork("healthpulse_firestore_sync")
    }
  }

  fun updatePatientPhoto(photoUri: String) {
    _patientProfile.value = _patientProfile.value.copy(photoUri = photoUri)
    dbHelper?.savePatientProfile(_patientProfile.value)
  }

  fun addDailyLog(log: DailyHealthLog, context: Context? = null) {
    val currentUid = _patientProfile.value.uid
    val targetPatientId = when {
      log.patientId.isNotBlank() -> log.patientId
      _activeFamilyMember.value.id.isNotBlank() -> _activeFamilyMember.value.id
      currentUid.isNotBlank() -> currentUid
      else -> _activeFamilyMember.value.id
    }
    val memberLog = log.copy(patientId = targetPatientId)
    _allDailyLogs.value = _allDailyLogs.value + memberLog
    refreshMemberData(_activeFamilyMember.value.id)
    dbHelper?.saveDailyLog(memberLog)

    // Firestore rules require patientId == the signed-in UID. FM-... family records stay
    // local-only unless a real delegated-ownership model is added on the backend.
    val canQueueForOwner = targetPatientId == currentUid && !targetPatientId.startsWith("FM-")
    if (!canQueueForOwner) return

    // Enqueue for Firestore background sync
    val payload = JSONObject().apply {
      put("id", memberLog.id)
      put("patientId", memberLog.patientId)
      put("timestamp", memberLog.timestamp)
      put("overallFeeling", memberLog.overallFeeling)
      put("bodyRegion", memberLog.bodyRegion)
      put("primarySymptoms", memberLog.primarySymptoms.joinToString(","))
      put("painSeverity", memberLog.painSeverity)
      put("duration", memberLog.duration)
      put("vitalsSnapshot", memberLog.vitalsSnapshot)
      put("systolic", memberLog.systolic)
      put("diastolic", memberLog.diastolic)
      put("pulse", memberLog.pulse)
      put("strokeFaceDroop", memberLog.strokeFaceDroop)
      put("strokeArmWeakness", memberLog.strokeArmWeakness)
      put("strokeSpeechDifficulty", memberLog.strokeSpeechDifficulty)
      put("strokeSevereHeadache", memberLog.strokeSevereHeadache)
      put("balanceDizziness", memberLog.balanceDizziness)
      put("chestPainBreathlessness", memberLog.chestPainBreathlessness)
      memberLog.restedBeforeReading?.let { put("restedBeforeReading", it) }
      memberLog.medicationTakenStatus?.let { put("medicationTakenStatus", it) }
      put("triggerTags", org.json.JSONArray(memberLog.triggerTags))
      put("patientNotes", memberLog.patientNotes)
      put("audioNoteUrl", memberLog.audioNoteUrl)
      put("audioDurationSec", memberLog.audioDurationSec)
      put("aiPreliminaryFeedback", memberLog.aiPreliminaryFeedback)
    }
    dbHelper?.enqueueSyncItem(
      SyncQueueItem(
        id = "SYNC-LOG-${memberLog.id}",
        entityType = "CHECK_IN",
        entityId = memberLog.id,
        payloadJson = payload.toString()
      )
    )
    if (context != null) {
      SyncManager.triggerSync(context)
    }
  }

  fun addPatientNote(note: PatientNote, context: Context? = null) {
    val currentUid = _patientProfile.value.uid
    val targetPatientId = when {
      note.patientId.isNotBlank() -> note.patientId
      _activeFamilyMember.value.id.isNotBlank() -> _activeFamilyMember.value.id
      currentUid.isNotBlank() -> currentUid
      else -> _activeFamilyMember.value.id
    }
    val memberNote = note.copy(patientId = targetPatientId)
    _allPatientNotes.value = listOf(memberNote) + _allPatientNotes.value
    refreshMemberData(_activeFamilyMember.value.id)
    dbHelper?.savePatientNote(memberNote)

    // Delegated FM-... records have no backend ownership rule; keep them on this phone.
    val canQueueForOwner = targetPatientId == currentUid && !targetPatientId.startsWith("FM-")
    if (!canQueueForOwner) return

    val payload = JSONObject().apply {
      put("id", memberNote.id)
      put("patientId", memberNote.patientId)
      put("timestamp", memberNote.timestamp)
      put("audioFilePath", memberNote.audioFilePath)
      put("audioDurationSec", memberNote.audioDurationSec)
      put("typedText", memberNote.typedText)
      put("transcriptText", memberNote.transcriptText)
      put("isTranscribed", memberNote.isTranscribed)
      put("languageCode", memberNote.languageCode)
      put("isAssistedEntry", memberNote.isAssistedEntry)
      put("assistedByRole", memberNote.assistedByRole)
    }
    dbHelper?.enqueueSyncItem(
      SyncQueueItem(
        id = "SYNC-NOTE-${memberNote.id}",
        entityType = "PATIENT_NOTE",
        entityId = memberNote.id,
        payloadJson = payload.toString()
      )
    )
    if (context != null) {
      SyncManager.triggerSync(context)
    }
  }

  fun deletePatientNote(noteId: String) {
    _allPatientNotes.value = _allPatientNotes.value.filter { it.id != noteId }
    refreshMemberData(_activeFamilyMember.value.id)
  }

  fun countNotesToday(patientId: String): Int {
    return dbHelper?.countNotesToday(patientId) ?: 0
  }

  fun shareCaseWithDoctor(case: SharedCase, context: Context? = null) {
    _sharedCases.value = listOf(case) + _sharedCases.value
    _doctorSharedCases.value = listOf(case) + _doctorSharedCases.value
    dbHelper?.saveSharedCase(case)

    val payload = JSONObject().apply {
      put("id", case.id)
      put("patientId", case.patientId)
      put("patientName", case.patientName)
      put("patientAge", case.patientAge)
      put("patientGender", case.patientGender)
      put("patientVillage", case.patientVillage)
      put("doctorId", case.doctorId)
      put("doctorName", case.doctorName)
      put("ashaId", case.ashaId)
      put("ashaName", case.ashaName)
      put("doctorSpecialty", case.doctorSpecialty)
      put("riskLevel", case.riskLevel)
      put("chiefComplaint", case.chiefComplaint)
      put("briefJson", case.briefJson)
      put("isRevoked", case.isRevoked)
      put("createdAt", case.createdAt)
      put("doctorReply", case.doctorReply)
      put("doctorReviewed", case.doctorReviewed)
      put("syncStatus", case.syncStatus)
      put("patientPhotoUri", case.patientPhotoUri)
      put("rangeStart", case.rangeStart)
      put("rangeEnd", case.rangeEnd)
      put("includedCheckIns", org.json.JSONArray().apply {
        case.includedCheckIns.forEach { checkIn ->
          put(JSONObject().apply {
            put("id", checkIn.id)
            put("timestamp", checkIn.timestamp)
            put("overallFeeling", checkIn.overallFeeling)
            put("systolic", checkIn.systolic)
            put("diastolic", checkIn.diastolic)
            put("pulse", checkIn.pulse)
            put("strokeFaceDroop", checkIn.strokeFaceDroop)
            put("strokeArmWeakness", checkIn.strokeArmWeakness)
            put("strokeSpeechDifficulty", checkIn.strokeSpeechDifficulty)
            put("strokeSevereHeadache", checkIn.strokeSevereHeadache)
            put("balanceDizziness", checkIn.balanceDizziness)
            put("chestPainBreathlessness", checkIn.chestPainBreathlessness)
            checkIn.restedBeforeReading?.let { put("restedBeforeReading", it) }
            checkIn.medicationTakenStatus?.let { put("medicationTakenStatus", it) }
            put("triggerTags", org.json.JSONArray(checkIn.triggerTags))
            put("patientNotes", checkIn.patientNotes)
            put("audioNoteUrl", checkIn.audioNoteUrl)
            put("audioDurationSec", checkIn.audioDurationSec)
          })
        }
      })
      put("voiceNoteUrl", case.voiceNoteUrl)
      put("voiceNoteDurationSec", case.voiceNoteDurationSec)
      put("providerVoiceReplyUrl", case.providerVoiceReplyUrl)
      put("providerVoiceReplyDurationSec", case.providerVoiceReplyDurationSec)
      put("replyProviderName", case.replyProviderName)
      put("replyProviderRole", case.replyProviderRole)
      put("sharedReports", org.json.JSONArray(case.sharedReports))
      put("sharedNotes", org.json.JSONArray().apply {
        case.sharedNotes.forEach { note ->
          put(JSONObject().apply {
            put("id", note.id)
            put("patientId", note.patientId)
            put("timestamp", note.timestamp)
            put("typedText", note.typedText)
            put("transcriptText", note.transcriptText)
            put("languageCode", note.languageCode)
          })
        }
      })
      case.sharedLatitude?.let { put("sharedLatitude", it) }
      case.sharedLongitude?.let { put("sharedLongitude", it) }
      case.sharedLocationAccuracyMeters?.let { put("sharedLocationAccuracyMeters", it) }
      case.sharedLocationAt?.let { put("sharedLocationAt", it) }
    }
    dbHelper?.enqueueSyncItem(
      SyncQueueItem(
        id = "SYNC-CASE-${case.id}",
        entityType = "SHARED_CASE",
        entityId = case.id,
        payloadJson = payload.toString()
      )
    )
    if (context != null) {
      SyncManager.triggerSync(context)
    }
  }

  fun updateDoctorReply(
    caseId: String,
    reply: String,
    doctorId: String
  ) {
    _doctorSharedCases.value = _doctorSharedCases.value.map {
      if (it.id == caseId) it.copy(doctorReply = reply, doctorReviewed = true) else it
    }
    _sharedCases.value = _sharedCases.value.map {
      if (it.id == caseId) it.copy(doctorReply = reply, doctorReviewed = true) else it
    }
    (_doctorSharedCases.value + _sharedCases.value)
      .firstOrNull { it.id == caseId }
      ?.let { dbHelper?.saveSharedCase(it) }
  }

  fun updateProviderReply(
    caseId: String,
    reply: String,
    providerName: String,
    providerRole: String,
    voiceUrl: String = "",
    voiceDurationSec: Int = 0
  ): SharedCase? {
    fun apply(case: SharedCase) = case.copy(
      doctorReply = reply,
      doctorReviewed = true,
      providerVoiceReplyUrl = voiceUrl,
      providerVoiceReplyDurationSec = voiceDurationSec,
      replyProviderName = providerName,
      replyProviderRole = providerRole
    )
    var updatedCase: SharedCase? = null
    _doctorSharedCases.value = _doctorSharedCases.value.map { case ->
      if (case.id == caseId) apply(case).also { updatedCase = it } else case
    }
    _sharedCases.value = _sharedCases.value.map { case ->
      if (case.id == caseId) apply(case).also { updatedCase = it } else case
    }
    updatedCase?.let { dbHelper?.saveSharedCase(it) }
    return updatedCase
  }

  suspend fun sendCareTeamUpdate(
    context: Context? = null,
    doctorId: String,
    doctorName: String,
    doctorSpecialty: String,
    ashaId: String = "",
    ashaName: String = "",
    latestNote: PatientNote? = null,
    sharedLatitude: Double? = null,
    sharedLongitude: Double? = null,
    sharedLocationAccuracyMeters: Double? = null,
    sharedLocationAt: Long? = null,
    checkIns: List<DailyHealthLog>,
    rangeStart: Long,
    rangeEnd: Long,
    voiceFile: File? = null,
<<<<<<< HEAD
    voiceDurationSec: Int = 0,
    reportFiles: List<File> = emptyList(),
    reportTitles: List<String> = emptyList()
=======
    voiceDurationSec: Int = 0
>>>>>>> origin/main
  ): SharedCase {
    val caseId = "CASE-${UUID.randomUUID()}"
    val patientUid = _patientProfile.value.uid
    // A failed voice upload must not block the text/vitals case from being saved and queued.
    // The audio remains on this phone; the case simply goes out without that attachment.
    val voiceUrl = if (voiceFile != null) {
      SharedCaseVoiceUploader.upload(patientUid, caseId, "patient", voiceFile).getOrElse { "" }
    } else ""
<<<<<<< HEAD
    val reportAttachments = reportFiles.mapIndexed { index, file ->
      val url = SharedCaseReportUploader.upload(patientUid, caseId, file).getOrThrow()
      val title = reportTitles.getOrNull(index)?.takeIf(String::isNotBlank)
        ?: context?.getString(R.string.reports_attachment_name, index + 1)
        ?: (index + 1).toString()
      "$title — $url"
    }
=======
>>>>>>> origin/main
    val sharedCheckInAudioUrls = checkIns.mapNotNull { log ->
      val url = log.audioNoteUrl.takeIf(String::isNotBlank) ?: return@mapNotNull null
      val sharedUrl = DailyCheckInAudioUploader.copyToSharedCase(patientUid, caseId, log.id, url).getOrNull() ?: url
      log.id to sharedUrl
    }.toMap()
    return CareConnectionManager.sendHealthUpdateToCareTeam(
      context = context,
      patient = _patientProfile.value,
      logs = checkIns,
      ashaName = ashaName,
      ashaId = ashaId,
      doctorName = doctorName,
      doctorSpecialty = doctorSpecialty,
      latestNote = latestNote,
      doctorId = doctorId,
      sharedLatitude = sharedLatitude,
      sharedLongitude = sharedLongitude,
      sharedLocationAccuracyMeters = sharedLocationAccuracyMeters,
      sharedLocationAt = sharedLocationAt,
      caseId = caseId,
      checkIns = checkIns,
      rangeStart = rangeStart,
      rangeEnd = rangeEnd,
      voiceNoteUrl = voiceUrl,
      voiceNoteDurationSec = voiceDurationSec,
<<<<<<< HEAD
      sharedCheckInAudioUrls = sharedCheckInAudioUrls,
      sharedReports = reportAttachments,
      attachedReportTitles = reportTitles
=======
      sharedCheckInAudioUrls = sharedCheckInAudioUrls
>>>>>>> origin/main
    )
  }

  fun getCareSummaryForRole(role: String): String {
    return CareConnectionManager.buildRoleSpecificMessage(
      role = role,
      patient = _patientProfile.value,
      logs = _dailyLogs.value
    )
  }

  fun revokeSharedCase(caseId: String, context: Context? = null) {
    dbHelper?.setSharedCaseRevoked(caseId, true)
    _sharedCases.value = _sharedCases.value.map {
      if (it.id == caseId) it.copy(isRevoked = true) else it
    }
    _doctorSharedCases.value = _doctorSharedCases.value.filter { it.id != caseId }

    val payload = JSONObject().apply {
      put("id", caseId)
      put("patientId", _patientProfile.value.uid)
      put("isRevoked", true)
    }
    dbHelper?.enqueueSyncItem(
      SyncQueueItem(
        id = "SYNC-REVOKE-$caseId",
        entityType = "SHARED_CASE",
        entityId = caseId,
        payloadJson = payload.toString()
      )
    )
    if (context != null) {
      SyncManager.triggerSync(context)
    }
  }

  fun recordDoctorAuditLog(
    caseId: String,
    patientId: String,
    doctorId: String,
    doctorName: String,
    action: String,
    context: Context? = null
  ) {
    val logId = "AUDIT-${System.currentTimeMillis()}-${(1000..9999).random()}"
    val entry = AuditLogEntry(
      id = logId,
      caseId = caseId,
      patientId = patientId,
      doctorId = doctorId,
      doctorName = doctorName,
      action = action,
      timestamp = System.currentTimeMillis()
    )
    dbHelper?.saveAuditLog(entry)

    val payload = JSONObject().apply {
      put("id", entry.id)
      put("caseId", entry.caseId)
      put("patientId", entry.patientId)
      put("doctorId", entry.doctorId)
      put("doctorName", entry.doctorName)
      put("action", entry.action)
      put("timestamp", entry.timestamp)
    }
    dbHelper?.enqueueSyncItem(
      SyncQueueItem(
        id = "SYNC-AUDIT-${entry.id}",
        entityType = "AUDIT_LOG",
        entityId = entry.id,
        payloadJson = payload.toString()
      )
    )
    if (context != null) {
      SyncManager.triggerSync(context)
    }
  }

  fun setDoctorVisitSummary(summary: DoctorVisitSummary) {
    _doctorVisitSummary.value = summary
    dbHelper?.saveDoctorSummary(summary)
  }

  fun markDoctorReviewed() {
    val updated = _doctorVisitSummary.value?.copy(doctorReviewed = true)
    _doctorVisitSummary.value = updated
    if (updated != null) {
      dbHelper?.saveDoctorSummary(updated)
    }
  }

  // =========================================================================
  // ADMIN AUTHORITY: INCOMING DOCTOR & ASHA REGISTRATION APPROVALS
  // =========================================================================

  private val _pendingDoctors = MutableStateFlow<List<DoctorProfile>>(emptyList())
  val pendingDoctors: StateFlow<List<DoctorProfile>> = _pendingDoctors.asStateFlow()

  private val _pendingAshas = MutableStateFlow<List<AshaProfile>>(emptyList())
  val pendingAshas: StateFlow<List<AshaProfile>> = _pendingAshas.asStateFlow()

  fun addPendingDoctor(doctor: DoctorProfile) {
    _pendingDoctors.value = listOf(doctor) + _pendingDoctors.value.filter { it.uid != doctor.uid && it.email != doctor.email }
  }

  fun addPendingAsha(asha: AshaProfile) {
    _pendingAshas.value = listOf(asha) + _pendingAshas.value.filter { it.uid != asha.uid && it.email != asha.email }
  }

  suspend fun syncPendingRegistrationsFromFirestore(): Result<Unit> {
    val repository = com.example.hackathon.data.firebase.FirebaseHealthRepository()
    return runCatching {
      _pendingDoctors.value = repository.fetchPendingDoctors().getOrThrow()
      _pendingAshas.value = repository.fetchPendingAshas().getOrThrow()
    }
  }

  private fun mchOwner(explicitUid: String): String =
    explicitUid.ifBlank { _activeFamilyMember.value.id.ifBlank { _patientProfile.value.uid } }

  private fun finishMchSave(
    context: Context?,
    entityType: String,
    entityId: String,
    payload: JSONObject
  ) {
    dbHelper?.enqueueSyncItem(
      SyncQueueItem(
        id = MchIds.sync(entityType, entityId),
        entityType = entityType,
        entityId = entityId,
        payloadJson = payload.toString()
      )
    )
    context?.let(SyncManager::triggerSync)
  }

  private fun updateAncReminder(context: Context, visit: AncVisit) {
    val reminderId = MchReminderInputs.reminderId(MchReminderKind.ANC, visit.id)
    val dueAt = visit.dueAt
    if (visit.completedAt == null && dueAt != null && MchReminderInputs.isValidDueDate(dueAt)) {
      val content = MchReminderInputs.content(MchReminderKind.ANC, visit.title.ifBlank { visit.milestoneKey })
      MchReminderManager.scheduleDueDate(
        context,
        MchReminderRequest(
          id = reminderId,
          kind = MchReminderKind.ANC,
          patientUid = visit.patientUid,
          dueAt = dueAt,
          title = content.first,
          message = content.second
        )
      )
    } else {
      MchReminderManager.cancelReminder(context, visit.patientUid, reminderId)
    }
  }

  private fun updateVaccineReminder(context: Context, record: VaccinationRecord) {
    val reminderId = MchReminderInputs.reminderId(MchReminderKind.VACCINATION, record.id)
    val dueAt = record.dueAt
    if (record.administeredAt == null && dueAt != null && MchReminderInputs.isValidDueDate(dueAt)) {
      val content = MchReminderInputs.content(MchReminderKind.VACCINATION, record.label)
      MchReminderManager.scheduleDueDate(
        context,
        MchReminderRequest(
          id = reminderId,
          kind = MchReminderKind.VACCINATION,
          patientUid = record.patientUid,
          dueAt = dueAt,
          title = content.first,
          message = content.second
        )
      )
    } else {
      MchReminderManager.cancelReminder(context, record.patientUid, reminderId)
    }
  }

  fun saveMotherProfile(profile: MotherProfile, context: Context? = null) {
    val owner = mchOwner(profile.patientUid)
    val now = System.currentTimeMillis()
    val stored = profile.copy(
      id = profile.id.ifBlank { MchIds.mother() },
      patientUid = owner,
      guardianUid = profile.guardianUid.ifBlank { owner },
      edd = profile.lmpDate?.let(MchSchedule::expectedDeliveryDate) ?: profile.edd,
      currentGestationalWeek = profile.lmpDate?.let { MchSchedule.gestationalWeekAt(it) }
        ?: profile.currentGestationalWeek,
      updatedAt = now
    )
    _mchMothers.value = _mchMothers.value.filterNot { it.id == stored.id } + stored
    dbHelper?.saveMotherProfile(stored)
    finishMchSave(context, MchSyncPayloads.MOTHER, stored.id, MchSyncPayloads.toJson(stored))
  }

  fun saveChildProfile(profile: ChildProfile, context: Context? = null) {
    val owner = mchOwner(profile.patientUid)
    val stored = profile.copy(
      id = profile.id.ifBlank { MchIds.child() },
      patientUid = owner,
      guardianUid = profile.guardianUid.ifBlank { owner },
      updatedAt = System.currentTimeMillis()
    )
    _mchChildren.value = _mchChildren.value.filterNot { it.id == stored.id } + stored
    dbHelper?.saveChildProfile(stored)
    finishMchSave(context, MchSyncPayloads.CHILD, stored.id, MchSyncPayloads.toJson(stored))
  }

  fun saveAncVisit(visit: AncVisit, context: Context? = null) {
    val owner = mchOwner(visit.patientUid)
    val mother = _mchMothers.value.firstOrNull { it.id == visit.motherProfileId }
    val stored = visit.copy(
      id = visit.id.ifBlank { MchIds.ancVisit() },
      patientUid = owner,
      guardianUid = visit.guardianUid.ifBlank { owner },
      title = visit.title.ifBlank {
        MchSchedule.ancMilestones.firstOrNull { it.key == visit.milestoneKey }?.title.orEmpty()
      },
      dueAt = visit.dueAt ?: mother?.lmpDate?.let { MchSchedule.ancDueAt(it, visit.milestoneKey) },
      updatedAt = System.currentTimeMillis()
    )
    _mchAncVisits.value = _mchAncVisits.value.filterNot { it.id == stored.id } + stored
    dbHelper?.saveAncVisit(stored)
    finishMchSave(context, MchSyncPayloads.ANC_VISIT, stored.id, MchSyncPayloads.toJson(stored))
    context?.let { updateAncReminder(it, stored) }
  }

  fun saveVaccinationRecord(record: VaccinationRecord, context: Context? = null) {
    val owner = mchOwner(record.patientUid)
    val child = _mchChildren.value.firstOrNull { it.id == record.childProfileId }
    val dose = MchSchedule.vaccineDoses.firstOrNull { it.code == record.vaccineCode }
    val stored = record.copy(
      id = record.id.ifBlank { MchIds.vaccination() },
      patientUid = owner,
      guardianUid = record.guardianUid.ifBlank { owner },
      label = record.label.ifBlank { dose?.label.orEmpty() },
      windowLabel = record.windowLabel.ifBlank { dose?.windowLabel.orEmpty() },
      dueAt = record.dueAt ?: child?.dateOfBirth?.let { MchSchedule.vaccineDueAt(it, record.vaccineCode) },
      status = if (record.administeredAt != null) "ADMINISTERED" else record.status,
      updatedAt = System.currentTimeMillis()
    )
    _mchVaccinations.value = _mchVaccinations.value.filterNot { it.id == stored.id } + stored
    dbHelper?.saveVaccinationRecord(stored)
    finishMchSave(context, MchSyncPayloads.VACCINATION, stored.id, MchSyncPayloads.toJson(stored))
    context?.let { updateVaccineReminder(it, stored) }
  }

  fun saveGrowthRecord(record: GrowthRecord, context: Context? = null) {
    val owner = mchOwner(record.patientUid)
    val stored = record.copy(
      id = record.id.ifBlank { MchIds.growth() },
      patientUid = owner,
      guardianUid = record.guardianUid.ifBlank { owner },
      updatedAt = System.currentTimeMillis()
    )
    _mchGrowthRecords.value = listOf(stored) + _mchGrowthRecords.value.filterNot { it.id == stored.id }
    dbHelper?.saveGrowthRecord(stored)
    finishMchSave(context, MchSyncPayloads.GROWTH, stored.id, MchSyncPayloads.toJson(stored))
  }

  fun saveDangerSignCheck(check: MchDangerSignCheck, context: Context? = null) {
    val owner = mchOwner(check.patientUid)
    val stored = check.copy(
      id = check.id.ifBlank { MchIds.dangerSign() },
      patientUid = owner,
      guardianUid = check.guardianUid.ifBlank { owner },
      updatedAt = System.currentTimeMillis()
    )
    _mchDangerSignChecks.value = listOf(stored) + _mchDangerSignChecks.value.filterNot { it.id == stored.id }
    dbHelper?.saveDangerSignCheck(stored)
    finishMchSave(context, MchSyncPayloads.DANGER_SIGN, stored.id, MchSyncPayloads.toJson(stored))
  }

  private fun reloadMchAfterDelete() {
    val helper = dbHelper
    if (helper != null) reloadMchFromDb(helper) else clearMchMemory()
  }

  fun deleteMotherProfile(id: String) {
    dbHelper?.deleteMotherProfile(id)
    reloadMchAfterDelete()
  }

  fun deleteChildProfile(id: String) {
    dbHelper?.deleteChildProfile(id)
    reloadMchAfterDelete()
  }

  fun deleteAncVisit(id: String) {
    dbHelper?.deleteAncVisit(id)
    reloadMchAfterDelete()
  }

  fun deleteVaccinationRecord(id: String) {
    dbHelper?.deleteVaccinationRecord(id)
    reloadMchAfterDelete()
  }

  fun deleteGrowthRecord(id: String) {
    dbHelper?.deleteGrowthRecord(id)
    reloadMchAfterDelete()
  }

  fun deleteDangerSignCheck(id: String) {
    dbHelper?.deleteDangerSignCheck(id)
    reloadMchAfterDelete()
  }

  fun motherProfilesFor(patientUid: String): List<MotherProfile> =
    _mchMothers.value.filter { it.patientUid == patientUid || it.guardianUid == patientUid }

  fun childProfilesFor(patientUid: String): List<ChildProfile> =
    _mchChildren.value.filter { it.patientUid == patientUid || it.guardianUid == patientUid }

  fun ancVisitsFor(motherProfileId: String): List<AncVisit> =
    _mchAncVisits.value.filter { it.motherProfileId == motherProfileId }

  fun vaccinationsFor(childProfileId: String): List<VaccinationRecord> =
    _mchVaccinations.value.filter { it.childProfileId == childProfileId }

  fun growthRecordsFor(childProfileId: String): List<GrowthRecord> =
    _mchGrowthRecords.value.filter { it.childProfileId == childProfileId }

  fun dangerSignChecksFor(patientUid: String): List<MchDangerSignCheck> =
    _mchDangerSignChecks.value.filter { it.patientUid == patientUid || it.guardianUid == patientUid }

  fun mchSnapshotFor(patientUid: String, sharedWithAshaOnly: Boolean = false): MchSnapshot =
    dbHelper?.loadMchSnapshot(patientUid, sharedWithAshaOnly) ?: MchSnapshot()

  fun sharedWithAshaSnapshotFor(patientUid: String): MchSnapshot = mchSnapshotFor(patientUid, true)

}
