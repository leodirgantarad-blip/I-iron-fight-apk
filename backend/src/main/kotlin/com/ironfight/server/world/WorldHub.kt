package com.ironfight.server.world

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.slf4j.LoggerFactory
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.random.Random

/** Kapasitas antrean keluar per koneksi. Kalau penuh, pesan dibuang (dicatat WARN). */
const val OUTBOUND_BUFFER = 256

/** Batas kecepatan server-authoritative (tile/detik) dan toleransi tambahan. */
const val MAX_SPEED_TILES_PER_SEC = 1.5
const val SPEED_TOLERANCE_TILES = 0.25

/** Periode AI mob (5 Hz). */
const val MOB_TICK_MS = 200L

/** Jarak serangan melee (tile) dan cooldown attack per pemain. */
const val ATTACK_RANGE_TILES = 2.5
const val ATTACK_COOLDOWN_MS = 500L
const val PLAYER_ATTACK_DAMAGE = 10

/** Lama state HIT setelah terkena serangan, dan waktu respawn mob. */
const val MOB_HIT_STUN_MS = 200L
const val MOB_RESPAWN_MS = 30_000L

/** Debounce portal: setelah pindah zona, portal tidak bisa dipicu lagi selama ini. */
const val PORTAL_COOLDOWN_MS = 500L

/** Tile yang boleh ditempati mob (kode karakter di JSON zona). */
private const val WALKABLE_TILES = "GDXU"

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
    val chatTimes: ArrayDeque<Long> = ArrayDeque(),
    var lastAttackAt: Long = 0L,
    var lastPortalAt: Long = 0L
)

