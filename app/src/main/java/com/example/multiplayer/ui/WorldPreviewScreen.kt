package com.example.multiplayer.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.model.Direction
import com.example.model.EnemyAnimState
import com.example.model.GameCatalog
import com.example.model.HairColor
import com.example.model.HeroPath
import com.example.model.PlayerAnimState
import com.example.model.SkinTone
import com.example.model.TileType
import com.example.multiplayer.world.WorldPortalDef
import com.example.multiplayer.world.WorldZoneDef
import com.example.multiplayer.world.WorldZoneRegistry
import com.example.pixel.PixelArtAtlas
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.components.PixelSpriteView
import com.example.ui.theme.*
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay

private const val TILE_DP = 36
private const val FRAME_MS = 120L
private const val STICK_RADIUS_DP = 44
private const val KNOB_DP = 40
private const val PLAYER_RADIUS = 0.3f        // setengah lebar kotak collision pemain (tile)
private const val PLAYER_SPEED_TILES = 1.5f   // tile per detik
private const val JOY_DEAD_ZONE = 0.15f

internal data class PlayerStep(
    val x: Float,
    val y: Float,
    val moving: Boolean,
    val facing: Direction?,
    val portal: WorldPortalDef?
)

/**
 * Satu langkah gerak kontinu. joyX/joyY dalam rentang -1..1 (knob relatif pusat).
 * Diagonal dinormalisasi sehingga kecepatan maksimum tetap PLAYER_SPEED_TILES.
 * Collision per sumbu: sumbu yang menabrak dibekukan, sumbu lain tetap jalan (slide).
 */
internal fun stepPlayer(zone: WorldZoneDef, x: Float, y: Float, joyX: Float, joyY: Float, dt: Float): PlayerStep {
    val len = hypot(joyX, joyY)
    if (len < JOY_DEAD_ZONE) return PlayerStep(x, y, false, null, null)
    val mag = ((len - JOY_DEAD_ZONE) / (1f - JOY_DEAD_ZONE)).coerceIn(0f, 1f)
    val vx = joyX / len * mag * PLAYER_SPEED_TILES * dt
    val vy = joyY / len * mag * PLAYER_SPEED_TILES * dt
    var nx = x
    var ny = y
    if (!isBlockedAt(zone, nx + vx, ny)) nx += vx
    if (!isBlockedAt(zone, nx, ny + vy)) ny += vy
    return PlayerStep(nx, ny, true, facingOf(joyX, joyY), portalAt(zone, nx, ny))
}

/** Kotak collision pemain menyentuh tile solid atau di luar zona. */
internal fun isBlockedAt(zone: WorldZoneDef, x: Float, y: Float): Boolean {
    val x0 = floor(x - PLAYER_RADIUS).toInt()
    val x1 = floor(x + PLAYER_RADIUS).toInt()
    val y0 = floor(y - PLAYER_RADIUS).toInt()
    val y1 = floor(y + PLAYER_RADIUS).toInt()
    for (ty in y0..y1) {
        for (tx in x0..x1) {
            if (tx < 0 || ty < 0 || tx >= zone.width || ty >= zone.height) return true
            if (GameCatalog.isSolidTile(zone.tiles[ty][tx])) return true
        }
    }
    return false
}

/** Portal di tile tempat pusat pemain berada, atau null. */
internal fun portalAt(zone: WorldZoneDef, x: Float, y: Float): WorldPortalDef? {
    val tx = floor(x).toInt()
    val ty = floor(y).toInt()
    return zone.portals.firstOrNull { it.portalX == tx && it.portalY == ty }
}

private fun facingOf(dx: Float, dy: Float): Direction =
    if (abs(dx) > abs(dy)) {
        if (dx > 0f) Direction.RIGHT else Direction.LEFT
    } else {
        if (dy > 0f) Direction.DOWN else Direction.UP
    }

/**
 * Preview world (client saja, tanpa combat/inventory). Koordinat pemain float dalam tile
 * (5.5 = tengah tile 5). Gerak kontinu per frame via withFrameNanos.
 */
