package com.example.ternakku.repository

import com.example.ternakku.model.LoginRequest
import com.example.ternakku.model.LoginResponse
import com.example.ternakku.model.RegisterRequest
import com.example.ternakku.model.RegisterResponse
import com.example.ternakku.network.ApiService
import com.example.ternakku.network.TokenManager
import java.io.IOException

// Repository untuk mengelola alur autentikasi pengguna (Login, Register, dan manajemen sesi token)
class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {

    // Mengirim kredensial login ke API, menyimpan token JWT ke TokenManager jika berhasil, dan menangani error
    suspend fun login(email: String, password: String): Resource<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(email.trim(), password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                val token = body.token
                val username = body.user?.username ?: "Peternak"
                if (!token.isNullOrBlank()) {
                    tokenManager.saveAuthData(token, username)
                    Resource.Success(body)
                } else {
                    Resource.Error("Token autentikasi tidak ditemukan dari server")
                }
            } else {
                val errorMsg = parseApiError(
                    response.errorBody()?.string(),
                    "Email atau password salah"
                )
                Resource.Error(errorMsg, response.code())
            }
        } catch (e: IOException) {
            Resource.Error("Gagal terhubung ke server. Pastikan backend berjalan.")
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Terjadi kesalahan saat login")
        }
    }

    // Mengirim data pendaftaran akun baru ke endpoint register dan memproses respons dari server
    suspend fun register(
        username: String,
        email: String,
        password: String
    ): Resource<RegisterResponse> {
        return try {
            val response = apiService.register(
                RegisterRequest(username.trim(), email.trim(), password)
            )
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!)
            } else {
                val errorMsg = parseApiError(
                    response.errorBody()?.string(),
                    "Registrasi gagal, periksa kembali data Anda"
                )
                Resource.Error(errorMsg, response.code())
            }
        } catch (e: IOException) {
            Resource.Error("Gagal terhubung ke server. Pastikan backend berjalan.")
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Terjadi kesalahan saat registrasi")
        }
    }

    // Mengecek apakah pengguna masih memiliki token login yang tersimpan
    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()

    // Mengambil username pengguna yang sedang login dari penyimpanan lokal
    fun getUsername(): String = tokenManager.getUsername()

    // Menghapus token dan data sesi dari penyimpanan lokal saat pengguna logout
    fun logout() {
        tokenManager.clearAuthData()
    }
}