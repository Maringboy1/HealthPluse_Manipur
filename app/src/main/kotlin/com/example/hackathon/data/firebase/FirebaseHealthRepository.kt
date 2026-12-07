package com.example.hackathon.data.firebase

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.example.hackathon.data.HealthDataManager
import com.example.hackathon.data.model.AshaProfile
import com.example.hackathon.data.model.DailyHealthLog

import com.example.hackathon.data.model.AlertStatus
import com.example.hackathon.data.model.AlertType
import com.example.hackathon.data.model.CareTeamMember
import com.example.hackathon.data.model.CommunityAlert
import com.example.hackathon.data.model.DoctorProfile
import com.example.hackathon.data.model.ManipurDistrict
import com.example.hackathon.data.model.PatientProfile
import com.example.hackathon.data.model.SharedCase
import com.example.hackathon.data.model.mch.AncVisit
import com.example.hackathon.data.model.mch.ChildProfile
import com.example.hackathon.data.model.mch.GrowthRecord
import com.example.hackathon.data.model.mch.MchDangerSignCheck
import com.example.hackathon.data.model.mch.MchSnapshot
import com.example.hackathon.data.model.mch.MotherProfile
import com.example.hackathon.data.model.mch.VaccinationRecord
import com.example.hackathon.data.emergency.AshaPushTokenRegistration
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.Blob
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.functions.FirebaseFunctions
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.withTimeoutOrNull

private const val MAX_APPROVAL_PHOTO_BYTES = 512 * 1024

class ProviderAccessRemovedException(
  message: String,
  val removedRole: String? = null
) : IllegalStateException(message)

class MchSnapshotListener internal constructor(
  private val registrations: List<ListenerRegistration>
) {
  fun remove() {
    registrations.forEach { it.remove() }
  }
}

internal object PatientLoginIdentity {
  fun normalizePhone(rawPhone: String): String {
    val digits = rawPhone.filter(Char::isDigit)
    val localNumber = when {
      digits.length == 10 -> digits
      digits.length == 11 && digits.startsWith("0") -> digits.drop(1)
      digits.length == 12 && digits.startsWith("91") -> digits.drop(2)
      else -> throw IllegalArgumentException("Enter a valid 10-digit Indian phone number.")
    }
    require(localNumber.firstOrNull() in '6'..'9') {
      "Enter a valid 10-digit Indian phone number."
    }
    return "+91$localNumber"
  }

  fun authEmailForPhone(normalizedPhone: String): String =
    "patient_${normalizedPhone.filter(Char::isDigit)}@healthpulse.invalid"
}

class FirebaseHealthRepository {
  private val auth: FirebaseAuth?
    get() = runCatching { FirebaseAuth.getInstance() }.getOrNull()

  private val firestore: FirebaseFirestore?
    get() = runCatching { FirebaseFirestore.getInstance() }.getOrNull()

  private val functions by lazy { FirebaseFunctions.getInstance("asia-south1") }

  val isFirebaseAvailable: Boolean
    get() = auth != null && firestore != null

  val currentUserId: String?
    get() = auth?.currentUser?.uid

  suspend fun signOut(context: Context, uid: String?) {
    // Remove this device's ASHA alert token before signing out; stale tokens should not notify a former user.
    uid?.let { userId ->
      runCatching {
        withTimeoutOrNull(1_500) {
          AshaPushTokenRegistration.unregisterCurrentDevice(userId)
        }
      }
    }
    // End the Firebase session first. Clearing local data while still signed in can leave
    // queue rows behind for a provider whose access has already been removed.
    runCatching { auth?.signOut() }
    uid?.let { HealthDataManager.clearAllData(it, context) }
  }

  fun isRemovedProviderSessionError(error: Throwable): Boolean {
    if (error is ProviderAccessRemovedException || error is FirebaseAuthInvalidUserException) return true
    return error is FirebaseFirestoreException &&
      error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED
  }

  private fun normalizeEmail(raw: String): String {
    val email = raw.trim().lowercase()
    require(email.matches(Regex("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$", RegexOption.IGNORE_CASE))) {
      "Enter a valid email address."
    }
    return email
  }

  suspend fun registerPatient(password: String, profile: PatientProfile): Result<String> {
    val currentAuth = auth ?: return Result.failure(
      IllegalStateException("Firebase Authentication is not configured.")
    )
    val currentDb = firestore ?: return Result.failure(
      IllegalStateException("Firestore is not configured.")
    )
    val normalizedPhone = runCatching { PatientLoginIdentity.normalizePhone(profile.phone) }.getOrElse {
      return Result.failure(it)
    }
    val normalizedEmail = PatientLoginIdentity.authEmailForPhone(normalizedPhone)
    if (profile.name.isBlank() || profile.name.length > 100) {
      return Result.failure(IllegalArgumentException("Enter a name up to 100 characters."))
    }
    if (profile.district.isBlank()) {
      return Result.failure(IllegalArgumentException("Select a district."))
    }
    if (profile.village.isBlank() || profile.village.length > 200) {
      return Result.failure(IllegalArgumentException("Enter a village/locality up to 200 characters."))
    }
    if (profile.age !in 0..120) {
      return Result.failure(IllegalArgumentException("Enter a valid age."))
    }
    if (profile.gender !in setOf("Female", "Male", "Other")) {
      return Result.failure(IllegalArgumentException("Select a gender."))
    }
    if (profile.bloodGroup !in setOf("A+", "B+", "O+", "AB+", "A-", "B-", "O-", "AB-")) {
      return Result.failure(IllegalArgumentException("Select a blood group."))
    }
    if (password.length < 6) {
      return Result.failure(IllegalArgumentException("Password must contain at least 6 characters."))
    }

    var createdUser: FirebaseUser? = null
    return runCatching {
      val authResult = currentAuth.createUserWithEmailAndPassword(normalizedEmail, password).awaitResult()
      val user = authResult.user ?: error("Firebase did not return a patient account.")
      createdUser = user
      val savedProfile = profile.copy(
        uid = user.uid,
        email = normalizedEmail,
        phone = normalizedPhone,
        createdAt = System.currentTimeMillis()
      )
      currentDb.collection("patients").document(user.uid).set(savedProfile).awaitResult()
      HealthDataManager.clearDemoDataForLiveUser(user.uid, savedProfile.name, normalizedEmail, false)
      HealthDataManager.updatePatientProfile(savedProfile)
      savedProfile.name
    }.onFailure { error ->
      createdUser?.let { user ->
        runCatching { user.delete().awaitResult() }.exceptionOrNull()?.let(error::addSuppressed)
      }
      currentAuth.signOut()
    }
  }

  suspend fun signInPatient(phone: String, password: String): Result<String> =
    signInPatientWithOptionalName(expectedName = null, phone = phone, password = password)

  suspend fun signInPatient(name: String, phone: String, password: String): Result<String> =
    signInPatientWithOptionalName(expectedName = name, phone = phone, password = password)

  private suspend fun signInPatientWithOptionalName(
    expectedName: String?,
    phone: String,
    password: String
  ): Result<String> {
    val currentAuth = auth ?: return Result.failure(
      IllegalStateException("Firebase Authentication is not configured.")
    )
    val currentDb = firestore ?: return Result.failure(
      IllegalStateException("Firestore is not configured.")
    )
    val normalizedPhone = runCatching { PatientLoginIdentity.normalizePhone(phone) }.getOrElse {
      return Result.failure(it)
    }

    return runCatching {
      val authResult = currentAuth.signInWithEmailAndPassword(
        PatientLoginIdentity.authEmailForPhone(normalizedPhone),
        password
      ).awaitResult()
      val uid = authResult.user?.uid ?: error("Patient sign in failed.")
      val profile = currentDb.collection("patients").document(uid).get().awaitResult()
        .toObject(PatientProfile::class.java)
        ?: error("Mobile number or password is incorrect.")
      val profilePhone = runCatching { PatientLoginIdentity.normalizePhone(profile.phone) }.getOrNull()
      val nameDoesNotMatch = expectedName != null &&
        !profile.name.trim().equals(expectedName.trim(), ignoreCase = true)
      if (nameDoesNotMatch || profilePhone != normalizedPhone) {
        val message = if (expectedName == null) {
          "Mobile number or password is incorrect."
        } else {
          "Name, phone number, or password is incorrect."
        }
        error(message)
      }
      HealthDataManager.clearDemoDataForLiveUser(uid, profile.name, profile.email, false)
      HealthDataManager.updatePatientProfile(profile)
      profile.name
    }.onFailure {
      currentAuth.signOut()
    }
  }

