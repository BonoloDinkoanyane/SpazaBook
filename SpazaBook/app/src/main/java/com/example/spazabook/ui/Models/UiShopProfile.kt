package com.example.spazabook.ui.Models

import com.example.spazabook.data.Models.ShopProfile



data class UiShopProfile(
    val ownerName: String?,
    val ownerPhone: String?,
    val shopName: String?,
    val profileImageUrl: String?,
    val preferredLanguage: Int
)

fun ShopProfile.toUi() = UiShopProfile(
    ownerName = ownerName ?: "New user",
    ownerPhone = ownerPhone,
    shopName = shopName,
    profileImageUrl = profileImageUrl,
    preferredLanguage = preferredLanguage
)
