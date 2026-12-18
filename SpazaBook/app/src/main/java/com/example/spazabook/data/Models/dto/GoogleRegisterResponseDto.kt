package com.example.spazabook.data.Models.dto

data class GoogleRegisterResponseDto(
    val token: String,
    val ownerName: String,
    val email: String,
    val profileImageUrl: String?,
    val preferredLanguage: Int,
    val createdAt: String,
    val updatedAt: String
)


