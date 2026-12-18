package com.example.spazabook.data.remote

import okhttp3.Interceptor
import okhttp3.Response

// OkHttp interceptor for auth headers adapted from OkHttp documentation (Square, 2024b).
class TokenInterceptor(
    private val tokenProvider: () -> String?
) : Interceptor {

    override fun intercept(
        chain: Interceptor.Chain
    ): Response {

        val token = tokenProvider()

        android.util.Log.d(
            "AUTH",
            "Token Present = ${!token.isNullOrBlank()}"
        )

        val requestBuilder =
            chain.request().newBuilder()

        token?.let {
            requestBuilder.addHeader(
                "Authorization",
                "Bearer $it"
            )
        }

        return chain.proceed(
            requestBuilder.build()
        )
    }
}
//Square, 2024b. OkHttp interceptors. [online] Available at: https://square.github.io/okhttp/features/interceptors/ [Accessed September 2026].