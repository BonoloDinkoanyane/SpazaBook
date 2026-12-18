package com.example.spazabook.data.sync

import android.util.Log
import com.example.spazabook.data.Models.CreditSaleRequest
import com.example.spazabook.data.Models.PaymentRequest
import com.example.spazabook.data.local.dao.PendingOperationDao
import com.example.spazabook.data.local.entity.OutboxOpType
import com.example.spazabook.data.local.entity.PendingOperationEntity
import com.example.spazabook.data.remote.SpazaBookApi
import com.google.gson.Gson
import java.io.IOException

// Outcome of one drain pass, for the sync indicator (#12) to read.
data class SyncResult(
    val synced: Int,
    val dropped: Int,
    val remaining: Int,
    val stoppedOffline: Boolean
)

// Drains the offline write queue. Replays each queued write against the API in
// FIFO order. The reconnect trigger that decides WHEN to call syncPending() is #15.
class OutboxSyncer(
    private val api: SpazaBookApi,
    private val pendingDao: PendingOperationDao,
    private val gson: Gson = Gson()
) {

    companion object {
        private const val TAG = "OutboxSyncer"
    }

    suspend fun syncPending(): SyncResult {
        val ops = pendingDao.getAll()
        var synced = 0
        var dropped = 0

        for (op in ops) {
            try {
                replay(op)
                pendingDao.delete(op.id)
                synced++
            } catch (e: IOException) {
                // Still offline. Leave this op and everything after it queued so
                // order is preserved, and stop — the next trigger will try again.
                return SyncResult(
                    synced = synced,
                    dropped = dropped,
                    remaining = pendingDao.count(),
                    stoppedOffline = true
                )
            } catch (e: Exception) {
                // Permanent rejection (HttpException) or a malformed/unknown row.
                // Replaying it will never succeed, so log and drop it rather than
                // block the queue forever. (Per decision: log-and-drop, no UI surface.)
                Log.w(TAG, "Dropping outbox op ${op.id} (${op.opType}): ${e.message}", e)
                pendingDao.delete(op.id)
                dropped++
            }
        }

        return SyncResult(
            synced = synced,
            dropped = dropped,
            remaining = pendingDao.count(),
            stoppedOffline = false
        )
    }

    private suspend fun replay(op: PendingOperationEntity) {
        when (OutboxOpType.valueOf(op.opType)) {
            OutboxOpType.CREDIT_SALE -> {
                val request = gson.fromJson(op.payloadJson, CreditSaleRequest::class.java)
                api.addCreditTransaction(op.customerId, request)
            }
            OutboxOpType.REPAYMENT -> {
                val request = gson.fromJson(op.payloadJson, PaymentRequest::class.java)
                api.addRepayment(op.customerId, request)
            }
        }
    }
}