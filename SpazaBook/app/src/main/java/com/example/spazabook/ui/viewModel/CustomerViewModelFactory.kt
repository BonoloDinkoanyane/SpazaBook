package com.example.spazabook.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.spazabook.data.local.AppDatabase
import com.example.spazabook.data.remote.RetrofitClient
import com.example.spazabook.data.repository.CustomerRepository
import com.example.spazabook.ui.viewmodel.CustomerViewModel

class CustomerViewModelFactory(
    context: Context
) : ViewModelProvider.Factory {

    private val repo = CustomerRepository(
        RetrofitClient.api,
        AppDatabase.getInstance(context).customerDao()
    )

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(CustomerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CustomerViewModel(repo) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}