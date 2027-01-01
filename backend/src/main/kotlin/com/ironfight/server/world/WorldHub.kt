package com.ironfight.server.world

import kotlinx.coroutines.channels.Channel
import org.slf4j.LoggerFactory
import kotlin.math.hypot
import kotlin.math.max

/** Kapasitas antrean keluar per koneksi. Kalau penuh, pesan dibuang (dicatat WARN). */
const val OUTBOUND_BUFFER = 256

/** Batas kecepatan server-authoritative (tile/detik) dan toleransi tambahan. */
const val MAX_SPEED_TILES_PER_SEC = 1.5
const val SPEED_TOLERANCE_TILES = 0.25

/**
 * State satu koneksi /world yang sudah terautentikasi.
 * Diakses di bawah lock [WorldHub] kecuali chatTimes (hanya dipakai coroutine koneksi itu sendiri).
 */
data class Session(
    val userId: String,
    val name: String,
    val outChannel: Channel<String>,
    var level: Int = 1,
    var zoneId: String? = null,
    var x: Double = 0.0,
    var y: Double = 0.0,
    var facing: String = "DOWN",
    var anim: String = "IDLE",
    var lastMoveAt: Long = 0L,
    var lastX: Double = 0.0,
    var lastY: Double = 0.0,
    val chatTimes: ArrayDeque<Long> = ArrayDeque()
)

/**
 * Hasil join. [joined] adalah player_joined yang sudah dikirim ke semua pemain lain di zona.
 * welcome dan snapshot sudah masuk antrean sesi yang join, jadi pemanggil tidak perlu mengirim ulang.
 */
data class JoinResult(
    val welcome: Welcome,
    val snapshot: PlayersSnapshot,
    val joined: PlayerJoined
)

/** [accepted] = false berarti move ditolak; [update] berisi posisi yang berlaku (rollback jika ditolak). */
data class BroadcastResult(
    val accepted: Boolean,
    val zoneId: String,
    val update: PlayerUpdate
)

/**
 * Hub in-memory untuk satu instance server (M6 akan pindah ke Redis).
 * Semua mutasi state dan pengiriman pesan dilakukan di bawah [lock]; pengiriman memakai
 * trySend yang tidak suspend, jadi lock tidak pernah menunggu jaringan.
 *
 * Operasi memakai objek [Session], bukan userId mentah, supaya koneksi lama yang belum sempat
 * mati tidak bisa merusak sesi baru dengan userId yang sama.
 */
object WorldHub {

    private val log = LoggerFactory.getLogger("com.ironfight.server.world.WorldHub")
    private val lock = Any()

    /** zoneId -> (userId -> session) */
    private val zones = HashMap<String, HashMap<String, Session>>()

    /** userId -> session untuk sesi yang sudah join zona (dipakai chat GLOBAL) */
    private val online = HashMap<String, Session>()

    fun zoneOf(session: Session): String? = synchronized(lock) { session.zoneId }

    fun join(session: Session, zoneId: String, spawnX: Double, spawnY: Double): JoinResult = synchronized(lock) {
        // Userid yang sama dengan koneksi lain: koneksi lama diganti.
        val previous = online[session.userId]
        if (previous != null && previous !== session) {
            val oldZone = removeLocked(previous)
            if (oldZone != null) broadcastLocked(oldZone, PlayerLeft(previous.userId), null)
            sendLocked(previous, ErrorMessage("replaced", "Sesi digantikan oleh koneksi baru"))
            log.info("sesi lama diganti userId=${session.userId}")
        }

        session.zoneId = zoneId
        session.x = spawnX
        session.y = spawnY
        session.lastX = spawnX
        session.lastY = spawnY
        session.lastMoveAt = System.currentTimeMillis()

        val players = zones.getOrPut(zoneId) { HashMap() }
        val others = players.values.map { it.toView() }
        players[session.userId] = session
        online[session.userId] = session

        val welcome = Welcome(session.userId, zoneId, spawnX, spawnY)
        val snapshot = PlayersSnapshot(others)
        val joined = PlayerJoined(
            id = session.userId,
            name = session.name,
            level = session.level,
            x = spawnX,
            y = spawnY,
            facing = session.facing,
            anim = session.anim
        )
        sendLocked(session, welcome)
        sendLocked(session, snapshot)
        broadcastLocked(zoneId, joined, exceptUserId = session.userId)
        log.info("join userId=${session.userId} zone=$zoneId")
        JoinResult(welcome, snapshot, joined)
    }

