package com.ambieni.splithome.app.ui.tasks

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.ambieni.splithome.R
import com.ambieni.splithome.app.SplitHomeApplication
import com.ambieni.splithome.app.viewmodel.TaskViewModel
import com.ambieni.splithome.app.viewmodel.factory.SplitHomeViewModelFactory
import kotlinx.coroutines.launch
import androidx.navigation.fragment.findNavController

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class TasksFragment : Fragment() {

    private val viewModel: TaskViewModel by viewModels {
        val app = requireActivity().application as SplitHomeApplication
        SplitHomeViewModelFactory(
            app.userRepository,
            app.householdRepository,
            app.financeRepository,
            app.taskRepository,
            app.fridgeMessageRepository,
        )
    }

    private lateinit var activeAdapter: ActiveTaskAdapter
    private lateinit var historyAdapter: HistoryTaskAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_task, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        activeAdapter = ActiveTaskAdapter { taskClicked ->
            viewModel.markTaskAsCompleted(taskClicked)
        }
        val recyclerActive = view.findViewById<RecyclerView>(R.id.recycler_active_tasks)
        recyclerActive.layoutManager = LinearLayoutManager(requireContext())
        recyclerActive.adapter = activeAdapter

        historyAdapter = HistoryTaskAdapter()
        val recyclerHistory = view.findViewById<RecyclerView>(R.id.recycler_history_tasks)
        recyclerHistory.layoutManager = LinearLayoutManager(requireContext())
        recyclerHistory.adapter = historyAdapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.activeTasksDetails.collect { activeAdapter.submitList(it) }
                }
                launch {
                    viewModel.taskHistoryDetails.collect { historyAdapter.submitList(it) }
                }
            }
        }

        view.findViewById<FloatingActionButton>(R.id.fab_add_task).setOnClickListener {
            findNavController().navigate(R.id.action_tasks_to_addTask)
        }
    }
}



