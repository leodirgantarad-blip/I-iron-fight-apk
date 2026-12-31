package com.example.multiplayer.api

/**
 * Gabungan AuthApi + TokenStorage. Semua fungsi suspend.
 */
class AuthRepository(
    private val api: AuthApi,
    private val tokens: TokenStorage
) {

    suspend fun loginAndSave(username: String, password: String): Result<AuthResponse> {
        val result = api.login(username, password)
        val ok = result.getOrNull()
        if (ok != null) {
            tokens.save(ok.accessToken, ok.refreshToken, username, ok.accountId)
        }
        return result
    }

    suspend fun registerAndSave(username: String, password: String): Result<AuthResponse> {
        val result = api.register(username, password)
        val ok = result.getOrNull()
        if (ok != null) {
            tokens.save(ok.accessToken, ok.refreshToken, username, ok.accountId)
        }
        return result
    }

    /**
     * Auto-login saat WELCOME dibuka.
     * - null            : tidak ada sesi tersimpan, atau sesi sudah habis (token dihapus).
     * - success         : token valid, berisi data akun.
     * - failure         : gagal jaringan / server; token TIDAK dihapus supaya bisa dicoba lagi.
     */
    suspend fun tryAutoLogin(): Result<MeResponse>? {
        val access = tokens.getAccessToken() ?: return null

        val first = api.me(access)
        if (first.isSuccess) return first
        val firstError = first.exceptionOrNull().toApiException()
        if (firstError.httpStatus != 401) return first

        // Access token kedaluwarsa -> refresh (rotasi), lalu coba /me sekali lagi.
        val refreshed = refreshIfNeeded()
        if (refreshed.isFailure) {
            val refreshError = refreshed.exceptionOrNull().toApiException()
            return if (refreshError.httpStatus == 401) null else Result.failure(refreshError)
        }

        val newAccess = tokens.getAccessToken() ?: return null
        val retry = api.me(newAccess)
        if (retry.isFailure && retry.exceptionOrNull().toApiException().httpStatus == 401) {
            tokens.clear()
            return null
        }
        return retry
    }

    /**
     * Tukar refresh token dengan pasangan token baru (refresh lama langsung revoked di server).
     * Refresh ditolak 401 -> token lokal dihapus.
     */
    suspend fun refreshIfNeeded(): Result<Unit> {
        val refreshToken = tokens.getRefreshToken()
            ?: return Result.failure(ApiException("no_session", "Sesi tidak ditemukan.", 401))

        val result = api.refresh(refreshToken)
        val ok = result.getOrNull()
        if (ok != null) {
            tokens.save(ok.accessToken, ok.refreshToken, null, null)
            return Result.success(Unit)
        }

        val error = result.exceptionOrNull().toApiException()
        if (error.httpStatus == 401) tokens.clear()
        return Result.failure(error)
    }

    /** Best-effort: error dari /auth/logout diabaikan, token lokal tetap dihapus. */
    suspend fun logout(): Result<Unit> {
        val access = tokens.getAccessToken()
        if (access != null) {
            api.logout(access)
        }
        tokens.clear()
        return Result.success(Unit)
    }
}
