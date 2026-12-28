package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.engine.GameUiState
import com.example.engine.GameViewModel
import com.example.model.*
import com.example.pixel.HudFrameStyle
import com.example.pixel.PixelArtAtlas
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.components.PixelRoundSpriteButton
import com.example.ui.components.PixelSpriteView
import com.example.ui.components.PixelStatBar
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GameHudScreen(
    viewModel: GameViewModel,
    state: GameUiState
) {
    val lang = state.settings.language
    val isId = lang == AppLanguage.ID
    val stats = state.computeStats()
    val lanStatus by viewModel.lan.status.collectAsStateWithLifecycle()
    val peers by viewModel.lan.peers.collectAsStateWithLifecycle()
    val zoneMap = GameCatalog.zones[state.currentZone]!!
    val interior = state.activeInterior()
    val activeWidth = interior?.width ?: zoneMap.width
    val activeHeight = interior?.height ?: zoneMap.height
    val activeTiles = interior?.tiles ?: zoneMap.tiles
    val activeChests = interior?.chests ?: zoneMap.chests
    val currentPhase = state.currentTimePhase()

    // Pixel zoom scale: crisp integer 3x scaling
    val pixelScale = 3f
    val latestState by rememberUpdatedState(state)

    Box(modifier = Modifier.fillMaxSize().background(UiShadow)) {
        // ==============================================
        // 1. REAL-TIME 16-BIT PIXEL WORLD CANVAS
        // ==============================================
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { intSize ->
                    viewModel.updateViewportSize(
                        intSize.width.toFloat(),
                        intSize.height.toFloat(),
                        pixelScale
                    )
                }
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            val cur = latestState
                            if (cur.isEditHudMode || cur.activeModal != ActiveModal.NONE) continue
                            val change = event.changes.firstOrNull() ?: continue
                            if (change.type == PointerType.Mouse) {
                                if (event.type == PointerEventType.Press) {
                                    val isRight = event.buttons.isSecondaryPressed
                                    val worldX = cur.cameraX + (change.position.x / pixelScale)
                                    val worldY = cur.cameraY + (change.position.y / pixelScale)
                                    viewModel.handleCanvasClick(worldX, worldY, isRightClick = isRight)
                                    change.consume()
                                }
                            } else if (cur.settings.controlMode == ControlMode.TAP_TO_MOVE) {
                                if (event.type == PointerEventType.Press) {
                                    val worldX = cur.cameraX + (change.position.x / pixelScale)
                                    val worldY = cur.cameraY + (change.position.y / pixelScale)
                                    viewModel.setTapMoveTarget(worldX, worldY)
                                }
                            }
                        }
                    }
                }
        ) {
            val viewW = size.width / pixelScale
            val viewH = size.height / pixelScale
            val quality = state.settings.effectQuality
            val shakeAmp = if (quality == EffectQuality.LOW) 0f else state.cameraShake
            val shakeX = if (shakeAmp > 0.1f) ((state.tickCounter % 3L - 1L) * shakeAmp * 0.7f) else 0f
            val shakeY = if (shakeAmp > 0.1f) (((state.tickCounter + 1L) % 3L - 1L) * shakeAmp * 0.7f) else 0f
            val camX = state.cameraX + shakeX
            val camY = state.cameraY + shakeY

            val startCol = (camX / 32f).toInt().coerceAtLeast(0)
            val endCol = ((camX + viewW) / 32f).toInt().coerceAtMost(activeWidth - 1)
            val startRow = (camY / 32f).toInt().coerceAtLeast(0)
            val endRow = ((camY + viewH) / 32f).toInt().coerceAtMost(activeHeight - 1)
            val waterAnimVariant = if (quality == EffectQuality.LOW) 0 else ((state.tickCounter / (if (quality == EffectQuality.VERY_HIGH) 6L else 10L)) % 6L).toInt()
            val fxAnimVariant = if (quality == EffectQuality.LOW) 0 else ((state.tickCounter / 14L) % 6L).toInt()

            // Draw Tiles (nearest-neighbor FilterQuality.None, seam-free integer spans)
            for (ty in startRow..endRow) {
                for (tx in startCol..endCol) {
                    var tileType = activeTiles[ty][tx]
                    if (tileType == TileType.CHEST_CLOSED) {
                        val chest = activeChests.firstOrNull { it.tileX == tx && it.tileY == ty }
                        if (chest != null && chest.id in state.openedChests) {
                            tileType = TileType.CHEST_OPEN
                        }
                    }
                    val variant = when (tileType) {
                        TileType.WATER, TileType.SHORELINE_WATER, TileType.WOODEN_DOCK, TileType.OASIS -> waterAnimVariant
                        TileType.TORCH, TileType.PORTAL -> fxAnimVariant
                        else -> (tx * 3 + ty * 7) % 6
                    }
                    val tileBmp = PixelArtAtlas.getTile(tileType, variant)
                    val sx = ((tx * 32f - camX) * pixelScale).roundToInt()
                    val nextSx = (((tx + 1) * 32f - camX) * pixelScale).roundToInt()
                    val sy = ((ty * 32f - camY) * pixelScale).roundToInt()
                    val nextSy = (((ty + 1) * 32f - camY) * pixelScale).roundToInt()
                    drawImage(
                        image = tileBmp,
                        dstOffset = IntOffset(sx, sy),
                        dstSize = IntSize((nextSx - sx).coerceAtLeast(1), (nextSy - sy).coerceAtLeast(1)),
                        filterQuality = FilterQuality.None
                    )
                }
            }

            // Highlight Enterable Building Doors (Outdoors) or Exit Door (Indoors)
            val bobOffset = sin(state.tickCounter * 0.1f) * 2.5f
            if (interior == null) {
                zoneMap.doors.forEach { door ->
                    val cx = (door.tileX * 32f + 16f - camX) * pixelScale
                    val cy = (door.tileY * 32f + 4f + bobOffset - camY) * pixelScale
                    drawCircle(color = UiGold.copy(alpha = 0.85f), radius = 4.5f * pixelScale, center = Offset(cx, cy))
                    drawCircle(color = UiCream, radius = 2f * pixelScale, center = Offset(cx, cy))
                }
            } else {
                val ex = (interior.exitTileX * 32f + 16f - camX) * pixelScale
                val ey = (interior.exitTileY * 32f + 14f + bobOffset - camY) * pixelScale
                drawCircle(color = WindLight.copy(alpha = 0.88f), radius = 5f * pixelScale, center = Offset(ex, ey))
                drawCircle(color = UiWhite, radius = 2.2f * pixelScale, center = Offset(ex, ey))
            }

            // Draw NPCs (48x64 high-res pixel sprites with built-in ground shadow, filtered by TimePhase)
            val npcFrame = if (quality == EffectQuality.LOW) 0 else ((state.tickCounter / 14L) % 4L).toInt()
            GameCatalog.npcs.filter { npc ->
                val inContext = if (interior != null) npc.interiorId == interior.buildingId
                else npc.zoneId == state.currentZone && npc.interiorId == null
                inContext && npc.isAvailableAt(currentPhase)
            }.forEach { npc ->
                val bmp = PixelArtAtlas.getNpcSprite(npc.id, npcFrame, npc.race)
                val wx = npc.tileX * 32f + 16f
                val wy = npc.tileY * 32f + 24f
                val renderW = 36f
                val renderH = 48f
                val dx = ((wx - renderW / 2f - camX) * pixelScale).roundToInt()
                val dy = ((wy - renderH - camY) * pixelScale).roundToInt()
                drawImage(
                    image = bmp,
                    dstOffset = IntOffset(dx, dy),
                    dstSize = IntSize((renderW * pixelScale).roundToInt(), (renderH * pixelScale).roundToInt()),
                    filterQuality = FilterQuality.None
                )
                val qid = npc.questId
                if (qid != null && state.quests[qid]?.completed != true) {
                    val badgeColor = if (state.quests[qid]?.accepted == true) UiGold else FireLight
                    drawCircle(
                        color = badgeColor,
                        radius = 5f * pixelScale,
                        center = Offset((wx - camX) * pixelScale, (wy - 54f - camY) * pixelScale)
                    )
                }
            }

            if (interior == null) {
                // Draw Enemy Attack Telegraphs (melee AOE danger ring or ranged aim reticle)
                state.enemies.filter { !it.isDead && it.telegraphTimer > 0f }.forEach { en ->
                    if (en.spec.attackRange <= 100f) {
                        val rad = (if (en.spec.isBoss) 68f else 44f) * pixelScale
                        val center = Offset((en.telegraphX - camX) * pixelScale, (en.telegraphY - camY) * pixelScale)
                        drawCircle(color = UiBloodRed.copy(alpha = 0.28f), radius = rad, center = center)
                        drawCircle(color = FireMid, radius = rad, center = center, style = Stroke(width = 3.dp.toPx()))
                    } else {
                        val center = Offset((en.telegraphX - camX) * pixelScale, (en.telegraphY - camY) * pixelScale)
                        drawCircle(
                            color = en.spec.element.light.copy(alpha = 0.65f),
                            radius = 16f * pixelScale,
                            center = center,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }

                // Draw Monsters & Bosses (4 animation states + anticipation frames + proportional scale)
                state.enemies.filter { !it.isDead }.forEach { en ->
                    val effectiveAnim = when {
                        en.hurtFlash > 0f && en.telegraphTimer <= 0f -> EnemyAnimState.HIT
                        en.telegraphTimer > 0f || en.attackSwingTimer > 0f -> EnemyAnimState.ATTACK
                        else -> en.animState
                    }
                    val frame = when (effectiveAnim) {
                        EnemyAnimState.ATTACK -> {
                            if (en.telegraphTimer > 0f) {
                                val prog = 1f - (en.telegraphTimer / en.telegraphMax.coerceAtLeast(0.1f)).coerceIn(0f, 1f)
                                when {
                                    prog < 0.35f -> 0
                                    prog < 0.78f -> 1
                                    else -> 2
                                }
                            } else {
                                3
                            }
                        }
                        EnemyAnimState.HIT -> if (en.hurtFlash > 0.09f) 0 else 1
                        EnemyAnimState.WALK -> ((en.stateTimer * 7f).toInt()) % 4
                        EnemyAnimState.IDLE -> ((en.stateTimer * 4.5f).toInt()) % 4
                    }
                    val bmp = PixelArtAtlas.getMonsterSprite(en.spec.id, frame, en.bossPhase, effectiveAnim, en.facing)
                    val renderH = en.spec.heightPx * 0.85f
                    val renderW = renderH * (bmp.width.toFloat() / bmp.height.coerceAtLeast(1))
                    val dx = ((en.x - renderW / 2f - camX) * pixelScale).roundToInt()
                    val dy = ((en.y - renderH - camY) * pixelScale).roundToInt()
                    drawImage(
                        image = bmp,
                        dstOffset = IntOffset(dx, dy),
                        dstSize = IntSize((renderW * pixelScale).roundToInt(), (renderH * pixelScale).roundToInt()),
                        filterQuality = FilterQuality.None
                    )
                    if (en.hurtFlash > 0f && quality != EffectQuality.LOW) {
                        drawRect(
                            color = UiWhite.copy(alpha = 0.35f),
                            topLeft = Offset(dx.toFloat(), dy.toFloat()),
                            size = Size(renderW * pixelScale, renderH * pixelScale)
                        )
                    }
                    if (!en.spec.isBoss && en.hp < en.maxHp) {
                        val bw = 28f * pixelScale
                        val bx = (en.x - camX) * pixelScale - bw / 2f
                        val by = dy.toFloat() - 8.dp.toPx()
                        drawRect(UiShadow, Offset(bx - 1f, by - 1f), Size(bw + 2f, 6.dp.toPx()))
                        drawRect(HpRedFill, Offset(bx, by), Size(bw * (en.hp.toFloat() / en.maxHp), 4.dp.toPx()))
                    }
                }

                // Draw LAN Co-op Peers in same zone
                peers.values.filter { it.zoneId == state.currentZone }.forEach { peer ->
                    val pFrame = ((state.tickCounter / 8L) % peer.animState.frameCount.coerceAtLeast(1)).toInt()
                    val pBmp = PixelArtAtlas.getPlayerSprite(
                        peer.path, peer.skin, peer.hair, peer.facing, peer.animState, pFrame, peer.appearance
                    )
                    val dx = ((peer.x - 16f - camX) * pixelScale).roundToInt()
                    val dy = ((peer.y - 44f - camY) * pixelScale).roundToInt()
                    drawImage(
                        image = pBmp,
                        dstOffset = IntOffset(dx, dy),
                        dstSize = IntSize((32f * pixelScale).roundToInt(), (48f * pixelScale).roundToInt()),
                        filterQuality = FilterQuality.None
                    )
                }
            }

            // Draw Local Player (bottom-center anchor)
            val pFrame = (state.animTimer * state.animState.fps).toInt()
            val playerBmp = PixelArtAtlas.getPlayerSprite(
                state.path, state.skin, state.hair, state.facing, state.animState, pFrame, state.appearance
            )
            drawOval(
                color = Color.Black.copy(alpha = 0.4f),
                topLeft = Offset((state.playerX - 10f - camX) * pixelScale, (state.playerY - 4f - camY) * pixelScale),
                size = Size(20f * pixelScale, 7f * pixelScale)
            )
            val pxScreen = ((state.playerX - 16f - camX) * pixelScale).roundToInt()
            val pyScreen = ((state.playerY - 44f - camY) * pixelScale).roundToInt()
            drawImage(
                image = playerBmp,
                dstOffset = IntOffset(pxScreen, pyScreen),
                dstSize = IntSize((32f * pixelScale).roundToInt(), (48f * pixelScale).roundToInt()),
                alpha = if (state.dodgeTimer > 0f || state.hurtInvulnTimer > 0f) 0.6f else 1f,
                filterQuality = FilterQuality.None
            )

            // Draw Projectiles
            state.projectiles.forEach { proj ->
                val center = Offset((proj.x - camX) * pixelScale, (proj.y - camY) * pixelScale)
                drawCircle(color = proj.element.shadow, radius = 8f * pixelScale, center = center)
                drawCircle(color = proj.element.mid, radius = 6f * pixelScale, center = center)
                if (quality != EffectQuality.LOW) {
                    drawCircle(color = proj.element.light, radius = 3f * pixelScale, center = center)
                }
            }

            // Draw Active VFX (scaled by EffectQuality)
            val vfxListToDraw = when (quality) {
                EffectQuality.VERY_HIGH -> state.vfxList
                EffectQuality.HIGH -> state.vfxList
                EffectQuality.MEDIUM -> state.vfxList.takeLast(10)
                EffectQuality.LOW -> state.vfxList.takeLast(4)
                else -> state.vfxList.takeLast(10)
            }
            vfxListToDraw.forEach { vfx ->
                val f = ((vfx.timer / vfx.duration) * 4f).toInt().coerceIn(0, 3)
                val vBmp = PixelArtAtlas.getVfx(vfx.type, f, vfx.dir)
                val vw = vBmp.width * pixelScale
                val vh = vBmp.height * pixelScale
                drawImage(
                    image = vBmp,
                    dstOffset = IntOffset(((vfx.x - camX) * pixelScale - vw / 2f).roundToInt(), ((vfx.y - camY) * pixelScale - vh / 2f).roundToInt()),
                    dstSize = IntSize(vw.roundToInt(), vh.roundToInt()),
                    filterQuality = FilterQuality.None
                )
            }

            // Draw Combat & Skill Pixel Particles (pure crisp pixels/lines, zero blur)
            state.particles.forEach { p ->
                val sx = ((p.x - camX) * pixelScale).roundToInt().toFloat()
                val sy = ((p.y - camY) * pixelScale).roundToInt().toFloat()
                val lifeRatio = (p.life / p.maxLife.coerceAtLeast(0.01f)).coerceIn(0f, 1f)
                val pxSize = (p.sizePx * (0.55f + 0.45f * lifeRatio) * pixelScale).roundToInt().coerceAtLeast(2).toFloat()
                when (p.shape) {
                    ParticleShape.SQUARE, ParticleShape.SMOKE -> {
                        p.outlineColor?.let { ol ->
                            drawRect(
                                color = ol,
                                topLeft = Offset(sx - 1f, sy - 1f),
                                size = Size(pxSize + 2f, pxSize + 2f)
                            )
                        }
                        drawRect(
                            color = p.color,
                            topLeft = Offset(sx, sy),
                            size = Size(pxSize, pxSize)
                        )
                    }
                    ParticleShape.STREAK -> {
                        val mag = kotlin.math.hypot(p.vx, p.vy).coerceAtLeast(1f)
                        val len = (7f + p.sizePx * 2f) * lifeRatio * pixelScale
                        val ex = sx - (p.vx / mag) * len
                        val ey = sy - (p.vy / mag) * len
                        drawLine(
                            color = p.color,
                            start = Offset(sx, sy),
                            end = Offset(ex, ey),
                            strokeWidth = (p.sizePx * pixelScale).coerceAtLeast(1.5f)
                        )
                    }
                    ParticleShape.LIGHTNING_BRANCH -> {
                        val ex = ((p.endX - camX) * pixelScale).roundToInt().toFloat()
                        val ey = ((p.endY - camY) * pixelScale).roundToInt().toFloat()
                        val jitter = if ((state.tickCounter % 2L) == 0L) 6f * pixelScale else -6f * pixelScale
                        val mx = (sx + ex) * 0.5f + jitter
                        val my = (sy + ey) * 0.5f - jitter * 0.6f
                        val sw = (p.sizePx * pixelScale).coerceAtLeast(2f)
                        drawLine(color = p.color, start = Offset(sx, sy), end = Offset(mx, my), strokeWidth = sw)
                        drawLine(color = p.color, start = Offset(mx, my), end = Offset(ex, ey), strokeWidth = sw)
                        p.outlineColor?.let { core ->
                            drawLine(color = core, start = Offset(sx, sy), end = Offset(mx, my), strokeWidth = (sw * 0.45f).coerceAtLeast(1f))
                            drawLine(color = core, start = Offset(mx, my), end = Offset(ex, ey), strokeWidth = (sw * 0.45f).coerceAtLeast(1f))
                        }
                    }
                    ParticleShape.SPARK_CROSS -> {
                        val half = pxSize * 0.9f
                        drawRect(color = p.color, topLeft = Offset(sx - half, sy - 1f), size = Size(half * 2f, 2f))
                        drawRect(color = p.color, topLeft = Offset(sx - 1f, sy - half), size = Size(2f, half * 2f))
                    }
                }
            }

            // Ambient Environment Pixel Particles (scaled by EffectQuality)
            val ambientCount = when (quality) {
                EffectQuality.VERY_HIGH -> 30
                EffectQuality.HIGH -> 20
                EffectQuality.MEDIUM -> 8
                EffectQuality.LOW -> 0
                else -> 0
            }
            if (ambientCount > 0 && interior == null) {
                val particleColor = when (state.currentZone) {
                    ZoneId.RIKARISU -> FireLight.copy(alpha = 0.65f)
                    ZoneId.RAPAN, ZoneId.BEACH -> StaYellowFill.copy(alpha = 0.45f)
                    ZoneId.RATAKIA, ZoneId.ROA, ZoneId.ENDLESS_DUNGEON -> DarkLight.copy(alpha = 0.55f)
                    else -> WindLight.copy(alpha = 0.50f)
                }
                val tSec = state.tickCounter * 0.04f
                for (i in 0 until ambientCount) {
                    val baseX = ((i * 73.1f + sin(tSec + i * 0.7f) * 18f) % viewW.coerceAtLeast(64f))
                    val baseY = ((i * 47.7f + tSec * (8f + (i % 4) * 3f) + cos(tSec + i) * 6f) % viewH.coerceAtLeast(64f))
                    val sx = (baseX * pixelScale).roundToInt().toFloat()
                    val sy = (baseY * pixelScale).roundToInt().toFloat()
                    val pSize = if ((quality == EffectQuality.HIGH || quality == EffectQuality.VERY_HIGH) && i % 3 == 0) 2.5f * pixelScale else 1.8f * pixelScale
                    drawRect(
                        color = particleColor,
                        topLeft = Offset(sx, sy),
                        size = Size(pSize, pSize)
                    )
                }
            }

            // Day/Night Atmospheric Lighting Overlay (smooth continuous transition, zero blur)
            val lightingOverlay = WorldTimeHelper.computeLightingOverlay(
                timeSeconds = state.worldTimeSeconds,
                isIndoor = interior != null
            )
            if (lightingOverlay.alpha > 0.005f) {
                drawRect(
                    color = lightingOverlay,
                    topLeft = Offset.Zero,
                    size = size
                )
            }
            // Stepped pixel torch/door/portal lantern glow at dusk, night, and midnight
            if (quality != EffectQuality.LOW &&
                (currentPhase == TimePhase.SORE || currentPhase == TimePhase.MALAM || currentPhase == TimePhase.TENGAH_MALAM)
            ) {
                val lanternStrength = if (currentPhase == TimePhase.SORE) 0.55f else 1f
                for (ty in startRow..endRow) {
                    for (tx in startCol..endCol) {
                        val t = activeTiles[ty][tx]
                        val glowColor = when (t) {
                            TileType.TORCH, TileType.ANVIL_FORGE, TileType.FIRE_CRACK -> FireLight
                            TileType.HOUSE_DOOR, TileType.GRAND_GATE -> UiGold
                            TileType.PORTAL -> DarkLight
                            else -> null
                        } ?: continue
                        val cx = ((tx * 32f + 16f - camX) * pixelScale).roundToInt().toFloat()
                        val cy = ((ty * 32f + 16f - camY) * pixelScale).roundToInt().toFloat()
                        val outerR = 26f * pixelScale
                        val innerR = 14f * pixelScale
                        drawRect(
                            color = glowColor.copy(alpha = 0.08f * lanternStrength),
                            topLeft = Offset(cx - outerR, cy - outerR),
                            size = Size(outerR * 2f, outerR * 2f)
                        )
                        drawRect(
                            color = glowColor.copy(alpha = 0.14f * lanternStrength),
                            topLeft = Offset(cx - innerR, cy - innerR),
                            size = Size(innerR * 2f, innerR * 2f)
                        )
                    }
                }
            }
        }

        // Floating Combat Numbers Overlay (anchored cleanly to cameraX/cameraY)
        Box(modifier = Modifier.fillMaxSize()) {
            state.floatingTexts.forEach { ft ->
                val sxPx = ((ft.x - state.cameraX) * pixelScale).roundToInt()
                val syPx = ((ft.y - state.cameraY) * pixelScale).roundToInt()
                Box(
                    modifier = Modifier.offset { IntOffset(sxPx - 40, syPx - 18) }
                ) {
                    Text(
                        text = ft.text,
                        style = MaterialTheme.typography.labelLarge,
                        color = ft.color,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // ==============================================
        // 2. HUD OVERLAY (SAFE AREA RESPECTED + DRAGGABLE)
        // ==============================================
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(10.dp)
        ) {
            // --- TOP-LEFT: R3 Circular Gold Portrait + Level Badge + Metallic Bars + Circular Steel Pause ---
            DraggableHudItem(
                id = HudElementId.PAUSE_STATS,
                state = state,
                viewModel = viewModel,
                modifier = Modifier.align(Alignment.TopStart)
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Left column: Circular Portrait with level badge below + circular Pause button
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(width = 62.dp, height = 68.dp),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            val portraitFrame = remember { PixelArtAtlas.getRoundFrame(HudFrameStyle.GOLD) }
                            val portraitBmp = remember(state.path, state.skin, state.hair, state.appearance) {
                                PixelArtAtlas.getHeroPortrait(state.path, state.skin, state.hair, state.appearance)
                            }
                            Box(
                                modifier = Modifier.size(60.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                PixelSpriteView(portraitFrame, null, Modifier.fillMaxSize())
                                PixelSpriteView(
                                    bitmap = portraitBmp,
                                    contentDescription = state.heroName,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                )
                            }
                            // Small level badge anchored cleanly below portrait (R3 style)
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .background(Color(0xFF282018), CircleShape)
                                    .border(1.5.dp, UiGold, CircleShape)
                                    .padding(horizontal = 7.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "${state.level}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = UiGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        PixelRoundSpriteButton(
                            iconBitmap = PixelArtAtlas.getHudIcon("pause"),
                            contentDescription = "Pause",
                            frameStyle = HudFrameStyle.STEEL,
                            size = 48.dp,
                            iconSize = 22.dp,
                            testTagName = "hud_pause",
                            onClick = { viewModel.openModal(ActiveModal.PAUSE) }
                        )
                    }

                    // Right column: Dark metallic HP / MP / ST bars + Gold pouch
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        PixelStatBar("HP", state.hp, stats.maxHp, HpRedFill, HpRedBright, 160.dp, 15.dp)
                        PixelStatBar("MP", state.mp, stats.maxMp, MpBlueFill, MpBlueBright, 160.dp, 14.dp)
                        PixelStatBar("ST", state.sta, stats.maxSta, StaYellowFill, StaYellowShadow, 128.dp, 12.dp)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .background(Color(0xFF231C14).copy(alpha = 0.88f))
                                    .border(1.5.dp, UiGold)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                PixelSpriteView(PixelArtAtlas.getHudIcon("coin"), null, Modifier.size(14.dp))
                                Text(
                                    text = "${state.gold}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LightningLight,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (state.settings.showFps) {
                                Text(
                                    text = "${state.fps} FPS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WindLight,
                                    modifier = Modifier
                                        .background(Color(0xFF1F2428).copy(alpha = 0.88f))
                                        .border(1.dp, Color(0xFF7D828C))
                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            // --- TOP-CENTER: Edit HUD Banner / Zone Banner & Boss HP Bar ---
            Column(
                modifier = Modifier.align(Alignment.TopCenter),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (state.isEditHudMode) {
                    PixelPanel(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = if (isId) "MODE ATUR HUD (Seret Tombol)" else "HUD EDIT MODE (Drag Elements)",
                                style = MaterialTheme.typography.labelLarge,
                                color = UiGold
                            )
                            PixelButton(
                                text = if (isId) "Reset Posisi" else "Reset",
                                onClick = { viewModel.resetHudLayout() },
                                testTagName = "hud_edit_reset"
                            )
                            PixelButton(
                                text = if (isId) "Selesai" else "Done",
                                selected = true,
                                onClick = { viewModel.setEditHudMode(false) },
                                testTagName = "hud_edit_done"
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = state.zoneBannerText != null && !state.isEditHudMode,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    PixelPanel(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(state.zoneBannerText ?: "", style = MaterialTheme.typography.headlineMedium, color = UiGold)
                            Text(state.currentZone.subtitle(lang), style = MaterialTheme.typography.labelSmall, color = UiCream)
                        }
                    }
                }

                if (state.currentZone == ZoneId.ENDLESS_DUNGEON && !state.isEditHudMode) {
                    val aliveCount = state.enemies.count { !it.isDead }
                    val floorCleared = state.dungeonFloorCleared || (state.enemies.isNotEmpty() && aliveCount == 0)
                    PixelPanel(contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp)) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (isId) {
                                    "DUNGEON LT.${state.currentDungeonFloor}  •  REKOR: ${state.highestDungeonFloor}"
                                } else {
                                    "DUNGEON FL.${state.currentDungeonFloor}  •  BEST: ${state.highestDungeonFloor}"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = UiGold,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = when {
                                        floorCleared -> if (isId) "LANTAI BERSIH!" else "FLOOR CLEARED!"
                                        isId -> "Musuh: $aliveCount"
                                        else -> "Foes: $aliveCount"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (floorCleared) WindLight else UiCream
                                )
                                if (floorCleared) {
                                    PixelButton(
                                        text = if (isId) "Naik Lt.${state.currentDungeonFloor + 1}" else "Floor ${state.currentDungeonFloor + 1}",
                                        selected = true,
                                        onClick = { viewModel.advanceDungeonFloor() },
                                        testTagName = "hud_dungeon_next_floor"
                                    )
                                }
                                PixelButton(
                                    text = if (isId) "Keluar" else "Exit",
                                    onClick = { viewModel.exitEndlessDungeon() },
                                    testTagName = "hud_dungeon_exit"
                                )
                            }
                        }
                    }
                }

                val activeBoss = if (interior == null) {
                    state.enemies.firstOrNull { it.spec.isBoss && !it.isDead && hypot(it.x - state.playerX, it.y - state.playerY) < 380f }
                } else null
                if (activeBoss != null && !state.isEditHudMode) {
                    PixelPanel(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${activeBoss.spec.name(lang)} - PHASE ${activeBoss.bossPhase}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (activeBoss.bossPhase >= 3) FireLight else UiGold
                            )
                            PixelStatBar("BOSS", activeBoss.hp, activeBoss.maxHp, UiBloodRed, FireMid, 240.dp, 16.dp)
                        }
                    }
                }
            }

            // --- TOP-RIGHT: Framed Metallic/Wood Minimap + LAN Info + Collapsible Quest Tracker ---
            DraggableHudItem(
                id = HudElementId.MINIMAP,
                state = state,
                viewModel = viewModel,
                modifier = Modifier.align(Alignment.TopEnd)
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(118.dp)
                            .drawBehind {
                                drawRect(UiShadow)
                                val b1 = 2.dp.toPx()
                                drawRect(UiGold, Offset(b1, b1), Size(size.width - b1 * 2, size.height - b1 * 2))
                                val b2 = 4.dp.toPx()
                                drawRect(Color(0xFF4A3520), Offset(b2, b2), Size(size.width - b2 * 2, size.height - b2 * 2))
                                val b3 = 6.dp.toPx()
                                drawRect(UiShadow, Offset(b3, b3), Size(size.width - b3 * 2, size.height - b3 * 2))
                                val rv = 3.5.dp.toPx()
                                drawRect(UiGold, Offset(b2, b2), Size(rv, rv))
                                drawRect(UiGold, Offset(size.width - b2 - rv, b2), Size(rv, rv))
                                drawRect(UiGold, Offset(b2, size.height - b2 - rv), Size(rv, rv))
                                drawRect(UiGold, Offset(size.width - b2 - rv, size.height - b2 - rv), Size(rv, rv))
                            }
                            .padding(6.dp)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cw = size.width / activeWidth
                            val ch = size.height / activeHeight
                            for (ty in 0 until activeHeight) {
                                for (tx in 0 until activeWidth) {
                                    val t = activeTiles[ty][tx]
                                    val col = when {
                                        t == TileType.PORTAL -> DarkLight
                                        t == TileType.STAIRS -> WindLight
                                        t == TileType.GRAND_GATE -> UiGold
                                        t == TileType.HOUSE_DOOR -> FireLight
                                        t == TileType.WATER || t == TileType.SHORELINE_WATER || t == TileType.OASIS -> WaterMid
                                        t == TileType.WOODEN_DOCK || t == TileType.BRIDGE -> Color(0xFFA07042)
                                        t == TileType.BEACH_SAND || t == TileType.SAND -> Color(0xFFDCC38A)
                                        t == TileType.INTERIOR_RUG -> UiBloodRed
                                        t == TileType.INTERIOR_FLOOR -> Color(0xFF9C724A)
                                        t == TileType.FOREST_FLOOR -> Color(0xFF31522B)
                                        GameCatalog.isSolidTile(t) -> UiMediumBrown
                                        else -> Color(0xFF4A6B42)
                                    }
                                    drawRect(col, Offset(tx * cw, ty * ch), Size(cw + 0.5f, ch + 0.5f))
                                }
                            }
                            if (interior == null) {
                                state.enemies.filter { !it.isDead }.forEach { en ->
                                    val ex = (en.x / 32f) * cw
                                    val ey = (en.y / 32f) * ch
                                    drawCircle(if (en.spec.isBoss) FireLight else UiBloodRed, radius = if (en.spec.isBoss) 3.5f else 2f, center = Offset(ex, ey))
                                }
                            }
                            drawCircle(UiWhite, radius = 3.5f, center = Offset((state.playerX / 32f) * cw, (state.playerY / 32f) * ch))
                        }
                        Text(
                            text = interior?.name(lang) ?: state.currentZone.title(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = UiCream,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .background(UiShadow.copy(alpha = 0.85f))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }

                    if (lanStatus.isActive) {
                        Text(
                            text = "LAN: ${peers.size + 1}P (${lanStatus.hostIp})",
                            style = MaterialTheme.typography.labelSmall,
                            color = WindLight,
                            modifier = Modifier
                                .background(UiDarkBrown.copy(alpha = 0.9f))
                                .border(1.5.dp, WindMid)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .testTag("hud_time_badge")
                            .background(Color(0xFF231C14).copy(alpha = 0.9f))
                            .border(1.5.dp, UiGold)
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        PixelSpriteView(
                            bitmap = PixelArtAtlas.getTimeIcon(currentPhase),
                            contentDescription = currentPhase.label(lang),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${currentPhase.label(lang)} ${WorldTimeHelper.formatClockLabel(state.worldTimeSeconds)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = UiCream,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    val activeQuest = state.quests.values.firstOrNull { it.accepted && !it.completed }
                    Box(
                        modifier = Modifier
                            .widthIn(max = 190.dp)
                            .background(Color(0xFF2B1C10).copy(alpha = 0.9f))
                            .border(2.dp, UiGold.copy(alpha = 0.9f))
                            .clickable { viewModel.toggleQuestTracker() }
                            .padding(horizontal = 7.dp, vertical = 5.dp)
                    ) {
                        if (state.questTrackerExpanded) {
                            val qData = activeQuest?.let { GameCatalog.questMap[it.questId] }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    PixelSpriteView(PixelArtAtlas.getHudIcon("quest"), null, Modifier.size(13.dp))
                                    Text(
                                        text = if (isId) "MISI AKTIF" else "QUEST",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = UiGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    PixelSpriteView(PixelArtAtlas.getHudIcon("chevron_down"), null, Modifier.size(12.dp))
                                }
                                if (qData != null && activeQuest != null) {
                                    Text(qData.title(lang), style = MaterialTheme.typography.labelSmall, color = UiWhite)
                                    Text("${activeQuest.kills}/${qData.targetCount}", style = MaterialTheme.typography.labelSmall, color = WindLight)
                                } else {
                                    Text(
                                        text = if (isId) "Bicara dengan Elin / Guild" else "Talk to Elin / Guild Master",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = UiCream
                                    )
                                }
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                PixelSpriteView(PixelArtAtlas.getHudIcon("quest"), null, Modifier.size(13.dp))
                                Text(if (isId) "MISI" else "QUEST", style = MaterialTheme.typography.labelSmall, color = UiGold)
                                PixelSpriteView(PixelArtAtlas.getHudIcon("chevron_right"), null, Modifier.size(12.dp))
                            }
                        }
                    }
                }
            }

            // --- BOTTOM-LEFT: R3 Metallic Joystick + Circular Wood/Bronze/Steel Menu Buttons ---
            Row(
                modifier = Modifier.align(Alignment.BottomStart),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DraggableHudItem(
                    id = HudElementId.JOYSTICK,
                    state = state,
                    viewModel = viewModel
                ) {
                    if (state.settings.controlMode == ControlMode.JOYSTICK) {
                        VirtualJoystick(
                            onMove = { dx, dy -> viewModel.setJoystickVector(dx, dy) }
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF282018).copy(alpha = 0.88f))
                                .border(2.dp, UiGold)
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = if (isId) "Ketuk layar untuk jalan" else "Tap map to move",
                                style = MaterialTheme.typography.labelSmall,
                                color = UiCream
                            )
                        }
                    }
                }

                DraggableHudItem(
                    id = HudElementId.QUICK_MENU,
                    state = state,
                    viewModel = viewModel
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PixelRoundSpriteButton(
                            iconBitmap = PixelArtAtlas.getHudIcon("bag"),
                            contentDescription = "Bag",
                            frameStyle = HudFrameStyle.WOOD,
                            size = 48.dp,
                            iconSize = 24.dp,
                            testTagName = "hud_bag",
                            onClick = { viewModel.openModal(ActiveModal.INVENTORY) }
                        )
                        PixelRoundSpriteButton(
                            iconBitmap = PixelArtAtlas.getHudIcon("skills"),
                            contentDescription = "Skills",
                            frameStyle = HudFrameStyle.STEEL,
                            size = 48.dp,
                            iconSize = 24.dp,
                            testTagName = "hud_skills",
                            onClick = { viewModel.openModal(ActiveModal.SKILL_TREE) }
                        )
                        PixelRoundSpriteButton(
                            iconBitmap = PixelArtAtlas.getHudIcon("craft"),
                            contentDescription = "Craft",
                            frameStyle = HudFrameStyle.WOOD,
                            size = 48.dp,
                            iconSize = 24.dp,
                            testTagName = "hud_craft",
                            onClick = { viewModel.openModal(ActiveModal.CRAFTING) }
                        )
                        PixelRoundSpriteButton(
                            iconBitmap = PixelArtAtlas.getHudIcon("quest"),
                            contentDescription = if (isId) "Jurnal Misi" else "Quest Journal",
                            frameStyle = HudFrameStyle.GOLD,
                            size = 48.dp,
                            iconSize = 24.dp,
                            testTagName = "hud_quest_journal",
                            onClick = { viewModel.openModal(ActiveModal.QUEST_LOG) }
                        )
                        PixelRoundSpriteButton(
                            iconBitmap = PixelArtAtlas.getHudIcon("chat"),
                            contentDescription = "Chat",
                            frameStyle = HudFrameStyle.BRONZE,
                            size = 48.dp,
                            iconSize = 24.dp,
                            testTagName = "hud_chat",
                            onClick = { viewModel.openModal(ActiveModal.CHAT) }
                        )
                    }
                }
            }

            // --- BOTTOM-RIGHT: Custom Circular Interact, 4 Tiered Skill Badges, Steel Potion, Bronze Dodge, Gold Attack ---
            Column(
                modifier = Modifier.align(Alignment.BottomEnd),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (state.nearbyInteractPrompt != null || state.isEditHudMode) {
                    DraggableHudItem(
                        id = HudElementId.INTERACT,
                        state = state,
                        viewModel = viewModel
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = state.nearbyInteractPrompt ?: (if (isId) "Interaksi" else "Interact"),
                                style = MaterialTheme.typography.labelSmall,
                                color = UiCream,
                                modifier = Modifier
                                    .background(Color(0xFF281C12).copy(alpha = 0.9f))
                                    .border(1.5.dp, UiGold)
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                            PixelRoundSpriteButton(
                                iconBitmap = PixelArtAtlas.getHudIcon("interact"),
                                contentDescription = state.nearbyInteractPrompt ?: "Interact",
                                frameStyle = HudFrameStyle.GOLD,
                                size = 50.dp,
                                iconSize = 26.dp,
                                testTagName = "hud_interact",
                                onClick = { viewModel.interactWithWorld() }
                            )
                        }
                    }
                }

                val skillHudIds = listOf(
                    HudElementId.SKILL_0,
                    HudElementId.SKILL_1,
                    HudElementId.SKILL_2,
                    HudElementId.SKILL_3
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (slot in 0..3) {
                        val sId = state.equippedSkills.getOrNull(slot)
                        val node = sId?.let { GameCatalog.skillMap[it] }
                        val cd = sId?.let { state.skillCooldowns[it] ?: 0f } ?: 0f
                        val canCast = node != null && cd <= 0f && state.mp >= node.mpCost
                        DraggableHudItem(
                            id = skillHudIds[slot],
                            state = state,
                            viewModel = viewModel
                        ) {
                            if (node != null) {
                                val tierColorArgb = PixelArtAtlas.skillTierFrameArgb(node.tier)
                                PixelRoundSpriteButton(
                                    iconBitmap = PixelArtAtlas.getSkillIcon(node.id, node.element, node.tier),
                                    contentDescription = node.name(lang),
                                    frameStyle = HudFrameStyle.STEEL,
                                    tierColorArgb = tierColorArgb,
                                    size = 52.dp,
                                    iconSize = 28.dp,
                                    enabled = canCast,
                                    testTagName = "hud_skill_$slot",
                                    onClick = { viewModel.triggerSkillSlot(slot) }
                                ) {
                                    if (cd > 0f) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color.Black.copy(alpha = 0.65f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${cd.toInt() + 1}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = UiWhite,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .background(Color(0xFF15294A), CircleShape)
                                            .border(1.dp, MpBlueBright, CircleShape)
                                            .padding(horizontal = 4.dp)
                                    ) {
                                        Text(
                                            text = "${node.mpCost}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MpBlueBright
                                        )
                                    }
                                }
                            } else {
                                PixelRoundSpriteButton(
                                    iconBitmap = PixelArtAtlas.getHudIcon("skills"),
                                    contentDescription = "Empty Skill Slot ${slot + 1}",
                                    frameStyle = HudFrameStyle.BRONZE,
                                    size = 52.dp,
                                    iconSize = 20.dp,
                                    enabled = false,
                                    testTagName = "hud_skill_$slot",
                                    onClick = {}
                                )
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val potionCount = state.inventory.filter {
                        it.itemId == "health_potion" || it.itemId == "elixir" || it.itemId == "bread" || it.itemId == "grilled_meat"
                    }.sumOf { it.quantity }
                    DraggableHudItem(
                        id = HudElementId.POTION,
                        state = state,
                        viewModel = viewModel
                    ) {
                        PixelRoundSpriteButton(
                            iconBitmap = PixelArtAtlas.getHudIcon("potion"),
                            contentDescription = "Potion",
                            frameStyle = HudFrameStyle.STEEL,
                            size = 50.dp,
                            iconSize = 26.dp,
                            enabled = potionCount > 0,
                            testTagName = "hud_potion",
                            onClick = { viewModel.useQuickPotion() }
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .background(UiShadow, CircleShape)
                                    .border(1.dp, if (potionCount > 0) UiGold else UiMediumBrown, CircleShape)
                                    .padding(horizontal = 5.dp)
                            ) {
                                Text(
                                    text = "$potionCount",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = UiWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    DraggableHudItem(
                        id = HudElementId.DODGE,
                        state = state,
                        viewModel = viewModel
                    ) {
                        PixelRoundSpriteButton(
                            iconBitmap = PixelArtAtlas.getHudIcon("dodge"),
                            contentDescription = "Dodge",
                            frameStyle = HudFrameStyle.BRONZE,
                            size = 62.dp,
                            iconSize = 32.dp,
                            testTagName = "hud_dodge",
                            onClick = { viewModel.triggerDodge() }
                        )
                    }

                    DraggableHudItem(
                        id = HudElementId.ATTACK,
                        state = state,
                        viewModel = viewModel
                    ) {
                        val attackIconName = when (state.path) {
                            HeroPath.MAGIC -> "attack_staff"
                            HeroPath.ARCHER -> "attack_bow"
                            HeroPath.ASSASSIN, HeroPath.BANDIT -> "attack_dagger"
                            HeroPath.ROYAL_GUARD -> "attack_shield"
                            else -> "attack_sword"
                        }
                        PixelRoundSpriteButton(
                            iconBitmap = PixelArtAtlas.getHudIcon(attackIconName),
                            contentDescription = "Attack",
                            frameStyle = HudFrameStyle.GOLD,
                            size = 88.dp,
                            iconSize = 46.dp,
                            testTagName = "hud_attack",
                            onClick = { viewModel.triggerBasicAttack() }
                        )
                    }
                }
            }
        }

        // Deren Animated Horse Travel Overlay (5-10 seconds scenic ride)
        state.horseTravel?.let { ht ->
            HorseTravelOverlay(ht = ht, state = state)
        }

        // 0.3s Black Fade Transition Overlay (Building entry/exit & Gate travel)
        if (state.transitionFadeAlpha > 0.001f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = state.transitionFadeAlpha.coerceIn(0f, 1f)))
            )
        }
    }
}

@Composable
private fun HorseTravelOverlay(
    ht: HorseTravelState,
    state: GameUiState
) {
    val lang = state.settings.language
    val isId = lang == AppLanguage.ID
    val progress = (ht.elapsedSec / ht.durationSec.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val remainingSec = ((ht.durationSec - ht.elapsedSec).coerceAtLeast(0f) + 0.5f).toInt()
    val gallopFrame = ((ht.elapsedSec * 9f).toInt()) % 4
    val horseBmp = PixelArtAtlas.getMountedHeroSprite(state.path, state.skin, state.hair, gallopFrame, state.appearance)
    val skyTint = WorldTimeHelper.computeLightingOverlay(state.worldTimeSeconds, isIndoor = false)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1410))
            .testTag("horse_travel_overlay")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val scrollPx = ht.elapsedSec * 220f

            // Sky bands
            drawRect(Color(0xFF4A7DB8), Offset.Zero, Size(w, h * 0.42f))
            drawRect(Color(0xFF7BB2D9), Offset(0f, h * 0.25f), Size(w, h * 0.20f))

            // Pixel clouds scrolling slowly
            for (c in 0..4) {
                val cx = ((c * 290f - scrollPx * 0.18f) % (w + 180f) + (w + 180f)) % (w + 180f) - 90f
                val cy = h * (0.10f + (c % 2) * 0.08f)
                drawRect(Color(0xFFF5F0E5).copy(alpha = 0.85f), Offset(cx, cy), Size(86f, 22f))
                drawRect(Color(0xFFFFFFFF).copy(alpha = 0.85f), Offset(cx + 16f, cy - 10f), Size(52f, 14f))
            }

            // Distant rolling hills
            drawRect(Color(0xFF3E6B42), Offset(0f, h * 0.42f), Size(w, h * 0.16f))
            for (m in -1..10) {
                val mx = ((m * 160f - scrollPx * 0.35f) % (w + 160f) + (w + 160f)) % (w + 160f) - 80f
                drawRect(Color(0xFF2D5434), Offset(mx, h * 0.38f), Size(110f, 34f))
            }

            // Meadow & roadside trees
            drawRect(Color(0xFF3A7332), Offset(0f, h * 0.56f), Size(w, h * 0.14f))
            for (t in 0..8) {
                val tx = ((t * 170f - scrollPx * 0.72f) % (w + 170f) + (w + 170f)) % (w + 170f) - 85f
                drawRect(Color(0xFF5C3A1E), Offset(tx + 14f, h * 0.50f), Size(12f, 36f))
                drawRect(Color(0xFF2B6B28), Offset(tx, h * 0.43f), Size(40f, 32f))
                drawRect(Color(0xFF4CA644), Offset(tx + 6f, h * 0.40f), Size(28f, 16f))
            }

            // Dirt & stone travel road
            drawRect(Color(0xFF8C6239), Offset(0f, h * 0.68f), Size(w, h * 0.18f))
            drawRect(Color(0xFFA6784B), Offset(0f, h * 0.71f), Size(w, h * 0.10f))
            for (p in 0..14) {
                val px = ((p * 110f - scrollPx * 1.15f) % (w + 110f) + (w + 110f)) % (w + 110f) - 55f
                val py = h * (0.73f + (p % 3) * 0.03f)
                drawRect(Color(0xFF5C3D21), Offset(px, py), Size(16f, 6f))
            }

            // Foreground grass + fence posts
            drawRect(Color(0xFF24471F), Offset(0f, h * 0.86f), Size(w, h * 0.14f))
            for (f in 0..9) {
                val fx = ((f * 150f - scrollPx * 1.35f) % (w + 150f) + (w + 150f)) % (w + 150f) - 75f
                drawRect(Color(0xFF6B4A2E), Offset(fx, h * 0.83f), Size(10f, 28f))
            }

            // Galloping horse hoof dust puffs
            val centerX = w * 0.5f
            val roadY = h * 0.76f
            for (d in 0..3) {
                val age = ((ht.elapsedSec * 3f + d * 0.25f) % 1f)
                val dx = centerX - 64f - age * 110f
                val dy = roadY + 12f - age * 18f
                drawRect(
                    Color(0xFFD9C29C).copy(alpha = (1f - age) * 0.7f),
                    Offset(dx, dy),
                    Size(14f * (1f - age * 0.4f), 10f * (1f - age * 0.4f))
                )
            }

            // Apply live world time atmospheric tint
            if (skyTint.alpha > 0.005f) {
                drawRect(skyTint, Offset.Zero, size)
            }
        }

        // Galloping Horse + Hero Sprite centered on the road
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = 66.dp)
        ) {
            PixelSpriteView(
                bitmap = horseBmp,
                contentDescription = if (isId) "Berkuda menuju ${ht.toZone.title(lang)}" else "Riding to ${ht.toZone.title(lang)}",
                modifier = Modifier.size(144.dp, 126.dp)
            )
        }

        // Route Banner + Progress Bar
        PixelPanel(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 18.dp)
                .widthIn(min = 300.dp, max = 460.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (isId) "PERJALANAN BERKUDA BERSAMA DEREN" else "HORSE TRAVEL WITH DEREN",
                    style = MaterialTheme.typography.labelLarge,
                    color = UiGold
                )
                Text(
                    text = "${ht.fromZone.title(lang)}  ->  ${ht.toZone.title(lang)} (${remainingSec}s)",
                    style = MaterialTheme.typography.titleMedium,
                    color = UiWhite
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .background(UiShadow)
                        .border(1.5.dp, UiGold)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress)
                            .background(WindLight)
                    )
                }
            }
        }
    }
}

