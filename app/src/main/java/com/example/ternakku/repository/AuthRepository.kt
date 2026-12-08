package com.example.ternakku.repository

import com.example.ternakku.model.LoginRequest
import com.example.ternakku.model.LoginResponse
import com.example.ternakku.model.RegisterRequest
import com.example.ternakku.model.RegisterResponse
import com.example.ternakku.network.ApiService
import com.example.ternakku.network.TokenManager
import java.io.IOException

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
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

    fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()

    fun getUsername(): String = tokenManager.getUsername()

    fun logout() {
        tokenManager.clearAuthData()
    }
}