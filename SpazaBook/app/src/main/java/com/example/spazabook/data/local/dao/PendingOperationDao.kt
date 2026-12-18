package com.example.spazabook.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.spazabook.data.local.entity.PendingOperationEntity

@Dao
interface PendingOperationDao {

    @Insert
    suspend fun enqueue(op: PendingOperationEntity): Long

    // Oldest first, so the queue drains in the order writes were made.
    @Query("SELECT * FROM pending_operations ORDER BY createdAt ASC")
    suspend fun getAll(): List<PendingOperationEntity>

    @Query("DELETE FROM pending_operations WHERE id = :id")
    suspend fun delete(id: Long)

    // For the sync indicator (#12): how many writes are waiting.
    @Query("SELECT COUNT(*) FROM pending_operations")
    suspend fun count(): Int
}