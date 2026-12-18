package com.example.spazabook.data.Models

enum class StockStatus { NORMAL, LOW, OUT }

data class StockItem(
    val id: String,
    var name: String,
    var sku: String,
    var costPrice: Double,
    var sellingPrice: Double,
    var quantity: Int,
    var category: String,
    var lowStockThreshold: Int
) {
    val status: StockStatus
        get() = when {
            quantity <= 0 -> StockStatus.OUT
            quantity <= lowStockThreshold -> StockStatus.LOW
            else -> StockStatus.NORMAL
        }
}

