package com.example.spazabook.ui.credit

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spazabook.data.Models.Customer
import com.example.spazabook.data.Models.RiskLevel
import com.example.spazabook.data.repository.CustomerRepository
import com.example.spazabook.ui.utils.NotificationManager
import com.example.spazabook.ui.utils.launchSafe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CreditBookSummary(
    val totalCustomers: Int,
    val totalOwed: Double
)

class CreditBookViewModel(
    private val customerRepo: CustomerRepository
) : ViewModel() {

    private val _customers = MutableStateFlow<List<Customer>>(emptyList())
    val customers: StateFlow<List<Customer>> = _customers.asStateFlow()

    private val _filteredRows = MutableStateFlow<List<CreditBookRow>>(emptyList())
    val filteredRows: StateFlow<List<CreditBookRow>> = _filteredRows.asStateFlow()

    private val _summary = MutableStateFlow(CreditBookSummary(0, 0.0))
    val summary: StateFlow<CreditBookSummary> = _summary.asStateFlow()

    private var activeFilter: String = "ALL"
    private var searchQuery: String = ""

    fun loadCustomers(context: Context) {
        viewModelScope.launchSafe {
            val result = customerRepo.getCustomers()
            android.util.Log.d("CreditBook", "loaded ${result.size} customers")
            _customers.value = result
            applyFilters()

            // Check credit notifications
            result.forEach { c ->
                NotificationManager.checkCustomerCreditLogic(
                    context,
                    c.id,
                    c.name,
                    c.overdueDays,
                    c.balance
                )
            }
        }
    }

    fun setFilter(filter: String) {
        activeFilter = filter
        applyFilters()
    }

    fun setSearchQuery(query: String) {
        searchQuery = query
        applyFilters()
    }

    private fun applyFilters() {
        val all = customers.value

        val filtered = all.filter { c ->
            val matchesQuery =
                searchQuery.isBlank() ||
                        c.name.contains(searchQuery, ignoreCase = true)

            val matchesFilter = when (activeFilter) {
                "ALL" -> true
                "OVERDUE" -> c.risk == RiskLevel.OVERDUE
                "NEAR_LIMIT" -> c.risk == RiskLevel.NEAR_LIMIT
                else -> true
            }

            matchesQuery && matchesFilter
        }

        val flagged = filtered.filter { it.risk != RiskLevel.OK }
        val rest = filtered.filter { it.risk == RiskLevel.OK }

        val rows = mutableListOf<CreditBookRow>()

        if (flagged.isNotEmpty()) {
            rows.add(CreditBookRow.Header("Flagged Customers"))
            rows.addAll(flagged.map { CreditBookRow.Row(it) })
        }

        if (rest.isNotEmpty()) {
            rows.add(CreditBookRow.Header("All Customers"))
            rows.addAll(rest.map { CreditBookRow.Row(it) })
        }

        _filteredRows.value = rows

        val totalOwed = all.sumOf { it.balance }
        _summary.value = CreditBookSummary(all.size, totalOwed)
    }
}
