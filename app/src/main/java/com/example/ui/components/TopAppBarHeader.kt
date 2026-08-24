package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Security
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.localization.AppLanguage
import com.example.domain.localization.LocalizationManager
import com.example.ui.theme.EpfoGreen
import com.example.ui.theme.EpfoNavyPrimary
import com.example.ui.theme.EpfoSaffron
import com.example.ui.theme.ThemeMode

@Composable
fun TopAppBarHeader(
  isOnline: Boolean,
  isHindi: Boolean = false,
  currentLanguage: AppLanguage = if (isHindi) AppLanguage.HINDI else AppLanguage.ENGLISH,
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  onToggleNetwork: () -> Unit,
  onToggleLanguage: () -> Unit = {},
  onSelectLanguage: (AppLanguage) -> Unit = {},
  onToggleTheme: () -> Unit = {}
) {
  var showLanguageDialog by remember { mutableStateOf(false) }
  val s = LocalizationManager.get(currentLanguage)

  if (showLanguageDialog) {
    LanguageSelectionDialog(
      currentLanguage = currentLanguage,
      onLanguageSelected = { lang ->
        onSelectLanguage(lang)
        showLanguageDialog = false
      },
      onDismiss = { showLanguageDialog = false }
    )
  }

  Surface(
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 3.dp,
    shadowElevation = 2.dp
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Logo & Title
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f, fill = false)
        ) {
          Box(
            modifier = Modifier
              .size(38.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(EpfoNavyPrimary),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Default.Security,
              contentDescription = "EPFO Shield",
              tint = EpfoSaffron,
              modifier = Modifier.size(24.dp)
            )
          }

          Spacer(modifier = Modifier.width(10.dp))

          Column {
            Text(
              text = s.appTitle,
              fontSize = 17.sp,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1
            )
            Text(
              text = s.appSubtitle,
              fontSize = 11.sp,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1
            )
          }
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Action Buttons: Network Sim, Theme Toggle & Language Selector
        Row(verticalAlignment = Alignment.CenterVertically) {
          // Theme Toggle (Light / Dark)
          Surface(
            modifier = Modifier
              .clip(CircleShape)
              .clickable { onToggleTheme() }
              .border(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                CircleShape
              )
              .testTag("theme_toggle_button"),
            color = MaterialTheme.colorScheme.surfaceVariant
          ) {
            Box(
              modifier = Modifier.padding(6.dp),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = when (themeMode) {
                  ThemeMode.DARK -> Icons.Default.DarkMode
                  ThemeMode.LIGHT -> Icons.Default.LightMode
                  ThemeMode.SYSTEM -> Icons.Default.LightMode
                },
                contentDescription = "Toggle Theme (Light/Dark)",
                modifier = Modifier.size(16.dp),
                tint = if (themeMode == ThemeMode.DARK) EpfoSaffron else MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }

          Spacer(modifier = Modifier.width(6.dp))

          // Network Simulation Toggle Chip
          Surface(
            modifier = Modifier
              .clip(RoundedCornerShape(20.dp))
              .clickable { onToggleNetwork() }
              .border(
                1.dp,
                if (isOnline) EpfoGreen.copy(alpha = 0.5f) else EpfoSaffron.copy(alpha = 0.5f),
                RoundedCornerShape(20.dp)
              )
              .testTag("network_toggle_chip"),
            color = if (isOnline) EpfoGreen.copy(alpha = 0.12f) else EpfoSaffron.copy(alpha = 0.15f)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(7.dp)
                  .clip(CircleShape)
                  .background(if (isOnline) EpfoGreen else EpfoSaffron)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = if (isOnline) s.statusOnline else s.statusOffline.take(7),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isOnline) EpfoGreen else EpfoSaffron
              )
            }
          }

          Spacer(modifier = Modifier.width(6.dp))

          // Language Selector Button
          Surface(
            modifier = Modifier
              .clip(RoundedCornerShape(20.dp))
              .clickable { showLanguageDialog = true }
              .border(1.dp, EpfoNavyPrimary.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
              .testTag("language_toggle_button"),
            color = MaterialTheme.colorScheme.surfaceVariant
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.Language,
                contentDescription = "Language",
                modifier = Modifier.size(13.dp),
                tint = EpfoNavyPrimary
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = currentLanguage.nativeName.take(6),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
            }
          }
        }
      }
    }
  }
}