  /**
   * Registers a doctor with credentials, license validation, and department in
   * the 'doctors' Firestore collection.
   */
  suspend fun registerDoctor(
    password: String,
    profile: DoctorProfile,
    photoLocalPath: String
  ): Result<String> {
    val currentAuth = auth
    val currentDb = firestore

    if (currentAuth == null || currentDb == null) {
      return Result.failure(IllegalStateException("Firebase authentication or Firestore is not configured for doctor registration."))
    }

    if (!File(photoLocalPath).isFile) {
      return Result.failure(IllegalArgumentException("Add a profile photo for admin review."))
    }
    val normalizedEmail = runCatching { normalizeEmail(profile.email) }.getOrElse {
      return Result.failure(it)
    }
    val photoBytes = runCatching { compressApprovalPhoto(photoLocalPath) }.getOrElse {
      return Result.failure(it)
    }
    var createdUser: FirebaseUser? = null
    return runCatching {
      val authResult = currentAuth.createUserWithEmailAndPassword(normalizedEmail, password).awaitResult()
      val user = authResult.user ?: error("Firebase did not return a doctor account.")
      createdUser = user
      val uid = user.uid
      val fullProfile = profile.copy(
        uid = uid,
        email = normalizedEmail,
        photoStoragePath = "",
        photoDocumentId = uid,
        verificationStatus = "PENDING_APPROVAL",
        createdAt = System.currentTimeMillis()
      )
      saveApprovalApplication(currentDb, "doctors", uid, fullProfile, photoBytes)
      currentAuth.signOut()
      runCatching { HealthDataManager.addPendingDoctor(fullProfile) }
      fullProfile.name
    }.onFailure { error ->
      createdUser?.let { user ->
        runCatching { user.delete().awaitResult() }.exceptionOrNull()?.let(error::addSuppressed)
      }
      currentAuth.signOut()
    }
  }

  /**
   * Registers an ASHA worker with sector, village, and sub-centre details.
   * Gated under PENDING_APPROVAL until verified by Health Authority Admin.
   */
  suspend fun registerAsha(
    password: String,
    profile: com.example.hackathon.data.model.AshaProfile,
    photoLocalPath: String
  ): Result<String> {
    val currentAuth = auth
    val currentDb = firestore

    if (currentAuth == null || currentDb == null) {
      return Result.failure(IllegalStateException("Firebase authentication or Firestore is not configured for ASHA registration."))
    }

    if (!File(photoLocalPath).isFile) {
      return Result.failure(IllegalArgumentException("Add a profile photo for admin review."))
    }
    val normalizedEmail = runCatching { normalizeEmail(profile.email) }.getOrElse {
      return Result.failure(it)
    }
    val photoBytes = runCatching { compressApprovalPhoto(photoLocalPath) }.getOrElse {
      return Result.failure(it)
    }
    var createdUser: FirebaseUser? = null
    return runCatching {
      val authResult = currentAuth.createUserWithEmailAndPassword(normalizedEmail, password).awaitResult()
      val user = authResult.user ?: error("Firebase did not return an ASHA account.")
      createdUser = user
      val uid = user.uid
      val fullProfile = profile.copy(
        uid = uid,
        email = normalizedEmail,
        photoStoragePath = "",
        photoDocumentId = uid,
        verificationStatus = "PENDING_APPROVAL",
        createdAt = System.currentTimeMillis()
      )
      saveApprovalApplication(currentDb, "asha_workers", uid, fullProfile, photoBytes)
      currentAuth.signOut()
      runCatching { HealthDataManager.addPendingAsha(fullProfile) }
      fullProfile.name
    }.onFailure { error ->
      createdUser?.let { user ->
        runCatching { user.delete().awaitResult() }.exceptionOrNull()?.let(error::addSuppressed)
      }
      currentAuth.signOut()
    }
  }

  private suspend fun saveApprovalApplication(
    currentDb: FirebaseFirestore,
    profileCollection: String,
    uid: String,
    profile: Any,
    photoBytes: ByteArray
  ) {
    val batch = currentDb.batch()
    batch.set(
      currentDb.collection("approval_photos").document(uid),
      mapOf(
        "image" to Blob.fromBytes(photoBytes),
        "contentType" to "image/jpeg",
        "createdAt" to System.currentTimeMillis()
      )
    )
    batch.set(currentDb.collection(profileCollection).document(uid), profile)
    batch.commit().awaitResult()
  }

  private fun compressApprovalPhoto(localPath: String): ByteArray {
    val file = File(localPath)
    require(file.isFile) { "The selected profile photo could not be found." }
    val decoded = BitmapFactory.decodeFile(file.absolutePath)
      ?: throw IllegalArgumentException("The selected profile photo could not be opened.")
    var working = decoded
    try {
      while (true) {
        for (quality in intArrayOf(82, 72, 62, 52, 42)) {
          val output = ByteArrayOutputStream()
          check(working.compress(Bitmap.CompressFormat.JPEG, quality, output)) {
            "The selected profile photo could not be compressed."
          }
          if (output.size() <= MAX_APPROVAL_PHOTO_BYTES) {
            return output.toByteArray()
          }
        }
        if (maxOf(working.width, working.height) <= 64) {
          throw IllegalArgumentException("The profile photo must be smaller than 512 KB after compression.")
        }
        val resized = Bitmap.createScaledBitmap(
          working,
          (working.width * 3 / 4).coerceAtLeast(1),
          (working.height * 3 / 4).coerceAtLeast(1),
          true
        )
        if (working !== decoded) working.recycle()
        working = resized
      }
    } finally {
      if (working !== decoded) working.recycle()
      decoded.recycle()
    }
  }

  suspend fun updateDoctorVerificationStatus(uid: String, status: String, adminName: String, reason: String = ""): Result<Unit> {
    if (status !in setOf("APPROVED", "REJECTED")) {
      return Result.failure(IllegalArgumentException("Invalid doctor verification status."))
    }
    val currentDb = firestore ?: return Result.failure(IllegalStateException("Firestore is not configured."))
    return runCatching {
      ensureActiveAdmin(currentDb)
      val updates = mutableMapOf<String, Any>(
        "verificationStatus" to status,
        "reviewedBy" to adminName,
        "reviewedAt" to System.currentTimeMillis()
      )
      if (reason.isNotBlank()) {
        updates["rejectionReason"] = reason
      }
      val profileRef = currentDb.collection("doctors").document(uid)
      val profile = profileRef.get().awaitResult().toObject(DoctorProfile::class.java)
        ?: error("Doctor registration was not found.")
      if (status == "APPROVED") {
        updates["district"] = profile.district
      }
      val batch = currentDb.batch()
      batch.update(profileRef, updates)
      val directoryRef = currentDb.collection("doctor_directory").document(uid)
      if (status == "APPROVED") {
        batch.set(
          directoryRef,
          CareTeamMember(
            uid = uid,
            email = profile.email,
            name = profile.name,
            role = "DOCTOR",
            specialty = profile.department,
            facility = profile.hospital,
            district = profile.district,
            photoDocumentId = profile.photoDocumentId.ifBlank { uid }
          )
        )
      } else {
        batch.delete(directoryRef)
      }
      batch.commit().awaitResult()
      Unit
    }
  }

  suspend fun assignDoctorDistrict(uid: String, district: String): Result<Unit> {
    val normalizedUid = uid.trim()
    if (normalizedUid.isBlank()) {
      return Result.failure(IllegalArgumentException("Choose a valid approved doctor."))
    }
    val matchedDistrict = ManipurDistrict.entries.firstOrNull {
      it.displayName.equals(district.trim(), ignoreCase = true)
    } ?: return Result.failure(IllegalArgumentException("Select a valid Manipur district."))
    val currentDb = firestore ?: return Result.failure(IllegalStateException("Firestore is not configured."))
    return runCatching {
      ensureActiveAdmin(currentDb)
      val profileRef = currentDb.collection("doctors").document(normalizedUid)
      val profile = profileRef.get().awaitResult().toObject(DoctorProfile::class.java)
        ?: error("Doctor registration was not found.")
      check(profile.verificationStatus == "APPROVED") {
        "Only approved doctors can be assigned a district."
      }
      val batch = currentDb.batch()
      batch.update(profileRef, mapOf("district" to matchedDistrict.displayName))
      batch.set(
        currentDb.collection("doctor_directory").document(normalizedUid),
        mapOf("district" to matchedDistrict.displayName),
        SetOptions.merge()
      )
      batch.commit().awaitResult()
      Unit
    }
  }

