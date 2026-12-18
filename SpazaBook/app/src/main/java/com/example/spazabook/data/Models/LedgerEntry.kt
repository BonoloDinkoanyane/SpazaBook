package com.example.spazabook.data.Models

data class LedgerEntry(
    val id: String,
    val customerId: String,
    val date: String,
    val description: String,
    val amount: Double
)

