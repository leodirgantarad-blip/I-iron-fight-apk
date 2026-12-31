package com.ironfight.server

import com.ironfight.server.auth.AuthService
import com.ironfight.server.auth.JwtConfig
import com.ironfight.server.auth.PasswordHasher
import com.ironfight.server.db.initDatabase
import com.ironfight.server.plugins.configureSerialization
import com.ironfight.server.plugins.configureStatusPages
import com.ironfight.server.plugins.configureRouting
import com.ironfight.server.plugins.AppServices
import com.ironfight.server.util.EnvConfig
import com.ironfight.server.util.RateLimiter
import com.ironfight.server.util.RedisStore
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationStopped
import io.ktor.server.application.install
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.netty.EngineMain
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import java.time.Duration
import org.slf4j.LoggerFactory

private val logger = LoggerFactory.getLogger("com.ironfight.server.Application")

fun main(args: Array<String>) {
    val config = EnvConfig.load()
    embeddedServer(Netty, port = config.port, host = "0.0.0.0") {
        module()
    }.start(wait = true)
}

/** Dipanggil oleh Ktor lewat application.conf (ktor.application.modules). */
fun Application.module() {
    // Fail fast: EnvConfig melempar kalau variabel wajib kosong atau JWT_SECRET terlalu pendek.
    val config = EnvConfig.load()
    logger.info("Memulai IRON FIGHT backend region=${config.region} port=${config.port}")

    val dataSource = initDatabase(config)
    val redis = RedisStore(config.redisUrl)
    monitor.subscribe(ApplicationStopped) {
        redis.close()
        dataSource.close()
    }

    val jwt = JwtConfig(
        secret = config.jwtSecret.toByteArray(Charsets.UTF_8),
        accessTtl = Duration.ofMinutes(config.accessTtlMinutes)
    )
    val hasher = PasswordHasher(iterations = config.argonIterations)
    val auth = AuthService(
        jwt = jwt,
        hasher = hasher,
        redis = redis,
        refreshTtl = Duration.ofDays(config.refreshTtlDays)
    )
    val services = AppServices(
        config = config,
        auth = auth,
        jwt = jwt,
        limiter = RateLimiter(redis)
    )

    install(CallLogging)
    configureSerialization()
    configureStatusPages()
    configureRouting(services)
}
