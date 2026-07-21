package com.ambieni.splithome.app.ui.debts

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ambieni.splithome.R
import com.ambieni.splithome.app.data.local.entity.detail.ExpenseDetail
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ExpenseAdapter(
    private val isHead: Boolean,
    private val onDelete: (ExpenseDetail) -> Unit = {},
    private val onImageClick: (String) -> Unit = {}
) : ListAdapter<ExpenseDetail, ExpenseAdapter.ViewHolder>(Diff()) {

    private val dateFormat = SimpleDateFormat("dd/MM/yy", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_expense, parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), dateFormat, isHead, onDelete, onImageClick)
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val textAmount: TextView = view.findViewById(R.id.text_expense_amount)
        private val textName: TextView = view.findViewById(R.id.text_expense_name)
        private val textBuyer: TextView = view.findViewById(R.id.text_expense_buyer)
        private val textDate: TextView = view.findViewById(R.id.text_expense_date)
        private val layoutReceipt: LinearLayout = view.findViewById(R.id.layout_receipt_preview)
        private val imageReceipt: ImageView = view.findViewById(R.id.image_receipt_thumb)
        private val textNote: TextView = view.findViewById(R.id.text_receipt_note_preview)
        private val btnDelete: ImageButton = view.findViewById(R.id.btn_delete_expense)

        fun bind(
            item: ExpenseDetail, 
            fmt: SimpleDateFormat, 
            isHead: Boolean, 
            onDelete: (ExpenseDetail) -> Unit,
            onImageClick: (String) -> Unit
        ) {
            textAmount.text = String.format("%.2f €", item.totalPrice)
            textName.text = item.itemName
            textBuyer.text = "Pagato da ${item.buyerFullName}"
            textDate.text = fmt.format(Date(item.dateTimestamp))

            val hasImage = !item.receiptImagePath.isNullOrEmpty()
            val hasNote = !item.receiptNote.isNullOrEmpty()

            if (hasImage || hasNote) {
                layoutReceipt.visibility = View.VISIBLE
                if (hasImage) {
                    imageReceipt.visibility = View.VISIBLE
                    val file = File(item.receiptImagePath)
                    if (file.exists()) {
                        imageReceipt.setImageURI(android.net.Uri.fromFile(file))
                        imageReceipt.setOnClickListener { onImageClick(item.receiptImagePath) }
                    }
                } else {
                    imageReceipt.visibility = View.GONE
                    imageReceipt.setOnClickListener(null)
                }
                textNote.text = item.receiptNote ?: ""
                textNote.visibility = if (hasNote) View.VISIBLE else View.GONE
            } else {
                layoutReceipt.visibility = View.GONE
            }
            
            btnDelete.visibility = if (isHead) View.VISIBLE else View.GONE
            btnDelete.setOnClickListener { onDelete(item) }
        }
    }

    class Diff : DiffUtil.ItemCallback<ExpenseDetail>() {
        override fun areItemsTheSame(o: ExpenseDetail, n: ExpenseDetail) = o.itemId == n.itemId
        override fun areContentsTheSame(o: ExpenseDetail, n: ExpenseDetail) = o == n
    }
}
