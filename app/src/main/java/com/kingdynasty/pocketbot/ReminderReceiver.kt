// Purpose: Displays scheduled Pocket Bot reminders.
// Responsibility: Receives local AlarmManager broadcasts and posts a reminder notification.
package com.kingdynasty.pocketbot

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Pocket Bot reminders", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty().ifBlank { "Pocket Bot reminder" }
        val notification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        }.setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("Pocket Bot reminder")
            .setContentText(title)
            .setAutoCancel(true)
            .build()
        manager.notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notification)
    }

    companion object {
        const val EXTRA_TITLE = "reminder_title"
        private const val CHANNEL_ID = "pocket_bot_reminders"
    }
}
