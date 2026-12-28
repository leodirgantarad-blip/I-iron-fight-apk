package com.ironfight.server.util

import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.origin
import io.lettuce.core.RedisClient
import io.lettuce.core.api.StatefulRedisConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Wrapper Redis (Lettuce, sync API dipanggil di Dispatchers.IO).
 * Pola INCR + EXPIRE: jendela dimulai saat hit pertama. Sederhana, bukan sliding window penuh.
 */
class RedisStore(redisUrl: String) : AutoCloseable {
    private val client: RedisClient = RedisClient.create(redisUrl)
    private val connection: StatefulRedisConnection<String, String> = client.connect()
    private val commands = connection.sync()

    /** Menaikkan counter; set TTL saat pertama kali dibuat. Mengembalikan nilai setelah increment. */
    suspend fun incrWithWindow(key: String, windowSeconds: Long): Long = withContext(Dispatchers.IO) {
        val count = commands.incr(key)
        if (count == 1L) commands.expire(key, windowSeconds)
        count
    }

    suspend fun getCount(key: String): Long = withContext(Dispatchers.IO) {
        commands.get(key)?.toLongOrNull() ?: 0L
    }

    suspend fun delete(key: String) = withContext(Dispatchers.IO) {
        commands.del(key)
        Unit
    }

    override fun close() {
        connection.close()
        client.shutdown()
    }
}

/** Rate limit per endpoint dan IP/akun: rate_limit:{endpoint}:{key}, window 60 detik. */
class RateLimiter(private val redis: RedisStore) {
    /** Mengembalikan true jika permintaan masih dalam batas. Error Redis dilempar (fail closed). */
    suspend fun allow(endpoint: String, key: String, limit: Int): Boolean {
        val count = redis.incrWithWindow("rate_limit:$endpoint:$key", WINDOW_SECONDS)
        return count <= limit
    }

    companion object {
        const val WINDOW_SECONDS = 60L
    }
}

/** IP klien. Hanya membaca X-Forwarded-For jika TRUST_PROXY=true (di belakang Nginx). */
fun clientIp(call: ApplicationCall, trustProxy: Boolean): String {
    if (trustProxy) {
        call.request.headers["X-Forwarded-For"]
            ?.split(',')
            ?.firstOrNull()
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?.let { return it }
    }
    return call.request.origin.remoteHost
}
