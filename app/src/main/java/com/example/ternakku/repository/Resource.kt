package com.example.ternakku.repository

import org.json.JSONObject

// Wrapper class untuk merepresentasikan status proses request API (diam, loading, berhasil, atau gagal)
sealed class Resource<out T> {
    data object Idle : Resource<Nothing>()
    data object Loading : Resource<Nothing>()
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val message: String, val code: Int? = null) : Resource<Nothing>()
}

// Fungsi untuk mengekstrak pesan error dari respons JSON backend (field "message" atau array "errors") agar mudah dibaca pengguna
fun parseApiError(errorBody: String?, fallbackMessage: String = "Terjadi kesalahan pada server"): String {
    if (errorBody.isNullOrBlank()) return fallbackMessage
    return try {
        val json = JSONObject(errorBody)
        when {
            json.has("message") -> json.getString("message")
            json.has("errors") -> {
                val errorsArray = json.getJSONArray("errors")
                if (errorsArray.length() > 0) {
                    errorsArray.getJSONObject(0).optString("msg", fallbackMessage)
                } else {
                    fallbackMessage
                }
            }
            else -> fallbackMessage
        }
    } catch (e: Exception) {
        fallbackMessage
    }
}