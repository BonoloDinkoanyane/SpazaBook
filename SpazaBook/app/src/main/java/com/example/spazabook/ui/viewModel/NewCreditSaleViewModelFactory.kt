package com.example.spazabook.ui.viewModel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.spazabook.data.local.AppDatabase
import com.example.spazabook.data.remote.RetrofitClient
import com.example.spazabook.data.repository.CustomerRepository
import com.example.spazabook.data.repository.StockRepository
import com.example.spazabook.repository.LedgerRepository

class NewCreditSaleViewModelFactory(
    private val context: Context,
    private val customerId: String
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        val api = RetrofitClient.api
        val db = AppDatabase.getInstance(context)

        val customerRepo = CustomerRepository(api, db.customerDao())
        val stockRepo = StockRepository(api, db.stockDao())
        val ledgerRepository = LedgerRepository(api, db.ledgerDao())

        return NewCreditSaleViewModel(
            customerRepo,
            ledgerRepository,
            stockRepo,
            customerId
        ) as T
    }
}