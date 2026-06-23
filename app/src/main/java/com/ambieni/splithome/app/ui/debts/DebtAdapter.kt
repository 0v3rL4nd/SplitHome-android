package com.ambieni.splithome.app.ui.debts

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ambieni.splithome.R
import com.ambieni.splithome.app.data.local.entity.detail.DebtDetail

class DebtAdapter(private val onPayClicked: (DebtDetail) -> Unit) :
    ListAdapter<DebtDetail, DebtAdapter.DebtViewHolder>(DebtDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DebtViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_debt, parent, false)
        return DebtViewHolder(view, onPayClicked)
    }

    override fun onBindViewHolder(holder: DebtViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DebtViewHolder(itemView: View, private val onPayClicked: (DebtDetail) -> Unit) :
        RecyclerView.ViewHolder(itemView) {

        private val textAmount: TextView = itemView.findViewById(R.id.text_debt_amount)
        private val textDesc: TextView = itemView.findViewById(R.id.text_debt_description)
        private val textCreditor: TextView = itemView.findViewById(R.id.text_debt_creditor)
        private val btnPay: Button = itemView.findViewById(R.id.btn_pay_debt)

        fun bind(debt: DebtDetail) {
            // Formattiamo il double per mostrare due decimali
            textAmount.text = String.format("%.2f €", debt.amountOwed)
            textDesc.text = debt.itemName
            textCreditor.text = "Devi a ${debt.creditorUsername}"

            btnPay.setOnClickListener {
                onPayClicked(debt)
            }
        }
    }

    class DebtDiffCallback : DiffUtil.ItemCallback<DebtDetail>() {
        override fun areItemsTheSame(oldItem: DebtDetail, newItem: DebtDetail): Boolean {
            return oldItem.debtId == newItem.debtId
        }
        override fun areContentsTheSame(oldItem: DebtDetail, newItem: DebtDetail): Boolean {
            return oldItem == newItem
        }
    }
}