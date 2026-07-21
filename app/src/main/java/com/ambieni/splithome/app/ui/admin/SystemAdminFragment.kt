package com.ambieni.splithome.app.ui.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ambieni.splithome.MainActivity
import com.ambieni.splithome.R
import com.ambieni.splithome.app.data.local.entity.HouseholdEntity
import com.ambieni.splithome.app.data.local.entity.UserEntity
import com.ambieni.splithome.app.viewmodel.UserViewModel
import kotlinx.coroutines.launch

class SystemAdminFragment : Fragment() {

    private val userViewModel: UserViewModel by activityViewModels {
        (requireActivity() as MainActivity).viewModelFactory
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_system_admin, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerUsers = view.findViewById<RecyclerView>(R.id.recycler_all_users)
        val recyclerHouses = view.findViewById<RecyclerView>(R.id.recycler_all_households)
        val recyclerTasks = view.findViewById<RecyclerView>(R.id.recycler_all_tasks)
        val recyclerExpenses = view.findViewById<RecyclerView>(R.id.recycler_all_expenses)
        val recyclerMessages = view.findViewById<RecyclerView>(R.id.recycler_all_messages)

        val userAdapter = GlobalUserAdapter { user -> confirmDeleteUser(user) }
        recyclerUsers.layoutManager = LinearLayoutManager(requireContext())
        recyclerUsers.adapter = userAdapter

        val houseAdapter = GlobalHouseAdapter { house -> confirmDeleteHouse(house) }
        recyclerHouses.layoutManager = LinearLayoutManager(requireContext())
        recyclerHouses.adapter = houseAdapter

        val taskAdapter = GlobalTaskAdapter { task -> 
            userViewModel.systemDeleteTask(task.task)
            Toast.makeText(requireContext(), "Faccenda eliminata", Toast.LENGTH_SHORT).show()
        }
        recyclerTasks.layoutManager = LinearLayoutManager(requireContext())
        recyclerTasks.adapter = taskAdapter

        val expenseAdapter = GlobalExpenseAdapter { expense -> 
            userViewModel.systemDeleteExpense(expense.itemId)
            Toast.makeText(requireContext(), "Spesa eliminata", Toast.LENGTH_SHORT).show()
        }
        recyclerExpenses.layoutManager = LinearLayoutManager(requireContext())
        recyclerExpenses.adapter = expenseAdapter

        val messageAdapter = GlobalMessageAdapter { message -> 
            userViewModel.systemDeleteMessage(message.message)
            Toast.makeText(requireContext(), "Messaggio eliminato", Toast.LENGTH_SHORT).show()
        }
        recyclerMessages.layoutManager = LinearLayoutManager(requireContext())
        recyclerMessages.adapter = messageAdapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { userViewModel.allGlobalUsers.collect { userAdapter.submitList(it) } }
                launch { userViewModel.allGlobalHouseholds.collect { houseAdapter.submitList(it) } }
                launch { userViewModel.allGlobalTasks.collect { taskAdapter.submitList(it) } }
                launch { userViewModel.allGlobalExpenses.collect { expenseAdapter.submitList(it) } }
                launch { userViewModel.allGlobalMessages.collect { messageAdapter.submitList(it) } }
            }
        }
    }

    private fun confirmDeleteUser(user: UserEntity) {
        AlertDialog.Builder(requireContext())
            .setTitle("Elimina Utente")
            .setMessage("Vuoi eliminare definitivamente l'utente ${user.username}?")
            .setPositiveButton("Elimina") { _, _ ->
                userViewModel.systemDeleteUser(user)
                Toast.makeText(requireContext(), "Utente eliminato", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Annulla", null)
            .show()
    }

    private fun confirmDeleteHouse(house: HouseholdEntity) {
        AlertDialog.Builder(requireContext())
            .setTitle("Elimina Casa")
            .setMessage("Vuoi eliminare definitivamente la casa ${house.name} e tutti i suoi dati?")
            .setPositiveButton("Elimina") { _, _ ->
                userViewModel.systemDeleteHousehold(house)
                Toast.makeText(requireContext(), "Casa eliminata", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Annulla", null)
            .show()
    }
}

// --- ADAPTERS SEMPLICI PER ADMIN ---

class GlobalUserAdapter(private val onDelete: (UserEntity) -> Unit) : androidx.recyclerview.widget.ListAdapter<UserEntity, GlobalUserAdapter.VH>(UserDiff()) {
    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val t: TextView = v.findViewById(android.R.id.text1)
        val b: ImageButton = ImageButton(v.context).apply { 
            setImageResource(android.R.drawable.ic_menu_delete)
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
        }
    }
    override fun onCreateViewHolder(p: ViewGroup, t: Int): VH {
        val layout = android.widget.LinearLayout(p.context).apply {
            orientation = android.widget.LinearLayout.HORIZONTAL
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setPadding(16, 16, 16, 16)
        }
        val text = TextView(p.context).apply { 
            id = android.R.id.text1
            layoutParams = android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val btn = ImageButton(p.context).apply {
            id = android.R.id.button1
            setImageResource(android.R.drawable.ic_menu_delete)
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
        }
        layout.addView(text)
        layout.addView(btn)
        return VH(layout)
    }
    override fun onBindViewHolder(h: VH, p: Int) {
        val item = getItem(p)
        (h.itemView as android.widget.LinearLayout).findViewById<TextView>(android.R.id.text1).text = "${item.firstName} ${item.lastName} (@${item.username}) [${item.role}]"
        (h.itemView as android.widget.LinearLayout).findViewById<ImageButton>(android.R.id.button1).setOnClickListener { onDelete(item) }
    }
    class UserDiff : androidx.recyclerview.widget.DiffUtil.ItemCallback<UserEntity>() {
        override fun areItemsTheSame(o: UserEntity, n: UserEntity) = o.id == n.id
        override fun areContentsTheSame(o: UserEntity, n: UserEntity) = o == n
    }
}

class GlobalHouseAdapter(private val onDelete: (HouseholdEntity) -> Unit) : androidx.recyclerview.widget.ListAdapter<HouseholdEntity, GlobalHouseAdapter.VH>(HouseDiff()) {
    class VH(v: View) : RecyclerView.ViewHolder(v) { }
    override fun onCreateViewHolder(p: ViewGroup, t: Int): VH {
        val layout = android.widget.LinearLayout(p.context).apply {
            orientation = android.widget.LinearLayout.HORIZONTAL
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setPadding(16, 16, 16, 16)
        }
        val text = TextView(p.context).apply { 
            id = android.R.id.text1
            layoutParams = android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val btn = ImageButton(p.context).apply {
            id = android.R.id.button1
            setImageResource(android.R.drawable.ic_menu_delete)
            setBackgroundColor(android.graphics.Color.TRANSPARENT)
        }
        layout.addView(text)
        layout.addView(btn)
        return VH(layout)
    }
    override fun onBindViewHolder(h: VH, p: Int) {
        val item = getItem(p)
        (h.itemView as android.widget.LinearLayout).findViewById<TextView>(android.R.id.text1).text = "${item.name} (${item.inviteCode})"
        (h.itemView as android.widget.LinearLayout).findViewById<ImageButton>(android.R.id.button1).setOnClickListener { onDelete(item) }
    }
    class HouseDiff : androidx.recyclerview.widget.DiffUtil.ItemCallback<HouseholdEntity>() {
        override fun areItemsTheSame(o: HouseholdEntity, n: HouseholdEntity) = o.id == n.id
        override fun areContentsTheSame(o: HouseholdEntity, n: HouseholdEntity) = o == n
    }
}

class GlobalTaskAdapter(private val onDelete: (com.ambieni.splithome.app.data.local.entity.detail.TaskDetail) -> Unit) : androidx.recyclerview.widget.ListAdapter<com.ambieni.splithome.app.data.local.entity.detail.TaskDetail, GlobalTaskAdapter.VH>(TaskDiff()) {
    class VH(v: View) : RecyclerView.ViewHolder(v) { }
    override fun onCreateViewHolder(p: ViewGroup, t: Int): VH {
        val layout = android.widget.LinearLayout(p.context).apply {
            orientation = android.widget.LinearLayout.HORIZONTAL
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setPadding(16, 16, 16, 16)
        }
        val text = TextView(p.context).apply { id = android.R.id.text1; layoutParams = android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f) }
        val btn = ImageButton(p.context).apply { id = android.R.id.button1; setImageResource(android.R.drawable.ic_menu_delete); setBackgroundColor(android.graphics.Color.TRANSPARENT) }
        layout.addView(text); layout.addView(btn)
        return VH(layout)
    }
    override fun onBindViewHolder(h: VH, p: Int) {
        val item = getItem(p)
        (h.itemView as android.widget.LinearLayout).findViewById<TextView>(android.R.id.text1).text = "[${item.householdName}] ${item.task.title} (Ass: ${item.assignedUserName})"
        (h.itemView as android.widget.LinearLayout).findViewById<ImageButton>(android.R.id.button1).setOnClickListener { onDelete(item) }
    }
    class TaskDiff : androidx.recyclerview.widget.DiffUtil.ItemCallback<com.ambieni.splithome.app.data.local.entity.detail.TaskDetail>() {
        override fun areItemsTheSame(o: com.ambieni.splithome.app.data.local.entity.detail.TaskDetail, n: com.ambieni.splithome.app.data.local.entity.detail.TaskDetail) = o.task.id == n.task.id
        override fun areContentsTheSame(o: com.ambieni.splithome.app.data.local.entity.detail.TaskDetail, n: com.ambieni.splithome.app.data.local.entity.detail.TaskDetail) = o == n
    }
}

class GlobalExpenseAdapter(private val onDelete: (com.ambieni.splithome.app.data.local.entity.detail.ExpenseDetail) -> Unit) : androidx.recyclerview.widget.ListAdapter<com.ambieni.splithome.app.data.local.entity.detail.ExpenseDetail, GlobalExpenseAdapter.VH>(ExpDiff()) {
    class VH(v: View) : RecyclerView.ViewHolder(v) { }
    override fun onCreateViewHolder(p: ViewGroup, t: Int): VH {
        val layout = android.widget.LinearLayout(p.context).apply {
            orientation = android.widget.LinearLayout.HORIZONTAL
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setPadding(16, 16, 16, 16)
        }
        val text = TextView(p.context).apply { id = android.R.id.text1; layoutParams = android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f) }
        val btn = ImageButton(p.context).apply { id = android.R.id.button1; setImageResource(android.R.drawable.ic_menu_delete); setBackgroundColor(android.graphics.Color.TRANSPARENT) }
        layout.addView(text); layout.addView(btn)
        return VH(layout)
    }
    override fun onBindViewHolder(h: VH, p: Int) {
        val item = getItem(p)
        (h.itemView as android.widget.LinearLayout).findViewById<TextView>(android.R.id.text1).text = "[${item.householdName}] ${item.itemName} (${item.totalPrice}€)"
        (h.itemView as android.widget.LinearLayout).findViewById<ImageButton>(android.R.id.button1).setOnClickListener { onDelete(item) }
    }
    class ExpDiff : androidx.recyclerview.widget.DiffUtil.ItemCallback<com.ambieni.splithome.app.data.local.entity.detail.ExpenseDetail>() {
        override fun areItemsTheSame(o: com.ambieni.splithome.app.data.local.entity.detail.ExpenseDetail, n: com.ambieni.splithome.app.data.local.entity.detail.ExpenseDetail) = o.itemId == n.itemId
        override fun areContentsTheSame(o: com.ambieni.splithome.app.data.local.entity.detail.ExpenseDetail, n: com.ambieni.splithome.app.data.local.entity.detail.ExpenseDetail) = o == n
    }
}

class GlobalMessageAdapter(private val onDelete: (com.ambieni.splithome.app.data.local.entity.detail.MessageWithAuthor) -> Unit) : androidx.recyclerview.widget.ListAdapter<com.ambieni.splithome.app.data.local.entity.detail.MessageWithAuthor, GlobalMessageAdapter.VH>(MsgDiff()) {
    class VH(v: View) : RecyclerView.ViewHolder(v) { }
    override fun onCreateViewHolder(p: ViewGroup, t: Int): VH {
        val layout = android.widget.LinearLayout(p.context).apply {
            orientation = android.widget.LinearLayout.HORIZONTAL
            layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setPadding(16, 16, 16, 16)
        }
        val text = TextView(p.context).apply { id = android.R.id.text1; layoutParams = android.widget.LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f) }
        val btn = ImageButton(p.context).apply { id = android.R.id.button1; setImageResource(android.R.drawable.ic_menu_delete); setBackgroundColor(android.graphics.Color.TRANSPARENT) }
        layout.addView(text); layout.addView(btn)
        return VH(layout)
    }
    override fun onBindViewHolder(h: VH, p: Int) {
        val item = getItem(p)
        (h.itemView as android.widget.LinearLayout).findViewById<TextView>(android.R.id.text1).text = "[${item.householdName}] ${item.authorName}: ${item.message.content}"
        (h.itemView as android.widget.LinearLayout).findViewById<ImageButton>(android.R.id.button1).setOnClickListener { onDelete(item) }
    }
    class MsgDiff : androidx.recyclerview.widget.DiffUtil.ItemCallback<com.ambieni.splithome.app.data.local.entity.detail.MessageWithAuthor>() {
        override fun areItemsTheSame(o: com.ambieni.splithome.app.data.local.entity.detail.MessageWithAuthor, n: com.ambieni.splithome.app.data.local.entity.detail.MessageWithAuthor) = o.message.id == n.message.id
        override fun areContentsTheSame(o: com.ambieni.splithome.app.data.local.entity.detail.MessageWithAuthor, n: com.ambieni.splithome.app.data.local.entity.detail.MessageWithAuthor) = o == n
    }
}