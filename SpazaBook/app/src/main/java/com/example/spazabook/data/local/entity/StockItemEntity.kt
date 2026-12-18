package com.example.spazabook.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.spazabook.data.Models.StockItem

@Entity(tableName = "stock_items")
data class StockItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val sku: String,
    val costPrice: Double,
    val sellingPrice: Double,
    val quantity: Int,
    val category: String,
    val lowStockThreshold: Int
)

fun StockItem.toEntity(): StockItemEntity = StockItemEntity(
    id = id,
    name = name,
    sku = sku,
    costPrice = costPrice,
    sellingPrice = sellingPrice,
    quantity = quantity,
    category = category,
    lowStockThreshold = lowStockThreshold
)

fun StockItemEntity.toDomain(): StockItem = StockItem(
    id = id,
    name = name,
    sku = sku,
    costPrice = costPrice,
    sellingPrice = sellingPrice,
    quantity = quantity,
    category = category,
    lowStockThreshold = lowStockThreshold
)