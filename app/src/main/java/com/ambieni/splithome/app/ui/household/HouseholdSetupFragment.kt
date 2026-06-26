package com.ambieni.splithome.app.ui.household

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.ambieni.splithome.MainActivity
import com.ambieni.splithome.R
import com.ambieni.splithome.app.SplitHomeApplication
import com.ambieni.splithome.app.viewmodel.UserViewModel
import kotlinx.coroutines.launch

/**
 * Raggiungibile in due contesti:
 * 1. Prima volta dopo il login (nessuna casa esistente)
 * 2. Dal HouseholdDashboard → "Aggiungi un'altra casa"
 *
 * In entrambi i casi dopo aver creato/unito naviga a tasks_fragment
 * con pop completo dello stack (action_setup_to_tasks).
 */
class HouseholdSetupFragment : Fragment() {

    private val userViewModel: UserViewModel by activityViewModels {
        (requireActivity() as MainActivity).viewModelFactory
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_household_setup, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val session       = (requireActivity().application as SplitHomeApplication).sessionManager
        val editHouseName = view.findViewById<EditText>(R.id.edit_house_name)
        val editCode      = view.findViewById<EditText>(R.id.edit_invite_code)

        view.findViewById<Button>(R.id.btn_create_house).setOnClickListener {
            val name = editHouseName.text.toString().trim()
            if (name.isBlank()) {
                Toast.makeText(requireContext(), "Inserisci un nome per la casa", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            lifecycleScope.launch {
                val newId = userViewModel.createHousehold(name)
                if (newId != null) {
                    session.activeHouseholdId = newId
                    findNavController().navigate(R.id.action_setup_to_tasks)
                } else {
                    Toast.makeText(requireContext(), "Errore: effettua prima il login", Toast.LENGTH_SHORT).show()
                }
            }
        }

        view.findViewById<Button>(R.id.btn_join_house).setOnClickListener {
            val code = editCode.text.toString().trim().uppercase()
            if (code.isBlank()) {
                Toast.makeText(requireContext(), "Inserisci un codice di invito", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            lifecycleScope.launch {
                val success = userViewModel.joinHousehold(code)
                if (success) {
                    val hId = userViewModel.activeHouseholdId.value ?: return@launch
                    session.activeHouseholdId = hId
                    findNavController().navigate(R.id.action_setup_to_tasks)
                } else {
                    Toast.makeText(requireContext(), "Codice non valido. Riprova.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
