// Purpose: Owns the floating robot while it is visible above other apps.
// Responsibility: Runs the overlay, handles dragging and single/double taps, and cleans up safely.
package com.kingdynasty.pocketbot

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.Toast
import kotlin.math.abs

class FloatingRobotService : Service() {
   private lateinit var windowManager: WindowManager
   private val tapHandler = Handler(Looper.getMainLooper())
   private var pendingSingleTap: Runnable? = null
   private var lastTapX = 0f
   private var lastTapY = 0f
   private var robotView: RobotView? = null
   private var overlayParams: WindowManager.LayoutParams? = null
   private var initialTouchX = 0f
   private var initialTouchY = 0f
   private var initialWindowX = 0
   private var initialWindowY = 0
   private var isDragging = false
   private var robotSizeDp = DEFAULT_ROBOT_SIZE_DP

   override fun onCreate() {
       super.onCreate()
       windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
       createNotificationChannel()
       startForeground(NOTIFICATION_ID, buildNotification())
   }

   override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
       if (intent?.action == ACTION_HIDE_OVERLAY) {
           hideRobotOverlay()
       } else if (intent?.action == ACTION_SHOW_OVERLAY) {
           if (robotView == null) showRobotOverlay()
       } else if (intent?.action == ACTION_RESIZE_ROBOT) {
           val requestedSize = intent.getIntExtra(EXTRA_ROBOT_SIZE_DP, DEFAULT_ROBOT_SIZE_DP)
           resizeRobot(requestedSize)
       } else {
           robotSizeDp = getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE)
               .getInt(PREFERENCE_ROBOT_SIZE_DP, DEFAULT_ROBOT_SIZE_DP)
           if (robotView == null) showRobotOverlay()
       }
       return START_STICKY
   }

   private fun hideRobotOverlay() {
       robotView?.let { view ->
           try {
               windowManager.removeView(view)
           } catch (_: IllegalArgumentException) {
               // The overlay may already have been detached by Android.
           }
       }
       robotView = null
       overlayParams = null
   }

   private fun resizeRobot(requestedSize: Int) {
       robotSizeDp = requestedSize.coerceIn(MIN_ROBOT_SIZE_DP, MAX_ROBOT_SIZE_DP)
       getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE).edit()
           .putInt(PREFERENCE_ROBOT_SIZE_DP, robotSizeDp)
           .apply()
       val view = robotView ?: return
       val params = overlayParams ?: return
       params.width = dp(robotSizeDp)
       params.height = dp(robotSizeDp + 3)
       try {
           windowManager.updateViewLayout(view, params)
       } catch (_: IllegalArgumentException) {
           // The overlay may be detaching while the size is changed.
       }
   }

   private fun showRobotOverlay() {
       val view = RobotView(this)
       val params = WindowManager.LayoutParams(
           dp(robotSizeDp),
           dp(robotSizeDp + 3),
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
               if (abs(deltaX) > dp(5) || abs(deltaY) > dp(5)) {
                   isDragging = true
                   cancelPendingTap()
               }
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
               if (!isDragging) handleTap(event.rawX, event.rawY)
               return true
           }
           MotionEvent.ACTION_CANCEL -> {
               if (isDragging) cancelPendingTap()
               return true
           }
       }
       return false
   }

   private fun handleTap(x: Float, y: Float) {
       val previousTap = pendingSingleTap
       val closeToPreviousTap = abs(x - lastTapX) <= dp(40) &&
           abs(y - lastTapY) <= dp(40)

       if (previousTap != null && closeToPreviousTap) {
           cancelPendingTap()
           openCompanionInterface()
           return
       }

       cancelPendingTap()
       lastTapX = x
       lastTapY = y
       val singleTap = Runnable {
           pendingSingleTap = null
           Toast.makeText(
               this,
               "Pocket Bot is awake · Notes and timer are next",
               Toast.LENGTH_SHORT
           ).show()
       }
       pendingSingleTap = singleTap
       tapHandler.postDelayed(singleTap, DOUBLE_TAP_TIMEOUT_MS)
   }

   private fun cancelPendingTap() {
       pendingSingleTap?.let(tapHandler::removeCallbacks)
       pendingSingleTap = null
   }

   private fun openCompanionInterface() {
       // Reuse the existing workspace. A double-tap starts a fresh chat only
       // when that workspace is already visible; it never launches a duplicate screen.
       val workspaceIsAlreadyOpen = CompanionActivity.isWorkspaceVisible
       val intent = Intent(this, CompanionActivity::class.java).apply {
           addFlags(
               Intent.FLAG_ACTIVITY_NEW_TASK or
                   Intent.FLAG_ACTIVITY_CLEAR_TOP or
                   Intent.FLAG_ACTIVITY_SINGLE_TOP
           )
           if (workspaceIsAlreadyOpen) {
               putExtra(CompanionActivity.EXTRA_START_NEW_CHAT, true)
           }
       }
       startActivity(intent)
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
       cancelPendingTap()
       hideRobotOverlay()
       super.onDestroy()
   }

   override fun onBind(intent: Intent?): IBinder? = null

   companion object {
       private const val CHANNEL_ID = "pocket_bot_service"
       private const val NOTIFICATION_ID = 1001
       private const val DOUBLE_TAP_TIMEOUT_MS = 280L
       const val ACTION_RESIZE_ROBOT = "com.kingdynasty.pocketbot.RESIZE_ROBOT"
       const val ACTION_HIDE_OVERLAY = "com.kingdynasty.pocketbot.HIDE_OVERLAY"
       const val ACTION_SHOW_OVERLAY = "com.kingdynasty.pocketbot.SHOW_OVERLAY"
       const val EXTRA_ROBOT_SIZE_DP = "robot_size_dp"
       private const val DEFAULT_ROBOT_SIZE_DP = 88
       private const val MIN_ROBOT_SIZE_DP = 60
       private const val MAX_ROBOT_SIZE_DP = 120
       private const val PREFERENCES_NAME = "pocket_bot_preferences"
       private const val PREFERENCE_ROBOT_SIZE_DP = "robot_size_dp"
   }
}
