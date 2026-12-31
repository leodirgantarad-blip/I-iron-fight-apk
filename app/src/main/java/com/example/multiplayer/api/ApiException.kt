package com.example.multiplayer.api

import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import java.io.IOException
import kotlinx.coroutines.CancellationException

/**
 * Error dari API. [errorCode] = field "error" dari backend (mis. "username_taken"),
 * [httpStatus] = 0 kalau gagal sebelum ada response (network).
 */
class ApiException(
    val errorCode: String,
    override val message: String,
    val httpStatus: Int
) : Exception(message)

/** Melempar [ApiException] kalau status bukan 2xx; body error diparse lewat [parseErrorResponse]. */
internal suspend fun ensureSuccess(response: HttpResponse) {
    val status = response.status.value
    if (status in 200..299) return
    throw parseErrorResponse(response)
}

/** Parse body error {"error","message"}; kalau body tidak valid, pakai fallback generik. */
internal suspend fun parseErrorResponse(response: HttpResponse): ApiException {
    val status = response.status.value
    val parsed: ApiError? = try {
        ApiClient.json.decodeFromString(ApiError.serializer(), response.bodyAsText())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }
    val code = parsed?.error?.takeIf { it.isNotBlank() } ?: fallbackCode(status)
    val message = parsed?.message?.takeIf { it.isNotBlank() } ?: fallbackMessage(status)
    return ApiException(code, message, status)
}

private fun fallbackCode(status: Int): String = when (status) {
    401 -> "unauthorized"
    403 -> "forbidden"
    404 -> "not_found"
    429 -> "rate_limited"
    in 500..599 -> "server_error"
    else -> "http_$status"
}

private fun fallbackMessage(status: Int): String = when (status) {
    429 -> "Terlalu banyak percobaan. Coba lagi nanti."
    in 500..599 -> "Server sedang bermasalah. Coba lagi nanti."
    else -> "Permintaan gagal (HTTP $status)."
}

/** Bungkus block API jadi Result; CancellationException tetap dilempar ulang. */
internal suspend fun <T> apiCall(block: suspend () -> T): Result<T> {
    return try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e.toApiException())
    }
}

/** Ubah throwable apa pun jadi [ApiException]. Error jaringan -> errorCode "network_error". */
internal fun Throwable?.toApiException(): ApiException = when (this) {
    null -> ApiException("unknown_error", "Terjadi kesalahan. Coba lagi.", 0)
    is ApiException -> this
    is IOException, is HttpRequestTimeoutException -> ApiException(
        "network_error",
        "Tidak bisa konek ke server. Cek koneksi internet.",
        0
    )
    else -> ApiException("unknown_error", "Terjadi kesalahan. Coba lagi.", 0)
}

/** Pesan untuk UI (Bahasa Indonesia), dipetakan dari errorCode backend. */
fun Throwable?.toUiMessage(): String {
    val e = toApiException()
    return when (e.errorCode) {
        "username_taken" -> "Username sudah dipakai"
        "invalid_credentials" -> "Username atau password salah"
        "account_banned" -> "Akun ini sedang diblokir"
        "rate_limited" -> "Terlalu banyak percobaan. Tunggu sebentar lalu coba lagi."
        "validation_error" -> "Username atau password tidak valid"
        "invalid_refresh_token", "invalid_token", "unauthorized" -> "Sesi habis. Silakan login ulang."
        "network_error" -> "Tidak bisa konek ke server. Cek koneksi internet."
        else -> if (e.httpStatus >= 500) "Server sedang bermasalah. Coba lagi nanti." else "Terjadi kesalahan. Coba lagi."
    }
}
