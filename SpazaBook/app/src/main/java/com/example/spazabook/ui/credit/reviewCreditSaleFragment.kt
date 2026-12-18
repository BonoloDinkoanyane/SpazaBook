package com.example.spazabook.ui.credit

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import com.example.spazabook.R
import androidx.navigation.fragment.findNavController
import com.example.spazabook.databinding.FragmentReviewCreditSaleBinding
import com.example.spazabook.ui.viewModel.ReviewCreditSaleViewModel
import com.example.spazabook.ui.viewModel.ReviewCreditSaleViewModelFactory
import androidx.lifecycle.lifecycleScope
import com.example.spazabook.ui.utils.NotificationManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ReviewCreditSaleFragment : Fragment() {

    private var _binding: FragmentReviewCreditSaleBinding? = null
    private val binding get() = _binding!!

    private val customerId: String by lazy {
        requireArguments().getString("customerId")!!
    }

    private val saleTotal: Float by lazy {
        requireArguments().getFloat("saleTotal")
    }

    private val projectedBalance: Float by lazy {
        requireArguments().getFloat("projectedBalance")
    }

    private val viewModel: ReviewCreditSaleViewModel by viewModels {
        ReviewCreditSaleViewModelFactory(
            requireContext(),
            customerId,
            saleTotal.toDouble()
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentReviewCreditSaleBinding.inflate(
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

        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnConfirmSale.setOnClickListener {
            viewModel.submitSale()

            viewLifecycleOwner.lifecycleScope.launch {
                viewModel.saleSuccess.collect { success ->

                    if (success) {
                        Log.d("SALE", "Sending result")

                        val customer = viewModel.state.value.customer
                        if (customer != null) {
                            NotificationManager.checkCustomerCreditLogic(
                                requireContext(),
                                customer.id,
                                customer.name,
                                customer.overdueDays,
                                customer.balance + saleTotal,
                                isNewCredit = true
                            )
                        }

                        parentFragmentManager.setFragmentResult(
                            "sale_complete",
                            bundleOf(
                                "success" to true
                            )
                        )

                        findNavController().popBackStack()
                    }
                }
            }
        }

        observeViewModel()

        viewModel.load()
    }

    private fun observeViewModel() {

        viewLifecycleOwner.lifecycleScope.launch {

            viewModel.state.collect { state ->

                val customer =
                    state.customer ?: return@collect

                binding.customerName.text =
                    customer.name

                binding.currentBalance.text =
                    "R${customer.balance}"

                binding.saleAmount.text =
                    "R$saleTotal"

                binding.newBalance.text =
                    "R$projectedBalance"

                binding.creditLimit.text =
                    "R${customer.creditLimit}"

                val exceedsLimit =
                    projectedBalance > customer.creditLimit

                // Warn-only: show the over-limit warning but keep Confirm enabled so
                // the owner can override (matches the soft-warn auto-hold behaviour and
                // the OverLimitWarn dialog). The warning text is the signal, not a block.
                binding.limitWarning.visibility =
                    if (exceedsLimit)
                        View.VISIBLE
                    else
                        View.GONE

                binding.btnConfirmSale.isEnabled = true
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}