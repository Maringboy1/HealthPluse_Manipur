package com.example.hackathon.ui.patient

import com.example.hackathon.ui.shared.ScreenBackButton

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.PhotoCamera
<<<<<<< HEAD
import androidx.compose.material.icons.filled.QrCode
=======
>>>>>>> origin/main
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hackathon.BuildConfig
import com.example.hackathon.R
import com.example.hackathon.data.auth.ConsentPreferences
import com.example.hackathon.data.model.FamilyMember
import com.example.hackathon.data.model.PatientProfile
import com.example.hackathon.ui.theme.LocalHealthColors
import com.example.hackathon.ui.theme.ModernDisplayFontFamily

@Composable
fun PatientProfileScreen(
  profile: PatientProfile,
  patientName: String,
  activeMember: FamilyMember,
  familyMembers: List<FamilyMember>,
  syncStatus: String,
  onPickPhoto: () -> Unit,
  onSaveProfile: suspend (PatientProfile) -> Result<Unit>,
  onAddMember: () -> Unit,
  onSelectMember: (FamilyMember) -> Unit,
  onSignOutMember: (FamilyMember) -> Unit,
<<<<<<< HEAD
  onOpenHealthCard: () -> Unit = {},
=======
>>>>>>> origin/main
  onLogout: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  var pendingSignOut by remember { mutableStateOf<FamilyMember?>(null) }
  val context = LocalContext.current
  var feedbackNotice by remember { mutableStateOf<String?>(null) }
  var aiContextOptIn by remember(context) {
    mutableStateOf(ConsentPreferences.hasAiPersonalizationOptIn(context))
  }

  fun openFeedbackDraft() {
    val appName = context.getString(R.string.app_name)
    val recipient = FEEDBACK_RECIPIENT.takeIf(String::isNotBlank)
    val draftIntent = Intent(Intent.ACTION_SENDTO).apply {
      // No recipient is invented: an unconfigured address leaves the "to" field blank.
      data = Uri.parse("mailto:${recipient.orEmpty()}")
      if (recipient != null) {
        putExtra(Intent.EXTRA_EMAIL, arrayOf(recipient))
      }
      putExtra(Intent.EXTRA_SUBJECT, "$appName feedback (patient)")
      putExtra(
        Intent.EXTRA_TEXT,
        buildFeedbackBody(
          appName = appName,
          role = "patient",
          version = BuildConfig.VERSION_NAME,
          hasRecipient = recipient != null
        )
      )
    }
    val opened = runCatching {
      context.startActivity(Intent.createChooser(draftIntent, "Send feedback"))
    }.isSuccess
    feedbackNotice = when {
      !opened -> "No email app is available to open the draft. Nothing was sent."
      recipient == null ->
        "Email draft opened. Nothing is sent until you send it. " +
          "No recipient is configured; add one in your email app."
      else -> "Email draft opened. Nothing is sent until you send it."
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 12.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .statusBarsPadding()
        .heightIn(min = 72.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      ScreenBackButton(onBack = onBack)
      Text(
        text = "Health Profile",
        fontFamily = ModernDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(horizontal = 2.dp)
      )
    }

    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          brush = Brush.linearGradient(
            colors = listOf(
              MaterialTheme.colorScheme.primaryContainer,
              MaterialTheme.colorScheme.secondaryContainer
            )
          ),
          shape = RoundedCornerShape(26.dp)
        )
        .padding(18.dp)
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(72.dp)
              .clickable { onPickPhoto() },
            contentAlignment = Alignment.Center
          ) {
            PatientAvatarView(
              photoUri = profile.photoUri,
              name = profile.name.ifBlank { patientName },
              gender = profile.gender,
              size = 72.dp
            )
            Surface(
              modifier = Modifier.align(Alignment.BottomEnd),
              shape = CircleShape,
              color = MaterialTheme.colorScheme.surface
            ) {
              Icon(
                imageVector = Icons.Default.PhotoCamera,
                contentDescription = "Change profile photo",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(5.dp).size(14.dp)
              )
            }
          }
          Spacer(modifier = Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = profile.name.ifBlank { patientName },
              fontFamily = ModernDisplayFontFamily,
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = listOfNotNull(
                profile.age.takeIf { it > 0 }?.let { "${it}y" },
                profile.gender.takeIf(String::isNotBlank),
                activeMember.relationship.takeIf(String::isNotBlank)
              ).joinToString(" • ").ifBlank { "Patient account" },
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.86f),
              maxLines = 2,
              overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
              shape = RoundedCornerShape(percent = 50),
              color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.14f)
            ) {
              Text(
                text = "PRIMARY PROFILE",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
              )
            }
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          ProfileHeroChip(
            label = "BLOOD",
            value = profile.bloodGroup.ifBlank { "Not added" },
            modifier = Modifier.weight(1f)
          )
          ProfileHeroChip(
            label = "VILLAGE",
            value = profile.village.ifBlank { "Not added" },
            modifier = Modifier.weight(1.25f)
          )
          ProfileHeroChip(
            label = "ALLERGIES",
            value = profile.allergies.ifBlank { "None recorded" },
            modifier = Modifier.weight(1.35f)
          )
        }
      }
    }

    PatientProfileDetailsCard(
      profile = profile,
      onSave = onSaveProfile,
      borderless = true
    )

