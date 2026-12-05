// Purpose: Sends authenticated chat requests to the FastAPI streaming endpoint.
// Responsibility: Handles SSE conversation IDs, text deltas, errors and cancellation.
package com.kingdynasty.pocketbot

import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okio.BufferedSource
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

class AiApiClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()

    fun stream(
        settings: AiSettings,
        messages: List<Pair<String, String>>,
        conversationId: String?,
        onStart: (String) -> Unit,
        onDelta: (String) -> Unit,
        onError: (String) -> Unit,
        onComplete: () -> Unit
    ): Call {
        val messageArray = JSONArray()
        messages.forEach { (role, content) ->
            messageArray.put(JSONObject().put("role", role).put("content", content))
        }

        val payload = JSONObject()
            .put("provider", settings.provider)
            .put("model", settings.model)
            .put("credential_mode", settings.credentialMode)
            .put("messages", messageArray)
        if (!conversationId.isNullOrBlank()) payload.put("conversation_id", conversationId)
        if (settings.credentialMode == "byok") payload.put("api_key", settings.byokKey)

        val request = try {
            Request.Builder()
                .url(settings.baseUrl.trim().trimEnd('/') + "/v1/chat/stream")
                .header("Authorization", "Bearer " + settings.accessToken)
                .header("Accept", "text/event-stream")
                .post(payload.toString().toRequestBody("application/json".toMediaType()))
                .build()
        } catch (error: IllegalArgumentException) {
            onError("Invalid backend URL. Check the URL in AI settings.")
            return client.newCall(Request.Builder().url("https://localhost/").build()).also { it.cancel() }
        }

        val call = client.newCall(request)
        call.enqueue(object : Callback {
            override fun onFailure(call: Call, error: IOException) {
                if (!call.isCanceled()) onError(error.message ?: "Could not reach the backend.")
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (!it.isSuccessful) {
                        val detail = try {
                            JSONObject(it.body?.string().orEmpty()).optString("detail")
                        } catch (_: Exception) { "" }
                        onError(if (detail.isNotBlank()) "Backend " + it.code + ": " + detail else "Backend HTTP " + it.code + ". Check URL and access token.")
                        return
                    }
                    val source: BufferedSource = it.body?.source() ?: run {
                        onError("The backend returned an empty response.")
                        return
                    }
                    try {
                        while (!source.exhausted() && !call.isCanceled()) {
                            val line = source.readUtf8Line() ?: continue
                            if (!line.startsWith("data:")) continue
                            val event = try {
                                JSONObject(line.removePrefix("data:").trim())
                            } catch (_: Exception) { continue }

                            when (event.optString("type")) {
                                "start" -> {
                                    val id = event.optString("conversation_id")
                                    if (id.isNotBlank()) onStart(id)
                                }
                                "delta" -> {
                                    val text = event.optString("text")
                                    if (text.isNotEmpty()) onDelta(text)
                                }
                                "error" -> onError(event.optString("message", "AI request failed."))
                                "done" -> onComplete()
                            }
                        }
                    } catch (error: Exception) {
                        if (!call.isCanceled()) onError(error.message ?: "The response stream was interrupted.")
                    }
                }
            }
        })
        return call
    }
}
