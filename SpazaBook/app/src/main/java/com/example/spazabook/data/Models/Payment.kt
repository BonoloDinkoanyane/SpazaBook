package com.example.spazabook.data.Models

data class Payment(
    val id: String,
    val customerId: String,
    val amount: Double,
    val date: String
)