  suspend fun updateAshaVerificationStatus(
    uid: String,
    status: String,
    adminName: String,
    reason: String = "",
    assignedVillage: String = ""
  ): Result<Unit> {
    if (status !in setOf("APPROVED", "REJECTED")) {
      return Result.failure(IllegalArgumentException("Invalid ASHA verification status."))
    }
    val normalizedVillage = assignedVillage.trim()
    if (status == "APPROVED" && normalizedVillage.isBlank()) {
      return Result.failure(IllegalArgumentException("Assign a village or ward before approving this ASHA account."))
    }
    if (normalizedVillage.length > 200) {
      return Result.failure(IllegalArgumentException("The assigned village or ward must be 200 characters or fewer."))
    }
    val currentDb = firestore ?: return Result.failure(IllegalStateException("Firestore is not configured."))
    return runCatching {
      ensureActiveAdmin(currentDb)
      val updates = mutableMapOf<String, Any>(
        "verificationStatus" to status,
        "reviewedBy" to adminName,
        "reviewedAt" to System.currentTimeMillis()
      )
      if (reason.isNotBlank()) {
        updates["rejectionReason"] = reason
      }
      val profileRef = currentDb.collection("asha_workers").document(uid)
      val profile = profileRef.get().awaitResult()
        .toObject(com.example.hackathon.data.model.AshaProfile::class.java)
        ?: error("ASHA registration was not found.")
      if (status == "APPROVED") {
        updates["assignedVillage"] = normalizedVillage
      }
      val approvedProfile = profile.copy(assignedVillage = normalizedVillage.ifBlank { profile.assignedVillage })
      val batch = currentDb.batch()
      batch.update(profileRef, updates)
      val directoryRef = currentDb.collection("asha_directory").document(uid)
      if (status == "APPROVED") {
        batch.set(
          directoryRef,
          CareTeamMember(
            uid = uid,
            email = approvedProfile.email,
            name = approvedProfile.name,
            role = "ASHA_WORKER",
            district = approvedProfile.district,
            assignedVillage = approvedProfile.assignedVillage,
            photoDocumentId = approvedProfile.photoDocumentId.ifBlank { uid }
          )
        )
      } else {
        batch.delete(directoryRef)
      }
      batch.commit().awaitResult()
      Unit
    }
  }

  suspend fun removeApprovedDoctorAccess(uid: String, reason: String): Result<Unit> =
    removeApprovedProviderAccess("DOCTOR", uid, reason)

  suspend fun removeApprovedAshaAccess(uid: String, reason: String): Result<Unit> =
    removeApprovedProviderAccess("ASHA_WORKER", uid, reason)

  private suspend fun removeApprovedProviderAccess(
    role: String,
    uid: String,
    reason: String
  ): Result<Unit> {
    if (uid.isBlank()) {
      return Result.failure(IllegalArgumentException("Choose a valid approved provider."))
    }
    if (auth?.currentUser == null) {
      return Result.failure(IllegalStateException("Sign in as an authorized administrator."))
    }
    return runCatching {
      try {
        functions.getHttpsCallable("removeApprovedProviderAccess").call(
          mapOf(
            "role" to role,
            "uid" to uid,
            "reason" to reason.trim().take(300)
          )
        ).awaitResult()
      } catch (callableError: Exception) {
        if (callableError is kotlinx.coroutines.CancellationException) throw callableError
        removeApprovedProviderAccessDirect(role, uid, reason)
      }
      Unit
    }
  }

  private suspend fun removeApprovedProviderAccessDirect(
    role: String,
    uid: String,
    reason: String
  ) {
    val currentDb = firestore ?: error("Firestore is not configured.")
    ensureActiveAdmin(currentDb)
    val adminUid = auth?.currentUser?.uid ?: error("Sign in as an authorized administrator.")
    val adminSnapshot = currentDb.collection("admin_users").document(adminUid).get().awaitResult()
    val adminName = adminSnapshot.getString("name")?.takeIf { it.isNotBlank() }
      ?: auth?.currentUser?.email?.takeIf { it.isNotBlank() }
      ?: "Administrator"
    val profileCollection = when (role) {
      "DOCTOR" -> "doctors"
      "ASHA_WORKER" -> "asha_workers"
      else -> error("Choose a valid approved provider.")
    }
    val directoryCollection = when (role) {
      "DOCTOR" -> "doctor_directory"
      "ASHA_WORKER" -> "asha_directory"
      else -> error("Choose a valid approved provider.")
    }
    val profileRef = currentDb.collection(profileCollection).document(uid)
    val profileSnapshot = profileRef.get().awaitResult()
    check(profileSnapshot.exists()) { "The provider registration was not found." }
    check(profileSnapshot.getString("verificationStatus") == "APPROVED") {
      "Only approved providers can be removed."
    }
    val removedAt = System.currentTimeMillis()
    val batch = currentDb.batch()
    batch.update(
      profileRef,
      mapOf(
        "verificationStatus" to "REMOVED",
        "reviewedBy" to adminName,
        "reviewedAt" to removedAt,
        "removedBy" to adminUid,
        "removedAt" to removedAt,
        "removalReason" to reason.trim().take(300)
      )
    )
    batch.delete(currentDb.collection(directoryCollection).document(uid))
    if (role == "ASHA_WORKER") {
      val tokens = currentDb.collection("asha_devices").document(uid).collection("tokens")
        .get().awaitResult()
      tokens.documents.forEach { tokenSnapshot -> batch.delete(tokenSnapshot.reference) }
    }
    batch.commit().awaitResult()
  }

  private suspend fun ensureActiveAdmin(currentDb: FirebaseFirestore) {
    val uid = auth?.currentUser?.uid ?: error("Sign in as an authorized administrator.")
    val admin = currentDb.collection("admin_users").document(uid).get().awaitResult()
    check(admin.exists() && admin.getBoolean("active") == true) {
      "This account is not authorized to review registrations."
    }
  }

  suspend fun fetchPendingDoctors(): Result<List<DoctorProfile>> {
    val currentDb = firestore ?: return Result.failure(IllegalStateException("Firestore is not configured."))
    return runCatching {
      val snapshot = currentDb.collection("doctors")
        .whereEqualTo("verificationStatus", "PENDING_APPROVAL")
        .get()
        .awaitResult()
      snapshot.documents.mapNotNull { it.toObject(DoctorProfile::class.java) }
    }
  }

  suspend fun fetchPendingAshas(): Result<List<com.example.hackathon.data.model.AshaProfile>> {
    val currentDb = firestore ?: return Result.failure(IllegalStateException("Firestore is not configured."))
    return runCatching {
      val snapshot = currentDb.collection("asha_workers")
        .whereEqualTo("verificationStatus", "PENDING_APPROVAL")
        .get()
        .awaitResult()
      snapshot.documents.mapNotNull { it.toObject(com.example.hackathon.data.model.AshaProfile::class.java) }
    }
  }

  suspend fun signIn(rawIdentifier: String, password: String, expectedRole: String): Result<String> {
    val currentAuth = auth
    if (currentAuth == null) {
      return Result.failure(IllegalStateException("Firebase authentication is not configured."))
    }
    val currentDb = firestore ?: return Result.failure(
      IllegalStateException("Firestore is not configured.")
    )

    return runCatching {
      val email = normalizeEmail(rawIdentifier)
      val authResult = currentAuth.signInWithEmailAndPassword(email, password).awaitResult()
      val uid = authResult.user?.uid ?: error("Firebase did not return an authenticated account.")
      val name = when (expectedRole) {
        "PATIENT" -> {
          val profile = currentDb.collection("patients").document(uid).get().awaitResult()
            .toObject(PatientProfile::class.java)
            ?: error("No patient profile is registered for this account.")
          HealthDataManager.clearDemoDataForLiveUser(uid, profile.name, profile.email, false)
          HealthDataManager.updatePatientProfile(profile)
          profile.name
        }
        "DOCTOR" -> {
          val profile = currentDb.collection("doctors").document(uid).get().awaitResult()
            .toObject(DoctorProfile::class.java)
            ?: error("No doctor profile is registered for this account.")
          checkApproved(profile.verificationStatus, profile.rejectionReason, "Doctor")
          HealthDataManager.clearDemoDataForLiveUser(uid, profile.name, profile.email, true)
          profile.name
        }
        "ASHA_WORKER" -> {
          val profile = currentDb.collection("asha_workers").document(uid).get().awaitResult()
            .toObject(AshaProfile::class.java)
            ?: error("No ASHA profile is registered for this account.")
          checkApproved(profile.verificationStatus, profile.rejectionReason, "ASHA worker")
          HealthDataManager.clearDemoDataForLiveUser(uid, profile.name, profile.email, true)
          profile.name
        }
        "ADMIN_AUTHORITY" -> {
          val admin = currentDb.collection("admin_users").document(uid).get().awaitResult()
          check(admin.exists() && admin.getBoolean("active") == true) {
            "This account is not authorized as an administrator. In Firestore, create admin_users/$uid with active set to true (boolean)."
          }
          admin.getString("name")?.takeIf(String::isNotBlank) ?: email
        }
        else -> error("Unsupported account role.")
      }
      name
    }.fold(
      onSuccess = { Result.success(it) },
      onFailure = { error ->
        currentAuth.signOut()
        Result.failure(mapSignInError(error, expectedRole))
      }
    )
  }

