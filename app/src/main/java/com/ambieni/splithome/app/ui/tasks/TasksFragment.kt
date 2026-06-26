package com.ambieni.splithome.app.ui.tasks

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ambieni.splithome.MainActivity
import com.ambieni.splithome.R
import com.ambieni.splithome.app.viewmodel.TaskViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class TasksFragment : Fragment() {

    private val viewModel: TaskViewModel by activityViewModels {
        (requireActivity() as MainActivity).viewModelFactory
    }

    private lateinit var activeAdapter: ActiveTaskAdapter
    private lateinit var historyAdapter: HistoryTaskAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_task, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val userViewModel = (requireActivity() as MainActivity).userViewModel
        val isHead = userViewModel.isHeadInHouse.value

        activeAdapter = ActiveTaskAdapter(
            isHead = isHead,
            onComplete = { taskClicked ->
                viewModel.markTaskAsCompleted(taskClicked, requireContext())
                viewModel.refreshDailyReminder(requireContext())
            },
            onDelete = { task ->
                viewModel.deleteTask(task)
            }
        )
        view.findViewById<RecyclerView>(R.id.recycler_active_tasks).apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = activeAdapter
        }

        historyAdapter = HistoryTaskAdapter()
        view.findViewById<RecyclerView>(R.id.recycler_history_tasks).apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = historyAdapter
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.activeTasksDetails.collect { activeAdapter.submitList(it) } }
                launch { viewModel.taskHistoryDetails.collect { historyAdapter.submitList(it) } }
                
                // Ricrea l'adapter se cambia il ruolo (per mostrare/nascondere il cestino)
                launch {
                    userViewModel.isHeadInHouse.collect { headStatus ->
                        activeAdapter = ActiveTaskAdapter(
                            isHead = headStatus,
                            onComplete = { taskClicked ->
                                viewModel.markTaskAsCompleted(taskClicked, requireContext())
                                viewModel.refreshDailyReminder(requireContext())
                            },
                            onDelete = { task -> viewModel.deleteTask(task) }
                        )
                        view.findViewById<RecyclerView>(R.id.recycler_active_tasks).adapter = activeAdapter
                        activeAdapter.submitList(viewModel.activeTasksDetails.value)
                    }
                }
            }
        }

        view.findViewById<FloatingActionButton>(R.id.fab_add_task).setOnClickListener {
            findNavController().navigate(R.id.action_tasks_to_addTask)
        }
    }
}
