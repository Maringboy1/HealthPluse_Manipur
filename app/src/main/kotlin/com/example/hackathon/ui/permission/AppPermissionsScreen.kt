package com.example.hackathon.ui.permission

import com.example.hackathon.ui.shared.ScreenBackButton

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.example.hackathon.ui.shared.SpeakerGifButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hackathon.R
import com.example.hackathon.data.localization.LocaleManager
import com.example.hackathon.data.permission.PermissionManager

private data class PermissionItem(
  val id: String,
  val title: String,
  val purpose: String,
  val isGranted: Boolean,
  val onRequest: () -> Unit
)

@Composable
fun AppPermissionsScreen(
  onPermissionsCompleted: () -> Unit,
  onBackClick: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val scrollState = rememberScrollState()

  var hasCamera by remember { mutableStateOf(PermissionManager.hasCameraPermission(context)) }
  var hasLocation by remember { mutableStateOf(PermissionManager.hasLocationPermission(context)) }
  var hasAudio by remember { mutableStateOf(PermissionManager.hasAudioPermission(context)) }
  var hasNotifications by remember { mutableStateOf(PermissionManager.hasNotificationPermission(context)) }

  fun refreshPermissionStates() {
    hasCamera = PermissionManager.hasCameraPermission(context)
    hasLocation = PermissionManager.hasLocationPermission(context)
    hasAudio = PermissionManager.hasAudioPermission(context)
    hasNotifications = PermissionManager.hasNotificationPermission(context)
  }

  val cameraPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { refreshPermissionStates() }
  val locationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestMultiplePermissions()
  ) { refreshPermissionStates() }
  val audioPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { refreshPermissionStates() }
  val notificationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { refreshPermissionStates() }

  val permissionItems = listOf(
    PermissionItem(
      id = "location",
      title = "Location",
      purpose = "Find nearby care and share your location when you choose.",
      isGranted = hasLocation,
      onRequest = {
        locationPermissionLauncher.launch(
          arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        )
      }
    ),
    PermissionItem(
      id = "camera",
      title = "Camera",
      purpose = "Take a profile photo. Gallery works without camera access.",
      isGranted = hasCamera,
      onRequest = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) }
    ),
    PermissionItem(
      id = "notifications",
      title = "Notifications",
      purpose = "Receive medicine reminders and urgent village SOS notifications.",
      isGranted = hasNotifications,
      onRequest = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
      }
    ),
    PermissionItem(
      id = "microphone",
      title = "Microphone",
      purpose = "Use voice assistance or record a note when you start it.",
      isGranted = hasAudio,
      onRequest = { audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }
    )
  )

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    bottomBar = {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 560.dp)
            .padding(horizontal = 20.dp, vertical = 12.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Text(
            text = "These permissions are optional. You can change them later in Android Settings.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 10.dp)
          )
          Button(
            onClick = onPermissionsCompleted,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
          ) {
            Text(
              text = "Continue to portal selection",
              style = MaterialTheme.typography.labelLarge
            )
          }
        }
      }
    }
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 560.dp)
          .verticalScroll(scrollState)
          .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.Start
      ) {
        ScreenBackButton(onBack = onBackClick)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.Security,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Choose what to allow",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = "Optional access for app features",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
          SpeakerGifButton(
            onClick = {
              LocaleManager.speakAloud(
                context,
                "Location, camera, notifications, and microphone access are optional. Android asks only after you tap Allow. You can continue without them.",
                R.raw.welcome_en
              )
            },
            contentDescription = "Listen to permission information"
          )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
          Column {
            permissionItems.forEachIndexed { index, item ->
              PermissionRow(item = item)
              if (index < permissionItems.lastIndex) {
                HorizontalDivider(
                  modifier = Modifier.padding(start = 64.dp),
                  color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = "Android will show its own permission prompt only after you tap Allow.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(horizontal = 4.dp)
        )
      }
    }
  }
}

@Composable
private fun PermissionRow(item: PermissionItem) {
  val iconTint by animateColorAsState(
    targetValue = if (item.isGranted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
    animationSpec = tween(durationMillis = 220),
    label = "${item.id}_icon_tint"
  )
  val iconBackground by animateColorAsState(
    targetValue = if (item.isGranted) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer,
    animationSpec = tween(durationMillis = 220),
    label = "${item.id}_icon_background"
  )

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(
      modifier = Modifier
        .size(40.dp)
        .clip(CircleShape)
        .background(iconBackground),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = when (item.id) {
          "location" -> Icons.Default.LocationOn
          "camera" -> Icons.Default.PhotoCamera
          "notifications" -> Icons.Default.Notifications
          else -> Icons.Default.Mic
        },
        contentDescription = null,
        tint = iconTint,
        modifier = Modifier.size(20.dp)
      )
    }

    Spacer(modifier = Modifier.width(10.dp))

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = item.title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface
      )
      Text(
        text = item.purpose,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        lineHeight = 16.sp
      )
    }

    Spacer(modifier = Modifier.width(8.dp))

    if (item.isGranted) {
      Surface(
        color = MaterialTheme.colorScheme.tertiaryContainer,
        shape = RoundedCornerShape(8.dp)
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.size(14.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "Allowed",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.tertiary
          )
        }
      }
    } else {
      OutlinedButton(
        onClick = item.onRequest,
        modifier = Modifier.height(48.dp),
        shape = RoundedCornerShape(12.dp),
        contentPadding = PaddingValues(horizontal = 12.dp)
      ) {
        Text("Allow", style = MaterialTheme.typography.labelMedium)
      }
    }
  }
}
