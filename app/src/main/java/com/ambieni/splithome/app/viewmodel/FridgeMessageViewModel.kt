package com.ambieni.splithome.app.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambieni.splithome.app.data.local.entity.FridgeMessageEntity
import com.ambieni.splithome.app.data.local.entity.detail.MessageWithAuthor
import com.ambieni.splithome.app.data.repository.FridgeMessageRepository
import com.ambieni.splithome.app.notification.PushNotificationSim
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class FridgeMessageViewModel(
    private val repository: FridgeMessageRepository,
    private val userViewModel: UserViewModel
) : ViewModel() {

    // Messaggi reattivi filtrati per la casa attiva
    val fridgeMessages: StateFlow<List<MessageWithAuthor>> = userViewModel.activeHouseholdId
        .filterNotNull()
        .flatMapLatest { tenantId ->
            repository.getMessagesByHousehold(tenantId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun postNewMessage(content: String, context: Context) {
        val user = userViewModel.loggedInUser.value ?: return
        val householdId = userViewModel.activeHouseholdId.value ?: return

        viewModelScope.launch(Dispatchers.IO) {
            val newMessage = FridgeMessageEntity(
                content = content,
                authorId = user.id,
                timestamp = System.currentTimeMillis(),
                householdId = householdId
            )
            repository.postMessage(newMessage)
            
            // Simula invio notifica push agli altri membri
            PushNotificationSim.sendRealTimeNotification(
                context,
                "Nuovo messaggio in bacheca",
                "${user.firstName} ha scritto: $content"
            )
        }
    }

    fun deleteMessage(messageEntity: FridgeMessageEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteMessage(messageEntity)
        }
    }
}
