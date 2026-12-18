package com.example.spazabook

import org.junit.Assert.assertEquals
import org.junit.Test

class StockReductionTest {

    @Test
    fun stock_reducedBySoldQuantity() {

        val currentQuantity = 10
        val soldQuantity = 3

        val newQuantity =
            currentQuantity - soldQuantity

        assertEquals(
            7,
            newQuantity
        )
    }

    @Test
    fun stock_cannotGoNegative() {

        val currentQuantity = 2
        val soldQuantity = 5

        val newQuantity =
            (currentQuantity - soldQuantity)
                .coerceAtLeast(0)

        assertEquals(
            0,
            newQuantity
        )
    }
}