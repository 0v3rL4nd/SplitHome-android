package com.ambieni.splithome.app.ui.fridge

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ambieni.splithome.R
import com.ambieni.splithome.app.data.local.entity.detail.MessageWithAuthor

class FridgeMessageAdapter : ListAdapter<MessageWithAuthor, FridgeMessageAdapter.MessageViewHolder>(MessageDiffCallback()) {

    // 1. Colleghiamo il file XML (item_fridge_message) a Kotlin
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_fridge_message, parent, false)
        return MessageViewHolder(view)
    }

    // 2. Inseriamo i dati veri (presi dal DB) nelle TextView
    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        val currentMessage = getItem(position)
        holder.bind(currentMessage)
    }

    // Il ViewHolder "mantiene" i riferimenti alle TextView per non doverle cercare ogni volta (ottimizzazione)
    class MessageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textContent: TextView = itemView.findViewById(R.id.text_message_content)
        private val textAuthor: TextView = itemView.findViewById(R.id.text_message_author)

        fun bind(messageData: MessageWithAuthor) {
            textContent.text = messageData.message.content
            textAuthor.text = "- Scritto da ${messageData.authorName}"
        }
    }

    // DiffUtil: L'algoritmo intelligente che capisce quali post-it sono nuovi, modificati o eliminati
    class MessageDiffCallback : DiffUtil.ItemCallback<MessageWithAuthor>() {
        override fun areItemsTheSame(oldItem: MessageWithAuthor, newItem: MessageWithAuthor): Boolean {
            // Controlla se l'ID del messaggio nel database è lo stesso
            return oldItem.message.id == newItem.message.id
        }

        override fun areContentsTheSame(oldItem: MessageWithAuthor, newItem: MessageWithAuthor): Boolean {
            // Controlla se il testo è cambiato
            return oldItem == newItem
        }
    }
}