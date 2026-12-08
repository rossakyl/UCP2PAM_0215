package com.example.ternakku.repository

import com.example.ternakku.model.HewanDto
import com.example.ternakku.model.HewanRequest
import com.example.ternakku.network.ApiService
import java.io.IOException

class HewanRepository(private val apiService: ApiService) {

    suspend fun getAllHewan(): Resource<List<HewanDto>> {
        return try {
            val response = apiService.getAllHewan()
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!.data ?: emptyList())
            } else if (response.code() == 401) {
                Resource.Error("Sesi berakhir (Unauthorized). Silakan login kembali.", 401)
            } else {
                val msg = parseApiError(response.errorBody()?.string(), "Gagal memuat katalog ternak")
                Resource.Error(msg, response.code())
            }
        } catch (e: IOException) {
            Resource.Error("Tidak dapat terhubung ke server API")
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Kesalahan tidak diketahui")
        }
    }

    suspend fun getHewanById(id: Int): Resource<HewanDto> {
        return try {
            val response = apiService.getHewanById(id)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Resource.Success(data)
            } else if (response.code() == 401) {
                Resource.Error("Sesi berakhir (Unauthorized). Silakan login kembali.", 401)
            } else {
                val msg = parseApiError(response.errorBody()?.string(), "Data ternak tidak ditemukan")
                Resource.Error(msg, response.code())
            }
        } catch (e: IOException) {
            Resource.Error("Tidak dapat terhubung ke server API")
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Kesalahan tidak diketahui")
        }
    }

    suspend fun createHewan(request: HewanRequest): Resource<HewanDto> {
        return try {
            val response = apiService.createHewan(request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Resource.Success(data)
            } else if (response.code() == 401) {
                Resource.Error("Sesi berakhir (Unauthorized). Silakan login kembali.", 401)
            } else {
                val msg = parseApiError(response.errorBody()?.string(), "Gagal menambahkan data ternak")
                Resource.Error(msg, response.code())
            }
        } catch (e: IOException) {
            Resource.Error("Tidak dapat terhubung ke server API")
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Kesalahan tidak diketahui")
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Resource<HewanDto> {
        return try {
            val response = apiService.updateHewan(id, request)
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Resource.Success(data)
            } else if (response.code() == 401) {
                Resource.Error("Sesi berakhir (Unauthorized). Silakan login kembali.", 401)
            } else {
                val msg = parseApiError(response.errorBody()?.string(), "Gagal memperbarui data ternak")
                Resource.Error(msg, response.code())
            }
        } catch (e: IOException) {
            Resource.Error("Tidak dapat terhubung ke server API")
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Kesalahan tidak diketahui")
        }
    }

    suspend fun deleteHewan(id: Int): Resource<String> {
        return try {
            val response = apiService.deleteHewan(id)
            if (response.isSuccessful && response.body() != null) {
                Resource.Success(response.body()!!.message)
            } else if (response.code() == 401) {
                Resource.Error("Sesi berakhir (Unauthorized). Silakan login kembali.", 401)
            } else {
                val msg = parseApiError(response.errorBody()?.string(), "Gagal menghapus data ternak")
                Resource.Error(msg, response.code())
            }
        } catch (e: IOException) {
            Resource.Error("Tidak dapat terhubung ke server API")
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Kesalahan tidak diketahui")
        }
    }
}