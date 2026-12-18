package com.example.spazabook.ui.sync

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spazabook.data.local.dao.PendingOperationDao
import com.example.spazabook.data.sync.OutboxSyncer
import com.example.spazabook.data.sync.SyncResult
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.spazabook.ui.utils.launchSafe

data class SyncUiState(
    val pendingCount: Int = 0,
    val syncing: Boolean = false
)

class SyncViewModel(
    private val syncer: OutboxSyncer,
    private val pendingDao: PendingOperationDao
) : ViewModel() {

    private val _state = MutableStateFlow(SyncUiState())
    val state: StateFlow<SyncUiState> = _state

    // One-off outcomes for the Fragment to Toast. Buffered so emit() never drops
    // the result if the collector is momentarily re-subscribing.
    private val _results = MutableSharedFlow<SyncResult>(extraBufferCapacity = 1)
    val results: SharedFlow<SyncResult> = _results

    fun refreshCount() {
        viewModelScope.launchSafe {
            _state.value = _state.value.copy(pendingCount = pendingDao.count())
        }
    }

    fun syncNow() {
        if (_state.value.syncing) return
        viewModelScope.launchSafe {
            _state.value = _state.value.copy(syncing = true)
            val result = syncer.syncPending()
            _state.value = SyncUiState(pendingCount = result.remaining, syncing = false)
            _results.emit(result)
        }
    }
}