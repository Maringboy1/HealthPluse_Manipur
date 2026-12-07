package com.example.hackathon.ui.shared

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.hackathon.ui.theme.AppRadius
import com.example.hackathon.ui.theme.AppSpacing
import com.example.hackathon.ui.theme.AppTouchTarget
import com.example.hackathon.ui.theme.LocalHealthColors

enum class HealthTone {
  SUCCESS,
  WARNING,
  DANGER,
  INFO,
  NEUTRAL
}

@Composable
private fun healthToneColors(tone: HealthTone): Pair<Color, Color> {
  val health = LocalHealthColors.current
  return when (tone) {
    HealthTone.SUCCESS -> health.successContainer to health.onSuccessContainer
    HealthTone.WARNING -> health.warningContainer to health.onWarningContainer
    HealthTone.DANGER -> health.dangerContainer to health.onDangerContainer
    HealthTone.INFO -> health.infoContainer to health.onInfoContainer
    HealthTone.NEUTRAL -> MaterialTheme.colorScheme.surfaceVariant to
      MaterialTheme.colorScheme.onSurfaceVariant
  }
}

/** Base card used across patient and role dashboards. */
@Composable
fun HealthSurfaceCard(
  modifier: Modifier = Modifier,
  tonalElevation: Dp = 0.dp,
  content: @Composable ColumnScope.() -> Unit
) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(AppRadius.card),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(
      1.dp,
      MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    ),
    tonalElevation = tonalElevation
  ) {
    Column(
      modifier = Modifier.padding(AppSpacing.lg),
      content = content
    )
  }
}

/** Tappable information card with a single, named action. */
@Composable
fun HealthActionCard(
  title: String,
  subtitle: String?,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  leadingIcon: ImageVector? = null,
  trailingContent: @Composable (() -> Unit)? = null
) {
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(AppRadius.card))
      .clickable(role = Role.Button, onClickLabel = title, onClick = onClick),
    shape = RoundedCornerShape(AppRadius.card),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(
      1.dp,
      MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    ),
    tonalElevation = 0.dp
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = AppTouchTarget.dp)
        .padding(AppSpacing.lg),
      verticalAlignment = Alignment.CenterVertically
    ) {
      if (leadingIcon != null) {
        Icon(
          imageVector = leadingIcon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(AppSpacing.md))
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        if (!subtitle.isNullOrBlank()) {
          Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
      trailingContent?.invoke()
    }
  }
}

