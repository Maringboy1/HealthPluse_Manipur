package com.example.hackathon.ui.language


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hackathon.R
import com.example.hackathon.data.localization.AppLanguage
import com.example.hackathon.data.localization.LocaleManager
import com.example.hackathon.ui.theme.ModernDisplayFontFamily

@Composable
fun LanguageSelectScreen(
  onLanguageConfirmed: () -> Unit,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  var selectedLang by remember { mutableStateOf(LocaleManager.currentLanguage.value) }
  val scrollState = rememberScrollState()

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    Column(
      modifier = Modifier.fillMaxSize(),
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      // Top Hero Background Image with soft bottom opacity fade-out
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .fillMaxHeight(0.32f)
      ) {
        Image(
          painter = painterResource(id = R.drawable.bg_kangla),
          contentDescription = "Kangla Fort Manipur",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize()
        )

        // Gradient overlay producing soft opacity fade at bottom
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colors = listOf(
                  Color.Transparent,
                  Color.Transparent,
                  MaterialTheme.colorScheme.background.copy(alpha = 0.5f),
                  MaterialTheme.colorScheme.background.copy(alpha = 0.9f),
                  MaterialTheme.colorScheme.background
                )
              )
            )
        )
      }

      // Middle Content: Title, subtitle, and language choices
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f)
          .verticalScroll(scrollState)
          .padding(horizontal = 24.dp)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(bottom = 8.dp)
        ) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Translate,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp)
            )
          }
          Spacer(modifier = Modifier.width(10.dp))
          Text(
            text = "Select Language",
            style = MaterialTheme.typography.titleLarge.copy(
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.ExtraBold,
              letterSpacing = (-0.3).sp
            ),
            color = MaterialTheme.colorScheme.onBackground
          )
        }

        Text(
          text = "Choose your preferred language for clinical guidance, notices, and voice alerts.",
          fontSize = 12.5.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(bottom = 16.dp)
        )

        val languages = listOf(
          AppLanguage.ENGLISH,
          AppLanguage.HINDI,
          AppLanguage.MEITEI
        )

        languages.forEach { lang ->
          val isSelected = selectedLang == lang

          Surface(
            onClick = {
              selectedLang = lang
              LocaleManager.setLanguage(lang, context)
            },
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 5.dp),
            shape = RoundedCornerShape(16.dp),
            color = Color.Transparent
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
              ) {
                Box(
                  modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = lang.code.uppercase().take(2),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    val title = when (lang) {
                      AppLanguage.MARING -> "Maring (Ringa)"
                      AppLanguage.MEITEI -> "Manipuri (ꯃꯤꯇꯩꯂꯣꯟ)"
                      AppLanguage.HINDI -> "Hindi (हिन्दी)"
                      AppLanguage.ENGLISH -> "English"
                    }
                    Text(
                      text = title,
                      fontFamily = ModernDisplayFontFamily,
                      fontSize = 16.sp,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.onSurface
                    )
                  }
                  Text(
                    text = lang.regionInfo,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                  )
                }
              }

              if (isSelected) {
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = "Selected",
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(22.dp)
                )
              }
            }
          }
        }
      }

      // Bottom Responsive "Continue" Button
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 24.dp, vertical = 20.dp)
      ) {
        Button(
          onClick = {
            LocaleManager.setLanguage(selectedLang, context)
            onLanguageConfirmed()
          },
          shape = RoundedCornerShape(16.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
          ),
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
        ) {
          Text(
            text = "Continue",
            fontFamily = ModernDisplayFontFamily,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
          )
          Spacer(modifier = Modifier.width(8.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }
  }
}
