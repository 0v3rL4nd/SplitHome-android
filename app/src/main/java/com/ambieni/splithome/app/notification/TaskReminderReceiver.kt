package com.ambieni.splithome.app.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.ambieni.splithome.MainActivity
import com.ambieni.splithome.R

/**
 * BroadcastReceiver scatenato da AlarmManager ogni sera alle 19:00.
 * Se l'utente ha faccende pendenti, mostra una notifica contestuale.
 */
class TaskReminderReceiver : BroadcastReceiver() {

    companion object {
        const val CHANNEL_ID = "splithome_tasks"
        const val NOTIFICATION_ID = 1001
        const val EXTRA_PENDING_COUNT = "pending_task_count"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val pendingCount = intent.getIntExtra(EXTRA_PENDING_COUNT, 0)

        // Se non ci sono faccende da fare, non disturbiamo l'utente
        if (pendingCount == 0) return

        createNotificationChannel(context)

        // Intent che apre l'app sul fragment delle faccende
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationMessage = if (pendingCount == 1)
            "Hai ancora 1 faccenda da completare oggi!"
        else
            "Hai ancora $pendingCount faccende da completare oggi!"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("SplitHome — Promemoria Faccende")
            .setContentText(notificationMessage)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        // Android 13+ richiede il permesso POST_NOTIFICATIONS a runtime
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            == PackageManager.PERMISSION_GRANTED
        ) {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Promemoria Faccende",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifiche giornaliere per le faccende domestiche pendenti"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }
}
