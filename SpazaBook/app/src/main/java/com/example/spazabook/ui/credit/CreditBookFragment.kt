package com.example.spazabook.ui.credit

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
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
import com.example.spazabook.data.Models.RiskLevel
import com.example.spazabook.ui.utils.asRands
import com.example.spazabook.databinding.FragmentCreditBookBinding
import kotlinx.coroutines.launch

/** Which subset of customers the filter chips are currently showing. */
private enum class Filter { ALL, OVERDUE, NEAR_LIMIT }

/**
 * The Credit book screen — the main entry point into the Credit flow. Shows every customer,
 * filtered by All / Overdue / Near limit, with a live search box on top.
 *
 * Follows the MVVM (Model-View-ViewModel) pattern: this Fragment only handles UI (click
 * listeners, rendering), while CreditBookViewModel owns the actual state and business logic
 * (Google, 2024a). The `by viewModels { }` delegate creates and safely retains the ViewModel
 * across configuration changes such as screen rotation (Google, 2024b), using
 * CreditBookViewModelFactory since the ViewModel needs a Context to construct its dependencies.
 *
 * State flows from the ViewModel back to this screen via Kotlin Flow, collected inside
 * lifecycleScope.launch — this ties each collector's lifetime to the fragment's own lifecycle,
 * so nothing keeps updating the UI after the view is destroyed (Google, 2024c; JetBrains, 2024).
 * View Binding (FragmentCreditBookBinding) is used instead of findViewById for compile-time
 * safe view references (Google, 2024d), and navigation between screens uses the Jetpack
 * Navigation Component (Google, 2024e).
 */
class CreditBookFragment : Fragment() {

    // Binding is nulled out in onDestroyView so this fragment doesn't hold a reference to
    // views after its view is destroyed — the standard pattern for Fragments using View
    // Binding (Google, 2024d).
    private var _binding: FragmentCreditBookBinding? = null
    private val binding get() = _binding!!


    // Scoped to this Fragment (not the parent Activity), so a fresh ViewModel instance backs
    // this screen each time it's navigated to (Google, 2024b).
    private val viewModel: CreditBookViewModel by viewModels {
        CreditBookViewModelFactory(requireContext())
    }

    private lateinit var adapter: CustomerListAdapter
    private var activeFilter = Filter.ALL
    private var query = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentCreditBookBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecycler()
        setupChips()
        setupSearch()
        setupFab()
        observeViewModel()

        // Kicks off the initial data fetch once all the click listeners/observers are wired up.
        viewModel.loadCustomers(requireContext())
    }

    private fun setupRecycler() {
        // Tapping a customer row navigates to their ledger, passing their id as a Safe-Args
        // style bundle argument (Google, 2024f) so the ledger screen knows whose data to load.
        adapter = CustomerListAdapter { customer ->

            android.util.Log.d(
                "CUSTOMER_DEBUG",
                "customer = $customer"
            )

            android.util.Log.d(
                "CUSTOMER_DEBUG",
                "customerId = ${customer.id}"
            )

            val id = customer.id

            if (id == null) {
                android.util.Log.e(
                    "CUSTOMER_DEBUG",
                    "Customer ID is null"
                )
                return@CustomerListAdapter
            }

            findNavController().navigate(
                R.id.action_creditFragment_to_customerLedgerFragment,
                bundleOf(
                    "customerId" to id.toString()
                )
            )
        }

        binding.customerList.layoutManager = LinearLayoutManager(requireContext())
        binding.customerList.adapter = adapter
    }

    private fun setupChips() {
        // Three filter "chips" (All / Overdue / Near limit), implemented as plain TextViews
        // with a background/colour swap rather than the full Material ChipGroup component, to
        // match the custom pill styling from the design mockups (Google, 2024g).
        val chips = listOf(
            binding.chipAll to Filter.ALL,
            binding.chipOverdue to Filter.OVERDUE,
            binding.chipNearLimit to Filter.NEAR_LIMIT
        )

        fun refreshChips() {
            chips.forEach { (chip, f) ->
                val selected = f == activeFilter
                chip.setBackgroundResource(
                    if (selected) R.drawable.bg_pill_selected
                    else R.drawable.bg_pill_unselected
                )
                chip.setTextColor(
                    ContextCompat.getColor(
                        requireContext(),
                        if (selected) R.color.white else R.color.white_60
                    )
                )
            }
        }

        chips.forEach { (chip, f) ->
            chip.setOnClickListener {
                activeFilter = f
                // Filtering itself now happens in the ViewModel (server-/data-side), not here —
                // this screen just tells it which filter is active and re-styles the chips.
                viewModel.setFilter(f.name)
                refreshChips()
            }
        }

        refreshChips()
    }

    private fun setupSearch() {
        // TextWatcher gives live-search-as-you-type. Only onTextChanged is used; the other two
        // callbacks are required by the interface but left empty here (Google, 2024h).
        binding.searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                query = s?.toString().orEmpty()
                viewModel.setSearchQuery(query)
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupFab() {
        binding.fabAddCustomer.setOnClickListener {
            findNavController().navigate(R.id.addCustomerFragment)
        }
    }

    /**
     * Two separate collectors: one for the row list (already filtered/searched by the
     * ViewModel), one for the summary line (customer count + total owed). Kept separate since
     * they update independently and at different rates — the row list changes on every
     * keystroke/filter tap, the summary only when the underlying totals change.
     */
    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.filteredRows.collect { rows ->
                adapter.submit(rows)
            }
        }

        lifecycleScope.launch {
            viewModel.summary.collect { summary ->
                binding.creditBookSubtitle.text = getString(
                    R.string.credit_book_subtitle,
                    summary.totalCustomers,
                    summary.totalOwed.asRands()
                )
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
// Google (2024b) ViewModel overview. Available at: https://developer.android.com/topic/libraries/architecture/viewmodel (Accessed: 22 September 2026).
// Google (2024c) Kotlin flows on Android. Available at: https://developer.android.com/kotlin/flow (Accessed: 22 September 2026).
// Google (2024d) View binding. Available at: https://developer.android.com/topic/libraries/view-binding (Accessed: 22 September 2026).
// Google (2024e) Navigate to a destination with the Navigation component. Available at: https://developer.android.com/guide/navigation/navigate (Accessed: 22 September 2026).
// Google (2024f) Pass data between destinations. Available at: https://developer.android.com/guide/navigation/navigate/arguments (Accessed: 22 September 2026).
// Google (2024g) Chips - Material Design 3. Available at: https://m3.material.io/components/chips/overview (Accessed: 22 September 2026).
// Google (2024h) TextWatcher. Available at: https://developer.android.com/reference/android/text/TextWatcher (Accessed: 22 September 2026).
// JetBrains (2024) Coroutines and channels - Flow. Available at: https://kotlinlang.org/docs/flow.html (Accessed: 22 September 2026).