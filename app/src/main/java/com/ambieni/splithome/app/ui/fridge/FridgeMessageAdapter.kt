package com.ambieni.splithome.app.ui.fridge

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ambieni.splithome.R
import com.ambieni.splithome.app.data.local.entity.detail.MessageWithAuthor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FridgeMessageAdapter(
    private val currentUserId: Long,
    private val isHead: Boolean,
    private val onDeleteClick: (MessageWithAuthor) -> Unit
) : ListAdapter<MessageWithAuthor, FridgeMessageAdapter.MessageViewHolder>(MessageDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_fridge_message, parent, false)
        return MessageViewHolder(view, onDeleteClick)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        holder.bind(getItem(position), currentUserId, isHead)
    }

    class MessageViewHolder(
        itemView: View,
        private val onDeleteClick: (MessageWithAuthor) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        private val textContent: TextView = itemView.findViewById(R.id.text_message_content)
        private val textAuthor: TextView = itemView.findViewById(R.id.text_message_author)
        private val textTimestamp: TextView = itemView.findViewById(R.id.text_message_timestamp)
        private val btnDelete: ImageButton = itemView.findViewById(R.id.btn_delete_message)

        private val dateFormat = SimpleDateFormat("dd/MM HH:mm", Locale.getDefault())

        fun bind(messageData: MessageWithAuthor, currentUserId: Long, isHead: Boolean) {
            textContent.text = messageData.message.content
            textAuthor.text = "— ${messageData.authorName}"
            textTimestamp.text = dateFormat.format(Date(messageData.message.timestamp))
            
            // Può eliminare se è l'autore O se è il capo casa
            val canDelete = messageData.message.authorId == currentUserId || isHead
            btnDelete.visibility = if (canDelete) View.VISIBLE else View.GONE
            btnDelete.setOnClickListener { onDeleteClick(messageData) }
        }
    }

    class MessageDiffCallback : DiffUtil.ItemCallback<MessageWithAuthor>() {
        override fun areItemsTheSame(o: MessageWithAuthor, n: MessageWithAuthor) =
            o.message.id == n.message.id
        override fun areContentsTheSame(o: MessageWithAuthor, n: MessageWithAuthor) = o == n
    }
}
