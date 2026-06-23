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
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.ambieni.splithome.R
import com.ambieni.splithome.app.SplitHomeApplication
import com.ambieni.splithome.app.viewmodel.UserViewModel
import com.ambieni.splithome.app.viewmodel.factory.SplitHomeViewModelFactory
import kotlinx.coroutines.launch

class LoginFragment : Fragment() {

    private val userViewModel: UserViewModel by viewModels {
        val app = requireActivity().application as SplitHomeApplication
        SplitHomeViewModelFactory(
            app.userRepository,
            app.householdRepository,
            app.financeRepository,
            app.taskRepository,
            app.fridgeMessageRepository
        )
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val editUsername = view.findViewById<EditText>(R.id.edit_login_username)
        val editPassword = view.findViewById<EditText>(R.id.edit_login_password)

        view.findViewById<Button>(R.id.btn_login).setOnClickListener {
            val user = editUsername.text.toString()
            val pass = editPassword.text.toString()

            if (user.isBlank() || pass.isBlank()) {
                Toast.makeText(requireContext(), "Inserisci tutti i dati", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Chiamata al database
            lifecycleScope.launch {
                val loggedUser = userViewModel.login(user, pass)
                if (loggedUser != null) {
                    // Login riuscito! Passiamo alla Dashboard (Faccende)
                    findNavController().navigate(R.id.action_login_to_tasks)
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