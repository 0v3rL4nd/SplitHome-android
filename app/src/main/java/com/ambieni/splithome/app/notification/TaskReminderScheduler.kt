package com.ambieni.splithome.app.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

/**
 * Schedula/cancella il reminder giornaliero delle faccende alle 19:00.
 *
 * Su Android 12+ (S) il permesso SCHEDULE_EXACT_ALARM è richiesto per
 * allarmi esatti. Se non è disponibile usiamo setWindow() che garantisce
 * una finestra di ±10 minuti — più affidabile di setRepeating() inesatto.
 */
object TaskReminderScheduler {

    private const val REQUEST_CODE = 2001

    fun schedule(context: Context, pendingCount: Int) {
        // Se non ci sono faccende pendenti, cancelliamo l'allarme esistente
        if (pendingCount == 0) {
            cancel(context)
            return
        }

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, TaskReminderReceiver::class.java).apply {
            putExtra(TaskReminderReceiver.EXTRA_PENDING_COUNT, pendingCount)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, REQUEST_CODE, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Calcola il prossimo trigger: oggi alle 19:00 (o domani se già passato)
        val triggerTime = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 19)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }.timeInMillis

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            // Permesso non concesso: usa una finestra di ±10 minuti (non esatto ma funziona)
            alarmManager.setWindow(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                10 * 60 * 1000L, // finestra di 10 minuti
                pendingIntent
            )
        } else {
            // Allarme esatto — usa setExactAndAllowWhileIdle per massima affidabilità
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            } else {
                alarmManager.setExact(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
                )
            }
        }
    }

    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, TaskReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context, REQUEST_CODE, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}
