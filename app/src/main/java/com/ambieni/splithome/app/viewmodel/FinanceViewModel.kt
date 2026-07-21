package com.ambieni.splithome.app.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambieni.splithome.app.data.local.entity.DebtEntity
import com.ambieni.splithome.app.data.local.entity.ItemEntity
import com.ambieni.splithome.app.data.local.entity.detail.DebtDetail
import com.ambieni.splithome.app.data.local.entity.detail.ExpenseDetail
import com.ambieni.splithome.app.data.local.entity.detail.PendingExpenseDetail
import com.ambieni.splithome.app.data.repository.FinanceRepository
import com.ambieni.splithome.app.notification.PushNotificationSim
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class FinanceViewModel(
    private val repository: FinanceRepository,
    private val userViewModel: UserViewModel
) : ViewModel() {

    private data class FinanceKey(val userId: Long, val householdId: Long)

    private val financeKey: StateFlow<FinanceKey?> = combine(
        userViewModel.loggedInUser,
        userViewModel.activeHouseholdId
    ) { user, householdId ->
        if (user != null && householdId != null) FinanceKey(user.id, householdId) else null
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // -----------------------------------------------------------------------
    // TAB SPESE — storico spese completate
    // -----------------------------------------------------------------------
    val completedExpenses: StateFlow<List<ExpenseDetail>> = userViewModel.activeHouseholdId
        .filterNotNull()
        .flatMapLatest { householdId -> repository.getCompletedExpenses(householdId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // -----------------------------------------------------------------------
    // TAB BILANCIO — pendenti + debiti + crediti
    // -----------------------------------------------------------------------
    val pendingExpenses: StateFlow<List<PendingExpenseDetail>> = userViewModel.activeHouseholdId
        .filterNotNull()
        .flatMapLatest { householdId -> repository.getPendingExpenses(householdId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myDebts: StateFlow<List<DebtDetail>> = financeKey
        .filterNotNull()
        .flatMapLatest { key -> repository.getDebtsForUser(key.userId, key.householdId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myCredits: StateFlow<List<DebtDetail>> = financeKey
        .filterNotNull()
        .flatMapLatest { key -> repository.getCreditsForUser(key.userId, key.householdId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // -----------------------------------------------------------------------
    // AZIONI
    // -----------------------------------------------------------------------

    /**
     * Crea una voce nella lista della spesa SENZA prezzo.
     * Genera segnaposto DebtEntity(amountOwed=0) per ogni partecipante.
     * Il prezzo reale viene inserito in seguito nel Bilancio.
     */
    fun createShoppingEntry(itemName: String, sharedWithUserIds: List<Long>, context: Context) {
        val user        = userViewModel.loggedInUser.value ?: return
        val householdId = userViewModel.activeHouseholdId.value ?: return

        viewModelScope.launch(Dispatchers.IO) {
            val newItem = ItemEntity(
                name           = itemName,
                description    = "",
                price          = 0.0,
                isPurchased    = false,
                isCompleted    = false,
                boughtByUserId = user.id,
                householdId    = householdId
            )
            val itemId = repository.saveExpense(newItem)

            val placeholders = sharedWithUserIds.map { debtorId ->
                DebtEntity(
                    itemId       = itemId,
                    debtorUserId = debtorId,
                    amountOwed   = 0.0,
                    isPaid       = false,
                    householdId  = householdId
                )
            }
            repository.insertMultipleDebts(placeholders)
            
            // Simula invio notifica push
            PushNotificationSim.sendRealTimeNotification(
                context,
                "Nuova spesa in lista",
                "${user.firstName} ha aggiunto '$itemName' alla lista della spesa."
            )
        }
    }

    /**
     * Completa una voce pendente inserendo il prezzo reale.
     * Aggiorna l'item (isCompleted=true, price, receiptNote) e
     * ricalcola amountOwed = totalPrice / (numero partecipanti).
     *
     * NOTA: Se il compratore è tra i partecipanti, la sua quota non genera un debito verso se stesso.
     */
    fun completePendingExpense(itemId: Long, totalPrice: Double, receiptNote: String, context: Context, imagePath: String? = null) {
        val user = userViewModel.loggedInUser.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val debtors = repository.getDebtorIdsForItem(itemId)
            val participantCount = debtors.size
            
            if (participantCount > 0) {
                val pricePerPerson = totalPrice / participantCount
                
                // Aggiorniamo l'item come completato e impostiamo chi ha effettivamente pagato (il buyer)
                repository.completeExpense(itemId, totalPrice, receiptNote, pricePerPerson, user.id, imagePath)
                
                // Rimuoviamo l'eventuale debito "verso se stessi" se il compratore era incluso
                repository.removeSelfDebt(itemId, user.id)
            } else {
                // Spesa solo per se stessi o nessun partecipante
                repository.completeExpense(itemId, totalPrice, receiptNote, 0.0, user.id, imagePath)
            }
            
            // SIMULAZIONE PUSH
            PushNotificationSim.sendRealTimeNotification(
                context,
                "Spesa completata",
                "${user.firstName} ha inserito il prezzo per una spesa: ${String.format(java.util.Locale.getDefault(), "%.2f €", totalPrice)}"
            )
        }
    }

    /** Salda un debito: lo rimuove dalla vista. */
    fun markDebtAsPaid(debt: DebtDetail, context: Context) {
        val user = userViewModel.loggedInUser.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteDebtById(debt.debtId)
            
            // SIMULAZIONE PUSH
            PushNotificationSim.sendRealTimeNotification(
                context,
                "Debito saldato",
                "${user.firstName} ha saldato un debito per: ${debt.itemName}"
            )
        }
    }

    /** Elimina una spesa e tutti i relativi debiti (solo CAPO). */
    fun deleteExpense(itemId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteExpenseById(itemId)
        }
    }
}
