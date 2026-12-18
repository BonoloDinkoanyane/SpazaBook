package com.example.spazabook.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // Retrofit/OkHttp client configuration adapted from Retrofit documentation (Square, 2024a).
    private const val BASE_URL = "https://spazabookapi-eag4c6hfhsdkcqaz.uaenorth-01.azurewebsites.net/"

    private var tokenProvider: () -> String? = { null }

    fun init(tokenProvider: () -> String?) {
        this.tokenProvider = tokenProvider
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(TokenInterceptor { tokenProvider() })
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
            .build()
    }

    val api: SpazaBookApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SpazaBookApi::class.java)
    }
}
//Square, 2024a. Retrofit. [online] Available at: https://square.github.io/retrofit/ [Accessed September 2026].