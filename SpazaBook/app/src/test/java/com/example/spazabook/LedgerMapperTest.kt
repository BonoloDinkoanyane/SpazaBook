package com.example.spazabook

import com.example.spazabook.data.Models.LedgerEntry
import com.example.spazabook.data.local.entity.LedgerEntryEntity
import com.example.spazabook.data.local.entity.toDomain
import com.example.spazabook.data.local.entity.toEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class LedgerMapperTest {

    @Test
    fun nullDateAndDescription_coalesceToEmpty() {
        val entity = LedgerEntryEntity(
            id = "1", customerId = "c1", position = 0,
            date = null, description = null, amount = 12.0
        )
        val domain = entity.toDomain()
        assertEquals("", domain.date)
        assertEquals("", domain.description)
        assertEquals(12.0, domain.amount, 0.0)
    }

    @Test
    fun roundTripPreservesValuesAndOrderIndex() {
        val domain = LedgerEntry("abc", "c1", "2026-11-02", "Credit Sale", 6.0)
        val entity = domain.toEntity(position = 3)

        assertEquals(3, entity.position)
        val back = entity.toDomain()
        assertEquals(domain.id, back.id)
        assertEquals(domain.customerId, back.customerId)
        assertEquals(domain.description, back.description)
        assertEquals(domain.amount, back.amount, 0.0)
    }
}