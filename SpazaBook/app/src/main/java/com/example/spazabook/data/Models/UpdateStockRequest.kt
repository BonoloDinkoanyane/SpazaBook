package com.example.spazabook.data.Models

data class UpdateStockRequest(
    val name: String,
    val sku: String,
    val costPrice: Double,
    val sellingPrice: Double,
    val quantity: Int,
    val category: String,
    val lowStockThreshold: Int
)
