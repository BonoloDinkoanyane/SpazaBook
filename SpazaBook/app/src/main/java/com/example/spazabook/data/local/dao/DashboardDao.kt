package com.example.spazabook.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.spazabook.data.local.entity.DashboardEntity

@Dao
interface DashboardDao {

    @Query("SELECT * FROM dashboard WHERE id = :id")
    suspend fun get(id: Int): DashboardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(dashboard: DashboardEntity)

    @Query("DELETE FROM dashboard")
    suspend fun clear()
}