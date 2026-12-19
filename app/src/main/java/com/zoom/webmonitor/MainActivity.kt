package com.zoom.webmonitor

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import org.json.JSONArray

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("zoom_monitor", MODE_PRIVATE) }
    private lateinit var urlsBox: LinearLayout
    private lateinit var interval: EditText
    private lateinit var email: EditText
    private lateinit var serviceId: EditText
    private lateinit var templateId: EditText
    private lateinit var publicKey: EditText
    private lateinit var emailOn: Switch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 7)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(22,20,22,20); setBackgroundColor(0xFFF4F5F7.toInt()) }
        val scroll = ScrollView(this); scroll.addView(root)
        setContentView(scroll)
        root.addView(TextView(this).apply { text="ZOOM Web Monitor"; textSize=25f; setTextColor(0xFF20242B.toInt()); gravity=Gravity.CENTER; setPadding(0,8,0,18) })
        root.addView(label("روابط الصفحات المراد مراقبتها"))
        urlsBox = LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        root.addView(urlsBox)
        addButton(root,"+ إضافة رابط جديد") { addUrlRow("") }
        interval = field(root,"فترة الفحص بالثواني",prefs.getInt("interval",30).toString(),"30")
        root.addView(label("إعدادات البريد الإلكتروني (EmailJS - اختياري)"))
        serviceId = field(root,"Service ID",prefs.getString("service_id","")!!)
        templateId = field(root,"Template ID",prefs.getString("template_id","")!!)
        publicKey = field(root,"Public Key",prefs.getString("public_key","")!!)
        email = field(root,"البريد المستقبل",prefs.getString("email","")!!)
        emailOn = Switch(this).apply { text="إرسال بريد عند اكتشاف تغيير"; isChecked=prefs.getBoolean("email_on",false) }
        root.addView(emailOn)
        addButton(root,"حفظ الإعدادات") { saveSettings(); Toast.makeText(this,"تم حفظ الإعدادات",Toast.LENGTH_SHORT).show() }
        addButton(root,"▶ بدء المراقبة بالخلفية") { saveSettings(); ContextCompat.startForegroundService(this,Intent(this,MonitorService::class.java).setAction("START")); Toast.makeText(this,"بدأت المراقبة",Toast.LENGTH_SHORT).show() }
        addButton(root,"■ إيقاف المراقبة") { stopService(Intent(this,MonitorService::class.java)); Toast.makeText(this,"تم إيقاف المراقبة",Toast.LENGTH_SHORT).show() }
        val note=TextView(this).apply { text="ملاحظة: التطبيق يفحص نص الصفحة المتاح دون تسجيل دخول. قد لا يلتقط المحتوى الذي يتم تحميله ديناميكياً بواسطة JavaScript. استمرار الفحص بالخلفية يعتمد على إعدادات البطارية في أندرويد."; textSize=13f; setPadding(0,18,0,8) }
        root.addView(note)
        val saved=JSONArray(prefs.getString("urls","[]")); for(i in 0 until saved.length()) addUrlRow(saved.optString(i))
        if(saved.length()==0) { addUrlRow(""); addUrlRow(""); addUrlRow(""); addUrlRow("") }
    }
    private fun label(s:String)=TextView(this).apply{text=s;textSize=16f;setTextColor(0xFF30343B.toInt());setPadding(0,10,0,5)}
    private fun field(parent:LinearLayout,title:String,value:String,hint:String=""):EditText { parent.addView(label(title)); return EditText(this).apply{setText(value);this.hint=hint;singleLine=true; textSize=15f; parent.addView(this)} }
    private fun addButton(parent:LinearLayout,title:String,action:()->Unit){ parent.addView(Button(this).apply{text=title;setOnClickListener{action()}}) }
    private fun addUrlRow(value:String){ val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}; val e=EditText(this).apply{hint="https://example.com";setText(value);singleLine=true;layoutParams=LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f)}; val del=Button(this).apply{text="×";setOnClickListener{urlsBox.removeView(row)}};row.addView(e);row.addView(del);urlsBox.addView(row) }
    private fun saveSettings(){ val a=JSONArray(); for(i in 0 until urlsBox.childCount){val r=urlsBox.getChildAt(i) as LinearLayout;val e=r.getChildAt(0) as EditText;val u=e.text.toString().trim();if(u.startsWith("http://")||u.startsWith("https://"))a.put(u)}
        prefs.edit().putString("urls",a.toString()).putInt("interval",interval.text.toString().toIntOrNull()?.coerceAtLeast(15)?:30).putString("service_id",serviceId.text.toString().trim()).putString("template_id",templateId.text.toString().trim()).putString("public_key",publicKey.text.toString().trim()).putString("email",email.text.toString().trim()).putBoolean("email_on",emailOn.isChecked).apply()
    }
}
