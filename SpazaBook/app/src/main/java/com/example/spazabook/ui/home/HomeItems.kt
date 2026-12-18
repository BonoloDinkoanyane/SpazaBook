package com.example.spazabook.ui.home

enum class AttentionStatus { OVERDUE, NEAR_LIMIT }

data class AttentionCustomer(
    val name: String,
    val detail: String,
    val amount: String,
    val status: AttentionStatus,
)

data class LowStockItem(
    val name: String,
    val leftLabel: String,
    val isOut: Boolean,
)