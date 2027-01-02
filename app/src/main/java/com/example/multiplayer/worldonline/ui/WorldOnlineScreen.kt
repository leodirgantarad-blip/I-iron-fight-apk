package com.example.multiplayer.worldonline.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.Direction
import com.example.model.GameCatalog
import com.example.model.HairColor
import com.example.model.HeroPath
import com.example.model.PlayerAnimState
import com.example.model.SkinTone
import com.example.model.TileType
import com.example.multiplayer.world.WorldZoneDef
import com.example.multiplayer.world.WorldZoneRegistry
import com.example.multiplayer.worldonline.ChatEntry
import com.example.multiplayer.worldonline.OnlineMob
import com.example.multiplayer.worldonline.OnlineWorldRepository
import com.example.pixel.PixelArtAtlas
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.components.PixelSpriteView
import com.example.ui.theme.UiCream
import com.example.ui.theme.UiGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

private const val TILE_DP = 36
private const val FRAME_MS = 120L
private const val STICK_RADIUS_DP = 44
private const val KNOB_DP = 40
private const val WALK_TILES_PER_SEC = 1.5f
private const val PLAYER_RADIUS = 0.3f
private const val STICK_DEAD = 0.2f
private const val SNAP_DISTANCE = 1f
private const val LERP_MS = 100f
private const val MOB_SNAP_TILES = 3f
private const val CULL_BUFFER_TILES = 2f
private const val SWIPE_CLOSE_PX = 60f
private const val MAX_CHAT_CHARS = 300
private const val ATTACK_ANIM_MS = 200L
private const val ATTACK_BUTTON_DP = 64
private const val ATTACK_RANGE_TILES = 2.5f
private const val HP_BAR_HEIGHT_DP = 4
private val BRONZE = Color(0xFFB87333)

/**
 * Layar dunia online. Gerak lokal di sini; posisi dikirim ke server lewat repository.
 * Pemain dan mob lain diinterpolasi ke posisi target. Chat LOCAL/GLOBAL lewat panel bawah.
 * Zona mengikuti state.zoneId: saat zone_changed, tilemap, kamera, dan posisi ikut berganti.
 */