/**
 * Hasil join. [joined] adalah player_joined yang sudah dikirim ke semua pemain lain di zona.
 * welcome, snapshot, dan mobs_snapshot sudah masuk antrean sesi yang join.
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

private enum class MobStep { NONE, UPDATE, SPAWN }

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

    /** userId -> session untuk sesi yang sudah join zona (dipakai chat GLOBAL dan portal) */
    private val online = HashMap<String, Session>()

    /** zoneId -> (mobId -> mob). Zona yang sudah pernah dimuat tidak dimuat ulang. */
    private val mobs = HashMap<String, HashMap<String, MobSession>>()

    private val tickScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tickerStarted = false

    /** Menjalankan loop AI mob sekali saja (dipanggil saat koneksi /world pertama dibuka). */
    fun ensureTicker() {
        synchronized(lock) {
            if (tickerStarted) return@synchronized
            tickerStarted = true
            tickScope.launch {
                while (true) {
                    delay(MOB_TICK_MS)
                    try {
                        synchronized(lock) { tickLocked(System.currentTimeMillis()) }
                    } catch (e: Exception) {
                        log.warn("tick mob gagal: ${e::class.simpleName}")
                    }
                }
            }
            log.info("AI mob dimulai, periode ${MOB_TICK_MS}ms")
        }
    }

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
        ensureMobsLocked(zoneId)
        sendLocked(session, MobsSnapshot(mobViews(zoneId)))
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
     * Kalau diterima, player_update dikirim ke semua pemain di zona termasuk pengirim, lalu
     * portal dicek: kalau pemain berada di tile portal, sesi dipindah ke zona tujuan.
     * Mengembalikan null kalau sesi belum join.
     */
    fun updatePos(session: Session, x: Double, y: Double, facing: String, anim: String): BroadcastResult? =
        synchronized(lock) {
            val zoneId = session.zoneId ?: return@synchronized null
            val players = zones[zoneId] ?: return@synchronized null
            if (players[session.userId] !== session) return@synchronized null
            val zone = ZoneStore.get(zoneId) ?: return@synchronized null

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
                return@synchronized BroadcastResult(false, zoneId, rollback)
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
            checkPortalLocked(session, zoneId, now)
            BroadcastResult(true, zoneId, update)
        }

    /**
     * Serangan pemain ke mob. Mengembalikan null jika diterima (atau diabaikan karena rate limit),
     * atau kode error untuk dikirim ke pengirim: not_joined, invalid_target, out_of_range.
     */
    fun attack(session: Session, mobId: String): String? = synchronized(lock) {
        val zoneId = session.zoneId ?: return@synchronized "not_joined"
        if (zones[zoneId]?.get(session.userId) !== session) return@synchronized "not_joined"

        val now = System.currentTimeMillis()
        // Rate limit: serangan terlalu cepat diabaikan diam-diam.
        if (now - session.lastAttackAt < ATTACK_COOLDOWN_MS) return@synchronized null
        session.lastAttackAt = now

        val mob = mobs[zoneId]?.get(mobId)
        if (mob == null || mob.state == "DEAD") {
            log.warn("attack target tidak valid userId=${session.userId} mob=$mobId")
            return@synchronized "invalid_target"
        }
        val dist = hypot(mob.x - session.x, mob.y - session.y)
        if (dist > ATTACK_RANGE_TILES) {
            log.warn("attack di luar jangkauan userId=${session.userId} mob=$mobId dist=${"%.2f".format(dist)}")
            return@synchronized "out_of_range"
        }

        val dmg = PLAYER_ATTACK_DAMAGE
        mob.hp = max(0, mob.hp - dmg)
        broadcastLocked(zoneId, MobDamaged(mob.id, mob.hp, session.userId, dmg), null)

        if (mob.hp <= 0) {
            mob.state = "DEAD"
            mob.respawnAt = now + MOB_RESPAWN_MS
            val stat = MobCatalog.stat(mob.specId)
            broadcastLocked(zoneId, MobDied(mob.id, session.userId, stat?.xp ?: 0, stat?.gold ?: 0), null)
            broadcastLocked(zoneId, mobUpdate(mob), null)
            log.info("mob mati ${mob.id} oleh userId=${session.userId}")
        } else {
            mob.state = "HIT"
            mob.hitUntil = now + MOB_HIT_STUN_MS
            broadcastLocked(zoneId, mobUpdate(mob), null)
        }
        null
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

    /**
     * Pindah sesi dari zona asal ke zona tujuan. Zona asal menerima player_left, zona tujuan menerima
     * player_joined. Pengirim menerima zone_changed berisi pemain dan mob zona baru.
     * Sesi tetap di map online (tidak diputus).
     */
    private fun transferLocked(session: Session, fromZoneId: String, toZoneId: String, x: Double, y: Double, now: Long) {
        zones[fromZoneId]?.remove(session.userId)
        if (zones[fromZoneId]?.isEmpty() == true) zones.remove(fromZoneId)
        broadcastLocked(fromZoneId, PlayerLeft(session.userId), null)

        session.zoneId = toZoneId
        session.x = x
        session.y = y
        session.lastX = x
        session.lastY = y
        session.lastMoveAt = now

        val players = zones.getOrPut(toZoneId) { HashMap() }
        val others = players.values.map { it.toView() }
        players[session.userId] = session

        ensureMobsLocked(toZoneId)
        sendLocked(session, ZoneChanged(toZoneId, x, y, others, mobViews(toZoneId)))
        broadcastLocked(
            toZoneId,
            PlayerJoined(
                id = session.userId,
                name = session.name,
                level = session.level,
                x = x,
                y = y,
                facing = session.facing,
                anim = session.anim
            ),
            exceptUserId = session.userId
        )
        log.info("zone change userId=${session.userId} $fromZoneId -> $toZoneId")
    }

    /** Kalau tile pemain (floor x, floor y) adalah portal di zona asal, pindahkan ke zona tujuan. */
    private fun checkPortalLocked(session: Session, fromZoneId: String, now: Long) {
        if (now - session.lastPortalAt < PORTAL_COOLDOWN_MS) return
        val layout = ZoneStore.layout(fromZoneId) ?: return
        val tx = floor(session.x).toInt()
        val ty = floor(session.y).toInt()
        val portal = layout.portals.firstOrNull { it.portalX == tx && it.portalY == ty } ?: return
        if (ZoneStore.get(portal.toZoneId) == null) {
            log.warn("portal dari $fromZoneId menuju zona tidak dikenal: ${portal.toZoneId}")
            return
        }
        session.lastPortalAt = now
        transferLocked(session, fromZoneId, portal.toZoneId, portal.targetX + 0.5, portal.targetY + 0.5, now)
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

    // ---- mob ----

    private fun mobViews(zoneId: String): List<MobView> =
        mobs[zoneId]?.values?.map { it.toView() } ?: emptyList()

    private fun mobUpdate(mob: MobSession): MobUpdate =
        MobUpdate(mob.id, mob.x, mob.y, mob.hp, mob.facing, mob.state)

    /**
     * Memunculkan mob zona sekali. Kalau zona sudah pernah dimuat, tidak ada yang dilakukan.
     * Mob lahir di tile walkable dengan jarak 5..15 tile dari defaultSpawn.
     */
    private fun ensureMobsLocked(zoneId: String) {
        if (mobs.containsKey(zoneId)) return
        val zoneMobs = HashMap<String, MobSession>()
        mobs[zoneId] = zoneMobs

        val layout = ZoneStore.layout(zoneId) ?: return
        val zone = ZoneStore.get(zoneId) ?: return
        val now = System.currentTimeMillis()
        var index = 0
        for (spawn in layout.spawns) {
            val stat = MobCatalog.stat(spawn.specId)
            if (stat == null) {
                log.warn("specId '${spawn.specId}' di zona $zoneId tidak ada di MobCatalog, dilewati")
                continue
            }
            repeat(spawn.count) {
                val pos = findSpawnTile(layout, zone.defaultSpawnX, zone.defaultSpawnY)
                if (pos == null) {
                    log.warn("tidak ada tile kosong untuk mob di zona $zoneId")
                } else {
                    val mob = MobSession(
                        id = "m_${zoneId}_$index",
                        specId = spawn.specId,
                        zoneId = zoneId,
                        x = pos.first,
                        y = pos.second,
                        hp = stat.hp,
                        maxHp = stat.hp,
                        facing = listOf("UP", "DOWN", "LEFT", "RIGHT").random(),
                        state = "IDLE",
                        lastUpdateAt = now,
                        targetX = pos.first,
                        targetY = pos.second,
                        spawnX = pos.first,
                        spawnY = pos.second
                    )
                    zoneMobs[mob.id] = mob
                    index++
                }
            }
        }
        log.info("mob dimunculkan zone=$zoneId jumlah=${zoneMobs.size}")
    }

    /** Pusat tile acak yang walkable, jarak 5..15 dari spawn default. Fallback: tile walkable mana pun. */
    private fun findSpawnTile(layout: ZoneLayout, defaultX: Int, defaultY: Int): Pair<Double, Double>? {
        repeat(200) {
            val tx = defaultX + Random.nextInt(-15, 16)
            val ty = defaultY + Random.nextInt(-15, 16)
            val dist = hypot((tx - defaultX).toDouble(), (ty - defaultY).toDouble())
            if (dist >= 5.0 && dist <= 15.0 && walkableAt(layout, tx + 0.5, ty + 0.5)) {
                return Pair(tx + 0.5, ty + 0.5)
            }
        }
        repeat(10_000) {
            val tx = Random.nextInt(layout.width)
            val ty = Random.nextInt(layout.height)
            if (walkableAt(layout, tx + 0.5, ty + 0.5)) return Pair(tx + 0.5, ty + 0.5)
        }
        return null
    }

    private fun walkableAt(layout: ZoneLayout, x: Double, y: Double): Boolean {
        val tx = floor(x).toInt()
        val ty = floor(y).toInt()
        if (tx < 0 || ty < 0 || tx >= layout.width || ty >= layout.height) return false
        return layout.tiles[ty][tx] in WALKABLE_TILES
    }

    /** Satu langkah AI untuk satu mob. Dipanggil tiap tick, hanya untuk zona yang punya pemain. */
    private fun stepMobLocked(mob: MobSession, layout: ZoneLayout, now: Long): MobStep {
        when (mob.state) {
            "DEAD" -> {
                if (now < mob.respawnAt) return MobStep.NONE
                val stat = MobCatalog.stat(mob.specId) ?: return MobStep.NONE
                mob.x = mob.spawnX
                mob.y = mob.spawnY
                mob.targetX = mob.spawnX
                mob.targetY = mob.spawnY
                mob.hp = stat.hp
                mob.maxHp = stat.hp
                mob.state = "IDLE"
                mob.lastUpdateAt = now
                return MobStep.SPAWN
            }
            "HIT" -> {
                if (now >= mob.hitUntil) {
                    mob.state = "IDLE"
                    return MobStep.UPDATE
                }
                return MobStep.NONE
            }
            "IDLE" -> {
                if (Random.nextDouble() >= 0.05) return MobStep.NONE
                repeat(10) {
                    val tx = mob.x + Random.nextDouble(-3.0, 3.0)
                    val ty = mob.y + Random.nextDouble(-3.0, 3.0)
                    if (walkableAt(layout, tx, ty)) {
                        mob.targetX = tx
                        mob.targetY = ty
                        mob.state = "WALK"
                        mob.lastUpdateAt = now
                        return MobStep.UPDATE
                    }
                }
                return MobStep.NONE
            }
            "WALK" -> {
                val stat = MobCatalog.stat(mob.specId) ?: return MobStep.NONE
                val dt = MOB_TICK_MS / 1000.0
                val dx = mob.targetX - mob.x
                val dy = mob.targetY - mob.y
                val d = hypot(dx, dy)
                val step = stat.speed * dt
                if (d <= step) {
                    mob.x = mob.targetX
                    mob.y = mob.targetY
                    mob.state = "IDLE"
                    mob.lastUpdateAt = now
                    return MobStep.UPDATE
                }
                val nx = mob.x + dx / d * step
                val ny = mob.y + dy / d * step
                if (!walkableAt(layout, nx, ny)) {
                    mob.state = "IDLE"
                    return MobStep.UPDATE
                }
                mob.x = nx
                mob.y = ny
                mob.facing = facingOf(dx, dy)
                mob.lastUpdateAt = now
                return MobStep.UPDATE
            }
            else -> return MobStep.NONE
        }
    }

    private fun facingOf(dx: Double, dy: Double): String = when {
        kotlin.math.abs(dx) >= kotlin.math.abs(dy) -> if (dx >= 0.0) "RIGHT" else "LEFT"
        else -> if (dy < 0.0) "UP" else "DOWN"
    }

    /** Satu tick AI untuk semua zona yang punya pemain. Broadcast hanya kalau ada perubahan. */
    private fun tickLocked(now: Long) {
        for ((zoneId, players) in zones) {
            if (players.isEmpty()) continue
            val zoneMobs = mobs[zoneId] ?: continue
            val layout = ZoneStore.layout(zoneId) ?: continue
            for (mob in zoneMobs.values) {
                when (stepMobLocked(mob, layout, now)) {
                    MobStep.NONE -> Unit
                    MobStep.UPDATE -> broadcastLocked(zoneId, mobUpdate(mob), null)
                    MobStep.SPAWN -> broadcastLocked(zoneId, MobSpawn(mob.toView()), null)
                }
            }
        }
    }
}
