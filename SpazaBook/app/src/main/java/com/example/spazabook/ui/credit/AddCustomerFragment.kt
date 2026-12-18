package com.example.spazabook.ui.credit

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.spazabook.R
import com.example.spazabook.data.Models.dto.AddCustomerRequest
import com.example.spazabook.databinding.FragmentAddCustomerBinding
import com.example.spazabook.ui.viewmodel.CustomerViewModel
import com.example.spazabook.ui.viewmodel.CustomerViewModelFactory
import kotlinx.coroutines.launch

class AddCustomerFragment : Fragment() {

    private var _binding: FragmentAddCustomerBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CustomerViewModel by viewModels {
        CustomerViewModelFactory(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddCustomerBinding.inflate(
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

        setupObservers()

        binding.btnClose.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnAddCustomer.setOnClickListener {
            addCustomer(startSale = false)
        }

        binding.btnAddAndStartSale.setOnClickListener {
            addCustomer(startSale = true)
        }
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            viewModel.customerCreated.collect { customer ->

                customer ?: return@collect

                val startSale =
                    binding.root.tag as? Boolean ?: false

                if (startSale) {

                    val action =
                        AddCustomerFragmentDirections
                            .actionAddCustomerToNewCreditSale(
                                customer.id
                            )

                    findNavController().navigate(action)

                } else {
                    findNavController().popBackStack()
                }
            }
        }
    }

    private fun addCustomer(startSale: Boolean) {

        val name = binding.inputName.text
            .toString()
            .trim()

        val phone = binding.inputPhone.text
            .toString()
            .trim()

        val limit = binding.inputCreditLimit.text
            .toString()
            .toDoubleOrNull()

        val paymentDays = binding.inputPaymentDays.text
            .toString()
            .toIntOrNull() ?: 7

        if (name.isBlank()) {
            binding.inputName.error = getString(R.string.error_name_required)
            return
        }

        val request = AddCustomerRequest(
            name = name,
            phone = phone.ifBlank { null },
            address = null,
            creditLimit = limit ?: 0.0,
            paymentTermDays = paymentDays
        )

        binding.root.tag = startSale

        viewModel.addCustomer(request)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
// References:
// Google (2024a) Guide to app architecture. Available at: https://developer.android.com/topic/architecture (Accessed: 22 September 2026).
// Google (2024b) Kotlin flows on Android. Available at: https://developer.android.com/kotlin/flow (Accessed: 22 September 2026).
// Google (2024c) Pass data between destinations with Safe Args. Available at: https://developer.android.com/guide/navigation/use-navigation-component/pass-data (Accessed: 22 September 2026).
