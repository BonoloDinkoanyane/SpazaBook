package com.example.spazabook.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.spazabook.data.Models.Customer

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String?,
    val address: String?,
    val creditLimit: Double,
    val balance: Double,
    val createdAt: String,
    val paymentTermDays: Int,
    val overdueDays: Int,
    val isOnHold: Boolean,
    val holdReason: String?
)

fun Customer.toEntity(): CustomerEntity = CustomerEntity(
    id = id,
    name = name,
    phone = phone,
    address = address,
    creditLimit = creditLimit,
    balance = balance,
    createdAt = createdAt,
    paymentTermDays = paymentTermDays,
    overdueDays = overdueDays,
    isOnHold = isOnHold,
    holdReason = holdReason
)

fun CustomerEntity.toDomain(): Customer = Customer(
    id = id,
    name = name,
    phone = phone,
    address = address,
    creditLimit = creditLimit,
    balance = balance,
    createdAt = createdAt,
    paymentTermDays = paymentTermDays,
    overdueDays = overdueDays,
    isOnHold = isOnHold,
    holdReason = holdReason
)