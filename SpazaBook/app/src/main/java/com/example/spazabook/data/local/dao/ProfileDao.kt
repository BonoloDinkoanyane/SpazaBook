package com.example.spazabook.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.spazabook.data.local.entity.ProfileEntity

@Dao
interface ProfileDao {

    @Query("SELECT * FROM profile WHERE id = :id")
    suspend fun get(id: Int): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: ProfileEntity)
}