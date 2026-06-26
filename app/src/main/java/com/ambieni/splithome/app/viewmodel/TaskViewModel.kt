package com.ambieni.splithome.app.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambieni.splithome.app.data.local.entity.TaskEntity
import com.ambieni.splithome.app.data.local.entity.detail.TaskDetail
import com.ambieni.splithome.app.data.repository.TaskRepository
import com.ambieni.splithome.app.notification.PushNotificationSim
import com.ambieni.splithome.app.notification.TaskReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class TaskViewModel(
    private val repository: TaskRepository,
    private val userViewModel: UserViewModel
) : ViewModel() {

    // Faccende attive filtrate per la casa attiva
    val activeTasksDetails: StateFlow<List<TaskDetail>> = userViewModel.activeHouseholdId
        .filterNotNull()
        .flatMapLatest { tenantId ->
            repository.getActiveTasksWithUsers(tenantId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Storico faccende completate
    val taskHistoryDetails: StateFlow<List<TaskDetail>> = userViewModel.activeHouseholdId
        .filterNotNull()
        .flatMapLatest { tenantId ->
            repository.getHistoryTasksWithUsers(tenantId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun createNewTask(title: String, desc: String, assignedUserId: Long, context: Context) {
        val currentHouse = userViewModel.activeHouseholdId.value ?: return
        val creator = userViewModel.loggedInUser.value ?: return

        viewModelScope.launch(Dispatchers.IO) {
            val task = TaskEntity(
                householdId = currentHouse,
                title = title,
                description = desc,
                assignedUserId = assignedUserId,
                addedByUserId = creator.id,
                isCompleted = false
            )
            repository.addTask(task)
            
            // SIMULAZIONE PUSH
            PushNotificationSim.sendRealTimeNotification(
                context,
                "Nuova faccenda",
                "${creator.firstName} ha aggiunto la faccenda: $title"
            )
        }
    }

    fun markTaskAsCompleted(task: TaskEntity, context: Context) {
        val user = userViewModel.loggedInUser.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val completedTask = task.copy(
                isCompleted = true,
                completionDateTimestamp = System.currentTimeMillis(),
                completedByUserId = user.id
            )
            repository.updateTask(completedTask)
            
            // SIMULAZIONE PUSH
            PushNotificationSim.sendRealTimeNotification(
                context,
                "Faccenda completata",
                "${user.firstName} ha completato: ${task.title}"
            )
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTask(task)
        }
    }

    /**
     * Aggiorna il reminder giornaliero contando le faccende pendenti.
     * Usa .first() per leggere il valore corrente senza tenere aperto il Flow.
     */
    fun refreshDailyReminder(context: Context) {
        val userId = userViewModel.loggedInUser.value?.id ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val tasks = repository.getPendingTasksForUser(userId).first()
            TaskReminderScheduler.schedule(context, tasks.size)
        }
    }
}
