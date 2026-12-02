// Purpose: Owns the floating robot while it is visible above other apps.
// Responsibility: Runs as a foreground service, creates the overlay window, handles dragging, and cleans up safely.
package com.kingdynasty.pocketbot

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import kotlin.math.abs

class FloatingRobotService : Service() {
    private lateinit var windowManager: WindowManager
    private var robotView: RobotView? = null
    private var overlayParams: WindowManager.LayoutParams? = null
    private var initialTouchX = 0f
    private var initialTouchY = 0f
    private var initialWindowX = 0
    private var initialWindowY = 0
    private var isDragging = false

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (robotView == null) showRobotOverlay()
        return START_STICKY
    }

    private fun showRobotOverlay() {
        val view = RobotView(this)
        val params = WindowManager.LayoutParams(
            dp(180),
            dp(190),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(24)
            y = dp(160)
        }
        view.setOnTouchListener { _, event -> handleTouch(event) }
        try {
            windowManager.addView(view, params)
            robotView = view
            overlayParams = params
        } catch (_: SecurityException) {
            stopSelf()
        } catch (_: WindowManager.BadTokenException) {
            stopSelf()
        }
    }

    private fun handleTouch(event: MotionEvent): Boolean {
        val params = overlayParams ?: return false
        val view = robotView ?: return false
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                initialTouchX = event.rawX
                initialTouchY = event.rawY
                initialWindowX = params.x
                initialWindowY = params.y
                isDragging = false
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val deltaX = (event.rawX - initialTouchX).toInt()
                val deltaY = (event.rawY - initialTouchY).toInt()
                if (abs(deltaX) > dp(5) || abs(deltaY) > dp(5)) isDragging = true
                if (isDragging) {
                    val screen = resources.displayMetrics
                    val maxX = (screen.widthPixels - view.width).coerceAtLeast(0)
                    val maxY = (screen.heightPixels - view.height).coerceAtLeast(0)
                    params.x = (initialWindowX + deltaX).coerceIn(0, maxX)
                    params.y = (initialWindowY + deltaY).coerceIn(0, maxY)
                    windowManager.updateViewLayout(view, params)
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (!isDragging) view.togglePanel()
                return true
            }
            MotionEvent.ACTION_CANCEL -> return true
        }
        return false
    }

    private fun buildNotification(): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
                .setContentTitle("Pocket Bot is active")
                .setContentText("Your floating companion is ready.")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
                .setContentTitle("Pocket Bot is active")
                .setContentText("Your floating companion is ready.")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .build()
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "Pocket Bot", NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        robotView?.let { view ->
            try {
                windowManager.removeView(view)
            } catch (_: IllegalArgumentException) {
                // Android may already have detached the overlay.
            }
        }
        robotView = null
        overlayParams = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "pocket_bot_service"
        private const val NOTIFICATION_ID = 1001
    }
}
