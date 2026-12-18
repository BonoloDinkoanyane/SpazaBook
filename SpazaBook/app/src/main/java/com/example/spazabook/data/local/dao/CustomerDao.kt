package com.example.spazabook.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.spazabook.data.local.entity.CustomerEntity

@Dao
interface CustomerDao {

    @Query("SELECT * FROM customers")
    suspend fun getAll(): List<CustomerEntity>

    @Query("SELECT * FROM customers WHERE id = :id")
    suspend fun getById(id: String): CustomerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(customers: List<CustomerEntity>)

    @Query("DELETE FROM customers")
    suspend fun clear()

    // Replace the whole cache in one transaction so a refresh can't leave a
    // half-cleared / half-old list if it's interrupted.
    @Transaction
    suspend fun replaceAll(customers: List<CustomerEntity>) {
        clear()
        upsertAll(customers)
    }
}