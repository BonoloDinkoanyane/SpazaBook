package com.example.spazabook.ui.stock

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.spazabook.R
import com.example.spazabook.data.Models.StockItem
import com.example.spazabook.databinding.FragmentStockListBinding
import com.example.spazabook.ui.viewModel.StockViewModelFactory
import com.example.spazabook.ui.viewModel.StockItemViewModel
import kotlinx.coroutines.launch

class StockListFragment : Fragment() {

    private var _binding: FragmentStockListBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: StockAdapter

    private val viewModel: StockItemViewModel by viewModels {
        StockViewModelFactory(requireContext())
    }

    private enum class Filter {
        ALL,
        LOW,
        OUT
    }

    private var currentFilter = Filter.ALL
    private var allItems = emptyList<StockItem>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentStockListBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        setupRecycler()
        setupFilters()
        setupSearch()

        binding.fabAddStock.setOnClickListener {
            findNavController().navigate(
                R.id.addEditStockItemFragment
            )
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.items.collect { items ->

                allItems = items

                binding.stockSubtitle.text =
                    "${items.size} items"

                applyFilters()
            }
        }

        viewModel.loadItems()
    }

    private fun setupRecycler() {

        adapter = StockAdapter { item ->

            findNavController().navigate(
                R.id.addEditStockItemFragment,
                bundleOf(
                    "itemId" to item.id
                )
            )
        }

        binding.stockList.layoutManager =
            LinearLayoutManager(requireContext())

        binding.stockList.adapter = adapter
    }

    private fun setupFilters() {

        binding.chipAll.setOnClickListener {
            currentFilter = Filter.ALL
            applyFilters()
        }

        binding.chipLow.setOnClickListener {
            currentFilter = Filter.LOW
            applyFilters()
        }

        binding.chipOut.setOnClickListener {
            currentFilter = Filter.OUT
            applyFilters()
        }
    }

    private fun setupSearch() {

        binding.searchInput.addTextChangedListener(
            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    applyFilters()
                }

                override fun afterTextChanged(
                    s: Editable?
                ) {}
            }
        )
    }

    private fun applyFilters() {

        val query = binding.searchInput.text
            .toString()
            .trim()

        val filtered = allItems
            .filter { item ->

                when (currentFilter) {

                    Filter.ALL -> true

                    Filter.LOW ->
                        item.quantity <= item.lowStockThreshold &&
                                item.quantity > 0

                    Filter.OUT ->
                        item.quantity <= 0
                }
            }
            .filter { item ->

                if (query.isBlank()) {
                    true
                } else {
                    item.name.contains(query, true) ||
                            item.sku.contains(query, true)
                }
            }

        adapter.submitList(filtered)

        binding.stockSubtitle.text =
            "${filtered.size} items"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
// References:
// Google (2024a) Guide to app architecture. Available at: https://developer.android.com/topic/architecture (Accessed: 22 September 2026).
// Google (2024b) Pass data between destinations. Available at: https://developer.android.com/guide/navigation/navigate/arguments (Accessed: 22 September 2026).
// Google (2024c) Kotlin flows on Android. Available at: https://developer.android.com/kotlin/flow (Accessed: 22 September 2026).