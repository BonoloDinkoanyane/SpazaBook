package com.example.spazabook.data.sync

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.util.Log
import com.example.spazabook.data.local.AppDatabase
import com.example.spazabook.data.remote.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex

// Watches connectivity and drains the offline write queue the moment the network
// returns (#15). Registered once for the app's lifetime from SpazaBookApplication.
class ReconnectSyncManager(private val appContext: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val syncLock = Mutex()

    private val syncer by lazy {
        OutboxSyncer(
            RetrofitClient.api,
            AppDatabase.getInstance(appContext).pendingOperationDao()
        )
    }

    fun start() {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE)
                as? ConnectivityManager ?: return
        try {
            // onAvailable also fires at startup if already online, so any writes
            // left queued from a previous offline session get drained too.
            cm.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    drain()
                }
            })
        } catch (e: Exception) {
            Log.e("ReconnectSync", "Failed to register network callback", e)
        }
    }

    private fun drain() {
        scope.launch {
            // Skip if a drain is already running (network can flip rapidly between
            // wifi/cellular, firing onAvailable several times).
            if (!syncLock.tryLock()) return@launch
            try {
                val result = syncer.syncPending()
                Log.d(
                    "ReconnectSync",
                    "Auto-sync on reconnect: synced=${result.synced} " +
                            "dropped=${result.dropped} remaining=${result.remaining}"
                )
            } catch (e: Exception) {
                Log.e("ReconnectSync", "Auto-sync failed", e)
            } finally {
                syncLock.unlock()
            }
        }
    }
}