<<<<<<< HEAD
    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier.padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
        ) {
          Icon(
            imageVector = Icons.Default.QrCode,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(10.dp).size(21.dp)
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Emergency health card",
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "Offline QR with blood group, allergies, medicines and emergency contact.",
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
          )
        }
        TextButton(onClick = onOpenHealthCard) {
          Text("Open", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
        }
      }
    }

=======
>>>>>>> origin/main
    ProfileInfoCard(
      icon = Icons.Default.CreditCard,
      iconTint = MaterialTheme.colorScheme.primary,
      title = "CMHT / PMJAY health card",
      description = profile.insurance.ifBlank { "Health ID not linked" },
      badge = if (profile.insurance.isBlank()) "NOT LINKED" else "ON FILE",
      badgeColor = if (profile.insurance.isBlank()) {
        MaterialTheme.colorScheme.onSurfaceVariant
      } else {
        MaterialTheme.colorScheme.primary
      },
      tint = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
    )

    ProfileInfoCard(
      icon = Icons.Default.Sync,
      iconTint = MaterialTheme.colorScheme.primary,
      title = "Health data sync",
      description = syncStatus,
      tint = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
    )

    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier.padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
          ) {
            Icon(
              imageVector = Icons.Default.Email,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(10.dp).size(21.dp)
            )
          }
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Send feedback",
              fontWeight = FontWeight.Bold,
              fontSize = 13.5.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "Opens an email draft with app name, role and version only. " +
                "No name, phone, village, health card, health data or attachments are included.",
              fontSize = 11.5.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 3,
              overflow = TextOverflow.Ellipsis
            )
          }
          TextButton(onClick = { feedbackNotice = null; openFeedbackDraft() }) {
            Text("Open draft", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
          }
        }
        feedbackNotice?.let { notice ->
          Text(
            text = notice,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }

    Surface(
      shape = RoundedCornerShape(20.dp),
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier.padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "AI context",
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "Off by default. On lets MediBot use only blood group, broad conditions, and " +
              "allergies stored on this phone. It never adds your name, phone, village, health card, or IDs. " +
              "Answers are informational, not a clinician's diagnosis.",
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
          checked = aiContextOptIn,
          onCheckedChange = { enabled ->
            aiContextOptIn = enabled
            ConsentPreferences.setAiPersonalizationOptIn(context, enabled)
          }
        )
      }
    }

    Surface(
      shape = RoundedCornerShape(22.dp),
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            text = "Accounts on this device",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
          )
          TextButton(onClick = onAddMember) {
<<<<<<< HEAD
            coil.compose.AsyncImage(
              model = "file:///android_asset/add_medicine.png",
              contentDescription = null,
              contentScale = androidx.compose.ui.layout.ContentScale.Fit,
              modifier = Modifier.size(16.dp)
            )
=======
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
>>>>>>> origin/main
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              "Add member",
              fontSize = 11.5.sp,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis
            )
          }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          familyMembers.forEach { member ->
            val isSelected = member.id == activeMember.id
            val isSelf = member.relationship == "Self" || member.id == profile.uid
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
              } else {
                MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
              },
              border = if (isSelected) {
                BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
              } else {
                null
              },
              modifier = Modifier.fillMaxWidth()
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(11.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(
                  modifier = Modifier.weight(1f).clickable { onSelectMember(member) },
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  PatientAvatarView(photoUri = null, name = member.name, gender = member.gender, size = 36.dp)
                  Spacer(modifier = Modifier.width(10.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Text(
                      text = member.name.ifBlank { "Unnamed member" },
                      fontWeight = FontWeight.Bold,
                      fontSize = 13.sp,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                    Text(
                      text = "${member.relationship} • ${member.age.takeIf { it > 0 }?.let { "${it}y" } ?: "Age not recorded"}",
                      fontSize = 11.sp,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis
                    )
                  }
                  if (isSelected) {
                    Surface(shape = RoundedCornerShape(percent = 50), color = MaterialTheme.colorScheme.primary) {
                      Text(
                        text = "ACTIVE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                      )
                    }
                  }
                }
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(onClick = { if (isSelf) onLogout() else pendingSignOut = member }) {
                  Text(
                    "Sign out",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = LocalHealthColors.current.danger
                  )
                }
              }
            }
          }
        }

        Text(
          text = "Signing out one member removes only that member from this device. Other members stay available.",
          fontSize = 11.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    Spacer(modifier = Modifier.height(20.dp))
  }

  pendingSignOut?.let { member ->
    AlertDialog(
      onDismissRequest = { pendingSignOut = null },
      title = { Text("Sign out ${member.name}?") },
      text = {
        Text(
          "This removes ${member.name}'s local profile and health records from this device. Other household members stay signed in."
        )
      },
      confirmButton = {
        Button(
          onClick = {
            onSignOutMember(member)
            pendingSignOut = null
          },
          colors = ButtonDefaults.buttonColors(
            containerColor = LocalHealthColors.current.danger,
            contentColor = LocalHealthColors.current.onDanger
          )
        ) {
          Text("Sign out member")
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingSignOut = null }) { Text("Cancel") }
      }
    )
  }
}

