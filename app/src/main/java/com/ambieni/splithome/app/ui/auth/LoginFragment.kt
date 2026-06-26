package com.ambieni.splithome.app.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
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

class LoginFragment : Fragment() {

    private val userViewModel: UserViewModel by activityViewModels {
        (requireActivity() as MainActivity).viewModelFactory
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_login, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val session      = (requireActivity().application as SplitHomeApplication).sessionManager
        val editUsername = view.findViewById<EditText>(R.id.edit_login_username)
        val editPassword = view.findViewById<EditText>(R.id.edit_login_password)

        view.findViewById<Button>(R.id.btn_login).setOnClickListener {
            val username = editUsername.text.toString().trim()
            val pass     = editPassword.text.toString()

            if (username.isBlank() || pass.isBlank()) {
                Toast.makeText(requireContext(), "Inserisci tutti i dati", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val loggedUser = userViewModel.login(username, pass)
                if (loggedUser != null) {
                    session.loggedUserId = loggedUser.id
                    // Se aveva già una casa, la riseleziona in memoria prima di mostrare la lista
                    if (session.hasHousehold) {
                        userViewModel.switchHousehold(session.activeHouseholdId)
                    }
                    // Sempre alla lista case — l'utente sceglie da quale entrare
                    findNavController().navigate(R.id.action_login_to_my_households)
                } else {
                    Toast.makeText(requireContext(), "Credenziali errate!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        view.findViewById<TextView>(R.id.text_go_to_register).setOnClickListener {
            findNavController().navigate(R.id.action_login_to_register)
        }
    }
}
