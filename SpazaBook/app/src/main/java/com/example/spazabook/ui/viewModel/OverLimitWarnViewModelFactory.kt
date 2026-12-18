package com.example.spazabook.ui.viewModel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.spazabook.data.local.AppDatabase
import com.example.spazabook.data.remote.RetrofitClient
import com.example.spazabook.data.repository.CustomerRepository
import com.example.spazabook.repository.LedgerRepository

class OverLimitWarnViewModelFactory(
    private val context: Context,
    private val customerId: String,
    private val basketTotal: Double
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val api = RetrofitClient.api
        val db = AppDatabase.getInstance(context)

        val repo = CustomerRepository(api, db.customerDao())
        val ledRepo = LedgerRepository(api, db.ledgerDao())
        return OverLimitWarnViewModel(repo, ledRepo, customerId, basketTotal) as T
    }
}