package com.example.multiplayer.worldonline

import kotlinx.serialization.encodeToString

import android.content.Context
import com.example.model.Direction
import com.example.model.PlayerAnimState
import com.example.multiplayer.api.ApiClient
import com.example.multiplayer.api.ApiConfig
import com.example.multiplayer.api.ApiException
import com.example.multiplayer.api.AuthApi
import com.example.multiplayer.api.AuthRepository
import com.example.multiplayer.api.TokenStorage
import com.example.multiplayer.api.toUiMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Jembatan UI <-> OnlineWorldClient. Menyimpan OnlineWorldState di StateFlow.
 * Move dibatasi 10 Hz; pesan keluar diantrekan dan dikirim berurutan.
 */
class OnlineWorldRepository(context: Context) {
    private val tokens = TokenStorage(context.applicationContext)
    private val auth = AuthRepository(AuthApi(ApiClient.http()), tokens)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow(OnlineWorldState())
    val state: StateFlow<OnlineWorldState> = _state.asStateFlow()

    @Volatile
    private var client: OnlineWorldClient? = null
    private var job: Job? = null
    private var intentionalDisconnect = false

    private val moveLock = Any()
    private var lastMoveSentAt = 0L
    private var pendingMove: String? = null
    private var flushJob: Job? = null

    private val outbox = Channel<String>(Channel.UNLIMITED)

    init {
        scope.launch {
            for (text in outbox) {
                client?.sendText(text)
            }
        }
    }

    /** Connect ke zona. Token diambil dari TokenStorage; jika ditolak, refresh sekali lalu coba lagi. */
    fun start(zoneId: String = "ars_village"): StateFlow<OnlineWorldState> {
        job?.cancel()
        intentionalDisconnect = false
        _state.value = OnlineWorldState(zoneId = zoneId)
        job = scope.launch { runSession(zoneId, allowRefresh = true) }
        return state
    }

    private suspend fun runSession(zoneId: String, allowRefresh: Boolean) {
        val access = tokens.getAccessToken()
        if (access == null) {
            fail(authFailed = true, msg = "Sesi tidak ditemukan. Silakan login lagi.")
            return
        }

        val c = OnlineWorldClient(wsBaseUrl(), access)
        client = c
        var tokenRejected = false
        try {
            c.connect(zoneId).collect { msg ->
                if (msg is Incoming.Error && msg.code == "invalid_token") tokenRejected = true
                if (!tokenRejected) handleIncoming(msg)
            }
        } finally {
            client = null
        }

        if (intentionalDisconnect || !tokenRejected) return
        if (!allowRefresh) {
            fail(authFailed = true, msg = "Sesi berakhir. Silakan login lagi.")
            return
        }

        val refreshed = auth.refreshIfNeeded()
        if (refreshed.isSuccess) {
            runSession(zoneId, allowRefresh = false)
            return
        }
        val err = refreshed.exceptionOrNull()
        if (err is ApiException && err.httpStatus == 401) {
            fail(authFailed = true, msg = "Sesi berakhir. Silakan login lagi.")
        } else {
            // Gagal jaringan: token tetap disimpan, user bisa coba lagi.
            fail(authFailed = false, msg = err.toUiMessage())
        }
    }

    private fun fail(authFailed: Boolean, msg: String) {
        _state.update { it.copy(connected = false, errorMsg = msg, authFailed = authFailed) }
    }

