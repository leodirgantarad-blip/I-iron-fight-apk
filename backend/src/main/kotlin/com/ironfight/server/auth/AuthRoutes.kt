package com.ironfight.server.auth

import com.ironfight.server.plugins.ApiException
import com.ironfight.server.plugins.requireAuth
import com.ironfight.server.util.RateLimiter
import com.ironfight.server.util.clientIp
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(val username: String, val password: String)

@Serializable
data class LoginRequest(val username: String, val password: String)

@Serializable
data class RefreshRequest(val refreshToken: String)

@Serializable
data class TokenResponse(val accountId: String, val accessToken: String, val refreshToken: String)

@Serializable
data class RotatedResponse(val accessToken: String, val refreshToken: String)

@Serializable
data class MeResponse(val accountId: String, val username: String, val createdAt: String)

private val USERNAME_PATTERN = Regex("^[a-zA-Z0-9_]{3,24}$")
private const val MIN_PASSWORD_LENGTH = 6
private const val MAX_PASSWORD_LENGTH = 128

fun validateUsername(username: String) {
    if (!USERNAME_PATTERN.matches(username)) {
        throw ApiException(HttpStatusCode.BadRequest, "invalid_username", "Username 3-24 karakter: huruf, angka, atau underscore")
    }
}

fun validatePassword(password: String) {
    if (password.length < MIN_PASSWORD_LENGTH || password.length > MAX_PASSWORD_LENGTH) {
        throw ApiException(
            HttpStatusCode.BadRequest,
            "invalid_password",
            "Password minimal $MIN_PASSWORD_LENGTH dan maksimal $MAX_PASSWORD_LENGTH karakter"
        )
    }
}

/** Rate limit per IP untuk satu endpoint. Melempar 429 jika melebihi batas. */
private suspend fun enforceIpLimit(call: ApplicationCall, limiter: RateLimiter, endpoint: String, limit: Int, trustProxy: Boolean) {
    val allowed = limiter.allow(endpoint, clientIp(call, trustProxy), limit)
    if (!allowed) {
        throw ApiException(HttpStatusCode.TooManyRequests, "rate_limited", "Terlalu banyak permintaan. Coba lagi sebentar")
    }
}

fun Route.authRoutes(auth: AuthService, jwt: JwtConfig, limiter: RateLimiter, trustProxy: Boolean) {
    route("/auth") {
        post("/register") {
            enforceIpLimit(call, limiter, "register", limit = 10, trustProxy = trustProxy)
            val req = call.receive<RegisterRequest>()
            validateUsername(req.username)
            validatePassword(req.password)
            val tokens = auth.register(req.username, req.password)
            call.respond(HttpStatusCode.Created, TokenResponse(tokens.accountId, tokens.accessToken, tokens.refreshToken))
        }

        post("/login") {
            enforceIpLimit(call, limiter, "login", limit = 30, trustProxy = trustProxy)
            val req = call.receive<LoginRequest>()
            val tokens = auth.login(req.username, req.password)
            call.respond(HttpStatusCode.OK, TokenResponse(tokens.accountId, tokens.accessToken, tokens.refreshToken))
        }

        post("/refresh") {
            enforceIpLimit(call, limiter, "refresh", limit = 60, trustProxy = trustProxy)
            val req = call.receive<RefreshRequest>()
            val rotated = auth.refresh(req.refreshToken)
            call.respond(HttpStatusCode.OK, RotatedResponse(rotated.accessToken, rotated.refreshToken))
        }

        post("/logout") {
            enforceIpLimit(call, limiter, "logout", limit = 60, trustProxy = trustProxy)
            val principal = call.requireAuth(jwt)
            auth.logout(principal.accountId)
            call.respond(HttpStatusCode.NoContent)
        }
    }
}
