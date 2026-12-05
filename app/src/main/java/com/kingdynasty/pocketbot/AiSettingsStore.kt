// Purpose: Stores AI connection settings and provider credentials encrypted on Android.
// Responsibility: Uses AndroidX EncryptedSharedPreferences backed by Android Keystore.
package com.kingdynasty.pocketbot
import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

data class AiSettings(val baseUrl:String="https://pocket-bot-api.onrender.com",val accessToken:String="",val provider:String="openai",val model:String="gpt-4o-mini",val credentialMode:String="byok",val byokKey:String="")
class AiSettingsStore(context:Context) {
 private val prefs=EncryptedSharedPreferences.create(context,"pocket_bot_secure_ai",MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(),EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM)
 fun read()=AiSettings(prefs.getString("url","https://pocket-bot-api.onrender.com")?:"https://pocket-bot-api.onrender.com",prefs.getString("token","")?:"",prefs.getString("provider","openai")?:"openai",prefs.getString("model","gpt-4o-mini")?:"gpt-4o-mini",prefs.getString("mode","byok")?:"byok",prefs.getString("byok","")?:"")
 fun save(s:AiSettings){prefs.edit().putString("url",s.baseUrl.trim().trimEnd('/')).putString("token",s.accessToken.trim()).putString("provider",s.provider).putString("model",s.model.trim()).putString("mode",s.credentialMode).putString("byok",s.byokKey.trim()).apply()}
 fun clearCredentials(){prefs.edit().remove("token").remove("byok").apply()}
}