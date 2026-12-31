package com.ironfight.server.plugins

import com.ironfight.server.auth.AuthService
import com.ironfight.server.auth.JwtConfig
import com.ironfight.server.auth.MeResponse
import com.ironfight.server.auth.authRoutes
import com.ironfight.server.regions.regionRoutes
import com.ironfight.server.util.AppConfig
import com.ironfight.server.util.RateLimiter
import io.ktor.server.application.*
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable

/** Dependensi yang dipakai route. */
class AppServices(
    val config: AppConfig,
    val auth: AuthService,
    val jwt: JwtConfig,
    val limiter: RateLimiter
)

@Serializable
data class HealthResponse(val status: String, val region: String)

fun Application.configureRouting(services: AppServices) {
    routing {
        get("/health") {
            call.respond(HealthResponse(status = "ok", region = services.config.region))
        }
        regionRoutes(services.config.region)
        authRoutes(services.auth, services.jwt, services.limiter, services.config.trustProxy)

        // TODO M3: WebSocket realtime (di luar scope M2).
        get("/me") {
            val principal = call.requireAuth(services.jwt)
            val me = services.auth.me(principal.accountId)
            call.respond(MeResponse(me.accountId, me.username, me.createdAt))
        }
    }
}
