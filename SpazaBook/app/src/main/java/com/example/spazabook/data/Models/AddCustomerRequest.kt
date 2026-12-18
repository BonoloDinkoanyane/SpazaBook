package com.example.spazabook.data.Models.dto

data class AddCustomerRequest(
    val name: String,
    val phone: String?,
    val address: String?,
    val creditLimit: Double,
    val paymentTermDays: Int
)