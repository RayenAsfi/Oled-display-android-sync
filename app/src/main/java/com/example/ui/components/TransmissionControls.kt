package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DeviceTelemetry
import com.example.ui.theme.HighDensityCardBg
import com.example.ui.theme.HighDensityCardBorder
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensityPrimaryIndigo
import com.example.ui.theme.HighDensityPrimaryNavy
import com.example.ui.theme.HighDensitySubtleBg
import com.example.ui.theme.HighDensitySuccessGreen
import com.example.ui.theme.HighDensityTextPrimary
import com.example.ui.theme.HighDensityTextSecondary

@Composable
fun TransmissionControls(
  telemetry: DeviceTelemetry,
  onSendTelemetry: () -> Unit,
  onSendCall: () -> Unit,
  onSendMessage: () -> Unit,
  onSendMusic: () -> Unit,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    // Section Header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 4.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "TRANSMIT DATA TO ESP32",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = HighDensityTextSecondary,
        letterSpacing = 1.2.sp
      )
      Text(
        text = "Phone ➔ ESP32 (One-Way)",
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        color = HighDensityPrimaryNavy
      )
    }

    // 1-Way Data Sender Card
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .background(HighDensityCardBg)
        .border(1.dp, HighDensityCardBorder, RoundedCornerShape(24.dp))
        .padding(16.dp)
        .testTag("one_way_transmission_card")
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Quick Action Send Buttons
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          QuickSendButton(
            label = "Push Status",
            sublabel = "${telemetry.timeString} • ${telemetry.batteryLevel}%",
            icon = Icons.Default.Sync,
            onClick = onSendTelemetry,
            modifier = Modifier.weight(1f),
            tag = "send_telemetry_btn"
          )

          QuickSendButton(
            label = "Send Call",
            sublabel = telemetry.callerName,
            icon = Icons.Default.Call,
            onClick = onSendCall,
            modifier = Modifier.weight(1f),
            tag = "send_call_btn"
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          QuickSendButton(
            label = "Send Message",
            sublabel = "${telemetry.messageApp}: ${telemetry.messageSender}",
            icon = Icons.Default.Chat,
            onClick = onSendMessage,
            modifier = Modifier.weight(1f),
            tag = "send_message_btn"
          )

          QuickSendButton(
            label = "Send Music",
            sublabel = telemetry.musicTrack,
            icon = Icons.Default.MusicNote,
            onClick = onSendMusic,
            modifier = Modifier.weight(1f),
            tag = "send_music_btn"
          )
        }

        // Live Telemetry Payload Summary
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(HighDensitySubtleBg)
            .padding(12.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = "READY FOR TRANSMISSION",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = HighDensityTextSecondary,
                letterSpacing = 0.5.sp
              )
              Text(
                text = "Time: ${telemetry.timeString} | Bat: ${telemetry.batteryLevel}% | ${if (telemetry.isCharging) "Charging" else "Discharging"}",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = HighDensityTextPrimary
              )
            }

            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(HighDensitySuccessGreen)
            )
          }
        }
      }
    }
  }
}

@Composable
private fun QuickSendButton(
  label: String,
  sublabel: String,
  icon: ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  tag: String
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .background(HighDensitySubtleBg)
      .border(1.dp, HighDensityCardBorder, RoundedCornerShape(16.dp))
      .clickable { onClick() }
      .padding(12.dp)
      .testTag(tag)
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Box(
        modifier = Modifier
          .size(34.dp)
          .clip(RoundedCornerShape(8.dp))
          .background(HighDensityPrimaryContainer),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = HighDensityPrimaryNavy,
          modifier = Modifier.size(18.dp)
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = label,
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = HighDensityTextPrimary
        )
        Text(
          text = sublabel,
          fontSize = 10.sp,
          color = HighDensityTextSecondary,
          maxLines = 1
        )
      }
    }
  }
}
