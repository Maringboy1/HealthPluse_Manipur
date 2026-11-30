package com.example.hackathon.data.persistence

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.hackathon.data.model.AuditLogEntry
import com.example.hackathon.data.model.DailyHealthLog
import com.example.hackathon.data.model.DoctorVisitSummary
import com.example.hackathon.data.model.PatientNote
import com.example.hackathon.data.model.PatientProfile
import com.example.hackathon.data.model.SharedCase
import com.example.hackathon.data.model.SharedCheckIn
import com.example.hackathon.data.model.SyncQueueItem
import com.example.hackathon.data.model.mch.AncVisit
import com.example.hackathon.data.model.mch.ChildProfile
import com.example.hackathon.data.model.mch.GrowthRecord
import com.example.hackathon.data.model.mch.MchDangerSignCheck
import com.example.hackathon.data.model.mch.MchSnapshot
import com.example.hackathon.data.model.mch.MotherProfile
import com.example.hackathon.data.model.mch.VaccinationRecord
import org.json.JSONArray
import org.json.JSONObject

class LocalHealthDatabaseHelper(context: Context) : SQLiteOpenHelper(
  context.applicationContext,
  DATABASE_NAME,
  null,
  DATABASE_VERSION
) {

  companion object {
    private const val DATABASE_NAME = "healthpulse_manipur.db"
    private const val DATABASE_VERSION = 10

    private const val TABLE_PROFILE = "patient_profile"
    private const val TABLE_LOGS = "daily_health_logs"
    private const val TABLE_SUMMARY = "doctor_summary"
    private const val TABLE_NOTES = "patient_notes"
    private const val TABLE_SHARED_CASES = "shared_cases"
    private const val TABLE_SYNC_QUEUE = "sync_queue"
    private const val TABLE_AUDIT_LOGS = "audit_logs"

    private const val TABLE_MCH_MOTHERS = "mch_mothers"
    private const val TABLE_MCH_CHILDREN = "mch_children"
    private const val TABLE_MCH_ANC_VISITS = "mch_anc_visits"
    private const val TABLE_MCH_VACCINATIONS = "mch_vaccinations"
    private const val TABLE_MCH_GROWTH = "mch_growth_records"
    private const val TABLE_MCH_DANGER_SIGNS = "mch_danger_signs"

    private fun parseSharedCheckIns(raw: String?): List<SharedCheckIn> {
      if (raw.isNullOrBlank()) return emptyList()
      return runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { index ->
          val obj = arr.getJSONObject(index)
          SharedCheckIn(
            id = obj.optString("id"),
            timestamp = obj.optLong("timestamp"),
            overallFeeling = obj.optString("overallFeeling"),
            systolic = obj.optInt("systolic"),
            diastolic = obj.optInt("diastolic"),
            pulse = obj.optInt("pulse"),
            strokeFaceDroop = obj.optBoolean("strokeFaceDroop"),
            strokeArmWeakness = obj.optBoolean("strokeArmWeakness"),
            strokeSpeechDifficulty = obj.optBoolean("strokeSpeechDifficulty"),
          strokeSevereHeadache = obj.optBoolean("strokeSevereHeadache"),
          balanceDizziness = obj.optBoolean("balanceDizziness"),
          chestPainBreathlessness = obj.optBoolean("chestPainBreathlessness"),
          restedBeforeReading = if (obj.has("restedBeforeReading")) obj.getBoolean("restedBeforeReading") else null,
          medicationTakenStatus = obj.optString("medicationTakenStatus").takeIf { it.isNotBlank() },
          triggerTags = if (obj.has("triggerTags")) {
            val raw = obj.get("triggerTags")
            if (raw is JSONArray) (0 until raw.length()).map { raw.optString(it) }.filter { it.isNotBlank() }
            else raw.toString().split(",").map { it.trim() }.filter { it.isNotBlank() }
          } else emptyList(),
          patientNotes = obj.optString("patientNotes"),
          audioNoteUrl = obj.optString("audioNoteUrl"),
          audioDurationSec = obj.optInt("audioDurationSec")
          )
        }
      }.getOrDefault(emptyList())
    }

    private fun putNullableLong(values: ContentValues, key: String, value: Long?) {
      if (value == null) values.putNull(key) else values.put(key, value)
    }

    private fun putNullableInt(values: ContentValues, key: String, value: Int?) {
      if (value == null) values.putNull(key) else values.put(key, value)
    }

    private fun putNullableDouble(values: ContentValues, key: String, value: Double?) {
      if (value == null) values.putNull(key) else values.put(key, value)
    }

    private fun putNullableString(values: ContentValues, key: String, value: String?) {
      if (value == null) values.putNull(key) else values.put(key, value)
    }

    private fun longOrNull(cursor: android.database.Cursor, key: String): Long? {
      val index = cursor.getColumnIndex(key)
      return if (index < 0 || cursor.isNull(index)) null else cursor.getLong(index)
    }

    private fun intOrNull(cursor: android.database.Cursor, key: String): Int? {
      val index = cursor.getColumnIndex(key)
      return if (index < 0 || cursor.isNull(index)) null else cursor.getInt(index)
    }

    private fun doubleOrNull(cursor: android.database.Cursor, key: String): Double? {
      val index = cursor.getColumnIndex(key)
      return if (index < 0 || cursor.isNull(index)) null else cursor.getDouble(index)
    }

    private fun stringOrNull(cursor: android.database.Cursor, key: String): String? {
      val index = cursor.getColumnIndex(key)
      return if (index < 0 || cursor.isNull(index)) null else cursor.getString(index)
    }

    private fun createMchTables(db: SQLiteDatabase) {
      db.execSQL(
        """
        CREATE TABLE IF NOT EXISTS $TABLE_MCH_MOTHERS (
          id TEXT PRIMARY KEY,
          patientUid TEXT NOT NULL DEFAULT '',
          guardianUid TEXT NOT NULL DEFAULT '',
          fullName TEXT NOT NULL DEFAULT '',
          dateOfBirth INTEGER,
          lmpDate INTEGER,
          edd INTEGER,
          currentGestationalWeek INTEGER,
          village TEXT,
          ward TEXT,
          shareWithAsha INTEGER NOT NULL DEFAULT 0,
          bloodGroup TEXT,
          allergies TEXT,
          notes TEXT NOT NULL DEFAULT '',
          createdAt INTEGER NOT NULL DEFAULT 0,
          updatedAt INTEGER NOT NULL DEFAULT 0
        )
        """.trimIndent()
      )
      db.execSQL(
        """
        CREATE TABLE IF NOT EXISTS $TABLE_MCH_CHILDREN (
          id TEXT PRIMARY KEY,
          patientUid TEXT NOT NULL DEFAULT '',
          guardianUid TEXT NOT NULL DEFAULT '',
          motherProfileId TEXT NOT NULL DEFAULT '',
          fullName TEXT NOT NULL DEFAULT '',
          dateOfBirth INTEGER,
          gender TEXT,
          birthWeightKg REAL,
          village TEXT,
          ward TEXT,
          shareWithAsha INTEGER NOT NULL DEFAULT 0,
          notes TEXT NOT NULL DEFAULT '',
          createdAt INTEGER NOT NULL DEFAULT 0,
          updatedAt INTEGER NOT NULL DEFAULT 0
        )
        """.trimIndent()
      )
      db.execSQL(
        """
        CREATE TABLE IF NOT EXISTS $TABLE_MCH_ANC_VISITS (
          id TEXT PRIMARY KEY,
          patientUid TEXT NOT NULL DEFAULT '',
          guardianUid TEXT NOT NULL DEFAULT '',
          motherProfileId TEXT NOT NULL DEFAULT '',
          milestoneKey TEXT NOT NULL DEFAULT '',
          title TEXT NOT NULL DEFAULT '',
          dueAt INTEGER,
          completedAt INTEGER,
          systolic INTEGER,
          diastolic INTEGER,
          hemoglobinGdl REAL,
          weightKg REAL,
          facility TEXT NOT NULL DEFAULT '',
          notes TEXT NOT NULL DEFAULT '',
          shareWithAsha INTEGER NOT NULL DEFAULT 0,
          createdAt INTEGER NOT NULL DEFAULT 0,
          updatedAt INTEGER NOT NULL DEFAULT 0
        )
        """.trimIndent()
      )
      db.execSQL(
        """
        CREATE TABLE IF NOT EXISTS $TABLE_MCH_VACCINATIONS (
          id TEXT PRIMARY KEY,
          patientUid TEXT NOT NULL DEFAULT '',
          guardianUid TEXT NOT NULL DEFAULT '',
          childProfileId TEXT NOT NULL DEFAULT '',
          vaccineCode TEXT NOT NULL DEFAULT '',
          label TEXT NOT NULL DEFAULT '',
          windowLabel TEXT NOT NULL DEFAULT '',
          dueAt INTEGER,
          administeredAt INTEGER,
          status TEXT NOT NULL DEFAULT 'DUE',
          batchNumber TEXT,
          facility TEXT NOT NULL DEFAULT '',
          notes TEXT NOT NULL DEFAULT '',
          shareWithAsha INTEGER NOT NULL DEFAULT 0,
          createdAt INTEGER NOT NULL DEFAULT 0,
          updatedAt INTEGER NOT NULL DEFAULT 0
        )
        """.trimIndent()
      )
      db.execSQL(
        """
        CREATE TABLE IF NOT EXISTS $TABLE_MCH_GROWTH (
          id TEXT PRIMARY KEY,
          patientUid TEXT NOT NULL DEFAULT '',
          guardianUid TEXT NOT NULL DEFAULT '',
          childProfileId TEXT NOT NULL DEFAULT '',
          measuredAt INTEGER NOT NULL DEFAULT 0,
          weightKg REAL,
          heightCm REAL,
          headCircumferenceCm REAL,
          notes TEXT NOT NULL DEFAULT '',
          shareWithAsha INTEGER NOT NULL DEFAULT 0,
          createdAt INTEGER NOT NULL DEFAULT 0,
          updatedAt INTEGER NOT NULL DEFAULT 0
        )
        """.trimIndent()
      )
      db.execSQL(
        """
        CREATE TABLE IF NOT EXISTS $TABLE_MCH_DANGER_SIGNS (
          id TEXT PRIMARY KEY,
          patientUid TEXT NOT NULL DEFAULT '',
          guardianUid TEXT NOT NULL DEFAULT '',
          motherProfileId TEXT NOT NULL DEFAULT '',
          childProfileId TEXT,
          signsJson TEXT NOT NULL DEFAULT '[]',
          guidance TEXT NOT NULL DEFAULT '',
          notes TEXT NOT NULL DEFAULT '',
          emergencyReviewAdvised INTEGER NOT NULL DEFAULT 0,
          occurredAt INTEGER NOT NULL DEFAULT 0,
          reviewedAt INTEGER,
          shareWithAsha INTEGER NOT NULL DEFAULT 0,
          createdAt INTEGER NOT NULL DEFAULT 0,
          updatedAt INTEGER NOT NULL DEFAULT 0
        )
        """.trimIndent()
      )
      db.execSQL("CREATE INDEX IF NOT EXISTS idx_mch_mothers_patient ON $TABLE_MCH_MOTHERS(patientUid, updatedAt)")
      db.execSQL("CREATE INDEX IF NOT EXISTS idx_mch_mothers_share ON $TABLE_MCH_MOTHERS(shareWithAsha, patientUid)")
      db.execSQL("CREATE INDEX IF NOT EXISTS idx_mch_children_patient ON $TABLE_MCH_CHILDREN(patientUid, motherProfileId)")
      db.execSQL("CREATE INDEX IF NOT EXISTS idx_mch_children_share ON $TABLE_MCH_CHILDREN(shareWithAsha, patientUid)")
      db.execSQL("CREATE INDEX IF NOT EXISTS idx_mch_anc_mother ON $TABLE_MCH_ANC_VISITS(motherProfileId, dueAt)")
      db.execSQL("CREATE INDEX IF NOT EXISTS idx_mch_anc_share ON $TABLE_MCH_ANC_VISITS(shareWithAsha, patientUid)")
      db.execSQL("CREATE INDEX IF NOT EXISTS idx_mch_vaccinations_child ON $TABLE_MCH_VACCINATIONS(childProfileId, dueAt)")
      db.execSQL("CREATE INDEX IF NOT EXISTS idx_mch_vaccinations_share ON $TABLE_MCH_VACCINATIONS(shareWithAsha, patientUid)")
      db.execSQL("CREATE INDEX IF NOT EXISTS idx_mch_growth_child ON $TABLE_MCH_GROWTH(childProfileId, measuredAt)")
      db.execSQL("CREATE INDEX IF NOT EXISTS idx_mch_growth_share ON $TABLE_MCH_GROWTH(shareWithAsha, patientUid)")
      db.execSQL("CREATE INDEX IF NOT EXISTS idx_mch_danger_patient ON $TABLE_MCH_DANGER_SIGNS(patientUid, occurredAt)")
      db.execSQL("CREATE INDEX IF NOT EXISTS idx_mch_danger_share ON $TABLE_MCH_DANGER_SIGNS(shareWithAsha, patientUid)")
      db.execSQL("CREATE INDEX IF NOT EXISTS idx_sync_queue_entity_type ON $TABLE_SYNC_QUEUE(entityType, status)")
    }
  }

  override fun onCreate(db: SQLiteDatabase) {
    db.execSQL(
      """
      CREATE TABLE IF NOT EXISTS $TABLE_PROFILE (
        uid TEXT PRIMARY KEY,
        email TEXT,
        phone TEXT,
        district TEXT,
        pinCode TEXT,
        village TEXT,
        name TEXT,
        age INTEGER,
        gender TEXT,
        bloodGroup TEXT,
        allergies TEXT,
        emergencyContact TEXT,
        sosPhone TEXT,
        insurance TEXT,
        photoUri TEXT
      )
      """.trimIndent()
    )

    db.execSQL(
      """
      CREATE TABLE IF NOT EXISTS $TABLE_LOGS (
        id TEXT PRIMARY KEY,
        patientId TEXT,
        timestamp INTEGER,
        overallFeeling TEXT,
        bodyRegion TEXT,
        primarySymptoms TEXT,
        painSeverity INTEGER,
        duration TEXT,
        vitalsSnapshot TEXT,
        systolic INTEGER NOT NULL DEFAULT 0,
        diastolic INTEGER NOT NULL DEFAULT 0,
        pulse INTEGER NOT NULL DEFAULT 0,
        strokeFaceDroop INTEGER NOT NULL DEFAULT 0,
        strokeArmWeakness INTEGER NOT NULL DEFAULT 0,
        strokeSpeechDifficulty INTEGER NOT NULL DEFAULT 0,
        strokeSevereHeadache INTEGER NOT NULL DEFAULT 0,
        balanceDizziness INTEGER NOT NULL DEFAULT 0,
        chestPainBreathlessness INTEGER NOT NULL DEFAULT 0,
        restedBeforeReading INTEGER,
        medicationTakenStatus TEXT,
        triggerTags TEXT NOT NULL DEFAULT '',
        patientNotes TEXT,
        audioNoteUrl TEXT NOT NULL DEFAULT '',
        audioNoteLocalPath TEXT NOT NULL DEFAULT '',
        audioDurationSec INTEGER NOT NULL DEFAULT 0,
        aiFeedback TEXT
      )
      """.trimIndent()
    )

    db.execSQL(
      """
      CREATE TABLE IF NOT EXISTS $TABLE_SUMMARY (
        id TEXT PRIMARY KEY,
        patientId TEXT,
        patientName TEXT,
        patientAge INTEGER,
        patientGender TEXT,
        patientBloodGroup TEXT,
        knownAllergies TEXT,
        doctorId TEXT,
        doctorName TEXT,
        appointmentTime TEXT,
        chiefComplaint TEXT,
        riskLevel TEXT,
        aiClinicalSummary TEXT,
        aiKeyObservations TEXT,
        aiRecommendedFocus TEXT,
        recentLogsCount INTEGER,
        doctorReviewed INTEGER
      )
      """.trimIndent()
    )

    db.execSQL(
      """
      CREATE TABLE IF NOT EXISTS $TABLE_NOTES (
        id TEXT PRIMARY KEY,
        patientId TEXT,
        timestamp INTEGER,
        audioFilePath TEXT,
        audioDurationSec INTEGER,
        typedText TEXT,
        transcriptText TEXT,
        isTranscribed INTEGER,
        languageCode TEXT,
        isAssistedEntry INTEGER,
        assistedByRole TEXT,
        syncStatus TEXT
      )
      """.trimIndent()
    )

    db.execSQL(
      """
      CREATE TABLE IF NOT EXISTS $TABLE_SHARED_CASES (
        id TEXT PRIMARY KEY,
        patientId TEXT,
        patientName TEXT,
        patientAge INTEGER,
        patientGender TEXT,
        patientVillage TEXT,
        doctorId TEXT,
        doctorName TEXT,
        ashaId TEXT NOT NULL DEFAULT '',
        ashaName TEXT NOT NULL DEFAULT '',
        doctorSpecialty TEXT,
        riskLevel TEXT,
        chiefComplaint TEXT,
        briefJson TEXT,
        sharedNotesJson TEXT,
        sharedReportsJson TEXT,
        isRevoked INTEGER,
        createdAt INTEGER,
        doctorReply TEXT,
        doctorReviewed INTEGER,
        syncStatus TEXT,
        patientPhotoUri TEXT NOT NULL DEFAULT '',
        sharedLatitude REAL,
        sharedLongitude REAL,
        sharedLocationAccuracyMeters REAL,
        sharedLocationAt INTEGER,
        rangeStart INTEGER NOT NULL DEFAULT 0,
        rangeEnd INTEGER NOT NULL DEFAULT 0,
        includedCheckInsJson TEXT NOT NULL DEFAULT '[]',
        voiceNoteUrl TEXT NOT NULL DEFAULT '',
        voiceNoteDurationSec INTEGER NOT NULL DEFAULT 0,
        providerVoiceReplyUrl TEXT NOT NULL DEFAULT '',
        providerVoiceReplyDurationSec INTEGER NOT NULL DEFAULT 0,
        replyProviderName TEXT NOT NULL DEFAULT '',
        replyProviderRole TEXT NOT NULL DEFAULT ''
      )
      """.trimIndent()
    )

    db.execSQL(
      """
      CREATE TABLE IF NOT EXISTS $TABLE_SYNC_QUEUE (
        id TEXT PRIMARY KEY,
        entityType TEXT,
        entityId TEXT,
        payloadJson TEXT,
        status TEXT,
        retryCount INTEGER,
        lastAttemptTimestamp INTEGER,
        errorMessage TEXT
      )
      """.trimIndent()
    )

    db.execSQL(
      """
      CREATE TABLE IF NOT EXISTS $TABLE_AUDIT_LOGS (
        id TEXT PRIMARY KEY,
        caseId TEXT,
        patientId TEXT,
        doctorId TEXT,
        doctorName TEXT,
        action TEXT,
        timestamp INTEGER
      )
      """.trimIndent()
    )
    createMchTables(db)
  }

  override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
    onCreate(db)
    if (oldVersion < 4) {
      runCatching { db.execSQL("ALTER TABLE $TABLE_SHARED_CASES ADD COLUMN sharedLatitude REAL") }
      runCatching { db.execSQL("ALTER TABLE $TABLE_SHARED_CASES ADD COLUMN sharedLongitude REAL") }
      runCatching { db.execSQL("ALTER TABLE $TABLE_SHARED_CASES ADD COLUMN sharedLocationAccuracyMeters REAL") }
      runCatching { db.execSQL("ALTER TABLE $TABLE_SHARED_CASES ADD COLUMN sharedLocationAt INTEGER") }
    }
    if (oldVersion < 5) {
      runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN systolic INTEGER NOT NULL DEFAULT 0") }
      runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN diastolic INTEGER NOT NULL DEFAULT 0") }
      runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN pulse INTEGER NOT NULL DEFAULT 0") }
      runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN strokeFaceDroop INTEGER NOT NULL DEFAULT 0") }
      runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN strokeArmWeakness INTEGER NOT NULL DEFAULT 0") }
      runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN strokeSpeechDifficulty INTEGER NOT NULL DEFAULT 0") }
      runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN strokeSevereHeadache INTEGER NOT NULL DEFAULT 0") }
      runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN balanceDizziness INTEGER NOT NULL DEFAULT 0") }
      runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN chestPainBreathlessness INTEGER NOT NULL DEFAULT 0") }
      runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN restedBeforeReading INTEGER") }
      runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN medicationTakenStatus TEXT") }
    }
    if (oldVersion < 6) {
      runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN audioNoteUrl TEXT NOT NULL DEFAULT ''") }
      runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN audioNoteLocalPath TEXT NOT NULL DEFAULT ''") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN audioDurationSec INTEGER NOT NULL DEFAULT 0") }
    }
    if (oldVersion < 7) {
      runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN balanceDizziness INTEGER NOT NULL DEFAULT 0") }
      runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN chestPainBreathlessness INTEGER NOT NULL DEFAULT 0") }
      runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN restedBeforeReading INTEGER") }
      runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN medicationTakenStatus TEXT") }
    }
    if (oldVersion < 8) {
      runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN triggerTags TEXT NOT NULL DEFAULT ''") }
    }
    if (oldVersion < 9) {
      runCatching { db.execSQL("ALTER TABLE $TABLE_PROFILE ADD COLUMN sosPhone TEXT NOT NULL DEFAULT ''") }
    }
    if (oldVersion < 10) {
      createMchTables(db)
    }
  }

  override fun onOpen(db: SQLiteDatabase) {
    super.onOpen(db)
    runCatching { db.execSQL("ALTER TABLE $TABLE_PROFILE ADD COLUMN phone TEXT") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_PROFILE ADD COLUMN district TEXT") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_PROFILE ADD COLUMN pinCode TEXT") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_PROFILE ADD COLUMN village TEXT") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_PROFILE ADD COLUMN photoUri TEXT") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_PROFILE ADD COLUMN sosPhone TEXT") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN audioNoteUrl TEXT NOT NULL DEFAULT ''") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN audioNoteLocalPath TEXT NOT NULL DEFAULT ''") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN audioDurationSec INTEGER NOT NULL DEFAULT 0") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN balanceDizziness INTEGER NOT NULL DEFAULT 0") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN chestPainBreathlessness INTEGER NOT NULL DEFAULT 0") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN restedBeforeReading INTEGER") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN medicationTakenStatus TEXT") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_LOGS ADD COLUMN triggerTags TEXT NOT NULL DEFAULT ''") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_SHARED_CASES ADD COLUMN ashaId TEXT NOT NULL DEFAULT ''") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_SHARED_CASES ADD COLUMN ashaName TEXT NOT NULL DEFAULT ''") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_SHARED_CASES ADD COLUMN patientPhotoUri TEXT NOT NULL DEFAULT ''") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_SHARED_CASES ADD COLUMN rangeStart INTEGER NOT NULL DEFAULT 0") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_SHARED_CASES ADD COLUMN rangeEnd INTEGER NOT NULL DEFAULT 0") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_SHARED_CASES ADD COLUMN includedCheckInsJson TEXT NOT NULL DEFAULT '[]'") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_SHARED_CASES ADD COLUMN voiceNoteUrl TEXT NOT NULL DEFAULT ''") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_SHARED_CASES ADD COLUMN voiceNoteDurationSec INTEGER NOT NULL DEFAULT 0") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_SHARED_CASES ADD COLUMN providerVoiceReplyUrl TEXT NOT NULL DEFAULT ''") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_SHARED_CASES ADD COLUMN providerVoiceReplyDurationSec INTEGER NOT NULL DEFAULT 0") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_SHARED_CASES ADD COLUMN replyProviderName TEXT NOT NULL DEFAULT ''") }
    runCatching { db.execSQL("ALTER TABLE $TABLE_SHARED_CASES ADD COLUMN replyProviderRole TEXT NOT NULL DEFAULT ''") }
  }

  fun removeLegacyDemoData() {
    val db = writableDatabase
    db.beginTransaction()
    try {
      db.delete(TABLE_PROFILE, "uid = ?", arrayOf("pat-chaoba-101"))
      db.delete(TABLE_LOGS, "id IN (?, ?) OR patientId = ?", arrayOf("LOG-01", "LOG-02", "pat-chaoba-101"))
      db.delete(TABLE_SUMMARY, "id = ? OR patientId = ?", arrayOf("VS-882194", "pat-chaoba-101"))
      db.delete(TABLE_NOTES, "patientId = ?", arrayOf("pat-chaoba-101"))
      db.delete(TABLE_SHARED_CASES, "patientId = ? OR doctorId = ?", arrayOf("pat-chaoba-101", "dr-thokchom"))
      db.delete(TABLE_AUDIT_LOGS, "patientId = ? OR doctorId = ?", arrayOf("pat-chaoba-101", "dr-thokchom"))
      db.delete(TABLE_SYNC_QUEUE, "entityId IN (?, ?, ?) ", arrayOf("LOG-01", "LOG-02", "VS-882194"))
      db.setTransactionSuccessful()
    } finally {
      db.endTransaction()
    }
  }

  fun clearAccountData(uid: String) {
    val db = writableDatabase
    db.beginTransaction()
    try {
      db.delete(TABLE_PROFILE, "uid = ?", arrayOf(uid))
      db.delete(TABLE_LOGS, "patientId = ?", arrayOf(uid))
      db.delete(TABLE_SUMMARY, "patientId = ? OR doctorId = ?", arrayOf(uid, uid))
      db.delete(TABLE_NOTES, "patientId = ?", arrayOf(uid))
      db.delete(TABLE_SHARED_CASES, "patientId = ? OR doctorId = ?", arrayOf(uid, uid))
      db.delete(TABLE_AUDIT_LOGS, "patientId = ? OR doctorId = ?", arrayOf(uid, uid))
      listOf(
        TABLE_MCH_MOTHERS,
        TABLE_MCH_CHILDREN,
        TABLE_MCH_ANC_VISITS,
        TABLE_MCH_VACCINATIONS,
        TABLE_MCH_GROWTH,
        TABLE_MCH_DANGER_SIGNS
      ).forEach { table ->
        db.delete(table, "patientUid = ? OR guardianUid = ?", arrayOf(uid, uid))
      }
      // Only remove queue rows that belong to this account. Clearing every row here
      // silently discards other users' unsent records after an account switch.
      db.delete(
        TABLE_SYNC_QUEUE,
        "payloadJson LIKE ? OR payloadJson LIKE ? OR payloadJson LIKE ?",
        arrayOf(
          "%\"patientId\":\"$uid\"%",
          "%\"patientUid\":\"$uid\"%",
          "%\"doctorId\":\"$uid\"%"
        )
      )
      db.setTransactionSuccessful()
    } finally {
      db.endTransaction()
    }
  }

  // --- Patient Profile ---
  fun savePatientProfile(profile: PatientProfile) {
    val db = writableDatabase
    val values = ContentValues().apply {
      put("uid", profile.uid)
      put("email", profile.email)
      put("phone", profile.phone)
      put("district", profile.district)
      put("pinCode", profile.pinCode)
      put("village", profile.village)
      put("name", profile.name)
      put("age", profile.age)
      put("gender", profile.gender)
      put("bloodGroup", profile.bloodGroup)
      put("allergies", profile.allergies)
      put("emergencyContact", profile.emergencyContact)
      put("sosPhone", profile.sosPhone)
      put("insurance", profile.insurance)
      put("photoUri", profile.photoUri)
    }
    db.insertWithOnConflict(TABLE_PROFILE, null, values, SQLiteDatabase.CONFLICT_REPLACE)
  }

  fun loadPatientProfile(): PatientProfile? {
    val db = readableDatabase
    val cursor = db.query(TABLE_PROFILE, null, null, null, null, null, null)
    return cursor.use {
      if (it.moveToFirst()) {
        val phoneIndex = it.getColumnIndex("phone")
        val districtIndex = it.getColumnIndex("district")
        val pinCodeIndex = it.getColumnIndex("pinCode")
        val villageIndex = it.getColumnIndex("village")
        val photoIndex = it.getColumnIndex("photoUri")
        val sosPhoneIndex = it.getColumnIndex("sosPhone")
        PatientProfile(
          uid = it.getString(it.getColumnIndexOrThrow("uid")),
          email = it.getString(it.getColumnIndexOrThrow("email")),
          phone = if (phoneIndex != -1) it.getString(phoneIndex) ?: "" else "",
          district = if (districtIndex != -1) it.getString(districtIndex) ?: "" else "",
          pinCode = if (pinCodeIndex != -1) it.getString(pinCodeIndex) ?: "" else "",
          village = if (villageIndex != -1) it.getString(villageIndex) ?: "" else "",
          name = it.getString(it.getColumnIndexOrThrow("name")),
          age = it.getInt(it.getColumnIndexOrThrow("age")),
          gender = it.getString(it.getColumnIndexOrThrow("gender")),
          bloodGroup = it.getString(it.getColumnIndexOrThrow("bloodGroup")),
          allergies = it.getString(it.getColumnIndexOrThrow("allergies")),
          emergencyContact = it.getString(it.getColumnIndexOrThrow("emergencyContact")),
          sosPhone = if (sosPhoneIndex != -1) it.getString(sosPhoneIndex) ?: "" else "",
          insurance = it.getString(it.getColumnIndexOrThrow("insurance")),
          photoUri = if (photoIndex != -1) it.getString(photoIndex) ?: "" else ""
        )
      } else null
    }
  }

  // --- Daily Health Logs ---
  fun saveDailyLog(log: DailyHealthLog) {
    val db = writableDatabase
    val values = ContentValues().apply {
      put("id", log.id)
      put("patientId", log.patientId)
      put("timestamp", log.timestamp)
      put("overallFeeling", log.overallFeeling)
      put("bodyRegion", log.bodyRegion)
      put("primarySymptoms", log.primarySymptoms.joinToString(","))
      put("painSeverity", log.painSeverity)
      put("duration", log.duration)
      put("vitalsSnapshot", log.vitalsSnapshot)
      put("systolic", log.systolic)
      put("diastolic", log.diastolic)
      put("pulse", log.pulse)
      put("strokeFaceDroop", if (log.strokeFaceDroop) 1 else 0)
      put("strokeArmWeakness", if (log.strokeArmWeakness) 1 else 0)
      put("strokeSpeechDifficulty", if (log.strokeSpeechDifficulty) 1 else 0)
       put("strokeSevereHeadache", if (log.strokeSevereHeadache) 1 else 0)
       put("balanceDizziness", if (log.balanceDizziness) 1 else 0)
       put("chestPainBreathlessness", if (log.chestPainBreathlessness) 1 else 0)
       log.restedBeforeReading?.let { put("restedBeforeReading", if (it) 1 else 0) }
        log.medicationTakenStatus?.let { put("medicationTakenStatus", it) }
        put("triggerTags", log.triggerTags.joinToString(","))
        put("patientNotes", log.patientNotes)
      put("audioNoteUrl", log.audioNoteUrl)
      put("audioNoteLocalPath", log.audioNoteLocalPath)
      put("audioDurationSec", log.audioDurationSec)
      put("aiFeedback", log.aiPreliminaryFeedback)
    }
    db.insertWithOnConflict(TABLE_LOGS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
  }

  fun loadDailyLogs(): List<DailyHealthLog> {
    val db = readableDatabase
    val cursor = db.query(TABLE_LOGS, null, null, null, null, null, "timestamp ASC")
    val list = mutableListOf<DailyHealthLog>()
    cursor.use {
      while (it.moveToNext()) {
        list.add(
          DailyHealthLog(
            id = it.getString(it.getColumnIndexOrThrow("id")),
            patientId = it.getString(it.getColumnIndexOrThrow("patientId")),
            timestamp = it.getLong(it.getColumnIndexOrThrow("timestamp")),
            overallFeeling = it.getString(it.getColumnIndexOrThrow("overallFeeling")),
            bodyRegion = it.getString(it.getColumnIndexOrThrow("bodyRegion")),
            primarySymptoms = it.getString(it.getColumnIndexOrThrow("primarySymptoms")).split(",").filter { s -> s.isNotBlank() },
            painSeverity = it.getInt(it.getColumnIndexOrThrow("painSeverity")),
            duration = it.getString(it.getColumnIndexOrThrow("duration")),
            vitalsSnapshot = it.getString(it.getColumnIndexOrThrow("vitalsSnapshot")),
            systolic = if (it.getColumnIndex("systolic") >= 0) it.getInt(it.getColumnIndex("systolic")) else 0,
            diastolic = if (it.getColumnIndex("diastolic") >= 0) it.getInt(it.getColumnIndex("diastolic")) else 0,
            pulse = if (it.getColumnIndex("pulse") >= 0) it.getInt(it.getColumnIndex("pulse")) else 0,
            strokeFaceDroop = it.getColumnIndex("strokeFaceDroop") >= 0 && it.getInt(it.getColumnIndex("strokeFaceDroop")) == 1,
            strokeArmWeakness = it.getColumnIndex("strokeArmWeakness") >= 0 && it.getInt(it.getColumnIndex("strokeArmWeakness")) == 1,
            strokeSpeechDifficulty = it.getColumnIndex("strokeSpeechDifficulty") >= 0 && it.getInt(it.getColumnIndex("strokeSpeechDifficulty")) == 1,
             strokeSevereHeadache = it.getColumnIndex("strokeSevereHeadache") >= 0 && it.getInt(it.getColumnIndex("strokeSevereHeadache")) == 1,
             balanceDizziness = it.getColumnIndex("balanceDizziness") >= 0 && it.getInt(it.getColumnIndex("balanceDizziness")) == 1,
             chestPainBreathlessness = it.getColumnIndex("chestPainBreathlessness") >= 0 && it.getInt(it.getColumnIndex("chestPainBreathlessness")) == 1,
             restedBeforeReading = if (it.getColumnIndex("restedBeforeReading") >= 0 && !it.isNull(it.getColumnIndex("restedBeforeReading"))) {
               it.getInt(it.getColumnIndex("restedBeforeReading")) == 1
             } else null,
             medicationTakenStatus = if (it.getColumnIndex("medicationTakenStatus") >= 0) it.getString(it.getColumnIndex("medicationTakenStatus")) else null,
             triggerTags = if (it.getColumnIndex("triggerTags") >= 0) {
               it.getString(it.getColumnIndex("triggerTags")).split(",").filter(String::isNotBlank)
             } else emptyList(),
             patientNotes = it.getString(it.getColumnIndexOrThrow("patientNotes")),
            audioNoteUrl = if (it.getColumnIndex("audioNoteUrl") >= 0) it.getString(it.getColumnIndex("audioNoteUrl")) else "",
            audioNoteLocalPath = if (it.getColumnIndex("audioNoteLocalPath") >= 0) it.getString(it.getColumnIndex("audioNoteLocalPath")) else "",
            audioDurationSec = if (it.getColumnIndex("audioDurationSec") >= 0) it.getInt(it.getColumnIndex("audioDurationSec")) else 0,
            aiPreliminaryFeedback = it.getString(it.getColumnIndexOrThrow("aiFeedback"))
          )
        )
      }
    }
    return list
  }

  // --- Doctor Summary ---
  fun saveDoctorSummary(summary: DoctorVisitSummary) {
    val db = writableDatabase
    val values = ContentValues().apply {
      put("id", summary.id)
      put("patientId", summary.patientId)
      put("patientName", summary.patientName)
      put("patientAge", summary.patientAge)
      put("patientGender", summary.patientGender)
      put("patientBloodGroup", summary.patientBloodGroup)
      put("knownAllergies", summary.knownAllergies)
      put("doctorId", summary.doctorId)
      put("doctorName", summary.doctorName)
      put("appointmentTime", summary.appointmentTime)
      put("chiefComplaint", summary.chiefComplaint)
      put("riskLevel", summary.riskLevel)
      put("aiClinicalSummary", summary.aiClinicalSummary)
      put("aiKeyObservations", summary.aiKeyObservations.joinToString("|"))
      put("aiRecommendedFocus", summary.aiRecommendedFocus)
      put("recentLogsCount", summary.recentLogsCount)
      put("doctorReviewed", if (summary.doctorReviewed) 1 else 0)
    }
    db.insertWithOnConflict(TABLE_SUMMARY, null, values, SQLiteDatabase.CONFLICT_REPLACE)
  }

  fun loadDoctorSummary(): DoctorVisitSummary? {
    val db = readableDatabase
    val cursor = db.query(TABLE_SUMMARY, null, null, null, null, null, null)
    return cursor.use {
      if (it.moveToFirst()) {
        DoctorVisitSummary(
          id = it.getString(it.getColumnIndexOrThrow("id")),
          patientId = it.getString(it.getColumnIndexOrThrow("patientId")),
          patientName = it.getString(it.getColumnIndexOrThrow("patientName")),
          patientAge = it.getInt(it.getColumnIndexOrThrow("patientAge")),
          patientGender = it.getString(it.getColumnIndexOrThrow("patientGender")),
          patientBloodGroup = it.getString(it.getColumnIndexOrThrow("patientBloodGroup")),
          knownAllergies = it.getString(it.getColumnIndexOrThrow("knownAllergies")),
          doctorId = it.getString(it.getColumnIndexOrThrow("doctorId")),
          doctorName = it.getString(it.getColumnIndexOrThrow("doctorName")),
          appointmentTime = it.getString(it.getColumnIndexOrThrow("appointmentTime")),
          chiefComplaint = it.getString(it.getColumnIndexOrThrow("chiefComplaint")),
          riskLevel = it.getString(it.getColumnIndexOrThrow("riskLevel")),
          aiClinicalSummary = it.getString(it.getColumnIndexOrThrow("aiClinicalSummary")),
          aiKeyObservations = it.getString(it.getColumnIndexOrThrow("aiKeyObservations")).split("|").filter { s -> s.isNotBlank() },
          aiRecommendedFocus = it.getString(it.getColumnIndexOrThrow("aiRecommendedFocus")),
          recentLogsCount = it.getInt(it.getColumnIndexOrThrow("recentLogsCount")),
          doctorReviewed = it.getInt(it.getColumnIndexOrThrow("doctorReviewed")) == 1
        )
      } else null
    }
  }

  // --- Patient Notes ---
  fun savePatientNote(note: PatientNote) {
    val db = writableDatabase
    val values = ContentValues().apply {
      put("id", note.id)
      put("patientId", note.patientId)
      put("timestamp", note.timestamp)
      put("audioFilePath", note.audioFilePath)
      put("audioDurationSec", note.audioDurationSec)
      put("typedText", note.typedText)
      put("transcriptText", note.transcriptText)
      put("isTranscribed", if (note.isTranscribed) 1 else 0)
      put("languageCode", note.languageCode)
      put("isAssistedEntry", if (note.isAssistedEntry) 1 else 0)
      put("assistedByRole", note.assistedByRole)
      put("syncStatus", note.syncStatus)
    }
    db.insertWithOnConflict(TABLE_NOTES, null, values, SQLiteDatabase.CONFLICT_REPLACE)
  }

  fun loadPatientNotes(patientId: String): List<PatientNote> {
    val db = readableDatabase
    val cursor = db.query(TABLE_NOTES, null, "patientId = ?", arrayOf(patientId), null, null, "timestamp DESC")
    val list = mutableListOf<PatientNote>()
    cursor.use {
      while (it.moveToNext()) {
        list.add(
          PatientNote(
            id = it.getString(it.getColumnIndexOrThrow("id")),
            patientId = it.getString(it.getColumnIndexOrThrow("patientId")),
            timestamp = it.getLong(it.getColumnIndexOrThrow("timestamp")),
            audioFilePath = it.getString(it.getColumnIndexOrThrow("audioFilePath")),
            audioDurationSec = it.getInt(it.getColumnIndexOrThrow("audioDurationSec")),
            typedText = it.getString(it.getColumnIndexOrThrow("typedText")),
            transcriptText = it.getString(it.getColumnIndexOrThrow("transcriptText")),
            isTranscribed = it.getInt(it.getColumnIndexOrThrow("isTranscribed")) == 1,
            languageCode = it.getString(it.getColumnIndexOrThrow("languageCode")),
            isAssistedEntry = it.getInt(it.getColumnIndexOrThrow("isAssistedEntry")) == 1,
            assistedByRole = it.getString(it.getColumnIndexOrThrow("assistedByRole")),
            syncStatus = it.getString(it.getColumnIndexOrThrow("syncStatus"))
          )
        )
      }
    }
    return list
  }

  // Count notes added today for per-day limits
  fun countNotesToday(patientId: String): Int {
    val db = readableDatabase
    val startOfDay = System.currentTimeMillis() - (System.currentTimeMillis() % 86400000L)
    val cursor = db.rawQuery(
      "SELECT COUNT(*) FROM $TABLE_NOTES WHERE patientId = ? AND timestamp >= ?",
      arrayOf(patientId, startOfDay.toString())
    )
    return cursor.use {
      if (it.moveToFirst()) it.getInt(0) else 0
    }
  }

  // --- Shared Cases ---
  fun saveSharedCase(case: SharedCase) {
    val db = writableDatabase
    val notesJson = JSONArray().apply {
      case.sharedNotes.forEach { n ->
        put(JSONObject().apply {
          put("id", n.id)
          put("audioFilePath", n.audioFilePath)
          put("typedText", n.typedText)
          put("transcriptText", n.transcriptText)
          put("timestamp", n.timestamp)
        })
      }
    }.toString()
    val reportsJson = JSONArray(case.sharedReports).toString()
    val checkInsJson = JSONArray().apply {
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
          put("triggerTags", JSONArray(checkIn.triggerTags))
          put("patientNotes", checkIn.patientNotes)
          put("audioNoteUrl", checkIn.audioNoteUrl)
          put("audioDurationSec", checkIn.audioDurationSec)
        })
      }
    }.toString()

    val values = ContentValues().apply {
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
      put("sharedNotesJson", notesJson)
      put("sharedReportsJson", reportsJson)
      put("isRevoked", if (case.isRevoked) 1 else 0)
      put("createdAt", case.createdAt)
      put("doctorReply", case.doctorReply)
      put("doctorReviewed", if (case.doctorReviewed) 1 else 0)
      put("syncStatus", case.syncStatus)
      put("patientPhotoUri", case.patientPhotoUri)
      put("rangeStart", case.rangeStart)
      put("rangeEnd", case.rangeEnd)
      put("includedCheckInsJson", checkInsJson)
      put("voiceNoteUrl", case.voiceNoteUrl)
      put("voiceNoteDurationSec", case.voiceNoteDurationSec)
      put("providerVoiceReplyUrl", case.providerVoiceReplyUrl)
      put("providerVoiceReplyDurationSec", case.providerVoiceReplyDurationSec)
      put("replyProviderName", case.replyProviderName)
      put("replyProviderRole", case.replyProviderRole)
      case.sharedLatitude?.let { put("sharedLatitude", it) } ?: putNull("sharedLatitude")
      case.sharedLongitude?.let { put("sharedLongitude", it) } ?: putNull("sharedLongitude")
      case.sharedLocationAccuracyMeters?.let { put("sharedLocationAccuracyMeters", it) }
        ?: putNull("sharedLocationAccuracyMeters")
      case.sharedLocationAt?.let { put("sharedLocationAt", it) } ?: putNull("sharedLocationAt")
    }
    db.insertWithOnConflict(TABLE_SHARED_CASES, null, values, SQLiteDatabase.CONFLICT_REPLACE)
  }

  fun loadSharedCasesForDoctor(doctorId: String): List<SharedCase> {
    val db = readableDatabase
    // Only return non-revoked cases for the doctor
    val cursor = db.query(
      TABLE_SHARED_CASES,
      null,
      "doctorId = ? AND isRevoked = 0",
      arrayOf(doctorId),
      null,
      null,
      "createdAt DESC"
    )
    val list = mutableListOf<SharedCase>()
    cursor.use {
      while (it.moveToNext()) {
        val notesJsonStr = it.getString(it.getColumnIndexOrThrow("sharedNotesJson")) ?: "[]"
        val notesList = mutableListOf<PatientNote>()
        runCatching {
          val arr = JSONArray(notesJsonStr)
          for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            notesList.add(
              PatientNote(
                id = obj.optString("id"),
                audioFilePath = obj.optString("audioFilePath"),
                typedText = obj.optString("typedText"),
                transcriptText = obj.optString("transcriptText"),
                timestamp = obj.optLong("timestamp")
              )
            )
          }
        }
        val reportsJsonStr = it.getString(it.getColumnIndexOrThrow("sharedReportsJson")) ?: "[]"
        val reportsList = mutableListOf<String>()
        runCatching {
          val arr = JSONArray(reportsJsonStr)
          for (i in 0 until arr.length()) {
            reportsList.add(arr.getString(i))
          }
        }

        list.add(
          SharedCase(
            id = it.getString(it.getColumnIndexOrThrow("id")),
            patientId = it.getString(it.getColumnIndexOrThrow("patientId")),
            patientName = it.getString(it.getColumnIndexOrThrow("patientName")),
            patientAge = it.getInt(it.getColumnIndexOrThrow("patientAge")),
            patientGender = it.getString(it.getColumnIndexOrThrow("patientGender")),
            patientVillage = it.getString(it.getColumnIndexOrThrow("patientVillage")),
            doctorId = it.getString(it.getColumnIndexOrThrow("doctorId")),
            doctorName = it.getString(it.getColumnIndexOrThrow("doctorName")),
            ashaId = it.getString(it.getColumnIndexOrThrow("ashaId")),
            ashaName = it.getString(it.getColumnIndexOrThrow("ashaName")),
            doctorSpecialty = it.getString(it.getColumnIndexOrThrow("doctorSpecialty")),
            riskLevel = it.getString(it.getColumnIndexOrThrow("riskLevel")),
            chiefComplaint = it.getString(it.getColumnIndexOrThrow("chiefComplaint")),
            briefJson = it.getString(it.getColumnIndexOrThrow("briefJson")),
            includedCheckIns = parseSharedCheckIns(it.getString(it.getColumnIndexOrThrow("includedCheckInsJson"))),
            sharedNotes = notesList,
            sharedReports = reportsList,
            isRevoked = it.getInt(it.getColumnIndexOrThrow("isRevoked")) == 1,
            createdAt = it.getLong(it.getColumnIndexOrThrow("createdAt")),
            doctorReply = it.getString(it.getColumnIndexOrThrow("doctorReply")),
            doctorReviewed = it.getInt(it.getColumnIndexOrThrow("doctorReviewed")) == 1,
            syncStatus = it.getString(it.getColumnIndexOrThrow("syncStatus")),
            patientPhotoUri = it.getString(it.getColumnIndexOrThrow("patientPhotoUri")),
            rangeStart = it.getLong(it.getColumnIndexOrThrow("rangeStart")),
            rangeEnd = it.getLong(it.getColumnIndexOrThrow("rangeEnd")),
            voiceNoteUrl = it.getString(it.getColumnIndexOrThrow("voiceNoteUrl")),
            voiceNoteDurationSec = it.getInt(it.getColumnIndexOrThrow("voiceNoteDurationSec")),
            providerVoiceReplyUrl = it.getString(it.getColumnIndexOrThrow("providerVoiceReplyUrl")),
            providerVoiceReplyDurationSec = it.getInt(it.getColumnIndexOrThrow("providerVoiceReplyDurationSec")),
            replyProviderName = it.getString(it.getColumnIndexOrThrow("replyProviderName")),
            replyProviderRole = it.getString(it.getColumnIndexOrThrow("replyProviderRole")),
            sharedLatitude = it.getColumnIndexOrThrow("sharedLatitude").let { index -> if (it.isNull(index)) null else it.getDouble(index) },
            sharedLongitude = it.getColumnIndexOrThrow("sharedLongitude").let { index -> if (it.isNull(index)) null else it.getDouble(index) },
            sharedLocationAccuracyMeters = it.getColumnIndexOrThrow("sharedLocationAccuracyMeters").let { index -> if (it.isNull(index)) null else it.getDouble(index) },
            sharedLocationAt = it.getColumnIndexOrThrow("sharedLocationAt").let { index -> if (it.isNull(index)) null else it.getLong(index) }
          )
        )
      }
    }
    return list
  }

  fun loadSharedCasesForPatient(patientId: String): List<SharedCase> {
    val db = readableDatabase
    val cursor = db.query(TABLE_SHARED_CASES, null, "patientId = ?", arrayOf(patientId), null, null, "createdAt DESC")
    val list = mutableListOf<SharedCase>()
    cursor.use {
      while (it.moveToNext()) {
        list.add(
          SharedCase(
            id = it.getString(it.getColumnIndexOrThrow("id")),
            patientId = it.getString(it.getColumnIndexOrThrow("patientId")),
            patientName = it.getString(it.getColumnIndexOrThrow("patientName")),
            patientAge = it.getInt(it.getColumnIndexOrThrow("patientAge")),
            patientGender = it.getString(it.getColumnIndexOrThrow("patientGender")),
            patientVillage = it.getString(it.getColumnIndexOrThrow("patientVillage")),
            doctorId = it.getString(it.getColumnIndexOrThrow("doctorId")),
            doctorName = it.getString(it.getColumnIndexOrThrow("doctorName")),
            ashaId = it.getString(it.getColumnIndexOrThrow("ashaId")),
            ashaName = it.getString(it.getColumnIndexOrThrow("ashaName")),
            doctorSpecialty = it.getString(it.getColumnIndexOrThrow("doctorSpecialty")),
            riskLevel = it.getString(it.getColumnIndexOrThrow("riskLevel")),
            chiefComplaint = it.getString(it.getColumnIndexOrThrow("chiefComplaint")),
            briefJson = it.getString(it.getColumnIndexOrThrow("briefJson")),
            includedCheckIns = parseSharedCheckIns(it.getString(it.getColumnIndexOrThrow("includedCheckInsJson"))),
            isRevoked = it.getInt(it.getColumnIndexOrThrow("isRevoked")) == 1,
            createdAt = it.getLong(it.getColumnIndexOrThrow("createdAt")),
            doctorReply = it.getString(it.getColumnIndexOrThrow("doctorReply")),
            doctorReviewed = it.getInt(it.getColumnIndexOrThrow("doctorReviewed")) == 1,
            syncStatus = it.getString(it.getColumnIndexOrThrow("syncStatus")),
            patientPhotoUri = it.getString(it.getColumnIndexOrThrow("patientPhotoUri")),
            rangeStart = it.getLong(it.getColumnIndexOrThrow("rangeStart")),
            rangeEnd = it.getLong(it.getColumnIndexOrThrow("rangeEnd")),
            voiceNoteUrl = it.getString(it.getColumnIndexOrThrow("voiceNoteUrl")),
            voiceNoteDurationSec = it.getInt(it.getColumnIndexOrThrow("voiceNoteDurationSec")),
            providerVoiceReplyUrl = it.getString(it.getColumnIndexOrThrow("providerVoiceReplyUrl")),
            providerVoiceReplyDurationSec = it.getInt(it.getColumnIndexOrThrow("providerVoiceReplyDurationSec")),
            replyProviderName = it.getString(it.getColumnIndexOrThrow("replyProviderName")),
            replyProviderRole = it.getString(it.getColumnIndexOrThrow("replyProviderRole")),
            sharedLatitude = it.getColumnIndexOrThrow("sharedLatitude").let { index -> if (it.isNull(index)) null else it.getDouble(index) },
            sharedLongitude = it.getColumnIndexOrThrow("sharedLongitude").let { index -> if (it.isNull(index)) null else it.getDouble(index) },
            sharedLocationAccuracyMeters = it.getColumnIndexOrThrow("sharedLocationAccuracyMeters").let { index -> if (it.isNull(index)) null else it.getDouble(index) },
            sharedLocationAt = it.getColumnIndexOrThrow("sharedLocationAt").let { index -> if (it.isNull(index)) null else it.getLong(index) }
          )
        )
      }
    }
    return list
  }

  fun setSharedCaseRevoked(caseId: String, isRevoked: Boolean) {
    val db = writableDatabase
    val values = ContentValues().apply {
      put("isRevoked", if (isRevoked) 1 else 0)
    }
    db.update(TABLE_SHARED_CASES, values, "id = ?", arrayOf(caseId))
  }

  fun setSharedCaseSyncStatus(caseId: String, status: String) {
    val values = ContentValues().apply { put("syncStatus", status) }
    writableDatabase.update(TABLE_SHARED_CASES, values, "id = ?", arrayOf(caseId))
  }

  // --- Sync Queue ---
  fun enqueueSyncItem(item: SyncQueueItem) {
    val db = writableDatabase
    val values = ContentValues().apply {
      put("id", item.id)
      put("entityType", item.entityType)
      put("entityId", item.entityId)
      put("payloadJson", item.payloadJson)
      put("status", item.status)
      put("retryCount", item.retryCount)
      put("lastAttemptTimestamp", item.lastAttemptTimestamp)
      put("errorMessage", item.errorMessage)
    }
    db.insertWithOnConflict(TABLE_SYNC_QUEUE, null, values, SQLiteDatabase.CONFLICT_REPLACE)
  }

  fun getPendingSyncItems(): List<SyncQueueItem> {
    val db = readableDatabase
    val cursor = db.query(
      TABLE_SYNC_QUEUE,
      null,
      "status IN ('PENDING', 'SYNCING')",
      null,
      null,
      null,
      "lastAttemptTimestamp ASC LIMIT 20"
    )
    val list = mutableListOf<SyncQueueItem>()
    cursor.use {
      while (it.moveToNext()) {
        list.add(
          SyncQueueItem(
            id = it.getString(it.getColumnIndexOrThrow("id")),
            entityType = it.getString(it.getColumnIndexOrThrow("entityType")),
            entityId = it.getString(it.getColumnIndexOrThrow("entityId")),
            payloadJson = it.getString(it.getColumnIndexOrThrow("payloadJson")),
            status = it.getString(it.getColumnIndexOrThrow("status")),
            retryCount = it.getInt(it.getColumnIndexOrThrow("retryCount")),
            lastAttemptTimestamp = it.getLong(it.getColumnIndexOrThrow("lastAttemptTimestamp")),
            errorMessage = it.getString(it.getColumnIndexOrThrow("errorMessage"))
          )
        )
      }
    }
    return list
  }

  fun updateSyncItemStatus(id: String, status: String, error: String = "") {
    val db = writableDatabase
    val values = ContentValues().apply {
      put("status", status)
      put("errorMessage", error)
      put("lastAttemptTimestamp", System.currentTimeMillis())
    }
    db.update(TABLE_SYNC_QUEUE, values, "id = ?", arrayOf(id))
  }

  /** Records a transient sync attempt so backoff is based on real retries. */
  fun incrementSyncRetryCount(id: String) {
    writableDatabase.execSQL(
      "UPDATE $TABLE_SYNC_QUEUE SET retryCount = retryCount + 1, lastAttemptTimestamp = ? WHERE id = ?",
      arrayOf(System.currentTimeMillis().toString(), id)
    )
  }

  /** Requeues a permanently failed row only after an explicit user retry. */
  fun retryFailedSyncItem(id: String): Boolean {
    val db = writableDatabase
    val values = ContentValues().apply {
      put("status", "PENDING")
      put("errorMessage", "")
      put("lastAttemptTimestamp", System.currentTimeMillis())
    }
    return db.update(
      TABLE_SYNC_QUEUE,
      values,
      "id = ? AND status = 'FAILED'",
      arrayOf(id)
    ) > 0
  }

  fun getPendingSyncCount(): Int {
    val db = readableDatabase
    val cursor = db.rawQuery(
      "SELECT COUNT(*) FROM $TABLE_SYNC_QUEUE WHERE status IN ('PENDING', 'SYNCING')",
      null
    )
    return cursor.use {
      if (it.moveToFirst()) it.getInt(0) else 0
    }
  }

  fun getFailedSyncCount(): Int {
    val db = readableDatabase
    val cursor = db.rawQuery(
      "SELECT COUNT(*) FROM $TABLE_SYNC_QUEUE WHERE status = 'FAILED'",
      null
    )
    return cursor.use {
      if (it.moveToFirst()) it.getInt(0) else 0
    }
  }
  // --- Audit Logs ---
  fun saveAuditLog(entry: AuditLogEntry) {
    val db = writableDatabase
    val values = ContentValues().apply {
      put("id", entry.id)
      put("caseId", entry.caseId)
      put("patientId", entry.patientId)
      put("doctorId", entry.doctorId)
      put("doctorName", entry.doctorName)
      put("action", entry.action)
      put("timestamp", entry.timestamp)
    }
    db.insertWithOnConflict(TABLE_AUDIT_LOGS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
  }

  fun getAuditLogsForCase(caseId: String): List<AuditLogEntry> {
    val db = readableDatabase
    val cursor = db.query(TABLE_AUDIT_LOGS, null, "caseId = ?", arrayOf(caseId), null, null, "timestamp DESC")
    val list = mutableListOf<AuditLogEntry>()
    cursor.use {
      while (it.moveToNext()) {
        list.add(
          AuditLogEntry(
            id = it.getString(it.getColumnIndexOrThrow("id")),
            caseId = it.getString(it.getColumnIndexOrThrow("caseId")),
            patientId = it.getString(it.getColumnIndexOrThrow("patientId")),
            doctorId = it.getString(it.getColumnIndexOrThrow("doctorId")),
            doctorName = it.getString(it.getColumnIndexOrThrow("doctorName")),
            action = it.getString(it.getColumnIndexOrThrow("action")),
            timestamp = it.getLong(it.getColumnIndexOrThrow("timestamp"))
          )
        )
      }
    }
    return list
  }

  fun saveMotherProfile(profile: MotherProfile) {
    val values = ContentValues().apply {
      put("id", profile.id)
      put("patientUid", profile.patientUid)
      put("guardianUid", profile.guardianUid)
      put("fullName", profile.fullName)
      putNullableLong(this, "dateOfBirth", profile.dateOfBirth)
      putNullableLong(this, "lmpDate", profile.lmpDate)
      putNullableLong(this, "edd", profile.edd)
      putNullableInt(this, "currentGestationalWeek", profile.currentGestationalWeek)
      putNullableString(this, "village", profile.village)
      putNullableString(this, "ward", profile.ward)
      put("shareWithAsha", if (profile.shareWithAsha) 1 else 0)
      putNullableString(this, "bloodGroup", profile.bloodGroup)
      putNullableString(this, "allergies", profile.allergies)
      put("notes", profile.notes)
      put("createdAt", profile.createdAt)
      put("updatedAt", profile.updatedAt)
    }
    writableDatabase.insertWithOnConflict(TABLE_MCH_MOTHERS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
  }

  fun loadMotherProfiles(patientUid: String): List<MotherProfile> {
    val cursor = readableDatabase.query(
      TABLE_MCH_MOTHERS,
      null,
      "patientUid = ? OR guardianUid = ?",
      arrayOf(patientUid, patientUid),
      null,
      null,
      "updatedAt DESC"
    )
    return cursor.use { rows ->
      buildList {
        while (rows.moveToNext()) {
          add(
            MotherProfile(
              id = rows.getString(rows.getColumnIndexOrThrow("id")),
              patientUid = rows.getString(rows.getColumnIndexOrThrow("patientUid")),
              guardianUid = rows.getString(rows.getColumnIndexOrThrow("guardianUid")),
              fullName = rows.getString(rows.getColumnIndexOrThrow("fullName")),
              dateOfBirth = longOrNull(rows, "dateOfBirth"),
              lmpDate = longOrNull(rows, "lmpDate"),
              edd = longOrNull(rows, "edd"),
              currentGestationalWeek = intOrNull(rows, "currentGestationalWeek"),
              village = stringOrNull(rows, "village"),
              ward = stringOrNull(rows, "ward"),
              shareWithAsha = rows.getInt(rows.getColumnIndexOrThrow("shareWithAsha")) == 1,
              bloodGroup = stringOrNull(rows, "bloodGroup"),
              allergies = stringOrNull(rows, "allergies"),
              notes = rows.getString(rows.getColumnIndexOrThrow("notes")),
              createdAt = rows.getLong(rows.getColumnIndexOrThrow("createdAt")),
              updatedAt = rows.getLong(rows.getColumnIndexOrThrow("updatedAt"))
            )
          )
        }
      }
    }
  }

  fun deleteMotherProfile(id: String) {
    val db = writableDatabase
    db.beginTransaction()
    try {
      db.delete(
        TABLE_MCH_VACCINATIONS,
        "childProfileId IN (SELECT id FROM $TABLE_MCH_CHILDREN WHERE motherProfileId = ?)",
        arrayOf(id)
      )
      db.delete(
        TABLE_MCH_GROWTH,
        "childProfileId IN (SELECT id FROM $TABLE_MCH_CHILDREN WHERE motherProfileId = ?)",
        arrayOf(id)
      )
      db.delete(TABLE_MCH_DANGER_SIGNS, "childProfileId IN (SELECT id FROM $TABLE_MCH_CHILDREN WHERE motherProfileId = ?)", arrayOf(id))
      db.delete(TABLE_MCH_DANGER_SIGNS, "motherProfileId = ?", arrayOf(id))
      db.delete(TABLE_MCH_CHILDREN, "motherProfileId = ?", arrayOf(id))
      db.delete(TABLE_MCH_ANC_VISITS, "motherProfileId = ?", arrayOf(id))
      db.delete(TABLE_MCH_MOTHERS, "id = ?", arrayOf(id))
      db.setTransactionSuccessful()
    } finally {
      db.endTransaction()
    }
  }

  fun saveChildProfile(profile: ChildProfile) {
    val values = ContentValues().apply {
      put("id", profile.id)
      put("patientUid", profile.patientUid)
      put("guardianUid", profile.guardianUid)
      put("motherProfileId", profile.motherProfileId)
      put("fullName", profile.fullName)
      putNullableLong(this, "dateOfBirth", profile.dateOfBirth)
      putNullableString(this, "gender", profile.gender)
      putNullableDouble(this, "birthWeightKg", profile.birthWeightKg)
      putNullableString(this, "village", profile.village)
      putNullableString(this, "ward", profile.ward)
      put("shareWithAsha", if (profile.shareWithAsha) 1 else 0)
      put("notes", profile.notes)
      put("createdAt", profile.createdAt)
      put("updatedAt", profile.updatedAt)
    }
    writableDatabase.insertWithOnConflict(TABLE_MCH_CHILDREN, null, values, SQLiteDatabase.CONFLICT_REPLACE)
  }

  fun loadChildProfiles(patientUid: String): List<ChildProfile> {
    val cursor = readableDatabase.query(
      TABLE_MCH_CHILDREN,
      null,
      "patientUid = ? OR guardianUid = ?",
      arrayOf(patientUid, patientUid),
      null,
      null,
      "createdAt ASC"
    )
    return cursor.use { rows ->
      buildList {
        while (rows.moveToNext()) {
          add(
            ChildProfile(
              id = rows.getString(rows.getColumnIndexOrThrow("id")),
              patientUid = rows.getString(rows.getColumnIndexOrThrow("patientUid")),
              guardianUid = rows.getString(rows.getColumnIndexOrThrow("guardianUid")),
              motherProfileId = rows.getString(rows.getColumnIndexOrThrow("motherProfileId")),
              fullName = rows.getString(rows.getColumnIndexOrThrow("fullName")),
              dateOfBirth = longOrNull(rows, "dateOfBirth"),
              gender = stringOrNull(rows, "gender"),
              birthWeightKg = doubleOrNull(rows, "birthWeightKg"),
              village = stringOrNull(rows, "village"),
              ward = stringOrNull(rows, "ward"),
              shareWithAsha = rows.getInt(rows.getColumnIndexOrThrow("shareWithAsha")) == 1,
              notes = rows.getString(rows.getColumnIndexOrThrow("notes")),
              createdAt = rows.getLong(rows.getColumnIndexOrThrow("createdAt")),
              updatedAt = rows.getLong(rows.getColumnIndexOrThrow("updatedAt"))
            )
          )
        }
      }
    }
  }

  fun deleteChildProfile(id: String) {
    val db = writableDatabase
    db.beginTransaction()
    try {
      db.delete(TABLE_MCH_VACCINATIONS, "childProfileId = ?", arrayOf(id))
      db.delete(TABLE_MCH_GROWTH, "childProfileId = ?", arrayOf(id))
      db.delete(TABLE_MCH_DANGER_SIGNS, "childProfileId = ?", arrayOf(id))
      db.delete(TABLE_MCH_CHILDREN, "id = ?", arrayOf(id))
      db.setTransactionSuccessful()
    } finally {
      db.endTransaction()
    }
  }

  fun saveAncVisit(visit: AncVisit) {
    val values = ContentValues().apply {
      put("id", visit.id)
      put("patientUid", visit.patientUid)
      put("guardianUid", visit.guardianUid)
      put("motherProfileId", visit.motherProfileId)
      put("milestoneKey", visit.milestoneKey)
      put("title", visit.title)
      putNullableLong(this, "dueAt", visit.dueAt)
      putNullableLong(this, "completedAt", visit.completedAt)
      putNullableInt(this, "systolic", visit.systolic)
      putNullableInt(this, "diastolic", visit.diastolic)
      putNullableDouble(this, "hemoglobinGdl", visit.hemoglobinGdl)
      putNullableDouble(this, "weightKg", visit.weightKg)
      put("facility", visit.facility)
      put("notes", visit.notes)
      put("shareWithAsha", if (visit.shareWithAsha) 1 else 0)
      put("createdAt", visit.createdAt)
      put("updatedAt", visit.updatedAt)
    }
    writableDatabase.insertWithOnConflict(TABLE_MCH_ANC_VISITS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
  }

  fun loadAncVisits(motherProfileId: String): List<AncVisit> {
    val cursor = readableDatabase.query(
      TABLE_MCH_ANC_VISITS,
      null,
      "motherProfileId = ?",
      arrayOf(motherProfileId),
      null,
      null,
      "dueAt ASC"
    )
    return cursor.use { rows ->
      buildList {
        while (rows.moveToNext()) {
          add(
            AncVisit(
              id = rows.getString(rows.getColumnIndexOrThrow("id")),
              patientUid = rows.getString(rows.getColumnIndexOrThrow("patientUid")),
              guardianUid = rows.getString(rows.getColumnIndexOrThrow("guardianUid")),
              motherProfileId = rows.getString(rows.getColumnIndexOrThrow("motherProfileId")),
              milestoneKey = rows.getString(rows.getColumnIndexOrThrow("milestoneKey")),
              title = rows.getString(rows.getColumnIndexOrThrow("title")),
              dueAt = longOrNull(rows, "dueAt"),
              completedAt = longOrNull(rows, "completedAt"),
              systolic = intOrNull(rows, "systolic"),
              diastolic = intOrNull(rows, "diastolic"),
              hemoglobinGdl = doubleOrNull(rows, "hemoglobinGdl"),
              weightKg = doubleOrNull(rows, "weightKg"),
              facility = rows.getString(rows.getColumnIndexOrThrow("facility")),
              notes = rows.getString(rows.getColumnIndexOrThrow("notes")),
              shareWithAsha = rows.getInt(rows.getColumnIndexOrThrow("shareWithAsha")) == 1,
              createdAt = rows.getLong(rows.getColumnIndexOrThrow("createdAt")),
              updatedAt = rows.getLong(rows.getColumnIndexOrThrow("updatedAt"))
            )
          )
        }
      }
    }
  }

  fun deleteAncVisit(id: String) {
    writableDatabase.delete(TABLE_MCH_ANC_VISITS, "id = ?", arrayOf(id))
  }

  fun saveVaccinationRecord(record: VaccinationRecord) {
    val values = ContentValues().apply {
      put("id", record.id)
      put("patientUid", record.patientUid)
      put("guardianUid", record.guardianUid)
      put("childProfileId", record.childProfileId)
      put("vaccineCode", record.vaccineCode)
      put("label", record.label)
      put("windowLabel", record.windowLabel)
      putNullableLong(this, "dueAt", record.dueAt)
      putNullableLong(this, "administeredAt", record.administeredAt)
      put("status", record.status)
      putNullableString(this, "batchNumber", record.batchNumber)
      put("facility", record.facility)
      put("notes", record.notes)
      put("shareWithAsha", if (record.shareWithAsha) 1 else 0)
      put("createdAt", record.createdAt)
      put("updatedAt", record.updatedAt)
    }
    writableDatabase.insertWithOnConflict(TABLE_MCH_VACCINATIONS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
  }

  fun loadVaccinations(childProfileId: String): List<VaccinationRecord> {
    val cursor = readableDatabase.query(
      TABLE_MCH_VACCINATIONS,
      null,
      "childProfileId = ?",
      arrayOf(childProfileId),
      null,
      null,
      "dueAt ASC"
    )
    return cursor.use { rows ->
      buildList {
        while (rows.moveToNext()) {
          add(
            VaccinationRecord(
              id = rows.getString(rows.getColumnIndexOrThrow("id")),
              patientUid = rows.getString(rows.getColumnIndexOrThrow("patientUid")),
              guardianUid = rows.getString(rows.getColumnIndexOrThrow("guardianUid")),
              childProfileId = rows.getString(rows.getColumnIndexOrThrow("childProfileId")),
              vaccineCode = rows.getString(rows.getColumnIndexOrThrow("vaccineCode")),
              label = rows.getString(rows.getColumnIndexOrThrow("label")),
              windowLabel = rows.getString(rows.getColumnIndexOrThrow("windowLabel")),
              dueAt = longOrNull(rows, "dueAt"),
              administeredAt = longOrNull(rows, "administeredAt"),
              status = rows.getString(rows.getColumnIndexOrThrow("status")),
              batchNumber = stringOrNull(rows, "batchNumber"),
              facility = rows.getString(rows.getColumnIndexOrThrow("facility")),
              notes = rows.getString(rows.getColumnIndexOrThrow("notes")),
              shareWithAsha = rows.getInt(rows.getColumnIndexOrThrow("shareWithAsha")) == 1,
              createdAt = rows.getLong(rows.getColumnIndexOrThrow("createdAt")),
              updatedAt = rows.getLong(rows.getColumnIndexOrThrow("updatedAt"))
            )
          )
        }
      }
    }
  }

  fun deleteVaccinationRecord(id: String) {
    writableDatabase.delete(TABLE_MCH_VACCINATIONS, "id = ?", arrayOf(id))
  }

  fun saveGrowthRecord(record: GrowthRecord) {
    val values = ContentValues().apply {
      put("id", record.id)
      put("patientUid", record.patientUid)
      put("guardianUid", record.guardianUid)
      put("childProfileId", record.childProfileId)
      put("measuredAt", record.measuredAt)
      putNullableDouble(this, "weightKg", record.weightKg)
      putNullableDouble(this, "heightCm", record.heightCm)
      putNullableDouble(this, "headCircumferenceCm", record.headCircumferenceCm)
      put("notes", record.notes)
      put("shareWithAsha", if (record.shareWithAsha) 1 else 0)
      put("createdAt", record.createdAt)
      put("updatedAt", record.updatedAt)
    }
    writableDatabase.insertWithOnConflict(TABLE_MCH_GROWTH, null, values, SQLiteDatabase.CONFLICT_REPLACE)
  }

  fun loadGrowthRecords(childProfileId: String): List<GrowthRecord> {
    val cursor = readableDatabase.query(
      TABLE_MCH_GROWTH,
      null,
      "childProfileId = ?",
      arrayOf(childProfileId),
      null,
      null,
      "measuredAt DESC"
    )
    return cursor.use { rows ->
      buildList {
        while (rows.moveToNext()) {
          add(
            GrowthRecord(
              id = rows.getString(rows.getColumnIndexOrThrow("id")),
              patientUid = rows.getString(rows.getColumnIndexOrThrow("patientUid")),
              guardianUid = rows.getString(rows.getColumnIndexOrThrow("guardianUid")),
              childProfileId = rows.getString(rows.getColumnIndexOrThrow("childProfileId")),
              measuredAt = rows.getLong(rows.getColumnIndexOrThrow("measuredAt")),
              weightKg = doubleOrNull(rows, "weightKg"),
              heightCm = doubleOrNull(rows, "heightCm"),
              headCircumferenceCm = doubleOrNull(rows, "headCircumferenceCm"),
              notes = rows.getString(rows.getColumnIndexOrThrow("notes")),
              shareWithAsha = rows.getInt(rows.getColumnIndexOrThrow("shareWithAsha")) == 1,
              createdAt = rows.getLong(rows.getColumnIndexOrThrow("createdAt")),
              updatedAt = rows.getLong(rows.getColumnIndexOrThrow("updatedAt"))
            )
          )
        }
      }
    }
  }

  fun deleteGrowthRecord(id: String) {
    writableDatabase.delete(TABLE_MCH_GROWTH, "id = ?", arrayOf(id))
  }

  fun saveDangerSignCheck(check: MchDangerSignCheck) {
    val signsJson = JSONArray(check.signs).toString()
    val values = ContentValues().apply {
      put("id", check.id)
      put("patientUid", check.patientUid)
      put("guardianUid", check.guardianUid)
      put("motherProfileId", check.motherProfileId)
      putNullableString(this, "childProfileId", check.childProfileId)
      put("signsJson", signsJson)
      put("guidance", check.guidance)
      put("notes", check.notes)
      put("emergencyReviewAdvised", if (check.emergencyReviewAdvised) 1 else 0)
      put("occurredAt", check.occurredAt)
      putNullableLong(this, "reviewedAt", check.reviewedAt)
      put("shareWithAsha", if (check.shareWithAsha) 1 else 0)
      put("createdAt", check.createdAt)
      put("updatedAt", check.updatedAt)
    }
    writableDatabase.insertWithOnConflict(TABLE_MCH_DANGER_SIGNS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
  }

  fun loadDangerSignChecks(patientUid: String): List<MchDangerSignCheck> {
    val cursor = readableDatabase.query(
      TABLE_MCH_DANGER_SIGNS,
      null,
      "patientUid = ? OR guardianUid = ?",
      arrayOf(patientUid, patientUid),
      null,
      null,
      "occurredAt DESC"
    )
    return cursor.use { rows ->
      buildList {
        while (rows.moveToNext()) {
          val signs = runCatching {
            val array = JSONArray(rows.getString(rows.getColumnIndexOrThrow("signsJson")))
            (0 until array.length()).map { array.optString(it) }.filter(String::isNotBlank)
          }.getOrDefault(emptyList())
          add(
            MchDangerSignCheck(
              id = rows.getString(rows.getColumnIndexOrThrow("id")),
              patientUid = rows.getString(rows.getColumnIndexOrThrow("patientUid")),
              guardianUid = rows.getString(rows.getColumnIndexOrThrow("guardianUid")),
              motherProfileId = rows.getString(rows.getColumnIndexOrThrow("motherProfileId")),
              childProfileId = stringOrNull(rows, "childProfileId"),
              signs = signs,
              guidance = rows.getString(rows.getColumnIndexOrThrow("guidance")),
              notes = rows.getString(rows.getColumnIndexOrThrow("notes")),
              emergencyReviewAdvised = rows.getInt(rows.getColumnIndexOrThrow("emergencyReviewAdvised")) == 1,
              occurredAt = rows.getLong(rows.getColumnIndexOrThrow("occurredAt")),
              reviewedAt = longOrNull(rows, "reviewedAt"),
              shareWithAsha = rows.getInt(rows.getColumnIndexOrThrow("shareWithAsha")) == 1,
              createdAt = rows.getLong(rows.getColumnIndexOrThrow("createdAt")),
              updatedAt = rows.getLong(rows.getColumnIndexOrThrow("updatedAt"))
            )
          )
        }
      }
    }
  }

  fun deleteDangerSignCheck(id: String) {
    writableDatabase.delete(TABLE_MCH_DANGER_SIGNS, "id = ?", arrayOf(id))
  }

  fun loadMchSnapshot(patientUid: String, sharedWithAshaOnly: Boolean = false): MchSnapshot {
    fun <T> shared(list: List<T>, isShared: (T) -> Boolean): List<T> =
      if (sharedWithAshaOnly) list.filter(isShared) else list

    val mothers = loadMotherProfiles(patientUid)
    val children = loadChildProfiles(patientUid)
    val visits = mothers.flatMap { loadAncVisits(it.id) }
    val vaccinations = children.flatMap { loadVaccinations(it.id) }
    val growthRecords = children.flatMap { loadGrowthRecords(it.id) }
    val checks = loadDangerSignChecks(patientUid)
    return MchSnapshot(
      mothers = shared(mothers) { it.shareWithAsha },
      children = shared(children) { it.shareWithAsha },
      ancVisits = shared(visits) { it.shareWithAsha },
      vaccinations = shared(vaccinations) { it.shareWithAsha },
      growthRecords = shared(growthRecords) { it.shareWithAsha },
      dangerSignChecks = shared(checks) { it.shareWithAsha }
    )
  }
}
