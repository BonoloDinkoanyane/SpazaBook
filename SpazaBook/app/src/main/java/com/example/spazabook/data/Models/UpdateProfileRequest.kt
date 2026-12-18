package com.example.spazabook.data.Models

data class UpdateProfileRequest(
    val displayName: String?,
    val phone: String?,
    val shopName: String?,
    val language: Int
)
