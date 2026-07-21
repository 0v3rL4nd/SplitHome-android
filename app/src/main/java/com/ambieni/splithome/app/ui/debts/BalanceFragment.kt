package com.ambieni.splithome.app.ui.debts

import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ambieni.splithome.MainActivity
import com.ambieni.splithome.R
import com.ambieni.splithome.app.data.local.entity.detail.DebtDetail
import com.ambieni.splithome.app.data.local.entity.detail.PendingExpenseDetail
import com.ambieni.splithome.app.viewmodel.FinanceViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * Schermata BILANCIO.
 *
 * Tre sezioni:
 *  1. "Da completare" — voci della lista spese senza prezzo ancora.
 *     Tap → dialog per inserire il prezzo reale (+ nota scontrino facoltativa).
 *  2. "Devo a..." — debiti attivi dell'utente verso altri.
 *  3. "Mi devono..." — crediti attivi (altri devono all'utente).
 *
 * Il saldo netto in cima viene aggiornato combinando debiti e crediti.
 */
class BalanceFragment : Fragment() {

    private val financeViewModel: FinanceViewModel by activityViewModels {
        (requireActivity() as MainActivity).viewModelFactory
    }

    private lateinit var pendingAdapter: PendingExpenseAdapter
    private lateinit var debtAdapter: DebtAdapter
    private lateinit var creditAdapter: CreditAdapter

    // Scanner scontrini
    private var currentEditPrice: EditText? = null
    private var currentImagePath: String? = null
    private val scannerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val total = result.data?.getDoubleExtra("TOTAL_AMOUNT", -1.0) ?: -1.0
            if (total > 0) {
                currentEditPrice?.setText(String.format("%.2f", total))
            }
            currentImagePath = result.data?.getStringExtra("IMAGE_PATH")
        }
    }

    // Fotocamera context-aware
    private val hasCameraHardware: Boolean by lazy {
        requireContext().packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    }
    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) Toast.makeText(requireContext(), "Fotocamera disponibile!", Toast.LENGTH_SHORT).show()
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_balance, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // --- Sezione "Da completare" ---
        pendingAdapter = PendingExpenseAdapter { pending ->
            showCompleteExpenseDialog(pending)
        }
        view.findViewById<RecyclerView>(R.id.recycler_pending).apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = pendingAdapter
        }

        // --- Sezione Debiti ---
        debtAdapter = DebtAdapter { debt ->
            financeViewModel.markDebtAsPaid(debt, requireContext())
            Toast.makeText(requireContext(), "Debito saldato!", Toast.LENGTH_SHORT).show()
        }
        view.findViewById<RecyclerView>(R.id.recycler_debts).apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = debtAdapter
        }

        // --- Sezione Crediti ---
        creditAdapter = CreditAdapter()
        view.findViewById<RecyclerView>(R.id.recycler_credits).apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = creditAdapter
        }

        val textNetBalance  = view.findViewById<TextView>(R.id.text_net_balance)
        val textHint        = view.findViewById<TextView>(R.id.text_balance_hint)
        val textNoPending   = view.findViewById<TextView>(R.id.text_no_pending)
        val textNoDebts     = view.findViewById<TextView>(R.id.text_no_debts)
        val textNoCredits   = view.findViewById<TextView>(R.id.text_no_credits)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                // Voci pendenti
                launch {
                    financeViewModel.pendingExpenses.collect { pending ->
                        pendingAdapter.submitList(pending)
                        textNoPending.visibility = if (pending.isEmpty()) View.VISIBLE else View.GONE
                    }
                }

                // Debiti + Crediti in combine → saldo sempre coerente
                launch {
                    combine(
                        financeViewModel.myDebts,
                        financeViewModel.myCredits
                    ) { debts, credits -> Pair(debts, credits) }
                        .collect { (debts, credits) ->
                            debtAdapter.submitList(debts)
                            creditAdapter.submitList(credits)
                            textNoDebts.visibility   = if (debts.isEmpty())   View.VISIBLE else View.GONE
                            textNoCredits.visibility = if (credits.isEmpty()) View.VISIBLE else View.GONE
                            updateNetBalance(textNetBalance, textHint, debts, credits)
                        }
                }
            }
        }
    }

    /**
     * Dialog per completare una voce pendente.
     * Mostra: nome voce, partecipanti (read-only), campo prezzo totale,
     * nota scontrino facoltativa + pulsante fotocamera context-aware.
     */
    private fun showCompleteExpenseDialog(pending: PendingExpenseDetail) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_complete_expense, null)

        dialogView.findViewById<TextView>(R.id.text_expense_name_label).text = pending.itemName
        dialogView.findViewById<TextView>(R.id.text_expense_participants).text =
            "Con: ${pending.participantsDisplay}"

        val editPrice       = dialogView.findViewById<EditText>(R.id.edit_total_price)
        val editReceiptNote = dialogView.findViewById<EditText>(R.id.edit_receipt_note)
        val btnCamera       = dialogView.findViewById<ImageButton>(R.id.btn_scan_receipt)

        // Mostra il pulsante fotocamera solo se l'hardware è disponibile
        if (hasCameraHardware) {
            btnCamera.visibility = View.VISIBLE
            btnCamera.setOnClickListener { 
                currentEditPrice = editPrice
                requestCameraPermission() 
            }
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Quanto hai speso?")
            .setView(dialogView)
            .setPositiveButton("Conferma") { _, _ ->
                val priceInput = editPrice.text.toString().trim().replace(",", ".")
                if (priceInput.isBlank()) {
                    Toast.makeText(requireContext(), "Inserisci l'importo totale", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val totalPrice = priceInput.toDoubleOrNull()
                if (totalPrice == null || totalPrice <= 0) {
                    Toast.makeText(requireContext(), "Importo non valido", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val note = editReceiptNote.text.toString().trim()
                financeViewModel.completePendingExpense(pending.itemId, totalPrice, note, requireContext(), currentImagePath)
                Toast.makeText(requireContext(), "Spesa completata! I debiti sono stati calcolati.", Toast.LENGTH_SHORT).show()
                currentImagePath = null
            }
            .setNegativeButton("Annulla", null)
            .show()
    }

    private fun requestCameraPermission() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(), android.Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                val intent = android.content.Intent(requireContext(), com.ambieni.splithome.ReceiptScannerActivity::class.java)
                scannerLauncher.launch(intent)
            }
            else -> cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }

    private fun updateNetBalance(
        textBalance: TextView,
        textHint: TextView,
        debts: List<DebtDetail>,
        credits: List<DebtDetail>
    ) {
        val totalDebts   = debts.sumOf { it.amountOwed }
        val totalCredits = credits.sumOf { it.amountOwed }
        val net = totalCredits - totalDebts

        textBalance.text = String.format("%+.2f €", net)
        when {
            net > 0.001 -> {
                textBalance.setTextColor(resources.getColor(android.R.color.holo_green_dark, null))
                textHint.text = "Sei in credito di ${String.format("%.2f €", net)}"
            }
            net < -0.001 -> {
                textBalance.setTextColor(resources.getColor(android.R.color.holo_red_dark, null))
                textHint.text = "Sei in debito di ${String.format("%.2f €", -net)}"
            }
            else -> {
                textBalance.setTextColor(resources.getColor(android.R.color.darker_gray, null))
                textHint.text = "In pareggio"
            }
        }
    }
}
