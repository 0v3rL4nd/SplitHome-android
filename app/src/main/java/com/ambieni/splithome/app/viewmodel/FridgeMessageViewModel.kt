package com.ambieni.splithome.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ambieni.splithome.app.data.local.entity.FridgeMessageEntity
import com.ambieni.splithome.app.data.local.entity.detail.MessageWithAuthor
import com.ambieni.splithome.app.data.repository.FridgeMessageRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FridgeMessageViewModel(private val repository: FridgeMessageRepository, userVM: UserViewModel) : ViewModel() {

    // Flusso reattivo pronto da mostrare nella RecyclerView (Lista) di Android
    val fridgeMessages: StateFlow<List<MessageWithAuthor>> = repository.allMessagesWithAuthor
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Funzione per scrivere un nuovo post-it (Come quello di Windom Earle!)
    fun postNewMessage(content: String, authorId: Long) {
        // Obbligatorio usare Dispatchers.IO perché facciamo una INSERT nel database Room
        viewModelScope.launch(Dispatchers.IO) {
            val newMessage = FridgeMessageEntity(
                content = content,
                authorId = authorId,
                timestamp = System.currentTimeMillis(),
                householdId = 1L // TODO: Recuperare l'ID reale della casa dell'utente
            )
            repository.postMessage(newMessage)
        }
    }

    // Se un utente vuole cancellare un suo vecchio messaggio
    fun deleteMessage(messageEntity: FridgeMessageEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteMessage(messageEntity)
        }
    }
}