package com.example.bluetooth

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.BluetoothStatusCodes
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.telephony.TelephonyCallback
import android.telephony.TelephonyManager
import android.util.Log
import com.example.model.BleConnectionState
import com.example.model.BleDeviceItem
import com.example.model.DeviceTelemetry
import com.example.model.OledScreenMode
import com.example.model.SyncToggles
import com.example.model.TransmissionLogItem
import com.example.service.ESP32NotificationListenerService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@SuppressLint("MissingPermission")
class BleSyncManager(private val context: Context) {

  private val scope = CoroutineScope(Dispatchers.Main + Job())
  private val mainHandler = Handler(Looper.getMainLooper())

  // Default ESP32 BLE GATT UUIDs (matching firmware exactly)
  val serviceUuid: UUID = UUID.fromString("4fafc201-1fb5-459e-8fcc-c5c9c331914b")
  val writeCharacteristicUuid: UUID = UUID.fromString("beb5483e-36e1-4688-b7f5-ea07361b26a8")
  val notifyCharacteristicUuid: UUID = UUID.fromString("beb5483e-36e1-4688-b7f5-ea07361b26a9")

  // Backward compatibility alias
  var characteristicUuid: UUID
    get() = writeCharacteristicUuid
    set(_) {}

  private val _connectionState = MutableStateFlow(BleConnectionState.DISCONNECTED)
  val connectionState = _connectionState.asStateFlow()

  private val _telemetry = MutableStateFlow(DeviceTelemetry())
  val telemetry = _telemetry.asStateFlow()

  private val _toggles = MutableStateFlow(SyncToggles())
  val toggles = _toggles.asStateFlow()

  private val _currentMode = MutableStateFlow(OledScreenMode.CALL)
  val currentMode = _currentMode.asStateFlow()

  private val _discoveredDevices = MutableStateFlow<List<BleDeviceItem>>(emptyList())
  val discoveredDevices = _discoveredDevices.asStateFlow()

  private val _transmissionLogs = MutableStateFlow<List<TransmissionLogItem>>(emptyList())
  val transmissionLogs = _transmissionLogs.asStateFlow()

  private val _isNotificationAccessGranted = MutableStateFlow(false)
  val isNotificationAccessGranted = _isNotificationAccessGranted.asStateFlow()

  // Settings
  private val _syncIntervalSeconds = MutableStateFlow(15)
  val syncIntervalSeconds = _syncIntervalSeconds.asStateFlow()

  private val _vibrationEnabled = MutableStateFlow(true)
  val vibrationEnabled = _vibrationEnabled.asStateFlow()

  private val _oledBrightness = MutableStateFlow(100)
  val oledBrightness = _oledBrightness.asStateFlow()

  private var bluetoothGatt: BluetoothGatt? = null
  private var activeCharacteristic: BluetoothGattCharacteristic? = null
  private var activeNotifyCharacteristic: BluetoothGattCharacteristic? = null

  private val bluetoothAdapter: BluetoothAdapter? by lazy {
    val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    manager?.adapter
  }

  private var isScanning = false
  private var scanTimeoutJob: Job? = null

  fun isBluetoothEnabled(): Boolean = bluetoothAdapter?.isEnabled == true

  fun checkNotificationAccess(): Boolean {
    val permissionGranted = ESP32NotificationListenerService.isNotificationAccessEnabled(context)
    val isConnected = ESP32NotificationListenerService.isServiceConnected
    val granted = isConnected || permissionGranted
    _isNotificationAccessGranted.value = granted
    return granted
  }

  fun rebindNotificationService() {
    ESP32NotificationListenerService.rebindService(context)
    checkNotificationAccess()
  }

  fun handleIncomingNotification(app: String, title: String, text: String) {
    checkNotificationAccess()
    if (_toggles.value.messagesEnabled) {
      sendTestMessage(app = app, sender = title.ifBlank { "Notification" }, msg = text.take(80))
    }
  }

