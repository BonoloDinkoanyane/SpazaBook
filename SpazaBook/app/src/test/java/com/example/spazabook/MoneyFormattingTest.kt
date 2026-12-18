package com.example.spazabook.ui.utils

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for the asRands function.
 *
 * Formatting rules under test:
 *  - Thousands are separated with a space
 *  - No decimal places
 *  - Negative amounts keep their sign prefix
 *  - Zero is represented as 0
 */
class MoneyFormattingTest {

    @Test
    fun `zero produces single digit zero`() {
        assertEquals("0", 0.0.asRands())
    }

    @Test
    fun `whole rand under one thousand is unchanged`() {
        assertEquals("500", 500.0.asRands())
    }

    @Test
    fun `one thousand uses space as thousands separator`() {
        assertEquals("1 000", 1000.0.asRands())
    }

    @Test
    fun `four thousand eight hundred and fifteen formats correctly`() {
        assertEquals("4 815", 4815.0.asRands())
    }

    @Test
    fun `ten thousand formats with space`() {
        assertEquals("10 000", 10000.0.asRands())
    }

    @Test
    fun `one hundred thousand formats correctly`() {
        assertEquals("100 000", 100000.0.asRands())
    }

    @Test
    fun `one million formats with two spaces`() {
        assertEquals("1 000 000", 1_000_000.0.asRands())
    }

    // rounding
    @Test
    fun `49 cents rounds down`() {
        assertEquals("100", 100.49.asRands())
    }

    @Test
    fun `50 cents rounds up`() {
        assertEquals("101", 100.50.asRands())
    }

    @Test
    fun `rounding can cross thousands boundary`() {
        assertEquals("1 000", 999.50.asRands())
    }

// negative amounts
    @Test
    fun `negative amount has minus prefix`() {
        assertEquals("-200", (-200.0).asRands())
    }

    @Test
    fun `negative thousand has minus prefix with space separator`() {
        assertEquals("-1 000", (-1000.0).asRands())
    }

    @Test
    fun `negative value rounds correctly`() {
        assertEquals("-101", (-100.50).asRands())
    }
}
