package com.example.spazabook

import android.app.Application
import com.example.spazabook.data.remote.RetrofitClient
import com.example.spazabook.data.sync.ReconnectSyncManager
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth

class SpazaBookApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        RetrofitClient.init {
            try {
                val user = FirebaseAuth.getInstance().currentUser

                android.util.Log.d(
                    "AUTH",
                    "Firebase User = ${user?.uid}"
                )

                user?.let {
                    Tasks.await(it.getIdToken(false)).token
                }

            } catch (e: Exception) {
                null
            }
        }

        // Auto-drain the offline write queue whenever connectivity returns (#15).
        ReconnectSyncManager(this).start()
    }
}