  private val leScanCallback = object : ScanCallback() {
    override fun onScanResult(callbackType: Int, result: ScanResult?) {
      result?.let { handleScanResult(it) }
    }

    override fun onBatchScanResults(results: MutableList<ScanResult>?) {
      results?.forEach { handleScanResult(it) }
    }

    override fun onScanFailed(errorCode: Int) {
      Log.e("BleSyncManager", "BLE scan failed with error code: $errorCode")
      _connectionState.value = BleConnectionState.DISCONNECTED
      isScanning = false
    }
  }

  private val gattCallback = object : BluetoothGattCallback() {
    override fun onConnectionStateChange(gatt: BluetoothGatt?, status: Int, newState: Int) {
      mainHandler.post {
        if (newState == BluetoothProfile.STATE_CONNECTED && status == BluetoothGatt.GATT_SUCCESS) {
          Log.d("BleSyncManager", "Connected to GATT server. Starting service discovery...")
          _connectionState.value = BleConnectionState.CONNECTING
          // Wait 300ms to allow physical LE link to stabilize, then discover services
          mainHandler.postDelayed({
            try {
              val ok = gatt?.discoverServices() ?: false
              Log.d("BleSyncManager", "gatt.discoverServices() returned: $ok")
            } catch (e: Exception) {
              Log.e("BleSyncManager", "Error discovering services", e)
            }
          }, 300)
        } else if (newState == BluetoothProfile.STATE_DISCONNECTED || status != BluetoothGatt.GATT_SUCCESS) {
          Log.d("BleSyncManager", "Disconnected from GATT server (status=$status, newState=$newState)")
          _connectionState.value = BleConnectionState.DISCONNECTED
          activeCharacteristic = null
          activeNotifyCharacteristic = null
          try {
            gatt?.close()
          } catch (_: Exception) {}
          if (bluetoothGatt == gatt) {
            bluetoothGatt = null
          }
        }
      }
    }

    override fun onServicesDiscovered(gatt: BluetoothGatt?, status: Int) {
      mainHandler.post {
        if (status == BluetoothGatt.GATT_SUCCESS && gatt != null) {
          Log.d("BleSyncManager", "GATT Services Discovered: ${gatt.services.size} services")

          // Search target service (matching 4fafc201-1fb5-459e-8fcc-c5c9c331914b)
          var targetService = gatt.getService(serviceUuid)
          if (targetService == null) {
            targetService = gatt.services.find {
              it.uuid.toString().equals(serviceUuid.toString(), ignoreCase = true)
            }
          }

          var writeChar: BluetoothGattCharacteristic? = null
          var notifChar: BluetoothGattCharacteristic? = null

          if (targetService != null) {
            writeChar = targetService.characteristics.find {
              it.uuid.toString().equals(writeCharacteristicUuid.toString(), ignoreCase = true)
            }
            notifChar = targetService.characteristics.find {
              it.uuid.toString().equals(notifyCharacteristicUuid.toString(), ignoreCase = true)
            }
          }

          // Fallback search across all services if firmware UUIDs were modified
          if (writeChar == null) {
            for (svc in gatt.services) {
              for (ch in svc.characteristics) {
                val p = ch.properties
                if ((p and BluetoothGattCharacteristic.PROPERTY_WRITE) != 0 ||
                  (p and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) != 0
                ) {
                  writeChar = ch
                  break
                }
              }
              if (writeChar != null) break
            }
          }

          activeCharacteristic = writeChar
          activeNotifyCharacteristic = notifChar

          Log.d("BleSyncManager", "Found write characteristic: ${activeCharacteristic?.uuid}, properties: ${activeCharacteristic?.properties}")
          Log.d("BleSyncManager", "Found notify characteristic: ${activeNotifyCharacteristic?.uuid}")

          // Request MTU 512 so JSON packets (up to 512 bytes) transmit smoothly
          try {
            gatt.requestMtu(512)
          } catch (e: Exception) {
            Log.w("BleSyncManager", "Error requesting MTU", e)
          }

          // Subscribe to ESP32 notifications for confirmation receipts
          enableAckNotifications(gatt, notifChar)

          _connectionState.value = BleConnectionState.CONNECTED
          Log.d("BleSyncManager", "BLE Link Active! Ready to transmit packets.")

          // Send initial telemetry sync after connection setup
          mainHandler.postDelayed({
            sendSyncTelemetry()
          }, 400)
        } else {
          Log.e("BleSyncManager", "Service discovery failed with status $status")
          _connectionState.value = BleConnectionState.DISCONNECTED
        }
      }
    }

    override fun onCharacteristicWrite(
      gatt: BluetoothGatt?,
      characteristic: BluetoothGattCharacteristic?,
      status: Int
    ) {
      mainHandler.post {
        if (status == BluetoothGatt.GATT_SUCCESS) {
          Log.d("BleSyncManager", "Packet delivered to ESP32 characteristic")
        } else {
          Log.w("BleSyncManager", "Characteristic write finished with status: $status")
        }
      }
    }

    override fun onCharacteristicChanged(
      gatt: BluetoothGatt,
      characteristic: BluetoothGattCharacteristic,
      value: ByteArray
    ) {
      handleEspAck(value)
    }

    @Suppress("DEPRECATION")
    override fun onCharacteristicChanged(
      gatt: BluetoothGatt?,
      characteristic: BluetoothGattCharacteristic?
    ) {
      if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        characteristic?.value?.let { handleEspAck(it) }
      }
    }

