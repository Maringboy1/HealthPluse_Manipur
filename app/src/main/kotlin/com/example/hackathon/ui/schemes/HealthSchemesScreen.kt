package com.example.hackathon.ui.schemes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import com.example.hackathon.ui.shared.ModernScreenHeader
import com.example.hackathon.ui.shared.SpeakerGifButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.hackathon.R
import com.example.hackathon.data.localization.LocaleManager
import com.example.hackathon.data.schemes.HealthScheme
import com.example.hackathon.data.schemes.HealthSchemeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private sealed interface SchemeListState {
  data object Loading : SchemeListState
  data object Empty : SchemeListState
  data class Ready(val schemes: List<HealthScheme>) : SchemeListState
  data class Error(val message: String) : SchemeListState
}

internal fun HealthScheme.spokenSummary(): String =
  "$name. $summary $coverage End date status: $endDateLabel. Source: $sourceName. Last verified $lastVerifiedAt."

internal fun HealthScheme.spokenDetail(): String =
  "${spokenSummary()} Eligibility: ${eligibilityCriteria.joinToString(" ")} " +
    "Required documents: ${requiredDocuments.joinToString(" ")} " +
    "How to apply: ${howToApplySteps.joinToString(" ")} " +
    "This is general guidance, not a confirmation of eligibility or payment. Confirm current rules with official sources."

internal fun healthSchemesSpokenList(schemes: List<HealthScheme>): String =
  if (schemes.isEmpty()) {
    "No health schemes are available in this app right now."
  } else {
    "Government health schemes. " + schemes.joinToString(" ") { "${it.shortName}. ${it.spokenSummary()}" } +
      "Open a scheme for eligibility, documents and application steps."
  }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthSchemesScreen(
  onBackClick: () -> Unit,
  onSchemeClick: (String) -> Unit = {},
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  var state by remember { mutableStateOf<SchemeListState>(SchemeListState.Loading) }
  var reloadKey by remember { mutableIntStateOf(0) }

  LaunchedEffect(reloadKey) {
    state = withContext(Dispatchers.IO) {
      when (val result = HealthSchemeRepository.load(context)) {
        is HealthSchemeRepository.LoadResult.Success -> {
          if (result.catalog.schemes.isEmpty()) {
            SchemeListState.Empty
          } else {
            SchemeListState.Ready(result.catalog.schemes)
          }
        }
        is HealthSchemeRepository.LoadResult.Failure -> SchemeListState.Error(result.message)
      }
    }
  }

  val spokenText = when (val current = state) {
    SchemeListState.Loading -> "Loading government health schemes."
    SchemeListState.Empty -> "No health schemes are available in this app right now."
    is SchemeListState.Ready -> healthSchemesSpokenList(current.schemes)
    is SchemeListState.Error -> "Health schemes could not be loaded. ${current.message}"
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      ModernScreenHeader(
        title = "Government Health Schemes",
        subtitle = "Coverage, eligibility and application steps",
        onBack = onBackClick,
        actions = {
          SpeakerGifButton(
            onClick = {
              LocaleManager.speakAloud(context, spokenText, R.raw.welcome_en)
            },
            contentDescription = "Listen"
          )
        }
      )
    }
  ) { innerPadding ->
    when (val current = state) {
      SchemeListState.Loading -> Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "Loading health schemes...",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      is SchemeListState.Error -> Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
        contentAlignment = Alignment.Center
      ) {
        Column(
          modifier = Modifier.padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Text(
            text = current.message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
          )
          Button(onClick = { reloadKey += 1 }) {
            Text("Retry")
          }
        }
      }

      SchemeListState.Empty -> Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "No health schemes are available in this app right now.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(24.dp)
        )
      }

      is SchemeListState.Ready -> {
        val sources = current.schemes.map { it.sourceName }.distinct().joinToString(", ")
        val verifiedDates = current.schemes.map { it.lastVerifiedAt }.distinct().joinToString(", ")
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Text(
            text = "Curated guidance from the app's scheme notes",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "Source: $sources. Last verified: $verifiedDates. Confirm current rules with official sources.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )

          current.schemes.forEach { scheme ->
            Card(
              onClick = { onSchemeClick(scheme.id) },
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(12.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Text(
                  text = scheme.shortName,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                  text = scheme.name,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                  text = scheme.summary,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = scheme.coverage,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                Text(
                  text = "Status: ${scheme.endDateLabel}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                  text = "Source: ${scheme.sourceName}. Last verified ${scheme.lastVerifiedAt}.",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }
      }
    }
  }
}
