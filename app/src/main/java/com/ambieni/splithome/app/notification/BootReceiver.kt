package com.ambieni.splithome.app.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ambieni.splithome.app.SplitHomeApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Ripristina il reminder giornaliero dopo il riavvio del dispositivo.
 * Gli AlarmManager vengono cancellati a ogni reboot.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val app = context.applicationContext as SplitHomeApplication
        val session = app.sessionManager

        if (!session.isLoggedIn) return

        // Ripianifica l'allarme leggendo le faccende pendenti dell'utente
        CoroutineScope(Dispatchers.IO).launch {
            val pendingTasks = app.taskRepository
                .getPendingTasksForUser(session.loggedUserId)
                .first()
            TaskReminderScheduler.schedule(context, pendingTasks.size)
        }
    }
}
