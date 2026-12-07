package com.example.model

enum class BleConnectionState {
  DISCONNECTED,
  SCANNING,
  CONNECTING,
  CONNECTED
}

enum class OledScreenMode {
  CALL,
  MESSAGE,
  POWER,
  MUSIC,
  STANDBY
}

data class SyncToggles(
  val callsEnabled: Boolean = true,
  val messagesEnabled: Boolean = true,
  val powerEnabled: Boolean = true,
  val musicEnabled: Boolean = false
)

data class DeviceTelemetry(
  val deviceName: String = "ESP32-NODE-01",
  val macAddress: String = "FC:0F:E6:9A:3C:12",
  val rssi: Int = -52,
  val signalPercent: Int = 98,
  val batteryLevel: Int = 82,
  val isCharging: Boolean = true,
  val chargeSource: String = "AC Fast Charge",
  val timeString: String = "14:35",
  val dateString: String = "24 Oct",
  val callerName: String = "MARCUS.S",
  val callerNumber: String = "(+1) 555-0199",
  val messageSender: String = "Alex Rivera",
  val messageApp: String = "WhatsApp",
  val messageBody: String = "Meeting started in Room 4B",
  val musicTrack: String = "Midnight City",
  val musicArtist: String = "M83"
)

data class TransmissionLogItem(
  val id: String,
  val timestamp: String,
  val type: String, // "status", "notif", "call", "media"
  val summary: String,
  val jsonPayload: String,
  val isSuccess: Boolean = true
)

data class BleDeviceItem(
  val name: String,
  val address: String,
  val rssi: Int,
  val isEsp32: Boolean = true,
  val isPaired: Boolean = false
)
