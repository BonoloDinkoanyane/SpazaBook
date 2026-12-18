package com.example.spazabook.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.spazabook.data.Models.DashboardAlerts
import com.example.spazabook.data.Models.StockItem
import com.example.spazabook.data.remote.dto.DashboardResponse

// Single-row cache: the dashboard scalars only. lowStockItems is NOT stored here —
// it is rebuilt from the cached stock table at read time (see toDomain below).
@Entity(tableName = "dashboard")
data class DashboardEntity(
    @PrimaryKey val id: Int = SINGLE_ROW_ID,
    val period: String,
    val totalRepaid: Double,
    val totalCreditIssued: Double,
    val outstandingBalance: Double,
    val customerCount: Int,
    val stockCount: Int,
    val stockValue: Double,
    val shopName: String?,
    val lowStockCount: Int
) {
    companion object {
        const val SINGLE_ROW_ID = 0
    }
}

fun DashboardResponse.toEntity(): DashboardEntity = DashboardEntity(
    period = period,
    totalRepaid = totalRepaid,
    totalCreditIssued = totalCreditIssued,
    outstandingBalance = outstandingBalance,
    customerCount = customerCount,
    stockCount = stockCount,
    stockValue = stockValue,
    shopName = shopName,
    lowStockCount = alerts.lowStockCount
)

// The repository supplies lowStockItems rebuilt from the cached stock table,
// so the offline dashboard's low-stock list always matches cached stock.
fun DashboardEntity.toDomain(lowStockItems: List<StockItem>): DashboardResponse = DashboardResponse(
    period = period,
    totalRepaid = totalRepaid,
    totalCreditIssued = totalCreditIssued,
    outstandingBalance = outstandingBalance,
    customerCount = customerCount,
    stockCount = stockCount,
    stockValue = stockValue,
    lowStockItems = lowStockItems,
    shopName = shopName,
    alerts = DashboardAlerts(lowStockCount = lowStockCount)
)