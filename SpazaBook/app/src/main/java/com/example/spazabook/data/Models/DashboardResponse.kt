package com.example.spazabook.data.remote.dto

import com.example.spazabook.data.Models.DashboardAlerts
import com.example.spazabook.data.Models.StockItem

data class DashboardResponse(
    val period: String,
    val totalRepaid: Double,
    val totalCreditIssued: Double,
    val outstandingBalance: Double,

    val customerCount: Int,

    val stockCount: Int,
    val stockValue: Double,

    val lowStockItems: List<StockItem>,

    val shopName: String?,

    val alerts: DashboardAlerts
)