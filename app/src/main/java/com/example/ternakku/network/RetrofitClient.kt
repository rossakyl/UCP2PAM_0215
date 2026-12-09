package com.example.ternakku.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// Singleton object untuk membangun dan menyediakan instance Retrofit sebagai klien HTTP utama
object RetrofitClient {
    // 10.0.2.2 adalah alamat localhost laptop dari dalam Android Emulator
    private const val BASE_URL = "http://10.0.2.2:3000/api/v1/"

    // Fungsi untuk merakit OkHttpClient dan Retrofit lalu menghasilkan implementasi ApiService
    fun createApiService(tokenManager: TokenManager): ApiService {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        // Konfigurasi HTTP client beserta middleware interceptor dan batas waktu (timeout)
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        // Membangun instance Retrofit dengan URL dasar, OkHttpClient, dan konverter JSON (Gson)
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}