package com.example.hackathon.ui.patient

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.hackathon.HomeShortcut
import com.example.hackathon.ui.shared.ScreenBackButton
import com.example.hackathon.ui.theme.ModernDisplayFontFamily

@Composable
fun HomeShortcutPlaceholderScreen(
  shortcut: HomeShortcut,
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  val title = when (shortcut) {
    HomeShortcut.HISTORY -> "History"
    HomeShortcut.SHARE -> "Share"
    HomeShortcut.PHYSIOTHERAPY -> "Physiotherapy"
  }
  val subtitle = when (shortcut) {
    HomeShortcut.HISTORY -> "Your recent daily check-in records"
    HomeShortcut.SHARE -> "Send check-in details to your care team"
    HomeShortcut.PHYSIOTHERAPY -> "Guidance and exercises"
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 3.dp
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .statusBarsPadding()
          .heightIn(min = 72.dp)
          .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        ScreenBackButton(onBack = onBack)
        Spacer(modifier = Modifier.width(2.dp))
        Box(
          modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
          contentAlignment = Alignment.Center,
          content = {}
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = title,
            fontFamily = ModernDisplayFontFamily,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = subtitle,
            fontFamily = ModernDisplayFontFamily,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
    }
    Box(
      modifier = Modifier.fillMaxSize(),
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = "This screen is ready for the upcoming content.",
        modifier = Modifier.padding(horizontal = 32.dp),
        textAlign = TextAlign.Center,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}
