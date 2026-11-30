package com.example.hackathon.ui.patient

import com.example.hackathon.ui.shared.ScreenBackButton

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.hackathon.ui.shared.HealthSectionHeader
import com.example.hackathon.ui.theme.AppRadius
import com.example.hackathon.ui.theme.AppSpacing
import com.example.hackathon.ui.theme.ModernDisplayFontFamily

@Composable
fun CareTeamScreen(
  onBackClick: () -> Unit = {},
  onOpenUpdates: () -> Unit,
  onOpenShare: () -> Unit,
  onOpenMotherChild: () -> Unit,
  onOpenHealthSchemes: () -> Unit
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(bottomStart = AppRadius.section, bottomEnd = AppRadius.section),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(
        1.dp,
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
      ),
      tonalElevation = 0.dp
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .statusBarsPadding()
          .heightIn(min = 72.dp)
          .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        ScreenBackButton(onBack = onBackClick)
        Spacer(modifier = Modifier.width(4.dp))
        Text(
          text = "Care team",
          fontFamily = ModernDisplayFontFamily,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier
            .weight(1f)
            .semantics { heading() }
        )
      }
    }

    LazyColumn(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      contentPadding = PaddingValues(
        start = AppSpacing.lg,
        end = AppSpacing.lg,
        top = AppSpacing.md,
        bottom = 96.dp
      ),
      verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
    ) {
      item {
        HealthSectionHeader(
          title = "More support",
          subtitle = "Health services available in the app"
        )
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)
        ) {
          CareServiceCard(
            icon = Icons.Default.Favorite,
            iconBackground = MaterialTheme.colorScheme.secondaryContainer,
            iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
            title = "Mother & Child",
            subtitle = "ANC dates, vaccines & child health",
            onClick = onOpenMotherChild,
            modifier = Modifier.weight(1f)
          )
          CareServiceCard(
            icon = Icons.Default.CreditCard,
            iconBackground = MaterialTheme.colorScheme.tertiaryContainer,
            iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
            title = "Health Schemes",
            subtitle = "CMHT & PM-JAY cashless card benefits",
            onClick = onOpenHealthSchemes,
            modifier = Modifier.weight(1f)
          )
        }
      }
    }
  }
}

@Composable
private fun CareServiceCard(
  icon: ImageVector,
  iconBackground: Color,
  iconTint: Color,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier
      .heightIn(min = 168.dp)
      .clip(RoundedCornerShape(AppRadius.card))
      .clickable(
        onClickLabel = "Open $title",
        role = Role.Button,
        onClick = onClick
      ),
    shape = RoundedCornerShape(AppRadius.card),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
    tonalElevation = 0.dp
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(AppSpacing.md)
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(AppRadius.control))
          .background(iconBackground),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = iconTint,
          modifier = Modifier.size(22.dp)
        )
      }
      Spacer(modifier = Modifier.height(AppSpacing.md))
      Text(
        text = title,
        fontFamily = ModernDisplayFontFamily,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(top = AppSpacing.xs)
      )
      Spacer(modifier = Modifier.height(AppSpacing.sm))
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = "Open",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis
        )
        Icon(
          imageVector = Icons.Default.ChevronRight,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(16.dp)
        )
      }
    }
  }
}
