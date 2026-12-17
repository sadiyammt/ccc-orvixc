package com.orvix.backup
import android.app.*
import android.content.Intent
import android.os.IBinder
import android.provider.MediaStore
import android.database.Cursor
import android.os.Build
class BackupService:Service(){
 override fun onBind(intent:Intent?):IBinder?=null
 override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int{
  val channel="orvix_backup"
  if(Build.VERSION.SDK_INT>=26){getSystemService(NotificationManager::class.java).createNotificationChannel(NotificationChannel(channel,"Backup status",NotificationManager.IMPORTANCE_LOW))}
  val n=Notification.Builder(this,channel).setContentTitle("OrviX Backup").setContentText("Backup service active").setSmallIcon(android.R.drawable.stat_sys_upload).build()
  startForeground(41,n)
  Thread{scanMedia();stopSelf()}.start()
  return START_NOT_STICKY
 }
 private fun scanMedia(){
  // Starter: MediaStore query scaffold. Actual upload queue/deduplication is a required next implementation stage.
  val collections=listOf(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,MediaStore.Video.Media.EXTERNAL_CONTENT_URI,MediaStore.Audio.Media.EXTERNAL_CONTENT_URI)
  for(uri in collections){var c:Cursor?=null;try{c=contentResolver.query(uri,arrayOf("_id","_display_name"),null,null,"date_added DESC LIMIT 20");c?.use{while(it.moveToNext()){it.getString(1)}}}catch(_:Exception){}}
 }
}
