package com.example.spazabook.ui.Models

import com.example.spazabook.data.Models.Customer
import com.example.spazabook.data.Models.RiskLevel

data class UiCustomer(
    val customerId: String,
    val name: String,
    val phoneNumber: String?,
    val address: String?,
    val creditLimit: Double,

    val paymentTermDays: Int,

    val outstanding: Double,
    val overdueDays: Int,

    val isOnHold: Boolean,
    val holdReason: String?,

    val createdAt: String,

    val risk: RiskLevel,
    val limitRemaining: Double
)

fun Customer.toUi() = UiCustomer(
    customerId = id,
    name = name,
    phoneNumber = phone,
    address = address,
    creditLimit = creditLimit,

    paymentTermDays = paymentTermDays,

    outstanding = balance,
    overdueDays = overdueDays,

    isOnHold = isOnHold,
    holdReason = holdReason,

    createdAt = createdAt,

    risk = risk,
    limitRemaining = limitRemaining
)