  private fun mapSignInError(error: Throwable, expectedRole: String): Throwable {
    if (error !is FirebaseAuthInvalidUserException) return error
    val intake = when (expectedRole) {
      "DOCTOR" -> "Clinical Intake"
<<<<<<< HEAD
      "ASHA_WORKER" -> "New ASHA"
=======
      "ASHA_WORKER" -> "ASHA Roster"
>>>>>>> origin/main
      else -> "registration"
    }
    val message = "This account is no longer active. Open $intake to submit a new registration."
    return if (expectedRole == "DOCTOR" || expectedRole == "ASHA_WORKER") {
      ProviderAccessRemovedException(message, expectedRole)
    } else {
      IllegalStateException(message)
    }
  }

  private fun checkApproved(status: String, rejectionReason: String, accountType: String) {
    when (status) {
      "APPROVED" -> Unit
      "REJECTED" -> error(
        "$accountType application rejected: ${rejectionReason.ifBlank { "Contact the District Health Authority." }}"
      )
      "REMOVED" -> {
        val isDoctor = accountType == "Doctor"
<<<<<<< HEAD
        val intake = if (isDoctor) "Clinical Intake" else "New ASHA"
=======
        val intake = if (isDoctor) "Clinical Intake" else "ASHA Roster"
>>>>>>> origin/main
        throw ProviderAccessRemovedException(
          "$accountType access was removed by the district authority. Open $intake to submit a new registration.",
          if (isDoctor) "DOCTOR" else "ASHA_WORKER"
        )
      }
      else -> error("$accountType account is pending administrative approval.")
    }
  }

  suspend fun resolveCurrentSession(): Result<Pair<String, String>> {
    val currentAuth = auth ?: return Result.failure(
      IllegalStateException("Firebase Authentication is not configured.")
    )
    val currentDb = firestore ?: return Result.failure(
      IllegalStateException("Firestore is not configured.")
    )
    val user = currentAuth.currentUser
      ?: return Result.failure(IllegalStateException("No Firebase user is signed in."))
    val uid = user.uid

    return runCatching {
      val patient = currentDb.collection("patients").document(uid).get().awaitResult()
        .toObject(PatientProfile::class.java)
      if (patient != null) {
        HealthDataManager.clearDemoDataForLiveUser(uid, patient.name, patient.email, false)
        HealthDataManager.updatePatientProfile(patient)
        return@runCatching "PATIENT" to patient.name
      }

      val doctor = currentDb.collection("doctors").document(uid).get().awaitResult()
        .toObject(DoctorProfile::class.java)
      if (doctor != null) {
        checkApproved(doctor.verificationStatus, doctor.rejectionReason, "Doctor")
        HealthDataManager.clearDemoDataForLiveUser(uid, doctor.name, doctor.email, true)
        return@runCatching "DOCTOR" to doctor.name
      }

      val asha = currentDb.collection("asha_workers").document(uid).get().awaitResult()
        .toObject(AshaProfile::class.java)
      if (asha != null) {
        checkApproved(asha.verificationStatus, asha.rejectionReason, "ASHA worker")
        HealthDataManager.clearDemoDataForLiveUser(uid, asha.name, asha.email, true)
        return@runCatching "ASHA_WORKER" to asha.name
      }

      val admin = currentDb.collection("admin_users").document(uid).get().awaitResult()
      check(admin.exists() && admin.getBoolean("active") == true) {
        "This account is not authorized as an administrator. In Firestore, create admin_users/$uid with active set to true (boolean)."
      }
      "ADMIN_AUTHORITY" to (admin.getString("name") ?: user.email.orEmpty())
    }
  }

  fun observeProviderAccess(onRemoved: (String) -> Unit): (() -> Unit)? {
    val currentDb = firestore ?: return null
    val uid = auth?.currentUser?.uid ?: return null
    val notified = AtomicBoolean(false)
    val notifyRemoved = { role: String ->
      if (notified.compareAndSet(false, true)) onRemoved(role)
    }
    val doctorListener = currentDb.collection("doctors").document(uid)
      .addSnapshotListener { snapshot, error ->
        if (error == null && snapshot?.getString("verificationStatus") == "REMOVED") {
          notifyRemoved("DOCTOR")
        }
      }
    val ashaListener = currentDb.collection("asha_workers").document(uid)
      .addSnapshotListener { snapshot, error ->
        if (error == null && snapshot?.getString("verificationStatus") == "REMOVED") {
          notifyRemoved("ASHA_WORKER")
        }
      }
    return {
      doctorListener.remove()
      ashaListener.remove()
    }
  }

