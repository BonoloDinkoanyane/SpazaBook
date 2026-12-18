package com.example.spazabook.data.Models.dto

import com.example.spazabook.data.Models.ShopProfile

fun GoogleRegisterResponseDto.toDomain() = ShopProfile(
    ownerName = ownerName,
    ownerPhone = null,            // Google does NOT provide phone
    shopName = null,              // User will set this later
    profileImageUrl = profileImageUrl,
    preferredLanguage = preferredLanguage,
    createdAt = createdAt,
    updatedAt = updatedAt
)

