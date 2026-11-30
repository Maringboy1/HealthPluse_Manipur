package com.example.hackathon.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.hackathon.ui.theme.ModernDisplayFontFamily

/**
 * Local, on-device acknowledgement shown after sign-in or registration.
 * It deliberately does not claim legal consent or DPDP compliance.
 */
@Composable
fun ConsentAcknowledgementDialog(onAcknowledge: () -> Unit) {
  AlertDialog(
    onDismissRequest = { /* Acknowledgement must be explicit. */ },
    title = {
      Text(
        "How HealthPulse handles your information",
        fontFamily = ModernDisplayFontFamily,
        fontWeight = FontWeight.Bold
      )
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Text(
          "HealthPulse keeps check-ins, notes and voice recordings on this phone first. " +
            "When the app has an internet connection and you are signed in, records you choose " +
            "to share may be sent to your assigned care team.",
          style = MaterialTheme.typography.bodyMedium
        )
        Text(
          "Voice notes are audio attachments. They are not answers to medical questions and " +
            "they are not reviewed by an AI unless you explicitly opt in to non-identifying " +
            "AI context elsewhere in the app.",
          style = MaterialTheme.typography.bodyMedium
        )
        Text(
          "You can use emergency calling and SMS even without internet. SMS and app alerts " +
            "are requests; the app cannot confirm that a network delivered them or that a " +
            "doctor is available.",
          style = MaterialTheme.typography.bodyMedium
        )
        Text(
          "Tapping “I understand” only records a local acknowledgement on this device. " +
            "It is not legal consent, nor proof of DPDP compliance.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    },
    confirmButton = {
      Button(onClick = onAcknowledge) {
        Text("I understand", fontFamily = ModernDisplayFontFamily, fontWeight = FontWeight.Bold)
      }
    }
  )
}
