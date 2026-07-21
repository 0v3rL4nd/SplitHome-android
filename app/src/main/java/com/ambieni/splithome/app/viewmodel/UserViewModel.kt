package com.ambieni.splithome.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambieni.splithome.app.data.local.dao.MemberWithRole
import com.ambieni.splithome.app.data.local.entity.HouseholdEntity
import com.ambieni.splithome.app.data.local.entity.HouseRole
import com.ambieni.splithome.app.data.local.entity.UserEntity
import com.ambieni.splithome.app.data.repository.HouseholdRepository
import com.ambieni.splithome.app.data.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class UserViewModel(
    private val repository: UserRepository,
    private val householdRepository: HouseholdRepository,
    private val taskRepository: com.ambieni.splithome.app.data.repository.TaskRepository,
    private val financeRepository: com.ambieni.splithome.app.data.repository.FinanceRepository,
    private val fridgeRepository: com.ambieni.splithome.app.data.repository.FridgeMessageRepository
) : ViewModel() {

    // L'utente attualmente loggato sull'app
    private val _loggedInUser = MutableStateFlow<UserEntity?>(null)
    val loggedInUser: StateFlow<UserEntity?> = _loggedInUser

    // L'ID della casa attiva: sorgente di verità per tutti gli altri ViewModel
    private val _activeHouseholdId = MutableStateFlow<Long?>(null)
    val activeHouseholdId: StateFlow<Long?> = _activeHouseholdId

    // Lista delle case dell'utente loggato (aggiornata reattivamente)
    val householdsForUser: StateFlow<List<HouseholdEntity>> = _loggedInUser
        .flatMapLatest { user ->
            if (user != null) householdRepository.getHouseholdsForUser(user.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Lista degli utenti nella casa attiva (usata ovunque: AddTask, Expenses, Profile)
    val houseMembers: StateFlow<List<UserEntity>> = _activeHouseholdId
        .flatMapLatest { id ->
            if (id != null) repository.getUsersByHousehold(id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Alias — stesso Flow, evita di aprire una seconda connessione al DB
    val usersList: StateFlow<List<UserEntity>> get() = houseMembers

    // Membri con ruolo della casa attiva (usato nel pannello casa)
    val membersWithRole: StateFlow<List<MemberWithRole>> = _activeHouseholdId
        .flatMapLatest { id ->
            if (id != null) householdRepository.getMembersWithRole(id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Restituisce true se l'utente loggato è CAPO (HEAD) nella casa attiva
    private val _isHeadInHouse = MutableStateFlow(false)
    val isHeadInHouse: StateFlow<Boolean> = _isHeadInHouse

    // Restituisce true se l'utente è un ADMIN DI SISTEMA
    val isSystemAdmin: StateFlow<Boolean> = _loggedInUser
        .flatMapLatest { user -> flowOf(user?.role == "SYSTEM_ADMIN") }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    // --- DATI GLOBALI (SOLO SYSTEM ADMIN) ---
    val allGlobalUsers: Flow<List<UserEntity>> = repository.allUsers
    val allGlobalHouseholds: Flow<List<HouseholdEntity>> = householdRepository.getAllHouseholds()
    val allGlobalTasks: Flow<List<com.ambieni.splithome.app.data.local.entity.detail.TaskDetail>> = taskRepository.getAllGlobalTasks()
    val allGlobalExpenses: Flow<List<com.ambieni.splithome.app.data.local.entity.detail.ExpenseDetail>> = financeRepository.getAllGlobalExpenses()
    val allGlobalMessages: Flow<List<com.ambieni.splithome.app.data.local.entity.detail.MessageWithAuthor>> = fridgeRepository.getAllGlobalMessages()

    /**
     * Ripristina la sessione all'avvio dell'app dai dati persistiti.
     */
    fun restoreSession(userId: Long, householdId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val user = repository.getUserById(userId)
            _loggedInUser.value = user
            if (user != null && householdId > 0) {
                _activeHouseholdId.value = householdId
                checkHeadRole(user.id, householdId)
            }
        }
    }

    /**
     * Tenta il login. Restituisce l'utente se riuscito, null altrimenti.
     */
    suspend fun login(username: String, password: String): UserEntity? {
        val user = withContext(Dispatchers.IO) {
            repository.login(username, password)
        }
        if (user != null) {
            _loggedInUser.value = user
        }
        return user
    }

    /**
     * Registra un nuovo utente con ruolo USER.
     */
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

    /**
     * Cambia la casa attiva (es. da un dropdown nel menu).
     */
    fun switchHousehold(newHouseholdId: Long) {
        _activeHouseholdId.value = newHouseholdId
        val userId = _loggedInUser.value?.id ?: return
        viewModelScope.launch(Dispatchers.IO) {
            checkHeadRole(userId, newHouseholdId)
        }
    }

    /**
     * Crea una nuova casa e associa l'utente come ADMIN.
     * Restituisce l'ID della nuova casa.
     */
    suspend fun createHousehold(name: String): Long? {
        val user = _loggedInUser.value ?: return null
        return withContext(Dispatchers.IO) {
            val inviteCode = UUID.randomUUID().toString().take(8).uppercase()
            val newHousehold = HouseholdEntity(name = name, inviteCode = inviteCode)
            val newId = householdRepository.createHousehold(newHousehold)
            householdRepository.joinHousehold(user.id, newId, HouseRole.HEAD)
            _activeHouseholdId.value = newId
            _isHeadInHouse.value = true
            newId
        }
    }

    /**
     * Fa unire l'utente a una casa tramite codice invito.
     * Restituisce true se il codice è valido, false altrimenti.
     */
    suspend fun joinHousehold(inviteCode: String): Boolean {
        val user = _loggedInUser.value ?: return false
        return withContext(Dispatchers.IO) {
            val household = householdRepository.findHouseholdByCode(inviteCode)
            if (household != null) {
                householdRepository.joinHousehold(user.id, household.id, HouseRole.MEMBER)
                _activeHouseholdId.value = household.id
                _isHeadInHouse.value = false
                true
            } else {
                false
            }
        }
    }

    /**
     * Abbandona la casa attiva. Se l'utente era l'ultimo membro, distrugge la casa.
     */
    suspend fun leaveCurrentHousehold(): Boolean {
        val user = _loggedInUser.value ?: return false
        val householdId = _activeHouseholdId.value ?: return false
        return withContext(Dispatchers.IO) {
            householdRepository.removeMember(user.id, householdId)
            val remaining = householdRepository.getMemberCount(householdId)
            if (remaining == 0) {
                // Auto-distruzione: ultimo membro uscito — usa la query diretta per ID
                householdRepository.deleteHouseholdById(householdId)
            }
            _activeHouseholdId.value = null
            _isHeadInHouse.value = false
            true
        }
    }

    /**
     * Rimuove un membro dalla casa (solo CAPO).
     */
    fun removeMember(memberId: Long) {
        val householdId = _activeHouseholdId.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            householdRepository.removeMember(memberId, householdId)
        }
    }

    /**
     * Promuove un membro a CAPO (solo CAPO).
     */
    fun promoteMember(memberId: Long) {
        val householdId = _activeHouseholdId.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            householdRepository.promoteToHead(memberId, householdId)
        }
    }

    /**
     * Revoca il ruolo di CAPO a un membro (solo CAPO).
     */
    fun demoteMember(memberId: Long) {
        val householdId = _activeHouseholdId.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            householdRepository.demoteToMember(memberId, householdId)
            // Se l'utente declassa se stesso, aggiorniamo lo stato locale
            if (memberId == _loggedInUser.value?.id) {
                _isHeadInHouse.value = false
            }
        }
    }

    /**
     * Aggiorna nome e cognome dell'utente loggato.
     */
    fun updateProfile(firstName: String, lastName: String) {
        val current = _loggedInUser.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val updated = current.copy(firstName = firstName, lastName = lastName)
            repository.updateUser(updated)
            _loggedInUser.value = updated
        }
    }

    /**
     * Logout: pulisce la sessione in memoria.
     */
    fun logout() {
        _loggedInUser.value = null
        _activeHouseholdId.value = null
        _isHeadInHouse.value = false
    }

    // --- AZIONI SYSTEM ADMIN ---
    fun systemDeleteUser(user: UserEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteUser(user)
        }
    }

    fun systemDeleteHousehold(household: HouseholdEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            householdRepository.deleteHousehold(household)
        }
    }

    fun systemDeleteTask(task: com.ambieni.splithome.app.data.local.entity.TaskEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            taskRepository.deleteTask(task)
        }
    }

    fun systemDeleteExpense(itemId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            financeRepository.deleteExpenseById(itemId)
        }
    }

    fun systemDeleteMessage(message: com.ambieni.splithome.app.data.local.entity.FridgeMessageEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            fridgeRepository.deleteMessage(message)
        }
    }

    private suspend fun checkHeadRole(userId: Long, householdId: Long) {
        val role = householdRepository.getRoleInHouse(userId, householdId)
        _isHeadInHouse.value = role == HouseRole.HEAD.name
    }
}
