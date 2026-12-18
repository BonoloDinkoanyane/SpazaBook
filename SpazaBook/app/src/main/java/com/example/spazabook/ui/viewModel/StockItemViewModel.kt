package com.example.spazabook.ui.viewModel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spazabook.data.Models.AddStockRequest
import com.example.spazabook.data.Models.StockItem
import com.example.spazabook.data.repository.StockRepository
import com.example.spazabook.ui.utils.NotificationManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.spazabook.ui.utils.launchSafe

class StockItemViewModel(
    private val repo: StockRepository
) : ViewModel() {

    private val _items = MutableStateFlow<List<StockItem>>(emptyList())
    val items: StateFlow<List<StockItem>> = _items

    private val _item = MutableStateFlow<StockItem?>(null)
    val item: StateFlow<StockItem?> = _item

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun addItem(request: AddStockRequest) {
        viewModelScope.launchSafe {
            try {

                _loading.value = true

                val saved =
                    repo.createStockItem(request)

                Log.d(
                    "STOCK_SAVE",
                    "Saved: $saved"
                )

                loadItems()

            } catch (e: Exception) {

                Log.e(
                    "STOCK_SAVE",
                    "FAILED",
                    e
                )

                _error.value = e.message

            } finally {
                _loading.value = false
            }
        }
    }

    fun loadItems() {
        viewModelScope.launchSafe {
            try {
                _loading.value = true

                val items = repo.getStockItems()

                android.util.Log.d(
                    "STOCK",
                    "Loaded ${items.size} items"
                )

                _items.value = items

            } catch (e: Exception) {

                android.util.Log.e(
                    "STOCK",
                    "Load failed",
                    e
                )

                _error.value = e.message

            } finally {
                _loading.value = false
            }
        }
    }

    fun loadItem(id: String) {
        viewModelScope.launchSafe {
            try {
                _loading.value = true
                _item.value = repo.getStockItem(id)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }



    fun updateItem(
        context: Context,
        id: String,
        request: AddStockRequest
    ) {
        viewModelScope.launchSafe {
            try {
                _loading.value = true
                repo.updateStockItem(id, request)

                // Trigger stock notification logic internally when stock is updated
                NotificationManager.checkStockLogic(
                    context = context,
                    stockId = id,
                    stockName = request.name,
                    quantity = request.quantity,
                    threshold = request.lowStockThreshold
                )

                loadItems()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }

    fun deleteItem(id: String) {
        viewModelScope.launchSafe {
            try {
                _loading.value = true
                repo.deleteStockItem(id)
                loadItems()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }
}