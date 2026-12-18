package com.example.spazabook.auth

import android.content.Intent
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

class FirebaseAuthManager(
    private val firebaseAuth: FirebaseAuth
) {

    /**
     * Extract Google ID token from the Google Sign-In intent.
     * Sign in to Firebase, then return the ID token for backend login/register.
     */

    // Google Sign-In → Firebase credential flow adapted from Firebase documentation (Google, 2024a).
    suspend fun handleGoogleSignIn(data: Intent): String {
        val account = GoogleSignIn.getSignedInAccountFromIntent(data).await()
        val idToken = account.idToken ?: throw Exception("No ID token!")

        // Sign in to Firebase using the Google token
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        firebaseAuth.signInWithCredential(credential).await()

        // Return the Google ID token for backend authentication
        return idToken
    }

    fun isLoggedIn(): Boolean {
        return firebaseAuth.currentUser != null
    }

    fun logout() {
        firebaseAuth.signOut()
    }
}
//Google, 2024a. Authenticate using Google on Android. [online] Available at: https://firebase.google.com/docs/auth/android/google-signin [Accessed September 2026].
