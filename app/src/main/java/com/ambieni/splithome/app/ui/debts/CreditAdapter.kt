package com.ambieni.splithome.app.ui.debts

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ambieni.splithome.R
import com.ambieni.splithome.app.data.local.entity.detail.DebtDetail

/**
 * Adapter per la sezione "Mi devono..." nel FinanceFragment.
 * Mostra i crediti (l'utente loggato è il creditore).
 */
class CreditAdapter : ListAdapter<DebtDetail, CreditAdapter.CreditViewHolder>(CreditDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CreditViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_credit, parent, false)
        return CreditViewHolder(view)
    }

    override fun onBindViewHolder(holder: CreditViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class CreditViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textAmount: TextView = itemView.findViewById(R.id.text_credit_amount)
        private val textDesc: TextView = itemView.findViewById(R.id.text_credit_description)
        private val textDebtor: TextView = itemView.findViewById(R.id.text_credit_debtor)

        fun bind(credit: DebtDetail) {
            textAmount.text = String.format("+ %.2f €", credit.amountOwed)
            textDesc.text = credit.itemName
            // In un credito, creditorUsername contiene il nome del debitore
            textDebtor.text = "${credit.creditorUsername} ti deve restituire"
        }
    }

    class CreditDiffCallback : DiffUtil.ItemCallback<DebtDetail>() {
        override fun areItemsTheSame(o: DebtDetail, n: DebtDetail) = o.debtId == n.debtId
        override fun areContentsTheSame(o: DebtDetail, n: DebtDetail) = o == n
    }
}
