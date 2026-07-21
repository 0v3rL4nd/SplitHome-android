package com.ambieni.splithome.app.ui.household

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ambieni.splithome.MainActivity
import com.ambieni.splithome.R
import com.ambieni.splithome.app.SplitHomeApplication
import com.ambieni.splithome.app.data.local.entity.HouseholdEntity
import com.ambieni.splithome.app.viewmodel.UserViewModel
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

/**
 * Pannello di una specifica casa.
 *
 * Riceve householdId come argomento di navigazione — mostra sempre
 * la casa richiesta, anche se non è quella attiva nella sessione.
 *
 * Funzionalità:
 *  - Nome + codice invito (con copia)
 *  - Lista membri con badge ruolo
 *  - Rimozione membro (solo admin, su membri non-admin)
 *  - Abbandona questa casa
 *  - Torna alla lista case
 */
class HouseholdDashboardFragment : Fragment() {

    private val userViewModel: UserViewModel by activityViewModels {
        (requireActivity() as MainActivity).viewModelFactory
    }

    private lateinit var memberAdapter: MemberAdapter

    // L'id della casa da mostrare, passato dalla lista case
    private val targetHouseholdId: Long by lazy {
        val fromArgs = arguments?.getLong("householdId", -1L) ?: -1L
        if (fromArgs > 0L) fromArgs
        else userViewModel.activeHouseholdId.value ?: -1L
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_household_dashboard, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val textHouseName   = view.findViewById<TextView>(R.id.text_house_name)
        val textInviteCode  = view.findViewById<TextView>(R.id.text_invite_code)
        val textMemberCount = view.findViewById<TextView>(R.id.text_member_count)
        val btnCopy         = view.findViewById<ImageButton>(R.id.btn_copy_code)
        val recycler        = view.findViewById<RecyclerView>(R.id.recycler_members)
        val btnLeave        = view.findViewById<MaterialButton>(R.id.btn_leave_house)
        val btnAddAnother   = view.findViewById<MaterialButton>(R.id.btn_add_another_house)

        // Inizializza l'adapter con i valori correnti
        val currentUserId = userViewModel.loggedInUser.value?.id ?: -1L
        val isHead        = userViewModel.isHeadInHouse.value

        memberAdapter = buildAdapter(currentUserId, isHead)
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.addItemDecoration(DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL))
        recycler.adapter = memberAdapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                // Nome e codice della casa specifica richiesta
                launch {
                    userViewModel.householdsForUser.collect { households ->
                        val target = households.firstOrNull { it.id == targetHouseholdId }
                        textHouseName.text  = target?.name       ?: "—"
                        textInviteCode.text = target?.inviteCode ?: "—"
                    }
                }

                // Membri della casa target.
                // membersWithRole è legato ad activeHouseholdId: se target ≠ active
                // il ViewModel la osserva correttamente perché abbiamo già chiamato
                // switchHousehold(targetHouseholdId) in MyHouseholdsFragment prima di navigare.
                launch {
                    userViewModel.membersWithRole.collect { members ->
                        textMemberCount.text =
                            "${members.size} ${if (members.size == 1) "persona" else "persone"}"
                        memberAdapter.submitList(members)
                    }
                }

                // Ricrea l'adapter solo se cambia lo stato capo casa (head)
                launch {
                    userViewModel.isHeadInHouse.collect { headStatus ->
                        val uid = userViewModel.loggedInUser.value?.id ?: -1L
                        memberAdapter = buildAdapter(uid, headStatus)
                        recycler.adapter = memberAdapter
                        memberAdapter.submitList(userViewModel.membersWithRole.value)
                    }
                }
            }
        }

        // Copia codice invito
        btnCopy.setOnClickListener {
            val code = textInviteCode.text.toString()
            if (code.isNotBlank() && code != "—") {
                val clipboard = requireContext()
                    .getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("Codice invito SplitHome", code))
                Toast.makeText(requireContext(), "Codice copiato: $code", Toast.LENGTH_SHORT).show()
            }
        }

        btnLeave.setOnClickListener { confirmLeaveHousehold() }

        btnAddAnother.setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_my_households)
        }
    }

    // -----------------------------------------------------------------------

    private fun buildAdapter(currentUserId: Long, isHead: Boolean) = MemberAdapter(
        currentUserId = currentUserId,
        isHead = isHead,
        onRemoveClick = { member ->
            confirmRemoveMember("${member.user.firstName} ${member.user.lastName}", member.user.id)
        },
        onRoleToggleClick = { member ->
            if (member.isHead) {
                confirmDemoteMember("${member.user.firstName} ${member.user.lastName}", member.user.id)
            } else {
                confirmPromoteMember("${member.user.firstName} ${member.user.lastName}", member.user.id)
            }
        }
    )

    private fun confirmPromoteMember(memberName: String, memberId: Long) {
        AlertDialog.Builder(requireContext())
            .setTitle("Promuovi a Capo casa")
            .setMessage("Vuoi rendere $memberName un Capo casa? Avrà i tuoi stessi poteri di gestione.")
            .setPositiveButton("Promuovi") { _, _ ->
                userViewModel.promoteMember(memberId)
                Toast.makeText(requireContext(), "$memberName ora è Capo casa", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Annulla", null)
            .show()
    }

    private fun confirmDemoteMember(memberName: String, memberId: Long) {
        AlertDialog.Builder(requireContext())
            .setTitle("Revoca ruolo Capo")
            .setMessage("Vuoi declassare $memberName a semplice Membro? Non potrà più gestire la casa.")
            .setPositiveButton("Revoca") { _, _ ->
                userViewModel.demoteMember(memberId)
                Toast.makeText(requireContext(), "Ruolo revocato a $memberName", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Annulla", null)
            .show()
    }

    private fun confirmRemoveMember(memberName: String, memberId: Long) {
        AlertDialog.Builder(requireContext())
            .setTitle("Rimuovi membro")
            .setMessage("Vuoi rimuovere $memberName dalla casa?")
            .setPositiveButton("Rimuovi") { _, _ ->
                userViewModel.removeMember(memberId)
                Toast.makeText(requireContext(), "$memberName rimosso", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Annulla", null)
            .show()
    }

    private fun confirmLeaveHousehold() {
        val houseName = userViewModel.householdsForUser.value
            .firstOrNull { it.id == targetHouseholdId }?.name ?: "questa casa"

        AlertDialog.Builder(requireContext())
            .setTitle("Abbandona casa")
            .setMessage(
                "Sei sicuro di voler abbandonare \"$houseName\"?\n\n" +
                "Se sei l'ultimo membro, la casa e tutti i suoi dati verranno eliminati definitivamente."
            )
            .setPositiveButton("Abbandona") { _, _ ->
                lifecycleScope.launch {
                    // Assicuriamoci che il ViewModel stia operando sulla casa corretta
                    if (userViewModel.activeHouseholdId.value != targetHouseholdId) {
                        userViewModel.switchHousehold(targetHouseholdId)
                    }

                    val success = userViewModel.leaveCurrentHousehold()
                    if (success) {
                        val session =
                            (requireActivity().application as SplitHomeApplication).sessionManager
                        val remaining = userViewModel.householdsForUser.value
                        if (remaining.isNotEmpty()) {
                            val nextId = remaining.first().id
                            userViewModel.switchHousehold(nextId)
                            session.activeHouseholdId = nextId
                        } else {
                            session.activeHouseholdId = -1L
                        }
                        // Torna sempre alla lista case dopo aver abbandonato
                        findNavController().navigate(R.id.action_dashboard_to_my_households)
                    }
                }
            }
            .setNegativeButton("Annulla", null)
            .show()
    }
}
