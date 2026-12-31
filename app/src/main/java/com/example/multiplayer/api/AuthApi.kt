package com.example.multiplayer.api

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType

/** Endpoint /auth/... dan /me. Semua suspend, hasil dibungkus Result. */
class AuthApi(private val client: HttpClient) {

    suspend fun register(username: String, password: String): Result<AuthResponse> = apiCall {
        val response = client.post("${ApiConfig.BASE_URL}/auth/register") {
            contentType(ContentType.Application.Json)
            setBody(RegisterRequest(username, password))
        }
        ensureSuccess(response)
        response.body<AuthResponse>()
    }

    suspend fun login(username: String, password: String): Result<AuthResponse> = apiCall {
        val response = client.post("${ApiConfig.BASE_URL}/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginRequest(username, password))
        }
        ensureSuccess(response)
        response.body<AuthResponse>()
    }

    /** Refresh token dirotasi: simpan accessToken DAN refreshToken yang baru. */
    suspend fun refresh(refreshToken: String): Result<RefreshResponse> = apiCall {
        val response = client.post("${ApiConfig.BASE_URL}/auth/refresh") {
            contentType(ContentType.Application.Json)
            setBody(RefreshRequest(refreshToken))
        }
        ensureSuccess(response)
        response.body<RefreshResponse>()
    }

    suspend fun logout(accessToken: String): Result<Unit> = apiCall {
        val response = client.post("${ApiConfig.BASE_URL}/auth/logout") {
            header(HttpHeaders.Authorization, "Bearer $accessToken")
        }
        ensureSuccess(response)
        Unit
    }

    suspend fun me(accessToken: String): Result<MeResponse> = apiCall {
        val response = client.get("${ApiConfig.BASE_URL}/me") {
            header(HttpHeaders.Authorization, "Bearer $accessToken")
        }
        ensureSuccess(response)
        response.body<MeResponse>()
    }
}
