package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.BrightnessMedium
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.HighDensityCardBg
import com.example.ui.theme.HighDensityCardBorder
import com.example.ui.theme.HighDensityNavInactive
import com.example.ui.theme.HighDensityPrimaryIndigo
import com.example.ui.theme.HighDensityPrimaryNavy
import com.example.ui.theme.HighDensitySubtleBg
import com.example.ui.theme.HighDensitySuccessGreen
import com.example.ui.theme.HighDensityTextPrimary
import com.example.ui.theme.HighDensityTextSecondary
import com.example.ui.theme.HighDensityWarningAmber
import com.example.viewmodel.OledSyncViewModel

@Composable
fun SettingsScreen(
  viewModel: OledSyncViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val syncInterval by viewModel.syncIntervalSeconds.collectAsStateWithLifecycle()
  val brightness by viewModel.oledBrightness.collectAsStateWithLifecycle()
  val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
  val isNotificationGranted by viewModel.isNotificationAccessGranted.collectAsStateWithLifecycle()
  val isListenerConnected = viewModel.isListenerServiceActive()

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    // Header
    Column {
      Text(
        text = "Sync & Device Settings",
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = HighDensityTextPrimary
      )
      Text(
        text = "Configure BLE GATT parameters, notifications & theme",
        fontSize = 12.sp,
        color = HighDensityTextSecondary
      )
    }

    // Appearance / Dark Mode Toggle Card
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .background(HighDensityCardBg)
        .border(1.dp, HighDensityCardBorder, RoundedCornerShape(24.dp))
        .padding(16.dp)
    ) {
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
              .clip(RoundedCornerShape(10.dp))
              .background(HighDensitySubtleBg),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Default.DarkMode, contentDescription = null, tint = HighDensityPrimaryNavy)
          }
          Column {
            Text("Dark Mode", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = HighDensityTextPrimary)
            Text("High-contrast dark OLED palette", fontSize = 11.sp, color = HighDensityTextSecondary)
          }
        }

        Switch(
          checked = isDarkMode,
          onCheckedChange = { viewModel.setDarkMode(it) },
          colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = HighDensityPrimaryIndigo,
            uncheckedThumbColor = HighDensityTextSecondary,
            uncheckedTrackColor = HighDensityNavInactive
          )
        )
      }
    }

    // Android Notification Listener Diagnostic & Rebind Card
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .background(HighDensityCardBg)
        .border(1.dp, HighDensityCardBorder, RoundedCornerShape(24.dp))
        .padding(16.dp)
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                .clip(RoundedCornerShape(10.dp))
                .background(HighDensitySubtleBg),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = HighDensityPrimaryNavy)
            }
            Column {
              Text("Notification Listener", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = HighDensityTextPrimary)
              Text("Intercept WhatsApp, SMS & calls", fontSize = 11.sp, color = HighDensityTextSecondary)
            }
          }

          // Live Listener Status Pill
          Box(
            modifier = Modifier
              .clip(CircleShape)
              .background(
                if (isListenerConnected) HighDensitySuccessGreen.copy(alpha = 0.15f)
                else HighDensityWarningAmber.copy(alpha = 0.15f)
              )
              .padding(horizontal = 10.dp, vertical = 4.dp)
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(6.dp)
                  .clip(CircleShape)
                  .background(if (isListenerConnected) HighDensitySuccessGreen else HighDensityWarningAmber)
              )
              Text(
                text = if (isListenerConnected) "ACTIVE" else "UNBOUND",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isListenerConnected) HighDensitySuccessGreen else HighDensityWarningAmber
              )
            }
          }
        }

        Text(
          text = if (isListenerConnected)
            "Notification service is connected and actively forwarding messages to ESP32."
          else
            "Android may unbind notification listeners after app close or device sleep. Tap 'Re-link Listener' to instantly reconnect without clearing data.",
          fontSize = 11.sp,
          color = HighDensityTextSecondary,
          lineHeight = 14.sp
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Button(
            onClick = {
              viewModel.rebindNotificationService()
              Toast.makeText(context, "Notification listener re-linked!", Toast.LENGTH_SHORT).show()
            },
            colors = ButtonDefaults.buttonColors(
              containerColor = HighDensityPrimaryNavy,
              contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f)
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Icon(Icons.Default.Autorenew, contentDescription = null, modifier = Modifier.size(16.dp))
              Text("Re-link Listener", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
          }

          OutlinedButton(
            onClick = {
              try {
                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
              } catch (_: Exception) {}
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.weight(1f)
          ) {
            Text("System Access", fontSize = 12.sp)
          }
        }
      }
    }

    // Sync Frequency Slider Card
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .background(HighDensityCardBg)
        .border(1.dp, HighDensityCardBorder, RoundedCornerShape(24.dp))
        .padding(16.dp)
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                .clip(RoundedCornerShape(10.dp))
                .background(HighDensitySubtleBg),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Default.Timer, contentDescription = null, tint = HighDensityPrimaryNavy)
            }
            Column {
              Text("Telemetry Interval", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = HighDensityTextPrimary)
              Text("Battery & clock sync rate", fontSize = 11.sp, color = HighDensityTextSecondary)
            }
          }
          Text(
            text = "${syncInterval}s",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = HighDensityPrimaryIndigo
          )
        }

        Slider(
          value = syncInterval.toFloat(),
          onValueChange = { viewModel.updateSyncInterval(it.toInt()) },
          valueRange = 5f..60f,
          steps = 10,
          colors = SliderDefaults.colors(
            thumbColor = HighDensityPrimaryIndigo,
            activeTrackColor = HighDensityPrimaryIndigo,
            inactiveTrackColor = HighDensityNavInactive
          )
        )
      }
    }

    // About Section Card
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .background(HighDensityCardBg)
        .border(1.dp, HighDensityCardBorder, RoundedCornerShape(24.dp))
        .padding(18.dp)
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(HighDensityPrimaryNavy),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Default.Groups, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
          }
          Column {
            Text("About", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = HighDensityTextPrimary)
            Text("ESP32 OLED Sync System", fontSize = 12.sp, color = HighDensityTextSecondary)
          }
        }

        // Group Callout Banner
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(HighDensityPrimaryIndigo.copy(alpha = 0.12f))
            .border(1.dp, HighDensityPrimaryIndigo.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Icon(
              Icons.Default.Info,
              contentDescription = null,
              tint = HighDensityPrimaryIndigo,
              modifier = Modifier.size(20.dp)
            )
            Text(
              text = "Made by Group NIG SQUAD",
              fontSize = 15.sp,
              fontWeight = FontWeight.ExtraBold,
              color = HighDensityPrimaryIndigo
            )
          }
        }

        // Members Section
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "MEMBERS",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = HighDensityTextSecondary,
            letterSpacing = 0.8.sp
          )

          val members = listOf(
            "Rayen Asfi",
            "Ashikojjaman Abir",
            "Shoyebur Rahman",
            "Rafi hasan Ayon"
          )

          members.forEach { memberName ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(HighDensitySubtleBg)
                .padding(horizontal = 12.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(26.dp)
                  .clip(CircleShape)
                  .background(HighDensityPrimaryIndigo.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  Icons.Default.Person,
                  contentDescription = null,
                  tint = HighDensityPrimaryIndigo,
                  modifier = Modifier.size(15.dp)
                )
              }
              Text(
                text = memberName,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = HighDensityTextPrimary
              )
            }
          }
        }

        // System & Hardware Specifications
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(HighDensitySubtleBg)
            .padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
          Text(
            text = "SYSTEM SPECIFICATIONS",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = HighDensityTextSecondary,
            letterSpacing = 0.5.sp
          )
          Text(
            text = "• Target MCU: ESP32 (ASFI-ESP BLE GATT)",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = HighDensityTextPrimary
          )
          Text(
            text = "• Display: 0.96\" I2C OLED (SSD1306 128x64)",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = HighDensityTextPrimary
          )
          Text(
            text = "• Telemetry: Real-time RTC Clock & Battery Level",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = HighDensityTextPrimary
          )
          Text(
            text = "• Notifications: WhatsApp, SMS, Phone Calls",
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = HighDensityTextPrimary
          )
          Text(
            text = "• Version: 1.2.0 • Android Companion",
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            color = HighDensityTextSecondary
          )
        }
      }
    }

    // Hardware Wiring Info Card
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .background(HighDensityCardBg)
        .border(1.dp, HighDensityCardBorder, RoundedCornerShape(24.dp))
        .padding(16.dp)
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Box(
            modifier = Modifier
              .size(36.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(HighDensitySubtleBg),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Default.Cable, contentDescription = null, tint = HighDensityPrimaryNavy)
          }
          Column {
            Text("0.96\" I2C Pinout", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = HighDensityTextPrimary)
            Text("SSD1306 display connections", fontSize = 11.sp, color = HighDensityTextSecondary)
          }
        }

        Column(
          modifier = Modifier
            .fillMaxWidth()
            .background(HighDensitySubtleBg, RoundedCornerShape(12.dp))
            .padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Text("• VCC ───► 3.3V (ESP32)", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = HighDensityTextPrimary)
          Text("• GND ───► GND (ESP32)", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = HighDensityTextPrimary)
          Text("• SCL ───► GPIO 22 (I2C Clock)", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = HighDensityTextPrimary)
          Text("• SDA ───► GPIO 21 (I2C Data)", fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = HighDensityTextPrimary)
        }
      }
    }
  }
}

