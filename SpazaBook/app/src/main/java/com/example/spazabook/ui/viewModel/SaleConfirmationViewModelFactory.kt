package com.example.spazabook.ui.viewModel


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class SaleConfirmationViewModelFactory(
    private val amount: Double,
    private val customerName: String,
    private val newBalance: Double
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SaleConfirmationViewModel(amount, customerName, newBalance) as T
    }
}
