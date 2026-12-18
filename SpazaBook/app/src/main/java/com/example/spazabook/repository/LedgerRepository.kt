package com.example.spazabook.repository

import com.example.spazabook.data.Models.LedgerEntry
import com.example.spazabook.data.local.dao.LedgerDao
import com.example.spazabook.data.local.entity.toDomain
import com.example.spazabook.data.local.entity.toEntity
import com.example.spazabook.data.remote.SpazaBookApi

class LedgerRepository(
    private val api: SpazaBookApi,
    private val ledgerDao: LedgerDao
) {

    // Read-through per customer: fetch, cache (preserving order), return; on
    // network failure serve the cached ledger. Rethrow only if nothing is cached.
    suspend fun getLedgerFor(customerId: String): List<LedgerEntry> {
        return try {
            val remote = api.getLedger(customerId)
            ledgerDao.replaceForCustomer(
                customerId,
                remote.mapIndexed { index, entry -> entry.toEntity(index) }
            )
            remote
        } catch (e: Exception) {
            val cached = ledgerDao.getForCustomer(customerId)
            if (cached.isNotEmpty()) cached.map { it.toDomain() } else throw e
        }
    }
}