    override fun onMtuChanged(gatt: BluetoothGatt?, mtu: Int, status: Int) {
      Log.d("BleSyncManager", "MTU changed to $mtu, status: $status")
    }
  }

  private fun handleEspAck(bytes: ByteArray) {
    mainHandler.post {
      val ackStr = String(bytes, Charsets.UTF_8).trim()
      Log.d("BleSyncManager", "ESP32 ACK received: $ackStr")
      val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
      _transmissionLogs.update { current ->
        (listOf(
          TransmissionLogItem(
            id = UUID.randomUUID().toString().take(6),
            timestamp = time,
            type = "ack",
            summary = "ESP32 ACK: $ackStr",
            jsonPayload = ackStr,
            isSuccess = true
          )
        ) + current).take(50)
      }
    }
  }

  private fun enableAckNotifications(gatt: BluetoothGatt, notifChar: BluetoothGattCharacteristic?) {
    if (notifChar == null) return
    try {
      val ok = gatt.setCharacteristicNotification(notifChar, true)
      Log.d("BleSyncManager", "setCharacteristicNotification: $ok")
      val cccdUuid = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")
      val descriptor = notifChar.getDescriptor(cccdUuid)
      if (descriptor != null) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          gatt.writeDescriptor(descriptor, BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE)
        } else {
          @Suppress("DEPRECATION")
          descriptor.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
          @Suppress("DEPRECATION")
          gatt.writeDescriptor(descriptor)
        }
        Log.d("BleSyncManager", "Subscribed to ESP32 notify characteristic for ACKs")
      }
    } catch (e: Exception) {
      Log.w("BleSyncManager", "Could not subscribe to ACK notifications", e)
    }
  }

  init {
    setupInitialLogs()
    registerBatteryReceiver()
    registerCallListener()
    setupNotificationCallback()
    startPeriodicSync()
    checkNotificationAccess()
  }

  private fun setupInitialLogs() {
    val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
    _transmissionLogs.value = listOf(
      TransmissionLogItem(
        id = "1",
        timestamp = time,
        type = "system",
        summary = "BLE Manager Ready",
        jsonPayload = """{"type":"status","status":"ready","service":"4fafc201..."}""",
        isSuccess = true
      )
    )
  }

  private fun handleScanResult(result: ScanResult) {
    val device = result.device ?: return
    val scanRecord = result.scanRecord
    val address = device.address ?: return
    val rssi = result.rssi

    var rawName = ""
    try {
      val dName = device.name?.trim()
      val sName = scanRecord?.deviceName?.trim()
      rawName = when {
        !sName.isNullOrEmpty() -> sName
        !dName.isNullOrEmpty() -> dName
        else -> ""
      }
    } catch (_: Exception) {}

    // Check service UUID in scan record
    val serviceUuids = scanRecord?.serviceUuids?.map { it.uuid } ?: emptyList()
    val hasTargetService = serviceUuids.contains(serviceUuid)

    val isEsp = hasTargetService ||
      rawName.contains("ESP", ignoreCase = true) ||
      rawName.contains("NODE", ignoreCase = true) ||
      rawName.contains("OLED", ignoreCase = true) ||
      rawName.contains("SYNC", ignoreCase = true)

    val displayName = when {
      rawName.isNotEmpty() -> rawName
      isEsp -> "ESP32 Node (${address.takeLast(5)})"
      else -> "BLE Device (${address.takeLast(5)})"
    }

    _discoveredDevices.update { list ->
      val existing = list.find { it.address == address }
      val isPaired = existing?.isPaired ?: false
      val finalName = if (rawName.isNotEmpty()) rawName else (existing?.name ?: displayName)

      val newItem = BleDeviceItem(
        name = finalName,
        address = address,
        rssi = rssi,
        isEsp32 = isEsp || (existing?.isEsp32 == true),
        isPaired = isPaired
      )

      val filtered = list.filterNot { it.address == address }
      (filtered + newItem).sortedWith(
        compareByDescending<BleDeviceItem> { it.isEsp32 }
          .thenByDescending { it.isPaired }
          .thenByDescending { it.rssi }
      )
    }
  }

  fun updateToggles(calls: Boolean? = null, messages: Boolean? = null, power: Boolean? = null, music: Boolean? = null) {
    _toggles.update { current ->
      current.copy(
        callsEnabled = calls ?: current.callsEnabled,
        messagesEnabled = messages ?: current.messagesEnabled,
        powerEnabled = power ?: current.powerEnabled,
        musicEnabled = music ?: current.musicEnabled
      )
    }
  }

  fun setOledMode(mode: OledScreenMode) {
    _currentMode.value = mode
  }

  fun setSyncInterval(seconds: Int) {
    _syncIntervalSeconds.value = seconds
  }

  fun setVibration(enabled: Boolean) {
    _vibrationEnabled.value = enabled
  }

  fun setBrightness(brightness: Int) {
    _oledBrightness.value = brightness
  }

  fun startBleScan() {
    val adapter = bluetoothAdapter
    if (adapter == null || !adapter.isEnabled) {
      Log.w("BleSyncManager", "Bluetooth is disabled or not supported")
      _connectionState.value = BleConnectionState.DISCONNECTED
      return
    }

    val scanner = adapter.bluetoothLeScanner
    if (scanner == null) {
      Log.w("BleSyncManager", "Bluetooth LE Scanner is null")
      return
    }

    try {
      stopBleScan()

      // Load already bonded/paired devices first
      val initialList = mutableListOf<BleDeviceItem>()
      try {
        adapter.bondedDevices?.forEach { bonded ->
          val name = bonded.name ?: "Paired BLE Device"
          val addr = bonded.address ?: return@forEach
          val isEsp = name.contains("ESP", ignoreCase = true) || name.contains("NODE", ignoreCase = true) || name.contains("OLED", ignoreCase = true)
          initialList.add(BleDeviceItem(name = name, address = addr, rssi = -60, isEsp32 = isEsp, isPaired = true))
        }
      } catch (_: Exception) {}

      _discoveredDevices.value = initialList
      _connectionState.value = BleConnectionState.SCANNING
      isScanning = true

      val scanSettings = ScanSettings.Builder()
        .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
        .setReportDelay(0)
        .build()

      scanner.startScan(null, scanSettings, leScanCallback)

      scanTimeoutJob?.cancel()
      scanTimeoutJob = scope.launch {
        delay(12000) // Scan for 12 seconds
        if (isScanning) {
          stopBleScan()
          if (_connectionState.value == BleConnectionState.SCANNING) {
            _connectionState.value = if (bluetoothGatt != null) BleConnectionState.CONNECTED else BleConnectionState.DISCONNECTED
          }
        }
      }
    } catch (e: Exception) {
      Log.e("BleSyncManager", "Failed to start BLE scan", e)
      _connectionState.value = BleConnectionState.DISCONNECTED
    }
  }

  fun stopBleScan() {
    if (!isScanning) return
    isScanning = false
    try {
      bluetoothAdapter?.bluetoothLeScanner?.stopScan(leScanCallback)
    } catch (e: Exception) {
      Log.e("BleSyncManager", "Failed to stop BLE scan", e)
    }
  }

  fun connectToDevice(deviceItem: BleDeviceItem) {
    stopBleScan()
    disconnect()

    _connectionState.value = BleConnectionState.CONNECTING
    _telemetry.update {
      it.copy(
        deviceName = deviceItem.name,
        macAddress = deviceItem.address,
        rssi = deviceItem.rssi,
        signalPercent = ((100 + deviceItem.rssi) * 2).coerceIn(30, 100)
      )
    }

    try {
      val remoteDevice = bluetoothAdapter?.getRemoteDevice(deviceItem.address)
      if (remoteDevice != null) {
        bluetoothGatt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
          remoteDevice.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
        } else {
          remoteDevice.connectGatt(context, false, gattCallback)
        }
      } else {
        Log.e("BleSyncManager", "Remote device is null for address: ${deviceItem.address}")
        _connectionState.value = BleConnectionState.DISCONNECTED
      }
    } catch (e: Exception) {
      Log.e("BleSyncManager", "Error initiating GATT connection", e)
      _connectionState.value = BleConnectionState.DISCONNECTED
    }
  }

  fun disconnect() {
    _connectionState.value = BleConnectionState.DISCONNECTED
    activeCharacteristic = null
    try {
      bluetoothGatt?.disconnect()
      bluetoothGatt?.close()
      bluetoothGatt = null
    } catch (e: Exception) {
      Log.e("BleSyncManager", "Error closing GATT", e)
    }
  }

  fun sendSyncTelemetry() {
    val now = Date()
    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
    val date = SimpleDateFormat("dd MMM", Locale.getDefault()).format(now)

    _telemetry.update {
      it.copy(timeString = time, dateString = date)
    }

    val json = JSONObject().apply {
      put("type", "status")
      put("bat", _telemetry.value.batteryLevel)
      put("chg", _telemetry.value.isCharging)
      put("time", time)
      put("date", date)
    }.toString()

    transmitPacket("status", "Telemetry ($time • ${_telemetry.value.batteryLevel}%)", json)
  }

  fun sendTestCall(caller: String = "MARCUS.S", number: String = "(+1) 555-0199") {
    val safeCaller = caller.take(30)
    val safeNumber = number.take(30)
    _telemetry.update { it.copy(callerName = safeCaller, callerNumber = safeNumber) }
    _currentMode.value = OledScreenMode.CALL

    val json = JSONObject().apply {
      put("type", "call")
      put("state", "ringing")
      put("caller", safeCaller)
      put("num", safeNumber)
    }.toString()

    transmitPacket("call", "Call: $safeCaller", json)
  }

  fun sendTestMessage(app: String = "WhatsApp", sender: String = "Alex Rivera", msg: String = "Hey! Let's check the OLED demo.") {
    val safeApp = app.take(20)
    val safeSender = sender.take(30)
    val safeMsg = msg.take(80)

    _telemetry.update {
      it.copy(messageApp = safeApp, messageSender = safeSender, messageBody = safeMsg)
    }
    _currentMode.value = OledScreenMode.MESSAGE

    val json = JSONObject().apply {
      put("type", "notif")
      put("app", safeApp)
      put("title", safeSender)
      put("body", safeMsg)
    }.toString()

    transmitPacket("notif", "$safeApp: $safeSender", json)
  }

  fun sendTestMusic(track: String = "Midnight City", artist: String = "M83") {
    val safeTrack = track.take(30)
    val safeArtist = artist.take(30)
    _telemetry.update { it.copy(musicTrack = safeTrack, musicArtist = safeArtist) }
    _currentMode.value = OledScreenMode.MUSIC

    val json = JSONObject().apply {
      put("type", "media")
      put("title", safeTrack)
      put("artist", safeArtist)
    }.toString()

    transmitPacket("media", "Now Playing: $safeTrack", json)
  }

  fun sendCustomPacket(rawJson: String) {
    transmitPacket("custom", "Manual JSON Packet", rawJson)
  }

  private fun transmitPacket(type: String, summary: String, json: String) {
    val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
    var writeSuccess = false

    val gatt = bluetoothGatt
    val char = activeCharacteristic

    if (gatt != null && char != null) {
      try {
        val bytes = json.toByteArray(Charsets.UTF_8)
        val props = char.properties
        // Dynamically select write type supported by the ESP32 characteristic
        val writeType = if ((props and BluetoothGattCharacteristic.PROPERTY_WRITE) != 0) {
          BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
        } else if ((props and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) != 0) {
          BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
        } else {
          BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          val res = gatt.writeCharacteristic(char, bytes, writeType)
          writeSuccess = (res == BluetoothStatusCodes.SUCCESS || res == 0)
          Log.d("BleSyncManager", "writeCharacteristic (API 33+) result: $res, writeType: $writeType")
        } else {
          @Suppress("DEPRECATION")
          char.value = bytes
          @Suppress("DEPRECATION")
          char.writeType = writeType
          @Suppress("DEPRECATION")
          writeSuccess = gatt.writeCharacteristic(char)
          Log.d("BleSyncManager", "writeCharacteristic (Legacy) result: $writeSuccess, writeType: $writeType")
        }
      } catch (e: Exception) {
        Log.e("BleSyncManager", "Write error", e)
        writeSuccess = false
      }
    } else {
      Log.w("BleSyncManager", "Cannot write packet: gatt=$gatt, char=$char")
      writeSuccess = false
    }

    val item = TransmissionLogItem(
      id = UUID.randomUUID().toString().take(6),
      timestamp = time,
      type = type,
      summary = if (gatt != null && char != null) summary else "$summary (ESP32 Disconnected)",
      jsonPayload = json,
      isSuccess = writeSuccess
    )

    _transmissionLogs.update { current ->
      (listOf(item) + current).take(50)
    }

    Log.d("BleSyncManager", "Packet transmitted ($type, success=$writeSuccess): $json")
  }

  private fun registerBatteryReceiver() {
    val receiver = object : BroadcastReceiver() {
      override fun onReceive(c: Context?, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BATTERY_CHANGED) {
          val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
          val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
          val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
          val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1)

          val batteryPct = if (level >= 0 && scale > 0) (level * 100 / scale) else 82
          val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
          val source = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "AC Fast Charge"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB Charging"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless Charging"
            else -> if (isCharging) "Charging" else "On Battery"
          }

          _telemetry.update {
            it.copy(batteryLevel = batteryPct, isCharging = isCharging, chargeSource = source)
          }
        }
      }
    }
    context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
  }

  private fun registerCallListener() {
    try {
      val telephony = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        telephony?.registerTelephonyCallback(
          context.mainExecutor,
          object : TelephonyCallback(), TelephonyCallback.CallStateListener {
            override fun onCallStateChanged(state: Int) {
              if (state == TelephonyManager.CALL_STATE_RINGING && _toggles.value.callsEnabled) {
                sendTestCall("Incoming Call", "Live Line")
              }
            }
          }
        )
      }
    } catch (_: Exception) {}
  }

  private fun setupNotificationCallback() {
    checkNotificationAccess()
    ESP32NotificationListenerService.onNotificationReceived = { app, title, text ->
      checkNotificationAccess()
      if (_toggles.value.messagesEnabled) {
        sendTestMessage(app = app, sender = title.ifBlank { "Notification" }, msg = text.take(80))
      }
    }
  }

  private fun startPeriodicSync() {
    scope.launch {
      while (true) {
        delay((_syncIntervalSeconds.value * 1000L).coerceAtLeast(5000L))
        checkNotificationAccess()
        if (_connectionState.value == BleConnectionState.CONNECTED) {
          sendSyncTelemetry()
        }
      }
    }
  }

  companion object {
    @Volatile
    private var INSTANCE: BleSyncManager? = null

    fun getInstance(context: Context): BleSyncManager {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: BleSyncManager(context.applicationContext).also { INSTANCE = it }
      }
    }
  }
}
