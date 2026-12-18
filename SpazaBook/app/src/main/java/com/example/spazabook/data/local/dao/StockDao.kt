package com.example.spazabook.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.spazabook.data.local.entity.StockItemEntity

@Dao
interface StockDao {

    @Query("SELECT * FROM stock_items")
    suspend fun getAll(): List<StockItemEntity>

    @Query("SELECT * FROM stock_items WHERE id = :id")
    suspend fun getById(id: String): StockItemEntity?

    // Low stock = at or below the item's own threshold (covers LOW and OUT).
    // Used to rebuild the dashboard's low-stock list offline.
    @Query("SELECT * FROM stock_items WHERE quantity <= lowStockThreshold")
    suspend fun getLowStock(): List<StockItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<StockItemEntity>)

    @Query("DELETE FROM stock_items")
    suspend fun clear()

    @Transaction
    suspend fun replaceAll(items: List<StockItemEntity>) {
        clear()
        upsertAll(items)
    }
}