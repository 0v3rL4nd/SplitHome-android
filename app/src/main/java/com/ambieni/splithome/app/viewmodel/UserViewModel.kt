package com.ambieni.splithome.app.viewmodel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambieni.splithome.app.data.local.entity.UserEntity
import com.ambieni.splithome.app.data.repository.HouseholdRepository
import com.ambieni.splithome.app.data.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class UserViewModel(
    private val repository: UserRepository,
    private val householdRepository: HouseholdRepository
) : ViewModel() {

    var loggedInUser: UserEntity? = null

    // Il "Tenant" attualmente selezionato. Inizia come null finché non logghiamo.
    private val _activeHouseholdId = MutableStateFlow<Long?>(null)
    val activeHouseholdId: StateFlow<Long?> = _activeHouseholdId

    // Funzione per cambiare casa dal menu a tendina
    fun switchHousehold(newHouseholdId: Long) {
        _activeHouseholdId.value = newHouseholdId
    }

    // Questo StateFlow verrà "osservato" dalla Activity.
    // Si aggiornerà da solo appena aggiungi un utente!
    val usersList: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Funzione chiamata dal bottone "Salva Coinquilino" nella UI
    fun createNewUser(username: String, firstName: String, lastName: String, role: String, password: String) {
        // Avviamo una Coroutine su Dispatchers.IO (Thread dedicato ai database)
        viewModelScope.launch(Dispatchers.IO) {
            val newUser = UserEntity(
                username = username,
                firstName = firstName,
                lastName = lastName,
                role = role,
                password = password
            )
            repository.addUser(newUser)
        }
    }

    // Restituisce l'utente se le credenziali sono giuste, altrimenti null
    suspend fun login(username: String, password: String): UserEntity? {
        val user = repository.login(username, password)
        if (user != null) {
            loggedInUser = user
        }
        return user
    }

    // Registrazione: Ora accetta anche la password
    fun registerNewUser(username: String, firstName: String, lastName: String, pass: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val newUser = UserEntity(
                username = username,
                firstName = firstName,
                lastName = lastName,
                role = "USER",
                password = pass
            )
            repository.addUser(newUser)
        }
    }

    fun getMyCredits(userId: Long) {}
    fun getMyDebts(userId: Long) {}
}