package com.ironfight.server.util

import java.io.File

/** Konfigurasi runtime. Semua nilai rahasia dibaca dari env; toString tidak menampilkan secret. */
class AppConfig(
    val port: Int,
    val region: String,
    val databaseUrl: String,
    val databaseUser: String,
    val databasePassword: String,
    val redisUrl: String,
    val jwtSecret: String,
    val accessTtlMinutes: Long,
    val refreshTtlDays: Long,
    val argonIterations: Int,
    val trustProxy: Boolean
) {
    override fun toString(): String =
        "AppConfig(port=$port, region=$region, databaseUrl=${databaseUrl.substringBefore('?')}, " +
            "accessTtlMinutes=$accessTtlMinutes, refreshTtlDays=$refreshTtlDays, argonIterations=$argonIterations, " +
            "trustProxy=$trustProxy, secrets=<redacted>)"
}

object EnvConfig {
    private const val MIN_JWT_SECRET_BYTES = 32

    private val dotenvCache: Map<String, String> by lazy { readDotEnv() }

    private fun readDotEnv(file: File = File(".env")): Map<String, String> {
        if (!file.isFile) return emptyMap()
        return try {
            file.readLines()
                .map { it.trim() }
                .filter { it.isNotEmpty() && !it.startsWith("#") && it.contains("=") }
                .associate { line ->
                    val idx = line.indexOf('=')
                    val k = line.substring(0, idx).trim()
                    val v = line.substring(idx + 1).trim()
                    k to v
                }
        } catch (_: Throwable) { emptyMap() }
    }

    fun load(env: (String) -> String? = { name -> System.getenv(name) ?: System.getProperty(name) ?: dotenvCache[name] }): AppConfig {
        fun optional(name: String): String? = env(name)?.trim()?.takeIf { it.isNotEmpty() }
        fun required(name: String): String =
            optional(name) ?: throw IllegalStateException("Environment variable wajib tidak diisi: $name")
        fun intOr(name: String, default: Int): Int =
            optional(name)?.let { it.toIntOrNull() ?: throw IllegalStateException("$name harus angka") } ?: default
        fun longOr(name: String, default: Long): Long =
            optional(name)?.let { it.toLongOrNull() ?: throw IllegalStateException("$name harus angka") } ?: default

        val databaseUrl = required("DATABASE_URL")
        val databaseUser = required("DATABASE_USER")
        val databasePassword = required("DATABASE_PASSWORD")
        val region = required("REGION").uppercase()
        val jwtSecret = required("JWT_SECRET")
        val redisUrl = required("REDIS_URL")

        if (jwtSecret.toByteArray(Charsets.UTF_8).size < MIN_JWT_SECRET_BYTES) {
            throw IllegalStateException("JWT_SECRET minimal $MIN_JWT_SECRET_BYTES byte")
        }
        val argonIterations = intOr("ARGON2_ITERATIONS", 3)
        if (argonIterations < 1) throw IllegalStateException("ARGON2_ITERATIONS minimal 1")

        return AppConfig(
            port = intOr("PORT", 8080),
            region = region,
            databaseUrl = databaseUrl,
            databaseUser = databaseUser,
            databasePassword = databasePassword,
            redisUrl = redisUrl,
            jwtSecret = jwtSecret,
            accessTtlMinutes = longOr("JWT_ACCESS_TTL_MINUTES", 15),
            refreshTtlDays = longOr("JWT_REFRESH_TTL_DAYS", 30),
            argonIterations = argonIterations,
            trustProxy = optional("TRUST_PROXY")?.lowercase() == "true"
        )
    }
}
