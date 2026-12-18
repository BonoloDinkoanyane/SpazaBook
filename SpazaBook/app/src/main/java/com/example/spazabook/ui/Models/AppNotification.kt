package com.example.spazabook.ui.Models

data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: Long,
    var isRead: Boolean,
    val targetType: String? = null,
    val targetId: String? = null
)
