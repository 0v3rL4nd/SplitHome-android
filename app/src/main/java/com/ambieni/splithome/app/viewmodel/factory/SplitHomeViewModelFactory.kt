package com.ambieni.splithome.app.viewmodel.factory


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ambieni.splithome.app.data.repository.*
import com.ambieni.splithome.app.viewmodel.*


class SplitHomeViewModelFactory(
    private val userRepository: UserRepository,
    private val householdRepository: HouseholdRepository, // Aggiunto il nuovo repository
    private val financeRepository: FinanceRepository,
    private val taskRepository: TaskRepository,
    private val fridgeMessageRepository: FridgeMessageRepository


) : ViewModelProvider.Factory {

    // Manteniamo in memoria una SINGOLA istanza dello UserViewModel.
    // In questo modo, quando l'utente cambia la "Casa Attiva", tutti gli altri
    // ViewModel riceveranno l'aggiornamento istantaneamente!
    private var sharedUserViewModel: UserViewModel? = null

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        // 1. Creazione dello UserViewModel (Gestore Sessione)
        if (modelClass.isAssignableFrom(UserViewModel::class.java)) {
            if (sharedUserViewModel == null) {
                // Gli passiamo sia gli utenti che le case!
                sharedUserViewModel = UserViewModel(userRepository, householdRepository)
            }
            return sharedUserViewModel as T
        }

        // Se uno qualsiasi degli altri ViewModel viene richiesto, assicuriamoci
        // che il sharedUserViewModel esista per potergli passare l'ID della casa.
        val userVM = sharedUserViewModel
            ?: UserViewModel(userRepository, householdRepository).also { sharedUserViewModel = it }

        // 2. Creazione degli altri ViewModel iniettando la sessione
        if (modelClass.isAssignableFrom(TaskViewModel::class.java)) {
            return TaskViewModel(taskRepository, userVM) as T
        }
        if (modelClass.isAssignableFrom(FinanceViewModel::class.java)) {
            return FinanceViewModel(financeRepository, userVM) as T
        }
        if (modelClass.isAssignableFrom(FridgeMessageViewModel::class.java)) {
            return FridgeMessageViewModel(fridgeMessageRepository, userVM) as T
        }

        throw IllegalArgumentException("Classe ViewModel sconosciuta: ${modelClass.name}")
    }
}