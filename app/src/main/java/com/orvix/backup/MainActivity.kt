package com.orvix.backup
import android.Manifest
import android.app.Activity
import android.os.Bundle
import android.content.pm.PackageManager
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import org.json.JSONObject
import java.util.UUID
class MainActivity:Activity(){
 private val prefs by lazy{getSharedPreferences("orvix",0)}
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
  val box=LinearLayout(this).apply{orientation=1;setPadding(24,32,24,24)}
  val title=TextView(this).apply{text="OrviX Backup";textSize=24f}
  val code=EditText(this).apply{hint="Activation code"}
  val activate=Button(this).apply{text="Activate"}
  val status=TextView(this).apply{text="Backup status: OFF"}
  val toggle=Switch(this).apply{text="Backup ON/OFF";isChecked=prefs.getBoolean("enabled",false)}
  box.addView(title);box.addView(code);box.addView(activate);box.addView(status);box.addView(toggle);setContentView(box)
  Api.token=prefs.getString("token",null)
  activate.setOnClickListener{Thread{try{
    val id=prefs.getString("deviceId",null)?:UUID.randomUUID().toString().also{prefs.edit().putString("deviceId",it).apply()}
    val r=Api.post("/api/activate",JSONObject().put("code",code.text.toString()).put("deviceId",id).put("deviceName",android.os.Build.MODEL))
    prefs.edit().putString("token",r.getString("token")).apply();Api.token=r.getString("token")
    runOnUiThread{status.text="Activated"}
   }catch(e:Exception){runOnUiThread{status.text=e.message}}}.start()}
  toggle.setOnCheckedChangeListener{_,checked->Thread{try{
    Api.token=prefs.getString("token",null)
    Api.post("/api/control",JSONObject().put("backupEnabled",checked))
    prefs.edit().putBoolean("enabled",checked).apply()
    runOnUiThread{status.text=if(checked)"Backup ON" else "Backup OFF"}
    if(checked) ContextCompat.startForegroundService(this,android.content.Intent(this,BackupService::class.java))
   }catch(e:Exception){runOnUiThread{toggle.isChecked=false;status.text="Server error: "+e.message}}}.start()}
  requestMediaPermissions()
 }
 private fun requestMediaPermissions(){
  val perms=if(android.os.Build.VERSION.SDK_INT>=33) arrayOf(Manifest.permission.READ_MEDIA_IMAGES,Manifest.permission.READ_MEDIA_VIDEO,Manifest.permission.READ_MEDIA_AUDIO) else arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
  val missing=perms.filter{ContextCompat.checkSelfPermission(this,it)!=PackageManager.PERMISSION_GRANTED}
  if(missing.isNotEmpty()) ActivityCompat.requestPermissions(this,missing.toTypedArray(),10)
 }
}
