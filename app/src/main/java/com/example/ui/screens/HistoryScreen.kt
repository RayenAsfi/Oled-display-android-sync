package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.HighDensityCardBg
import com.example.ui.theme.HighDensityCardBorder
import com.example.ui.theme.HighDensityPrimaryIndigo
import com.example.ui.theme.HighDensityPrimaryNavy
import com.example.ui.theme.HighDensitySubtleBg
import com.example.ui.theme.HighDensityTextPrimary
import com.example.ui.theme.HighDensityTextSecondary
import com.example.ui.theme.OledCyan
import com.example.ui.theme.OledScreenBg
import com.example.viewmodel.OledSyncViewModel

@Composable
fun HistoryScreen(
  viewModel: OledSyncViewModel,
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val logs by viewModel.transmissionLogs.collectAsStateWithLifecycle()
  var customJson by remember { mutableStateOf("""{"type":"notif","app":"Alert","title":"Custom Msg","body":"Testing 123"}""") }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Header
    Column {
      Text(
        text = "BLE Packet Logs",
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        color = HighDensityTextPrimary
      )
      Text(
        text = "Live telemetry & notification packets sent to ESP32",
        fontSize = 12.sp,
        color = HighDensityTextSecondary
      )
    }

    // Manual JSON Packet Sender Box
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(20.dp))
        .background(HighDensityCardBg)
        .border(1.dp, HighDensityCardBorder, RoundedCornerShape(20.dp))
        .padding(14.dp)
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Icon(Icons.Default.DataObject, contentDescription = null, tint = HighDensityPrimaryNavy, modifier = Modifier.size(18.dp))
          Text("Send Raw JSON to ESP32", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HighDensityTextPrimary)
        }

        OutlinedTextField(
          value = customJson,
          onValueChange = { customJson = it },
          modifier = Modifier.fillMaxWidth(),
          textStyle = androidx.compose.ui.text.TextStyle(
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            color = HighDensityTextPrimary
          ),
          maxLines = 3,
          shape = RoundedCornerShape(12.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = HighDensityPrimaryIndigo,
            unfocusedBorderColor = HighDensityCardBorder,
            focusedContainerColor = HighDensitySubtleBg,
            unfocusedContainerColor = HighDensitySubtleBg
          )
        )

        Button(
          onClick = {
            viewModel.sendRawJson(customJson)
            Toast.makeText(context, "Packet transmitted to ESP32", Toast.LENGTH_SHORT).show()
          },
          colors = ButtonDefaults.buttonColors(
            containerColor = HighDensityPrimaryNavy,
            contentColor = Color.White
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("send_raw_packet_button")
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(14.dp))
            Text("Transmit Packet", fontSize = 12.sp, fontWeight = FontWeight.Bold)
          }
        }
      }
    }

    // Packet List Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "RECENT TRANSMISSIONS (${logs.size})",
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = HighDensityTextSecondary,
        letterSpacing = 1.sp
      )
    }

    // Lazy List of Transmission Logs
    LazyColumn(
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxSize()
    ) {
      items(logs, key = { it.id }) { item ->
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(HighDensityCardBg)
            .border(1.dp, HighDensityCardBorder, RoundedCornerShape(16.dp))
            .padding(12.dp)
        ) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                Box(
                  modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (item.isSuccess) Color(0xFF06D6A0) else Color(0xFFEF476F))
                )
                Text(
                  text = item.summary,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  color = HighDensityTextPrimary
                )
              }

              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
              ) {
                Text(
                  text = item.timestamp,
                  fontSize = 10.sp,
                  color = HighDensityTextSecondary
                )
                IconButton(
                  onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("JSON Payload", item.jsonPayload))
                    Toast.makeText(context, "Copied payload", Toast.LENGTH_SHORT).show()
                  },
                  modifier = Modifier.size(24.dp)
                ) {
                  Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = HighDensityTextSecondary, modifier = Modifier.size(14.dp))
                }
              }
            }

            // Monospace JSON preview container
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(OledScreenBg)
                .padding(8.dp)
            ) {
              Text(
                text = item.jsonPayload,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                color = OledCyan
              )
            }
          }
        }
      }
    }
  }
}
