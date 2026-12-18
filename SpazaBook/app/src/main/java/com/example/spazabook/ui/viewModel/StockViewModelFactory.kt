package com.example.spazabook.ui.viewModel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.spazabook.data.local.AppDatabase
import com.example.spazabook.data.remote.RetrofitClient
import com.example.spazabook.data.repository.StockRepository


class StockViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {

    private val repository = StockRepository(
        RetrofitClient.api,
        AppDatabase.getInstance(context).stockDao()
    )

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(
                StockItemViewModel::class.java
            )
        ) {
            return StockItemViewModel(
                repository
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}