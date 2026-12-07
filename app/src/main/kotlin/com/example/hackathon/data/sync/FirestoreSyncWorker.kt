package com.example.hackathon.data.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.hackathon.data.HealthDataManager
import com.example.hackathon.data.firebase.FirebaseHealthRepository
import com.example.hackathon.data.model.mch.AncVisit
import com.example.hackathon.data.model.mch.ChildProfile
import com.example.hackathon.data.model.mch.GrowthRecord
import com.example.hackathon.data.model.mch.MchDangerSignCheck
import com.example.hackathon.data.model.mch.MotherProfile
import com.example.hackathon.data.model.mch.VaccinationRecord
import com.example.hackathon.data.persistence.LocalHealthDatabaseHelper
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class FirestoreSyncWorker(
  appContext: Context,
  workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

  override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
    SyncManager.setSyncState("Syncing with health network...")
    val dbHelper = LocalHealthDatabaseHelper(applicationContext)
    val pendingItems = dbHelper.getPendingSyncItems()

    if (pendingItems.isEmpty()) {
      SyncManager.checkLocalPendingCount(applicationContext)
      return@withContext Result.success()
    }

    val firestore = runCatching { FirebaseFirestore.getInstance() }.getOrNull()
    if (firestore == null) {
      SyncManager.setSyncState("Saved on phone, will send when connected")
      return@withContext Result.retry()
    }
    val userId = FirebaseAuth.getInstance().currentUser?.uid
    if (userId == null) {
      SyncManager.setSyncState("Sign in to sync your health records")
      return@withContext Result.retry()
    }

    var shouldRetry = false

    for (item in pendingItems) {
      try {
        val payload = JSONObject(item.payloadJson)
        val mchCollection = MchSyncPayloads.collectionFor(item.entityType)
        if (mchCollection != null) {
          val patientUid = payload.optString("patientUid")
          val guardianUid = payload.optString("guardianUid")
          check(
            (patientUid.isNotBlank() || guardianUid.isNotBlank()) &&
              (patientUid == userId || guardianUid == userId)
          ) {
            "MCH record does not belong to the signed-in patient."
          }
          firestore.collection(mchCollection)
            .document(item.entityId)
            .set(jsonToMap(MchSyncPayloads.normalize(item.entityType, payload)), SetOptions.merge())
            .await()
        } else when (item.entityType) {
          "CHECK_IN" -> {
            val patientId = payload.optString("patientId")
            check(patientId.isNotBlank() && patientId == userId) {
              "Check-in does not belong to the signed-in patient."
            }
            if (!payload.has("systolic")) payload.put("systolic", 0)
            if (!payload.has("diastolic")) payload.put("diastolic", 0)
            if (!payload.has("pulse")) payload.put("pulse", 0)
            if (!payload.has("strokeFaceDroop")) payload.put("strokeFaceDroop", false)
            if (!payload.has("strokeArmWeakness")) payload.put("strokeArmWeakness", false)
            if (!payload.has("strokeSpeechDifficulty")) payload.put("strokeSpeechDifficulty", false)
            if (!payload.has("strokeSevereHeadache")) payload.put("strokeSevereHeadache", false)
            if (!payload.has("balanceDizziness")) payload.put("balanceDizziness", false)
            if (!payload.has("chestPainBreathlessness")) payload.put("chestPainBreathlessness", false)
            if (!payload.has("restedBeforeReading")) payload.put("restedBeforeReading", JSONObject.NULL)
            if (!payload.has("medicationTakenStatus")) payload.put("medicationTakenStatus", JSONObject.NULL)
            if (!payload.has("triggerTags")) payload.put("triggerTags", org.json.JSONArray())
            if (!payload.has("audioNoteUrl")) payload.put("audioNoteUrl", "")
            if (!payload.has("audioDurationSec")) payload.put("audioDurationSec", 0)
            val checkInMap = jsonToMap(payload)
            firestore.collection("patients")
              .document(patientId)
              .collection("check_ins")
              .document(item.entityId)
              .set(checkInMap, SetOptions.merge())
              .await()
          }
          "PATIENT_NOTE" -> {
            val patientId = payload.optString("patientId")
            check(patientId.isNotBlank() && patientId == userId) {
              "Patient note does not belong to the signed-in patient."
            }
            val noteMap = jsonToMap(payload)
            firestore.collection("patients")
              .document(patientId)
              .collection("patient_notes")
              .document(item.entityId)
              .set(noteMap, SetOptions.merge())
              .await()
          }
          "SHARED_CASE" -> {
            val isRevoked = payload.optBoolean("isRevoked", false)
            if (!payload.has("rangeStart")) payload.put("rangeStart", 0L)
            if (!payload.has("rangeEnd")) payload.put("rangeEnd", 0L)
            if (!payload.has("includedCheckIns")) payload.put("includedCheckIns", JSONArray())
            if (!payload.has("voiceNoteUrl")) payload.put("voiceNoteUrl", "")
            if (!payload.has("voiceNoteDurationSec")) payload.put("voiceNoteDurationSec", 0)
            if (!payload.has("providerVoiceReplyUrl")) payload.put("providerVoiceReplyUrl", "")
            if (!payload.has("providerVoiceReplyDurationSec")) payload.put("providerVoiceReplyDurationSec", 0)
            if (!payload.has("replyProviderName")) payload.put("replyProviderName", "")
            if (!payload.has("replyProviderRole")) payload.put("replyProviderRole", "")
            val caseMap = jsonToMap(payload).toMutableMap()
            check(payload.optString("patientId") == userId) {
              "Shared case does not belong to the signed-in patient."
            }
            if (!isRevoked) caseMap["syncStatus"] = "SENT"
            firestore.collection("shared_cases")
              .document(item.entityId)
              .set(caseMap, SetOptions.merge())
              .await()
            if (!isRevoked) dbHelper.setSharedCaseSyncStatus(item.entityId, "SENT")
          }
          "AUDIT_LOG" -> {
            val logMap = jsonToMap(payload)
            check(payload.optString("doctorId") == userId) {
              "Audit log does not belong to the signed-in clinician."
            }
            firestore.collection("audit_logs")
              .document(item.entityId)
              .set(logMap)
              .await()
          }
          else -> error("Unsupported sync record type: ${item.entityType}")
        }
        dbHelper.updateSyncItemStatus(item.id, "SYNCED")
      } catch (e: Exception) {
        val isPermanentFailure = e is IllegalStateException ||
          (e is FirebaseFirestoreException &&
            e.code in setOf(
              FirebaseFirestoreException.Code.PERMISSION_DENIED,
              FirebaseFirestoreException.Code.INVALID_ARGUMENT
            ))
        dbHelper.updateSyncItemStatus(
          item.id,
          if (isPermanentFailure) "FAILED" else "PENDING",
          e.message ?: "Sync error"
        )
        if (item.entityType == "SHARED_CASE") {
          val failedPayload = runCatching { JSONObject(item.payloadJson) }.getOrNull()
          if (failedPayload?.optBoolean("isRevoked", false) != true) {
            dbHelper.setSharedCaseSyncStatus(
              item.entityId,
              if (isPermanentFailure) "FAILED" else "QUEUED"
            )
          }
        }
        if (!isPermanentFailure) dbHelper.incrementSyncRetryCount(item.id)
        shouldRetry = shouldRetry || !isPermanentFailure
      }
    }

    if (!shouldRetry) {
      val failedCount = dbHelper.getFailedSyncCount()
      if (failedCount == 0) {
        SyncManager.setSyncState("All pending records synced")
      } else {
        SyncManager.checkLocalPendingCount(applicationContext)
      }
      Result.success()
    } else {
      SyncManager.setSyncState("Saved on phone, will send when connected")
      Result.retry()
    }
  }

  private fun jsonToMap(json: JSONObject): Map<String, Any?> {
    val map = mutableMapOf<String, Any?>()
    val keys = json.keys()
    while (keys.hasNext()) {
      val key = keys.next()
      map[key] = firestoreValue(json.opt(key))
    }
    return map
  }

  private fun firestoreValue(value: Any?): Any? = when (value) {
    JSONObject.NULL -> null
    is JSONObject -> jsonToMap(value)
    is org.json.JSONArray -> (0 until value.length()).map { index ->
      firestoreValue(value.opt(index))
    }
    else -> value
  }
}