@Composable
fun WorldOnlineScreen(zoneId: String = "ars_village", onClose: () -> Unit) {
    val context = LocalContext.current
    remember(context) { WorldZoneRegistry.loadAll(context) }
    val repo = remember(context) { OnlineWorldRepository(context) }
    DisposableEffect(repo) {
        onDispose { repo.dispose() }
    }
    val state by repo.state.collectAsStateWithLifecycle()
    // Zona aktif: dari server (setelah welcome/zone_changed), atau zona awal sebelum itu.
    val activeZoneId = state.zoneId ?: zoneId
    val zone = WorldZoneRegistry.get(activeZoneId)
    val currentZone by rememberUpdatedState(zone)
    val density = LocalDensity.current
    val radiusPx = with(density) { STICK_RADIUS_DP.dp.toPx() }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var spawned by remember { mutableStateOf(false) }
    var px by remember { mutableFloatStateOf(0f) }
    var py by remember { mutableFloatStateOf(0f) }
    var facing by remember { mutableStateOf(Direction.DOWN) }
    var moving by remember { mutableStateOf(false) }
    var stickX by remember { mutableFloatStateOf(0f) }
    var stickY by remember { mutableFloatStateOf(0f) }
    var knob by remember { mutableStateOf(Offset.Zero) }
    var tick by remember { mutableIntStateOf(0) }
    var attackUntilMs by remember { mutableLongStateOf(0L) }
    var chatOpen by remember { mutableStateOf(false) }
    var channel by remember { mutableStateOf("LOCAL") }
    var chatText by remember { mutableStateOf("") }

    LaunchedEffect(zoneId) { repo.start(zoneId) }

    // Token ditolak dan refresh gagal -> logout best-effort, kembali ke layar sebelumnya (WELCOME).
    LaunchedEffect(state.authFailed) {
        if (state.authFailed) {
            repo.disconnect()
            repo.clearSession()
            onClose()
        }
    }

    LaunchedEffect(state.errorMsg) {
        val msg = state.errorMsg
        if (msg != null) {
            snackbar.showSnackbar(msg)
            repo.clearError()
        }
    }

    // Spawn lokal saat welcome diterima.
    LaunchedEffect(state.myId) {
        if (state.myId != null && !spawned) {
            px = state.myX
            py = state.myY
            spawned = true
        }
    }

    // Ganti zona (zone_changed): kamera dan pemain lokal langsung ke posisi baru dari server.
    LaunchedEffect(state.zoneId) {
        if (spawned && state.zoneId != null) {
            px = state.myX
            py = state.myY
        }
    }

    // Koreksi dari server (rollback). Echo normal selisihnya kecil, jadi tidak men-snap.
    LaunchedEffect(state.myX, state.myY) {
        if (spawned && (abs(state.myX - px) > SNAP_DISTANCE || abs(state.myY - py) > SNAP_DISTANCE)) {
            px = state.myX
            py = state.myY
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(FRAME_MS)
            tick += 1
        }
    }

    // Loop gerak per frame: joystick -> posisi float -> collision per sumbu -> kirim ke server.
    // Diulang saat zona berganti, dengan zona terbaru dari currentZone.
    LaunchedEffect(activeZoneId) {
        var last = 0L
        var wasMoving = false
        while (true) {
            withFrameNanos { now ->
                val dt = if (last == 0L) 0f else ((now - last) / 1_000_000_000f).coerceAtMost(0.1f)
                last = now
                val z = currentZone
                if (spawned && z != null) {
                    val len = sqrt(stickX * stickX + stickY * stickY)
                    val isMoving = len >= STICK_DEAD
                    if (isMoving) {
                        val (nx, ny) = stepPlayer(z, px, py, stickX, stickY, len, dt)
                        px = nx
                        py = ny
                        facing = facingOf(stickX, stickY)
                    }
                    moving = isMoving
                    if (isMoving || wasMoving) {
                        repo.sendMove(
                            px, py, facing,
                            if (isMoving) PlayerAnimState.WALK else PlayerAnimState.IDLE
                        )
                    }
                    wasMoving = isMoving
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E0A06))
            .safeDrawingPadding()
    ) {
        if (zone == null) {
            Column(
                modifier = Modifier.align(Alignment.Center).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "Zona tidak ditemukan: $activeZoneId", color = UiCream)
                Spacer(modifier = Modifier.height(12.dp))
                PixelButton(
                    text = "BACK",
                    onClick = {
                        repo.disconnect()
                        onClose()
                    },
                    testTagName = "online_back"
                )
            }
            return@Box
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val tileDp = TILE_DP.dp
            // Kamera: pusat tile pemain lokal berada di tengah layar.
            val camX = maxWidth / 2 - tileDp * px - tileDp / 2
            val camY = maxHeight / 2 - tileDp * py - tileDp / 2
            // Setengah lebar/tinggi layar dalam satuan tile, untuk culling mob.
            val halfTilesX = maxWidth / tileDp / 2f
            val halfTilesY = maxHeight / tileDp / 2f

            Canvas(modifier = Modifier.fillMaxSize()) {
                val t = tileDp.toPx()
                val cx = camX.toPx()
                val cy = camY.toPx()
                val x0 = max(0, floor(-cx / t).toInt())
                val x1 = min(zone.width - 1, floor((size.width - cx) / t).toInt())
                val y0 = max(0, floor(-cy / t).toInt())
                val y1 = min(zone.height - 1, floor((size.height - cy) / t).toInt())
                val tileSize = IntSize(t.roundToInt(), t.roundToInt())
                for (ty in y0..y1) {
                    for (tx in x0..x1) {
                        val type = zone.tiles[ty][tx]
                        val bmp = PixelArtAtlas.getTile(type, variantFor(type, tx, ty, tick))
                        drawImage(
                            image = bmp,
                            dstOffset = IntOffset((cx + tx * t).roundToInt(), (cy + ty * t).roundToInt()),
                            dstSize = tileSize,
                            filterQuality = FilterQuality.None
                        )
                    }
                }
            }

            // Mob: posisi lerp dari prev -> target. Mob DEAD tidak dirender. Di luar layar + buffer dilewati.
            val nowMs = System.currentTimeMillis()
            state.mobs.values.forEach { mob ->
                if (mob.isDead) return@forEach
                val snap = abs(mob.x - mob.prevX) > MOB_SNAP_TILES || abs(mob.y - mob.prevY) > MOB_SNAP_TILES
                val t = if (snap) 1f else ((nowMs - mob.lastUpdateAt) / LERP_MS).coerceIn(0f, 1f)
                val rx = mob.prevX + (mob.x - mob.prevX) * t
                val ry = mob.prevY + (mob.y - mob.prevY) * t
                if (abs(rx - px) > halfTilesX + CULL_BUFFER_TILES || abs(ry - py) > halfTilesY + CULL_BUFFER_TILES) {
                    return@forEach
                }
                WorldMobSprite(
                    mob = mob,
                    x = rx,
                    y = ry,
                    tick = tick,
                    camX = camX,
                    camY = camY,
                    tileDp = tileDp
                )
            }

            // Pemain lain: posisi lerp dari prev -> target selama ~100 ms.
            state.players.values.forEach { p ->
                val t = ((nowMs - p.lastUpdateAt) / LERP_MS).coerceIn(0f, 1f)
                val rx = p.prevX + (p.x - p.prevX) * t
                val ry = p.prevY + (p.y - p.prevY) * t
                WorldPlayerSprite(
                    label = "[Lv.${p.level}] ${p.name}",
                    x = rx,
                    y = ry,
                    dir = p.facing,
                    anim = p.anim,
                    tick = tick,
                    camX = camX,
                    camY = camY,
                    tileDp = tileDp
                )
            }

            // Pemain lokal. Anim ATTACK selama ATTACK_ANIM_MS setelah tombol ATK ditekan.
            val attacking = nowMs < attackUntilMs
            WorldPlayerSprite(
                label = "Kamu",
                x = px,
                y = py,
                dir = facing,
                anim = when {
                    attacking -> PlayerAnimState.ATTACK
                    moving -> PlayerAnimState.WALK
                    else -> PlayerAnimState.IDLE
                },
                tick = tick,
                camX = camX,
                camY = camY,
                tileDp = tileDp
            )

            // Overlay loading sampai welcome diterima. Ditaruh sebelum tombol BACK agar BACK tetap bisa ditekan.
            if (!spawned) {
                Column(
                    modifier = Modifier.fillMaxSize().background(Color(0xCC0E0A06)),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = UiGold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Memuat zona...", color = UiCream)
                }
            }

            val aliveMobs = state.mobs.values.count { !it.isDead }
            PixelPanel(modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp)) {
                Text(
                    text = "${zone.name.uppercase()} · ${if (state.connected) "ONLINE" else "MENYAMBUNG"} · ${state.players.size + 1} pemain · $aliveMobs mob",
                    color = UiGold,
                    fontWeight = FontWeight.Bold
                )
            }

            // Joystick (kiri bawah), sama seperti WorldPreview.
            Column(modifier = Modifier.align(Alignment.BottomStart).padding(12.dp)) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .background(Color(0x66000000))
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = {
                                    knob = Offset.Zero
                                    stickX = 0f
                                    stickY = 0f
                                },
                                onDrag = { change, drag ->
                                    change.consume()
                                    val raw = knob + drag
                                    val len = raw.getDistance()
                                    knob = if (len > radiusPx) raw * (radiusPx / len) else raw
                                    stickX = knob.x / radiusPx
                                    stickY = knob.y / radiusPx
                                },
                                onDragEnd = {
                                    knob = Offset.Zero
                                    stickX = 0f
                                    stickY = 0f
                                },
                                onDragCancel = {
                                    knob = Offset.Zero
                                    stickX = 0f
                                    stickY = 0f
                                }
                            )
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset { IntOffset(knob.x.roundToInt(), knob.y.roundToInt()) }
                            .size(KNOB_DP.dp)
                            .background(UiGold)
                    )
                }
            }

            PixelButton(
                text = "BACK",
                onClick = {
                    repo.disconnect()
                    onClose()
                },
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp).width(96.dp),
                testTagName = "online_back"
            )

            if (chatOpen) {
                ChatPanel(
                    chat = state.chat,
                    channel = channel,
                    text = chatText,
                    onChannel = { channel = it },
                    onText = { if (it.length <= MAX_CHAT_CHARS) chatText = it },
                    onSend = {
                        repo.sendChat(channel, chatText)
                        chatText = ""
                    },
                    onClose = { chatOpen = false },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(0.94f)
                        .fillMaxHeight(0.5f)
                        .padding(bottom = 4.dp)
                )
            }

            AttackButton(
                onClick = {
                    val target = repo.nearestMob(ATTACK_RANGE_TILES)
                    if (target == null) {
                        scope.launch { snackbar.showSnackbar("Tidak ada musuh di dekatmu") }
                    } else {
                        attackUntilMs = System.currentTimeMillis() + ATTACK_ANIM_MS
                        repo.sendAttack(target.id)
                    }
                },
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = 12.dp, bottom = 72.dp)
            )

            PixelButton(
                text = if (chatOpen) "TUTUP" else "CHAT",
                onClick = { chatOpen = !chatOpen },
                modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp).width(120.dp),
                testTagName = "online_chat_toggle"
            )

            SnackbarHost(
                hostState = snackbar,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp)
            )
        }
    }
}

