package com.example.spazabook

import com.example.spazabook.data.Models.StockItem
import com.example.spazabook.data.local.dao.StockDao
import com.example.spazabook.data.local.entity.StockItemEntity
import com.example.spazabook.data.remote.SpazaBookApi
import com.example.spazabook.data.repository.StockRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class StockRepositoryCacheTest {

    private fun item() =
        StockItem("s1", "Chips", "SKU1", 5.0, 6.0, 10, "snacks", 5)

    private fun entity() =
        StockItemEntity("s1", "Chips", "SKU1", 5.0, 6.0, 10, "snacks", 5)

    @Test
    fun apiSuccess_cachesAndReturnsRemote() = runBlocking {
        val api = mockk<SpazaBookApi>()
        val dao = mockk<StockDao>(relaxed = true)
        coEvery { api.getStockItems() } returns listOf(item())

        val result = StockRepository(api, dao).getStockItems()

        assertEquals(1, result.size)
        assertEquals("Chips", result.first().name)
        coVerify(exactly = 1) { dao.replaceAll(any()) }
    }

    @Test
    fun apiFailsWithCache_returnsCached() = runBlocking {
        val api = mockk<SpazaBookApi>()
        val dao = mockk<StockDao>(relaxed = true)
        coEvery { api.getStockItems() } throws IOException("offline")
        coEvery { dao.getAll() } returns listOf(entity())

        val result = StockRepository(api, dao).getStockItems()

        assertEquals("Chips", result.first().name)
    }

    @Test(expected = IOException::class)
    fun apiFailsAndCacheEmpty_rethrows(): Unit = runBlocking {
        val api = mockk<SpazaBookApi>()
        val dao = mockk<StockDao>(relaxed = true)
        coEvery { api.getStockItems() } throws IOException("offline")
        coEvery { dao.getAll() } returns emptyList()

        StockRepository(api, dao).getStockItems()
    }
}