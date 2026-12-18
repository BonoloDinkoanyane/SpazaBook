package com.example.spazabook.ui.sync

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.spazabook.data.local.AppDatabase
import com.example.spazabook.data.remote.RetrofitClient
import com.example.spazabook.data.sync.OutboxSyncer

class SyncViewModelFactory(
    context: Context
) : ViewModelProvider.Factory {

    private val db = AppDatabase.getInstance(context)
    private val pendingDao = db.pendingOperationDao()
    private val syncer = OutboxSyncer(RetrofitClient.api, pendingDao)

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SyncViewModel::class.java)) {
            return SyncViewModel(syncer, pendingDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}