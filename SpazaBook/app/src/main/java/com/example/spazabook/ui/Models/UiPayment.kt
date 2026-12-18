package com.example.spazabook.ui.Models

import com.example.spazabook.data.Models.Payment

data class UiPayment(
    val id: String,
    val customerId: String,
    val amount: Double,
    val date: String
)
fun Payment.toUi() = UiPayment(
    id = id,
    customerId = customerId,
    amount = amount,
    date = date
)


