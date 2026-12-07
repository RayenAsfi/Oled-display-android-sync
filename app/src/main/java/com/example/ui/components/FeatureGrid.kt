package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SyncToggles
import com.example.ui.theme.HighDensityCardBg
import com.example.ui.theme.HighDensityCardBorder
import com.example.ui.theme.HighDensityNavInactive
import com.example.ui.theme.HighDensityPrimaryIndigo
import com.example.ui.theme.HighDensitySubtleBg
import com.example.ui.theme.HighDensityTextPrimary
import com.example.ui.theme.HighDensityTextSecondary

@Composable
fun FeatureGrid(
  toggles: SyncToggles,
  onToggleCalls: (Boolean) -> Unit,
  onToggleMessages: (Boolean) -> Unit,
  onTogglePower: (Boolean) -> Unit,
  onToggleMusic: (Boolean) -> Unit,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      FeatureCard(
        title = "Calls",
        subtitle = "Caller ID & Timer",
        icon = Icons.Default.Phone,
        isChecked = toggles.callsEnabled,
        onCheckedChange = onToggleCalls,
        tag = "feature_calls_card",
        modifier = Modifier.weight(1f)
      )

      FeatureCard(
        title = "Messages",
        subtitle = "Preview & Sender",
        icon = Icons.Default.Chat,
        isChecked = toggles.messagesEnabled,
        onCheckedChange = onToggleMessages,
        tag = "feature_messages_card",
        modifier = Modifier.weight(1f)
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      FeatureCard(
        title = "Power",
        subtitle = "Charging Alerts",
        icon = Icons.Default.BatteryChargingFull,
        isChecked = toggles.powerEnabled,
        onCheckedChange = onTogglePower,
        tag = "feature_power_card",
        modifier = Modifier.weight(1f)
      )

      FeatureCard(
        title = "Music",
        subtitle = "Track & Artist",
        icon = Icons.Default.MusicNote,
        isChecked = toggles.musicEnabled,
        onCheckedChange = onToggleMusic,
        tag = "feature_music_card",
        modifier = Modifier.weight(1f)
      )
    }
  }
}

@Composable
fun FeatureCard(
  title: String,
  subtitle: String,
  icon: ImageVector,
  isChecked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  tag: String,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(24.dp))
      .background(HighDensityCardBg)
      .border(1.dp, HighDensityCardBorder, RoundedCornerShape(24.dp))
      .clickable { onCheckedChange(!isChecked) }
      .padding(14.dp)
      .testTag(tag)
  ) {
    Column(
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.fillMaxWidth()
    ) {
      // Top Row: Icon and Custom Compact Switch
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(HighDensitySubtleBg),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = icon,
            contentDescription = title,
            tint = HighDensityTextSecondary,
            modifier = Modifier.size(18.dp)
          )
        }

        // Compact Switch matching HTML styling
        Switch(
          checked = isChecked,
          onCheckedChange = onCheckedChange,
          colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = HighDensityPrimaryIndigo,
            uncheckedThumbColor = HighDensityTextSecondary,
            uncheckedTrackColor = HighDensityNavInactive,
            uncheckedBorderColor = Color.Transparent
          ),
          modifier = Modifier.testTag("${tag}_switch")
        )
      }

      // Bottom Row: Text Labels
      Column {
        Text(
          text = title,
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          color = HighDensityTextPrimary
        )
        Text(
          text = subtitle,
          fontSize = 11.sp,
          fontWeight = FontWeight.Normal,
          color = HighDensityTextSecondary,
          lineHeight = 13.sp
        )
      }
    }
  }
}
