package com.example.baliklagi.data.remote

import com.example.baliklagi.data.local.TokenManager
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class AuthInterceptor(
    private val tokenManager: TokenManager
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val path = original.url.encodedPath

        val isPublicAuth = path.endsWith("/auth/login") ||
                path.endsWith("/auth/register") ||
                path.endsWith("/auth/refresh-token")

        val accessToken = tokenManager.getAccessToken()
        val requestBuilder = original.newBuilder()
        if (!isPublicAuth && !accessToken.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $accessToken")
        }
        return chain.proceed(requestBuilder.build())
    }
}

class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val refreshApi: BalikLagiApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        if (path.endsWith("/auth/login") || path.endsWith("/auth/refresh-token")) {
            return null
        }
        // Cegah infinite loop jika sudah dicoba ulang 2 kali
        if (responseCount(response) >= 2) {
            tokenManager.clearSession()
            return null
        }

        val refreshToken = tokenManager.getRefreshToken() ?: return null

        synchronized(this) {
            val currentToken = tokenManager.getAccessToken()
            val reqToken = response.request.header("Authorization")?.removePrefix("Bearer ")
            if (!currentToken.isNullOrBlank() && currentToken != reqToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentToken")
                    .build()
            }

            val refreshResponse = runCatching {
                refreshApi.refreshTokenSync(RefreshTokenRequest(refreshToken)).execute()
            }.getOrNull()

            val newAccessToken = refreshResponse?.body()?.data?.accessToken
            return if (refreshResponse?.isSuccessful == true && !newAccessToken.isNullOrBlank()) {
                tokenManager.updateAccessToken(newAccessToken)
                response.request.newBuilder()
                    .header("Authorization", "Bearer $newAccessToken")
                    .build()
            } else {
                tokenManager.clearSession()
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var result = 1
        var prior = response.priorResponse
        while (prior != null) {
            result++
            prior = prior.priorResponse
        }
        return result
    }
}