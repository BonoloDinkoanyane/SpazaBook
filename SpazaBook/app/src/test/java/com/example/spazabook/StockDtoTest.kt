package com.example.spazabook

import com.example.spazabook.data.Models.AddStockRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StockDtoTest {

    @Test
    fun `stock request preserves product name`() {

        val request = AddStockRequest(
            name = "Bread",
            sku = "BR001",
            costPrice = 10.0,
            sellingPrice = 15.0,
            quantity = 20,
            category = "Food",
            lowStockThreshold = 5
        )

        assertEquals(
            "Bread",
            request.name
        )
    }

    @Test
    fun `stock request preserves quantity`() {

        val request = AddStockRequest(
            name = "Milk",
            sku = "ML001",
            costPrice = 15.0,
            sellingPrice = 20.0,
            quantity = 12,
            category = "Dairy",
            lowStockThreshold = 5
        )

        assertEquals(
            12,
            request.quantity
        )
    }

    @Test
    fun `selling price is greater than cost price`() {

        val request = AddStockRequest(
            name = "Bread",
            sku = "BR001",
            costPrice = 10.0,
            sellingPrice = 15.0,
            quantity = 20,
            category = "Food",
            lowStockThreshold = 5
        )

        assertTrue(
            request.sellingPrice > request.costPrice
        )
    }

    @Test
    fun `low stock threshold is preserved`() {

        val request = AddStockRequest(
            name = "Sugar",
            sku = "SG001",
            costPrice = 20.0,
            sellingPrice = 25.0,
            quantity = 50,
            category = "Grocery",
            lowStockThreshold = 10
        )

        assertEquals(
            10,
            request.lowStockThreshold
        )
    }

    @Test
    fun `category is preserved`() {

        val request = AddStockRequest(
            name = "Cola",
            sku = "CL001",
            costPrice = 8.0,
            sellingPrice = 12.0,
            quantity = 30,
            category = "Drinks",
            lowStockThreshold = 5
        )

        assertEquals(
            "Drinks",
            request.category
        )
    }
}