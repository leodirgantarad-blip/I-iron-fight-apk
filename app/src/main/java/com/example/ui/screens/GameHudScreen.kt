package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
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
import com.example.pixel.PixelArtAtlas
import com.example.ui.components.PixelButton
import com.example.ui.components.PixelPanel
import com.example.ui.components.PixelStatBar
import com.example.ui.theme.*
import kotlin.math.hypot
import kotlin.math.roundToInt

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

    // Pixel zoom scale: crisp integer 3x scaling
    val pixelScale = 3f

    Box(modifier = Modifier.fillMaxSize().background(UiShadow)) {
        // ==============================================
        // 1. REAL-TIME 16-BIT PIXEL WORLD CANVAS
        // ==============================================
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(state.settings.controlMode, state.playerX, state.playerY) {
                    if (state.settings.controlMode == ControlMode.TAP_TO_MOVE) {
                        detectTapGestures { tapOffset ->
                            val camX = state.playerX - (size.width / (2f * pixelScale))
                            val camY = state.playerY - (size.height / (2f * pixelScale))
                            val worldX = camX + (tapOffset.x / pixelScale)
                            val worldY = camY + (tapOffset.y / pixelScale)
                            viewModel.setTapMoveTarget(worldX, worldY)
                        }
                    }
                }
        ) {
            val viewW = size.width / pixelScale
            val viewH = size.height / pixelScale
            val camX = (state.playerX - viewW / 2f).coerceIn(0f, (zoneMap.width * 32f - viewW).coerceAtLeast(0f))
            val camY = (state.playerY - viewH / 2f).coerceIn(0f, (zoneMap.height * 32f - viewH).coerceAtLeast(0f))

            val startCol = (camX / 32f).toInt().coerceAtLeast(0)
            val endCol = ((camX + viewW) / 32f).toInt().coerceAtMost(zoneMap.width - 1)
            val startRow = (camY / 32f).toInt().coerceAtLeast(0)
            val endRow = ((camY + viewH) / 32f).toInt().coerceAtMost(zoneMap.height - 1)
            val tileAnimVariant = ((state.tickCounter / 22L) % 2L).toInt()

            // Draw Tiles (nearest-neighbor FilterQuality.None)
            for (ty in startRow..endRow) {
                for (tx in startCol..endCol) {
                    var tileType = zoneMap.tiles[ty][tx]
                    if (tileType == TileType.CHEST_CLOSED) {
                        val chest = zoneMap.chests.firstOrNull { it.tileX == tx && it.tileY == ty }
                        if (chest != null && chest.id in state.openedChests) {
                            tileType = TileType.CHEST_OPEN
                        }
                    }
                    val variant = if (tileType == TileType.WATER || tileType == TileType.TORCH || tileType == TileType.PORTAL)
                        tileAnimVariant else (tx * 3 + ty * 7) % 4
                    val tileBmp = PixelArtAtlas.getTile(tileType, variant)
                    val sx = ((tx * 32f - camX) * pixelScale).roundToInt()
                    val sy = ((ty * 32f - camY) * pixelScale).roundToInt()
                    val sSize = (32f * pixelScale).roundToInt() + 1
                    drawImage(
                        image = tileBmp,
                        dstOffset = IntOffset(sx, sy),
                        dstSize = IntSize(sSize, sSize),
                        filterQuality = FilterQuality.None
                    )
                }
            }

            // Draw NPCs
            val npcFrame = ((state.tickCounter / 14L) % 4L).toInt()
            GameCatalog.npcs.filter { it.zoneId == state.currentZone }.forEach { npc ->
                val bmp = PixelArtAtlas.getNpcSprite(npc.id, npcFrame)
                val wx = npc.tileX * 32f + 16f
                val wy = npc.tileY * 32f + 24f
                val dx = ((wx - 16f - camX) * pixelScale).roundToInt()
                val dy = ((wy - 48f - camY) * pixelScale).roundToInt()
                // Shadow
                drawOval(
                    color = Color.Black.copy(alpha = 0.35f),
                    topLeft = Offset((wx - 10f - camX) * pixelScale, (wy - 4f - camY) * pixelScale),
                    size = Size(20f * pixelScale, 7f * pixelScale)
                )
                drawImage(
                    image = bmp,
                    dstOffset = IntOffset(dx, dy),
                    dstSize = IntSize((32f * pixelScale).roundToInt(), (48f * pixelScale).roundToInt()),
                    filterQuality = FilterQuality.None
                )
                // Quest indicator dot if NPC has active/available quest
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

            // Draw Enemy Attack Telegraphs (Art Bible 6.3 readability!)
            state.enemies.filter { !it.isDead && it.telegraphTimer > 0f }.forEach { en ->
                val rad = (if (en.spec.isBoss) 68f else 44f) * pixelScale
                val center = Offset((en.telegraphX - camX) * pixelScale, (en.telegraphY - camY) * pixelScale)
                drawCircle(color = UiBloodRed.copy(alpha = 0.28f), radius = rad, center = center)
                drawCircle(color = FireMid, radius = rad, center = center, style = Stroke(width = 3.dp.toPx()))
            }

            // Draw Monsters & Bosses
            state.enemies.filter { !it.isDead }.forEach { en ->
                val frame = ((en.stateTimer * 6f).toInt()) % 4
                val bmp = PixelArtAtlas.getMonsterSprite(en.spec.id, frame, en.bossPhase)
                val renderW = (en.spec.widthPx * 0.78f)
                val renderH = (en.spec.heightPx * 0.78f)
                // Ground shadow
                drawOval(
                    color = Color.Black.copy(alpha = 0.38f),
                    topLeft = Offset((en.x - renderW * 0.35f - camX) * pixelScale, (en.y - 4f - camY) * pixelScale),
                    size = Size(renderW * 0.7f * pixelScale, 8f * pixelScale)
                )
                val dx = ((en.x - renderW / 2f - camX) * pixelScale).roundToInt()
                val dy = ((en.y - renderH - camY) * pixelScale).roundToInt()
                drawImage(
                    image = bmp,
                    dstOffset = IntOffset(dx, dy),
                    dstSize = IntSize((renderW * pixelScale).roundToInt(), (renderH * pixelScale).roundToInt()),
                    filterQuality = FilterQuality.None
                )
                if (en.hurtFlash > 0f) {
                    drawRect(
                        color = UiWhite.copy(alpha = 0.45f),
                        topLeft = Offset(dx.toFloat(), dy.toFloat()),
                        size = Size(renderW * pixelScale, renderH * pixelScale)
                    )
                }
                // Mini HP bar above non-boss monster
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
                val pBmp = PixelArtAtlas.getPlayerSprite(peer.path, peer.skin, peer.hair, peer.facing, peer.animState, pFrame)
                val dx = ((peer.x - 16f - camX) * pixelScale).roundToInt()
                val dy = ((peer.y - 44f - camY) * pixelScale).roundToInt()
                drawImage(
                    image = pBmp,
                    dstOffset = IntOffset(dx, dy),
                    dstSize = IntSize((32f * pixelScale).roundToInt(), (48f * pixelScale).roundToInt()),
                    filterQuality = FilterQuality.None
                )
            }

            // Draw Local Player (bottom-center anchor)
            val pFrame = (state.animTimer * state.animState.fps).toInt()
            val playerBmp = PixelArtAtlas.getPlayerSprite(
                state.path, state.skin, state.hair, state.facing, state.animState, pFrame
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
                drawCircle(color = proj.element.light, radius = 3f * pixelScale, center = center)
            }

            // Draw Active VFX
            state.vfxList.forEach { vfx ->
                val f = ((vfx.timer / vfx.duration) * 4f).toInt().coerceIn(0, 3)
                val vBmp = PixelArtAtlas.getVfx(vfx.type, f)
                val vw = vBmp.width * pixelScale
                val vh = vBmp.height * pixelScale
                drawImage(
                    image = vBmp,
                    dstOffset = IntOffset(((vfx.x - camX) * pixelScale - vw / 2f).roundToInt(), ((vfx.y - camY) * pixelScale - vh / 2f).roundToInt()),
                    dstSize = IntSize(vw.roundToInt(), vh.roundToInt()),
                    filterQuality = FilterQuality.None
                )
            }
        }

        // Floating Combat Numbers Overlay
        Box(modifier = Modifier.fillMaxSize()) {
            val viewW = 1000f // normalized anchor for floating text
            state.floatingTexts.forEach { ft ->
                // Lightweight screen offset relative to player center
                val dx = (ft.x - state.playerX) * pixelScale
                val dy = (ft.y - state.playerY) * pixelScale
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(x = (dx / 2.6f).dp, y = (dy / 2.6f).dp)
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
        // 2. HUD OVERLAY (SAFE AREA RESPECTED)
        // ==============================================
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(10.dp)
        ) {
            // --- TOP-LEFT: Pause + HP / MP / STA + Level/Gold ---
            Column(
                modifier = Modifier.align(Alignment.TopStart),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(UiDarkBrown)
                            .border(2.dp, UiGold)
                            .testTag("hud_pause")
                            .clickable { viewModel.openModal(ActiveModal.PAUSE) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Pause, contentDescription = "Pause", tint = UiCream)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${state.heroName} Lv.${state.level}",
                                style = MaterialTheme.typography.labelLarge,
                                color = UiGold,
                                modifier = Modifier.background(UiShadow.copy(alpha = 0.75f)).padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                            Text(
                                text = "${state.gold} G",
                                style = MaterialTheme.typography.labelSmall,
                                color = LightningLight,
                                modifier = Modifier.background(UiShadow.copy(alpha = 0.75f)).padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                            if (state.settings.showFps) {
                                Text(
                                    text = "${state.fps} FPS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = WindLight,
                                    modifier = Modifier.background(UiShadow.copy(alpha = 0.75f)).padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                        PixelStatBar("HP", state.hp, stats.maxHp, HpRedFill, HpRedBright, 175.dp, 16.dp)
                        PixelStatBar("MP", state.mp, stats.maxMp, MpBlueFill, MpBlueBright, 175.dp, 15.dp)
                        PixelStatBar("ST", state.sta, stats.maxSta, StaYellowFill, StaYellowShadow, 140.dp, 12.dp)
                    }
                }
            }

            // --- TOP-CENTER: Zone Banner (2s fade) & Boss HP Bar ---
            Column(
                modifier = Modifier.align(Alignment.TopCenter),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AnimatedVisibility(
                    visible = state.zoneBannerText != null,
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

                // Active Boss Bar
                val activeBoss = state.enemies.firstOrNull { it.spec.isBoss && !it.isDead && hypot(it.x - state.playerX, it.y - state.playerY) < 380f }
                if (activeBoss != null) {
                    PixelPanel(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${activeBoss.spec.name(lang)} • PHASE ${activeBoss.bossPhase}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (activeBoss.bossPhase >= 3) FireLight else UiGold
                            )
                            PixelStatBar("BOSS", activeBoss.hp, activeBoss.maxHp, UiBloodRed, FireMid, 240.dp, 16.dp)
                        }
                    }
                }
            }

            // --- TOP-RIGHT: Minimap + LAN Info + Collapsible Quest Tracker ---
            Column(
                modifier = Modifier.align(Alignment.TopEnd),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // 116dp crisp pixel minimap with gold 9-slice border
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .background(UiShadow)
                        .border(3.dp, UiGold)
                        .padding(3.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cw = size.width / zoneMap.width
                        val ch = size.height / zoneMap.height
                        for (ty in 0 until zoneMap.height) {
                            for (tx in 0 until zoneMap.width) {
                                val t = zoneMap.tiles[ty][tx]
                                val col = when {
                                    t == TileType.PORTAL -> DarkLight
                                    t == TileType.WATER || t == TileType.OASIS -> WaterMid
                                    GameCatalog.isSolidTile(t) -> UiMediumBrown
                                    else -> Color(0xFF4A6B42)
                                }
                                drawRect(col, Offset(tx * cw, ty * ch), Size(cw + 0.5f, ch + 0.5f))
                            }
                        }
                        // Enemies dots
                        state.enemies.filter { !it.isDead }.forEach { en ->
                            val ex = (en.x / 32f) * cw
                            val ey = (en.y / 32f) * ch
                            drawCircle(if (en.spec.isBoss) FireLight else UiBloodRed, radius = if (en.spec.isBoss) 3.5f else 2f, center = Offset(ex, ey))
                        }
                        // Player dot
                        drawCircle(UiWhite, radius = 3.5f, center = Offset((state.playerX / 32f) * cw, (state.playerY / 32f) * ch))
                    }
                    Text(
                        text = state.currentZone.title(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = UiWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.align(Alignment.BottomCenter).background(UiShadow.copy(alpha = 0.7f)).padding(horizontal = 3.dp)
                    )
                }

                if (lanStatus.isActive) {
                    Text(
                        text = "LAN: ${peers.size + 1}P (${lanStatus.hostIp})",
                        style = MaterialTheme.typography.labelSmall,
                        color = WindLight,
                        modifier = Modifier
                            .background(UiDarkBrown.copy(alpha = 0.9f))
                            .border(1.dp, WindMid)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                // Collapsible Quest Tracker
                val activeQuest = state.quests.values.firstOrNull { it.accepted && !it.completed }
                Box(
                    modifier = Modifier
                        .widthIn(max = 190.dp)
                        .background(UiDarkBrown.copy(alpha = 0.85f))
                        .border(2.dp, UiGold.copy(alpha = 0.85f))
                        .clickable { viewModel.toggleQuestTracker() }
                        .padding(6.dp)
                ) {
                    if (state.questTrackerExpanded) {
                        val qData = activeQuest?.let { GameCatalog.questMap[it.questId] }
                        Column {
                            Text(
                                text = if (isId) "MISI AKTIF ▼" else "QUEST ▼",
                                style = MaterialTheme.typography.labelSmall,
                                color = UiGold
                            )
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
                        Text(if (isId) "MISI ▶" else "QUEST ▶", style = MaterialTheme.typography.labelSmall, color = UiGold)
                    }
                }
            }

            // --- BOTTOM-LEFT: Virtual Joystick (or Tap hint) + Quick RPG Drawer Buttons ---
            Row(
                modifier = Modifier.align(Alignment.BottomStart),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.settings.controlMode == ControlMode.JOYSTICK) {
                    VirtualJoystick(
                        onMove = { dx, dy -> viewModel.setJoystickVector(dx, dy) }
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .background(UiDarkBrown.copy(alpha = 0.8f))
                            .border(2.dp, UiGold)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = if (isId) "Ketuk layar untuk jalan" else "Tap map to move",
                            style = MaterialTheme.typography.labelSmall,
                            color = UiCream
                        )
                    }
                }

                // Quick RPG Menu Bar (Bag, Skills, Craft, Chat)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HudSquareIconButton(Icons.Filled.Backpack, "Bag", "hud_bag") { viewModel.openModal(ActiveModal.INVENTORY) }
                    HudSquareIconButton(Icons.Filled.AutoFixHigh, "Skills", "hud_skills") { viewModel.openModal(ActiveModal.SKILL_TREE) }
                    HudSquareIconButton(Icons.Filled.Construction, "Craft", "hud_craft") { viewModel.openModal(ActiveModal.CRAFTING) }
                    HudSquareIconButton(Icons.Filled.Chat, "Chat", "hud_chat") { viewModel.openModal(ActiveModal.CHAT) }
                }
            }

            // --- BOTTOM-RIGHT: Interact Prompt + 4 Arc Skill Slots + Dodge + Potion + Dominant Attack ---
            Column(
                modifier = Modifier.align(Alignment.BottomEnd),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Contextual Interact Button (Talk / Chest / Portal)
                if (state.nearbyInteractPrompt != null) {
                    PixelButton(
                        text = state.nearbyInteractPrompt,
                        icon = Icons.Filled.TouchApp,
                        onClick = { viewModel.interactWithWorld() },
                        testTagName = "hud_interact"
                    )
                }

                // 4 Skill Slots in Arc/Row above Attack
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (slot in 0..3) {
                        val sId = state.equippedSkills.getOrNull(slot)
                        val node = sId?.let { GameCatalog.skillMap[it] }
                        val cd = sId?.let { state.skillCooldowns[it] ?: 0f } ?: 0f
                        val canCast = node != null && cd <= 0f && state.mp >= node.mpCost
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(if (node == null) UiShadow.copy(alpha = 0.6f) else UiDarkBrown.copy(alpha = 0.92f))
                                .border(2.dp, if (canCast) node!!.element.light else UiMediumBrown, CircleShape)
                                .testTag("hud_skill_$slot")
                                .clickable(enabled = canCast) { viewModel.triggerSkillSlot(slot) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (node != null) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = if (cd > 0f) "${cd.toInt() + 1}s" else node.name(lang).take(4).uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (canCast) UiWhite else Color.Gray
                                    )
                                    Text("${node.mpCost}M", style = MaterialTheme.typography.labelSmall, color = MpBlueBright)
                                }
                            } else {
                                Text("${slot + 1}", style = MaterialTheme.typography.labelSmall, color = UiMediumBrown)
                            }
                        }
                    }
                }

                // Bottom-right primary combat cluster: Potion + Dodge + Dominant Attack
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Quick Potion
                    val potionCount = state.inventory.filter {
                        it.itemId == "health_potion" || it.itemId == "elixir" || it.itemId == "bread" || it.itemId == "grilled_meat"
                    }.sumOf { it.quantity }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(UiDarkBrown.copy(alpha = 0.9f))
                            .border(2.dp, if (potionCount > 0) HpRedBright else UiMediumBrown, CircleShape)
                            .testTag("hud_potion")
                            .clickable(enabled = potionCount > 0) { viewModel.useQuickPotion() },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.LocalDrink, contentDescription = "Potion", tint = HpRedBright, modifier = Modifier.size(18.dp))
                            Text("$potionCount", style = MaterialTheme.typography.labelSmall, color = UiWhite)
                        }
                    }

                    // Dodge Button (72dp style touch target)
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(UiDarkBrown.copy(alpha = 0.92f))
                            .border(3.dp, StaYellowFill, CircleShape)
                            .testTag("hud_dodge")
                            .clickable { viewModel.triggerDodge() },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.DirectionsRun, contentDescription = "Dodge", tint = StaYellowFill, modifier = Modifier.size(24.dp))
                            Text("DODGE", style = MaterialTheme.typography.labelSmall, color = UiWhite)
                        }
                    }

                    // Dominant Attack Button
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .background(UiBloodRed.copy(alpha = 0.92f))
                            .border(4.dp, UiGold, CircleShape)
                            .testTag("hud_attack")
                            .clickable { viewModel.triggerBasicAttack() },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (state.path == HeroPath.MAGIC) Icons.Filled.AutoAwesome else Icons.Filled.Gavel,
                                contentDescription = "Attack",
                                tint = UiWhite,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(if (isId) "SERANG" else "ATTACK", style = MaterialTheme.typography.labelSmall, color = UiWhite)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HudSquareIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    desc: String,
    tag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .background(UiDarkBrown.copy(alpha = 0.9f))
            .border(2.dp, UiGold)
            .testTag(tag)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = desc, tint = UiCream, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun VirtualJoystick(
    onMove: (Float, Float) -> Unit
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    val maxRadiusPx = 96f

    Box(
        modifier = Modifier
            .size(104.dp)
            .clip(CircleShape)
            .background(UiDarkBrown.copy(alpha = 0.55f))
            .border(2.dp, UiGold.copy(alpha = 0.8f), CircleShape)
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
        Box(
            modifier = Modifier
                .offset { IntOffset(knobOffset.x.roundToInt(), knobOffset.y.roundToInt()) }
                .size(42.dp)
                .clip(CircleShape)
                .background(UiGold.copy(alpha = 0.82f))
                .border(2.dp, UiShadow, CircleShape)
        )
    }
}