    /** Keluar dari zona dan broadcast player_left ke zona itu. Aman dipanggil meski belum join. */
    fun leave(session: Session) {
        synchronized(lock) {
            val zoneId = removeLocked(session) ?: return
            broadcastLocked(zoneId, PlayerLeft(session.userId), null)
            log.info("leave userId=${session.userId} zone=$zoneId")
        }
    }

    /**
     * Validasi dan terapkan move. Kalau ditolak (di luar batas, atau melebihi kecepatan maksimum),
     * hanya pengirim yang menerima player_update berisi posisi lama.
     * Kalau diterima, player_update dikirim ke semua pemain di zona termasuk pengirim.
     * Mengembalikan null kalau sesi belum join.
     */
    fun updatePos(session: Session, x: Double, y: Double, facing: String, anim: String): BroadcastResult? {
        synchronized(lock) {
            val zoneId = session.zoneId ?: return null
            val players = zones[zoneId] ?: return null
            if (players[session.userId] !== session) return null
            val zone = ZoneStore.get(zoneId) ?: return null

            val now = System.currentTimeMillis()
            val dtSec = max(0L, now - session.lastMoveAt) / 1000.0
            val maxDist = MAX_SPEED_TILES_PER_SEC * dtSec + SPEED_TOLERANCE_TILES
            val dist = hypot(x - session.lastX, y - session.lastY)
            val inBounds = x >= 0.0 && x < zone.width && y >= 0.0 && y < zone.height

            if (!inBounds || dist > maxDist) {
                log.warn(
                    "move ditolak userId=${session.userId} inBounds=$inBounds " +
                        "dist=${"%.2f".format(dist)} max=${"%.2f".format(maxDist)}"
                )
                val rollback = PlayerUpdate(
                    id = session.userId,
                    x = session.lastX,
                    y = session.lastY,
                    facing = session.facing,
                    anim = session.anim
                )
                sendLocked(session, rollback)
                return BroadcastResult(false, zoneId, rollback)
            }

            session.x = x
            session.y = y
            session.lastX = x
            session.lastY = y
            session.lastMoveAt = now
            session.facing = normalizeFacing(facing)
            session.anim = normalizeAnim(anim)

            val update = PlayerUpdate(session.userId, x, y, session.facing, session.anim)
            broadcastLocked(zoneId, update, null)
            return BroadcastResult(true, zoneId, update)
        }
    }

    fun broadcastToZone(zoneId: String, message: ServerMessage, excludeUserId: String? = null) {
        synchronized(lock) { broadcastLocked(zoneId, message, excludeUserId) }
    }

    /** Untuk chat GLOBAL: kirim ke semua sesi yang sudah join zona di region ini. */
    fun broadcastToAll(message: ServerMessage) {
        synchronized(lock) {
            val text = encodeServer(message)
            for (session in online.values) offer(session, text)
        }
    }

    fun sendToUser(userId: String, message: ServerMessage) {
        synchronized(lock) {
            online[userId]?.let { sendLocked(it, message) }
        }
    }

    fun sendTo(session: Session, message: ServerMessage) {
        synchronized(lock) { sendLocked(session, message) }
    }

    // ---- helper, dipanggil hanya saat lock dipegang ----

    /** Lepas sesi dari zona dan dari map online. Mengembalikan zoneId asal, atau null kalau tidak di zona. */
    private fun removeLocked(session: Session): String? {
        val zoneId = session.zoneId ?: return null
        val players = zones[zoneId] ?: return null
        if (players[session.userId] !== session) return null
        players.remove(session.userId)
        if (players.isEmpty()) zones.remove(zoneId)
        if (online[session.userId] === session) online.remove(session.userId)
        session.zoneId = null
        return zoneId
    }

    private fun broadcastLocked(zoneId: String, message: ServerMessage, exceptUserId: String?) {
        val players = zones[zoneId] ?: return
        val text = encodeServer(message)
        for ((id, session) in players) {
            if (id != exceptUserId) offer(session, text)
        }
    }

    private fun sendLocked(session: Session, message: ServerMessage) {
        offer(session, encodeServer(message))
    }

    private fun offer(session: Session, text: String) {
        if (session.outChannel.trySend(text).isFailure) {
            log.warn("antrean penuh userId=${session.userId}, pesan dibuang")
        }
    }

    private fun Session.toView(): PlayerView =
        PlayerView(userId, name, level, x, y, facing, anim)
}
