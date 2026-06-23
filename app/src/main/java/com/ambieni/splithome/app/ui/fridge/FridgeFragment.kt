package com.ambieni.splithome.app.ui.fridge

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ambieni.splithome.R
import com.ambieni.splithome.app.SplitHomeApplication
import com.ambieni.splithome.app.viewmodel.FridgeMessageViewModel
import com.ambieni.splithome.app.viewmodel.factory.SplitHomeViewModelFactory
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch


class FridgeFragment : Fragment() {

    private val viewModel: FridgeMessageViewModel by viewModels {
        val app = requireActivity().application as SplitHomeApplication
        SplitHomeViewModelFactory(app.userRepository, app.householdRepository, app.financeRepository, app.taskRepository, app.fridgeMessageRepository)
    }

    private lateinit var adapter: FridgeMessageAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_fridge, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Inizializziamo l'Adapter e la RecyclerView
        adapter = FridgeMessageAdapter()
        val recyclerView = view.findViewById<RecyclerView>(R.id.recycler_view_fridge)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        // 2. Osserviamo il database: ogni volta che cambia, passiamo la nuova lista all'Adapter
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.fridgeMessages.collect { messages ->
                    // Questa è la magia del ListAdapter: submitList ridisegna lo schermo in automatico!
                    adapter.submitList(messages)
                }
            }
        }

        // 3. Funzione di test: al click sul bottone creiamo un finto messaggio nel database
        val fabAdd = view.findViewById<FloatingActionButton>(R.id.fab_add_message)
        fabAdd.setOnClickListener {
            // NOTA: Qui mettiamo autore = 1. Nel DB deve esistere un utente con ID 1!
            // In un'app reale, qui si aprirebbe una finestra di dialogo per scrivere il testo.
            viewModel.postNewMessage(
                content = "Ciao coinquilini! Ricordatevi di pulire il piano cottura.",
                authorId = 1L
            )
        }
    }
}