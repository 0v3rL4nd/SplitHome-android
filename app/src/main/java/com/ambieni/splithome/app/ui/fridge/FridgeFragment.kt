package com.ambieni.splithome.app.ui.fridge

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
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
import com.ambieni.splithome.app.viewmodel.FridgeMessageViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class FridgeFragment : Fragment() {

    private val viewModel: FridgeMessageViewModel by activityViewModels {
        (requireActivity() as MainActivity).viewModelFactory
    }

    private lateinit var adapter: FridgeMessageAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_fridge, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val userViewModel = (requireActivity() as MainActivity).userViewModel
        val currentUserId = userViewModel.loggedInUser.value?.id ?: -1L
        val isHead        = userViewModel.isHeadInHouse.value

        adapter = FridgeMessageAdapter(
            currentUserId = currentUserId,
            isHead = isHead,
            onDeleteClick = { message -> viewModel.deleteMessage(message.message) }
        )
        view.findViewById<RecyclerView>(R.id.recycler_view_fridge).apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@FridgeFragment.adapter
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { viewModel.fridgeMessages.collect { adapter.submitList(it) } }
                
                // Aggiorna se cambia il ruolo
                launch {
                    userViewModel.isHeadInHouse.collect { headStatus ->
                        adapter = FridgeMessageAdapter(
                            currentUserId = currentUserId,
                            isHead = headStatus,
                            onDeleteClick = { message -> viewModel.deleteMessage(message.message) }
                        )
                        view.findViewById<RecyclerView>(R.id.recycler_view_fridge).adapter = adapter
                        adapter.submitList(viewModel.fridgeMessages.value)
                    }
                }
            }
        }

        view.findViewById<FloatingActionButton>(R.id.fab_add_message).setOnClickListener {
            showAddMessageDialog()
        }
    }

    private fun showAddMessageDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_message, null)
        val editContent = dialogView.findViewById<EditText>(R.id.edit_message_content)

        AlertDialog.Builder(requireContext())
            .setTitle("Nuovo Post-it")
            .setView(dialogView)
            .setPositiveButton("Pubblica") { _, _ ->
                val content = editContent.text.toString().trim()
                if (content.isBlank()) {
                    Toast.makeText(requireContext(), "Scrivi qualcosa nel messaggio", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                viewModel.postNewMessage(content, requireContext())
            }
            .setNegativeButton("Annulla", null)
            .show()
    }
}
