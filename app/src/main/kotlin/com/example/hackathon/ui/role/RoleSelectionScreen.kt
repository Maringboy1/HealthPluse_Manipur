package com.example.hackathon.ui.role
import com.example.hackathon.ui.theme.LocalHealthColors

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hackathon.BuildConfig
import com.example.hackathon.R
import com.example.hackathon.UserRole
import com.example.hackathon.ui.theme.ModernDisplayFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RoleSelectionScreen(
  onRoleSelected: (UserRole) -> Unit,
  modifier: Modifier = Modifier
) {
  val scrollState = rememberScrollState()

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentAlignment = Alignment.Center
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .verticalScroll(scrollState)
        .padding(horizontal = 20.dp, vertical = 24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      // Centered Title Header
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier.padding(bottom = 20.dp)
      ) {
        Box(
          modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.Badge,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
<<<<<<< HEAD
          text = if (BuildConfig.IS_ADMIN_APP) "Admin Portal" else "Select your portal",
=======
          text = if (BuildConfig.IS_ADMIN_APP) "Admin Portal" else "Select Portal",
>>>>>>> origin/main
          style = MaterialTheme.typography.headlineSmall.copy(
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.3).sp
          ),
          color = MaterialTheme.colorScheme.onBackground
        )
      }

      if (!BuildConfig.IS_ADMIN_APP) {
        ModernRoleCard(
          title = "Patient Portal",
          rolePost = "Personal & Household Care",
<<<<<<< HEAD
          description = "Track vitals and health trends, manage medicines and appointments, and share reports with your care team.",
          imageResId = R.drawable.female_patient,
          capabilities = listOf("Health Trends", "Medicine Reminders", "Appointments", "Doctor Reports"),
=======
          description = "Log daily body symptoms & vitals, review health records, prepare pre-consultation briefings, and chat with MediBot AI.",
          imageResId = R.drawable.female_patient,
          capabilities = listOf("Daily Check-in", "Vitals Tracking", "Doctor Briefing", "MediBot AI"),
>>>>>>> origin/main
          onClick = { onRoleSelected(UserRole.PATIENT) }
        )

        Spacer(modifier = Modifier.height(14.dp))

        ModernRoleCard(
          title = "Physician Portal",
          rolePost = "Clinical Practice & Consult",
<<<<<<< HEAD
          description = "Work the triage queue, open patient reports and vitals, and send e-prescriptions to your care team.",
          imageResId = R.drawable.male_doctor,
          capabilities = listOf("Triage Queue", "Patient Reports", "AI Briefings", "E-Prescriptions"),
=======
          description = "Manage triage queues, review pre-consultation AI briefings, write picture e-prescriptions, and refer patients to hospitals.",
          imageResId = R.drawable.male_doctor,
          capabilities = listOf("Priority Queue", "AI Briefings", "E-Prescriptions", "1-Tap Referral"),
>>>>>>> origin/main
          onClick = { onRoleSelected(UserRole.DOCTOR) }
        )

        Spacer(modifier = Modifier.height(14.dp))

        ModernRoleCard(
          title = "ASHA / Health Worker",
          rolePost = "Village Community Health",
<<<<<<< HEAD
          description = "Manage your village roster, log home visits, track overdue care, and send community alerts.",
          imageResId = R.drawable.asha_worker,
          capabilities = listOf("Village Roster", "Home Visit Log", "Overdue Tracker", "Community Alerts"),
=======
          description = "Review patients who shared a care case, record local visit details, and contact emergency services when needed. The app does not dispatch 108.",
          imageResId = R.drawable.asha_worker,
          capabilities = listOf("Shared Cases", "Visit Records", "Emergency Contacts", "108 Dialer"),
>>>>>>> origin/main
          onClick = { onRoleSelected(UserRole.ASHA_WORKER) }
        )

        Spacer(modifier = Modifier.height(14.dp))
      }

      if (BuildConfig.IS_ADMIN_APP) {
        ModernRoleCard(
          title = "Health Authority Admin",
          rolePost = "District SDO / Chief Medical Officer",
<<<<<<< HEAD
          description = "Review doctor and ASHA registrations, approve access, and publish district notices.",
          imageResId = R.drawable.app_logo,
          capabilities = listOf("Approvals", "Channel Notices", "District Alerts", "Oversight"),
=======
          description = "Official oversight portal to inspect incoming Doctor & ASHA registrations, verify credentials, and approve or reject applications.",
          imageResId = R.drawable.app_logo,
          capabilities = listOf("Incoming Approvals", "Credential Review", "Account Activation", "SDO Oversight"),
>>>>>>> origin/main
          onClick = { onRoleSelected(UserRole.ADMIN_AUTHORITY) }
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModernRoleCard(
  title: String,
  rolePost: String,
  description: String,
  imageResId: Int,
  capabilities: List<String>,
  onClick: () -> Unit
) {
  Card(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface
    ),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(18.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        // High-fidelity profession image badge
        Box(
          modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center
        ) {
          Image(
            painter = painterResource(id = imageResId),
            contentDescription = title,
            modifier = Modifier
              .size(50.dp)
              .clip(CircleShape)
          )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            fontFamily = ModernDisplayFontFamily,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = rolePost,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary
          )
        }

        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowForward,
          contentDescription = "Select",
          tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
          modifier = Modifier.size(18.dp)
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = description,
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        lineHeight = 17.sp
      )

      Spacer(modifier = Modifier.height(12.dp))

      // Capabilities pills
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        capabilities.forEach { cap ->
          Surface(
            shape = RoundedCornerShape(percent = 50),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(5.dp)
                  .clip(CircleShape)
                  .background(LocalHealthColors.current.success)
              )
              Spacer(modifier = Modifier.width(5.dp))
              Text(
                text = cap,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
              )
            }
          }
        }
      }
    }
  }
}
