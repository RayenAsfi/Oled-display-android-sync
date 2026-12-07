package com.example.ui.components

import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothSearching
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.BleDeviceItem
import com.example.ui.theme.HighDensityCardBg
import com.example.ui.theme.HighDensityCardBorder
import com.example.ui.theme.HighDensityPrimaryContainer
import com.example.ui.theme.HighDensityPrimaryNavy
import com.example.ui.theme.HighDensitySubtleBg
import com.example.ui.theme.HighDensitySuccessGreen
import com.example.ui.theme.HighDensityTextPrimary
import com.example.ui.theme.HighDensityTextSecondary
import com.example.ui.theme.HighDensityWarningAmber

@Composable
fun BleScanDialog(
  isScanning: Boolean,
  devices: List<BleDeviceItem>,
  onScanClick: () -> Unit,
  onDeviceSelected: (BleDeviceItem) -> Unit,
  onDismiss: () -> Unit
) {
  val context = LocalContext.current
  var filterOnlyEsp32 by remember { mutableStateOf(false) }

  val bluetoothAdapter = remember {
    (context.getSystemService(android.content.Context.BLUETOOTH_SERVICE) as? android.bluetooth.BluetoothManager)?.adapter
  }
  val isBtEnabled = bluetoothAdapter?.isEnabled == true

  val displayedDevices = remember(devices, filterOnlyEsp32) {
    if (filterOnlyEsp32) {
      devices.filter { it.isEsp32 }
    } else {
      devices
    }
  }

  val infiniteTransition = rememberInfiniteTransition(label = "pulse")
  val pulseScale by infiniteTransition.animateFloat(
    initialValue = 0.95f,
    targetValue = 1.15f,
    animationSpec = infiniteRepeatable(
      animation = tween(900, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse
    ),
    label = "radarPulse"
  )

  Dialog(onDismissRequest = onDismiss) {
    Surface(
      shape = RoundedCornerShape(24.dp),
      color = HighDensityCardBg,
      modifier = Modifier
        .fillMaxWidth()
        .padding(8.dp)
        .testTag("ble_scan_dialog")
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        // Dialog Title & Close
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Box(
              modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(HighDensityPrimaryContainer),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.BluetoothSearching,
                contentDescription = null,
                tint = HighDensityPrimaryNavy,
                modifier = Modifier
                  .size(20.dp)
                  .then(if (isScanning) Modifier.scale(pulseScale) else Modifier)
              )
            }

            Column {
              Text(
                text = "Nearby BLE Devices",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = HighDensityTextPrimary
              )
              Text(
                text = if (isScanning) "Actively scanning RF beacons..." else "Found ${devices.size} device(s)",
                fontSize = 12.sp,
                color = if (isScanning) HighDensityPrimaryNavy else HighDensityTextSecondary
              )
            }
          }

          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("close_scan_dialog_button")
          ) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = HighDensityTextSecondary)
          }
        }

        // Bluetooth Turned Off Warning Banner
        if (!isBtEnabled) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(Color(0xFFFFF3E0))
              .border(1.dp, HighDensityWarningAmber.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Icon(
              Icons.Default.WarningAmber,
              contentDescription = null,
              tint = HighDensityWarningAmber,
              modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Bluetooth is Turned Off",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF8D4F00)
              )
              Text(
                text = "Enable Bluetooth to discover live ESP32 nodes.",
                fontSize = 11.sp,
                color = Color(0xFF8D4F00)
              )
            }
            OutlinedButton(
              onClick = {
                try {
                  context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                } catch (_: Exception) {}
              },
              modifier = Modifier.height(32.dp),
              shape = RoundedCornerShape(8.dp),
              contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)
            ) {
              Text("Enable", fontSize = 11.sp)
            }
          }
        }

        // Filter Chips (All vs ESP32 Only)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          FilterChip(
            selected = !filterOnlyEsp32,
            onClick = { filterOnlyEsp32 = false },
            label = { Text("All Devices (${devices.size})", fontSize = 11.sp) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = HighDensityPrimaryNavy,
              selectedLabelColor = Color.White
            ),
            modifier = Modifier.testTag("filter_all_devices")
          )

          val espCount = devices.count { it.isEsp32 }
          FilterChip(
            selected = filterOnlyEsp32,
            onClick = { filterOnlyEsp32 = true },
            label = { Text("ESP32 Nodes ($espCount)", fontSize = 11.sp) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = HighDensityPrimaryNavy,
              selectedLabelColor = Color.White
            ),
            leadingIcon = {
              Icon(Icons.Default.Memory, contentDescription = null, modifier = Modifier.size(14.dp))
            },
            modifier = Modifier.testTag("filter_esp32_devices")
          )
        }

        // Device List Section
        if (displayedDevices.isEmpty()) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(180.dp)
              .background(HighDensitySubtleBg, RoundedCornerShape(16.dp))
              .padding(16.dp),
            contentAlignment = Alignment.Center
          ) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              if (isScanning) {
                CircularProgressIndicator(
                  modifier = Modifier
                    .size(32.dp)
                    .testTag("scan_progress_indicator"),
                  color = HighDensityPrimaryNavy,
                  strokeWidth = 3.dp
                )
                Text(
                  "Listening for BLE advertisement packets...",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Medium,
                  color = HighDensityPrimaryNavy
                )
              } else {
                Icon(
                  Icons.Default.Memory,
                  contentDescription = null,
                  tint = HighDensityTextSecondary,
                  modifier = Modifier.size(32.dp)
                )
                Text(
                  "No matching BLE devices detected",
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  color = HighDensityTextPrimary
                )
                Text(
                  text = "Check that your ESP32 is powered, BLE advertising is active in main.cpp, and Location/Bluetooth are enabled.",
                  fontSize = 11.sp,
                  color = HighDensityTextSecondary,
                  textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
              }
            }
          }
        } else {
          LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(240.dp)
              .testTag("ble_device_list")
          ) {
            items(displayedDevices, key = { it.address }) { device ->
              DeviceCardItem(
                device = device,
                onClick = { onDeviceSelected(device) }
              )
            }
          }
        }

        // Bottom Action Button
        Button(
          onClick = onScanClick,
          colors = ButtonDefaults.buttonColors(
            containerColor = HighDensityPrimaryNavy,
            contentColor = Color.White
          ),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("scan_for_nodes_button")
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            if (isScanning) {
              CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                color = Color.White,
                strokeWidth = 2.dp
              )
              Text("Scanning... (Tap to restart)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            } else {
              Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
              Text("Scan for Nearby Devices", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DeviceCardItem(
  device: BleDeviceItem,
  onClick: () -> Unit
) {
  val signalColor = when {
    device.rssi >= -65 -> HighDensitySuccessGreen
    device.rssi >= -85 -> HighDensityWarningAmber
    else -> HighDensityTextSecondary
  }

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .background(HighDensitySubtleBg)
      .border(
        width = if (device.isEsp32) 1.5.dp else 1.dp,
        color = if (device.isEsp32) HighDensityPrimaryNavy.copy(alpha = 0.6f) else HighDensityCardBorder.copy(alpha = 0.5f),
        shape = RoundedCornerShape(14.dp)
      )
      .clickable { onClick() }
      .padding(12.dp)
      .testTag("device_item_${device.address.replace(":", "_")}"),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.weight(1f)
    ) {
      Box(
        modifier = Modifier
          .size(36.dp)
          .clip(CircleShape)
          .background(if (device.isEsp32) HighDensityPrimaryNavy.copy(alpha = 0.12f) else HighDensityPrimaryContainer),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = if (device.isEsp32) Icons.Default.Memory else Icons.Default.Bluetooth,
          contentDescription = null,
          tint = HighDensityPrimaryNavy,
          modifier = Modifier.size(18.dp)
        )
      }

      Column {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Text(
            text = device.name,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = HighDensityTextPrimary
          )

          if (device.isEsp32) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(HighDensityPrimaryNavy.copy(alpha = 0.1f))
                .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
              Text(
                text = "ESP32",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = HighDensityPrimaryNavy
              )
            }
          }

          if (device.isPaired) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(HighDensitySuccessGreen.copy(alpha = 0.12f))
                .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
              Text(
                text = "PAIRED",
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = HighDensitySuccessGreen
              )
            }
          }
        }

        Text(
          text = device.address,
          fontSize = 10.sp,
          fontFamily = FontFamily.Monospace,
          color = HighDensityTextSecondary
        )
      }
    }

    // Signal indicator
    Column(
      horizontalAlignment = Alignment.End,
      verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
      Text(
        text = "${device.rssi} dBm",
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        color = signalColor
      )
      Box(
        modifier = Modifier
          .size(6.dp)
          .clip(CircleShape)
          .background(signalColor)
      )
    }
  }
}
