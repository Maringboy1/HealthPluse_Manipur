package com.example.hackathon.ui.schemes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import com.example.hackathon.ui.shared.ScreenBackButton
import com.example.hackathon.ui.shared.SpeakerGifButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.example.hackathon.R
import com.example.hackathon.data.localization.LocaleManager
import com.example.hackathon.data.schemes.HealthScheme
import com.example.hackathon.data.schemes.HealthSchemeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private sealed interface SchemeDetailState {
  data object Loading : SchemeDetailState
  data object NotFound : SchemeDetailState
  data class Ready(val scheme: HealthScheme) : SchemeDetailState
  data class Error(val message: String) : SchemeDetailState
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthSchemeDetailScreen(
  schemeId: String,
  onBackClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val uriHandler = LocalUriHandler.current
  var state by remember { mutableStateOf<SchemeDetailState>(SchemeDetailState.Loading) }
  var reloadKey by remember { mutableIntStateOf(0) }
  var linkError by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(schemeId, reloadKey) {
    linkError = null
    state = withContext(Dispatchers.IO) {
      when (val result = HealthSchemeRepository.load(context)) {
        is HealthSchemeRepository.LoadResult.Success -> {
          val scheme = HealthSchemeRepository.findById(result.catalog, schemeId)
          if (scheme == null) SchemeDetailState.NotFound else SchemeDetailState.Ready(scheme)
        }
        is HealthSchemeRepository.LoadResult.Failure -> SchemeDetailState.Error(result.message)
      }
    }
  }

  val currentScheme = (state as? SchemeDetailState.Ready)?.scheme
  val spokenText = when (val current = state) {
    SchemeDetailState.Loading -> "Loading health scheme details."
    SchemeDetailState.NotFound -> "This health scheme is not available in the app."
    is SchemeDetailState.Error -> "Health scheme details could not be loaded. ${current.message}"
    is SchemeDetailState.Ready -> current.scheme.spokenDetail()
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = currentScheme?.shortName ?: "Scheme details",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurface
            )
            currentScheme?.let {
              Text(
                text = it.name,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        },
        navigationIcon = {
          ScreenBackButton(onBack = onBackClick)
        },
        actions = {
          SpeakerGifButton(
            onClick = {
              LocaleManager.speakAloud(context, spokenText, R.raw.welcome_en)
            },
            contentDescription = "Listen"
          )
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
      )
    }
  ) { innerPadding ->
    when (val current = state) {
      SchemeDetailState.Loading -> Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
        contentAlignment = Alignment.Center
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = "Loading scheme details...",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      SchemeDetailState.NotFound -> Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = "This health scheme is not available in the app.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(24.dp)
        )
      }

      is SchemeDetailState.Error -> Box(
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

      is SchemeDetailState.Ready -> SchemeDetailContent(
        scheme = current.scheme,
        linkError = linkError,
        onOpenUrl = { url ->
          runCatching { uriHandler.openUri(url) }
            .onFailure { linkError = "This link could not be opened on your device." }
        },
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
      )
    }
  }
}

@Composable
private fun SchemeDetailContent(
  scheme: HealthScheme,
  linkError: String?,
  onOpenUrl: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val status = if (scheme.endDate.isNullOrBlank()) {
    scheme.endDateLabel
  } else {
    "${scheme.endDateLabel} (${scheme.endDate})"
  }

  Column(
    modifier = modifier
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(20.dp)
  ) {
    Text(
      text = scheme.summary,
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurface
    )

    SchemeSection("Benefit and coverage") {
      Text(
        text = scheme.coverage,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }

    SchemeSection("Who may be eligible") {
      scheme.eligibilityCriteria.forEach { item ->
        Text(
          text = "- $item",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    SchemeSection("Required documents") {
      scheme.requiredDocuments.forEach { item ->
        Text(
          text = "- $item",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    SchemeSection("How to apply") {
      scheme.howToApplySteps.forEachIndexed { index, step ->
        Text(
          text = "${index + 1}. $step",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    SchemeSection("End date or status") {
      Text(
        text = status,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }

    SchemeSection("Official website") {
      val url = scheme.officialWebsiteUrl
      if (url == null) {
        Text(
          text = "No verified official website link is available in this app. Ask your ASHA worker or the hospital help desk for the official application route.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      } else {
        Text(
          text = url,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(onClick = { onOpenUrl(url) }) {
          Text("Open official website")
        }
      }
    }

    SchemeSection("Helpline") {
      val helpline = scheme.helpline
      Text(
        text = helpline?.let { "Helpline: $it" }
          ?: "No scheme helpline is listed in this app. Ask at an empanelled hospital help desk or your ASHA worker.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }

    SchemeSection("Source and freshness") {
      Text(
        text = "Source: ${scheme.sourceName}",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      val sourceUrl = scheme.sourceUrl
      if (sourceUrl == null) {
        Text(
          text = "No source link is available in this app.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      } else {
        TextButton(onClick = { onOpenUrl(sourceUrl) }) {
          Text("Open source")
        }
      }
      Text(
        text = "Last verified: ${scheme.lastVerifiedAt}",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }

    linkError?.let {
      Text(
        text = it,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error
      )
    }

    Text(
      text = "This is general scheme guidance, not a confirmation of eligibility or payment. Rules can change; confirm the current details with the scheme office, your ASHA worker or the hospital help desk.",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
  }
}

@Composable
private fun SchemeSection(
  title: String,
  content: @Composable () -> Unit
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.primary
    )
    content()
  }
}
