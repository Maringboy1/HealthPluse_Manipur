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
<<<<<<< HEAD
import androidx.compose.foundation.shape.CircleShape
=======
>>>>>>> origin/main
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Favorite
<<<<<<< HEAD
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
=======
>>>>>>> origin/main
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
<<<<<<< HEAD
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.hackathon.R
import com.example.hackathon.ui.shared.HealthSectionHeader
import com.example.hackathon.ui.shared.HealthStatusPill
=======
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.hackathon.ui.shared.HealthSectionHeader
>>>>>>> origin/main
import com.example.hackathon.ui.theme.AppRadius
import com.example.hackathon.ui.theme.AppSpacing
import com.example.hackathon.ui.theme.ModernDisplayFontFamily

@Composable
fun CareTeamScreen(
  onBackClick: () -> Unit = {},
  onOpenUpdates: () -> Unit,
  onOpenShare: () -> Unit,
  onOpenMotherChild: () -> Unit,
<<<<<<< HEAD
  onOpenHealthSchemes: () -> Unit,
  onTalkWithDoctor: () -> Unit = onOpenShare,
  onTalkWithAsha: () -> Unit = onOpenShare
=======
  onOpenHealthSchemes: () -> Unit
>>>>>>> origin/main
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
<<<<<<< HEAD
    CareTeamHeader(onBackClick = onBackClick)
=======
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
>>>>>>> origin/main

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
<<<<<<< HEAD
        CareTeamHero(onShare = onOpenShare)
      }

      item {
        HealthSectionHeader(
          title = stringResource(R.string.care_talk_doctor),
          subtitle = "Direct help from the people who know your health"
        )
      }

      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(AppSpacing.md)
        ) {
          CareServiceCard(
            icon = Icons.Default.LocalHospital,
            iconBackground = MaterialTheme.colorScheme.primaryContainer,
            iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
            title = stringResource(R.string.care_talk_doctor),
            subtitle = stringResource(R.string.care_talk_doctor_subtitle),
            onClick = onTalkWithDoctor,
            modifier = Modifier.weight(1f)
          )
          CareServiceCard(
            icon = Icons.Default.Person,
            iconBackground = MaterialTheme.colorScheme.secondaryContainer,
            iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
            title = stringResource(R.string.care_talk_asha),
            subtitle = stringResource(R.string.care_talk_asha_subtitle),
            onClick = onTalkWithAsha,
            modifier = Modifier.weight(1f)
          )
        }
      }

      item {
=======
>>>>>>> origin/main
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
<<<<<<< HEAD

      item {
        CareTeamPrivacyCard(
          onOpenUpdates = onOpenUpdates,
          modifier = Modifier.padding(top = AppSpacing.xs)
        )
      }
    }
  }
}

@Composable
private fun CareTeamHeader(onBackClick: () -> Unit) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(bottomStart = AppRadius.floating, bottomEnd = AppRadius.floating),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
    shadowElevation = 3.dp,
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
      Spacer(Modifier.width(AppSpacing.sm))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Care team",
          fontFamily = ModernDisplayFontFamily,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = "Talk, share, and find support",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }
      HealthStatusPill(text = "4 services", tone = com.example.hackathon.ui.shared.HealthTone.INFO)
    }
  }
}

@Composable
private fun CareTeamHero(onShare: () -> Unit) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(AppRadius.section))
      .background(
        Brush.linearGradient(
          colors = listOf(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.secondaryContainer
          )
        )
      )
      .padding(AppSpacing.lg)
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(AppRadius.control))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.LocalHospital,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
          )
        }
        Spacer(Modifier.width(AppSpacing.md))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Connected care",
            fontFamily = ModernDisplayFontFamily,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "Share a check-in and get guidance from your doctor or ASHA worker.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
      Surface(
        onClick = onShare,
        shape = RoundedCornerShape(AppRadius.control),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
        contentColor = MaterialTheme.colorScheme.primary,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(horizontal = AppSpacing.md),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            text = "Share a check-in",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelLarge
          )
          Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
          )
        }
      }
=======
>>>>>>> origin/main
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
<<<<<<< HEAD
      .heightIn(min = 156.dp)
=======
      .heightIn(min = 168.dp)
>>>>>>> origin/main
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
<<<<<<< HEAD
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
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
        Box(
          modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(17.dp)
          )
        }
=======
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
>>>>>>> origin/main
      }
      Spacer(modifier = Modifier.height(AppSpacing.md))
      Text(
        text = title,
        fontFamily = ModernDisplayFontFamily,
<<<<<<< HEAD
        style = MaterialTheme.typography.titleSmall,
=======
        style = MaterialTheme.typography.titleMedium,
>>>>>>> origin/main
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
<<<<<<< HEAD
    }
  }
}

@Composable
private fun CareTeamPrivacyCard(
  onOpenUpdates: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(AppRadius.card))
      .clickable(
        onClickLabel = "Open care updates",
        role = Role.Button,
        onClick = onOpenUpdates
      ),
    shape = RoundedCornerShape(AppRadius.card),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
    tonalElevation = 0.dp
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(AppSpacing.md),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.Security,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp)
        )
      }
      Spacer(Modifier.width(AppSpacing.md))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Your privacy comes first",
          fontFamily = ModernDisplayFontFamily,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = "Your care team only sees what you choose to share. Replies appear in Updates.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      Icon(
        imageVector = Icons.Default.ChevronRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(18.dp)
      )
=======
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
>>>>>>> origin/main
    }
  }
}
