package com.example.spazabook.ui.viewModel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.spazabook.data.local.AppDatabase
import com.example.spazabook.data.remote.RetrofitClient
import com.example.spazabook.data.repository.CreditRepository
import com.example.spazabook.data.repository.CustomerRepository

class ReviewCreditSaleViewModelFactory(
    context: Context,
    private val customerId: String,
    private val saleTotal: Double
) : ViewModelProvider.Factory {

    private val db = AppDatabase.getInstance(context)

    private val customerRepo =
        CustomerRepository(
            RetrofitClient.api,
            db.customerDao()
        )

    private val creditTransactionRepo =
        CreditRepository(
            RetrofitClient.api,
            db.pendingOperationDao()
        )

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (
            modelClass.isAssignableFrom(
                ReviewCreditSaleViewModel::class.java
            )
        ) {

            return ReviewCreditSaleViewModel(
                customerRepo = customerRepo,
                customerId = customerId,
                saleTotal = saleTotal,
                creditRepo = creditTransactionRepo
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}