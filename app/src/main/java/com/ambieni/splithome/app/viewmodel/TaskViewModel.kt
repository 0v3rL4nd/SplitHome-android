package com.ambieni.splithome.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambieni.splithome.app.data.local.entity.TaskEntity
import com.ambieni.splithome.app.data.local.entity.detail.TaskDetail
import com.ambieni.splithome.app.data.repository.TaskRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class TaskViewModel(
    private val repository: TaskRepository,
    private val userViewModel: UserViewModel // Passiamo lo UserViewModel nel costruttore della Factory!
) : ViewModel() {

    // 1. Ascoltiamo l'ID della casa attiva
    // 2. filterNotNull() blocca l'esecuzione se l'ID è null
    // 3. flatMapLatest prende il nuovo ID e interroga il database!

    val activeTasksDetails: StateFlow<List<TaskDetail>> = userViewModel.activeHouseholdId
        .filterNotNull()
        .flatMapLatest { tenantId ->
            repository.getActiveTasksWithUsers(tenantId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val taskHistoryDetails: StateFlow<List<TaskDetail>> = userViewModel.activeHouseholdId
        .filterNotNull()
        .flatMapLatest { tenantId ->
            repository.getHistoryTasksWithUsers(tenantId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Nelle funzioni di inserimento, usiamo l'ID della casa attiva
    fun createNewTask(title: String, desc: String, assignedUserId: Long, creatorUserId: Long) {
        val currentHouse = userViewModel.activeHouseholdId.value ?: return // Sicurezza

        viewModelScope.launch(Dispatchers.IO) {
            val task = TaskEntity(
                householdId = currentHouse,
                title = title,
                description = desc,
                assignedUserId = assignedUserId,
                addedByUserId = creatorUserId,
                isCompleted = false
            )
            repository.addTask(task)
        }
    }

    // L'utente preme il bottone "Fatto!". Aggiorniamo la riga nel DB.
    fun markTaskAsCompleted(task: TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            // Usiamo il metodo .copy() di Kotlin per clonare l'oggetto cambiando solo lo stato
            val completedTask = task.copy(
                isCompleted = true,
                completionDateTimestamp = System.currentTimeMillis() // Impostiamo la data di oggi
            )
            repository.updateTask(completedTask)
        }
    }
}