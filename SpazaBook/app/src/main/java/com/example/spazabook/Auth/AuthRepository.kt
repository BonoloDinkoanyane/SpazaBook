package com.example.spazabook.auth


import android.content.Intent
import com.example.spazabook.data.remote.NetworkResult
import com.example.spazabook.data.remote.RetrofitClient
import com.google.firebase.auth.FirebaseAuth
import com.google.android.gms.tasks.Tasks

class AuthRepository(
    private val authManager: FirebaseAuthManager
) {

    // Firebase ID-token retrieval adapted from Firebase documentation (Google, 2024a).
    private fun attachTokenToApiClient() {
        RetrofitClient.init {
            try {
                val user = FirebaseAuth.getInstance().currentUser ?: return@init null
                Tasks.await(user.getIdToken(false)).token
            } catch (e: Exception) {
                null
            }
        }
    }



    suspend fun loginWithGoogle(data: Intent): NetworkResult<Unit> {
        return try {
            authManager.handleGoogleSignIn(data)
            attachTokenToApiClient()
            NetworkResult.Success(Unit)
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "Google login failed")
        }
    }

    fun isLoggedIn(): Boolean = authManager.isLoggedIn()
    fun logout() = authManager.logout()
}
//Google, 2024b. Integrating Google Sign-In into your Android app. [online] Available at: https://developers.google.com/identity/sign-in/android/sign-in [Accessed September 2026].
