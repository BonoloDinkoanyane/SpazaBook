package com.example.spazabook

import com.example.spazabook.data.Models.BasketItem
import org.junit.Assert.assertEquals
import org.junit.Test

class CreditSaleCalculationTest {

    @Test
    fun basketTotal_calculatesCorrectly() {

        val basket = listOf(
            BasketItem("1", "Bread", 2, 15.0),
            BasketItem("2", "Milk", 1, 20.0)
        )

        val total =
            basket.sumOf { it.lineTotal }

        assertEquals(
            50.0,
            total,
            0.01
        )
    }

    @Test
    fun emptyBasket_totalIsZero() {

        val basket = emptyList<BasketItem>()

        val total =
            basket.sumOf { it.lineTotal }

        assertEquals(
            0.0,
            total,
            0.01
        )
    }
}