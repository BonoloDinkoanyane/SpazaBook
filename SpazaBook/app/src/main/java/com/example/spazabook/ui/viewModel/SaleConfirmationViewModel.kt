package com.example.spazabook.ui.viewModel


import androidx.lifecycle.ViewModel
import com.example.spazabook.ui.utils.asRands

data class SaleConfirmationUiState(
    val amount: Double = 0.0,
    val customerName: String = "",
    val newBalance: Double = 0.0
) {
    val formattedAmount: String get() = amount.asRands()
    val formattedBalance: String get() = newBalance.asRands()
}

class SaleConfirmationViewModel(
    amount: Double,
    customerName: String,
    newBalance: Double
) : ViewModel() {

    val state = SaleConfirmationUiState(
        amount = amount,
        customerName = customerName,
        newBalance = newBalance
    )
}
