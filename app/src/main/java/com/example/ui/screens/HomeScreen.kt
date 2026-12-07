package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.BleConnectionState
import com.example.ui.components.BleScanDialog
import com.example.ui.components.DeviceStatusCard
import com.example.ui.components.FeatureGrid
import com.example.ui.components.HighDensityHeader
import com.example.ui.components.TransmissionControls
import com.example.ui.theme.HighDensityCardBg
import com.example.ui.theme.HighDensityCardBorder
import com.example.ui.theme.HighDensityPrimaryIndigo
import com.example.ui.theme.HighDensityTextPrimary
import com.example.ui.theme.HighDensityTextSecondary
import com.example.ui.theme.OledCyan
import com.example.ui.theme.OledRed
import com.example.viewmodel.OledSyncViewModel

@Composable
fun HomeScreen(
  viewModel: OledSyncViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val connectionState by viewModel.connectionState.collectAsStateWithLifecycle()
  val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
  val toggles by viewModel.toggles.collectAsStateWithLifecycle()
  val discoveredDevices by viewModel.discoveredDevices.collectAsStateWithLifecycle()
  val isNotificationAccessGranted by viewModel.isNotificationAccessGranted.collectAsStateWithLifecycle()
  val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()

  var showScanDialog by remember { mutableStateOf(false) }

  LifecycleResumeEffect(Unit) {
    viewModel.refreshNotificationAccess()
    viewModel.rebindNotificationService()
    onPauseOrDispose {}
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState()),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Header
    HighDensityHeader(
      onScanClick = {
        viewModel.startScan()
        showScanDialog = true
      },
      onSyncClick = { viewModel.triggerSync() },
      onToggleTheme = { viewModel.toggleDarkMode() },
      isDarkMode = isDarkMode
    )

    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      // Notification Access Banner if not yet granted
      if (!isNotificationAccessGranted) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF2D1B1B))
            .border(1.dp, Color(0xFF8B2525), RoundedCornerShape(16.dp))
            .padding(14.dp)
            .testTag("notification_access_banner")
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Icon(
              imageVector = Icons.Default.WarningAmber,
              contentDescription = "Notification Access Warning",
              tint = Color(0xFFFF6B6B),
              modifier = Modifier.size(28.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Notification Listener Disabled",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
              )
              Text(
                text = "Android requires special listener access so WhatsApp, SMS & calls can sync to ESP32.",
                fontSize = 11.sp,
                color = Color(0xFFD1B4B4),
                lineHeight = 14.sp
              )
            }
            Button(
              onClick = {
                try {
                  context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                } catch (_: Exception) {}
              },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF4757)),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.testTag("grant_notification_access_button")
            ) {
              Text("Enable", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
            }
          }
        }
      }

      // Node Connection Banner
      DeviceStatusCard(
        telemetry = telemetry,
        connectionState = connectionState,
        onClick = {
          if (connectionState == BleConnectionState.CONNECTED) {
            viewModel.disconnect()
          } else {
            viewModel.startScan()
            showScanDialog = true
          }
        }
      )

      // 2x2 Feature Toggle Cards
      FeatureGrid(
        toggles = toggles,
        onToggleCalls = { viewModel.toggleCalls(it) },
        onToggleMessages = { viewModel.toggleMessages(it) },
        onTogglePower = { viewModel.togglePower(it) },
        onToggleMusic = { viewModel.toggleMusic(it) }
      )

      // Dedicated One-Way Transmission Controls
      TransmissionControls(
        telemetry = telemetry,
        onSendTelemetry = { viewModel.triggerSync() },
        onSendCall = { viewModel.triggerTestCall() },
        onSendMessage = { viewModel.triggerTestMessage() },
        onSendMusic = { viewModel.triggerTestMusic() }
      )
    }
  }

  if (showScanDialog) {
    BleScanDialog(
      isScanning = connectionState == BleConnectionState.SCANNING,
      devices = discoveredDevices,
      onScanClick = { viewModel.startScan() },
      onDeviceSelected = { device ->
        viewModel.connect(device)
        showScanDialog = false
      },
      onDismiss = { showScanDialog = false }
    )
  }
}
