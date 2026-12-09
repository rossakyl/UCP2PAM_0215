package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ternakku.model.LoginResponse
import com.example.ternakku.model.RegisterResponse
import com.example.ternakku.repository.AuthRepository
import com.example.ternakku.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ViewModel untuk mengelola state UI, validasi input, dan alur proses Login serta Registrasi
class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    // StateFlow untuk memantau status proses login (Idle, Loading, Success, atau Error) secara reaktif di UI
    private val _loginState = MutableStateFlow<Resource<LoginResponse>>(Resource.Idle)
    val loginState: StateFlow<Resource<LoginResponse>> = _loginState.asStateFlow()

    // StateFlow untuk memantau status proses pendaftaran akun baru secara reaktif di UI
    private val _registerState = MutableStateFlow<Resource<RegisterResponse>>(Resource.Idle)
    val registerState: StateFlow<Resource<RegisterResponse>> = _registerState.asStateFlow()

    // Mengecek status apakah pengguna sudah login (memiliki token tersimpan)
    fun isLoggedIn(): Boolean = authRepository.isLoggedIn()

    // Mengambil nama pengguna yang sedang login untuk ditampilkan di halaman Katalog
    fun getUsername(): String = authRepository.getUsername()

    // Memvalidasi input kosong lalu menjalankan proses login secara asynchronous ke AuthRepository
    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = Resource.Error("Email dan password wajib diisi")
            return
        }
        viewModelScope.launch {
            _loginState.value = Resource.Loading
            _loginState.value = authRepository.login(email, password)
        }
    }

    // Memvalidasi aturan input (wajib diisi, username tanpa spasi, password min. 8 karakter) sebelum mengirim data registrasi ke API
    fun register(username: String, email: String, password: String) {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            _registerState.value = Resource.Error("Semua kolom wajib diisi")
            return
        }
        if (username.contains(" ")) {
            _registerState.value = Resource.Error("Username tidak boleh mengandung spasi")
            return
        }
        if (password.length < 8) {
            _registerState.value = Resource.Error("Password minimal 8 karakter")
            return
        }
        viewModelScope.launch {
            _registerState.value = Resource.Loading
            _registerState.value = authRepository.register(username, email, password)
        }
    }

    // Mengembalikan status login dan register ke kondisi awal (Idle) agar pesan error atau navigasi tidak terpicu ulang
    fun resetStates() {
        _loginState.value = Resource.Idle
        _registerState.value = Resource.Idle
    }

    // Menghapus sesi login pengguna dari penyimpanan lokal dan mereset state ViewModel
    fun logout() {
        authRepository.logout()
        resetStates()
    }

    // Factory untuk membuat instance AuthViewModel dengan menyuntikkan parameter AuthRepository
    class Factory(private val authRepository: AuthRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(authRepository) as T
        }
    }
}