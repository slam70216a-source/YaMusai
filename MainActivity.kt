package com.yamusai.assistant

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    private val requestCode = 410

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val title = TextView(this).apply {
            text = "يا مساعد"
            textSize = 28f
            setPadding(0, 24, 0, 12)
        }
        val info = TextView(this).apply {
            text = "النسخة التأسيسية. شغّل الخدمة يدوياً أولاً. اكتشاف كلمة التنبيه العربية لم يُفعّل بعد."
            textSize = 16f
        }
        val start = Button(this).apply {
            text = "تشغيل الخدمة"
            setOnClickListener { requestPermissionsAndStart() }
        }
        val stop = Button(this).apply {
            text = "إيقاف الخدمة"
            setOnClickListener { stopService(Intent(this@MainActivity, AssistantService::class.java)) }
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 32, 28, 24)
            addView(title)
            addView(info)
            addView(start)
            addView(stop)
        }
        setContentView(layout)
    }

    private fun requestPermissionsAndStart() {
        val needed = mutableListOf(Manifest.permission.RECORD_AUDIO)
        if (Build.VERSION.SDK_INT >= 33) needed.add(Manifest.permission.POST_NOTIFICATIONS)

        val missing = needed.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missing.toTypedArray(), requestCode)
        } else {
            startAssistant()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == this.requestCode &&
            grantResults.isNotEmpty() &&
            grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
            startAssistant()
        }
    }

    private fun startAssistant() {
        ContextCompat.startForegroundService(
            this, Intent(this, AssistantService::class.java)
        )
    }
}
