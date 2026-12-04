// Purpose: Displays Pocket Bot's simple companion workspace.
// Responsibility: Reuses one workspace instance and handles new-chat requests from the floating bot.
package com.kingdynasty.pocketbot

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

class CompanionActivity : Activity() {
   private lateinit var workspaceTitle: TextView
   private lateinit var workspaceDescription: TextView

   override fun onCreate(savedInstanceState: Bundle?) {
       super.onCreate(savedInstanceState)

       val root = LinearLayout(this).apply {
           orientation = LinearLayout.HORIZONTAL
           setBackgroundColor(Color.WHITE)
       }

       val sidebar = LinearLayout(this).apply {
           orientation = LinearLayout.VERTICAL
           gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
           setPadding(dp(6), dp(12), dp(6), dp(18))
           setBackgroundColor(Color.rgb(246, 247, 249))
       }

       val chatButton = TextView(this).apply {
           text = "Chat"
           textSize = 14f
           gravity = Gravity.CENTER
           setTextColor(Color.rgb(45, 55, 72))
           setPadding(dp(8), dp(12), dp(8), dp(12))
           background = android.graphics.drawable.GradientDrawable().apply {
               setColor(Color.WHITE)
               cornerRadius = dp(12).toFloat()
               setStroke(dp(1), Color.rgb(225, 228, 234))
           }
           contentDescription = "Chat"
       }

       sidebar.addView(
           chatButton,
           LinearLayout.LayoutParams(dp(64), dp(48))
       )

       val workspace = LinearLayout(this).apply {
           orientation = LinearLayout.VERTICAL
           gravity = Gravity.CENTER
           setPadding(dp(24), dp(24), dp(24), dp(24))
           setBackgroundColor(Color.WHITE)
       }
       workspaceTitle = TextView(this).apply {
           text = "Pocket Bot workspace"
           textSize = 20f
           setTextColor(Color.rgb(45, 55, 72))
           gravity = Gravity.CENTER
       }
       workspaceDescription = TextView(this).apply {
           text = "Your conversations will appear here."
           textSize = 14f
           setTextColor(Color.rgb(120, 128, 140))
           gravity = Gravity.CENTER
           setPadding(0, dp(8), 0, 0)
       }
       workspace.addView(
           workspaceTitle,
           LinearLayout.LayoutParams(
               LinearLayout.LayoutParams.MATCH_PARENT,
               LinearLayout.LayoutParams.WRAP_CONTENT
           )
       )
       workspace.addView(
           workspaceDescription,
           LinearLayout.LayoutParams(
               LinearLayout.LayoutParams.MATCH_PARENT,
               LinearLayout.LayoutParams.WRAP_CONTENT
           )
       )

       root.addView(
           sidebar,
           LinearLayout.LayoutParams(dp(76), LinearLayout.LayoutParams.MATCH_PARENT)
       )
       root.addView(
           workspace,
           LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
       )
       setContentView(root)

       if (intent.getBooleanExtra(EXTRA_START_NEW_CHAT, false)) {
           startNewChat()
           intent.removeExtra(EXTRA_START_NEW_CHAT)
       }
   }

   override fun onResume() {
       super.onResume()
       isWorkspaceVisible = true
   }

   override fun onPause() {
       isWorkspaceVisible = false
       super.onPause()
   }

   override fun onNewIntent(intent: android.content.Intent?) {
       super.onNewIntent(intent)
       if (intent == null) return
       setIntent(intent)
       if (intent.getBooleanExtra(EXTRA_START_NEW_CHAT, false)) {
           startNewChat()
           intent.removeExtra(EXTRA_START_NEW_CHAT)
       }
   }

   private fun startNewChat() {
       // The full chat screen will replace this placeholder in the chat-interface milestone.
       workspaceTitle.text = "New chat"
       workspaceDescription.text = "Your new conversation starts here."
   }

   override fun onDestroy() {
       isWorkspaceVisible = false
       super.onDestroy()
   }

   private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

   companion object {
       const val EXTRA_START_NEW_CHAT = "com.kingdynasty.pocketbot.START_NEW_CHAT"

       @Volatile
       var isWorkspaceVisible: Boolean = false
           private set
   }
}
