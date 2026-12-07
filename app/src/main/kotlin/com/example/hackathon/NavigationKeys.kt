package com.example.hackathon

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
enum class UserRole {
  PATIENT,
  DOCTOR,
  ASHA_WORKER,
  ADMIN_AUTHORITY
}

@Serializable
data object AppSplashNavKey : NavKey


@Serializable
data object LanguageSelectNavKey : NavKey

@Serializable
data object PermissionsNavKey : NavKey

@Serializable
data object RoleSelectionNavKey : NavKey

@Serializable
data object SessionRecoveryNavKey : NavKey

@Serializable
data class LoginNavKey(
  val role: UserRole,
  val startOnRegistration: Boolean = false
) : NavKey

@Serializable
data class PatientHomeNavKey(val patientName: String = "Patient") : NavKey

@Serializable
data object CareTeamNavKey : NavKey

@Serializable
data object PatientNotificationsNavKey : NavKey

@Serializable
data class DoctorDashboardNavKey(val doctorName: String = "Doctor") : NavKey

@Serializable
data class AshaDashboardNavKey(val ashaName: String = "ASHA worker") : NavKey

@Serializable
data object DailyCheckInNavKey : NavKey

@Serializable
data object ShareDailyCheckInNavKey : NavKey

@Serializable
enum class HomeShortcut {
  HISTORY,
  SHARE,
  PHYSIOTHERAPY
}

@Serializable
data class HomeShortcutPlaceholderNavKey(val shortcut: HomeShortcut) : NavKey

@Serializable
data class MedicalAiChatNavKey(val initialQuery: String? = null) : NavKey

@Serializable
data object MedibotChatHistoryNavKey : NavKey

@Serializable
data object NearbyFacilitiesNavKey : NavKey

@Serializable
data object HealthcareMapNavKey : NavKey

@Serializable
data object MotherChildNavKey : NavKey

@Serializable
data object MedicineRemindersNavKey : NavKey

@Serializable
data class OnlineAppointmentNavKey(
  val facilityId: String? = null,
  val facilityName: String? = null,
  val facilityDistrict: String? = null
) : NavKey

@Serializable
data object EmergencySosNavKey : NavKey

@Serializable
data object HealthSchemesNavKey : NavKey

@Serializable
data class HealthSchemeDetailNavKey(val schemeId: String) : NavKey

@Serializable
data object ReportsNavKey : NavKey

@Serializable
data object HealthPassNavKey : NavKey

@Serializable
<<<<<<< HEAD
data object HealthCardNavKey : NavKey

@Serializable
=======
>>>>>>> origin/main
data object LiveEmergencyTrackingNavKey : NavKey

@Serializable
data class AdminDashboardNavKey(val adminName: String = "District SDO / Chief Medical Officer") : NavKey

@Serializable
data object AdminApprovedProvidersNavKey : NavKey
