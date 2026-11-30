package com.example.hackathon.ui.asha
import com.example.hackathon.ui.theme.LocalHealthColors

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

import com.example.hackathon.ui.theme.HackathonAppTheme

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.text.DateFormat
import java.util.Date
import java.util.Locale

class AshaSosAlertActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    WindowCompat.setDecorFitsSystemWindows(window, true)
    val alertId = intent.getStringExtra(EXTRA_ALERT_ID).orEmpty()
    setContent {
      HackathonAppTheme {
        AshaSosAlertScreen(alertId = alertId, onClose = { finish() })
      }
    }
  }

  companion object {
    const val EXTRA_ALERT_ID = "com.example.hackathon.extra.ASHA_SOS_ALERT_ID"
  }
}

private data class AshaSosAlertDetails(
  val patientName: String,
  val patientPhone: String,
  val district: String,
  val village: String,
  val bloodGroup: String,
  val allergies: String,
  val mapsUrl: String,
  val createdAtMillis: Long?
)

private sealed interface AshaSosAlertLoadState {
  data object Loading : AshaSosAlertLoadState
  data class Loaded(val details: AshaSosAlertDetails) : AshaSosAlertLoadState
  data class Failed(val message: String) : AshaSosAlertLoadState
}

@Composable
private fun AshaSosAlertScreen(alertId: String, onClose: () -> Unit) {
  val context = LocalContext.current
  var loadState by remember(alertId) {
    mutableStateOf<AshaSosAlertLoadState>(AshaSosAlertLoadState.Loading)
  }

  LaunchedEffect(alertId) {
    val signedInUid = FirebaseAuth.getInstance().currentUser?.uid
    when {
      !ALERT_ID_PATTERN.matches(alertId) -> {
        loadState = AshaSosAlertLoadState.Failed("This notification does not contain a valid alert reference.")
      }
      signedInUid.isNullOrBlank() -> {
        loadState = AshaSosAlertLoadState.Failed("Sign in with the assigned ASHA account to view this alert.")
      }
      else -> {
        FirebaseFirestore.getInstance()
          .collection("asha_workers")
          .document(signedInUid)
          .collection("sos_alerts")
          .document(alertId)
          .get()
          .addOnSuccessListener { document ->
            if (!document.exists()) {
              loadState = AshaSosAlertLoadState.Failed(
                "This alert is unavailable or your account is not authorized to view it."
              )
              return@addOnSuccessListener
            }
            val mapUrl = document.getString("mapsUrl").orEmpty().let(::validatedMapsUrl)
            val createdAt = document.getTimestamp("createdAt")?.toDate()?.time
            loadState = AshaSosAlertLoadState.Loaded(
              AshaSosAlertDetails(
                patientName = document.getString("patientName").orEmpty(),
                patientPhone = document.getString("patientPhone").orEmpty(),
                district = document.getString("district").orEmpty(),
                village = document.getString("village").orEmpty(),
                bloodGroup = document.getString("bloodGroup").orEmpty(),
                allergies = document.getString("allergies").orEmpty(),
                mapsUrl = mapUrl,
                createdAtMillis = createdAt
              )
            )
          }
          .addOnFailureListener {
            loadState = AshaSosAlertLoadState.Failed(
              "Could not load this alert. Check your connection and try opening the notification again."
            )
          }
      }
    }
  }

  Surface(
    modifier = Modifier.fillMaxSize(),
    color = MaterialTheme.colorScheme.background
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 20.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.errorContainer),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Filled.Emergency,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(25.dp)
          )
        }
        Column(modifier = Modifier.padding(start = 12.dp)) {
          Text(
            text = "Village SOS",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = "Patient emergency details",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      when (val state = loadState) {
        AshaSosAlertLoadState.Loading -> {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
              Text("Loading secure alert details…", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }
        is AshaSosAlertLoadState.Failed -> {
          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
          ) {
            Column(
              modifier = Modifier.padding(22.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              Text(state.message, style = MaterialTheme.typography.bodyLarge)
              OutlinedButton(onClick = onClose) { Text("Close alert") }
            }
          }
        }
        is AshaSosAlertLoadState.Loaded -> {
          val details = state.details
          val place = listOf(details.village, details.district)
            .filter(String::isNotBlank)
            .joinToString(", ")
            .ifBlank { "Location not recorded" }

          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
          ) {
            Column(
              modifier = Modifier.padding(20.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Filled.Warning,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.error
                )
                Text(
                  text = "HELP REQUESTED",
                  modifier = Modifier.padding(start = 8.dp),
                  color = MaterialTheme.colorScheme.error,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  letterSpacing = 0.8.sp
                )
              }
              Text(
                text = details.patientName.ifBlank { "Patient name not recorded" },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onErrorContainer
              )
              Text(place, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onErrorContainer)
              Text(
                text = details.createdAtMillis?.let(::formatAlertTime) ?: "Time unavailable",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer
              )
            }
          }

          Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
              if (details.patientPhone.isNotBlank()) {
                AlertDetailRow(label = "Patient phone", value = details.patientPhone)
              }
              if (details.bloodGroup.isNotBlank()) {
                AlertDetailRow(label = "Blood group", value = details.bloodGroup)
              }
              if (details.allergies.isNotBlank()) {
                AlertDetailRow(label = "Allergies", value = details.allergies)
              }
              AlertDetailRow(label = "Village", value = details.village.ifBlank { "Not recorded" })
              AlertDetailRow(label = "District", value = details.district.ifBlank { "Not recorded" })
            }
          }

          Button(
            onClick = {
              context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:108")))
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = LocalHealthColors.current.danger)
          ) {
            Icon(Icons.Filled.Call, contentDescription = null)
            Text("Call 108", modifier = Modifier.padding(start = 8.dp), fontWeight = FontWeight.SemiBold)
          }

          if (details.patientPhone.isNotBlank()) {
            OutlinedButton(
              onClick = {
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", details.patientPhone, null)))
              },
              modifier = Modifier.fillMaxWidth().height(52.dp),
              shape = RoundedCornerShape(16.dp)
            ) {
              Icon(Icons.Filled.Call, contentDescription = null)
              Text("Call patient", modifier = Modifier.padding(start = 8.dp))
            }
          }

          if (details.mapsUrl.isNotBlank()) {
            OutlinedButton(
              onClick = {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(details.mapsUrl)))
              },
              modifier = Modifier.fillMaxWidth().height(52.dp),
              shape = RoundedCornerShape(16.dp)
            ) {
              Icon(Icons.Filled.LocationOn, contentDescription = null)
              Text("Open location", modifier = Modifier.padding(start = 8.dp))
            }
          }

          Spacer(Modifier.height(4.dp))
          Text(
            text = "Notification delivery and GPS accuracy depend on the device and network. Contact the patient and confirm their location.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    }
  }
}

@Composable
private fun AlertDetailRow(label: String, value: String) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.Top
  ) {
    Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.9f))
    Text(
      text = value,
      color = MaterialTheme.colorScheme.onSurface,
      fontWeight = FontWeight.Medium,
      modifier = Modifier.weight(1.1f)
    )
  }
}

private fun validatedMapsUrl(value: String): String {
  val uri = Uri.parse(value)
  return value.takeIf { uri.scheme == "https" && uri.host == "maps.google.com" }.orEmpty()
}

private fun formatAlertTime(timestampMillis: Long): String =
  DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, Locale.getDefault())
    .format(Date(timestampMillis))

private val ALERT_ID_PATTERN = Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}")
