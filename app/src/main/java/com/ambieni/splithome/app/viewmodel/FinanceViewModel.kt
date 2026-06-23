package com.ambieni.splithome.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambieni.splithome.app.data.local.entity.DebtEntity
import com.ambieni.splithome.app.data.local.entity.ItemEntity
import com.ambieni.splithome.app.data.local.entity.detail.DebtDetail
import com.ambieni.splithome.app.data.repository.FinanceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FinanceViewModel(
    private val repository: FinanceRepository,
    private val userViewModel: UserViewModel
) : ViewModel() {

    // Variabile che memorizza l'utente attualmente loggato sull'app
    private var currentUserId: Long = 1L

    // Flussi reattivi per i Bilanci (Debiti e Crediti dell'utente)
    private val _myDebts = MutableStateFlow<List<DebtDetail>>(emptyList())
    val myDebts: StateFlow<List<DebtDetail>> = _myDebts.asStateFlow()

    private val _myCredits = MutableStateFlow<List<DebtDetail>>(emptyList())
    val myCredits: StateFlow<List<DebtDetail>> = _myCredits.asStateFlow()

    // Chiamata quando l'utente fa il login per caricare i suoi bilanci
    fun loadBalancesForUser(userId: Long) {
        currentUserId = userId
        val householdId = userViewModel.activeHouseholdId.value ?: return

        viewModelScope.launch {
            repository.getDebtsForUser(userId, householdId).collect { debts ->
                _myDebts.value = debts
            }
        }
        viewModelScope.launch {
            repository.getCreditsForUser(userId, householdId).collect { credits ->
                _myCredits.value = credits
            }
        }
    }

    /**
     * ALGORITMO DI RIPARTIZIONE DELLE SPESE (Core Logic)
     * Es: Dale compra la Torta (24€) e la divide con Harry e Audrey.
     */
    fun addSharedExpense(itemName: String, totalAmount: Double, buyerId: Long, sharedWithUserIds: List<Long>) {
        val householdId = userViewModel.activeHouseholdId.value ?: return

        viewModelScope.launch(Dispatchers.IO) {

            // 1. Creiamo e salviamo lo scontrino
            val newItem = ItemEntity(
                name = itemName,
                description = "Spesa condivisa",
                price = totalAmount,
                isPurchased = true,
                boughtByUserId = buyerId,
                householdId = householdId
            )
            // SQLite inserisce la riga e ci restituisce l'ID generato
            val generatedItemId = repository.saveExpense(newItem)

            // 2. Calcolo della quota matematica
            // Il totale va diviso tra i partecipanti + il compratore stesso
            val totalPeople = sharedWithUserIds.size + 1
            val sharePerPerson = totalAmount / totalPeople

            // 3. Generazione dei debiti
            val debtsToInsert = sharedWithUserIds.map { debtorId ->
                DebtEntity(
                    itemId = generatedItemId,
                    debtorUserId = debtorId,
                    amountOwed = sharePerPerson,
                    isPaid = false,
                    householdId = householdId
                )
            }

            // 4. Salviamo i debiti nel DB
            repository.insertMultipleDebts(debtsToInsert)
        }
    }
}
