package com.ambieni.splithome.app.ui.tasks

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.ambieni.splithome.R
import com.ambieni.splithome.app.SplitHomeApplication
import com.ambieni.splithome.app.data.local.entity.UserEntity
import com.ambieni.splithome.app.viewmodel.TaskViewModel
import com.ambieni.splithome.app.viewmodel.UserViewModel
import com.ambieni.splithome.app.viewmodel.factory.SplitHomeViewModelFactory
import kotlinx.coroutines.launch

class AddTaskFragment : Fragment() {

    // Recuperiamo la Factory globale
    private val viewModelFactory: SplitHomeViewModelFactory by lazy {
        val app = requireActivity().application as SplitHomeApplication
        SplitHomeViewModelFactory(app.userRepository, app.householdRepository, app.financeRepository, app.taskRepository, app.fridgeMessageRepository)
    }

    // ATTENZIONE: Questo Fragment ha bisogno di DUE ViewModel!
    // Uno per leggere gli utenti, l'altro per salvare la faccenda.
    private val taskViewModel: TaskViewModel by viewModels { viewModelFactory }
    private val userViewModel: UserViewModel by viewModels { viewModelFactory }

    // La "memoria" del Fragment: qui salviamo gli oggetti completi del DB
    private var availableUsers: List<UserEntity> = emptyList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_add_task, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val editTitle = view.findViewById<EditText>(R.id.edit_task_title)
        val editDesc = view.findViewById<EditText>(R.id.edit_task_desc)
        val spinnerAssignee = view.findViewById<Spinner>(R.id.spinner_assignee)
        val btnSave = view.findViewById<Button>(R.id.btn_save_task)

        // 1. POPOLARE LO SPINNER (Lettura dal Database)
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                userViewModel.usersList.collect { users ->
                    // Salviamo la lista completa di oggetti per usarla dopo
                    availableUsers = users

                    // Mappiamo gli oggetti per estrarre solo i nomi da mostrare
                    val userNames = users.map { "${it.firstName} ${it.lastName}" }

                    // L'ArrayAdapter è l'adattatore standard di Android per le liste semplici di testo
                    val adapter = ArrayAdapter(
                        requireContext(),
                        android.R.layout.simple_spinner_dropdown_item,
                        userNames
                    )
                    spinnerAssignee.adapter = adapter
                }
            }
        }

        // 2. SALVARE LA FACCENDA (Scrittura nel Database)
        btnSave.setOnClickListener {
            val title = editTitle.text.toString()
            val desc = editDesc.text.toString()
            val selectedPosition = spinnerAssignee.selectedItemPosition

            // Controlli di sicurezza
            if (title.isBlank()) {
                Toast.makeText(requireContext(), "Inserisci un titolo", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (availableUsers.isEmpty() || selectedPosition == Spinner.INVALID_POSITION) {
                Toast.makeText(requireContext(), "Devi prima aggiungere dei coinquilini!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // MAGIA: Usiamo la posizione scelta nello Spinner (0, 1, 2...)
            // per recuperare l'ID esatto dalla nostra lista in memoria
            val assignedUserId = availableUsers[selectedPosition].id

            // Per ora simuliamo che l'utente loggato che crea la faccenda sia l'ID 1 (es. Dale Cooper)
            val creatorUserId = 1L

            // Lanciamo il salvataggio nel ViewModel (che agirà su un thread secondario)
            taskViewModel.createNewTask(title, desc, assignedUserId, creatorUserId)

            // Torniamo automaticamente alla schermata base delle faccende
            findNavController().popBackStack()
        }
    }
}