package com.example.spazabook.ui.credit

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.spazabook.R
import com.example.spazabook.databinding.FragmentSaleConfirmationBinding
import com.example.spazabook.ui.viewModel.SaleConfirmationViewModel
import com.example.spazabook.ui.viewModel.SaleConfirmationViewModelFactory
import kotlin.getValue

/**
 * A simple success screen shown after a credit sale is logged. Unlike most of the other Credit
 * screens, this one needs no network fetch — every value it needs (amount, customer name, new
 * balance) already arrives via navigation arguments, since the sale has already happened by the
 * time this screen is shown; it only needs to *display* what was recorded.
 *
 * Uses Navigation Component's Safe Args (SaleConfirmationFragmentArgs.fromBundle) instead of
 * manually reading Bundle keys with getString/getFloat — this gives compile-time type checking
 * on the arguments instead of relying on string keys matching exactly (Google, 2024a).
 * SaleConfirmationViewModel is constructed directly from those args (via its factory) and just
 * pre-formats the display strings (formattedAmount, formattedBalance), so there's no async
 * loading state to worry about here.
 */
class SaleConfirmationFragment : Fragment() {

    private var _binding: FragmentSaleConfirmationBinding? = null
    private val binding get() = _binding!!

    private val args by lazy { SaleConfirmationFragmentArgs.fromBundle(requireArguments()) }

    private val viewModel: SaleConfirmationViewModel by viewModels {
        SaleConfirmationViewModelFactory(
            amount = args.amount.toDouble(),
            customerName = args.customerName,
            newBalance = args.newBalance.toDouble()
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentSaleConfirmationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // No Flow collection needed here (unlike the other screens) — state is available
        // synchronously the moment the ViewModel is constructed, since it's built directly
        // from the navigation arguments rather than fetched from a repository.
        val state = viewModel.state

        binding.confirmationTitle.text = getString(
            R.string.sale_logged_title,
            state.formattedAmount,
            state.customerName
        )

        binding.confirmationBalance.text = getString(
            R.string.new_balance_label,
            state.formattedBalance
        )

        binding.btnClose.setOnClickListener {
            findNavController().popBackStack()
        }

        // "Log another sale" jumps straight back into a fresh New credit sale for the same
        // customer.
        binding.btnLogAnother.setOnClickListener {
            findNavController().navigate(
                R.id.action_confirmation_to_newCreditSale,
                bundleOf("customerId" to args.customerId)
            )
        }

        // Statement export/sharing depends on cloud storage, which is out of scope for this
        // build — a Toast communicates that clearly instead of pretending the button works.
        binding.btnSendStatement.setOnClickListener {
            Toast.makeText(
                requireContext(),
                getString(R.string.sale_statement_coming_soon),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

// References:
// Google (2024a) Pass data between destinations with Safe Args. Available at:
// https://developer.android.com/guide/navigation/use-navigation-component/pass-data (Accessed: 22 September 2026).