@Composable
private fun DraggableHudItem(
    id: HudElementId,
    state: GameUiState,
    viewModel: GameViewModel,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val offset = state.settings.hudOffsets[id.name] ?: HudOffset()
    val density = LocalDensity.current
    val isEditing by rememberUpdatedState(state.isEditHudMode)

    Box(
        modifier = modifier
            .offset(x = offset.xDp.dp, y = offset.yDp.dp)
            .then(
                if (state.isEditHudMode) {
                    Modifier
                        .border(2.dp, FireLight)
                        .background(UiGold.copy(alpha = 0.14f))
                } else Modifier
            )
    ) {
        content()
        if (state.isEditHudMode) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .pointerInput(id) {
                        detectDragGestures(
                            onDragEnd = { viewModel.commitHudLayout() },
                            onDragCancel = { viewModel.commitHudLayout() }
                        ) { change, dragAmount ->
                            if (isEditing) {
                                change.consume()
                                with(density) {
                                    viewModel.moveHudElement(
                                        id,
                                        dragAmount.x.toDp().value,
                                        dragAmount.y.toDp().value
                                    )
                                }
                            }
                        }
                    }
            )
        }
    }
}

@Composable
private fun VirtualJoystick(
    onMove: (Float, Float) -> Unit
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    val maxRadiusPx = 96f
    val outerFrame = remember { PixelArtAtlas.getRoundFrame(HudFrameStyle.STEEL) }

    Box(
        modifier = Modifier
            .size(106.dp)
            .clip(CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val next = knobOffset + dragAmount
                        val len = hypot(next.x, next.y)
                        val clamped = if (len > maxRadiusPx) next * (maxRadiusPx / len) else next
                        knobOffset = clamped
                        onMove(clamped.x / maxRadiusPx, clamped.y / maxRadiusPx)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        PixelSpriteView(outerFrame, null, Modifier.fillMaxSize())
        // R3 Metallic stick knob with glowing blue center core
        Box(
            modifier = Modifier
                .offset { IntOffset(knobOffset.x.roundToInt(), knobOffset.y.roundToInt()) }
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0xFF8C929E))
                .border(2.5.dp, UiShadow, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(MpBlueBright)
                    .border(2.dp, WaterLight, CircleShape)
            )
        }
    }
}
