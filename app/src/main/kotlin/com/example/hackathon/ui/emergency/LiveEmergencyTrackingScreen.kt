package com.example.hackathon.ui.emergency

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
<<<<<<< HEAD
import androidx.compose.foundation.layout.imePadding
=======
>>>>>>> origin/main
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hackathon.data.emergency.LiveLocationManager
import com.example.hackathon.ui.shared.ModernScreenHeader
import com.example.hackathon.ui.theme.LocalHealthColors

@Composable
fun LiveEmergencyTrackingScreen(
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val locationState by LiveLocationManager.liveLocation.collectAsState()
  var selectedTab by remember { mutableIntStateOf(0) } // 0: Patient View (Live Sharing), 1: Responder View (ASHA/108)

  LaunchedEffect(Unit) {
    LiveLocationManager.requestExactLocation(context)
  }

  var manualAddress by remember { mutableStateOf(locationState.manualAddressFallback) }
  var optInConsent by remember { mutableStateOf(LiveLocationManager.isOptedIn) }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      ModernScreenHeader(
        title = "Live Emergency Tracking",
        onBack = onBackClick
      )
    }
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      TabRow(
        selectedTabIndex = selectedTab,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = LocalHealthColors.current.danger
      ) {
        Tab(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          text = { Text("Patient Live GPS", fontWeight = FontWeight.SemiBold, fontSize = 13.sp) }
        )
        Tab(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          text = { Text("Responder Preview", fontWeight = FontWeight.SemiBold, fontSize = 13.sp) }
        )
      }

      when (selectedTab) {
        // TAB 0: PATIENT TRACKING & CONSENT
        0 -> {
          Column(
            modifier = Modifier
              .fillMaxSize()
              .verticalScroll(rememberScrollState())
<<<<<<< HEAD
              .imePadding()
=======
>>>>>>> origin/main
              .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            // Status Card
            Card(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(
                containerColor = if (locationState.isTrackingActive) LocalHealthColors.current.dangerContainer else if (locationState.isRealGpsFix) LocalHealthColors.current.successContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceVariant
              ),
              border = BorderStroke(1.dp, if (locationState.isTrackingActive) LocalHealthColors.current.danger else if (locationState.isRealGpsFix) LocalHealthColors.current.success.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant)
            ) {
              Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Icon(
                  if (locationState.isTrackingActive) Icons.Default.Navigation else Icons.Default.LocationOn,
                  contentDescription = null,
                  tint = if (locationState.isTrackingActive) LocalHealthColors.current.danger else if (locationState.isRealGpsFix) LocalHealthColors.current.success else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.size(48.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                  text = if (locationState.isTrackingActive) "GPS TRACKING ACTIVE ON THIS DEVICE" else if (locationState.isRealGpsFix) "GPS FIX ACQUIRED ON THIS DEVICE" else "Live Tracking Off",
                  fontWeight = FontWeight.Bold,
                  fontSize = 15.sp,
                  color = if (locationState.isTrackingActive) LocalHealthColors.current.danger else if (locationState.isRealGpsFix) LocalHealthColors.current.success else MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                  text = if (locationState.isRealGpsFix) {
                    "${locationState.resolvedAddress} • Lat: ${String.format(java.util.Locale.US, "%.5f", locationState.latitude)}, Lng: ${String.format(java.util.Locale.US, "%.5f", locationState.longitude)} (±${locationState.accuracyMeters.toInt()}m via ${locationState.provider.uppercase()})"
                  } else {
                    "Location fix is not available."
                  },
                  fontSize = 12.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                  onClick = { LiveLocationManager.requestExactLocation(context) },
                  shape = RoundedCornerShape(8.dp),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                  contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.NearMe, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Refresh Exact GPS Fix", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Opt-in Consent Switch (Task 8 requirement: Off by default, voice + icons + text consent)
            Card(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text("Opt-in Live Location Consent", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                  Text("Live tracking stays on this device. SOS is separate and may send your location by SMS or to assigned ASHA workers; delivery is not confirmed.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                  checked = optInConsent,
                  onCheckedChange = {
                    optInConsent = it
                    LiveLocationManager.isOptedIn = it
                    if (!it && locationState.isTrackingActive) {
                      LiveLocationManager.stopTracking(context)
                    }
                  },
                  colors = SwitchDefaults.colors(checkedThumbColor = LocalHealthColors.current.danger)
                )
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons
            if (locationState.isTrackingActive) {
              Button(
                onClick = { LiveLocationManager.stopTracking(context) },
                colors = ButtonDefaults.buttonColors(containerColor = LocalHealthColors.current.danger),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(52.dp),
                shape = RoundedCornerShape(14.dp)
              ) {
                Icon(Icons.Default.Stop, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Stop GPS Tracking", fontWeight = FontWeight.Bold, fontSize = 15.sp)
              }
            } else {
              Button(
                onClick = {
                  LiveLocationManager.isOptedIn = true
                  optInConsent = true
                  LiveLocationManager.startTracking(context)
                },
                colors = ButtonDefaults.buttonColors(containerColor = LocalHealthColors.current.danger),
                modifier = Modifier
                  .fillMaxWidth()
                  .height(52.dp),
                shape = RoundedCornerShape(14.dp)
              ) {
                Icon(Icons.Default.NearMe, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Start GPS Tracking", fontWeight = FontWeight.Bold, fontSize = 15.sp)
              }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Manual Address Fallback for Denied GPS
            Card(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Text("Manual Village Address (GPS Fallback)", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                Text("Saved locally as a location note; it is not sent to emergency responders.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                  value = manualAddress,
                  onValueChange = {
                    manualAddress = it
                    LiveLocationManager.setManualAddress(it)
                  },
                  placeholder = { Text("Village, ward, district") },
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(8.dp)
                )
              }
            }
          }
        }

        // TAB 1: RESPONDER PREVIEW
        1 -> {
          Column(
            modifier = Modifier
              .fillMaxSize()
              .verticalScroll(rememberScrollState())
              .padding(20.dp)
          ) {
            Card(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text("Emergency Location Preview", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                  Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(6.dp)) {
                    Text(
                      text = "NO RESPONDER CONNECTED",
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      fontWeight = FontWeight.Bold,
                      fontSize = 10.sp,
                      modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                  }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                  Surface(
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                  ) {
                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                      Text("Ambulance distance", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                      Text("Unavailable", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                  }

                  Surface(
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                  ) {
                    Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                      Text("Arrival estimate", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                      Text("Unavailable", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = LocalHealthColors.current.warning)
                    }
                  }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text("Patient details are not connected to this responder view.", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text(
                  "This screen does not dispatch an ambulance. SOS can separately send your location by SMS or to assigned ASHA workers; delivery is not confirmed.",
                  fontSize = 12.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedButton(
                  enabled = locationState.isRealGpsFix,
                  onClick = {
                    val mapUri = Uri.parse("geo:${locationState.latitude},${locationState.longitude}?q=${locationState.latitude},${locationState.longitude}(Emergency Patient)")
                    val mapIntent = Intent(Intent.ACTION_VIEW, mapUri)
                    context.startActivity(mapIntent)
                  },
                  modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                  shape = RoundedCornerShape(10.dp),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                  Icon(Icons.Default.Map, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Open Live Location in Maps", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                  "Responder contact and arrival status will be available when dispatch is integrated.",
                  fontSize = 12.sp,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  textAlign = TextAlign.Center,
                  modifier = Modifier.fillMaxWidth()
                )
              }
            }
          }
        }
      }
    }
  }
}