@Composable
private fun WorldMobSprite(
    mob: OnlineMob,
    x: Float,
    y: Float,
    tick: Int,
    camX: Dp,
    camY: Dp,
    tileDp: Dp
) {
    val spec = GameCatalog.monsterMap[mob.specId]
    val label = spec?.nameId ?: mob.specId
    val sprite = PixelArtAtlas.getMonsterSprite(
        monsterId = mob.specId,
        frame = tick,
        bossPhase = 1,
        animState = mob.animState,
        facing = mob.facing
    )
    val left = camX + tileDp * x
    val top = camY + tileDp * y
    val ratio = if (mob.maxHp > 0) (mob.hp.toFloat() / mob.maxHp).coerceIn(0f, 1f) else 0f

    PixelSpriteView(
        bitmap = sprite,
        contentDescription = label,
        modifier = Modifier.offset(x = left, y = top).size(tileDp)
    )
    // HP bar: hijau di hp penuh, merah saat hampir habis.
    Box(modifier = Modifier.offset(x = left, y = top - 8.dp).width(tileDp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(HP_BAR_HEIGHT_DP.dp)
                .background(Color(0xFF000000))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(ratio)
                .height(HP_BAR_HEIGHT_DP.dp)
                .background(lerp(Color(0xFFE53935), Color(0xFF43A047), ratio))
        )
    }
    Box(
        modifier = Modifier.offset(x = left - tileDp, y = top - 20.dp).width(tileDp * 3),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = UiCream,
            modifier = Modifier.background(Color(0x99000000)).padding(horizontal = 4.dp)
        )
    }
}

