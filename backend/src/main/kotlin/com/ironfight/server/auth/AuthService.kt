package com.ironfight.server.auth

import com.ironfight.server.db.AccountBansTable
import com.ironfight.server.db.AccountsTable
import com.ironfight.server.db.RefreshTokensTable
import com.ironfight.server.plugins.ApiException
import com.ironfight.server.util.RedisStore
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.greater
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.SqlExpressionBuilder.isNull
import org.jetbrains.exposed.sql.or
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Duration
import java.time.Instant
import java.util.Base64
import java.util.UUID

data class AuthTokens(val accountId: String, val accessToken: String, val refreshToken: String)
data class RotatedTokens(val accessToken: String, val refreshToken: String)
data class MeInfo(val accountId: String, val username: String, val createdAt: String)

/**
 * Logika autentikasi. Operasi DB berjalan di Dispatchers.IO lewat Exposed transaction.
 * Hash Argon2 berjalan di Dispatchers.Default.
 */
class AuthService(
    private val jwt: JwtConfig,
    private val hasher: PasswordHasher,
    private val redis: RedisStore,
    private val refreshTtl: Duration
) {
    private val random = SecureRandom()

    suspend fun register(username: String, password: String): AuthTokens {
        val passwordHash = withContext(Dispatchers.Default) { hasher.hash(password) }
        val accountId = UUID.randomUUID()
        val now = Instant.now()
        val refresh = newRefreshToken()
        val access = jwt.issueAccessToken(accountId.toString(), username, now)

        withContext(Dispatchers.IO) {
            try {
                transaction {
                    AccountsTable.insert {
                        it[AccountsTable.id] = accountId
                        it[AccountsTable.username] = username
                        it[AccountsTable.usernameLower] = username.lowercase()
                        it[AccountsTable.passwordHash] = passwordHash
                        it[AccountsTable.createdAt] = now
                        it[AccountsTable.lastLoginAt] = null
                    }
                    insertRefreshToken(accountId, refresh, now)
                }
            } catch (e: Exception) {
                // Unique index username_lower menangani perlombaan dua registrasi bersamaan.
                if (isUniqueViolation(e)) {
                    throw ApiException(HttpStatusCode.Conflict, "username_taken", "Username sudah dipakai")
                }
                throw e
            }
        }
        return AuthTokens(accountId.toString(), access, refresh)
    }

    suspend fun login(username: String, password: String): AuthTokens {
        val lower = username.lowercase()
        if (isLocked(lower)) {
            throw ApiException(HttpStatusCode.TooManyRequests, "too_many_attempts", "Terlalu banyak percobaan login. Coba lagi dalam 15 menit")
        }

        val account = withContext(Dispatchers.IO) {
            transaction {
                AccountsTable.selectAll()
                    .where { AccountsTable.usernameLower eq lower }
                    .singleOrNull()
                    ?.let { AccountRow(it[AccountsTable.id], it[AccountsTable.username], it[AccountsTable.passwordHash]) }
            }
        }
        val passwordOk = withContext(Dispatchers.Default) {
            if (account == null) {
                hasher.verify(password, hasher.dummyHash)
                false
            } else {
                hasher.verify(password, account.passwordHash)
            }
        }
        if (account == null || !passwordOk) {
            recordFailure(lower)
            throw ApiException(HttpStatusCode.Unauthorized, "invalid_credentials", "Username atau password salah")
        }

        val now = Instant.now()
        val refresh = newRefreshToken()
        withContext(Dispatchers.IO) {
            transaction {
                if (isBanned(account.id, now)) {
                    throw ApiException(HttpStatusCode.Forbidden, "account_banned", "Akun ini sedang diblokir")
                }
                AccountsTable.update({ AccountsTable.id eq account.id }) {
                    it[AccountsTable.lastLoginAt] = now
                }
                insertRefreshToken(account.id, refresh, now)
            }
        }
        redis.delete(lockoutKey(lower))
        val accountId = account.id.toString()
        return AuthTokens(accountId, jwt.issueAccessToken(accountId, account.username, now), refresh)
    }

    /** Rotasi one-time: token lama di-revoke secara atomik, token baru diterbitkan. */
    suspend fun refresh(refreshToken: String): RotatedTokens {
        val hash = sha256Hex(refreshToken)
        val now = Instant.now()
        val newRefresh = newRefreshToken()

        val (accountId, username) = withContext(Dispatchers.IO) {
            transaction {
                val token = RefreshTokensTable.selectAll()
                    .where { RefreshTokensTable.tokenHash eq hash }
                    .singleOrNull() ?: throw invalidRefresh()
                if (token[RefreshTokensTable.revokedAt] != null) throw invalidRefresh()
                if (!token[RefreshTokensTable.expiresAt].isAfter(now)) throw invalidRefresh()

                val acctId = token[RefreshTokensTable.accountId]
                val account = AccountsTable.selectAll()
                    .where { AccountsTable.id eq acctId }
                    .singleOrNull() ?: throw invalidRefresh()
                if (isBanned(acctId, now)) {
                    throw ApiException(HttpStatusCode.Forbidden, "account_banned", "Akun ini sedang diblokir")
                }

                val revoked = RefreshTokensTable.update({
                    (RefreshTokensTable.id eq token[RefreshTokensTable.id]) and RefreshTokensTable.revokedAt.isNull()
                }) {
                    it[RefreshTokensTable.revokedAt] = now
                }
                if (revoked == 0) throw invalidRefresh()

                insertRefreshToken(acctId, newRefresh, now)
                Pair(acctId.toString(), account[AccountsTable.username])
            }
        }
        return RotatedTokens(jwt.issueAccessToken(accountId, username, now), newRefresh)
    }

    /** Logout mencabut semua refresh token aktif milik akun. */
    suspend fun logout(accountId: String) {
        val id = UUID.fromString(accountId)
        withContext(Dispatchers.IO) {
            transaction {
                RefreshTokensTable.update({
                    (RefreshTokensTable.accountId eq id) and RefreshTokensTable.revokedAt.isNull()
                }) {
                    it[RefreshTokensTable.revokedAt] = Instant.now()
                }
            }
        }
    }

    suspend fun me(accountId: String): MeInfo {
        val id = UUID.fromString(accountId)
        return withContext(Dispatchers.IO) {
            transaction {
                val row = AccountsTable.selectAll()
                    .where { AccountsTable.id eq id }
                    .singleOrNull()
                    ?: throw ApiException(HttpStatusCode.Unauthorized, "invalid_token", "Akun tidak ditemukan")
                MeInfo(
                    accountId = accountId,
                    username = row[AccountsTable.username],
                    createdAt = row[AccountsTable.createdAt].toString()
                )
            }
        }
    }

    // ---- lockout: 5 kegagalan per username dalam 15 menit ----

    private suspend fun isLocked(lower: String): Boolean =
        redis.getCount(lockoutKey(lower)) >= MAX_FAILURES

    private suspend fun recordFailure(lower: String) {
        redis.incrWithWindow(lockoutKey(lower), LOCKOUT_WINDOW_SECONDS)
    }

    private fun lockoutKey(lower: String) = "login_fail:$lower"

    // ---- helper ----

    private fun insertRefreshToken(accountId: UUID, token: String, now: Instant) {
        RefreshTokensTable.insert {
            it[RefreshTokensTable.id] = UUID.randomUUID()
            it[RefreshTokensTable.accountId] = accountId
            it[RefreshTokensTable.tokenHash] = sha256Hex(token)
            it[RefreshTokensTable.expiresAt] = now.plus(refreshTtl)
            it[RefreshTokensTable.revokedAt] = null
            it[RefreshTokensTable.createdAt] = now
        }
    }

    private fun isBanned(accountId: UUID, now: Instant): Boolean =
        AccountBansTable.selectAll()
            .where {
                (AccountBansTable.accountId eq accountId) and
                    (AccountBansTable.expiresAt.isNull() or (AccountBansTable.expiresAt greater now))
            }
            .any()

    private fun newRefreshToken(): String {
        val bytes = ByteArray(REFRESH_TOKEN_BYTES).also { random.nextBytes(it) }
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    private fun invalidRefresh() =
        ApiException(HttpStatusCode.Unauthorized, "invalid_refresh_token", "Refresh token tidak valid")

    private fun isUniqueViolation(error: Throwable): Boolean {
        var current: Throwable? = error
        while (current != null) {
            if (current is java.sql.SQLException && current.sqlState == "23505") return true
            current = current.cause
        }
        return false
    }

    private data class AccountRow(val id: UUID, val username: String, val passwordHash: String)

    companion object {
        private const val MAX_FAILURES = 5L
        private const val LOCKOUT_WINDOW_SECONDS = 15L * 60L
        private const val REFRESH_TOKEN_BYTES = 32

        fun sha256Hex(value: String): String =
            MessageDigest.getInstance("SHA-256")
                .digest(value.toByteArray(Charsets.UTF_8))
                .joinToString("") { "%02x".format(it) }
    }
}
