package com.example.multiplayer.api

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

class RegionApi(private val client: HttpClient) {

    suspend fun list(): Result<List<RegionDto>> = apiCall {
        val response = client.get("${ApiConfig.BASE_URL}/regions")
        ensureSuccess(response)
        response.body<List<RegionDto>>()
    }
}
