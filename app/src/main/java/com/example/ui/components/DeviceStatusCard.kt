package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BleConnectionState
import com.example.model.DeviceTelemetry
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensityPrimaryNavy

@Composable
fun DeviceStatusCard(
  telemetry: DeviceTelemetry,
  connectionState: BleConnectionState,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val infiniteTransition = rememberInfiniteTransition(label = "pulse")
  val pulseAlpha by infiniteTransition.animateFloat(
    initialValue = 0.6f,
    targetValue = 1.0f,
    animationSpec = infiniteRepeatable(
      animation = tween(1000, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "pulseAlpha"
  )

  Box(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(28.dp))
      .background(HighDensityPrimaryContainer)
      .clickable { onClick() }
      .padding(16.dp)
      .testTag("device_status_card")
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        // Icon Container
        Box(
          modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(HighDensityPrimaryNavy),
          contentAlignment = Alignment.Center
        ) {
          when (connectionState) {
            BleConnectionState.CONNECTED -> {
              Icon(
                imageVector = Icons.Default.BluetoothConnected,
                contentDescription = "Connected",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
              )
            }
            BleConnectionState.SCANNING, BleConnectionState.CONNECTING -> {
              CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(22.dp)
              )
            }
            BleConnectionState.DISCONNECTED -> {
              Icon(
                imageVector = Icons.Default.BluetoothDisabled,
                contentDescription = "Disconnected",
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(24.dp)
              )
            }
          }
        }

        // Information Column
        Column {
          Text(
            text = telemetry.deviceName,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = HighDensityPrimaryNavy
          )
          val statusText = when (connectionState) {
            BleConnectionState.CONNECTED -> "Connected via BLE • ${telemetry.signalPercent}% Sig"
            BleConnectionState.CONNECTING -> "Connecting to ESP32..."
            BleConnectionState.SCANNING -> "Scanning for BLE nodes..."
            BleConnectionState.DISCONNECTED -> "Tap to scan & connect"
          }
          Text(
            text = statusText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = HighDensityPrimaryNavy.copy(alpha = 0.7f)
          )
        }
      }

      // Live Badge Pill
      val badgeText = when (connectionState) {
        BleConnectionState.CONNECTED -> "LIVE"
        BleConnectionState.CONNECTING -> "SYNC"
        BleConnectionState.SCANNING -> "SCAN"
        BleConnectionState.DISCONNECTED -> "OFF"
      }

      Box(
        modifier = Modifier
          .alpha(if (connectionState == BleConnectionState.CONNECTED) pulseAlpha else 1.0f)
          .clip(CircleShape)
          .background(Color.White.copy(alpha = 0.45f))
          .padding(horizontal = 12.dp, vertical = 4.dp)
      ) {
        Text(
          text = badgeText,
          fontSize = 10.sp,
          fontWeight = FontWeight.Bold,
          color = HighDensityPrimaryNavy,
          letterSpacing = 1.sp
        )
      }
    }
  }
}
