package com.example.spazabook

import com.example.spazabook.data.Models.CreditSaleRequest
import com.example.spazabook.data.Models.LedgerEntry
import com.example.spazabook.data.local.dao.PendingOperationDao
import com.example.spazabook.data.local.entity.OutboxOpType
import com.example.spazabook.data.local.entity.PendingOperationEntity
import com.example.spazabook.data.remote.SpazaBookApi
import com.example.spazabook.data.sync.OutboxSyncer
import com.google.gson.Gson
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class OutboxSyncerTest {

    private val gson = Gson()

    private fun creditOp(id: Long, customerId: String, amount: Double) =
        PendingOperationEntity(
            id = id,
            opType = OutboxOpType.CREDIT_SALE.name,
            customerId = customerId,
            payloadJson = gson.toJson(CreditSaleRequest(amount, "Credit Sale")),
            createdAt = id
        )

    private fun anyLedgerEntry() = LedgerEntry("1", "c1", "2026-11-02", "Credit Sale", 6.0)

    @Test
    fun allOpsSucceed_allSyncedAndDeleted() = runBlocking {
        val api = mockk<SpazaBookApi>()
        val dao = mockk<PendingOperationDao>(relaxed = true)

        coEvery { dao.getAll() } returns listOf(creditOp(1, "c1", 6.0), creditOp(2, "c2", 12.0))
        coEvery { api.addCreditTransaction(any(), any()) } returns anyLedgerEntry()
        coEvery { dao.count() } returns 0

        val result = OutboxSyncer(api, dao, gson).syncPending()

        assertEquals(2, result.synced)
        assertEquals(0, result.dropped)
        assertEquals(0, result.remaining)
        assertFalse(result.stoppedOffline)
        coVerify(exactly = 1) { dao.delete(1) }
        coVerify(exactly = 1) { dao.delete(2) }
    }

    @Test
    fun ioExceptionMidQueue_stopsAndKeepsRows() = runBlocking {
        val api = mockk<SpazaBookApi>()
        val dao = mockk<PendingOperationDao>(relaxed = true)

        coEvery { dao.getAll() } returns listOf(creditOp(1, "c1", 6.0), creditOp(2, "c2", 12.0))
        coEvery { api.addCreditTransaction(any(), any()) } throws IOException("offline")
        coEvery { dao.count() } returns 2

        val result = OutboxSyncer(api, dao, gson).syncPending()

        assertEquals(0, result.synced)
        assertTrue(result.stoppedOffline)
        assertEquals(2, result.remaining)
        coVerify(exactly = 0) { dao.delete(any()) }
    }

    @Test
    fun serverRejection_dropsOpAndContinues() = runBlocking {
        val api = mockk<SpazaBookApi>()
        val dao = mockk<PendingOperationDao>(relaxed = true)

        coEvery { dao.getAll() } returns listOf(creditOp(1, "c1", 6.0))
        // Non-IO exception = permanent rejection → drop, don't stop.
        coEvery { api.addCreditTransaction(any(), any()) } throws RuntimeException("400 Bad Request")
        coEvery { dao.count() } returns 0

        val result = OutboxSyncer(api, dao, gson).syncPending()

        assertEquals(0, result.synced)
        assertEquals(1, result.dropped)
        assertFalse(result.stoppedOffline)
        coVerify(exactly = 1) { dao.delete(1) }
    }

    @Test
    fun emptyQueue_noWork() = runBlocking {
        val api = mockk<SpazaBookApi>()
        val dao = mockk<PendingOperationDao>(relaxed = true)
        coEvery { dao.getAll() } returns emptyList()
        coEvery { dao.count() } returns 0

        val result = OutboxSyncer(api, dao, gson).syncPending()

        assertEquals(0, result.synced)
        assertEquals(0, result.dropped)
        assertFalse(result.stoppedOffline)
    }
}