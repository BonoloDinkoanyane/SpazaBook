package com.example.spazabook.repository

import com.example.spazabook.data.Models.PaymentRequest
import com.example.spazabook.data.local.dao.PendingOperationDao
import com.example.spazabook.data.local.entity.OutboxOpType
import com.example.spazabook.data.local.entity.PendingOperationEntity
import com.example.spazabook.data.remote.SpazaBookApi
import com.google.gson.Gson
import java.io.IOException

class PaymentRepository(
    private val api: SpazaBookApi,
    private val pendingDao: PendingOperationDao,
    private val gson: Gson = Gson()
) {

    // Same rule as credit sales: queue on IOException, let HttpException propagate.
    // Returns Unit now (the previous LedgerEntry return value was unused by the caller).
    suspend fun addRepayment(
        customerId: String,
        request: PaymentRequest
    ) {
        try {
            api.addRepayment(customerId, request)
        } catch (e: IOException) {
            pendingDao.enqueue(
                PendingOperationEntity(
                    opType = OutboxOpType.REPAYMENT.name,
                    customerId = customerId,
                    payloadJson = gson.toJson(request),
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }
}