package com.example.spazabook.ui.Models

import com.example.spazabook.data.Models.StockItem

data class UiBasketItem(
    val stockItemId: String,
    val name: String,
    val price: Double,
    val quantity: Int
)

fun StockItem.toBasketUi(quantity: Int) = UiBasketItem(
    stockItemId = id,
    name = name,
    price = sellingPrice,
    quantity = quantity
)
