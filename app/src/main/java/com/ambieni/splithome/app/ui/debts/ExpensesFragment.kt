package com.ambieni.splithome.app.ui.debts

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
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
import com.ambieni.splithome.app.data.local.entity.UserEntity
import com.ambieni.splithome.app.viewmodel.FinanceViewModel
import com.ambieni.splithome.app.viewmodel.UserViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

/**
 * Schermata SPESE — Lista della spesa condivisa.
 *
 * Due sezioni:
 *  1. "Lista della spesa" — voci aggiunte senza prezzo, in attesa di essere completate
 *     nel Bilancio. Mostrate in sola lettura come anteprima.
 *  2. "Storico spese" — spese già completate con prezzo inserito.
 *
 * Il FAB + apre il dialog per aggiungere una nuova voce (solo nome + partecipanti).
 */
class ExpensesFragment : Fragment() {

    private val financeViewModel: FinanceViewModel by activityViewModels {
        (requireActivity() as MainActivity).viewModelFactory
    }
    private val userViewModel: UserViewModel by activityViewModels {
        (requireActivity() as MainActivity).viewModelFactory
    }

    private lateinit var pendingPreviewAdapter: PendingExpenseAdapter
    private lateinit var completedAdapter: ExpenseAdapter
    private var houseMembers: List<UserEntity> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_expenses, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val isHead = userViewModel.isHeadInHouse.value

        // Anteprima voci pendenti (read-only — tap porta al Bilancio con un toast informativo)
        pendingPreviewAdapter = PendingExpenseAdapter { _ ->
            Toast.makeText(
                requireContext(),
                "Vai nel tab Bilancio per inserire il prezzo",
                Toast.LENGTH_SHORT
            ).show()
        }
        view.findViewById<RecyclerView>(R.id.recycler_pending_preview).apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = pendingPreviewAdapter
        }

        // Storico spese completate
        completedAdapter = ExpenseAdapter(
            isHead = isHead,
            onDelete = { expense ->
                AlertDialog.Builder(requireContext())
                    .setTitle("Elimina spesa")
                    .setMessage("Vuoi eliminare questa spesa? Anche i relativi debiti verranno rimossi dal bilancio.")
                    .setPositiveButton("Elimina") { _, _ ->
                        financeViewModel.deleteExpense(expense.itemId)
                    }
                    .setNegativeButton("Annulla", null)
                    .show()
            },
            onImageClick = { path -> showFullReceipt(path) }
        )
        view.findViewById<RecyclerView>(R.id.recycler_expenses).apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = completedAdapter
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                launch {
                    financeViewModel.pendingExpenses.collect { pending ->
                        pendingPreviewAdapter.submitList(pending)
                        view.findViewById<TextView>(R.id.text_no_pending_preview).visibility =
                            if (pending.isEmpty()) View.VISIBLE else View.GONE
                    }
                }

                launch {
                    financeViewModel.completedExpenses.collect { completed ->
                        completedAdapter.submitList(completed)
                        view.findViewById<TextView>(R.id.text_no_expenses).visibility =
                            if (completed.isEmpty()) View.VISIBLE else View.GONE
                    }
                }

                launch {
                    userViewModel.houseMembers.collect { houseMembers = it }
                }

                launch {
                    userViewModel.isHeadInHouse.collect { headStatus ->
                        completedAdapter = ExpenseAdapter(
                            isHead = headStatus,
                            onDelete = { expense ->
                                financeViewModel.deleteExpense(expense.itemId)
                            },
                            onImageClick = { path -> showFullReceipt(path) }
                        )
                        view.findViewById<RecyclerView>(R.id.recycler_expenses).adapter = completedAdapter
                        completedAdapter.submitList(financeViewModel.completedExpenses.value)
                    }
                }
            }
        }

        view.findViewById<FloatingActionButton>(R.id.fab_add_expense).setOnClickListener {
            showAddShoppingEntryDialog()
        }
    }

    private fun showFullReceipt(path: String) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_full_receipt, null)
        val imageFull = dialogView.findViewById<android.widget.ImageView>(R.id.image_receipt_full)
        val btnClose = dialogView.findViewById<android.widget.ImageButton>(R.id.btn_close_preview)

        val file = java.io.File(path)
        if (file.exists()) {
            imageFull.setImageURI(android.net.Uri.fromFile(file))
        }

        val dialog = AlertDialog.Builder(requireContext(), android.R.style.Theme_Black_NoTitleBar_Fullscreen)
            .setView(dialogView)
            .create()

        btnClose.setOnClickListener { dialog.dismiss() }
        dialog.show()
    }

    /**
     * Dialog: solo nome della voce + checkbox partecipanti.
     * Nessun campo prezzo — viene inserito dopo nel Bilancio.
     */
    private fun showAddShoppingEntryDialog() {
        val currentUserId = userViewModel.loggedInUser.value?.id ?: run {
            Toast.makeText(requireContext(), "Effettua il login prima", Toast.LENGTH_SHORT).show()
            return
        }

        val dialogView = layoutInflater.inflate(R.layout.dialog_add_shopping_entry, null)
        val editName  = dialogView.findViewById<EditText>(R.id.edit_item_name)
        val container = dialogView.findViewById<LinearLayout>(R.id.container_participants)

        // Checkbox per includere se stessi
        val checkMe = CheckBox(requireContext()).apply {
            val me = userViewModel.loggedInUser.value
            text = "Me stessa (${me?.firstName ?: "Io"})"
            isChecked = true
        }
        container.addView(checkMe)

        // Altri membri
        val otherMembers = houseMembers.filter { it.id != currentUserId }
        val checkboxes = otherMembers.map { member ->
            CheckBox(requireContext()).apply {
                text = "${member.firstName} ${member.lastName}"
                isChecked = true
            }
        }
        checkboxes.forEach { container.addView(it) }

        if (otherMembers.isEmpty()) {
            container.addView(TextView(requireContext()).apply {
                text = "Sei l'unico membro registrato."
                setTextColor(resources.getColor(android.R.color.darker_gray, null))
                textSize = 13f
            })
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Aggiungi alla lista")
            .setView(dialogView)
            .setPositiveButton("Aggiungi") { _, _ ->
                val name = editName.text.toString().trim()
                if (name.isBlank()) {
                    Toast.makeText(requireContext(), "Inserisci il nome della voce", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                
                val selectedIds = mutableListOf<Long>()
                if (checkMe.isChecked) selectedIds.add(currentUserId)
                
                otherMembers.forEachIndexed { i, member ->
                    if (checkboxes[i].isChecked) selectedIds.add(member.id)
                }

                financeViewModel.createShoppingEntry(name, selectedIds, requireContext())
                Toast.makeText(
                    requireContext(),
                    "\"$name\" aggiunto! Vai nel Bilancio per inserire il prezzo reale.",
                    Toast.LENGTH_LONG
                ).show()
            }
            .setNegativeButton("Annulla", null)
            .show()
    }
}
