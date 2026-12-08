package com.example.ternakku.model

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class UserDto(
    val id: String,
    val username: String,
    val email: String? = null
)

data class LoginResponse(
    val message: String,
    val token: String?,
    val user: UserDto?
)

data class RegisterResponse(
    val message: String,
    val data: UserDto?
)