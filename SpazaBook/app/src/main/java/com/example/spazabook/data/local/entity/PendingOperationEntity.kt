package com.example.spazabook.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// The two write types we queue offline (credit-sale + repayment scope).
// Stored as the enum name in a String column, so no TypeConverter is needed.
enum class OutboxOpType { CREDIT_SALE, REPAYMENT }

// Outbox: one row per write made while offline. payloadJson is the request DTO
// serialized with Gson; opType says which DTO it is and which API call to replay.
// FIFO by createdAt when draining.
@Entity(tableName = "pending_operations")
data class PendingOperationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val opType: String,
    val customerId: String,
    val payloadJson: String,
    val createdAt: Long
)