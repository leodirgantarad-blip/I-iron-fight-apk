package com.example.multiplayer.api

import kotlinx.serialization.Serializable

// Password tidak pernah ditampilkan di toString() agar aman kalau tak sengaja ter-log.

@Serializable
data class RegisterRequest(val username: String, val password: String) {
    override fun toString(): String = "RegisterRequest(username=$username, password=***)"
}

@Serializable
data class LoginRequest(val username: String, val password: String) {
    override fun toString(): String = "LoginRequest(username=$username, password=***)"
}

@Serializable
data class RefreshRequest(val refreshToken: String) {
    override fun toString(): String = "RefreshRequest(refreshToken=***)"
}

@Serializable
data class AuthResponse(
    val accountId: String,
    val accessToken: String,
    val refreshToken: String
) {
    override fun toString(): String = "AuthResponse(accountId=$accountId, tokens=***)"
}

@Serializable
data class RefreshResponse(
    val accessToken: String,
    val refreshToken: String
) {
    override fun toString(): String = "RefreshResponse(tokens=***)"
}

@Serializable
data class MeResponse(
    val accountId: String,
    val username: String,
    val createdAt: String
)

@Serializable
data class RegionDto(
    val code: String,
    val name: String,
    val online: Boolean,
    val datacenter: String
)

@Serializable
data class ApiError(
    val error: String,
    val message: String = ""
)
