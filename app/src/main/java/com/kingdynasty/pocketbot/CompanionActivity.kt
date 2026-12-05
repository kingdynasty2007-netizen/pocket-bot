// Purpose: Hosts Pocket Bot's complete native Android interface preview.
// Responsibility: Renders chat, activity, library, tools, settings, task details, approvals, and navigation.
package com.kingdynasty.pocketbot

import android.app.Activity
import android.app.AlertDialog
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import okhttp3.Call

class CompanionActivity : Activity() {
    private lateinit var root: FrameLayout
    private lateinit var page: LinearLayout
    private lateinit var body: LinearLayout
    private lateinit var drawer: LinearLayout
    private lateinit var navBar: LinearLayout
    private lateinit var status: TextView
    private lateinit var composer: EditText
    private lateinit var sendButton: TextView
    private lateinit var chatScroll: ScrollView
    private val conversationMessages = mutableListOf<Pair<String, String>>()
    private val copyButtons = mutableMapOf<TextView, TextView>()
    private var conversationId: String? = null
    private var localConversationKey: String? = null
    private var activeCall: Call? = null
    private var drawerOpen = false
    private var messageCount = 0
    private var currentSection = SECTION_HOME

    // Light monochrome palette: white canvas, near-black text, and soft neutral surfaces.
    private val bg = Color.WHITE
    private val panel = Color.rgb(248, 248, 248)
    private val panelAlt = Color.rgb(242, 242, 242)
    private val ink = Color.rgb(20, 20, 20)
    private val muted = Color.rgb(105, 105, 105)
    private val blue = Color.rgb(20, 20, 20)
    private val violet = Color.rgb(20, 20, 20)
    private val green = Color.rgb(75, 75, 75)
    private val amber = Color.rgb(75, 75, 75)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.WHITE
        window.navigationBarColor = Color.WHITE
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        } else if (android.os.Build.VERSION.SDK_INT >= 23) {
            window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        }
        render(SECTION_HOME)
        if (intent.getBooleanExtra(EXTRA_START_NEW_CHAT, false)) {
            startNewChat()
            intent.removeExtra(EXTRA_START_NEW_CHAT)
        } else {
            restoreLatestChat()
        }
    }

    private fun render(section: String) {
        currentSection = section
        root = FrameLayout(this).apply { setBackgroundColor(bg) }
        page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }
        page.addView(buildHeader(section))
        chatScroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
        }
        body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(14), dp(18), dp(24))
        }
        chatScroll.addView(body)
        page.addView(chatScroll, LinearLayout.LayoutParams(-1, 0, 1f))
        if (section == SECTION_HOME) page.addView(buildComposer())
        page.addView(buildBottomNav(section))
        root.addView(page, FrameLayout.LayoutParams(-1, -1))
        drawer = buildDrawer()
        root.addView(drawer, FrameLayout.LayoutParams(dp(292), -1, Gravity.START))
        drawer.visibility = View.GONE
        setContentView(root)
        when (section) {
            SECTION_HOME -> showHome()
            SECTION_ACTIVITY -> showActivity()
            SECTION_LIBRARY -> showLibrary()
            SECTION_TOOLS -> showTools()
            SECTION_SETTINGS -> showSettings()
            SECTION_TASK -> showTaskDetails()
            SECTION_FILES -> showFiles()
            SECTION_MODELS -> showModels()
            SECTION_MEMORY -> showMemory()
        }
    }

    private fun buildHeader(section: String): View {
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }
        val menu = actionText("☰", 24) { toggleDrawer() }
        header.addView(menu, LinearLayout.LayoutParams(dp(42), dp(46)))
        val heading = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val title = TextView(this).apply {
            text = if (section == SECTION_HOME) "Pocket Bot" else section
            textSize = 18f
            setTextColor(ink)
            typeface = Typeface.DEFAULT_BOLD
        }
        val subtitle = TextView(this).apply {
            text = "Ready"
            textSize = 10f
            setTextColor(green)
        }
        heading.addView(title)
        heading.addView(subtitle)
        header.addView(heading, LinearLayout.LayoutParams(0, -2, 1f))
        if (section == SECTION_HOME) {
            header.addView(chip(AiSettingsStore(this).read().model.ifBlank { "Choose model" } + "  ⌄", violet) { showModelsScreen() })
            header.addView(actionText("＋", 27) { startNewChat() }, LinearLayout.LayoutParams(dp(42), dp(46)))
        } else {
            header.addView(actionText("⌕", 25) {
                Toast.makeText(this, "Search is part of the next interaction pass.", Toast.LENGTH_SHORT).show()
            }, LinearLayout.LayoutParams(dp(42), dp(46)))
        }
        return header
    }

    private fun showHome() {
        // Responsive equal-width suggestion grid with natural-height cards.
        body.setPadding(dp(16), dp(18), dp(16), dp(20))
        body.gravity = Gravity.TOP
        body.addView(label("Good to see you.", 25, true, Gravity.START), matchBottom(dp(3)))
        body.addView(label("What would you like to work on today?", 14, false, Gravity.START, muted), matchBottom(dp(18)))
        body.addView(infoCard("Pocket Bot is connected", "Ask a question, explore an idea, or continue your work.", "✦"))
        val grid = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val suggestions = listOf(
            listOf("Explain a topic" to "Break down something difficult.", "Summarise a document" to "Get the important points."),
            listOf("Organise my files" to "Review and organise documents.", "Create a reminder" to "Remember something important.")
        )
        suggestions.forEachIndexed { rowIndex, cells ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.TOP }
            cells.forEachIndexed { cellIndex, item ->
                val params = LinearLayout.LayoutParams(0, -2, 1f).apply { if (cellIndex == 0) rightMargin = dp(6) else leftMargin = dp(6) }
                row.addView(promptTile(item.first, item.second), params)
            }
            grid.addView(row, LinearLayout.LayoutParams(-1, -2).apply { if (rowIndex == 0) bottomMargin = dp(12) })
        }
        body.addView(grid, matchBottom(dp(22)))
        body.addView(label("Recent activity", 13, true, Gravity.START), matchBottom(dp(4)))
        body.addView(label("Your recent activity will appear here.", 12, false, Gravity.START, muted))
    }

    private fun buildComposer(): View {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(panelAlt, 28)
            setPadding(dp(12), dp(4), dp(5), dp(4))
        }
        row.addView(actionText("＋", 23) {
            AlertDialog.Builder(this).setTitle("Attach").setItems(arrayOf("File", "Image", "Document")) { _, which ->
                Toast.makeText(this, arrayOf("File picker", "Image picker", "Document picker")[which] + " will be connected later.", Toast.LENGTH_SHORT).show()
            }.show()
        }, LinearLayout.LayoutParams(dp(34), dp(44)))
        composer = EditText(this).apply {
            hint = "Message Pocket Bot…"
            setHintTextColor(muted)
            setTextColor(ink)
            textSize = 14f
            background = null
            minLines = 1
            maxLines = 4
            imeOptions = EditorInfo.IME_ACTION_SEND
            setPadding(dp(5), dp(8), dp(5), dp(8))
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_SEND) { sendMessage(); true } else false
            }
        }
        row.addView(composer, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(actionText("◉", 18) {
            Toast.makeText(this, "Voice input will be connected in a later milestone.", Toast.LENGTH_SHORT).show()
        }, LinearLayout.LayoutParams(dp(38), dp(44)))
        sendButton = actionText("➤", 21, violet) { sendMessage() }
        row.addView(sendButton, LinearLayout.LayoutParams(dp(42), dp(44)))
        outer.addView(row)
        status = label("Connect your backend in Settings → AI providers & models to start chatting.", 10, false, Gravity.CENTER, muted)
        outer.addView(status)
        return outer
    }

    private fun sendMessage() {
        if (activeCall != null) {
            activeCall?.cancel()
            activeCall = null
            status.text = "Generation stopped."
            sendButton.text = "➤"
            sendButton.isEnabled = true
            return
        }
        val value = composer.text.toString().trim()
        if (value.isEmpty()) return

        val settings = AiSettingsStore(this).read()
        if (settings.baseUrl.isBlank() || settings.accessToken.isBlank() ||
            (settings.credentialMode == "byok" && settings.byokKey.isBlank())) {
            AlertDialog.Builder(this)
                .setTitle("Connect Pocket Bot")
                .setMessage("Configure your backend URL, access token and provider credentials before sending a message.")
                .setNegativeButton("Not now", null)
                .setPositiveButton("Configure") { _, _ ->
                    startActivity(Intent(this, AiSettingsActivity::class.java))
                }
                .show()
            return
        }

        val manager = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        manager.hideSoftInputFromWindow(composer.windowToken, 0)
        composer.setText("")
        conversationMessages.add("user" to value)
        if (localConversationKey == null) localConversationKey = "local-" + UUID.randomUUID().toString()
        LocalChatStore(this).save(localConversationKey!!, conversationMessages)
        messageCount++

        if (conversationMessages.size == 1) body.removeAllViews()
        addChatBubble("You", value)
        val assistantBubble = addChatBubble("Pocket Bot", "Thinking…")
        conversationMessages.add("assistant" to "")
        val assistantIndex = conversationMessages.lastIndex
        val responseText = StringBuilder()
        status.text = "Connecting to your AI provider…"
        sendButton.text = "■"

        val memoryContext = LocalMemoryStore(this).all().map { "system" to "User-approved memory: $it" }
        val requestMessages = listOf("system" to DeviceContext.summary(this)) + memoryContext + conversationMessages.dropLast(1).toList()
        activeCall = AiApiClient().stream(
            settings,
            requestMessages,
            conversationId,
            onStart = { id ->
                runOnUiThread {
                    conversationId = id
                    localConversationKey?.takeIf { it.startsWith("local-") }?.let { LocalChatStore(this@CompanionActivity).delete(it) }
                    localConversationKey = id
                    LocalChatStore(this@CompanionActivity).save(id, conversationMessages)
                    status.text = "Pocket Bot is responding…"
                }
            },
            onDelta = { delta ->
                runOnUiThread {
                    responseText.append(delta)
                    assistantBubble.text = responseText.toString()
                    copyButtons[assistantBubble]?.visibility = View.VISIBLE
                    conversationMessages[assistantIndex] = "assistant" to responseText.toString()
                    chatScroll.post { chatScroll.fullScroll(View.FOCUS_DOWN) }
                }
            },
            onError = { message ->
                runOnUiThread {
                    assistantBubble.text = if (responseText.isEmpty()) "Error: " + message else responseText.toString()
                    if (responseText.isEmpty()) conversationMessages.removeAt(assistantIndex)
                    activeCall = null
                    sendButton.text = "➤"
                    status.text = message
                }
            },
            onComplete = {
                runOnUiThread {
                    activeCall = null
                    sendButton.text = "➤"
                    status.text = "Response complete."
                    localConversationKey?.let { LocalChatStore(this@CompanionActivity).save(it, conversationMessages) }
                    if (responseText.isNotBlank()) copyButtons[assistantBubble]?.visibility = View.VISIBLE
                    chatScroll.post { chatScroll.fullScroll(View.FOCUS_DOWN) }
                }
            }
        )
        chatScroll.post { chatScroll.fullScroll(View.FOCUS_DOWN) }
    }

    private fun addChatBubble(author: String, message: String): TextView {
        val bubble = TextView(this).apply {
            text = if (message.isBlank()) author else author + "\n" + message
            textSize = 14f
            setTextColor(ink)
            background = rounded(if (author == "You") panelAlt else panel, 16)
            setPadding(dp(14), dp(11), dp(14), dp(11))
        }
        val wrapper = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        wrapper.addView(bubble, LinearLayout.LayoutParams(-1, -2))
        if (author == "Pocket Bot") {
            val copy = actionText("Copy response", 12, muted) {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("Pocket Bot response", bubble.text.toString().removePrefix("Pocket Bot\\n")))
                Toast.makeText(this, "Response copied.", Toast.LENGTH_SHORT).show()
            }.apply {
                gravity = Gravity.END or Gravity.CENTER_VERTICAL
                visibility = View.GONE
                setPadding(dp(8), dp(6), dp(8), dp(6))
            }
            wrapper.addView(copy, LinearLayout.LayoutParams(-1, -2))
            copyButtons[bubble] = copy
        }
        body.addView(wrapper, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(10)
            if (author == "You") leftMargin = dp(28) else rightMargin = dp(28)
        })
        return bubble
    }

    override fun onDestroy() {
        activeCall?.cancel()
        activeCall = null
        super.onDestroy()
    }

    private fun showActivity() {
        body.addView(label("Your work, in one place", 21, true))
        body.addView(label("Track agent tasks and review important actions.", 13, false, Gravity.START, muted))
        body.addView(chip("RUNNING  0     ·     AWAITING APPROVAL  0     ·     COMPLETED", blue) {})
        body.addView(infoCard("No running tasks", "When Pocket Bot starts working, progress and steps will appear here.", "◷"))
        body.addView(sectionTitle("Recent activity"))
        body.addView(infoCard("Nothing here yet", "Completed and failed tasks will be saved in this timeline.", "✓"))
        body.addView(sectionTitle("Task controls"))
        body.addView(actionCard("View task details", "Inspect steps, tools, results and duration.", "→") { render(SECTION_TASK) })
        body.addView(actionCard("Review pending approvals", "Sensitive actions wait for your permission.", "✓") { showApprovalDialog() })
    }

    private fun showLibrary() {
        body.addView(label("Your knowledge hub", 21, true))
        body.addView(label("Keep notes, memories, documents and project knowledge together.", 13, false, Gravity.START, muted))
        body.addView(actionCard("＋  New note", "Create a note for ideas, study material or plans.", "→") {
            AlertDialog.Builder(this).setTitle("New note").setMessage("Note editor will be connected in the next implementation pass.").setPositiveButton("OK", null).show()
        })
        body.addView(sectionTitle("YOUR LIBRARY"))
        body.addView(actionCard("▤  Notes", "Create, edit, search and organise notes.", "→") { showPlaceholder("Notes", "Your notes will appear here.") })
        body.addView(actionCard("✧  Memories", "Review what Pocket Bot is allowed to remember.", "→") { render(SECTION_MEMORY) })
        body.addView(actionCard("▣  Knowledge & documents", "Saved documents and extracted information.", "→") { showPlaceholder("Knowledge", "Your saved documents will appear here.") })
        body.addView(actionCard("◇  Projects", "Keep project context and environment facts together.", "→") { showPlaceholder("Projects", "Your saved projects will appear here.") })
        body.addView(actionCard("◷  Saved chats", "Return to conversations you want to keep.", "→") { showPlaceholder("Saved chats", "Saved conversations will appear here.") })
    }

    private fun showTools() {
        body.addView(label("Tools", 21, true))
        body.addView(label("Choose what Pocket Bot can work with. Tools can also be requested directly in chat.", 13, false, Gravity.START, muted))
        body.addView(actionCard("▣  Device information", "Current time, battery, charging and network status.", "→") { AlertDialog.Builder(this).setTitle("Device information").setMessage(DeviceContext.summary(this)).setPositiveButton("Close", null).show() })
        body.addView(actionCard("▤  Files & documents", "Browse, read, write, move and organise files.", "→") { render(SECTION_FILES) })
        body.addView(actionCard("◎  Network diagnostics", "Check whether this phone can reach your Pocket Bot backend.", "→") { runNetworkDiagnostics() })
        body.addView(actionCard("◎  Internet & search", "Search the web and research information.", "→") { showPlaceholder("Internet & search", "Web search and browser tools will be configured here.") })
        body.addView(actionCard("⌘  Integrations", "Connect GitHub, databases and MCP tools.", "→") { showPlaceholder("Integrations", "Connected services and permissions will appear here.") })
        body.addView(actionCard("◷  Create a reminder", "Schedule a local notification on this phone.", "→") { scheduleReminderDialog() })
        body.addView(actionCard("⌁  Code sandbox", "Run code in a controlled environment.", "→") { showPlaceholder("Code sandbox", "The execution environment will be connected later.") })
    }

    private fun showSettings() {
        body.addView(label("Make Pocket Bot yours", 21, true))
        body.addView(label("Configure the assistant, models, memory and app permissions.", 13, false, Gravity.START, muted))
        body.addView(actionCard("◈  AI providers & models", "Choose provider, model and generation settings.", "→") { render(SECTION_MODELS) })
        body.addView(actionCard("☺  Personality", "Set assistant tone and behaviour.", "→") { showPlaceholder("Personality", "Personas and assistant behaviour settings will appear here.") })
        body.addView(actionCard("♫  Voice", "Speech output and voice input preferences.", "→") { showPlaceholder("Voice", "Voice settings will appear here.") })
        body.addView(actionCard("✧  Memory", "Review, edit and control saved memories.", "→") { render(SECTION_MEMORY) })
        body.addView(actionCard("♧  App permissions", "Manage access granted to Pocket Bot.", "→") { showPlaceholder("Permissions", "Android permissions and in-app approvals will be managed here.") })
        body.addView(actionCard("◐  Appearance", "Theme, accent colour and companion appearance.", "→") { showAppearanceDialog() })
        body.addView(actionCard("⌑  Privacy & security", "Data access, confirmations and secure settings.", "→") { showPlaceholder("Privacy & security", "Privacy controls will be added before backend integrations.") })
        body.addView(actionCard("🤖  Floating companion", "Robot size and companion behaviour.", "→") { showRobotSizeDialog() })
    }

    private fun showTaskDetails() {
        body.addView(label("Organise Downloads", 21, true))
        body.addView(chip("PREVIEW TASK  ·  NOT RUNNING", amber) {})
        body.addView(infoCard("Task progress", "This screen will show each step, tools used, files accessed and the final result.", "◷"))
        body.addView(sectionTitle("STEPS"))
        listStep("Scan selected files", false)
        listStep("Identify duplicate files", false)
        listStep("Show proposed organisation", false)
        listStep("Wait for your approval", false)
        body.addView(actionCard("Review proposed changes", "Inspect actions before anything is modified.", "→") { showApprovalDialog() })
        body.addView(actionCard("Cancel task", "Stop an active operation.", "×") { Toast.makeText(this, "No task is running in this preview.", Toast.LENGTH_SHORT).show() })
    }

    private fun showFiles() {
        body.addView(label("Files & documents", 21, true))
        body.addView(label("A preview of the file workspace. Real file access will use Android's document picker and permissions.", 13, false, Gravity.START, muted))
        body.addView(infoCard("Internal storage", "Browse folders and choose which files Pocket Bot can access.", "▤"))
        listFile("Documents", "12 items")
        listFile("Downloads", "8 items")
        listFile("Pictures", "24 items")
        listFile("Music", "0 items")
        listFile("Pocket Bot", "Project workspace")
        body.addView(actionCard("＋  Choose files", "Select files using Android's system picker.", "→") {
            Toast.makeText(this, "Android file picker will be connected later.", Toast.LENGTH_SHORT).show()
        })
    }

    private fun showModels() {
        body.addView(label("AI providers & models", 21, true))
        body.addView(label("Cloud providers only. Local GGUF models are not part of the selected scope.", 13, false, Gravity.START, muted))
        listModel("OpenAI", "Connect API key to use supported models", "◉")
        listModel("Google Gemini", "Connect API key to use Gemini models", "✦")
        listModel("Anthropic", "Connect API key to use Claude models", "◈")
        listModel("OpenAI-compatible", "Configure a compatible API endpoint", "⌘")
        body.addView(infoCard("Model parameters", "Temperature, response length, streaming and generation speed will be configured here.", "⚙"))
        body.addView(actionCard("Configure AI connection", "Set backend URL, access token, provider, model and Managed/BYOK mode.", "→") {
            startActivity(Intent(this, AiSettingsActivity::class.java))
        })
    }

    private fun showMemory() {
        val store = LocalMemoryStore(this)
        val memories = store.all()
        body.addView(label("Memory controls", 21, true))
        body.addView(label("Memories are encrypted and stored on this phone. Only saved memories are added to future AI prompts.", 13, false, Gravity.START, muted))
        body.addView(infoCard("Saved memories", "${memories.size} of 50 memory slots used.", "✧"))
        body.addView(actionCard("＋  Add a memory", "Save a preference, fact or project detail for future chats.", "→") { addMemoryDialog() })
        if (memories.isEmpty()) {
            body.addView(infoCard("Nothing saved yet", "Add something you want Pocket Bot to remember across conversations.", "○"))
        } else {
            body.addView(sectionTitle("ON THIS DEVICE"))
            memories.forEach { memory ->
                body.addView(actionCard(memory, "Tap to remove this memory.", "×") {
                    AlertDialog.Builder(this).setTitle("Delete memory?")
                        .setMessage(memory).setNegativeButton("Cancel", null)
                        .setPositiveButton("Delete") { _, _ -> store.remove(memory); render(SECTION_MEMORY) }.show()
                })
            }
            body.addView(actionCard("Delete all memories", "Permanently clear all locally saved memories.", "×") {
                AlertDialog.Builder(this).setTitle("Delete all memories?")
                    .setMessage("This cannot be undone.").setNegativeButton("Cancel", null)
                    .setPositiveButton("Delete all") { _, _ -> store.clear(); render(SECTION_MEMORY) }.show()
            })
        }
    }

    private fun addMemoryDialog() {
        val input = EditText(this).apply {
            hint = "Example: I prefer explanations in simple English."
            setTextColor(ink)
            setPadding(dp(12), dp(10), dp(12), dp(10))
        }
        AlertDialog.Builder(this).setTitle("Add a memory")
            .setMessage("Save only information you want Pocket Bot to use in future conversations.")
            .setView(input).setNegativeButton("Cancel", null)
            .setPositiveButton("Save") { _, _ ->
                val value = input.text.toString().trim()
                if (value.isNotBlank()) {
                    LocalMemoryStore(this).add(value)
                    render(SECTION_MEMORY)
                }
            }.show()
    }

    private fun buildBottomNav(selected: String): View {
        navBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.WHITE)
            setPadding(dp(4), dp(5), dp(4), dp(7))
        }
        val items = listOf(
            Triple("⌂", "Home", SECTION_HOME),
            Triple("◷", "Activity", SECTION_ACTIVITY),
            Triple("▤", "Library", SECTION_LIBRARY),
            Triple("⌘", "Tools", SECTION_TOOLS),
            Triple("⚙", "Settings", SECTION_SETTINGS)
        )
        items.forEach { item ->
            val active = selected == item.third
            val cell = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(0, dp(5), 0, dp(3))
                setOnClickListener { render(item.third) }
            }
            cell.addView(label(item.first, 21, true, Gravity.CENTER, if (active) blue else muted))
            cell.addView(label(item.second, 10, active, Gravity.CENTER, if (active) blue else muted))
            navBar.addView(cell, LinearLayout.LayoutParams(0, dp(48), 1f))
        }
        return navBar
    }

    private fun buildDrawer(): LinearLayout {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(250, 250, 250))
            setPadding(dp(16), dp(34), dp(16), dp(18))
            elevation = dp(16).toFloat()
        }
        panel.addView(actionCard("×  Close menu", "Return to your workspace.", "×") { closeDrawer() })
        panel.addView(label("Pocket Bot", 22, true))
        panel.addView(label("Your AI companion", 12, false, Gravity.START, muted), matchBottom(dp(22)))
        panel.addView(actionCard("＋  New chat", "Start a fresh conversation.", "→") { closeDrawer(); startNewChat() })
        panel.addView(actionCard("⌕  Search chats", "Find a previous conversation.", "→") { closeDrawer(); showPlaceholder("Search chats", "Conversation search will be connected when history storage is implemented.") })
        panel.addView(sectionTitle("RECENT CHATS"))
        LocalChatStore(this).all().take(6).forEach { chat ->
            panel.addView(actionCard(chat.title.ifBlank { "Untitled chat" }, chat.messages.size.toString() + " messages", "›") {
                closeDrawer()
                loadChat(chat)
            })
        }
        panel.addView(sectionTitle("WORKSPACE"))
        panel.addView(drawerItem("⌂   Home", SECTION_HOME))
        panel.addView(drawerItem("◷   Activity", SECTION_ACTIVITY))
        panel.addView(drawerItem("▤   Library", SECTION_LIBRARY))
        panel.addView(drawerItem("⌘   Tools", SECTION_TOOLS))
        panel.addView(drawerItem("⚙   Settings", SECTION_SETTINGS))
        val spacer = View(this)
        panel.addView(spacer, LinearLayout.LayoutParams(1, 0, 1f))
        panel.addView(label("Pocket Bot · UI preview", 10, false, Gravity.START, muted))
        return panel
    }

    private fun drawerItem(title: String, destination: String): View =
        actionCard(title, "", "›") { closeDrawer(); render(destination) }

    private fun promptTile(title: String, description: String): View {
        val tile = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP
            minimumHeight = dp(112)
            background = rounded(panel, 16)
            setPadding(dp(12), dp(12), dp(12), dp(12))
            isClickable = true
            isFocusable = true
            setOnClickListener { composer.setText(description); composer.setSelection(composer.text.length) }
        }
        tile.addView(label(title, 14, true).apply { maxLines = 2 })
        tile.addView(label(description, 12, false, Gravity.START, muted).apply { maxLines = 3; setPadding(dp(2), dp(6), dp(2), 0) })
        return tile
    }

    private fun infoCard(title: String, description: String, icon: String): View {
        val card = card()
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        row.addView(label(icon, 25, true, Gravity.CENTER, blue), LinearLayout.LayoutParams(dp(42), dp(48)))
        val stack = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        stack.addView(label(title, 15, true))
        stack.addView(label(description, 12, false, Gravity.START, muted))
        row.addView(stack, LinearLayout.LayoutParams(0, -2, 1f))
        card.addView(row)
        return card.also { it.layoutParams = matchBottom(dp(10)) }
    }

    private fun actionCard(title: String, description: String, trailing: String, action: () -> Unit): View {
        val card = card()
        card.orientation = LinearLayout.HORIZONTAL
        card.gravity = Gravity.CENTER_VERTICAL
        val stack = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        stack.addView(label(title, 14, true))
        if (description.isNotEmpty()) stack.addView(label(description, 11, false, Gravity.START, muted))
        card.addView(stack, LinearLayout.LayoutParams(0, -2, 1f))
        card.addView(label(trailing, 20, true, Gravity.CENTER, blue), LinearLayout.LayoutParams(dp(28), dp(36)))
        card.setOnClickListener { action() }
        return card.also { it.layoutParams = matchBottom(dp(9)) }
    }

    private fun listStep(title: String, done: Boolean) {
        body.addView(infoCard(title, if (done) "Completed" else "Waiting", if (done) "✓" else "○"))
    }

    private fun listFile(title: String, detail: String) {
        body.addView(actionCard("📁  $title", detail, "›") {
            showPlaceholder(title, "Folder contents will appear after file access is connected.")
        })
    }

    private fun listModel(title: String, description: String, icon: String) {
        body.addView(infoCard(title, description, icon))
    }

    private fun sectionTitle(value: String): View =
        label(value, 11, true, Gravity.START, muted).also { it.setPadding(0, dp(14), 0, dp(8)) }

    private fun label(
        value: String,
        size: Int,
        bold: Boolean,
        gravity: Int = Gravity.START,
        color: Int = ink
    ): TextView = TextView(this).apply {
        text = value
        textSize = size.toFloat()
        setTextColor(color)
        this.gravity = gravity
        if (bold) typeface = Typeface.DEFAULT_BOLD
        setPadding(dp(2), dp(3), dp(2), dp(3))
    }

    private fun chip(value: String, tint: Int, action: () -> Unit): View =
        TextView(this).apply {
            text = value
            textSize = 10f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(tint)
            gravity = Gravity.CENTER
            background = rounded(panelAlt, 18)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setOnClickListener { action() }
            layoutParams = matchBottom(dp(12))
        }

    private fun actionText(value: String, size: Int, tint: Int = ink, action: () -> Unit): TextView =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(tint)
            gravity = Gravity.CENTER
            setOnClickListener { action() }
        }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(panel, 20)
        setPadding(dp(14), dp(12), dp(14), dp(12))
        elevation = dp(2).toFloat()
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(1), Color.rgb(225, 225, 225))
    }

    private fun matchBottom(bottom: Int): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = bottom }

    private fun toggleDrawer() {
        drawerOpen = !drawerOpen
        drawer.visibility = if (drawerOpen) View.VISIBLE else View.GONE
    }

    private fun closeDrawer() {
        drawerOpen = false
        drawer.visibility = View.GONE
    }

    @Deprecated("Use the system back dispatcher")
    override fun onBackPressed() {
        if (drawerOpen) closeDrawer() else super.onBackPressed()
    }

    private fun startNewChat() {
        activeCall?.cancel()
        activeCall = null
        localConversationKey?.let { LocalChatStore(this).save(it, conversationMessages) }
        conversationMessages.clear()
        copyButtons.clear()
        conversationId = null
        localConversationKey = null
        messageCount = 0
        render(SECTION_HOME)
        status.text = "New chat · Previous conversations are not deleted"
    }

    private fun restoreLatestChat() {
        val latest = LocalChatStore(this).all().firstOrNull() ?: return
        loadChat(latest)
    }

    private fun loadChat(chat: LocalChatRecord) {
        activeCall?.cancel()
        activeCall = null
        conversationMessages.clear()
        conversationMessages.addAll(chat.messages)
        conversationId = chat.id.takeUnless { it.startsWith("local-") }
        localConversationKey = chat.id
        copyButtons.clear()
        render(SECTION_HOME)
        body.removeAllViews()
        chat.messages.forEach { (role, content) ->
            val bubble = addChatBubble(if (role == "user") "You" else "Pocket Bot", content)
            if (role == "assistant") copyButtons[bubble]?.visibility = View.VISIBLE
        }
        status.text = "Restored conversation · Saved on this device"
        chatScroll.post { chatScroll.fullScroll(View.FOCUS_DOWN) }
    }

    private fun runNetworkDiagnostics() {
        val settings = AiSettingsStore(this).read()
        if (settings.baseUrl.isBlank()) {
            showPlaceholder("Network diagnostics", "Add your backend URL in AI connection settings first.")
            return
        }
        Toast.makeText(this, "Checking backend connection…", Toast.LENGTH_SHORT).show()
        Thread {
            val result = try {
                val connection = (URL(settings.baseUrl.trim().trimEnd('/') + "/health").openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10000
                    readTimeout = 10000
                }
                val code = connection.responseCode
                connection.disconnect()
                if (code in 200..299) "Backend reachable (HTTP $code). Your phone can reach the Pocket Bot server."
                else "Backend responded with HTTP $code. Check the server deployment."
            } catch (error: Exception) {
                "Could not reach the backend: ${error.localizedMessage ?: "network error"}. Check your internet connection and backend URL."
            }
            runOnUiThread {
                AlertDialog.Builder(this).setTitle("Network diagnostics").setMessage(result)
                    .setPositiveButton("OK", null).show()
            }
        }.start()
    }

    private fun scheduleReminderDialog() {
        val titleInput = EditText(this).apply {
            hint = "What should Pocket Bot remind you about?"
            setTextColor(ink)
        }
        val minutesInput = EditText(this).apply {
            hint = "Minutes from now (e.g. 30)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setTextColor(ink)
        }
        val fields = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), 0)
            addView(titleInput, matchBottom(dp(8)))
            addView(minutesInput, matchBottom(dp(4)))
        }
        AlertDialog.Builder(this).setTitle("Create reminder").setView(fields)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Schedule") { _, _ ->
                val title = titleInput.text.toString().trim()
                val minutes = minutesInput.text.toString().toLongOrNull()
                if (title.isBlank() || minutes == null || minutes !in 1..10080) {
                    Toast.makeText(this, "Enter a reminder and a time between 1 minute and 7 days.", Toast.LENGTH_LONG).show()
                } else {
                    val intent = Intent(this, ReminderReceiver::class.java).putExtra(ReminderReceiver.EXTRA_TITLE, title)
                    val requestCode = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
                    val pending = PendingIntent.getBroadcast(
                        this, requestCode, intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    val alarm = getSystemService(Context.ALARM_SERVICE) as AlarmManager
                    alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, System.currentTimeMillis() + minutes * 60_000L, pending)
                    if (android.os.Build.VERSION.SDK_INT >= 33 &&
                        checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                        requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 4102)
                    }
                    Toast.makeText(this, "Reminder scheduled for $minutes minute(s) from now.", Toast.LENGTH_LONG).show()
                }
            }.show()
    }

    private fun showPlaceholder(title: String, description: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(description)
            .setPositiveButton("Got it", null)
            .show()
    }

    private fun showApprovalDialog() {
        AlertDialog.Builder(this)
            .setTitle("Approval required")
            .setMessage("Pocket Bot wants to modify files. You will see the exact proposed changes before anything is applied.")
            .setNegativeButton("Reject", null)
            .setPositiveButton("Review", null)
            .show()
    }

    private fun showAppearanceDialog() {
        AlertDialog.Builder(this)
            .setTitle("Appearance")
            .setItems(arrayOf("Dark · Black and white", "System default", "Light theme")) { _, choice ->
                Toast.makeText(this, "Appearance option selected: ${choice + 1}", Toast.LENGTH_SHORT).show()
            }.show()
    }

    private fun showRobotSizeDialog() {
        AlertDialog.Builder(this)
            .setTitle("Floating companion size")
            .setItems(arrayOf("Small", "Medium", "Large")) { _, which ->
                val size = when (which) { 0 -> 68; 1 -> 88; else -> 112 }
                startService(Intent(this, FloatingRobotService::class.java).apply {
                    action = FloatingRobotService.ACTION_RESIZE_ROBOT
                    putExtra(FloatingRobotService.EXTRA_ROBOT_SIZE_DP, size)
                })
            }.show()
    }

    private fun showModelsScreen() {
        AlertDialog.Builder(this)
            .setTitle("Choose model")
            .setItems(arrayOf("OpenAI", "Google Gemini", "Anthropic", "OpenAI-compatible")) { _, _ ->
                render(SECTION_MODELS)
            }.show()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    override fun onResume() {
        super.onResume()
        isWorkspaceVisible = true
        // Hide the overlay while the full workspace is visible.
        startService(Intent(this, FloatingRobotService::class.java).setAction(FloatingRobotService.ACTION_HIDE_OVERLAY))
    }

    override fun onStop() {
        isWorkspaceVisible = false
        // AI settings is a child screen of the workspace; never show the overlay above it.
        if (!AiSettingsActivity.isSettingsVisible) {
            startService(Intent(this, FloatingRobotService::class.java).setAction(FloatingRobotService.ACTION_SHOW_OVERLAY))
        }
        super.onStop()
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
        private const val SECTION_HOME = "Home"
        private const val SECTION_ACTIVITY = "Activity"
        private const val SECTION_LIBRARY = "Library"
        private const val SECTION_TOOLS = "Tools"
        private const val SECTION_SETTINGS = "Settings"
        private const val SECTION_TASK = "Task details"
        private const val SECTION_FILES = "Files & documents"
        private const val SECTION_MODELS = "AI providers & models"
        private const val SECTION_MEMORY = "Memory"
    }
}
