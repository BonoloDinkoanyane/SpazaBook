package com.example.spazabook.ui.credit

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.spazabook.R
import com.example.spazabook.databinding.FragmentNewCreditSaleBinding
import com.example.spazabook.ui.viewModel.NewCreditSaleViewModel
import com.example.spazabook.ui.viewModel.NewCreditSaleViewModelFactory
import kotlinx.coroutines.launch

class NewCreditSaleFragment : Fragment() {

    private var _binding: FragmentNewCreditSaleBinding? = null
    private val binding get() = _binding!!

    private val customerId: String by lazy {
        requireArguments().getString("customerId")!!
    }

    private val viewModel: NewCreditSaleViewModel by viewModels {
        NewCreditSaleViewModelFactory(
            requireContext(),
            customerId
        )
    }

    private lateinit var adapter: BasketAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentNewCreditSaleBinding.inflate(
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
        super.onViewCreated(
            view,
            savedInstanceState
        )

        setupRecycler()
        setupButtons()
        observeViewModel()
        parentFragmentManager.setFragmentResultListener(
            "sale_complete",
            viewLifecycleOwner
        ) { _, bundle ->

            val success =
                bundle.getBoolean("success")

            if (success) {
                viewModel.commitSale(requireContext())
                findNavController().navigate(
                    R.id.homeFragment
                )

                Toast.makeText(
                    requireContext(),
                    getString(R.string.sale_recorded),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        viewModel.load()
    }

    private fun setupButtons() {

        binding.btnClose.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnAddItem.setOnClickListener {

            val itemName =
                binding.addItemInput.text
                    .toString()
                    .trim()

            if (itemName.isBlank()) {
                return@setOnClickListener
            }

            viewModel.addItem(itemName)

            binding.addItemInput.setText("")
        }

        binding.btnReviewSale.setOnClickListener {

            val state = viewModel.state.value

            Log.d("SALE", "basket size = ${state.basket.size}")
            Log.d("SALE", "total = ${state.total}")

            val customer =
                state.customer ?: return@setOnClickListener

            if (state.total <= 0.0) {
                Log.d("SALE", "TOTAL ZERO")
                return@setOnClickListener
            }

            val projectedBalance =
                customer.balance + state.total
            val invalidItem =
                state.basket.firstOrNull { basketItem ->

                    val stockItem =
                        state.catalog.firstOrNull {
                            it.id == basketItem.stockId
                        }

                    stockItem != null &&
                            basketItem.quantity > stockItem.quantity
                }
            if (invalidItem != null) {

                Toast.makeText(
                    requireContext(),
                    getString(R.string.sale_not_enough_stock, invalidItem.name),
                    Toast.LENGTH_LONG
                ).show()

                return@setOnClickListener
            }
            findNavController().navigate(
                R.id.action_newCreditSale_to_reviewCreditSale,
                bundleOf(
                    "customerId" to customer.id,
                    "saleTotal" to state.total.toFloat(),
                    "projectedBalance" to projectedBalance.toFloat()
                )
            )
        }
    }

    private fun setupRecycler() {
        adapter = BasketAdapter {

            adapter.currentItems().forEach { item ->

                if (item.quantity <= 0) {
                    viewModel.removeItem(item)
                } else {
                    viewModel.changeQuantity(
                        item.name,
                        item.quantity
                    )
                }
            }
        }
        binding.basketList.layoutManager =
            LinearLayoutManager(requireContext())

        binding.basketList.adapter = adapter
    }
    private fun observeViewModel() {

        viewLifecycleOwner.lifecycleScope.launch {

            viewModel.state.collect { state ->

                val customer =
                    state.customer ?: return@collect

                binding.saleCustomerName.text =
                    customer.name

                val catalogNames =
                    state.catalog.map { it.name }

                binding.addItemInput.setAdapter(
                    ArrayAdapter(
                        requireContext(),
                        android.R.layout.simple_dropdown_item_1line,
                        catalogNames
                    )
                )

                adapter.submit(
                    state.basket
                )

                binding.saleItemCount.text =
                    if (state.basket.isEmpty()) {
                        getString(R.string.sale_basket_empty)
                    } else {
                        getString(R.string.sale_item_count, state.basket.sumOf { it.quantity })
                    }

                binding.saleTotal.text =
                    "R%.2f".format(state.total)

                if (state.remainingLimit >= 0) {

                    binding.saleLimitLine.text =getString(
                        R.string.limit_remaining,
                        state.remainingLimit.toString(),
                        customer.creditLimit.toString()
                    )

                    binding.saleLimitLine.setTextColor(
                        ContextCompat.getColor(
                            requireContext(),
                            R.color.white_60
                        )
                    )

                } else {

                    binding.saleLimitLine.text =
                        getString(
                            R.string.sale_over_limit,
                            (-state.remainingLimit).toString(),
                            customer.name.split(" ").first()
                        )

                    binding.saleLimitLine.setTextColor(
                        ContextCompat.getColor(
                            requireContext(),
                            R.color.status_overdue
                        )
                    )
                }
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
// Google (2024c) AutoCompleteTextView. Available at: https://developer.android.com/reference/android/widget/AutoCompleteTextView (Accessed: 22 September 2026).