package com.example.multiplayer.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.model.GameCatalog
import com.example.model.HairColor
import com.example.model.HeroPath
import com.example.model.PlayerAnimState
import com.example.model.SkinTone
import com.example.model.TileType
import com.example.multiplayer.world.WorldZoneRegistry
import com.example.pixel.PixelArtAtlas
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.components.PixelSpriteView
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private const val TILE_DP = 36
private const val FRAME_MS = 120L
private const val STEP_MS = 667L
private const val STICK_DEAD_ZONE = 0.3f
private const val STICK_RADIUS_DP = 44
private const val KNOB_DP = 40

/**
 * Preview world (client saja, tanpa combat/NPC/inventory). Tilemap dirender via
 * PixelArtAtlas.getTile, kamera mengikuti pemain, collision lewat GameCatalog.isSolidTile.
 */
@Composable
fun WorldPreviewScreen(startZoneId: String, onClose: () -> Unit) {
    val context = LocalContext.current
    remember(context) { WorldZoneRegistry.loadAll(context) }

    val startZone = WorldZoneRegistry.get(startZoneId)
    var zoneId by remember { mutableStateOf(startZoneId) }
    var playerX by remember { mutableIntStateOf(startZone?.defaultSpawnX ?: 0) }
    var playerY by remember { mutableIntStateOf(startZone?.defaultSpawnY ?: 0) }
    var facing by remember { mutableStateOf(Direction.DOWN) }
    var moving by remember { mutableStateOf(false) }
    var stickX by remember { mutableFloatStateOf(0f) }
    var stickY by remember { mutableFloatStateOf(0f) }
    var tick by remember { mutableIntStateOf(0) }
    var notice by remember { mutableStateOf<String?>(null) }

    val zone = WorldZoneRegistry.get(zoneId)
    val (dirX, dirY) = stickStep(stickX, stickY)

    // Animasi ringan (frame sprite, air, api).
    LaunchedEffect(Unit) {
        while (true) {
            delay(FRAME_MS)
            tick += 1
        }
    }

    // Gerak per tile selama joystick ditahan. Berhenti saat zona berganti (portal) lalu dimulai ulang.
    LaunchedEffect(dirX, dirY, zoneId) {
        if (dirX == 0 && dirY == 0) {
            moving = false
            return@LaunchedEffect
        }
        while (true) {
            val z = WorldZoneRegistry.get(zoneId) ?: break
            facing = directionOf(dirX, dirY)
            moving = true
            val nx = playerX + dirX
            val ny = playerY + dirY
            val inside = nx in 0 until z.width && ny in 0 until z.height
            if (inside && !GameCatalog.isSolidTile(z.tiles[ny][nx])) {
                playerX = nx
                playerY = ny
                val portal = z.portals.firstOrNull { it.portalX == nx && it.portalY == ny }
                if (portal != null) {
                    val target = WorldZoneRegistry.get(portal.toZoneId)
                    if (target != null) {
                        notice = null
                        zoneId = target.id
                        playerX = portal.targetX
                        playerY = portal.targetY
                        break
                    } else {
                        notice = "Gerbang belum tersedia"
                    }
                }
            }
            delay(STEP_MS)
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
            // Kamera: pusat tile pemain berada di tengah layar.
            val camX = maxWidth / 2 - tileDp * playerX - tileDp / 2
            val camY = maxHeight / 2 - tileDp * playerY - tileDp / 2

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

            val sprite = PixelArtAtlas.getPlayerSprite(
                path = HeroPath.SWORD,
                skin = SkinTone.SKIN_1,
                hair = HairColor.BROWN,
                dir = facing,
                anim = if (moving) PlayerAnimState.WALK else PlayerAnimState.IDLE,
                frame = tick
            )
            PixelSpriteView(
                bitmap = sprite,
                contentDescription = "Pemain",
                modifier = Modifier
                    .offset(x = camX + tileDp * playerX, y = camY + tileDp * playerY)
                    .size(tileDp)
            )

            PixelPanel(modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp)) {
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
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 64.dp)
                )
            }

            Column(
                modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
                horizontalAlignment = Alignment.Start
            ) {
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
                Spacer(modifier = Modifier.height(8.dp))
                PixelButton(
                    text = "BACK",
                    onClick = onClose,
                    modifier = Modifier.width(120.dp),
                    testTagName = "world_back"
                )
            }
        }
    }
}

/** Arah 4-way dari vektor joystick; (0,0) jika di dalam dead zone. */
private fun stickStep(x: Float, y: Float): Pair<Int, Int> {
    val ax = abs(x)
    val ay = abs(y)
    if (ax < STICK_DEAD_ZONE && ay < STICK_DEAD_ZONE) return 0 to 0
    return if (ax >= ay) {
        (if (x > 0f) 1 else -1) to 0
    } else {
        0 to (if (y > 0f) 1 else -1)
    }
}

private fun directionOf(dx: Int, dy: Int): Direction = when {
    dx > 0 -> Direction.RIGHT
    dx < 0 -> Direction.LEFT
    dy < 0 -> Direction.UP
    else -> Direction.DOWN
}

/** Variant tile: air/portal/api beranimasi, tile lain di-hash dari koordinat (sama seperti HUD). */
private fun variantFor(type: TileType, tx: Int, ty: Int, tick: Int): Int = when (type) {
    TileType.WATER, TileType.SHORELINE_WATER, TileType.WOODEN_DOCK, TileType.OASIS -> tick % 6
    TileType.TORCH, TileType.PORTAL -> (tick / 2) % 6
    else -> (tx * 3 + ty * 7) % 6
}
