package com.example.spazabook.ui.viewModel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spazabook.R
import com.example.spazabook.data.Models.Customer
import com.example.spazabook.data.Models.LedgerEntry
import com.example.spazabook.data.Models.RiskLevel
import com.example.spazabook.data.repository.CustomerRepository
import com.example.spazabook.repository.LedgerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.spazabook.ui.utils.launchSafe

data class CustomerLedgerUiState(
    val customer: Customer? = null,
    val ledger: List<LedgerEntry> = emptyList()
)

class CustomerLedgerViewModel(
    private val repo: CustomerRepository,
    private val ledgeRepo: LedgerRepository,
    private val customerId: String
) : ViewModel() {

    private val _state = MutableStateFlow(CustomerLedgerUiState())
    val state: StateFlow<CustomerLedgerUiState> = _state

    fun load() {
        viewModelScope.launchSafe {
            try {
                // getCustomer() is cached (read-through), so it survives offline.
                val customer = repo.getCustomer(customerId)

                // Ledger history is NOT cached (out of the offline-read scope), so
                // offline this throws. Fall back to an empty history instead of
                // crashing the screen.
                val ledger = try {
                    ledgeRepo.getLedgerFor(customerId)
                } catch (e: Exception) {
                    android.util.Log.w("LEDGER", "Ledger unavailable (offline?)", e)
                    emptyList()
                }

                _state.value = CustomerLedgerUiState(customer, ledger)
            } catch (e: Exception) {
                // Customer also unavailable (not even cached). Leave state empty;
                // the Fragment already guards against a null customer.
                android.util.Log.e("LEDGER", "Failed to load customer ledger", e)
            }
        }
    }

    fun riskLabel(customer: Customer): String = when (customer.risk) {
        RiskLevel.OVERDUE -> "Overdue"
        RiskLevel.NEAR_LIMIT -> "Near limit"
        RiskLevel.OK -> "OK"
    }

    fun riskColor(customer: Customer): Int = when (customer.risk) {
        RiskLevel.OVERDUE -> R.color.status_overdue
        RiskLevel.NEAR_LIMIT -> R.color.status_near
        RiskLevel.OK -> R.color.status_ok
    }

    fun showOverdueNote(customer: Customer): Boolean =
        customer.risk == RiskLevel.OVERDUE
}
