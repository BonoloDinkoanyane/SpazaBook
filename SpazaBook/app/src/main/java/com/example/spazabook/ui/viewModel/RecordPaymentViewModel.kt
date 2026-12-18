package com.example.spazabook.ui.viewModel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spazabook.data.Models.Customer
import com.example.spazabook.data.Models.PaymentRequest
import com.example.spazabook.data.repository.CustomerRepository
import com.example.spazabook.repository.PaymentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import com.example.spazabook.ui.utils.launchSafe

data class PaymentUiState(
    val customer: Customer? = null,
    val digits: String = "",
    val amount: Double = 0.0
)

class RecordPaymentViewModel(
    private val customerRepo: CustomerRepository,
    private val customerId: String,
    private val paymentRepo: PaymentRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PaymentUiState())
    val state: StateFlow<PaymentUiState> = _state

    fun load() {
        viewModelScope.launchSafe {
            val customer = customerRepo.getCustomer(customerId)
            _state.value = PaymentUiState(customer = customer)
        }
    }

    fun pressDigit(value: String) {
        val current = _state.value
        if (current.digits.length >= 6) return

        val newDigits = current.digits + value
        val amount = newDigits.toLongOrNull()?.toDouble() ?: 0.0

        _state.value = current.copy(digits = newDigits, amount = amount)
    }

    fun backspace() {
        val current = _state.value
        if (current.digits.isEmpty()) return

        val newDigits = current.digits.dropLast(1)
        val amount = newDigits.toLongOrNull()?.toDouble() ?: 0.0

        _state.value = current.copy(digits = newDigits, amount = amount)
    }

    fun setQuickAmount(amount: Double) {
        val digits = amount.toLong().toString()
        _state.value = _state.value.copy(digits = digits, amount = amount)
    }

    fun logPayment(
        customerId: String,
        amount: Double
    ) {
        viewModelScope.launchSafe {

            try {

                val request = PaymentRequest(
                    customerId = customerId,
                    amount = amount,
                    date = LocalDate.now().toString()
                )

                paymentRepo.addRepayment(
                    customerId,
                    request
                )

                load()

            } catch (e: Exception) {

                android.util.Log.e(
                    "PAYMENT",
                    "Failed to save payment",
                    e
                )
            }
        }
    }

}
