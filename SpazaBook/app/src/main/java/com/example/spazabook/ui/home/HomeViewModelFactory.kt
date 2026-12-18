package com.example.spazabook.ui.home

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.spazabook.data.local.AppDatabase
import com.example.spazabook.data.remote.RetrofitClient
import com.example.spazabook.data.repository.DashboardRepository

class HomeViewModelFactory(
    context: Context
) : ViewModelProvider.Factory {

    private val db = AppDatabase.getInstance(context)

    private val repo = DashboardRepository(
        api = RetrofitClient.api,
        dashboardDao = db.dashboardDao(),
        stockDao = db.stockDao()
    )

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            return HomeViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}