@Composable
private fun AttackButton(onClick: () -> Unit, modifier: Modifier) {
    Box(
        modifier = modifier
            .size(ATTACK_BUTTON_DP.dp)
            .clip(CircleShape)
            .background(BRONZE)
            .border(2.dp, UiGold, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "ATK", color = UiCream, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun WorldPlayerSprite(
    label: String,
    x: Float,
    y: Float,
    dir: Direction,
    anim: PlayerAnimState,
    tick: Int,
    camX: Dp,
    camY: Dp,
    tileDp: Dp
) {
    val sprite = PixelArtAtlas.getPlayerSprite(
        path = HeroPath.SWORD,
        skin = SkinTone.SKIN_1,
        hair = HairColor.BROWN,
        dir = dir,
        anim = anim,
        frame = tick
    )
    val left = camX + tileDp * x
    val top = camY + tileDp * y
    PixelSpriteView(
        bitmap = sprite,
        contentDescription = label,
        modifier = Modifier.offset(x = left, y = top).size(tileDp)
    )
    Box(
        modifier = Modifier.offset(x = left - tileDp, y = top - 16.dp).width(tileDp * 3),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = UiCream,
            modifier = Modifier.background(Color(0x99000000)).padding(horizontal = 4.dp)
        )
    }
}

@Composable
private fun ChatPanel(
    chat: List<ChatEntry>,
    channel: String,
    text: String,
    onChannel: (String) -> Unit,
    onText: (String) -> Unit,
    onSend: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier
) {
    val listState = rememberLazyListState()
    LaunchedEffect(chat.size) {
        if (chat.isNotEmpty()) listState.animateScrollToItem(chat.lastIndex)
    }

    PixelPanel(modifier = modifier, contentPadding = PaddingValues(0.dp)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Header: geser ke bawah untuk menutup.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(onClose) {
                        var acc = 0f
                        detectVerticalDragGestures(
                            onDragStart = { acc = 0f },
                            onDragEnd = { if (acc > SWIPE_CLOSE_PX) onClose() },
                            onVerticalDrag = { change, drag ->
                                change.consume()
                                acc += drag
                            }
                        )
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "CHAT",
                    color = UiGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                PixelButton(
                    text = if (channel == "LOCAL") "> LOCAL" else "LOCAL",
                    onClick = { onChannel("LOCAL") },
                    testTagName = "online_chat_local"
                )
                PixelButton(
                    text = if (channel == "GLOBAL") "> GLOBAL" else "GLOBAL",
                    onClick = { onChannel("GLOBAL") },
                    testTagName = "online_chat_global"
                )
                PixelButton(
                    text = "X",
                    onClick = onClose,
                    testTagName = "online_chat_close"
                )
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) {
                items(chat) { entry -> ChatLine(entry) }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = text,
                    onValueChange = onText,
                    singleLine = true,
                    placeholder = { Text("Tulis pesan...") },
                    colors = chatFieldColors(),
                    modifier = Modifier.weight(1f)
                )
                PixelButton(
                    text = "KIRIM",
                    onClick = onSend,
                    enabled = text.isNotBlank(),
                    testTagName = "online_chat_send"
                )
            }
        }
    }
}

