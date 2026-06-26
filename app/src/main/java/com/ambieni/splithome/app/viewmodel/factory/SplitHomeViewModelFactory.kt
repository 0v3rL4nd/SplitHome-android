package com.ambieni.splithome.app.viewmodel.factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ambieni.splithome.app.data.repository.FinanceRepository
import com.ambieni.splithome.app.data.repository.FridgeMessageRepository
import com.ambieni.splithome.app.data.repository.HouseholdRepository
import com.ambieni.splithome.app.data.repository.TaskRepository
import com.ambieni.splithome.app.data.repository.UserRepository
import com.ambieni.splithome.app.viewmodel.FinanceViewModel
import com.ambieni.splithome.app.viewmodel.FridgeMessageViewModel
import com.ambieni.splithome.app.viewmodel.TaskViewModel
import com.ambieni.splithome.app.viewmodel.UserViewModel

class SplitHomeViewModelFactory(
    private val userRepository: UserRepository,
    private val householdRepository: HouseholdRepository,
    private val financeRepository: FinanceRepository,
    private val taskRepository: TaskRepository,
    private val fridgeMessageRepository: FridgeMessageRepository
) : ViewModelProvider.Factory {

    /**
     * Manteniamo una singola istanza di UserViewModel in modo che
     * activeHouseholdId e loggedInUser siano una fonte di verità condivisa.
     */
    private var sharedUserViewModel: UserViewModel? = null

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(UserViewModel::class.java)) {
            if (sharedUserViewModel == null) {
                sharedUserViewModel = UserViewModel(userRepository, householdRepository, taskRepository, financeRepository, fridgeMessageRepository)
            }
            return sharedUserViewModel as T
        }

        val userVM = sharedUserViewModel
            ?: UserViewModel(userRepository, householdRepository, taskRepository, financeRepository, fridgeMessageRepository).also { sharedUserViewModel = it }

        return when {
            modelClass.isAssignableFrom(TaskViewModel::class.java) ->
                TaskViewModel(taskRepository, userVM) as T
            modelClass.isAssignableFrom(FinanceViewModel::class.java) ->
                FinanceViewModel(financeRepository, userVM) as T
            modelClass.isAssignableFrom(FridgeMessageViewModel::class.java) ->
                FridgeMessageViewModel(fridgeMessageRepository, userVM) as T
            else -> throw IllegalArgumentException("Classe ViewModel sconosciuta: ${modelClass.name}")
        }
    }
}
