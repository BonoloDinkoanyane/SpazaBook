package com.example.spazabook

import com.example.spazabook.data.Models.StockItem
import com.example.spazabook.data.Models.StockStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class StockItemTest {

    @Test
    fun stockStatus_isOut_whenQuantityZero() {

        val item = StockItem(
            id = "1",
            name = "Bread",
            sku = "B001",
            costPrice = 10.0,
            sellingPrice = 15.0,
            quantity = 0,
            category = "Food",
            lowStockThreshold = 5
        )

        assertEquals(
            StockStatus.OUT,
            item.status
        )
    }

    @Test
    fun stockStatus_isLow_whenBelowThreshold() {

        val item = StockItem(
            id = "1",
            name = "Bread",
            sku = "B001",
            costPrice = 10.0,
            sellingPrice = 15.0,
            quantity = 3,
            category = "Food",
            lowStockThreshold = 5
        )

        assertEquals(
            StockStatus.LOW,
            item.status
        )
    }

    @Test
    fun stockStatus_isNormal_whenEnoughStock() {

        val item = StockItem(
            id = "1",
            name = "Bread",
            sku = "B001",
            costPrice = 10.0,
            sellingPrice = 15.0,
            quantity = 20,
            category = "Food",
            lowStockThreshold = 5
        )

        assertEquals(
            StockStatus.NORMAL,
            item.status
        )
    }
}
