package com.example.hackathon

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class UiPolishRegressionTest {
  private fun source(relativePath: String): String =
    File("src/main/kotlin/com/example/hackathon/$relativePath")
      .let { if (it.exists()) it else File("app/src/main/kotlin/com/example/hackathon/$relativePath") }
      .readText()

  @Test
  fun patientHomeRestoresRequestedGifs() {
    val source = source("ui/patient/PatientHomeScreen.kt")
    assertTrue("Greeting heart GIF", source.contains("beating_heart.gif"))
    assertTrue("Hero card pulse GIF", source.contains("heart_beat_pulse.gif"))
    assertTrue("Nearby care location GIF", source.contains("location.gif"))
    assertTrue("Floating MediBot GIF", source.contains("Medibot.gif"))
    assertTrue("GIF decoder should be available", source.contains("GifDecoder"))
    assertFalse("Staggered tile delays make content appear late", source.contains("fadeInOnce"))
    assertFalse("Staggered section delays make content appear late", source.contains("FadeInOnce"))
  }

  @Test
  fun careTeamArrowIsAVectorIcon() {
    val source = source("ui/patient/CareTeamScreen.kt")
    assertFalse("Care Team must not use the arrow GIF", source.contains("right_arrow.gif"))
    assertFalse("Care Team must not use a GIF arrow composable", source.contains("RightArrowGif"))
    assertTrue("Care Team should use the Material chevron", source.contains("Icons.Default.ChevronRight"))
  }

  @Test
  fun patientBottomBarIsFloatingRoundedAndRestoresAtIdle() {
    val source = source("ui/patient/PatientBottomBar.kt")
    val compactHeightCount = source.split(".height(64.dp)").size - 1
    assertTrue("Bar and all five items should fit the 64dp floating height", compactHeightCount >= 6)
    assertTrue("Floating bar should use rounded corners", source.contains("RoundedCornerShape(28.dp)"))
    assertTrue("Floating bar should have a soft shadow", source.contains("shadowElevation = 12.dp"))
    assertTrue("Floating bar should sit inside the screen edges", source.contains(".padding(horizontal = 16.dp"))
    assertTrue("Floating bar should respect system navigation insets", source.contains("navigationBarsPadding()"))
    assertTrue("Floating bar should sit lower, close to the system bar", source.contains(".padding(bottom = 4.dp)"))
    assertTrue("Floating bar should fade/slide in smoothly", source.contains("appearAnimation"))
    assertTrue("Bottom icons should be larger", source.contains(".size(28.dp)"))
    assertTrue("Bottom icons should use outlined and rounded Material icons", source.contains("Icons.Outlined.Groups") && source.contains("Icons.Rounded.Groups"))
    assertTrue("Tapped icon should have a shake animation", source.contains("AnimatedBottomIcon"))
    assertTrue("Shake should honor system animation settings", source.contains("ANIMATOR_DURATION_SCALE"))

    val navigation = source("Navigation.kt")
    assertTrue(
      "Scrolling should hide and reveal the floating bar",
      navigation.contains("patientBarCollapsed = available.y > 0f")
    )
    assertTrue(
      "Patient chrome must start visible so the floating bar appears on first home",
      navigation.contains("var patientChromeVisible by remember { mutableStateOf(true) }")
    )
    assertTrue(
      "Every scroll event must restart the idle timer",
      navigation.contains("patientScrollTick += 1")
    )
    assertTrue(
      "Floating bar must return when scrolling stops",
      navigation.contains("delay(800)") && navigation.contains("patientBarCollapsed = false")
    )
    assertFalse(
      "Patient chrome must not be reset by destination changes",
      navigation.contains("patientChromeVisible = isPatientTabDestination")
    )
    assertTrue(
      "Patient chrome must wait until the splash transition finishes",
      navigation.contains("patientChromeReady") && navigation.contains("isSplashDestination")
    )
    assertTrue(
      "Bottom bar should be revealed after the splash exit",
      navigation.contains("delay(260)")
    )
  }

  @Test
  fun appHidesStatusBarForFullScreenWithoutOverlayingContent() {
    val activity = source("MainActivity.kt")
    assertTrue(
      "Status bar should be hidden for true full screen",
      activity.contains("hide(WindowInsetsCompat.Type.statusBars())")
    )
    val home = source("ui/patient/PatientHomeScreen.kt")
    assertTrue(
      "Home should not add a second top inset after the status bar is hidden",
      home.contains("contentWindowInsets = WindowInsets(0.dp)")
    )
    val topInsetUses = home.split(".statusBarsPadding()").size - 1
    assertTrue("Only the full-screen history dialog may keep top insets", topInsetUses == 1)
    assertTrue(
      "Home header should sit slightly below the screen edge",
      home.contains(".padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 14.dp)")
    )
    val profile = source("ui/patient/PatientProfileScreen.kt")
    assertTrue(
      "Profile text should clear the top edge",
      profile.contains(".padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 12.dp)")
    )
  }

  @Test
  fun sharedHeaderProvidesModernBackButton() {
    val source = source("ui/shared/ModernScreenHeader.kt")
    assertTrue(
      "Header should use the standard Material back arrow",
      source.contains("Icons.AutoMirrored.Rounded.ArrowBack")
    )
    assertTrue("Back control should have a descriptive label", source.contains("contentDescription = \"Back\""))
    assertTrue("Back touch target should use the shared token", source.contains(".size(AppTouchTarget.dp)"))
    assertTrue(
      "Shared touch target token should be 48dp",
      source("ui/theme/AppTokens.kt").contains("const val AppTouchTarget = 48")
    )
  }

  @Test
  fun topHeadersUseConsistentTallerHeight() {
    val shared = source("ui/shared/ModernScreenHeader.kt")
    assertTrue(
      "Shared header should reserve at least 72dp of height",
      shared.contains(".heightIn(min = 72.dp)")
    )
    assertTrue(
      "Shared header should apply its own status-bar inset",
      shared.contains(".statusBarsPadding()")
    )
    assertTrue(
      "Shared header should use the shared spacing token",
      shared.contains(".padding(horizontal = AppSpacing.md, vertical = AppSpacing.md)")
    )
    assertTrue(
      "Shared spacing token should stay at 12dp",
      source("ui/theme/AppTokens.kt").contains("val md = 12.dp")
    )

    val careTeam = source("ui/patient/CareTeamScreen.kt")
    assertTrue(
      "Care team header should be as tall as the shared header",
      careTeam.contains(".heightIn(min = 72.dp)")
    )
    assertTrue(
      "Care team header should use the shared comfortable padding",
      careTeam.contains(".padding(horizontal = 12.dp, vertical = 14.dp)")
    )
    assertTrue(
      "Care team header should keep its back affordance",
      careTeam.contains("ScreenBackButton(onBack = onBackClick)")
    )
    assertTrue(
      "Shared header lower corners should be visibly rounded",
      shared.contains("RoundedCornerShape(bottomStart = AppRadius.floating, bottomEnd = AppRadius.floating)")
    )
    assertTrue(
      "Shared header should cast a soft shadow so the corners read against the map",
      shared.contains("shadowElevation = 3.dp")
    )
  }

  @Test
  fun facilityMapUsesCompactDirectoryAndSingleLanguagePill() {
    val map = source("ui/facilities/HealthcareMapScreen.kt")
    assertTrue(
      "Collapsed directory should be a small bottom bar",
      map.contains("Modifier.widthIn(max = 260.dp)")
    )
    assertTrue(
      "The collapsed bar should expand the directory when tapped",
      map.contains("onClickLabel = \"Expand healthcare facilities\"")
    )
    assertTrue(
      "Expanded directory should keep the larger list panel",
      map.contains(".fillMaxHeight(0.82f)")
    )
    assertTrue(
      "Filters should stay behind one top control",
      map.contains("Icons.Filled.FilterList") && map.contains("DirectoryFilterTab(")
    )
    assertTrue(
      "Language control should show only the currently selected language",
      map.contains("if (isEnglish) \"ENG\" else \"ꯃꯩꯇꯩ\"")
    )
    assertFalse(
      "Language control should not render two side-by-side segments",
      map.contains("MapLanguageSegment")
    )
  }

  @Test
  fun roleBottomIconsAreLargerAndShakeOnTap() {
    val source = source("ui/shared/RoleBottomBar.kt")
    assertTrue("Role tabs should use slightly larger icons", source.contains(".size(24.dp)"))
    assertTrue("Role bar should match the compact docked height", source.contains(".height(56.dp)"))
    assertTrue("Tapped role icon should shake", source.contains("ShakingRoleIcon"))
    assertTrue("Role shake should honor system animation settings", source.contains("ANIMATOR_DURATION_SCALE"))
    val admin = source("ui/admin/AdminDashboardScreen.kt")
    assertTrue("Admin should use the shared docked bottom bar", admin.contains("RoleBottomBar("))
    assertFalse("Admin should not keep a floating bottom pill", admin.contains("FLOATING BOTTOM BAR"))
  }

  @Test
  fun clickableSurfacesDoNotCarryRaisedShadows() {
    val chat = source("ui/patient/MedicalAiChatScreen.kt")
    assertTrue("AI chat input should be flat", chat.contains("shadowElevation = 0.dp"))
    assertFalse("AI chat input should not be raised", chat.contains("shadowElevation = 3.dp"))
    val login = source("ui/auth/LoginScreen.kt")
    assertFalse("Login buttons should not raise on press", login.contains("defaultElevation = 2.dp"))
    val roles = source("ui/role/RoleSelectionScreen.kt")
    assertFalse(
      "Role cards should not cast a default shadow",
      roles.contains("elevation = CardDefaults.cardElevation()")
    )
    assertTrue("Role cards should be flat", roles.contains("defaultElevation = 0.dp"))
    val appointment = source("ui/patient/OnlineAppointmentScreen.kt")
    assertTrue("Appointment cards should be flat", appointment.contains("defaultElevation = 0.dp"))
  }

  @Test
  fun backAffordancesAreWiredThroughNavigation() {
    val navigation = source("Navigation.kt")
    assertTrue(
      "Dashboard back buttons should return to role selection",
      navigation.contains("onBack = signOutToRoleSelection")
    )
    assertTrue(
      "Detail screens should pop the back stack",
      navigation.contains("onBackClick = { backStack.removeLastOrNull() }")
    )
    val home = source("ui/patient/PatientHomeScreen.kt")
    assertTrue("Patient home should expose a back callback for account screens", home.contains("onBack: () -> Unit"))
    assertFalse("Patient home must not show a back button", home.contains("ScreenBackButton("))
    val profile = source("ui/patient/PatientProfileScreen.kt")
    assertTrue("Profile header should use its own back callback", profile.contains("ScreenBackButton(onBack = onBack)"))
  }

  @Test
  fun aiPersonalizationToggleLivesInProfileOnly() {
    val chat = source("ui/patient/MedicalAiChatScreen.kt")
    assertFalse("AI chat must not show the context switch", chat.contains("Switch("))
    assertTrue("AI chat should still read the saved preference", chat.contains("hasAiPersonalizationOptIn"))
    val profile = source("ui/patient/PatientProfileScreen.kt")
    assertTrue("Profile should own the AI context switch", profile.contains("Switch("))
    assertTrue(
      "Profile should write the AI context preference",
      profile.contains("setAiPersonalizationOptIn")
    )
  }

  @Test
  fun appointmentRequestsIncludeHospitalCentre() {
    val screen = source("ui/patient/OnlineAppointmentScreen.kt")
    assertTrue("Appointment form should offer a centre picker", screen.contains("Hospital / health centre"))
    assertTrue("Appointment request should carry the selected centre", screen.contains("facilityName = facility.name"))
    val store = source("data/appointment/AppointmentRequestStore.kt")
    assertTrue("Saved draft should store the centre", store.contains("facilityId"))
  }

  @Test
  fun locationGifHasRoundedCorners() {
    val home = source("ui/patient/PatientHomeScreen.kt")
    assertTrue("Location GIF should still be restored", home.contains("location.gif"))
    assertTrue(
      "Location GIF should not show a hard square edge",
      home.contains(".clip(RoundedCornerShape(10.dp))")
    )
  }

  @Test
  fun clinicalOverviewUsesThemeAwareColors() {
    val source = source("ui/patient/PatientHomeScreen.kt")
    assertFalse(
      "Clinical overview must not force a light blue card in dark mode",
      source.contains("0xFFEFF6FF")
    )
    assertFalse(
      "Voice note title must use an on-container color",
      source.contains("color = Color(0xFF115E59)")
    )
  }
}
