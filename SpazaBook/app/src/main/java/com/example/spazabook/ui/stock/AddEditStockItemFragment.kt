package com.example.spazabook.ui.stock

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.spazabook.R
import com.example.spazabook.data.Models.AddStockRequest
import com.example.spazabook.databinding.FragmentAddEditStockBinding
import com.example.spazabook.ui.viewModel.StockItemViewModel
import com.example.spazabook.ui.viewModel.StockViewModelFactory
import kotlin.getValue

/**
 * A single screen handles both "add" and "edit" for a stock item, distinguished by whether a
 * nullable `itemId` navigation argument was supplied — this avoids duplicating almost-identical
 * layouts/logic across two separate fragments.
 *
 * Now backed by StockItemViewModel and two separate DTOs for the two operations
 * (AddStockRequest for creating, AddStockRequest for editing), rather than mutating a shared
 * in-memory StockItem object directly — matching the real backend's request/response shape.
 */
class AddEditStockItemFragment : Fragment() {

    private var _binding: FragmentAddEditStockBinding? = null
    private val binding get() = _binding!!

    private val itemId: String? by lazy { requireArguments().getString("itemId") }

    private val viewModel: StockItemViewModel by viewModels {
        StockViewModelFactory(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentAddEditStockBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Only fetches an existing item when editing — a null itemId means "add new", so
        // there's nothing to load and the form starts blank/defaulted instead.
        if (itemId != null) {
            viewModel.loadItem(itemId!!)
        }

        viewLifecycleOwner.lifecycleScope.launchWhenStarted {
            viewModel.item.collect { existing ->

                binding.screenTitle.text = getString(
                    if (existing != null) R.string.edit_stock_title else R.string.add_stock_title
                )

                if (existing != null) {
                    // Editing — pre-fill every field from the existing item.
                    binding.inputName.setText(existing.name)
                    binding.inputCategory.setText(existing.category)
                    binding.inputCostPrice.setText(existing.costPrice.toString())
                    binding.inputSellingPrice.setText(existing.sellingPrice.toString())
                    binding.inputQuantity.setText(existing.quantity.toString())
                    binding.inputThreshold.setText(existing.lowStockThreshold.toString())
                } else {
                    // Adding — sensible defaults for a brand-new item.
                    binding.inputThreshold.setText("5")
                    binding.inputQuantity.setText("0")
                }
            }
        }
        binding.btnSaveItem.setOnClickListener {

            val name = binding.inputName.text.toString().trim()

            if (name.isBlank()) {
                binding.inputName.error = "Item name is required"
                return@setOnClickListener
            }

            val category = binding.inputCategory.text
                .toString()
                .trim()
                .ifBlank { "General" }

            val cost = binding.inputCostPrice.text
                .toString()
                .toDoubleOrNull() ?: 0.0

            val selling = binding.inputSellingPrice.text
                .toString()
                .toDoubleOrNull() ?: 0.0

            val qty = binding.inputQuantity.text
                .toString()
                .toIntOrNull() ?: 0

            val threshold = binding.inputThreshold.text
                .toString()
                .toIntOrNull() ?: 5

            val request = AddStockRequest(
                name = name,
                sku = "${name.take(3).uppercase()}-${(1000..9999).random()}",
                costPrice = cost,
                sellingPrice = selling,
                quantity = qty,
                category = category,
                lowStockThreshold = threshold
            )

            if (itemId == null) {
                viewModel.addItem(request)
            } else {
                viewModel.updateItem(
                    requireContext(),
                    itemId!!,
                    request
                )
            }

findNavController().popBackStack()
        }


        binding.btnClose.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

// References:
// Google (2024a) Kotlin flows on Android. Available at: https://developer.android.com/kotlin/flow (Accessed: 22 September 2026).
// Google (2024b) View binding. Available at: https://developer.android.com/topic/libraries/view-binding (Accessed: 22 September 2026).