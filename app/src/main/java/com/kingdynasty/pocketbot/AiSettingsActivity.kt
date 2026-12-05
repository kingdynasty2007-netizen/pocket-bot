// Purpose: Lets the user configure Pocket Bot's backend and AI provider credentials.
// Responsibility: Saves the backend URL, access token, provider, model and credential mode securely.
package com.kingdynasty.pocketbot
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.ViewGroup
import android.widget.*
class AiSettingsActivity:Activity(){
 private lateinit var store:AiSettingsStore
 private lateinit var url:EditText;private lateinit var token:EditText;private lateinit var provider:EditText;private lateinit var model:EditText;private lateinit var mode:EditText;private lateinit var key:EditText
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);store=AiSettingsStore(this);val s=store.read()
  val root=LinearLayout(this).apply{orientation=1;setPadding(dp(20),dp(20),dp(20),dp(20));setBackgroundColor(-1)}
  root.addView(TextView(this).apply{text="AI connection";textSize=24f;setTextColor(0xff111111.toInt())})
  url=field(root,"Backend URL",s.baseUrl,"https://your-api-host");token=field(root,"Pocket Bot access token",s.accessToken,"Deployment token",true)
  provider=field(root,"Provider: openai, gemini, anthropic",s.provider);model=field(root,"Model ID",s.model);mode=field(root,"Credential mode: managed or byok",s.credentialMode);key=field(root,"Provider API key (BYOK only)",s.byokKey,"Optional",true)
  root.addView(Button(this).apply{text="Save settings";setOnClickListener{val p=provider.text.toString().trim().lowercase();val m=mode.text.toString().trim().lowercase()
   if(url.text.isNullOrBlank()||token.text.isNullOrBlank())toast("Backend URL and access token are required.")
   else if(p !in setOf("openai","gemini","anthropic")||m !in setOf("managed","byok"))toast("Check provider and credential mode.")
   else if(m=="byok"&&key.text.isNullOrBlank())toast("Enter your provider key for BYOK.")
   else{store.save(s.copy(baseUrl=url.text.toString(),accessToken=token.text.toString(),provider=p,model=model.text.toString(),credentialMode=m,byokKey=key.text.toString()));toast("Settings saved securely.");finish()}
  }})
  root.addView(Button(this).apply{text="Clear credentials";setOnClickListener{store.clearCredentials();token.setText("");key.setText("");toast("Credentials cleared.")}})
  setContentView(ScrollView(this).apply{addView(root,ViewGroup.LayoutParams(-1,-2))})
 }
 private fun field(parent:LinearLayout,title:String,value:String,hintText:String="",secret:Boolean=false):EditText{parent.addView(TextView(this).apply{text=title;textSize=12f;setTextColor(0xff333333.toInt());setPadding(0,dp(12),0,dp(4))});return EditText(this).also{it.setSingleLine(true);it.textSize=14f;it.setText(value);it.hint=hintText;if(secret)it.inputType=InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD;parent.addView(it,LinearLayout.LayoutParams(-1,dp(48))) }}
 override fun onResume(){super.onResume();isSettingsVisible=true;startService(Intent(this,FloatingRobotService::class.java).setAction(FloatingRobotService.ACTION_HIDE_OVERLAY))}
 override fun onStop(){isSettingsVisible=false;super.onStop()}
 private fun toast(v:String)=Toast.makeText(this,v,Toast.LENGTH_SHORT).show()
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
 companion object{@Volatile var isSettingsVisible:Boolean=false;private set}
}