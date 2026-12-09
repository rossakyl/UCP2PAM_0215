package com.example.ternakku.network

import okhttp3.Interceptor
import okhttp3.Response

// Interceptor OkHttp untuk mencegat setiap request HTTP keluar dan menyisipkan token JWT secara otomatis
class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {
    // Fungsi utama yang otomatis dijalankan setiap kali aplikasi memanggil endpoint API
    override fun intercept(chain: Interceptor.Chain): Response {

        // Mengambil request asli yang hendak dikirim ke server
        val originalRequest = chain.request()

        // Mengambil token JWT yang tersimpan di penyimpanan lokal (TokenManager)
        val token = tokenManager.getToken()

        // Membuat builder untuk memodifikasi header dari request asli
        val requestBuilder = originalRequest.newBuilder()

        // Jika token tersedia (user sudah login), tambahkan header Authorization Bearer JWT
        if (!token.isNullOrBlank()) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }

        // Melanjutkan pengiriman request yang sudah diperbarui ke server dan mengembalikan responsnya
        return chain.proceed(requestBuilder.build())
    }
}