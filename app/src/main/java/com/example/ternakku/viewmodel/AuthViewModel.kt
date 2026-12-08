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

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _loginState = MutableStateFlow<Resource<LoginResponse>>(Resource.Idle)
    val loginState: StateFlow<Resource<LoginResponse>> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<Resource<RegisterResponse>>(Resource.Idle)
    val registerState: StateFlow<Resource<RegisterResponse>> = _registerState.asStateFlow()

    fun isLoggedIn(): Boolean = authRepository.isLoggedIn()

    fun getUsername(): String = authRepository.getUsername()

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

    fun resetStates() {
        _loginState.value = Resource.Idle
        _registerState.value = Resource.Idle
    }

    fun logout() {
        authRepository.logout()
        resetStates()
    }

    class Factory(private val authRepository: AuthRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AuthViewModel(authRepository) as T
        }
    }
}