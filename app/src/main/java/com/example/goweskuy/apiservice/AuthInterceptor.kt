package com.example.goweskuy.apiservice

import com.example.goweskuy.local.SessionManager
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val sessionManager: SessionManager
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val requestAsli = chain.request()
        val jalurUrl = requestAsli.url.encodedPath

        if (
            jalurUrl.contains("/auth/login") ||
            jalurUrl.contains("/auth/register") ||
            jalurUrl.contains("/auth/refresh")
        ) {
            return chain.proceed(requestAsli)
        }

        val token = sessionManager.getAccessToken()
        val requestBaru = if (!token.isNullOrBlank()) {
            requestAsli.newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            requestAsli
        }

        return chain.proceed(requestBaru)
    }
}