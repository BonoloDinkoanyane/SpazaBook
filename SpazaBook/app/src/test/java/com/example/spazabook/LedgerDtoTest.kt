package com.example.spazabook

import com.example.spazabook.data.Models.LedgerEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LedgerDtoTest {

    @Test
    fun `ledger entry preserves customer id`() {

        val entry = LedgerEntry(
            id = "1",
            customerId = "customer-1",
            date = "2026-09-01",
            description = "Credit Sale",
            amount = 150.0
        )

        assertEquals(
            "customer-1",
            entry.customerId
        )
    }

    @Test
    fun `ledger entry preserves transaction amount`() {

        val entry = LedgerEntry(
            id = "1",
            customerId = "customer-1",
            date = "2026-09-01",
            description = "Credit Sale",
            amount = 150.0
        )

        assertEquals(
            150.0,
            entry.amount,
            0.001
        )
    }

    @Test
    fun `ledger entry preserves description`() {

        val entry = LedgerEntry(
            id = "1",
            customerId = "customer-1",
            date = "2026-09-01",
            description = "Bread and Milk",
            amount = 75.0
        )

        assertEquals(
            "Bread and Milk",
            entry.description
        )
    }

    @Test
    fun `ledger entry stores positive credit amount`() {

        val entry = LedgerEntry(
            id = "1",
            customerId = "customer-1",
            date = "2026-09-01",
            description = "Credit Sale",
            amount = 100.0
        )

        assertTrue(
            entry.amount > 0
        )
    }

    @Test
    fun `ledger entry date is preserved`() {

        val entry = LedgerEntry(
            id = "1",
            customerId = "customer-1",
            date = "2026-09-01",
            description = "Credit Sale",
            amount = 100.0
        )

        assertEquals(
            "2026-09-01",
            entry.date
        )
    }

    @Test
    fun `ledger entries can be totalled correctly`() {

        val entries = listOf(
            LedgerEntry(
                "1",
                "customer-1",
                "2026-09-01",
                "Bread",
                100.0
            ),
            LedgerEntry(
                "2",
                "customer-1",
                "2026-09-02",
                "Milk",
                50.0
            )
        )

        val total =
            entries.sumOf { it.amount }

        assertEquals(
            150.0,
            total,
            0.001
        )
    }
}