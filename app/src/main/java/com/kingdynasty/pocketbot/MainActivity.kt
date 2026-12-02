// Purpose: Provides Pocket Bot's launch screen and setup controls.
// Responsibility: Requests overlay permission and starts or stops the floating robot service.
package com.kingdynasty.pocketbot

import android.app.Activity
import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showHomeScreen()
    }

    override fun onResume() {
        super.onResume()
        if (hasOverlayPermission()) showHomeScreen()
    }

    private fun showHomeScreen() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(32), dp(24), dp(32))
        }
        val title = TextView(this).apply {
            text = "Pocket Bot"
            textSize = 30f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        val description = TextView(this).apply {
            text = if (hasOverlayPermission()) {
                "Your floating companion is ready."
            } else {
                "Allow Pocket Bot to appear over other apps, then start your companion."
            }
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(24))
        }
        val primaryButton = Button(this).apply {
            text = if (hasOverlayPermission()) "Start Pocket Bot" else "Allow display over other apps"
            setOnClickListener {
                if (hasOverlayPermission()) startRobotService() else openOverlaySettings()
            }
        }
        val stopButton = Button(this).apply {
            text = "Stop Pocket Bot"
            setOnClickListener {
                stopService(Intent(this@MainActivity, FloatingRobotService::class.java))
            }
        }
        content.addView(title, matchWidth())
        content.addView(description, matchWidth())
        content.addView(primaryButton, matchWidth())
        content.addView(stopButton, matchWidth())
        setContentView(content)
    }

    private fun hasOverlayPermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(this)

    private fun openOverlaySettings() {
        startActivity(
            Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
        )
    }

    private fun startRobotService() {
        val intent = Intent(this, FloatingRobotService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(intent)
        else startService(intent)
    }

    private fun matchWidth() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
