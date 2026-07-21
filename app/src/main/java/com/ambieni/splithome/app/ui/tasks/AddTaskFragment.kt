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
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.ambieni.splithome.MainActivity
import com.ambieni.splithome.R
import com.ambieni.splithome.app.data.local.entity.UserEntity
import com.ambieni.splithome.app.viewmodel.TaskViewModel
import com.ambieni.splithome.app.viewmodel.UserViewModel
import kotlinx.coroutines.launch

class AddTaskFragment : Fragment() {

    private val taskViewModel: TaskViewModel by activityViewModels {
        (requireActivity() as MainActivity).viewModelFactory
    }
    private val userViewModel: UserViewModel by activityViewModels {
        (requireActivity() as MainActivity).viewModelFactory
    }

    private var availableUsers: List<UserEntity> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_add_task, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val editTitle = view.findViewById<EditText>(R.id.edit_task_title)
        val editDesc = view.findViewById<EditText>(R.id.edit_task_desc)
        val spinnerAssignee = view.findViewById<Spinner>(R.id.spinner_assignee)
        val btnSave = view.findViewById<Button>(R.id.btn_save_task)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                userViewModel.houseMembers.collect { users ->
                    availableUsers = users
                    spinnerAssignee.adapter = ArrayAdapter(
                        requireContext(),
                        android.R.layout.simple_spinner_dropdown_item,
                        users.map { "${it.firstName} ${it.lastName}" }
                    )
                }
            }
        }

        btnSave.setOnClickListener {
            val title = editTitle.text.toString().trim()
            val desc = editDesc.text.toString().trim()
            val pos = spinnerAssignee.selectedItemPosition

            if (title.isBlank()) {
                Toast.makeText(requireContext(), "Inserisci un titolo", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (availableUsers.isEmpty() || pos == Spinner.INVALID_POSITION) {
                Toast.makeText(requireContext(), "Nessun coinquilino trovato nella casa", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            taskViewModel.createNewTask(title, desc, availableUsers[pos].id, requireContext())
            taskViewModel.refreshDailyReminder(requireContext())
            findNavController().popBackStack()
        }
    }
}
