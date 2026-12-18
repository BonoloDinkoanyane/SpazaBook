package com.example.spazabook.data.repository

import com.example.spazabook.data.Models.CreditSaleRequest
import com.example.spazabook.data.local.dao.PendingOperationDao
import com.example.spazabook.data.local.entity.OutboxOpType
import com.example.spazabook.data.local.entity.PendingOperationEntity
import com.example.spazabook.data.remote.SpazaBookApi
import com.google.gson.Gson
import java.io.IOException

class CreditRepository(
    private val api: SpazaBookApi,
    private val pendingDao: PendingOperationDao,
    private val gson: Gson = Gson()
) {

    // Try the API. On a connectivity failure (IOException) queue the write to the
    // outbox and return normally, so the sale is recorded locally and the UI can
    // proceed. A server rejection (HttpException) is NOT caught — replaying it
    // would fail forever — so it propagates for the caller to handle.
    // NOTE: while queued, the customer's balance/ledger won't reflect this sale
    // until sync replays it. Showing a "pending" state is a #12 decision.
    suspend fun addcreditTransaction(
        customerId: String,
        amount: Double,
        description: String? = null
    ) {
        val request = CreditSaleRequest(amount = amount, description = description)
        try {
            api.addCreditTransaction(customerId, request)
        } catch (e: IOException) {
            pendingDao.enqueue(
                PendingOperationEntity(
                    opType = OutboxOpType.CREDIT_SALE.name,
                    customerId = customerId,
                    payloadJson = gson.toJson(request),
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }
}