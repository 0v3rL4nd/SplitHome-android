package com.ambieni.splithome.app.ui.household

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ambieni.splithome.R
import com.ambieni.splithome.app.data.local.entity.HouseholdEntity

class HouseholdCardAdapter(
    private val onHouseholdSelected: (HouseholdEntity) -> Unit,
    private val onOpenDetail: (HouseholdEntity) -> Unit
) : ListAdapter<HouseholdCardAdapter.HouseholdItem, HouseholdCardAdapter.ViewHolder>(Diff()) {

    data class HouseholdItem(
        val household: HouseholdEntity,
        val isActive: Boolean,
        val isSelected: Boolean = false
    )

    private var selectedId: Long? = null

    fun submitHouseholds(list: List<HouseholdEntity>, activeId: Long?) {
        if (selectedId == null) selectedId = activeId
        submitList(list.map { HouseholdItem(it, it.id == activeId, it.id == selectedId) })
    }

    fun getSelectedHousehold(): HouseholdEntity? =
        currentList.firstOrNull { it.isSelected }?.household

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_household_card, parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(
            item = getItem(position),
            onSelect = { tapped ->
                selectedId = tapped.id
                submitList(currentList.map { it.copy(isSelected = it.household.id == tapped.id) })
                onHouseholdSelected(tapped)
            },
            onDetail = { household -> onOpenDetail(household) }
        )
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val indicator    = view.findViewById<View>(R.id.view_active_indicator)
        private val textName     = view.findViewById<TextView>(R.id.text_household_name)
        private val textCode     = view.findViewById<TextView>(R.id.text_household_code)
        private val textBadge    = view.findViewById<TextView>(R.id.text_active_badge)
        private val btnDetail    = view.findViewById<Button>(R.id.btn_open_household)

        fun bind(
            item: HouseholdItem,
            onSelect: (HouseholdEntity) -> Unit,
            onDetail: (HouseholdEntity) -> Unit
        ) {
            textName.text = item.household.name
            textCode.text = "Codice: ${item.household.inviteCode}"

            textBadge.visibility  = if (item.isActive)   View.VISIBLE   else View.GONE
            indicator.visibility  = if (item.isSelected) View.VISIBLE   else View.INVISIBLE
            itemView.alpha        = if (item.isSelected) 1f else 0.85f

            itemView.setOnClickListener  { onSelect(item.household) }
            btnDetail.setOnClickListener { onDetail(item.household) }
        }
    }

    class Diff : DiffUtil.ItemCallback<HouseholdItem>() {
        override fun areItemsTheSame(o: HouseholdItem, n: HouseholdItem) =
            o.household.id == n.household.id
        override fun areContentsTheSame(o: HouseholdItem, n: HouseholdItem) = o == n
    }
}
