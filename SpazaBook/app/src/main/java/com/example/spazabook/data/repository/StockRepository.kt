package com.example.spazabook.data.repository

import com.example.spazabook.data.Models.AddStockRequest
import com.example.spazabook.data.Models.StockItem
import com.example.spazabook.data.local.dao.StockDao
import com.example.spazabook.data.local.entity.toDomain
import com.example.spazabook.data.local.entity.toEntity
import com.example.spazabook.data.remote.SpazaBookApi

class StockRepository(
    private val api: SpazaBookApi,
    private val stockDao: StockDao
) {

    // Read-through: refresh from API and cache; on network failure fall back to
    // cached stock so the list still loads offline. Rethrow only when nothing is
    // cached, so a real error isn't hidden as an empty list.
    suspend fun getStockItems(): List<StockItem> {
        return try {
            val remote = api.getStockItems()
            stockDao.replaceAll(remote.map { it.toEntity() })
            remote
        } catch (e: Exception) {
            val cached = stockDao.getAll()
            if (cached.isNotEmpty()) cached.map { it.toDomain() } else throw e
        }
    }

    suspend fun getStockItem(id: String): StockItem {
        return try {
            val remote = api.getStockItem(id)
            stockDao.upsertAll(listOf(remote.toEntity()))
            remote
        } catch (e: Exception) {
            stockDao.getById(id)?.toDomain() ?: throw e
        }
    }

    // Writes are online-only (not in the offline-write scope). A successful write
    // is followed by a getStockItems() refresh in the ViewModel, which re-caches,
    // so there's no direct cache write here.
    suspend fun createStockItem(request: AddStockRequest): StockItem =
        api.createStockItem(request)

    suspend fun updateStockItem(id: String, request: AddStockRequest): StockItem =
        api.updateStockItem(id, request)

    suspend fun deleteStockItem(id: String) =
        api.deleteStockItem(id)
}