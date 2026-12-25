package com.example.rigplanner_finalproject.modeldata

import kotlinx.serialization.Serializable

// ===== Request (dikirim ke backend) =====

@Serializable
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val confirmPassword: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RefreshRequest(
    val refreshToken: String
)

// ===== Response (diterima dari backend) =====

@Serializable
data class DataUser(
    val id: Int = 0,
    val name: String = "",
    val email: String = "",
    val role: String = ""
)

// data pada POST /auth/login dan /auth/refresh
@Serializable
data class DataLogin(
    val accessToken: String,
    val refreshToken: String,
    val user: DataUser
)

// ===== Model untuk UI (form) =====

data class UIStateLogin(
    val email: String = "",
    val password: String = "",
    val errors: Map<String, String> = emptyMap(),
    val pesanError: String? = null,
    val sedangProses: Boolean = false
)

data class UIStateRegister(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val errors: Map<String, String> = emptyMap(),
    val pesanError: String? = null,
    val sedangProses: Boolean = false,
    val berhasil: Boolean = false
)

fun UIStateRegister.toRegisterRequest() = RegisterRequest(
    name = name.trim(),
    email = email.trim(),
    password = password,
    confirmPassword = confirmPassword
)
