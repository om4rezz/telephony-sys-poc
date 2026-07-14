package com.toters.customerapp.sip

import android.app.*
import android.content.Intent
import android.os.IBinder
import android.os.Build
import androidx.core.app.NotificationCompat
import com.toters.customerapp.MainActivity

class SipService : Service() {
    companion object {
        var sipManager: SipManager? = null
            private set
    }

    private val CHANNEL_ID = "SipServiceChannel"

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        val notification = createNotification("Registered as Customer Demo")
        startForeground(1, notification)

        if (sipManager == null) {
            sipManager = SipManager(applicationContext)
            sipManager?.register()
        }
    }

    private fun createNotification(content: String): Notification {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Toters Customer Demo")
            .setContentText(content)
            .setSmallIcon(android.R.drawable.ic_menu_call)
            .setContentIntent(pendingIntent)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Sip Service Channel",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(serviceChannel)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        sipManager?.destroy()
        sipManager = null
        super.onDestroy()
    }
}
