package com.example.spazabook.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spazabook.data.Models.Customer
import com.example.spazabook.data.Models.dto.AddCustomerRequest
import com.example.spazabook.data.repository.CustomerRepository
import com.example.spazabook.ui.Models.UiCustomer
import com.example.spazabook.ui.Models.toUi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.spazabook.ui.utils.launchSafe

class CustomerViewModel(
    private val repo: CustomerRepository
) : ViewModel() {

    private val _customers = MutableStateFlow<List<UiCustomer>>(emptyList())
    val customers: StateFlow<List<UiCustomer>> = _customers

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _customerCreated = MutableStateFlow<Customer?>(null)
    val customerCreated: StateFlow<Customer?> = _customerCreated

    fun loadCustomers() {
        viewModelScope.launchSafe {
            try {
                _loading.value = true
                _error.value = null

                val result = repo.getCustomers()
                _customers.value = result.map { it.toUi() }

            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load customers"
            } finally {
                _loading.value = false
            }
        }
    }

    fun addCustomer(request: AddCustomerRequest) {
        viewModelScope.launchSafe {
            try {
                _loading.value = true
                _error.value = null

                val created = repo.addCustomer(request)
                _customerCreated.value = created

                loadCustomers()

            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to add customer"
            } finally {
                _loading.value = false
            }
        }
    }

}
