package com.example.hackathon.ui.patient

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.ImageLoader
import coil.decode.GifDecoder
import com.example.hackathon.data.health.BloodPressureTrendCalculator
import com.example.hackathon.data.health.BpTrendRange
import com.example.hackathon.data.health.BpTrendState
import com.example.hackathon.data.model.DailyHealthLog
import com.example.hackathon.ui.theme.HackathonAppTheme
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import java.util.Calendar
import java.util.TimeZone

/**
 * IDE-only previews. The demo values below are never referenced by the app; they exist so the
 * empty and populated states can be checked at small and normal phone widths. Previews label the
 * card as "Demo data" to make that explicit.
 */
@Preview(name = "Health trends · 7 days", widthDp = 360, heightDp = 480, showBackground = true)
@Composable
private fun HealthTrendsPreview7Days() {
  HealthTrendsPreview(range = BpTrendRange.SEVEN_DAYS)
}

@Preview(name = "Health trends · 30 days", widthDp = 360, heightDp = 480, showBackground = true)
@Composable
private fun HealthTrendsPreview30Days() {
  HealthTrendsPreview(range = BpTrendRange.THIRTY_DAYS)
}

@Preview(name = "Health trends · empty", widthDp = 360, heightDp = 480, showBackground = true)
@Composable
private fun HealthTrendsPreviewEmpty() {
  HealthTrendsPreview(range = BpTrendRange.SEVEN_DAYS, empty = true)
}

@Preview(name = "Health trends · 7 days small phone", widthDp = 320, heightDp = 480, showBackground = true)
@Composable
private fun HealthTrendsPreviewSmallPhone() {
  HealthTrendsPreview(range = BpTrendRange.SEVEN_DAYS, empty = false)
}

@Composable
private fun HealthTrendsPreview(range: BpTrendRange, empty: Boolean = false) {
  val context = LocalContext.current
  val imageLoader = remember(context) {
    ImageLoader.Builder(context)
      .components { add(GifDecoder.Factory()) }
      .build()
  }
  val state = remember(range, empty) {
    if (empty) demoEmptyState(range) else demoState(range)
  }

  HackathonAppTheme {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
      Column(modifier = Modifier.padding(16.dp)) {
        Text(
          text = "Demo data",
          fontFamily = ModernDisplayFontFamily,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        ClinicalOverviewCardContent(
          state = state,
          imageLoader = imageLoader,
          onSelectRange = {},
        )
      }
    }
  }
}

private fun demoState(range: BpTrendRange): BpTrendState {
  val now = System.currentTimeMillis()
  val offsets = if (range == BpTrendRange.SEVEN_DAYS) {
    listOf(-6 to 118, -5 to 124, -3 to 121, -2 to 129, -1 to 126, 0 to 128)
  } else {
    listOf(
      -29 to 132, -26 to 128, -22 to 135, -18 to 130, -15 to 126,
      -11 to 122, -8 to 127, -4 to 125, -1 to 130, 0 to 128
    )
  }
  val logs = offsets.flatMapIndexed { index, (offset, systolic) ->
    val timestamp = Calendar.getInstance(TimeZone.getDefault()).apply {
      timeInMillis = now
      add(Calendar.DAY_OF_MONTH, offset)
      if (offset == 0) {
        add(Calendar.MINUTE, -60)
      } else {
        set(Calendar.HOUR_OF_DAY, 9 + index % 4)
        set(Calendar.MINUTE, 0)
      }
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    listOf(
      DailyHealthLog(
        id = "demo-$index",
        timestamp = timestamp,
        systolic = systolic,
        diastolic = (systolic * 0.66f).toInt()
      )
    )
  }
  return BloodPressureTrendCalculator.calculate(logs, range, now)
}

private fun demoEmptyState(range: BpTrendRange): BpTrendState {
  val now = System.currentTimeMillis()
  return BloodPressureTrendCalculator.calculate(
    logs = listOf(
      DailyHealthLog(
        timestamp = now,
        systolic = 128,
        diastolic = 82
      )
    ),
    range = range,
    nowMillis = now
  )
}
