// Purpose: Displays Pocket Bot's simple companion workspace.
// Responsibility: Provides a clean white canvas and a Chat button at the bottom of the sidebar.
package com.kingdynasty.pocketbot

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

class CompanionActivity : Activity() {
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

       val workspace = View(this).apply {
           setBackgroundColor(Color.WHITE)
       }

       root.addView(
           sidebar,
           LinearLayout.LayoutParams(dp(76), LinearLayout.LayoutParams.MATCH_PARENT)
       )
       root.addView(
           workspace,
           LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
       )
       setContentView(root)
   }

   private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
