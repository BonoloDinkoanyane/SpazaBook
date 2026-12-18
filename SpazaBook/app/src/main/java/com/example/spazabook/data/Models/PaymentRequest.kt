package com.example.spazabook.data.Models

data class PaymentRequest(
    val customerId: String,
    val amount: Double,
    val date: String
)
