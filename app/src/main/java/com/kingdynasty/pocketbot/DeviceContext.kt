// Purpose: Reads non-sensitive device context for Pocket Bot responses.
// Responsibility: Supplies time, battery, charging and network details without allowing device-read failures to crash chat.
package com.kingdynasty.pocketbot

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object DeviceContext {
    fun summary(context: Context): String {
        val now = runCatching {
            LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy, h:mm a", Locale.getDefault())
            )
        }.getOrDefault("unavailable")

        val battery = runCatching {
            val manager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            manager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        }.getOrDefault(-1)

        val charging = runCatching {
            val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val state = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            state == BatteryManager.BATTERY_STATUS_CHARGING || state == BatteryManager.BATTERY_STATUS_FULL
        }.getOrDefault(false)

        val networkType = runCatching {
            val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = manager.activeNetwork
            val capabilities = network?.let(manager::getNetworkCapabilities)
            when {
                capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> "Wi-Fi"
                capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> "mobile data"
                capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true -> "Ethernet"
                else -> "offline or unknown"
            }
        }.getOrDefault("unavailable")

        val batteryText = if (battery in 0..100) "$battery%" else "unavailable"
        return "Current device context (use only when relevant): local date and time: $now; battery: $batteryText; charging: ${if (charging) "yes" else "no"}; network: $networkType; Android version: ${Build.VERSION.RELEASE}."
    }
}