@Composable
private fun ChatLine(entry: ChatEntry) {
    // Badge channel di depan baris: [LOCAL] atau [GLOBAL].
    val color = if (entry.isLocal) UiCream else UiGold
    Text(
        text = "[${entry.channel}] [Lv.${entry.fromLevel}] ${entry.fromName}: ${entry.text}",
        style = MaterialTheme.typography.labelSmall,
        color = color
    )
}

@Composable
private fun chatFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = UiGold,
    unfocusedBorderColor = UiGold.copy(alpha = 0.6f),
    focusedTextColor = UiCream,
    unfocusedTextColor = UiCream,
    cursorColor = UiGold
)

/** Langkah gerak satu frame. Collision dicek per sumbu agar bisa meluncur di dinding. */
private fun stepPlayer(
    zone: WorldZoneDef,
    x: Float,
    y: Float,
    sx: Float,
    sy: Float,
    len: Float,
    dt: Float
): Pair<Float, Float> {
    val k = min(1f, len) / len
    val step = WALK_TILES_PER_SEC * dt
    val nx = x + sx * k * step
    val ny = y + sy * k * step
    val cx = if (canStand(zone, nx, y)) nx else x
    val cy = if (canStand(zone, cx, ny)) ny else y
    return cx to cy
}

/** Empat sudut kotak pemain harus berada di tile yang tidak solid dan di dalam zona. */
private fun canStand(zone: WorldZoneDef, x: Float, y: Float): Boolean {
    val points = listOf(
        x - PLAYER_RADIUS to y - PLAYER_RADIUS,
        x + PLAYER_RADIUS to y - PLAYER_RADIUS,
        x - PLAYER_RADIUS to y + PLAYER_RADIUS,
        x + PLAYER_RADIUS to y + PLAYER_RADIUS
    )
    for ((px, py) in points) {
        val tx = floor(px).toInt()
        val ty = floor(py).toInt()
        if (tx !in 0 until zone.width || ty !in 0 until zone.height) return false
        if (GameCatalog.isSolidTile(zone.tiles[ty][tx])) return false
    }
    return true
}

private fun facingOf(x: Float, y: Float): Direction = when {
    abs(x) >= abs(y) -> if (x >= 0f) Direction.RIGHT else Direction.LEFT
    else -> if (y < 0f) Direction.UP else Direction.DOWN
}

/** Variant tile: air/portal/api beranimasi, tile lain di-hash dari koordinat (sama seperti WorldPreview). */
private fun variantFor(type: TileType, tx: Int, ty: Int, tick: Int): Int = when (type) {
    TileType.WATER, TileType.SHORELINE_WATER, TileType.WOODEN_DOCK, TileType.OASIS -> tick % 6
    TileType.TORCH, TileType.PORTAL -> (tick / 2) % 6
    else -> (tx * 3 + ty * 7) % 6
}
