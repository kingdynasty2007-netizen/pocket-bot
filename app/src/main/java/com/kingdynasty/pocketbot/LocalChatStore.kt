// Purpose: Persists Pocket Bot conversations locally on the device.
// Responsibility: Encrypts recent chat transcripts and supports restoring or deleting conversations.
package com.kingdynasty.pocketbot

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import org.json.JSONArray
import org.json.JSONObject

data class LocalChatRecord(val id: String, val title: String, val messages: List<Pair<String, String>>, val updatedAt: Long)

class LocalChatStore(context: Context) {
    private val preferences = EncryptedSharedPreferences.create(
        context,
        "pocket_bot_local_chats",
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    @Synchronized
    fun all(): List<LocalChatRecord> {
        val source = JSONArray(preferences.getString(KEY_CHATS, "[]") ?: "[]")
        return (0 until source.length()).mapNotNull { index ->
            val item = source.optJSONObject(index) ?: return@mapNotNull null
            val messagesJson = item.optJSONArray("messages") ?: JSONArray()
            val messages = (0 until messagesJson.length()).mapNotNull { messageIndex ->
                val message = messagesJson.optJSONObject(messageIndex) ?: return@mapNotNull null
                val role = message.optString("role")
                val text = message.optString("content")
                if (role.isNotBlank() && text.isNotBlank()) role to text else null
            }
            LocalChatRecord(item.optString("id"), item.optString("title"), messages, item.optLong("updatedAt"))
        }.sortedByDescending { it.updatedAt }
    }

    @Synchronized
    fun save(id: String, messages: List<Pair<String, String>>) {
        if (id.isBlank() || messages.isEmpty()) return
        val firstUser = messages.firstOrNull { it.first == "user" }?.second.orEmpty()
        val record = JSONObject()
            .put("id", id)
            .put("title", firstUser.take(80).ifBlank { "New chat" })
            .put("updatedAt", System.currentTimeMillis())
        val values = JSONArray()
        messages.filter { it.second.isNotBlank() }.forEach { (role, content) ->
            values.put(JSONObject().put("role", role).put("content", content))
        }
        record.put("messages", values)
        val updated = all().filterNot { it.id == id }.toMutableList()
        val packed = JSONArray().put(record)
        updated.take(MAX_CHATS - 1).forEach { old ->
            val oldMessages = JSONArray()
            old.messages.forEach { (role, text) -> oldMessages.put(JSONObject().put("role", role).put("content", text)) }
            packed.put(JSONObject().put("id", old.id).put("title", old.title).put("updatedAt", old.updatedAt).put("messages", oldMessages))
        }
        preferences.edit().putString(KEY_CHATS, packed.toString()).apply()
    }

    @Synchronized
    fun delete(id: String) {
        val kept = all().filterNot { it.id == id }
        val values = JSONArray()
        kept.forEach { chat ->
            val messages = JSONArray()
            chat.messages.forEach { (role, text) -> messages.put(JSONObject().put("role", role).put("content", text)) }
            values.put(JSONObject().put("id", chat.id).put("title", chat.title).put("updatedAt", chat.updatedAt).put("messages", messages))
        }
        preferences.edit().putString(KEY_CHATS, values.toString()).apply()
    }

    companion object {
        private const val KEY_CHATS = "recent_chats"
        private const val MAX_CHATS = 30
    }
}
