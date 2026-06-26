package com.ambieni.splithome.app.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.ambieni.splithome.MainActivity
import com.ambieni.splithome.R

/**
 * Simula la ricezione di notifiche push in tempo reale.
 * In un ambiente reale, questa classe verrebbe sostituita da Firebase Cloud Messaging (FCM).
 */
object PushNotificationSim {
    private const val CHANNEL_ID = "splithome_push_sim"
    private const val CHANNEL_NAME = "Notifiche Real-time"

    fun sendRealTimeNotification(context: Context, title: String, message: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        // Creazione del canale per Android 8.0+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, 
                CHANNEL_NAME, 
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifiche simulate per eventi in tempo reale nella casa"
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Intent per aprire l'app al clic sulla notifica
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 
            System.currentTimeMillis().toInt(), 
            intent, 
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        // Usiamo il timestamp come ID per non sovrascrivere le notifiche precedenti
        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
