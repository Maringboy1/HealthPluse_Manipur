package com.example.hackathon.ui.shared

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.hackathon.ui.theme.AppRadius
import com.example.hackathon.ui.theme.AppSpacing
import com.example.hackathon.ui.theme.AppTouchTarget
import com.example.hackathon.ui.theme.ModernDisplayFontFamily

/**
 * Shared Material 3 screen header with a predictable back affordance.
 * The back callback must be supplied by navigation so system Back still works.
 */
@Composable
fun ModernScreenHeader(
  title: String,
  subtitle: String? = null,
  onBack: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
  titleColor: Color? = null,
  actions: @Composable RowScope.() -> Unit = {}
) {
  val resolvedTitleColor = titleColor ?: MaterialTheme.colorScheme.onSurface
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(bottomStart = AppRadius.floating, bottomEnd = AppRadius.floating),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(
      1.dp,
      MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
    ),
    shadowElevation = 3.dp,
    tonalElevation = 0.dp
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .statusBarsPadding()
        .heightIn(min = 72.dp)
        .padding(horizontal = AppSpacing.md, vertical = AppSpacing.md),
      verticalAlignment = Alignment.CenterVertically
    ) {
      if (onBack != null) {
        ScreenBackButton(onBack = onBack)
      }
      if (leadingIcon != null) {
        Spacer(Modifier.width(AppSpacing.sm))
        Icon(
          imageVector = leadingIcon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(AppSpacing.xs))
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          fontFamily = ModernDisplayFontFamily,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = resolvedTitleColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.semantics { heading() }
        )
        if (!subtitle.isNullOrBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
      }
      Row(content = actions)
    }
  }
}

/** Compact back affordance: the back.png asset only, with no border or container. */
@Composable
fun ScreenBackButton(
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
  contentDescription: String = "Back"
) {
  val context = LocalContext.current
  val backImage = remember(context) {
    runCatching {
      context.assets.open("back.png").use { stream ->
        BitmapFactory.decodeStream(stream)?.asImageBitmap()
      }
    }.getOrNull()
  }
  Box(
    modifier = modifier
      .size(AppTouchTarget.dp)
      .clickable(onClick = onBack, onClickLabel = contentDescription)
      .semantics(mergeDescendants = true) {},
    contentAlignment = Alignment.Center
  ) {
    if (backImage != null) {
      Image(
        bitmap = backImage,
        contentDescription = contentDescription,
        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
        modifier = Modifier.size(22.dp)
      )
    } else {
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
        contentDescription = "Back",
        tint = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.size(22.dp)
      )
    }
  }
}
