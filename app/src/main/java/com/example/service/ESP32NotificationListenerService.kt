package com.example.service

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.example.bluetooth.BleSyncManager

class ESP32NotificationListenerService : NotificationListenerService() {

  companion object {
    var isServiceConnected: Boolean = false
    var onNotificationReceived: ((app: String, title: String, text: String) -> Unit)? = null

    fun isNotificationAccessEnabled(context: Context): Boolean {
      return try {
        val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners") ?: ""
        flat.contains(context.packageName)
      } catch (_: Exception) {
        false
      }
    }

    /**
     * Fixes the infamous Android NotificationListenerService disconnection bug
     * where Android fails to rebind the service after app close/kill.
     * Cycling the component state forces Android's NotificationManagerService to immediately rebind.
     */
    fun rebindService(context: Context) {
      val cn = ComponentName(context, ESP32NotificationListenerService::class.java)

      // 1. Android 7.0+ requestRebind API
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        try {
          requestRebind(cn)
          Log.d("ESP32Notifier", "Executed NotificationListenerService.requestRebind")
        } catch (e: Exception) {
          Log.w("ESP32Notifier", "requestRebind notice: ${e.message}")
        }
      }

      // 2. Component state toggle to force Android OS to re-evaluate and reconnect the binder
      try {
        val pm = context.packageManager
        pm.setComponentEnabledSetting(
          cn,
          PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
          PackageManager.DONT_KILL_APP
        )
        pm.setComponentEnabledSetting(
          cn,
          PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
          PackageManager.DONT_KILL_APP
        )
        Log.d("ESP32Notifier", "Cycled NotificationListener component state to force Android re-bind")
      } catch (e: Exception) {
        Log.e("ESP32Notifier", "Component toggle error", e)
      }
    }
  }

  override fun onListenerConnected() {
    super.onListenerConnected()
    isServiceConnected = true
    Log.d("ESP32Notifier", "NotificationListenerService connected and active")
  }

  override fun onListenerDisconnected() {
    super.onListenerDisconnected()
    isServiceConnected = false
    Log.d("ESP32Notifier", "NotificationListenerService disconnected")
  }

  override fun onNotificationPosted(sbn: StatusBarNotification?) {
    super.onNotificationPosted(sbn)
    if (sbn == null) return

    val packageName = sbn.packageName ?: "System"
    if (packageName == applicationContext.packageName) return

    val notification = sbn.notification ?: return
    val extras = notification.extras ?: return

    val title = extras.getString("android.title")
      ?: extras.getCharSequence("android.title")?.toString()
      ?: ""

    val text = extras.getCharSequence("android.text")?.toString()
      ?: extras.getCharSequence("android.bigText")?.toString()
      ?: extras.getCharSequence("android.subText")?.toString()
      ?: notification.tickerText?.toString()
      ?: ""

    // Ignore completely empty alerts
    if (title.isBlank() && text.isBlank()) return

    val cleanAppName = getReadableAppName(packageName)
    val finalTitle = title.ifBlank { cleanAppName }
    val finalText = text.ifBlank { "New Alert" }

    Log.d("ESP32Notifier", "Notification received: app=$cleanAppName, title=$finalTitle, text=$finalText")

    // Deliver directly to the BleSyncManager singleton
    try {
      BleSyncManager.getInstance(applicationContext).handleIncomingNotification(cleanAppName, finalTitle, finalText)
    } catch (e: Exception) {
      Log.e("ESP32Notifier", "Error delivering notification to BleSyncManager", e)
    }

    onNotificationReceived?.invoke(cleanAppName, finalTitle, finalText)
  }

  private fun getReadableAppName(pkg: String): String {
    return when {
      pkg.contains("whatsapp", ignoreCase = true) -> "WhatsApp"
      pkg.contains("telegram", ignoreCase = true) -> "Telegram"
      pkg.contains("mms", ignoreCase = true) || pkg.contains("messaging", ignoreCase = true) -> "SMS"
      pkg.contains("dialer", ignoreCase = true) || pkg.contains("telecom", ignoreCase = true) -> "Phone"
      pkg.contains("spotify", ignoreCase = true) -> "Spotify"
      pkg.contains("gmail", ignoreCase = true) || pkg.contains("email", ignoreCase = true) -> "Email"
      pkg.contains("instagram", ignoreCase = true) -> "Instagram"
      else -> pkg.substringAfterLast('.').replaceFirstChar { it.uppercase() }
    }
  }
}

