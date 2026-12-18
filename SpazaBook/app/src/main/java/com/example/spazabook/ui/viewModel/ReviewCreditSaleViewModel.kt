package com.example.spazabook.ui.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spazabook.data.Models.Customer
import com.example.spazabook.data.repository.CreditRepository
import com.example.spazabook.data.repository.CustomerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.spazabook.ui.utils.launchSafe

data class ReviewCreditSaleState(
    val customer: Customer? = null
)

class ReviewCreditSaleViewModel(
    private val customerRepo: CustomerRepository,
    private val creditRepo: CreditRepository,
    private val customerId: String,
    private val saleTotal: Double
) : ViewModel() {

    private val _saleSuccess = MutableStateFlow(false)
    val saleSuccess: StateFlow<Boolean> = _saleSuccess
    private val _state =
        MutableStateFlow(
            ReviewCreditSaleState()
        )

    val state: StateFlow<ReviewCreditSaleState> =
        _state

    fun load() {
        viewModelScope.launchSafe {

            val customer =
                customerRepo.getCustomer(customerId)

            _state.value =
                ReviewCreditSaleState(
                    customer = customer
                )
        }
    }

    fun submitSale() {
        viewModelScope.launchSafe {
            try {

                creditRepo.addcreditTransaction(
                    customerId = customerId,
                    amount = saleTotal,
                    description = "Credit Sale"
                )

                _saleSuccess.value = true

            } catch (e: Exception) {
                _saleSuccess.value = false
            }
        }
    }
}