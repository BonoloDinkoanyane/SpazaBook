package com.example.spazabook.data.Models

data class BasketItem(
    val stockId: String,
    val name: String,
    var quantity: Int,
    val unitPrice: Double
) {
    val lineTotal: Double
        get() = quantity * unitPrice
}