@Composable
private fun ProfileHeroChip(
  label: String,
  value: String,
  modifier: Modifier = Modifier
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f),
    modifier = modifier
  ) {
    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
        maxLines = 1
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun ProfileInfoCard(
  icon: ImageVector,
  iconTint: Color,
  title: String,
  description: String,
  badge: String? = null,
  badgeColor: Color? = null,
  tint: Color
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = tint,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
    modifier = Modifier.fillMaxWidth()
  ) {
    Row(
      modifier = Modifier.padding(15.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Surface(shape = RoundedCornerShape(14.dp), color = iconTint.copy(alpha = 0.16f)) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = iconTint,
          modifier = Modifier.padding(10.dp).size(21.dp)
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          fontWeight = FontWeight.Bold,
          fontSize = 13.5.sp,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
          text = description,
          fontSize = 11.5.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 3,
          overflow = TextOverflow.Ellipsis
        )
      }
      if (badge != null) {
        val accent = badgeColor ?: MaterialTheme.colorScheme.primary
        Spacer(modifier = Modifier.width(8.dp))
        Surface(shape = RoundedCornerShape(percent = 50), color = accent.copy(alpha = 0.16f)) {
          Text(
            text = badge,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = accent,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }
    }
  }
}

/** Deliberately empty: this prototype does not invent a support address. */
private const val FEEDBACK_RECIPIENT = ""

/** Draft text carries only safe app metadata; the user supplies the actual feedback. */
private fun buildFeedbackBody(
  appName: String,
  role: String,
  version: String,
  hasRecipient: Boolean
): String = buildString {
  appendLine("App: $appName")
  appendLine("Role: $role")
  appendLine("App version: $version")
  appendLine()
  appendLine("What happened:")
  appendLine("What you expected:")
  if (!hasRecipient) {
    appendLine("No recipient is configured in the app; add one in your email app if you want to send this.")
  }
  appendLine("Nothing is sent until you send this email.")
}
