package com.example.baliklagi.data.remote

import android.content.Context
import com.example.baliklagi.data.local.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // GANTI dengan Production URL Vercel kamu (WAJIB diakhiri "/api/")
    private const val BASE_URL = "https://GANTI-PRODUCTION-URL-VERCEL-KAMU.vercel.app/api/"

    @Volatile
    private var apiService: BalikLagiApiService? = null

    fun getApiService(context: Context): BalikLagiApiService {
        return apiService ?: synchronized(this) {
            val tokenManager = TokenManager(context)
            val logger = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }

            // Client polos khusus untuk endpoint refresh-token (mencegah loop)
            val plainClient = OkHttpClient.Builder()
                .addInterceptor(logger)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()

            val refreshApi = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(plainClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(BalikLagiApiService::class.java)

            // Client utama dengan Bearer interceptor + auto-refresh authenticator
            val mainClient = OkHttpClient.Builder()
                .addInterceptor(AuthInterceptor(tokenManager))
                .authenticator(TokenAuthenticator(tokenManager, refreshApi))
                .addInterceptor(logger)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()

            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(mainClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(BalikLagiApiService::class.java)
                .also { apiService = it }
        }
    }
}