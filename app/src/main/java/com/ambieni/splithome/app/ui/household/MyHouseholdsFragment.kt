package com.ambieni.splithome.app.ui.household

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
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
import com.ambieni.splithome.app.SplitHomeApplication
import com.ambieni.splithome.app.viewmodel.UserViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import kotlinx.coroutines.launch

/**
 * Schermata post-login: lista di tutte le case dell'utente.
 *
 * Flusso:
 *  1. Tap su una card → la casa viene evidenziata (selezione locale)
 *  2. FAB "Entra" → imposta la casa come attiva e naviga alle Faccende
 *  3. Pulsante "+ Nuova casa" → dialog crea o unisciti → torna qui con la nuova casa selezionata
 *  4. Se non ha case → mostra stato vuoto + solo il pulsante "+ Nuova casa"
 */
class MyHouseholdsFragment : Fragment() {

    private val userViewModel: UserViewModel by activityViewModels {
        (requireActivity() as MainActivity).viewModelFactory
    }

    private lateinit var adapter: HouseholdCardAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_my_households, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val textEmpty    = view.findViewById<TextView>(R.id.text_no_households)
        val textUsername = view.findViewById<TextView>(R.id.text_username)
        val recycler     = view.findViewById<RecyclerView>(R.id.recycler_households)
        val fabEnter     = view.findViewById<ExtendedFloatingActionButton>(R.id.fab_enter_house)
        val btnAdd       = view.findViewById<MaterialButton>(R.id.btn_add_household)

        // Mostra il nome dell'utente nell'intestazione
        userViewModel.loggedInUser.value?.let { user ->
            textUsername.text = "${user.firstName} ${user.lastName}"
        }

        // Adapter: tap seleziona, "Dettagli" apre il pannello della specifica casa
        adapter = HouseholdCardAdapter(
            onHouseholdSelected = { /* selezione gestita internamente dall'adapter */ },
            onOpenDetail = { household ->
                // Imposta la casa cliccata come attiva (il dashboard la usa)
                val session = (requireActivity().application as SplitHomeApplication).sessionManager
                userViewModel.switchHousehold(household.id)
                session.activeHouseholdId = household.id

                val bundle = android.os.Bundle().apply {
                    putLong("householdId", household.id)
                }
                findNavController().navigate(R.id.action_my_households_to_dashboard, bundle)
            }
        )
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        // Osserva le case e l'attiva per aggiornare i badge
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                launch {
                    userViewModel.loggedInUser.collect { user ->
                        if (user != null) {
                            textUsername.text = "${user.firstName} ${user.lastName}"
                        }
                    }
                }

                launch {
                    userViewModel.householdsForUser.collect { households ->
                        val activeId = userViewModel.activeHouseholdId.value
                        adapter.submitHouseholds(households, activeId)

                        val isEmpty = households.isEmpty()
                        textEmpty.visibility = if (isEmpty) View.VISIBLE else View.GONE
                        fabEnter.visibility  = if (isEmpty) View.GONE   else View.VISIBLE
                    }
                }

                launch {
                    userViewModel.activeHouseholdId.collect { activeId ->
                        val current = userViewModel.householdsForUser.value
                        if (current.isNotEmpty()) adapter.submitHouseholds(current, activeId)
                    }
                }
            }
        }

        // FAB "Entra" — entra nella casa selezionata nell'adapter
        fabEnter.setOnClickListener {
            val selected = adapter.getSelectedHousehold() ?: run {
                Toast.makeText(requireContext(), "Seleziona prima una casa", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            enterHousehold(selected.id)
        }

        // Pulsante "+ Nuova casa"
        btnAdd.setOnClickListener { showAddHouseholdDialog() }
    }

    /**
     * Imposta la casa come attiva e naviga alle Faccende.
     * Usa inclusive=false su my_households_fragment così rimane nello stack
     * e l'utente può tornare alla lista case con il tasto Back.
     */
    private fun enterHousehold(householdId: Long) {
        val session = (requireActivity().application as SplitHomeApplication).sessionManager
        userViewModel.switchHousehold(householdId)
        session.activeHouseholdId = householdId
        findNavController().navigate(R.id.action_my_households_to_tasks)
    }

    // -----------------------------------------------------------------------
    // Dialog aggiungi casa
    // -----------------------------------------------------------------------
    private fun showAddHouseholdDialog() {
        val options = arrayOf("🏠 Crea nuova casa", "🔑 Unisciti con codice")
        AlertDialog.Builder(requireContext())
            .setTitle("Aggiungi casa")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showCreateHouseholdDialog()
                    1 -> showJoinHouseholdDialog()
                }
            }
            .show()
    }

    private fun showCreateHouseholdDialog() {
        val input = EditText(requireContext()).apply {
            hint = "Nome della casa (es. Appartamento Navigli)"
            setPadding(48, 32, 48, 16)
        }
        AlertDialog.Builder(requireContext())
            .setTitle("Nuova casa")
            .setView(input)
            .setPositiveButton("Crea") { _, _ ->
                val name = input.text.toString().trim()
                if (name.isBlank()) {
                    Toast.makeText(requireContext(), "Inserisci un nome", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                lifecycleScope.launch {
                    val newId = userViewModel.createHousehold(name)
                    if (newId != null) {
                        val session = (requireActivity().application as SplitHomeApplication).sessionManager
                        session.activeHouseholdId = newId
                        // Seleziona subito la nuova casa nell'adapter
                        val households = userViewModel.householdsForUser.value
                        adapter.submitHouseholds(households, newId)
                        Toast.makeText(requireContext(), "\"$name\" creata! Ora premi Entra.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Annulla", null)
            .show()
    }

    private fun showJoinHouseholdDialog() {
        val input = EditText(requireContext()).apply {
            hint = "Codice di invito (es. COFFEE)"
            setPadding(48, 32, 48, 16)
            inputType = android.text.InputType.TYPE_CLASS_TEXT or
                        android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
        }
        AlertDialog.Builder(requireContext())
            .setTitle("Unisciti a una casa")
            .setView(input)
            .setPositiveButton("Unisciti") { _, _ ->
                val code = input.text.toString().trim().uppercase()
                if (code.isBlank()) {
                    Toast.makeText(requireContext(), "Inserisci un codice", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                lifecycleScope.launch {
                    val success = userViewModel.joinHousehold(code)
                    if (success) {
                        val hId = userViewModel.activeHouseholdId.value ?: return@launch
                        val session = (requireActivity().application as SplitHomeApplication).sessionManager
                        session.activeHouseholdId = hId
                        val households = userViewModel.householdsForUser.value
                        adapter.submitHouseholds(households, hId)
                        Toast.makeText(requireContext(), "Unito! Ora premi Entra.", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), "Codice non valido", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Annulla", null)
            .show()
    }
}