object MchSyncPayloads {
  const val MOTHER = "MCH_MOTHER"
  const val CHILD = "MCH_CHILD"
  const val ANC_VISIT = "MCH_ANC_VISIT"
  const val VACCINATION = "MCH_VACCINATION"
  const val GROWTH = "MCH_GROWTH"
  const val DANGER_SIGN = "MCH_DANGER_SIGN"

  private const val COLLECTION_MOTHERS = "mch_mothers"
  private const val COLLECTION_CHILDREN = "mch_children"
  private const val COLLECTION_ANC_VISITS = "mch_anc_visits"
  private const val COLLECTION_VACCINATIONS = "mch_vaccinations"
  private const val COLLECTION_GROWTH = "mch_growth_records"
  private const val COLLECTION_DANGER_SIGNS = "mch_danger_signs"

  val entityTypes = setOf(MOTHER, CHILD, ANC_VISIT, VACCINATION, GROWTH, DANGER_SIGN)

  fun isMchEntity(entityType: String): Boolean = entityType in entityTypes

  fun collectionFor(entityType: String): String? = when (entityType) {
    MOTHER -> COLLECTION_MOTHERS
    CHILD -> COLLECTION_CHILDREN
    ANC_VISIT -> COLLECTION_ANC_VISITS
    VACCINATION -> COLLECTION_VACCINATIONS
    GROWTH -> COLLECTION_GROWTH
    DANGER_SIGN -> COLLECTION_DANGER_SIGNS
    else -> null
  }

