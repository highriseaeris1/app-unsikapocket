package com.example.unsikahub.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.unsikahub.MainActivity
import com.example.unsikahub.R
import java.util.concurrent.atomic.AtomicInteger

object WebNotificationHelper {

    const val CHANNEL_ID = "unsika_web_notifications"
    private const val CHANNEL_NAME = "Notifikasi Web Unsika Hub"
    private const val CHANNEL_DESC = "Notifikasi real-time dari Google Workspace & Portal Unsika"

    private val notificationCounter = AtomicInteger(1000)

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, CHANNEL_NAME, importance).apply {
                description = CHANNEL_DESC
                enableLights(true)
                enableVibration(true)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(channel)
        }
    }

    fun showWebNotification(
        context: Context,
        title: String,
        body: String,
        tag: String? = null
    ) {
        createNotificationChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title.ifBlank { "Unsika Hub" })
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        try {
            val notificationManager = NotificationManagerCompat.from(context)
            val notificationId = notificationCounter.incrementAndGet()
            notificationManager.notify(tag ?: "web_notif", notificationId, builder.build())
        } catch (e: SecurityException) {
            // Permission not granted
        } catch (e: Exception) {
            // Handle safely
        }
    }
}
