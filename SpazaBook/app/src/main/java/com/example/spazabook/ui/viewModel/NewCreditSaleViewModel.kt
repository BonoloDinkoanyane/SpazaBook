package com.example.spazabook.ui.viewModel

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spazabook.data.Models.AddStockRequest
import com.example.spazabook.data.Models.BasketItem
import com.example.spazabook.data.Models.CreditSaleRequest
import com.example.spazabook.data.Models.Customer
import com.example.spazabook.data.Models.StockItem
import com.example.spazabook.data.repository.CustomerRepository
import com.example.spazabook.data.repository.StockRepository
import com.example.spazabook.repository.LedgerRepository
import com.example.spazabook.ui.utils.NotificationManager
import com.example.spazabook.ui.utils.launchSafe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NewSaleUiState(
    val customer: Customer? = null,
    val catalog: List<StockItem> = emptyList(),
    val basket: List<BasketItem> = emptyList(),
    val total: Double = 0.0,
    val remainingLimit: Double = 0.0
)class NewCreditSaleViewModel(
    private val customerRepo: CustomerRepository,
    private val ledgerRepo: LedgerRepository,
    private val stockRepo: StockRepository,
    private val customerId: String
) : ViewModel() {

    private val _state = MutableStateFlow(NewSaleUiState())
    val state: StateFlow<NewSaleUiState> = _state

    fun load() {
        viewModelScope.launchSafe {

            val customer = customerRepo.getCustomer(customerId)
            val catalog = stockRepo.getStockItems()

            _state.value = _state.value.copy(
                customer = customer,
                catalog = catalog,
                remainingLimit = customer.limitRemaining
            )
        }
    }

    fun addItem(name: String) {

        val current = _state.value

        val stockItem =
            current.catalog.firstOrNull {
                it.name.equals(name, true)
            } ?: current.catalog.firstOrNull {
                it.name.contains(name, true)
            } ?: return

        val basket = current.basket.toMutableList()

        val existing =
            basket.firstOrNull {
                it.name == stockItem.name
            }

        if (existing != null) {
            existing.quantity += 1
        } else {
            basket.add(
                BasketItem(
                    stockId = stockItem.id,
                    name = stockItem.name,
                    quantity = 1,
                    unitPrice = stockItem.sellingPrice
                )
            )
        }

        recalculate(basket)
    }

    fun removeItem(item: BasketItem) {

        val basket =
            _state.value.basket.toMutableList()

        basket.remove(item)

        recalculate(basket)
    }

    fun changeQuantity(
        itemName: String,
        quantity: Int
    ) {

        val basket =
            _state.value.basket.toMutableList()

        val item =
            basket.firstOrNull {
                it.name == itemName
            } ?: return

        item.quantity = quantity

        basket.removeAll {
            it.quantity <= 0
        }

        recalculate(basket)
    }
    fun commitSale(context: Context) {

        Log.d("SALE", "commitSale started")

        viewModelScope.launchSafe {

            val current = _state.value

            current.basket.forEach { basketItem ->

                Log.d(
                    "SALE",
                    "Updating ${basketItem.name} qty=${basketItem.quantity}"
                )

                val stockItem =
                    current.catalog.firstOrNull {
                        it.id == basketItem.stockId
                    }

                if (stockItem == null) return@forEach

                if (basketItem.quantity > stockItem.quantity) {

                    return@launchSafe
                }

                val newQuantity =
                    stockItem.quantity - basketItem.quantity
                
                // Trigger stock notification check locally
                NotificationManager.checkStockLogic(
                    context,
                    stockItem.id,
                    stockItem.name,
                    newQuantity,
                    stockItem.lowStockThreshold
                )

                // Stock writes are online-only (agreed offline scope). Offline this
                // throws UnknownHostException — guard it so a sale that was already
                // queued doesn't crash the screen. The stock count will correct on
                // the next online stock refresh. Per-item so one failure doesn't
                // skip the rest of the basket.
                try {
                    stockRepo.updateStockItem(
                        stockItem.id,
                        AddStockRequest(
                            name = stockItem.name,
                            sku = stockItem.sku,
                            costPrice = stockItem.costPrice,
                            sellingPrice = stockItem.sellingPrice,
                            quantity = newQuantity,
                            category = stockItem.category,
                            lowStockThreshold = stockItem.lowStockThreshold
                        )
                    )
                } catch (e: Exception) {
                    Log.w(
                        "SALE",
                        "Stock update deferred (offline?) for ${stockItem.name}",
                        e
                    )
                }
            }

            load()
        }
    }
    private fun recalculate(
        basket: List<BasketItem>
    ) {

        val customer =
            _state.value.customer ?: return

        val total =
            basket.sumOf {
                it.lineTotal
            }

        _state.value =
            _state.value.copy(
                basket = basket,
                total = total,
                remainingLimit =
                    customer.limitRemaining - total
            )
    }

    }



