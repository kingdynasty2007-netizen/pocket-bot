// Purpose: Stores user-approved Pocket Bot memories on this Android device.
// Responsibility: Encrypts memory data at rest and exposes simple add, list, and delete operations.
package com.kingdynasty.pocketbot

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import org.json.JSONArray

class LocalMemoryStore(context: Context) {
    private val preferences = EncryptedSharedPreferences.create(
        context,
        "pocket_bot_local_memory",
        MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    @Synchronized
    fun all(): List<String> {
        val values = JSONArray(preferences.getString(KEY_MEMORIES, "[]") ?: "[]")
        return (0 until values.length()).mapNotNull { index ->
            values.optString(index).takeIf { it.isNotBlank() }
        }
    }

    @Synchronized
    fun add(memory: String) {
        val clean = memory.trim().take(500)
        if (clean.isBlank()) return
        val updated = (all().filterNot { it.equals(clean, ignoreCase = true) } + clean).takeLast(MAX_MEMORIES)
        save(updated)
    }

    @Synchronized
    fun remove(memory: String) {
        save(all().filterNot { it == memory })
    }

    @Synchronized
    fun clear() = save(emptyList())

    private fun save(items: List<String>) {
        val values = JSONArray()
        items.forEach(values::put)
        preferences.edit().putString(KEY_MEMORIES, values.toString()).apply()
    }

    companion object {
        private const val KEY_MEMORIES = "approved_memories"
        private const val MAX_MEMORIES = 50
    }
}
