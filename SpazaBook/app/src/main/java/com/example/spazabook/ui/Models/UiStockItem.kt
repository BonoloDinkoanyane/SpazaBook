package com.example.spazabook.ui.Models

import com.example.spazabook.data.Models.StockItem
import com.example.spazabook.data.Models.StockStatus

data class UiStockItem(
    val id: String,
    val name: String,
    val sku: String,
    val costPrice: Double,
    val sellingPrice: Double,
    val quantity: Int,
    val category: String,
    val lowStockThreshold: Int,
    val status: StockStatus
)
fun StockItem.toUi() = UiStockItem(
    id = id,
    name = name,
    sku = sku,
    costPrice = costPrice,
    sellingPrice = sellingPrice,
    quantity = quantity,
    category = category,
    lowStockThreshold = lowStockThreshold,
    status = status
)
