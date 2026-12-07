package com.flora.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager

class FloraApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val ch = NotificationChannel(CHANNEL_ID, "Rappels Flora", NotificationManager.IMPORTANCE_DEFAULT)
        getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
    }

    companion object { const val CHANNEL_ID = "flora_reminders" }
}
