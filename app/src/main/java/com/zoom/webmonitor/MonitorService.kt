package com.zoom.webmonitor

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.concurrent.thread

class MonitorService : Service() {
    private val prefs by lazy { getSharedPreferences("zoom_monitor", MODE_PRIVATE) }
    private val handler=Handler(Looper.getMainLooper()); private var running=false
    override fun onCreate(){super.onCreate(); createChannel()}
    override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int {
        if(intent?.action=="STOP"){stopSelf();return START_NOT_STICKY}
        if(!running){running=true;startForeground(11,notification("المراقبة تعمل بالخلفية")); cycle()}
        return START_STICKY
    }
    private fun cycle(){ if(!running)return
        thread {
            val urls=JSONArray(prefs.getString("urls","[]")); for(i in 0 until urls.length()){
                val link=urls.optString(i); try { val body=fetch(link); val hash=sha(body); val key="hash_"+sha(link).take(16); val old=prefs.getString(key,null)
                    if(old!=null && old!=hash){ val time=SimpleDateFormat("yyyy-MM-dd HH:mm:ss",Locale.getDefault()).format(Date()); handler.post{ getSystemService(NotificationManager::class.java).notify((link.hashCode() and 0x7fffffff),changeNotification(link)) }; if(prefs.getBoolean("email_on",false)) sendEmail(link,time) }
                    prefs.edit().putString(key,hash).apply()
                }catch(_:Exception){ }
            }
            handler.postDelayed({cycle()},(prefs.getInt("interval",30).coerceAtLeast(15)*1000L))
        }
    }
    private fun fetch(link:String):String { val c=URL(link).openConnection() as HttpURLConnection;c.connectTimeout=12000;c.readTimeout=15000;c.setRequestProperty("User-Agent","ZOOM-WebMonitor-Android/1.0");try{return c.inputStream.bufferedReader(Charsets.UTF_8).readText().replace(Regex("<script[\\s\\S]*?</script>|<style[\\s\\S]*?</style>")," ").replace(Regex("<[^>]+>")," ").replace(Regex("\\s+")," ").take(500000)}finally{c.disconnect()} }
    private fun sha(s:String)=MessageDigest.getInstance("SHA-256").digest(s.toByteArray()).joinToString(""){"%02x".format(it)}
    private fun sendEmail(link:String,time:String){thread { try { val data=JSONObject().put("service_id",prefs.getString("service_id","")).put("template_id",prefs.getString("template_id","")).put("user_id",prefs.getString("public_key","")).put("template_params",JSONObject().put("page_url",link).put("change_time",time).put("message","تم اكتشاف تغيير في الصفحة").put("to_email",prefs.getString("email","")))
        val c=URL("https://api.emailjs.com/api/v1.0/email/send").openConnection() as HttpURLConnection;c.requestMethod="POST";c.doOutput=true;c.setRequestProperty("Content-Type","application/json");c.outputStream.use{it.write(data.toString().toByteArray())};c.inputStream.close();c.disconnect()}catch(_:Exception){} } }
    private fun createChannel(){if(Build.VERSION.SDK_INT>=26){val ch=NotificationChannel("zoom_monitor","ZOOM مراقبة الصفحات",NotificationManager.IMPORTANCE_LOW);getSystemService(NotificationManager::class.java).createNotificationChannel(ch)}}
    private fun notification(text:String)=NotificationCompat.Builder(this,"zoom_monitor").setSmallIcon(android.R.drawable.ic_menu_view).setContentTitle("ZOOM Web Monitor").setContentText(text).setOngoing(true).build()
    private fun changeNotification(link:String)=NotificationCompat.Builder(this,"zoom_monitor").setSmallIcon(android.R.drawable.ic_menu_view).setContentTitle("تم اكتشاف تغيير في صفحة").setContentText(link).setAutoCancel(true).build()
    override fun onBind(intent:Intent?):IBinder?=null
    override fun onDestroy(){running=false;handler.removeCallbacksAndMessages(null);super.onDestroy()}
}
