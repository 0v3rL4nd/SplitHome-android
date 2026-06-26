package com.ambieni.splithome.app.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.ambieni.splithome.MainActivity
import com.ambieni.splithome.R
import com.ambieni.splithome.app.SplitHomeApplication
import com.ambieni.splithome.app.viewmodel.UserViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private val userViewModel: UserViewModel by activityViewModels {
        (requireActivity() as MainActivity).viewModelFactory
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_profile, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val textAvatar   = view.findViewById<TextView>(R.id.text_profile_avatar)
        val textUsername = view.findViewById<TextView>(R.id.text_profile_username)
        val textRole     = view.findViewById<TextView>(R.id.text_profile_role)
        val editFirst    = view.findViewById<TextInputEditText>(R.id.edit_first_name)
        val editLast     = view.findViewById<TextInputEditText>(R.id.edit_last_name)
        val btnSave      = view.findViewById<MaterialButton>(R.id.btn_save_profile)
        val btnSwitch    = view.findViewById<MaterialButton>(R.id.btn_switch_house)
        val btnLogout    = view.findViewById<MaterialButton>(R.id.btn_logout)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                userViewModel.loggedInUser.collect { user ->
                    if (user != null) {
                        textAvatar.text   = user.firstName.firstOrNull()?.uppercaseChar()?.toString() ?: "?"
                        textUsername.text = "@${user.username}"
                        textRole.text     = when (user.role) {
                            "ADMIN" -> "Amministratore di sistema"
                            else    -> "Utente"
                        }
                        if (editFirst.text.isNullOrEmpty()) editFirst.setText(user.firstName)
                        if (editLast.text.isNullOrEmpty())  editLast.setText(user.lastName)
                    }
                }
            }
        }

        btnSave.setOnClickListener {
            val firstName = editFirst.text.toString().trim()
            val lastName  = editLast.text.toString().trim()
            if (firstName.isBlank() || lastName.isBlank()) {
                Toast.makeText(requireContext(), "Nome e cognome non possono essere vuoti", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            userViewModel.updateProfile(firstName, lastName)
            Toast.makeText(requireContext(), "Profilo aggiornato!", Toast.LENGTH_SHORT).show()
        }

        btnSwitch.setOnClickListener {
            findNavController().navigate(R.id.my_households_fragment)
        }

        btnLogout.setOnClickListener {
            val session = (requireActivity().application as SplitHomeApplication).sessionManager
            userViewModel.logout()
            session.logout()
            findNavController().navigate(R.id.action_profile_to_login)
        }
    }
}
