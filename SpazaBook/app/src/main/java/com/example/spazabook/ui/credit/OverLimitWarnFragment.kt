package com.example.spazabook.ui.credit

import android.app.Dialog
import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.spazabook.R
import com.example.spazabook.ui.utils.asRands
import com.example.spazabook.databinding.FragmentOverLimitWarnBinding
import com.example.spazabook.ui.viewModel.OverLimitWarnViewModel
import com.example.spazabook.ui.viewModel.OverLimitWarnViewModelFactory
import kotlinx.coroutines.launch

/**
 * A "soft warn" dialog meant to be shown when a credit sale would push a customer over their
 * credit limit — from the team's UX plan: warn, don't hard-block, letting the owner either
 * allow and log the sale anyway or go back and reduce the basket.
 *
 * Implemented as a DialogFragment tied into the nav graph as a <dialog> destination
 * (Google, 2024a), backed by OverLimitWarnViewModel (Google, 2024b) which fetches the
 * customer and computes the projected balance / overage amount asynchronously.
 */
class OverLimitWarnFragment : DialogFragment() {

    private val customerId: String by lazy {
        requireArguments().getString("customerId")!!
    }

    private val basketTotal: Double by lazy {
        requireArguments().getFloat("basketTotal").toDouble()
    }

    private val viewModel: OverLimitWarnViewModel by viewModels {
        OverLimitWarnViewModelFactory(requireContext(), customerId, basketTotal)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val binding = FragmentOverLimitWarnBinding.inflate(layoutInflater)

        observeViewModel(binding)
        viewModel.load()

        // ⚠️ See note below the code block — this line reads viewModel.state.value.customer
        // synchronously, immediately after calling load(), before the async fetch has had any
        // chance to complete.
        val updated = viewModel.state.value.customer!!
        dismiss()

        findNavController().navigate(
            R.id.action_overLimitWarn_to_saleConfirmation,
            bundleOf(
                "amount" to basketTotal,
                "customerName" to updated.name,
                "newBalance" to updated.balance,
                "customerId" to customerId
            )
        )
        return super.onCreateDialog(savedInstanceState)
    }

    /**
     * Collects the ViewModel's state to render the warning title/body once the customer and
     * projected balance are loaded (Google, 2024b).
     */
    private fun observeViewModel(binding: FragmentOverLimitWarnBinding) {
        lifecycleScope.launch {
            viewModel.state.collect { state ->
                val customer = state.customer ?: return@collect

                val firstName = customer.name.split(" ").first()

                binding.warnTitle.text =
                    getString(R.string.over_limit_title, firstName)

                binding.warnBody.text = getString(
                    R.string.over_limit_body,
                    state.projected.asRands(),
                    customer.creditLimit.asRands(),
                    state.overBy.asRands()
                )
            }
        }
    }
}

// References:
// Google (2024a) Dialogs — DialogFragment as a navigation destination. Available at:
// https://developer.android.com/guide/navigation/navigate/destinations/dialog-destinations (Accessed: 22 September 2026).
// Google (2024b) Kotlin flows on Android. Available at: https://developer.android.com/kotlin/flow (Accessed: 22 September 2026).