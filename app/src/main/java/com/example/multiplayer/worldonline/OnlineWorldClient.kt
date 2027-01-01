package com.example.multiplayer.worldonline

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.websocket.DefaultClientWebSocketSession
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.SendChannel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** Pesan masuk yang sudah di-decode. */
sealed class Incoming {
    data class Welcome(val yourId: String, val zoneId: String, val x: Float, val y: Float) : Incoming()
    data class PlayersSnapshot(val players: List<PlayerDto>) : Incoming()
    data class PlayerJoined(val player: PlayerDto) : Incoming()
    data class PlayerLeft(val id: String) : Incoming()
    data class PlayerUpdate(val id: String, val x: Float, val y: Float, val facing: String, val anim: String) : Incoming()
    data class Chat(
        val channel: String,
        val fromId: String,
        val fromName: String,
        val fromLevel: Int,
        val text: String,
        val ts: Long
    ) : Incoming()
    data class Error(val code: String, val message: String) : Incoming()
    data class Closed(val reason: String) : Incoming()
}

/**
 * Satu koneksi WS ke /world. Setiap connect() membuat HttpClient (OkHttp + WebSockets) sendiri,
 * ditutup saat flow berakhir atau disconnect() dipanggil.
 */
class OnlineWorldClient(
    private val baseWsUrl: String,
    private val token: String
) {
    @Volatile
    private var http: HttpClient? = null

    @Volatile
    private var session: DefaultClientWebSocketSession? = null

    /**
     * Buka koneksi, kirim `join` ke [zoneId], lalu emit setiap pesan masuk.
     * Flow selesai dengan Incoming.Closed saat koneksi berakhir.
     */
    fun connect(zoneId: String): Flow<Incoming> = channelFlow {
        val out: SendChannel<Incoming> = channel
        val client = HttpClient(OkHttp) {
            install(WebSockets) {
                pingIntervalMillis = PING_INTERVAL_MS
                maxFrameSize = MAX_FRAME_BYTES
            }
        }
        http = client
        try {
            client.webSocket(
                urlString = "$baseWsUrl/world",
                request = { header(HttpHeaders.Authorization, "Bearer $token") }
            ) {
                session = this
                sendJson(JoinMessage(zoneId = zoneId))
                for (frame in incoming) {
                    if (frame is Frame.Text) {
                        val msg = decodeIncoming(frame.readText())
                        if (msg != null) out.send(msg)
                    }
                }
            }
            out.send(Incoming.Closed("Koneksi ditutup server."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            out.send(Incoming.Closed(e.message ?: "Koneksi gagal."))
        } finally {
            session = null
            http = null
            client.close()
        }
    }

    /** Serialize [msg] lalu kirim sebagai text frame. false jika belum terhubung. */
    suspend inline fun <reified T : Any> sendJson(msg: T): Boolean =
        sendText(OnlineJson.encodeToString(msg))

    /** Kirim teks JSON yang sudah di-encode. */
    suspend fun sendText(text: String): Boolean {
        val s = session ?: return false
        return try {
            s.outgoing.send(Frame.Text(text))
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
    }

    /** Tutup koneksi. Non-suspend; flow connect() akan selesai sendiri. */
    fun disconnect() {
        session = null
        http?.close()
        http = null
    }

    private companion object {
        const val PING_INTERVAL_MS = 15_000L
        const val MAX_FRAME_BYTES = 16_384L
    }
}

/** Decode satu text frame. Type tidak dikenal atau JSON rusak -> null (diabaikan). */
internal fun decodeIncoming(text: String): Incoming? = try {
    val obj = OnlineJson.parseToJsonElement(text).jsonObject
    when (obj["type"]?.jsonPrimitive?.contentOrNull) {
        "welcome" -> OnlineJson.decodeFromJsonElement(WelcomeMessage.serializer(), obj).let {
            Incoming.Welcome(it.yourId, it.zoneId, it.x, it.y)
        }
        "players_snapshot" -> Incoming.PlayersSnapshot(
            OnlineJson.decodeFromJsonElement(PlayersSnapshotMessage.serializer(), obj).players
        )
        "player_joined" -> OnlineJson.decodeFromJsonElement(PlayerJoinedMessage.serializer(), obj).let {
            Incoming.PlayerJoined(PlayerDto(it.id, it.name, it.level, it.x, it.y, it.facing, it.anim))
        }
        "player_left" -> Incoming.PlayerLeft(
            OnlineJson.decodeFromJsonElement(PlayerLeftMessage.serializer(), obj).id
        )
        "player_update" -> OnlineJson.decodeFromJsonElement(PlayerUpdateMessage.serializer(), obj).let {
            Incoming.PlayerUpdate(it.id, it.x, it.y, it.facing, it.anim)
        }
        "chat" -> OnlineJson.decodeFromJsonElement(ChatMessage.serializer(), obj).let {
            Incoming.Chat(it.channel, it.fromId, it.fromName, it.fromLevel, it.text, it.ts)
        }
        "error" -> OnlineJson.decodeFromJsonElement(ErrorMessage.serializer(), obj).let {
            Incoming.Error(it.code, it.message)
        }
        else -> null
    }
} catch (e: Exception) {
    null
}
