package com.example.spazabook.repository

import com.example.spazabook.data.Models.UpdateProfileRequest
import com.example.spazabook.data.local.dao.ProfileDao
import com.example.spazabook.data.local.entity.ProfileEntity
import com.example.spazabook.data.local.entity.toDomain
import com.example.spazabook.data.local.entity.toEntity
import com.example.spazabook.data.remote.SpazaBookApi

class ShopProfileRepository(
    private val api: SpazaBookApi,
    private val profileDao: ProfileDao
) {

    // Read-through: fetch, cache, return; on network failure serve the cached
    // profile so Settings opens offline. Rethrow only if nothing is cached.
    suspend fun getShopProfile() = try {
        val remote = api.getProfile()
        profileDao.upsert(remote.toEntity())
        remote
    } catch (e: Exception) {
        profileDao.get(ProfileEntity.SINGLE_ROW_ID)?.toDomain() ?: throw e
    }

    // Online-only write (transactions-only offline scope). Offline this throws,
    // but the caller's launchSafe catches it, so no crash.
    suspend fun updateShopProfile(request: UpdateProfileRequest) =
        api.updateProfile(request)
}