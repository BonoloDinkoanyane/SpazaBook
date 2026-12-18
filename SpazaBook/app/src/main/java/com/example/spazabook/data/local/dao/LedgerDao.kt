package com.example.spazabook.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.spazabook.data.local.entity.LedgerEntryEntity

@Dao
interface LedgerDao {

    @Query("SELECT * FROM ledger_entries WHERE customerId = :customerId ORDER BY position ASC")
    suspend fun getForCustomer(customerId: String): List<LedgerEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entries: List<LedgerEntryEntity>)

    @Query("DELETE FROM ledger_entries WHERE customerId = :customerId")
    suspend fun clearForCustomer(customerId: String)

    // Replace this customer's cached ledger in one transaction.
    @Transaction
    suspend fun replaceForCustomer(customerId: String, entries: List<LedgerEntryEntity>) {
        clearForCustomer(customerId)
        upsertAll(entries)
    }
}