package vn.lichgiadinhviet.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class LichGiaDinhVietApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                REMINDER_CHANNEL_ID,
                "Nhắc sự kiện",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Nhắc ngày giỗ, sinh nhật và sự kiện gia đình"
            }
            nm.createNotificationChannel(channel)
        }
    }

    companion object {
        const val REMINDER_CHANNEL_ID = "event_reminders"
    }
}