@Composable
fun WorldPreviewScreen(startZoneId: String, onClose: () -> Unit) {
    val context = LocalContext.current
    remember(context) { WorldZoneRegistry.loadAll(context) }

    val startZone = WorldZoneRegistry.get(startZoneId)
    var zoneId by remember { mutableStateOf(startZoneId) }
    var playerX by remember { mutableFloatStateOf((startZone?.defaultSpawnX ?: 0) + 0.5f) }
    var playerY by remember { mutableFloatStateOf((startZone?.defaultSpawnY ?: 0) + 0.5f) }
    var facing by remember { mutableStateOf(Direction.DOWN) }
    var moving by remember { mutableStateOf(false) }
    var stickX by remember { mutableFloatStateOf(0f) }
    var stickY by remember { mutableFloatStateOf(0f) }
    var tick by remember { mutableIntStateOf(0) }
    var notice by remember { mutableStateOf<String?>(null) }

    val zone = WorldZoneRegistry.get(zoneId)
    val mobs = remember(zoneId) {
        zone?.let { spawnPreviewMobs(it, it.defaultSpawnX, it.defaultSpawnY, it.id.hashCode().toLong()) } ?: emptyList()
    }

    // Animasi ringan (frame sprite, bob mob, api/air).
    LaunchedEffect(Unit) {
        while (true) {
            delay(FRAME_MS)
            tick += 1
        }
    }

    // Gerak kontinu: dt dari frame callback, dibatasi agar tidak melompat saat app di-pause.
    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                val prev = lastNanos
                lastNanos = now
                if (prev != 0L) {
                    val dt = ((now - prev) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    val z = WorldZoneRegistry.get(zoneId)
                    if (z != null) {
                        val s = stepPlayer(z, playerX, playerY, stickX, stickY, dt)
                        playerX = s.x
                        playerY = s.y
                        moving = s.moving
                        s.facing?.let { facing = it }
                        val p = s.portal
                        if (p != null) {
                            val target = WorldZoneRegistry.get(p.toZoneId)
                            if (target != null) {
                                notice = null
                                zoneId = target.id
                                playerX = p.targetX + 0.5f
                                playerY = p.targetY + 0.5f
                            } else {
                                notice = "Gerbang belum tersedia"
                            }
                        }
                    }
                }
                Unit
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
                Text(text = "Zona tidak ditemukan: $zoneId", color = UiCream)
                Spacer(modifier = Modifier.height(12.dp))
                PixelButton(text = "BACK", onClick = onClose, testTagName = "world_back")
            }
            return@Box
        }

        val density = LocalDensity.current
        val radiusPx = with(density) { STICK_RADIUS_DP.dp.toPx() }
        var knob by remember { mutableStateOf(Offset.Zero) }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val tileDp = TILE_DP.dp
            // Kamera: pusat pemain (playerX, playerY dalam tile) berada di tengah layar.
            val camX = maxWidth / 2 - tileDp * playerX
            val camY = maxHeight / 2 - tileDp * playerY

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

                // Mob ambient: idle bob saja, di-cull di luar viewport.
                for ((i, mob) in mobs.withIndex()) {
                    val sx = cx + mob.x * t
                    val sy = cy + mob.y * t
                    if (sx < -2f * t || sx > size.width + 2f * t || sy < -3f * t || sy > size.height + 2f * t) continue
                    val bmp = PixelArtAtlas.getMonsterSprite(
                        mob.spec.id,
                        tick / 4 + i,
                        1,
                        EnemyAnimState.IDLE,
                        mob.facing
                    )
                    val renderH = mob.spec.heightPx * 0.85f / 32f * t
                    val renderW = renderH * bmp.width.toFloat() / bmp.height.coerceAtLeast(1)
                    val bob = sin(tick * 0.25f + i) * t * 0.04f
                    drawImage(
                        image = bmp,
                        dstOffset = IntOffset((sx - renderW / 2f).roundToInt(), (sy - renderH + bob).roundToInt()),
                        dstSize = IntSize(renderW.roundToInt(), renderH.roundToInt()),
                        filterQuality = FilterQuality.None
                    )
                }
            }

            val sprite = PixelArtAtlas.getPlayerSprite(
                path = HeroPath.SWORD,
                skin = SkinTone.SKIN_1,
                hair = HairColor.BROWN,
                dir = facing,
                anim = if (moving) PlayerAnimState.WALK else PlayerAnimState.IDLE,
                frame = tick
            )
            // Sprite selalu di tengah layar (kamera mengikuti pemain).
            PixelSpriteView(
                bitmap = sprite,
                contentDescription = "Pemain",
                modifier = Modifier
                    .offset(x = maxWidth / 2 - tileDp / 2, y = maxHeight / 2 - tileDp / 2)
                    .size(tileDp)
            )
        }

        // ---- HUD (mock, tanpa logika gameplay) ----
        WorldPreviewTopLeft(
            onBack = onClose,
            modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
        )
        WorldMinimap(
            zone = zone,
            playerX = playerX,
            playerY = playerY,
            modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
        )

        PixelPanel(modifier = Modifier.align(Alignment.TopCenter).padding(top = 136.dp)) {
            Text(
                text = "${zone.name.uppercase()} · ${zone.type.uppercase()}",
                color = UiGold,
                fontWeight = FontWeight.Bold
            )
        }
        notice?.let { msg ->
            Text(
                text = msg,
                color = UiCream,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 176.dp)
            )
        }

        // Joystick (bottom-left), vektor kontinu dari posisi knob.
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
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

        WorldPreviewMenu(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 140.dp))
        WorldPreviewSkillsAndAttack(modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp))
    }
}

/** Variant tile: air/portal/api beranimasi, tile lain di-hash dari koordinat (sama seperti HUD). */
private fun variantFor(type: TileType, tx: Int, ty: Int, tick: Int): Int = when (type) {
    TileType.WATER, TileType.SHORELINE_WATER, TileType.WOODEN_DOCK, TileType.OASIS -> tick % 6
    TileType.TORCH, TileType.PORTAL -> (tick / 2) % 6
    else -> (tx * 3 + ty * 7) % 6
}
