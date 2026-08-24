package com.example.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.BottomNavBar
import com.example.ui.components.TopAppBarHeader
import com.example.ui.viewmodel.AppNavTab
import com.example.ui.viewmodel.EpfoViewModel

@Composable
fun MainAppScaffold(
  viewModel: EpfoViewModel = viewModel()
) {
  val activeTab by viewModel.activeTab.collectAsState()
  val isOnline by viewModel.isOnline.collectAsState()
  val isHindi by viewModel.isHindi.collectAsState()
  val language by viewModel.language.collectAsState()
  val themeMode by viewModel.themeMode.collectAsState()

  Scaffold(
    topBar = {
      TopAppBarHeader(
        isOnline = isOnline,
        isHindi = isHindi,
        currentLanguage = language,
        themeMode = themeMode,
        onToggleNetwork = { viewModel.toggleNetworkSimulation() },
        onToggleLanguage = { viewModel.toggleLanguage() },
        onSelectLanguage = { viewModel.setLanguage(it) },
        onToggleTheme = { viewModel.toggleThemeMode() }
      )
    },
    bottomBar = {
      BottomNavBar(
        activeTab = activeTab,
        isHindi = isHindi,
        language = language,
        onTabSelected = { tab ->
          viewModel.setTab(tab)
          if (tab == AppNavTab.WITHDRAW) {
            viewModel.resetFlow()
          }
        }
      )
    }
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      when (activeTab) {
        AppNavTab.WITHDRAW -> WithdrawalWizardScreen(viewModel = viewModel)
        AppNavTab.CHECK_PF -> CheckPfScreen(viewModel = viewModel)
        AppNavTab.TRACK_CLAIMS -> TrackClaimsScreen(viewModel = viewModel)
        AppNavTab.AUDIT_RULES -> AuditExplorerScreen(viewModel = viewModel)
      }
    }
  }
}
