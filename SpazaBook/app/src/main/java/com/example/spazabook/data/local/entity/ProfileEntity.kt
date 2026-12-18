package com.example.spazabook.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.spazabook.data.Models.ShopProfile

// Single-row cache (one shop profile), same pattern as DashboardEntity.
@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = SINGLE_ROW_ID,
    val ownerName: String,
    val ownerPhone: String?,
    val shopName: String?,
    val profileImageUrl: String?,
    val preferredLanguage: Int,
    val createdAt: String,
    val updatedAt: String
) {
    companion object { const val SINGLE_ROW_ID = 0 }
}

fun ShopProfile.toEntity(): ProfileEntity = ProfileEntity(
    ownerName = ownerName,
    ownerPhone = ownerPhone,
    shopName = shopName,
    profileImageUrl = profileImageUrl,
    preferredLanguage = preferredLanguage,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun ProfileEntity.toDomain(): ShopProfile = ShopProfile(
    ownerName = ownerName,
    ownerPhone = ownerPhone,
    shopName = shopName,
    profileImageUrl = profileImageUrl,
    preferredLanguage = preferredLanguage,
    createdAt = createdAt,
    updatedAt = updatedAt
)