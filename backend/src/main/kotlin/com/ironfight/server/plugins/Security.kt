package com.ironfight.server.plugins

import com.ironfight.server.auth.AuthPrincipal
import com.ironfight.server.auth.JwtConfig
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.header

private const val BEARER_PREFIX = "Bearer "

/** Membaca dan memverifikasi access token dari header Authorization: Bearer <token>. */
fun ApplicationCall.requireAuth(jwt: JwtConfig): AuthPrincipal {
    val header = request.header(HttpHeaders.Authorization)
        ?: throw ApiException(HttpStatusCode.Unauthorized, "missing_token", "Authorization header wajib diisi")
    if (!header.startsWith(BEARER_PREFIX)) {
        throw ApiException(HttpStatusCode.Unauthorized, "invalid_token", "Format Authorization harus Bearer")
    }
    val token = header.removePrefix(BEARER_PREFIX).trim()
    return jwt.verifyAccessToken(token)
        ?: throw ApiException(HttpStatusCode.Unauthorized, "invalid_token", "Access token tidak valid atau kedaluwarsa")
}
