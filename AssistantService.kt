package com.yamusai.assistant

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder

class AssistantService : Service() {
    companion object {
        private const val CHANNEL_ID = "yamusai_assistant"
        private const val NOTIFICATION_ID = 7001
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Stage 1 only: service lifecycle and persistent notification.
        // Microphone capture and Arabic wake-word detection are intentionally not
        // claimed as implemented until a tested offline Arabic model is integrated.
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, "خدمة يا مساعد", NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "إشعار دائم عند تشغيل خدمة المساعد"
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder
            .setContentTitle("يا مساعد يعمل")
            .setContentText("الخدمة التأسيسية نشطة؛ الاستماع لكلمة التنبيه غير مفعّل بعد.")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true)
            .build()
    }
}
