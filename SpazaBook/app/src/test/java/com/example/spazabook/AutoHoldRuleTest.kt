package com.example.spazabook

import com.example.spazabook.data.Models.Customer
import com.example.spazabook.data.Models.HoldReason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoHoldRuleTest {

    private fun customer(
        balance: Double,
        creditLimit: Double = 300.0,
        overdueDays: Int = 0
    ) = Customer(
        id = "c1",
        name = "Test",
        phone = null,
        address = null,
        creditLimit = creditLimit,
        balance = balance,
        createdAt = "2026-11-02",
        overdueDays = overdueDays
    )

    @Test
    fun underLimitAndNotOverdue_notHeld() {
        val c = customer(balance = 100.0)
        assertFalse(c.isAutoHeld)
        assertNull(c.autoHoldReason)
    }

    @Test
    fun overLimitOnly_heldForLimit() {
        assertEquals(HoldReason.OVER_LIMIT, customer(balance = 350.0).autoHoldReason)
    }

    @Test
    fun overdueOnly_heldForOverdue() {
        assertEquals(HoldReason.OVERDUE, customer(balance = 100.0, overdueDays = 5).autoHoldReason)
    }

    @Test
    fun overLimitAndOverdue_heldForBoth() {
        assertEquals(
            HoldReason.OVER_LIMIT_AND_OVERDUE,
            customer(balance = 350.0, overdueDays = 5).autoHoldReason
        )
    }

    @Test
    fun exactlyAtLimit_isHeld() {
        // Documents the >= choice: at the limit counts as held.
        assertEquals(HoldReason.OVER_LIMIT, customer(balance = 300.0).autoHoldReason)
    }
}