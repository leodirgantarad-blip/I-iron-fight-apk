package com.ironfight.server.world

import com.ironfight.server.auth.JwtConfig
import io.ktor.http.HttpHeaders
import io.ktor.server.routing.Route
import io.ktor.server.websocket.DefaultWebSocketServerSession
import io.ktor.server.websocket.webSocket
import io.ktor.websocket.CloseReason
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import org.slf4j.LoggerFactory

private val log = LoggerFactory.getLogger("com.ironfight.server.world.WorldRoutes")

private const val CHAT_MAX_LEN = 300
private const val CHAT_WINDOW_MS = 5_000L
private const val CHAT_MAX_IN_WINDOW = 3

/**
 * WS /world. Token diverifikasi sekali saat koneksi dibuka.
 * Utama: header `Authorization: Bearer <jwt>`. Fallback untuk client lama: query `?token=<jwt>`.
 */
fun Route.worldRoutes(jwt: JwtConfig) {
    webSocket("/world") {
        worldSession(jwt)
    }
}

internal suspend fun DefaultWebSocketServerSession.worldSession(jwt: JwtConfig) {
    val token = bearerToken(call.request.headers[HttpHeaders.Authorization])
        ?: call.request.queryParameters["token"] // fallback untuk client lama
    val principal = token?.let { jwt.verifyAccessToken(it) }
    if (principal == null) {
        log.warn("WS /world ditolak: token tidak valid")
        outgoing.send(Frame.Text(encodeServer(ErrorMessage("invalid_token", "Token tidak valid atau kedaluwarsa"))))
        outgoing.send(Frame.Close(CloseReason(CloseReason.Codes.VIOLATED_POLICY, "unauthorized")))
        return
    }

    WorldHub.ensureTicker()

    val session = Session(
        userId = principal.accountId,
        name = principal.username,
        outChannel = Channel(OUTBOUND_BUFFER)
    )

    // Pompa keluar: satu-satunya tempat yang menulis frame ke socket.
    val pump = launch {
        try {
            for (text in session.outChannel) outgoing.send(Frame.Text(text))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            log.debug("pompa keluar berhenti userId=${session.userId}")
        }
    }

    try {
        for (frame in incoming) {
            if (frame !is Frame.Text) continue
            if (!handleFrame(session, frame.readText())) break
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        log.warn("koneksi WS error userId=${session.userId}: ${e::class.simpleName}")
    } finally {
        WorldHub.leave(session)
        session.outChannel.close()
        pump.cancel()
    }
}

/** "Bearer <jwt>" -> <jwt>. Null jika header kosong atau bukan Bearer. */
private fun bearerToken(header: String?): String? {
    if (header == null || !header.startsWith("Bearer ", ignoreCase = true)) return null
    return header.substring(7).trim().ifEmpty { null }
}

/** Mengembalikan false kalau koneksi harus ditutup. */
private fun handleFrame(session: Session, text: String): Boolean {
    val message = try {
        WorldJson.decodeFromString(ClientMessage.serializer(), text)
    } catch (e: SerializationException) {
        return rejectInvalid(session, "parse error")
    } catch (e: IllegalArgumentException) {
        return rejectInvalid(session, "argumen tidak valid")
    }

    return when (message) {
        is JoinRequest -> onJoin(session, message.zoneId)
        is MoveRequest -> {
            if (WorldHub.zoneOf(session) != null) {
                WorldHub.updatePos(session, message.x, message.y, message.facing, message.anim)
            }
            true
        }
        is ChatRequest -> onChat(session, message)
        is AttackRequest -> onAttack(session, message.mobId)
        is LeaveRequest -> false
    }
}

private fun rejectInvalid(session: Session, reason: String): Boolean {
    log.warn("pesan tidak valid userId=${session.userId}: $reason")
    WorldHub.sendTo(session, ErrorMessage("invalid_message", "Pesan tidak valid"))
    return true
}

private fun onJoin(session: Session, zoneId: String): Boolean {
    if (WorldHub.zoneOf(session) != null) {
        WorldHub.sendTo(session, ErrorMessage("already_joined", "Sudah join zona"))
        return true
    }
    val zone = ZoneStore.get(zoneId)
    if (zone == null) {
        WorldHub.sendTo(session, ErrorMessage("unknown_zone", "Zona '$zoneId' tidak ditemukan"))
        return false
    }
    // Spawn di tengah tile: defaultSpawn + 0.5
    WorldHub.join(session, zone.id, zone.defaultSpawnX + 0.5, zone.defaultSpawnY + 0.5)
    return true
}

private fun onChat(session: Session, request: ChatRequest): Boolean {
    if (WorldHub.zoneOf(session) == null) return true

    if (request.channel != "LOCAL" && request.channel != "GLOBAL") {
        log.warn("channel chat tidak valid userId=${session.userId}")
        WorldHub.sendTo(session, ErrorMessage("invalid_channel", "Channel harus LOCAL atau GLOBAL"))
        return true
    }

    val text = request.text.trim().take(CHAT_MAX_LEN)
    if (text.isEmpty()) return true

    val now = System.currentTimeMillis()
    while (session.chatTimes.isNotEmpty() && now - session.chatTimes.first() > CHAT_WINDOW_MS) {
        session.chatTimes.removeFirst()
    }
    if (session.chatTimes.size >= CHAT_MAX_IN_WINDOW) {
        WorldHub.sendTo(session, ErrorMessage("rate_limited", "Terlalu sering chat, tunggu sebentar"))
        return true
    }
    session.chatTimes.addLast(now)

    val out = ServerChat(
        channel = request.channel,
        fromId = session.userId,
        fromName = session.name,
        fromLevel = session.level,
        text = text,
        ts = now / 1000
    )
    if (request.channel == "GLOBAL") {
        WorldHub.broadcastToAll(out)
    } else {
        WorldHub.broadcastToZone(WorldHub.zoneOf(session) ?: return true, out)
    }
    return true
}

private fun onAttack(session: Session, mobId: String): Boolean {
    val error = WorldHub.attack(session, mobId)
    if (error != null) WorldHub.sendTo(session, ErrorMessage(error, "Serangan ditolak: $error"))
    return true
}
