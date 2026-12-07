package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BluetoothSearching
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.HighDensityNavInactive
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensityPrimaryNavy
import com.example.ui.theme.HighDensityTextPrimary
import com.example.ui.theme.HighDensityTextSecondary

@Composable
fun HighDensityHeader(
  onScanClick: () -> Unit,
  onSyncClick: () -> Unit,
  onToggleTheme: () -> Unit = {},
  isDarkMode: Boolean = true,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 8.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    // Left Avatar & Title
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(HighDensityPrimaryContainer),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.DeveloperBoard,
          contentDescription = "OLED Sync Icon",
          tint = HighDensityPrimaryNavy,
          modifier = Modifier.size(20.dp)
        )
      }

      Column {
        Text(
          text = "OLED Sync",
          fontSize = 20.sp,
          fontWeight = FontWeight.Medium,
          color = HighDensityTextPrimary,
          lineHeight = 22.sp
        )
        Text(
          text = "ESP32 Control Center",
          fontSize = 12.sp,
          fontWeight = FontWeight.Medium,
          color = HighDensityTextSecondary
        )
      }
    }

    // Right Action Buttons
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      IconButton(
        onClick = onToggleTheme,
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(HighDensityNavInactive)
          .testTag("header_theme_toggle_button")
      ) {
        Icon(
          imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
          contentDescription = if (isDarkMode) "Switch to Light Mode" else "Switch to Dark Mode",
          tint = HighDensityTextPrimary,
          modifier = Modifier.size(18.dp)
        )
      }

      IconButton(
        onClick = onSyncClick,
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(HighDensityNavInactive)
          .testTag("header_sync_button")
      ) {
        Icon(
          imageVector = Icons.Default.Refresh,
          contentDescription = "Sync Telemetry",
          tint = HighDensityTextPrimary,
          modifier = Modifier.size(20.dp)
        )
      }

      IconButton(
        onClick = onScanClick,
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(HighDensityNavInactive)
          .testTag("header_scan_button")
      ) {
        Icon(
          imageVector = Icons.Default.BluetoothSearching,
          contentDescription = "Scan Bluetooth Devices",
          tint = HighDensityTextPrimary,
          modifier = Modifier.size(20.dp)
        )
      }
    }
  }
}

