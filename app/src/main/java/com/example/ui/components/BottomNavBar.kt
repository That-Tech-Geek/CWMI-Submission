package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.localization.AppLanguage
import com.example.domain.localization.LocalizationManager
import com.example.ui.viewmodel.AppNavTab

@Composable
fun BottomNavBar(
  activeTab: AppNavTab,
  isHindi: Boolean = false,
  language: AppLanguage = if (isHindi) AppLanguage.HINDI else AppLanguage.ENGLISH,
  onTabSelected: (AppNavTab) -> Unit
) {
  val s = LocalizationManager.get(language)

  NavigationBar(
    containerColor = MaterialTheme.colorScheme.surface,
    tonalElevation = 6.dp
  ) {
    NavigationBarItem(
      selected = activeTab == AppNavTab.WITHDRAW,
      onClick = { onTabSelected(AppNavTab.WITHDRAW) },
      icon = {
        Icon(
          imageVector = Icons.Default.Calculate,
          contentDescription = s.tabWithdraw
        )
      },
      label = {
        Text(
          text = s.tabWithdraw,
          fontSize = 11.sp,
          fontWeight = if (activeTab == AppNavTab.WITHDRAW) FontWeight.Bold else FontWeight.Normal,
          maxLines = 1
        )
      },
      colors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primary,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer
      ),
      modifier = Modifier.testTag("tab_withdraw")
    )

    NavigationBarItem(
      selected = activeTab == AppNavTab.CHECK_PF,
      onClick = { onTabSelected(AppNavTab.CHECK_PF) },
      icon = {
        Icon(
          imageVector = Icons.Default.AccountBalanceWallet,
          contentDescription = s.tabPassbook
        )
      },
      label = {
        Text(
          text = s.tabPassbook.take(12),
          fontSize = 11.sp,
          fontWeight = if (activeTab == AppNavTab.CHECK_PF) FontWeight.Bold else FontWeight.Normal,
          maxLines = 1
        )
      },
      colors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primary,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer
      ),
      modifier = Modifier.testTag("tab_check_pf")
    )

    NavigationBarItem(
      selected = activeTab == AppNavTab.TRACK_CLAIMS,
      onClick = { onTabSelected(AppNavTab.TRACK_CLAIMS) },
      icon = {
        Icon(
          imageVector = Icons.Default.Timeline,
          contentDescription = s.tabClaims
        )
      },
      label = {
        Text(
          text = s.tabClaims,
          fontSize = 11.sp,
          fontWeight = if (activeTab == AppNavTab.TRACK_CLAIMS) FontWeight.Bold else FontWeight.Normal,
          maxLines = 1
        )
      },
      colors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primary,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer
      ),
      modifier = Modifier.testTag("tab_track_claims")
    )

    NavigationBarItem(
      selected = activeTab == AppNavTab.AUDIT_RULES,
      onClick = { onTabSelected(AppNavTab.AUDIT_RULES) },
      icon = {
        Icon(
          imageVector = Icons.Default.FactCheck,
          contentDescription = s.tabRules
        )
      },
      label = {
        Text(
          text = s.tabRules,
          fontSize = 11.sp,
          fontWeight = if (activeTab == AppNavTab.AUDIT_RULES) FontWeight.Bold else FontWeight.Normal,
          maxLines = 1
        )
      },
      colors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primary,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer
      ),
      modifier = Modifier.testTag("tab_audit_rules")
    )
  }
}
