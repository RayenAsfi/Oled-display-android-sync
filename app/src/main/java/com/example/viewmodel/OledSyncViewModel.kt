package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.example.bluetooth.BleSyncManager
import com.example.model.BleDeviceItem
import com.example.model.OledScreenMode
import com.example.service.ESP32NotificationListenerService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class OledSyncViewModel(application: Application) : AndroidViewModel(application) {

  private val prefs = application.getSharedPreferences("oled_sync_prefs", Context.MODE_PRIVATE)

  // Default to Dark Mode since this is an OLED companion app!
  private val _isDarkMode = MutableStateFlow(prefs.getBoolean("pref_dark_mode", true))
  val isDarkMode = _isDarkMode.asStateFlow()

  val bleManager = BleSyncManager.getInstance(application.applicationContext)

  val connectionState = bleManager.connectionState
  val telemetry = bleManager.telemetry
  val toggles = bleManager.toggles
  val currentMode = bleManager.currentMode
  val discoveredDevices = bleManager.discoveredDevices
  val transmissionLogs = bleManager.transmissionLogs
  val syncIntervalSeconds = bleManager.syncIntervalSeconds
  val vibrationEnabled = bleManager.vibrationEnabled
  val oledBrightness = bleManager.oledBrightness
  val isNotificationAccessGranted = bleManager.isNotificationAccessGranted

  fun isBluetoothEnabled(): Boolean = bleManager.isBluetoothEnabled()
  fun refreshNotificationAccess(): Boolean = bleManager.checkNotificationAccess()
  fun isListenerServiceActive(): Boolean = ESP32NotificationListenerService.isServiceConnected

  fun rebindNotificationService() {
    bleManager.rebindNotificationService()
  }

  fun toggleDarkMode() {
    val newMode = !_isDarkMode.value
    _isDarkMode.value = newMode
    prefs.edit().putBoolean("pref_dark_mode", newMode).apply()
  }

  fun setDarkMode(enabled: Boolean) {
    _isDarkMode.value = enabled
    prefs.edit().putBoolean("pref_dark_mode", enabled).apply()
  }

  fun toggleCalls(enabled: Boolean) = bleManager.updateToggles(calls = enabled)
  fun toggleMessages(enabled: Boolean) = bleManager.updateToggles(messages = enabled)
  fun togglePower(enabled: Boolean) = bleManager.updateToggles(power = enabled)
  fun toggleMusic(enabled: Boolean) = bleManager.updateToggles(music = enabled)

  fun selectMode(mode: OledScreenMode) = bleManager.setOledMode(mode)
  fun startScan() = bleManager.startBleScan()
  fun connect(device: BleDeviceItem) = bleManager.connectToDevice(device)
  fun disconnect() = bleManager.disconnect()

  fun triggerSync() = bleManager.sendSyncTelemetry()
  fun triggerTestCall(caller: String = "MARCUS.S", num: String = "(+1) 555-0199") = bleManager.sendTestCall(caller, num)
  fun triggerTestMessage(app: String = "WhatsApp", sender: String = "Alex Rivera", msg: String = "Meeting started in Room 4B") = bleManager.sendTestMessage(app, sender, msg)
  fun triggerTestMusic(track: String = "Midnight City", artist: String = "M83") = bleManager.sendTestMusic(track, artist)
  fun sendRawJson(json: String) = bleManager.sendCustomPacket(json)

  fun updateSyncInterval(seconds: Int) = bleManager.setSyncInterval(seconds)
  fun updateVibration(enabled: Boolean) = bleManager.setVibration(enabled)
  fun updateBrightness(brightness: Int) = bleManager.setBrightness(brightness)
}

