package com.ambieni.splithome.app.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.ambieni.splithome.MainActivity
import com.ambieni.splithome.R
import com.ambieni.splithome.app.viewmodel.UserViewModel

class RegisterFragment : Fragment() {

    private val userViewModel: UserViewModel by activityViewModels {
        (requireActivity() as MainActivity).viewModelFactory
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_register, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val editFirst = view.findViewById<EditText>(R.id.edit_reg_first)
        val editLast  = view.findViewById<EditText>(R.id.edit_reg_last)
        val editUser  = view.findViewById<EditText>(R.id.edit_reg_username)
        val editPass  = view.findViewById<EditText>(R.id.edit_reg_password)

        view.findViewById<Button>(R.id.btn_register).setOnClickListener {
            val first = editFirst.text.toString().trim()
            val last  = editLast.text.toString().trim()
            val user  = editUser.text.toString().trim()
            val pass  = editPass.text.toString()

            if (first.isBlank() || last.isBlank() || user.isBlank() || pass.isBlank()) {
                Toast.makeText(requireContext(), "Compila tutti i campi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            userViewModel.registerNewUser(user, first, last, pass)
            Toast.makeText(requireContext(), "Registrazione completata! Ora accedi.", Toast.LENGTH_SHORT).show()

            // Torna al login — se il back stack è vuoto naviga esplicitamente
            val popped = findNavController().popBackStack()
            if (!popped) {
                findNavController().navigate(R.id.login_fragment)
            }
        }
    }
}
