package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HighDensityBg
import com.example.ui.theme.HighDensityCardBorder
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensityPrimaryNavy
import com.example.ui.theme.HighDensityTextPrimary
import com.example.ui.theme.HighDensityTextSecondary
import com.example.viewmodel.OledSyncViewModel

enum class AppTab {
  HOME,
  SETTINGS,
  HISTORY
}

@Composable
fun MainAppScaffold(
  viewModel: OledSyncViewModel,
  modifier: Modifier = Modifier
) {
  var currentTab by remember { mutableStateOf(AppTab.HOME) }

  Scaffold(
    modifier = modifier
      .fillMaxSize()
      .background(HighDensityBg)
      .statusBarsPadding(),
    containerColor = HighDensityBg,
    bottomBar = {
      HighDensityBottomNav(
        currentTab = currentTab,
        onTabSelected = { currentTab = it }
      )
    }
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      when (currentTab) {
        AppTab.HOME -> HomeScreen(viewModel = viewModel)
        AppTab.SETTINGS -> SettingsScreen(viewModel = viewModel)
        AppTab.HISTORY -> HistoryScreen(viewModel = viewModel)
      }
    }
  }
}

@Composable
fun HighDensityBottomNav(
  currentTab: AppTab,
  onTabSelected: (AppTab) -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    color = HighDensityBg,
    modifier = modifier
      .fillMaxWidth()
      .navigationBarsPadding()
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .border(width = 1.dp, color = HighDensityCardBorder)
        .padding(vertical = 8.dp, horizontal = 16.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
      ) {
        NavTabItem(
          label = "Home",
          filledIcon = Icons.Default.Home,
          outlinedIcon = Icons.Outlined.Home,
          isSelected = currentTab == AppTab.HOME,
          onClick = { onTabSelected(AppTab.HOME) },
          tag = "nav_home_tab"
        )

        NavTabItem(
          label = "Settings",
          filledIcon = Icons.Default.Settings,
          outlinedIcon = Icons.Outlined.Settings,
          isSelected = currentTab == AppTab.SETTINGS,
          onClick = { onTabSelected(AppTab.SETTINGS) },
          tag = "nav_settings_tab"
        )

        NavTabItem(
          label = "History",
          filledIcon = Icons.Default.History,
          outlinedIcon = Icons.Outlined.History,
          isSelected = currentTab == AppTab.HISTORY,
          onClick = { onTabSelected(AppTab.HISTORY) },
          tag = "nav_history_tab"
        )
      }
    }
  }
}

@Composable
fun NavTabItem(
  label: String,
  filledIcon: ImageVector,
  outlinedIcon: ImageVector,
  isSelected: Boolean,
  onClick: () -> Unit,
  tag: String
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
    modifier = Modifier
      .clickable { onClick() }
      .padding(horizontal = 12.dp, vertical = 4.dp)
      .testTag(tag)
  ) {
    Box(
      modifier = Modifier
        .size(width = 64.dp, height = 32.dp)
        .clip(RoundedCornerShape(16.dp))
        .background(if (isSelected) HighDensityPrimaryContainer else Color.Transparent),
      contentAlignment = Alignment.Center
    ) {
      Icon(
        imageVector = if (isSelected) filledIcon else outlinedIcon,
        contentDescription = label,
        tint = if (isSelected) HighDensityPrimaryNavy else HighDensityTextSecondary,
        modifier = Modifier.size(20.dp)
      )
    }

    Text(
      text = label,
      fontSize = 11.sp,
      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
      color = if (isSelected) HighDensityTextPrimary else HighDensityTextSecondary
    )
  }
}
