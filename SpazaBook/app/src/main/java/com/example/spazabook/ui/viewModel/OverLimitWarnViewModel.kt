package com.example.spazabook.ui.viewModel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spazabook.data.Models.Customer
import com.example.spazabook.data.repository.CustomerRepository
import com.example.spazabook.repository.LedgerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.spazabook.ui.utils.launchSafe

data class OverLimitUiState(
    val customer: Customer? = null,
    val projected: Double = 0.0,
    val overBy: Double = 0.0
)

class OverLimitWarnViewModel(
    private val repo: CustomerRepository,
    private val ledgeRepo: LedgerRepository,
    private val customerId: String,
    private val basketTotal: Double
) : ViewModel() {

    private val _state = MutableStateFlow(OverLimitUiState())
    val state: StateFlow<OverLimitUiState> = _state

    fun load() {
        viewModelScope.launchSafe {
            val customer = repo.getCustomer(customerId) ?: return@launchSafe
            val projected = customer.balance + basketTotal
            val overBy = (projected - customer.creditLimit).coerceAtLeast(0.0)

            _state.value = OverLimitUiState(
                customer = customer,
                projected = projected,
                overBy = overBy
            )
        }
    }


}
