// Purpose: Sends authenticated chat requests to the FastAPI streaming endpoint.
// Responsibility: Handles SSE text deltas and exposes request cancellation.
package com.kingdynasty.pocketbot
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
class AiApiClient {
 private val client=OkHttpClient.Builder().connectTimeout(20,TimeUnit.SECONDS).readTimeout(0,TimeUnit.MILLISECONDS).build()
 fun stream(s:AiSettings,messages:List<Pair<String,String>>,onDelta:(String)->Unit,onError:(String)->Unit,onComplete:()->Unit):Call {
  val arr=JSONArray();messages.forEach{arr.put(JSONObject().put("role",it.first).put("content",it.second))}
  val data=JSONObject().put("provider",s.provider).put("model",s.model).put("credential_mode",s.credentialMode).put("messages",arr)
  if(s.credentialMode=="byok")data.put("api_key",s.byokKey)
  val req=Request.Builder().url(s.baseUrl.trimEnd('/')+"/v1/chat/stream").header("Authorization","Bearer "+s.accessToken).header("Accept","text/event-stream").post(data.toString().toRequestBody("application/json".toMediaType())).build()
  val call=client.newCall(req)
  call.enqueue(object:Callback{
   override fun onFailure(call:Call,e:java.io.IOException){if(!call.isCanceled())onError(e.message?:"Connection failed.")}
   override fun onResponse(call:Call,response:Response){response.use{
    if(!it.isSuccessful){onError("Backend HTTP "+it.code+". Check AI settings.");return}
    val source=it.body?.source()?:run{onError("Empty backend response.");return}
    try{while(!source.exhausted()&&!call.isCanceled()){val line=source.readUtf8Line()?:continue;if(!line.startsWith("data:"))continue
     val event=try{JSONObject(line.removePrefix("data:").trim())}catch(_:Exception){continue}
     when(event.optString("type")){"delta"->onDelta(event.optString("text"));"error"->onError(event.optString("message","AI request failed."));"done"->onComplete()}
    }}catch(e:Exception){if(!call.isCanceled())onError(e.message?:"Stream interrupted.")}
   }}
  });return call
 }
}