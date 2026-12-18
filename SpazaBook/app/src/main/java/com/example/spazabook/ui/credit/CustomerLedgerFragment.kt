package com.example.spazabook.ui.credit

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.spazabook.R
import com.example.spazabook.databinding.FragmentCustomerLedgerBinding
import com.example.spazabook.ui.viewModel.CustomerLedgerViewModel
import com.example.spazabook.ui.viewModel.CustomerLedgerViewModelFactory
import kotlinx.coroutines.launch

/**
 * Shows one customer's running balance, status, and full transaction history, and is the
 * launch point for both "Record payment" and "Add sale" for that specific customer.
 *
 * Follows the same MVVM pattern as CreditBookFragment: this Fragment only renders UI, while
 * CustomerLedgerViewModel owns the actual state, fetched and exposed as a single combined
 * `state` Flow (customer details + their ledger entries together) rather than several separate
 * flows, since both pieces of data are always needed together on this screen (Google, 2024a;
 * Google, 2024b). Risk-status formatting (label + colour) is also delegated to the ViewModel
 * (riskLabel/riskColor) rather than duplicated with a local `when` block, keeping that business
 * logic out of the Fragment.
 */
class CustomerLedgerFragment : Fragment() {

    private var _binding: FragmentCustomerLedgerBinding? = null
    private val binding get() = _binding!!

    // `by lazy` delays reading the navigation argument until it's first needed, since
    // requireArguments() can only be safely called once the fragment is attached
    // (JetBrains, 2024).
    private val customerId: String by lazy {
        requireArguments().getString("customerId")!!
    }

    // Scoped to this Fragment so a fresh ViewModel (and fresh network/data fetch) backs this
    // screen each time it's navigated to for a given customer. customerId is passed straight
    // into the factory so the ViewModel knows which customer to load without re-reading
    // arguments itself.
    private val viewModel: CustomerLedgerViewModel by viewModels {
        CustomerLedgerViewModelFactory(requireContext(), customerId)
    }

    private lateinit var adapter: LedgerAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentCustomerLedgerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecycler()
        setupButtons()
        observeViewModel()

        viewModel.load()
    }

    private fun setupRecycler() {
        adapter = LedgerAdapter()
        binding.ledgerList.layoutManager = LinearLayoutManager(requireContext())
        binding.ledgerList.adapter = adapter
    }

    private fun setupButtons() {
        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        // Both onward flows carry customerId forward via a nav_graph action (rather than a
        // plain fragment id), so the next screen knows exactly whose balance it's changing.
        binding.btnRecordPayment.setOnClickListener {
            findNavController().navigate(
                R.id.action_customerLedgerFragment_to_recordPaymentFragment,
                bundleOf("customerId" to customerId)
            )
        }

        binding.btnAddSale.setOnClickListener {
            findNavController().navigate(
                R.id.action_customerLedgerFragment_to_newCreditSaleFragment,
                bundleOf("customerId" to customerId)
            )
        }
    }

    /**
     * Single collector for the combined ledger screen state (Google, 2024b). Guards against a
     * not-yet-loaded customer with `?: return@collect`, so the screen simply waits for real
     * data instead of crashing on a null customer while the initial fetch is still in flight.
     */
    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.state.collect { state ->
                val customer = state.customer ?: return@collect

                binding.ledgerCustomerName.text = customer.name
                binding.ledgerOutstanding.text = "R${customer.balance}"

                // Risk label/colour logic now lives in the ViewModel, not here — keeps this
                // Fragment purely about rendering, not deciding what "overdue" looks like.
                binding.ledgerStatus.text = viewModel.riskLabel(customer)
                binding.ledgerStatus.setTextColor(
                    ContextCompat.getColor(requireContext(), viewModel.riskColor(customer))
                )

                if (viewModel.showOverdueNote(customer)) {
                    binding.ledgerOverdueNote.visibility = View.VISIBLE
                    binding.ledgerOverdueNote.text =
                        getString(R.string.overdue_days, customer.overdueDays)
                } else {
                    binding.ledgerOverdueNote.visibility = View.GONE
                }

                // Auto-hold banner: reuses the overdue-note styling, shown whenever
                // the client-side rule holds this customer (independent of the
                // overdue note above — a limit-only hold has no overdue text).
                if (customer.isAutoHeld) {
                    binding.ledgerStatus.text = getString(R.string.status_on_hold)
                    binding.ledgerStatus.setTextColor(
                        ContextCompat.getColor(requireContext(), R.color.status_overdue)
                    )
                }
                adapter.submit(state.ledger)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

// References:
// Google (2024a) Guide to app architecture. Available at: https://developer.android.com/topic/architecture (Accessed: 22 September 2026).
// Google (2024b) Kotlin flows on Android. Available at: https://developer.android.com/kotlin/flow (Accessed: 22 September 2026).
// JetBrains (2024) Delegated properties. Available at: https://kotlinlang.org/docs/delegated-properties.html (Accessed: 22 September 2026).