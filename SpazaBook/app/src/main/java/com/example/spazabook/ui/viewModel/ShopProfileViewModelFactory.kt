package com.example.spazabook.ui.viewModel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.spazabook.data.local.AppDatabase
import com.example.spazabook.data.remote.RetrofitClient
import com.example.spazabook.repository.ShopProfileRepository

class ShopProfileViewModelFactory(
    context: Context
) : ViewModelProvider.Factory {

    private val repo = ShopProfileRepository(
        RetrofitClient.api,
        AppDatabase.getInstance(context).profileDao()
    )

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ShopProfileViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ShopProfileViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}