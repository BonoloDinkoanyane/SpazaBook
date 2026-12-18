package com.example.spazabook

import com.example.spazabook.data.Models.BasketItem
import org.junit.Assert.assertEquals
import org.junit.Test

class BasketItemTest {

    @Test
    fun lineTotal_calculatesCorrectly() {

        val item = BasketItem(
            stockId = "1",
            name = "Bread",
            quantity = 4,
            unitPrice = 12.50
        )

        assertEquals(
            50.0,
            item.lineTotal,
            0.01
        )
    }

    @Test
    fun lineTotal_isZero_whenQuantityZero() {

        val item = BasketItem(
            stockId = "1",
            name = "Bread",
            quantity = 0,
            unitPrice = 12.50
        )

        assertEquals(
            0.0,
            item.lineTotal,
            0.01
        )
    }
}