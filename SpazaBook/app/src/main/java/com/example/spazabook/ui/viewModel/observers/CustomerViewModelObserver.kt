package com.example.spazabook.ui.viewmodel.observers

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.example.spazabook.ui.viewmodel.CustomerViewModel
import kotlinx.coroutines.launch

class CustomerViewModelObserver(
    private val owner: LifecycleOwner,
    private val viewModel: CustomerViewModel,
    private val onLoading: (Boolean) -> Unit,
    private val onError: (String?) -> Unit,
    private val onCustomerCreated: (customerId: String) -> Unit
) {

    fun observe() {
        owner.lifecycleScope.launch {
            viewModel.loading.collect { isLoading ->
                onLoading(isLoading)
            }
        }

        owner.lifecycleScope.launch {
            viewModel.error.collect { error ->
                onError(error)
            }
        }

        owner.lifecycleScope.launch {
            viewModel.customerCreated.collect { customer ->
                customer?.let {
                    onCustomerCreated(it.id)
                }
            }
        }
    }
}
