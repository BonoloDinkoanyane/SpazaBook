package com.example.spazabook.ui.credit

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.spazabook.data.local.AppDatabase
import com.example.spazabook.data.remote.RetrofitClient
import com.example.spazabook.data.repository.CustomerRepository

class CreditBookViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        val api = RetrofitClient.api

        val customerRepo = CustomerRepository(
            api,
            AppDatabase.getInstance(context).customerDao()
        )

        return CreditBookViewModel(customerRepo) as T
    }
}