  suspend fun fetchDailyCheckInHistory(): Result<List<DailyHealthLog>> {
    val currentDb = firestore ?: return Result.failure(
      IllegalStateException("Firestore is not configured.")
    )
    val uid = auth?.currentUser?.uid ?: return Result.failure(
      IllegalStateException("Sign in to view your check-in history.")
    )
    return runCatching {
      val snapshot = currentDb.collection("patients").document(uid)
        .collection("check_ins")
        .orderBy("timestamp", Query.Direction.DESCENDING)
        .get()
        .awaitResult()
      snapshot.documents.mapNotNull { document ->
        val symptoms = when (val raw = document.get("primarySymptoms")) {
          is List<*> -> raw.mapNotNull { it as? String }
          is String -> raw.split(',').map(String::trim).filter(String::isNotBlank)
          else -> emptyList()
        }
        DailyHealthLog(
          id = document.getString("id")?.takeIf(String::isNotBlank) ?: document.id,
          patientId = document.getString("patientId") ?: uid,
          timestamp = document.getLong("timestamp") ?: 0L,
          overallFeeling = document.getString("overallFeeling") ?: "Not recorded",
          bodyRegion = document.getString("bodyRegion") ?: "General",
          primarySymptoms = symptoms,
          painSeverity = (document.getLong("painSeverity") ?: 0L).toInt(),
          duration = document.getString("duration") ?: "",
          vitalsSnapshot = document.getString("vitalsSnapshot") ?: "",
          systolic = (document.getLong("systolic") ?: 0L).toInt(),
          diastolic = (document.getLong("diastolic") ?: 0L).toInt(),
          pulse = (document.getLong("pulse") ?: 0L).toInt(),
          strokeFaceDroop = document.getBoolean("strokeFaceDroop") ?: false,
          strokeArmWeakness = document.getBoolean("strokeArmWeakness") ?: false,
          strokeSpeechDifficulty = document.getBoolean("strokeSpeechDifficulty") ?: false,
          strokeSevereHeadache = document.getBoolean("strokeSevereHeadache") ?: false,
          balanceDizziness = document.getBoolean("balanceDizziness") ?: false,
          chestPainBreathlessness = document.getBoolean("chestPainBreathlessness") ?: false,
          restedBeforeReading = document.getBoolean("restedBeforeReading"),
          medicationTakenStatus = document.getString("medicationTakenStatus"),
          triggerTags = (document.get("triggerTags") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
          patientNotes = document.getString("patientNotes") ?: "",
          audioNoteUrl = document.getString("audioNoteUrl") ?: "",
          audioDurationSec = (document.getLong("audioDurationSec") ?: 0L).toInt(),
          aiPreliminaryFeedback = document.getString("aiPreliminaryFeedback") ?: ""
        )
      }
    }
  }

  suspend fun updatePatientProfile(profile: PatientProfile): Result<Unit> {
    val currentDb = firestore ?: return Result.failure(
      IllegalStateException("Firestore is not configured.")
    )
    return runCatching {
      val uid = auth?.currentUser?.uid ?: error("Sign in to update your patient profile.")
      check(profile.uid == uid) { "You can only update your own patient profile." }
      require(profile.name.isNotBlank() && profile.name.length <= 100) {
        "Enter your name (up to 100 characters)."
      }
      require(profile.age in 0..120) { "Enter an age from 0 to 120." }
      require(profile.gender in setOf("Female", "Male", "Other")) { "Choose a valid gender." }
      require(profile.district.isNotBlank() && profile.district.length <= 100) {
        "Enter your district (up to 100 characters)."
      }
      require(profile.village.isNotBlank() && profile.village.length <= 200) {
        "Enter your village or locality (up to 200 characters)."
      }
      require(profile.pinCode.length <= 12) { "PIN code must be 12 characters or fewer." }
      require(profile.bloodGroup in setOf("A+", "B+", "O+", "AB+", "A-", "B-", "O-", "AB-")) {
        "Choose a valid blood group."
      }
      require(profile.allergies.length <= 500) { "Allergy details must be 500 characters or fewer." }
      require(profile.emergencyContact.length <= 30) { "Emergency contact must be 30 characters or fewer." }
      require(profile.sosPhone.length <= 20) { "SOS phone number must be 20 characters or fewer." }
      require(profile.insurance.length <= 120) { "Health cover details must be 120 characters or fewer." }

      val editableFields: Map<String, Any> = mapOf(
        "name" to profile.name.trim(),
        "age" to profile.age,
        "gender" to profile.gender,
        "district" to profile.district.trim(),
        "village" to profile.village.trim(),
        "pinCode" to profile.pinCode.trim(),
        "bloodGroup" to profile.bloodGroup,
        "allergies" to profile.allergies.trim(),
        "emergencyContact" to profile.emergencyContact.trim(),
        "sosPhone" to profile.sosPhone.trim(),
        "insurance" to profile.insurance.trim()
      )
      currentDb.collection("patients").document(uid).update(editableFields).awaitResult()
      Unit
    }
  }

  suspend fun fetchOwnDoctorProfile(): Result<DoctorProfile> {
    val currentDb = firestore ?: return Result.failure(
      IllegalStateException("Firestore is not configured.")
    )
    return runCatching {
      val uid = auth?.currentUser?.uid ?: error("Sign in to view your doctor profile.")
      val snapshot = currentDb.collection("doctors").document(uid).get().awaitResult()
      check(snapshot.exists()) { "Your doctor profile could not be found." }
      val profile = snapshot.toObject(DoctorProfile::class.java)
        ?: error("Your doctor profile could not be read.")
      check(profile.uid.isBlank() || profile.uid == uid) { "Your doctor profile could not be verified." }
      profile.copy(uid = uid)
    }
  }

  suspend fun updateOwnDoctorProfile(profile: DoctorProfile): Result<Unit> {
    val currentDb = firestore ?: return Result.failure(
      IllegalStateException("Firestore is not configured.")
    )
    return runCatching {
      val uid = auth?.currentUser?.uid ?: error("Sign in to update your doctor profile.")
      check(profile.uid == uid) { "You can only update your own doctor profile." }
      require(profile.name.isNotBlank() && profile.name.length <= 100) {
        "Enter your name (up to 100 characters)."
      }
      require(profile.phone.length <= 30) { "Phone number must be 30 characters or fewer." }
      require(profile.hospital.length <= 120) { "Hospital must be 120 characters or fewer." }
      require(profile.department.length <= 100) { "Department must be 100 characters or fewer." }
      require(profile.experienceYears in 0..60) { "Experience must be between 0 and 60 years." }

      currentDb.collection("doctors").document(uid).update(
        mapOf(
          "name" to profile.name.trim(),
          "phone" to profile.phone.trim(),
          "hospital" to profile.hospital.trim(),
          "department" to profile.department.trim(),
          "experienceYears" to profile.experienceYears,
          "isOnDuty" to profile.isOnDuty
        )
      ).awaitResult()
      Unit
    }
  }

  suspend fun fetchOwnAshaProfile(): Result<AshaProfile> {
    val currentDb = firestore ?: return Result.failure(
      IllegalStateException("Firestore is not configured.")
    )
    return runCatching {
      val uid = auth?.currentUser?.uid ?: error("Sign in to view your ASHA profile.")
      val snapshot = currentDb.collection("asha_workers").document(uid).get().awaitResult()
      check(snapshot.exists()) { "Your ASHA profile could not be found." }
      val profile = snapshot.toObject(AshaProfile::class.java)
        ?: error("Your ASHA profile could not be read.")
      check(profile.uid.isBlank() || profile.uid == uid) { "Your ASHA profile could not be verified." }
      profile.copy(uid = uid)
    }
  }

  suspend fun updateOwnAshaProfile(profile: AshaProfile): Result<Unit> {
    val currentDb = firestore ?: return Result.failure(
      IllegalStateException("Firestore is not configured.")
    )
    return runCatching {
      val uid = auth?.currentUser?.uid ?: error("Sign in to update your ASHA profile.")
      check(profile.uid == uid) { "You can only update your own ASHA profile." }
      require(profile.name.isNotBlank() && profile.name.length <= 100) {
        "Enter your name (up to 100 characters)."
      }
      require(profile.phone.length <= 30) { "Phone number must be 30 characters or fewer." }
      require(profile.district.length <= 100) { "District must be 100 characters or fewer." }
      require(profile.pinCode.length <= 12) { "PIN code must be 12 characters or fewer." }
      require(profile.subCentre.length <= 120) { "Sub-centre must be 120 characters or fewer." }

      currentDb.collection("asha_workers").document(uid).update(
        mapOf(
          "name" to profile.name.trim(),
          "phone" to profile.phone.trim(),
          "district" to profile.district.trim(),
          "pinCode" to profile.pinCode.trim(),
          "subCentre" to profile.subCentre.trim()
        )
      ).awaitResult()
      Unit
    }
  }

  suspend fun fetchPatientCareTeam(patientId: String): Result<List<CareTeamMember>> {
    val currentDb = firestore ?: return Result.failure(
      IllegalStateException("Firestore is not configured.")
    )
    return runCatching {
      check(currentUserId == patientId) { "Sign in to view your care team." }
      val links = currentDb.collection("patients").document(patientId)
        .collection("care_team").get().awaitResult()
      val doctors = fetchApprovedDoctors().getOrThrow().associateBy(CareTeamMember::uid)
      val ashas = fetchApprovedAshas().getOrThrow().associateBy(CareTeamMember::uid)

      links.documents.mapNotNull { link ->
        val uid = link.getString("uid") ?: link.id
        when (link.getString("role")) {
          "DOCTOR" -> doctors[uid] ?: CareTeamMember(
            uid = uid,
            name = "Provider no longer listed",
            role = "DOCTOR"
          )
          "ASHA_WORKER" -> ashas[uid] ?: CareTeamMember(
            uid = uid,
            name = "Provider no longer listed",
            role = "ASHA_WORKER"
          )
          else -> null
        }
      }
    }
  }

  suspend fun addCareTeamMember(patientId: String, member: CareTeamMember): Result<Unit> {
    val currentDb = firestore ?: return Result.failure(
      IllegalStateException("Firestore is not configured.")
    )
    return runCatching {
      check(currentUserId == patientId) { "Sign in to manage your care team." }
      require(member.uid.isNotBlank() && member.uid != patientId) { "Choose a valid care-team member." }
      val directoryName = when (member.role) {
        "DOCTOR" -> "doctor_directory"
        "ASHA_WORKER" -> "asha_directory"
        else -> error("Only approved doctors and ASHA workers can be added.")
      }
      val approvedMember = currentDb.collection(directoryName).document(member.uid)
        .get().awaitResult().toObject(CareTeamMember::class.java)
        ?: error("This provider is no longer approved or available.")
      check(approvedMember.uid == member.uid && approvedMember.role == member.role) {
        "This provider is no longer approved or available. Refresh the list and try again."
      }
      currentDb.collection("patients").document(patientId)
        .collection("care_team").document(member.uid)
        .set(
          mapOf(
            "uid" to member.uid,
            "role" to member.role,
            "addedAt" to System.currentTimeMillis()
          )
        ).awaitResult()
      Unit
    }
  }

  suspend fun removeCareTeamMember(patientId: String, memberId: String): Result<Unit> {
    val currentDb = firestore ?: return Result.failure(
      IllegalStateException("Firestore is not configured.")
    )
    return runCatching {
      check(currentUserId == patientId) { "Sign in to manage your care team." }
      require(memberId.isNotBlank()) { "Choose a valid care-team member." }
      currentDb.collection("patients").document(patientId)
        .collection("care_team").document(memberId).delete().awaitResult()
      Unit
    }
  }

  suspend fun findApprovedDoctorByEmail(rawEmail: String): Result<CareTeamMember> {
    val currentDb = firestore ?: return Result.failure(
      IllegalStateException("Firestore is not configured.")
    )
    return runCatching {
      val email = normalizeEmail(rawEmail)
      val result = currentDb.collection("doctor_directory")
        .whereEqualTo("email", email)
        .limit(1)
        .get()
        .awaitResult()
      result.documents.firstOrNull()?.let { document ->
        document.toObject(CareTeamMember::class.java)?.copy(
          photoDocumentId = document.getString("photoDocumentId")?.takeIf { it.isNotBlank() } ?: document.id
        )
      } ?: error("No approved doctor was found for that email address.")
    }
  }

  suspend fun findApprovedAshaByEmail(rawEmail: String): Result<CareTeamMember> {
    val currentDb = firestore ?: return Result.failure(
      IllegalStateException("Firestore is not configured.")
    )
    return runCatching {
      val email = normalizeEmail(rawEmail)
      val result = currentDb.collection("asha_directory")
        .whereEqualTo("email", email)
        .limit(1)
        .get()
        .awaitResult()
      result.documents.firstOrNull()?.let { document ->
        document.toObject(CareTeamMember::class.java)?.copy(
          photoDocumentId = document.getString("photoDocumentId")?.takeIf { it.isNotBlank() } ?: document.id
        )
      } ?: error("No approved ASHA worker was found for that email address.")
    }
  }

  suspend fun fetchApprovedDoctors(): Result<List<CareTeamMember>> {
    val currentDb = firestore ?: return Result.failure(
      IllegalStateException("Firestore is not configured.")
    )
    return runCatching {
      currentDb.collection("doctor_directory").get().awaitResult()
        .documents.mapNotNull { document ->
          document.toObject(CareTeamMember::class.java)?.copy(
            photoDocumentId = document.getString("photoDocumentId")?.takeIf { it.isNotBlank() } ?: document.id
          )
        }
    }
  }

  suspend fun fetchApprovedAshas(): Result<List<CareTeamMember>> {
    val currentDb = firestore ?: return Result.failure(
      IllegalStateException("Firestore is not configured.")
    )
    return runCatching {
      currentDb.collection("asha_directory").get().awaitResult()
        .documents.mapNotNull { document ->
          document.toObject(CareTeamMember::class.java)?.copy(
            photoDocumentId = document.getString("photoDocumentId")?.takeIf { it.isNotBlank() } ?: document.id
          )
        }
    }
  }

  /**
   * Updates an appointment with Doctor clinical notes and completed status.
   */
  suspend fun saveClinicalNote(appointmentId: String, notes: String): Result<Unit> {
    val currentDb = firestore ?: return Result.failure(IllegalStateException("Firestore is not configured."))
    return runCatching {
      currentDb.collection("appointments").document(appointmentId)
        .update("clinicalNotes", notes, "status", "COMPLETED")
        .awaitResult()
      Unit
    }
  }

  fun observeSharedCasesForDoctor(
    doctorId: String,
    onUpdate: (List<SharedCase>) -> Unit,
    onError: (Exception) -> Unit
  ): ListenerRegistration? {
    val currentDb = firestore ?: run {
      onError(IllegalStateException("Firestore is not configured."))
      return null
    }
    return currentDb.collection("shared_cases")
      .whereEqualTo("doctorId", doctorId)
      .whereEqualTo("isRevoked", false)
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          onError(error)
        } else {
          onUpdate(snapshot?.documents?.mapNotNull { it.toObject(SharedCase::class.java) }.orEmpty())
        }
      }
  }

  fun observeSharedCasesForPatient(
    patientId: String,
    onUpdate: (List<SharedCase>) -> Unit,
    onError: (Exception) -> Unit
  ): ListenerRegistration? {
    val currentDb = firestore ?: run {
      onError(IllegalStateException("Firestore is not configured."))
      return null
    }
    return currentDb.collection("shared_cases")
      .whereEqualTo("patientId", patientId)
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          onError(error)
        } else {
          onUpdate(snapshot?.documents?.mapNotNull { it.toObject(SharedCase::class.java) }.orEmpty())
        }
      }
  }

  fun observeSharedCasesForAsha(
    ashaId: String,
    onUpdate: (List<SharedCase>) -> Unit,
    onError: (Exception) -> Unit
  ): ListenerRegistration? {
    val currentDb = firestore ?: run {
      onError(IllegalStateException("Firestore is not configured."))
      return null
    }
    return currentDb.collection("shared_cases")
      .whereEqualTo("ashaId", ashaId)
      .whereEqualTo("isRevoked", false)
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          onError(error)
        } else {
          onUpdate(snapshot?.documents?.mapNotNull { it.toObject(SharedCase::class.java) }.orEmpty())
        }
      }
  }

  fun observePendingDoctors(
    onUpdate: (List<DoctorProfile>) -> Unit,
    onError: (Exception) -> Unit
  ): ListenerRegistration? {
    val currentDb = firestore ?: run {
      onError(IllegalStateException("Firestore is not configured."))
      return null
    }
    return currentDb.collection("doctors")
      .whereEqualTo("verificationStatus", "PENDING_APPROVAL")
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          onError(error)
        } else {
          onUpdate(snapshot?.documents?.mapNotNull { it.toObject(DoctorProfile::class.java) }.orEmpty())
        }
      }
  }

  fun observePendingAshas(
    onUpdate: (List<com.example.hackathon.data.model.AshaProfile>) -> Unit,
    onError: (Exception) -> Unit
  ): ListenerRegistration? {
    val currentDb = firestore ?: run {
      onError(IllegalStateException("Firestore is not configured."))
      return null
    }
    return currentDb.collection("asha_workers")
      .whereEqualTo("verificationStatus", "PENDING_APPROVAL")
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          onError(error)
        } else {
          onUpdate(snapshot?.documents?.mapNotNull {
            it.toObject(com.example.hackathon.data.model.AshaProfile::class.java)
          }.orEmpty())
        }
      }
  }

  fun observeApprovedAshasMissingVillage(
    onUpdate: (List<com.example.hackathon.data.model.AshaProfile>) -> Unit,
    onError: (Exception) -> Unit
  ): ListenerRegistration? {
    val currentDb = firestore ?: run {
      onError(IllegalStateException("Firestore is not configured."))
      return null
    }
    return currentDb.collection("asha_workers")
      .whereEqualTo("verificationStatus", "APPROVED")
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          onError(error)
        } else {
          onUpdate(
            snapshot?.documents?.mapNotNull {
              it.toObject(com.example.hackathon.data.model.AshaProfile::class.java)
            }?.filter { it.assignedVillage.isBlank() }.orEmpty()
          )
        }
      }
  }

  fun observeApprovedDoctors(
    onUpdate: (List<DoctorProfile>) -> Unit,
    onError: (Exception) -> Unit
  ): ListenerRegistration? {
    val currentDb = firestore ?: run {
      onError(IllegalStateException("Firestore is not configured."))
      return null
    }
    return currentDb.collection("doctors")
      .whereEqualTo("verificationStatus", "APPROVED")
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          onError(error)
        } else {
          onUpdate(snapshot?.documents?.mapNotNull {
            it.toObject(DoctorProfile::class.java)
          }.orEmpty())
        }
      }
  }

  fun observeApprovedAshas(
    onUpdate: (List<AshaProfile>) -> Unit,
    onError: (Exception) -> Unit
  ): ListenerRegistration? {
    val currentDb = firestore ?: run {
      onError(IllegalStateException("Firestore is not configured."))
      return null
    }
    return currentDb.collection("asha_workers")
      .whereEqualTo("verificationStatus", "APPROVED")
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          onError(error)
        } else {
          onUpdate(snapshot?.documents?.mapNotNull {
            it.toObject(AshaProfile::class.java)
          }.orEmpty())
        }
      }
  }

  suspend fun updateSharedCaseReply(
    caseId: String,
    reply: String,
    role: String = "DOCTOR",
    voiceUrl: String = "",
    voiceDurationSec: Int = 0
  ): Result<Unit> {
    val currentAuth = auth ?: return Result.failure(
      IllegalStateException("Firebase Authentication is not configured.")
    )
    val currentDb = firestore ?: return Result.failure(
      IllegalStateException("Firestore is not configured.")
    )
    val providerId = currentAuth.currentUser?.uid
      ?: return Result.failure(IllegalStateException("Sign in as an assigned care-team member to reply."))
    val finalReply = reply.trim().ifBlank { "Voice prescription" }
    return runCatching {
      val caseRef = currentDb.collection("shared_cases").document(caseId)
      val snapshot = caseRef.get().awaitResult()
      check(snapshot.exists()) { "This shared case no longer exists." }
      val assigned = if (role == "ASHA_WORKER") {
        snapshot.getString("ashaId") == providerId
      } else {
        snapshot.getString("doctorId") == providerId
      }
      check(assigned) { "This case is not assigned to the signed-in care-team member." }
      check(snapshot.getBoolean("isRevoked") != true) {
        "Patient access to this case has been revoked."
      }
      val provider = currentAuth.currentUser
      val providerName = listOfNotNull(
        provider?.displayName?.takeIf(String::isNotBlank),
        provider?.email?.takeIf(String::isNotBlank)
      ).firstOrNull().orEmpty()
      caseRef.update(
        mapOf(
          "doctorReply" to finalReply,
          "doctorReviewed" to true,
          "providerVoiceReplyUrl" to voiceUrl,
          "providerVoiceReplyDurationSec" to voiceDurationSec,
          "replyProviderName" to providerName,
          "replyProviderRole" to role,
          "updatedAt" to System.currentTimeMillis()
        )
      ).awaitResult()
    }
  }

  /**
   * Shares a case with a designated physician in Firestore.
   */
  suspend fun shareCase(case: com.example.hackathon.data.model.SharedCase): Result<Unit> {
    val currentAuth = auth ?: return Result.failure(
      IllegalStateException("Firebase Authentication is not configured.")
    )
    val currentDb = firestore ?: return Result.failure(IllegalStateException("Firestore is not configured."))
    if (currentAuth.currentUser?.uid != case.patientId) {
      return Result.failure(IllegalStateException("Only the signed-in patient can share this health case."))
    }
    return runCatching {
      currentDb.collection("shared_cases").document(case.id).set(case).awaitResult()
      Unit
    }
  }

  /**
   * Revokes physician access to a previously shared case.
   */
  suspend fun revokeSharedCase(caseId: String): Result<Unit> {
    val currentDb = firestore ?: return Result.failure(IllegalStateException("Firestore is not configured."))
    return runCatching {
      currentDb.collection("shared_cases").document(caseId)
        .update("isRevoked", true)
        .awaitResult()
      Unit
    }
  }

  /**
   * Logs a doctor access event to the immutable audit log collection.
   */
  suspend fun recordAuditLog(entry: com.example.hackathon.data.model.AuditLogEntry): Result<Unit> {
    val currentDb = firestore ?: return Result.failure(IllegalStateException("Firestore is not configured."))
    return runCatching {
      currentDb.collection("audit_logs").document(entry.id).set(entry).awaitResult()
      Unit
    }
  }


  /**
   * Publishes a community notice so patients, ASHA workers and doctors see the same item.
   * The document id is the notice id, so repeated writes are idempotent.
   */
  suspend fun publishCommunityNotice(alert: CommunityAlert): Result<Unit> {
    val currentDb = firestore ?: return Result.failure(IllegalStateException("Firestore is not configured."))
    return runCatching {
      currentDb.collection("community_alerts").document(alert.id)
        .set(communityAlertToMap(alert))
        .awaitResult()
      Unit
    }
  }

  suspend fun createAdminCommunityNotice(alert: CommunityAlert): Result<CommunityAlert> {
    val currentDb = firestore ?: return Result.failure(IllegalStateException("Firestore is not configured."))
    return runCatching {
      ensureActiveAdmin(currentDb)
      val uid = auth?.currentUser?.uid.orEmpty()
      val saved = alert.copy(
        createdByUid = uid,
        createdByRole = "ADMIN",
        createdByAdminId = uid,
        createdByAshaId = uid,
        status = AlertStatus.PUBLISHED
      )
      currentDb.collection("community_alerts").document(saved.id)
        .set(communityAlertToMap(saved))
        .awaitResult()
      saved
    }
  }

  suspend fun deleteCommunityNotice(alertId: String): Result<Unit> {
    val currentDb = firestore ?: return Result.failure(IllegalStateException("Firestore is not configured."))
    return runCatching {
      ensureActiveAdmin(currentDb)
      currentDb.collection("community_alerts").document(alertId).delete().awaitResult()
    }
  }

  /**
   * Streams published community notices. Expired items are filtered by the local manager.
   */
  fun observeCommunityNotices(
    onUpdate: (List<CommunityAlert>) -> Unit,
    onError: (Exception) -> Unit
  ): ListenerRegistration? {
    val currentDb = firestore ?: run {
      onError(IllegalStateException("Firestore is not configured."))
      return null
    }
    return currentDb.collection("community_alerts")
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          onError(error)
        } else {
          onUpdate(snapshot?.documents?.mapNotNull { it.toCommunityAlert() }.orEmpty())
        }
      }
  }

  fun observeSharedMchRecords(
    onUpdate: (MchSnapshot) -> Unit,
    onError: (Exception) -> Unit
  ): MchSnapshotListener? {
    val currentDb = firestore ?: run {
      onError(IllegalStateException("Firestore is not configured."))
      return null
    }
    val lock = Any()
    var mothers = emptyList<MotherProfile>()
    var children = emptyList<ChildProfile>()
    var ancVisits = emptyList<AncVisit>()
    var vaccinations = emptyList<VaccinationRecord>()
    var growthRecords = emptyList<GrowthRecord>()
    var dangerSignChecks = emptyList<MchDangerSignCheck>()

    fun publish() {
      val snapshot = synchronized(lock) {
        MchSnapshot(mothers, children, ancVisits, vaccinations, growthRecords, dangerSignChecks)
      }
      onUpdate(snapshot)
    }

    val registrations = mutableListOf<ListenerRegistration>()
    registrations += currentDb.collection("mch_mothers")
      .whereEqualTo("shareWithAsha", true)
      .orderBy("updatedAt")
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          onError(error)
          return@addSnapshotListener
        }
        synchronized(lock) {
          mothers = snapshot?.documents?.mapNotNull { it.toMotherProfile() }.orEmpty()
        }
        publish()
      }
    registrations += currentDb.collection("mch_children")
      .whereEqualTo("shareWithAsha", true)
      .orderBy("updatedAt")
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          onError(error)
          return@addSnapshotListener
        }
        synchronized(lock) {
          children = snapshot?.documents?.mapNotNull { it.toChildProfile() }.orEmpty()
        }
        publish()
      }
    registrations += currentDb.collection("mch_anc_visits")
      .whereEqualTo("shareWithAsha", true)
      .orderBy("updatedAt")
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          onError(error)
          return@addSnapshotListener
        }
        synchronized(lock) {
          ancVisits = snapshot?.documents?.mapNotNull { it.toAncVisit() }.orEmpty()
        }
        publish()
      }
    registrations += currentDb.collection("mch_vaccinations")
      .whereEqualTo("shareWithAsha", true)
      .orderBy("updatedAt")
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          onError(error)
          return@addSnapshotListener
        }
        synchronized(lock) {
          vaccinations = snapshot?.documents?.mapNotNull { it.toVaccinationRecord() }.orEmpty()
        }
        publish()
      }
    registrations += currentDb.collection("mch_growth_records")
      .whereEqualTo("shareWithAsha", true)
      .orderBy("updatedAt")
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          onError(error)
          return@addSnapshotListener
        }
        synchronized(lock) {
          growthRecords = snapshot?.documents?.mapNotNull { it.toGrowthRecord() }.orEmpty()
        }
        publish()
      }
    registrations += currentDb.collection("mch_danger_signs")
      .whereEqualTo("shareWithAsha", true)
      .orderBy("updatedAt")
      .addSnapshotListener { snapshot, error ->
        if (error != null) {
          onError(error)
          return@addSnapshotListener
        }
        synchronized(lock) {
          dangerSignChecks = snapshot?.documents?.mapNotNull { it.toDangerSignCheck() }.orEmpty()
        }
        publish()
      }
    return MchSnapshotListener(registrations)
  }

  private fun DocumentSnapshot.toMotherProfile(): MotherProfile? = runCatching {
    MotherProfile(
      id = getString("id") ?: id,
      patientUid = getString("patientUid").orEmpty(),
      guardianUid = getString("guardianUid").orEmpty(),
      fullName = getString("fullName").orEmpty(),
      dateOfBirth = getLong("dateOfBirth"),
      lmpDate = getLong("lmpDate"),
      edd = getLong("edd"),
      currentGestationalWeek = getLong("currentGestationalWeek")?.toInt(),
      village = getString("village"),
      ward = getString("ward"),
      shareWithAsha = getBoolean("shareWithAsha") ?: false,
      bloodGroup = getString("bloodGroup"),
      allergies = getString("allergies"),
      notes = getString("notes").orEmpty(),
      createdAt = getLong("createdAt") ?: System.currentTimeMillis(),
      updatedAt = getLong("updatedAt") ?: System.currentTimeMillis()
    )
  }.getOrNull()

  private fun DocumentSnapshot.toChildProfile(): ChildProfile? = runCatching {
    ChildProfile(
      id = getString("id") ?: id,
      patientUid = getString("patientUid").orEmpty(),
      guardianUid = getString("guardianUid").orEmpty(),
      motherProfileId = getString("motherProfileId").orEmpty(),
      fullName = getString("fullName").orEmpty(),
      dateOfBirth = getLong("dateOfBirth"),
      gender = getString("gender"),
      birthWeightKg = getDouble("birthWeightKg"),
      village = getString("village"),
      ward = getString("ward"),
      shareWithAsha = getBoolean("shareWithAsha") ?: false,
      notes = getString("notes").orEmpty(),
      createdAt = getLong("createdAt") ?: System.currentTimeMillis(),
      updatedAt = getLong("updatedAt") ?: System.currentTimeMillis()
    )
  }.getOrNull()

  private fun DocumentSnapshot.toAncVisit(): AncVisit? = runCatching {
    AncVisit(
      id = getString("id") ?: id,
      patientUid = getString("patientUid").orEmpty(),
      guardianUid = getString("guardianUid").orEmpty(),
      motherProfileId = getString("motherProfileId").orEmpty(),
      milestoneKey = getString("milestoneKey").orEmpty(),
      title = getString("title").orEmpty(),
      dueAt = getLong("dueAt"),
      completedAt = getLong("completedAt"),
      systolic = getLong("systolic")?.toInt(),
      diastolic = getLong("diastolic")?.toInt(),
      hemoglobinGdl = getDouble("hemoglobinGdl"),
      weightKg = getDouble("weightKg"),
      facility = getString("facility").orEmpty(),
      notes = getString("notes").orEmpty(),
      shareWithAsha = getBoolean("shareWithAsha") ?: false,
      createdAt = getLong("createdAt") ?: System.currentTimeMillis(),
      updatedAt = getLong("updatedAt") ?: System.currentTimeMillis()
    )
  }.getOrNull()

  private fun DocumentSnapshot.toVaccinationRecord(): VaccinationRecord? = runCatching {
    VaccinationRecord(
      id = getString("id") ?: id,
      patientUid = getString("patientUid").orEmpty(),
      guardianUid = getString("guardianUid").orEmpty(),
      childProfileId = getString("childProfileId").orEmpty(),
      vaccineCode = getString("vaccineCode").orEmpty(),
      label = getString("label").orEmpty(),
      windowLabel = getString("windowLabel").orEmpty(),
      dueAt = getLong("dueAt"),
      administeredAt = getLong("administeredAt"),
      status = getString("status").orEmpty().ifBlank { "DUE" },
      batchNumber = getString("batchNumber"),
      facility = getString("facility").orEmpty(),
      notes = getString("notes").orEmpty(),
      shareWithAsha = getBoolean("shareWithAsha") ?: false,
      createdAt = getLong("createdAt") ?: System.currentTimeMillis(),
      updatedAt = getLong("updatedAt") ?: System.currentTimeMillis()
    )
  }.getOrNull()

  private fun DocumentSnapshot.toGrowthRecord(): GrowthRecord? = runCatching {
    GrowthRecord(
      id = getString("id") ?: id,
      patientUid = getString("patientUid").orEmpty(),
      guardianUid = getString("guardianUid").orEmpty(),
      childProfileId = getString("childProfileId").orEmpty(),
      measuredAt = getLong("measuredAt") ?: System.currentTimeMillis(),
      weightKg = getDouble("weightKg"),
      heightCm = getDouble("heightCm"),
      headCircumferenceCm = getDouble("headCircumferenceCm"),
      notes = getString("notes").orEmpty(),
      shareWithAsha = getBoolean("shareWithAsha") ?: false,
      createdAt = getLong("createdAt") ?: System.currentTimeMillis(),
      updatedAt = getLong("updatedAt") ?: System.currentTimeMillis()
    )
  }.getOrNull()

  private fun DocumentSnapshot.toDangerSignCheck(): MchDangerSignCheck? = runCatching {
    MchDangerSignCheck(
      id = getString("id") ?: id,
      patientUid = getString("patientUid").orEmpty(),
      guardianUid = getString("guardianUid").orEmpty(),
      motherProfileId = getString("motherProfileId").orEmpty(),
      childProfileId = getString("childProfileId"),
      signs = (get("signs") as? List<*>)?.filterIsInstance<String>().orEmpty(),
      guidance = getString("guidance").orEmpty(),
      notes = getString("notes").orEmpty(),
      emergencyReviewAdvised = getBoolean("emergencyReviewAdvised") ?: false,
      occurredAt = getLong("occurredAt") ?: System.currentTimeMillis(),
      reviewedAt = getLong("reviewedAt"),
      shareWithAsha = getBoolean("shareWithAsha") ?: false,
      createdAt = getLong("createdAt") ?: System.currentTimeMillis(),
      updatedAt = getLong("updatedAt") ?: System.currentTimeMillis()
    )
  }.getOrNull()

  private fun communityAlertToMap(alert: CommunityAlert): Map<String, Any> = buildMap {
    put("id", alert.id)
    put("type", alert.type.name)
    put("title", alert.title)
    put("messageText", alert.messageText)
    put("district", alert.district)
    put("villageOrWard", alert.villageOrWard)
    put("place", alert.place)
    put("eventDate", alert.eventDate)
    put("eventTime", alert.eventTime)
    put("service", alert.service)
    alert.audioFilePath?.let { put("audioFilePath", it) }
    alert.audioTemplateId?.let { put("audioTemplateId", it) }
    put("createdByAshaId", alert.createdByAshaId)
    put("createdByAshaName", alert.createdByAshaName)
    put("createdByUid", alert.createdByUid)
    put("createdByRole", alert.createdByRole)
    put("createdByAdminId", alert.createdByAdminId)
    alert.approvedByDoctorId?.let { put("approvedByDoctorId", it) }
    alert.approvedByDoctorName?.let { put("approvedByDoctorName", it) }
    alert.approvalTimestamp?.let { put("approvalTimestamp", it) }
    put("status", alert.status.name)
    put("createdAt", alert.createdAt)
    put("validFrom", alert.validFrom)
    put("validUntil", alert.validUntil)
    put("deliveredDeviceCount", alert.deliveredDeviceCount)
    put("heardCount", alert.heardCount)
    put("unreachedHouseholdsCount", alert.unreachedHouseholdsCount)
    put("updatedAt", System.currentTimeMillis())
  }

  private fun DocumentSnapshot.toCommunityAlert(): CommunityAlert? = runCatching {
    CommunityAlert(
      id = getString("id") ?: id,
      type = getString("type")?.let { AlertType.valueOf(it) } ?: AlertType.GENERAL_NOTICE,
      title = getString("title").orEmpty(),
      messageText = getString("messageText").orEmpty(),
      district = getString("district").orEmpty(),
      villageOrWard = getString("villageOrWard").orEmpty(),
      place = getString("place").orEmpty(),
      eventDate = getString("eventDate").orEmpty(),
      eventTime = getString("eventTime").orEmpty(),
      service = getString("service").orEmpty(),
      audioFilePath = getString("audioFilePath"),
      audioTemplateId = getString("audioTemplateId"),
      createdByAshaId = getString("createdByAshaId").orEmpty(),
      createdByAshaName = getString("createdByAshaName").orEmpty(),
      createdByUid = getString("createdByUid").orEmpty(),
      createdByRole = getString("createdByRole").orEmpty(),
      createdByAdminId = getString("createdByAdminId").orEmpty(),
      approvedByDoctorId = getString("approvedByDoctorId"),
      approvedByDoctorName = getString("approvedByDoctorName"),
      approvalTimestamp = getLong("approvalTimestamp"),
      status = getString("status")?.let { AlertStatus.valueOf(it) } ?: AlertStatus.PUBLISHED,
      createdAt = getLong("createdAt") ?: System.currentTimeMillis(),
      validFrom = getLong("validFrom") ?: System.currentTimeMillis(),
      validUntil = getLong("validUntil") ?: (System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000L),
      deliveredDeviceCount = getLong("deliveredDeviceCount")?.toInt() ?: 0,
      heardCount = getLong("heardCount")?.toInt() ?: 0,
      unreachedHouseholdsCount = getLong("unreachedHouseholdsCount")?.toInt() ?: 0,
      isHeardByCurrentUser = false,
      isAttending = false,
      reminderScheduled = false
    )
  }.getOrNull()

  /**
   * Helper extension to await a Firebase Task within Kotlin Coroutines.
   */
  private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { cont ->
    addOnCompleteListener { task ->
      if (task.isSuccessful) {
        cont.resume(task.result)
      } else {
        cont.resumeWithException(task.exception ?: RuntimeException("Firebase operation failed"))
      }
    }
  }
}
