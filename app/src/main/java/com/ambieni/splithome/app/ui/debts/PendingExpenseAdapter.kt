package com.ambieni.splithome.app.ui.debts

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ambieni.splithome.R
import com.ambieni.splithome.app.data.local.entity.detail.PendingExpenseDetail
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PendingExpenseAdapter(
    private val onCompleteClick: (PendingExpenseDetail) -> Unit
) : ListAdapter<PendingExpenseDetail, PendingExpenseAdapter.ViewHolder>(Diff()) {

    private val dateFormat = SimpleDateFormat("dd/MM/yy", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_pending_expense, parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), dateFormat, onCompleteClick)
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val textName         = view.findViewById<TextView>(R.id.text_pending_name)
        private val textParticipants = view.findViewById<TextView>(R.id.text_pending_participants)
        private val textDate         = view.findViewById<TextView>(R.id.text_pending_date)
        private val btnComplete      = view.findViewById<MaterialButton>(R.id.btn_complete_expense)

        fun bind(
            item: PendingExpenseDetail,
            fmt: SimpleDateFormat,
            onComplete: (PendingExpenseDetail) -> Unit
        ) {
            textName.text = item.itemName

            val participantsText = buildString {
                append("Aggiunta da ${item.creatorFullName}")
                if (!item.participantNames.isNullOrBlank()) {
                    append(" · Con: ${item.participantsDisplay}")
                }
            }
            textParticipants.text = participantsText
            textDate.text = fmt.format(Date(item.dateTimestamp))

            btnComplete.setOnClickListener { onComplete(item) }
            itemView.setOnClickListener { onComplete(item) }
        }
    }

    class Diff : DiffUtil.ItemCallback<PendingExpenseDetail>() {
        override fun areItemsTheSame(o: PendingExpenseDetail, n: PendingExpenseDetail) =
            o.itemId == n.itemId
        override fun areContentsTheSame(o: PendingExpenseDetail, n: PendingExpenseDetail) = o == n
    }
}
