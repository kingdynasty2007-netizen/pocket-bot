// Purpose: Hosts Pocket Bot's ChatGPT-inspired conversation workspace.
// Responsibility: Renders chat, navigation, message composition, and robot-size controls in one reusable Activity.
package com.kingdynasty.pocketbot

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class CompanionActivity : Activity() {
    private lateinit var root: FrameLayout
    private lateinit var content: LinearLayout
    private lateinit var messageList: LinearLayout
    private lateinit var input: EditText
    private lateinit var drawer: LinearLayout
    private lateinit var statusLabel: TextView
    private var drawerOpen = false
    private var messageCount = 0

    private val backgroundColor = Color.rgb(33, 33, 33)
    private val panelColor = Color.rgb(42, 42, 42)
    private val textColor = Color.rgb(236, 236, 236)
    private val mutedColor = Color.rgb(165, 165, 165)
    private val accentColor = Color.rgb(125, 153, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildInterface()
        if (intent.getBooleanExtra(EXTRA_START_NEW_CHAT, false)) {
            startNewChat()
            intent.removeExtra(EXTRA_START_NEW_CHAT)
        }
    }

    private fun buildInterface() {
        root = FrameLayout(this).apply { setBackgroundColor(backgroundColor) }
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(backgroundColor)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }
        val menuButton = textButton("☰", 25).apply { setOnClickListener { toggleDrawer() } }
        val title = TextView(this).apply {
            text = "Pocket Bot"
            textSize = 18f
            setTextColor(textColor)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        val newChatButton = textButton("＋", 27).apply { setOnClickListener { startNewChat() } }
        header.addView(menuButton, LinearLayout.LayoutParams(dp(48), dp(48)))
        header.addView(title, LinearLayout.LayoutParams(0, dp(48), 1f))
        header.addView(newChatButton, LinearLayout.LayoutParams(dp(48), dp(48)))
        content.addView(header)

        val divider = View(this).apply { setBackgroundColor(Color.rgb(62, 62, 62)) }
        content.addView(divider, LinearLayout.LayoutParams(-1, dp(1)))

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
        }
        messageList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.BOTTOM
            setPadding(dp(18), dp(22), dp(18), dp(20))
        }
        scroll.addView(messageList)
        content.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val composerArea = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(8), dp(12), dp(10))
        }
        val composer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(panelColor, 26)
            setPadding(dp(12), dp(6), dp(6), dp(6))
        }
        input = EditText(this).apply {
            hint = "Message Pocket Bot"
            setHintTextColor(mutedColor)
            setTextColor(textColor)
            textSize = 15f
            background = null
            minLines = 1
            maxLines = 5
            setPadding(dp(4), dp(8), dp(4), dp(8))
            imeOptions = android.view.inputmethod.EditorInfo.IME_ACTION_SEND
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEND) {
                    sendMessage()
                    true
                } else false
            }
        }
        val sendButton = TextView(this).apply {
            text = "↑"
            textSize = 25f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = rounded(accentColor, 22)
            setOnClickListener { sendMessage() }
        }
        composer.addView(input, LinearLayout.LayoutParams(0, -2, 1f))
        composer.addView(sendButton, LinearLayout.LayoutParams(dp(42), dp(42)))
        composerArea.addView(composer)
        statusLabel = TextView(this).apply {
            text = "Pocket Bot preview · AI connection comes next"
            textSize = 10f
            setTextColor(mutedColor)
            gravity = Gravity.CENTER
            setPadding(0, dp(7), 0, 0)
        }
        composerArea.addView(statusLabel)
        content.addView(composerArea)

        root.addView(content, FrameLayout.LayoutParams(-1, -1))
        buildDrawer()
        root.addView(drawer, FrameLayout.LayoutParams(dp(276), -1, Gravity.START).apply {
            // The drawer is an overlay and starts hidden.
        })
        drawer.visibility = View.GONE
        setContentView(root)
        showWelcome()
    }

    private fun buildDrawer() {
        drawer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(24, 24, 24))
            setPadding(dp(14), dp(28), dp(14), dp(16))
            elevation = dp(12).toFloat()
        }
        val brand = TextView(this).apply {
            text = "Pocket Bot"
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(textColor)
            setPadding(dp(8), dp(8), dp(8), dp(24))
        }
        drawer.addView(brand)
        drawer.addView(drawerItem("＋   New chat") { startNewChat(); closeDrawer() })
        drawer.addView(drawerItem("⌕   Search chats") {
            Toast.makeText(this, "Conversation search is coming later", Toast.LENGTH_SHORT).show()
            closeDrawer()
        })
        val historyTitle = TextView(this).apply {
            text = "YOUR CHATS"
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(mutedColor)
            setPadding(dp(8), dp(24), dp(8), dp(10))
        }
        drawer.addView(historyTitle)
        val emptyHistory = TextView(this).apply {
            text = "Your recent conversations will appear here."
            textSize = 13f
            setTextColor(mutedColor)
            setPadding(dp(8), dp(4), dp(8), dp(18))
        }
        drawer.addView(emptyHistory)
        drawer.addView(drawerItem("▤   Notes") { showSection("Notes", "Your saved notes will appear here."); closeDrawer() })
        drawer.addView(drawerItem("◇   Tools") { showSection("Tools", "Pocket Bot's approved tools will appear here."); closeDrawer() })
        drawer.addView(drawerItem("⚙   Settings") { showSettings(); closeDrawer() })
        val spacer = View(this)
        drawer.addView(spacer, LinearLayout.LayoutParams(1, 0, 1f))
        drawer.addView(TextView(this).apply {
            text = "Pocket Bot · V1 preview"
            textSize = 11f
            setTextColor(mutedColor)
            setPadding(dp(8), dp(12), dp(8), dp(8))
        })
    }

    private fun showWelcome() {
        messageList.removeAllViews()
        val spacer = View(this)
        messageList.addView(spacer, LinearLayout.LayoutParams(1, dp(110)))
        val greeting = TextView(this).apply {
            text = "What can I help you with?"
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(textColor)
            gravity = Gravity.CENTER
        }
        messageList.addView(greeting, LinearLayout.LayoutParams(-1, -2))
        val subtitle = TextView(this).apply {
            text = "Ask a question or give me a task."
            textSize = 14f
            setTextColor(mutedColor)
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, dp(22))
        }
        messageList.addView(subtitle)
        val suggestions = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        suggestions.addView(suggestion("Explain a difficult topic", "Explain how the nervous system works."))
        suggestions.addView(suggestion("Organize my thoughts", "Help me turn these ideas into a plan."))
        messageList.addView(suggestions)
    }

    private fun suggestion(label: String, prompt: String): View {
        val item = TextView(this).apply {
            text = "✧  $label"
            textSize = 14f
            setTextColor(textColor)
            background = rounded(panelColor, 16)
            setPadding(dp(14), dp(15), dp(14), dp(15))
            setOnClickListener { input.setText(prompt); input.setSelection(input.text.length) }
        }
        return item.also {
            val params = LinearLayout.LayoutParams(-1, -2)
            params.bottomMargin = dp(9)
            it.layoutParams = params
        }
    }

    private fun sendMessage() {
        val message = input.text.toString().trim()
        if (message.isEmpty()) return
        if (messageCount == 0) messageList.removeAllViews()
        addMessage(message, true)
        input.text.clear()
        messageCount++
        addMessage(
            "I'm ready to help. This screen is the interface preview; the real AI connection and task execution are the next milestone.",
            false
        )
    }

    private fun addMessage(message: String, fromUser: Boolean) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = if (fromUser) Gravity.END else Gravity.START
            setPadding(0, dp(7), 0, dp(7))
        }
        val bubble = TextView(this).apply {
            text = message
            textSize = 15f
            setTextColor(textColor)
            setLineSpacing(dp(3).toFloat(), 1f)
            background = rounded(if (fromUser) Color.rgb(55, 65, 81) else panelColor, 18)
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        row.addView(bubble, LinearLayout.LayoutParams(
            if (fromUser) dp(286) else -1, -2
        ))
        messageList.addView(row, LinearLayout.LayoutParams(-1, -2))
    }

    private fun startNewChat() {
        messageCount = 0
        showWelcome()
        input.setText("")
        statusLabel.text = "New chat · Previous conversations are not deleted"
    }

    private fun showSection(title: String, description: String) {
        messageList.removeAllViews()
        val heading = TextView(this).apply {
            text = title
            textSize = 25f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(textColor)
        }
        val body = TextView(this).apply {
            text = description
            textSize = 14f
            setTextColor(mutedColor)
            setPadding(0, dp(12), 0, 0)
        }
        messageList.addView(heading)
        messageList.addView(body)
    }

    private fun showSettings() {
        AlertDialog.Builder(this)
            .setTitle("Robot size")
            .setMessage("Choose how large the floating companion appears.")
            .setItems(arrayOf("Small", "Medium", "Large")) { _, which ->
                val size = when (which) { 0 -> 68; 1 -> 88; else -> 112 }
                startService(Intent(this, FloatingRobotService::class.java).apply {
                    action = FloatingRobotService.ACTION_RESIZE_ROBOT
                    putExtra(FloatingRobotService.EXTRA_ROBOT_SIZE_DP, size)
                })
                Toast.makeText(this, "Robot size updated", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun drawerItem(label: String, action: () -> Unit): TextView =
        TextView(this).apply {
            text = label
            textSize = 15f
            setTextColor(textColor)
            setPadding(dp(10), dp(14), dp(10), dp(14))
            background = rounded(Color.TRANSPARENT, 12)
            setOnClickListener { action() }
        }

    private fun toggleDrawer() {
        if (drawerOpen) closeDrawer() else {
            drawerOpen = true
            drawer.visibility = View.VISIBLE
        }
    }

    private fun closeDrawer() {
        drawerOpen = false
        drawer.visibility = View.GONE
    }

    private fun textButton(label: String, size: Int) = TextView(this).apply {
        text = label
        textSize = size.toFloat()
        setTextColor(textColor)
        gravity = Gravity.CENTER
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onResume() {
        super.onResume()
        isWorkspaceVisible = true
    }

    override fun onPause() {
        isWorkspaceVisible = false
        super.onPause()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(EXTRA_START_NEW_CHAT, false)) {
            startNewChat()
            intent.removeExtra(EXTRA_START_NEW_CHAT)
        }
    }

    companion object {
        const val EXTRA_START_NEW_CHAT = "com.kingdynasty.pocketbot.START_NEW_CHAT"
        @Volatile var isWorkspaceVisible: Boolean = false
            private set
    }
}
