package com.example.multiplayer.api

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * HttpClient singleton. Dibuat sekali (lazy) lalu dipakai ulang; jangan buat per request.
 * Tidak ada logging interceptor: body request berisi password.
 */
object ApiClient {
    internal val json: Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    private const val TIMEOUT_MS = 15_000L

    private val client: HttpClient by lazy {
        HttpClient(OkHttp) {
            expectSuccess = false
            install(ContentNegotiation) {
                json(json)
            }
            install(HttpTimeout) {
                requestTimeoutMillis = TIMEOUT_MS
                connectTimeoutMillis = TIMEOUT_MS
                socketTimeoutMillis = TIMEOUT_MS
            }
        }
    }

    fun http(): HttpClient = client
}
