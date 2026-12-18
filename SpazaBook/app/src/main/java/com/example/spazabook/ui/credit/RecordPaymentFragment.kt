package com.example.spazabook.ui.credit

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.spazabook.databinding.FragmentRecordPaymentBinding
import com.example.spazabook.ui.utils.asRands
import com.example.spazabook.ui.viewModel.RecordPaymentViewModel
import com.example.spazabook.ui.viewModel.RecordPaymentViewModelFactory
import kotlinx.coroutines.launch
import com.example.spazabook.R


class RecordPaymentFragment : Fragment() {

    private var _binding: FragmentRecordPaymentBinding? = null
    private val binding get() = _binding!!

    private val customerId: String by lazy {
        requireArguments().getString("customerId")!!
    }

    private val viewModel: RecordPaymentViewModel by viewModels {
        RecordPaymentViewModelFactory(
            requireContext(),
            customerId
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecordPaymentBinding.inflate(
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

        setupButtons()
        setupKeypad()
        observeViewModel()

        viewModel.load()
    }

    private fun setupButtons() {

        binding.btnClose.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnSavePayment.setOnClickListener {

            val amount = viewModel.state.value.amount

            if (amount <= 0.0) {
                return@setOnClickListener
            }

            viewModel.logPayment(
                customerId,
                amount
            )

            findNavController().popBackStack()
        }
    }

    private fun setupKeypad() {

        val keys: List<Pair<TextView, String>> = listOf(
            binding.key1 to "1",
            binding.key2 to "2",
            binding.key3 to "3",
            binding.key4 to "4",
            binding.key5 to "5",
            binding.key6 to "6",
            binding.key7 to "7",
            binding.key8 to "8",
            binding.key9 to "9",
            binding.key0 to "0",
            binding.key00 to "00"
        )

        keys.forEach { (view, value) ->
            view.setOnClickListener {
                viewModel.pressDigit(value)
            }
        }

        binding.keyBackspace.setOnClickListener {
            viewModel.backspace()
        }

        binding.quickAmount1.setOnClickListener {
            viewModel.setQuickAmount(100.0)
        }

        binding.quickAmount2.setOnClickListener {
            viewModel.setQuickAmount(300.0)
        }

        binding.quickAmountFull.setOnClickListener {

            val customer =
                viewModel.state.value.customer
                    ?: return@setOnClickListener

            viewModel.setQuickAmount(
                customer.balance
            )
        }
    }

    private fun observeViewModel() {

        viewLifecycleOwner.lifecycleScope.launch {

            viewModel.state.collect { state ->

                val customer =
                    state.customer ?: return@collect

                binding.paymentCustomerName.text =
                    customer.name

                binding.paymentAmountDisplay.text =
                    "R${state.amount.asRands()}"

                binding.quickAmount1.text = "R100"
                binding.quickAmount2.text = "R300"
                binding.quickAmountFull.text = getString(R.string.quick_amount_full)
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