package com.ambieni.splithome.app.ui.household

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ambieni.splithome.R
import com.ambieni.splithome.app.data.local.dao.MemberWithRole

class MemberAdapter(
    private val currentUserId: Long,
    private val isHead: Boolean,
    private val onRemoveClick: (MemberWithRole) -> Unit,
    private val onRoleToggleClick: (MemberWithRole) -> Unit = {}
) : ListAdapter<MemberWithRole, MemberAdapter.ViewHolder>(Diff()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = ViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_member, parent, false)
    )

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), currentUserId, isHead, onRemoveClick, onRoleToggleClick)
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val avatar: TextView = view.findViewById(R.id.text_avatar)
        private val name: TextView = view.findViewById(R.id.text_member_name)
        private val username: TextView = view.findViewById(R.id.text_member_username)
        private val role: TextView = view.findViewById(R.id.text_member_role)
        private val btnRemove: ImageButton = view.findViewById(R.id.btn_remove_member)
        private val btnToggleRole: ImageButton = view.findViewById(R.id.btn_promote_member)

        fun bind(
            item: MemberWithRole,
            currentUserId: Long,
            isHead: Boolean,
            onRemove: (MemberWithRole) -> Unit,
            onToggleRole: (MemberWithRole) -> Unit
        ) {
            val initial = item.user.firstName.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
            avatar.text = initial

            name.text = "${item.user.firstName} ${item.user.lastName}"
            username.text = "@${item.user.username}"

            role.text = item.roleLabel
            // Capo in blu, membro in grigio
            role.setTextColor(
                if (item.isHead)
                    itemView.context.getColor(android.R.color.holo_blue_dark)
                else
                    itemView.context.getColor(android.R.color.darker_gray)
            )

            // Mostra il pulsante rimuovi solo se:
            // - l'utente corrente è capo casa
            // - il membro da rimuovere non è l'utente corrente stesso
            // - il membro da rimuovere non è un altro capo
            val canRemove = isHead && item.user.id != currentUserId && !item.isHead
            btnRemove.visibility = if (canRemove) View.VISIBLE else View.GONE
            btnRemove.setOnClickListener { onRemove(item) }

            // Mostra il pulsante per gestire il ruolo solo se l'utente corrente è capo casa
            // Non si può togliere il ruolo a se stessi qui (per evitare di restare senza capi)
            val canToggle = isHead && item.user.id != currentUserId
            btnToggleRole.visibility = if (canToggle) View.VISIBLE else View.GONE
            
            // Icona diversa se deve promuovere o revocare
            if (item.isHead) {
                btnToggleRole.setImageResource(android.R.drawable.ic_menu_close_clear_cancel)
                btnToggleRole.imageTintList = android.content.res.ColorStateList.valueOf(
                    itemView.context.getColor(android.R.color.holo_red_dark)
                )
            } else {
                btnToggleRole.setImageResource(android.R.drawable.ic_menu_add)
                btnToggleRole.imageTintList = android.content.res.ColorStateList.valueOf(
                    itemView.context.getColor(android.R.color.holo_green_dark)
                )
            }
            
            btnToggleRole.setOnClickListener { onToggleRole(item) }
        }
    }

    class Diff : DiffUtil.ItemCallback<MemberWithRole>() {
        override fun areItemsTheSame(o: MemberWithRole, n: MemberWithRole) =
            o.user.id == n.user.id
        override fun areContentsTheSame(o: MemberWithRole, n: MemberWithRole) = o == n
    }
}
