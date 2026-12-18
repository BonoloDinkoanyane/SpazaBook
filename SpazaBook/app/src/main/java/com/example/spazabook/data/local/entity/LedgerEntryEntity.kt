package com.example.spazabook.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.spazabook.data.Models.LedgerEntry

// NOTE: the ledger API returns `createdAt` (not `date`) and a null `description`
// for repayments, so LedgerEntry.date/description are actually null at runtime
// despite their non-null type. The cache columns must therefore be nullable.
@Entity(tableName = "ledger_entries")
data class LedgerEntryEntity(
    @PrimaryKey val id: String,
    val customerId: String,
    val position: Int,
    val date: String?,
    val description: String?,
    val amount: Double
)

fun LedgerEntry.toEntity(position: Int): LedgerEntryEntity = LedgerEntryEntity(
    id = id,
    customerId = customerId,
    position = position,
    date = date,
    description = description,
    amount = amount
)

fun LedgerEntryEntity.toDomain(): LedgerEntry = LedgerEntry(
    id = id,
    customerId = customerId,
    date = date ?: "",
    description = description ?: "",
    amount = amount
)