    private fun handleIncoming(msg: Incoming) {
        val now = System.currentTimeMillis()
        when (msg) {
            is Incoming.Welcome -> _state.update {
                it.copy(
                    connected = true,
                    myId = msg.yourId,
                    zoneId = msg.zoneId,
                    myX = msg.x,
                    myY = msg.y,
                    players = emptyMap(),
                    errorMsg = null
                )
            }
            is Incoming.PlayersSnapshot -> _state.update { s ->
                s.copy(
                    players = msg.players
                        .filter { it.id != s.myId }
                        .associate { it.id to it.toOnline(now) }
                )
            }
            is Incoming.PlayerJoined -> _state.update { s ->
                if (msg.player.id == s.myId) s
                else s.copy(players = s.players + (msg.player.id to msg.player.toOnline(now)))
            }
            is Incoming.PlayerLeft -> _state.update { s -> s.copy(players = s.players - msg.id) }
            is Incoming.PlayerUpdate -> _state.update { s ->
                if (msg.id == s.myId) {
                    s.copy(
                        myX = msg.x,
                        myY = msg.y,
                        facing = parseFacing(msg.facing),
                        anim = parseAnim(msg.anim)
                    )
                } else {
                    val old = s.players[msg.id] ?: return@update s
                    val moved = old.copy(
                        prevX = old.x,
                        prevY = old.y,
                        x = msg.x,
                        y = msg.y,
                        facing = parseFacing(msg.facing),
                        anim = parseAnim(msg.anim),
                        lastUpdateAt = now
                    )
                    s.copy(players = s.players + (msg.id to moved))
                }
            }
            is Incoming.Chat -> _state.update { s ->
                val entry = ChatEntry(
                    channel = msg.channel,
                    fromName = msg.fromName,
                    fromLevel = msg.fromLevel,
                    text = msg.text,
                    ts = msg.ts,
                    isLocal = msg.channel == "LOCAL"
                )
                s.copy(chat = (s.chat + entry).takeLast(MAX_CHAT))
            }
            is Incoming.Error -> _state.update {
                it.copy(
                    errorMsg = msg.message.ifBlank { "Error dari server: ${msg.code}" },
                    connected = if (msg.code == "replaced") false else it.connected
                )
            }
            is Incoming.Closed -> _state.update {
                it.copy(
                    connected = false,
                    errorMsg = if (intentionalDisconnect) it.errorMsg else (it.errorMsg ?: msg.reason)
                )
            }
        }
    }

    /**
     * Kirim posisi lokal. Maksimal satu pesan tiap 100 ms; pesan yang ditahan
     * dikirim di akhir jendela agar posisi terakhir (saat berhenti) tetap sampai.
     */
    fun sendMove(x: Float, y: Float, facing: Direction, anim: PlayerAnimState) {
        val text = OnlineJson.encodeToString(
            MoveMessage(x = x, y = y, facing = facing.name, anim = animToWire(anim))
        )
        synchronized(moveLock) {
            val now = System.currentTimeMillis()
            val wait = MOVE_INTERVAL_MS - (now - lastMoveSentAt)
            if (wait <= 0L) {
                lastMoveSentAt = now
                pendingMove = null
                outbox.trySend(text)
            } else {
                pendingMove = text
                if (flushJob?.isActive != true) {
                    flushJob = scope.launch {
                        delay(wait)
                        flushPendingMove()
                    }
                }
            }
        }
    }

    private fun flushPendingMove() {
        synchronized(moveLock) {
            flushJob = null
            val text = pendingMove ?: return
            pendingMove = null
            lastMoveSentAt = System.currentTimeMillis()
            outbox.trySend(text)
        }
    }

    /** Kirim chat. channel: LOCAL atau GLOBAL. Teks dipangkas ke 300 karakter. */
    fun sendChat(channel: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        outbox.trySend(
            OnlineJson.encodeToString(
                ChatSendMessage(channel = channel, text = clean.take(MAX_CHAT_CHARS))
            )
        )
    }

    fun clearError() {
        _state.update { it.copy(errorMsg = null) }
    }

    /** Dipakai saat token ditolak dan refresh gagal: hapus sesi lokal (best-effort). */
    suspend fun clearSession() {
        auth.logout()
    }

    /** Tutup koneksi dan hentikan sesi. */
    fun disconnect() {
        intentionalDisconnect = true
        job?.cancel()
        job = null
        client?.disconnect()
        client = null
        _state.update { it.copy(connected = false) }
    }

    /** Dipanggil saat layar dibuang: putuskan koneksi dan hentikan semua coroutine. */
    fun dispose() {
        disconnect()
        scope.cancel()
    }

    private fun wsBaseUrl(): String = ApiConfig.BASE_URL.replaceFirst("http", "ws")

    private fun PlayerDto.toOnline(now: Long) = OnlinePlayer(
        id = id,
        name = name,
        level = level,
        x = x,
        y = y,
        facing = parseFacing(facing),
        anim = parseAnim(anim),
        lastUpdateAt = now,
        prevX = x,
        prevY = y
    )

    private companion object {
        const val MOVE_INTERVAL_MS = 100L
        const val MAX_CHAT = 50
        const val MAX_CHAT_CHARS = 300
    }
}