  fun toJson(value: MotherProfile): JSONObject = JSONObject().apply {
    put("id", value.id)
    put("patientUid", value.patientUid)
    put("guardianUid", value.guardianUid)
    put("fullName", value.fullName)
    putNullableLong("dateOfBirth", value.dateOfBirth)
    putNullableLong("lmpDate", value.lmpDate)
    putNullableLong("edd", value.edd)
    putNullableInt("currentGestationalWeek", value.currentGestationalWeek)
    putNullableString("village", value.village)
    putNullableString("ward", value.ward)
    put("shareWithAsha", value.shareWithAsha)
    putNullableString("bloodGroup", value.bloodGroup)
    putNullableString("allergies", value.allergies)
    put("notes", value.notes)
    put("createdAt", value.createdAt)
    put("updatedAt", value.updatedAt)
  }

  fun toJson(value: ChildProfile): JSONObject = JSONObject().apply {
    put("id", value.id)
    put("patientUid", value.patientUid)
    put("guardianUid", value.guardianUid)
    put("motherProfileId", value.motherProfileId)
    put("fullName", value.fullName)
    putNullableLong("dateOfBirth", value.dateOfBirth)
    putNullableString("gender", value.gender)
    putNullableDouble("birthWeightKg", value.birthWeightKg)
    putNullableString("village", value.village)
    putNullableString("ward", value.ward)
    put("shareWithAsha", value.shareWithAsha)
    put("notes", value.notes)
    put("createdAt", value.createdAt)
    put("updatedAt", value.updatedAt)
  }

  fun toJson(value: AncVisit): JSONObject = JSONObject().apply {
    put("id", value.id)
    put("patientUid", value.patientUid)
    put("guardianUid", value.guardianUid)
    put("motherProfileId", value.motherProfileId)
    put("milestoneKey", value.milestoneKey)
    put("title", value.title)
    putNullableLong("dueAt", value.dueAt)
    putNullableLong("completedAt", value.completedAt)
    putNullableInt("systolic", value.systolic)
    putNullableInt("diastolic", value.diastolic)
    putNullableDouble("hemoglobinGdl", value.hemoglobinGdl)
    putNullableDouble("weightKg", value.weightKg)
    put("facility", value.facility)
    put("notes", value.notes)
    put("shareWithAsha", value.shareWithAsha)
    put("createdAt", value.createdAt)
    put("updatedAt", value.updatedAt)
  }

  fun toJson(value: VaccinationRecord): JSONObject = JSONObject().apply {
    put("id", value.id)
    put("patientUid", value.patientUid)
    put("guardianUid", value.guardianUid)
    put("childProfileId", value.childProfileId)
    put("vaccineCode", value.vaccineCode)
    put("label", value.label)
    put("windowLabel", value.windowLabel)
    putNullableLong("dueAt", value.dueAt)
    putNullableLong("administeredAt", value.administeredAt)
    put("status", value.status)
    putNullableString("batchNumber", value.batchNumber)
    put("facility", value.facility)
    put("notes", value.notes)
    put("shareWithAsha", value.shareWithAsha)
    put("createdAt", value.createdAt)
    put("updatedAt", value.updatedAt)
  }

