package com.ambieni.splithome.app.ui.debts


import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ambieni.splithome.R
import com.ambieni.splithome.app.SplitHomeApplication
import com.ambieni.splithome.app.viewmodel.FinanceViewModel
import com.ambieni.splithome.app.viewmodel.factory.SplitHomeViewModelFactory
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class FinanceFragment : Fragment() {

    private val viewModel: FinanceViewModel by viewModels {
        val app = requireActivity().application as SplitHomeApplication
        SplitHomeViewModelFactory(
            app.userRepository,
            app.householdRepository,
            app.financeRepository,
            app.taskRepository,
            app.fridgeMessageRepository
        )
    }

    private lateinit var adapter: DebtAdapter

    // Simuliamo che l'utente loggato sul telefono abbia l'ID 1
    private val currentLoggedUserId = 1L

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_finance, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Inizializziamo l'Adapter.
        // Nota: Per saldare fisicamente il debito dovremmo creare un'apposita funzione nel ViewModel
        adapter = DebtAdapter { debtClicked ->
            Toast.makeText(requireContext(), "In futuro qui salderemo il debito di ${debtClicked.amountOwed}€", Toast.LENGTH_SHORT).show()
        }

        val recyclerView = view.findViewById<RecyclerView>(R.id.recycler_view_debts)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        // 2. Diciamo al ViewModel di caricare i bilanci dell'utente loggato
        viewModel.loadBalancesForUser(currentLoggedUserId)

        // 3. Osserviamo il Flow dei DEBITI
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.myDebts.collect { debts ->
                    adapter.submitList(debts)
                }
            }
        }

        // 4. Bottone per simulare l'aggiunta di una spesa (Crasherà se gli utenti non esistono!)
        val fabAdd = view.findViewById<FloatingActionButton>(R.id.fab_add_expense)
        fabAdd.setOnClickListener {
            // Simuliamo: L'utente 2 (Es. Harry) compra una Pizza da 20€ e la divide con l'utente 1 (Noi).
            // Questo dovrebbe generare un debito di 10€ a nostro carico!
            viewModel.addSharedExpense(
                itemName = "Pizza per tutti",
                totalAmount = 20.0,
                buyerId = 2L,
                sharedWithUserIds = listOf(currentLoggedUserId)
            )
        }
    }
}