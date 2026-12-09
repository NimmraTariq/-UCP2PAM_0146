package com.example.ucp2_ternakku.data.remote

import com.example.ucp2_ternakku.data.local.TokenManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        // Skip Authorization header for public authentication endpoints
        if (path.endsWith("/auth/login") || path.endsWith("/auth/register")) {
            return chain.proceed(originalRequest)
        }

        val token = tokenManager.getTokenBlocking()
        val requestBuilder = originalRequest.newBuilder()
        if (!token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
        }

        return chain.proceed(requestBuilder.build())
    }
}