  fun toJson(value: GrowthRecord): JSONObject = JSONObject().apply {
    put("id", value.id)
    put("patientUid", value.patientUid)
    put("guardianUid", value.guardianUid)
    put("childProfileId", value.childProfileId)
    put("measuredAt", value.measuredAt)
    putNullableDouble("weightKg", value.weightKg)
    putNullableDouble("heightCm", value.heightCm)
    putNullableDouble("headCircumferenceCm", value.headCircumferenceCm)
    put("notes", value.notes)
    put("shareWithAsha", value.shareWithAsha)
    put("createdAt", value.createdAt)
    put("updatedAt", value.updatedAt)
  }

  fun toJson(value: MchDangerSignCheck): JSONObject = JSONObject().apply {
    put("id", value.id)
    put("patientUid", value.patientUid)
    put("guardianUid", value.guardianUid)
    put("motherProfileId", value.motherProfileId)
    putNullableString("childProfileId", value.childProfileId)
    put("signs", JSONArray(value.signs))
    put("guidance", value.guidance)
    put("notes", value.notes)
    put("emergencyReviewAdvised", value.emergencyReviewAdvised)
    put("occurredAt", value.occurredAt)
    putNullableLong("reviewedAt", value.reviewedAt)
    put("shareWithAsha", value.shareWithAsha)
    put("createdAt", value.createdAt)
    put("updatedAt", value.updatedAt)
  }

  fun normalize(entityType: String, payload: JSONObject): JSONObject {
    val defaults = when (entityType) {
      MOTHER -> toJson(MotherProfile())
      CHILD -> toJson(ChildProfile())
      ANC_VISIT -> toJson(AncVisit())
      VACCINATION -> toJson(VaccinationRecord())
      GROWTH -> toJson(GrowthRecord())
      DANGER_SIGN -> toJson(MchDangerSignCheck())
      else -> return payload
    }
    val keys = defaults.keys()
    while (keys.hasNext()) {
      val key = keys.next()
      if (!payload.has(key)) payload.put(key, defaults.get(key))
    }
    return payload
  }

  private fun JSONObject.putNullableString(key: String, value: String?) {
    if (value == null) put(key, JSONObject.NULL) else put(key, value)
  }

  private fun JSONObject.putNullableLong(key: String, value: Long?) {
    if (value == null) put(key, JSONObject.NULL) else put(key, value)
  }

  private fun JSONObject.putNullableInt(key: String, value: Int?) {
    if (value == null) put(key, JSONObject.NULL) else put(key, value)
  }

  private fun JSONObject.putNullableDouble(key: String, value: Double?) {
    if (value == null) put(key, JSONObject.NULL) else put(key, value)
  }
}

object SyncManager {
  private val _syncStatus = MutableStateFlow("Sync status unknown")
  val syncStatus: StateFlow<String> = _syncStatus.asStateFlow()

  fun setSyncState(status: String) {
    _syncStatus.value = status
  }

  fun triggerSync(context: Context) {
    val constraints = Constraints.Builder()
      .setRequiredNetworkType(NetworkType.CONNECTED)
      .build()

    val syncRequest = OneTimeWorkRequestBuilder<FirestoreSyncWorker>()
      .setConstraints(constraints)
      .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
      .build()

    WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
      "healthpulse_firestore_sync",
      ExistingWorkPolicy.KEEP,
      syncRequest
    )
  }

  fun checkLocalPendingCount(context: Context) {
    val helper = LocalHealthDatabaseHelper(context.applicationContext)
    val count = helper.getPendingSyncCount()
    val failedCount = helper.getFailedSyncCount()
    if (failedCount > 0) {
      _syncStatus.value = "$failedCount record(s) could not be synced. Check your account and data."
    } else if (count > 0) {
      _syncStatus.value = "Saved on phone, will send when connected ($count pending)"
    } else {
      _syncStatus.value = "No pending local records"
    }
  }

  /** Number of records that have not reached the cloud, including permanent failures. */
  fun unsyncedRecordCount(context: Context): Int {
    val helper = LocalHealthDatabaseHelper(context.applicationContext)
    return helper.getPendingSyncCount() + helper.getFailedSyncCount()
  }
}