@Composable
fun HealthSectionHeader(
  title: String,
  subtitle: String? = null,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.semantics { heading() }
      )
      if (!subtitle.isNullOrBlank()) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
    if (actionLabel != null && onAction != null) {
      TextButton(
        onClick = onAction,
        modifier = Modifier.heightIn(min = AppTouchTarget.dp)
      ) {
        Text(
          text = actionLabel,
          style = MaterialTheme.typography.labelLarge,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
  }
}

@Composable
fun HealthPrimaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier.fillMaxWidth(),
  enabled: Boolean = true,
  leadingIcon: ImageVector? = null,
<<<<<<< HEAD
  leadingContent: (@Composable () -> Unit)? = null,
=======
>>>>>>> origin/main
  shape: Shape = RoundedCornerShape(AppRadius.control)
) {
  Button(
    onClick = onClick,
    modifier = modifier.heightIn(min = AppTouchTarget.dp),
    enabled = enabled,
    shape = shape,
    elevation = ButtonDefaults.buttonElevation(
      defaultElevation = 0.dp,
      pressedElevation = 0.dp,
      focusedElevation = 0.dp,
      hoveredElevation = 0.dp,
      disabledElevation = 0.dp
    )
  ) {
<<<<<<< HEAD
    when {
      leadingContent != null -> {
        leadingContent()
        Spacer(Modifier.width(AppSpacing.sm))
      }
      leadingIcon != null -> {
        Icon(imageVector = leadingIcon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(AppSpacing.sm))
      }
=======
    if (leadingIcon != null) {
      Icon(imageVector = leadingIcon, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(AppSpacing.sm))
>>>>>>> origin/main
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
      maxLines = 1,
      softWrap = false,
      overflow = TextOverflow.Ellipsis
    )
  }
}

@Composable
fun HealthSecondaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier.fillMaxWidth(),
  enabled: Boolean = true,
  tonal: Boolean = false,
  leadingIcon: ImageVector? = null,
<<<<<<< HEAD
  leadingContent: (@Composable () -> Unit)? = null,
=======
>>>>>>> origin/main
  shape: Shape = RoundedCornerShape(AppRadius.control)
) {
  val buttonModifier = modifier.heightIn(min = AppTouchTarget.dp)
  val content: @Composable RowScope.() -> Unit = {
<<<<<<< HEAD
    when {
      leadingContent != null -> {
        leadingContent()
        Spacer(Modifier.width(AppSpacing.sm))
      }
      leadingIcon != null -> {
        Icon(imageVector = leadingIcon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(AppSpacing.sm))
      }
=======
    if (leadingIcon != null) {
      Icon(imageVector = leadingIcon, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(AppSpacing.sm))
>>>>>>> origin/main
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
      maxLines = 1,
      softWrap = false,
      overflow = TextOverflow.Ellipsis
    )
  }
  if (tonal) {
    FilledTonalButton(
      onClick = onClick,
      modifier = buttonModifier,
      enabled = enabled,
      shape = shape,
      elevation = ButtonDefaults.buttonElevation(
        defaultElevation = 0.dp,
        pressedElevation = 0.dp,
        focusedElevation = 0.dp,
        hoveredElevation = 0.dp,
        disabledElevation = 0.dp
      ),
      content = content
    )
  } else {
    OutlinedButton(
      onClick = onClick,
      modifier = buttonModifier,
      enabled = enabled,
      shape = shape,
      content = content
    )
  }
}

@Composable
fun HealthDangerButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier.fillMaxWidth(),
  enabled: Boolean = true,
  leadingIcon: ImageVector? = null,
<<<<<<< HEAD
  leadingContent: (@Composable () -> Unit)? = null,
=======
>>>>>>> origin/main
  shape: Shape = RoundedCornerShape(AppRadius.control)
) {
  val health = LocalHealthColors.current
  Button(
    onClick = onClick,
    modifier = modifier.heightIn(min = AppTouchTarget.dp),
    enabled = enabled,
    shape = shape,
    elevation = ButtonDefaults.buttonElevation(
      defaultElevation = 0.dp,
      pressedElevation = 0.dp,
      focusedElevation = 0.dp,
      hoveredElevation = 0.dp,
      disabledElevation = 0.dp
    ),
    colors = ButtonDefaults.buttonColors(
      containerColor = health.danger,
      contentColor = health.onDanger,
      disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
      disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
  ) {
<<<<<<< HEAD
    when {
      leadingContent != null -> {
        leadingContent()
        Spacer(Modifier.width(AppSpacing.sm))
      }
      leadingIcon != null -> {
        Icon(imageVector = leadingIcon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(AppSpacing.sm))
      }
=======
    if (leadingIcon != null) {
      Icon(imageVector = leadingIcon, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(Modifier.width(AppSpacing.sm))
>>>>>>> origin/main
    }
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
      maxLines = 1,
      softWrap = false,
      overflow = TextOverflow.Ellipsis
    )
  }
}

@Composable
fun HealthStatusPill(
  text: String,
  tone: HealthTone = HealthTone.INFO,
  modifier: Modifier = Modifier
) {
  val (container, onContainer) = healthToneColors(tone)
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(percent = 50),
    color = container,
    contentColor = onContainer
  ) {
    Row(
      modifier = Modifier
        .heightIn(min = 32.dp)
        .padding(horizontal = AppSpacing.md, vertical = AppSpacing.xs),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

/** Honest state card for empty, loading, offline, and blocked states. */
@Composable
fun HealthStateCard(
  title: String,
  message: String,
  modifier: Modifier = Modifier,
  icon: ImageVector = Icons.Outlined.Info,
  tone: HealthTone = HealthTone.INFO,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null
) {
  val (container, onContainer) = healthToneColors(tone)
  HealthSurfaceCard(modifier = modifier) {
    Row(verticalAlignment = Alignment.Top) {
      Surface(
        modifier = Modifier.size(40.dp),
        shape = CircleShape,
        color = container,
        contentColor = onContainer
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(20.dp))
        }
      }
      Spacer(Modifier.width(AppSpacing.md))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          modifier = Modifier.semantics { heading() }
        )
        Text(
          text = message,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (actionLabel != null && onAction != null) {
          Spacer(Modifier.height(AppSpacing.sm))
          TextButton(
            onClick = onAction,
            modifier = Modifier.heightIn(min = AppTouchTarget.dp)
          ) {
            Text(
          text = actionLabel,
          style = MaterialTheme.typography.labelLarge,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis
        )
          }
        }
      }
    }
  }
}
