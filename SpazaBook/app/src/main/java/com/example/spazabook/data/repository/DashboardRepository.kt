package com.example.spazabook.data.repository

import com.example.spazabook.data.local.dao.DashboardDao
import com.example.spazabook.data.local.dao.StockDao
import com.example.spazabook.data.local.entity.DashboardEntity
import com.example.spazabook.data.local.entity.toDomain
import com.example.spazabook.data.local.entity.toEntity
import com.example.spazabook.data.remote.RetrofitClient
import com.example.spazabook.data.remote.SpazaBookApi
import com.example.spazabook.data.remote.dto.DashboardResponse

class DashboardRepository(
    private val api: SpazaBookApi = RetrofitClient.api,
    private val dashboardDao: DashboardDao,
    private val stockDao: StockDao
) {

    // Read-through: fetch, cache the scalar summary, return fresh. On network
    // failure rebuild the dashboard from the cached scalar row plus the low-stock
    // list queried from the cached stock table, so the list matches cached stock.
    // Rethrow only when there is no cached dashboard row (nothing to show).
    suspend fun getDashboard(): DashboardResponse {
        return try {
            val remote = api.getDashboard()
            dashboardDao.upsert(remote.toEntity())
            remote
        } catch (e: Exception) {
            val cached = dashboardDao.get(DashboardEntity.SINGLE_ROW_ID) ?: throw e
            val lowStock = stockDao.getLowStock().map { it.toDomain() }
            cached.toDomain(lowStock)
        }
    }
}