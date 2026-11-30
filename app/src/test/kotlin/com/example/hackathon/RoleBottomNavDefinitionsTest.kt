package com.example.hackathon

import com.example.hackathon.ui.patient.PatientTab
import com.example.hackathon.ui.shared.AshaTab
import com.example.hackathon.ui.shared.DoctorTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class RoleBottomNavDefinitionsTest {
  @Test
  fun doctorTabsStayLocalAndHaveFourDestinations() {
    assertEquals(4, DoctorTab.entries.size)
    assertEquals(listOf("Queue", "Patients", "Alerts", "Analytics"), DoctorTab.entries.map { it.label })
  }

  @Test
  fun ashaTabsStayLocalAndHaveFiveDestinations() {
    assertEquals(5, AshaTab.entries.size)
    assertEquals(
      listOf("Patients", "Overdue", "Alerts", "Log Visit", "Area Stats"),
      AshaTab.entries.map { it.label }
    )
  }

  @Test
  fun patientTabsHaveFiveDestinationsIncludingAppointments() {
    assertEquals(
      listOf("HOME", "MEDICINES", "APPOINTMENTS", "CARE_TEAM", "UPDATES"),
      PatientTab.entries.map { it.name }
    )
  }

  @Test
  fun patientBottomBarUsesVectorIconsOnly() {
    val sourceFile = File("src/main/kotlin/com/example/hackathon/ui/patient/PatientBottomBar.kt")
      .let { if (it.exists()) it else File("app/src/main/kotlin/com/example/hackathon/ui/patient/PatientBottomBar.kt") }
    val source = sourceFile.readText()

    assertFalse(
      "Patient bottom tab icons must be vectors, not GIF or PNG assets",
      source.contains(".gif") || source.contains(".png")
    )
    assertTrue("Home tab should use a modern outlined vector icon", source.contains("Icons.Outlined.Home"))
    assertTrue("Appointments tab should use a modern outlined vector icon", source.contains("Icons.Outlined.CalendarMonth"))
    assertTrue("Updates tab should use a modern outlined vector icon", source.contains("Icons.Outlined.Notifications"))
    assertTrue("Selected tabs should use rounded vector icons", source.contains("Icons.Rounded.Home"))
  }
}
