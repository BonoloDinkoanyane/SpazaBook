package com.example.spazabook.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.View.GONE
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.spazabook.R
import com.example.spazabook.data.Models.GoogleLoginRequest
import com.example.spazabook.data.Models.GoogleAuthResponse
import com.example.spazabook.data.remote.RetrofitClient
import com.example.spazabook.databinding.ActivityLoginBinding
import com.example.spazabook.ui.MainActivity
import com.example.spazabook.ui.utils.BiometricHelper
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var googleClient: GoogleSignInClient
    private lateinit var binding: ActivityLoginBinding
    private val prefs by lazy {
        getSharedPreferences(
            "security",
            MODE_PRIVATE
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupGoogle()
        val biometricEnabled =
            prefs.getBoolean(
                "biometric_enabled",
                false
            )

        val biometricRequired =
            prefs.getBoolean(
                "biometric_required",
                false
            )

        val loggedInBefore =
            prefs.getBoolean(
                "logged_in_before",
                false
            )
        binding.btnBiometricLogin.visibility =
            if (biometricEnabled && loggedInBefore)
                View.VISIBLE
            else
                View.GONE

        binding.signInButton.visibility =
            if (
                biometricEnabled &&
                biometricRequired &&
                loggedInBefore
            )
                View.GONE
            else
                View.VISIBLE
        if (
            biometricEnabled &&
            biometricRequired &&
            loggedInBefore &&
            FirebaseAuth.getInstance().currentUser != null
        ) {
            binding.btnBiometricLogin
                .setOnClickListener {
                    BiometricHelper.authenticate(this) {

                        startActivity(
                            Intent(
                                this,
                                MainActivity::class.java
                            )
                        )

                        finish()
                    }
                }
            return
        }


        binding.signInButton.setOnClickListener {
            startGoogleLogin()
        }
        binding.btnBiometricLogin
            .setOnClickListener {

                BiometricHelper.authenticate(this) {

                    startActivity(
                        Intent(
                            this,
                            MainActivity::class.java
                        )
                    )

                    finish()
                }
            }
    }

    // -----------------------------
    // GOOGLE SIGN-IN SETUP
    // -----------------------------
    private fun setupGoogle() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        googleClient = GoogleSignIn.getClient(this, gso)
    }

    private fun startGoogleLogin() {
        googleLoginLauncher.launch(googleClient.signInIntent)
    }

    // -----------------------------
    // GOOGLE SIGN-IN RESULT HANDLER
    // -----------------------------
    private val googleLoginLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)

            Log.d("GOOGLE_TASK", "Task success: ${task.isSuccessful}")

            if (!task.isSuccessful) {
                Log.e("GOOGLE_ERROR", task.exception?.message ?: "Unknown Google Sign-In error")
                return@registerForActivityResult
            }

            val account = task.result

            Log.d("GOOGLE_ACCOUNT", account.toString())
            Log.d("GOOGLE_EMAIL", account.email ?: "NO EMAIL")

            val googleIdToken = account.idToken

            if (googleIdToken == null) {
                Log.e("GOOGLE_ID_TOKEN", "ID token is NULL")
                return@registerForActivityResult
            }

            Log.d("GOOGLE_RAW_TOKEN", googleIdToken)

            //  Convert Google OAuth token → Firebase ID token
            val credential = GoogleAuthProvider.getCredential(googleIdToken, null)

            FirebaseAuth.getInstance().signInWithCredential(credential)
                .addOnSuccessListener { authResult ->
                    authResult.user?.getIdToken(true)
                        ?.addOnSuccessListener { firebaseToken ->
                            val realIdToken = firebaseToken.token

                            Log.d("TOKEN_DEBUG", "FIREBASE ID TOKEN: $realIdToken")

                            //  Send Firebase ID token to backend
                            authenticateWithBackend(realIdToken!!)
                        }
                }
                .addOnFailureListener {
                    Log.e("GOOGLE_FIREBASE_ERROR", "Firebase sign-in failed", it)
                }
        }

    // -----------------------------
    // BACKEND AUTHENTICATION
    // -----------------------------
    private fun authenticateWithBackend(idToken: String) {
        lifecycleScope.launch {
            try {
                Log.d("BACKEND_AUTH", "Sending token to backend...")

                val response: GoogleAuthResponse = RetrofitClient.api.authenticateWithGoogle(
                    GoogleLoginRequest(idToken)
                )



                saveToken(response.token)

                    prefs.edit()
                    .putBoolean(
                        "logged_in_before",
                        true
                    )
                    .apply()
                navigateToMain(response.ownerId)

            } catch (e: Exception) {
                Log.e("BACKEND_AUTH_ERROR", "Failed to authenticate with backend", e)
            }
        }
    }

    // -----------------------------
    // TOKEN STORAGE
    // -----------------------------
    private fun saveToken(token: String) {
        val prefs = getSharedPreferences("auth", MODE_PRIVATE)
        prefs.edit().putString("token", token).apply()
    }

    // -----------------------------
    // NAVIGATION
    // -----------------------------
    private fun navigateToMain(ownerId: String) {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}

