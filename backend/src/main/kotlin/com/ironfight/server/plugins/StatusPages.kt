package com.ironfight.server.plugins

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.path
import io.ktor.server.response.respond
import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import org.slf4j.LoggerFactory

/** Error yang aman ditampilkan ke klien: kode mesin + pesan ringkas. */
class ApiException(
    val status: HttpStatusCode,
    val code: String,
    override val message: String
) : RuntimeException(message)

@Serializable
data class ErrorBody(val error: String, val message: String)

private val logger = LoggerFactory.getLogger("com.ironfight.server.Errors")

fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<ApiException> { call, e ->
            call.respond(e.status, ErrorBody(e.code, e.message))
        }
        exception<SerializationException> { call, _ ->
            call.respond(HttpStatusCode.BadRequest, ErrorBody("bad_request", "Body JSON tidak valid"))
        }
        exception<io.ktor.server.plugins.BadRequestException> { call, _ ->
            call.respond(HttpStatusCode.BadRequest, ErrorBody("bad_request", "Permintaan tidak valid"))
        }
        exception<Throwable> { call, cause ->
            logger.error("Error pada ${call.request.path()}", cause)
            call.respond(HttpStatusCode.InternalServerError, ErrorBody("internal_error", "Terjadi kesalahan server"))
        }
    }
}
